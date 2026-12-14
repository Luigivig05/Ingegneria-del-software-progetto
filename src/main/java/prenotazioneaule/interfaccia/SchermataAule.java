/**
 * @file SchermataAule.java
 * @brief Definizione della classe SchermataAule.
 *
 * Modella la schermata dedicata alla consultazione, ricerca e gestione
 * delle aule, delegando le operazioni alla logica applicativa e aggiornando
 * la vista e la barra di stato.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.interfaccia;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Separator;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Callback;
import prenotazioneaule.logica.EsitoOperazione;
import prenotazioneaule.logica.OperazioneRifiutataException;
import prenotazioneaule.logica.ServizioAule;
import prenotazioneaule.logica.ValidazioneException;
import prenotazioneaule.modello.Aula;
import prenotazioneaule.modello.CriteriRicercaAula;
import prenotazioneaule.modello.ErroriValidazione;
import prenotazioneaule.persistenza.ErrorePersistenzaException;

/**
 * @brief Pannello di consultazione e gestione dell'anagrafica aule
 *        (IU1.2a-IU1.4d, IU2.1-IU2.6c).
 *
 * Non contiene regole applicative: delega ogni operazione a ServizioAule,
 * richiede conferma all'utente nei casi previsti tramite FinestraConferma,
 * mostra i messaggi di errore con GestoreMessaggi e aggiorna BarraStato.
 *
 * @see ServizioAule
 * @see BarraStato
 * @see FinestraConferma
 * @see GestoreMessaggi
 */
public class SchermataAule extends VBox {

    // Stili dei moduli di inserimento e modifica
    private static final String STILE_TITOLO_DIALOGO = "-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #0f172a;";
    private static final String STILE_ETICHETTA = "-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #1e293b;";
    private static final String STILE_ASTERISCO = "-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #e11d48;";
    private static final String STILE_INPUT = "-fx-background-color: white; -fx-border-color: #cbd5e1; "
            + "-fx-border-width: 1; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 9 12 9 12;";
    private static final String STILE_INPUT_DISABILITATO = "-fx-background-color: #f1f5f9; -fx-text-fill: #64748b; "
            + "-fx-border-color: #cbd5e1; -fx-border-width: 1; -fx-border-radius: 8; "
            + "-fx-background-radius: 8; -fx-padding: 9 12 9 12; -fx-opacity: 1.0;";
    private static final String STILE_ERRORE = "-fx-text-fill: #e11d48; -fx-font-size: 11px;";
    private static final String STILE_CONFERMA = "-fx-background-color: #1d63dc; -fx-text-fill: white; -fx-font-weight: bold; "
            + "-fx-padding: 9 22 9 22; -fx-background-radius: 8;";
    private static final String STILE_ANNULLA = "-fx-background-color: white; -fx-border-color: #cbd5e1; -fx-border-width: 1; "
            + "-fx-text-fill: #1e293b; -fx-font-weight: bold; -fx-padding: 9 20 9 20; "
            + "-fx-background-radius: 8; -fx-border-radius: 8;";

    // Un testo valido contiene almeno una lettera o una cifra (non solo simboli o punteggiatura)
    private static final String TESTO_VALIDO = ".*[\\p{L}\\p{N}].*";
    // Limiti di piano e capienza accettati dai moduli
    private static final int PIANO_MIN = -2;
    private static final int PIANO_MAX = 5;
    private static final int CAPIENZA_MAX = 400;
    // Messaggi di errore mostrati sotto i campi quando il valore scritto non e' valido
    // (per i campi vuoti basta l'asterisco rosso)
    private static final String ERR_TESTO = "Inserire almeno una\nlettera o una cifra.";
    private static final String ERR_PIANO = "Inserire un intero\ntra -2 e 5.";
    private static final String ERR_CAPIENZA = "Inserire un intero\ntra 1 e 400.";

    private ServizioAule servizioAule;
    private Aula aulaSelezionata;
    private BarraStato barraStato;

    private TableView<Aula> tabellaAule;
    private Label lblTabellaVuota;
    private TextField txtFiltroCodice;
    private TextField txtFiltroNome;
    private TextField txtFiltroCapienza;
    private Button btnModifica;
    private Button btnElimina;

    /**
     * @brief Costruttore della schermata aule con il servizio e la barra di stato.
     *
     * Associa alla schermata il servizio applicativo per la gestione delle aule
     * e la barra di stato su cui mostrare gli aggiornamenti delle operazioni.
     *
     * @param[in] servizioAule Servizio applicativo per le operazioni sulle aule.
     * @param[in] barraStato Barra di stato da aggiornare dopo le operazioni.
     * @pre `servizioAule != null && barraStato != null`.
     * @post La schermata è inizializzata con il servizio delle aule e la barra
     *       di stato associati.
     */
    public SchermataAule(ServizioAule servizioAule, BarraStato barraStato) {
        this.servizioAule = servizioAule;
        this.barraStato = barraStato;
        this.aulaSelezionata = null;
        setSpacing(16);
        setPadding(new Insets(24));

        // Intestazione con titolo e pulsanti azione
        Label titoloPagina = new Label("Gestione Aule");
        titoloPagina.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        titoloPagina.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(titoloPagina, Priority.ALWAYS);
        Button btnNuovaAula = new Button("+ Nuova aula");
        btnNuovaAula.setStyle("-fx-background-color: #1d63dc; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-padding: 8 16 8 16; -fx-background-radius: 8;");
        btnModifica = new Button("Modifica");
        btnModifica.setStyle("-fx-padding: 8 16 8 16; -fx-background-radius: 8;");
        btnModifica.setDisable(true);
        btnElimina = new Button("Elimina");
        btnElimina.setStyle("-fx-text-fill: red; -fx-padding: 8 16 8 16; -fx-background-radius: 8;");
        btnElimina.setDisable(true);
        HBox intestazione = new HBox(10, titoloPagina, btnNuovaAula, btnModifica, btnElimina);
        intestazione.setAlignment(Pos.CENTER_LEFT);

        // Barra dei filtri di ricerca (FI1.5a-FI1.5d)
        txtFiltroCodice = new TextField();
        txtFiltroCodice.setPromptText("Es. F1, LAB...");
        txtFiltroNome = new TextField();
        txtFiltroNome.setPromptText("Es. Ventre, Seminari...");
        txtFiltroCapienza = new TextField();
        txtFiltroCapienza.setPromptText("Es. 100");
        // Capienza minima: solo cifre, al massimo 3
        txtFiltroCapienza.setTextFormatter(new TextFormatter<String>(c -> c.getControlNewText().matches("\\d{0,3}") ? c : null));
        String[] etichetteFiltri = {"Codice Identificativo", "Nome Aula", "Capienza Minima (posti)"};
        TextField[] campiFiltri = {txtFiltroCodice, txtFiltroNome, txtFiltroCapienza};
        HBox barraFiltri = new HBox(12);
        for (int i = 0; i < campiFiltri.length; i++) {
            Label etichetta = new Label(etichetteFiltri[i]);
            etichetta.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #334155;");
            VBox boxFiltro = new VBox(4, etichetta, campiFiltri[i]);
            HBox.setHgrow(boxFiltro, Priority.ALWAYS);
            barraFiltri.getChildren().add(boxFiltro);
        }

        // Suggerimenti mentre si scrive (IU1.2b): al massimo 6 voci
        ContextMenu suggerimentiCodice = new ContextMenu();
        txtFiltroCodice.textProperty().addListener((obs, vecchio, nuovo) -> {
            suggerimentiCodice.getItems().clear();
            String testo = nuovo == null ? "" : nuovo.trim().toLowerCase();
            for (Aula a : servizioAule.elenco()) {
                if (!testo.isEmpty() && suggerimentiCodice.getItems().size() < 6 && a.getCodice().toLowerCase().contains(testo)) {
                    MenuItem voce = new MenuItem(a.getCodice() + " - " + a.getNome());
                    voce.setOnAction(e -> {
                        txtFiltroCodice.setText(a.getCodice());
                        suggerimentiCodice.hide();
                    });
                    suggerimentiCodice.getItems().add(voce);
                }
            }
            if (suggerimentiCodice.getItems().isEmpty()) {
                suggerimentiCodice.hide();
            } else {
                suggerimentiCodice.show(txtFiltroCodice, Side.BOTTOM, 0, 0);
            }
        });
        ContextMenu suggerimentiNome = new ContextMenu();
        txtFiltroNome.textProperty().addListener((obs, vecchio, nuovo) -> {
            suggerimentiNome.getItems().clear();
            String testo = nuovo == null ? "" : nuovo.trim().toLowerCase();
            for (Aula a : servizioAule.elenco()) {
                if (!testo.isEmpty() && suggerimentiNome.getItems().size() < 6 && a.getNome().toLowerCase().contains(testo)) {
                    MenuItem voce = new MenuItem(a.getNome() + " (" + a.getCodice() + ")");
                    voce.setOnAction(e -> {
                        txtFiltroNome.setText(a.getNome());
                        suggerimentiNome.hide();
                    });
                    suggerimentiNome.getItems().add(voce);
                }
            }
            if (suggerimentiNome.getItems().isEmpty()) {
                suggerimentiNome.hide();
            } else {
                suggerimentiNome.show(txtFiltroNome, Side.BOTTOM, 0, 0);
            }
        });

        Button btnCerca = new Button("Cerca");
        btnCerca.setPrefWidth(150);
        btnCerca.setStyle("-fx-background-color: #0f172a; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-padding: 8 18 8 18; -fx-background-radius: 6;");
        Button btnAzzeraFiltri = new Button("Azzera Filtri");
        btnAzzeraFiltri.setStyle("-fx-padding: 8 14 8 14; -fx-background-radius: 6;");
        barraFiltri.getChildren().addAll(btnCerca, btnAzzeraFiltri);
        barraFiltri.setAlignment(Pos.BOTTOM_LEFT);
        barraFiltri.setPadding(new Insets(14));
        barraFiltri.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0; "
                + "-fx-border-width: 1; -fx-background-radius: 10; -fx-border-radius: 10;");

        // Tabella delle aule (FI1.4, IU1.2a)
        tabellaAule = new TableView<>();
        lblTabellaVuota = new Label("Nessuna aula presente in archivio.");
        tabellaAule.setPlaceholder(lblTabellaVuota);
        tabellaAule.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        // Stessa grafica dell'elenco in SchermataPrenotazioni: bordo arrotondato e celle con stile dedicato
        tabellaAule.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0; "
                + "-fx-border-radius: 16; -fx-background-radius: 16; -fx-padding: 4;");
        final Function<String, Callback<TableColumn<Aula, String>, TableCell<Aula, String>>> celleTesto =
                stile -> colonna -> new TableCell<Aula, String>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(empty ? null : item);
                        setStyle(stile);
                        setAlignment(Pos.CENTER_LEFT);
                    }
                };

        // Colonna "SEL.": pallino che segue la riga selezionata
        TableColumn<Aula, Void> colSel = new TableColumn<>("SEL.");
        colSel.setMinWidth(55);
        colSel.setMaxWidth(55);
        colSel.setSortable(false);
        colSel.setCellFactory(colonna -> new TableCell<Aula, Void>() {
            private final RadioButton radio = new RadioButton();
            {
                radio.setOnAction(e -> tabellaAule.getSelectionModel().select(getIndex()));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    radio.setSelected(getIndex() == tabellaAule.getSelectionModel().getSelectedIndex());
                    setGraphic(radio);
                    setAlignment(Pos.CENTER);
                }
            }
        });
        TableColumn<Aula, String> colCodice = new TableColumn<>("CODICE ID");
        colCodice.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodice()));
        colCodice.setCellFactory(celleTesto.apply("-fx-font-weight: bold; -fx-text-fill: #2563eb;"));
        TableColumn<Aula, String> colNome = new TableColumn<>("NOME AULA");
        colNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNome()));
        colNome.setCellFactory(celleTesto.apply("-fx-font-size: 12px; -fx-font-weight: 500; -fx-text-fill: #1e293b;"));
        TableColumn<Aula, String> colEdificio = new TableColumn<>("EDIFICIO");
        colEdificio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEdificio()));
        colEdificio.setCellFactory(celleTesto.apply("-fx-font-size: 12px; -fx-text-fill: #1e293b;"));
        TableColumn<Aula, String> colPiano = new TableColumn<>("PIANO");
        colPiano.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getPiano() == 0 ? "Terra (0)" : String.valueOf(c.getValue().getPiano())));
        colPiano.setCellFactory(celleTesto.apply("-fx-font-family: 'monospace'; -fx-font-size: 12px;"));
        TableColumn<Aula, String> colCapienza = new TableColumn<>("CAPIENZA");
        colCapienza.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCapienza() + " posti"));
        colCapienza.setCellFactory(celleTesto.apply("-fx-font-family: 'monospace'; -fx-font-size: 12px;"));
        tabellaAule.getColumns().addAll(colSel, colCodice, colNome, colEdificio, colPiano, colCapienza);
        // Intestazioni piccole e grigie, come nell'elenco prenotazioni
        for (TableColumn<Aula, ?> colonna : tabellaAule.getColumns()) {
            Label intestazioneColonna = new Label(colonna.getText());
            intestazioneColonna.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #64748b;");
            colonna.setText(null);
            colonna.setGraphic(intestazioneColonna);
        }
        VBox.setVgrow(tabellaAule, Priority.ALWAYS);

        // Modifica ed Elimina attivi solo con un'aula selezionata (IU1.2d, IU4.1)
        tabellaAule.getSelectionModel().selectedItemProperty().addListener((obs, vecchia, nuova) -> {
            aulaSelezionata = nuova;
            btnModifica.setDisable(nuova == null);
            btnElimina.setDisable(nuova == null);
            tabellaAule.refresh();
        });

        btnCerca.setOnAction(e -> {
            suggerimentiCodice.hide();
            suggerimentiNome.hide();
            String codice = txtFiltroCodice.getText().trim();
            String nome = txtFiltroNome.getText().trim();
            String testoCapienza = txtFiltroCapienza.getText().trim();
            Integer capienzaMin = null;
            if (!testoCapienza.isEmpty()) {
                // Il campo accetta solo cifre: resta da controllare l'intervallo 1-400
                capienzaMin = Integer.parseInt(testoCapienza);
                if (capienzaMin < 1 || capienzaMin > CAPIENZA_MAX) {
                    new GestoreMessaggi().mostraErrore("La capienza minima deve essere un numero intero tra 1 e 400.");
                    return;
                }
            }
            // Un campo vuoto non partecipa alla ricerca (null)
            cercaAule(new CriteriRicercaAula(nome.isEmpty() ? null : nome, codice.isEmpty() ? null : codice, capienzaMin));
        });
        btnAzzeraFiltri.setOnAction(e -> {
            txtFiltroCodice.clear();
            txtFiltroNome.clear();
            txtFiltroCapienza.clear();
            suggerimentiCodice.hide();
            suggerimentiNome.hide();
            visualizzaElenco();
        });

        btnNuovaAula.setOnAction(e -> inserisciAula(null));
        btnModifica.setOnAction(e -> {
            if (aulaSelezionata != null) {
                modificaAula(aulaSelezionata);
            }
        });
        btnElimina.setOnAction(e -> {
            if (aulaSelezionata != null) {
                eliminaAula(aulaSelezionata);
            }
        });

        getChildren().addAll(intestazione, barraFiltri, tabellaAule);
    }

    /**
     * @brief Visualizza l'elenco aggiornato delle aule (IU1.2a-IU1.2c).
     *
     * Recupera le aule disponibili tramite il servizio applicativo e aggiorna
     * la tabella mostrata nella schermata.
     *
     * @post La schermata mostra l'elenco aggiornato delle aule presenti nel sistema.
     */
    public void visualizzaElenco() {
        lblTabellaVuota.setText("Nessuna aula presente in archivio.");
        // Togliere la selezione disattiva anche Modifica ed Elimina (vedi listener della tabella)
        tabellaAule.getSelectionModel().clearSelection();
        tabellaAule.setItems(FXCollections.observableArrayList(servizioAule.elenco()));
    }

    /**
     * @brief Inserisce una nuova aula tramite il servizio e aggiorna la vista (IU2.1-IU2.2b).
     *
     * Inoltra la richiesta di inserimento a ServizioAule; in caso di esito
     * positivo aggiorna l'elenco e la barra di stato, mentre in caso di
     * rifiuto mostra il messaggio di errore tramite GestoreMessaggi.
     *
     * @param[in] aula Aula da inserire nell'anagrafica, oppure `null` per aprire
     *                 il modulo grafico di inserimento.
     * @return Esito dell'operazione, oppure `null` se l'inserimento è stato rifiutato
     *         o annullato dall'utente.
     * @post Se l'inserimento va a buon fine, l'aula è aggiunta e la vista è aggiornata;
     *       in caso contrario viene mostrato un messaggio di errore.
     */
    public EsitoOperazione inserisciAula(Aula aula) {
        GestoreMessaggi gestoreMessaggi = new GestoreMessaggi();

        // Aula già compilata: viene registrata direttamente
        if (aula != null) {
            try {
                EsitoOperazione esito = servizioAule.inserisci(aula);
                visualizzaElenco();
                barraStato.aggiorna(esito.getEsitoSalvataggio());
                barraStato.mostraMessaggio(esito.getMessaggio());
                return esito;
            } catch (ValidazioneException ex) {
                gestoreMessaggi.mostraErrore(ex.getErrori().getMessaggio());
            } catch (OperazioneRifiutataException | ErrorePersistenzaException ex) {
                gestoreMessaggi.mostraErrore(ex.getMessage());
            }
            return null;
        }

        // Altrimenti si apre il modulo di inserimento (IU2.1, IU2.5)
        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Inserisci Nuova Aula");
        dialogo.getDialogPane().setPrefWidth(540);
        dialogo.getDialogPane().setStyle("-fx-background-color: white;");
        ButtonType tipoConferma = new ButtonType("Conferma", ButtonData.OK_DONE);
        ButtonType tipoAnnulla = new ButtonType("Annulla", ButtonData.CANCEL_CLOSE);
        dialogo.getDialogPane().getButtonTypes().addAll(tipoAnnulla, tipoConferma);

        TextField txtCodice = new TextField();
        txtCodice.setPromptText("ES. F1, LAB-S2");
        TextField txtNome = new TextField();
        txtNome.setPromptText("Es. Aula F1 - Ventre");
        TextField txtEdificio = new TextField();
        txtEdificio.setPromptText("Es. Edificio F3");
        TextField txtPiano = new TextField();
        txtPiano.setPromptText("0");
        TextField txtCapienza = new TextField();
        txtCapienza.setPromptText("120");
        // Il piano accetta solo un eventuale segno meno e una cifra; la capienza solo cifre (al massimo 3)
        txtPiano.setTextFormatter(new TextFormatter<String>(c -> c.getControlNewText().matches("-?\\d?") ? c : null));
        txtCapienza.setTextFormatter(new TextFormatter<String>(c -> c.getControlNewText().matches("\\d{0,3}") ? c : null));
        // Etichette di errore, vuote finche' non c'e' un valore non valido
        Label lblErrCodice = new Label();
        Label lblErrNome = new Label();
        Label lblErrEdificio = new Label();
        Label lblErrPiano = new Label();
        Label lblErrCapienza = new Label();

        // Ogni campo: etichetta con asterisco rosso, casella di testo e messaggio di errore
        String[] titoli = {"Codice Identificativo ", "Nome Aula ", "Edificio ", "Piano (0 = Terra) ", "Capienza Max "};
        TextField[] campi = {txtCodice, txtNome, txtEdificio, txtPiano, txtCapienza};
        Label[] errori = {lblErrCodice, lblErrNome, lblErrEdificio, lblErrPiano, lblErrCapienza};
        VBox[] box = new VBox[campi.length];
        for (int i = 0; i < campi.length; i++) {
            Label titolo = new Label(titoli[i]);
            titolo.setStyle(STILE_ETICHETTA);
            Label asterisco = new Label("*");
            asterisco.setStyle(STILE_ASTERISCO);
            campi[i].setStyle(STILE_INPUT);
            errori[i].setStyle(STILE_ERRORE);
            box[i] = new VBox(5, new HBox(titolo, asterisco), campi[i], errori[i]);
            if (i >= 2) {
                // Edificio, piano e capienza stanno affiancati sulla stessa riga
                errori[i].setWrapText(true);
                box[i].setPrefWidth(i == 4 ? 165 : 155);
                HBox.setHgrow(box[i], Priority.ALWAYS);
            }
        }
        Label lblTitoloDialog = new Label("Inserisci Nuova Aula");
        lblTitoloDialog.setStyle(STILE_TITOLO_DIALOGO);
        lblTitoloDialog.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(lblTitoloDialog, Priority.ALWAYS);
        Label lblAsterisco = new Label("* ");
        lblAsterisco.setStyle("-fx-text-fill: #e11d48; -fx-font-weight: bold; -fx-font-size: 12px;");
        Label lblObbligatorio = new Label("Obbligatorio");
        lblObbligatorio.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");
        HBox boxObbligatorio = new HBox(lblAsterisco, lblObbligatorio);
        boxObbligatorio.setAlignment(Pos.CENTER_RIGHT);
        HBox intestazione = new HBox(10, lblTitoloDialog, boxObbligatorio);
        intestazione.setAlignment(Pos.CENTER_LEFT);
        intestazione.setPadding(new Insets(18, 22, 14, 22));
        VBox corpo = new VBox(14, box[0], box[1], new HBox(12, box[2], box[3], box[4]));
        corpo.setPadding(new Insets(16, 22, 18, 22));
        dialogo.getDialogPane().setContent(new VBox(intestazione, new Separator(), corpo, new Separator()));

        Node pulsanteConferma = dialogo.getDialogPane().lookupButton(tipoConferma);
        pulsanteConferma.setDisable(true);
        pulsanteConferma.setStyle(STILE_CONFERMA);
        dialogo.getDialogPane().lookupButton(tipoAnnulla).setStyle(STILE_ANNULLA);

        // Validazione a ogni modifica: "Conferma" attivo solo con tutti i campi corretti (IU2.5, IU3.1)
        ChangeListener<String> validazione = (obs, vecchio, nuovo) -> {
            String[] testi = {txtCodice.getText().trim(), txtNome.getText().trim(), txtEdificio.getText().trim()};
            Integer piano = null;
            Integer capienza = null;
            try {
                piano = Integer.valueOf(txtPiano.getText().trim());
            } catch (NumberFormatException ex) {
                // resta null: campo vuoto oppure solo "-" mentre si scrive un piano negativo
            }
            try {
                capienza = Integer.valueOf(txtCapienza.getText().trim());
            } catch (NumberFormatException ex) {
                // resta null: campo vuoto
            }
            boolean pianoOk = piano != null && piano >= PIANO_MIN && piano <= PIANO_MAX;
            boolean capienzaOk = capienza != null && capienza >= 1 && capienza <= CAPIENZA_MAX;
            // Codice, nome ed edificio: errore solo se scritti con soli simboli
            boolean valido = pianoOk && capienzaOk;
            for (int i = 0; i < testi.length; i++) {
                errori[i].setText(!testi[i].isEmpty() && !testi[i].matches(TESTO_VALIDO) ? ERR_TESTO : "");
                valido = valido && testi[i].matches(TESTO_VALIDO);
            }
            lblErrPiano.setText(pianoOk || txtPiano.getText().trim().isEmpty() ? "" : ERR_PIANO);
            lblErrCapienza.setText(capienzaOk || txtCapienza.getText().trim().isEmpty() ? "" : ERR_CAPIENZA);
            if (valido) {
                // Controlli del modello (Aula.verificaDati): ogni messaggio compare sotto il proprio campo
                ErroriValidazione err = Aula.verificaDati(testi[0], testi[1], testi[2], piano, capienza);
                String[] campiModello = {Aula.CAMPO_CODICE, Aula.CAMPO_NOME, Aula.CAMPO_EDIFICIO, Aula.CAMPO_PIANO, Aula.CAMPO_CAPIENZA};
                for (int i = 0; i < campiModello.length; i++) {
                    if (err.getMessaggio(campiModello[i]) != null) {
                        errori[i].setText(err.getMessaggio(campiModello[i]));
                    }
                }
                valido = err.isVuoto();
            }
            pulsanteConferma.setDisable(!valido);
            // La finestra si adatta all'altezza dei messaggi di errore (vanno su due righe)
            Platform.runLater(() -> dialogo.getDialogPane().getScene().getWindow().sizeToScene());
        };
        for (TextField campo : campi) {
            campo.textProperty().addListener(validazione);
        }

        // "Conferma" registra l'aula; in caso di errore il modulo resta aperto con i dati inseriti
        EsitoOperazione[] esito = new EsitoOperazione[1];
        pulsanteConferma.addEventFilter(ActionEvent.ACTION, e -> {
            esito[0] = inserisciAula(new Aula(txtCodice.getText().trim(), txtNome.getText().trim(),
                    txtEdificio.getText().trim(), Integer.parseInt(txtPiano.getText().trim()),
                    Integer.parseInt(txtCapienza.getText().trim())));
            if (esito[0] == null) {
                e.consume();
            }
        });
        dialogo.showAndWait();
        return esito[0];
    }

    /**
     * @brief Modifica un'aula esistente tramite il servizio e aggiorna la vista (IU2.3-IU2.4c).
     *
     * Se la modifica comporta una riduzione della capienza
     * (vedi ServizioAule#richiedeConfermaRiduzioneCapienza), chiede prima
     * conferma all'utente tramite FinestraConferma. Se confermata, esegue
     * l'aggiornamento e aggiorna la vista e la barra di stato.
     *
     * @param[in] aula Aula da modificare.
     * @return Esito dell'operazione, oppure `null` se rifiutata o annullata dall'utente.
     * @pre `aula != null`.
     * @post Se l'operazione è confermata e va a buon fine, i dati dell'aula sono
     *       aggiornati nella vista; se annullata o rifiutata, lo stato resta invariato.
     */
    public EsitoOperazione modificaAula(final Aula aula) {
        GestoreMessaggi gestoreMessaggi = new GestoreMessaggi();
        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Modifica Aula " + aula.getCodice());
        dialogo.getDialogPane().setPrefWidth(540);
        dialogo.getDialogPane().setStyle("-fx-background-color: white;");
        ButtonType tipoConferma = new ButtonType("Conferma", ButtonData.OK_DONE);
        ButtonType tipoAnnulla = new ButtonType("Annulla", ButtonData.CANCEL_CLOSE);
        dialogo.getDialogPane().getButtonTypes().addAll(tipoAnnulla, tipoConferma);

        // Il codice è l'identificativo dell'aula: mostrato ma non modificabile (FI1.2a)
        TextField txtCodice = new TextField(aula.getCodice());
        txtCodice.setEditable(false);
        txtCodice.setDisable(true);
        TextField txtNome = new TextField(aula.getNome());
        TextField txtEdificio = new TextField(aula.getEdificio());
        TextField txtPiano = new TextField(String.valueOf(aula.getPiano()));
        TextField txtCapienza = new TextField(String.valueOf(aula.getCapienza()));
        // Il piano accetta solo un eventuale segno meno e una cifra; la capienza solo cifre (al massimo 3)
        txtPiano.setTextFormatter(new TextFormatter<String>(c -> c.getControlNewText().matches("-?\\d?") ? c : null));
        txtCapienza.setTextFormatter(new TextFormatter<String>(c -> c.getControlNewText().matches("\\d{0,3}") ? c : null));
        // I dati di partenza sono validi: all'apertura non c'è nessun errore
        Label lblErrNome = new Label();
        Label lblErrEdificio = new Label();
        Label lblErrPiano = new Label();
        Label lblErrCapienza = new Label();

        String[] titoli = {"Codice Identificativo ", "Nome Aula ", "Edificio ", "Piano (0 = Terra) ", "Capienza Max "};
        TextField[] campi = {txtCodice, txtNome, txtEdificio, txtPiano, txtCapienza};
        Label[] errori = {null, lblErrNome, lblErrEdificio, lblErrPiano, lblErrCapienza};
        VBox[] box = new VBox[campi.length];
        for (int i = 0; i < campi.length; i++) {
            Label titolo = new Label(titoli[i]);
            titolo.setStyle(STILE_ETICHETTA);
            Label asterisco = new Label("*");
            asterisco.setStyle(STILE_ASTERISCO);
            if (i == 0) {
                // Il codice non ha messaggio di errore e ha lo stile "disabilitato"
                campi[i].setStyle(STILE_INPUT_DISABILITATO);
                box[i] = new VBox(5, new HBox(titolo, asterisco), campi[i]);
                continue;
            }
            campi[i].setStyle(STILE_INPUT);
            errori[i].setStyle(STILE_ERRORE);
            box[i] = new VBox(5, new HBox(titolo, asterisco), campi[i], errori[i]);
            if (i >= 2) {
                errori[i].setWrapText(true);
                box[i].setPrefWidth(i == 4 ? 165 : 155);
                HBox.setHgrow(box[i], Priority.ALWAYS);
            }
        }
        Label lblTitoloDialog = new Label("Modifica Aula " + aula.getCodice());
        lblTitoloDialog.setStyle(STILE_TITOLO_DIALOGO);
        lblTitoloDialog.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(lblTitoloDialog, Priority.ALWAYS);
        Label lblAsterisco = new Label("* ");
        lblAsterisco.setStyle("-fx-text-fill: #e11d48; -fx-font-weight: bold; -fx-font-size: 12px;");
        Label lblObbligatorio = new Label("Obbligatorio");
        lblObbligatorio.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");
        HBox boxObbligatorio = new HBox(lblAsterisco, lblObbligatorio);
        boxObbligatorio.setAlignment(Pos.CENTER_RIGHT);
        HBox intestazione = new HBox(10, lblTitoloDialog, boxObbligatorio);
        intestazione.setAlignment(Pos.CENTER_LEFT);
        intestazione.setPadding(new Insets(18, 22, 14, 22));
        VBox corpo = new VBox(14, box[0], box[1], new HBox(12, box[2], box[3], box[4]));
        corpo.setPadding(new Insets(16, 22, 18, 22));
        dialogo.getDialogPane().setContent(new VBox(intestazione, new Separator(), corpo, new Separator()));

        Node pulsanteConferma = dialogo.getDialogPane().lookupButton(tipoConferma);
        pulsanteConferma.setStyle(STILE_CONFERMA);
        dialogo.getDialogPane().lookupButton(tipoAnnulla).setStyle(STILE_ANNULLA);

        // Stessa validazione dell'inserimento, senza il codice (IU2.5, IU3.1)
        ChangeListener<String> validazione = (obs, vecchio, nuovo) -> {
            // Posizione 0 = codice, non modificabile e gia' valido
            String[] testi = {aula.getCodice(), txtNome.getText().trim(), txtEdificio.getText().trim()};
            Integer piano = null;
            Integer capienza = null;
            try {
                piano = Integer.valueOf(txtPiano.getText().trim());
            } catch (NumberFormatException ex) {
                // resta null: campo vuoto oppure solo "-" mentre si scrive un piano negativo
            }
            try {
                capienza = Integer.valueOf(txtCapienza.getText().trim());
            } catch (NumberFormatException ex) {
                // resta null: campo vuoto
            }
            boolean pianoOk = piano != null && piano >= PIANO_MIN && piano <= PIANO_MAX;
            boolean capienzaOk = capienza != null && capienza >= 1 && capienza <= CAPIENZA_MAX;
            // Nome ed edificio: errore solo se scritti con soli simboli
            boolean valido = pianoOk && capienzaOk;
            for (int i = 1; i < testi.length; i++) {
                errori[i].setText(!testi[i].isEmpty() && !testi[i].matches(TESTO_VALIDO) ? ERR_TESTO : "");
                valido = valido && testi[i].matches(TESTO_VALIDO);
            }
            lblErrPiano.setText(pianoOk || txtPiano.getText().trim().isEmpty() ? "" : ERR_PIANO);
            lblErrCapienza.setText(capienzaOk || txtCapienza.getText().trim().isEmpty() ? "" : ERR_CAPIENZA);
            if (valido) {
                // Controlli del modello (Aula.verificaDati): ogni messaggio compare sotto il proprio campo
                ErroriValidazione err = Aula.verificaDati(testi[0], testi[1], testi[2], piano, capienza);
                String[] campiModello = {Aula.CAMPO_CODICE, Aula.CAMPO_NOME, Aula.CAMPO_EDIFICIO, Aula.CAMPO_PIANO, Aula.CAMPO_CAPIENZA};
                for (int i = 1; i < campiModello.length; i++) {
                    if (err.getMessaggio(campiModello[i]) != null) {
                        errori[i].setText(err.getMessaggio(campiModello[i]));
                    }
                }
                valido = err.isVuoto();
            }
            pulsanteConferma.setDisable(!valido);
            // La finestra si adatta all'altezza dei messaggi di errore (vanno su due righe)
            Platform.runLater(() -> dialogo.getDialogPane().getScene().getWindow().sizeToScene());
        };
        for (int i = 1; i < campi.length; i++) {
            campi[i].textProperty().addListener(validazione);
        }

        EsitoOperazione[] esito = new EsitoOperazione[1];
        pulsanteConferma.addEventFilter(ActionEvent.ACTION, e -> {
            int nuovoPiano = Integer.parseInt(txtPiano.getText().trim());
            int nuovaCapienza = Integer.parseInt(txtCapienza.getText().trim());
            // Riduzione della capienza con prenotazioni future: serve una conferma esplicita (FI1.2b)
            if (servizioAule.richiedeConfermaRiduzioneCapienza(aula, nuovaCapienza)
                    && !new FinestraConferma("La riduzione della capienza da " + aula.getCapienza() + " a " + nuovaCapienza
                            + " posti riguarda un'aula con prenotazioni future.\n"
                            + "I docenti interessati verranno avvisati via e-mail. Confermare la modifica?").mostra()) {
                e.consume();
                return;
            }
            try {
                esito[0] = servizioAule.modifica(new Aula(aula.getCodice(), txtNome.getText().trim(),
                        txtEdificio.getText().trim(), nuovoPiano, nuovaCapienza));
                visualizzaElenco();
                barraStato.aggiorna(esito[0].getEsitoSalvataggio());
                barraStato.mostraMessaggio(esito[0].getMessaggio());
                // Esito dell'avviso e-mail ai docenti, se è stato inviato (UC3 flussi 6a, 7b)
                if (esito[0].getEsitoNotifica() != null) {
                    if (esito[0].getEsitoNotifica().isRiuscita()) {
                        gestoreMessaggi.mostraSuccesso(esito[0].getEsitoNotifica().getMessaggio());
                    } else {
                        gestoreMessaggi.mostraInformazione(esito[0].getEsitoNotifica().getMessaggio());
                    }
                }
            } catch (ValidazioneException ex) {
                gestoreMessaggi.mostraErrore(ex.getErrori().getMessaggio());
                e.consume();
            } catch (OperazioneRifiutataException | ErrorePersistenzaException ex) {
                gestoreMessaggi.mostraErrore(ex.getMessage());
                e.consume();
            }
        });
        dialogo.showAndWait();
        return esito[0];
    }

    /**
     * @brief Elimina un'aula dopo aver ottenuto conferma dall'utente (IU2.5-IU2.6c).
     *
     * Chiede conferma prima di procedere; se l'utente conferma, delega
     * l'eliminazione a ServizioAule e aggiorna la vista e la barra di stato.
     *
     * @param[in] aula Aula da eliminare dall'anagrafica.
     * @return Esito dell'operazione, oppure `null` se rifiutata o annullata dall'utente.
     * @pre `aula != null`.
     * @post Se l'eliminazione è confermata e va a buon fine, l'aula è rimossa
     *       dalla vista; se annullata o rifiutata, l'aula resta presente.
     */
    public EsitoOperazione eliminaAula(Aula aula) {
        GestoreMessaggi gestoreMessaggi = new GestoreMessaggi();
        int prenotazioniFuture = servizioAule.contaPrenotazioniFuture(aula);
        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Conferma Eliminazione Aula");
        dialogo.getDialogPane().setPrefWidth(520);
        dialogo.getDialogPane().setStyle("-fx-background-color: white;");
        ButtonType tipoElimina = new ButtonType("Elimina Aula", ButtonData.OK_DONE);
        ButtonType tipoAnnulla = new ButtonType("Annulla", ButtonData.CANCEL_CLOSE);
        dialogo.getDialogPane().getButtonTypes().addAll(tipoAnnulla, tipoElimina);

        Label lblTitoloDialog = new Label("Conferma Eliminazione Aula");
        lblTitoloDialog.setStyle(STILE_TITOLO_DIALOGO);
        HBox intestazione = new HBox(lblTitoloDialog);
        intestazione.setAlignment(Pos.CENTER_LEFT);
        intestazione.setPadding(new Insets(18, 22, 14, 22));

        // Domanda con il nome dell'aula in grassetto
        Label lblDomanda = new Label("Sei sicuro di voler eliminare l'aula ");
        lblDomanda.setStyle("-fx-font-size: 14px; -fx-text-fill: #334155;");
        Label lblAula = new Label(aula.getCodice() + " - " + aula.getNome());
        lblAula.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
        Label lblEdificio = new Label("(" + aula.getEdificio() + ")?");
        lblEdificio.setStyle("-fx-font-size: 14px; -fx-text-fill: #334155;");
        VBox boxDomanda = new VBox(2, new HBox(lblDomanda, lblAula), lblEdificio);

        // Riquadro rosso con il numero di prenotazioni future che verranno eliminate (IU3.5)
        Label lblPunto1 = new Label("- Prenotazioni future che verranno eliminate: ");
        lblPunto1.setStyle("-fx-font-size: 13px; -fx-text-fill: #881337;");
        Label lblConteggio = new Label(String.valueOf(prenotazioniFuture));
        lblConteggio.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #881337;");
        Label lblPunto2 = new Label("- Le eventuali prenotazioni passate resteranno conservate nello storico.");
        lblPunto2.setStyle("-fx-font-size: 13px; -fx-text-fill: #881337;");
        lblPunto2.setWrapText(true);
        VBox boxAvviso = new VBox(8, new HBox(lblPunto1, lblConteggio), lblPunto2);
        boxAvviso.setPadding(new Insets(14, 16, 14, 16));
        boxAvviso.setStyle("-fx-background-color: #fef2f2; -fx-border-color: #fecaca; "
                + "-fx-border-width: 1; -fx-background-radius: 10; -fx-border-radius: 10;");

        VBox corpo = new VBox(16, boxDomanda, boxAvviso);
        corpo.setPadding(new Insets(18, 22, 20, 22));
        dialogo.getDialogPane().setContent(new VBox(intestazione, new Separator(), corpo, new Separator()));
        dialogo.getDialogPane().lookupButton(tipoElimina).setStyle("-fx-background-color: #e11d48; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-padding: 9 20 9 20; -fx-background-radius: 8;");
        dialogo.getDialogPane().lookupButton(tipoAnnulla).setStyle(STILE_ANNULLA);

        Optional<ButtonType> scelta = dialogo.showAndWait();
        if (!scelta.isPresent() || scelta.get() != tipoElimina) {
            return null;
        }
        try {
            EsitoOperazione esito = servizioAule.elimina(aula);
            visualizzaElenco();
            barraStato.aggiorna(esito.getEsitoSalvataggio());
            barraStato.mostraMessaggio(esito.getMessaggio());
            // Esito dell'avviso e-mail ai docenti delle prenotazioni rimosse (UC4 flussi 8a, 8b)
            if (esito.getEsitoNotifica() != null) {
                if (esito.getEsitoNotifica().isRiuscita()) {
                    gestoreMessaggi.mostraSuccesso(esito.getEsitoNotifica().getMessaggio());
                } else {
                    gestoreMessaggi.mostraInformazione(esito.getEsitoNotifica().getMessaggio());
                }
            }
            return esito;
        } catch (OperazioneRifiutataException | ErrorePersistenzaException ex) {
            gestoreMessaggi.mostraErrore(ex.getMessage());
            return null;
        }
    }

    /**
     * @brief Cerca le aule secondo i criteri indicati e aggiorna la tabella (IU1.3a-IU1.4d).
     *
     * Filtra l'elenco delle aule delegando la ricerca a ServizioAule e aggiorna
     * la tabella con i risultati ottenuti.
     *
     * @param[in] criteri Criteri di filtro per la ricerca delle aule.
     * @return Lista delle aule che soddisfano i criteri specificati.
     * @pre `criteri != null`.
     * @post La tabella della schermata mostra le aule corrispondenti ai criteri
     *       di ricerca.
     */
    public List<Aula> cercaAule(CriteriRicercaAula criteri) {
        List<Aula> risultati = servizioAule.cerca(criteri);
        // Messaggio della tabella vuota: archivio vuoto oppure nessun risultato (UC6 flussi 6a, 6b)
        if (risultati.isEmpty()) {
            lblTabellaVuota.setText(servizioAule.elenco().isEmpty()
                    ? "Nessuna aula presente in archivio."
                    : "Nessuna aula corrispondente ai criteri di ricerca.");
        }
        tabellaAule.getSelectionModel().clearSelection();
        tabellaAule.setItems(FXCollections.observableArrayList(risultati));
        return risultati;
    }
}
