/**
 * @file GestoreMessaggi.java
 * @brief Definizione della classe GestoreMessaggi.
 * 
 * Modella il gestore responsabile della visualizzazione dei messaggi di
 * feedback all'utente, distinguendo tra comunicazioni di errore, informative
 * e di conferma dell'avvenuto invio dell'e-mail.
 * 
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.interfaccia;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;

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
        // Finestra di dialogo modale per errori bloccanti (NF10)
        Alert dialogo = new Alert(AlertType.ERROR, messaggio, ButtonType.OK);
        dialogo.setTitle("Errore");
        dialogo.setHeaderText(null);
        //Attende che l'utente chiuda l'avviso prima di proseguire
        dialogo.showAndWait();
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
        Alert dialogo = new Alert(AlertType.INFORMATION, messaggio, ButtonType.OK);
        dialogo.setTitle("Informazione");
        dialogo.setHeaderText(null);
        dialogo.showAndWait();
    }

    /**
     * @brief Mostra all'utente il messaggio di conferma di invio dell'e-mail (IU3.1-IU3.9).
     * 
     * Viene invocato esclusivamente quando un'e-mail è stata inviata correttamente,
     * mostrando all'utente la notifica di successo «E-mail inviata».
     * 
     * @param[in] messaggio Testo di conferma da visualizzare (es. "E-mail inviata").
     * @pre `messaggio != null && !messaggio.trim().isEmpty()`.
     * @post Il pop-up di conferma «E-mail inviata» viene mostrato all'utente nell'interfaccia.
     */
    public void mostraSuccesso(String messaggio) {
        Alert dialogo = new Alert(AlertType.INFORMATION, messaggio, ButtonType.OK);
        dialogo.setTitle("Conferma");
        dialogo.setHeaderText(null);
        dialogo.showAndWait();
    }
}
