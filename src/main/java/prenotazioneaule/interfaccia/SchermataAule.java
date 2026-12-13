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
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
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
import javafx.scene.control.TableColumn.CellDataFeatures;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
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
        btnNuovaAula.setStyle(
                "-fx-background-color: #1d63dc; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-padding: 8 16 8 16; -fx-background-radius: 8;");

        btnModifica = new Button("Modifica");
        btnModifica.setStyle("-fx-padding: 8 16 8 16; -fx-background-radius: 8;");
        btnModifica.setDisable(true);

        btnElimina = new Button("Elimina");
        btnElimina.setStyle("-fx-text-fill: red; -fx-padding: 8 16 8 16; -fx-background-radius: 8;");
        btnElimina.setDisable(true);

        HBox intestazione = new HBox(10, titoloPagina, btnNuovaAula, btnModifica, btnElimina);
        intestazione.setAlignment(Pos.CENTER_LEFT);

        // Barra dei filtri di ricerca
        Label lblCodice = new Label("Codice Identificativo");
        lblCodice.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #334155;");
        txtFiltroCodice = new TextField();
        txtFiltroCodice.setPromptText("Es. F1, LAB...");
        VBox boxFiltroCodice = new VBox(4, lblCodice, txtFiltroCodice);
        HBox.setHgrow(boxFiltroCodice, Priority.ALWAYS);

        Label lblNome = new Label("Nome Aula");
        lblNome.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #334155;");
        txtFiltroNome = new TextField();
        txtFiltroNome.setPromptText("Es. Ventre, Seminari...");
        VBox boxFiltroNome = new VBox(4, lblNome, txtFiltroNome);
        HBox.setHgrow(boxFiltroNome, Priority.ALWAYS);

        Label lblCapienza = new Label("Capienza Minima (posti)");
        lblCapienza.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #334155;");
        txtFiltroCapienza = new TextField();
        txtFiltroCapienza.setPromptText("Es. 100");
        VBox boxFiltroCapienza = new VBox(4, lblCapienza, txtFiltroCapienza);
        HBox.setHgrow(boxFiltroCapienza, Priority.ALWAYS);

        // Suggerimenti mentre si scrive nei filtri
        final ContextMenu suggerimentiCodice = new ContextMenu();
        txtFiltroCodice.textProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> obs, String vecchio, String nuovo) {
                suggerimentiCodice.getItems().clear();
                String testo = (nuovo == null) ? "" : nuovo.trim().toLowerCase();
                if (testo.isEmpty()) {
                    suggerimentiCodice.hide();
                    return;
                }
                List<Aula> tutte = servizioAule.elenco();
                for (int i = 0; i < tutte.size() && suggerimentiCodice.getItems().size() < 6; i++) {
                    final String codice = tutte.get(i).getCodice();
                    if (codice.toLowerCase().contains(testo)) {
                        MenuItem voce = new MenuItem(codice + " - " + tutte.get(i).getNome());
                        voce.setOnAction(new EventHandler<ActionEvent>() {
                            @Override
                            public void handle(ActionEvent e) {
                                txtFiltroCodice.setText(codice);
                                suggerimentiCodice.hide();
                            }
                        });
                        suggerimentiCodice.getItems().add(voce);
                    }
                }
                if (!suggerimentiCodice.getItems().isEmpty()) {
                    suggerimentiCodice.show(txtFiltroCodice, Side.BOTTOM, 0, 0);
                } else {
                    suggerimentiCodice.hide();
                }
            }
        });

        final ContextMenu suggerimentiNome = new ContextMenu();
        txtFiltroNome.textProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> obs, String vecchio, String nuovo) {
                suggerimentiNome.getItems().clear();
                String testo = (nuovo == null) ? "" : nuovo.trim().toLowerCase();
                if (testo.isEmpty()) {
                    suggerimentiNome.hide();
                    return;
                }
                List<Aula> tutte = servizioAule.elenco();
                for (int i = 0; i < tutte.size() && suggerimentiNome.getItems().size() < 6; i++) {
                    final String nome = tutte.get(i).getNome();
                    if (nome.toLowerCase().contains(testo)) {
                        MenuItem voce = new MenuItem(nome + " (" + tutte.get(i).getCodice() + ")");
                        voce.setOnAction(new EventHandler<ActionEvent>() {
                            @Override
                            public void handle(ActionEvent e) {
                                txtFiltroNome.setText(nome);
                                suggerimentiNome.hide();
                            }
                        });
                        suggerimentiNome.getItems().add(voce);
                    }
                }
                if (!suggerimentiNome.getItems().isEmpty()) {
                    suggerimentiNome.show(txtFiltroNome, Side.BOTTOM, 0, 0);
                } else {
                    suggerimentiNome.hide();
                }
            }
        });

        Button btnCerca = new Button("Cerca");
        btnCerca.setPrefWidth(150);
        btnCerca.setStyle(
                "-fx-background-color: #0f172a; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-padding: 8 18 8 18; -fx-background-radius: 6;");

        Button btnAzzeraFiltri = new Button("Azzera Filtri");
        btnAzzeraFiltri.setStyle("-fx-padding: 8 14 8 14; -fx-background-radius: 6;");

        HBox barraFiltri = new HBox(12, boxFiltroCodice, boxFiltroNome, boxFiltroCapienza, btnCerca, btnAzzeraFiltri);
        barraFiltri.setAlignment(Pos.BOTTOM_LEFT);
        barraFiltri.setPadding(new Insets(14));
        barraFiltri.setStyle(
                "-fx-background-color: white; -fx-border-color: #e2e8f0; "
                + "-fx-border-width: 1; -fx-background-radius: 10; -fx-border-radius: 10;");

        // Tabella delle aule
        tabellaAule = new TableView<>();
        lblTabellaVuota = new Label("Nessuna aula presente in archivio.");
        tabellaAule.setPlaceholder(lblTabellaVuota);
        tabellaAule.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Aula, Void> colSel = new TableColumn<>("SEL.");
        colSel.setMinWidth(55);
        colSel.setMaxWidth(55);
        colSel.setSortable(false);
        colSel.setCellFactory(new Callback<TableColumn<Aula, Void>, TableCell<Aula, Void>>() {
            @Override
            public TableCell<Aula, Void> call(TableColumn<Aula, Void> param) {
                return new TableCell<Aula, Void>() {
                    private final RadioButton radio = new RadioButton();

                    {
                        radio.setOnAction(new EventHandler<ActionEvent>() {
                            @Override
                            public void handle(ActionEvent event) {
                                tabellaAule.getSelectionModel().select(getIndex());
                            }
                        });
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
                };
            }
        });

        TableColumn<Aula, String> colCodice = new TableColumn<>("CODICE ID");
        colCodice.setCellValueFactory(new Callback<CellDataFeatures<Aula, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(CellDataFeatures<Aula, String> cella) {
                return new SimpleStringProperty(cella.getValue().getCodice());
            }
        });

        TableColumn<Aula, String> colNome = new TableColumn<>("NOME AULA");
        colNome.setCellValueFactory(new Callback<CellDataFeatures<Aula, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(CellDataFeatures<Aula, String> cella) {
                return new SimpleStringProperty(cella.getValue().getNome());
            }
        });

        TableColumn<Aula, String> colEdificio = new TableColumn<>("EDIFICIO");
        colEdificio.setCellValueFactory(new Callback<CellDataFeatures<Aula, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(CellDataFeatures<Aula, String> cella) {
                return new SimpleStringProperty(cella.getValue().getEdificio());
            }
        });

        TableColumn<Aula, String> colPiano = new TableColumn<>("PIANO");
        colPiano.setCellValueFactory(new Callback<CellDataFeatures<Aula, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(CellDataFeatures<Aula, String> cella) {
                int piano = cella.getValue().getPiano();
                String testoPiano = (piano == 0) ? "Terra (0)" : String.valueOf(piano);
                return new SimpleStringProperty(testoPiano);
            }
        });

        TableColumn<Aula, String> colCapienza = new TableColumn<>("CAPIENZA");
        colCapienza.setCellValueFactory(new Callback<CellDataFeatures<Aula, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(CellDataFeatures<Aula, String> cella) {
                return new SimpleStringProperty(cella.getValue().getCapienza() + " posti");
            }
        });

        tabellaAule.getColumns().addAll(colSel, colCodice, colNome, colEdificio, colPiano, colCapienza);
        VBox.setVgrow(tabellaAule, Priority.ALWAYS);

        // Selezione riga tabella
        tabellaAule.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<Aula>() {
            @Override
            public void changed(ObservableValue<? extends Aula> obs, Aula vecchia, Aula nuova) {
                aulaSelezionata = nuova;
                boolean nessunaSelezione = (nuova == null);
                btnModifica.setDisable(nessunaSelezione);
                btnElimina.setDisable(nessunaSelezione);
                tabellaAule.refresh();
            }
        });

        // Pulsanti barra filtri
        btnCerca.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                suggerimentiCodice.hide();
                suggerimentiNome.hide();

                String codice = txtFiltroCodice.getText().trim();
                String nome = txtFiltroNome.getText().trim();
                String testoCapienza = txtFiltroCapienza.getText().trim();

                if (codice.isEmpty()) {
                    codice = null;
                }
                if (nome.isEmpty()) {
                    nome = null;
                }

                Integer capienzaMin = null;
                if (!testoCapienza.isEmpty()) {
                    try {
                        capienzaMin = Integer.parseInt(testoCapienza);
                        if (capienzaMin <= 0) {
                            new GestoreMessaggi().mostraErrore(
                                    "La capienza minima deve essere un numero intero maggiore di zero.");
                            return;
                        }
                    } catch (NumberFormatException ex) {
                        new GestoreMessaggi().mostraErrore(
                                "La capienza minima deve essere un numero intero valido.");
                        return;
                    }
                }

                cercaAule(new CriteriRicercaAula(nome, codice, capienzaMin));
            }
        });

        btnAzzeraFiltri.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                txtFiltroCodice.clear();
                txtFiltroNome.clear();
                txtFiltroCapienza.clear();
                suggerimentiCodice.hide();
                suggerimentiNome.hide();
                visualizzaElenco();
            }
        });

        // Pulsanti azioni principali
        btnNuovaAula.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                inserisciAula(null);
            }
        });

        btnModifica.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                if (aulaSelezionata != null) {
                    modificaAula(aulaSelezionata);
                }
            }
        });

        btnElimina.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                if (aulaSelezionata != null) {
                    eliminaAula(aulaSelezionata);
                }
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
        List<Aula> aule = servizioAule.elenco();
        lblTabellaVuota.setText("Nessuna aula presente in archivio.");
        tabellaAule.getSelectionModel().clearSelection();
        aulaSelezionata = null;
        btnModifica.setDisable(true);
        btnElimina.setDisable(true);
        tabellaAule.setItems(FXCollections.observableArrayList(aule));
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
        final GestoreMessaggi gestoreMessaggi = new GestoreMessaggi();

        if (aula != null) {
            try {
                EsitoOperazione esito = servizioAule.inserisci(aula);
                visualizzaElenco();
                barraStato.aggiorna(esito.getEsitoSalvataggio());
                barraStato.mostraMessaggio(esito.getMessaggio());
                return esito;
            } catch (ValidazioneException ex) {
                gestoreMessaggi.mostraErrore(ex.getErrori().getMessaggio());
                return null;
            } catch (OperazioneRifiutataException | ErrorePersistenzaException ex) {
                gestoreMessaggi.mostraErrore(ex.getMessage());
                return null;
            }
        }

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Inserisci Nuova Aula");
        dialogo.getDialogPane().setPrefWidth(540);
        dialogo.getDialogPane().setStyle("-fx-background-color: white;");

        ButtonType btnConfermaType = new ButtonType("Conferma", ButtonData.OK_DONE);
        ButtonType btnAnnullaType = new ButtonType("Annulla", ButtonData.CANCEL_CLOSE);
        dialogo.getDialogPane().getButtonTypes().addAll(btnAnnullaType, btnConfermaType);

        Label lblTitoloDialog = new Label("Inserisci Nuova Aula");
        lblTitoloDialog.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        lblTitoloDialog.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(lblTitoloDialog, Priority.ALWAYS);

        Label lblAsteriscoHeader = new Label("* ");
        lblAsteriscoHeader.setStyle("-fx-text-fill: #e11d48; -fx-font-weight: bold; -fx-font-size: 12px;");
        Label lblTestoObblHeader = new Label("Obbligatorio");
        lblTestoObblHeader.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");
        HBox boxObbligatorio = new HBox(lblAsteriscoHeader, lblTestoObblHeader);
        boxObbligatorio.setAlignment(Pos.CENTER_RIGHT);

        HBox headerDialog = new HBox(10, lblTitoloDialog, boxObbligatorio);
        headerDialog.setAlignment(Pos.CENTER_LEFT);
        headerDialog.setPadding(new Insets(18, 22, 14, 22));

        String stileInput = "-fx-background-color: white; -fx-border-color: #cbd5e1; "
                + "-fx-border-width: 1; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 9 12 9 12;";
        String stileErroreCampo = "-fx-text-fill: #e11d48; -fx-font-size: 11px;";

        Label lblCodTitolo = new Label("Codice Identificativo ");
        lblCodTitolo.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #1e293b;");
        Label lblCodAst = new Label("*");
        lblCodAst.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #e11d48;");
        HBox rigaLblCodice = new HBox(lblCodTitolo, lblCodAst);

        final TextField txtCodice = new TextField();
        txtCodice.setPromptText("ES. F1, LAB-S2");
        txtCodice.setStyle(stileInput);

        final Label lblErrCodice = new Label("Il codice identificativo è obbligatorio.");
        lblErrCodice.setStyle(stileErroreCampo);

        VBox boxCodice = new VBox(5, rigaLblCodice, txtCodice, lblErrCodice);

        Label lblNomeTitolo = new Label("Nome Aula ");
        lblNomeTitolo.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #1e293b;");
        Label lblNomeAst = new Label("*");
        lblNomeAst.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #e11d48;");
        HBox rigaLblNome = new HBox(lblNomeTitolo, lblNomeAst);

        final TextField txtNome = new TextField();
        txtNome.setPromptText("Es. Aula F1 - Ventre");
        txtNome.setStyle(stileInput);

        final Label lblErrNome = new Label("Il nome dell'aula è obbligatorio.");
        lblErrNome.setStyle(stileErroreCampo);

        VBox boxNome = new VBox(5, rigaLblNome, txtNome, lblErrNome);

        Label lblEdTitolo = new Label("Edificio ");
        lblEdTitolo.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #1e293b;");
        Label lblEdAst = new Label("*");
        lblEdAst.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #e11d48;");
        HBox rigaLblEdificio = new HBox(lblEdTitolo, lblEdAst);

        final TextField txtEdificio = new TextField();
        txtEdificio.setPromptText("Es. Edificio F3");
        txtEdificio.setStyle(stileInput);

        final Label lblErrEdificio = new Label("L'edificio è obbligatorio.");
        lblErrEdificio.setStyle(stileErroreCampo);
        lblErrEdificio.setWrapText(true);

        VBox boxEdificio = new VBox(5, rigaLblEdificio, txtEdificio, lblErrEdificio);
        boxEdificio.setPrefWidth(155);
        HBox.setHgrow(boxEdificio, Priority.ALWAYS);

        Label lblPianoTitolo = new Label("Piano (0 = Terra) ");
        lblPianoTitolo.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #1e293b;");
        Label lblPianoAst = new Label("*");
        lblPianoAst.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #e11d48;");
        HBox rigaLblPiano = new HBox(lblPianoTitolo, lblPianoAst);

        final TextField txtPiano = new TextField();
        txtPiano.setPromptText("0");
        txtPiano.setStyle(stileInput);

        final Label lblErrPiano = new Label("Inserire un numero intero (0 = piano terra).");
        lblErrPiano.setStyle(stileErroreCampo);
        lblErrPiano.setWrapText(true);

        VBox boxPiano = new VBox(5, rigaLblPiano, txtPiano, lblErrPiano);
        boxPiano.setPrefWidth(155);
        HBox.setHgrow(boxPiano, Priority.ALWAYS);

        Label lblCapTitolo = new Label("Capienza Max ");
        lblCapTitolo.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #1e293b;");
        Label lblCapAst = new Label("*");
        lblCapAst.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #e11d48;");
        HBox rigaLblCapienza = new HBox(lblCapTitolo, lblCapAst);

        final TextField txtCapienza = new TextField();
        txtCapienza.setPromptText("120");
        txtCapienza.setStyle(stileInput);

        final Label lblErrCapienza = new Label("La capienza deve essere un intero maggiore di zero (FI1.1d).");
        lblErrCapienza.setStyle(stileErroreCampo);
        lblErrCapienza.setWrapText(true);

        VBox boxCapienza = new VBox(5, rigaLblCapienza, txtCapienza, lblErrCapienza);
        boxCapienza.setPrefWidth(165);
        HBox.setHgrow(boxCapienza, Priority.ALWAYS);

        HBox rigaTreColonne = new HBox(12, boxEdificio, boxPiano, boxCapienza);

        VBox corpoForm = new VBox(14, boxCodice, boxNome, rigaTreColonne);
        corpoForm.setPadding(new Insets(16, 22, 18, 22));

        VBox contenitoreDialog = new VBox(headerDialog, new Separator(), corpoForm, new Separator());
        dialogo.getDialogPane().setContent(contenitoreDialog);

        final Node nodoPulsanteConferma = dialogo.getDialogPane().lookupButton(btnConfermaType);
        nodoPulsanteConferma.setDisable(true);
        nodoPulsanteConferma.setStyle(
                "-fx-background-color: #1d63dc; -fx-text-fill: white; -fx-font-weight: bold; "
                + "-fx-padding: 9 22 9 22; -fx-background-radius: 8;");

        Node nodoPulsanteAnnulla = dialogo.getDialogPane().lookupButton(btnAnnullaType);
        nodoPulsanteAnnulla.setStyle(
                "-fx-background-color: white; -fx-border-color: #cbd5e1; -fx-border-width: 1; "
                + "-fx-text-fill: #1e293b; -fx-font-weight: bold; -fx-padding: 9 20 9 20; "
                + "-fx-background-radius: 8; -fx-border-radius: 8;");

        ChangeListener<String> listenerValidazione = new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> obs, String vecchio, String nuovo) {
                String cod = txtCodice.getText().trim();
                String nom = txtNome.getText().trim();
                String ed = txtEdificio.getText().trim();
                String testoPiano = txtPiano.getText().trim();
                String testoCapienza = txtCapienza.getText().trim();

                boolean codiceOk = !cod.isEmpty();
                lblErrCodice.setText(codiceOk ? "" : "Il codice identificativo è obbligatorio.");

                boolean nomeOk = !nom.isEmpty();
                lblErrNome.setText(nomeOk ? "" : "Il nome dell'aula è obbligatorio.");

                boolean edificioOk = !ed.isEmpty();
                lblErrEdificio.setText(edificioOk ? "" : "L'edificio è obbligatorio.");

                boolean pianoOk = false;
                int piano = 0;
                if (testoPiano.isEmpty()) {
                    lblErrPiano.setText("Inserire un numero intero (0 = piano terra).");
                } else {
                    try {
                        piano = Integer.parseInt(testoPiano);
                        pianoOk = true;
                        lblErrPiano.setText("");
                    } catch (NumberFormatException ex) {
                        lblErrPiano.setText("Inserire un numero intero (0 = piano terra).");
                    }
                }

                boolean capienzaOk = false;
                int capienza = 0;
                if (testoCapienza.isEmpty()) {
                    lblErrCapienza.setText("La capienza deve essere un intero maggiore di zero (FI1.1d).");
                } else {
                    try {
                        capienza = Integer.parseInt(testoCapienza);
                        if (capienza > 0) {
                            capienzaOk = true;
                            lblErrCapienza.setText("");
                        } else {
                            lblErrCapienza.setText("La capienza deve essere un intero maggiore di zero (FI1.1d).");
                        }
                    } catch (NumberFormatException ex) {
                        lblErrCapienza.setText("La capienza deve essere un intero maggiore di zero (FI1.1d).");
                    }
                }

                if (codiceOk && nomeOk && edificioOk && pianoOk && capienzaOk) {
                    ErroriValidazione errori = Aula.verificaDati(cod, nom, ed, piano, capienza);
                    if (errori.isVuoto()) {
                        nodoPulsanteConferma.setDisable(false);
                    } else {
                        nodoPulsanteConferma.setDisable(true);
                        lblErrCodice.setText(errori.getMessaggio());
                    }
                } else {
                    nodoPulsanteConferma.setDisable(true);
                }
            }
        };

        txtCodice.textProperty().addListener(listenerValidazione);
        txtNome.textProperty().addListener(listenerValidazione);
        txtEdificio.textProperty().addListener(listenerValidazione);
        txtPiano.textProperty().addListener(listenerValidazione);
        txtCapienza.textProperty().addListener(listenerValidazione);

        final EsitoOperazione[] esitoHolder = new EsitoOperazione[1];

        nodoPulsanteConferma.addEventFilter(ActionEvent.ACTION, new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                int piano = Integer.parseInt(txtPiano.getText().trim());
                int capienza = Integer.parseInt(txtCapienza.getText().trim());
                Aula nuovaAula = new Aula(
                        txtCodice.getText().trim(),
                        txtNome.getText().trim(),
                        txtEdificio.getText().trim(),
                        piano,
                        capienza);

                try {
                    EsitoOperazione esito = servizioAule.inserisci(nuovaAula);
                    esitoHolder[0] = esito;
                    visualizzaElenco();
                    barraStato.aggiorna(esito.getEsitoSalvataggio());
                    barraStato.mostraMessaggio(esito.getMessaggio());
                } catch (ValidazioneException ex) {
                    gestoreMessaggi.mostraErrore(ex.getErrori().getMessaggio());
                    event.consume();
                } catch (OperazioneRifiutataException | ErrorePersistenzaException ex) {
                    gestoreMessaggi.mostraErrore(ex.getMessage());
                    event.consume();
                }
            }
        });

        dialogo.showAndWait();
        return esitoHolder[0];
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
        final GestoreMessaggi gestoreMessaggi = new GestoreMessaggi();

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Modifica Aula " + aula.getCodice());
        dialogo.getDialogPane().setPrefWidth(540);
        dialogo.getDialogPane().setStyle("-fx-background-color: white;");

        ButtonType btnConfermaType = new ButtonType("Conferma", ButtonData.OK_DONE);
        ButtonType btnAnnullaType = new ButtonType("Annulla", ButtonData.CANCEL_CLOSE);
        dialogo.getDialogPane().getButtonTypes().addAll(btnAnnullaType, btnConfermaType);

        Label lblTitoloDialog = new Label("Modifica Aula " + aula.getCodice());
        lblTitoloDialog.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        lblTitoloDialog.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(lblTitoloDialog, Priority.ALWAYS);

        Label lblAsteriscoHeader = new Label("* ");
        lblAsteriscoHeader.setStyle("-fx-text-fill: #e11d48; -fx-font-weight: bold; -fx-font-size: 12px;");
        Label lblTestoObblHeader = new Label("Obbligatorio");
        lblTestoObblHeader.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");
        HBox boxObbligatorio = new HBox(lblAsteriscoHeader, lblTestoObblHeader);
        boxObbligatorio.setAlignment(Pos.CENTER_RIGHT);

        HBox headerDialog = new HBox(10, lblTitoloDialog, boxObbligatorio);
        headerDialog.setAlignment(Pos.CENTER_LEFT);
        headerDialog.setPadding(new Insets(18, 22, 14, 22));

        String stileInput = "-fx-background-color: white; -fx-border-color: #cbd5e1; "
                + "-fx-border-width: 1; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 9 12 9 12;";
        String stileInputDisabilitato = "-fx-background-color: #f1f5f9; -fx-text-fill: #64748b; "
                + "-fx-border-color: #cbd5e1; -fx-border-width: 1; -fx-border-radius: 8; "
                + "-fx-background-radius: 8; -fx-padding: 9 12 9 12; -fx-opacity: 1.0;";
        String stileErroreCampo = "-fx-text-fill: #e11d48; -fx-font-size: 11px;";

        Label lblCodTitolo = new Label("Codice Identificativo ");
        lblCodTitolo.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #1e293b;");
        Label lblCodAst = new Label("*");
        lblCodAst.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #e11d48;");
        HBox rigaLblCodice = new HBox(lblCodTitolo, lblCodAst);

        final TextField txtCodice = new TextField(aula.getCodice());
        txtCodice.setEditable(false);
        txtCodice.setDisable(true);
        txtCodice.setStyle(stileInputDisabilitato);

        VBox boxCodice = new VBox(5, rigaLblCodice, txtCodice);

        Label lblNomeTitolo = new Label("Nome Aula ");
        lblNomeTitolo.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #1e293b;");
        Label lblNomeAst = new Label("*");
        lblNomeAst.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #e11d48;");
        HBox rigaLblNome = new HBox(lblNomeTitolo, lblNomeAst);

        final TextField txtNome = new TextField(aula.getNome());
        txtNome.setStyle(stileInput);

        final Label lblErrNome = new Label();
        lblErrNome.setStyle(stileErroreCampo);

        VBox boxNome = new VBox(5, rigaLblNome, txtNome, lblErrNome);

        Label lblEdTitolo = new Label("Edificio ");
        lblEdTitolo.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #1e293b;");
        Label lblEdAst = new Label("*");
        lblEdAst.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #e11d48;");
        HBox rigaLblEdificio = new HBox(lblEdTitolo, lblEdAst);

        final TextField txtEdificio = new TextField(aula.getEdificio());
        txtEdificio.setStyle(stileInput);

        final Label lblErrEdificio = new Label();
        lblErrEdificio.setStyle(stileErroreCampo);
        lblErrEdificio.setWrapText(true);

        VBox boxEdificio = new VBox(5, rigaLblEdificio, txtEdificio, lblErrEdificio);
        boxEdificio.setPrefWidth(155);
        HBox.setHgrow(boxEdificio, Priority.ALWAYS);

        Label lblPianoTitolo = new Label("Piano (0 = Terra) ");
        lblPianoTitolo.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #1e293b;");
        Label lblPianoAst = new Label("*");
        lblPianoAst.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #e11d48;");
        HBox rigaLblPiano = new HBox(lblPianoTitolo, lblPianoAst);

        final TextField txtPiano = new TextField(String.valueOf(aula.getPiano()));
        txtPiano.setStyle(stileInput);

        final Label lblErrPiano = new Label();
        lblErrPiano.setStyle(stileErroreCampo);
        lblErrPiano.setWrapText(true);

        VBox boxPiano = new VBox(5, rigaLblPiano, txtPiano, lblErrPiano);
        boxPiano.setPrefWidth(155);
        HBox.setHgrow(boxPiano, Priority.ALWAYS);

        Label lblCapTitolo = new Label("Capienza Max ");
        lblCapTitolo.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #1e293b;");
        Label lblCapAst = new Label("*");
        lblCapAst.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #e11d48;");
        HBox rigaLblCapienza = new HBox(lblCapTitolo, lblCapAst);

        final TextField txtCapienza = new TextField(String.valueOf(aula.getCapienza()));
        txtCapienza.setStyle(stileInput);

        final Label lblErrCapienza = new Label();
        lblErrCapienza.setStyle(stileErroreCampo);
        lblErrCapienza.setWrapText(true);

        VBox boxCapienza = new VBox(5, rigaLblCapienza, txtCapienza, lblErrCapienza);
        boxCapienza.setPrefWidth(165);
        HBox.setHgrow(boxCapienza, Priority.ALWAYS);

        HBox rigaTreColonne = new HBox(12, boxEdificio, boxPiano, boxCapienza);

        VBox corpoForm = new VBox(14, boxCodice, boxNome, rigaTreColonne);
        corpoForm.setPadding(new Insets(16, 22, 18, 22));

        VBox contenitoreDialog = new VBox(headerDialog, new Separator(), corpoForm, new Separator());
        dialogo.getDialogPane().setContent(contenitoreDialog);

        final Node nodoPulsanteConferma = dialogo.getDialogPane().lookupButton(btnConfermaType);
        nodoPulsanteConferma.setStyle(
                "-fx-background-color: #1d63dc; -fx-text-fill: white; -fx-font-weight: bold; "
                + "-fx-padding: 9 22 9 22; -fx-background-radius: 8;");

        Node nodoPulsanteAnnulla = dialogo.getDialogPane().lookupButton(btnAnnullaType);
        nodoPulsanteAnnulla.setStyle(
                "-fx-background-color: white; -fx-border-color: #cbd5e1; -fx-border-width: 1; "
                + "-fx-text-fill: #1e293b; -fx-font-weight: bold; -fx-padding: 9 20 9 20; "
                + "-fx-background-radius: 8; -fx-border-radius: 8;");

        ChangeListener<String> listenerValidazione = new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> obs, String vecchio, String nuovo) {
                String nom = txtNome.getText().trim();
                String ed = txtEdificio.getText().trim();
                String testoPiano = txtPiano.getText().trim();
                String testoCapienza = txtCapienza.getText().trim();

                boolean nomeOk = !nom.isEmpty();
                lblErrNome.setText(nomeOk ? "" : "Il nome dell'aula è obbligatorio.");

                boolean edificioOk = !ed.isEmpty();
                lblErrEdificio.setText(edificioOk ? "" : "L'edificio è obbligatorio.");

                boolean pianoOk = false;
                int piano = 0;
                if (testoPiano.isEmpty()) {
                    lblErrPiano.setText("Inserire un numero intero (0 = piano terra).");
                } else {
                    try {
                        piano = Integer.parseInt(testoPiano);
                        pianoOk = true;
                        lblErrPiano.setText("");
                    } catch (NumberFormatException ex) {
                        lblErrPiano.setText("Inserire un numero intero (0 = piano terra).");
                    }
                }

                boolean capienzaOk = false;
                int capienza = 0;
                if (testoCapienza.isEmpty()) {
                    lblErrCapienza.setText("La capienza deve essere un intero maggiore di zero (FI1.1d).");
                } else {
                    try {
                        capienza = Integer.parseInt(testoCapienza);
                        if (capienza > 0) {
                            capienzaOk = true;
                            lblErrCapienza.setText("");
                        } else {
                            lblErrCapienza.setText("La capienza deve essere un intero maggiore di zero (FI1.1d).");
                        }
                    } catch (NumberFormatException ex) {
                        lblErrCapienza.setText("La capienza deve essere un intero maggiore di zero (FI1.1d).");
                    }
                }

                if (nomeOk && edificioOk && pianoOk && capienzaOk) {
                    ErroriValidazione errori = Aula.verificaDati(aula.getCodice(), nom, ed, piano, capienza);
                    if (errori.isVuoto()) {
                        nodoPulsanteConferma.setDisable(false);
                    } else {
                        nodoPulsanteConferma.setDisable(true);
                        lblErrNome.setText(errori.getMessaggio());
                    }
                } else {
                    nodoPulsanteConferma.setDisable(true);
                }
            }
        };

        txtNome.textProperty().addListener(listenerValidazione);
        txtEdificio.textProperty().addListener(listenerValidazione);
        txtPiano.textProperty().addListener(listenerValidazione);
        txtCapienza.textProperty().addListener(listenerValidazione);

        final EsitoOperazione[] esitoHolder = new EsitoOperazione[1];

        nodoPulsanteConferma.addEventFilter(ActionEvent.ACTION, new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                int nuovoPiano = Integer.parseInt(txtPiano.getText().trim());
                int nuovaCapienza = Integer.parseInt(txtCapienza.getText().trim());

                if (servizioAule.richiedeConfermaRiduzioneCapienza(aula, nuovaCapienza)) {
                    FinestraConferma conferma = new FinestraConferma(
                            "La riduzione della capienza da " + aula.getCapienza() + " a " + nuovaCapienza
                            + " posti riguarda un'aula con prenotazioni future.\n"
                            + "I docenti interessati verranno avvisati via e-mail. Confermare la modifica?");
                    if (!conferma.mostra()) {
                        event.consume();
                        return;
                    }
                }

                Aula aulaAggiornata = new Aula(
                        aula.getCodice(),
                        txtNome.getText().trim(),
                        txtEdificio.getText().trim(),
                        nuovoPiano,
                        nuovaCapienza);

                try {
                    EsitoOperazione esito = servizioAule.modifica(aulaAggiornata);
                    esitoHolder[0] = esito;
                    visualizzaElenco();
                    barraStato.aggiorna(esito.getEsitoSalvataggio());
                    barraStato.mostraMessaggio(esito.getMessaggio());

                    if (esito.getEsitoNotifica() != null) {
                        if (esito.getEsitoNotifica().isRiuscita()) {
                            gestoreMessaggi.mostraSuccesso(esito.getEsitoNotifica().getMessaggio());
                        } else {
                            gestoreMessaggi.mostraInformazione(esito.getEsitoNotifica().getMessaggio());
                        }
                    }
                } catch (ValidazioneException ex) {
                    gestoreMessaggi.mostraErrore(ex.getErrori().getMessaggio());
                    event.consume();
                } catch (OperazioneRifiutataException | ErrorePersistenzaException ex) {
                    gestoreMessaggi.mostraErrore(ex.getMessage());
                    event.consume();
                }
            }
        });

        dialogo.showAndWait();
        return esitoHolder[0];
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

        ButtonType btnEliminaType = new ButtonType("Elimina Aula", ButtonData.OK_DONE);
        ButtonType btnAnnullaType = new ButtonType("Annulla", ButtonData.CANCEL_CLOSE);
        dialogo.getDialogPane().getButtonTypes().addAll(btnAnnullaType, btnEliminaType);

        Label lblTitoloDialog = new Label("Conferma Eliminazione Aula");
        lblTitoloDialog.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        HBox headerDialog = new HBox(lblTitoloDialog);
        headerDialog.setAlignment(Pos.CENTER_LEFT);
        headerDialog.setPadding(new Insets(18, 22, 14, 22));

        Label lblParte1 = new Label("Sei sicuro di voler eliminare l'aula ");
        lblParte1.setStyle("-fx-font-size: 14px; -fx-text-fill: #334155;");
        Label lblParteAula = new Label(aula.getCodice() + " - " + aula.getNome());
        lblParteAula.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
        HBox rigaDomanda1 = new HBox(lblParte1, lblParteAula);

        Label lblParteEdificio = new Label("(" + aula.getEdificio() + ")?");
        lblParteEdificio.setStyle("-fx-font-size: 14px; -fx-text-fill: #334155;");

        VBox boxDomanda = new VBox(2, rigaDomanda1, lblParteEdificio);

        Label lblBullet1 = new Label("• Prenotazioni future che verranno eliminate: ");
        lblBullet1.setStyle("-fx-font-size: 13px; -fx-text-fill: #881337;");
        Label lblConteggio = new Label(String.valueOf(prenotazioniFuture));
        lblConteggio.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #881337;");
        HBox rigaBullet1 = new HBox(lblBullet1, lblConteggio);

        Label lblBullet2 = new Label("• Le eventuali prenotazioni passate resteranno conservate nello storico.");
        lblBullet2.setStyle("-fx-font-size: 13px; -fx-text-fill: #881337;");
        lblBullet2.setWrapText(true);

        VBox boxAvviso = new VBox(8, rigaBullet1, lblBullet2);
        boxAvviso.setPadding(new Insets(14, 16, 14, 16));
        boxAvviso.setStyle(
                "-fx-background-color: #fef2f2; -fx-border-color: #fecaca; "
                + "-fx-border-width: 1; -fx-background-radius: 10; -fx-border-radius: 10;");

        VBox corpoDialog = new VBox(16, boxDomanda, boxAvviso);
        corpoDialog.setPadding(new Insets(18, 22, 20, 22));

        VBox contenitoreDialog = new VBox(headerDialog, new Separator(), corpoDialog, new Separator());
        dialogo.getDialogPane().setContent(contenitoreDialog);

        Node nodoPulsanteElimina = dialogo.getDialogPane().lookupButton(btnEliminaType);
        nodoPulsanteElimina.setStyle(
                "-fx-background-color: #e11d48; -fx-text-fill: white; -fx-font-weight: bold; "
                + "-fx-padding: 9 20 9 20; -fx-background-radius: 8;");

        Node nodoPulsanteAnnulla = dialogo.getDialogPane().lookupButton(btnAnnullaType);
        nodoPulsanteAnnulla.setStyle(
                "-fx-background-color: white; -fx-border-color: #cbd5e1; -fx-border-width: 1; "
                + "-fx-text-fill: #1e293b; -fx-font-weight: bold; -fx-padding: 9 20 9 20; "
                + "-fx-background-radius: 8; -fx-border-radius: 8;");

        Optional<ButtonType> scelta = dialogo.showAndWait();
        if (!scelta.isPresent() || scelta.get() != btnEliminaType) {
            return null;
        }

        try {
            EsitoOperazione esito = servizioAule.elimina(aula);
            visualizzaElenco();
            barraStato.aggiorna(esito.getEsitoSalvataggio());
            barraStato.mostraMessaggio(esito.getMessaggio());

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
        if (risultati.isEmpty()) {
            if (servizioAule.elenco().isEmpty()) {
                lblTabellaVuota.setText("Nessuna aula presente in archivio.");
            } else {
                lblTabellaVuota.setText("Nessuna aula corrispondente ai criteri di ricerca.");
            }
        }
        tabellaAule.getSelectionModel().clearSelection();
        aulaSelezionata = null;
        btnModifica.setDisable(true);
        btnElimina.setDisable(true);
        tabellaAule.setItems(FXCollections.observableArrayList(risultati));
        return risultati;
    }
}