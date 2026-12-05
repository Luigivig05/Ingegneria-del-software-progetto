/**
 * @file ErroreRegistrazioneEmailException.java
 * @brief Eccezione per gli errori di registrazione delle e-mail.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.notifiche;

/**
 * @brief Segnala un errore nella scrittura delle notifiche sul file di log.
 */
public class ErroreRegistrazioneEmailException extends Exception {
    /**
     * @brief Costruttore.
     * @param[in] messaggio Descrizione dell'errore.
     */
    public ErroreRegistrazioneEmailException(String messaggio) {
        super(messaggio);
    }
}
