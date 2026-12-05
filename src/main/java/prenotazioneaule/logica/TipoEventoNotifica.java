/**
 * @file TipoEventoNotifica.java
 * @brief Tipologie di evento che generano notifiche.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

/**
 * @brief Eventi che richiedono una comunicazione e-mail ai docenti (UC17).
 */
public enum TipoEventoNotifica {
    REGISTRAZIONE_DOCENTE,      ///< Registrazione di un nuovo docente
    NUOVA_PRENOTAZIONE,         ///< Inserimento di una prenotazione singola
    MODIFICA_PRENOTAZIONE,      ///< Modifica di una prenotazione
    CANCELLAZIONE_PRENOTAZIONE, ///< Cancellazione di una prenotazione
    SERIE_RICORRENTE,           ///< Inserimento di una serie ricorrente
    RIDUZIONE_CAPIENZA,         ///< Riduzione della capienza di un'aula
    CANCELLAZIONE_AULA          ///< Cancellazione di un'aula
}
