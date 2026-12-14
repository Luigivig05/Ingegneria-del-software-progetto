/**
 * @file BarraStato.java
 * @brief Definizione della classe BarraStato.
 *
 * Modella la barra di stato permanente della finestra principale, incaricata di
 * mostrare costantemente nella parte inferiore dell'interfaccia l'esito
 * dell'ultimo salvataggio dell'archivio.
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
 * @brief Componente grafico permanente che mostra l'esito dell'ultimo salvataggio (FI6.1d, IU1.1b).
 *
 * Visualizza costantemente nella parte inferiore della finestra principale la
 * conferma dell'ultimo salvataggio dell'archivio andato a buon fine corredata di
 * data e ora, oppure la segnalazione testuale di mancato salvataggio in caso di
 * errore (UC19).
 *
 * @see FinestraPrincipale
 * @see EsitoSalvataggio
 */
public class BarraStato extends HBox {

    // Formato di data e ora dell'ultimo salvataggio 
    private static final DateTimeFormatter FORMATO_DATA_ORA =
            DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_DATA + " "
                    + FormatiDataOra.FORMATO_ORA);

    // Testi della barra
    private static final String TESTO_INIZIALE = "Esito salvataggio:";
    private static final String TESTO_RIUSCITO = "Esito salvataggio: OK";
    private static final String TESTO_FALLITO = "Esito salvataggio: Errore";
    private static final String SEPARATORE_MESSAGGIO = "- ";

    // Colori del prototipo 
    private static final Color COLORE_TESTO = Color.web("#334155");
    private static final Color COLORE_NEUTRO = Color.web("#94a3b8");
    private static final Color COLORE_RIUSCITO = Color.web("#10b981");
    private static final Color COLORE_FALLITO = Color.web("#f43f5e");
    private static final String STILE_BARRA =
            "-fx-background-color: #f1f5f9; -fx-border-color: #cbd5e1; "
            + "-fx-border-width: 1 0 0 0; -fx-font-size: 12px;";
    private static final String STILE_ESITO = "-fx-font-weight: 500;";
    private static final double RAGGIO_INDICATORE = 5;
    // File dell'archivio (lo stesso aperto da Main): la sua data di modifica è l'ultimo salvataggio riuscito
    private static final String FILE_ARCHIVIO = "archivio.dat";

    private String messaggio;
    private LocalDateTime dataOraUltimoSalvataggio;
    private Circle indicatore;
    private Label etichettaSalvataggio;
    private Label etichettaMessaggio;

    /**
     * @brief Costruttore della barra di stato (IU1.1b).
     *
     * Inizializza il componente grafico con un indicatore neutro e l'etichetta
     * iniziale. Se il file dell'archivio esiste già, mostra subito la conferma
     * dell'ultimo salvataggio con la data e l'ora della sua ultima modifica.
     *
     * @post `dataOraUltimoSalvataggio` contiene data e ora dell'ultimo
     *       salvataggio dell'archivio, oppure null se l'archivio non esiste ancora.
     */
    public BarraStato() {
        this.messaggio = TESTO_INIZIALE;
        this.dataOraUltimoSalvataggio = null;

        // Aspetto della barra inferiore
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
     * @brief Aggiorna la barra di stato in base all'esito di un salvataggio (IU1.1b, UC19).
     *
     * Se il salvataggio è riuscito, registra data e ora dell'operazione e aggiorna il
     * testo della barra con la conferma indicando data e ora; in caso di fallimento,
     * segnala il mancato salvataggio senza sovrascrivere data e ora dell'ultimo
     * salvataggio riuscito.
     *
     * @param[in] esito Esito del salvataggio dell'archivio, con data, ora e relativo messaggio.
     * @pre `esito != null`.
     * @post Se `esito.isRiuscito()` è true, `dataOraUltimoSalvataggio` vale
     *       `esito.getDataOra()` e il testo della barra riporta la conferma.
     * @post Se `esito.isRiuscito()` è false, il testo della barra segnala il mancato
     *       salvataggio mantenendo invariato `dataOraUltimoSalvataggio`.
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
     * @brief Mostra un messaggio testuale operativo nella barra di stato.
     *
     * Visualizza un messaggio aggiuntivo nella barra senza modificare l'esito, data e
     * ora dell'ultimo salvataggio registrato.
     *
     * @param[in] messaggio Testo da visualizzare nella barra di stato.
     * @pre `messaggio != null && !messaggio.trim().isEmpty()`.
     * @post Il messaggio operativo è visualizzato nella barra di stato.
     * @post `dataOraUltimoSalvataggio` resta invariato.
     */
    public void mostraMessaggio(String messaggio) {
        etichettaMessaggio.setText(SEPARATORE_MESSAGGIO + messaggio);
    }
}