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
    REGISTRAZIONE_DOCENTE,      
    NUOVA_PRENOTAZIONE,        
    MODIFICA_PRENOTAZIONE,      
    CANCELLAZIONE_PRENOTAZIONE, 
    SERIE_RICORRENTE,           
    RIDUZIONE_CAPIENZA,        
    CANCELLAZIONE_AULA         
}
