/**
 * @file CalendarioAccademico.java
 * @brief Giorni non didattici del calendario accademico.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import java.time.LocalDate;
import java.util.Set;

/**
 * @brief Insieme delle date non prenotabili (festivita' e periodi di
 *        sospensione didattica), usato per escluderle (FI3.2d, FI3.3c).
 */
public class CalendarioAccademico {
    private Set<LocalDate> giorniNonDidattici;

    /**
     * @brief Costruttore.
     * @param[in] giorniNonDidattici Le date non prenotabili.
     */
    public CalendarioAccademico(Set<LocalDate> giorniNonDidattici) {
        this.giorniNonDidattici = giorniNonDidattici;
    }

    /**
     * @brief Verifica se una data e' un giorno non didattico.
     * @param[in] data La data da verificare.
     * @return true se la data e' festiva o di sospensione didattica.
     */
    public boolean isNonDidattico(LocalDate data) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
