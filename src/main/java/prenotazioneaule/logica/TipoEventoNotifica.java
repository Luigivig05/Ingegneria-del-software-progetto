/**
 * @file TipoEventoNotifica.java
 * @brief Definizione dell'enumerazione TipoEventoNotifica.
 *
 * Elenca le tipologie di evento del sistema che richiedono l'invio di una
 * comunicazione e-mail ai docenti interessati.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

/**
 * @brief Tipologie di evento che richiedono una notifica e-mail ai docenti (UC17).
 *
 * Identifica l'operazione applicativa che ha generato l'evento di notifica,
 * permettendo di determinare destinatari e contenuto del messaggio da
 * registrare tramite il sottosistema delle notifiche.
 *
 * @see EventoNotifiche
 * @see GeneratoreNotifiche
 * @see GestoreNotifiche
 */
public enum TipoEventoNotifica {
    REGISTRAZIONE_DOCENTE,      ///< Registrazione di un nuovo docente.
    NUOVA_PRENOTAZIONE,         ///< Inserimento di una prenotazione singola.
    MODIFICA_PRENOTAZIONE,      ///< Modifica di una prenotazione.
    CANCELLAZIONE_PRENOTAZIONE, ///< Cancellazione di una prenotazione.
    SERIE_RICORRENTE,           ///< Inserimento di una serie ricorrente.
    RIDUZIONE_CAPIENZA,         ///< Riduzione della capienza di un'aula.
    CANCELLAZIONE_AULA          ///< Cancellazione di un'aula.      
}
