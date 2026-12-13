/**
 * @file FinestraPrincipale.java
 * @brief Definizione della classe FinestraPrincipale.
 *
 * Modella la finestra principale dell'applicazione, che organizza le diverse
 * schermate e la barra di stato condivisa in un'unica interfaccia grafica.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 13/12/2026
 * @version 1.1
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
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import prenotazioneaule.logica.EsitoSalvataggio;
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
            "-fx-background-color: #2563eb; -fx-text-fill: white; " +
            "-fx-font-weight: 500; -fx-font-size: 14px; -fx-padding: 10 14 10 14; " +
            "-fx-background-radius: 12; -fx-alignment: CENTER_LEFT;";
    private static final String STILE_INATTIVA =
            "-fx-background-color: transparent; -fx-text-fill: #334155; " +
            "-fx-font-weight: 500; -fx-font-size: 14px; -fx-padding: 10 14 10 14; " +
            "-fx-background-radius: 12; -fx-alignment: CENTER_LEFT;";

    private String titolo;
    private BarraStato barraStato;
    private SchermataHome home;
    private SchermataAule aule;
    private SchermataDocenti docenti;
    private SchermataPrenotazioni prenotazioni;

    /**
     * @brief Crea la finestra principale con la barra di stato condivisa e
     *        le quattro schermate (IU1.1a, IU1.1b).
     *
     * La barra di stato ricevuta e' la stessa istanza passata alle
     * schermate: in questo modo l'esito di ogni salvataggio da esse
     * comunicato compare nella barra visibile in fondo alla finestra.
     *
     * @pre `barraStato != null && home != null && aule != null
     *      && docenti != null && prenotazioni != null`.
     * @post La finestra e' associata a `barraStato` e alle quattro
     *       schermate, ed e' pronta per essere mostrata con #mostra.
     *
     * @param[in] barraStato Barra di stato condivisa con le schermate.
     * @param[in] home Schermata iniziale di riepilogo.
     * @param[in] aule Schermata di gestione delle aule.
     * @param[in] docenti Schermata di gestione dei docenti.
     * @param[in] prenotazioni Schermata di gestione delle prenotazioni.
     */
    public FinestraPrincipale(BarraStato barraStato, SchermataHome home,
                              SchermataAule aule, SchermataDocenti docenti,
                              SchermataPrenotazioni prenotazioni) {
        this.titolo = "Sistema di Prenotazione Aule Universitarie — DIEM UNISA";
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
        layoutPrincipale.setStyle("-fx-background-color: white;");

        // Barra superiore
        Label lblTitoloApp = new Label(
                "DIEM RoomManager — Sistema di Prenotazione Aule Universitarie (Università degli Studi di Salerno)");
        lblTitoloApp.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 12px; -fx-font-weight: 600;");
        lblTitoloApp.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(lblTitoloApp, Priority.ALWAYS);

        Label lblUtente = new Label("Utente: Segretario di Dipartimento");
        lblUtente.setStyle(
                "-fx-background-color: rgba(30, 58, 138, 0.6); -fx-text-fill: #bfdbfe; " +
                "-fx-border-color: rgba(29, 78, 216, 0.5); -fx-border-width: 1; " +
                "-fx-border-radius: 4; -fx-background-radius: 4; " +
                "-fx-padding: 2 10 2 10; -fx-font-size: 12px; -fx-font-weight: 500;");

        HBox barraSuperiore = new HBox(12, lblTitoloApp, lblUtente);
        barraSuperiore.setAlignment(Pos.CENTER_LEFT);
        barraSuperiore.setPadding(new Insets(8, 16, 8, 16));
        barraSuperiore.setStyle(
                "-fx-background-color: #0f172a; -fx-border-color: #1e293b; -fx-border-width: 0 0 1 0;");

        // Bottoni nel menù laterale
        final Button btnHome = new Button("Home");
        final Button btnPrenotazioni = new Button("Prenotazioni");
        final Button btnAule = new Button("Aule");
        final Button btnDocenti = new Button("Docenti");

        btnHome.setMaxWidth(Double.MAX_VALUE);
        btnPrenotazioni.setMaxWidth(Double.MAX_VALUE);
        btnAule.setMaxWidth(Double.MAX_VALUE);
        btnDocenti.setMaxWidth(Double.MAX_VALUE);

        btnHome.setStyle(STILE_ATTIVA);
        btnPrenotazioni.setStyle(STILE_INATTIVA);
        btnAule.setStyle(STILE_INATTIVA);
        btnDocenti.setStyle(STILE_INATTIVA);

        btnHome.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                btnHome.setStyle(STILE_ATTIVA);
                btnPrenotazioni.setStyle(STILE_INATTIVA);
                btnAule.setStyle(STILE_INATTIVA);
                btnDocenti.setStyle(STILE_INATTIVA);
                home.visualizza();
                layoutPrincipale.setCenter(home);
            }
        });

        btnPrenotazioni.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                btnHome.setStyle(STILE_INATTIVA);
                btnPrenotazioni.setStyle(STILE_ATTIVA);
                btnAule.setStyle(STILE_INATTIVA);
                btnDocenti.setStyle(STILE_INATTIVA);
                prenotazioni.visualizzaPrenotazioni(new FiltroPrenotazioni(null, null, null, null, null, null));
                layoutPrincipale.setCenter(prenotazioni);
            }
        });

        btnAule.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                btnHome.setStyle(STILE_INATTIVA);
                btnPrenotazioni.setStyle(STILE_INATTIVA);
                btnAule.setStyle(STILE_ATTIVA);
                btnDocenti.setStyle(STILE_INATTIVA);
                aule.visualizzaElenco();
                layoutPrincipale.setCenter(aule);
            }
        });

        btnDocenti.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                btnHome.setStyle(STILE_INATTIVA);
                btnPrenotazioni.setStyle(STILE_INATTIVA);
                btnAule.setStyle(STILE_INATTIVA);
                btnDocenti.setStyle(STILE_ATTIVA);
                docenti.visualizzaElenco();
                layoutPrincipale.setCenter(docenti);
            }
        });

        // Azioni dei pulsanti rapidi della schermata Home
        home.btnVaiAPrenotazioni.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                btnHome.setStyle(STILE_INATTIVA);
                btnPrenotazioni.setStyle(STILE_ATTIVA);
                btnAule.setStyle(STILE_INATTIVA);
                btnDocenti.setStyle(STILE_INATTIVA);
                prenotazioni.visualizzaPrenotazioni(new FiltroPrenotazioni(null, null, null, null, null, null));
                layoutPrincipale.setCenter(prenotazioni);
            }
        });

        home.btnNuovaPrenotazione.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                btnHome.setStyle(STILE_INATTIVA);
                btnPrenotazioni.setStyle(STILE_ATTIVA);
                btnAule.setStyle(STILE_INATTIVA);
                btnDocenti.setStyle(STILE_INATTIVA);
                prenotazioni.visualizzaPrenotazioni(new FiltroPrenotazioni(null, null, null, null, null, null));
                layoutPrincipale.setCenter(prenotazioni);
                prenotazioni.btnNuovaPrenotazione.fire();
            }
        });

        // Menù laterale sinistro
        Label lblSezioni = new Label("SEZIONI APPLICAZIONE");
        lblSezioni.setStyle(
                "-fx-text-fill: #94a3b8; -fx-font-size: 11px; " +
                "-fx-font-weight: bold; -fx-padding: 0 0 6 8;");

        VBox menuLaterale = new VBox(6, lblSezioni, btnHome, btnPrenotazioni, btnAule, btnDocenti);
        menuLaterale.setPrefWidth(288);
        menuLaterale.setPadding(new Insets(16));
        menuLaterale.setStyle(
                "-fx-background-color: #f8fafc; " +
                "-fx-border-color: #e2e8f0; -fx-border-width: 0 1 0 0;");

        // Composizione del BorderPane
        home.visualizza();
        layoutPrincipale.setTop(barraSuperiore);
        layoutPrincipale.setLeft(menuLaterale);
        layoutPrincipale.setCenter(home);
        layoutPrincipale.setBottom(barraStato);

        Stage stage = new Stage();
        stage.setTitle(titolo);
        stage.setMinWidth(1050);
        stage.setMinHeight(680);
        stage.setScene(new Scene(layoutPrincipale, 1200, 760));
        stage.show();
    }

    /**
     * @brief Aggiorna la barra di stato inferiore con l'esito di un salvataggio (IU1.1b).
     *
     * Delega l'aggiornamento visivo alla barra di stato associata alla finestra principale.
     *
     * @param[in] esito Esito del salvataggio dell'archivio da visualizzare.
     * @pre `esito != null`.
     * @post La barra di stato della finestra principale riflette l'esito fornito.
     */
    public void aggiornaBarraStato(EsitoSalvataggio esito) {
        this.barraStato.aggiorna(esito);
    }
}