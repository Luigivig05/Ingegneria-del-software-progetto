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

import java.util.List;
import prenotazioneaule.modello.Aula;
import prenotazioneaule.modello.CriteriRicercaAula;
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
     */
    public List<Aula> elenco() {
        throw new UnsupportedOperationException("Da implementare");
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
     */
    public List<Aula> cerca(CriteriRicercaAula criteri) {
        throw new UnsupportedOperationException("Da implementare");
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
     */
    public boolean richiedeConfermaRiduzioneCapienza(Aula aula, int nuovaCapienza) {
        throw new UnsupportedOperationException("Da implementare");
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
     */
    public EsitoOperazione inserisci(Aula aula)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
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
     */
    public EsitoOperazione modifica(Aula aula)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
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
     */
    public int contaPrenotazioniFuture(Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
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
     */
    public EsitoOperazione elimina(Aula aula)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }
}
