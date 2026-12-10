/**
 * @file ServizioPrenotazioni.java
 * 
 * @brief Definizione della classe ServizioPrenotazioni.
 *
 * Coordina i casi d'uso relativi a consultazione, inserimento, modifica
 * e cancellazione delle prenotazioni singole e ricorrenti.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import prenotazioneaule.modello.*;
import prenotazioneaule.persistenza.ErrorePersistenzaException;

/**
 * @brief Gestisce il ciclo di vita delle prenotazioni singole e ricorrenti (UC12-UC16, UC18).
 *
 * Coordina consultazione, inserimento, modifica e cancellazione delle
 * prenotazioni, occupandosi di validazione, gestione dei conflitti,
 * salvataggio su archivio e invio delle notifiche ai docenti.
 *
 * Ogni operazione che modifica l'archivio e' eseguita tramite
 * GestoreArchivio#esegui: se la modifica viene rifiutata o il salvataggio
 * fallisce l'archivio in memoria torna allo stato precedente (FI6.3a) e
 * nessuna e-mail viene richiesta. La notifica e' richiesta solo dopo il
 * salvataggio riuscito (UC17); un invio non riuscito non annulla
 * l'operazione ed e' riportato nell'EsitoOperazione (FI3.6b, FI4.4b,
 * FI7.4b).
 *
 * Le prenotazioni ricevute come parametro sono ricercate in archivio per
 * codice: dopo un ripristino l'archivio contiene copie degli oggetti
 * (Archivio#copia), quindi il riferimento passato dall'interfaccia potrebbe
 * non coincidere con quello registrato.
 *
 * @invariant `gestoreArchivio != null && gestoreNotifiche != null && verificatore != null && pianificatore != null && calendario != null`
 *
 * @see GestoreArchivio
 * @see GestoreNotifiche
 * @see VerificatoreConflitti
 * @see PianificatoreSerie
 * @see CalendarioAccademico
 * @see Prenotazione
 * @see SerieRicorrente
 */
public class ServizioPrenotazioni {
    // Messaggi mostrati al Segretario tramite EsitoOperazione o il messaggio dell'eccezione.
    private static final String MESSAGGIO_INSERITA = "Prenotazione salvata correttamente.";
    private static final String MESSAGGIO_MODIFICATA = "Prenotazione modificata correttamente.";
    private static final String MESSAGGIO_CANCELLATA = "Prenotazione cancellata correttamente.";
    private static final String MESSAGGIO_PRENOTAZIONE_ASSENTE =
            "La prenotazione indicata non e' presente in archivio.";
    private static final String MESSAGGIO_NON_FUTURA_MODIFICA =
            "La prenotazione e' gia' iniziata o passata e non puo' essere modificata.";
    private static final String MESSAGGIO_NON_FUTURA_CANCELLAZIONE =
            "La prenotazione e' gia' iniziata o passata e non puo' essere cancellata.";
    private static final String MESSAGGIO_GIORNO_NON_DIDATTICO =
            "La data ricade in un giorno festivo o di sospensione didattica.";
    private static final String MESSAGGIO_NESSUNA_OCCORRENZA =
            "Nessuna occorrenza valida: tutte le date ricadono in giorni festivi o di sospensione didattica.";
    private static final String MESSAGGIO_TROPPE_OCCORRENZE =
            "La serie supera il limite massimo di 30 occorrenze.";
    private static final String MESSAGGIO_NESSUNA_FUTURA_MODIFICA =
            "Nessuna occorrenza futura da modificare per questa serie.";
    private static final String MESSAGGIO_NESSUNA_FUTURA_CANCELLAZIONE =
            "Nessuna prenotazione futura da cancellare per questa serie";

    private GestoreArchivio gestoreArchivio;    
    private GestoreNotifiche gestoreNotifiche;   
    private VerificatoreConflitti verificatore;  
    private PianificatoreSerie pianificatore;    
    private CalendarioAccademico calendario;     

    /**
     * @brief Costruttore. Crea una nuova istanza del servizio prenotazioni con i componenti richiesti.
     *
     * @pre `gestoreArchivio != null && gestoreNotifiche != null && verificatore != null && pianificatore != null && calendario != null`
     * @post L'istanza e' inizializzata con tutti i collaboratori configurati.
     *
     * @param[in] gestoreArchivio Gestore dell'archivio per accesso ai dati e persistenza.
     * @param[in] gestoreNotifiche Gestore delle notifiche e-mail ai docenti.
     * @param[in] verificatore Verificatore delle sovrapposizioni temporali.
     * @param[in] pianificatore Pianificatore delle occorrenze delle serie ricorrenti.
     * @param[in] calendario Calendario dei giorni festivi e di sospensione didattica.
     */
    public ServizioPrenotazioni(GestoreArchivio gestoreArchivio, GestoreNotifiche gestoreNotifiche,
                                VerificatoreConflitti verificatore, PianificatoreSerie pianificatore,
                                CalendarioAccademico calendario) {
        this.gestoreArchivio = gestoreArchivio;
        this.gestoreNotifiche = gestoreNotifiche;
        this.verificatore = verificatore;
        this.pianificatore = pianificatore;
        this.calendario = calendario;
    }

    /**
     * @brief Restituisce le prenotazioni che soddisfano il filtro indicato (UC14).
     *
     * Filtra le prenotazioni presenti in archivio senza modificarne lo stato e
     * le restituisce ordinate cronologicamente per data e ora di inizio.
     *
     * @pre `filtro != null` e valido secondo `FiltroPrenotazioni#verifica()`.
     * @post Restituisce una lista non nulla di prenotazioni ordinate cronologicamente, senza alterare l'archivio.
     *
     * @param[in] filtro Criteri di filtraggio da applicare alle prenotazioni.
     *
     * @return Lista non nulla delle prenotazioni corrispondenti in ordine cronologico.
     *
     * @see FiltroPrenotazioni
     * @see FiltroPrenotazioni#verifica()
     * @see Prenotazione
     */
    public List<Prenotazione> elenca(FiltroPrenotazioni filtro) {
        // I criteri attivi sono valutati in AND da FiltroPrenotazioni (FI5.2a-FI5.2i).
        List<Prenotazione> trovate = gestoreArchivio.getArchivio().selezionaPrenotazioni(filtro);
        // Ordinamento cronologico per data e ora di inizio (FI5.1a, UC14 passo 7).
        Collections.sort(trovate, Prenotazione.ORDINE_CRONOLOGICO);
        return trovate;
    }

    /**
     * @brief Inserisce una prenotazione singola (UC12).
     *
     * Valida i dati inseriti, verifica l'assenza di sovrapposizioni per aula e
     * docente, salva la prenotazione in archivio e richiede l'invio dell'e-mail
     * di conferma al docente responsabile.
     *
     * @pre `dati != null && !dati.isRicorrente()`
     * @post Se l'operazione riesce, la prenotazione e' registrata e salvata in archivio ed e' stata richiesta l'e-mail di conferma.
     * @post Se viene sollevata un'eccezione l'archivio in memoria e' invariato e nessuna e-mail e' richiesta.
     *
     * @param[in] dati Dati della prenotazione singola da registrare.
     *
     * @return Esito dell'operazione comprensivo dello stato di salvataggio e invio notifica.
     * @throws ValidazioneException Se i dati non sono validi (campi mancanti, orario fuori fascia, data passata o non didattica).
     * @throws ConflittiException Se l'aula o il docente sono gia' impegnati nella fascia oraria indicata.
     * @throws ErrorePersistenzaException Se il salvataggio dell'archivio su file fallisce.
     *
     * @see DatiPrenotazione
     * @see EsitoOperazione
     * @see ValidazioneException
     * @see ConflittiException
     * @see ErrorePersistenzaException
     */
    public EsitoOperazione inserisciSingola(DatiPrenotazione dati)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Validazione dei campi e del calendario prima di toccare l'archivio (FI3.2a-FI3.2d).
        verificaDatiSingola(dati);

        // Controllo delle sovrapposizioni e registrazione nella stessa modifica (FI3.4a, FI3.4b, FI3.5a).
        Prenotazione registrata = gestoreArchivio.esegui(archivio -> {
            List<Conflitto> conflitti = verificatore.trovaConflitti(dati, archivio,
                    new ArrayList<Prenotazione>());
            if (!conflitti.isEmpty()) {
                throw new ConflittiException(conflitti);
            }
            // Il codice univoco e' generato solo per la prenotazione validata (FI3.5a).
            Prenotazione nuova = new Prenotazione(archivio.generaCodicePrenotazione(), dati.getAula(),
                    dati.getDocente(), dati.getTipoAttivita(), dati.getDenominazioneAttivita(),
                    dati.getFasciaOraria(), null);
            archivio.aggiungiPrenotazione(nuova);
            return nuova;
        });

        // E-mail di conferma solo dopo il salvataggio riuscito (FI3.6a, UC12 passo 9).
        EsitoNotifica esitoNotifica = notifica(TipoEventoNotifica.NUOVA_PRENOTAZIONE,
                Collections.singletonList(registrata));
        return new EsitoOperazione(MESSAGGIO_INSERITA, gestoreArchivio.getUltimoSalvataggio(),
                new ArrayList<>(), esitoNotifica);
    }

    /**
     * @brief Inserisce una serie di prenotazioni ricorrenti (UC13).
     *
     * Genera le occorrenze settimanali escludendo i giorni non didattici e
     * verifica il limite massimo e la soglia di conflitti ammessi. Le date
     * in conflitto entro la soglia vengono saltate e riportate nell'esito;
     * se la serie non e' ammissibile (vedi PianoSerie#isValido) o i dati non
     * sono validi, l'intero inserimento viene rifiutato.
     *
     * I motivi di rifiuto sono controllati nell'ordine di UC13: nessuna
     * occorrenza generata (flusso 9a), piu' di 30 occorrenze (flusso 10a),
     * conflitti oltre il 20% (flusso 12b).
     *
     * @pre `dati != null && dati.isRicorrente()`
     * @post Se l'operazione riesce, le occorrenze prive di conflitti sono salvate con un codice di serie comune ed e' richiesta un'unica e-mail riepilogativa.
     * @post Se viene sollevata un'eccezione l'archivio in memoria e' invariato e nessuna e-mail e' richiesta.
     *
     * @param[in] dati Dati della serie ricorrente da registrare.
     *
     * @return Esito dell'operazione, comprensivo delle eventuali date saltate per conflitto.
     * @throws ValidazioneException Se i dati della prenotazione o della ricorrenza non sono validi.
     * @throws OperazioneRifiutataException Se la serie non e' ammissibile (nessuna data valida, oltre 30 occorrenze o conflitti oltre la soglia).
     * @throws ErrorePersistenzaException Se il salvataggio dell'archivio su file fallisce.
     * @throws ConflittiException Se le date in conflitto superano il 20% delle occorrenze future valide (FI7.3a); l'eccezione contiene
     * l'elenco dei conflitti da mostrare al Segretario
     * 
     * @see DatiPrenotazione
     * @see PianoSerie#isValido()
     * @see EsitoOperazione
     * @see OperazioneRifiutataException
     * @see ErrorePersistenzaException
     */
    public EsitoOperazione inserisciRicorrente(DatiPrenotazione dati)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Validazione dei campi e della data di termine (FI3.2a-FI3.2c, FI3.3a, FI3.3b).
        // I giorni non didattici non sono un errore: il pianificatore li salta (FI3.3c).
        verificaDati(dati);

        // Generazione, controllo di ammissibilita' e registrazione nella stessa modifica (FI3.4c-FI3.5b).
        PianoSerie piano = gestoreArchivio.esegui(archivio -> {
            PianoSerie generato = pianificatore.generaOccorrenze(dati, archivio,
                    new ArrayList<Prenotazione>());
            verificaPiano(generato, MESSAGGIO_NESSUNA_OCCORRENZA);
            // Solo le occorrenze libere sono registrate; le date in conflitto (<= 20%) sono saltate (FI3.4e).
            for (Prenotazione occorrenza : generato.getOccorrenzeValide()) {
                archivio.aggiungiPrenotazione(occorrenza);
            }
            return generato;
        });

        // Un'unica e-mail riepilogativa per l'intera serie (FI3.6a, UC13 passo 14).
        EsitoNotifica esitoNotifica = notifica(TipoEventoNotifica.SERIE_RICORRENTE,
                piano.getOccorrenzeValide());
        // Le date saltate sono riportate nell'esito con il tipo di sovrapposizione (UC13 flusso 12a).
        return new EsitoOperazione(messaggioSerie("Serie ricorrente salvata correttamente", piano),
                gestoreArchivio.getUltimoSalvataggio(), piano.getConflitti(), esitoNotifica);
    }

    /**
     * @brief Modifica una singola occorrenza futura di una prenotazione (UC18).
     *
     * Aggiorna tipo, denominazione, data e fascia oraria della prenotazione
     * mantenendo invariata l'aula, verifica l'assenza di sovrapposizioni,
     * salva l'archivio e richiede l'e-mail di aggiornamento al docente.
     *
     * Anche il docente responsabile resta invariato (FI7.2b): aula e
     * docente presenti in `dati` sono ignorati e si usano quelli della
     * prenotazione. Nella verifica dei conflitti la prenotazione stessa e'
     * esclusa (FI7.3a); la nuova data non puo' cadere in un giorno festivo o
     * di sospensione didattica (FI7.3b).
     *
     * @pre `prenotazione != null && dati != null`.
     * @post L'aula della prenotazione resta invariata; se l'operazione riesce, i dati sono aggiornati in archivio ed e' stata richiesta l'e-mail di conferma.
     * @post Il codice della prenotazione e la serie di appartenenza restano invariati.
     * @post Se viene sollevata un'eccezione l'archivio in memoria e' invariato e nessuna e-mail e' richiesta.
     *
     * @param[in] prenotazione La prenotazione futura da modificare.
     * @param[in] dati I nuovi dati da applicare alla prenotazione.
     *
     * @return L'esito dell'operazione comprensivo dello stato di salvataggio e invio notifica.
     *
     * @throws ValidazioneException Se i nuovi dati non sono validi o la prenotazione non e' futura.
     * @throws ConflittiException Se la nuova fascia oraria genera sovrapposizioni per aula o docente.
     * @throws ErrorePersistenzaException Se il salvataggio dell'archivio su file fallisce.
     * @throws OperazioneRifiutataException Se la prenotazione non e' presente in archivio.
     *
     * @see Prenotazione
     * @see Prenotazione#isFutura(LocalDateTime)
     * @see DatiPrenotazione
     * @see EsitoOperazione
     * @see ValidazioneException
     * @see ConflittiException
     * @see ErrorePersistenzaException
     */
    public EsitoOperazione modificaOccorrenza(Prenotazione prenotazione, DatiPrenotazione dati)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Solo una prenotazione non ancora iniziata puo' essere modificata (FI7.1b, UC18 passo 2).
        if (!prenotazione.isFutura(LocalDateTime.now())) {
            ErroriValidazione errori = new ErroriValidazione();
            errori.aggiungi(DatiPrenotazione.CAMPO_DATA, MESSAGGIO_NON_FUTURA_MODIFICA);
            throw new ValidazioneException(errori);
        }

        // Aula e docente restano quelli della prenotazione; cambiano tipo, denominazione e fascia (FI7.2b).
        DatiPrenotazione nuoviDati = new DatiPrenotazione(prenotazione.getDocente(), prenotazione.getAula(),
                dati.getDenominazioneAttivita(), dati.getTipoAttivita(), dati.getFasciaOraria(), false, null);
        verificaDatiSingola(nuoviDati);

        // Controllo delle sovrapposizioni e aggiornamento nella stessa modifica (FI7.3a).
        Prenotazione aggiornata = gestoreArchivio.esegui(archivio -> {
            Prenotazione registrata = cercaRegistrata(archivio, prenotazione);
            // La prenotazione in modifica e' esclusa dal controllo, altrimenti sarebbe in conflitto con se stessa.
            List<Conflitto> conflitti = verificatore.trovaConflitti(nuoviDati, archivio,
                    Collections.singletonList(registrata));
            if (!conflitti.isEmpty()) {
                throw new ConflittiException(conflitti);
            }
            registrata.aggiornaDati(nuoviDati.getTipoAttivita(), nuoviDati.getDenominazioneAttivita(),
                    nuoviDati.getFasciaOraria());
            return registrata;
        });

        // E-mail di conferma dell'aggiornamento dopo il salvataggio riuscito (FI7.4a).
        EsitoNotifica esitoNotifica = notifica(TipoEventoNotifica.MODIFICA_PRENOTAZIONE,
                Collections.singletonList(aggiornata));
        return new EsitoOperazione(MESSAGGIO_MODIFICATA, gestoreArchivio.getUltimoSalvataggio(),
                new ArrayList<>(), esitoNotifica);
    }

    /**
     * @brief Modifica tutte le occorrenze future di una serie ricorrente (UC18).
     *
     * Aggiorna le occorrenze future della serie escludendo i giorni non
     * didattici, verifica il limite di 30 occorrenze e la soglia massima del
     * 20% di conflitti, salva l'archivio e richiede un'unica e-mail riepilogativa.
     *
     * Le occorrenze future sono ricalcolate (UC18 passo 8): quelle attuali
     * sono sostituite dalle nuove occorrenze prive di conflitti, generate
     * dalla fascia di `dati` (prima occorrenza) fino alla data di termine.
     * La data di termine e' quella di `dati` se `dati.isRicorrente()`,
     * altrimenti resta quella della serie. Aula e docente restano quelli
     * della serie (FI7.2b). Nella verifica dei conflitti sono escluse le
     * occorrenze future della serie stessa (FI7.3a). Le nuove occorrenze
     * mantengono il codice della serie, cosi' passate e future restano
     * collegate dallo stesso identificativo (FI3.5b).
     *
     * @pre `serie != null && dati != null`
     * @post Le occorrenze passate restano invariate; le occorrenze future prive di conflitti sono aggiornate in archivio ed e' richiesta un'unica e-mail riepilogativa.
     * @post Se viene sollevata un'eccezione l'archivio in memoria e' invariato e nessuna e-mail e' richiesta.
     *
     * @param[in] serie La serie ricorrente di cui modificare le occorrenze future.
     * @param[in] dati I nuovi dati da applicare alle occorrenze future.
     *
     * @return L'esito dell'operazione, comprensivo delle eventuali date saltate per conflitto.
     * @throws ValidazioneException Se i nuovi dati non sono validi.
     * @throws OperazioneRifiutataException Se non ci sono occorrenze future modificabili, si superano le 30 occorrenze o i conflitti oltrepassano il 20%.
     * @throws ErrorePersistenzaException Se il salvataggio dell'archivio su file fallisce.
     * @throws ConflittiException Se le date in conflitto superano il 20% delle occorrenze future valide (FI7.3a); l'eccezione contiene
     * l'elenco dei conflitti da mostrare al Segretario
     * 
     * @see SerieRicorrente
     * @see DatiPrenotazione
     * @see EsitoOperazione
     * @see OperazioneRifiutataException
     * @see ErrorePersistenzaException
     */
    public EsitoOperazione modificaSerieFutura(SerieRicorrente serie, DatiPrenotazione dati)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        LocalDateTime adesso = LocalDateTime.now();

        // Serve almeno un'occorrenza futura: da essa si ricavano aula e docente della serie.
        List<Prenotazione> futureAttuali = occorrenzeFuture(gestoreArchivio.getArchivio(), serie, adesso);
        if (futureAttuali.isEmpty()) {
            throw new OperazioneRifiutataException(MESSAGGIO_NESSUNA_FUTURA_MODIFICA);
        }
        Prenotazione riferimento = futureAttuali.get(0);
        LocalDate dataTermine = dati.isRicorrente() ? dati.getDataFineRicorrenza() : serie.getDataTermine();
        DatiPrenotazione nuoviDati = new DatiPrenotazione(riferimento.getDocente(), riferimento.getAula(),
                dati.getDenominazioneAttivita(), dati.getTipoAttivita(), dati.getFasciaOraria(),
                true, dataTermine);
        // Validazione: inizio non trascorso, orari 08:00-18:00, data di termine coerente (FI7.3b).
        verificaDati(nuoviDati);

        // Ricalcolo, controllo e sostituzione delle occorrenze future nella stessa modifica (FI7.3a, FI7.3b).
        PianoSerie piano = gestoreArchivio.esegui(archivio -> {
            List<Prenotazione> future = occorrenzeFuture(archivio, serie, adesso);
            if (future.isEmpty()) {
                throw new OperazioneRifiutataException(MESSAGGIO_NESSUNA_FUTURA_MODIFICA);
            }
            PianoSerie generato = pianificatore.generaOccorrenze(nuoviDati, archivio, future);
            verificaPiano(generato, MESSAGGIO_NESSUNA_OCCORRENZA);

            // Le occorrenze passate o gia' iniziate non vengono toccate (UC18 postcondizioni).
            archivio.rimuoviPrenotazioniFuture(p -> appartieneASerie(p, serie), adesso);
            // Le nuove occorrenze mantengono il codice della serie originale (FI3.5b).
            LocalDate primaData = nuoviDati.getFasciaOraria().getData();
            LocalDate dataInizio = primaData.isBefore(serie.getDataInizio()) ? primaData : serie.getDataInizio();
            SerieRicorrente serieAggiornata = new SerieRicorrente(serie.getCodice(), dataInizio, dataTermine);
            List<Prenotazione> registrate = new ArrayList<>();
            for (Prenotazione occorrenza : generato.getOccorrenzeValide()) {
                Prenotazione nuova = new Prenotazione(occorrenza.getCodice(), occorrenza.getAula(),
                        occorrenza.getDocente(), occorrenza.getTipo(), occorrenza.getDenominazione(),
                        occorrenza.getFascia(), serieAggiornata);
                archivio.aggiungiPrenotazione(nuova);
                registrate.add(nuova);
            }
            return new PianoSerie(registrate, generato.getConflitti(),
                    generato.getPercentualeConflitti(), generato.isValido());
        });

        // Un'unica e-mail riepilogativa delle occorrenze modificate (FI7.4a, UC18 passo 10).
        EsitoNotifica esitoNotifica = notifica(TipoEventoNotifica.MODIFICA_PRENOTAZIONE,
                piano.getOccorrenzeValide());
        // Le date non modificate sono riportate con il tipo di sovrapposizione (UC18 flusso 8a).
        return new EsitoOperazione(messaggioSerie("Serie ricorrente modificata correttamente", piano),
                gestoreArchivio.getUltimoSalvataggio(), piano.getConflitti(), esitoNotifica);
    }

    /**
     * @brief Cancella una singola prenotazione futura (UC15).
     *
     * Rimuove dall'archivio la prenotazione selezionata lasciando invariate
     * eventuali altre occorrenze della stessa serie, salva su file e richiede
     * l'e-mail di notifica al docente responsabile.
     *
     * Viene sollevata OperazioneRifiutataException anche se la prenotazione
     * non e' presente in archivio.
     *
     * @pre `prenotazione != null` 
     * @post La prenotazione e' rimossa dall'archivio salvato, eventuali altre occorrenze della serie restano intatte ed e' stata richiesta l'e-mail di notifica.
     * @post Se viene sollevata un'eccezione l'archivio in memoria e' invariato e nessuna e-mail e' richiesta.
     *
     * @param[in] prenotazione La prenotazione futura da cancellare.
     *
     * @return L'esito dell'operazione comprensivo dello stato di salvataggio e invio notifica.
     * @throws OperazioneRifiutataException Se la prenotazione e' gia' iniziata o passata.
     * @throws ErrorePersistenzaException Se il salvataggio dell'archivio su file fallisce.
     *
     * @see Prenotazione
     * @see Prenotazione#isFutura
     * @see EsitoOperazione
     * @see OperazioneRifiutataException
     * @see ErrorePersistenzaException
     */
    public EsitoOperazione cancellaSingola(Prenotazione prenotazione)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Un inizio precedente o uguale al momento corrente non e' cancellabile (FI4.1b).
        if (!prenotazione.isFutura(LocalDateTime.now())) {
            throw new OperazioneRifiutataException(MESSAGGIO_NON_FUTURA_CANCELLAZIONE);
        }

        // Rimozione della sola occorrenza selezionata: le altre della serie restano (FI4.1a).
        Prenotazione rimossa = gestoreArchivio.esegui(archivio -> {
            Prenotazione registrata = cercaRegistrata(archivio, prenotazione);
            archivio.rimuoviPrenotazione(registrata);
            return registrata;
        });

        // E-mail di notifica della cancellazione dopo il salvataggio riuscito (FI4.4a).
        EsitoNotifica esitoNotifica = notifica(TipoEventoNotifica.CANCELLAZIONE_PRENOTAZIONE,
                Collections.singletonList(rimossa));
        return new EsitoOperazione(MESSAGGIO_CANCELLATA, gestoreArchivio.getUltimoSalvataggio(),
                new ArrayList<>(), esitoNotifica);
    }

    /**
     * @brief Conta le occorrenze future di una serie ricorrente (UC16).
     *
     * Calcola quante occorrenze della serie hanno data e ora di inizio
     * successive al momento corrente, senza modificare l'archivio.
     *
     * L'appartenenza alla serie e' stabilita dal codice della serie (senza
     * distinzione tra maiuscole e minuscole).
     *
     * @pre `serie != null`
     * @post Restituisce un intero >= 0 senza alterare lo stato dell'archivio.
     *
     * @param[in] serie La serie ricorrente da esaminare.
     *
     * @return Il numero di occorrenze future della serie (0 se non ce ne sono).
     *
     * @see SerieRicorrente
     * @see cancellaSerieFutura(SerieRicorrente)
     */
    public int contaOccorrenzeFuture(SerieRicorrente serie) {
        // Stessa regola usata da cancellaSerieFutura, cosi' il numero mostrato coincide con quello eliminato (FI4.3).
        return occorrenzeFuture(gestoreArchivio.getArchivio(), serie, LocalDateTime.now()).size();
    }

    /**
     * @brief Cancella tutte le occorrenze future di una serie ricorrente (UC16).
     *
     * Rimuove dall'archivio le occorrenze della serie successive al momento
     * corrente, conserva quelle passate o gia' iniziate, salva su file e
     * richiede un'unica e-mail riepilogativa al docente responsabile.
     *
     * @pre `serie != null`
     * @post Le occorrenze passate restano nello storico; tutte le occorrenze future sono rimosse dall'archivio salvato ed e' stata richiesta un'unica e-mail riepilogativa.
     * @post Se viene sollevata un'eccezione l'archivio in memoria e' invariato e nessuna e-mail e' richiesta.
     *
     * @param[in] serie La serie ricorrente di cui cancellare le occorrenze future.
     *
     * @return L'esito dell'operazione; il numero di occorrenze eliminate e' 
     * riportato nel messaggio (vedi EsitoOperazione#getMessaggio).
     * 
     * @throws OperazioneRifiutataException Se la serie non contiene alcuna occorrenza futura da cancellare.
     * @throws ErrorePersistenzaException Se il salvataggio dell'archivio su file fallisce.
     *
     * @see SerieRicorrente
     * @see contaOccorrenzeFuture(SerieRicorrente)
     * @see EsitoOperazione
     * @see OperazioneRifiutataException
     * @see ErrorePersistenzaException
     */
    public EsitoOperazione cancellaSerieFutura(SerieRicorrente serie)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        LocalDateTime adesso = LocalDateTime.now();

        // Rimozione delle sole occorrenze con inizio successivo ad adesso (FI4.2a, FI4.2b).
        List<Prenotazione> rimosse = gestoreArchivio.esegui(archivio -> {
            List<Prenotazione> future = archivio.rimuoviPrenotazioniFuture(
                    p -> appartieneASerie(p, serie), adesso);
            if (future.isEmpty()) {
                // UC16 flusso 2a: nessuna modifica all'archivio e nessun salvataggio.
                throw new OperazioneRifiutataException(MESSAGGIO_NESSUNA_FUTURA_CANCELLAZIONE);
            }
            return future;
        });

        // Un'unica e-mail riepilogativa delle occorrenze cancellate (FI4.4a, UC16 passo 6).
        EsitoNotifica esitoNotifica = notifica(TipoEventoNotifica.CANCELLAZIONE_PRENOTAZIONE, rimosse);
        return new EsitoOperazione("Prenotazioni future cancellate correttamente: "
                + rimosse.size() + " occorrenze eliminate.",
                gestoreArchivio.getUltimoSalvataggio(), new ArrayList<>(), esitoNotifica);
    }

    /**
     * @brief Controlla i dati di una prenotazione e rifiuta quelli non validi.
     *
     * @pre dati != null
     * @post Se non viene sollevata eccezione, dati.verifica() non ha rilevato errori.
     *
     * @param[in] dati I dati da controllare.
     * @throws ValidazioneException Se DatiPrenotazione#verifica rileva errori.
     */
    private static void verificaDati(DatiPrenotazione dati) throws ValidazioneException {
        ErroriValidazione errori = dati.verifica();
        if (!errori.isVuoto()) {
            throw new ValidazioneException(errori);
        }
    }

    /**
     * @brief Controlla i dati di una prenotazione singola, compreso il
     *        calendario accademico.
     *
     * Oltre a DatiPrenotazione#verifica, rifiuta una data che ricade in un
     * giorno festivo o di sospensione didattica (FI3.2d, FI7.3b), con
     * l'errore sul campo DatiPrenotazione#CAMPO_DATA.
     *
     * @pre dati != null
     * @post Lo stato del servizio e dell'archivio rimane invariato.
     *
     * @param[in] dati I dati da controllare.
     * @throws ValidazioneException Se i dati non sono validi o la data non e' didattica.
     */
    private void verificaDatiSingola(DatiPrenotazione dati) throws ValidazioneException {
        ErroriValidazione errori = dati.verifica();
        FasciaOraria fascia = dati.getFasciaOraria();
        if (fascia != null && fascia.getData() != null && calendario.isNonDidattico(fascia.getData())) {
            // aggiungi non sovrascrive un errore gia' presente sulla data.
            errori.aggiungi(DatiPrenotazione.CAMPO_DATA, MESSAGGIO_GIORNO_NON_DIDATTICO);
        }
        if (!errori.isVuoto()) {
            throw new ValidazioneException(errori);
        }
    }

    /**
     * @brief Rifiuta un piano di serie non ammissibile, con il motivo
     *        nell'ordine dei controlli di UC13 e UC18.
     *
     * Le occorrenze generate sono le valide piu' le date in conflitto
     * (ogni data conta una volta, anche con due conflitti).
     *
     * @pre piano != null
     * @post Se non viene sollevata eccezione, piano.isValido() e' true.
     *
     * @param[in] piano Il piano generato da PianificatoreSerie.
     * @param[in] messaggioNessuna Messaggio da usare se non e' stata generata alcuna occorrenza.
     * @throws OperazioneRifiutataException Se nessuna occorrenza e' generata o se ne generano piu' di 30.
     * @throws ConflittiException Se le date in conflitto superano il 20% (FI3.4d, FI7.3a).
     */
    private static void verificaPiano(PianoSerie piano, String messaggioNessuna)
            throws OperazioneRifiutataException {
        if (piano.isValido()) {
            return;
        }
        Set<LocalDate> dateInConflitto = new HashSet<>();
        for (Conflitto conflitto : piano.getConflitti()) {
            dateInConflitto.add(conflitto.getData());
        }
        int generate = piano.getOccorrenzeValide().size() + dateInConflitto.size();
        if (generate == 0) {
            // UC13 flusso 9a: tutte le date sono festive o di sospensione.
            throw new OperazioneRifiutataException(messaggioNessuna);
        }
        if (generate > PianificatoreSerie.MAX_OCCORRENZE) {
            // UC13 flusso 10a, UC18 flusso 8c.
            throw new OperazioneRifiutataException(MESSAGGIO_TROPPE_OCCORRENZE);
        }
        // UC13 flusso 12b, UC18 flusso 8b: si mostra l'elenco delle date in conflitto.
        throw new ConflittiException(piano.getConflitti());
    }

    /**
     * @brief Cerca in archivio la prenotazione con lo stesso codice di quella indicata.
     *
     * @pre archivio != null && prenotazione != null
     * @post Lo stato dell'archivio rimane invariato.
     *
     * @param[in] archivio L'archivio in cui cercare.
     * @param[in] prenotazione La prenotazione selezionata dall'interfaccia.
     * @return La prenotazione registrata in archivio.
     * @throws OperazioneRifiutataException Se nessuna prenotazione ha quel codice.
     */
    private static Prenotazione cercaRegistrata(Archivio archivio, Prenotazione prenotazione)
            throws OperazioneRifiutataException {
        return archivio.trovaPrenotazione(prenotazione.getCodice())
                .orElseThrow(() -> new OperazioneRifiutataException(MESSAGGIO_PRENOTAZIONE_ASSENTE));
    }

    /**
     * @brief Indica se una prenotazione appartiene alla serie indicata.
     *
     * @pre prenotazione != null && serie != null
     * @param[in] prenotazione La prenotazione da controllare.
     * @param[in] serie La serie di riferimento.
     * @return true se la prenotazione ha una serie con lo stesso codice
     *         (senza distinzione tra maiuscole e minuscole), false altrimenti.
     */
    private static boolean appartieneASerie(Prenotazione prenotazione, SerieRicorrente serie) {
        return prenotazione.getSerie() != null
                && prenotazione.getSerie().getCodice().equalsIgnoreCase(serie.getCodice());
    }

    /**
     * @brief Restituisce le occorrenze della serie non ancora iniziate.
     *
     * @pre archivio != null && serie != null && adesso != null
     * @post Lo stato dell'archivio rimane invariato.
     *
     * @param[in] archivio L'archivio da esaminare.
     * @param[in] serie La serie di riferimento.
     * @param[in] adesso L'istante rispetto a cui un'occorrenza e' futura.
     * @return Le occorrenze future della serie (lista eventualmente vuota).
     */
    private static List<Prenotazione> occorrenzeFuture(Archivio archivio, SerieRicorrente serie,
                                                       LocalDateTime adesso) {
        List<Prenotazione> future = new ArrayList<>();
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (appartieneASerie(p, serie) && p.isFutura(adesso)) {
                future.add(p);
            }
        }
        return future;
    }

    /**
     * @brief Richiede la notifica e-mail al docente responsabile delle prenotazioni indicate.
     *
     * @pre prenotazioni != null && !prenotazioni.isEmpty()
     * @param[in] tipo Il tipo di evento da notificare.
     * @param[in] prenotazioni Le prenotazioni coinvolte (una sola o le occorrenze di una serie).
     * @return L'esito dell'invio restituito da GestoreNotifiche.
     */
    private EsitoNotifica notifica(TipoEventoNotifica tipo, List<Prenotazione> prenotazioni) {
        Prenotazione prima = prenotazioni.get(0);
        // Docente e aula sono gli stessi per tutte le prenotazioni coinvolte.
        return gestoreNotifiche.generaERegistra(new EventoNotifiche(tipo, new ArrayList<>(prenotazioni),
                prima.getDocente(), prima.getAula()));
    }

    /**
     * @brief Compone il messaggio di esito di una serie con il numero di
     *        occorrenze registrate e di date saltate.
     *
     * @pre piano != null
     * @param[in] inizio La prima parte del messaggio.
     * @param[in] piano Il piano registrato.
     * @return Il messaggio da mostrare al Segretario (UC13 passo 15, UC18 flusso 8a).
     */
    private static String messaggioSerie(String inizio, PianoSerie piano) {
        Set<LocalDate> saltate = new HashSet<>();
        for (Conflitto conflitto : piano.getConflitti()) {
            saltate.add(conflitto.getData());
        }
        return inizio + ": " + piano.getOccorrenzeValide().size() + " occorrenze registrate, "
                + saltate.size() + " date saltate per conflitto.";
    }
}
