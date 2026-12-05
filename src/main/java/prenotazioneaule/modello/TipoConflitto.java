/**
 * @file TipoConflitto.java
 * @brief Tipologie di conflitto tra prenotazioni.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

/**
 * @brief Causa di un conflitto rilevato su una fascia oraria.
 */
public enum TipoConflitto {
    AULA_OCCUPATA,     ///< L'aula e' gia' prenotata nella fascia oraria
    DOCENTE_IMPEGNATO  ///< Il docente e' gia' impegnato nella fascia oraria
}
