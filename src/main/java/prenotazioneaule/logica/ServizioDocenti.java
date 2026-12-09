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

import java.util.List;
import prenotazioneaule.modello.CriteriRicercaDocente;
import prenotazioneaule.modello.Docente;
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
     */
    public List<Docente> elenco() {
        throw new UnsupportedOperationException("Da implementare");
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
     */
    public List<Docente> cerca(CriteriRicercaDocente criteri) {
        throw new UnsupportedOperationException("Da implementare");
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
     */
    public EsitoOperazione inserisci(Docente docente)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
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
     */
    public EsitoOperazione modifica(Docente docente)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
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
     */
    public int contaPrenotazioniFuture(Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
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
     */
    public EsitoOperazione elimina(Docente docente)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }
}
