/**
 * @file EsitoNotificaTest.java
 * @brief Test di unita' della classe EsitoNotifica.
 *
 * Verifica la corretta inizializzazione e restituzione dello stato di esito
 * (riuscita o fallimento della registrazione sul log) e del messaggio
 * destinato al Segretario.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 11/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author sere
 */

/**
 * @brief Test JUnit 5 per EsitoNotifica.
 *
 * @see EsitoNotifica
 * @see GestoreNotifiche
 * @see EsitoOperazione
 */
public class EsitoNotificaTest {
    
    /**
     * @brief Verifica che isRiuscita() restituisca true o false in base all'esito passato al costruttore (UC17).
     */
    @Test
    public void testIsRiuscita() {
        // Preparazione: creiamo un esito positivo e uno negativo (es. errore di scrittura sul log)
        EsitoNotifica esitoPositivo = new EsitoNotifica(true, "E-mail inviata");
        EsitoNotifica esitoNegativo = new EsitoNotifica(
                false,
                "Prenotazione salvata correttamente, ma l'e-mail di conferma non e' stata inviata"
        );

        // Esecuzione e verifica: controlliamo entrambi i valori booleani restituiti
        assertTrue(esitoPositivo.isRiuscita(), "isRiuscita() deve restituire true quando la notifica e' stata registrata");
        assertFalse(esitoNegativo.isRiuscita(), "isRiuscita() deve restituire false quando la registrazione sul log fallisce");
    }

    /**
     * @brief Verifica che getMessaggio() restituisca il messaggio destinato al Segretario senza alterazioni (NF14).
     */
    @Test
    public void testGetMessaggio() {
        // Preparazione: definiamo i messaggi previsti per esito positivo e negativo
        String messaggioConferma = "E-mail inviata";
        String messaggioAvviso = "Prenotazione salvata correttamente, ma l'e-mail di conferma non e' stata inviata";

        EsitoNotifica esitoPositivo = new EsitoNotifica(true, messaggioConferma);
        EsitoNotifica esitoNegativo = new EsitoNotifica(false, messaggioAvviso);

        // Esecuzione e verifica: i testi letti devono coincidere con quelli forniti al costruttore
        assertEquals(messaggioConferma, esitoPositivo.getMessaggio(), "getMessaggio() deve restituire il messaggio di conferma passato al costruttore");
        assertEquals(messaggioAvviso, esitoNegativo.getMessaggio(), "getMessaggio() deve restituire l'avviso per il Segretario passato al costruttore");
    }

    /**
     * @brief Verifica il comportamento con un messaggio minimo valido di un solo carattere (caso limite).
     */
    @Test
    public void testMessaggioMinimoValido() {
        // Preparazione: stringa minima non vuota ammessa dalla precondizione
        String messaggioMinimo = "O";

        // Esecuzione: creiamo l'esito con un messaggio di un solo carattere
        EsitoNotifica esito = new EsitoNotifica(true, messaggioMinimo);

        // Verifica: stato e messaggio vengono conservati integralmente
        assertTrue(esito.isRiuscita());
        assertEquals(messaggioMinimo, esito.getMessaggio(), "Un messaggio minimo non vuoto deve essere conservato integralmente");
    }
    
}
