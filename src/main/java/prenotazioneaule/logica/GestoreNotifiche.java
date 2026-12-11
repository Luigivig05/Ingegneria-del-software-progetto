/**
 * @file GestoreNotifiche.java
 * @brief Coordinamento della composizione e della registrazione delle
 *        notifiche e-mail.
 *
 * Componente del package logica che i servizi (ServizioAule,
 * ServizioDocenti, ServizioPrenotazioni) invocano dopo il salvataggio
 * riuscito di un'operazione. Fa da tramite tra la composizione delle
 * e-mail (GeneratoreNotifiche, package logica) e il loro recapito
 * simulato su file di log (RegistroEmail, package notifiche), cosi' che
 * i servizi non dipendano direttamente dal package notifiche.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 06/12/2026
 * @version 1.1
 */
package prenotazioneaule.logica;

import java.util.List; // Rappresenta la lista delle e-mail prodotte da GeneratoreNotifiche
import prenotazioneaule.notifiche.Email; // Singolo messaggio e-mail da registrare nel log
import prenotazioneaule.notifiche.ErroreRegistrazioneEmailException; // Eccezione sollevata se la scrittura sul log fallisce
import prenotazioneaule.notifiche.RegistroEmail; // Componente che accoda le e-mail al file di log locale

/**
 * @brief Coordina la composizione delle e-mail (GeneratoreNotifiche) e
 *        il loro recapito (RegistroEmail), restituendone l'esito (UC17;
 *        FI3.6b, FI4.4b, FI7.4b).
 *
 * Un errore di recapito non annulla l'operazione che ha generato la
 * notifica, gia' salvata su file, e non comporta un nuovo tentativo di
 * invio: viene soltanto riportato nell'esito, cosi' che l'interfaccia
 * possa avvisare il Segretario (UC17 flusso 4c; UC3 flusso 7b, UC4
 * flusso 8b).
 *
 * @see GeneratoreNotifiche
 * @see RegistroEmail
 * @see EventoNotifiche
 * @see EsitoNotifica
 */
public class GestoreNotifiche {
    private GeneratoreNotifiche generatore;
    private RegistroEmail registroEmail;

    /**
     * @brief Crea il gestore collegandolo al generatore e al registro
     *        delle e-mail.
     *
     * @pre `generatore != null` e `registroEmail != null`.
     * @post Il gestore e' pronto a ricevere eventi tramite
     *       #generaERegistra.
     *
     * @param[in] generatore Il componente che compone le e-mail a partire
     *            dagli eventi.
     * @param[in] registroEmail Il componente che recapita le e-mail
     *            registrandole sul file di log (IS2.1).
     */
    public GestoreNotifiche(GeneratoreNotifiche generatore, RegistroEmail registroEmail) {
        this.generatore = generatore;
        this.registroEmail = registroEmail;
    }

    /**
     * @brief Compone e registra le e-mail relative a un evento (UC17).
     *
     * In base a EventoNotifiche#getTipo invoca il metodo corrispondente di
     * GeneratoreNotifiche (es. GeneratoreNotifiche#prenotazione per
     * TipoEventoNotifica#NUOVA_PRENOTAZIONE), poi passa le e-mail ottenute
     * a RegistroEmail#registraTutte. Se la registrazione solleva
     * ErroreRegistrazioneEmailException, l'eccezione non viene propagata:
     * l'errore e' riportato nell'esito restituito.
     *
     * @pre `evento != null`, con i campi compilati come indicato in
     *      EventoNotifiche per il suo tipo.
     * @pre L'operazione che ha generato l'evento e' gia' stata salvata su
     *      file (UC17, precondizioni; vedi GestoreArchivio#esegui).
     * @post Non solleva eccezioni e non ritenta l'invio.
     * @post L'archivio non viene modificato.
     *
     * @param[in] evento L'evento da notificare.
     * @return L'esito della registrazione, mai null:
     *         - riuscito, con il messaggio di conferma da mostrare al
     *           Segretario (es. "E-mail inviata", UC17 passo 5, IU3.9),
     *           se tutte le e-mail sono state registrate;
     *         - non riuscito, con un messaggio di avviso privo di dettagli
     *           tecnici (NF14), se la registrazione non e' andata a buon
     *           fine (es. "Prenotazione salvata correttamente, ma
     *           l'e-mail di conferma non e' stata inviata", UC17 flusso
     *           4c).
     * 
     * @see GeneratoreNotifiche
     * @see RegistroEmail#registraTutte(List)
     * @see EsitoNotifica
     */
    public EsitoNotifica generaERegistra(EventoNotifiche evento) {
        // 1. Componiamo la lista delle e-mail invocando il metodo di GeneratoreNotifiche adatto al tipo di evento
        List<Email> emails = componiEmail(evento);

        // 2. Tentiamo di registrare tutte le e-mail sul file di log tramite RegistroEmail
        try {
            registroEmail.registraTutte(emails);
            // Registrazione riuscita: restituiamo esito positivo con il messaggio di conferma (UC17 passo 5, IU3.9)
            return new EsitoNotifica(true, "E-mail inviata");
        } catch (ErroreRegistrazioneEmailException ex) {
            // Registrazione fallita (UC17 flusso 4c):
            // - NON propaghiamo l'eccezione perche' l'operazione sull'archivio e' gia' salvata e resta valida
            // - NON effettuiamo ritentativi automatici di invio
            // - Restituiamo esito negativo con un avviso chiaro e privo di dettagli tecnici (NF14)
            return new EsitoNotifica(false, creaMessaggioErrore(evento.getTipo()));
        }
    }

    // Metodi privati di supporto
    
    // Seleziona in base a TipoEventoNotifica il metodo di GeneratoreNotifiche da invocare
    private List<Email> componiEmail(EventoNotifiche evento) {
        switch (evento.getTipo()) {
            case REGISTRAZIONE_DOCENTE:
                // Caso UC17 2e: conferma di registrazione di un nuovo docente (UC7)
                return generatore.registrazioneDocente(evento);

            case NUOVA_PRENOTAZIONE:
                // Caso UC17 2a: conferma di una nuova prenotazione singola (UC12)
                return generatore.prenotazione(evento);

            case MODIFICA_PRENOTAZIONE:
                // Caso UC17 2a-2b: conferma della modifica di una prenotazione singola o di una serie (UC18)
                return generatore.modificaPrenotazione(evento);

            case CANCELLAZIONE_PRENOTAZIONE:
                // Caso UC17 2a-2b: notifica di cancellazione di una prenotazione singola o di una serie (UC15, UC16)
                return generatore.cancellazionePrenotazione(evento);

            case SERIE_RICORRENTE:
                // Caso UC17 2b: e-mail riepilogativa dell'inserimento di una serie ricorrente (UC13)
                return generatore.serie(evento);

            case RIDUZIONE_CAPIENZA:
                // Caso UC17 2c: avviso ai docenti con prenotazioni future nell'aula ridotta di capienza (UC3)
                return generatore.riduzioneCapienza(evento);

            case CANCELLAZIONE_AULA:
                // Caso UC17 2d: avviso ai docenti le cui prenotazioni future sono state rimosse con l'aula (UC4)
                return generatore.cancellazioneAula(evento);

            default:
                // Ramo difensivo richiesto dal compilatore Java per coprire tutti i casi dello switch
                throw new IllegalArgumentException("Tipologia di evento non supportata: " + evento.getTipo());
        }
    }

    // Costruisce un messaggio di avviso per il Segretario privo di dettagli tecnici (UC17 flusso 4c, NF14)
    private String creaMessaggioErrore(TipoEventoNotifica tipo) {
        switch (tipo) {
            case REGISTRAZIONE_DOCENTE:
                return "Docente salvato correttamente, ma l'e-mail di conferma non e' stata inviata";
            case RIDUZIONE_CAPIENZA:
                return "Modifica dell'aula salvata correttamente, ma l'e-mail di avviso non e' stata inviata";
            case CANCELLAZIONE_AULA:
                return "Aula eliminata correttamente, ma l'e-mail di avviso non e' stata inviata";
            case CANCELLAZIONE_PRENOTAZIONE:
                return "Prenotazione cancellata correttamente, ma l'e-mail di notifica non e' stata inviata";
            case MODIFICA_PRENOTAZIONE:
                return "Modifica salvata correttamente, ma l'e-mail di conferma non e' stata inviata";
            case NUOVA_PRENOTAZIONE:
            case SERIE_RICORRENTE:
            default:
                return "Prenotazione salvata correttamente, ma l'e-mail di conferma non e' stata inviata";
        }
    }
}