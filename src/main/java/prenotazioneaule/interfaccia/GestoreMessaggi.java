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

import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.StageStyle;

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
        ButtonType pulsanteOk = new ButtonType("OK", ButtonData.OK_DONE);
        Alert dialogo = new Alert(AlertType.ERROR, "", pulsanteOk);
        dialogo.setTitle("Errore");
        dialogo.setHeaderText(null);
        dialogo.setGraphic(null);
        dialogo.initStyle(StageStyle.TRANSPARENT);

        Label lblTitolo = new Label("Errore");
        lblTitolo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Label lblMessaggio = new Label(messaggio);
        lblMessaggio.setWrapText(true);
        lblMessaggio.setMaxWidth(420);
        lblMessaggio.setStyle("-fx-font-size: 13px; -fx-text-fill: #334155;");

        VBox contenuto = new VBox(12, lblTitolo, lblMessaggio);
        contenuto.setPadding(new Insets(10, 12, 6, 12));

        DialogPane pannello = dialogo.getDialogPane();
        pannello.setContent(contenuto);
        pannello.setStyle(
                "-fx-background-color: #ffffff; " +
                "-fx-background-radius: 16; " +
                "-fx-border-color: #cbd5e1; " +
                "-fx-border-width: 1; " +
                "-fx-border-radius: 16; " +
                "-fx-padding: 16;");
        if (pannello.getScene() != null) {
            pannello.getScene().setFill(Color.TRANSPARENT);
        }

        Button btnOk = (Button) pannello.lookupButton(pulsanteOk);
        btnOk.setStyle(
                "-fx-background-color: #1d63dc; " +
                "-fx-text-fill: white; " +
                "-fx-font-weight: bold; " +
                "-fx-background-radius: 8; " +
                "-fx-padding: 8 20 8 20;");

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
        ButtonType pulsanteOk = new ButtonType("OK", ButtonData.OK_DONE);
        Alert dialogo = new Alert(AlertType.INFORMATION, "", pulsanteOk);
        dialogo.setTitle("Informazione");
        dialogo.setHeaderText(null);
        dialogo.setGraphic(null);
        dialogo.initStyle(StageStyle.TRANSPARENT);

        Label lblTitolo = new Label("Informazione");
        lblTitolo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Label lblMessaggio = new Label(messaggio);
        lblMessaggio.setWrapText(true);
        lblMessaggio.setMaxWidth(420);
        lblMessaggio.setStyle("-fx-font-size: 13px; -fx-text-fill: #334155;");

        VBox contenuto = new VBox(12, lblTitolo, lblMessaggio);
        contenuto.setPadding(new Insets(10, 12, 6, 12));

        DialogPane pannello = dialogo.getDialogPane();
        pannello.setContent(contenuto);
        pannello.setStyle(
                "-fx-background-color: #ffffff; " +
                "-fx-background-radius: 16; " +
                "-fx-border-color: #cbd5e1; " +
                "-fx-border-width: 1; " +
                "-fx-border-radius: 16; " +
                "-fx-padding: 16;");
        if (pannello.getScene() != null) {
            pannello.getScene().setFill(Color.TRANSPARENT);
        }

        Button btnOk = (Button) pannello.lookupButton(pulsanteOk);
        btnOk.setStyle(
                "-fx-background-color: #1d63dc; " +
                "-fx-text-fill: white; " +
                "-fx-font-weight: bold; " +
                "-fx-background-radius: 8; " +
                "-fx-padding: 8 20 8 20;");

        dialogo.showAndWait();
    }

    /**
     * @brief Mostra all'utente il messaggio di conferma di invio dell'e-mail (IU3.1-IU3.9).
     *
     * Viene invocato esclusivamente quando un'e-mail e' stata inviata correttamente,
     * mostrando all'utente la notifica di successo «E-mail inviata».
     *
     * @param[in] messaggio Testo di conferma da visualizzare (es. "E-mail inviata").
     * @pre `messaggio != null && !messaggio.trim().isEmpty()`.
     * @post Il pop-up di conferma «E-mail inviata» viene mostrato all'utente nell'interfaccia.
     */
    public void mostraSuccesso(String messaggio) {
        ButtonType pulsanteOk = new ButtonType("OK", ButtonData.OK_DONE);
        Alert dialogo = new Alert(AlertType.INFORMATION, "", pulsanteOk);
        dialogo.setTitle("Conferma");
        dialogo.setHeaderText(null);
        dialogo.setGraphic(null);
        dialogo.initStyle(StageStyle.TRANSPARENT);

        Label lblTitolo = new Label("Conferma");
        lblTitolo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Label lblMessaggio = new Label(messaggio);
        lblMessaggio.setWrapText(true);
        lblMessaggio.setMaxWidth(420);
        lblMessaggio.setStyle("-fx-font-size: 13px; -fx-text-fill: #334155;");

        VBox contenuto = new VBox(12, lblTitolo, lblMessaggio);
        contenuto.setPadding(new Insets(10, 12, 6, 12));

        DialogPane pannello = dialogo.getDialogPane();
        pannello.setContent(contenuto);
        pannello.setStyle(
                "-fx-background-color: #ffffff; " +
                "-fx-background-radius: 16; " +
                "-fx-border-color: #cbd5e1; " +
                "-fx-border-width: 1; " +
                "-fx-border-radius: 16; " +
                "-fx-padding: 16;");
        if (pannello.getScene() != null) {
            pannello.getScene().setFill(Color.TRANSPARENT);
        }

        Button btnOk = (Button) pannello.lookupButton(pulsanteOk);
        btnOk.setStyle(
                "-fx-background-color: #1d63dc; " +
                "-fx-text-fill: white; " +
                "-fx-font-weight: bold; " +
                "-fx-background-radius: 8; " +
                "-fx-padding: 8 20 8 20;");

        dialogo.showAndWait();
    }
}