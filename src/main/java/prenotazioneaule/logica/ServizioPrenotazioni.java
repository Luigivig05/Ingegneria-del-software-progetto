/**
 * @file ServizioPrenotazioni.java
 * @brief Casi d'uso delle prenotazioni.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

import java.util.List;
import prenotazioneaule.modello.*;
import prenotazioneaule.persistenza.ErrorePersistenzaException;

/**
 * @brief Gestisce il ciclo di vita delle prenotazioni singole e
 *        ricorrenti (UC12-UC16, UC18).
 */
public class ServizioPrenotazioni {
    private GestoreArchivio gestoreArchivio;
    private GestoreNotifiche gestoreNotifiche;
    private VerificatoreConflitti verificatore;
    private PianificatoreSerie pianificatore;
    private CalendarioAccademico calendario;

    /**
     * @brief Costruttore.
     * @param[in] gestoreArchivio Il gestore dell'archivio.
     * @param[in] gestoreNotifiche Il gestore delle notifiche.
     * @param[in] verificatore Il verificatore dei conflitti.
     * @param[in] pianificatore Il pianificatore delle serie.
     * @param[in] calendario Il calendario accademico.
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
     * @brief Restituisce le prenotazioni che soddisfano un filtro.
     * @param[in] filtro Il filtro di consultazione.
     * @return Le prenotazioni in ordine cronologico.
     * @pre
     * Il filtro e' valido (vedi FiltroPrenotazioni#verifica).
     */
    public List<Prenotazione> elenca(FiltroPrenotazioni filtro) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Inserisce una prenotazione singola (UC12).
     *
     * Solleva ValidazioneException se i dati non sono validi (orario
     * fuori fascia, data passata o non didattica), ConflittiException se
     * l'aula o il docente sono gia' impegnati, ErrorePersistenzaException
     * se il salvataggio fallisce.
     *
     * @param[in] dati I dati della prenotazione.
     * @return L'esito dell'operazione.
     * @pre
     * `dati.isRicorrente()` e' false.
     */
    public EsitoOperazione inserisciSingola(DatiPrenotazione dati)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Inserisce una serie di prenotazioni ricorrenti (UC13).
     *
     * Le date in conflitto vengono saltate e riportate nell'esito; se la
     * serie non e' ammissibile (vedi PianoSerie#isValido) solleva
     * OperazioneRifiutataException.
     *
     * @param[in] dati I dati della serie.
     * @return L'esito, comprensivo delle date saltate per conflitto.
     * @pre
     * `dati.isRicorrente()` e' true.
     */
    public EsitoOperazione inserisciRicorrente(DatiPrenotazione dati)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica una singola occorrenza di una prenotazione.
     * @param[in] prenotazione La prenotazione da modificare.
     * @param[in] dati I nuovi dati.
     * @return L'esito dell'operazione.
     * @post
     * L'aula della prenotazione resta invariata.
     */
    public EsitoOperazione modificaOccorrenza(Prenotazione prenotazione, DatiPrenotazione dati)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica tutte le occorrenze future di una serie.
     * @param[in] serie La serie da modificare.
     * @param[in] dati I nuovi dati.
     * @return L'esito dell'operazione.
     */
    public EsitoOperazione modificaSerieFutura(SerieRicorrente serie, DatiPrenotazione dati)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cancella una singola prenotazione (UC18).
     * @param[in] prenotazione La prenotazione da cancellare.
     * @return L'esito dell'operazione.
     * @pre
     * La prenotazione e' futura (vedi Prenotazione#isFutura).
     */
    public EsitoOperazione cancellaSingola(Prenotazione prenotazione)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Conta le occorrenze future di una serie.
     * @param[in] serie La serie.
     * @return Il numero di occorrenze future.
     */
    public int contaOccorrenzeFuture(SerieRicorrente serie) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cancella tutte le occorrenze future di una serie.
     * @param[in] serie La serie.
     * @return L'esito dell'operazione.
     * @post
     * Le occorrenze passate restano nello storico.
     */
    public EsitoOperazione cancellaSerieFutura(SerieRicorrente serie)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }
}
