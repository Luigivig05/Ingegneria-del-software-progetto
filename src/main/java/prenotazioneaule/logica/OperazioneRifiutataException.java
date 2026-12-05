/**
 * @file OperazioneRifiutataException.java
 * @brief Eccezione per le operazioni rifiutate.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

/**
 * @brief Segnala che un'operazione richiesta viola un vincolo applicativo
 *        (es. codice o e-mail gia' presenti).
 *
 * Il messaggio e' comprensibile per l'utente e privo di dettagli
 * tecnici (NF14).
 */
public class OperazioneRifiutataException extends Exception {
    /**
     * @brief Costruttore.
     * @param[in] messaggio Motivo del rifiuto.
     */
    public OperazioneRifiutataException(String messaggio) {
        super(messaggio);
    }
}
