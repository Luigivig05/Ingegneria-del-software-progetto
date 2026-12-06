/**
 * @file GestoreMessaggi.java
 * @brief Definizione della classe GestoreMessaggi.
 * 
 * Modella il gestore responsabile della visualizzazione dei messaggi di
 * feedback all'utente, distinguendo tra comunicazioni di errore, informative
 * e di conferma del buon esito delle operazioni.
 * 
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.interfaccia;

/**
 * @brief Mostra all'utente messaggi di errore, informativi e di
 *        successo (IU3.1-IU3.9).
 * 
 * Centralizza l'invio delle notifiche nell'interfaccia grafica in risposta
 * alle azioni dell'utente o agli esiti delle operazioni, collaborando con
 * la barra di stato e le finestre di dialogo.
 * 
 * @see BarraStato
 * @see FinestraConferma
 */
public class GestoreMessaggi {

    /**
     * @brief Mostra all'utente un messaggio di errore (IU3.1-IU3.9).
     * 
     * Segnala un problema o un'operazione non riuscita, presentando il testo
     * esplicativo dell'errore riscontrato.
     * 
     * @param[in] messaggio Testo descrittivo dell'errore da visualizzare.
     * @pre `messaggio != null && !messaggio.trim().isEmpty()`.
     * @post Il messaggio di errore viene mostrato all'utente nell'interfaccia.
     */
    public void mostraErrore(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra all'utente un messaggio informativo o di avviso (IU3.1-IU3.9).
     *
     * Comunica informazioni utili o avvisi non bloccanti durante l'esecuzione
     * di un'operazione (ad esempio le date saltate per conflitto in una
     * prenotazione ricorrente).
     *
     * @param[in] messaggio Testo del messaggio informativo o di avviso da visualizzare.
     * @pre `messaggio != null && !messaggio.trim().isEmpty()`.
     * @post Il messaggio informativo viene mostrato all'utente nell'interfaccia.
     */
    public void mostraInformazione(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra all'utente un messaggio di successo (IU3.1-IU3.9).
     *
     * Conferma il completamento con successo dell'operazione richiesta dall'utente.
     *
     * @param[in] messaggio Testo di conferma dell'esito positivo da visualizzare.
     * @pre `messaggio != null && !messaggio.trim().isEmpty()`.
     * @post Il messaggio di successo viene mostrato all'utente nell'interfaccia.
     */
    public void mostraSuccesso(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
