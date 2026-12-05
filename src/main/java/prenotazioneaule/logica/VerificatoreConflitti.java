/**
 * @file VerificatoreConflitti.java
 * @brief Controllo delle sovrapposizioni.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

import java.util.Collection;
import java.util.List;
import prenotazioneaule.modello.*;

/**
 * @brief Rileva le sovrapposizioni temporali di una prenotazione con
 *        quelle esistenti, per aula e per docente.
 */
public class VerificatoreConflitti {

    /**
     * @brief Cerca i conflitti di una prenotazione con l'archivio.
     * @param[in] dati I dati della prenotazione da verificare.
     * @param[in] archivio L'archivio corrente.
     * @param[in] escluse Prenotazioni da ignorare (es. quella in modifica).
     * @return I conflitti rilevati (lista vuota se nessuno).
     * @see FasciaOraria#siSovrapponeA
     */
    public List<Conflitto> trovaConflitti(DatiPrenotazione dati, Archivio archivio,
                                          Collection<Prenotazione> escluse) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
