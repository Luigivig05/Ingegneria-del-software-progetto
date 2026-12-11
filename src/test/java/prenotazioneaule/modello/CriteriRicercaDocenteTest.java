/**
 * @file CriteriRicercaDocenteTest.java
 * @brief Test di unità della classe CriteriRicercaDocente.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 11/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author giorg
 * 
 * @brief Casi di test per la classe CriteriRicercaDocente (FI2.5a-FI2.5c).
 *
 * Verifica il comportamento del metodo soddisfattoDa in tutti gli scenari previsti:
 * ricerca senza filtri, filtraggio parziale e case-insensitive su cognome ed e-mail
 * istituzionale, combinazione di piu' criteri contemporaneamente e invarianza dello stato.
 */

public class CriteriRicercaDocenteTest {
    
    private Docente docenteRossi;   // Docente di riferimento: mrossi@unisa.it, Mario Rossi.
    private Docente docenteBianchi; // Secondo docente: lbianchi@unisa.it, Laura Bianchi.
    
    @BeforeEach
    public void setUp() {
        docenteRossi = new Docente("mrossi@unisa.it", "Mario", "Rossi");
        docenteBianchi = new Docente("lbianchi@unisa.it", "Laura", "Bianchi");
    }

    // -----------------------------------------------------------------
    //          Nessun filtro attivo (FI2.5a)
    // -----------------------------------------------------------------

    // Con tutti i criteri impostati a null qualsiasi docente soddisfa il filtro.
    @Test
    public void testNessunFiltroAttivo() {
        CriteriRicercaDocente criteri = new CriteriRicercaDocente(null, null);

        assertTrue(criteri.soddisfattoDa(docenteRossi));
        assertTrue(criteri.soddisfattoDa(docenteBianchi));
    }

    // -----------------------------------------------------------------
    //          Filtro per cognome (FI2.5b)
    // -----------------------------------------------------------------

    @Test
    public void testFiltroCognomeCorrispondenzaEsatta() {
        CriteriRicercaDocente criteri = new CriteriRicercaDocente("Rossi", null);

        assertTrue(criteri.soddisfattoDa(docenteRossi));
        assertFalse(criteri.soddisfattoDa(docenteBianchi));
    }

    @Test
    public void testFiltroCognomeParzialeESenzaDistinzioneMaiuscole() {
        CriteriRicercaDocente criteri = new CriteriRicercaDocente("bian", null);

        assertFalse(criteri.soddisfattoDa(docenteRossi));
        assertTrue(criteri.soddisfattoDa(docenteBianchi));
    }

    @Test
    public void testFiltroCognomeNonCorrispondente() {
        CriteriRicercaDocente criteri = new CriteriRicercaDocente("Verdi", null);

        assertFalse(criteri.soddisfattoDa(docenteRossi));
        assertFalse(criteri.soddisfattoDa(docenteBianchi));
    }

    // -----------------------------------------------------------------
    //          Filtro per e-mail istituzionale (FI2.5c)
    // -----------------------------------------------------------------

    @Test
    public void testFiltroEmailParzialeESenzaDistinzioneMaiuscole() {
        CriteriRicercaDocente criteri = new CriteriRicercaDocente(null, "MROSSI");

        assertTrue(criteri.soddisfattoDa(docenteRossi));
        assertFalse(criteri.soddisfattoDa(docenteBianchi));
    }

    @Test
    public void testFiltroEmailNonCorrispondente() {
        CriteriRicercaDocente criteri = new CriteriRicercaDocente(null, "nverdi");

        assertFalse(criteri.soddisfattoDa(docenteRossi));
        assertFalse(criteri.soddisfattoDa(docenteBianchi));
    }

    // -----------------------------------------------------------------
    //          Filtri combinati e invarianza dello stato
    // -----------------------------------------------------------------

    @Test
    public void testCombinazioneCriteriTuttiSoddisfatti() {
        CriteriRicercaDocente criteri = new CriteriRicercaDocente("ross", "mrossi@unisa");

        assertTrue(criteri.soddisfattoDa(docenteRossi));
        assertFalse(criteri.soddisfattoDa(docenteBianchi));
    }

    /** Basta che uno solo dei criteri attivi non sia soddisfatto per escludere il docente. */
    @Test
    public void testCombinazioneCriteriUnoNonSoddisfatto() {
        // Cognome corrisponde a docenteRossi, ma l'e-mail non corrisponde
        CriteriRicercaDocente emailDiversa = new CriteriRicercaDocente("Rossi", "lbianchi");
        assertFalse(emailDiversa.soddisfattoDa(docenteRossi));

        // E-mail corrisponde a docenteRossi, ma il cognome non corrisponde
        CriteriRicercaDocente cognomeDiverso = new CriteriRicercaDocente("Bianchi", "mrossi");
        assertFalse(cognomeDiverso.soddisfattoDa(docenteRossi));
    }

    /** Verifica la postcondizione: valutare il criterio non modifica ne' il criterio ne' il docente. */
    @Test
    public void testSoddisfattoDaNonModificaLoStato() {
        CriteriRicercaDocente criteri = new CriteriRicercaDocente("Rossi", "mrossi@unisa.it");

        assertTrue(criteri.soddisfattoDa(docenteRossi));
        assertTrue(criteri.soddisfattoDa(docenteRossi));
        assertEquals("mrossi@unisa.it", docenteRossi.getEmail());
        assertEquals("Mario", docenteRossi.getNome());
        assertEquals("Rossi", docenteRossi.getCognome());
    }
}