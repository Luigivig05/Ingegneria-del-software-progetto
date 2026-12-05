/**
 * @file EsitoNotifica.java
 * @brief Esito della registrazione delle notifiche.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

/**
 * @brief Esito immutabile della registrazione delle notifiche e-mail.
 *
 * Un esito negativo non annulla l'operazione gia' salvata su file
 * (UC17, flusso 4c).
 */
public class EsitoNotifica {
    private final boolean riuscita;
    private final String messaggio;

    /**
     * @brief Costruttore.
     * @param[in] riuscita true se la registrazione e' riuscita.
     * @param[in] messaggio Messaggio per l'utente.
     */
    public EsitoNotifica(boolean riuscita, String messaggio) {
        this.riuscita = riuscita;
        this.messaggio = messaggio;
    }

    /**
     * @brief Indica se la registrazione e' riuscita.
     * @return true se riuscita.
     */
    public boolean isRiuscita() {
        return riuscita;
    }

    /**
     * @brief Restituisce il messaggio per l'utente.
     * @return Il messaggio.
     */
    public String getMessaggio() {
        return messaggio;
    }
}
