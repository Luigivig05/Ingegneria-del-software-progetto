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

import java.util.Optional;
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
 * @brief Finestra modale che chiede conferma all'utente prima di
 *        un'operazione irreversibile (IU3.4, IU3.5, FI1.2b, FI1.3b, FI2.3b, FI4.3, NF10).
 *
 * Mostra all'utente un messaggio descrittivo dell'azione richiesta (ad esempio
 * l'eliminazione di un'aula, di un docente, di una prenotazione o delle
 * occorrenze future di una serie ricorrente, oppure la riduzione della capienza
 * di un'aula) e consente di confermare o annullare esplicitamente l'operazione.
 *
 * @see GestoreMessaggi
 */
public class FinestraConferma {
    private String messaggio;
    // La finestra parte sempre non confermata finché l'utente non sceglie esplicitamente
    private boolean confermata;

    /**
     * @brief Costruttore della finestra di conferma con il messaggio specificato.
     *
     * Inizializza la finestra con il testo da sottoporre all'utente, impostando
     * inizialmente lo stato di conferma a false.
     *
     * @param[in] messaggio Testo della richiesta di conferma da mostrare all'utente.
     * @pre `messaggio != null && !messaggio.trim().isEmpty()`.
     * @post La finestra di conferma e' inizializzata con il testo `messaggio`
     *       e non risulta ancora confermata.
     */
    public FinestraConferma(String messaggio) {
        this.messaggio = messaggio;
        this.confermata = false;
    }

    /**
     * @brief Mostra la finestra di dialogo e attende la scelta dell'utente (IU3.4, IU3.5, NF10).
     *
     * Blocca l'interazione con la finestra sottostante finche' l'utente non
     * conferma o annulla l'operazione richiesta, oppure chiude la finestra.
     *
     * @return `true` se l'utente conferma esplicitamente l'operazione, `false` se
     *         l'utente annulla o chiude la finestra.
     * @post Il valore restituito riflette la scelta effettuata dall'utente
     *       prima della chiusura della finestra.
     */
    public boolean mostra() {
        // Pulsanti personalizzati per sostituire OK/Cancel predefiniti (NF10)
        ButtonType pulsanteConferma = new ButtonType("Conferma", ButtonData.OK_DONE);
        ButtonType pulsanteAnnulla = new ButtonType("Annulla", ButtonData.CANCEL_CLOSE);

        Alert dialogo = new Alert(AlertType.CONFIRMATION, "", pulsanteConferma, pulsanteAnnulla);
        dialogo.setTitle("Conferma operazione");
        dialogo.setHeaderText(null);
        dialogo.setGraphic(null);

        // Rimuove la cornice rettangolare del sistema operativo per mostrare i bordi rotondi
        dialogo.initStyle(StageStyle.TRANSPARENT);

        Label lblTitolo = new Label("Conferma operazione");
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

        Button btnConferma = (Button) pannello.lookupButton(pulsanteConferma);
        btnConferma.setStyle(
                "-fx-background-color: #1d63dc; " +
                "-fx-text-fill: white; " +
                "-fx-font-weight: bold; " +
                "-fx-background-radius: 8; " +
                "-fx-padding: 8 16 8 16;");

        Button btnAnnulla = (Button) pannello.lookupButton(pulsanteAnnulla);
        btnAnnulla.setStyle(
                "-fx-background-color: #ffffff; " +
                "-fx-text-fill: #334155; " +
                "-fx-border-color: #cbd5e1; " +
                "-fx-border-radius: 8; " +
                "-fx-background-radius: 8; " +
                "-fx-padding: 8 16 8 16;");

        // Blocca la finestra sottostante e restituisce true solo se viene premuto "Conferma"
        Optional<ButtonType> scelta = dialogo.showAndWait();
        confermata = scelta.isPresent() && scelta.get() == pulsanteConferma;
        return confermata;
    }
}