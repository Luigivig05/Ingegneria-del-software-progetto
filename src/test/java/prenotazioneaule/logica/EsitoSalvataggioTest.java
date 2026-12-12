/**
 * @file EsitoSalvataggioTest.java
 * @brief Test di unita' della classe EsitoSalvataggio.
 *
 * Verifica la corretta inizializzazione e restituzione dello stato di esito
 * (salvataggio riuscito o fallito), di data e ora del tentativo e del
 * messaggio destinato al Segretario per la barra di stato e gli avvisi.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 11/12/2026
 * @version 1.0
 */

package prenotazioneaule.logica;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author sere
 */

/**
 * @brief Test JUnit 5 per EsitoSalvataggio.
 *
 * @see EsitoSalvataggio
 * @see GestoreArchivio
 * @see EsitoOperazione
 */
public class EsitoSalvataggioTest {
    
    /**
     * @brief Verifica che isRiuscito() restituisca true per salvataggio completato e false in caso di errore (UC19, FI6.3a).
     */
    @Test
    public void testIsRiuscito() {
        // Preparazione: creiamo un esito positivo (UC19 passo 4) e uno negativo (UC19 flussi 2a/2b)
        LocalDateTime istante = LocalDateTime.of(2026, 12, 11, 14, 30);
        EsitoSalvataggio esitoRiuscito = new EsitoSalvataggio(
                true,
                istante,
                "Archivio salvato correttamente"
        );
        EsitoSalvataggio esitoFallito = new EsitoSalvataggio(
                false,
                istante,
                "Errore durante il salvataggio dell'archivio: operazione annullata"
        );

        // Esecuzione e verifica: controlliamo entrambi i valori booleani restituiti
        assertTrue(esitoRiuscito.isRiuscito(), "isRiuscito() deve restituire true quando il salvataggio su file e' riuscito");
        assertFalse(esitoFallito.isRiuscito(), "isRiuscito() deve restituire false quando il salvataggio su file e' fallito");
    }

    /**
     * @brief Verifica che getDataOra() restituisca data e ora del tentativo di salvataggio (FI6.1d, IU1.1b).
     */
    @Test
    public void testGetDataOra() {
        // Preparazione: definiamo data e ora esatte da mostrare nella barra di stato
        LocalDateTime dataOraAttesa = LocalDateTime.of(2026, 12, 11, 15, 45, 20);
        EsitoSalvataggio esito = new EsitoSalvataggio(
                true,
                dataOraAttesa,
                "Archivio salvato correttamente"
        );

        // Esecuzione: leggiamo data e ora dall'esito
        LocalDateTime risultato = esito.getDataOra();

        // Verifica: l'istante restituito deve coincidere esattamente con quello passato al costruttore
        assertNotNull(risultato, "getDataOra() non deve mai restituire null");
        assertEquals(dataOraAttesa, risultato, "getDataOra() deve restituire data e ora passate al costruttore");
    }

    /**
     * @brief Verifica che getMessaggio() restituisca il messaggio per il Segretario senza alterazioni (NF4, NF14).
     */
    @Test
    public void testGetMessaggio() {
        // Preparazione: messaggi comprensibili e privi di dettagli tecnici per successo e fallimento
        LocalDateTime istante = LocalDateTime.of(2026, 12, 11, 16, 0);
        String messaggioSuccesso = "Archivio salvato correttamente";
        String messaggioErrore = "Impossibile salvare l'archivio su disco. L'operazione e' stata annullata.";

        EsitoSalvataggio esitoRiuscito = new EsitoSalvataggio(true, istante, messaggioSuccesso);
        EsitoSalvataggio esitoFallito = new EsitoSalvataggio(false, istante, messaggioErrore);

        // Esecuzione e verifica: i messaggi letti devono corrispondere esattamente a quelli forniti
        assertEquals(messaggioSuccesso, esitoRiuscito.getMessaggio(), "getMessaggio() deve restituire il messaggio di conferma passato al costruttore");
        assertEquals(messaggioErrore, esitoFallito.getMessaggio(), "getMessaggio() deve restituire il messaggio di errore passato al costruttore");
    }

    /**
     * @brief Verifica il comportamento con un messaggio minimo valido di un solo carattere (caso limite).
     */
    @Test
    public void testMessaggioMinimoValido() {
        // Preparazione: stringa minima non vuota ammessa dalla precondizione
        LocalDateTime istante = LocalDateTime.of(2026, 12, 11, 16, 15);
        String messaggioMinimo = "S";

        // Esecuzione: creiamo l'esito con un messaggio di un solo carattere
        EsitoSalvataggio esito = new EsitoSalvataggio(true, istante, messaggioMinimo);

        // Verifica: stato, data/ora e messaggio vengono conservati integralmente
        assertTrue(esito.isRiuscito());
        assertEquals(istante, esito.getDataOra());
        assertEquals(messaggioMinimo, esito.getMessaggio(), "Un messaggio minimo non vuoto deve essere conservato integralmente");
    }
    
}
