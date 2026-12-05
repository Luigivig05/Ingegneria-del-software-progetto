/**
 * @file ServizioAule.java
 * @brief Casi d'uso dell'anagrafica aule.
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
 */
public class ServizioAule {
    private GestoreArchivio gestoreArchivio;
    private GestoreNotifiche gestoreNotifiche;

    /**
     * @brief Costruttore.
     * @param[in] gestoreArchivio Il gestore dell'archivio.
     * @param[in] gestoreNotifiche Il gestore delle notifiche.
     */
    public ServizioAule(GestoreArchivio gestoreArchivio, GestoreNotifiche gestoreNotifiche) {
        this.gestoreArchivio = gestoreArchivio;
        this.gestoreNotifiche = gestoreNotifiche;
    }

    /**
     * @brief Restituisce l'elenco delle aule, ordinato per nome.
     * @return Le aule attive.
     */
    public List<Aula> elenco() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca le aule che soddisfano i criteri indicati.
     * @param[in] criteri I criteri di ricerca.
     * @return Le aule trovate, ordinate per nome.
     */
    public List<Aula> cerca(CriteriRicercaAula criteri) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Indica se la modifica della capienza richiede conferma.
     * @param[in] aula L'aula da modificare.
     * @param[in] nuovaCapienza La nuova capienza.
     * @return true se la capienza viene ridotta e l'aula ha prenotazioni
     *         future.
     */
    public boolean richiedeConfermaRiduzioneCapienza(Aula aula, int nuovaCapienza) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Inserisce una nuova aula (UC2).
     *
     * Solleva ValidazioneException se i dati non sono validi,
     * OperazioneRifiutataException se il codice e' gia' presente,
     * ErrorePersistenzaException se il salvataggio fallisce.
     *
     * @param[in] aula L'aula da inserire.
     * @return L'esito dell'operazione.
     * @post
     * L'aula e' presente nell'archivio ed e' salvata su file.
     */
    public EsitoOperazione inserisci(Aula aula)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica i dati di un'aula esistente.
     *
     * In caso di riduzione della capienza notifica i docenti con
     * prenotazioni future nell'aula.
     *
     * @param[in] aula L'aula con i dati aggiornati.
     * @return L'esito dell'operazione.
     * @post
     * Il codice dell'aula resta invariato.
     */
    public EsitoOperazione modifica(Aula aula)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Conta le prenotazioni future di un'aula.
     * @param[in] aula L'aula.
     * @return Il numero di prenotazioni future.
     */
    public int contaPrenotazioniFuture(Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Elimina un'aula.
     *
     * Rimuove automaticamente le prenotazioni future collegate e notifica
     * i docenti coinvolti.
     *
     * @param[in] aula L'aula da eliminare.
     * @return L'esito dell'operazione.
     * @post
     * L'aula non e' piu' attiva; le prenotazioni passate restano nello storico.
     */
    public EsitoOperazione elimina(Aula aula)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }
}
