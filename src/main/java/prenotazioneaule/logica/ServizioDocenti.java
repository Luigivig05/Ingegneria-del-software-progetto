/**
 * @file ServizioDocenti.java
 * @brief Casi d'uso dell'anagrafica docenti.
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
 */
public class ServizioDocenti {
    private GestoreArchivio gestoreArchivio;
    private GestoreNotifiche gestoreNotifiche;

    /**
     * @brief Costruttore.
     * @param[in] gestoreArchivio Il gestore dell'archivio.
     * @param[in] gestoreNotifiche Il gestore delle notifiche.
     */
    public ServizioDocenti(GestoreArchivio gestoreArchivio, GestoreNotifiche gestoreNotifiche) {
        this.gestoreArchivio = gestoreArchivio;
        this.gestoreNotifiche = gestoreNotifiche;
    }

    /**
     * @brief Restituisce l'elenco dei docenti, ordinato per cognome e nome.
     * @return I docenti attivi.
     */
    public List<Docente> elenco() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca i docenti che soddisfano i criteri indicati.
     * @param[in] criteri I criteri di ricerca.
     * @return I docenti trovati.
     */
    public List<Docente> cerca(CriteriRicercaDocente criteri) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Registra un nuovo docente (UC7).
     *
     * Solleva ValidazioneException se i dati non sono validi,
     * OperazioneRifiutataException se l'e-mail e' gia' registrata,
     * ErrorePersistenzaException se il salvataggio fallisce. Dopo il
     * salvataggio invia la notifica di registrazione.
     *
     * @param[in] docente Il docente da registrare.
     * @return L'esito dell'operazione, comprensivo dell'esito della notifica.
     */
    public EsitoOperazione inserisci(Docente docente)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica nome e cognome di un docente.
     * @param[in] docente Il docente con i dati aggiornati.
     * @return L'esito dell'operazione.
     * @post
     * L'e-mail del docente resta invariata.
     */
    public EsitoOperazione modifica(Docente docente)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Conta le prenotazioni future di un docente.
     * @param[in] docente Il docente.
     * @return Il numero di prenotazioni future.
     */
    public int contaPrenotazioniFuture(Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Elimina un docente, rimuovendo le sue prenotazioni future.
     * @param[in] docente Il docente da eliminare.
     * @return L'esito dell'operazione.
     * @post
     * Il docente non e' piu' attivo; le prenotazioni passate restano nello storico.
     */
    public EsitoOperazione elimina(Docente docente)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }
}
