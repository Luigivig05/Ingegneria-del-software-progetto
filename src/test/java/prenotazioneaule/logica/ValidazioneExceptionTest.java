/**
 * @file ValidazioneExceptionTest.java
 * @brief Test di unità della classe ValidazioneException.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */

package prenotazioneaule.logica;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import prenotazioneaule.modello.ErroriValidazione;

/**
 * @brief Test di unità della classe ValidazioneException.
 *
 * Casi di test black-box ricavati dal contratto del costruttore:
 * - precondizione: errori non null e non vuoto (i casi che la violano non
 *   vengono testati);
 * - postcondizioni (oracolo): getErrori() restituisce gli errori forniti;
 *   getMessage() restituisce il messaggio generico "Dati non validi".
 *
 * Classi di equivalenza sugli errori (non vuoti): valore limite, cioè
 * errori su un solo campo, e caso tipico, cioè errori su più campi.
 *
 * @see ValidazioneException
 */
public class ValidazioneExceptionTest {

    /** Messaggio generico previsto dalla postcondizione del costruttore. */
    private static final String MESSAGGIO_ATTESO = "Dati non validi";

    /** Errori su un solo campo (il contenitore più piccolo ammesso). */
    private ErroriValidazione erroreSingolo;
    /** Errori su due campi diversi. */
    private ErroriValidazione erroriMultipli;

    /**
     * @brief Fixture: prima di ogni test prepara due contenitori di errori
     *        non vuoti (precondizione del costruttore rispettata).
     */
    @BeforeEach
    public void setUp() {
        erroreSingolo = new ErroriValidazione();
        erroreSingolo.aggiungi("codice", "Il codice identificativo e' obbligatorio.");

        erroriMultipli = new ErroriValidazione();
        erroriMultipli.aggiungi("nome", "Il nome e' obbligatorio.");
        erroriMultipli.aggiungi("capienza", "La capienza deve essere maggiore di zero.");
    }

    /**
     * UTCn.1 - Riferimento agli errori con un solo campo (valore limite).
     *
     * Test items: ValidazioneException(ErroriValidazione), getErrori().
     * Input: errori con un solo campo ("codice").
     * Oracle: getErrori() restituisce lo stesso riferimento ricevuto dal
     *         costruttore.
     */
    @Test
    public void testGetErroriUnCampo() {
        // Input: eccezione creata con errori su un solo campo.
        ValidazioneException e = new ValidazioneException(erroreSingolo);

        // Oracle: stesso riferimento (confronto con ==, non con equals).
        assertTrue(e.getErrori() == erroreSingolo);
    }

    /**
     * UTCn.2 - Messaggio generico con errori su un solo campo.
     *
     * Test items: ValidazioneException(ErroriValidazione), getMessage().
     * Input: errori con un solo campo ("codice").
     * Oracle: getMessage() restituisce "Dati non validi".
     */
    @Test
    public void testMessaggioUnCampo() {
        // Input: eccezione creata con errori su un solo campo.
        ValidazioneException e = new ValidazioneException(erroreSingolo);

        // Oracle: messaggio generico.
        assertEquals(MESSAGGIO_ATTESO, e.getMessage());
    }

    /**
     * UTCn.3 - Errori su più campi (caso tipico).
     *
     * Test items: ValidazioneException(ErroriValidazione), getMessage(),
     *             getErrori().
     * Input: errori sui campi "nome" e "capienza".
     * Oracle: getMessage() restituisce lo stesso messaggio generico (non
     *         dipende dagli errori); getErrori() restituisce lo stesso
     *         riferimento, non vuoto, con il messaggio di ciascun campo.
     */
    @Test
    public void testPiuCampi() {
        // Input: eccezione creata con errori su due campi.
        ValidazioneException e = new ValidazioneException(erroriMultipli);

        // Oracle: messaggio generico e accesso agli errori di ciascun campo.
        assertEquals(MESSAGGIO_ATTESO, e.getMessage());
        assertTrue(e.getErrori() == erroriMultipli);
        assertFalse(e.getErrori().isVuoto());
        assertEquals("Il nome e' obbligatorio.", e.getErrori().getMessaggio("nome"));
        assertEquals("La capienza deve essere maggiore di zero.",
                e.getErrori().getMessaggio("capienza"));
    }
}
