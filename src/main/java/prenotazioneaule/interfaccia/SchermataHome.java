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

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import prenotazioneaule.logica.ServizioAule;
import prenotazioneaule.logica.ServizioDocenti;
import prenotazioneaule.logica.ServizioPrenotazioni;
import prenotazioneaule.modello.Aula;
import prenotazioneaule.modello.Docente;
import prenotazioneaule.modello.FasciaOraria;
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
    private ServizioAule servizioAule;
    private ServizioDocenti servizioDocenti;
    private ServizioPrenotazioni servizioPrenotazioni;

    private Label lblNumeroAule;
    private Label lblNumeroDocenti;
    private Label lblNumeroPrenotazioni;
    private TableView<Prenotazione> tabellaFuture;
    private Button btnNuovaPrenotazione;
    private Runnable azioneNuovaPrenotazione;
    private Runnable azioneVaiAPrenotazioni;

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
        setPadding(new Insets(20));

        // Intestazione superiore
        Label titoloPagina = new Label("HOME");
        titoloPagina.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        titoloPagina.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(titoloPagina, Priority.ALWAYS);

        btnNuovaPrenotazione = new Button("+ Nuova prenotazione");
        btnNuovaPrenotazione.setStyle("-fx-background-color: #1d63dc; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-padding: 8 16 8 16;");
        btnNuovaPrenotazione.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                if (azioneNuovaPrenotazione != null) {
                    azioneNuovaPrenotazione.run();
                }
            }
        });

        HBox intestazione = new HBox(12, titoloPagina, btnNuovaPrenotazione);
        intestazione.setAlignment(Pos.CENTER_LEFT);

        // Scheda Aule Censite
        Label titoloAule = new Label("AULE CENSITE");
        titoloAule.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: gray;");
        lblNumeroAule = new Label("0");
        lblNumeroAule.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        VBox schedaAule = new VBox(6, titoloAule, lblNumeroAule);
        schedaAule.setAlignment(Pos.CENTER_LEFT);
        schedaAule.setPadding(new Insets(16));
        schedaAule.setStyle("-fx-background-color: white; -fx-border-color: lightgray; -fx-border-width: 1;");
        HBox.setHgrow(schedaAule, Priority.ALWAYS);

        // Scheda Docenti Registrati
        Label titoloDocenti = new Label("DOCENTI REGISTRATI");
        titoloDocenti.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: gray;");
        lblNumeroDocenti = new Label("0");
        lblNumeroDocenti.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        VBox schedaDocenti = new VBox(6, titoloDocenti, lblNumeroDocenti);
        schedaDocenti.setAlignment(Pos.CENTER_LEFT);
        schedaDocenti.setPadding(new Insets(16));
        schedaDocenti.setStyle("-fx-background-color: white; -fx-border-color: lightgray; -fx-border-width: 1;");
        HBox.setHgrow(schedaDocenti, Priority.ALWAYS);

        // Scheda Prenotazioni in Archivio
        Label titoloPrenotazioni = new Label("PRENOTAZIONI IN ARCHIVIO");
        titoloPrenotazioni.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: gray;");
        lblNumeroPrenotazioni = new Label("0");
        lblNumeroPrenotazioni.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        VBox schedaPrenotazioni = new VBox(6, titoloPrenotazioni, lblNumeroPrenotazioni);
        schedaPrenotazioni.setAlignment(Pos.CENTER_LEFT);
        schedaPrenotazioni.setPadding(new Insets(16));
        schedaPrenotazioni.setStyle("-fx-background-color: white; -fx-border-color: lightgray; -fx-border-width: 1;");
        HBox.setHgrow(schedaPrenotazioni, Priority.ALWAYS);

        HBox rigaSchede = new HBox(16, schedaAule, schedaDocenti, schedaPrenotazioni);

        // Tabella delle prenotazioni future
        Label titoloAgenda = new Label("Agenda Prenotazioni Future");
        titoloAgenda.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        titoloAgenda.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(titoloAgenda, Priority.ALWAYS);

        Button btnVaiAPrenotazioni = new Button("Vai a Prenotazioni ->");
        btnVaiAPrenotazioni.setStyle("-fx-background-color: transparent; -fx-text-fill: #1d63dc; -fx-font-weight: bold;");
        btnVaiAPrenotazioni.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                if (azioneVaiAPrenotazioni != null) {
                    azioneVaiAPrenotazioni.run();
                }
            }
        });

        HBox intestazioneAgenda = new HBox(10, titoloAgenda, btnVaiAPrenotazioni);
        intestazioneAgenda.setAlignment(Pos.CENTER_LEFT);

        final DateTimeFormatter fmtData = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_DATA);
        final DateTimeFormatter fmtOra = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_ORA);

        tabellaFuture = new TableView<>();
        tabellaFuture.setPlaceholder(new Label("Nessuna prenotazione futura in programma."));
        tabellaFuture.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Prenotazione, String> colData = new TableColumn<>("DATA");
        colData.setCellValueFactory(cella -> {
            FasciaOraria fascia = cella.getValue().getFascia();
            String testo = (fascia != null && fascia.getData() != null)
                    ? fascia.getData().format(fmtData)
                    : "";
            return new SimpleStringProperty(testo);
        });

        TableColumn<Prenotazione, String> colOrario = new TableColumn<>("ORARIO");
        colOrario.setCellValueFactory(cella -> {
            FasciaOraria fascia = cella.getValue().getFascia();
            String testo = (fascia != null && fascia.getOraInizio() != null && fascia.getOraFine() != null)
                    ? fascia.getOraInizio().format(fmtOra) + " - " + fascia.getOraFine().format(fmtOra)
                    : "";
            return new SimpleStringProperty(testo);
        });

        TableColumn<Prenotazione, String> colAula = new TableColumn<>("AULA");
        colAula.setCellValueFactory(cella -> {
            Aula aula = cella.getValue().getAula();
            return new SimpleStringProperty(aula != null ? aula.getCodice() : "Aula rimossa");
        });

        TableColumn<Prenotazione, String> colDocente = new TableColumn<>("DOCENTE");
        colDocente.setCellValueFactory(cella -> {
            Docente d = cella.getValue().getDocente();
            if (d == null) {
                return new SimpleStringProperty("Docente rimosso");
            }
            String inizialeNome = (d.getNome() != null && !d.getNome().isEmpty())
                    ? d.getNome().substring(0, 1) + "."
                    : "";
            return new SimpleStringProperty(d.getCognome() + " " + inizialeNome);
        });

        TableColumn<Prenotazione, String> colAttivita = new TableColumn<>("ATTIVITÀ");
        colAttivita.setCellValueFactory(cella -> {
            Prenotazione p = cella.getValue();
            String tipo = (p.getTipo() != null) ? p.getTipo().toString() : "";
            String denom = (p.getDenominazione() != null) ? p.getDenominazione() : "";
            return new SimpleStringProperty(tipo + " - " + denom);
        });

        TableColumn<Prenotazione, String> colStato = new TableColumn<>("STATO");
        colStato.setCellValueFactory(cella -> new SimpleStringProperty("Futura"));

        tabellaFuture.getColumns().addAll(colData, colOrario, colAula, colDocente, colAttivita, colStato);
        VBox.setVgrow(tabellaFuture, Priority.ALWAYS);

        VBox riquadroAgenda = new VBox(10, intestazioneAgenda, tabellaFuture);
        riquadroAgenda.setPadding(new Insets(16));
        riquadroAgenda.setStyle("-fx-background-color: white; -fx-border-color: lightgray; -fx-border-width: 1;");
        VBox.setVgrow(riquadroAgenda, Priority.ALWAYS);

        getChildren().addAll(intestazione, rigaSchede, riquadroAgenda);

        if (servizioAule != null && servizioDocenti != null && servizioPrenotazioni != null) {
            visualizza();
        }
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
        List<Aula> aule = servizioAule.elenco();
        List<Docente> docenti = servizioDocenti.elenco();
        List<Prenotazione> tuttePrenotazioni = servizioPrenotazioni.elenca(
                new FiltroPrenotazioni(null, null, null, null, null, null));

        LocalDateTime adesso = LocalDateTime.now();
        List<Prenotazione> soloFuture = new ArrayList<>();
        for (Prenotazione p : tuttePrenotazioni) {
            if (p.isFutura(adesso)) {
                soloFuture.add(p);
            }
        }

        Collections.sort(soloFuture, Prenotazione.ORDINE_CRONOLOGICO);

        lblNumeroAule.setText(String.valueOf(aule.size()));
        lblNumeroDocenti.setText(String.valueOf(docenti.size()));
        lblNumeroPrenotazioni.setText(String.valueOf(tuttePrenotazioni.size()));

        tabellaFuture.setItems(FXCollections.observableArrayList(soloFuture));
    }

    // Collega i pulsanti rapidi della Home alle azioni di FinestraPrincipale
    void impostaNavigazione(Runnable azioneVaiAPrenotazioni, Runnable azioneNuovaPrenotazione) {
        this.azioneVaiAPrenotazioni = azioneVaiAPrenotazioni;
        this.azioneNuovaPrenotazione = azioneNuovaPrenotazione;
    }
}