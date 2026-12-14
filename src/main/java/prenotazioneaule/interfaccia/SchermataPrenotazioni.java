/**
 * @file SchermataPrenotazioni.java
 * @brief Definizione della classe SchermataPrenotazioni.
 *
 * Modella la schermata dedicata alla consultazione, ricerca delle disponibilità,
 * creazione, modifica e cancellazione delle prenotazioni, delegando le
 * operazioni a ServizioPrenotazioni, ServizioDisponibilita, ServizioAule e
 * ServizioDocenti.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.interfaccia;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import javafx.util.Callback;
import javafx.util.StringConverter;
import prenotazioneaule.logica.*;
import prenotazioneaule.modello.*;
import prenotazioneaule.persistenza.ErrorePersistenzaException;

/**
 * @brief Pannello per consultazione, ricerca delle disponibilità,
 *        creazione, modifica e cancellazione delle prenotazioni
 *        (IU1.5, IU2.2a, IU2.2b).
 *
 * Non contiene regole applicative: delega ogni operazione a
 * ServizioPrenotazioni e ServizioDisponibilita (avvalendosi di ServizioAule e
 * ServizioDocenti per le anagrafiche), richiede conferma per la cancellazione
 * tramite FinestraConferma, mostra i messaggi con GestoreMessaggi e aggiorna
 * BarraStato. In fase di modifica l'aula è mantenuta in sola lettura.
 *
 * @see ServizioPrenotazioni
 * @see ServizioDisponibilita
 * @see ServizioAule
 * @see ServizioDocenti
 * @see SchermataDiarioSettimanale
 * @see FinestraConferma
 * @see GestoreMessaggi
 * @see BarraStato
 */
public class SchermataPrenotazioni extends VBox {

    // Un testo valido contiene almeno una lettera o una cifra (non solo simboli o punteggiatura)
    private static final String TESTO_VALIDO = ".*[\\p{L}\\p{N}].*";

    // ---------- Stili ricavati dal prototipo HTML (palette Tailwind slate / blue / rose / amber) ----------
    private static final String STILE_TITOLO =
            "-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #0f172a;";
    private static final String STILE_INTESTAZIONE =
            "-fx-border-color: transparent transparent #e2e8f0 transparent; -fx-border-width: 0 0 1 0; "
            + "-fx-padding: 0 0 16 0;";
    private static final String STILE_BTN_PRIMARIO =
            "-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold; "
            + "-fx-padding: 8 16 8 16; -fx-background-radius: 12; -fx-cursor: hand;";
    private static final String STILE_BTN_SECONDARIO =
            "-fx-background-color: white; -fx-text-fill: #334155; -fx-font-size: 13px; -fx-font-weight: 500; "
            + "-fx-padding: 8 14 8 14; -fx-background-radius: 12; -fx-border-color: #cbd5e1; "
            + "-fx-border-radius: 12; -fx-cursor: hand;";
    private static final String STILE_BTN_PERICOLO =
            "-fx-background-color: #fff1f2; -fx-text-fill: #be123c; -fx-font-size: 13px; -fx-font-weight: 500; "
            + "-fx-padding: 8 14 8 14; -fx-background-radius: 12; -fx-border-color: #fecdd3; "
            + "-fx-border-radius: 12; -fx-cursor: hand;";
    private static final String STILE_BTN_SCURO =
            "-fx-background-color: #1e293b; -fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold; "
            + "-fx-padding: 8 16 8 16; -fx-background-radius: 12; -fx-cursor: hand;";
    private static final String STILE_PANNELLO =
            "-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-radius: 16; "
            + "-fx-background-radius: 16;";
    private static final String STILE_ETICHETTA_CAMPO =
            "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #334155;";
    private static final String STILE_INPUT =
            "-fx-background-color: white; -fx-border-color: #cbd5e1; -fx-border-radius: 12; "
            + "-fx-background-radius: 12; -fx-font-size: 13px;";
    private static final String STILE_INPUT_BLOCCATO =
            "-fx-background-color: #f1f5f9; -fx-text-fill: #475569; -fx-border-color: #cbd5e1; "
            + "-fx-border-radius: 12; -fx-background-radius: 12; -fx-font-size: 13px; -fx-opacity: 1;";
    private static final String STILE_ERRORE_CAMPO = "-fx-text-fill: #e11d48; -fx-font-size: 11px;";
    private static final String STILE_AULA_NORMALE =
            "-fx-background-color: white; -fx-border-color: #e2e8f0; -fx-border-radius: 8; "
            + "-fx-background-radius: 8; -fx-padding: 7 10 7 10; -fx-cursor: hand;";
    private static final String STILE_AULA_SELEZIONATA =
            "-fx-background-color: #eff6ff; -fx-border-color: #2563eb; -fx-border-radius: 8; "
            + "-fx-background-radius: 8; -fx-padding: 7 10 7 10; -fx-cursor: hand;";
    private static final String AMBITO_SOLO_OCCORRENZA = "Solo questa occorrenza";
    private static final String AMBITO_SERIE_FUTURA = "Tutte le occorrenze future della serie";

    private ServizioPrenotazioni servizioPrenotazioni;
    private ServizioDisponibilita servizioDisponibilita;
    private ServizioAule servizioAule;
    private ServizioDocenti servizioDocenti;
    private BarraStato barraStato;
    private Prenotazione prenotazioneSelezionata;
    private boolean flagRicorrenza;
    private LocalDate dataFineRicorrenza;

    // Vista A: elenco e filtri; Vista B: percorso guidato / modifica con diario settimanale
    private VBox vistaElenco;
    private VBox vistaPercorsoGuidato;
    private ScrollPane scrollPercorsoGuidato;

    // Visibilità di package: il pulsante è attivato da FinestraPrincipale (Home -> "+ Nuova prenotazione")
    Button btnNuovaPrenotazione;
    private Button btnModifica;
    private Button btnCancella;

    private TableView<Prenotazione> tabellaPrenotazioni;
    private Label lblTabellaVuota;

    private TextField txtFiltroAula;
    private TextField txtFiltroDocente;
    private ComboBox<TipoAttivita> cmbFiltroTipo;
    private DatePicker dpFiltroData;
    private ComboBox<LocalTime> cmbFiltroOraDa;
    private ComboBox<LocalTime> cmbFiltroOraA;
    private Label lblErroreFiltroOrario;

    // Filtri attivi: tipo e data passano da FiltroPrenotazioni, aula/docente (testo) e fascia
    // oraria (sovrapposizione, FI5.2d) sono applicati sull'elenco restituito
    private FiltroPrenotazioni filtroCorrente;
    private String testoFiltroAula;
    private String testoFiltroDocente;
    private LocalTime oraFiltroDa;
    private LocalTime oraFiltroA;

    private Label lblTitoloPercorso;
    private VBox boxPassaggio1;
    private VBox boxPassaggio2;
    private GridPane contenitoreEdifici;
    private VBox barraModifica;
    private VBox contenitoreDiario;

    // Barra di modifica della prenotazione futura (IU2.6a-c)
    private Label lblCodiceModifica;
    private TextField txtAulaModifica;
    private TextField txtDocenteModifica;
    private ComboBox<TipoAttivita> cmbTipoModifica;
    private TextField txtDenominazioneModifica;
    private HBox boxAmbitoSerie;
    private ComboBox<String> cmbAmbitoSerie;

    private Aula aulaCorrenteDiario;

    // Campi della barra di modifica aggiornati da impostaSlot
    private TextField txtDataModuloAttivo;
    private TextField txtOraInizioModuloAttivo;
    private ComboBox<LocalTime> cmbOraFineModuloAttivo;
    // Diario mostrato in questo momento (serve a impostaSlot per le ore di fine)
    private DiarioSettimanale diarioCorrente;

    // Visibilità di package: letti da SchermataDiarioSettimanale (settimana, docente e slot scelto)
    Docente docenteCorrenteDiario;
    LocalDate dataRiferimentoDiario;
    LocalDate dataSlotSelezionata;
    LocalTime oraInizioSlotSelezionata;
    LocalTime oraFineSlotSelezionata;
    boolean modalitaModificaDiario;

    /**
     * @brief Costruttore della schermata prenotazioni con i servizi e la barra di stato.
     *
     * Associa alla schermata ServizioPrenotazioni, ServizioDisponibilita,
     * ServizioAule, ServizioDocenti e la barra di stato su cui mostrare gli
     * aggiornamenti delle operazioni.
     *
     * @param[in] servizioPrenotazioni Servizio per la gestione delle prenotazioni.
     * @param[in] servizioDisponibilita Servizio per la verifica delle disponibilità e dei diari.
     * @param[in] servizioAule Servizio per la consultazione delle aule.
     * @param[in] servizioDocenti Servizio per la consultazione dei docenti.
     * @param[in] barraStato Barra di stato da aggiornare dopo le operazioni.
     * @pre `servizioPrenotazioni != null && servizioDisponibilita != null && servizioAule != null && servizioDocenti != null && barraStato != null`.
     * @post La schermata è inizializzata con tutti i servizi di gestione e la
     *       barra di stato associati.
     */
    public SchermataPrenotazioni(ServizioPrenotazioni servizioPrenotazioni,
                                 ServizioDisponibilita servizioDisponibilita,
                                 ServizioAule servizioAule, ServizioDocenti servizioDocenti,
                                 BarraStato barraStato) {
        this.servizioPrenotazioni = servizioPrenotazioni;
        this.servizioDisponibilita = servizioDisponibilita;
        this.servizioAule = servizioAule;
        this.servizioDocenti = servizioDocenti;
        this.barraStato = barraStato;
        this.prenotazioneSelezionata = null;
        this.flagRicorrenza = false;
        this.dataFineRicorrenza = null;
        this.filtroCorrente = new FiltroPrenotazioni(null, null, null, null, null, null);

        setSpacing(16);
        setPadding(new Insets(40, 28, 24, 28));
        setStyle("-fx-background-color: white;");

        final DateTimeFormatter fmtData = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_DATA);
        final DateTimeFormatter fmtOra = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_ORA);
        final String[] nomiGiorni = {"Lun", "Mar", "Mer", "Gio", "Ven", "Sab", "Dom"};

        // Celle per le tendine degli orari: il valore null corrisponde a "Qualsiasi"
        final Callback<ListView<LocalTime>, ListCell<LocalTime>> celleOrario = lv -> new ListCell<LocalTime>() {
            @Override
            protected void updateItem(LocalTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : (item == null ? "Qualsiasi" : item.format(fmtOra)));
            }
        };
        // Celle per le tendine del tipo di attività: il valore null corrisponde a "Tutte le attività"
        final Callback<ListView<TipoAttivita>, ListCell<TipoAttivita>> celleTipo = lv -> new ListCell<TipoAttivita>() {
            @Override
            protected void updateItem(TipoAttivita item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : (item == null ? "Tutte le attività" : item.getEtichetta()));
            }
        };
        List<LocalTime> oreInizio = new ArrayList<>();
        oreInizio.add(null);
        for (int h = 8; h <= 17; h++) {
            oreInizio.add(LocalTime.of(h, 0));
        }
        List<LocalTime> oreFine = new ArrayList<>();
        oreFine.add(null);
        for (int h = 9; h <= 18; h++) {
            oreFine.add(LocalTime.of(h, 0));
        }

        // =====================================================================
        // VISTA A: ELENCO E FILTRI PRENOTAZIONI (UC15-UC17)
        // =====================================================================
        Label titoloPagina = new Label("Prenotazioni");
        titoloPagina.setStyle(STILE_TITOLO);
        Region spazioIntestazione = new Region();
        HBox.setHgrow(spazioIntestazione, Priority.ALWAYS);
        this.btnNuovaPrenotazione = new Button("+ Nuova prenotazione");
        this.btnNuovaPrenotazione.setStyle(STILE_BTN_PRIMARIO);
        this.btnModifica = new Button("Modifica");
        this.btnModifica.setStyle(STILE_BTN_SECONDARIO);
        this.btnModifica.setDisable(true);
        this.btnCancella = new Button("Cancella");
        this.btnCancella.setStyle(STILE_BTN_PERICOLO);
        this.btnCancella.setDisable(true);
        for (Button b : new Button[]{this.btnNuovaPrenotazione, this.btnModifica, this.btnCancella}) {
            b.setMinWidth(Region.USE_PREF_SIZE);
        }
        HBox intestazione = new HBox(8, titoloPagina, spazioIntestazione,
                this.btnNuovaPrenotazione, this.btnModifica, this.btnCancella);
        intestazione.setAlignment(Pos.CENTER_LEFT);
        intestazione.setStyle(STILE_INTESTAZIONE);

        // --- Filtri combinabili (FI5.2a-i) ---
        Label lblFiltroAula = new Label("Filtra per Aula (codice o nome)");
        lblFiltroAula.setStyle(STILE_ETICHETTA_CAMPO);
        lblFiltroAula.setWrapText(true);
        lblFiltroAula.setMinHeight(Region.USE_PREF_SIZE);
        this.txtFiltroAula = new TextField();
        this.txtFiltroAula.setPromptText("Inizia a scrivere (es. F1, Ventre...)");
        this.txtFiltroAula.setStyle(STILE_INPUT);
        VBox boxFiltroAula = new VBox(4, lblFiltroAula, this.txtFiltroAula);

        Label lblFiltroDocente = new Label("Filtra per Docente (cognome o e-mail)");
        lblFiltroDocente.setStyle(STILE_ETICHETTA_CAMPO);
        lblFiltroDocente.setWrapText(true);
        lblFiltroDocente.setMinHeight(Region.USE_PREF_SIZE);
        this.txtFiltroDocente = new TextField();
        this.txtFiltroDocente.setPromptText("Inizia a scrivere (es. Ritrovato...)");
        this.txtFiltroDocente.setStyle(STILE_INPUT);
        VBox boxFiltroDocente = new VBox(4, lblFiltroDocente, this.txtFiltroDocente);

        Label lblFiltroTipo = new Label("Tipo Attività");
        lblFiltroTipo.setStyle(STILE_ETICHETTA_CAMPO);
        List<TipoAttivita> tipiConTutti = new ArrayList<>();
        tipiConTutti.add(null);
        Collections.addAll(tipiConTutti, TipoAttivita.values());
        this.cmbFiltroTipo = new ComboBox<>(FXCollections.observableArrayList(tipiConTutti));
        this.cmbFiltroTipo.setCellFactory(celleTipo);
        this.cmbFiltroTipo.setButtonCell(celleTipo.call(null));
        this.cmbFiltroTipo.setMaxWidth(Double.MAX_VALUE);
        this.cmbFiltroTipo.setStyle(STILE_INPUT);
        VBox boxFiltroTipo = new VBox(4, lblFiltroTipo, this.cmbFiltroTipo);

        GridPane rigaFiltri1 = new GridPane();
        rigaFiltri1.setHgap(12);
        for (int i = 0; i < 3; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(100.0 / 3);
            rigaFiltri1.getColumnConstraints().add(cc);
        }
        rigaFiltri1.add(boxFiltroAula, 0, 0);
        rigaFiltri1.add(boxFiltroDocente, 1, 0);
        rigaFiltri1.add(boxFiltroTipo, 2, 0);

        Label lblFiltroData = new Label("Data (GG/MM/AAAA)");
        lblFiltroData.setStyle(STILE_ETICHETTA_CAMPO);
        this.dpFiltroData = new DatePicker();
        this.dpFiltroData.setPromptText("gg/mm/aaaa");
        this.dpFiltroData.setShowWeekNumbers(false);
        this.dpFiltroData.setMaxWidth(Double.MAX_VALUE);
        this.dpFiltroData.setStyle(STILE_INPUT);
        VBox boxFiltroData = new VBox(4, lblFiltroData, this.dpFiltroData);

        Label lblFiltroDalle = new Label("Fascia Oraria - Dalle (08:00-18:00)");
        lblFiltroDalle.setStyle(STILE_ETICHETTA_CAMPO);
        lblFiltroDalle.setWrapText(true);
        lblFiltroDalle.setMinHeight(Region.USE_PREF_SIZE);
        this.cmbFiltroOraDa = new ComboBox<>(FXCollections.observableArrayList(oreInizio));
        this.cmbFiltroOraDa.setCellFactory(celleOrario);
        this.cmbFiltroOraDa.setButtonCell(celleOrario.call(null));
        this.cmbFiltroOraDa.setMaxWidth(Double.MAX_VALUE);
        this.cmbFiltroOraDa.setStyle(STILE_INPUT);
        VBox boxFiltroDalle = new VBox(4, lblFiltroDalle, this.cmbFiltroOraDa);

        Label lblFiltroAlle = new Label("Fascia Oraria - Alle (08:00-18:00)");
        lblFiltroAlle.setStyle(STILE_ETICHETTA_CAMPO);
        lblFiltroAlle.setWrapText(true);
        lblFiltroAlle.setMinHeight(Region.USE_PREF_SIZE);
        this.cmbFiltroOraA = new ComboBox<>(FXCollections.observableArrayList(oreFine));
        this.cmbFiltroOraA.setCellFactory(celleOrario);
        this.cmbFiltroOraA.setButtonCell(celleOrario.call(null));
        this.cmbFiltroOraA.setMaxWidth(Double.MAX_VALUE);
        this.cmbFiltroOraA.setStyle(STILE_INPUT);
        VBox boxFiltroAlle = new VBox(4, lblFiltroAlle, this.cmbFiltroOraA);

        Button btnCerca = new Button("Cerca");
        btnCerca.setStyle(STILE_BTN_SCURO);
        btnCerca.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(btnCerca, Priority.ALWAYS);
        Button btnAzzeraFiltri = new Button("Azzera Filtri");
        btnAzzeraFiltri.setStyle(STILE_BTN_SECONDARIO);
        btnAzzeraFiltri.setMinWidth(Region.USE_PREF_SIZE);
        HBox boxPulsantiFiltri = new HBox(8, btnCerca, btnAzzeraFiltri);
        boxPulsantiFiltri.setAlignment(Pos.BOTTOM_LEFT);

        GridPane rigaFiltri2 = new GridPane();
        rigaFiltri2.setHgap(12);
        for (int i = 0; i < 4; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(25);
            rigaFiltri2.getColumnConstraints().add(cc);
        }
        rigaFiltri2.add(boxFiltroData, 0, 0);
        rigaFiltri2.add(boxFiltroDalle, 1, 0);
        rigaFiltri2.add(boxFiltroAlle, 2, 0);
        rigaFiltri2.add(boxPulsantiFiltri, 3, 0);
        GridPane.setValignment(boxPulsantiFiltri, javafx.geometry.VPos.BOTTOM);

        this.lblErroreFiltroOrario = new Label();
        this.lblErroreFiltroOrario.setStyle("-fx-text-fill: #e11d48; -fx-font-size: 12px; -fx-font-weight: 500;");
        this.lblErroreFiltroOrario.setText("");
        this.lblErroreFiltroOrario.setVisible(false);

        VBox pannelloFiltri = new VBox(12, rigaFiltri1, rigaFiltri2, this.lblErroreFiltroOrario);
        pannelloFiltri.setPadding(new Insets(16));
        pannelloFiltri.setStyle(STILE_PANNELLO);

        // --- Autocompletamento filtri aula e docente (IU1.4b) ---
        final ContextMenu suggerimentiAula = new ContextMenu();
        this.txtFiltroAula.textProperty().addListener((obs, vecchio, nuovo) -> {
            suggerimentiAula.getItems().clear();
            String testo = nuovo == null ? "" : nuovo.trim().toLowerCase();
            if (testo.isEmpty() || !txtFiltroAula.isFocused()) {
                suggerimentiAula.hide();
                return;
            }
            for (Aula a : servizioAule.elenco()) {
                if (a.getCodice().toLowerCase().contains(testo) || a.getNome().toLowerCase().contains(testo)) {
                    final String codice = a.getCodice();
                    MenuItem voce = new MenuItem(a.getCodice() + " - " + a.getNome() + "     " + a.getEdificio());
                    voce.setOnAction(ev -> {
                        txtFiltroAula.setText(codice);
                        suggerimentiAula.hide();
                    });
                    suggerimentiAula.getItems().add(voce);
                }
            }
            if (suggerimentiAula.getItems().isEmpty()) {
                suggerimentiAula.hide();
            } else {
                suggerimentiAula.show(txtFiltroAula, Side.BOTTOM, 0, 0);
            }
        });
        final ContextMenu suggerimentiDocente = new ContextMenu();
        this.txtFiltroDocente.textProperty().addListener((obs, vecchio, nuovo) -> {
            suggerimentiDocente.getItems().clear();
            String testo = nuovo == null ? "" : nuovo.trim().toLowerCase();
            if (testo.isEmpty() || !txtFiltroDocente.isFocused()) {
                suggerimentiDocente.hide();
                return;
            }
            for (Docente d : servizioDocenti.elenco()) {
                if (d.getCognome().toLowerCase().contains(testo) || d.getEmail().toLowerCase().contains(testo)) {
                    final String cognome = d.getCognome();
                    MenuItem voce = new MenuItem(d.getCognome() + " " + d.getNome() + "     " + d.getEmail());
                    voce.setOnAction(ev -> {
                        txtFiltroDocente.setText(cognome);
                        suggerimentiDocente.hide();
                    });
                    suggerimentiDocente.getItems().add(voce);
                }
            }
            if (suggerimentiDocente.getItems().isEmpty()) {
                suggerimentiDocente.hide();
            } else {
                suggerimentiDocente.show(txtFiltroDocente, Side.BOTTOM, 0, 0);
            }
        });

        // --- Tabella prenotazioni (FI5.1a, IU1.4a) ---
        this.tabellaPrenotazioni = new TableView<>();
        this.lblTabellaVuota = new Label("Nessuna prenotazione presente.");
        this.lblTabellaVuota.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");
        this.tabellaPrenotazioni.setPlaceholder(this.lblTabellaVuota);
        this.tabellaPrenotazioni.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        this.tabellaPrenotazioni.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0; "
                + "-fx-border-radius: 16; -fx-background-radius: 16; -fx-padding: 4;");

        // Celle di testo con stile dedicato (es. monospace per codici, date e orari)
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

        TableColumn<Prenotazione, Void> colSel = new TableColumn<>("SEL.");
        colSel.setMinWidth(45);
        colSel.setMaxWidth(50);
        colSel.setSortable(false);
        colSel.setCellFactory(colonna -> new TableCell<Prenotazione, Void>() {
            private final RadioButton radio = new RadioButton();
            {
                radio.setOnAction(ev -> tabellaPrenotazioni.getSelectionModel().select(getIndex()));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    radio.setSelected(getIndex() == tabellaPrenotazioni.getSelectionModel().getSelectedIndex());
                    setGraphic(radio);
                    setAlignment(Pos.CENTER);
                }
            }
        });

        TableColumn<Prenotazione, String> colCodice = new TableColumn<>("CODICE");
        colCodice.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodice()));
        colCodice.setCellFactory(celleTesto.apply(
                "-fx-font-family: 'monospace'; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #1e293b;"));

        TableColumn<Prenotazione, String> colData = new TableColumn<>("DATA");
        colData.setCellValueFactory(c -> {
            LocalDate d = c.getValue().getFascia().getData();
            return new SimpleStringProperty(d.format(fmtData) + " (" + nomiGiorni[d.getDayOfWeek().getValue() - 1] + ")");
        });
        colData.setCellFactory(celleTesto.apply("-fx-font-family: 'monospace'; -fx-font-size: 12px;"));

        TableColumn<Prenotazione, String> colOrario = new TableColumn<>("FASCIA ORARIA");
        colOrario.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getFascia().getOraInizio().format(fmtOra) + " - "
                + c.getValue().getFascia().getOraFine().format(fmtOra)));
        colOrario.setCellFactory(celleTesto.apply("-fx-font-family: 'monospace'; -fx-font-size: 12px;"));

        TableColumn<Prenotazione, String> colAula = new TableColumn<>("AULA");
        colAula.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAula().getCodice()));
        colAula.setCellFactory(celleTesto.apply("-fx-font-weight: bold; -fx-text-fill: #2563eb;"));

        TableColumn<Prenotazione, String> colDocente = new TableColumn<>("DOCENTE");
        colDocente.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDocente().getCognome() + " " + c.getValue().getDocente().getNome()));
        colDocente.setCellFactory(celleTesto.apply("-fx-font-size: 12px; -fx-font-weight: 500; -fx-text-fill: #1e293b;"));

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
                // Badge colorato del tipo di attività come nel prototipo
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

        TableColumn<Prenotazione, Prenotazione> colSerieStato = new TableColumn<>("SERIE / STATO");
        colSerieStato.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));
        colSerieStato.setCellFactory(colonna -> new TableCell<Prenotazione, Prenotazione>() {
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
                badgeStato.setStyle("-fx-background-color: #d1fae5; -fx-text-fill: #065f46; -fx-font-size: 10px; "
                        + "-fx-font-weight: bold; -fx-padding: 1 8 1 8; -fx-background-radius: 999;");
                contenuto.getChildren().add(badgeStato);
                setGraphic(contenuto);
            }
        });

        this.tabellaPrenotazioni.getColumns().addAll(colSel, colCodice, colData, colOrario,
                colAula, colDocente, colAttivita, colSerieStato);
        double[] larghezzeMinime = {45, 100, 120, 100, 55, 105, 170, 115};
        for (int i = 0; i < larghezzeMinime.length; i++) {
            TableColumn<Prenotazione, ?> colonna = this.tabellaPrenotazioni.getColumns().get(i);
            colonna.setMinWidth(larghezzeMinime[i]);
            Label intestazioneColonna = new Label(colonna.getText());
            intestazioneColonna.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #64748b;");
            colonna.setText(null);
            colonna.setGraphic(intestazioneColonna);
        }
        VBox.setVgrow(this.tabellaPrenotazioni, Priority.ALWAYS);

        // IU4.1: Modifica e Cancella abilitati solo con una prenotazione futura selezionata
        this.tabellaPrenotazioni.getSelectionModel().selectedItemProperty().addListener((obs, vecchia, nuova) -> {
            prenotazioneSelezionata = nuova;
            tabellaPrenotazioni.refresh();
            boolean futura = nuova != null && nuova.isFutura(LocalDateTime.now());
            btnModifica.setDisable(!futura);
            btnCancella.setDisable(!futura);
        });

        btnCerca.setOnAction(e -> {
            suggerimentiAula.hide();
            suggerimentiDocente.hide();
            LocalTime dalle = cmbFiltroOraDa.getValue();
            LocalTime alle = cmbFiltroOraA.getValue();
            // FI5.2e: si rifiuta il filtro orario con un solo estremo o con fine non successiva all'inizio
            if ((dalle == null) != (alle == null)) {
                lblErroreFiltroOrario.setText("Compilare entrambi gli estremi della fascia oraria (Dalle e Alle).");
                lblErroreFiltroOrario.setVisible(true);
                return;
            }
            if (dalle != null && !alle.isAfter(dalle)) {
                lblErroreFiltroOrario.setText("L'ora di fine deve essere successiva all'ora di inizio.");
                lblErroreFiltroOrario.setVisible(true);
                return;
            }
            lblErroreFiltroOrario.setText("");
            lblErroreFiltroOrario.setVisible(false);
            String aula = txtFiltroAula.getText().trim();
            String docente = txtFiltroDocente.getText().trim();
            testoFiltroAula = aula.isEmpty() ? null : aula.toLowerCase();
            testoFiltroDocente = docente.isEmpty() ? null : docente.toLowerCase();
            oraFiltroDa = dalle;
            oraFiltroA = alle;
            filtroCorrente = new FiltroPrenotazioni(null, null, dpFiltroData.getValue(), null, null,
                    cmbFiltroTipo.getValue());
            visualizzaPrenotazioni(filtroCorrente);
        });

        // Un filtro nuovo fa azzerare tutti i campi in visualizzaPrenotazioni
        btnAzzeraFiltri.setOnAction(e -> visualizzaPrenotazioni(new FiltroPrenotazioni(null, null, null, null, null, null)));

        this.vistaElenco = new VBox(20, intestazione, pannelloFiltri, this.tabellaPrenotazioni);
        VBox.setVgrow(this.vistaElenco, Priority.ALWAYS);

        // =====================================================================
        // VISTA B: PERCORSO GUIDATO NUOVA PRENOTAZIONE / MODIFICA (UC12-UC14, UC19)
        // =====================================================================
        this.lblTitoloPercorso = new Label("Nuova Prenotazione - Percorso Guidato");
        this.lblTitoloPercorso.setStyle(STILE_TITOLO);
        Region spazioPercorso = new Region();
        HBox.setHgrow(spazioPercorso, Priority.ALWAYS);
        Button btnTornaElenco = new Button("Torna all'elenco Prenotazioni");
        btnTornaElenco.setStyle(STILE_BTN_SECONDARIO);
        btnTornaElenco.setMinWidth(Region.USE_PREF_SIZE);
        HBox intestazionePercorso = new HBox(12, this.lblTitoloPercorso, spazioPercorso, btnTornaElenco);
        intestazionePercorso.setAlignment(Pos.CENTER_LEFT);
        intestazionePercorso.setStyle(STILE_INTESTAZIONE);

        // --- Passaggio 1: docente responsabile e filtri di disponibilità ---
        Label lblPassaggio1 = new Label("PASSAGGIO 1 - DOCENTE RESPONSABILE E RICERCA AULE DISPONIBILI");
        lblPassaggio1.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
        Region spazioP1 = new Region();
        HBox.setHgrow(spazioP1, Priority.ALWAYS);
        Label astLegenda = new Label("*");
        astLegenda.setStyle("-fx-text-fill: #e11d48; -fx-font-weight: bold; -fx-font-size: 12px;");
        Label lblLegenda = new Label(" Campo obbligatorio");
        lblLegenda.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");
        HBox rigaTitoloP1 = new HBox(lblPassaggio1, spazioP1, astLegenda, lblLegenda);
        rigaTitoloP1.setAlignment(Pos.CENTER_LEFT);

        Label lblDocP1 = new Label("Docente Responsabile ");
        lblDocP1.setStyle(STILE_ETICHETTA_CAMPO);
        Label astDocP1 = new Label("*");
        astDocP1.setStyle("-fx-text-fill: #e11d48; -fx-font-weight: bold; -fx-font-size: 12px;");
        final ComboBox<Docente> cmbDocenteGuidato = new ComboBox<>();
        cmbDocenteGuidato.setPromptText("-- Seleziona un docente responsabile --");
        cmbDocenteGuidato.setMaxWidth(Double.MAX_VALUE);
        cmbDocenteGuidato.setStyle(STILE_INPUT);
        // Elenco completo dei docenti (caricato all'apertura del percorso) e vista filtrata mostrata nella tendina
        final ObservableList<Docente> docentiGuidato = FXCollections.observableArrayList();
        final FilteredList<Docente> docentiFiltrati = new FilteredList<>(docentiGuidato, d -> true);
        cmbDocenteGuidato.setItems(docentiFiltrati);
        // Tendina scrivibile: si sceglie dall'elenco oppure si digita cognome, nome o e-mail
        cmbDocenteGuidato.setEditable(true);
        // Stesso aspetto della tendina non scrivibile: campo di testo e freccia senza riquadro grigio
        cmbDocenteGuidato.getEditor().setStyle("-fx-background-color: transparent; -fx-prompt-text-fill: #1e293b; "
                + "-fx-font-size: 13px; -fx-padding: 4 0 4 8;");
        cmbDocenteGuidato.skinProperty().addListener((obs, vecchia, nuova) -> {
            Node freccia = cmbDocenteGuidato.lookup(".arrow-button");
            if (freccia != null) {
                freccia.setStyle("-fx-background-color: transparent;");
            }
        });
        cmbDocenteGuidato.setConverter(new StringConverter<Docente>() {
            @Override
            public String toString(Docente d) {
                return d == null ? "" : d.getCognome() + " " + d.getNome() + " (" + d.getEmail() + ")";
            }

            @Override
            public Docente fromString(String s) {
                // Il testo scritto vale solo se coincide con un docente dell'elenco
                String testo = s == null ? "" : s.trim();
                for (Docente d : docentiGuidato) {
                    if (toString(d).equalsIgnoreCase(testo)) {
                        return d;
                    }
                }
                return null;
            }
        });
        // A ogni lettera la tendina mostra solo i docenti che contengono il testo scritto
        cmbDocenteGuidato.getEditor().textProperty().addListener((obs, vecchio, testo) -> {
            Docente scelto = cmbDocenteGuidato.getValue();
            if (scelto != null && cmbDocenteGuidato.getConverter().toString(scelto).equals(testo)) {
                // Il testo è quello del docente appena scelto: l'elenco non va filtrato
                return;
            }
            final String cercato = testo == null ? "" : testo.trim().toLowerCase();
            // runLater: l'elenco si aggiorna dopo che la tendina ha finito di gestire il tasto premuto
            Platform.runLater(() -> {
                if (cmbDocenteGuidato.getValue() != null) {
                    // Si sta riscrivendo dopo aver scelto un docente: la scelta si annulla ma il testo scritto resta
                    String scritto = cmbDocenteGuidato.getEditor().getText();
                    cmbDocenteGuidato.setValue(null);
                    cmbDocenteGuidato.getEditor().setText(scritto);
                    cmbDocenteGuidato.getEditor().positionCaret(scritto.length());
                    return;
                }
                docentiFiltrati.setPredicate(d -> cercato.isEmpty()
                        || cmbDocenteGuidato.getConverter().toString(d).toLowerCase().contains(cercato));
                if (cmbDocenteGuidato.getEditor().isFocused() && !docentiFiltrati.isEmpty()) {
                    cmbDocenteGuidato.hide();
                    cmbDocenteGuidato.show();
                } else if (docentiFiltrati.isEmpty()) {
                    cmbDocenteGuidato.hide();
                }
            });
        });
        // Un clic nel campo apre subito la tendina (con tutti i docenti, se il campo è vuoto)
        cmbDocenteGuidato.getEditor().setOnMouseClicked(e -> cmbDocenteGuidato.show());
        final Label errDocente = new Label();
        errDocente.setStyle(STILE_ERRORE_CAMPO);
        errDocente.setWrapText(true);
        VBox boxDocP1 = new VBox(4, new HBox(lblDocP1, astDocP1), cmbDocenteGuidato, errDocente);

        Label lblDataP1 = new Label("Data (facoltativa)");
        lblDataP1.setStyle(STILE_ETICHETTA_CAMPO);
        final DatePicker dpDataGuidata = new DatePicker();
        dpDataGuidata.setPromptText("gg/mm/aaaa");
        dpDataGuidata.setShowWeekNumbers(false);
        dpDataGuidata.setMaxWidth(Double.MAX_VALUE);
        dpDataGuidata.setStyle(STILE_INPUT);
        // IU4.2: le date passate non sono selezionabili
        dpDataGuidata.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setDisable(empty || item.isBefore(LocalDate.now()));
            }
        });
        final Label errData = new Label();
        errData.setStyle(STILE_ERRORE_CAMPO);
        errData.setWrapText(true);
        VBox boxDataP1 = new VBox(4, lblDataP1, dpDataGuidata, errData);

        Label lblOrarioP1 = new Label("Ora Inizio / Fine (facolt.)");
        lblOrarioP1.setStyle(STILE_ETICHETTA_CAMPO);
        lblOrarioP1.setWrapText(true);
        lblOrarioP1.setMinHeight(Region.USE_PREF_SIZE);
        final ComboBox<LocalTime> cmbOraInizioGuidata = new ComboBox<>(FXCollections.observableArrayList(oreInizio));
        cmbOraInizioGuidata.setCellFactory(celleOrario);
        cmbOraInizioGuidata.setButtonCell(celleOrario.call(null));
        cmbOraInizioGuidata.setMaxWidth(Double.MAX_VALUE);
        cmbOraInizioGuidata.setStyle(STILE_INPUT + " -fx-font-size: 12px;");
        HBox.setHgrow(cmbOraInizioGuidata, Priority.ALWAYS);
        final ComboBox<LocalTime> cmbOraFineGuidata = new ComboBox<>(FXCollections.observableArrayList(oreFine));
        cmbOraFineGuidata.setCellFactory(celleOrario);
        cmbOraFineGuidata.setButtonCell(celleOrario.call(null));
        cmbOraFineGuidata.setMaxWidth(Double.MAX_VALUE);
        cmbOraFineGuidata.setStyle(STILE_INPUT + " -fx-font-size: 12px;");
        HBox.setHgrow(cmbOraFineGuidata, Priority.ALWAYS);
        final Label errOrario = new Label();
        errOrario.setStyle(STILE_ERRORE_CAMPO);
        errOrario.setWrapText(true);
        VBox boxOrarioP1 = new VBox(4, lblOrarioP1, new HBox(6, cmbOraInizioGuidata, cmbOraFineGuidata), errOrario);

        Label lblCapP1 = new Label("Capienza Minima");
        lblCapP1.setStyle(STILE_ETICHETTA_CAMPO);
        final TextField txtCapienzaGuidata = new TextField();
        txtCapienzaGuidata.setPromptText("Es. 80");
        txtCapienzaGuidata.setStyle(STILE_INPUT);
        // Capienza minima: solo cifre, al massimo 3
        txtCapienzaGuidata.setTextFormatter(new TextFormatter<String>(c -> c.getControlNewText().matches("\\d{0,3}") ? c : null));
        HBox.setHgrow(txtCapienzaGuidata, Priority.ALWAYS);
        Button btnCercaGuidata = new Button("Cerca");
        btnCercaGuidata.setStyle(STILE_BTN_PRIMARIO);
        btnCercaGuidata.setMinWidth(Region.USE_PREF_SIZE);
        final Label errCapienza = new Label();
        errCapienza.setStyle(STILE_ERRORE_CAMPO);
        errCapienza.setWrapText(true);
        HBox rigaCapienza = new HBox(8, txtCapienzaGuidata, btnCercaGuidata);
        rigaCapienza.setAlignment(Pos.CENTER_LEFT);
        VBox boxCapP1 = new VBox(4, lblCapP1, rigaCapienza, errCapienza);

        for (Label etichetta : new Label[]{errDocente, errData, errOrario, errCapienza}) {
            etichetta.setText("");
            etichetta.setVisible(false);
        }

        GridPane grigliaP1 = new GridPane();
        grigliaP1.setHgap(12);
        for (double percentuale : new double[]{32, 19, 27, 22}) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(percentuale);
            grigliaP1.getColumnConstraints().add(cc);
        }
        grigliaP1.add(boxDocP1, 0, 0);
        grigliaP1.add(boxDataP1, 1, 0);
        grigliaP1.add(boxOrarioP1, 2, 0);
        grigliaP1.add(boxCapP1, 3, 0);
        for (VBox box : new VBox[]{boxDocP1, boxDataP1, boxOrarioP1, boxCapP1}) {
            GridPane.setValignment(box, javafx.geometry.VPos.TOP);
        }

        // --- Passaggio 2: aule idonee raggruppate per edificio (FI3.1c) ---
        Label lblPassaggio2 = new Label("PASSAGGIO 2 - SELEZIONA EDIFICIO E AULA DISPONIBILE");
        lblPassaggio2.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #334155;");
        this.contenitoreEdifici = new GridPane();
        this.contenitoreEdifici.setHgap(12);
        this.contenitoreEdifici.setVgap(12);
        for (int i = 0; i < 3; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(100.0 / 3);
            this.contenitoreEdifici.getColumnConstraints().add(cc);
        }
        this.boxPassaggio2 = new VBox(12, lblPassaggio2, this.contenitoreEdifici);
        this.boxPassaggio2.setPadding(new Insets(12, 0, 0, 0));
        this.boxPassaggio2.setStyle("-fx-border-color: #e2e8f0 transparent transparent transparent; "
                + "-fx-border-width: 1 0 0 0;");
        this.boxPassaggio2.setVisible(false);

        this.boxPassaggio1 = new VBox(16, rigaTitoloP1, grigliaP1, this.boxPassaggio2);
        this.boxPassaggio1.setPadding(new Insets(16));
        this.boxPassaggio1.setStyle(STILE_PANNELLO);

        // --- Barra dedicata alla modifica di una prenotazione futura (IU2.6a-c, UC19) ---
        Label lblIstruzioniModifica = new Label(
                "MODIFICA PRENOTAZIONE FUTURA - CLICCA SU UNA CELLA LIBERA DEL DIARIO SETTIMANALE PER CAMBIARE GIORNO/ORARIO");
        lblIstruzioniModifica.setWrapText(true);
        lblIstruzioniModifica.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #78350f;");
        HBox.setHgrow(lblIstruzioniModifica, Priority.ALWAYS);
        lblIstruzioniModifica.setMaxWidth(Double.MAX_VALUE);
        this.lblCodiceModifica = new Label();
        this.lblCodiceModifica.setMinWidth(Region.USE_PREF_SIZE);
        this.lblCodiceModifica.setStyle("-fx-font-family: 'monospace'; -fx-font-size: 12px; -fx-font-weight: bold; "
                + "-fx-text-fill: #78350f; -fx-background-color: white; -fx-border-color: #fcd34d; "
                + "-fx-padding: 1 10 1 10; -fx-border-radius: 4; -fx-background-radius: 4;");
        HBox rigaTitoloModifica = new HBox(8, lblIstruzioniModifica, this.lblCodiceModifica);
        rigaTitoloModifica.setAlignment(Pos.CENTER_LEFT);

        Label lblAulaMod = new Label("Aula (sola lettura)");
        lblAulaMod.setWrapText(true);
        lblAulaMod.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #475569;");
        this.txtAulaModifica = new TextField();
        this.txtAulaModifica.setEditable(false);
        this.txtAulaModifica.setStyle(STILE_INPUT_BLOCCATO);
        Label lblDocMod = new Label("Docente (sola lettura)");
        lblDocMod.setWrapText(true);
        lblDocMod.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #475569;");
        this.txtDocenteModifica = new TextField();
        this.txtDocenteModifica.setEditable(false);
        this.txtDocenteModifica.setStyle(STILE_INPUT_BLOCCATO);
        Label lblTipoMod = new Label("Tipo Attività *");
        lblTipoMod.setStyle(STILE_ETICHETTA_CAMPO);
        this.cmbTipoModifica = new ComboBox<>(FXCollections.observableArrayList(TipoAttivita.values()));
        this.cmbTipoModifica.setCellFactory(celleTipo);
        this.cmbTipoModifica.setButtonCell(celleTipo.call(null));
        this.cmbTipoModifica.setMaxWidth(Double.MAX_VALUE);
        this.cmbTipoModifica.setStyle(STILE_INPUT);
        Label lblDenomMod = new Label("Denominazione Attività *");
        lblDenomMod.setStyle(STILE_ETICHETTA_CAMPO);
        this.txtDenominazioneModifica = new TextField();
        this.txtDenominazioneModifica.setStyle(STILE_INPUT);
        Label lblDataMod = new Label("Data Selezionata *");
        lblDataMod.setWrapText(true);
        lblDataMod.setStyle(STILE_ETICHETTA_CAMPO);
        this.txtDataModuloAttivo = new TextField();
        this.txtDataModuloAttivo.setEditable(false);
        this.txtDataModuloAttivo.setStyle(STILE_INPUT + " -fx-font-weight: 500;");

        GridPane grigliaModifica = new GridPane();
        grigliaModifica.setHgap(12);
        for (int i = 0; i < 6; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(100.0 / 6);
            grigliaModifica.getColumnConstraints().add(cc);
        }
        grigliaModifica.add(new VBox(4, lblAulaMod, this.txtAulaModifica), 0, 0);
        grigliaModifica.add(new VBox(4, lblDocMod, this.txtDocenteModifica), 1, 0);
        grigliaModifica.add(new VBox(4, lblTipoMod, this.cmbTipoModifica), 2, 0);
        grigliaModifica.add(new VBox(4, lblDenomMod, this.txtDenominazioneModifica), 3, 0, 2, 1);
        grigliaModifica.add(new VBox(4, lblDataMod, this.txtDataModuloAttivo), 5, 0);

        Label lblOraInizioMod = new Label("Ora Inizio:");
        lblOraInizioMod.setStyle(STILE_ETICHETTA_CAMPO);
        this.txtOraInizioModuloAttivo = new TextField();
        this.txtOraInizioModuloAttivo.setEditable(false);
        this.txtOraInizioModuloAttivo.setPrefWidth(72);
        this.txtOraInizioModuloAttivo.setMinWidth(72);
        this.txtOraInizioModuloAttivo.setStyle(STILE_INPUT_BLOCCATO + " -fx-font-family: 'monospace';");
        Label lblOraFineMod = new Label("Ora Fine *:");
        lblOraFineMod.setStyle(STILE_ETICHETTA_CAMPO);
        this.cmbOraFineModuloAttivo = new ComboBox<>();
        this.cmbOraFineModuloAttivo.setCellFactory(celleOrario);
        this.cmbOraFineModuloAttivo.setButtonCell(celleOrario.call(null));
        this.cmbOraFineModuloAttivo.setStyle(STILE_INPUT + " -fx-font-family: 'monospace';");
        this.cmbOraFineModuloAttivo.setMinWidth(100);
        // Il cambio dell'ora di fine aggiorna l'evidenziazione dello slot nel diario
        this.cmbOraFineModuloAttivo.valueProperty().addListener((obs, vecchia, nuova) -> {
            if (nuova != null && !nuova.equals(oraFineSlotSelezionata)) {
                oraFineSlotSelezionata = nuova;
                if (modalitaModificaDiario && aulaCorrenteDiario != null) {
                    visualizzaDiario(aulaCorrenteDiario, docenteCorrenteDiario, dataRiferimentoDiario);
                }
            }
        });
        HBox boxOraInizioMod = new HBox(8, lblOraInizioMod, this.txtOraInizioModuloAttivo);
        boxOraInizioMod.setAlignment(Pos.CENTER_LEFT);
        HBox boxOraFineMod = new HBox(8, lblOraFineMod, this.cmbOraFineModuloAttivo);
        boxOraFineMod.setAlignment(Pos.CENTER_LEFT);

        // Selettore ambito della modifica per le serie ricorrenti (IU2.6c, FI7.2a)
        Label lblAmbito = new Label("Ambito serie ricorrente:");
        lblAmbito.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #78350f;");
        this.cmbAmbitoSerie = new ComboBox<>(FXCollections.observableArrayList(
                AMBITO_SOLO_OCCORRENZA, AMBITO_SERIE_FUTURA));
        this.cmbAmbitoSerie.setStyle("-fx-background-color: transparent; -fx-font-size: 12px;");
        this.cmbAmbitoSerie.setMinWidth(270);
        lblAmbito.setMinWidth(Region.USE_PREF_SIZE);
        lblOraInizioMod.setMinWidth(Region.USE_PREF_SIZE);
        lblOraFineMod.setMinWidth(Region.USE_PREF_SIZE);
        this.boxAmbitoSerie = new HBox(8, lblAmbito, this.cmbAmbitoSerie);
        this.boxAmbitoSerie.setAlignment(Pos.CENTER_LEFT);
        this.boxAmbitoSerie.setPadding(new Insets(2, 10, 2, 10));
        this.boxAmbitoSerie.setStyle("-fx-background-color: white; -fx-border-color: #fcd34d; "
                + "-fx-border-radius: 12; -fx-background-radius: 12;");

        Button btnAnnullaModifica = new Button("Annulla");
        btnAnnullaModifica.setStyle(STILE_BTN_SECONDARIO);
        Button btnConfermaModifica = new Button("Conferma Modifica");
        btnConfermaModifica.setStyle(STILE_BTN_PRIMARIO);
        btnAnnullaModifica.setMinWidth(Region.USE_PREF_SIZE);
        btnConfermaModifica.setMinWidth(Region.USE_PREF_SIZE);
        FlowPane gruppoOrari = new FlowPane(16, 8, boxOraInizioMod, boxOraFineMod, this.boxAmbitoSerie);
        gruppoOrari.setMinWidth(0);
        HBox.setHgrow(gruppoOrari, Priority.ALWAYS);
        HBox gruppoPulsanti = new HBox(8, btnAnnullaModifica, btnConfermaModifica);
        gruppoPulsanti.setAlignment(Pos.CENTER_RIGHT);
        gruppoPulsanti.setMinWidth(Region.USE_PREF_SIZE);
        HBox rigaOrariModifica = new HBox(16, gruppoOrari, gruppoPulsanti);
        rigaOrariModifica.setAlignment(Pos.CENTER_LEFT);
        rigaOrariModifica.setPadding(new Insets(10, 0, 0, 0));
        rigaOrariModifica.setStyle("-fx-border-color: #fde68a transparent transparent transparent; "
                + "-fx-border-width: 1 0 0 0;");

        this.barraModifica = new VBox(14, rigaTitoloModifica, grigliaModifica, rigaOrariModifica);
        this.barraModifica.setPadding(new Insets(16));
        this.barraModifica.setStyle("-fx-background-color: #fffbeb; -fx-border-color: #fde68a; "
                + "-fx-border-radius: 16; -fx-background-radius: 16;");
        this.barraModifica.setVisible(false);

        // --- Diario settimanale (riempito da SchermataDiarioSettimanale) ---
        this.contenitoreDiario = new VBox();
        this.contenitoreDiario.setVisible(false);

        this.vistaPercorsoGuidato = new VBox(20, intestazionePercorso, this.boxPassaggio1,
                this.barraModifica, this.contenitoreDiario);
        this.vistaPercorsoGuidato.setPadding(new Insets(0, 4, 8, 0));
        this.vistaPercorsoGuidato.setStyle("-fx-background-color: white;");
        this.scrollPercorsoGuidato = new ScrollPane(this.vistaPercorsoGuidato);
        this.scrollPercorsoGuidato.setFitToWidth(true);
        this.scrollPercorsoGuidato.setStyle("-fx-background-color: transparent; -fx-background: white; "
                + "-fx-border-color: transparent;");
        VBox.setVgrow(this.scrollPercorsoGuidato, Priority.ALWAYS);
        this.scrollPercorsoGuidato.setVisible(false);

        // ---------------- Apertura del percorso guidato (UC12) ----------------
        this.btnNuovaPrenotazione.setOnAction(e -> {
            List<Docente> docenti = servizioDocenti.elenco();
            String erroreApertura = null;
            if (docenti.isEmpty()) {
                erroreApertura = "Nessun docente presente in archivio. Registrare almeno un docente prima di prenotare.";
            } else if (servizioAule.elenco().isEmpty()) {
                erroreApertura = "Nessuna aula presente in archivio. Registrare almeno un'aula prima di prenotare.";
            }
            if (erroreApertura != null) {
                new GestoreMessaggi().mostraErrore(erroreApertura);
                return;
            }
            modalitaModificaDiario = false;
            aulaCorrenteDiario = null;
            docenteCorrenteDiario = null;
            dataSlotSelezionata = null;
            oraInizioSlotSelezionata = null;
            oraFineSlotSelezionata = null;
            lblTitoloPercorso.setText("Nuova Prenotazione - Percorso Guidato");

            // All'apertura del percorso la tendina riparte dall'elenco completo, senza filtro
            docentiGuidato.setAll(docenti);
            docentiFiltrati.setPredicate(d -> true);
            cmbDocenteGuidato.setValue(null);
            cmbDocenteGuidato.getEditor().clear();
            dpDataGuidata.setValue(null);
            cmbOraInizioGuidata.setValue(null);
            cmbOraFineGuidata.setValue(null);
            txtCapienzaGuidata.clear();
            // Passaggio 1 di nuovo modificabile
            cmbDocenteGuidato.setDisable(false);
            dpDataGuidata.setDisable(false);
            cmbOraInizioGuidata.setDisable(false);
            cmbOraFineGuidata.setDisable(false);
            txtCapienzaGuidata.setDisable(false);
            btnCercaGuidata.setDisable(false);
            for (Label etichetta : new Label[]{errDocente, errData, errOrario, errCapienza}) {
                etichetta.setText("");
                etichetta.setVisible(false);
            }
            contenitoreEdifici.getChildren().clear();

            boxPassaggio1.setVisible(true);
            boxPassaggio2.setVisible(false);
            barraModifica.setVisible(false);
            contenitoreDiario.getChildren().clear();
            contenitoreDiario.setVisible(false);

            vistaElenco.setVisible(false);
            scrollPercorsoGuidato.setVisible(true);
            scrollPercorsoGuidato.setVvalue(0);
        });

        btnTornaElenco.setOnAction(e -> visualizzaPrenotazioni(filtroCorrente));

        // Ricerca delle aule idonee (UC12): validazione dei criteri accanto ai campi
        btnCercaGuidata.setOnAction(e -> {
            Integer capienzaMinima = null;
            String messaggioCapienza = null;
            String testoCapienza = txtCapienzaGuidata.getText().trim();
            if (!testoCapienza.isEmpty()) {
                // Il campo accetta solo cifre: resta da controllare l'intervallo 1-400
                capienzaMinima = Integer.valueOf(testoCapienza);
                if (capienzaMinima < 1 || capienzaMinima > 400) {
                    messaggioCapienza = "La capienza minima deve essere tra 1 e 400.";
                }
            }
            LocalDate data = dpDataGuidata.getValue();
            LocalTime oraInizio = cmbOraInizioGuidata.getValue();
            LocalTime oraFine = cmbOraFineGuidata.getValue();
            // Il docente è quello che corrisponde al testo del campo (scelto dalla tendina o scritto per intero)
            Docente docenteScelto = cmbDocenteGuidato.getConverter().fromString(cmbDocenteGuidato.getEditor().getText());
            CriteriDisponibilita criteri = new CriteriDisponibilita(docenteScelto,
                    data, oraInizio, oraFine, capienzaMinima);
            ErroriValidazione errori = criteri.verifica();

            String messaggioData = errori.getMessaggio(CriteriDisponibilita.CAMPO_DATA);
            if (messaggioData == null && data != null && !servizioDisponibilita.isDataSelezionabile(data)) {
                messaggioData = "Data festiva o sospensione didattica non ammessa.";
            }
            String messaggioOrario = errori.getMessaggio(CriteriDisponibilita.CAMPO_ORA_INIZIO) != null
                    ? errori.getMessaggio(CriteriDisponibilita.CAMPO_ORA_INIZIO)
                    : errori.getMessaggio(CriteriDisponibilita.CAMPO_ORA_FINE);
            if (messaggioOrario == null && data != null && oraInizio != null
                    && !LocalDateTime.of(data, oraInizio).isAfter(LocalDateTime.now())) {
                messaggioOrario = "Orario non valido: fascia già trascorsa.";
            }
            if (messaggioCapienza == null) {
                messaggioCapienza = errori.getMessaggio(CriteriDisponibilita.CAMPO_CAPIENZA_MINIMA);
            }
            String messaggioDocente = errori.getMessaggio(CriteriDisponibilita.CAMPO_DOCENTE) != null
                    ? "Selezionare obbligatoriamente un docente responsabile." : null;

            errDocente.setText(messaggioDocente == null ? "" : messaggioDocente);
            errDocente.setVisible(messaggioDocente != null);
            errData.setText(messaggioData == null ? "" : messaggioData);
            errData.setVisible(messaggioData != null);
            errOrario.setText(messaggioOrario == null ? "" : messaggioOrario);
            errOrario.setVisible(messaggioOrario != null);
            errCapienza.setText(messaggioCapienza == null ? "" : messaggioCapienza);
            errCapienza.setVisible(messaggioCapienza != null);
            if (messaggioDocente != null || messaggioData != null || messaggioOrario != null
                    || messaggioCapienza != null) {
                return;
            }
            // Dopo una ricerca con risultati il passaggio 1 resta bloccato: si lavora solo sul passaggio 2.
            // Per cambiare docente o criteri si riapre "+ Nuova prenotazione".
            if (!cercaAuleDisponibili(criteri).isEmpty()) {
                cmbDocenteGuidato.setDisable(true);
                dpDataGuidata.setDisable(true);
                cmbOraInizioGuidata.setDisable(true);
                cmbOraFineGuidata.setDisable(true);
                txtCapienzaGuidata.setDisable(true);
                btnCercaGuidata.setDisable(true);
            }
        });

        // ---------------- Modifica di una prenotazione futura (UC19) ----------------
        this.btnModifica.setOnAction(e -> {
            Prenotazione corrente = prenotazioneSelezionata;
            if (corrente == null || !corrente.isFutura(LocalDateTime.now())) {
                return;
            }
            FasciaOraria fascia = corrente.getFascia();
            modalitaModificaDiario = true;
            dataSlotSelezionata = fascia.getData();
            oraInizioSlotSelezionata = fascia.getOraInizio();
            oraFineSlotSelezionata = fascia.getOraFine();

            lblTitoloPercorso.setText("Modifica Prenotazione " + corrente.getCodice());
            lblCodiceModifica.setText(corrente.getCodice()
                    + (corrente.isRicorrente() ? " - Serie " + corrente.getSerie().getCodice() : " - Singola"));
            txtAulaModifica.setText(corrente.getAula().getCodice() + " - " + corrente.getAula().getNome());
            txtDocenteModifica.setText(corrente.getDocente().getCognome() + " " + corrente.getDocente().getNome());
            cmbTipoModifica.setValue(corrente.getTipo());
            txtDenominazioneModifica.setText(corrente.getDenominazione());
            txtDataModuloAttivo.setText(fascia.getData().format(fmtData));
            txtOraInizioModuloAttivo.setText(fascia.getOraInizio().format(fmtOra));
            boxAmbitoSerie.setVisible(corrente.isRicorrente());
            cmbAmbitoSerie.setValue(AMBITO_SOLO_OCCORRENZA);

            boxPassaggio1.setVisible(false);
            barraModifica.setVisible(true);
            vistaElenco.setVisible(false);
            scrollPercorsoGuidato.setVisible(true);
            scrollPercorsoGuidato.setVvalue(0);

            // Diario della settimana della prenotazione, escludendo la prenotazione stessa (FI7.3a)
            DiarioSettimanale diario = visualizzaDiario(corrente.getAula(), corrente.getDocente(), fascia.getData());
            cmbOraFineModuloAttivo.setItems(FXCollections.observableArrayList(
                    diario.getOreFineSelezionabili(fascia.getData(), fascia.getOraInizio())));
            cmbOraFineModuloAttivo.setValue(fascia.getOraFine());
        });

        btnAnnullaModifica.setOnAction(e -> visualizzaPrenotazioni(filtroCorrente));

        btnConfermaModifica.setOnAction(e -> {
            Prenotazione corrente = prenotazioneSelezionata;
            if (corrente == null || dataSlotSelezionata == null) {
                return;
            }
            // Denominazione scritta con soli simboli: la modifica non parte
            String denominazione = txtDenominazioneModifica.getText().trim();
            if (!denominazione.isEmpty() && !denominazione.matches(TESTO_VALIDO)) {
                new GestoreMessaggi().mostraErrore("La denominazione dell'attività deve contenere almeno una lettera o una cifra.");
                return;
            }
            boolean serieFutura = corrente.isRicorrente()
                    && AMBITO_SERIE_FUTURA.equals(cmbAmbitoSerie.getValue());
            LocalDate dataNuova = dataSlotSelezionata;
            LocalDate fineSerie = null;
            if (serieFutura) {
                // Come nel prototipo, tutte le occorrenze future vengono traslate dello stesso
                // numero di giorni: la nuova serie parte dalla prima occorrenza futura traslata
                long spostamento = ChronoUnit.DAYS.between(corrente.getFascia().getData(), dataSlotSelezionata);
                LocalDate primaFutura = corrente.getFascia().getData();
                for (Prenotazione p : servizioPrenotazioni.elenca(new FiltroPrenotazioni(null, null, null, null, null, null))) {
                    if (p.isRicorrente() && p.getSerie().getCodice().equals(corrente.getSerie().getCodice())
                            && p.isFutura(LocalDateTime.now()) && p.getFascia().getData().isBefore(primaFutura)) {
                        primaFutura = p.getFascia().getData();
                    }
                }
                dataNuova = primaFutura.plusDays(spostamento);
                fineSerie = corrente.getSerie().getDataTermine();
            }
            FasciaOraria fascia = new FasciaOraria(dataNuova, oraInizioSlotSelezionata, cmbOraFineModuloAttivo.getValue());
            DatiPrenotazione dati = new DatiPrenotazione(corrente.getDocente(), corrente.getAula(),
                    txtDenominazioneModifica.getText().trim(), cmbTipoModifica.getValue(), fascia,
                    serieFutura, fineSerie);
            modificaPrenotazione(dati, serieFutura);
        });

        // ---------------- Cancellazione singola o della serie (UC16, UC17) ----------------
        this.btnCancella.setOnAction(e -> {
            Prenotazione corrente = prenotazioneSelezionata;
            if (corrente == null || !corrente.isFutura(LocalDateTime.now())) {
                return;
            }
            if (!corrente.isRicorrente()) {
                cancellaPrenotazione(false);
                return;
            }
            // Prenotazione ricorrente: scelta tra sola occorrenza e tutte le occorrenze future (IU3.5)
            int occorrenzeFuture = servizioPrenotazioni.contaOccorrenzeFuture(corrente.getSerie());
            final int[] scelta = {0}; // 0 = annulla, 1 = solo questa, 2 = tutte le future

            Stage modale = new Stage(StageStyle.TRANSPARENT);
            modale.initModality(Modality.APPLICATION_MODAL);
            Window proprietaria = getScene().getWindow();
            modale.initOwner(proprietaria);

            Label lblTitoloModale = new Label("Cancellazione Prenotazione Ricorrente");
            lblTitoloModale.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
            HBox headerModale = new HBox(lblTitoloModale);
            headerModale.setPadding(new Insets(14, 20, 14, 20));
            headerModale.setStyle("-fx-background-color: #f8fafc; -fx-background-radius: 16 16 0 0; "
                    + "-fx-border-color: transparent transparent #e2e8f0 transparent; -fx-border-width: 0 0 1 0;");

            Label lblIntro = new Label("La prenotazione " + corrente.getCodice() + " (" + corrente.getDenominazione()
                    + ", " + corrente.getFascia().getData().format(fmtData)
                    + ") appartiene alla serie ricorrente " + corrente.getSerie().getCodice() + ".");
            lblIntro.setWrapText(true);
            lblIntro.setStyle("-fx-font-size: 13px; -fx-text-fill: #334155;");
            Label riga1 = new Label("- Aula: " + corrente.getAula().getCodice() + " - Docente: "
                    + corrente.getDocente().getCognome() + " " + corrente.getDocente().getNome());
            Label riga2 = new Label("- Occorrenze future totali nella serie: " + occorrenzeFuture);
            riga1.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");
            riga2.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");
            VBox boxDettaglio = new VBox(4, riga1, riga2);
            boxDettaglio.setPadding(new Insets(12));
            boxDettaglio.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; "
                    + "-fx-border-radius: 12; -fx-background-radius: 12;");
            Label lblScelta = new Label("Scegli se eliminare solo questa singola occorrenza oppure tutte le "
                    + occorrenzeFuture + " occorrenze future della serie:");
            lblScelta.setWrapText(true);
            lblScelta.setStyle("-fx-font-size: 12px; -fx-text-fill: #475569;");
            VBox corpoModale = new VBox(12, lblIntro, boxDettaglio, lblScelta);
            corpoModale.setPadding(new Insets(20));

            String stileBase = "-fx-font-size: 12px; -fx-font-weight: bold; -fx-padding: 8 14 8 14; "
                    + "-fx-background-radius: 12; -fx-border-radius: 12; -fx-cursor: hand;";
            Button btnAnnullaScelta = new Button("Annulla");
            btnAnnullaScelta.setStyle(stileBase + " -fx-background-color: white; -fx-border-color: #cbd5e1; "
                    + "-fx-text-fill: #334155;");
            Button btnSoloQuesta = new Button("Cancella solo questa");
            btnSoloQuesta.setStyle(stileBase + " -fx-background-color: #d97706; -fx-text-fill: white;");
            Button btnTutteFuture = new Button("Cancella tutte le future (" + occorrenzeFuture + ")");
            btnTutteFuture.setStyle(stileBase + " -fx-background-color: #e11d48; -fx-text-fill: white;");
            for (Button b : new Button[]{btnAnnullaScelta, btnSoloQuesta, btnTutteFuture}) {
                b.setMinWidth(Region.USE_PREF_SIZE);
            }
            btnAnnullaScelta.setOnAction(ev -> modale.close());
            btnSoloQuesta.setOnAction(ev -> {
                scelta[0] = 1;
                modale.close();
            });
            btnTutteFuture.setOnAction(ev -> {
                scelta[0] = 2;
                modale.close();
            });
            HBox footerModale = new HBox(8, btnAnnullaScelta, btnSoloQuesta, btnTutteFuture);
            footerModale.setAlignment(Pos.CENTER_RIGHT);
            footerModale.setPadding(new Insets(12, 20, 12, 20));
            footerModale.setStyle("-fx-background-color: #f8fafc; -fx-background-radius: 0 0 16 16; "
                    + "-fx-border-color: #e2e8f0 transparent transparent transparent; -fx-border-width: 1 0 0 0;");

            VBox card = new VBox(headerModale, corpoModale, footerModale);
            card.setMaxWidth(560);
            card.setMaxHeight(Region.USE_PREF_SIZE);
            card.setStyle("-fx-background-color: white; -fx-background-radius: 16; "
                    + "-fx-border-color: #e2e8f0; -fx-border-radius: 16;");
            card.setEffect(new DropShadow(30, Color.rgb(15, 23, 42, 0.35)));
            StackPane sfondo = new StackPane(card);
            sfondo.setPadding(new Insets(16));
            sfondo.setStyle("-fx-background-color: rgba(15, 23, 42, 0.5);");
            Scene scena = new Scene(sfondo, proprietaria.getWidth(), proprietaria.getHeight());
            scena.setFill(Color.TRANSPARENT);
            modale.setScene(scena);
            modale.setX(proprietaria.getX());
            modale.setY(proprietaria.getY());
            modale.showAndWait();

            if (scelta[0] != 0) {
                cancellaPrenotazione(scelta[0] == 2);
            }
        });

        // Un elemento nascosto non occupa spazio: "managed" segue sempre "visible"
        for (Node nodo : new Node[]{lblErroreFiltroOrario, errDocente, errData, errOrario, errCapienza,
                boxPassaggio1, boxPassaggio2, barraModifica, boxAmbitoSerie, contenitoreDiario,
                vistaElenco, scrollPercorsoGuidato}) {
            nodo.managedProperty().bind(nodo.visibleProperty());
        }
        getChildren().addAll(this.vistaElenco, this.scrollPercorsoGuidato);
    }

    /**
     * @brief Visualizza le prenotazioni che soddisfano il filtro indicato.
     *
     * Recupera le prenotazioni filtrate tramite ServizioPrenotazioni e aggiorna
     * l'elenco mostrato nella schermata.
     *
     * @param[in] filtro Criteri di filtro per la consultazione delle prenotazioni.
     * @return Lista delle prenotazioni restituite corrispondenti al filtro.
     * @pre `filtro != null`.
     * @post La schermata mostra le prenotazioni corrispondenti al filtro specificato.
     */
    public List<Prenotazione> visualizzaPrenotazioni(FiltroPrenotazioni filtro) {
        // Un filtro proveniente dall'esterno (es. menu laterale) sostituisce quelli impostati a mano
        if (filtro != filtroCorrente) {
            txtFiltroAula.clear();
            txtFiltroDocente.clear();
            cmbFiltroTipo.setValue(null);
            dpFiltroData.setValue(null);
            cmbFiltroOraDa.setValue(null);
            cmbFiltroOraA.setValue(null);
            lblErroreFiltroOrario.setVisible(false);
            testoFiltroAula = null;
            testoFiltroDocente = null;
            oraFiltroDa = null;
            oraFiltroA = null;
            filtroCorrente = filtro;
        }

        // Si torna sempre all'elenco, chiudendo l'eventuale percorso guidato o modifica
        modalitaModificaDiario = false;
        scrollPercorsoGuidato.setVisible(false);
        vistaElenco.setVisible(true);

        ErroriValidazione errori = filtro.verifica();
        if (!errori.isVuoto()) {
            lblErroreFiltroOrario.setText(errori.getMessaggio());
            lblErroreFiltroOrario.setVisible(true);
            return Collections.emptyList();
        }

        // UC15: in tabella compaiono esclusivamente le prenotazioni future, in ordine cronologico
        LocalDateTime adesso = LocalDateTime.now();
        List<Prenotazione> risultati = new ArrayList<>();
        for (Prenotazione p : servizioPrenotazioni.elenca(filtro)) {
            if (!p.isFutura(adesso)) {
                continue;
            }
            if (testoFiltroAula != null
                    && !p.getAula().getCodice().toLowerCase().contains(testoFiltroAula)
                    && !p.getAula().getNome().toLowerCase().contains(testoFiltroAula)) {
                continue;
            }
            if (testoFiltroDocente != null
                    && !p.getDocente().getEmail().toLowerCase().contains(testoFiltroDocente)
                    && !(p.getDocente().getCognome() + " " + p.getDocente().getNome()).toLowerCase()
                            .contains(testoFiltroDocente)) {
                continue;
            }
            // FI5.2d: prenotazioni che si sovrappongono alla fascia indicata
            if (oraFiltroDa != null && oraFiltroA != null
                    && !(p.getFascia().getOraInizio().isBefore(oraFiltroA)
                         && oraFiltroDa.isBefore(p.getFascia().getOraFine()))) {
                continue;
            }
            risultati.add(p);
        }

        if (risultati.isEmpty()) {
            boolean esistonoFuture = false;
            for (Prenotazione p : servizioPrenotazioni.elenca(new FiltroPrenotazioni(null, null, null, null, null, null))) {
                if (p.isFutura(adesso)) {
                    esistonoFuture = true;
                    break;
                }
            }
            lblTabellaVuota.setText(esistonoFuture ? "Nessuna prenotazione trovata." : "Nessuna prenotazione presente.");
        }

        tabellaPrenotazioni.getSelectionModel().clearSelection();
        prenotazioneSelezionata = null;
        btnModifica.setDisable(true);
        btnCancella.setDisable(true);
        tabellaPrenotazioni.setItems(FXCollections.observableArrayList(risultati));
        return risultati;
    }

    /**
     * @brief Cerca e visualizza le aule disponibili secondo i criteri indicati.
     *
     * Interroga ServizioDisponibilita con i parametri richiesti e mostra
     * l'elenco delle aule libere compatibili.
     *
     * @param[in] criteri Criteri di ricerca delle disponibilità (fascia oraria, capienza, dotazioni).
     * @return Lista delle aule disponibili che soddisfano i criteri.
     * @pre `criteri != null`.
     * @post La schermata mostra le aule disponibili restituite corrispondenti ai criteri.
     */
    public List<Aula> cercaAuleDisponibili(CriteriDisponibilita criteri) {
        List<Aula> disponibili = servizioDisponibilita.cercaAuleDisponibili(criteri);
        if (criteri.getData() != null && criteri.getOraInizio() != null && criteri.getOraFine() != null) {
            // Come nel prototipo, un docente già impegnato in un'altra aula non nasconde le aule libere:
            // il conflitto viene mostrato nel Diario Settimanale con la croce gialla (IU2.2a, UC12 9a).
            // Si escludono quindi solo le aule occupate nella fascia indicata.
            FasciaOraria fasciaRichiesta = new FasciaOraria(criteri.getData(), criteri.getOraInizio(), criteri.getOraFine());
            List<Aula> candidate = servizioDisponibilita.cercaAuleDisponibili(new CriteriDisponibilita(
                    criteri.getDocente(), criteri.getData(), null, null, criteri.getCapienzaMinima()));
            disponibili = new ArrayList<>();
            for (Aula a : candidate) {
                boolean occupata = false;
                for (Prenotazione p : servizioPrenotazioni.elenca(
                        new FiltroPrenotazioni(a, null, criteri.getData(), null, null, null))) {
                    if (p.getFascia().siSovrapponeA(fasciaRichiesta)) {
                        occupata = true;
                        break;
                    }
                }
                if (!occupata) {
                    disponibili.add(a);
                }
            }
        }
        contenitoreEdifici.getChildren().clear();
        boxPassaggio2.setVisible(true);

        if (disponibili.isEmpty()) {
            Label lblNessuna = new Label("Nessuna aula disponibile nella fascia o con i criteri indicati.");
            lblNessuna.setWrapText(true);
            lblNessuna.setMaxWidth(Double.MAX_VALUE);
            lblNessuna.setStyle("-fx-font-size: 12px; -fx-text-fill: #92400e; -fx-background-color: #fffbeb; "
                    + "-fx-border-color: #fde68a; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 12;");
            contenitoreEdifici.add(lblNessuna, 0, 0, 3, 1);
            contenitoreDiario.getChildren().clear();
            contenitoreDiario.setVisible(false);
            return disponibili;
        }

        // Raggruppamento delle aule idonee per edificio (UC12)
        Map<String, List<Aula>> aulePerEdificio = new LinkedHashMap<>();
        for (Aula a : disponibili) {
            if (!aulePerEdificio.containsKey(a.getEdificio())) {
                aulePerEdificio.put(a.getEdificio(), new ArrayList<Aula>());
            }
            aulePerEdificio.get(a.getEdificio()).add(a);
        }

        final List<Button> pulsantiAule = new ArrayList<>();
        int indice = 0;
        for (Map.Entry<String, List<Aula>> gruppo : aulePerEdificio.entrySet()) {
            Label lblEdificio = new Label(gruppo.getKey());
            lblEdificio.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
            Region spazio = new Region();
            HBox.setHgrow(spazio, Priority.ALWAYS);
            Label lblNumero = new Label(gruppo.getValue().size() + " aule");
            lblNumero.setStyle("-fx-font-size: 11px; -fx-text-fill: #94a3b8;");
            HBox intestazioneEdificio = new HBox(lblEdificio, spazio, lblNumero);
            intestazioneEdificio.setAlignment(Pos.CENTER_LEFT);
            VBox cardEdificio = new VBox(6, intestazioneEdificio);
            cardEdificio.setPadding(new Insets(12));
            cardEdificio.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0; "
                    + "-fx-border-radius: 12; -fx-background-radius: 12;");

            for (final Aula aula : gruppo.getValue()) {
                boolean selezionata = aulaCorrenteDiario != null && aulaCorrenteDiario.haCodice(aula.getCodice());
                Label lblAula = new Label(aula.getCodice() + " - " + aula.getNome());
                lblAula.setStyle("-fx-font-size: 12px; " + (selezionata
                        ? "-fx-font-weight: bold; -fx-text-fill: #1e40af;" : "-fx-text-fill: #1e293b;"));
                Region spazioAula = new Region();
                HBox.setHgrow(spazioAula, Priority.ALWAYS);
                Label lblPosti = new Label(aula.getCapienza() + " posti");
                lblPosti.setStyle("-fx-font-family: 'monospace'; -fx-font-size: 11px; -fx-text-fill: #64748b;");
                lblPosti.setMinWidth(Region.USE_PREF_SIZE);
                HBox contenuto = new HBox(8, lblAula, spazioAula, lblPosti);
                contenuto.setAlignment(Pos.CENTER_LEFT);
                Button btnAula = new Button();
                btnAula.setGraphic(contenuto);
                btnAula.setMaxWidth(Double.MAX_VALUE);
                btnAula.setUserData(aula);
                contenuto.prefWidthProperty().bind(btnAula.widthProperty().subtract(24));
                btnAula.setStyle(selezionata ? STILE_AULA_SELEZIONATA : STILE_AULA_NORMALE);
                btnAula.setOnAction(e -> {
                    // Evidenzia l'aula scelta e apre il diario settimanale (UC12, IU2.2a)
                    for (Button b : pulsantiAule) {
                        boolean attiva = b == btnAula;
                        b.setStyle(attiva ? STILE_AULA_SELEZIONATA : STILE_AULA_NORMALE);
                        ((HBox) b.getGraphic()).getChildren().get(0).setStyle("-fx-font-size: 12px; "
                                + (attiva ? "-fx-font-weight: bold; -fx-text-fill: #1e40af;" : "-fx-text-fill: #1e293b;"));
                    }
                    modalitaModificaDiario = false;
                    dataSlotSelezionata = null;
                    oraInizioSlotSelezionata = null;
                    oraFineSlotSelezionata = null;
                    LocalDate dataRiferimento = criteri.getData();
                    if (dataRiferimento == null) {
                        dataRiferimento = LocalDate.now();
                        for (int i = 0; i < 14 && !servizioDisponibilita.isDataSelezionabile(dataRiferimento); i++) {
                            dataRiferimento = dataRiferimento.plusDays(1);
                        }
                    }
                    visualizzaDiario(aula, criteri.getDocente(), dataRiferimento);
                });
                pulsantiAule.add(btnAula);
                cardEdificio.getChildren().add(btnAula);
            }
            contenitoreEdifici.add(cardEdificio, indice % 3, indice / 3);
            GridPane.setValignment(cardEdificio, javafx.geometry.VPos.TOP);
            indice++;
        }
        return disponibili;
    }

    /**
     * @brief Visualizza il Diario Settimanale di un'aula (IU1.5).
     *
     * Recupera il diario della settimana relativa alla data indicata tramite
     * ServizioDisponibilita e apre la schermata tabellare tramite SchermataDiarioSettimanale.
     *
     * @param[in] aula Aula di cui visualizzare il diario settimanale.
     * @param[in] docente Docente associato alla sessione di prenotazione.
     * @param[in] data Data appartenente alla settimana da visualizzare.
     * @return Diario settimanale dell'aula per la settimana selezionata.
     * @pre `aula != null && data != null`.
     * @post Viene visualizzato il diario settimanale dell'aula per la settimana
     *       che contiene `data`.
     */
    public DiarioSettimanale visualizzaDiario(Aula aula, Docente docente, LocalDate data) {
        this.aulaCorrenteDiario = aula;
        this.docenteCorrenteDiario = docente;
        this.dataRiferimentoDiario = data;
        // In modifica la prenotazione stessa non deve risultare in conflitto (FI7.3a)
        List<Prenotazione> escluse = Collections.emptyList();
        if (modalitaModificaDiario && prenotazioneSelezionata != null) {
            escluse = Collections.singletonList(prenotazioneSelezionata);
        }
        DiarioSettimanale diario = servizioDisponibilita.generaDiario(aula, docente, data, escluse);
        this.diarioCorrente = diario;
        SchermataDiarioSettimanale schermataDiario = new SchermataDiarioSettimanale(this, aula, diario);
        schermataDiario.visualizza();
        contenitoreDiario.getChildren().setAll(schermataDiario);
        contenitoreDiario.setVisible(true);
        return diario;
    }

    /**
     * @brief Inserisce una nuova prenotazione singola o ricorrente.
     *
     * Inoltra i dati della prenotazione a ServizioPrenotazioni; se alcune date
     * di una serie ricorrente sono state saltate per conflitto avvisa l'utente
     * tramite GestoreMessaggi, mentre in caso di rifiuto mostra il messaggio di errore.
     *
     * @param[in] dati Dati della prenotazione da registrare.
     * @return Esito dell'operazione, oppure `null` se l'inserimento è stato rifiutato.
     * @pre `dati != null`.
     * @post Se l'inserimento va a buon fine, la prenotazione è registrata e la
     *       vista è aggiornata; in caso contrario viene mostrato un messaggio di errore.
     */
    public EsitoOperazione inserisciPrenotazione(DatiPrenotazione dati) {
        DateTimeFormatter fmtData = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_DATA);
        DateTimeFormatter fmtOra = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_ORA);
        GestoreMessaggi gestoreMessaggi = new GestoreMessaggi();
        try {
            EsitoOperazione esito = dati.isRicorrente()
                    ? servizioPrenotazioni.inserisciRicorrente(dati)
                    : servizioPrenotazioni.inserisciSingola(dati);
            // L'esito positivo compare nella barra di stato; le finestre solo per avvisi ed e-mail
            barraStato.aggiorna(esito.getEsitoSalvataggio());
            barraStato.mostraMessaggio(esito.getMessaggio());
            // Come nel prototipo si resta sul diario, che viene aggiornato con la nuova occupazione
            if (aulaCorrenteDiario != null) {
                visualizzaDiario(aulaCorrenteDiario, docenteCorrenteDiario, dataRiferimentoDiario);
            }
            String avviso = "";
            // Date saltate (<= 20%) con il tipo di sovrapposizione (UC14 12a, FI3.4e)
            if (esito.getConflitti() != null && !esito.getConflitti().isEmpty()) {
                Map<LocalDate, String> motivi = new LinkedHashMap<>();
                for (Conflitto c : esito.getConflitti()) {
                    String motivo = c.getTipo() == TipoConflitto.AULA_OCCUPATA ? "Aula occupata" : "Docente impegnato";
                    // Se la stessa data ha entrambi i conflitti si indicano tutti e due
                    if (motivi.containsKey(c.getData()) && !motivi.get(c.getData()).equals(motivo)) {
                        motivo = "Aula occupata e Docente impegnato";
                    }
                    motivi.put(c.getData(), motivo);
                }
                List<String> voci = new ArrayList<>();
                for (Map.Entry<LocalDate, String> voce : motivi.entrySet()) {
                    voci.add(voce.getKey().format(fmtData) + " (" + voce.getValue() + ")");
                }
                avviso = "Date saltate per conflitto (max 20%): " + String.join(", ", voci) + ".";
            }
            // E-mail non registrata (FI3.6b): si aggiunge all'avviso
            EsitoNotifica notifica = esito.getEsitoNotifica();
            if (notifica != null && !notifica.isRiuscita()) {
                avviso += (avviso.isEmpty() ? "" : "\n") + notifica.getMessaggio() + ".";
            }
            if (!avviso.isEmpty()) {
                gestoreMessaggi.mostraInformazione(avviso + (notifica != null && notifica.isRiuscita()
                        ? "\n" + notifica.getMessaggio() + "." : ""));
            } else if (notifica != null) {
                // E-mail inviata (IU3.9, FI3.6a)
                gestoreMessaggi.mostraSuccesso(notifica.getMessaggio());
            }
            return esito;
        } catch (ValidazioneException ex) {
            gestoreMessaggi.mostraErrore(ex.getErrori().getMessaggio());
        } catch (ConflittiException ex) {
            // Sovrapposizioni: data, orario, tipo di conflitto e prenotazione esistente (UC13 10a, UC14 12b)
            Set<String> voci = new LinkedHashSet<>();
            for (Conflitto c : ex.getConflitti()) {
                FasciaOraria f = c.getPrenotazione().getFascia();
                voci.add(c.getData().format(fmtData) + " " + f.getOraInizio().format(fmtOra) + "-"
                        + f.getOraFine().format(fmtOra) + " ("
                        + (c.getTipo() == TipoConflitto.AULA_OCCUPATA ? "Aula occupata" : "Docente impegnato")
                        + ", " + c.getPrenotazione().getCodice() + ")");
            }
            gestoreMessaggi.mostraErrore((dati.isRicorrente()
                    ? "Inserimento ricorrente annullato: conflitti superiori al 20% delle date."
                    : "Prenotazione non salvata: sovrapposizione con prenotazioni esistenti.")
                    + "\nDate in conflitto: " + String.join("; ", voci) + ".");
        } catch (OperazioneRifiutataException ex) {
            gestoreMessaggi.mostraErrore(ex.getMessage());
        } catch (ErrorePersistenzaException ex) {
            barraStato.aggiorna(new EsitoSalvataggio(false, LocalDateTime.now(), ex.getMessage()));
            gestoreMessaggi.mostraErrore(ex.getMessage()
                    + "\nL'operazione non è stata completata e l'archivio precedente è rimasto integro.");
        }
        return null;
    }

    /**
     * @brief Modifica la prenotazione attualmente selezionata.
     *
     * Delega l'aggiornamento della prenotazione singola o delle occorrenze future
     * a ServizioPrenotazioni (mantenendo l'aula in sola lettura) e aggiorna la
     * vista e la barra di stato in caso di successo.
     *
     * @param[in] dati Nuovi dati della prenotazione.
     * @param[in] tutteLeOccorrenzeFuture `true` per applicare la modifica a tutte le
     *                                    occorrenze future della serie, `false` per la sola occorrenza.
     * @return Esito dell'operazione, oppure `null` se l'operazione è stata rifiutata.
     * @pre `dati != null && prenotazioneSelezionata != null`.
     * @post Se l'operazione va a buon fine, la prenotazione (o le occorrenze future)
     *       risulta aggiornata nella vista; se rifiutata, lo stato resta invariato.
     */
    public EsitoOperazione modificaPrenotazione(DatiPrenotazione dati,
                                                boolean tutteLeOccorrenzeFuture) {
        DateTimeFormatter fmtData = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_DATA);
        DateTimeFormatter fmtOra = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_ORA);
        GestoreMessaggi gestoreMessaggi = new GestoreMessaggi();
        Prenotazione corrente = prenotazioneSelezionata;
        boolean serie = tutteLeOccorrenzeFuture && corrente.isRicorrente();
        try {
            EsitoOperazione esito = serie
                    ? servizioPrenotazioni.modificaSerieFutura(corrente.getSerie(), dati)
                    : servizioPrenotazioni.modificaOccorrenza(corrente, dati);
            // L'esito positivo compare nella barra di stato; le finestre solo per avvisi ed e-mail
            barraStato.aggiorna(esito.getEsitoSalvataggio());
            // Come nel prototipo: si chiude la modifica e si torna all'elenco aggiornato
            visualizzaPrenotazioni(filtroCorrente);
            barraStato.mostraMessaggio(serie ? esito.getMessaggio()
                    : "Prenotazione " + corrente.getCodice() + " modificata correttamente.");
            String avviso = "";
            // Occorrenze non modificate per conflitto, con il tipo di sovrapposizione (FI7.3b)
            if (esito.getConflitti() != null && !esito.getConflitti().isEmpty()) {
                Map<LocalDate, String> motivi = new LinkedHashMap<>();
                for (Conflitto c : esito.getConflitti()) {
                    String motivo = c.getTipo() == TipoConflitto.AULA_OCCUPATA ? "Aula occupata" : "Docente impegnato";
                    // Se la stessa data ha entrambi i conflitti si indicano tutti e due
                    if (motivi.containsKey(c.getData()) && !motivi.get(c.getData()).equals(motivo)) {
                        motivo = "Aula occupata e Docente impegnato";
                    }
                    motivi.put(c.getData(), motivo);
                }
                List<String> voci = new ArrayList<>();
                for (Map.Entry<LocalDate, String> voce : motivi.entrySet()) {
                    voci.add(voce.getKey().format(fmtData) + " (" + voce.getValue() + ")");
                }
                avviso = "Date saltate (max 20%): " + String.join(", ", voci) + ".";
            }
            // E-mail non registrata (FI7.4b): si aggiunge all'avviso
            EsitoNotifica notifica = esito.getEsitoNotifica();
            if (notifica != null && !notifica.isRiuscita()) {
                avviso += (avviso.isEmpty() ? "" : "\n") + notifica.getMessaggio() + ".";
            }
            if (!avviso.isEmpty()) {
                gestoreMessaggi.mostraInformazione(avviso + (notifica != null && notifica.isRiuscita()
                        ? "\n" + notifica.getMessaggio() + "." : ""));
            } else if (notifica != null) {
                // E-mail inviata (FI7.4a)
                gestoreMessaggi.mostraSuccesso(notifica.getMessaggio());
            }
            return esito;
        } catch (ValidazioneException ex) {
            gestoreMessaggi.mostraErrore(ex.getErrori().getMessaggio());
        } catch (ConflittiException ex) {
            Set<String> voci = new LinkedHashSet<>();
            for (Conflitto c : ex.getConflitti()) {
                FasciaOraria f = c.getPrenotazione().getFascia();
                voci.add(c.getData().format(fmtData) + " " + f.getOraInizio().format(fmtOra) + "-"
                        + f.getOraFine().format(fmtOra) + " ("
                        + (c.getTipo() == TipoConflitto.AULA_OCCUPATA ? "Aula occupata" : "Docente impegnato")
                        + ", " + c.getPrenotazione().getCodice() + ")");
            }
            gestoreMessaggi.mostraErrore((serie
                    ? "Modifica della serie annullata: conflitti superiori al 20% delle occorrenze."
                    : "Modifica non salvata: sovrapposizione rilevata.")
                    + "\nDate in conflitto: " + String.join("; ", voci) + ".");
        } catch (OperazioneRifiutataException ex) {
            gestoreMessaggi.mostraErrore(ex.getMessage());
        } catch (ErrorePersistenzaException ex) {
            barraStato.aggiorna(new EsitoSalvataggio(false, LocalDateTime.now(), ex.getMessage()));
            gestoreMessaggi.mostraErrore(ex.getMessage()
                    + "\nL'operazione non è stata completata e l'archivio precedente è rimasto integro.");
        }
        return null;
    }

    /**
     * @brief Cancella la prenotazione selezionata dopo aver ottenuto conferma dall'utente.
     *
     * Chiede conferma tramite FinestraConferma prima di procedere; se l'utente
     * conferma, delega la cancellazione a ServizioPrenotazioni e aggiorna la
     * vista e la barra di stato.
     *
     * @param[in] tutteLeOccorrenzeFuture `true` per cancellare tutte le occorrenze
     *                                    future della serie, `false` per la sola occorrenza.
     * @return Esito dell'operazione, oppure `null` se rifiutata o annullata dall'utente.
     * @pre `prenotazioneSelezionata != null`.
     * @post Se la cancellazione è confermata e va a buon fine, la prenotazione è
     *       rimossa dalla vista; se annullata o rifiutata, resta presente.
     */
    public EsitoOperazione cancellaPrenotazione(boolean tutteLeOccorrenzeFuture) {
        Prenotazione corrente = prenotazioneSelezionata;
        if (corrente == null) {
            return null;
        }
        // Per le prenotazioni ricorrenti la conferma è già data dalla finestra di scelta
        // "solo questa / tutte le future"; per le singole si chiede conferma con i dettagli
        if (!corrente.isRicorrente()) {
            DateTimeFormatter fmtData = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_DATA);
            DateTimeFormatter fmtOra = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_ORA);
            FasciaOraria fascia = corrente.getFascia();
            FinestraConferma conferma = new FinestraConferma(
                    "Confermi la cancellazione della seguente prenotazione?\n\n"
                    + "- Codice: " + corrente.getCodice() + "\n"
                    + "- Attività: " + corrente.getTipo().getEtichetta() + " - " + corrente.getDenominazione() + "\n"
                    + "- Data e Orario: " + fascia.getData().format(fmtData) + " ("
                    + fascia.getOraInizio().format(fmtOra) + "-" + fascia.getOraFine().format(fmtOra) + ")\n"
                    + "- Aula: " + corrente.getAula().getCodice() + " - Docente: "
                    + corrente.getDocente().getCognome() + " " + corrente.getDocente().getNome());
            if (!conferma.mostra()) {
                return null;
            }
        }
        GestoreMessaggi gestoreMessaggi = new GestoreMessaggi();
        boolean serie = tutteLeOccorrenzeFuture && corrente.isRicorrente();
        try {
            EsitoOperazione esito = serie
                    ? servizioPrenotazioni.cancellaSerieFutura(corrente.getSerie())
                    : servizioPrenotazioni.cancellaSingola(corrente);
            visualizzaPrenotazioni(filtroCorrente);
            // L'esito positivo compare nella barra di stato; le finestre solo per avvisi ed e-mail
            barraStato.aggiorna(esito.getEsitoSalvataggio());
            barraStato.mostraMessaggio(serie ? esito.getMessaggio() : "Prenotazione " + corrente.getCodice() + " cancellata.");
            // Esito dell'e-mail di cancellazione (FI4.4a, FI4.4b)
            EsitoNotifica notifica = esito.getEsitoNotifica();
            if (notifica != null && !notifica.isRiuscita()) {
                gestoreMessaggi.mostraInformazione(notifica.getMessaggio() + ".");
            } else if (notifica != null) {
                gestoreMessaggi.mostraSuccesso(notifica.getMessaggio());
            }
            return esito;
        } catch (OperazioneRifiutataException ex) {
            gestoreMessaggi.mostraErrore(ex.getMessage());
        } catch (ErrorePersistenzaException ex) {
            barraStato.aggiorna(new EsitoSalvataggio(false, LocalDateTime.now(), ex.getMessage()));
            gestoreMessaggi.mostraErrore(ex.getMessage()
                    + "\nL'operazione non è stata completata e l'archivio precedente è rimasto integro.");
        }
        return null;
    }

    /**
     * @brief Attiva o disattiva la modalità di prenotazione ricorrente settimanale.
     *
     * Aggiorna il flag interno di ricorrenza della schermata in base alla
     * scelta dell'utente nel modulo di prenotazione.
     *
     * @param[in] attiva `true` per attivare la ricorrenza settimanale, `false` per disattivarla.
     * @post `flagRicorrenza == attiva`.
     */
    public void impostaRicorrenza(boolean attiva) {
        this.flagRicorrenza = attiva;
        if (!attiva) {
            this.dataFineRicorrenza = null;
        }
    }

    /**
     * @brief Imposta la data di termine della prenotazione ricorrente.
     *
     * Registra nel modulo di prenotazione la data entro cui ripetere
     * settimanalmente gli incontri della serie.
     *
     * @param[in] data Data di fine ricorrenza.
     * @pre `data != null`.
     * @post `dataFineRicorrenza` è impostata a `data`.
     */
    public void selezionaDataFineRicorrenza(LocalDate data) {
        this.dataFineRicorrenza = data;
    }

    /**
     * @brief Imposta nel modulo lo slot selezionato nel Diario Settimanale (IU2.2a, IU2.2b).
     *
     * Compila automaticamente nel modulo di prenotazione il giorno, l'ora di
     * inizio e l'ora di fine scelti dall'utente nella griglia del diario.
     *
     * @param[in] data Giorno dello slot selezionato.
     * @param[in] oraInizio Ora di inizio della prenotazione.
     * @param[in] oraFine Ora di fine della prenotazione.
     * @pre `data != null && oraInizio != null && oraFine != null`, lo slot è LIBERO
     *      e `oraFine` è tra quelle selezionabili per lo slot scelto.
     * @post I campi data, ora di inizio e ora di fine del modulo risultano
     *       compilati con i valori selezionati.
     */
    public void impostaSlot(LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        this.dataSlotSelezionata = data;
        this.oraInizioSlotSelezionata = oraInizio;
        this.oraFineSlotSelezionata = oraFine;
        if (!modalitaModificaDiario) {
            // Nuova prenotazione: lo slot resta registrato per la finestra del diario
            return;
        }
        // Modifica (IU2.6b): il nuovo giorno/orario passa nella barra di modifica
        DateTimeFormatter fmtData = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_DATA);
        DateTimeFormatter fmtOra = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_ORA);
        txtDataModuloAttivo.setText(data.format(fmtData));
        txtOraInizioModuloAttivo.setText(oraInizio.format(fmtOra));
        cmbOraFineModuloAttivo.setItems(FXCollections.observableArrayList(
                diarioCorrente.getOreFineSelezionabili(data, oraInizio)));
        cmbOraFineModuloAttivo.setValue(oraFine);
        // Il diario viene ridisegnato (stessa settimana) con il nuovo slot evidenziato
        visualizzaDiario(aulaCorrenteDiario, docenteCorrenteDiario, dataRiferimentoDiario);
    }

    /**
     * @brief Visualizza un'altra settimana nel Diario Settimanale (IU1.5).
     *
     * Aggiorna la vista del diario settimanale caricando la settimana che
     * contiene la nuova data di riferimento indicata dall'utente.
     *
     * @param[in] nuovaDataRiferimento Data appartenente alla nuova settimana da visualizzare.
     * @pre `nuovaDataRiferimento != null`.
     * @post Il diario settimanale visualizzato si aggiorna sulla settimana
     *       contenente `nuovaDataRiferimento`.
     */
    public void cambiaSettimana(LocalDate nuovaDataRiferimento) {
        if (aulaCorrenteDiario != null && nuovaDataRiferimento != null) {
            visualizzaDiario(aulaCorrenteDiario, docenteCorrenteDiario, nuovaDataRiferimento);
        }
    }
}
