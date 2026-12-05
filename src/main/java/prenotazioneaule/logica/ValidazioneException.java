/**
 * @file ValidazioneException.java
 * @brief Eccezione per dati non validi.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

import prenotazioneaule.modello.ErroriValidazione;

/**
 * @brief Segnala che i dati inseriti dall'utente non superano i
 *        controlli di validazione.
 */
public class ValidazioneException extends OperazioneRifiutataException {
    private final ErroriValidazione errori;

    /**
     * @brief Costruttore.
     * @param[in] errori Gli errori rilevati sui singoli campi.
     * @pre
     * `errori` non e' vuoto (vedi ErroriValidazione#isVuoto).
     */
    public ValidazioneException(ErroriValidazione errori) {
        super("Dati non validi");
        this.errori = errori;
    }

    /**
     * @brief Restituisce gli errori rilevati.
     * @return Gli errori di validazione.
     */
    public ErroriValidazione getErrori() {
        return errori;
    }
}
