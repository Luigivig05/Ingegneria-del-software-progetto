/**
 * @file SchermataDiarioSettimanale.java
 * @brief Definizione della classe SchermataDiarioSettimanale.
 *
 * Modella la schermata che mostra la griglia settimanale delle occupazioni
 * di un'aula e consente all'utente di selezionare data e fascia oraria libera
 * per una nuova prenotazione.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.interfaccia;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import prenotazioneaule.modello.Aula;
import prenotazioneaule.modello.DiarioSettimanale;
import prenotazioneaule.modello.FasciaOraria;
import prenotazioneaule.modello.FormatiDataOra;
import prenotazioneaule.modello.Prenotazione;
import prenotazioneaule.modello.StatoSlot;

/**
 * @brief Visualizzazione tabellare della settimana di un'aula, con
 *        selezione degli slot liberi (IU1.5, IU2.2a, IU2.2b).
 *
 * Mostra lo stato degli slot orari dell'aula nei diversi giorni della
 * settimana e guida l'utente nella scelta dell'orario di inizio e di fine,
 * comunicando poi l'intervallo selezionato a SchermataPrenotazioni.
 *
 * @see SchermataPrenotazioni
 * @see DiarioSettimanale
 * @see Aula
 */
public class SchermataDiarioSettimanale {
    private static final String STILE_SLOT_LIBERO =
            "-fx-background-color: white; -fx-text-fill: #64748b; " +
            "-fx-font-size: 11px; -fx-border-color: #e2e8f0; -fx-border-width: 0.5;";
    private static final String STILE_SLOT_SELEZIONATO =
            "-fx-background-color: #dbeafe; -fx-text-fill: #1d4ed8; " +
            "-fx-font-weight: bold; -fx-font-size: 11px; -fx-border-color: #3b82f6;";

    private SchermataPrenotazioni schermataPrenotazioni;
    private DiarioSettimanale diario;
    private Aula aula;

    private LocalDate inizioSettimana;
    private LocalDate dataSelezionata;
    private LocalTime oraInizioSelezionata;

    private Stage finestra;
    private Button pulsanteSlotSelezionato;
    private Label lblSlotScelto;
    private ComboBox<LocalTime> cmbOraFine;
    private Button btnConfermaSlot;

    /**
     * @brief Costruttore della schermata del diario settimanale.
     *
     * Associa alla schermata il riferimento a SchermataPrenotazioni per la
     * trasmissione dello slot scelto, l'aula di riferimento e il relativo
     * diario settimanale da visualizzare.
     *
     * @param[in] schermataPrenotazioni Schermata a cui comunicare lo slot selezionato
     *            (vedi SchermataPrenotazioni#impostaSlot).
     * @param[in] aula Aula di cui visualizzare la settimana.
     * @param[in] diario Diario settimanale contenente lo stato degli slot dell'aula.
     * @pre `schermataPrenotazioni != null && aula != null && diario != null`.
     * @post La schermata è inizializzata con la schermata delle prenotazioni,
     *       l'aula e il diario settimanale associati.
     */
    public SchermataDiarioSettimanale(SchermataPrenotazioni schermataPrenotazioni,
                                      Aula aula, DiarioSettimanale diario) {
        this.schermataPrenotazioni = schermataPrenotazioni;
        this.aula = aula;
        this.diario = diario;
        this.inizioSettimana = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        this.dataSelezionata = null;
        this.oraInizioSelezionata = null;
    }

    /**
     * @brief Visualizza la griglia settimanale (IU1.5).
     *
     * Mostra la tabella dei giorni e delle fasce orarie del diario settimanale,
     * evidenziando gli slot liberi e quelli già occupati.
     *
     * @post La griglia settimanale dell'aula è visibile sullo schermo.
     */
    public void visualizza() {
        DateTimeFormatter fmtData = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_DATA);
        DateTimeFormatter fmtGiornoMese = DateTimeFormatter.ofPattern("dd/MM");
        DateTimeFormatter fmtOra = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_ORA);
        String[] nomiGiorni = {"Lunedì", "Martedì", "Mercoledì", "Giovedì", "Venerdì", "Sabato", "Domenica"};

        finestra = new Stage();
        finestra.initModality(Modality.APPLICATION_MODAL);
        finestra.setTitle("Diario Settimanale - " + aula.getCodice());

        // Intestazione sinistra: titolo e badge aula
        Label lblTitolo = new Label("Diario Settimanale (Lun–Dom ×\n08:00–18:00)");
        lblTitolo.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Label badgeAula = new Label(aula.getCodice() + " — " + aula.getNome()
                + "\n(" + aula.getCapienza() + " posti)");
        badgeAula.setStyle("-fx-background-color: #dbeafe; -fx-text-fill: #1d4ed8; " +
                "-fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 6 12 6 12; " +
                "-fx-background-radius: 14;");

        HBox rigaTitoloAula = new HBox(12, lblTitolo, badgeAula);
        rigaTitoloAula.setAlignment(Pos.CENTER_LEFT);

        // Intestazione destra: legenda + barra settimana
        Label legLibero = new Label("Libero");
        legLibero.setStyle("-fx-background-color: white; -fx-border-color: #cbd5e1; " +
                "-fx-text-fill: #334155; -fx-font-size: 11px; -fx-padding: 3 8 3 8; -fx-border-radius: 4; -fx-background-radius: 4;");

        Label legOccupata = new Label("Aula occupata");
        legOccupata.setStyle("-fx-background-color: #fee2e2; -fx-border-color: #fca5a5; " +
                "-fx-text-fill: #991b1b; -fx-font-size: 11px; -fx-padding: 3 8 3 8; -fx-border-radius: 4; -fx-background-radius: 4;");

        Label legDocente = new Label("✕ Docente impegnato");
        legDocente.setStyle("-fx-background-color: #fef3c7; -fx-border-color: #fcd34d; " +
                "-fx-text-fill: #92400e; -fx-font-size: 11px; -fx-padding: 3 8 3 8; -fx-border-radius: 4; -fx-background-radius: 4;");

        Label legFestivo = new Label("Passato / Festivo");
        legFestivo.setStyle("-fx-background-color: #f1f5f9; -fx-border-color: #cbd5e1; " +
                "-fx-text-fill: #64748b; -fx-font-size: 11px; -fx-padding: 3 8 3 8; -fx-border-radius: 4; -fx-background-radius: 4;");

        HBox legenda = new HBox(8, legLibero, legOccupata, legDocente, legFestivo);
        legenda.setAlignment(Pos.CENTER_RIGHT);

        Button btnPrec = new Button("← Prec.");
        btnPrec.setStyle("-fx-background-color: transparent; -fx-font-weight: bold; -fx-font-size: 11px;");

        LocalDate fineSettimana = inizioSettimana.plusDays(6);
        Label lblIntervallo = new Label(inizioSettimana.format(fmtData) + " – " + fineSettimana.format(fmtData));
        lblIntervallo.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #0f172a;");

        Button btnSucc = new Button("Succ. →");
        btnSucc.setStyle("-fx-background-color: transparent; -fx-font-weight: bold; -fx-font-size: 11px;");

        btnPrec.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                LocalDate nuovaData = inizioSettimana.minusWeeks(1);
                finestra.close();
                schermataPrenotazioni.cambiaSettimana(nuovaData);
            }
        });

        btnSucc.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                LocalDate nuovaData = inizioSettimana.plusWeeks(1);
                finestra.close();
                schermataPrenotazioni.cambiaSettimana(nuovaData);
            }
        });

        HBox barraSettimana = new HBox(12, btnPrec, lblIntervallo, btnSucc);
        barraSettimana.setAlignment(Pos.CENTER);
        barraSettimana.setPadding(new Insets(4, 12, 4, 12));
        barraSettimana.setStyle("-fx-background-color: white; -fx-border-color: #cbd5e1; " +
                "-fx-border-radius: 16; -fx-background-radius: 16;");

        VBox bloccoDestra = new VBox(8, legenda, barraSettimana);
        bloccoDestra.setAlignment(Pos.TOP_RIGHT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(16, rigaTitoloAula, spacer, bloccoDestra);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(14, 20, 14, 20));
        header.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0; -fx-border-width: 0 0 1 0;");

        // Griglia settimanale
        GridPane griglia = new GridPane();
        griglia.setStyle("-fx-background-color: white;");

        ColumnConstraints colFascia = new ColumnConstraints();
        colFascia.setMinWidth(85);
        colFascia.setPrefWidth(95);
        griglia.getColumnConstraints().add(colFascia);

        for (int g = 0; g < 7; g++) {
            ColumnConstraints colGiorno = new ColumnConstraints();
            colGiorno.setMinWidth(120);
            colGiorno.setPrefWidth(145);
            colGiorno.setHgrow(Priority.ALWAYS);
            griglia.getColumnConstraints().add(colGiorno);
        }

        // Riga intestazione colonne
        Label lblFasciaHeader = new Label("Fascia");
        lblFasciaHeader.setMaxWidth(Double.MAX_VALUE);
        lblFasciaHeader.setMaxHeight(Double.MAX_VALUE);
        lblFasciaHeader.setAlignment(Pos.CENTER);
        lblFasciaHeader.setPadding(new Insets(12, 8, 12, 8));
        lblFasciaHeader.setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #334155; " +
                "-fx-font-weight: bold; -fx-font-size: 12px; -fx-border-color: #e2e8f0; -fx-border-width: 0.5;");
        griglia.add(lblFasciaHeader, 0, 0);

        boolean[] giorniFestivi = new boolean[7];
        for (int g = 0; g < 7; g++) {
            LocalDate giorno = inizioSettimana.plusDays(g);
            boolean tuttiNonPrenotabili = true;
            for (LocalTime ora = FasciaOraria.ORA_APERTURA; ora.isBefore(FasciaOraria.ORA_CHIUSURA); ora = ora.plusHours(1)) {
                if (diario.getStato(giorno, ora) != StatoSlot.NON_PRENOTABILE) {
                    tuttiNonPrenotabili = false;
                    break;
                }
            }
            giorniFestivi[g] = tuttiNonPrenotabili && giorno.isAfter(LocalDate.now());

            Label lblNomeGiorno = new Label(nomiGiorni[g]);
            lblNomeGiorno.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: "
                    + (giorniFestivi[g] ? "#64748b;" : "#0f172a;"));

            String testoData = giorno.format(fmtGiornoMese) + (giorniFestivi[g] ? " (Festivo)" : "");
            Label lblDataGiorno = new Label(testoData);
            lblDataGiorno.setStyle("-fx-font-size: 11px; -fx-text-fill: "
                    + (giorniFestivi[g] ? "#dc2626;" : "#64748b;"));

            VBox cellaGiorno = new VBox(2, lblNomeGiorno, lblDataGiorno);
            cellaGiorno.setAlignment(Pos.CENTER);
            cellaGiorno.setPadding(new Insets(10, 6, 10, 6));
            cellaGiorno.setStyle("-fx-background-color: #f1f5f9; -fx-border-color: #e2e8f0; -fx-border-width: 0.5;");
            griglia.add(cellaGiorno, g + 1, 0);
        }

        // Righe fasce orarie 08:00 - 18:00
        int riga = 1;
        for (LocalTime ora = FasciaOraria.ORA_APERTURA; ora.isBefore(FasciaOraria.ORA_CHIUSURA); ora = ora.plusHours(1)) {
            final LocalTime oraSlot = ora;
            LocalTime oraFineSlot = ora.plusHours(1);

            Label lblOra = new Label(oraSlot.format(fmtOra) + "–\n" + oraFineSlot.format(fmtOra));
            lblOra.setMaxWidth(Double.MAX_VALUE);
            lblOra.setMaxHeight(Double.MAX_VALUE);
            lblOra.setAlignment(Pos.CENTER);
            lblOra.setPadding(new Insets(10, 6, 10, 6));
            lblOra.setStyle("-fx-background-color: #f8fafc; -fx-text-fill: #334155; " +
                    "-fx-font-weight: bold; -fx-font-size: 11px; -fx-border-color: #e2e8f0; -fx-border-width: 0.5;");
            griglia.add(lblOra, 0, riga);

            for (int g = 0; g < 7; g++) {
                final LocalDate dataSlot = inizioSettimana.plusDays(g);
                StatoSlot stato = diario.getStato(dataSlot, oraSlot);

                if (stato == StatoSlot.LIBERO) {
                    final Button btnSlot = new Button("+ Libero");
                    btnSlot.setMaxWidth(Double.MAX_VALUE);
                    btnSlot.setMaxHeight(Double.MAX_VALUE);
                    btnSlot.setPadding(new Insets(12, 6, 12, 6));
                    btnSlot.setStyle(STILE_SLOT_LIBERO);
                    btnSlot.setOnAction(new EventHandler<ActionEvent>() {
                        @Override
                        public void handle(ActionEvent e) {
                            if (pulsanteSlotSelezionato != null) {
                                pulsanteSlotSelezionato.setStyle(STILE_SLOT_LIBERO);
                            }
                            pulsanteSlotSelezionato = btnSlot;
                            btnSlot.setStyle(STILE_SLOT_SELEZIONATO);
                            selezionaSlot(dataSlot, oraSlot);
                        }
                    });
                    griglia.add(btnSlot, g + 1, riga);
                } else {
                    Label cella = new Label();
                    cella.setMaxWidth(Double.MAX_VALUE);
                    cella.setMaxHeight(Double.MAX_VALUE);
                    cella.setAlignment(Pos.CENTER);
                    cella.setPadding(new Insets(10, 6, 10, 6));
                    cella.setWrapText(true);

                    Optional<Prenotazione> optPrenotazione = diario.getPrenotazione(dataSlot, oraSlot);

                    if (stato == StatoSlot.AULA_OCCUPATA) {
                        String testo = "Occupata";
                        if (optPrenotazione.isPresent()) {
                            Prenotazione p = optPrenotazione.get();
                            String cognome = (p.getDocente() != null) ? p.getDocente().getCognome() : "Docente rimosso";
                            testo = p.getDenominazione() + "\n(" + cognome + ")";
                            cella.setTooltip(new Tooltip(p.getTipo() + ": " + p.getDenominazione() + " - " + cognome));
                        }
                        cella.setText(testo);
                        cella.setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #991b1b; " +
                                "-fx-font-size: 10px; -fx-border-color: #fca5a5; -fx-border-width: 0.5;");
                    } else if (stato == StatoSlot.DOCENTE_IMPEGNATO) {
                        String testo = "✕ Docente impegnato";
                        if (optPrenotazione.isPresent()) {
                            Prenotazione p = optPrenotazione.get();
                            String codAula = (p.getAula() != null) ? p.getAula().getCodice() : "altra aula";
                            testo = "✕ Impegnato (" + codAula + ")";
                            cella.setTooltip(new Tooltip("Docente impegnato in aula " + codAula + " (" + p.getDenominazione() + ")"));
                        }
                        cella.setText(testo);
                        cella.setStyle("-fx-background-color: #fef3c7; -fx-text-fill: #92400e; " +
                                "-fx-font-size: 10px; -fx-border-color: #fcd34d; -fx-border-width: 0.5;");
                    } else {
                        cella.setText(giorniFestivi[g] ? "Festivo" : "Passato");
                        cella.setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #94a3b8; " +
                                "-fx-font-size: 11px; -fx-border-color: #e2e8f0; -fx-border-width: 0.5;");
                    }

                    griglia.add(cella, g + 1, riga);
                }
            }
            riga++;
        }

        ScrollPane scrollGriglia = new ScrollPane(griglia);
        scrollGriglia.setFitToWidth(true);
        scrollGriglia.setFitToHeight(true);
        scrollGriglia.setStyle("-fx-background-color: white; -fx-border-color: transparent;");

        // Barra inferiore per conferma ora fine
        lblSlotScelto = new Label("Clicca su uno slot '+ Libero' per selezionare data e ora di inizio.");
        lblSlotScelto.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155; -fx-font-weight: bold;");
        HBox.setHgrow(lblSlotScelto, Priority.ALWAYS);

        Label lblOraFine = new Label("Ora fine:");
        lblOraFine.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");

        cmbOraFine = new ComboBox<>();
        cmbOraFine.setPromptText("--:--");
        cmbOraFine.setPrefWidth(95);
        cmbOraFine.setDisable(true);

        btnConfermaSlot = new Button("Conferma fascia");
        btnConfermaSlot.setStyle("-fx-background-color: #1d63dc; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-padding: 7 16 7 16;");
        btnConfermaSlot.setDisable(true);

        Button btnChiudi = new Button("Chiudi");
        btnChiudi.setStyle("-fx-padding: 7 14 7 14;");

        btnConfermaSlot.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                LocalTime oraFine = cmbOraFine.getValue();
                if (oraFine != null) {
                    selezionaOraFine(oraFine);
                }
            }
        });

        btnChiudi.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                finestra.close();
            }
        });

        HBox footer = new HBox(12, lblSlotScelto, lblOraFine, cmbOraFine, btnConfermaSlot, btnChiudi);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.setPadding(new Insets(12, 20, 12, 20));
        footer.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-width: 1 0 0 0;");

        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setCenter(scrollGriglia);
        root.setBottom(footer);

        Scene scena = new Scene(root, 1140, 670);
        finestra.setScene(scena);
        finestra.showAndWait();
    }

    /**
     * @brief Seleziona la data e l'ora di inizio della prenotazione (IU2.2a).
     *
     * Registra lo slot iniziale scelto dall'utente nella griglia settimanale,
     * abilitando la successiva selezione delle ore di fine disponibili.
     *
     * @param[in] data Giorno dello slot selezionato.
     * @param[in] oraInizio Ora di inizio dello slot selezionato.
     * @pre `data != null && oraInizio != null` e lo slot corrispondente è
     *      LIBERO (vedi DiarioSettimanale#getStato).
     * @post Lo slot iniziale (`data`, `oraInizio`) risulta selezionato e sono
     *       determinabili le ore di fine compatibili.
     */
    public void selezionaSlot(LocalDate data, LocalTime oraInizio) {
        this.dataSelezionata = data;
        this.oraInizioSelezionata = oraInizio;

        List<LocalTime> oreFineCompatibili = diario.getOreFineSelezionabili(data, oraInizio);
        if (cmbOraFine != null) {
            cmbOraFine.setItems(FXCollections.observableArrayList(oreFineCompatibili));
            cmbOraFine.setDisable(oreFineCompatibili.isEmpty());
            if (!oreFineCompatibili.isEmpty()) {
                cmbOraFine.setValue(oreFineCompatibili.get(0));
            }
        }

        if (lblSlotScelto != null) {
            DateTimeFormatter fmtData = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_DATA);
            DateTimeFormatter fmtOra = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_ORA);
            lblSlotScelto.setText("Slot selezionato: " + data.format(fmtData)
                    + " dalle " + oraInizio.format(fmtOra));
        }

        if (btnConfermaSlot != null) {
            btnConfermaSlot.setDisable(oreFineCompatibili.isEmpty());
        }
    }

    /**
     * @brief Seleziona l'ora di fine della prenotazione e comunica lo slot (IU2.2b).
     *
     * Completa la scelta dell'intervallo orario e trasmette data, ora di inizio
     * e ora di fine a SchermataPrenotazioni tramite SchermataPrenotazioni#impostaSlot.
     *
     * @param[in] oraFine Ora di fine della prenotazione.
     * @pre `oraFine != null` ed è compresa tra le ore selezionabili per lo slot
     *      iniziale scelto (vedi DiarioSettimanale#getOreFineSelezionabili).
     * @post L'intervallo selezionato viene comunicato a `schermataPrenotazioni`.
     */
    public void selezionaOraFine(LocalTime oraFine) {
        if (dataSelezionata == null || oraInizioSelezionata == null || oraFine == null) {
            return;
        }
        LocalDate dataScelta = dataSelezionata;
        LocalTime inizioScelto = oraInizioSelezionata;

        if (finestra != null) {
            finestra.close();
        }
        schermataPrenotazioni.impostaSlot(dataScelta, inizioScelto, oraFine);
    }
}