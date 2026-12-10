/**
 * @file ErrorePersistenzaException.java
 * @brief Definizione della classe ErrorePersistenzaException.
 *
 * Modella l'eccezione controllata sollevata quando si verifica un errore
 * durante il caricamento o il salvataggio dell'archivio binario su file locale.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.persistenza;


/**
 * @brief Eccezione controllata per errori di lettura o scrittura dell'archivio
 * su file (UC1, UC19, FI6.2a, FI6.2c, FI6.3a, FI6.3b, NF4, NF14).
 *
 * Viene sollevata da GestorePersistenza in caso di errore di I/O, file non
 * leggibile o corrotto, oppure riferimenti incoerenti tra prenotazioni, aule e
 * docenti. In fase di salvataggio GestoreArchivio la intercetta per ripristinare
 * la copia di sicurezza dell'archivio in memoria e la rilancia; viene
 * infine gestita dall'interfaccia grafica, o da Main durante l'avvio, che
 * mostra un messaggio comprensibile senza dettagli tecnici (NF14).
 *
 * @see GestorePersistenza
 * @see GestoreArchivio
 * @see Archivio
 */
public class ErrorePersistenzaException extends Exception {
    
    
    /**
     * @brief Costruttore. Crea una nuova eccezione con il messaggio descrittivo dell'errore.
     *
     * @pre `messaggio != null && !messaggio.trim().isEmpty()`
     * @post L'istanza e' inizializzata e `getMessage()` restituisce il messaggio specificato.
     *
     * @param[in] messaggio Descrizione dell'errore comprensibile per l'utente e priva di dettagli tecnici (NF14).
     *
     * @see GestorePersistenza
     * @see GestoreArchivio
     */
    public ErrorePersistenzaException(String messaggio) {
        super(messaggio);
    }
}
