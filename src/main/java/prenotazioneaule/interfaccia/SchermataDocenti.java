/**
 * @file SchermataDocenti.java
 * @brief Definizione della classe SchermataDocenti.
 *
 * Modella la schermata dedicata alla consultazione, ricerca e gestione
 * dell'anagrafica dei docenti, delegando le operazioni a ServizioDocenti
 * e aggiornando la vista e la barra di stato.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.interfaccia;

import java.util.List;
import java.util.function.Function;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.util.Callback;
import prenotazioneaule.logica.EsitoOperazione;
import prenotazioneaule.logica.OperazioneRifiutataException;
import prenotazioneaule.logica.ServizioDocenti;
import prenotazioneaule.logica.ValidazioneException;
import prenotazioneaule.modello.CriteriRicercaDocente;
import prenotazioneaule.modello.Docente;
import prenotazioneaule.modello.ErroriValidazione;
import prenotazioneaule.persistenza.ErrorePersistenzaException;

/**
 * @brief Pannello di consultazione e gestione dell'anagrafica docenti.
 *
 * Non contiene regole applicative: delega ogni operazione a ServizioDocenti,
 * richiede conferma all'utente per l'eliminazione tramite FinestraConferma,
 * mostra i messaggi tramite GestoreMessaggi e aggiorna BarraStato.
 * In fase di modifica il campo e-mail è mantenuto in sola lettura.
 *
 * @see ServizioDocenti
 * @see BarraStato
 * @see FinestraConferma
 * @see GestoreMessaggi
 */
public class SchermataDocenti extends VBox {

    // Stili delle finestre di inserimento, modifica ed eliminazione
    private static final String STILE_DIALOGO = "-fx-background-color: white; -fx-padding: 0;";
    private static final String STILE_TITOLO_DIALOGO = "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0f172a;";
    private static final String STILE_INTESTAZIONE = "-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-width: 0 0 1 0;";
    private static final String STILE_PIEDE = "-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-width: 1 0 0 0;";
    private static final String STILE_INPUT = "-fx-background-color: white; -fx-border-color: #cbd5e1; "
            + "-fx-border-radius: 10; -fx-background-radius: 10; "
            + "-fx-padding: 10 14 10 14; -fx-font-size: 14px; -fx-text-fill: #0f172a;";
    private static final String STILE_INPUT_DISABILITATO = "-fx-background-color: #f1f5f9; -fx-border-color: #cbd5e1; "
            + "-fx-border-radius: 10; -fx-background-radius: 10; "
            + "-fx-padding: 10 14 10 14; -fx-font-size: 14px; -fx-text-fill: #64748b;";
    private static final String STILE_ERRORE = "-fx-text-fill: #e11d48; -fx-font-size: 12px;";
    private static final String STILE_ANNULLA = "-fx-background-color: white; -fx-border-color: #cbd5e1; "
            + "-fx-border-radius: 10; -fx-background-radius: 10; "
            + "-fx-padding: 9 20 9 20; -fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #334155;";
    private static final String STILE_CONFERMA = "-fx-background-color: #1d63dc; -fx-text-fill: white; "
            + "-fx-background-radius: 10; -fx-padding: 10 24 10 24; -fx-font-weight: bold; -fx-font-size: 13px;";
    private static final String STILE_CONFERMA_DISABILITATO = "-fx-background-color: #93c5fd; -fx-text-fill: white; "
            + "-fx-background-radius: 10; -fx-padding: 10 24 10 24; -fx-font-weight: bold; -fx-font-size: 13px;";

    // Un testo valido contiene almeno una lettera o una cifra (non solo simboli o punteggiatura)
    private static final String TESTO_VALIDO = ".*[\\p{L}\\p{N}].*";
    private static final String ERR_TESTO = "Inserire almeno una lettera o una cifra.";

    private ServizioDocenti servizioDocenti;
    private BarraStato barraStato;
    private Docente docenteSelezionato;

    private final TextField campoRicercaCognome;
    private final TextField campoRicercaEmail;
    private final TableView<Docente> tabellaDocenti;
    private final Label etichettaTabellaVuota;
    private final Button pulsanteModifica;
    private final Button pulsanteElimina;
    private final GestoreMessaggi gestoreMessaggi;

    /**
     * @brief Costruttore della schermata docenti con il servizio e la barra di stato.
     *
     * Associa alla schermata il servizio applicativo per la gestione dei docenti
     * e la barra di stato su cui mostrare gli aggiornamenti delle operazioni.
     *
     * @param[in] servizioDocenti Servizio applicativo per le operazioni sui docenti.
     * @param[in] barraStato Barra di stato da aggiornare dopo le operazioni.
     * @pre `servizioDocenti != null && barraStato != null`.
     * @post La schermata è inizializzata con il servizio dei docenti e la barra
     *       di stato associati.
     */
    public SchermataDocenti(ServizioDocenti servizioDocenti, BarraStato barraStato) {
        this.servizioDocenti = servizioDocenti;
        this.barraStato = barraStato;
        this.docenteSelezionato = null;
        this.gestoreMessaggi = new GestoreMessaggi();
        setSpacing(16);
        setPadding(new Insets(24));

        // Intestazione con titolo e pulsanti azione
        Label titoloPagina = new Label("Gestione Docenti");
        titoloPagina.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        titoloPagina.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(titoloPagina, Priority.ALWAYS);
        Button pulsanteNuovo = new Button("+ Nuovo docente");
        pulsanteNuovo.setStyle("-fx-background-color: #1d63dc; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-padding: 8 16 8 16; -fx-background-radius: 8;");
        pulsanteModifica = new Button("Modifica");
        pulsanteModifica.setStyle("-fx-padding: 8 16 8 16; -fx-background-radius: 8;");
        pulsanteModifica.setDisable(true);
        pulsanteElimina = new Button("Elimina");
        pulsanteElimina.setStyle("-fx-text-fill: red; -fx-padding: 8 16 8 16; -fx-background-radius: 8;");
        pulsanteElimina.setDisable(true);
        HBox intestazione = new HBox(10, titoloPagina, pulsanteNuovo, pulsanteModifica, pulsanteElimina);
        intestazione.setAlignment(Pos.CENTER_LEFT);

        // Barra di ricerca per cognome ed e-mail con autocompletamento (IU1.3b)
        campoRicercaCognome = new TextField();
        campoRicercaCognome.setPromptText("Digita cognome (es. Ritrovato)...");
        campoRicercaEmail = new TextField();
        campoRicercaEmail.setPromptText("Digita e-mail (es. pritrovato@unisa.it)...");
        Label lblCognome = new Label("Cognome Docente");
        lblCognome.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #334155;");
        Label lblEmail = new Label("E-mail Istituzionale");
        lblEmail.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #334155;");
        VBox boxFiltroCognome = new VBox(4, lblCognome, campoRicercaCognome);
        HBox.setHgrow(boxFiltroCognome, Priority.ALWAYS);
        VBox boxFiltroEmail = new VBox(4, lblEmail, campoRicercaEmail);
        HBox.setHgrow(boxFiltroEmail, Priority.ALWAYS);

        ContextMenu suggerimentiCognome = new ContextMenu();
        campoRicercaCognome.textProperty().addListener((obs, vecchio, nuovo) -> {
            if (nuovo == null || nuovo.trim().isEmpty()) {
                suggerimentiCognome.hide();
                return;
            }
            suggerimentiCognome.getItems().clear();
            for (Docente d : servizioDocenti.elenco()) {
                if (d.getCognome().toLowerCase().contains(nuovo.trim().toLowerCase())) {
                    MenuItem voce = new MenuItem(d.getCognome() + " " + d.getNome() + " (" + d.getEmail() + ")");
                    voce.setOnAction(e -> {
                        campoRicercaCognome.setText(d.getCognome());
                        campoRicercaCognome.positionCaret(d.getCognome().length());
                        suggerimentiCognome.hide();
                    });
                    suggerimentiCognome.getItems().add(voce);
                }
            }
            if (!suggerimentiCognome.getItems().isEmpty() && campoRicercaCognome.isFocused()) {
                suggerimentiCognome.show(campoRicercaCognome, Side.BOTTOM, 0, 2);
            } else {
                suggerimentiCognome.hide();
            }
        });
        ContextMenu suggerimentiEmail = new ContextMenu();
        campoRicercaEmail.textProperty().addListener((obs, vecchio, nuovo) -> {
            if (nuovo == null || nuovo.trim().isEmpty()) {
                suggerimentiEmail.hide();
                return;
            }
            suggerimentiEmail.getItems().clear();
            for (Docente d : servizioDocenti.elenco()) {
                if (d.getEmail().toLowerCase().contains(nuovo.trim().toLowerCase())) {
                    MenuItem voce = new MenuItem(d.getCognome() + " " + d.getNome() + " (" + d.getEmail() + ")");
                    voce.setOnAction(e -> {
                        campoRicercaEmail.setText(d.getEmail());
                        campoRicercaEmail.positionCaret(d.getEmail().length());
                        suggerimentiEmail.hide();
                    });
                    suggerimentiEmail.getItems().add(voce);
                }
            }
            if (!suggerimentiEmail.getItems().isEmpty() && campoRicercaEmail.isFocused()) {
                suggerimentiEmail.show(campoRicercaEmail, Side.BOTTOM, 0, 2);
            } else {
                suggerimentiEmail.hide();
            }
        });

        Button pulsanteCerca = new Button("Cerca");
        pulsanteCerca.setPrefWidth(150);
        pulsanteCerca.setStyle("-fx-background-color: #0f172a; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-padding: 8 18 8 18; -fx-background-radius: 6;");
        // Un campo vuoto non partecipa alla ricerca (null)
        pulsanteCerca.setOnAction(e -> {
            String cognome = campoRicercaCognome.getText().trim();
            String email = campoRicercaEmail.getText().trim();
            cercaDocenti(new CriteriRicercaDocente(cognome.isEmpty() ? null : cognome, email.isEmpty() ? null : email));
        });
        Button pulsanteAzzera = new Button("Azzera Filtri");
        pulsanteAzzera.setStyle("-fx-padding: 8 14 8 14; -fx-background-radius: 6;");
        pulsanteAzzera.setOnAction(e -> {
            campoRicercaCognome.clear();
            campoRicercaEmail.clear();
            visualizzaElenco();
        });
        HBox barraRicerca = new HBox(12, boxFiltroCognome, boxFiltroEmail, pulsanteCerca, pulsanteAzzera);
        barraRicerca.setAlignment(Pos.BOTTOM_LEFT);
        barraRicerca.setPadding(new Insets(14));
        barraRicerca.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0; "
                + "-fx-border-width: 1; -fx-background-radius: 10; -fx-border-radius: 10;");

        // Tabella dei docenti (FI2.4, IU1.3a)
        tabellaDocenti = new TableView<>();
        etichettaTabellaVuota = new Label("Nessun docente presente in archivio.");
        tabellaDocenti.setPlaceholder(etichettaTabellaVuota);
        tabellaDocenti.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        // Stessa grafica dell'elenco in SchermataPrenotazioni: bordo arrotondato e celle con stile dedicato
        tabellaDocenti.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0; "
                + "-fx-border-radius: 16; -fx-background-radius: 16; -fx-padding: 4;");
        final Function<String, Callback<TableColumn<Docente, String>, TableCell<Docente, String>>> celleTesto =
                stile -> colonna -> new TableCell<Docente, String>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(empty ? null : item);
                        setStyle(stile);
                        setAlignment(Pos.CENTER_LEFT);
                    }
                };
        // Colonna "SEL.": pallino che segue la riga selezionata
        TableColumn<Docente, Void> colSel = new TableColumn<>("SEL.");
        colSel.setMinWidth(55);
        colSel.setMaxWidth(55);
        colSel.setSortable(false);
        colSel.setCellFactory(colonna -> new TableCell<Docente, Void>() {
            private final RadioButton radio = new RadioButton();
            {
                radio.setOnAction(e -> tabellaDocenti.getSelectionModel().select(getIndex()));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    radio.setSelected(getIndex() == tabellaDocenti.getSelectionModel().getSelectedIndex());
                    setGraphic(radio);
                    setAlignment(Pos.CENTER);
                }
            }
        });
        TableColumn<Docente, String> colCognome = new TableColumn<>("COGNOME");
        colCognome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCognome()));
        colCognome.setCellFactory(celleTesto.apply("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #1e293b;"));
        TableColumn<Docente, String> colNome = new TableColumn<>("NOME");
        colNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNome()));
        colNome.setCellFactory(celleTesto.apply("-fx-font-size: 12px; -fx-font-weight: 500; -fx-text-fill: #1e293b;"));
        TableColumn<Docente, String> colEmail = new TableColumn<>("E-MAIL ISTITUZIONALE (IDENTIFICATIVO UNIVOCO)");
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        colEmail.setMinWidth(330); // l'intestazione lunga resta leggibile per intero
        colEmail.setCellFactory(celleTesto.apply("-fx-font-family: 'monospace'; -fx-font-size: 12px;"));
        tabellaDocenti.getColumns().addAll(colSel, colCognome, colNome, colEmail);
        // Intestazioni piccole e grigie, come nell'elenco prenotazioni
        for (TableColumn<Docente, ?> colonna : tabellaDocenti.getColumns()) {
            Label intestazioneColonna = new Label(colonna.getText());
            intestazioneColonna.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #64748b;");
            colonna.setText(null);
            colonna.setGraphic(intestazioneColonna);
        }
        VBox.setVgrow(tabellaDocenti, Priority.ALWAYS);

        // Modifica ed Elimina attivi solo con un docente selezionato (IU1.3d, IU4.1)
        tabellaDocenti.getSelectionModel().selectedItemProperty().addListener((obs, vecchio, nuovo) -> {
            docenteSelezionato = nuovo;
            pulsanteModifica.setDisable(nuovo == null);
            pulsanteElimina.setDisable(nuovo == null);
            tabellaDocenti.refresh();
        });

        // "+ Nuovo docente": modulo di inserimento (UC7)
        pulsanteNuovo.setOnAction(e -> {
            Dialog<ButtonType> dialogo = new Dialog<>();
            dialogo.setTitle("Inserisci Nuovo Docente");
            dialogo.getDialogPane().setPrefWidth(480);
            dialogo.getDialogPane().setPadding(Insets.EMPTY);
            dialogo.getDialogPane().setStyle(STILE_DIALOGO);
            // Pulsante di chiusura nascosto: permette di chiudere la finestra con la X
            dialogo.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
            dialogo.getDialogPane().lookupButton(ButtonType.CLOSE).setVisible(false);
            dialogo.getDialogPane().lookupButton(ButtonType.CLOSE).setManaged(false);

            Label lblTitolo = new Label("Inserisci Nuovo Docente");
            lblTitolo.setStyle(STILE_TITOLO_DIALOGO);
            Region spazio = new Region();
            HBox.setHgrow(spazio, Priority.ALWAYS);
            Text astIntestazione = new Text("* ");
            astIntestazione.setStyle("-fx-fill: #e11d48; -fx-font-weight: bold; -fx-font-size: 12px;");
            Text txtIntestazione = new Text("Obbligatorio");
            txtIntestazione.setStyle("-fx-fill: #64748b; -fx-font-size: 12px;");
            HBox intestazioneDialogo = new HBox(lblTitolo, spazio, new TextFlow(astIntestazione, txtIntestazione));
            intestazioneDialogo.setAlignment(Pos.CENTER_LEFT);
            intestazioneDialogo.setPadding(new Insets(18, 24, 16, 24));
            intestazioneDialogo.setStyle(STILE_INTESTAZIONE);

            TextField campoNome = new TextField();
            campoNome.setPromptText("Es. Mario");
            TextField campoCognome = new TextField();
            campoCognome.setPromptText("Es. Rossi");
            TextField campoEmail = new TextField();
            campoEmail.setPromptText("nome@unisa.it");
            // Ogni campo: etichetta con asterisco rosso, casella di testo e messaggio di errore,
            // nascosto finche' il valore scritto non e' valido (per i campi vuoti basta l'asterisco)
            String[] titoli = {"Nome ", "Cognome ", "E-mail Istituzionale (@unisa.it) "};
            TextField[] campi = {campoNome, campoCognome, campoEmail};
            Label[] errori = new Label[campi.length];
            VBox corpo = new VBox(16);
            for (int i = 0; i < campi.length; i++) {
                Text titolo = new Text(titoli[i]);
                titolo.setStyle("-fx-fill: #1e293b; -fx-font-weight: bold; -fx-font-size: 13px;");
                Text asterisco = new Text("*");
                asterisco.setStyle("-fx-fill: #e11d48; -fx-font-weight: bold; -fx-font-size: 13px;");
                campi[i].setStyle(STILE_INPUT);
                errori[i] = new Label();
                errori[i].setStyle(STILE_ERRORE);
                errori[i].setVisible(false);
                errori[i].setManaged(false);
                corpo.getChildren().add(new VBox(6, new TextFlow(titolo, asterisco), campi[i], errori[i]));
            }
            corpo.setPadding(new Insets(20, 24, 24, 24));
            corpo.setStyle("-fx-background-color: white;");

            Button btnAnnulla = new Button("Annulla");
            btnAnnulla.setStyle(STILE_ANNULLA);
            btnAnnulla.setOnAction(ev -> dialogo.close());
            Button btnConferma = new Button("Conferma");
            btnConferma.setDisable(true);
            btnConferma.setStyle(STILE_CONFERMA_DISABILITATO);
            HBox piede = new HBox(12, btnAnnulla, btnConferma);
            piede.setAlignment(Pos.CENTER_RIGHT);
            piede.setPadding(new Insets(16, 24, 18, 24));
            piede.setStyle(STILE_PIEDE);
            dialogo.getDialogPane().setContent(new VBox(intestazioneDialogo, corpo, piede));

            // Validazione a ogni modifica: l'errore compare solo sotto il campo non valido (IU2.5, IU3.1)
            ChangeListener<String> validazione = (obs, vecchio, nuovo) -> {
                String n = campoNome.getText().trim();
                String c = campoCognome.getText().trim();
                String em = campoEmail.getText().trim();
                // Controlli del modello (Docente.verificaDati), messaggio sotto il proprio campo
                ErroriValidazione err = Docente.verificaDati(em, n, c);
                String[] messaggi = {err.getMessaggio(Docente.CAMPO_NOME), err.getMessaggio(Docente.CAMPO_COGNOME),
                        err.getMessaggio(Docente.CAMPO_EMAIL)};
                // Prima dell'@ ci deve essere almeno una lettera o una cifra
                if (messaggi[2] == null && !em.substring(0, Math.max(em.indexOf('@'), 0)).matches(TESTO_VALIDO)) {
                    messaggi[2] = "L'e-mail deve avere almeno una lettera o una cifra prima di @.";
                }
                // Nome e cognome scritti con soli simboli
                if (messaggi[0] == null && !n.matches(TESTO_VALIDO)) {
                    messaggi[0] = ERR_TESTO;
                }
                if (messaggi[1] == null && !c.matches(TESTO_VALIDO)) {
                    messaggi[1] = ERR_TESTO;
                }
                boolean valido = true;
                for (int i = 0; i < errori.length; i++) {
                    valido = valido && messaggi[i] == null;
                    // Un campo vuoto non mostra messaggi: basta l'asterisco
                    String testo = campi[i].getText().trim().isEmpty() ? null : messaggi[i];
                    errori[i].setText(testo == null ? "" : testo);
                    errori[i].setVisible(testo != null);
                    errori[i].setManaged(testo != null);
                }
                btnConferma.setDisable(!valido);
                btnConferma.setStyle(valido ? STILE_CONFERMA : STILE_CONFERMA_DISABILITATO);
                // La finestra si adatta all'altezza dei messaggi di errore
                Platform.runLater(() -> dialogo.getDialogPane().getScene().getWindow().sizeToScene());
            };
            for (TextField campo : campi) {
                campo.textProperty().addListener(validazione);
            }
            // La finestra si chiude solo se il docente è stato registrato
            btnConferma.setOnAction(ev -> {
                if (inserisciDocente(new Docente(campoEmail.getText().trim(), campoNome.getText().trim(),
                        campoCognome.getText().trim())) != null) {
                    dialogo.close();
                }
            });
            dialogo.showAndWait();
        });

        // "Modifica": modulo con e-mail in sola lettura (UC8, FI2.2)
        pulsanteModifica.setOnAction(e -> {
            if (docenteSelezionato == null) {
                return;
            }
            Docente daModificare = docenteSelezionato;
            String titoloModale = "Modifica Docente - " + daModificare.getCognome() + " " + daModificare.getNome();
            Dialog<ButtonType> dialogo = new Dialog<>();
            dialogo.setTitle(titoloModale);
            dialogo.getDialogPane().setPrefWidth(480);
            dialogo.getDialogPane().setPadding(Insets.EMPTY);
            dialogo.getDialogPane().setStyle(STILE_DIALOGO);
            dialogo.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
            dialogo.getDialogPane().lookupButton(ButtonType.CLOSE).setVisible(false);
            dialogo.getDialogPane().lookupButton(ButtonType.CLOSE).setManaged(false);

            Label lblTitolo = new Label(titoloModale);
            lblTitolo.setStyle(STILE_TITOLO_DIALOGO);
            Region spazio = new Region();
            HBox.setHgrow(spazio, Priority.ALWAYS);
            Text astIntestazione = new Text("* ");
            astIntestazione.setStyle("-fx-fill: #e11d48; -fx-font-weight: bold; -fx-font-size: 12px;");
            Text txtIntestazione = new Text("Obbligatorio");
            txtIntestazione.setStyle("-fx-fill: #64748b; -fx-font-size: 12px;");
            HBox intestazioneDialogo = new HBox(lblTitolo, spazio, new TextFlow(astIntestazione, txtIntestazione));
            intestazioneDialogo.setAlignment(Pos.CENTER_LEFT);
            intestazioneDialogo.setPadding(new Insets(18, 24, 16, 24));
            intestazioneDialogo.setStyle(STILE_INTESTAZIONE);

            TextField campoNome = new TextField(daModificare.getNome());
            TextField campoCognome = new TextField(daModificare.getCognome());
            TextField campoEmail = new TextField(daModificare.getEmail());
            campoEmail.setEditable(false);
            campoEmail.setFocusTraversable(false);
            // Sotto l'e-mail c'è una nota (per i campi vuoti basta l'asterisco rosso)
            Label notaEmail = new Label("L'e-mail istituzionale non è modificabile dopo la registrazione.");
            notaEmail.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");

            String[] titoli = {"Nome ", "Cognome ", "E-mail Istituzionale (@unisa.it) "};
            TextField[] campi = {campoNome, campoCognome, campoEmail};
            // Sotto nome e cognome: messaggio di errore nascosto; sotto l'e-mail: la nota
            Label[] sottoCampo = {new Label(), new Label(), notaEmail};
            VBox corpo = new VBox(16);
            for (int i = 0; i < campi.length; i++) {
                Text titolo = new Text(titoli[i]);
                titolo.setStyle("-fx-fill: #1e293b; -fx-font-weight: bold; -fx-font-size: 13px;");
                Text asterisco = new Text("*");
                asterisco.setStyle("-fx-fill: #e11d48; -fx-font-weight: bold; -fx-font-size: 13px;");
                campi[i].setStyle(campi[i] == campoEmail ? STILE_INPUT_DISABILITATO : STILE_INPUT);
                if (i < 2) {
                    sottoCampo[i].setStyle(STILE_ERRORE);
                    sottoCampo[i].setVisible(false);
                    sottoCampo[i].setManaged(false);
                }
                corpo.getChildren().add(new VBox(6, new TextFlow(titolo, asterisco), campi[i], sottoCampo[i]));
            }
            corpo.setPadding(new Insets(20, 24, 24, 24));
            corpo.setStyle("-fx-background-color: white;");

            Button btnAnnulla = new Button("Annulla");
            btnAnnulla.setStyle(STILE_ANNULLA);
            btnAnnulla.setOnAction(ev -> dialogo.close());
            Button btnConferma = new Button("Conferma");
            btnConferma.setStyle(STILE_CONFERMA);
            HBox piede = new HBox(12, btnAnnulla, btnConferma);
            piede.setAlignment(Pos.CENTER_RIGHT);
            piede.setPadding(new Insets(16, 24, 18, 24));
            piede.setStyle(STILE_PIEDE);
            dialogo.getDialogPane().setContent(new VBox(intestazioneDialogo, corpo, piede));

            ChangeListener<String> validazione = (obs, vecchio, nuovo) -> {
                String n = campoNome.getText().trim();
                String c = campoCognome.getText().trim();
                // L'e-mail non e' modificabile: si controllano nome e cognome (Docente.verificaDati)
                ErroriValidazione err = Docente.verificaDati(daModificare.getEmail(), n, c);
                String[] messaggi = {err.getMessaggio(Docente.CAMPO_NOME), err.getMessaggio(Docente.CAMPO_COGNOME)};
                // Nome e cognome scritti con soli simboli
                if (messaggi[0] == null && !n.matches(TESTO_VALIDO)) {
                    messaggi[0] = ERR_TESTO;
                }
                if (messaggi[1] == null && !c.matches(TESTO_VALIDO)) {
                    messaggi[1] = ERR_TESTO;
                }
                boolean valido = err.isVuoto() && messaggi[0] == null && messaggi[1] == null;
                for (int i = 0; i < 2; i++) {
                    // Un campo vuoto non mostra messaggi: basta l'asterisco
                    String testo = campi[i].getText().trim().isEmpty() ? null : messaggi[i];
                    sottoCampo[i].setText(testo == null ? "" : testo);
                    sottoCampo[i].setVisible(testo != null);
                    sottoCampo[i].setManaged(testo != null);
                }
                btnConferma.setDisable(!valido);
                btnConferma.setStyle(valido ? STILE_CONFERMA : STILE_CONFERMA_DISABILITATO);
                // La finestra si adatta all'altezza dei messaggi di errore
                Platform.runLater(() -> dialogo.getDialogPane().getScene().getWindow().sizeToScene());
            };
            campoNome.textProperty().addListener(validazione);
            campoCognome.textProperty().addListener(validazione);
            // L'e-mail resta quella registrata: cambiano solo nome e cognome
            btnConferma.setOnAction(ev -> {
                if (modificaDocente(new Docente(daModificare.getEmail(), campoNome.getText().trim(),
                        campoCognome.getText().trim())) != null) {
                    dialogo.close();
                }
            });
            dialogo.showAndWait();
        });

        pulsanteElimina.setOnAction(e -> {
            if (docenteSelezionato != null) {
                eliminaDocente(docenteSelezionato);
            }
        });

        getChildren().addAll(intestazione, barraRicerca, tabellaDocenti);
        visualizzaElenco();
    }

    /**
     * @brief Visualizza l'elenco aggiornato dei docenti.
     *
     * Recupera i docenti registrati tramite ServizioDocenti e aggiorna
     * la tabella mostrata nella schermata.
     *
     * @post La schermata mostra l'elenco aggiornato dei docenti presenti nel sistema.
     */
    public void visualizzaElenco() {
        etichettaTabellaVuota.setText("Nessun docente presente in archivio.");
        tabellaDocenti.setItems(FXCollections.observableArrayList(servizioDocenti.elenco()));
        // Togliere la selezione disattiva anche Modifica ed Elimina (vedi listener della tabella)
        tabellaDocenti.getSelectionModel().clearSelection();
    }

    /**
     * @brief Registra un nuovo docente tramite il servizio e aggiorna la schermata.
     *
     * Inoltra la richiesta di inserimento a ServizioDocenti; se la notifica
     * di registrazione non viene inviata avvisa l'utente tramite GestoreMessaggi,
     * mentre in caso di rifiuto mostra il relativo messaggio di errore.
     *
     * @param[in] docente Docente da registrare nell'anagrafica.
     * @return Esito dell'operazione, oppure `null` se l'inserimento è stato rifiutato.
     * @pre `docente != null`.
     * @post Se l'inserimento va a buon fine, il docente è aggiunto e la vista è
     *       aggiornata; in caso contrario viene mostrato un messaggio di errore.
     */
    public EsitoOperazione inserisciDocente(Docente docente) {
        try {
            EsitoOperazione esito = servizioDocenti.inserisci(docente);
            barraStato.aggiorna(esito.getEsitoSalvataggio());
            barraStato.mostraMessaggio(esito.getMessaggio());
            // Esito dell'e-mail di conferma della registrazione (UC7 passo 8, flusso 8a)
            if (esito.getEsitoNotifica() != null && esito.getEsitoNotifica().isRiuscita()) {
                gestoreMessaggi.mostraSuccesso("E-mail inviata");
            } else if (esito.getEsitoNotifica() != null) {
                gestoreMessaggi.mostraInformazione("Docente registrato, ma l'e-mail di conferma non è stata inviata: "
                        + esito.getEsitoNotifica().getMessaggio());
            }
            visualizzaElenco();
            return esito;
        } catch (ValidazioneException e) {
            gestoreMessaggi.mostraErrore(e.getErrori().getMessaggio());
        } catch (OperazioneRifiutataException | ErrorePersistenzaException e) {
            gestoreMessaggi.mostraErrore(e.getMessage());
        }
        return null;
    }

    /**
     * @brief Modifica i dati di un docente esistente tramite il servizio e aggiorna
     *        la schermata.
     *
     * Inoltra l'aggiornamento dei dati modificabili (mantenendo l'e-mail in sola
     * lettura) a ServizioDocenti; in caso di esito positivo aggiorna l'elenco e
     * la barra di stato, altrimenti mostra l'errore tramite GestoreMessaggi.
     *
     * @param[in] docente Docente contenente i dati aggiornati.
     * @return Esito dell'operazione, oppure `null` se l'operazione è stata rifiutata.
     * @pre `docente != null`.
     * @post Se l'operazione va a buon fine, i dati del docente sono aggiornati nella
     *       vista; se rifiutata, lo stato resta invariato e viene mostrato un errore.
     */
    public EsitoOperazione modificaDocente(Docente docente) {
        try {
            EsitoOperazione esito = servizioDocenti.modifica(docente);
            barraStato.aggiorna(esito.getEsitoSalvataggio());
            barraStato.mostraMessaggio(esito.getMessaggio());
            visualizzaElenco();
            return esito;
        } catch (ValidazioneException e) {
            gestoreMessaggi.mostraErrore(e.getErrori().getMessaggio());
        } catch (OperazioneRifiutataException | ErrorePersistenzaException e) {
            gestoreMessaggi.mostraErrore(e.getMessage());
        }
        return null;
    }

    /**
     * @brief Elimina un docente dopo aver ottenuto conferma dall'utente.
     *
     * Chiede conferma tramite FinestraConferma prima di procedere; se l'utente
     * conferma, delega l'eliminazione a ServizioDocenti e aggiorna la vista e la
     * barra di stato.
     *
     * @param[in] docente Docente da eliminare dall'anagrafica.
     * @return Esito dell'operazione, oppure `null` se rifiutata o annullata dall'utente.
     * @pre `docente != null`.
     * @post Se l'eliminazione è confermata e va a buon fine, il docente è rimosso
     *       dalla vista; se annullata o rifiutata, il docente resta presente.
     */
    public EsitoOperazione eliminaDocente(Docente docente) {
        int prenotazioniFuture = servizioDocenti.contaPrenotazioniFuture(docente);
        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Conferma Eliminazione Docente");
        dialogo.getDialogPane().setPrefWidth(500);
        dialogo.getDialogPane().setPadding(Insets.EMPTY);
        dialogo.getDialogPane().setStyle(STILE_DIALOGO);
        dialogo.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialogo.getDialogPane().lookupButton(ButtonType.CLOSE).setVisible(false);
        dialogo.getDialogPane().lookupButton(ButtonType.CLOSE).setManaged(false);

        Label lblTitolo = new Label("Conferma Eliminazione Docente");
        lblTitolo.setStyle(STILE_TITOLO_DIALOGO);
        HBox intestazioneDialogo = new HBox(lblTitolo);
        intestazioneDialogo.setAlignment(Pos.CENTER_LEFT);
        intestazioneDialogo.setPadding(new Insets(18, 24, 16, 24));
        intestazioneDialogo.setStyle(STILE_INTESTAZIONE);

        // Domanda con il nominativo in grassetto e l'e-mail sulla riga successiva
        Text t1 = new Text("Confermi l'eliminazione del docente ");
        t1.setStyle("-fx-fill: #334155; -fx-font-size: 14px;");
        Text tNome = new Text(docente.getCognome() + " " + docente.getNome());
        tNome.setStyle("-fx-fill: #0f172a; -fx-font-weight: bold; -fx-font-size: 14px;");
        Text t2 = new Text("\n(" + docente.getEmail() + ")?");
        t2.setStyle("-fx-fill: #334155; -fx-font-size: 14px;");
        TextFlow domanda = new TextFlow(t1, tNome, t2);
        domanda.setLineSpacing(3);

        // Riquadro rosso con il numero di prenotazioni future che verranno eliminate (IU3.5)
        Text p1a = new Text("- Prenotazioni future associate che verranno eliminate: ");
        p1a.setStyle("-fx-fill: #9f1239; -fx-font-size: 13px;");
        Text p1b = new Text(String.valueOf(prenotazioniFuture));
        p1b.setStyle("-fx-fill: #9f1239; -fx-font-weight: bold; -fx-font-size: 13px;");
        Label punto2 = new Label("- Le eventuali prenotazioni passate resteranno conservate nello storico.");
        Label punto3 = new Label("- Nessuna e-mail di notifica viene inviata.");
        for (Label punto : new Label[]{punto2, punto3}) {
            punto.setWrapText(true);
            punto.setStyle("-fx-text-fill: #9f1239; -fx-font-size: 13px;");
        }
        VBox avviso = new VBox(8, new TextFlow(p1a, p1b), punto2, punto3);
        avviso.setPadding(new Insets(14, 18, 14, 18));
        avviso.setStyle("-fx-background-color: #fef2f2; -fx-border-color: #fecaca; "
                + "-fx-border-width: 1; -fx-border-radius: 10; -fx-background-radius: 10;");
        VBox corpo = new VBox(16, domanda, avviso);
        corpo.setPadding(new Insets(20, 24, 24, 24));
        corpo.setStyle("-fx-background-color: white;");

        // La scelta viene registrata in un array perché è letta dentro il gestore del pulsante
        boolean[] confermato = {false};
        Button btnAnnulla = new Button("Annulla");
        btnAnnulla.setStyle(STILE_ANNULLA);
        btnAnnulla.setOnAction(ev -> dialogo.close());
        Button btnElimina = new Button("Elimina Docente");
        btnElimina.setStyle("-fx-background-color: #e11d48; -fx-text-fill: white; "
                + "-fx-background-radius: 10; -fx-padding: 10 22 10 22; -fx-font-weight: bold; -fx-font-size: 13px;");
        btnElimina.setOnAction(ev -> {
            confermato[0] = true;
            dialogo.close();
        });
        HBox piede = new HBox(12, btnAnnulla, btnElimina);
        piede.setAlignment(Pos.CENTER_RIGHT);
        piede.setPadding(new Insets(16, 24, 18, 24));
        piede.setStyle(STILE_PIEDE);
        dialogo.getDialogPane().setContent(new VBox(intestazioneDialogo, corpo, piede));
        dialogo.showAndWait();
        if (!confermato[0]) {
            return null;
        }
        try {
            EsitoOperazione esito = servizioDocenti.elimina(docente);
            barraStato.aggiorna(esito.getEsitoSalvataggio());
            barraStato.mostraMessaggio(esito.getMessaggio());
            visualizzaElenco();
            return esito;
        } catch (OperazioneRifiutataException | ErrorePersistenzaException e) {
            gestoreMessaggi.mostraErrore(e.getMessage());
            return null;
        }
    }

    /**
     * @brief Cerca i docenti secondo i criteri indicati e aggiorna la tabella.
     *
     * Filtra l'elenco dei docenti delegando la ricerca a ServizioDocenti e aggiorna
     * la tabella con i risultati ottenuti.
     *
     * @param[in] criteri Criteri di filtro per la ricerca dei docenti.
     * @return Lista dei docenti che soddisfano i criteri specificati.
     * @pre `criteri != null`.
     * @post La tabella della schermata mostra i docenti restituiti corrispondenti
     *       ai criteri di ricerca.
     */
    public List<Docente> cercaDocenti(CriteriRicercaDocente criteri) {
        List<Docente> risultati = servizioDocenti.cerca(criteri);
        // Messaggio della tabella vuota: archivio vuoto oppure nessun risultato (UC11 flussi 3a, 3b)
        if (risultati.isEmpty()) {
            etichettaTabellaVuota.setText(servizioDocenti.elenco().isEmpty()
                    ? "Nessun docente presente in archivio." : "Docente non trovato");
        }
        tabellaDocenti.setItems(FXCollections.observableArrayList(risultati));
        tabellaDocenti.getSelectionModel().clearSelection();
        return risultati;
    }
}
