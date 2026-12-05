/**
 * @file ErroriValidazione.java
 * @brief Errori di validazione dei campi dei moduli.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

/**
 * @brief Raccoglie i messaggi di errore associati ai singoli campi
 *        di un modulo (IU2.5, IU3.1).
 */
public class ErroriValidazione {

    /**
     * @brief Aggiunge un errore relativo a un campo.
     * @param[in] campo Identificativo del campo (es. Aula.CAMPO_CODICE).
     * @param[in] messaggio Messaggio di errore comprensibile per l'utente.
     * @post
     * #isVuoto restituisce false.
     */
    public void aggiungi(String campo, String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Indica se non e' stato registrato alcun errore.
     * @return true se non ci sono errori.
     */
    public boolean isVuoto() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce tutti i messaggi di errore in un unico testo.
     * @return I messaggi di errore, uno per riga.
     */
    public String getMessaggio() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il messaggio di errore di un campo.
     * @param[in] campo Identificativo del campo.
     * @return Il messaggio di errore, oppure null se il campo e' valido.
     */
    public String getMessaggio(String campo) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
