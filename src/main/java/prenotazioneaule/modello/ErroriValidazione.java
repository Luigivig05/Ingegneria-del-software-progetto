/**
 * @file ErroriValidazione.java
 *
 * @brief Definizione della classe ErroriValidazione.
 *
 * Modella il contenitore dei messaggi di errore di validazione associati ai singoli campi dei moduli dell'applicazione, consentendo di accumulare e consultare le segnalazioni rivolte all'utente.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

/**
 * @brief Raccoglie i messaggi di errore associati ai singoli campi di un modulo (IU2.5, IU3.1).
 *
 * Consente ai metodi di validazione del dominio e della logica di registrare uno o piu' errori di compilazione mappati sull'identificativo del relativo campo, offrendo sia una vista aggregata sia l'accesso puntuale per singolo campo.
 *
 * @invariant Nessun campo registrato e' nullo ne' vuoto e ad ogni campo registrato corrisponde un messaggio di errore non nullo e comprensibile per l'utente.
 *
 * @see Aula
 * @see Docente
 * @see FiltroPrenotazioni
 */
public class ErroriValidazione {

    /**
     * @brief Registra un messaggio di errore associato al campo specificato.
     *
     * @pre campo != null && !campo.isBlank() && messaggio != null && !messaggio.isBlank()
     *
     * @post L'errore e' registrato per il campo indicato e #isVuoto restituisce false.
     *
     * @param[in] campo Identificativo univoco del campo del modulo (es. Aula#CAMPO_CODICE o Docente#CAMPO_EMAIL).
     * @param[in] messaggio Messaggio di errore descrittivo e comprensibile per l'utente.
     *
     * @see #isVuoto
     * @see #getMessaggio(String)
     */
    public void aggiungi(String campo, String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Indica se non e' stato registrato alcun errore di validazione.
     *
     * @post Lo stato dell'oggetto ErroriValidazione rimane invariato.
     *
     * @return true se non e' presente alcun errore (tutti i campi verificati sono validi), false se e' stato registrato almeno un errore.
     */
    public boolean isVuoto() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce tutti i messaggi di errore registrati concatenati in un unico testo.
     *
     * @post Lo stato dell'oggetto ErroriValidazione rimane invariato.
     *
     * @return Una stringa contenente tutti i messaggi di errore separati da ritorno a capo (stringa vuota se #isVuoto restituisce true).
     *
     * @see #isVuoto
     */
    public String getMessaggio() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il messaggio di errore associato allo specifico campo indicato.
     *
     * @pre campo != null
     *
     * @post Lo stato dell'oggetto ErroriValidazione rimane invariato.
     *
     * @param[in] campo Identificativo del campo di cui recuperare l'eventuale segnalazione di errore.
     *
     * @return Il messaggio di errore associato al campo, oppure null se per quel campo non sono stati registrati errori.
     */
    public String getMessaggio(String campo) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
