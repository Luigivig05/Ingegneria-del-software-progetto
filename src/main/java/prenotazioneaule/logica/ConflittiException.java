/**
 * @file ConflittiException.java
 * @brief Eccezione per sovrapposizioni rilevate.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

import java.util.List;
import prenotazioneaule.modello.Conflitto;

/**
 * @brief Segnala che una prenotazione si sovrappone a prenotazioni
 *        esistenti dell'aula o del docente.
 */
public class ConflittiException extends OperazioneRifiutataException {
    private final List<Conflitto> conflitti;

    /**
     * @brief Costruttore.
     * @param[in] conflitti I conflitti rilevati.
     * @pre
     * `conflitti` non e' vuota.
     */
    public ConflittiException(List<Conflitto> conflitti) {
        super("Sovrapposizione con prenotazioni esistenti");
        this.conflitti = conflitti;
    }

    /**
     * @brief Restituisce i conflitti rilevati.
     * @return La lista dei conflitti.
     */
    public List<Conflitto> getConflitti() {
        return conflitti;
    }
}
