/**
 * @file CriteriRicercaAulaTest.java
 * @brief Test di unità della classe CriteriRicercaAula.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 10/12/2026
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
 * @brief Casi di test per la classe CriteriRicercaAula (FI1.5a-FI1.5d).
 *
 * Verifica il comportamento del metodo soddisfattoDa in tutti gli scenari previsti:
 * ricerca senza filtri, filtraggio parziale e case-insensitive su nome e codice,
 * controllo della capienza minima (inclusi i casi limite) e combinazione di piu'
 * criteri contemporaneamente.
 */
public class CriteriRicercaAulaTest {
    
    private Aula aulaP3; // Aula di riferimento: codice "P3", nome "Aula P3", capienza 120.
    private Aula aulaF1; // Seconda aula: codice "F1", nome "Aula Magna F1", capienza 250.
    
    @BeforeEach
    public void setUp() {
        aulaP3 = new Aula("P3", "Aula P3", "Edificio E", 1, 120);
        aulaF1 = new Aula("F1", "Aula Magna F1", "Edificio F3", 0, 250);
    }
    
    // -----------------------------------------------------------------
    //          Nessun filtro attivo (FI1.5a)
    // -----------------------------------------------------------------
    
    // Con tutti i criteri impostati a null qualsiasi aula soddisfa il filtro.
    @Test
    public void testNessunFiltroAttivo() {
        CriteriRicercaAula criteri = new CriteriRicercaAula(null, null, null);

        assertTrue(criteri.soddisfattoDa(aulaP3));
        assertTrue(criteri.soddisfattoDa(aulaF1));
    }
    
    // -----------------------------------------------------------------
    //          Filtro per nome (FI1.5b)
    // -----------------------------------------------------------------
    
    @Test
    public void testFiltroNomeCorrispondenzaEsatta() {
        CriteriRicercaAula criteri = new CriteriRicercaAula("Aula P3", null, null);

        assertTrue(criteri.soddisfattoDa(aulaP3));
        assertFalse(criteri.soddisfattoDa(aulaF1));
    }

    @Test
    public void testFiltroNomeParzialeESenzaDistinzioneMaiuscole() {
        CriteriRicercaAula criteri = new CriteriRicercaAula("magna", null, null);

        assertFalse(criteri.soddisfattoDa(aulaP3));
        assertTrue(criteri.soddisfattoDa(aulaF1));
    }

    // -----------------------------------------------------------------
    //          Filtro per codice identificativo (FI1.5c)
    // -----------------------------------------------------------------
    
    @Test
    public void testFiltroCodiceParzialeESenzaDistinzioneMaiuscole() {
        CriteriRicercaAula criteri = new CriteriRicercaAula(null, "p3", null);

        assertTrue(criteri.soddisfattoDa(aulaP3));
        assertFalse(criteri.soddisfattoDa(aulaF1));
    }

    @Test
    public void testFiltroCodiceNonCorrispondente() {
        CriteriRicercaAula criteri = new CriteriRicercaAula(null, "Z9", null);

        assertFalse(criteri.soddisfattoDa(aulaP3));
        assertFalse(criteri.soddisfattoDa(aulaF1));
    }

    // -----------------------------------------------------------------
    //          Filtro per capienza minima (FI1.5d)
    // -----------------------------------------------------------------

    @Test
    public void testFiltroCapienzaMinimaSuperata() {
        CriteriRicercaAula criteri = new CriteriRicercaAula(null, null, 150);

        assertFalse(criteri.soddisfattoDa(aulaP3));
        assertTrue(criteri.soddisfattoDa(aulaF1));
    }

    /** Valore limite--> un'aula con capienza esattamente uguale alla soglia richiesta soddisfa il criterio. */
    @Test
    public void testFiltroCapienzaMinimaValoreLimiteUguale() {
        CriteriRicercaAula criteri = new CriteriRicercaAula(null, null, 120);

        assertTrue(criteri.soddisfattoDa(aulaP3));
        assertTrue(criteri.soddisfattoDa(aulaF1));
    }

    /** Fallimento--> un solo posto in meno rispetto alla soglia fa fallire il filtro. */
    @Test
    public void testFiltroCapienzaMinimaUnPostoInMeno() {
        CriteriRicercaAula criteri = new CriteriRicercaAula(null, null, 121);

        assertFalse(criteri.soddisfattoDa(aulaP3));
        assertTrue(criteri.soddisfattoDa(aulaF1));
    }

    // -----------------------------------------------------------------
    //          Filtri combinati e invarianza dello stato
    // -----------------------------------------------------------------

    @Test
    public void testCombinazioneCriteriTuttiSoddisfatti() {
        CriteriRicercaAula criteri = new CriteriRicercaAula("magna", "f1", 200);

        assertTrue(criteri.soddisfattoDa(aulaF1));
        assertFalse(criteri.soddisfattoDa(aulaP3));
    }

    /** Basta che uno solo dei criteri attivi non sia soddisfatto per escludere l'aula. */
    @Test
    public void testCombinazioneCriteriUnoNonSoddisfatto() {
        // Nome e codice corrispondono ad aulaF1, ma la capienza richiesta (300) non è raggiunta
        CriteriRicercaAula capienzaTroppoAlta = new CriteriRicercaAula("magna", "f1", 300);
        assertFalse(capienzaTroppoAlta.soddisfattoDa(aulaF1));

        // Codice e capienza corrispondono ad aulaF1, ma il nome non corrisponde
        CriteriRicercaAula nomeDiverso = new CriteriRicercaAula("Laboratorio", "f1", 200);
        assertFalse(nomeDiverso.soddisfattoDa(aulaF1));

        // Nome e capienza corrispondono ad aulaF1, ma il codice non corrisponde
        CriteriRicercaAula codiceDiverso = new CriteriRicercaAula("magna", "P3", 200);
        assertFalse(codiceDiverso.soddisfattoDa(aulaF1));
    }

    /** Verifica la postcondizione: valutare il criterio non modifica nè il criterio nè l'aula. */
    @Test
    public void testSoddisfattoDaNonModificaLoStato() {
        CriteriRicercaAula criteri = new CriteriRicercaAula("Aula", "P3", 100);

        assertTrue(criteri.soddisfattoDa(aulaP3));
        assertTrue(criteri.soddisfattoDa(aulaP3));
        assertEquals("P3", aulaP3.getCodice());
        assertEquals("Aula P3", aulaP3.getNome());
        assertEquals(120, aulaP3.getCapienza());
    }
}