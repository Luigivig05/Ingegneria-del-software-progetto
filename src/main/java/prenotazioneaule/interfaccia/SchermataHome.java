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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Callback;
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
        String[] icone = {"aule", "docenti", "prenotazioni"};
        HBox rigaSchede = new HBox(16);
        for (int i = 0; i < titoli.length; i++) {
            Label titoloScheda = new Label(titoli[i]);
            titoloScheda.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #64748b;");
            numeri[i].setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
            // Icona della sezione in un riquadro azzurro, a sinistra del titolo e del numero
            ImageView icona = new ImageView(new Image(
                    SchermataHome.class.getResourceAsStream("immagini/" + icone[i] + "_scheda.png")));
            icona.setFitWidth(22);
            icona.setFitHeight(22);
            icona.setSmooth(true);
            StackPane riquadroIcona = new StackPane(icona);
            riquadroIcona.setMinSize(44, 44);
            riquadroIcona.setMaxSize(44, 44);
            riquadroIcona.setStyle("-fx-background-color: #eff6ff; -fx-background-radius: 12;");
            HBox scheda = new HBox(14, riquadroIcona, new VBox(4, titoloScheda, numeri[i]));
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
        String[] nomiGiorni = {"Lun", "Mar", "Mer", "Gio", "Ven", "Sab", "Dom"};
        tabellaFuture = new TableView<>();
        tabellaFuture.setPlaceholder(new Label("Nessuna prenotazione futura in programma."));
        tabellaFuture.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        // Stessa grafica dell'elenco in SchermataPrenotazioni
        tabellaFuture.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0; "
                + "-fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 4;");

        // Celle di testo con stile dedicato (es. monospace per date e orari)
        final Function<String, Callback<TableColumn<Prenotazione, String>, TableCell<Prenotazione, String>>> celleTesto =
                stile -> colonna -> new TableCell<Prenotazione, String>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(empty ? null : item);
                        setStyle(stile);
                        setAlignment(Pos.CENTER_LEFT);
                    }
                };

        TableColumn<Prenotazione, String> colData = new TableColumn<>("DATA");
        colData.setCellValueFactory(c -> {
            LocalDate d = c.getValue().getFascia().getData();
            return new SimpleStringProperty(d.format(fmtData) + " (" + nomiGiorni[d.getDayOfWeek().getValue() - 1] + ")");
        });
        colData.setCellFactory(celleTesto.apply("-fx-font-family: 'monospace'; -fx-font-size: 12px;"));

        TableColumn<Prenotazione, String> colOrario = new TableColumn<>("ORARIO");
        colOrario.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getFascia().getOraInizio().format(fmtOra) + " - "
                + c.getValue().getFascia().getOraFine().format(fmtOra)));
        colOrario.setCellFactory(celleTesto.apply("-fx-font-family: 'monospace'; -fx-font-size: 12px;"));

        // Aula: codice in grassetto blu, come nell'elenco prenotazioni
        TableColumn<Prenotazione, String> colAula = new TableColumn<>("AULA");
        colAula.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAula().getCodice()));
        colAula.setCellFactory(celleTesto.apply("-fx-font-weight: bold; -fx-text-fill: #2563eb;"));

        TableColumn<Prenotazione, String> colDocente = new TableColumn<>("DOCENTE");
        colDocente.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDocente().getCognome() + " " + c.getValue().getDocente().getNome()));
        colDocente.setCellFactory(celleTesto.apply("-fx-font-size: 12px; -fx-font-weight: 500; -fx-text-fill: #1e293b;"));

        // Attivita': etichetta colorata del tipo (come in SchermataPrenotazioni) e denominazione
        TableColumn<Prenotazione, Prenotazione> colAttivita = new TableColumn<>("ATTIVITÀ & TITOLO");
        colAttivita.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));
        colAttivita.setCellFactory(colonna -> new TableCell<Prenotazione, Prenotazione>() {
            @Override
            protected void updateItem(Prenotazione p, boolean empty) {
                super.updateItem(p, empty);
                if (empty || p == null) {
                    setGraphic(null);
                    return;
                }
                String colori;
                switch (p.getTipo()) {
                    case LEZIONE:
                        colori = "#fffbeb; -fx-text-fill: #92400e; -fx-border-color: #fde68a;";
                        break;
                    case ESAME:
                        colori = "#faf5ff; -fx-text-fill: #6b21a8; -fx-border-color: #e9d5ff;";
                        break;
                    case SEMINARIO:
                        colori = "#eff6ff; -fx-text-fill: #1e40af; -fx-border-color: #bfdbfe;";
                        break;
                    default:
                        colori = "#f1f5f9; -fx-text-fill: #334155; -fx-border-color: #e2e8f0;";
                }
                Label badge = new Label(p.getTipo().getEtichetta());
                badge.setMinWidth(Region.USE_PREF_SIZE);
                badge.setStyle("-fx-background-color: " + colori + " -fx-font-size: 11px; -fx-font-weight: bold; "
                        + "-fx-padding: 1 6 1 6; -fx-border-radius: 4; -fx-background-radius: 4;");
                Label titolo = new Label(p.getDenominazione());
                titolo.setStyle("-fx-font-size: 12px; -fx-font-weight: 500; -fx-text-fill: #1e293b;");
                HBox contenuto = new HBox(6, badge, titolo);
                contenuto.setAlignment(Pos.CENTER_LEFT);
                setGraphic(contenuto);
            }
        });

        // Stato: serie (se ricorrente) ed etichetta verde "Futura"
        TableColumn<Prenotazione, Prenotazione> colStato = new TableColumn<>("SERIE / STATO");
        colStato.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));
        colStato.setCellFactory(colonna -> new TableCell<Prenotazione, Prenotazione>() {
            @Override
            protected void updateItem(Prenotazione p, boolean empty) {
                super.updateItem(p, empty);
                if (empty || p == null) {
                    setGraphic(null);
                    return;
                }
                VBox contenuto = new VBox(3);
                if (p.isRicorrente()) {
                    Label badgeSerie = new Label("Serie " + p.getSerie().getCodice());
                    badgeSerie.setMinWidth(Region.USE_PREF_SIZE);
                    badgeSerie.setStyle("-fx-background-color: #eef2ff; -fx-text-fill: #4338ca; "
                            + "-fx-border-color: #c7d2fe; -fx-font-family: 'monospace'; -fx-font-size: 10px; "
                            + "-fx-font-weight: bold; -fx-padding: 1 6 1 6; -fx-border-radius: 4; -fx-background-radius: 4;");
                    contenuto.getChildren().add(badgeSerie);
                }
                Label badgeStato = new Label("Futura");
                badgeStato.setMinWidth(Region.USE_PREF_SIZE);
                badgeStato.setStyle("-fx-background-color: #d1fae5; -fx-text-fill: #065f46; -fx-font-size: 10px; "
                        + "-fx-font-weight: bold; -fx-padding: 1 8 1 8; -fx-background-radius: 999;");
                contenuto.getChildren().add(badgeStato);
                setGraphic(contenuto);
            }
        });

        tabellaFuture.getColumns().addAll(colData, colOrario, colAula, colDocente, colAttivita, colStato);
        // Intestazioni piccole e grigie, larghezze minime come nell'elenco prenotazioni
        double[] larghezzeMinime = {120, 100, 60, 120, 190, 120};
        for (int i = 0; i < larghezzeMinime.length; i++) {
            TableColumn<Prenotazione, ?> colonna = tabellaFuture.getColumns().get(i);
            colonna.setMinWidth(larghezzeMinime[i]);
            Label intestazioneColonna = new Label(colonna.getText());
            intestazioneColonna.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #64748b;");
            colonna.setText(null);
            colonna.setGraphic(intestazioneColonna);
        }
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
