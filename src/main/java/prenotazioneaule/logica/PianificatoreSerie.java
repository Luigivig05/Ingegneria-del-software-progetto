/**
 * @file PianificatoreSerie.java
 * @brief Calcolo delle occorrenze di una serie ricorrente.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

import java.util.Collection;
import prenotazioneaule.modello.*;

/**
 * @brief Calcola le occorrenze settimanali di una serie ricorrente,
 *        escludendo i giorni non didattici e quelli in conflitto.
 */
public class PianificatoreSerie {
    private CalendarioAccademico calendario;
    private VerificatoreConflitti verificatore;

    /**
     * @brief Costruttore.
     * @param[in] calendario Il calendario accademico.
     * @param[in] verificatore Il verificatore dei conflitti.
     */
    public PianificatoreSerie(CalendarioAccademico calendario, VerificatoreConflitti verificatore) {
        this.calendario = calendario;
        this.verificatore = verificatore;
    }

    /**
     * @brief Genera le occorrenze di una serie ricorrente.
     * @param[in] dati I dati della serie.
     * @param[in] archivio L'archivio corrente.
     * @param[in] escluse Prenotazioni da ignorare nella verifica dei conflitti.
     * @return Il piano della serie (vedi PianoSerie#isValido).
     * @pre
     * `dati.isRicorrente()` e i dati sono validi (vedi DatiPrenotazione#verifica).
     */
    public PianoSerie generaOccorrenze(DatiPrenotazione dati, Archivio archivio,
                                       Collection<Prenotazione> escluse) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
