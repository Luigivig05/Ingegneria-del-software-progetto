/**
 * @file ConflittiExceptionTest.java
 * @brief Test di unità della classe ConflittiException.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */

package prenotazioneaule.logica;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import prenotazioneaule.modello.Aula;
import prenotazioneaule.modello.Conflitto;
import prenotazioneaule.modello.Docente;
import prenotazioneaule.modello.FasciaOraria;
import prenotazioneaule.modello.Prenotazione;
import prenotazioneaule.modello.TipoAttivita;
import prenotazioneaule.modello.TipoConflitto;

/**
 * @brief Test di unità della classe ConflittiException.
 *
 * Casi di test black-box ricavati dal contratto del costruttore:
 * - precondizioni: lista non null, non vuota e senza elementi null (i
 *   casi che le violano non vengono testati);
 * - postcondizioni (oracolo): getMessage() restituisce il messaggio fisso
 *   "Sovrapposizione con prenotazioni esistenti" e getConflitti()
 *   restituisce il riferimento alla lista ricevuta.
 *
 * Classi di equivalenza sulla lista (non vuota): valore limite, cioè
 * lista con un solo conflitto, e caso tipico, cioè lista con più
 * conflitti di tipo diverso.
 *
 * @see ConflittiException
 */
public class ConflittiExceptionTest {

    /** Messaggio fisso previsto dalla postcondizione del costruttore. */
    private static final String MESSAGGIO_ATTESO =
            "Sovrapposizione con prenotazioni esistenti";

    // Oggetti della fixture, ricreati prima di ogni test da setUp().
    private Conflitto conflittoAula;
    private Conflitto conflittoDocente;

    /**
     * @brief Fixture: due conflitti validi (precondizioni del costruttore di
     *        Conflitto rispettate), uno per aula occupata e uno per docente
     *        impegnato, sulla stessa prenotazione esistente.
     */
    @BeforeEach
    public void setUp() {
        // Prenotazione già registrata con cui si verificano i conflitti.
        Aula aula = new Aula("A1", "Aula Magna", "Edificio E", 0, 100);
        Docente docente = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        LocalDate data = LocalDate.of(2027, 3, 10);
        FasciaOraria fascia = new FasciaOraria(data, LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione esistente = new Prenotazione("P1", aula, docente,
                TipoAttivita.LEZIONE, "Ingegneria del Software", fascia, null);

        // Un conflitto per ciascun tipo previsto da TipoConflitto.
        conflittoAula = new Conflitto(data, TipoConflitto.AULA_OCCUPATA, esistente);
        conflittoDocente = new Conflitto(data, TipoConflitto.DOCENTE_IMPEGNATO, esistente);
    }

    /**
     * UTCn.1 - Messaggio con un solo conflitto (valore limite: lista più
     * corta ammessa).
     *
     * Test items: ConflittiException(List), getMessage().
     * Input: lista contenente un solo conflitto di tipo AULA_OCCUPATA.
     * Oracle: getMessage() restituisce
     *         "Sovrapposizione con prenotazioni esistenti".
     */
    @Test
    public void testMessaggioConUnConflitto() {
        // Input: lista con un solo conflitto.
        List<Conflitto> conflitti = new ArrayList<>();
        conflitti.add(conflittoAula);

        ConflittiException e = new ConflittiException(conflitti);

        // Oracle: messaggio fisso.
        assertEquals(MESSAGGIO_ATTESO, e.getMessage());
    }

    /**
     * UTCn.2 - Riferimento alla lista con un solo conflitto (valore limite).
     *
     * Test items: ConflittiException(List), getConflitti().
     * Input: lista contenente un solo conflitto di tipo AULA_OCCUPATA.
     * Oracle: getConflitti() restituisce lo stesso riferimento della lista
     *         passata al costruttore.
     */
    @Test
    public void testGetConflittiConUnConflitto() {
        // Input: lista con un solo conflitto.
        List<Conflitto> conflitti = new ArrayList<>();
        conflitti.add(conflittoAula);

        ConflittiException e = new ConflittiException(conflitti);

        // Oracle: stesso riferimento (confronto con ==, non con equals).
        assertTrue(e.getConflitti() == conflitti);
    }

    /**
     * UTCn.3 - Messaggio e lista con più conflitti di tipo diverso (caso
     * tipico).
     *
     * Test items: ConflittiException(List), getMessage(), getConflitti().
     * Input: lista contenente, nell'ordine, un conflitto AULA_OCCUPATA e un
     *        conflitto DOCENTE_IMPEGNATO.
     * Oracle: getMessage() restituisce il messaggio fisso (non dipende dal
     *         contenuto della lista); getConflitti() restituisce lo stesso
     *         riferimento, con i due conflitti nello stesso ordine.
     */
    @Test
    public void testPiuConflittiDiTipoDiverso() {
        // Input: lista con due conflitti di tipo diverso.
        List<Conflitto> conflitti = new ArrayList<>();
        conflitti.add(conflittoAula);
        conflitti.add(conflittoDocente);

        ConflittiException e = new ConflittiException(conflitti);

        // Oracle: messaggio fisso, stesso riferimento, stessi elementi nello stesso ordine.
        assertEquals(MESSAGGIO_ATTESO, e.getMessage());
        assertTrue(e.getConflitti() == conflitti);
        assertEquals(2, e.getConflitti().size());
        assertTrue(e.getConflitti().get(0) == conflittoAula);
        assertTrue(e.getConflitti().get(1) == conflittoDocente);
    }
}
