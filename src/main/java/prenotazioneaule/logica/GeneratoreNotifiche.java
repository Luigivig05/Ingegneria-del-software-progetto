/**
 * @file GeneratoreNotifiche.java
 * @brief Composizione delle e-mail di notifica destinate ai docenti.
 *
 * Componente del package logica che trasforma un EventoNotifiche nella
 * lista di Email da registrare: stabilisce i destinatari e compone
 * oggetto e corpo di ciascun messaggio. Non si occupa del recapito,
 * affidato a RegistroEmail tramite GestoreNotifiche#generaERegistra.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 06/12/2026
 * @version 1.1
 */
package prenotazioneaule.logica;

import java.time.format.DateTimeFormatter; // Formatta date (dd/MM/yyyy) e orari (HH:mm) in formato italiano
import java.util.ArrayList;                // Costruisce la lista di Email da restituire in Java 8
import java.util.Collections;              // Crea liste singole immutabili per eventi con un solo destinatario
import java.util.LinkedHashMap;            // Raggruppa le prenotazioni per docente preservando l'ordine
import java.util.List;                     // Rappresenta le liste di Prenotazione ed Email
import java.util.Map;                      // Mappa e-mail docente -> elenco delle sue prenotazioni coinvolte
import prenotazioneaule.modello.Aula;         // Dati dell'aula coinvolta nelle notifiche
import prenotazioneaule.modello.Docente;      // Dati e indirizzo istituzionale del docente destinatario
import prenotazioneaule.modello.FasciaOraria; // Data, ora di inizio e ora di fine della prenotazione
import prenotazioneaule.modello.Prenotazione; // Dati della singola prenotazione o occorrenza di serie
import prenotazioneaule.notifiche.Email;      // Messaggio e-mail immutabile prodotto dal generatore

/**
 * @brief Stabilisce destinatari e contenuto delle e-mail di notifica a
 *        partire da un EventoNotifiche (UC17).
 *
 * Offre un metodo per ciascun tipo di evento (vedi TipoEventoNotifica);
 * GestoreNotifiche#generaERegistra invoca quello corrispondente a
 * EventoNotifiche#getTipo. Per tutti i metodi valgono le regole
 * seguenti:
 * - ogni e-mail e' indirizzata all'indirizzo istituzionale di un
 *   docente (UC17 passo 1);
 * - il testo e' in italiano (NF10) e contiene esclusivamente i dati
 *   necessari alla comunicazione (NF2, UC17 passo 2);
 * - per le serie ricorrenti viene composta un'unica e-mail
 *   riepilogativa (FI3.6a, FI4.4a, FI7.4a);
 * - l'evento ricevuto e l'archivio non vengono modificati;
 * - nessun metodo solleva eccezioni: gli errori di recapito sono
 *   gestiti da GestoreNotifiche (UC17 flusso 4c).
 *
 * @see EventoNotifiche
 * @see GestoreNotifiche
 * @see Email
 */
public class GeneratoreNotifiche {

    // Formattatori standard per date e fasce orarie nelle comunicazioni ai docenti
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_ORA = DateTimeFormatter.ofPattern("HH:mm");
    
    /**
     * @brief Compone l'e-mail di conferma di una nuova prenotazione
     *        singola (FI3.6a, UC12 passo 9).
     *
     * Il corpo contiene codice della prenotazione, aula, tipo e
     * denominazione dell'attivita', data, ora di inizio, ora di fine e
     * docente responsabile (UC17 2a).
     *
     * @pre `evento != null`.
     * @pre `evento.getTipo()` vale TipoEventoNotifica#NUOVA_PRENOTAZIONE
     *      e `evento.getPrenotazioni()` contiene una sola prenotazione.
     * @post L'evento non viene modificato.
     *
     * @param[in] evento L'evento da notificare.
     * @return Una lista con una sola e-mail, destinata al docente
     *         responsabile della prenotazione.
     */
    
    public List<Email> prenotazione(EventoNotifiche evento) {
        // Estraiamo l'unica prenotazione dell'evento e il docente destinatario (UC17 passo 1)
        Prenotazione p = evento.getPrenotazioni().get(0);
        Docente docente = p.getDocente();
        // Usiamo il separatore di riga del sistema operativo per andare a capo nel testo
        String aCapo = System.lineSeparator();

        // Componiamo l'oggetto sintetico dell'e-mail con codice e nome dell'attivita'
        String oggetto = "Conferma prenotazione " + p.getCodice() + " - " + p.getDenominazione();

        // Costruiamo il corpo del messaggio in italiano (NF10) con i soli dati necessari (UC17 2a, NF2)
        StringBuilder corpo = new StringBuilder();
        corpo.append("Gentile ").append(formattaDocente(docente)).append(",").append(aCapo);
        corpo.append("la sua prenotazione e' stata registrata con i seguenti dettagli:").append(aCapo);
        corpo.append(formattaDettagliSingola(p));

        // Restituiamo una lista immutabile contenente la sola e-mail per il docente responsabile
        return Collections.singletonList(new Email(docente.getEmail(), oggetto, corpo.toString()));
    }

    /**
     * @brief Compone l'e-mail riepilogativa dell'inserimento di una serie
     *        ricorrente (FI3.6a, UC13 passo 14).
     *
     * Il corpo contiene aula, tipo e denominazione dell'attivita',
     * elenco completo delle date effettivamente registrate, ora di
     * inizio, ora di fine e docente responsabile (UC17 2b). Le date
     * saltate per conflitto non compaiono nell'elenco.
     *
     * @pre `evento != null`.
     * @pre `evento.getTipo()` vale TipoEventoNotifica#SERIE_RICORRENTE e
     *      `evento.getPrenotazioni()` contiene le occorrenze salvate della
     *      stessa serie (almeno una).
     * @post L'evento non viene modificato.
     *
     * @param[in] evento L'evento da notificare.
     * @return Una lista con una sola e-mail, destinata al docente
     *         responsabile della serie.
     */
    public List<Email> serie(EventoNotifiche evento) {
        // Recuperiamo le occorrenze salvate della serie e il docente dalla prima occorrenza
        List<Prenotazione> occorrenze = evento.getPrenotazioni();
        Prenotazione prima = occorrenze.get(0);
        Docente docente = prima.getDocente();
        String aCapo = System.lineSeparator();

        String oggetto = "Conferma prenotazione ricorrente - " + prima.getDenominazione();

        // Componiamo un'unica e-mail riepilogativa con l'elenco delle sole date salvate (UC17 2b, FI3.6a)
        StringBuilder corpo = new StringBuilder();
        corpo.append("Gentile ").append(formattaDocente(docente)).append(",").append(aCapo);
        corpo.append("la serie ricorrente e' stata registrata con i seguenti dettagli:").append(aCapo);
        corpo.append(formattaRiepilogoSerie(occorrenze, "Date registrate"));

        return Collections.singletonList(new Email(docente.getEmail(), oggetto, corpo.toString()));
    }

    /**
     * @brief Compone l'e-mail di conferma della modifica di una
     *        prenotazione o delle occorrenze future di una serie
     *        (FI7.4a, UC18 passo 10).
     *
     * Se l'evento contiene una sola prenotazione, il corpo riporta i
     * dati aggiornati della prenotazione (UC17 2a). Se contiene le
     * occorrenze di una serie, l'e-mail e' un riepilogo con aula, tipo e
     * denominazione dell'attivita', elenco delle date modificate, ora di
     * inizio, ora di fine e docente responsabile (UC17 2b).
     *
     * @pre `evento != null`.
     * @pre `evento.getTipo()` vale TipoEventoNotifica#MODIFICA_PRENOTAZIONE
     *      e `evento.getPrenotazioni()` non e' vuota; se contiene piu'
     *      prenotazioni, appartengono alla stessa serie.
     * @post L'evento non viene modificato.
     *
     * @param[in] evento L'evento da notificare.
     * @return Una lista con una sola e-mail, destinata al docente
     *         responsabile.
     */
    
    public List<Email> modificaPrenotazione(EventoNotifiche evento) {
        // Estraiamo la lista delle prenotazioni modificate (una singola o le occorrenze future di una serie)
        List<Prenotazione> prenotazioni = evento.getPrenotazioni();
        // Prendiamo la prima prenotazione per ricavare i dati comuni (docente, denominazione, codice)
        Prenotazione prima = prenotazioni.get(0);
        // Recuperiamo il docente responsabile, destinatario unico della comunicazione (UC17 passo 1)
        Docente docente = prima.getDocente();
        // Separatore di riga indipendente dal sistema operativo per andare a capo nel testo
        String aCapo = System.lineSeparator();

        String oggetto;
        // Inizializziamo il corpo del messaggio in italiano (NF10) con il saluto al docente
        StringBuilder corpo = new StringBuilder();
        corpo.append("Gentile ").append(formattaDocente(docente)).append(",").append(aCapo);

        if (prenotazioni.size() == 1) {
            // Caso UC17 2a: modifica di una singola prenotazione, riportiamo tutti i dettagli aggiornati
            oggetto = "Modifica prenotazione " + prima.getCodice() + " - " + prima.getDenominazione();
            corpo.append("la sua prenotazione e' stata aggiornata con i seguenti dettagli:").append(aCapo);
            corpo.append(formattaDettagliSingola(prima));
        } else {
            // Caso UC17 2b: modifica delle occorrenze future di una serie, componiamo un unico riepilogo (FI7.4a)
            oggetto = "Modifica prenotazione ricorrente - " + prima.getDenominazione();
            corpo.append("le occorrenze future della serie ricorrente sono state aggiornate:").append(aCapo);
            corpo.append(formattaRiepilogoSerie(prenotazioni, "Date modificate"));
        }

        return Collections.singletonList(new Email(docente.getEmail(), oggetto, corpo.toString()));
    }

    /**
     * @brief Compone l'e-mail di notifica della cancellazione di una
     *        prenotazione o delle occorrenze future di una serie
     *        (FI4.4a, UC15 passo 5, UC16 passo 6).
     *
     * Se l'evento contiene una sola prenotazione, il corpo riporta i dati
     * della prenotazione cancellata (UC17 2a). Se contiene le occorrenze
     * di una serie, l'e-mail e' un riepilogo con aula, tipo e
     * denominazione dell'attivita', elenco delle date cancellate, ora di
     * inizio, ora di fine e docente responsabile (UC17 2b).
     *
     * @pre `evento != null`.
     * @pre `evento.getTipo()` vale
     *      TipoEventoNotifica#CANCELLAZIONE_PRENOTAZIONE e
     *      `evento.getPrenotazioni()` non e' vuota; se contiene piu'
     *      prenotazioni, appartengono alla stessa serie.
     * @post L'evento non viene modificato.
     *
     * @param[in] evento L'evento da notificare.
     * @return Una lista con una sola e-mail, destinata al docente
     *         responsabile.
     */
    
    public List<Email> cancellazionePrenotazione(EventoNotifiche evento) {
        // Estraiamo le prenotazioni cancellate (una singola o le occorrenze future di una serie)
        List<Prenotazione> prenotazioni = evento.getPrenotazioni();
        // Ricaviamo dalla prima prenotazione il docente responsabile e i dati identificativi
        Prenotazione prima = prenotazioni.get(0);
        Docente docente = prima.getDocente();
        String aCapo = System.lineSeparator();

        String oggetto;
        // Inizializziamo il corpo del messaggio con il saluto al docente destinatario
        StringBuilder corpo = new StringBuilder();
        corpo.append("Gentile ").append(formattaDocente(docente)).append(",").append(aCapo);

        if (prenotazioni.size() == 1) {
            // Caso UC17 2a: cancellazione di una singola prenotazione (UC15)
            oggetto = "Cancellazione prenotazione " + prima.getCodice() + " - " + prima.getDenominazione();
            corpo.append("la seguente prenotazione e' stata cancellata:").append(aCapo);
            corpo.append(formattaDettagliSingola(prima));
        } else {
            // Caso UC17 2b: cancellazione delle occorrenze future di una serie ricorrente (UC16, FI4.4a)
            oggetto = "Cancellazione prenotazioni ricorrenti - " + prima.getDenominazione();
            corpo.append("le seguenti occorrenze future della serie ricorrente sono state cancellate:").append(aCapo);
            corpo.append(formattaRiepilogoSerie(prenotazioni, "Date cancellate"));
        }

        return Collections.singletonList(new Email(docente.getEmail(), oggetto, corpo.toString()));
    }

    
    /**
     * @brief Compone le e-mail ai docenti con prenotazioni future
     *        nell'aula di cui e' stata ridotta la capienza (FI1.2b, UC3
     *        flusso 6a).
     *
     * Ogni e-mail contiene i dati aggiornati dell'aula e l'elenco delle
     * sole prenotazioni future del docente destinatario (UC17 2c).
     *
     * @pre `evento != null`.
     * @pre `evento.getTipo()` vale TipoEventoNotifica#RIDUZIONE_CAPIENZA,
     *      `evento.getAula() != null` e `evento.getPrenotazioni()` non e'
     *      vuota.
     * @post L'evento non viene modificato.
     *
     * @param[in] evento L'evento da notificare.
     * @return Una e-mail per ciascun docente distinto responsabile di
     *         almeno una delle prenotazioni dell'evento.
     */
    public List<Email> riduzioneCapienza(EventoNotifiche evento) {
        // Recuperiamo l'aula con i dati aggiornati (in particolare la nuova capienza)
        Aula aula = evento.getAula();
        // Raggruppiamo le prenotazioni future per docente in modo da inviare una sola e-mail a ciascuno
        Map<String, List<Prenotazione>> perDocente = raggruppaPerDocente(evento.getPrenotazioni());
        List<Email> risultato = new ArrayList<>();
        String aCapo = System.lineSeparator();

        // L'oggetto identifica subito l'aula interessata dalla riduzione di capienza
        String oggetto = "Avviso riduzione capienza - " + aula.getNome();

        // Iteriamo su ogni gruppo di prenotazioni appartenente a un singolo docente distinto
        for (List<Prenotazione> prenotazioniDocente : perDocente.values()) {
            // Ricaviamo l'oggetto Docente dalla prima prenotazione del suo gruppo
            Docente docente = prenotazioniDocente.get(0).getDocente();

            // Inseriamo nel corpo i dati aggiornati dell'aula e le sole prenotazioni del destinatario (UC17 2c)
            StringBuilder corpo = new StringBuilder();
            corpo.append("Gentile ").append(formattaDocente(docente)).append(",").append(aCapo);
            corpo.append("la capienza dell'aula e' stata ridotta. Dati aggiornati dell'aula:").append(aCapo);
            corpo.append("- Aula: ").append(formattaAula(aula)).append(aCapo);
            corpo.append("- Piano: ").append(aula.getPiano()).append(aCapo);
            corpo.append("- Nuova capienza: ").append(aula.getCapienza()).append(" posti").append(aCapo);
            corpo.append("Le sue prenotazioni future interessate sono:").append(aCapo);

            // Elenchiamo ciascuna prenotazione futura del docente con codice, attivita', data e fascia oraria
            for (Prenotazione p : prenotazioniDocente) {
                FasciaOraria fascia = p.getFascia();
                corpo.append("- [").append(p.getCodice()).append("] ")
                     .append(p.getTipo().getEtichetta()).append(" - ")
                     .append(p.getDenominazione()).append(" | Data: ")
                     .append(fascia.getData().format(FORMATO_DATA))
                     .append(" (").append(fascia.getOraInizio().format(FORMATO_ORA))
                     .append("-").append(fascia.getOraFine().format(FORMATO_ORA))
                     .append(")").append(aCapo);
            }

            // Aggiungiamo l'e-mail personalizzata per questo docente alla lista dei messaggi da inviare
            risultato.add(new Email(docente.getEmail(), oggetto, corpo.toString()));
        }

        return risultato;
    }
    

    /**
     * @brief Compone le e-mail ai docenti le cui prenotazioni future sono
     *        state rimosse per la cancellazione dell'aula (FI1.3c, UC4
     *        flusso 8a).
     *
     * Ogni e-mail identifica l'aula cancellata ed elenca le sole
     * prenotazioni rimosse del docente destinatario, con tipo e
     * denominazione dell'attivita', data e intervallo orario (UC17 2d).
     *
     * @pre `evento != null`.
     * @pre `evento.getTipo()` vale TipoEventoNotifica#CANCELLAZIONE_AULA,
     *      `evento.getAula() != null` e `evento.getPrenotazioni()` non e'
     *      vuota.
     * @post L'evento non viene modificato.
     *
     * @param[in] evento L'evento da notificare.
     * @return Una e-mail per ciascun docente distinto responsabile di
     *         almeno una delle prenotazioni rimosse.
     */
    public List<Email> cancellazioneAula(EventoNotifiche evento) {
        // Recuperiamo l'aula eliminata dall'archivio
        Aula aula = evento.getAula();
        // Raggruppiamo le prenotazioni future rimosse per docente distinto (UC17 2d)
        Map<String, List<Prenotazione>> perDocente = raggruppaPerDocente(evento.getPrenotazioni());
        List<Email> risultato = new ArrayList<>();
        String aCapo = System.lineSeparator();

        // L'oggetto segnala la cancellazione dell'aula e delle relative prenotazioni future
        String oggetto = "Avviso cancellazione aula e prenotazioni - " + aula.getNome();

        // Componiamo un'e-mail dedicata per ciascun docente che aveva prenotazioni future nell'aula
        for (List<Prenotazione> prenotazioniDocente : perDocente.values()) {
            // Ricaviamo il docente destinatario dalla prima prenotazione del gruppo
            Docente docente = prenotazioniDocente.get(0).getDocente();

            // Specifichiamo l'aula cancellata ed elenchiamo solo le prenotazioni rimosse di questo docente
            StringBuilder corpo = new StringBuilder();
            corpo.append("Gentile ").append(formattaDocente(docente)).append(",").append(aCapo);
            corpo.append("l'aula ").append(formattaAula(aula))
                 .append(" e' stata eliminata dal sistema.").append(aCapo);
            corpo.append("Le seguenti sue prenotazioni future sono state rimosse:").append(aCapo);

            // Riportiamo per ogni prenotazione rimossa tipo, denominazione, data e intervallo orario (UC17 2d)
            for (Prenotazione p : prenotazioniDocente) {
                FasciaOraria fascia = p.getFascia();
                corpo.append("- ").append(p.getTipo().getEtichetta())
                     .append(" - ").append(p.getDenominazione())
                     .append(" | Data: ").append(fascia.getData().format(FORMATO_DATA))
                     .append(" | Orario: ").append(fascia.getOraInizio().format(FORMATO_ORA))
                     .append("-").append(fascia.getOraFine().format(FORMATO_ORA))
                     .append(aCapo);
            }

            risultato.add(new Email(docente.getEmail(), oggetto, corpo.toString()));
        }

        return risultato;
    }
    

    /**
     * @brief Compone l'e-mail di conferma di avvenuta registrazione di un
     *        docente (FI2.1a, UC7 passo 8).
     *
     * L'e-mail conferma al docente la registrazione nell'archivio e ne
     * consente la verifica dell'indirizzo istituzionale (UC17 2e).
     *
     * @pre `evento != null`.
     * @pre `evento.getTipo()` vale TipoEventoNotifica#REGISTRAZIONE_DOCENTE
     *      e `evento.getDocente() != null`.
     * @post L'evento non viene modificato.
     *
     * @param[in] evento L'evento da notificare.
     * @return Una lista con una sola e-mail, destinata all'indirizzo del
     *         docente registrato.
     */
    
    public List<Email> registrazioneDocente(EventoNotifiche evento) {
        // Estraiamo il docente appena registrato nell'archivio (UC17 2e)
        Docente docente = evento.getDocente();
        String aCapo = System.lineSeparator();

        String oggetto = "Conferma registrazione docente - Sistema Prenotazione Aule";

        // Componiamo il messaggio di conferma che attesta la registrazione e l'indirizzo istituzionale
        StringBuilder corpo = new StringBuilder();
        corpo.append("Gentile ").append(formattaDocente(docente)).append(",").append(aCapo);
        corpo.append("il suo nominativo e' stato registrato nell'archivio del Sistema di Prenotazione Aule")
             .append(" con l'indirizzo istituzionale ").append(docente.getEmail()).append(".");

        // Restituiamo la lista immutabile con la sola e-mail destinata al nuovo docente
        return Collections.singletonList(new Email(docente.getEmail(), oggetto, corpo.toString()));
    }

    //Metodi privati di supporto per formattazione e raggruppamento

    // Formatta tutti i campi richiesti da UC17 2a per una singola prenotazione
    private String formattaDettagliSingola(Prenotazione p) {
        // Ricaviamo data, ora di inizio e ora di fine dalla fascia oraria della prenotazione
        FasciaOraria fascia = p.getFascia();
        String aCapo = System.lineSeparator();

        // Costruiamo l'elenco strutturato con tutti gli 8 dati previsti da UC17 2a
        StringBuilder sb = new StringBuilder();
        sb.append("- Codice prenotazione: ").append(p.getCodice()).append(aCapo);
        sb.append("- Aula: ").append(formattaAula(p.getAula())).append(aCapo);
        sb.append("- Tipo attivita': ").append(p.getTipo().getEtichetta()).append(aCapo);
        sb.append("- Denominazione: ").append(p.getDenominazione()).append(aCapo);
        sb.append("- Data: ").append(fascia.getData().format(FORMATO_DATA)).append(aCapo);
        sb.append("- Ora inizio: ").append(fascia.getOraInizio().format(FORMATO_ORA)).append(aCapo);
        sb.append("- Ora fine: ").append(fascia.getOraFine().format(FORMATO_ORA)).append(aCapo);
        sb.append("- Docente responsabile: ").append(formattaDocente(p.getDocente()));
        return sb.toString();
    }

    // Formatta i campi richiesti da UC17 2b per un riepilogo di serie ricorrente
    private String formattaRiepilogoSerie(List<Prenotazione> occorrenze, String etichettaDate) {
        // Dalla prima occorrenza ricaviamo aula, tipo, denominazione, orario e docente comuni a tutta la serie
        Prenotazione prima = occorrenze.get(0);
        FasciaOraria primaFascia = prima.getFascia();
        String aCapo = System.lineSeparator();

        StringBuilder sb = new StringBuilder();
        sb.append("- Aula: ").append(formattaAula(prima.getAula())).append(aCapo);
        sb.append("- Tipo attivita': ").append(prima.getTipo().getEtichetta()).append(aCapo);
        sb.append("- Denominazione: ").append(prima.getDenominazione()).append(aCapo);
        sb.append("- ").append(etichettaDate).append(": ");

        // Elenchiamo in ordine tutte le date coinvolte separate da virgola (escludendo quelle saltate per conflitto)
        for (int i = 0; i < occorrenze.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(occorrenze.get(i).getFascia().getData().format(FORMATO_DATA));
        }
        sb.append(aCapo);

        // Completiamo il riepilogo con fascia oraria e docente responsabile
        sb.append("- Ora inizio: ").append(primaFascia.getOraInizio().format(FORMATO_ORA)).append(aCapo);
        sb.append("- Ora fine: ").append(primaFascia.getOraFine().format(FORMATO_ORA)).append(aCapo);
        sb.append("- Docente responsabile: ").append(formattaDocente(prima.getDocente()));
        return sb.toString();
    }

    // Raggruppa una lista di prenotazioni per indirizzo e-mail istituzionale del docente (case-insensitive)
    private Map<String, List<Prenotazione>> raggruppaPerDocente(List<Prenotazione> prenotazioni) {
        // Usiamo LinkedHashMap per mantenere l'ordine in cui compaiono i docenti nelle prenotazioni
        Map<String, List<Prenotazione>> mappa = new LinkedHashMap<>();
        for (Prenotazione p : prenotazioni) {
            // Normalizziamo l'e-mail in minuscolo per evitare duplicazioni dovute a maiuscole/minuscole
            String chiave = p.getDocente().getEmail().toLowerCase();
            List<Prenotazione> lista = mappa.get(chiave);
            // Se e' la prima prenotazione incontrata per questo docente, inizializziamo la sua lista
            if (lista == null) {
                lista = new ArrayList<>();
                mappa.put(chiave, lista);
            }
            // Aggiungiamo la prenotazione al gruppo del docente corrispondente
            lista.add(p);
        }
        return mappa;
    }

    // Restituisce una descrizione sintetica e leggibile dell'aula (nome, codice ed edificio)
    private String formattaAula(Aula aula) {
                return aula.getNome() + " (codice " + aula.getCodice() + ", edificio " + aula.getEdificio() + ")";
    }

    // Restituisce nome e cognome del docente concatenati
    private String formattaDocente(Docente docente) {
        return docente.getNome() + " " + docente.getCognome();
    }
    
}