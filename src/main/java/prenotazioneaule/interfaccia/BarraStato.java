/**
 * @file BarraStato.java
 * @brief Barra di stato permanente della finestra principale.
 *
 * Componente del package interfaccia che mostra costantemente, nella
 * parte inferiore della finestra principale, l'esito e l'orario
 * dell'ultimo salvataggio dell'archivio (FI6.1d, IU1.1b), con l'aspetto
 * definito dal prototipo dell'interfaccia.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 13/12/2026
 * @version 1.1
 */
package prenotazioneaule.interfaccia;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import prenotazioneaule.logica.EsitoSalvataggio;
import prenotazioneaule.modello.FormatiDataOra;

/**
 * @brief Componente grafico permanente che mostra l'esito dell'ultimo
 *        salvataggio (FI6.1d, IU1.1b).
 *
 * Mostra un indicatore circolare e il testo dell'esito:
 * - indicatore verde e "Esito salvataggio: OK (data ora)" dopo un
 *   salvataggio riuscito (UC19 passo 4);
 * - indicatore rosso e "Esito salvataggio: Errore (data ora)" dopo un
 *   salvataggio non riuscito (UC19 flussi 2a e 2b). Il messaggio di
 *   errore non compare nella barra ma viene mostrato tramite
 *   GestoreMessaggi#mostraErrore (IU3.7).
 *
 * Una sola istanza e' condivisa da FinestraPrincipale e dalle schermate,
 * che la aggiornano dopo ogni operazione che modifica l'archivio.
 * Accanto all'esito puo' mostrare un messaggio operativo (vedi
 * #mostraMessaggio).
 *
 * @see FinestraPrincipale
 * @see EsitoSalvataggio
 */
public class BarraStato extends HBox {

    /** Formato di data e ora dell'ultimo salvataggio (IU4.2, IU4.3). */
    private static final DateTimeFormatter FORMATO_DATA_ORA =
            DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_DATA + " "
                    + FormatiDataOra.FORMATO_ORA);

    // Testi della barra, come nel prototipo dell'interfaccia
    private static final String TESTO_INIZIALE = "Esito salvataggio:";
    private static final String TESTO_RIUSCITO = "Esito salvataggio: OK";
    private static final String TESTO_FALLITO = "Esito salvataggio: Errore";
    private static final String SEPARATORE_MESSAGGIO = "- ";

    // Colori del prototipo (palette slate / emerald / rose)
    private static final Color COLORE_TESTO = Color.web("#334155");
    private static final Color COLORE_NEUTRO = Color.web("#94a3b8");
    private static final Color COLORE_RIUSCITO = Color.web("#10b981");
    private static final Color COLORE_FALLITO = Color.web("#f43f5e");
    private static final String STILE_BARRA =
            "-fx-background-color: #f1f5f9; -fx-border-color: #cbd5e1; "
            + "-fx-border-width: 1 0 0 0; -fx-font-size: 12px;";
    private static final String STILE_ESITO = "-fx-font-weight: 500;";
    private static final double RAGGIO_INDICATORE = 5;
    // File dell'archivio (lo stesso aperto da Main): la sua data di modifica e' l'ultimo salvataggio riuscito
    private static final String FILE_ARCHIVIO = "archivio.dat";

    private String messaggio;
    private LocalDateTime dataOraUltimoSalvataggio;
    private Circle indicatore;
    private Label etichettaSalvataggio;
    private Label etichettaMessaggio;

    /**
     * @brief Crea la barra di stato nello stato iniziale (IU1.1b).
     *
     * Prima del primo salvataggio della sessione l'indicatore e' grigio e
     * il testo non riporta alcun esito.
     *
     * @post `getDataOraUltimoSalvataggio()` restituisce null.
     * @post Nessun messaggio operativo e' visualizzato.
     */
    public BarraStato() {
        this.messaggio = TESTO_INIZIALE;
        this.dataOraUltimoSalvataggio = null;

        // Aspetto della barra inferiore (prototipo: px-4 py-2, gap-2)
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(8);
        setPadding(new Insets(8, 16, 8, 16));
        setStyle(STILE_BARRA);

        this.indicatore = new Circle(RAGGIO_INDICATORE, COLORE_NEUTRO);

        this.etichettaSalvataggio = new Label(this.messaggio);
        this.etichettaSalvataggio.setTextFill(COLORE_TESTO);
        this.etichettaSalvataggio.setStyle(STILE_ESITO);

        this.etichettaMessaggio = new Label();
        this.etichettaMessaggio.setTextFill(COLORE_TESTO);

        getChildren().addAll(indicatore, etichettaSalvataggio, etichettaMessaggio);

        // All'avvio si mostra l'ultimo salvataggio delle sessioni precedenti, se l'archivio esiste
        Path archivio = Paths.get(FILE_ARCHIVIO);
        if (Files.exists(archivio)) {
            try {
                this.dataOraUltimoSalvataggio = LocalDateTime.ofInstant(
                        Files.getLastModifiedTime(archivio).toInstant(), ZoneId.systemDefault());
                this.messaggio = TESTO_RIUSCITO + " (" + dataOraUltimoSalvataggio.format(FORMATO_DATA_ORA) + ")";
                etichettaSalvataggio.setText(this.messaggio);
                indicatore.setFill(COLORE_RIUSCITO);
            } catch (IOException e) {
                // Data non leggibile: la barra resta nello stato iniziale
            }
        }
    }

    /**
     * @brief Aggiorna la barra in base all'esito di un salvataggio
     *        (FI6.1d, IU1.1b, UC19).
     *
     * Se il salvataggio e' riuscito registra data e ora e mostra
     * l'indicatore verde con la conferma. Se non e' riuscito mostra
     * l'indicatore rosso con la segnalazione di errore, senza modificare
     * data e ora dell'ultimo salvataggio riuscito. In entrambi i casi il
     * messaggio operativo precedente viene cancellato.
     *
     * @pre `esito != null`.
     * @post Se `esito.isRiuscito()`, `getDataOraUltimoSalvataggio()`
     *       restituisce `esito.getDataOra()` e la barra mostra
     *       "Esito salvataggio: OK" con data e ora.
     * @post Se `!esito.isRiuscito()`, la barra mostra
     *       "Esito salvataggio: Errore" con data e ora del tentativo e
     *       `getDataOraUltimoSalvataggio()` resta invariato (UC19 flussi
     *       2a e 2b).
     *
     * @param[in] esito L'esito del salvataggio, con data e ora.
     *
     * @see EsitoSalvataggio
     */
    public void aggiorna(EsitoSalvataggio esito) {
        String dataOra = "";
        if (esito.getDataOra() != null) {
            dataOra = " (" + esito.getDataOra().format(FORMATO_DATA_ORA) + ")";
        }

        if (esito.isRiuscito()) {
            this.dataOraUltimoSalvataggio = esito.getDataOra();
            this.messaggio = TESTO_RIUSCITO + dataOra;
            indicatore.setFill(COLORE_RIUSCITO);
        } else {
            // La data dell'ultimo salvataggio riuscito non viene sovrascritta
            this.messaggio = TESTO_FALLITO + dataOra;
            indicatore.setFill(COLORE_FALLITO);
        }
        etichettaSalvataggio.setText(this.messaggio);
        etichettaMessaggio.setText("");
    }

    /**
     * @brief Mostra un messaggio operativo accanto all'esito del
     *        salvataggio.
     *
     * @pre `messaggio != null && !messaggio.trim().isEmpty()`.
     * @post La barra mostra `messaggio`; l'esito e
     *       `getDataOraUltimoSalvataggio()` restano invariati.
     *
     * @param[in] messaggio Il testo da visualizzare.
     */
    public void mostraMessaggio(String messaggio) {
        etichettaMessaggio.setText(SEPARATORE_MESSAGGIO + messaggio);
    }

    /**
     * @brief Restituisce data e ora dell'ultimo salvataggio riuscito
     *        (FI6.1d, IU1.1b).
     *
     * @post Lo stato della barra non viene modificato.
     *
     * @return Data e ora dell'ultimo salvataggio riuscito della sessione,
     *         oppure null se non ne e' ancora stato effettuato alcuno.
     *
     * @see #aggiorna
     */
    public LocalDateTime getDataOraUltimoSalvataggio() {
        return dataOraUltimoSalvataggio;
    }
}