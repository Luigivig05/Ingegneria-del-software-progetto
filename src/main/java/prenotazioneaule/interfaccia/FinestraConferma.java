/**
 * @file FinestraConferma.java
 * @brief Finestra di dialogo di conferma.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.interfaccia;

/**
 * @brief Finestra modale che chiede conferma all'utente prima di
 *        un'operazione irreversibile, come un'eliminazione (IU3.1-IU3.9).
 */
public class FinestraConferma {
    private String messaggio;
    private boolean confermata;

    /**
     * @brief Costruttore.
     * @param[in] messaggio Il testo della richiesta di conferma.
     */
    public FinestraConferma(String messaggio) {
        this.messaggio = messaggio;
    }

    /**
     * @brief Mostra la finestra e attende la risposta dell'utente.
     * @return true se l'utente conferma, false altrimenti.
     */
    public boolean mostra() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
