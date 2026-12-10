/**
 * @file CalendarioAccademico.java
 * @brief Definizione della classe CalendarioAccademico.
 * 
 * Modella il calendario accademico del dipartimento raccogliendo l'insieme delle date non prenotabili (festivita' e periodi di sospensione didattica) e consentendo di verificarne l'appartenenza.
 * 
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * @brief Insieme delle date non prenotabili (domeniche, festivita' e periodi di sospensione didattica), usato per escluderle dalle prenotazioni (FI3.2d, FI3.3c).
 *
 * Incapsula le date in cui non e' consentito effettuare prenotazioni singole o generare occorrenze di serie ricorrenti, supportando la costruzione del diario settimanale e la pianificazione delle ricorrenze. Oltre alle date esplicitamente indicate, ogni domenica e' sempre considerata non didattica (#GIORNO_FESTIVO_SETTIMANALE).
 *
 * @invariant L'insieme delle date non didattiche gestite dal calendario non e' mai null.
 *
 * @see DiarioSettimanale
 * @see StatoSlot
 * @see SerieRicorrente
 */
public class CalendarioAccademico {
    /**
     * @brief Giorno della settimana sempre non didattico, indipendentemente dalle date dell'insieme (domenica).
     */
    public static final DayOfWeek GIORNO_FESTIVO_SETTIMANALE = DayOfWeek.SUNDAY;

    // final: il riferimento all'insieme non cambia dopo la costruzione.
    private final Set<LocalDate> giorniNonDidattici;

    /**
     * @brief Costruisce un nuovo calendario accademico a partire dall'insieme delle date non didattiche.
     *
     * @pre giorniNonDidattici != null
     *
     * @post Il calendario e' inizializzato con le date non didattiche specificate e soddisfa l'invariante della classe.
     *
     * @param[in] giorniNonDidattici L'insieme delle date festive o di sospensione didattica da considerare non prenotabili (eventualmente vuoto).
     */
    public CalendarioAccademico(Set<LocalDate> giorniNonDidattici) {
        // Copia dell'insieme ricevuto: se il chiamante modifica in seguito il proprio insieme,
        // il calendario non cambia "di nascosto".
        this.giorniNonDidattici = new HashSet<>(giorniNonDidattici);
    }

    /**
     * @brief Verifica se una specifica data ricade in un giorno non didattico.
     *
     * @pre data != null
     *
     * @post Lo stato del calendario accademico rimane invariato.
     *
     * @param[in] data La data da verificare.
     *
     * @return true se la data e' una domenica, una festivita' o un giorno di sospensione didattica, false se e' un giorno didattico prenotabile.
     *
     * @see #GIORNO_FESTIVO_SETTIMANALE
     */
    public boolean isNonDidattico(LocalDate data) {
        // La domenica e' gestita qui e non inserita a mano nell'insieme: cosi' vale per qualunque anno
        // e la regola sta in un solo punto, usato sia dal Diario Settimanale sia dalle serie ricorrenti.
        return data.getDayOfWeek() == GIORNO_FESTIVO_SETTIMANALE || giorniNonDidattici.contains(data);
    }
}
