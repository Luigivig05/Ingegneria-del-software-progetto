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
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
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

        // Intestazione superiore 
        Label titoloPagina = new Label("Gestione Docenti");
        titoloPagina.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        titoloPagina.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(titoloPagina, Priority.ALWAYS);

        Button pulsanteNuovo = new Button("+ Nuovo docente");
        pulsanteNuovo.setStyle(
                "-fx-background-color: #1d63dc; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-padding: 8 16 8 16; -fx-background-radius: 8;");

        pulsanteModifica = new Button("Modifica");
        pulsanteModifica.setStyle("-fx-padding: 8 16 8 16; -fx-background-radius: 8;");
        pulsanteModifica.setDisable(true);

        pulsanteElimina = new Button("Elimina");
        pulsanteElimina.setStyle("-fx-text-fill: red; -fx-padding: 8 16 8 16; -fx-background-radius: 8;");
        pulsanteElimina.setDisable(true);

        HBox intestazione = new HBox(10, titoloPagina, pulsanteNuovo, pulsanteModifica, pulsanteElimina);
        intestazione.setAlignment(Pos.CENTER_LEFT);

        // Barra dei filtri di ricerca con autocompletamento
        Label lblCognome = new Label("Cognome Docente");
        lblCognome.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #334155;");
        campoRicercaCognome = new TextField();
        campoRicercaCognome.setPromptText("Digita cognome (es. Ritrovato)...");
        VBox boxFiltroCognome = new VBox(4, lblCognome, campoRicercaCognome);
        HBox.setHgrow(boxFiltroCognome, Priority.ALWAYS);

        final ContextMenu menuSuggerimentiCognome = new ContextMenu();
        campoRicercaCognome.textProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> obs, String vecchioTesto, String nuovoTesto) {
                if (servizioDocenti == null || nuovoTesto == null || nuovoTesto.trim().isEmpty()) {
                    menuSuggerimentiCognome.hide();
                    return;
                }
                String filtro = nuovoTesto.trim().toLowerCase();
                menuSuggerimentiCognome.getItems().clear();
                for (final Docente d : servizioDocenti.elenco()) {
                    final String valore = d.getCognome();
                    if (valore != null && valore.toLowerCase().contains(filtro)) {
                        MenuItem voce = new MenuItem(d.getCognome() + " " + d.getNome() + " (" + d.getEmail() + ")");
                        voce.setOnAction(new EventHandler<ActionEvent>() {
                            @Override
                            public void handle(ActionEvent ev) {
                                campoRicercaCognome.setText(valore);
                                campoRicercaCognome.positionCaret(valore.length());
                                menuSuggerimentiCognome.hide();
                            }
                        });
                        menuSuggerimentiCognome.getItems().add(voce);
                    }
                }
                if (!menuSuggerimentiCognome.getItems().isEmpty() && campoRicercaCognome.isFocused()) {
                    menuSuggerimentiCognome.show(campoRicercaCognome, Side.BOTTOM, 0, 2);
                } else {
                    menuSuggerimentiCognome.hide();
                }
            }
        });

        Label lblEmail = new Label("E-mail Istituzionale");
        lblEmail.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #334155;");
        campoRicercaEmail = new TextField();
        campoRicercaEmail.setPromptText("Digita e-mail (es. pritrovato@unisa.it)...");
        VBox boxFiltroEmail = new VBox(4, lblEmail, campoRicercaEmail);
        HBox.setHgrow(boxFiltroEmail, Priority.ALWAYS);

        final ContextMenu menuSuggerimentiEmail = new ContextMenu();
        campoRicercaEmail.textProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> obs, String vecchioTesto, String nuovoTesto) {
                if (servizioDocenti == null || nuovoTesto == null || nuovoTesto.trim().isEmpty()) {
                    menuSuggerimentiEmail.hide();
                    return;
                }
                String filtro = nuovoTesto.trim().toLowerCase();
                menuSuggerimentiEmail.getItems().clear();
                for (final Docente d : servizioDocenti.elenco()) {
                    final String valore = d.getEmail();
                    if (valore != null && valore.toLowerCase().contains(filtro)) {
                        MenuItem voce = new MenuItem(d.getCognome() + " " + d.getNome() + " (" + d.getEmail() + ")");
                        voce.setOnAction(new EventHandler<ActionEvent>() {
                            @Override
                            public void handle(ActionEvent ev) {
                                campoRicercaEmail.setText(valore);
                                campoRicercaEmail.positionCaret(valore.length());
                                menuSuggerimentiEmail.hide();
                            }
                        });
                        menuSuggerimentiEmail.getItems().add(voce);
                    }
                }
                if (!menuSuggerimentiEmail.getItems().isEmpty() && campoRicercaEmail.isFocused()) {
                    menuSuggerimentiEmail.show(campoRicercaEmail, Side.BOTTOM, 0, 2);
                } else {
                    menuSuggerimentiEmail.hide();
                }
            }
        });

        Button pulsanteCerca = new Button("Cerca");
        pulsanteCerca.setPrefWidth(150);
        pulsanteCerca.setStyle(
                "-fx-background-color: #0f172a; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-padding: 8 18 8 18; -fx-background-radius: 6;");
        pulsanteCerca.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                String cognome = campoRicercaCognome.getText().trim();
                String email = campoRicercaEmail.getText().trim();
                if (cognome.isEmpty()) {
                    cognome = null;
                }
                if (email.isEmpty()) {
                    email = null;
                }
                cercaDocenti(new CriteriRicercaDocente(cognome, email));
            }
        });

        Button pulsanteMostraTutti = new Button("Azzera Filtri");
        pulsanteMostraTutti.setStyle("-fx-padding: 8 14 8 14; -fx-background-radius: 6;");
        pulsanteMostraTutti.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                campoRicercaCognome.clear();
                campoRicercaEmail.clear();
                visualizzaElenco();
            }
        });

        HBox barraRicerca = new HBox(12, boxFiltroCognome, boxFiltroEmail, pulsanteCerca, pulsanteMostraTutti);
        barraRicerca.setAlignment(Pos.BOTTOM_LEFT);
        barraRicerca.setPadding(new Insets(14));
        barraRicerca.setStyle(
                "-fx-background-color: white; -fx-border-color: #e2e8f0; " +
                "-fx-border-width: 1; -fx-background-radius: 10; -fx-border-radius: 10;");

        // Tabella centrale dei docenti
        tabellaDocenti = new TableView<>();
        etichettaTabellaVuota = new Label("Nessun docente presente in archivio.");
        tabellaDocenti.setPlaceholder(etichettaTabellaVuota);
        tabellaDocenti.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Docente, Void> colSel = new TableColumn<>("SEL.");
        colSel.setMinWidth(55);
        colSel.setMaxWidth(55);
        colSel.setSortable(false);
        colSel.setCellFactory(new Callback<TableColumn<Docente, Void>, TableCell<Docente, Void>>() {
            @Override
            public TableCell<Docente, Void> call(TableColumn<Docente, Void> param) {
                return new TableCell<Docente, Void>() {
                    private final RadioButton radio = new RadioButton();

                    {
                        radio.setOnAction(new EventHandler<ActionEvent>() {
                            @Override
                            public void handle(ActionEvent event) {
                                tabellaDocenti.getSelectionModel().select(getIndex());
                            }
                        });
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
                };
            }
        });

        TableColumn<Docente, String> colCognome = new TableColumn<>("COGNOME");
        colCognome.setCellValueFactory(dati -> new SimpleStringProperty(dati.getValue().getCognome()));

        TableColumn<Docente, String> colNome = new TableColumn<>("NOME");
        colNome.setCellValueFactory(dati -> new SimpleStringProperty(dati.getValue().getNome()));

        TableColumn<Docente, String> colEmail = new TableColumn<>("E-MAIL ISTITUZIONALE (IDENTIFICATIVO UNIVOCO)");
        colEmail.setCellValueFactory(dati -> new SimpleStringProperty(dati.getValue().getEmail()));

        tabellaDocenti.getColumns().addAll(colSel, colCognome, colNome, colEmail);
        VBox.setVgrow(tabellaDocenti, Priority.ALWAYS);

        // Gestione selezione riga nella tabella
        tabellaDocenti.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<Docente>() {
            @Override
            public void changed(ObservableValue<? extends Docente> obs, Docente vecchio, Docente nuovo) {
                docenteSelezionato = nuovo;
                boolean nessunaSelezione = (nuovo == null);
                pulsanteModifica.setDisable(nessunaSelezione);
                pulsanteElimina.setDisable(nessunaSelezione);
                tabellaDocenti.refresh();
            }
        });

        // Azione pulsante "+ Nuovo docente"
        pulsanteNuovo.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                Dialog<ButtonType> dialogo = new Dialog<>();
                dialogo.setTitle("Inserisci Docente");
                dialogo.setHeaderText("Inserisci i dati del nuovo docente (i campi con * sono obbligatori)");

                ButtonType btnConfermaType = new ButtonType("Conferma", ButtonData.OK_DONE);
                ButtonType btnAnnullaType = new ButtonType("Annulla", ButtonData.CANCEL_CLOSE);
                dialogo.getDialogPane().getButtonTypes().addAll(btnConfermaType, btnAnnullaType);

                final TextField campoEmail = new TextField();
                campoEmail.setPromptText("nome@unisa.it");
                final TextField campoNome = new TextField();
                campoNome.setPromptText("Nome");
                final TextField campoCognome = new TextField();
                campoCognome.setPromptText("Cognome");
                final Label etichettaErrore = new Label();
                etichettaErrore.setStyle("-fx-text-fill: #c62828; -fx-font-size: 11px;");
                etichettaErrore.setWrapText(true);

                GridPane griglia = new GridPane();
                griglia.setHgap(10);
                griglia.setVgap(10);
                griglia.setPadding(new Insets(20));
                griglia.add(new Label("E-mail istituzionale *:"), 0, 0);
                griglia.add(campoEmail, 1, 0);
                griglia.add(new Label("Nome *:"), 0, 1);
                griglia.add(campoNome, 1, 1);
                griglia.add(new Label("Cognome *:"), 0, 2);
                griglia.add(campoCognome, 1, 2);
                griglia.add(etichettaErrore, 0, 3, 2, 1);

                dialogo.getDialogPane().setContent(griglia);

                final Node pulsanteConferma = dialogo.getDialogPane().lookupButton(btnConfermaType);
                pulsanteConferma.setDisable(true);

                ChangeListener<String> listenerValidazione = new ChangeListener<String>() {
                    @Override
                    public void changed(ObservableValue<? extends String> obs, String vecchio, String nuovo) {
                        if (campoEmail.getText().trim().isEmpty()
                                || campoNome.getText().trim().isEmpty()
                                || campoCognome.getText().trim().isEmpty()) {
                            pulsanteConferma.setDisable(true);
                            etichettaErrore.setText("");
                            return;
                        }
                        ErroriValidazione errori = Docente.verificaDati(
                                campoEmail.getText().trim(),
                                campoNome.getText().trim(),
                                campoCognome.getText().trim());
                        if (errori.isVuoto()) {
                            pulsanteConferma.setDisable(false);
                            etichettaErrore.setText("");
                        } else {
                            pulsanteConferma.setDisable(true);
                            etichettaErrore.setText(errori.getMessaggio());
                        }
                    }
                };

                campoEmail.textProperty().addListener(listenerValidazione);
                campoNome.textProperty().addListener(listenerValidazione);
                campoCognome.textProperty().addListener(listenerValidazione);

                pulsanteConferma.addEventFilter(ActionEvent.ACTION, new EventHandler<ActionEvent>() {
                    @Override
                    public void handle(ActionEvent event) {
                        Docente candidato = new Docente(
                                campoEmail.getText().trim(),
                                campoNome.getText().trim(),
                                campoCognome.getText().trim());
                        EsitoOperazione esito = inserisciDocente(candidato);
                        if (esito == null) {
                            event.consume();
                        }
                    }
                });

                dialogo.showAndWait();
            }
        });

        // Azione pulsante "Modifica"
        pulsanteModifica.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                if (docenteSelezionato == null) {
                    return;
                }
                final Docente daModificare = docenteSelezionato;
                Dialog<ButtonType> dialogo = new Dialog<>();
                dialogo.setTitle("Modifica Docente");
                dialogo.setHeaderText("Modifica i dati del docente " + daModificare.getEmail());

                ButtonType btnConfermaType = new ButtonType("Conferma", ButtonData.OK_DONE);
                ButtonType btnAnnullaType = new ButtonType("Annulla", ButtonData.CANCEL_CLOSE);
                dialogo.getDialogPane().getButtonTypes().addAll(btnConfermaType, btnAnnullaType);

                final TextField campoEmail = new TextField(daModificare.getEmail());
                campoEmail.setEditable(false);
                campoEmail.setDisable(true);
                final TextField campoNome = new TextField(daModificare.getNome());
                final TextField campoCognome = new TextField(daModificare.getCognome());
                final Label etichettaErrore = new Label();
                etichettaErrore.setStyle("-fx-text-fill: #c62828; -fx-font-size: 11px;");
                etichettaErrore.setWrapText(true);

                GridPane griglia = new GridPane();
                griglia.setHgap(10);
                griglia.setVgap(10);
                griglia.setPadding(new Insets(20));
                griglia.add(new Label("E-mail istituzionale:"), 0, 0);
                griglia.add(campoEmail, 1, 0);
                griglia.add(new Label("Nome *:"), 0, 1);
                griglia.add(campoNome, 1, 1);
                griglia.add(new Label("Cognome *:"), 0, 2);
                griglia.add(campoCognome, 1, 2);
                griglia.add(etichettaErrore, 0, 3, 2, 1);

                dialogo.getDialogPane().setContent(griglia);

                final Node pulsanteConferma = dialogo.getDialogPane().lookupButton(btnConfermaType);

                ChangeListener<String> listenerValidazione = new ChangeListener<String>() {
                    @Override
                    public void changed(ObservableValue<? extends String> obs, String vecchio, String nuovo) {
                        if (campoNome.getText().trim().isEmpty()
                                || campoCognome.getText().trim().isEmpty()) {
                            pulsanteConferma.setDisable(true);
                            etichettaErrore.setText("Compila tutti i campi obbligatori (*).");
                            return;
                        }
                        ErroriValidazione errori = Docente.verificaDati(
                                daModificare.getEmail(),
                                campoNome.getText().trim(),
                                campoCognome.getText().trim());
                        if (errori.isVuoto()) {
                            pulsanteConferma.setDisable(false);
                            etichettaErrore.setText("");
                        } else {
                            pulsanteConferma.setDisable(true);
                            etichettaErrore.setText(errori.getMessaggio());
                        }
                    }
                };

                campoNome.textProperty().addListener(listenerValidazione);
                campoCognome.textProperty().addListener(listenerValidazione);

                pulsanteConferma.addEventFilter(ActionEvent.ACTION, new EventHandler<ActionEvent>() {
                    @Override
                    public void handle(ActionEvent event) {
                        Docente candidato = new Docente(
                                daModificare.getEmail(),
                                campoNome.getText().trim(),
                                campoCognome.getText().trim());
                        EsitoOperazione esito = modificaDocente(candidato);
                        if (esito == null) {
                            event.consume();
                        }
                    }
                });

                dialogo.showAndWait();
            }
        });

        // Azione pulsante "Elimina"
        pulsanteElimina.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                if (docenteSelezionato != null) {
                    eliminaDocente(docenteSelezionato);
                }
            }
        });

        getChildren().addAll(intestazione, barraRicerca, tabellaDocenti);

        if (this.servizioDocenti != null) {
            visualizzaElenco();
        }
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
        List<Docente> docenti = servizioDocenti.elenco();
        etichettaTabellaVuota.setText("Nessun docente presente in archivio.");
        tabellaDocenti.setItems(FXCollections.observableArrayList(docenti));
        tabellaDocenti.getSelectionModel().clearSelection();
        docenteSelezionato = null;
        pulsanteModifica.setDisable(true);
        pulsanteElimina.setDisable(true);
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
            if (esito.getEsitoSalvataggio() != null) {
                barraStato.aggiorna(esito.getEsitoSalvataggio());
            }

            if (esito.getEsitoNotifica() != null) {
                if (esito.getEsitoNotifica().isRiuscita()) {
                    gestoreMessaggi.mostraSuccesso("E-mail inviata");
                } else {
                    gestoreMessaggi.mostraInformazione(
                            "Docente registrato, ma l'e-mail di conferma non è stata inviata: "
                            + esito.getEsitoNotifica().getMessaggio());
                }
            } else {
                gestoreMessaggi.mostraSuccesso(esito.getMessaggio());
            }

            visualizzaElenco();
            return esito;
        } catch (ValidazioneException e) {
            gestoreMessaggi.mostraErrore(e.getErrori().getMessaggio());
            return null;
        } catch (OperazioneRifiutataException | ErrorePersistenzaException e) {
            gestoreMessaggi.mostraErrore(e.getMessage());
            return null;
        }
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
            if (esito.getEsitoSalvataggio() != null) {
                barraStato.aggiorna(esito.getEsitoSalvataggio());
            }
            gestoreMessaggi.mostraSuccesso(esito.getMessaggio());
            visualizzaElenco();
            return esito;
        } catch (ValidazioneException e) {
            gestoreMessaggi.mostraErrore(e.getErrori().getMessaggio());
            return null;
        } catch (OperazioneRifiutataException | ErrorePersistenzaException e) {
            gestoreMessaggi.mostraErrore(e.getMessage());
            return null;
        }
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
        StringBuilder testoConferma = new StringBuilder();
        testoConferma.append("Confermi l'eliminazione del docente ")
                .append(docente.getCognome()).append(" ").append(docente.getNome())
                .append(" (").append(docente.getEmail()).append(")?");

        if (prenotazioniFuture > 0) {
            testoConferma.append("\nVerranno eliminate anche ")
                    .append(prenotazioniFuture)
                    .append(" prenotazioni future associate (quelle passate resteranno nello storico).");
        }

        FinestraConferma finestraConferma = new FinestraConferma(testoConferma.toString());
        if (!finestraConferma.mostra()) {
            return null;
        }

        try {
            EsitoOperazione esito = servizioDocenti.elimina(docente);
            if (esito.getEsitoSalvataggio() != null) {
                barraStato.aggiorna(esito.getEsitoSalvataggio());
            }
            gestoreMessaggi.mostraSuccesso(esito.getMessaggio());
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
        if (risultati.isEmpty()) {
            if (servizioDocenti.elenco().isEmpty()) {
                etichettaTabellaVuota.setText("Nessun docente presente in archivio.");
            } else {
                etichettaTabellaVuota.setText("Docente non trovato");
            }
        }
        tabellaDocenti.setItems(FXCollections.observableArrayList(risultati));
        tabellaDocenti.getSelectionModel().clearSelection();
        docenteSelezionato = null;
        pulsanteModifica.setDisable(true);
        pulsanteElimina.setDisable(true);
        return risultati;
    }
}