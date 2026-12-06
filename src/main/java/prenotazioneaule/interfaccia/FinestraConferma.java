/**
 * @file FinestraConferma.java
 * @brief Definizione della classe FinestraConferma.
 * 
 * Modella la finestra modale di conferma mostrata all'utente prima di
 * eseguire operazioni irreversibili o che comportano la perdita di dati.
 * 
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.interfaccia;

/**
 * @brief Finestra modale che chiede conferma all'utente prima di
 *        un'operazione irreversibile, come un'eliminazione (IU3.1-IU3.9).
 * 
 * Mostra all'utente un messaggio descrittivo dell'azione richiesta (ad esempio
 * l'eliminazione di un elemento dall'archivio o l'uscita con modifiche non
 * salvate) e consente di confermare o annullare esplicitamente l'operazione.
 * 
 * @see GestoreMessaggi
 */
public class FinestraConferma {
    private String messaggio;
    private boolean confermata;

    /**
     * @brief Costruttore della finestra di conferma con il messaggio specificato.
     * 
     * Inizializza la finestra con il testo da sottoporre all'utente, impostando
     * inizialmente lo stato di conferma a false.
     * 
     * @param[in] messaggio Testo della richiesta di conferma da mostrare all'utente.
     * @pre `messaggio != null && !messaggio.trim().isEmpty()`.
     * @post La finestra di conferma è inizializzata con il testo `messaggio`
     *       e non risulta ancora confermata.
     */
    public FinestraConferma(String messaggio) {
        this.messaggio = messaggio;
    }

    /**
     * @brief Mostra la finestra di dialogo e attende la scelta dell'utente (IU3.1-IU3.9).
     *
     * Blocca l'interazione con la finestra sottostante finché l'utente non
     * conferma o annulla l'operazione richiesta, oppure chiude la finestra.
     *
     * @return `true` se l'utente conferma esplicitamente l'operazione, `false` se
     *         l'utente annulla o chiude la finestra.
     * @post Il valore restituito riflette la scelta effettuata dall'utente
     *       prima della chiusura della finestra.
     */
    public boolean mostra() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
