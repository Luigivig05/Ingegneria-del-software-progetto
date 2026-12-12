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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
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
        this.gestoreMessaggi = new GestoreMessaggi();

        setSpacing(12);
        setPadding(new Insets(15));

        // Barra superiore di ricerca con autocompletamento
        campoRicercaCognome = new TextField();
        campoRicercaCognome.setPromptText("Cognome...");
        configuraAutocompletamento(campoRicercaCognome, true);

        campoRicercaEmail = new TextField();
        campoRicercaEmail.setPromptText("E-mail istituzionale...");
        configuraAutocompletamento(campoRicercaEmail, false);

        Button pulsanteCerca = new Button("Cerca");
        pulsanteCerca.setOnAction(e -> cercaDocenti(
                new CriteriRicercaDocente(campoRicercaCognome.getText(), campoRicercaEmail.getText())));

        Button pulsanteMostraTutti = new Button("Azzera Filtri");
        pulsanteMostraTutti.setOnAction(e -> {
            campoRicercaCognome.clear();
            campoRicercaEmail.clear();
            visualizzaElenco();
        });

        HBox barraRicerca = new HBox(10,
                new Label("Cognome:"), campoRicercaCognome,
                new Label("E-mail:"), campoRicercaEmail,
                pulsanteCerca, pulsanteMostraTutti);
        barraRicerca.setAlignment(Pos.CENTER_LEFT);

        // Tabella centrale dei docenti
        tabellaDocenti = new TableView<>();
        etichettaTabellaVuota = new Label("Nessun docente presente in archivio");
        tabellaDocenti.setPlaceholder(etichettaTabellaVuota);
        tabellaDocenti.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Docente, String> colCognome = new TableColumn<>("Cognome");
        colCognome.setCellValueFactory(dati -> new SimpleStringProperty(dati.getValue().getCognome()));

        TableColumn<Docente, String> colNome = new TableColumn<>("Nome");
        colNome.setCellValueFactory(dati -> new SimpleStringProperty(dati.getValue().getNome()));

        TableColumn<Docente, String> colEmail = new TableColumn<>("E-mail istituzionale");
        colEmail.setCellValueFactory(dati -> new SimpleStringProperty(dati.getValue().getEmail()));

        tabellaDocenti.getColumns().addAll(colCognome, colNome, colEmail);
        VBox.setVgrow(tabellaDocenti, Priority.ALWAYS);

        // Barra inferiore con i pulsanti operativi
        Button pulsanteNuovo = new Button("Inserisci Docente");
        pulsanteNuovo.setOnAction(e -> apriModuloInserimento());

        pulsanteModifica = new Button("Modifica");
        pulsanteModifica.setDisable(true);
        pulsanteModifica.setOnAction(e -> {
            if (docenteSelezionato != null) {
                apriModuloModifica(docenteSelezionato);
            }
        });

        pulsanteElimina = new Button("Elimina");
        pulsanteElimina.setDisable(true);
        pulsanteElimina.setOnAction(e -> {
            if (docenteSelezionato != null) {
                eliminaDocente(docenteSelezionato);
            }
        });

        tabellaDocenti.getSelectionModel().selectedItemProperty().addListener((obs, vecchio, nuovo) -> {
            docenteSelezionato = nuovo;
            boolean nessunaSelezione = (nuovo == null);
            pulsanteModifica.setDisable(nessunaSelezione);
            pulsanteElimina.setDisable(nessunaSelezione);
        });

        HBox barraAzioni = new HBox(10, pulsanteNuovo, pulsanteModifica, pulsanteElimina);
        barraAzioni.setAlignment(Pos.CENTER_RIGHT);

        getChildren().addAll(barraRicerca, tabellaDocenti, barraAzioni);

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
        etichettaTabellaVuota.setText("Nessun docente presente in archivio");
        tabellaDocenti.getItems().setAll(docenti);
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
                etichettaTabellaVuota.setText("Nessun docente presente in archivio");
            } else {
                etichettaTabellaVuota.setText("Docente non trovato");
            }
        }
        tabellaDocenti.getItems().setAll(risultati);
        tabellaDocenti.getSelectionModel().clearSelection();
        docenteSelezionato = null;
        pulsanteModifica.setDisable(true);
        pulsanteElimina.setDisable(true);
        return risultati;
    }

    private void configuraAutocompletamento(TextField campo, boolean perCognome) {
        ContextMenu menuSuggerimenti = new ContextMenu();

        campo.textProperty().addListener((obs, vecchioTesto, nuovoTesto) -> {
            if (servizioDocenti == null || nuovoTesto == null || nuovoTesto.trim().isEmpty()) {
                menuSuggerimenti.hide();
                return;
            }

            String filtro = nuovoTesto.trim().toLowerCase();
            menuSuggerimenti.getItems().clear();

            for (Docente d : servizioDocenti.elenco()) {
                String valore = perCognome ? d.getCognome() : d.getEmail();
                if (valore != null && valore.toLowerCase().contains(filtro)) {
                    MenuItem voce = new MenuItem(d.getCognome() + " " + d.getNome() + " (" + d.getEmail() + ")");
                    voce.setOnAction(ev -> {
                        campo.setText(valore);
                        campo.positionCaret(valore.length());
                        menuSuggerimenti.hide();
                    });
                    menuSuggerimenti.getItems().add(voce);
                }
            }

            if (!menuSuggerimenti.getItems().isEmpty() && campo.isFocused()) {
                menuSuggerimenti.show(campo, Side.BOTTOM, 0, 2);
            } else {
                menuSuggerimenti.hide();
            }
        });
    }

    private void apriModuloInserimento() {
        Dialog<Docente> dialogo = creaDialogoDocente("Inserisci Docente", null);
        dialogo.showAndWait();
    }

    private void apriModuloModifica(Docente daModificare) {
        Dialog<Docente> dialogo = creaDialogoDocente("Modifica Docente", daModificare);
        dialogo.showAndWait();
    }

    private Dialog<Docente> creaDialogoDocente(String titolo, Docente esistente) {
        Dialog<Docente> dialogo = new Dialog<>();
        dialogo.setTitle(titolo);
        dialogo.setHeaderText(null);

        ButtonType btnConfermaType = new ButtonType("Conferma", ButtonData.OK_DONE);
        ButtonType btnAnnullaType = new ButtonType("Annulla", ButtonData.CANCEL_CLOSE);
        dialogo.getDialogPane().getButtonTypes().addAll(btnConfermaType, btnAnnullaType);

        TextField campoEmail = new TextField();
        campoEmail.setPromptText("nome@unisa.it");
        TextField campoNome = new TextField();
        campoNome.setPromptText("Nome");
        TextField campoCognome = new TextField();
        campoCognome.setPromptText("Cognome");
        Label etichettaErrore = new Label();
        etichettaErrore.setStyle("-fx-text-fill: #c62828; -fx-font-size: 11px;");
        etichettaErrore.setWrapText(true);

        if (esistente != null) {
            campoEmail.setText(esistente.getEmail());
            campoEmail.setEditable(false);
            campoEmail.setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #475569;");
            campoNome.setText(esistente.getNome());
            campoCognome.setText(esistente.getCognome());
        }

        GridPane griglia = new GridPane();
        griglia.setHgap(10);
        griglia.setVgap(10);
        griglia.setPadding(new Insets(15));
        griglia.add(new Label("E-mail istituzionale *:"), 0, 0);
        griglia.add(campoEmail, 1, 0);
        griglia.add(new Label("Nome *:"), 0, 1);
        griglia.add(campoNome, 1, 1);
        griglia.add(new Label("Cognome *:"), 0, 2);
        griglia.add(campoCognome, 1, 2);
        griglia.add(etichettaErrore, 0, 3, 2, 1);

        dialogo.getDialogPane().setContent(griglia);

        Node pulsanteConferma = dialogo.getDialogPane().lookupButton(btnConfermaType);
        Runnable aggiornaValidazione = () -> {
            ErroriValidazione errori = Docente.verificaDati(
                    campoEmail.getText(), campoNome.getText(), campoCognome.getText());
            boolean valido = errori.isVuoto();
            pulsanteConferma.setDisable(!valido);
            etichettaErrore.setText(valido ? "" : errori.getMessaggio());
        };

        campoEmail.textProperty().addListener((obs, o, n) -> aggiornaValidazione.run());
        campoNome.textProperty().addListener((obs, o, n) -> aggiornaValidazione.run());
        campoCognome.textProperty().addListener((obs, o, n) -> aggiornaValidazione.run());
        aggiornaValidazione.run();

        pulsanteConferma.addEventFilter(ActionEvent.ACTION, event -> {
            Docente candidato = new Docente(
                    campoEmail.getText().trim(),
                    campoNome.getText().trim(),
                    campoCognome.getText().trim());
            EsitoOperazione esito = (esistente == null)
                    ? inserisciDocente(candidato)
                    : modificaDocente(candidato);
            if (esito == null) {
                event.consume();
            }
        });

        dialogo.setResultConverter(bottone -> {
            if (bottone == btnConfermaType) {
                return new Docente(
                        campoEmail.getText().trim(),
                        campoNome.getText().trim(),
                        campoCognome.getText().trim());
            }
            return null;
        });

        return dialogo;
    }
}