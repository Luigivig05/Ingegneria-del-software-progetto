/**
 * @file ErroriValidazioneTest.java
 * @brief Test di unita' della classe ErroriValidazione.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 08/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica l'interfaccia pubblica di ErroriValidazione.
 *
 * Copre la registrazione degli errori, la vista aggregata e l'accesso per singolo campo,
 * incluse le condizioni speciali: contenitore vuoto, campo mai registrato,
 * secondo errore sullo stesso campo e ordine dei messaggi.
 */
public class ErroriValidazioneTest {

    private ErroriValidazione errori;

    @BeforeEach
    public void setUp() {
        errori = new ErroriValidazione();
    }

    // ---------------------------------------------------------------- isVuoto

    @Test
    public void testIsVuotoAppenaCreato() {
        assertTrue(errori.isVuoto());
    }

    @Test
    public void testIsVuotoDopoAggiunta() {
        errori.aggiungi("codice", "Il codice e' obbligatorio");
        assertFalse(errori.isVuoto());
    }

    // ---------------------------------------------------- getMessaggio(campo)

    @Test
    public void testGetMessaggioCampoRegistrato() {
        errori.aggiungi("codice", "Il codice e' obbligatorio");
        assertEquals("Il codice e' obbligatorio", errori.getMessaggio("codice"));
    }

    @Test
    public void testGetMessaggioCampoNonRegistrato() {
        errori.aggiungi("codice", "Il codice e' obbligatorio");
        assertNull(errori.getMessaggio("nome"));
    }

    /** Condizione speciale: interrogazione di un contenitore senza errori. */
    @Test
    public void testGetMessaggioCampoSuContenitoreVuoto() {
        assertNull(errori.getMessaggio("codice"));
    }

    /** Condizione speciale: un secondo errore sullo stesso campo non sostituisce il primo. */
    @Test
    public void testAggiungiStessoCampoMantieneIlPrimoMessaggio() {
        errori.aggiungi("capienza", "La capienza e' obbligatoria");
        errori.aggiungi("capienza", "La capienza deve essere positiva");
        assertEquals("La capienza e' obbligatoria", errori.getMessaggio("capienza"));
    }

    @Test
    public void testCampiDistintiSonoIndipendenti() {
        errori.aggiungi("nome", "Il nome e' obbligatorio");
        errori.aggiungi("piano", "Il piano non e' valido");
        assertEquals("Il nome e' obbligatorio", errori.getMessaggio("nome"));
        assertEquals("Il piano non e' valido", errori.getMessaggio("piano"));
    }

    // ------------------------------------------------------ getMessaggio()

    @Test
    public void testGetMessaggioAggregatoVuoto() {
        assertEquals("", errori.getMessaggio());
    }

    @Test
    public void testGetMessaggioAggregatoUnSoloErrore() {
        errori.aggiungi("email", "Email non valida");
        assertEquals("Email non valida", errori.getMessaggio());
    }

    /** I messaggi devono comparire nell'ordine dei campi del modulo. */
    @Test
    public void testGetMessaggioAggregatoRispettaOrdineDiInserimento() {
        errori.aggiungi("nome", "Errore nome");
        errori.aggiungi("cognome", "Errore cognome");
        errori.aggiungi("email", "Errore email");
        assertEquals("Errore nome\nErrore cognome\nErrore email", errori.getMessaggio());
    }

    @Test
    public void testGetMessaggioAggregatoNonDuplicaCampoRipetuto() {
        errori.aggiungi("nome", "Primo");
        errori.aggiungi("nome", "Secondo");
        errori.aggiungi("cognome", "Errore cognome");
        assertEquals("Primo\nErrore cognome", errori.getMessaggio());
    }

    /** Verifica le postcondizioni "lo stato rimane invariato" dei metodi di lettura. */
    @Test
    public void testLettureNonModificanoLoStato() {
        errori.aggiungi("nome", "Errore nome");
        errori.getMessaggio();
        errori.getMessaggio("nome");
        errori.isVuoto();
        assertFalse(errori.isVuoto());
        assertEquals("Errore nome", errori.getMessaggio());
    }
}