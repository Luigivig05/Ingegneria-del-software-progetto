/**
 * @file SchermataHome.java
 * @brief Definizione della classe SchermataHome.
 *
 * Modella la schermata iniziale di riepilogo dell'applicazione, recuperando
 * i dati sintetici da ServizioAule, ServizioDocenti e ServizioPrenotazioni
 * per presentarli all'utente all'avvio.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.interfaccia;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import prenotazioneaule.logica.ServizioAule;
import prenotazioneaule.logica.ServizioDocenti;
import prenotazioneaule.logica.ServizioPrenotazioni;
import prenotazioneaule.modello.FiltroPrenotazioni;
import prenotazioneaule.modello.FormatiDataOra;
import prenotazioneaule.modello.Prenotazione;

/**
 * @brief Vista iniziale di riepilogo dell'applicazione (IU1.1a).
 *
 * Presenta una panoramica sullo stato del sistema (aule, docenti e
 * prenotazioni) interrogando ServizioAule, ServizioDocenti e
 * ServizioPrenotazioni.
 *
 * @see ServizioAule
 * @see ServizioDocenti
 * @see ServizioPrenotazioni
 */
public class SchermataHome extends VBox {

    private static final String STILE_SCHEDA = "-fx-background-color: white; -fx-border-color: #e2e8f0; "
            + "-fx-border-width: 1; -fx-background-radius: 10; -fx-border-radius: 10;";

    private ServizioAule servizioAule;
    private ServizioDocenti servizioDocenti;
    private ServizioPrenotazioni servizioPrenotazioni;

    private Label lblNumeroAule;
    private Label lblNumeroDocenti;
    private Label lblNumeroPrenotazioni;
    private TableView<Prenotazione> tabellaFuture;

    // Visibilità di package: le azioni sono collegate da FinestraPrincipale
    Button btnNuovaPrenotazione;
    Button btnVaiAPrenotazioni;

    /**
     * @brief Costruttore della schermata iniziale con i servizi di gestione.
     *
     * Associa alla schermata ServizioAule, ServizioDocenti e
     * ServizioPrenotazioni da cui ricavare i dati per il riepilogo.
     *
     * @param[in] servizioAule Servizio per la consultazione delle aule.
     * @param[in] servizioDocenti Servizio per la consultazione dei docenti.
     * @param[in] servizioPrenotazioni Servizio per la consultazione delle prenotazioni.
     * @pre `servizioAule != null && servizioDocenti != null && servizioPrenotazioni != null`.
     * @post La schermata è inizializzata con i servizi per aule, docenti e
     *       prenotazioni associati.
     */
    public SchermataHome(ServizioAule servizioAule, ServizioDocenti servizioDocenti,
                         ServizioPrenotazioni servizioPrenotazioni) {
        this.servizioAule = servizioAule;
        this.servizioDocenti = servizioDocenti;
        this.servizioPrenotazioni = servizioPrenotazioni;
        setSpacing(20);
        setPadding(new Insets(24));

        // Intestazione con titolo e pulsante rapido
        Label titoloPagina = new Label("HOME");
        titoloPagina.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        titoloPagina.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(titoloPagina, Priority.ALWAYS);
        btnNuovaPrenotazione = new Button("+ Nuova prenotazione");
        btnNuovaPrenotazione.setStyle("-fx-background-color: #1d63dc; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-padding: 9 18 9 18; -fx-background-radius: 8;");
        HBox intestazione = new HBox(12, titoloPagina, btnNuovaPrenotazione);
        intestazione.setAlignment(Pos.CENTER_LEFT);

        // Tre schede riepilogative (non cliccabili): titolo + numero
        lblNumeroAule = new Label("0");
        lblNumeroDocenti = new Label("0");
        lblNumeroPrenotazioni = new Label("0");
        String[] titoli = {"AULE CENSITE", "DOCENTI REGISTRATI", "PRENOTAZIONI IN ARCHIVIO"};
        Label[] numeri = {lblNumeroAule, lblNumeroDocenti, lblNumeroPrenotazioni};
        HBox rigaSchede = new HBox(16);
        for (int i = 0; i < titoli.length; i++) {
            Label titoloScheda = new Label(titoli[i]);
            titoloScheda.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #64748b;");
            numeri[i].setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
            VBox scheda = new VBox(8, titoloScheda, numeri[i]);
            scheda.setAlignment(Pos.CENTER_LEFT);
            scheda.setPadding(new Insets(18));
            scheda.setStyle(STILE_SCHEDA);
            HBox.setHgrow(scheda, Priority.ALWAYS);
            rigaSchede.getChildren().add(scheda);
        }

        // Agenda delle prenotazioni future
        Label titoloAgenda = new Label("Agenda Prenotazioni Future");
        titoloAgenda.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        titoloAgenda.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(titoloAgenda, Priority.ALWAYS);
        btnVaiAPrenotazioni = new Button("Vai a Prenotazioni ->");
        btnVaiAPrenotazioni.setStyle("-fx-background-color: transparent; -fx-text-fill: #1d63dc; -fx-font-weight: bold;");
        HBox intestazioneAgenda = new HBox(10, titoloAgenda, btnVaiAPrenotazioni);
        intestazioneAgenda.setAlignment(Pos.CENTER_LEFT);

        DateTimeFormatter fmtData = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_DATA);
        DateTimeFormatter fmtOra = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_ORA);
        tabellaFuture = new TableView<>();
        tabellaFuture.setPlaceholder(new Label("Nessuna prenotazione futura in programma."));
        tabellaFuture.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Prenotazione, String> colData = new TableColumn<>("DATA");
        colData.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFascia().getData().format(fmtData)));
        TableColumn<Prenotazione, String> colOrario = new TableColumn<>("ORARIO");
        colOrario.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getFascia().getOraInizio().format(fmtOra) + " - "
                + c.getValue().getFascia().getOraFine().format(fmtOra)));
        TableColumn<Prenotazione, String> colAula = new TableColumn<>("AULA");
        colAula.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAula().getCodice()));
        TableColumn<Prenotazione, String> colDocente = new TableColumn<>("DOCENTE");
        // Cognome e iniziale del nome (es. "Rossi M.")
        colDocente.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDocente().getCognome() + " " + c.getValue().getDocente().getNome().charAt(0) + "."));
        TableColumn<Prenotazione, String> colAttivita = new TableColumn<>("ATTIVITÀ");
        colAttivita.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getTipo() + " - " + c.getValue().getDenominazione()));
        TableColumn<Prenotazione, String> colStato = new TableColumn<>("STATO");
        colStato.setCellValueFactory(c -> new SimpleStringProperty("Futura"));
        tabellaFuture.getColumns().addAll(colData, colOrario, colAula, colDocente, colAttivita, colStato);
        VBox.setVgrow(tabellaFuture, Priority.ALWAYS);

        VBox riquadroAgenda = new VBox(12, intestazioneAgenda, tabellaFuture);
        riquadroAgenda.setPadding(new Insets(18));
        riquadroAgenda.setStyle(STILE_SCHEDA);
        VBox.setVgrow(riquadroAgenda, Priority.ALWAYS);

        getChildren().addAll(intestazione, rigaSchede, riquadroAgenda);
        visualizza();
    }

    /**
     * @brief Visualizza il riepilogo iniziale dell'applicazione (IU1.1a).
     *
     * Recupera le informazioni aggregate tramite ServizioAule, ServizioDocenti
     * e ServizioPrenotazioni e le mostra nella schermata principale.
     *
     * @post La schermata mostra il riepilogo aggiornato di aule, docenti e
     *       prenotazioni del sistema.
     */
    public void visualizza() {
        List<Prenotazione> tutte = servizioPrenotazioni.elenca(new FiltroPrenotazioni(null, null, null, null, null, null));
        // L'agenda mostra solo le prenotazioni future (elenca le restituisce già in ordine cronologico)
        List<Prenotazione> future = new ArrayList<>();
        LocalDateTime adesso = LocalDateTime.now();
        for (Prenotazione p : tutte) {
            if (p.isFutura(adesso)) {
                future.add(p);
            }
        }
        lblNumeroAule.setText(String.valueOf(servizioAule.elenco().size()));
        lblNumeroDocenti.setText(String.valueOf(servizioDocenti.elenco().size()));
        lblNumeroPrenotazioni.setText(String.valueOf(tutte.size()));
        tabellaFuture.setItems(FXCollections.observableArrayList(future));
    }
}
