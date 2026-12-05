/**
 * @file Email.java
 * @brief Messaggio di posta elettronica.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.notifiche;

/**
 * @brief Oggetto immutabile che rappresenta un singolo messaggio e-mail.
 */
public class Email {
    private final String destinatario;
    private final String oggetto;
    private final String corpo;

    /**
     * @brief Costruttore.
     * @param[in] destinatario Indirizzo del destinatario.
     * @param[in] oggetto Oggetto del messaggio.
     * @param[in] corpo Testo del messaggio.
     */
    public Email(String destinatario, String oggetto, String corpo) {
        this.destinatario = destinatario;
        this.oggetto = oggetto;
        this.corpo = corpo;
    }

    /**
     * @brief Restituisce l'indirizzo del destinatario.
     * @return Il destinatario.
     */
    public String getDestinatario() {
        return destinatario;
    }

    /**
     * @brief Restituisce l'oggetto del messaggio.
     * @return L'oggetto.
     */
    public String getOggetto() {
        return oggetto;
    }

    /**
     * @brief Restituisce il testo del messaggio.
     * @return Il corpo.
     */
    public String getCorpo() {
        return corpo;
    }
}
