/**
 * @file FinestraPrincipale.java
 * @brief Definizione della classe FinestraPrincipale.
 *
 * Modella la finestra principale dell'applicazione, che organizza le diverse
 * schermate e la barra di stato condivisa in un'unica interfaccia grafica.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.interfaccia;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.stage.Stage;
import prenotazioneaule.modello.FiltroPrenotazioni;

/**
 * @brief Contenitore grafico principale con le sezioni Home, Aule,
 *        Docenti e Prenotazioni e la barra di stato (IU1.1a, IU1.1b, NF10, NF12).
 *
 * Aggrega e coordina i pannelli delle quattro sezioni principali del sistema
 * insieme alla barra di stato inferiore, consentendo all'utente di navigare
 * tra le funzionalità e monitorare lo stato delle operazioni.
 *
 * @see BarraStato
 * @see SchermataHome
 * @see SchermataAule
 * @see SchermataDocenti
 * @see SchermataPrenotazioni
 */
public class FinestraPrincipale {
    private static final String STILE_ATTIVA =
            "-fx-background-color: #1d63dc; -fx-text-fill: white; " +
            "-fx-font-weight: bold; -fx-padding: 8 16 8 16;";
    private static final String STILE_INATTIVA =
            "-fx-background-color: transparent; -fx-text-fill: #e2e8f0; " +
            "-fx-font-weight: bold; -fx-padding: 8 16 8 16;";

    private String titolo;
    private BarraStato barraStato;
    private SchermataHome home;
    private SchermataAule aule;
    private SchermataDocenti docenti;
    private SchermataPrenotazioni prenotazioni;

    /**
     * @brief Costruttore della finestra principale con le componenti dell'interfaccia.
     *
     * Associa alla finestra principale la barra di stato condivisa e i pannelli
     * delle quattro sezioni dell'applicazione.
     *
     * @param[in] barraStato Barra di stato condivisa creata all'avvio dell'applicazione.
     * @param[in] home Schermata iniziale di riepilogo e accesso rapido.
     * @param[in] aule Schermata dedicata alla gestione delle aule.
     * @param[in] docenti Schermata dedicata alla gestione dei docenti.
     * @param[in] prenotazioni Schermata dedicata alla gestione delle prenotazioni.
     * @pre `barraStato != null && home != null && aule != null && docenti != null && prenotazioni != null`.
     * @post La finestra principale è inizializzata con tutte le schermate e la
     *       barra di stato associate e pronte per la visualizzazione.
     */
    public FinestraPrincipale(BarraStato barraStato, SchermataHome home, SchermataAule aule,
                              SchermataDocenti docenti, SchermataPrenotazioni prenotazioni) {
        this.titolo = "Sistema di Prenotazione Aule Universitarie";
        this.barraStato = barraStato;
        this.home = home;
        this.aule = aule;
        this.docenti = docenti;
        this.prenotazioni = prenotazioni;
    }

    /**
     * @brief Rende visibile la finestra principale dell'applicazione (IU1.1a, IU1.1b).
     *
     * Visualizza l'interfaccia grafica principale a schermo permettendo all'utente
     * di interagire con le sezioni e visualizzare i messaggi nella barra di stato.
     *
     * @post La finestra principale è aperta e visibile sullo schermo.
     */
    public void mostra() {
        final BorderPane layoutPrincipale = new BorderPane();
        layoutPrincipale.setStyle("-fx-background-color: #f8fafc;");

        Label lblTitoloApp = new Label("Prenotazione Aule");
        lblTitoloApp.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
        lblTitoloApp.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(lblTitoloApp, Priority.ALWAYS);

        final Button btnHome = new Button("Home");
        final Button btnAule = new Button("Aule");
        final Button btnDocenti = new Button("Docenti");
        final Button btnPrenotazioni = new Button("Prenotazioni");

        aggiornaStilePulsanti(btnHome, btnHome, btnAule, btnDocenti, btnPrenotazioni);

        btnHome.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                aggiornaStilePulsanti(btnHome, btnHome, btnAule, btnDocenti, btnPrenotazioni);
                home.visualizza();
                layoutPrincipale.setCenter(home);
            }
        });

        btnAule.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                aggiornaStilePulsanti(btnAule, btnHome, btnAule, btnDocenti, btnPrenotazioni);
                aule.visualizzaElenco();
                layoutPrincipale.setCenter(aule);
            }
        });

        btnDocenti.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                aggiornaStilePulsanti(btnDocenti, btnHome, btnAule, btnDocenti, btnPrenotazioni);
                docenti.visualizzaElenco();
                layoutPrincipale.setCenter(docenti);
            }
        });

        btnPrenotazioni.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                aggiornaStilePulsanti(btnPrenotazioni, btnHome, btnAule, btnDocenti, btnPrenotazioni);
                prenotazioni.visualizzaPrenotazioni(new FiltroPrenotazioni(null, null, null, null, null, null));
                layoutPrincipale.setCenter(prenotazioni);
            }
        });

        HBox barraNavigazione = new HBox(8, lblTitoloApp, btnHome, btnAule, btnDocenti, btnPrenotazioni);
        barraNavigazione.setAlignment(Pos.CENTER_LEFT);
        barraNavigazione.setPadding(new Insets(12, 20, 12, 20));
        barraNavigazione.setStyle("-fx-background-color: #1e293b;");

        home.visualizza();
        layoutPrincipale.setTop(barraNavigazione);
        layoutPrincipale.setCenter(home);
        layoutPrincipale.setBottom(barraStato);

        Stage stage = new Stage();
        stage.setTitle(titolo);
        stage.setMinWidth(1050);
        stage.setMinHeight(680);
        stage.setScene(new Scene(layoutPrincipale, 1200, 760));
        stage.show();
    }

    private void aggiornaStilePulsanti(Button attivo, Button... pulsanti) {
        for (Button pulsante : pulsanti) {
            pulsante.setStyle(pulsante == attivo ? STILE_ATTIVA : STILE_INATTIVA);
        }
    }
}