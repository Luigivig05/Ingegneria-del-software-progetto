/**
 * @file StatoSlot.java
 * @brief Stati di uno slot del Diario Settimanale.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

/**
 * @brief Stato di uno slot orario nel Diario Settimanale.
 */
public enum StatoSlot {
    LIBERO,             ///< Lo slot e' prenotabile
    AULA_OCCUPATA,      ///< L'aula e' gia' occupata
    DOCENTE_IMPEGNATO,  ///< Il docente e' gia' impegnato
    NON_PRENOTABILE     ///< Giorno non didattico o slot nel passato
}
