/**
 * @file ErroreRegistrazioneEmailException.java
 * 
 * @brief Definizione della classe ErroreRegistrazioneEmailException.
 *
 * Modella l'eccezione controllata sollevata quando la scrittura dei messaggi
 * di notifica sul file di log locale non va a buon fine.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.notifiche;

/**
 * @brief Eccezione controllata per errori di scrittura sul file di log delle notifiche (UC17, IS2.1, NF14).
 *
 * Viene sollevata da RegistroEmail quando non e' possibile accodare uno o piu'
 * messaggi sul file di log testuale locale. Viene intercettata da GestoreNotifiche
 * per restituire un esito negativo senza annullare l'operazione gia' salvata
 * sull'archivio.
 *
 * @see RegistroEmail
 * @see GestoreNotifiche
 * @see EsitoNotifica
 */
public class ErroreRegistrazioneEmailException extends Exception {
   
    
    /**
     * @brief Costruttore. Crea una nuova eccezione con il messaggio descrittivo dell'errore.
     *
     * @pre `messaggio != null && !messaggio.trim().isEmpty()`
     * @post L'istanza e' inizializzata e `getMessage()` restituisce il messaggio specificato.
     *
     * @param[in] messaggio Descrizione dell'errore verificatosi durante la scrittura sul log.
     *
     * @see RegistroEmail
     */
    public ErroreRegistrazioneEmailException(String messaggio) {
        super(messaggio);
    }
}
