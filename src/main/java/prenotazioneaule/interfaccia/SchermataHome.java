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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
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
import prenotazioneaule.modello.FiltroPrenotazioni;
import prenotazioneaule.modello.Prenotazione;
import prenotazioneaule.modello.FormatiDataOra;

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
public class SchermataHome extends VBox{
    private ServizioAule servizioAule;
    private ServizioDocenti servizioDocenti;
    private ServizioPrenotazioni servizioPrenotazioni;
    
    private Label lblNumeroAule;
    private Label lblCapienzaTotale;
    private Label lblNumeroDocenti;
    private Label lblNumeroPrenotazioni;
    private Label lblSerieAttive;
    private TableView<Prenotazione> tabellaFuture;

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

        // Scheda Aule
        Label titoloAule = new Label("AULE CENSITE");
        titoloAule.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: gray;");
        lblNumeroAule = new Label("0");
        lblNumeroAule.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        lblCapienzaTotale = new Label("Capienza totale: 0 posti");
        lblCapienzaTotale.setStyle("-fx-font-size: 12px; -fx-text-fill: gray;");

        VBox schedaAule = new VBox(6, titoloAule, lblNumeroAule, lblCapienzaTotale);
        schedaAule.setAlignment(Pos.CENTER_LEFT);
        schedaAule.setPadding(new Insets(16));
        schedaAule.setStyle("-fx-background-color: white; -fx-border-color: lightgray; -fx-border-width: 1;");
        HBox.setHgrow(schedaAule, Priority.ALWAYS);

        // Scheda Docenti
        Label titoloDocenti = new Label("DOCENTI REGISTRATI");
        titoloDocenti.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: gray;");
        lblNumeroDocenti = new Label("0");
        lblNumeroDocenti.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        Label sottotitoloDocenti = new Label("Ordinati alfabeticamente per cognome e nome");
        sottotitoloDocenti.setStyle("-fx-font-size: 12px; -fx-text-fill: gray;");

        VBox schedaDocenti = new VBox(6, titoloDocenti, lblNumeroDocenti, sottotitoloDocenti);
        schedaDocenti.setAlignment(Pos.CENTER_LEFT);
        schedaDocenti.setPadding(new Insets(16));
        schedaDocenti.setStyle("-fx-background-color: white; -fx-border-color: lightgray; -fx-border-width: 1;");
        HBox.setHgrow(schedaDocenti, Priority.ALWAYS);

        // Scheda Prenotazioni
        Label titoloPrenotazioni = new Label("PRENOTAZIONI IN ARCHIVIO");
        titoloPrenotazioni.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: gray;");
        lblNumeroPrenotazioni = new Label("0");
        lblNumeroPrenotazioni.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        lblSerieAttive = new Label("0 serie ricorrenti attive");
        lblSerieAttive.setStyle("-fx-font-size: 12px; -fx-text-fill: gray;");

        VBox schedaPrenotazioni = new VBox(6, titoloPrenotazioni, lblNumeroPrenotazioni, lblSerieAttive);
        schedaPrenotazioni.setAlignment(Pos.CENTER_LEFT);
        schedaPrenotazioni.setPadding(new Insets(16));
        schedaPrenotazioni.setStyle("-fx-background-color: white; -fx-border-color: lightgray; -fx-border-width: 1;");
        HBox.setHgrow(schedaPrenotazioni, Priority.ALWAYS);

        HBox rigaSchede = new HBox(16, schedaAule, schedaDocenti, schedaPrenotazioni);

        // Tabella delle prenotazioni future
        Label titoloAgenda = new Label("Agenda Prenotazioni Future");
        titoloAgenda.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        Label sottotitoloAgenda = new Label(
                "Esclusivamente prenotazioni future, ordinate cronologicamente per data (GG/MM/AAAA) e ora di inizio");
        sottotitoloAgenda.setStyle("-fx-font-size: 12px; -fx-text-fill: gray;");

        DateTimeFormatter fmtData = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_DATA);
        DateTimeFormatter fmtOra = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_ORA);

        tabellaFuture = new TableView<>();
        tabellaFuture.setPlaceholder(new Label("Nessuna prenotazione futura in programma."));

        TableColumn<Prenotazione, String> colData = new TableColumn<>("DATA");
        colData.setCellValueFactory(cella -> new SimpleStringProperty(
                cella.getValue().getFascia().getData().format(fmtData)));

        TableColumn<Prenotazione, String> colOrario = new TableColumn<>("ORARIO");
        colOrario.setCellValueFactory(cella -> new SimpleStringProperty(
                cella.getValue().getFascia().getOraInizio().format(fmtOra) + "-"
                + cella.getValue().getFascia().getOraFine().format(fmtOra)));

        TableColumn<Prenotazione, String> colAula = new TableColumn<>("AULA");
        colAula.setCellValueFactory(cella -> new SimpleStringProperty(
                cella.getValue().getAula().getCodice()));

        TableColumn<Prenotazione, String> colDocente = new TableColumn<>("DOCENTE");
        colDocente.setCellValueFactory(cella -> {
            Docente d = cella.getValue().getDocente();
            String inizialeNome = "";
            if (!d.getNome().isEmpty()) {
                inizialeNome = d.getNome().substring(0, 1) + ".";
            }
            return new SimpleStringProperty(d.getCognome() + " " + inizialeNome);
        });

        TableColumn<Prenotazione, String> colAttivita = new TableColumn<>("ATTIVITA'");
        colAttivita.setCellValueFactory(cella -> new SimpleStringProperty(
                cella.getValue().getTipo() + "  " + cella.getValue().getDenominazione()));

        TableColumn<Prenotazione, String> colStato = new TableColumn<>("STATO");
        colStato.setCellValueFactory(cella -> new SimpleStringProperty("Futura"));

        tabellaFuture.getColumns().addAll(colData, colOrario, colAula, colDocente, colAttivita, colStato);
        VBox.setVgrow(tabellaFuture, Priority.ALWAYS);

        VBox riquadroAgenda = new VBox(10, titoloAgenda, sottotitoloAgenda, tabellaFuture);
        riquadroAgenda.setPadding(new Insets(16));
        riquadroAgenda.setStyle("-fx-background-color: white; -fx-border-color: lightgray; -fx-border-width: 1;");
        VBox.setVgrow(riquadroAgenda, Priority.ALWAYS);

        getChildren().addAll(rigaSchede, riquadroAgenda);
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
        List<Prenotazione> tuttePrenotazioni = servizioPrenotazioni.elenca(new FiltroPrenotazioni());

        int capienzaTotale = 0;
        for (Aula a : aule) {
            capienzaTotale += a.getCapienza();
        }

        LocalDateTime adesso = LocalDateTime.now();
        FiltroPrenotazioni filtroDaOggi = new FiltroPrenotazioni();
        filtroDaOggi.setDataInizio(LocalDate.now());
        List<Prenotazione> candidateFuture = servizioPrenotazioni.elenca(filtroDaOggi);

        List<Prenotazione> soloFuture = new ArrayList<>();
        Set<String> codiciSerieAttive = new HashSet<>();
        for (Prenotazione p : candidateFuture) {
            if (p.isFutura(adesso)) {
                soloFuture.add(p);
                if (p.getSerie() != null) {
                    codiciSerieAttive.add(p.getSerie().getCodice());
                }
            }
        }

        lblNumeroAule.setText(String.valueOf(aule.size()));
        lblCapienzaTotale.setText("Capienza totale: " + capienzaTotale + " posti");
        lblNumeroDocenti.setText(String.valueOf(docenti.size()));
        lblNumeroPrenotazioni.setText(String.valueOf(tuttePrenotazioni.size()));
        lblSerieAttive.setText(codiciSerieAttive.size() + " serie ricorrenti attive");

        tabellaFuture.getItems().setAll(soloFuture);
    }
}
