/**
 * @file ErrorePersistenzaException.java
 * @brief Eccezione per gli errori di caricamento e salvataggio.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.persistenza;

/**
 * @brief Segnala un errore di lettura o scrittura dell'archivio su file:
 *        errore di I/O, file corrotto o riferimenti incoerenti.
 */
public class ErrorePersistenzaException extends Exception {
    /**
     * @brief Costruttore.
     * @param[in] messaggio Descrizione dell'errore, comprensibile per
     *                      l'utente (NF14).
     */
    public ErrorePersistenzaException(String messaggio) {
        super(messaggio);
    }
}
