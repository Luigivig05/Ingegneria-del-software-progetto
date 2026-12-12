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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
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
    private ServizioPrenotazioni servizioPrenotazioni;
    private ServizioDisponibilita servizioDisponibilita;
    private ServizioAule servizioAule;
    private ServizioDocenti servizioDocenti;
    private BarraStato barraStato;
    private Prenotazione prenotazioneSelezionata;
    private boolean flagRicorrenza;
    private LocalDate dataFineRicorrenza;

    private TableView<Prenotazione> tabellaPrenotazioni;
    private Label lblTabellaVuota;

    private TextField txtFiltroAula;
    private TextField txtFiltroDocente;
    private ComboBox<TipoAttivita> cmbFiltroTipo;
    private DatePicker dpFiltroData;
    private ComboBox<LocalTime> cmbFiltroOraDa;
    private ComboBox<LocalTime> cmbFiltroOraA;

    private Button btnModifica;
    private Button btnCancella;

    private Aula aulaCorrenteDiario;
    private Docente docenteCorrenteDiario;
    private LocalDate dataRiferimentoDiario;
    private LocalDate dataSlotSelezionata;
    private LocalTime oraInizioSlotSelezionata;
    private LocalTime oraFineSlotSelezionata;
    private boolean modalitaModificaDiario;

    private TextField txtDataModuloAttivo;
    private TextField txtOraInizioModuloAttivo;
    private ComboBox<LocalTime> cmbOraFineModuloAttivo;
    private CheckBox chkRicorrenteModuloAttivo;
    private DatePicker dpFineRicorrenzaModuloAttivo;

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

        setSpacing(16);
        setPadding(new Insets(20));

        // Intestazione e pulsanti principali
        Label titoloPagina = new Label("Prenotazioni");
        titoloPagina.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        titoloPagina.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(titoloPagina, Priority.ALWAYS);

        Button btnNuovaPrenotazione = new Button("+ Nuova prenotazione");
        btnNuovaPrenotazione.setStyle(
                "-fx-background-color: #1d63dc; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-padding: 8 16 8 16;");

        this.btnModifica = new Button("Modifica");
        this.btnModifica.setStyle("-fx-padding: 8 14 8 14;");
        this.btnModifica.setDisable(true);

        this.btnCancella = new Button("Cancella");
        this.btnCancella.setStyle("-fx-text-fill: #dc2626; -fx-padding: 8 14 8 14;");
        this.btnCancella.setDisable(true);

        HBox intestazione = new HBox(10, titoloPagina, btnNuovaPrenotazione, this.btnModifica, this.btnCancella);
        intestazione.setAlignment(Pos.CENTER_LEFT);

        // Barra filtri
        Label lblFiltroAula = new Label("Filtra per Aula (codice o nome)");
        lblFiltroAula.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        this.txtFiltroAula = new TextField();
        this.txtFiltroAula.setPromptText("Inizia a scrivere (es. F1, Ventre...)");
        VBox boxAula = new VBox(4, lblFiltroAula, this.txtFiltroAula);
        HBox.setHgrow(boxAula, Priority.ALWAYS);

        Label lblFiltroDocente = new Label("Filtra per Docente (cognome o e-mail)");
        lblFiltroDocente.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        this.txtFiltroDocente = new TextField();
        this.txtFiltroDocente.setPromptText("Inizia a scrivere (es. Ritrovato...)");
        VBox boxDocente = new VBox(4, lblFiltroDocente, this.txtFiltroDocente);
        HBox.setHgrow(boxDocente, Priority.ALWAYS);

        Label lblFiltroTipo = new Label("Tipo Attività");
        lblFiltroTipo.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        this.cmbFiltroTipo = new ComboBox<>(FXCollections.observableArrayList(TipoAttivita.values()));
        this.cmbFiltroTipo.setPromptText("Tutte le attività");
        this.cmbFiltroTipo.setPrefWidth(210);
        VBox boxTipo = new VBox(4, lblFiltroTipo, this.cmbFiltroTipo);

        HBox rigaFiltri1 = new HBox(12, boxAula, boxDocente, boxTipo);
        rigaFiltri1.setAlignment(Pos.BOTTOM_LEFT);

        List<LocalTime> oreInizioDisponibili = new ArrayList<>();
        for (int h = 8; h <= 17; h++) {
            oreInizioDisponibili.add(LocalTime.of(h, 0));
        }
        List<LocalTime> oreFineDisponibili = new ArrayList<>();
        for (int h = 9; h <= 18; h++) {
            oreFineDisponibili.add(LocalTime.of(h, 0));
        }

        Label lblFiltroData = new Label("Data (GG/MM/AAAA)");
        lblFiltroData.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        this.dpFiltroData = new DatePicker();
        this.dpFiltroData.setPromptText("gg/mm/aaaa");
        this.dpFiltroData.setPrefWidth(175);
        VBox boxData = new VBox(4, lblFiltroData, this.dpFiltroData);

        Label lblFiltroOraDa = new Label("Fascia Oraria — Dalle (08:00–18:00)");
        lblFiltroOraDa.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        this.cmbFiltroOraDa = new ComboBox<>(FXCollections.observableArrayList(oreInizioDisponibili));
        this.cmbFiltroOraDa.setPromptText("Qualsiasi");
        this.cmbFiltroOraDa.setMaxWidth(Double.MAX_VALUE);
        VBox boxOraDa = new VBox(4, lblFiltroOraDa, this.cmbFiltroOraDa);
        HBox.setHgrow(boxOraDa, Priority.ALWAYS);

        Label lblFiltroOraA = new Label("Fascia Oraria — Alle (08:00–18:00)");
        lblFiltroOraA.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        this.cmbFiltroOraA = new ComboBox<>(FXCollections.observableArrayList(oreFineDisponibili));
        this.cmbFiltroOraA.setPromptText("Qualsiasi");
        this.cmbFiltroOraA.setMaxWidth(Double.MAX_VALUE);
        VBox boxOraA = new VBox(4, lblFiltroOraA, this.cmbFiltroOraA);
        HBox.setHgrow(boxOraA, Priority.ALWAYS);

        Button btnCerca = new Button("Cerca");
        btnCerca.setStyle(
                "-fx-background-color: #1e293b; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-padding: 8 20 8 20;");

        Button btnAzzeraFiltri = new Button("Azzera Filtri");
        btnAzzeraFiltri.setStyle("-fx-padding: 8 14 8 14;");

        HBox rigaFiltri2 = new HBox(12, boxData, boxOraDa, boxOraA, btnCerca, btnAzzeraFiltri);
        rigaFiltri2.setAlignment(Pos.BOTTOM_LEFT);

        VBox boxFiltri = new VBox(12, rigaFiltri1, rigaFiltri2);
        boxFiltri.setPadding(new Insets(16));
        boxFiltri.setStyle("-fx-background-color: white; -fx-border-color: lightgray; -fx-border-width: 1;");

        // Tabella elenco prenotazioni
        this.tabellaPrenotazioni = new TableView<>();
        this.lblTabellaVuota = new Label("Nessuna prenotazione presente.");
        this.tabellaPrenotazioni.setPlaceholder(this.lblTabellaVuota);
        this.tabellaPrenotazioni.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        final DateTimeFormatter fmtData = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_DATA);
        final DateTimeFormatter fmtOra = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_ORA);
        final String[] nomiGiorni = {"Lun", "Mar", "Mer", "Gio", "Ven", "Sab", "Dom"};

        TableColumn<Prenotazione, String> colSel = new TableColumn<>("SEL.");
        colSel.setMaxWidth(55);
        colSel.setMinWidth(45);
        colSel.setCellValueFactory(cella -> new SimpleStringProperty(
                cella.getValue() == prenotazioneSelezionata ? "●" : "○"));

        TableColumn<Prenotazione, String> colCodice = new TableColumn<>("CODICE");
        colCodice.setCellValueFactory(cella -> new SimpleStringProperty(cella.getValue().getCodice()));

        TableColumn<Prenotazione, String> colData = new TableColumn<>("DATA");
        colData.setCellValueFactory(cella -> {
            LocalDate d = cella.getValue().getFascia().getData();
            String giorno = nomiGiorni[d.getDayOfWeek().getValue() - 1];
            return new SimpleStringProperty(d.format(fmtData) + " (" + giorno + ")");
        });

        TableColumn<Prenotazione, String> colOrario = new TableColumn<>("FASCIA ORARIA");
        colOrario.setCellValueFactory(cella -> {
            FasciaOraria f = cella.getValue().getFascia();
            return new SimpleStringProperty(f.getOraInizio().format(fmtOra) + " - " + f.getOraFine().format(fmtOra));
        });

        TableColumn<Prenotazione, String> colAula = new TableColumn<>("AULA");
        colAula.setCellValueFactory(cella -> {
            Aula a = cella.getValue().getAula();
            String testo = (a != null) ? a.getCodice() : "Aula rimossa";
            return new SimpleStringProperty(testo);
        });

        TableColumn<Prenotazione, String> colDocente = new TableColumn<>("DOCENTE");
        colDocente.setCellValueFactory(cella -> {
            Docente d = cella.getValue().getDocente();
            String testo = (d != null) ? d.getCognome() + " " + d.getNome() : "Docente rimosso";
            return new SimpleStringProperty(testo);
        });

        TableColumn<Prenotazione, String> colAttivita = new TableColumn<>("ATTIVITÀ & TITOLO");
        colAttivita.setCellValueFactory(cella -> new SimpleStringProperty(
                cella.getValue().getTipo() + " - " + cella.getValue().getDenominazione()));

        TableColumn<Prenotazione, String> colSerieStato = new TableColumn<>("SERIE / STATO");
        colSerieStato.setCellValueFactory(cella -> {
            Prenotazione p = cella.getValue();
            String stato = p.isFutura(LocalDateTime.now()) ? "Futura" : "Passata";
            String testo = (p.getSerie() != null)
                    ? "Serie " + p.getSerie().getCodice() + " (" + stato + ")"
                    : stato;
            return new SimpleStringProperty(testo);
        });

        this.tabellaPrenotazioni.getColumns().addAll(colSel, colCodice, colData, colOrario,
                colAula, colDocente, colAttivita, colSerieStato);
        VBox.setVgrow(this.tabellaPrenotazioni, Priority.ALWAYS);

        // Abilita modifica/cancellazione solo sulle prenotazioni future
        this.tabellaPrenotazioni.getSelectionModel().selectedItemProperty().addListener(
                new ChangeListener<Prenotazione>() {
                    @Override
                    public void changed(ObservableValue<? extends Prenotazione> obs,
                                        Prenotazione vecchia, Prenotazione nuova) {
                        prenotazioneSelezionata = nuova;
                        tabellaPrenotazioni.refresh();
                        boolean futura = (nuova != null && nuova.isFutura(LocalDateTime.now()));
                        btnModifica.setDisable(!futura);
                        btnCancella.setDisable(!futura);
                    }
                });

        btnCerca.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                GestoreMessaggi gestoreMessaggi = new GestoreMessaggi();
                Aula aulaFiltro = null;
                String testoAula = txtFiltroAula.getText().trim().toLowerCase();
                if (!testoAula.isEmpty()) {
                    for (Aula a : servizioAule.elenco()) {
                        if (a.getCodice().toLowerCase().equals(testoAula)
                                || a.getNome().toLowerCase().equals(testoAula)
                                || a.getCodice().toLowerCase().contains(testoAula)
                                || a.getNome().toLowerCase().contains(testoAula)) {
                            aulaFiltro = a;
                            break;
                        }
                    }
                    if (aulaFiltro == null) {
                        gestoreMessaggi.mostraErrore("Nessuna aula corrispondente al testo inserito.");
                        return;
                    }
                }

                Docente docenteFiltro = null;
                String testoDocente = txtFiltroDocente.getText().trim().toLowerCase();
                if (!testoDocente.isEmpty()) {
                    for (Docente d : servizioDocenti.elenco()) {
                        String nominativo = (d.getCognome() + " " + d.getNome()).toLowerCase();
                        if (d.getCognome().toLowerCase().equals(testoDocente)
                                || d.getEmail().toLowerCase().equals(testoDocente)
                                || nominativo.contains(testoDocente)
                                || d.getEmail().toLowerCase().contains(testoDocente)) {
                            docenteFiltro = d;
                            break;
                        }
                    }
                    if (docenteFiltro == null) {
                        gestoreMessaggi.mostraErrore("Nessun docente corrispondente al testo inserito.");
                        return;
                    }
                }

                FiltroPrenotazioni filtro = new FiltroPrenotazioni(
                        aulaFiltro,
                        docenteFiltro,
                        dpFiltroData.getValue(),
                        cmbFiltroOraDa.getValue(),
                        cmbFiltroOraA.getValue(),
                        cmbFiltroTipo.getValue());
                visualizzaPrenotazioni(filtro);
            }
        });

        btnAzzeraFiltri.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                txtFiltroAula.clear();
                txtFiltroDocente.clear();
                cmbFiltroTipo.setValue(null);
                dpFiltroData.setValue(null);
                cmbFiltroOraDa.setValue(null);
                cmbFiltroOraA.setValue(null);
                visualizzaPrenotazioni(new FiltroPrenotazioni(null, null, null, null, null, null));
            }
        });

        // Dialogo di ricerca disponibilità prima di aprire il diario settimanale
        btnNuovaPrenotazione.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                GestoreMessaggi gestoreMessaggi = new GestoreMessaggi();
                List<Docente> docenti = servizioDocenti.elenco();
                if (docenti.isEmpty()) {
                    gestoreMessaggi.mostraInformazione("Nessun docente presente in archivio.");
                    return;
                }
                List<Aula> aule = servizioAule.elenco();
                if (aule.isEmpty()) {
                    gestoreMessaggi.mostraInformazione("Nessuna aula presente in archivio.");
                    return;
                }

                Dialog<ButtonType> dialogoRicerca = new Dialog<>();
                dialogoRicerca.setTitle("Nuova Prenotazione - Ricerca Disponibilità");
                dialogoRicerca.setHeaderText("Seleziona il docente responsabile (*) e i criteri opzionali");

                ButtonType btnCercaAule = new ButtonType("Cerca Aule", ButtonData.OK_DONE);
                ButtonType btnAnnulla = new ButtonType("Annulla", ButtonData.CANCEL_CLOSE);
                dialogoRicerca.getDialogPane().getButtonTypes().addAll(btnCercaAule, btnAnnulla);

                final ComboBox<Docente> cmbDocente = new ComboBox<>(FXCollections.observableArrayList(docenti));
                cmbDocente.setPromptText("Seleziona docente...");
                cmbDocente.setMaxWidth(Double.MAX_VALUE);

                final DatePicker dpData = new DatePicker();
                dpData.setPromptText("Data opzionale");

                List<LocalTime> oreDa = new ArrayList<>();
                for (int h = 8; h <= 17; h++) {
                    oreDa.add(LocalTime.of(h, 0));
                }
                final ComboBox<LocalTime> cmbOraInizio = new ComboBox<>(FXCollections.observableArrayList(oreDa));
                cmbOraInizio.setPromptText("Opzionale");

                List<LocalTime> oreA = new ArrayList<>();
                for (int h = 9; h <= 18; h++) {
                    oreA.add(LocalTime.of(h, 0));
                }
                final ComboBox<LocalTime> cmbOraFine = new ComboBox<>(FXCollections.observableArrayList(oreA));
                cmbOraFine.setPromptText("Opzionale");

                final TextField txtCapienza = new TextField();
                txtCapienza.setPromptText("Es. 80");

                final ComboBox<Aula> cmbAuleTrovate = new ComboBox<>();
                cmbAuleTrovate.setPromptText("Premi 'Cerca Aule' per filtrare");
                cmbAuleTrovate.setMaxWidth(Double.MAX_VALUE);
                cmbAuleTrovate.setDisable(true);

                final Button btnApriDiario = new Button("Apri Diario Settimanale");
                btnApriDiario.setStyle(
                        "-fx-background-color: #1d63dc; -fx-text-fill: white; -fx-font-weight: bold;");
                btnApriDiario.setDisable(true);

                GridPane griglia = new GridPane();
                griglia.setHgap(10);
                griglia.setVgap(10);
                griglia.setPadding(new Insets(20));

                griglia.add(new Label("Docente responsabile *:"), 0, 0);
                griglia.add(cmbDocente, 1, 0);
                griglia.add(new Label("Data:"), 0, 1);
                griglia.add(dpData, 1, 1);
                griglia.add(new Label("Ora inizio:"), 0, 2);
                griglia.add(cmbOraInizio, 1, 2);
                griglia.add(new Label("Ora fine:"), 0, 3);
                griglia.add(cmbOraFine, 1, 3);
                griglia.add(new Label("Capienza minima:"), 0, 4);
                griglia.add(txtCapienza, 1, 4);
                griglia.add(new Label("Aula idonea *:"), 0, 5);
                griglia.add(cmbAuleTrovate, 1, 5);
                griglia.add(btnApriDiario, 1, 6);

                dialogoRicerca.getDialogPane().setContent(griglia);

                cmbAuleTrovate.valueProperty().addListener(new ChangeListener<Aula>() {
                    @Override
                    public void changed(ObservableValue<? extends Aula> obs, Aula vecchia, Aula nuova) {
                        btnApriDiario.setDisable(nuova == null);
                    }
                });

                btnApriDiario.setOnAction(new EventHandler<ActionEvent>() {
                    @Override
                    public void handle(ActionEvent ev) {
                        Aula aulaScelta = cmbAuleTrovate.getValue();
                        Docente docenteScelto = cmbDocente.getValue();
                        if (aulaScelta != null && docenteScelto != null) {
                            LocalDate dataRif = (dpData.getValue() != null) ? dpData.getValue() : LocalDate.now();
                            dialogoRicerca.setResult(btnAnnulla);
                            dialogoRicerca.close();

                            modalitaModificaDiario = false;
                            dataSlotSelezionata = null;
                            oraInizioSlotSelezionata = null;
                            oraFineSlotSelezionata = null;
                            visualizzaDiario(aulaScelta, docenteScelto, dataRif);
                        }
                    }
                });

                while (true) {
                    Optional<ButtonType> scelta = dialogoRicerca.showAndWait();
                    if (!scelta.isPresent() || scelta.get() != btnCercaAule) {
                        break;
                    }
                    Docente doc = cmbDocente.getValue();
                    if (doc == null) {
                        gestoreMessaggi.mostraErrore("Seleziona obbligatoriamente un docente responsabile.");
                        continue;
                    }
                    Integer capienzaMin = null;
                    String testoCap = txtCapienza.getText().trim();
                    if (!testoCap.isEmpty()) {
                        try {
                            capienzaMin = Integer.parseInt(testoCap);
                            if (capienzaMin <= 0) {
                                gestoreMessaggi.mostraErrore("La capienza minima deve essere maggiore di zero.");
                                continue;
                            }
                        } catch (NumberFormatException ex) {
                            gestoreMessaggi.mostraErrore("La capienza minima deve essere un numero intero valido.");
                            continue;
                        }
                    }
                    CriteriDisponibilita criteri = new CriteriDisponibilita(
                            doc, dpData.getValue(), cmbOraInizio.getValue(), cmbOraFine.getValue(), capienzaMin);
                    List<Aula> idonee = cercaAuleDisponibili(criteri);
                    if (!idonee.isEmpty()) {
                        cmbAuleTrovate.setItems(FXCollections.observableArrayList(idonee));
                        cmbAuleTrovate.setDisable(false);
                        cmbAuleTrovate.setValue(idonee.get(0));
                    } else {
                        cmbAuleTrovate.getItems().clear();
                        cmbAuleTrovate.setDisable(true);
                    }
                }
            }
        });

        // Dialogo di modifica prenotazione
        this.btnModifica.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                if (prenotazioneSelezionata == null) {
                    return;
                }
                final Prenotazione corrente = prenotazioneSelezionata;
                final Aula aulaFissa = corrente.getAula();
                final Docente docenteFisso = corrente.getDocente();

                FasciaOraria fasciaIniziale = corrente.getFascia();
                dataSlotSelezionata = fasciaIniziale.getData();
                oraInizioSlotSelezionata = fasciaIniziale.getOraInizio();
                oraFineSlotSelezionata = fasciaIniziale.getOraFine();

                Dialog<ButtonType> dialogo = new Dialog<>();
                dialogo.setTitle("Modifica Prenotazione");
                dialogo.setHeaderText("Modifica prenotazione " + corrente.getCodice()
                        + " (aula e docente in sola lettura)");

                ButtonType btnConferma = new ButtonType("Conferma", ButtonData.OK_DONE);
                ButtonType btnAnnulla = new ButtonType("Annulla", ButtonData.CANCEL_CLOSE);
                dialogo.getDialogPane().getButtonTypes().addAll(btnConferma, btnAnnulla);

                TextField txtAula = new TextField(
                        aulaFissa != null ? aulaFissa.getCodice() + " - " + aulaFissa.getNome() : "");
                txtAula.setEditable(false);
                txtAula.setDisable(true);

                TextField txtDocente = new TextField(
                        docenteFisso != null ? docenteFisso.getCognome() + " " + docenteFisso.getNome() : "");
                txtDocente.setEditable(false);
                txtDocente.setDisable(true);

                txtDataModuloAttivo = new TextField(dataSlotSelezionata.format(fmtData));
                txtDataModuloAttivo.setEditable(false);
                txtDataModuloAttivo.setDisable(true);

                txtOraInizioModuloAttivo = new TextField(oraInizioSlotSelezionata.format(fmtOra));
                txtOraInizioModuloAttivo.setEditable(false);
                txtOraInizioModuloAttivo.setDisable(true);

                List<LocalTime> oreFineMod = new ArrayList<>();
                for (int h = oraInizioSlotSelezionata.getHour() + 1; h <= 18; h++) {
                    oreFineMod.add(LocalTime.of(h, 0));
                }
                cmbOraFineModuloAttivo = new ComboBox<>(FXCollections.observableArrayList(oreFineMod));
                cmbOraFineModuloAttivo.setValue(oraFineSlotSelezionata);

                Button btnCambiaSlotDiario = new Button("Cambia data / orario dal Diario");

                final ComboBox<TipoAttivita> cmbTipo = new ComboBox<>(
                        FXCollections.observableArrayList(TipoAttivita.values()));
                cmbTipo.setValue(corrente.getTipo());

                final TextField txtDenominazione = new TextField(corrente.getDenominazione());

                ToggleGroup gruppoAmbito = new ToggleGroup();
                final RadioButton rbSoloOccorrenza = new RadioButton("Solo questa occorrenza");
                rbSoloOccorrenza.setToggleGroup(gruppoAmbito);
                rbSoloOccorrenza.setSelected(true);

                final RadioButton rbTutteFuture = new RadioButton("Tutte le occorrenze future della serie");
                rbTutteFuture.setToggleGroup(gruppoAmbito);

                GridPane griglia = new GridPane();
                griglia.setHgap(10);
                griglia.setVgap(10);
                griglia.setPadding(new Insets(20));

                griglia.add(new Label("Aula:"), 0, 0);
                griglia.add(txtAula, 1, 0);
                griglia.add(new Label("Docente:"), 0, 1);
                griglia.add(txtDocente, 1, 1);
                griglia.add(new Label("Data:"), 0, 2);
                griglia.add(txtDataModuloAttivo, 1, 2);
                griglia.add(new Label("Ora inizio:"), 0, 3);
                griglia.add(txtOraInizioModuloAttivo, 1, 3);
                griglia.add(new Label("Ora fine *:"), 0, 4);
                griglia.add(cmbOraFineModuloAttivo, 1, 4);
                griglia.add(btnCambiaSlotDiario, 1, 5);
                griglia.add(new Label("Tipo attività *:"), 0, 6);
                griglia.add(cmbTipo, 1, 6);
                griglia.add(new Label("Denominazione *:"), 0, 7);
                griglia.add(txtDenominazione, 1, 7);

                if (corrente.isRicorrente()) {
                    VBox boxAmbito = new VBox(6, rbSoloOccorrenza, rbTutteFuture);
                    griglia.add(new Label("Ambito modifica:"), 0, 8);
                    griglia.add(boxAmbito, 1, 8);
                }

                dialogo.getDialogPane().setContent(griglia);

                btnCambiaSlotDiario.setOnAction(new EventHandler<ActionEvent>() {
                    @Override
                    public void handle(ActionEvent ev) {
                        modalitaModificaDiario = true;
                        visualizzaDiario(aulaFissa, docenteFisso, dataSlotSelezionata);
                    }
                });

                while (true) {
                    Optional<ButtonType> scelta = dialogo.showAndWait();
                    if (!scelta.isPresent() || scelta.get() != btnConferma) {
                        break;
                    }
                    boolean serieFutura = (corrente.isRicorrente() && rbTutteFuture.isSelected());
                    LocalDate fineSerie = serieFutura ? corrente.getSerie().getDataTermine() : null;
                    FasciaOraria fascia = new FasciaOraria(
                            dataSlotSelezionata, oraInizioSlotSelezionata, cmbOraFineModuloAttivo.getValue());
                    DatiPrenotazione dati = new DatiPrenotazione(
                            docenteFisso, aulaFissa, txtDenominazione.getText().trim(),
                            cmbTipo.getValue(), fascia, serieFutura, fineSerie);

                    EsitoOperazione esito = modificaPrenotazione(dati, serieFutura);
                    if (esito != null) {
                        break;
                    }
                }

                modalitaModificaDiario = false;
                txtDataModuloAttivo = null;
                txtOraInizioModuloAttivo = null;
                cmbOraFineModuloAttivo = null;
            }
        });

        // Cancellazione prenotazione singola o serie
        this.btnCancella.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                if (prenotazioneSelezionata == null) {
                    return;
                }
                if (prenotazioneSelezionata.isRicorrente()) {
                    ButtonType btnSoloQuesta = new ButtonType("Solo questa occorrenza", ButtonData.OK_DONE);
                    ButtonType btnTuttaSerie = new ButtonType("Tutte le future della serie", ButtonData.OK_DONE);
                    ButtonType btnAnnulla = new ButtonType("Annulla", ButtonData.CANCEL_CLOSE);

                    Alert sceltaSerie = new Alert(AlertType.CONFIRMATION,
                            "La prenotazione selezionata fa parte della serie "
                            + prenotazioneSelezionata.getSerie().getCodice()
                            + ".\nVuoi cancellare solo questa occorrenza o tutte le occorrenze future?",
                            btnSoloQuesta, btnTuttaSerie, btnAnnulla);
                    sceltaSerie.setTitle("Cancellazione prenotazione ricorrente");
                    sceltaSerie.setHeaderText(null);

                    Optional<ButtonType> scelta = sceltaSerie.showAndWait();
                    if (!scelta.isPresent() || scelta.get() == btnAnnulla) {
                        return;
                    }
                    cancellaPrenotazione(scelta.get() == btnTuttaSerie);
                } else {
                    cancellaPrenotazione(false);
                }
            }
        });

        getChildren().addAll(intestazione, boxFiltri, this.tabellaPrenotazioni);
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
        GestoreMessaggi gestoreMessaggi = new GestoreMessaggi();

        ErroriValidazione errori = filtro.verifica();
        if (!errori.isVuoto()) {
            gestoreMessaggi.mostraErrore(errori.getMessaggio());
            return Collections.emptyList();
        }

        List<Prenotazione> risultati = servizioPrenotazioni.elenca(filtro);
        if (risultati.isEmpty()) {
            if (filtro.isVuoto()) {
                lblTabellaVuota.setText("Nessuna prenotazione presente.");
            } else {
                lblTabellaVuota.setText("Nessuna prenotazione trovata.");
            }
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
        GestoreMessaggi gestoreMessaggi = new GestoreMessaggi();
        List<Aula> disponibili = servizioDisponibilita.cercaAuleDisponibili(criteri);
        if (disponibili.isEmpty()) {
            gestoreMessaggi.mostraInformazione("Nessuna aula disponibile nella fascia indicata.");
        }
        return disponibili;
    }

    LocalDate getDataRiferimentoDiario() {
        return dataRiferimentoDiario;
    }

    Docente getDocenteCorrenteDiario() {
        return docenteCorrenteDiario;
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

        List<Prenotazione> escluse = Collections.emptyList();
        if (modalitaModificaDiario && prenotazioneSelezionata != null) {
            escluse = Collections.singletonList(prenotazioneSelezionata);
        }

        DiarioSettimanale diario = servizioDisponibilita.generaDiario(aula, docente, data, escluse);
        SchermataDiarioSettimanale schermataDiario = new SchermataDiarioSettimanale(this, aula, diario);
        schermataDiario.visualizza();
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
        GestoreMessaggi gestoreMessaggi = new GestoreMessaggi();
        try {
            EsitoOperazione esito;
            if (dati.isRicorrente()) {
                esito = servizioPrenotazioni.inserisciRicorrente(dati);
            } else {
                esito = servizioPrenotazioni.inserisciSingola(dati);
            }

            visualizzaPrenotazioni(new FiltroPrenotazioni(null, null, null, null, null, null));
            barraStato.aggiorna(esito.getEsitoSalvataggio());
            gestoreMessaggi.mostraSuccesso(esito.getMessaggio());

            if (esito.getConflitti() != null && !esito.getConflitti().isEmpty()) {
                DateTimeFormatter fmtData = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_DATA);
                StringBuilder sb = new StringBuilder(
                        "Attenzione: alcune date della serie sono state saltate per conflitto:\n");
                for (Conflitto c : esito.getConflitti()) {
                    sb.append("- ").append(c.getData().format(fmtData)).append(": ")
                      .append(c.getTipo() == TipoConflitto.AULA_OCCUPATA ? "Aula occupata" : "Docente impegnato")
                      .append("\n");
                }
                gestoreMessaggi.mostraInformazione(sb.toString().trim());
            }
            if (esito.getEsitoNotifica() != null && !esito.getEsitoNotifica().isRiuscita()) {
                gestoreMessaggi.mostraInformazione(esito.getEsitoNotifica().getMessaggio());
            }
            return esito;
        } catch (ValidazioneException ex) {
            gestoreMessaggi.mostraErrore(ex.getErrori().getMessaggio());
            return null;
        } catch (ConflittiException ex) {
            DateTimeFormatter fmtData = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_DATA);
            StringBuilder sb = new StringBuilder();
            for (Conflitto c : ex.getConflitti()) {
                sb.append("- ").append(c.getData().format(fmtData)).append(": ")
                  .append(c.getTipo() == TipoConflitto.AULA_OCCUPATA ? "Aula occupata" : "Docente impegnato")
                  .append("\n");
            }
            gestoreMessaggi.mostraErrore(sb.toString().trim());
            return null;
        } catch (OperazioneRifiutataException | ErrorePersistenzaException ex) {
            gestoreMessaggi.mostraErrore(ex.getMessage());
            return null;
        }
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
        GestoreMessaggi gestoreMessaggi = new GestoreMessaggi();
        try {
            EsitoOperazione esito;
            if (tutteLeOccorrenzeFuture && prenotazioneSelezionata.isRicorrente()) {
                esito = servizioPrenotazioni.modificaSerieFutura(
                        prenotazioneSelezionata.getSerie(), dati);
            } else {
                esito = servizioPrenotazioni.modificaOccorrenza(prenotazioneSelezionata, dati);
            }

            visualizzaPrenotazioni(new FiltroPrenotazioni(null, null, null, null, null, null));
            barraStato.aggiorna(esito.getEsitoSalvataggio());
            gestoreMessaggi.mostraSuccesso(esito.getMessaggio());

            if (esito.getConflitti() != null && !esito.getConflitti().isEmpty()) {
                DateTimeFormatter fmtData = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_DATA);
                StringBuilder sb = new StringBuilder(
                        "Attenzione: alcune date della serie sono state saltate per conflitto:\n");
                for (Conflitto c : esito.getConflitti()) {
                    sb.append("- ").append(c.getData().format(fmtData)).append(": ")
                      .append(c.getTipo() == TipoConflitto.AULA_OCCUPATA ? "Aula occupata" : "Docente impegnato")
                      .append("\n");
                }
                gestoreMessaggi.mostraInformazione(sb.toString().trim());
            }
            if (esito.getEsitoNotifica() != null && !esito.getEsitoNotifica().isRiuscita()) {
                gestoreMessaggi.mostraInformazione(esito.getEsitoNotifica().getMessaggio());
            }
            return esito;
        } catch (ValidazioneException ex) {
            gestoreMessaggi.mostraErrore(ex.getErrori().getMessaggio());
            return null;
        } catch (ConflittiException ex) {
            DateTimeFormatter fmtData = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_DATA);
            StringBuilder sb = new StringBuilder();
            for (Conflitto c : ex.getConflitti()) {
                sb.append("- ").append(c.getData().format(fmtData)).append(": ")
                  .append(c.getTipo() == TipoConflitto.AULA_OCCUPATA ? "Aula occupata" : "Docente impegnato")
                  .append("\n");
            }
            gestoreMessaggi.mostraErrore(sb.toString().trim());
            return null;
        } catch (OperazioneRifiutataException | ErrorePersistenzaException ex) {
            gestoreMessaggi.mostraErrore(ex.getMessage());
            return null;
        }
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
        GestoreMessaggi gestoreMessaggi = new GestoreMessaggi();
        DateTimeFormatter fmtData = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_DATA);
        DateTimeFormatter fmtOra = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_ORA);

        String messaggioConferma;
        if (tutteLeOccorrenzeFuture && prenotazioneSelezionata.isRicorrente()) {
            SerieRicorrente serie = prenotazioneSelezionata.getSerie();
            int occorrenzeFuture = servizioPrenotazioni.contaOccorrenzeFuture(serie);
            if (occorrenzeFuture <= 0) {
                gestoreMessaggi.mostraInformazione(
                        "Nessuna prenotazione futura da cancellare per questa serie.");
                return null;
            }
            messaggioConferma = "Sei sicuro di voler eliminare tutte le " + occorrenzeFuture
                    + " occorrenze future della serie " + serie.getCodice()
                    + " (" + prenotazioneSelezionata.getDenominazione() + ")?\n"
                    + "Le occorrenze già iniziate o passate resteranno in archivio.";
        } else {
            FasciaOraria fascia = prenotazioneSelezionata.getFascia();
            messaggioConferma = "Sei sicuro di voler cancellare la prenotazione "
                    + prenotazioneSelezionata.getCodice() + " ("
                    + prenotazioneSelezionata.getDenominazione() + ") del "
                    + fascia.getData().format(fmtData) + " dalle "
                    + fascia.getOraInizio().format(fmtOra) + " alle "
                    + fascia.getOraFine().format(fmtOra) + "?";
        }

        FinestraConferma conferma = new FinestraConferma(messaggioConferma);
        if (!conferma.mostra()) {
            return null;
        }

        try {
            EsitoOperazione esito;
            if (tutteLeOccorrenzeFuture && prenotazioneSelezionata.isRicorrente()) {
                esito = servizioPrenotazioni.cancellaSerieFutura(prenotazioneSelezionata.getSerie());
            } else {
                esito = servizioPrenotazioni.cancellaSingola(prenotazioneSelezionata);
            }

            visualizzaPrenotazioni(new FiltroPrenotazioni(null, null, null, null, null, null));
            barraStato.aggiorna(esito.getEsitoSalvataggio());
            gestoreMessaggi.mostraSuccesso(esito.getMessaggio());

            if (esito.getEsitoNotifica() != null && !esito.getEsitoNotifica().isRiuscita()) {
                gestoreMessaggi.mostraInformazione(esito.getEsitoNotifica().getMessaggio());
            }
            return esito;
        } catch (OperazioneRifiutataException | ErrorePersistenzaException ex) {
            gestoreMessaggi.mostraErrore(ex.getMessage());
            return null;
        }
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
        if (chkRicorrenteModuloAttivo != null) {
            chkRicorrenteModuloAttivo.setSelected(attiva);
        }
        if (dpFineRicorrenzaModuloAttivo != null) {
            dpFineRicorrenzaModuloAttivo.setDisable(!attiva);
            if (!attiva) {
                dpFineRicorrenzaModuloAttivo.setValue(null);
            }
        }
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
        if (dpFineRicorrenzaModuloAttivo != null) {
            dpFineRicorrenzaModuloAttivo.setValue(data);
        }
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

        DateTimeFormatter fmtData = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_DATA);
        DateTimeFormatter fmtOra = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_ORA);

        if (txtDataModuloAttivo != null) {
            txtDataModuloAttivo.setText(data.format(fmtData));
        }
        if (txtOraInizioModuloAttivo != null) {
            txtOraInizioModuloAttivo.setText(oraInizio.format(fmtOra));
        }
        if (cmbOraFineModuloAttivo != null) {
            List<LocalTime> oreFine = new ArrayList<>();
            for (int h = oraInizio.getHour() + 1; h <= 18; h++) {
                oreFine.add(LocalTime.of(h, 0));
            }
            cmbOraFineModuloAttivo.setItems(FXCollections.observableArrayList(oreFine));
            cmbOraFineModuloAttivo.setValue(oraFine);
        }

        // Apre il modulo di completamento nel flusso di nuova prenotazione
        if (!modalitaModificaDiario && txtDataModuloAttivo == null
                && aulaCorrenteDiario != null && docenteCorrenteDiario != null) {
            final Aula aula = aulaCorrenteDiario;
            final Docente docente = docenteCorrenteDiario;

            Dialog<ButtonType> dialogo = new Dialog<>();
            dialogo.setTitle("Completa Prenotazione");
            dialogo.setHeaderText("Inserisci i dettagli della prenotazione (campi con * obbligatori)");

            ButtonType btnConferma = new ButtonType("Conferma", ButtonData.OK_DONE);
            ButtonType btnAnnulla = new ButtonType("Annulla", ButtonData.CANCEL_CLOSE);
            dialogo.getDialogPane().getButtonTypes().addAll(btnConferma, btnAnnulla);

            TextField txtAula = new TextField(aula.getCodice() + " - " + aula.getNome());
            txtAula.setEditable(false);
            txtAula.setDisable(true);

            TextField txtDocente = new TextField(docente.getCognome() + " " + docente.getNome());
            txtDocente.setEditable(false);
            txtDocente.setDisable(true);

            txtDataModuloAttivo = new TextField(dataSlotSelezionata.format(fmtData));
            txtDataModuloAttivo.setEditable(false);
            txtDataModuloAttivo.setDisable(true);

            txtOraInizioModuloAttivo = new TextField(oraInizioSlotSelezionata.format(fmtOra));
            txtOraInizioModuloAttivo.setEditable(false);
            txtOraInizioModuloAttivo.setDisable(true);

            List<LocalTime> oreFine = new ArrayList<>();
            for (int h = oraInizioSlotSelezionata.getHour() + 1; h <= 18; h++) {
                oreFine.add(LocalTime.of(h, 0));
            }
            cmbOraFineModuloAttivo = new ComboBox<>(FXCollections.observableArrayList(oreFine));
            cmbOraFineModuloAttivo.setValue(oraFineSlotSelezionata != null
                    ? oraFineSlotSelezionata : oreFine.get(0));

            final ComboBox<TipoAttivita> cmbTipo = new ComboBox<>(
                    FXCollections.observableArrayList(TipoAttivita.values()));
            cmbTipo.setValue(TipoAttivita.LEZIONE);

            final TextField txtDenominazione = new TextField();
            txtDenominazione.setPromptText("Es. Analisi Matematica I");

            chkRicorrenteModuloAttivo = new CheckBox("Prenotazione ricorrente (ogni 7 giorni)");
            dpFineRicorrenzaModuloAttivo = new DatePicker();
            dpFineRicorrenzaModuloAttivo.setPromptText("Data di termine serie");
            dpFineRicorrenzaModuloAttivo.setDisable(true);

            impostaRicorrenza(false);

            chkRicorrenteModuloAttivo.selectedProperty().addListener(new ChangeListener<Boolean>() {
                @Override
                public void changed(ObservableValue<? extends Boolean> obs, Boolean vecchio, Boolean nuovo) {
                    impostaRicorrenza(nuovo);
                }
            });

            dpFineRicorrenzaModuloAttivo.valueProperty().addListener(new ChangeListener<LocalDate>() {
                @Override
                public void changed(ObservableValue<? extends LocalDate> obs, LocalDate vecchia, LocalDate nuova) {
                    if (nuova != null) {
                        selezionaDataFineRicorrenza(nuova);
                    }
                }
            });

            GridPane griglia = new GridPane();
            griglia.setHgap(10);
            griglia.setVgap(10);
            griglia.setPadding(new Insets(20));

            griglia.add(new Label("Aula:"), 0, 0);
            griglia.add(txtAula, 1, 0);
            griglia.add(new Label("Docente:"), 0, 1);
            griglia.add(txtDocente, 1, 1);
            griglia.add(new Label("Data inizio:"), 0, 2);
            griglia.add(txtDataModuloAttivo, 1, 2);
            griglia.add(new Label("Ora inizio:"), 0, 3);
            griglia.add(txtOraInizioModuloAttivo, 1, 3);
            griglia.add(new Label("Ora fine *:"), 0, 4);
            griglia.add(cmbOraFineModuloAttivo, 1, 4);
            griglia.add(new Label("Tipo attività *:"), 0, 5);
            griglia.add(cmbTipo, 1, 5);
            griglia.add(new Label("Denominazione *:"), 0, 6);
            griglia.add(txtDenominazione, 1, 6);
            griglia.add(chkRicorrenteModuloAttivo, 1, 7);
            griglia.add(new Label("Data termine ricorrenza:"), 0, 8);
            griglia.add(dpFineRicorrenzaModuloAttivo, 1, 8);

            dialogo.getDialogPane().setContent(griglia);

            while (true) {
                Optional<ButtonType> scelta = dialogo.showAndWait();
                if (!scelta.isPresent() || scelta.get() != btnConferma) {
                    break;
                }
                FasciaOraria fascia = new FasciaOraria(
                        dataSlotSelezionata, oraInizioSlotSelezionata, cmbOraFineModuloAttivo.getValue());
                DatiPrenotazione dati = new DatiPrenotazione(
                        docente, aula, txtDenominazione.getText().trim(),
                        cmbTipo.getValue(), fascia, flagRicorrenza, dataFineRicorrenza);

                EsitoOperazione esito = inserisciPrenotazione(dati);
                if (esito != null) {
                    break;
                }
            }

            txtDataModuloAttivo = null;
            txtOraInizioModuloAttivo = null;
            cmbOraFineModuloAttivo = null;
            chkRicorrenteModuloAttivo = null;
            dpFineRicorrenzaModuloAttivo = null;
        }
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