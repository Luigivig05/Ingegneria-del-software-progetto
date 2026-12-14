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
 * @version 2.0
 */
package prenotazioneaule.interfaccia;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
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
import javafx.scene.text.TextAlignment;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import prenotazioneaule.logica.DatiPrenotazione;
import prenotazioneaule.logica.EsitoOperazione;
import prenotazioneaule.modello.Aula;
import prenotazioneaule.modello.DiarioSettimanale;
import prenotazioneaule.modello.Docente;
import prenotazioneaule.modello.FasciaOraria;
import prenotazioneaule.modello.FormatiDataOra;
import prenotazioneaule.modello.Prenotazione;
import prenotazioneaule.modello.StatoSlot;
import prenotazioneaule.modello.TipoAttivita;

/**
 * @brief Visualizzazione tabellare della settimana di un'aula, con selezione degli slot liberi (IU1.5, IU2.2a, IU2.2b).
 *
 * Mostra lo stato degli slot orari dell'aula nei diversi giorni della settimana e
 * guida l'utente nella scelta dell'orario di inizio e di fine, comunicando poi
 * l'intervallo selezionato a SchermataPrenotazioni.
 *
 * @see SchermataPrenotazioni
 * @see DiarioSettimanale
 * @see Aula
 */
public class SchermataDiarioSettimanale extends VBox {

    // Un testo valido contiene almeno una lettera o una cifra (non solo simboli o punteggiatura)
    private static final String TESTO_VALIDO = ".*[\\p{L}\\p{N}].*";

    // Slot libero: pulsante "+ Libero" senza bordo (stato normale)
    private static final String STILE_SLOT_LIBERO =
            "-fx-background-color: transparent; -fx-text-fill: #94a3b8; -fx-font-size: 11px; "
            + "-fx-font-weight: 500; -fx-border-color: transparent; -fx-border-radius: 8; "
            + "-fx-background-radius: 8; -fx-padding: 7 4 7 4; -fx-cursor: hand;";
    // Slot libero al passaggio del mouse (bordo blu) e slot selezionato in modifica
    private static final String STILE_SLOT_SELEZIONATO =
            "-fx-background-color: #eff6ff; -fx-text-fill: #1d4ed8; -fx-font-size: 11px; "
            + "-fx-font-weight: 500; -fx-border-color: #3b82f6; -fx-border-radius: 8; "
            + "-fx-background-radius: 8; -fx-padding: 7 4 7 4; -fx-cursor: hand;";
    // Bordo destro e inferiore di ogni cella della griglia (table border-collapse dell'HTML)
    private static final String BORDO_CELLA =
            "-fx-border-color: transparent #e2e8f0 #e2e8f0 transparent; -fx-border-width: 0 1 1 0;";

    private SchermataPrenotazioni schermataPrenotazioni;
    private DiarioSettimanale diario;
    private Aula aula;
    private Docente docenteResponsabile;
    private LocalDate inizioSettimana;
    private LocalDate dataSelezionata;
    private LocalTime oraInizioSelezionata;

    /**
     * @brief Costruttore della schermata del diario settimanale.
     *
     * Associa alla schermata il riferimento a SchermataPrenotazioni per la
     * trasmissione dello slot scelto, l'aula di riferimento e il relativo diario
     * settimanale da visualizzare.
     *
     * @param[in] schermataPrenotazioni Schermata a cui comunicare lo slot selezionato (vedi SchermataPrenotazioni#impostaSlot).
     * @param[in] aula Aula di cui visualizzare la settimana.
     * @param[in] diario Diario settimanale contenente lo stato degli slot dell'aula.
     * @pre `schermataPrenotazioni != null && aula != null && diario != null`.
     * @post La schermata è inizializzata con la schermata delle prenotazioni, l'aula
     *       e il diario settimanale associati.
     */
    public SchermataDiarioSettimanale(SchermataPrenotazioni schermataPrenotazioni,
                                      Aula aula, DiarioSettimanale diario) {
        this.schermataPrenotazioni = schermataPrenotazioni;
        this.aula = aula;
        this.diario = diario;
        this.docenteResponsabile = schermataPrenotazioni.docenteCorrenteDiario;
        // La settimana mostrata è quella che contiene la data di riferimento del diario
        LocalDate riferimento = schermataPrenotazioni.dataRiferimentoDiario != null
                ? schermataPrenotazioni.dataRiferimentoDiario
                : LocalDate.now();
        this.inizioSettimana = riferimento.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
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
        LocalDateTime adesso = LocalDateTime.now();

        getChildren().clear();
        setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0; -fx-border-radius: 16; "
                + "-fx-background-radius: 16;");

        // ---------- INTESTAZIONE: titolo, aula, docente ----------
        Label lblTitolo = new Label("Diario Settimanale (Lun-Dom, 08:00-18:00)");
        lblTitolo.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label badgeAula = new Label(aula.getCodice() + " - " + aula.getNome()
                + " (" + aula.getCapienza() + " posti)");
        badgeAula.setStyle("-fx-background-color: #dbeafe; -fx-text-fill: #1e40af; -fx-font-size: 11px; "
                + "-fx-font-weight: bold; -fx-padding: 2 10 2 10; -fx-background-radius: 999;");
        lblTitolo.setMinWidth(Region.USE_PREF_SIZE);
        badgeAula.setMinWidth(Region.USE_PREF_SIZE);
        HBox rigaTitolo = new HBox(8, lblTitolo, badgeAula);
        rigaTitolo.setAlignment(Pos.CENTER_LEFT);

        String infoDocente = "";
        if (docenteResponsabile != null) {
            infoDocente = "Docente responsabile: " + docenteResponsabile.getCognome() + " "
                    + docenteResponsabile.getNome() + " (" + docenteResponsabile.getEmail() + ")";
        }
        Label lblDocente = new Label(infoDocente);
        lblDocente.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");
        VBox bloccoSinistra = new VBox(2, rigaTitolo, lblDocente);

        // ---------- LEGENDA STATI ----------
        Label legLibero = new Label("Libero");
        legLibero.setStyle("-fx-background-color: white; -fx-border-color: #cbd5e1; -fx-text-fill: #334155; "
                + "-fx-font-size: 11px; -fx-padding: 1 8 1 8; -fx-border-radius: 4; -fx-background-radius: 4;");
        Label legOccupata = new Label("Aula occupata");
        legOccupata.setStyle("-fx-background-color: #ffe4e6; -fx-border-color: #fda4af; -fx-text-fill: #9f1239; "
                + "-fx-font-size: 11px; -fx-padding: 1 8 1 8; -fx-border-radius: 4; -fx-background-radius: 4;");
        Label legDocente = new Label("X Docente impegnato");
        legDocente.setStyle("-fx-background-color: #fef3c7; -fx-border-color: #fcd34d; -fx-text-fill: #78350f; "
                + "-fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 1 8 1 8; -fx-border-radius: 4; "
                + "-fx-background-radius: 4;");
        Label legFestivo = new Label("Passato / Festivo");
        legFestivo.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #64748b; -fx-font-size: 11px; "
                + "-fx-padding: 1 8 1 8; -fx-background-radius: 4;");
        for (Label l : new Label[]{legLibero, legOccupata, legDocente, legFestivo}) {
            l.setMinWidth(Region.USE_PREF_SIZE);
        }
        HBox legenda = new HBox(6, legLibero, legOccupata, legDocente, legFestivo);
        legenda.setAlignment(Pos.CENTER_RIGHT);

        // ---------- NAVIGAZIONE SETTIMANE ----------
        String stileNav = "-fx-background-color: transparent; -fx-text-fill: #334155; -fx-font-size: 11px; "
                + "-fx-font-weight: bold; -fx-padding: 4 10 4 10; -fx-background-radius: 8; -fx-cursor: hand;";
        Button btnPrec = new Button("< Prec.");
        btnPrec.setStyle(stileNav);
        Button btnSucc = new Button("Succ. >");
        btnSucc.setStyle(stileNav);
        Label lblSettimana = new Label(inizioSettimana.format(fmtData) + " - "
                + inizioSettimana.plusDays(6).format(fmtData));
        lblSettimana.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #1e293b; -fx-padding: 0 8 0 8;");
        btnPrec.setOnAction(e -> schermataPrenotazioni.cambiaSettimana(inizioSettimana.minusDays(7)));
        btnSucc.setOnAction(e -> schermataPrenotazioni.cambiaSettimana(inizioSettimana.plusDays(7)));
        for (javafx.scene.control.Labeled l : new javafx.scene.control.Labeled[]{btnPrec, lblSettimana, btnSucc}) {
            l.setMinWidth(Region.USE_PREF_SIZE);
        }
        HBox navigazione = new HBox(4, btnPrec, lblSettimana, btnSucc);
        navigazione.setAlignment(Pos.CENTER);
        navigazione.setPadding(new Insets(3));
        navigazione.setStyle("-fx-background-color: white; -fx-border-color: #cbd5e1; -fx-border-radius: 12; "
                + "-fx-background-radius: 12;");

        HBox bloccoDestra = new HBox(12, legenda, navigazione);
        bloccoDestra.setAlignment(Pos.CENTER_LEFT);

        FlowPane intestazione = new FlowPane(24, 10, bloccoSinistra, bloccoDestra);
        intestazione.setAlignment(Pos.CENTER_LEFT);
        intestazione.setPadding(new Insets(14, 20, 14, 20));
        intestazione.setStyle("-fx-background-color: #f8fafc; -fx-background-radius: 16 16 0 0; "
                + "-fx-border-color: transparent transparent #e2e8f0 transparent; -fx-border-width: 0 0 1 0;");

        // ---------- GRIGLIA SETTIMANALE (Lunedì - Domenica, 08:00 - 18:00) ----------
        GridPane griglia = new GridPane();
        griglia.setMinWidth(820);
        ColumnConstraints colonnaFascia = new ColumnConstraints();
        colonnaFascia.setMinWidth(85);
        colonnaFascia.setPrefWidth(85);
        griglia.getColumnConstraints().add(colonnaFascia);
        for (int g = 0; g < 7; g++) {
            ColumnConstraints colonnaGiorno = new ColumnConstraints();
            colonnaGiorno.setMinWidth(100);
            colonnaGiorno.setPrefWidth(120);
            colonnaGiorno.setHgrow(Priority.ALWAYS);
            colonnaGiorno.setFillWidth(true);
            griglia.getColumnConstraints().add(colonnaGiorno);
        }

        Label lblFascia = new Label("Fascia");
        lblFascia.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #334155;");
        StackPane cellaFascia = new StackPane(lblFascia);
        cellaFascia.setPadding(new Insets(10, 6, 10, 6));
        cellaFascia.setStyle("-fx-background-color: #f1f5f9; " + BORDO_CELLA);
        griglia.add(cellaFascia, 0, 0);

        // Un giorno è festivo (o di sospensione) se tutte le sue fasce sono non prenotabili
        // pur non essendo ancora trascorse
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
            giorniFestivi[g] = tuttiNonPrenotabili
                    && LocalDateTime.of(giorno, FasciaOraria.ORA_CHIUSURA.minusHours(1)).isAfter(adesso);

            Label lblNomeGiorno = new Label(nomiGiorni[g]);
            lblNomeGiorno.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: "
                    + (giorniFestivi[g] ? "#64748b;" : "#334155;"));
            Label lblDataGiorno = new Label(giorno.format(fmtGiornoMese) + (giorniFestivi[g] ? " (Festivo)" : ""));
            lblDataGiorno.setWrapText(true);
            lblDataGiorno.setTextAlignment(TextAlignment.CENTER);
            lblDataGiorno.setStyle("-fx-font-family: 'monospace'; -fx-font-size: 11px; -fx-text-fill: "
                    + (giorniFestivi[g] ? "#e11d48;" : "#64748b;"));
            VBox cellaGiorno = new VBox(1, lblNomeGiorno, lblDataGiorno);
            cellaGiorno.setAlignment(Pos.CENTER);
            cellaGiorno.setPadding(new Insets(10, 6, 10, 6));
            cellaGiorno.setStyle("-fx-background-color: " + (giorniFestivi[g] ? "#e2e8f0; " : "#f1f5f9; ") + BORDO_CELLA);
            griglia.add(cellaGiorno, g + 1, 0);
        }

        // Slot già scelto nella barra di modifica (evidenziato come "Selezionato")
        boolean modalitaModifica = schermataPrenotazioni.modalitaModificaDiario;
        LocalDate dataScelta = schermataPrenotazioni.dataSlotSelezionata;
        LocalTime inizioScelto = schermataPrenotazioni.oraInizioSlotSelezionata;
        LocalTime fineScelta = schermataPrenotazioni.oraFineSlotSelezionata;

        int riga = 1;
        for (LocalTime ora = FasciaOraria.ORA_APERTURA; ora.isBefore(FasciaOraria.ORA_CHIUSURA); ora = ora.plusHours(1)) {
            final LocalTime oraSlot = ora;
            Label lblOra = new Label(oraSlot.format(fmtOra) + "-" + oraSlot.plusHours(1).format(fmtOra));
            lblOra.setTextAlignment(TextAlignment.CENTER);
            lblOra.setStyle("-fx-font-family: 'monospace'; -fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #475569;");
            StackPane cellaOra = new StackPane(lblOra);
            cellaOra.setPadding(new Insets(8, 4, 8, 4));
            cellaOra.setStyle("-fx-background-color: #f8fafc; " + BORDO_CELLA);
            griglia.add(cellaOra, 0, riga);

            for (int g = 0; g < 7; g++) {
                final LocalDate dataSlot = inizioSettimana.plusDays(g);
                StatoSlot stato = diario.getStato(dataSlot, oraSlot);
                Optional<Prenotazione> optPrenotazione = diario.getPrenotazione(dataSlot, oraSlot);
                StackPane cella = new StackPane();
                cella.setPadding(new Insets(4));
                cella.setMinHeight(44);

                if (stato == StatoSlot.AULA_OCCUPATA) {
                    // Aula già occupata: attività e docente in rosso
                    VBox contenuto = new VBox(1);
                    contenuto.setAlignment(Pos.CENTER_LEFT);
                    if (optPrenotazione.isPresent()) {
                        Prenotazione p = optPrenotazione.get();
                        Label lblAttivita = new Label(p.getTipo().getEtichetta() + ": " + p.getDenominazione());
                        lblAttivita.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #9f1239;");
                        Label lblDoc = new Label(p.getDocente().getCognome() + " " + p.getDocente().getNome());
                        lblDoc.setStyle("-fx-font-size: 10px; -fx-text-fill: #e11d48;");
                        contenuto.getChildren().addAll(lblAttivita, lblDoc);
                        Tooltip.install(cella, new Tooltip(p.getDenominazione()));
                    }
                    cella.getChildren().add(contenuto);
                    cella.setStyle("-fx-background-color: #fff1f2; " + BORDO_CELLA);

                } else if (stato == StatoSlot.DOCENTE_IMPEGNATO) {
                    // Croce rossa cliccabile con il dettaglio del conflitto docente
                    Label lblCroce = new Label("X");
                    lblCroce.setStyle("-fx-text-fill: #e11d48; -fx-font-size: 13px; -fx-font-weight: bold;");
                    Label lblImpegnato = new Label("Docente imp.");
                    lblImpegnato.setStyle("-fx-text-fill: #78350f; -fx-font-size: 10px; -fx-font-weight: bold;");
                    VBox contenutoBottone = new VBox(0, lblCroce, lblImpegnato);
                    contenutoBottone.setAlignment(Pos.CENTER);
                    Button btnConflitto = new Button();
                    btnConflitto.setGraphic(contenutoBottone);
                    btnConflitto.setMaxWidth(Double.MAX_VALUE);
                    btnConflitto.setMaxHeight(Double.MAX_VALUE);
                    btnConflitto.setTooltip(new Tooltip("Clicca per dettagli conflitto docente"));
                    btnConflitto.setStyle("-fx-background-color: #fef3c7; -fx-border-color: #fcd34d; "
                            + "-fx-border-radius: 4; -fx-background-radius: 4; -fx-padding: 3; -fx-cursor: hand;");
                    final Prenotazione conflitto = optPrenotazione.orElse(null);
                    btnConflitto.setOnAction(e -> {
                        if (conflitto == null) {
                            return;
                        }
                        // Finestra modale "Dettaglio Conflitto Docente"
                        Stage modale = new Stage(StageStyle.TRANSPARENT);
                        modale.initModality(Modality.APPLICATION_MODAL);
                        Window proprietaria = getScene().getWindow();
                        modale.initOwner(proprietaria);

                        Label lblTitoloModale = new Label("Dettaglio Conflitto Docente");
                        lblTitoloModale.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
                        HBox headerModale = new HBox(lblTitoloModale);
                        headerModale.setPadding(new Insets(14, 20, 14, 20));
                        headerModale.setStyle("-fx-background-color: #f8fafc; -fx-background-radius: 16 16 0 0; "
                                + "-fx-border-color: transparent transparent #e2e8f0 transparent; -fx-border-width: 0 0 1 0;");

                        Label lblIntro = new Label("Il docente " + docenteResponsabile.getCognome() + " "
                                + docenteResponsabile.getNome()
                                + " è già impegnato in un'altra aula in questa fascia oraria:");
                        lblIntro.setWrapText(true);
                        lblIntro.setStyle("-fx-font-size: 13px; -fx-text-fill: #334155;");
                        Label riga1 = new Label("- Attività: " + conflitto.getTipo().getEtichetta() + " - "
                                + conflitto.getDenominazione() + " (" + conflitto.getCodice() + ")");
                        Label riga2 = new Label("- Aula occupata: " + conflitto.getAula().getCodice()
                                + " (" + conflitto.getAula().getNome() + ")");
                        Label riga3 = new Label("- Data e Fascia Oraria: "
                                + conflitto.getFascia().getData().format(fmtData) + " ("
                                + conflitto.getFascia().getOraInizio().format(fmtOra) + "-"
                                + conflitto.getFascia().getOraFine().format(fmtOra) + ")");
                        for (Label l : new Label[]{riga1, riga2, riga3}) {
                            l.setWrapText(true);
                            l.setStyle("-fx-font-size: 12px; -fx-text-fill: #451a03;");
                        }
                        VBox boxDettaglio = new VBox(4, riga1, riga2, riga3);
                        boxDettaglio.setPadding(new Insets(12));
                        boxDettaglio.setStyle("-fx-background-color: #fffbeb; -fx-border-color: #fde68a; "
                                + "-fx-border-radius: 12; -fx-background-radius: 12;");
                        VBox corpoModale = new VBox(12, lblIntro, boxDettaglio);
                        corpoModale.setPadding(new Insets(20));

                        Button btnOk = new Button("OK");
                        btnOk.setStyle("-fx-background-color: #1e293b; -fx-text-fill: white; -fx-font-size: 12px; "
                                + "-fx-font-weight: bold; -fx-padding: 8 16 8 16; -fx-background-radius: 12; -fx-cursor: hand;");
                        btnOk.setOnAction(ev -> modale.close());
                        btnOk.setMinWidth(Region.USE_PREF_SIZE);
                        HBox footerModale = new HBox(8, btnOk);
                        footerModale.setAlignment(Pos.CENTER_RIGHT);
                        footerModale.setPadding(new Insets(12, 20, 12, 20));
                        footerModale.setStyle("-fx-background-color: #f8fafc; -fx-background-radius: 0 0 16 16; "
                                + "-fx-border-color: #e2e8f0 transparent transparent transparent; -fx-border-width: 1 0 0 0;");

                        VBox card = new VBox(headerModale, corpoModale, footerModale);
                        card.setMaxWidth(448);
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
                    });
                    cella.getChildren().add(btnConflitto);
                    cella.setStyle("-fx-background-color: #fffbeb; " + BORDO_CELLA);

                } else if (stato == StatoSlot.NON_PRENOTABILE) {
                    Label lblNonDisponibile = new Label(giorniFestivi[g] ? "Festivo" : "Non disp.");
                    lblNonDisponibile.setStyle("-fx-font-size: 10px; -fx-text-fill: #94a3b8;");
                    cella.getChildren().add(lblNonDisponibile);
                    cella.setStyle("-fx-background-color: #f1f5f9; -fx-cursor: default; " + BORDO_CELLA);

                } else {
                    // Slot libero selezionabile (nuova prenotazione o nuovo orario in modifica)
                    boolean selezionato = modalitaModifica && dataScelta != null && inizioScelto != null
                            && fineScelta != null && dataScelta.equals(dataSlot)
                            && !oraSlot.isBefore(inizioScelto) && oraSlot.isBefore(fineScelta);
                    Button btnSlot = new Button(selezionato ? "Selezionato" : "+ Libero");
                    btnSlot.setMaxWidth(Double.MAX_VALUE);
                    btnSlot.setStyle(STILE_SLOT_LIBERO);
                    btnSlot.setOnMouseEntered(e -> btnSlot.setStyle(STILE_SLOT_SELEZIONATO));
                    btnSlot.setOnMouseExited(e -> btnSlot.setStyle(STILE_SLOT_LIBERO));
                    btnSlot.setOnAction(e -> {
                        selezionaSlot(dataSlot, oraSlot);
                        if (schermataPrenotazioni.modalitaModificaDiario) {
                            // Modifica: il nuovo giorno/orario passa nella barra di modifica
                            List<LocalTime> oreFine = diario.getOreFineSelezionabili(dataSlot, oraSlot);
                            if (!oreFine.isEmpty()) {
                                selezionaOraFine(oreFine.get(0));
                            }
                        } else {
                            // Nuova prenotazione: finestra "Dettagli Nuova Prenotazione" (IU2.2b, IU2.3-IU2.5)
                            LocalDate data = dataSlot;
                            LocalTime oraInizio = oraSlot;
                    String stileInput = "-fx-background-color: white; -fx-border-color: #cbd5e1; -fx-border-radius: 12; "
                            + "-fx-background-radius: 12; -fx-font-size: 13px; -fx-padding: 4 8 4 8;";
                    String stileErrore = "-fx-text-fill: #e11d48; -fx-font-size: 11px;";

                    Stage modale = new Stage(StageStyle.TRANSPARENT);
                    modale.initModality(Modality.APPLICATION_MODAL);
                    Window proprietaria = getScene().getWindow();
                    modale.initOwner(proprietaria);

                    // --- 1. INTESTAZIONE ---
                    Label lblTitoloModale = new Label("Dettagli Nuova Prenotazione");
                    lblTitoloModale.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
                    Label lblSottotitolo = new Label("Campi precompilati e bloccati dal Diario Settimanale");
                    lblSottotitolo.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");
                    VBox boxTitolo = new VBox(2, lblTitoloModale, lblSottotitolo);
                    HBox.setHgrow(boxTitolo, Priority.ALWAYS);
                    Label astHeader = new Label("*");
                    astHeader.setStyle("-fx-text-fill: #e11d48; -fx-font-weight: bold; -fx-font-size: 11px;");
                    Label lblObbligatorio = new Label(" Obbligatorio");
                    lblObbligatorio.setStyle("-fx-text-fill: #64748b; -fx-font-size: 11px;");
                    HBox boxObbligatorio = new HBox(astHeader, lblObbligatorio);
                    HBox headerModale = new HBox(12, boxTitolo, boxObbligatorio);
                    headerModale.setAlignment(Pos.CENTER_LEFT);
                    headerModale.setPadding(new Insets(14, 20, 14, 20));
                    headerModale.setStyle("-fx-background-color: #f8fafc; -fx-background-radius: 16 16 0 0; "
                            + "-fx-border-color: transparent transparent #e2e8f0 transparent; -fx-border-width: 0 0 1 0;");

                    // --- 2. CAMPI PRECOMPILATI E BLOCCATI ---
                    GridPane boxBloccati = new GridPane();
                    boxBloccati.setHgap(10);
                    boxBloccati.setPadding(new Insets(12));
                    boxBloccati.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; "
                            + "-fx-border-radius: 12; -fx-background-radius: 12;");
                    for (int i = 0; i < 4; i++) {
                        ColumnConstraints cc = new ColumnConstraints();
                        cc.setPercentWidth(25);
                        boxBloccati.getColumnConstraints().add(cc);
                    }
                    String nomeDocente = docenteResponsabile != null
                            ? docenteResponsabile.getCognome() + " " + docenteResponsabile.getNome() : "";
                    String[] titoliBloccati = {"AULA (BLOCCATA)", "DOCENTE (BLOCCATO)", "DATA (BLOCCATA)", "ORA INIZIO (BLOCC.)"};
                    String[] valoriBloccati = {aula.getCodice(), nomeDocente, data.format(fmtData), oraInizio.format(fmtOra)};
                    for (int i = 0; i < 4; i++) {
                        Label lblBloccato = new Label(titoliBloccati[i]);
                        lblBloccato.setWrapText(true);
                        lblBloccato.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #64748b;");
                        Label valoreBloccato = new Label(valoriBloccati[i]);
                        valoreBloccato.setMaxWidth(Double.MAX_VALUE);
                        valoreBloccato.setPadding(new Insets(5, 8, 5, 8));
                        valoreBloccato.setStyle("-fx-background-color: #f1f5f9; -fx-border-color: #e2e8f0; -fx-border-radius: 8; "
                                + "-fx-background-radius: 8; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #334155;");
                        VBox campoBloccato = new VBox(3, lblBloccato, valoreBloccato);
                        campoBloccato.setAlignment(Pos.BOTTOM_LEFT);
                        boxBloccati.add(campoBloccato, i, 0);
                    }

                    // Etichette dei campi obbligatori, con l'asterisco rosso
                    String[] titoliObbligatori = {"Tipo Attività", "Denominazione Attività", "Ora di Fine (slot liberi fino alle 18:00)"};
                    HBox[] etichetteObbligatorie = new HBox[3];
                    for (int i = 0; i < 3; i++) {
                        Label lblCampo = new Label(titoliObbligatori[i] + " ");
                        lblCampo.setWrapText(true);
                        lblCampo.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #334155;");
                        Label astCampo = new Label("*");
                        astCampo.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #e11d48;");
                        etichetteObbligatorie[i] = new HBox(lblCampo, astCampo);
                        etichetteObbligatorie[i].setAlignment(Pos.CENTER_LEFT);
                    }

                    // --- 3. TIPO ATTIVITÀ + DENOMINAZIONE ---
                    ComboBox<TipoAttivita> cmbTipo = new ComboBox<>(FXCollections.observableArrayList(TipoAttivita.values()));
                    cmbTipo.setPromptText("-- Seleziona --");
                    cmbTipo.setMaxWidth(Double.MAX_VALUE);
                    cmbTipo.setStyle(stileInput);
                    cmbTipo.setCellFactory(lv -> new ListCell<TipoAttivita>() {
                        @Override
                        protected void updateItem(TipoAttivita item, boolean empty) {
                            super.updateItem(item, empty);
                            setText(empty || item == null ? null : item.getEtichetta());
                        }
                    });
                    cmbTipo.setButtonCell(cmbTipo.getCellFactory().call(null));
                    VBox colTipo = new VBox(4, etichetteObbligatorie[0], cmbTipo);
                    colTipo.setPrefWidth(180);
                    colTipo.setMinWidth(180);

                    TextField txtDenominazione = new TextField();
                    txtDenominazione.setPromptText("Es. Ingegneria del Software");
                    txtDenominazione.setStyle(stileInput);
                    // Errore se la denominazione è scritta con soli simboli (nascosto finché serve)
                    Label errDenominazione = new Label("Inserire almeno una lettera o una cifra.");
                    errDenominazione.setStyle(stileErrore);
                    errDenominazione.setVisible(false);
                    errDenominazione.setManaged(false);
                    VBox colDenominazione = new VBox(4, etichetteObbligatorie[1], txtDenominazione, errDenominazione);
                    HBox.setHgrow(colDenominazione, Priority.ALWAYS);
                    HBox rigaAttivita = new HBox(12, colTipo, colDenominazione);

                    // --- 4. ORA DI FINE + RICORRENZA ---
                    List<LocalTime> oreFine = diario.getOreFineSelezionabili(data, oraInizio);
                    ComboBox<LocalTime> cmbOraFine = new ComboBox<>(FXCollections.observableArrayList(oreFine));
                    cmbOraFine.setMaxWidth(Double.MAX_VALUE);
                    cmbOraFine.setStyle(stileInput + " -fx-font-family: 'monospace';");
                    cmbOraFine.setCellFactory(lv -> new ListCell<LocalTime>() {
                        @Override
                        protected void updateItem(LocalTime item, boolean empty) {
                            super.updateItem(item, empty);
                            setText(empty || item == null ? null : item.format(fmtOra));
                        }
                    });
                    cmbOraFine.setButtonCell(cmbOraFine.getCellFactory().call(null));
                    if (!oreFine.isEmpty()) {
                        cmbOraFine.setValue(oreFine.get(0));
                    }
                    VBox colOraFine = new VBox(4, etichetteObbligatorie[2],
                            cmbOraFine);
                    colOraFine.setPrefWidth(250);
                    colOraFine.setMinWidth(250);

                    Label lblRicorrente = new Label("Prenotazione Ricorrente (ogni 7 gg)");
                    lblRicorrente.setWrapText(true);
                    lblRicorrente.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
                    Region spazioRicorrenza = new Region();
                    HBox.setHgrow(spazioRicorrenza, Priority.ALWAYS);
                    CheckBox chkRicorrente = new CheckBox();
                    HBox rigaRicorrente = new HBox(8, lblRicorrente, spazioRicorrenza, chkRicorrente);
                    rigaRicorrente.setAlignment(Pos.CENTER_LEFT);
                    Label lblTermine = new Label("Data di termine ricorrenza");
                    lblTermine.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #475569;");
                    Label astTermine = new Label(" *");
                    astTermine.setStyle("-fx-font-size: 11px; -fx-text-fill: #e11d48;");
                    astTermine.setVisible(false);
                    HBox rigaLblTermine = new HBox(lblTermine, astTermine);
                    DatePicker dpTermine = new DatePicker();
                    dpTermine.setPromptText("gg/mm/aaaa");
                    dpTermine.setShowWeekNumbers(false);
                    dpTermine.setMaxWidth(Double.MAX_VALUE);
                    dpTermine.setDisable(true);   // IU2.4: disabilitata finché non si sceglie la ricorrenza
                    dpTermine.setDayCellFactory(picker -> new DateCell() {
                        @Override
                        public void updateItem(LocalDate item, boolean empty) {
                            super.updateItem(item, empty);
                            setDisable(empty || item.isBefore(data));
                        }
                    });
                    Label errTermine = new Label();
                    errTermine.setStyle(stileErrore);
                    VBox boxRicorrenza = new VBox(6, rigaRicorrente, rigaLblTermine, dpTermine, errTermine);
                    boxRicorrenza.setPadding(new Insets(10));
                    boxRicorrenza.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; "
                            + "-fx-border-radius: 12; -fx-background-radius: 12;");
                    HBox.setHgrow(boxRicorrenza, Priority.ALWAYS);
                    HBox rigaOraRicorrenza = new HBox(16, colOraFine, boxRicorrenza);
                    rigaOraRicorrenza.setAlignment(Pos.TOP_LEFT);

                    VBox corpoModale = new VBox(14, boxBloccati, rigaAttivita, rigaOraRicorrenza);
                    corpoModale.setPadding(new Insets(20));

                    // --- 5. PULSANTI ---
                    Button btnAnnulla = new Button("Annulla");
                    btnAnnulla.setStyle("-fx-background-color: white; -fx-border-color: #cbd5e1; -fx-text-fill: #334155; "
                            + "-fx-font-size: 13px; -fx-font-weight: 500; -fx-padding: 8 16 8 16; -fx-border-radius: 12; "
                            + "-fx-background-radius: 12; -fx-cursor: hand;");
                    Button btnConferma = new Button("Conferma");
                    btnConferma.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-size: 13px; "
                            + "-fx-font-weight: bold; -fx-padding: 8 20 8 20; -fx-background-radius: 12; -fx-cursor: hand;");
                    btnAnnulla.setMinWidth(Region.USE_PREF_SIZE);
                    btnConferma.setMinWidth(Region.USE_PREF_SIZE);
                    HBox footerModale = new HBox(8, btnAnnulla, btnConferma);
                    footerModale.setAlignment(Pos.CENTER_RIGHT);
                    footerModale.setPadding(new Insets(12, 20, 12, 20));
                    footerModale.setStyle("-fx-background-color: #f8fafc; -fx-background-radius: 0 0 16 16; "
                            + "-fx-border-color: #e2e8f0 transparent transparent transparent; -fx-border-width: 1 0 0 0;");

                    // Validazione dinamica: "Conferma" resta disabilitato finché i campi obbligatori non sono validi
                    Runnable aggiornaValidazione = () -> {
                        // Per i campi vuoti basta l'asterisco: in rosso compare solo la data di termine errata
                        boolean termineErrato = chkRicorrente.isSelected() && dpTermine.getValue() != null
                                && dpTermine.getValue().isBefore(data);
                        errTermine.setText(termineErrato ? "La data di termine non può precedere la prima occorrenza." : "");
                        errTermine.setVisible(termineErrato);
                        errTermine.setManaged(termineErrato);
                        // La denominazione deve contenere almeno una lettera o una cifra
                        String denominazione = txtDenominazione.getText().trim();
                        boolean denominazioneOk = denominazione.matches(TESTO_VALIDO);
                        errDenominazione.setVisible(!denominazione.isEmpty() && !denominazioneOk);
                        errDenominazione.setManaged(!denominazione.isEmpty() && !denominazioneOk);
                        boolean valido = cmbTipo.getValue() != null && denominazioneOk
                                && cmbOraFine.getValue() != null
                                && (!chkRicorrente.isSelected() || (dpTermine.getValue() != null && !termineErrato));
                        btnConferma.setDisable(!valido);
                    };
                    cmbTipo.valueProperty().addListener((obs, o, n) -> aggiornaValidazione.run());
                    txtDenominazione.textProperty().addListener((obs, o, n) -> aggiornaValidazione.run());
                    cmbOraFine.valueProperty().addListener((obs, o, n) -> aggiornaValidazione.run());
                    dpTermine.valueProperty().addListener((obs, o, n) -> aggiornaValidazione.run());
                    chkRicorrente.selectedProperty().addListener((obs, o, selezionata) -> {
                        dpTermine.setDisable(!selezionata);
                        astTermine.setVisible(selezionata);
                        if (!selezionata) {
                            dpTermine.setValue(null);
                        }
                        aggiornaValidazione.run();
                    });
                    aggiornaValidazione.run();

                    btnAnnulla.setOnAction(ev -> modale.close());
                    btnConferma.setOnAction(ev -> {
                        boolean ricorrente = chkRicorrente.isSelected();
                        LocalDate dataTermine = ricorrente ? dpTermine.getValue() : null;
                        LocalTime oraFine = cmbOraFine.getValue();
                        // Ricorrenza e slot scelto vengono riportati nel modulo di SchermataPrenotazioni
                        schermataPrenotazioni.impostaRicorrenza(ricorrente);
                        if (dataTermine != null) {
                            schermataPrenotazioni.selezionaDataFineRicorrenza(dataTermine);
                        }
                        selezionaOraFine(oraFine);
                        DatiPrenotazione dati = new DatiPrenotazione(docenteResponsabile, aula,
                                txtDenominazione.getText().trim(), cmbTipo.getValue(),
                                new FasciaOraria(data, oraInizio, oraFine), ricorrente, dataTermine);
                        EsitoOperazione esito = schermataPrenotazioni.inserisciPrenotazione(dati);
                        // Come nel prototipo: la modale si chiude solo se il salvataggio è andato a buon fine
                        if (esito != null) {
                            modale.close();
                        }
                    });

                    VBox card = new VBox(headerModale, corpoModale, footerModale);
                    card.setMaxWidth(576);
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
                        }
                    });
                    cella.getChildren().add(btnSlot);
                    cella.setStyle("-fx-background-color: " + (selezionato ? "#dbeafe; " : "white; ") + BORDO_CELLA);
                }
                griglia.add(cella, g + 1, riga);
            }
            riga++;
        }

        VBox contenitoreGriglia = new VBox(griglia);
        contenitoreGriglia.setStyle("-fx-background-color: white; -fx-background-radius: 0 0 16 16;");
        getChildren().addAll(intestazione, contenitoreGriglia);
    }

    /**
     * @brief Seleziona la data e l'ora di inizio della prenotazione (IU2.2a).
     *
     * Registra lo slot iniziale scelto dall'utente nella griglia settimanale,
     * abilitando la successiva selezione delle ore di fine disponibili.
     *
     * @param[in] data Giorno dello slot selezionato.
     * @param[in] oraInizio Ora di inizio dello slot selezionato.
     * @pre `data != null && oraInizio != null` e lo slot corrispondente è LIBERO
     *      (vedi DiarioSettimanale#getStato).
     * @post Lo slot iniziale (`data`, `oraInizio`) risulta selezionato e sono
     *       determinabili le ore di fine compatibili.
     */
    public void selezionaSlot(LocalDate data, LocalTime oraInizio) {
        this.dataSelezionata = data;
        this.oraInizioSelezionata = oraInizio;
    }

    /**
     * @brief Seleziona l'ora di fine della prenotazione e comunica lo slot (IU2.2b).
     *
     * Completa la scelta dell'intervallo orario e trasmette data, ora di inizio e
     * ora di fine a SchermataPrenotazioni tramite SchermataPrenotazioni#impostaSlot.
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
        // Lo slot completo (giorno, inizio, fine) viene comunicato a SchermataPrenotazioni
        schermataPrenotazioni.impostaSlot(dataSelezionata, oraInizioSelezionata, oraFine);
    }
}
