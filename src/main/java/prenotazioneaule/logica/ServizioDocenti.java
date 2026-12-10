/**
 * @file ServizioDocenti.java
 * @brief Definizione della classe ServizioDocenti.
 * 
 * Modella la logica di gestione dell'anagrafica dei docenti, occupandosi
 * della validazione dei dati, dell'aggiornamento dell'archivio tramite
 * GestoreArchivio e dell'invio delle notifiche tramite GestoreNotifiche.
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
import prenotazioneaule.modello.CriteriRicercaDocente;
import prenotazioneaule.modello.Docente;
import prenotazioneaule.modello.ErroriValidazione;
import prenotazioneaule.modello.Prenotazione;
import prenotazioneaule.persistenza.ErrorePersistenzaException;

/**
 * @brief Realizza i casi d'uso relativi all'anagrafica dei docenti
 *        (UC7-UC11, FI2.1a-FI2.5c).
 *
 * Gestisce consultazione, ricerca, registrazione, modifica ed eliminazione
 * dei docenti: controlla la validità dei dati, verifica l'unicità dell'indirizzo
 * e-mail e le prenotazioni future tramite GestoreArchivio e invia le relative
 * comunicazioni tramite GestoreNotifiche.
 *
 * @see GestoreArchivio
 * @see GestoreNotifiche
 * @see Docente
 * @see CriteriRicercaDocente
 * @see EsitoOperazione
 */
public class ServizioDocenti {
    /** Messaggio di conferma della registrazione (UC7). */
    private static final String MESSAGGIO_INSERITO = "Docente registrato correttamente.";
    /** Messaggio di conferma della modifica (UC8). */
    private static final String MESSAGGIO_MODIFICATO = "Docente modificato correttamente.";
    /** Messaggio di conferma dell'eliminazione (UC9). */
    private static final String MESSAGGIO_ELIMINATO = "Docente eliminato correttamente.";
    /** Rifiuto della registrazione con e-mail gia' presente (FI2.1b). */
    private static final String MESSAGGIO_EMAIL_DUPLICATA =
            "Esiste gia' un docente con questo indirizzo e-mail.";
    /** Rifiuto della modifica o dell'eliminazione di un docente non presente. */
    private static final String MESSAGGIO_DOCENTE_ASSENTE = "Il docente indicato non e' presente in archivio.";

    // Collaboratori ricevuti dal costruttore (dipendenze di ServizioDocenti nel diagramma delle classi).
    private GestoreArchivio gestoreArchivio;
    private GestoreNotifiche gestoreNotifiche;

    /**
     * @brief Costruttore della classe ServizioDocenti.
     *
     * Inizializza il servizio collegandolo al gestore dell'archivio per
     * consultare e salvare i dati dei docenti e al gestore delle notifiche
     * per inviare le comunicazioni previste.
     *
     * @param[in] gestoreArchivio Gestore dell'archivio dati.
     * @param[in] gestoreNotifiche Gestore per l'invio delle notifiche.
     * @pre `gestoreArchivio != null && gestoreNotifiche != null`.
     * @post L'istanza è pronta all'uso con i due gestori configurati.
     */
    public ServizioDocenti(GestoreArchivio gestoreArchivio, GestoreNotifiche gestoreNotifiche) {
        this.gestoreArchivio = gestoreArchivio;
        this.gestoreNotifiche = gestoreNotifiche;
    }

    /**
     * @brief Restituisce l'elenco dei docenti attivi, ordinato per cognome e nome.
     *
     * Recupera da GestoreArchivio tutti i docenti attualmente attivi nel
     * sistema e li ordina alfabeticamente per cognome e nome.
     *
     * @return Lista dei docenti attivi ordinati per cognome e nome.
     * @post L'archivio dei docenti resta invariato.
     * @post La lista restituita e' nuova: il chiamante puo' modificarla senza
     *       alterare l'archivio. L'ordine e' Docente#ORDINE_COGNOME_NOME.
     */
    public List<Docente> elenco() {
        // Copia dell'elenco: l'archivio restituisce una lista in sola lettura e non va riordinato.
        List<Docente> docenti = new ArrayList<>(gestoreArchivio.getArchivio().getDocenti());
        Collections.sort(docenti, Docente.ORDINE_COGNOME_NOME);
        return docenti;
    }

    /**
     * @brief Cerca i docenti attivi che soddisfano i criteri indicati.
     *
     * Filtra i docenti presenti in GestoreArchivio in base ai parametri
     * specificati e restituisce i risultati ordinati.
     *
     * @param[in] criteri Criteri di filtro per la ricerca dei docenti.
     * @return Lista dei docenti trovati.
     * @pre `criteri != null`.
     * @post L'archivio dei docenti resta invariato.
     * @post La lista contiene i soli docenti attivi per cui
     *       CriteriRicercaDocente#soddisfattoDa restituisce true; e' nuova e
     *       ordinata per cognome e nome (Docente#ORDINE_COGNOME_NOME).
     */
    public List<Docente> cerca(CriteriRicercaDocente criteri) {
        List<Docente> trovati = new ArrayList<>();
        for (Docente docente : gestoreArchivio.getArchivio().getDocenti()) {
            // I criteri attivi sono valutati in AND da CriteriRicercaDocente (FI2.5c).
            if (criteri.soddisfattoDa(docente)) {
                trovati.add(docente);
            }
        }
        // Stesso ordinamento dell'elenco completo (FI2.4).
        Collections.sort(trovati, Docente.ORDINE_COGNOME_NOME);
        return trovati;
    }

    /**
     * @brief Registra un nuovo docente nell'anagrafica (UC7).
     *
     * Controlla che i dati del docente siano validi e che l'indirizzo e-mail
     * non sia già presente in GestoreArchivio, salva il nuovo docente su file
     * e invia la notifica di avvenuta registrazione tramite GestoreNotifiche.
     *
     * @param[in] docente Docente da registrare nell'anagrafica.
     * @return Esito dell'operazione, comprensivo dell'esito della notifica.
     * @throws ValidazioneException Se i dati del docente non sono validi.
     * @throws OperazioneRifiutataException Se l'e-mail è già registrata in archivio.
     * @throws ErrorePersistenzaException Se il salvataggio su file fallisce.
     * @pre `docente != null`.
     * @post Il docente è presente nell'archivio ed è salvato su file.
     * @post Dopo il salvataggio viene generato l'evento REGISTRAZIONE_DOCENTE
     *       (docente registrato, nessuna prenotazione, aula null) e il suo
     *       esito e' riportato in EsitoOperazione#getEsitoNotifica (UC17 2e).
     *
     * La validazione (Docente#verificaDati) precede qualsiasi modifica; il
     * controllo di univocita' dell'e-mail (senza distinzione tra maiuscole e
     * minuscole) e la registrazione avvengono nella stessa ModificaArchivio.
     */
    public EsitoOperazione inserisci(Docente docente)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Validazione dei campi prima di toccare l'archivio (FI2.1a, FI2.1c).
        verificaDati(docente);

        // Controllo di univocita' dell'e-mail e registrazione nella stessa modifica (FI2.1b).
        gestoreArchivio.esegui(archivio -> {
            if (archivio.trovaDocente(docente.getEmail()).isPresent()) {
                throw new OperazioneRifiutataException(MESSAGGIO_EMAIL_DUPLICATA);
            }
            archivio.aggiungiDocente(docente);
            return docente;
        });

        // E-mail di conferma della registrazione, solo dopo il salvataggio riuscito (FI2.1d, UC17).
        EsitoNotifica esitoNotifica = gestoreNotifiche.generaERegistra(new EventoNotifiche(
                TipoEventoNotifica.REGISTRAZIONE_DOCENTE, new ArrayList<Prenotazione>(), docente, null));
        return new EsitoOperazione(MESSAGGIO_INSERITO, gestoreArchivio.getUltimoSalvataggio(),
                new ArrayList<>(), esitoNotifica);
    }

    /**
     * @brief Modifica nome e cognome di un docente esistente.
     *
     * Aggiorna i dati anagrafici del docente in GestoreArchivio e salva
     * l'archivio su file, mantenendo invariato l'indirizzo e-mail.
     *
     * @param[in] docente Docente con i dati aggiornati.
     * @return Esito dell'operazione di modifica.
     * @throws OperazioneRifiutataException Se i dati non sono validi o il docente non è modificabile.
     * @throws ErrorePersistenzaException Se il salvataggio su file fallisce.
     * @pre `docente != null`.
     * @post Nome e cognome del docente sono aggiornati in archivio e salvati
     *       su file; l'e-mail del docente resta invariata.
     * @post La modifica non prevede notifiche: EsitoOperazione#getEsitoNotifica
     *       restituisce null.
     *
     * Il docente da modificare e' individuato in archivio tramite l'e-mail
     * di `docente` e aggiornato con Docente#aggiornaDati. I dati sono validati
     * con Docente#verificaDati prima di qualsiasi modifica
     * (ValidazioneException); se nessun docente ha quell'e-mail l'operazione
     * e' rifiutata con OperazioneRifiutataException.
     */
    public EsitoOperazione modifica(Docente docente)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        verificaDati(docente);

        gestoreArchivio.esegui(archivio -> {
            Docente registrato = cercaRegistrato(archivio, docente);
            // L'e-mail e' l'identificativo e non cambia: aggiornaDati modifica solo nome e cognome (FI2.2).
            registrato.aggiornaDati(docente.getNome(), docente.getCognome());
            return registrato;
        });

        // La modifica di nome e cognome non prevede e-mail.
        return new EsitoOperazione(MESSAGGIO_MODIFICATO, gestoreArchivio.getUltimoSalvataggio(),
                new ArrayList<>(), null);
    }

    /**
     * @brief Conta le prenotazioni future associate a un docente.
     *
     * Verifica su GestoreArchivio quante prenotazioni successive al momento
     * corrente risultano attive per il docente indicato.
     *
     * @param[in] docente Docente di cui contare le prenotazioni future.
     * @return Numero di prenotazioni future del docente.
     * @pre `docente != null`.
     * @post Lo stato dell'archivio resta invariato.
     *
     * Una prenotazione e' futura se non e' ancora iniziata
     * (Prenotazione#isFutura rispetto al momento corrente); il docente e'
     * confrontato tramite l'e-mail.
     */
    public int contaPrenotazioniFuture(Docente docente) {
        return prenotazioniFuture(gestoreArchivio.getArchivio(), docente, LocalDateTime.now()).size();
    }

    /**
     * @brief Elimina un docente dall'anagrafica attiva, rimuovendo le sue prenotazioni future.
     *
     * Disattiva il docente in GestoreArchivio, annulla le prenotazioni future
     * a lui intestate e salva le modifiche su file.
     *
     * @param[in] docente Docente da eliminare.
     * @return Esito dell'operazione di eliminazione.
     * @throws OperazioneRifiutataException Se l'operazione non può essere eseguita.
     * @throws ErrorePersistenzaException Se il salvataggio su file fallisce.
     * @pre `docente != null`.
     * @post Il docente non è più attivo in archivio e le sue prenotazioni future
     *       sono rimosse; le prenotazioni passate restano nello storico.
     * @post L'eliminazione di un docente non prevede notifiche (UC9):
     *       EsitoOperazione#getEsitoNotifica restituisce null.
     *
     * Se nessun docente ha l'e-mail di `docente` l'operazione e' rifiutata
     * con OperazioneRifiutataException. Rimozione del docente e delle sue
     * prenotazioni future avvengono nella stessa ModificaArchivio.
     */
    public EsitoOperazione elimina(Docente docente)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        LocalDateTime adesso = LocalDateTime.now();

        // Rimozione del docente e delle sue prenotazioni future nella stessa modifica.
        gestoreArchivio.esegui(archivio -> {
            cercaRegistrato(archivio, docente);
            // Le prenotazioni passate o gia' iniziate restano nello storico (ED4.1).
            List<Prenotazione> rimosse = archivio.rimuoviPrenotazioniFuture(
                    p -> p.getDocente().haEmail(docente.getEmail()), adesso);
            archivio.rimuoviDocente(docente);
            return rimosse;
        });

        // L'eliminazione di un docente non prevede e-mail (UC9).
        return new EsitoOperazione(MESSAGGIO_ELIMINATO, gestoreArchivio.getUltimoSalvataggio(),
                new ArrayList<>(), null);
    }

    /**
     * @brief Valida i dati di un docente e, se non sono validi, rifiuta
     *        l'operazione.
     *
     * @pre docente != null
     * @post Lo stato del sistema rimane invariato.
     *
     * @param[in] docente Il docente da validare.
     * @throws ValidazioneException Se Docente#verificaDati rileva errori.
     */
    private static void verificaDati(Docente docente) throws ValidazioneException {
        ErroriValidazione errori = Docente.verificaDati(docente.getEmail(), docente.getNome(),
                docente.getCognome());
        if (!errori.isVuoto()) {
            throw new ValidazioneException(errori);
        }
    }

    /**
     * @brief Restituisce il docente registrato in archivio con la stessa e-mail.
     *
     * @pre archivio != null && docente != null
     * @post Lo stato dell'archivio resta invariato.
     *
     * @param[in] archivio Archivio in cui cercare.
     * @param[in] docente Docente di cui cercare l'e-mail.
     * @return Il docente registrato.
     * @throws OperazioneRifiutataException Se nessun docente ha quell'e-mail.
     */
    private static Docente cercaRegistrato(Archivio archivio, Docente docente) throws OperazioneRifiutataException {
        return archivio.trovaDocente(docente.getEmail())
                .orElseThrow(() -> new OperazioneRifiutataException(MESSAGGIO_DOCENTE_ASSENTE));
    }

    /**
     * @brief Restituisce le prenotazioni future di un docente.
     *
     * @pre archivio, docente e adesso non sono null.
     * @post Lo stato dell'archivio resta invariato.
     *
     * @param[in] archivio Archivio da consultare.
     * @param[in] docente Docente (confrontato per e-mail).
     * @param[in] adesso Istante di riferimento.
     * @return Le prenotazioni del docente non ancora iniziate, in una lista nuova.
     */
    private static List<Prenotazione> prenotazioniFuture(Archivio archivio, Docente docente, LocalDateTime adesso) {
        List<Prenotazione> future = new ArrayList<>();
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (p.getDocente().haEmail(docente.getEmail()) && p.isFutura(adesso)) {
                future.add(p);
            }
        }
        return future;
    }
}
