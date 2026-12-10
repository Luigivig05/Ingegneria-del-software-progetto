/**
 * @file ServizioAule.java
 * @brief Definizione della classe ServizioAule.
 * 
 * Modella il servizio di logica applicativa per la gestione dell'anagrafica
 * delle aule, coordinando la validazione dei dati, la persistenza tramite
 * GestoreArchivio e l'invio delle notifiche ai docenti tramite GestoreNotifiche.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import prenotazioneaule.modello.Archivio;
import prenotazioneaule.modello.Aula;
import prenotazioneaule.modello.CriteriRicercaAula;
import prenotazioneaule.modello.ErroriValidazione;
import prenotazioneaule.modello.Prenotazione;
import prenotazioneaule.persistenza.ErrorePersistenzaException;

/**
 * @brief Realizza i casi d'uso relativi all'anagrafica delle aule
 *        (UC2-UC6, FI1.1a-FI1.5d).
 * 
 * Gestisce consultazione, ricerca, inserimento, modifica ed eliminazione
 * delle aule: controlla la validità dei dati, verifica se ci sono prenotazioni
 * future tramite GestoreArchivio e avvisa i docenti interessati tramite
 * GestoreNotifiche in caso di variazioni o eliminazioni.
 * 
 * @see GestoreArchivio
 * @see GestoreNotifiche
 * @see Aula
 * @see CriteriRicercaAula
 * @see EsitoOperazione
 */
public class ServizioAule {
    /** Messaggio di conferma dell'inserimento (UC2). */
    private static final String MESSAGGIO_INSERITA = "Aula inserita correttamente.";
    /** Messaggio di conferma della modifica (UC3). */
    private static final String MESSAGGIO_MODIFICATA = "Aula modificata correttamente.";
    /** Messaggio di conferma dell'eliminazione (UC4). */
    private static final String MESSAGGIO_ELIMINATA = "Aula eliminata correttamente.";
    /** Rifiuto dell'inserimento con codice gia' presente (FI1.1b). */
    private static final String MESSAGGIO_CODICE_DUPLICATO =
            "Esiste gia' un'aula con questo codice identificativo.";
    /** Rifiuto della modifica o dell'eliminazione di un'aula non presente. */
    private static final String MESSAGGIO_AULA_ASSENTE = "L'aula indicata non e' presente in archivio.";

    // Collaboratori ricevuti dal costruttore (dipendenze di ServizioAule nel diagramma delle classi).
    private GestoreArchivio gestoreArchivio;
    private GestoreNotifiche gestoreNotifiche;

    /**
     * @brief Costruttore del servizio aule con gestore archivio e gestore notifiche.
     *
     * Inizializza il servizio collegandolo al gestore dell'archivio per
     * leggere e salvare i dati delle aule e al gestore delle notifiche per
     * avvisare i docenti.
     *
     * @param[in] gestoreArchivio Gestore dell'archivio dati. 
     * @param[in] gestoreNotifiche Gestore per l'invio delle notifiche.
     * @pre `gestoreArchivio != null && gestoreNotifiche != null`.
     * @post L'istanza è pronta all'uso con i due gestori configurati.
     */
    public ServizioAule(GestoreArchivio gestoreArchivio, GestoreNotifiche gestoreNotifiche) {
        this.gestoreArchivio = gestoreArchivio;
        this.gestoreNotifiche = gestoreNotifiche;
    }

    /**
     * @brief Restituisce l'elenco delle aule attive, ordinato per nome.
     *
     * Recupera da GestoreArchivio tutte le aule attualmente attive nel
     * sistema e le ordina alfabeticamente per nome.
     *
     * @return Lista delle aule attive ordinate per nome.
     * @post L'archivio delle aule resta invariato.
     * @post La lista restituita e' nuova: il chiamante puo' modificarla senza
     *       alterare l'archivio.
     */
    public List<Aula> elenco() {
        // Copia dell'elenco: l'archivio restituisce una lista in sola lettura e non va riordinato.
        List<Aula> aule = new ArrayList<>(gestoreArchivio.getArchivio().getAule());
        Collections.sort(aule, Aula.ORDINE_PER_NOME);
        return aule;
    }

    /**
     * @brief Cerca le aule attive che soddisfano i criteri indicati.
     *
     * Filtra le aule presenti in GestoreArchivio in base ai parametri
     * specificati e ordina i risultati per nome.
     *
     * @param[in] criteri Criteri di filtro per la ricerca delle aule.
     * @return Lista delle aule trovate, ordinate per nome.
     * @pre `criteri != null`.
     * @post L'archivio delle aule resta invariato.
     * @post La lista contiene le sole aule attive per cui
     *       CriteriRicercaAula#soddisfattoDa restituisce true; e' nuova e
     *       ordinata per nome (Aula#ORDINE_PER_NOME).
     */
    public List<Aula> cerca(CriteriRicercaAula criteri) {
        List<Aula> trovate = new ArrayList<>();
        for (Aula aula : gestoreArchivio.getArchivio().getAule()) {
            // I criteri attivi sono valutati in AND da CriteriRicercaAula (FI1.5d).
            if (criteri.soddisfattoDa(aula)) {
                trovate.add(aula);
            }
        }
        Collections.sort(trovate, Aula.ORDINE_PER_NOME);
        return trovate;
    }

    /**
     * @brief Indica se la modifica della capienza richiede conferma preventiva.
     *
     * Controlla se la nuova capienza è inferiore a quella attuale e se
     * l'aula ha già prenotazioni future registrate in GestoreArchivio.
     *
     * @param[in] aula Aula oggetto della modifica.
     * @param[in] nuovaCapienza Nuova capienza proposta per l'aula.
     * @return `true` se la capienza viene ridotta e l'aula ha prenotazioni future,
     *         `false` altrimenti.
     * @pre `aula != null`.
     * @post Lo stato dell'aula e dell'archivio resta invariato.
     *
     * La capienza attuale e' quella dell'aula registrata in archivio con lo
     * stesso codice (se presente); una capienza uguale non e' una riduzione.
     */
    public boolean richiedeConfermaRiduzioneCapienza(Aula aula, int nuovaCapienza) {
        // Capienza attuale: quella registrata in archivio, se l'aula e' presente.
        int capienzaAttuale = gestoreArchivio.getArchivio().trovaAula(aula.getCodice())
                .map(Aula::getCapienza).orElse(aula.getCapienza());
        // Serve conferma solo se si riduce e ci sono docenti da avvisare (UC3 flusso 5a).
        return nuovaCapienza < capienzaAttuale && contaPrenotazioniFuture(aula) > 0;
    }

    /**
     * @brief Inserisce una nuova aula nell'anagrafica (UC2).
     *
     * Controlla che i dati dell'aula siano validi e che il codice non sia
     * già presente in GestoreArchivio, quindi aggiunge l'aula e salva
     * l'archivio su file.
     *
     * @param[in] aula Aula da inserire nell'anagrafica.
     * @return Esito dell'operazione di inserimento.
     * @throws ValidazioneException Se i dati dell'aula non sono validi.
     * @throws OperazioneRifiutataException Se il codice dell'aula è già presente in archivio.
     * @throws ErrorePersistenzaException Se il salvataggio su file fallisce.
     * @pre `aula != null`.
     * @post L'aula è presente nell'archivio ed è salvata su file.
     * @post L'esito restituito contiene il messaggio di conferma, l'esito
     *       riuscito del salvataggio, nessun conflitto e nessun esito di
     *       notifica (l'inserimento di un'aula non prevede e-mail, UC2).
     *
     * La validazione (Aula#verificaDati) precede qualsiasi modifica; il
     * controllo di univocita' del codice (senza distinzione tra maiuscole e
     * minuscole) e l'inserimento avvengono nella stessa ModificaArchivio.
     */
    public EsitoOperazione inserisci(Aula aula)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Validazione dei campi prima di toccare l'archivio (FI1.1a, FI1.1c, FI1.1d).
        verificaDati(aula);

        // Controllo di univocita' e inserimento nella stessa modifica (FI1.1b): si salva solo se riesce.
        gestoreArchivio.esegui(archivio -> {
            if (archivio.trovaAula(aula.getCodice()).isPresent()) {
                throw new OperazioneRifiutataException(MESSAGGIO_CODICE_DUPLICATO);
            }
            archivio.aggiungiAula(aula);
            return aula;
        });

        // L'inserimento di un'aula non prevede notifiche e-mail (UC2).
        return new EsitoOperazione(MESSAGGIO_INSERITA, gestoreArchivio.getUltimoSalvataggio(),
                new ArrayList<>(), null);
    }

    /**
     * @brief Modifica i dati di un'aula esistente.
     *
     * Aggiorna i dati dell'aula in GestoreArchivio lasciando invariato il
     * codice identificativo; se la capienza viene ridotta, avvisa tramite
     * GestoreNotifiche i docenti che hanno prenotazioni future nell'aula.
     *
     * @param[in] aula Aula con i dati aggiornati.
     * @return Esito dell'operazione di modifica.
     * @throws OperazioneRifiutataException Se i dati non sono validi o l'aula non è modificabile.
     * @throws ErrorePersistenzaException Se il salvataggio su file fallisce.
     * @pre `aula != null`.
     * @post I dati dell'aula sono aggiornati in archivio e salvati su file;
     *       il codice dell'aula resta invariato.
     * @post Se la capienza e' stata ridotta e l'aula ha prenotazioni future,
     *       viene generato l'evento RIDUZIONE_CAPIENZA (aula aggiornata e sue
     *       prenotazioni future) e il suo esito e' riportato in
     *       EsitoOperazione#getEsitoNotifica; altrimenti l'esito di notifica
     *       e' null.
     *
     * L'aula da modificare e' individuata in archivio tramite il codice di
     * `aula` e aggiornata con Aula#aggiornaDati. I dati sono validati con
     * Aula#verificaDati prima di qualsiasi modifica (ValidazioneException);
     * se nessuna aula ha quel codice l'operazione e' rifiutata con
     * OperazioneRifiutataException. La conferma della riduzione di capienza
     * spetta all'interfaccia (vedi #richiedeConfermaRiduzioneCapienza).
     */
    public EsitoOperazione modifica(Aula aula)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        verificaDati(aula);
        LocalDateTime adesso = LocalDateTime.now();

        // Aggiornamento dei dati e raccolta delle prenotazioni da avvisare nella stessa modifica.
        List<Prenotazione> daAvvisare = gestoreArchivio.esegui(archivio -> {
            Aula registrata = cercaRegistrata(archivio, aula);
            boolean riduzione = aula.getCapienza() < registrata.getCapienza();
            // Il codice non cambia: aggiornaDati modifica solo nome, edificio, piano e capienza (FI1.2a).
            registrata.aggiornaDati(aula.getNome(), aula.getEdificio(), aula.getPiano(), aula.getCapienza());
            return riduzione ? prenotazioniFuture(archivio, registrata, adesso) : new ArrayList<Prenotazione>();
        });

        // Notifica solo dopo il salvataggio riuscito e solo se ci sono docenti coinvolti (UC17, FI1.2b).
        EsitoNotifica esitoNotifica = null;
        if (!daAvvisare.isEmpty()) {
            Aula aggiornata = gestoreArchivio.getArchivio().trovaAula(aula.getCodice()).get();
            esitoNotifica = gestoreNotifiche.generaERegistra(
                    new EventoNotifiche(TipoEventoNotifica.RIDUZIONE_CAPIENZA, daAvvisare, null, aggiornata));
        }
        return new EsitoOperazione(MESSAGGIO_MODIFICATA, gestoreArchivio.getUltimoSalvataggio(),
                new ArrayList<>(), esitoNotifica);
    }

    /**
     * @brief Conta le prenotazioni future associate a un'aula.
     *
     * Verifica su GestoreArchivio quante prenotazioni successive al momento
     * corrente risultano attive per l'aula indicata.
     *
     * @param[in] aula Aula di cui contare le prenotazioni future.
     * @return Numero di prenotazioni future dell'aula.
     * @pre `aula != null`.
     * @post Lo stato dell'archivio resta invariato.
     *
     * Una prenotazione e' futura se non e' ancora iniziata
     * (Prenotazione#isFutura rispetto al momento corrente); l'aula e'
     * confrontata tramite il codice.
     */
    public int contaPrenotazioniFuture(Aula aula) {
        // Stessa regola usata per le notifiche di riduzione della capienza.
        return prenotazioniFuture(gestoreArchivio.getArchivio(), aula, LocalDateTime.now()).size();
    }

    /**
     * @brief Elimina un'aula dall'anagrafica attiva.
     *
     * Disattiva l'aula in GestoreArchivio, annulla le prenotazioni future
     * collegate, avvisa tramite GestoreNotifiche i docenti coinvolti e salva
     * le modifiche su file.
     *
     * @param[in] aula Aula da eliminare.
     * @return Esito dell'operazione di eliminazione.
     * @throws OperazioneRifiutataException Se l'operazione non può essere eseguita.
     * @throws ErrorePersistenzaException Se il salvataggio su file fallisce.
     * @pre `aula != null`.
     * @post L'aula non è più attiva in archivio e le prenotazioni future sono
     *       rimosse; le prenotazioni passate restano nello storico.
     * @post Se sono state rimosse prenotazioni future, viene generato
     *       l'evento CANCELLAZIONE_AULA (aula e prenotazioni rimosse) e il suo
     *       esito e' riportato in EsitoOperazione#getEsitoNotifica; altrimenti
     *       l'esito di notifica e' null (UC4 flusso 8a).
     *
     * Se nessuna aula ha il codice di `aula` l'operazione e' rifiutata con
     * OperazioneRifiutataException. Rimozione dell'aula e delle prenotazioni
     * future avvengono nella stessa ModificaArchivio.
     */
    public EsitoOperazione elimina(Aula aula)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        LocalDateTime adesso = LocalDateTime.now();

        // Rimozione dell'aula e delle sue prenotazioni future nella stessa modifica (FI1.3b).
        List<Prenotazione> rimosse = gestoreArchivio.esegui(archivio -> {
            cercaRegistrata(archivio, aula);
            // Le prenotazioni passate o gia' iniziate restano nello storico (ED4.1).
            List<Prenotazione> future = archivio.rimuoviPrenotazioniFuture(
                    p -> p.getAula().haCodice(aula.getCodice()), adesso);
            archivio.rimuoviAula(aula);
            return future;
        });

        // Notifica ai docenti delle prenotazioni annullate, solo se ce ne sono (FI1.3c, UC4 flusso 8a).
        EsitoNotifica esitoNotifica = null;
        if (!rimosse.isEmpty()) {
            esitoNotifica = gestoreNotifiche.generaERegistra(
                    new EventoNotifiche(TipoEventoNotifica.CANCELLAZIONE_AULA, rimosse, null, aula));
        }
        return new EsitoOperazione(MESSAGGIO_ELIMINATA, gestoreArchivio.getUltimoSalvataggio(),
                new ArrayList<>(), esitoNotifica);
    }

    /**
     * @brief Valida i dati di un'aula e, se non sono validi, rifiuta
     *        l'operazione.
     *
     * @pre aula != null
     * @post Lo stato del sistema rimane invariato.
     *
     * @param[in] aula L'aula da validare.
     * @throws ValidazioneException Se Aula#verificaDati rileva errori.
     */
    private static void verificaDati(Aula aula) throws ValidazioneException {
        ErroriValidazione errori = Aula.verificaDati(aula.getCodice(), aula.getNome(),
                aula.getEdificio(), aula.getPiano(), aula.getCapienza());
        if (!errori.isVuoto()) {
            throw new ValidazioneException(errori);
        }
    }

    /**
     * @brief Restituisce l'aula registrata in archivio con lo stesso codice.
     *
     * @pre archivio != null && aula != null
     * @post Lo stato dell'archivio resta invariato.
     *
     * @param[in] archivio Archivio in cui cercare.
     * @param[in] aula Aula di cui cercare il codice.
     * @return L'aula registrata.
     * @throws OperazioneRifiutataException Se nessuna aula ha quel codice.
     */
    private static Aula cercaRegistrata(Archivio archivio, Aula aula) throws OperazioneRifiutataException {
        return archivio.trovaAula(aula.getCodice())
                .orElseThrow(() -> new OperazioneRifiutataException(MESSAGGIO_AULA_ASSENTE));
    }

    /**
     * @brief Restituisce le prenotazioni future di un'aula.
     *
     * @pre archivio, aula e adesso non sono null.
     * @post Lo stato dell'archivio resta invariato.
     *
     * @param[in] archivio Archivio da consultare.
     * @param[in] aula Aula (confrontata per codice).
     * @param[in] adesso Istante di riferimento.
     * @return Le prenotazioni dell'aula non ancora iniziate, in una lista nuova.
     */
    private static List<Prenotazione> prenotazioniFuture(Archivio archivio, Aula aula, LocalDateTime adesso) {
        List<Prenotazione> future = new ArrayList<>();
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (p.getAula().haCodice(aula.getCodice()) && p.isFutura(adesso)) {
                future.add(p);
            }
        }
        return future;
    }
}
