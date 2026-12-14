/**
 * @file AulaTest.java
 * @brief Test di unita' della classe Aula.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 09/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica l'interfaccia pubblica di Aula.
 *
 * Copre la validazione dei dati (FI1.1c, FI1.1d, ED1.1) con i valori limite di piano e capienza,
 * il confronto del codice senza distinzione tra maiuscole e minuscole (FI1.1b), l'aggiornamento
 * dei dati con codice invariato (FI1.2a), l'ordinamento per nome (FI1.4) e la serializzazione.
 */
public class AulaTest {

    private Aula aula; // Aula di riferimento: codice "P3", piano 1, capienza 120.

    @BeforeEach
    public void setUp() {
        aula = new Aula("P3", "Aula P3", "Edificio E", 1, 120);
    }

    // =====================================================================
    // verificaDati: dati validi
    // =====================================================================

    @Test
    public void testVerificaDatiTuttiValidi() {
        assertTrue(Aula.verificaDati("P3", "Aula P3", "Edificio E", 1, 120).isVuoto());
    }

    /** Valore limite: piano terra (0) ammesso. */
    @Test
    public void testVerificaDatiPianoTerra() {
        assertTrue(Aula.verificaDati("P3", "Aula P3", "Edificio E", 0, 120).isVuoto());
    }

    /** Valore limite: capienza minima ammessa (1). */
    @Test
    public void testVerificaDatiCapienzaMinima() {
        assertTrue(Aula.verificaDati("P3", "Aula P3", "Edificio E", 1, 1).isVuoto());
    }

    // =====================================================================
    // verificaDati: campi obbligatori (FI1.1c)
    // =====================================================================

    @Test
    public void testVerificaDatiCodiceNull() {
        ErroriValidazione errori = Aula.verificaDati(null, "Aula P3", "Edificio E", 1, 120);
        assertNotNull(errori.getMessaggio(Aula.CAMPO_CODICE));
    }

    @Test
    public void testVerificaDatiCodiceVuoto() {
        ErroriValidazione errori = Aula.verificaDati("", "Aula P3", "Edificio E", 1, 120);
        assertNotNull(errori.getMessaggio(Aula.CAMPO_CODICE));
    }

    /** Condizione speciale: un campo di soli spazi conta come non compilato. */
    @Test
    public void testVerificaDatiCodiceSoloSpazi() {
        ErroriValidazione errori = Aula.verificaDati("   ", "Aula P3", "Edificio E", 1, 120);
        assertNotNull(errori.getMessaggio(Aula.CAMPO_CODICE));
    }

    @Test
    public void testVerificaDatiNomeVuoto() {
        ErroriValidazione errori = Aula.verificaDati("P3", " ", "Edificio E", 1, 120);
        assertNotNull(errori.getMessaggio(Aula.CAMPO_NOME));
    }

    @Test
    public void testVerificaDatiEdificioNull() {
        ErroriValidazione errori = Aula.verificaDati("P3", "Aula P3", null, 1, 120);
        assertNotNull(errori.getMessaggio(Aula.CAMPO_EDIFICIO));
    }

    /** Un errore su un campo non deve segnalare errori sugli altri campi validi. */
    @Test
    public void testVerificaDatiErroreSoloSulCampoSbagliato() {
        ErroriValidazione errori = Aula.verificaDati("P3", "", "Edificio E", 1, 120);
        assertNull(errori.getMessaggio(Aula.CAMPO_CODICE));
        assertNull(errori.getMessaggio(Aula.CAMPO_EDIFICIO));
        assertNull(errori.getMessaggio(Aula.CAMPO_PIANO));
        assertNull(errori.getMessaggio(Aula.CAMPO_CAPIENZA));
    }
    
    // =====================================================================
    // verificaDati: testi composti solo da punteggiatura o simboli (ED1.1)
    // =====================================================================

    /** Condizione speciale: un codice di un solo simbolo (".") non e' ammesso. */
    @Test
    public void testVerificaDatiCodiceSoloPunteggiatura() {
        ErroriValidazione errori = Aula.verificaDati(".", "Aula P3", "Edificio E", 1, 120);
        assertNotNull(errori.getMessaggio(Aula.CAMPO_CODICE));
    }

    @Test
    public void testVerificaDatiNomeSoloSimboli() {
        ErroriValidazione errori = Aula.verificaDati("P3", "--- !!", "Edificio E", 1, 120);
        assertNotNull(errori.getMessaggio(Aula.CAMPO_NOME));
    }

    @Test
    public void testVerificaDatiEdificioSoloSimboli() {
        ErroriValidazione errori = Aula.verificaDati("P3", "Aula P3", "#@*", 1, 120);
        assertNotNull(errori.getMessaggio(Aula.CAMPO_EDIFICIO));
    }

    /** Il campo vuoto e il campo di soli simboli producono messaggi diversi. */
    @Test
    public void testVerificaDatiMessaggiCodiceDistinti() {
        String vuoto = Aula.verificaDati("", "Aula P3", "Edificio E", 1, 120).getMessaggio(Aula.CAMPO_CODICE);
        String simboli = Aula.verificaDati(".", "Aula P3", "Edificio E", 1, 120).getMessaggio(Aula.CAMPO_CODICE);
        assertNotEquals(vuoto, simboli);
    }

    /** Trattini, spazi, parentesi e lettere accentate sono ammessi insieme a lettere e cifre. */
    @Test
    public void testVerificaDatiTestiConTrattiniESimboliAmmessi() {
        assertTrue(Aula.verificaDati("LAB-S2", "Aula F1 - Ventre (Lab.)", "Edificio F3 - Città", 1, 120).isVuoto());
    }

    /** Valore limite: un codice di una sola cifra e' ammesso. */
    @Test
    public void testVerificaDatiCodiceUnaCifra() {
        assertTrue(Aula.verificaDati("7", "Aula 7", "Edificio E", 1, 120).isVuoto());
    }

    // =====================================================================
    // verificaDati: piano e capienza (ED1.1, FI1.1d)
    // =====================================================================

    /** Valore limite: il piano minimo ammesso (-2) e' valido. */
    @Test
    public void testVerificaDatiPianoMinimo() {
        assertTrue(Aula.verificaDati("P3", "Aula P3", "Edificio E", -2, 120).isVuoto());
    }

    /** Valore limite: il piano massimo ammesso (5) e' valido. */
    @Test
    public void testVerificaDatiPianoMassimo() {
        assertTrue(Aula.verificaDati("P3", "Aula P3", "Edificio E", 5, 120).isVuoto());
    }

    /** Valore limite: il primo piano sotto il minimo (-3) non e' ammesso. */
    @Test
    public void testVerificaDatiPianoSottoMinimo() {
        ErroriValidazione errori = Aula.verificaDati("P3", "Aula P3", "Edificio E", -3, 120);
        assertNotNull(errori.getMessaggio(Aula.CAMPO_PIANO));
    }

    /** Valore limite: il primo piano sopra il massimo (6) non e' ammesso. */
    @Test
    public void testVerificaDatiPianoSopraMassimo() {
        ErroriValidazione errori = Aula.verificaDati("P3", "Aula P3", "Edificio E", 6, 120);
        assertNotNull(errori.getMessaggio(Aula.CAMPO_PIANO));
    }

    /** Valore limite: capienza zero non ammessa. */
    @Test
    public void testVerificaDatiCapienzaZero() {
        ErroriValidazione errori = Aula.verificaDati("P3", "Aula P3", "Edificio E", 1, 0);
        assertNotNull(errori.getMessaggio(Aula.CAMPO_CAPIENZA));
    }

    @Test
    public void testVerificaDatiCapienzaNegativa() {
        ErroriValidazione errori = Aula.verificaDati("P3", "Aula P3", "Edificio E", 1, -10);
        assertNotNull(errori.getMessaggio(Aula.CAMPO_CAPIENZA));
    }
    
    /** Valore limite: la capienza massima ammessa (400) e' valida. */
    @Test
    public void testVerificaDatiCapienzaMassima() {
        assertTrue(Aula.verificaDati("P3", "Aula P3", "Edificio E", 1, 400).isVuoto());
    }

    /** Valore limite: la prima capienza sopra il massimo (401) non e' ammessa. */
    @Test
    public void testVerificaDatiCapienzaSopraMassimo() {
        ErroriValidazione errori = Aula.verificaDati("P3", "Aula P3", "Edificio E", 1, 401);
        assertNotNull(errori.getMessaggio(Aula.CAMPO_CAPIENZA));
    }

    /** Condizione speciale: tutti i campi errati vengono segnalati insieme, ciascuno sul proprio campo. */
    @Test
    public void testVerificaDatiTuttiErrati() {
        ErroriValidazione errori = Aula.verificaDati(null, "", "  ", -3, 0);
        assertNotNull(errori.getMessaggio(Aula.CAMPO_CODICE));
        assertNotNull(errori.getMessaggio(Aula.CAMPO_NOME));
        assertNotNull(errori.getMessaggio(Aula.CAMPO_EDIFICIO));
        assertNotNull(errori.getMessaggio(Aula.CAMPO_PIANO));
        assertNotNull(errori.getMessaggio(Aula.CAMPO_CAPIENZA));
    }

    // =====================================================================
    // haCodice (FI1.1b)
    // =====================================================================

    @Test
    public void testHaCodiceUguale() {
        assertTrue(aula.haCodice("P3"));
    }

    /** Il confronto ignora maiuscole e minuscole. */
    @Test
    public void testHaCodiceMaiuscoleMinuscoleDiverse() {
        assertTrue(aula.haCodice("p3"));
    }

    @Test
    public void testHaCodiceDiverso() {
        assertFalse(aula.haCodice("P4"));
    }

    /** Condizione speciale: un codice che contiene quello dell'aula non e' lo stesso codice. */
    @Test
    public void testHaCodiceParziale() {
        assertFalse(aula.haCodice("P"));
        assertFalse(aula.haCodice("P31"));
    }

    @Test
    public void testHaCodiceNull() {
        assertFalse(aula.haCodice(null));
    }

    // =====================================================================
    // Costruttore, getter e aggiornaDati (FI1.2a)
    // =====================================================================

    @Test
    public void testGetterRestituisconoIValoriDelCostruttore() {
        assertEquals("P3", aula.getCodice());
        assertEquals("Aula P3", aula.getNome());
        assertEquals("Edificio E", aula.getEdificio());
        assertEquals(1, aula.getPiano());
        assertEquals(120, aula.getCapienza());
    }

    @Test
    public void testAggiornaDatiModificaICampi() {
        aula.aggiornaDati("Aula Magna", "Edificio F", 0, 300);
        assertEquals("Aula Magna", aula.getNome());
        assertEquals("Edificio F", aula.getEdificio());
        assertEquals(0, aula.getPiano());
        assertEquals(300, aula.getCapienza());
    }

    /** Il codice identificativo non cambia con l'aggiornamento dei dati. */
    @Test
    public void testAggiornaDatiMantieneIlCodice() {
        aula.aggiornaDati("Aula Magna", "Edificio F", 0, 300);
        assertEquals("P3", aula.getCodice());
    }

    // =====================================================================
    // ORDINE_PER_NOME (FI1.4)
    // =====================================================================

    @Test
    public void testOrdinePerNomeAlfabetico() {
        Aula b = new Aula("B1", "Beta", "E", 0, 10);
        Aula a = new Aula("A1", "Alfa", "E", 0, 10);
        Aula c = new Aula("C1", "Gamma", "E", 0, 10);
        List<Aula> aule = new ArrayList<>(Arrays.asList(b, c, a));
        aule.sort(Aula.ORDINE_PER_NOME);
        assertEquals(Arrays.asList(a, b, c), aule);
    }

    /** L'ordinamento non distingue maiuscole e minuscole ("aula 2" va dopo "Aula 1"). */
    @Test
    public void testOrdinePerNomeIgnoraMaiuscole() {
        Aula minuscola = new Aula("X2", "aula 2", "E", 0, 10);
        Aula maiuscola = new Aula("X1", "Aula 1", "E", 0, 10);
        List<Aula> aule = new ArrayList<>(Arrays.asList(minuscola, maiuscola));
        aule.sort(Aula.ORDINE_PER_NOME);
        assertEquals(Arrays.asList(maiuscola, minuscola), aule);
    }

    // =====================================================================
    // Serializzazione (salvataggio dell'archivio su file)
    // =====================================================================

    @Test
    public void testSerializzazioneConservaIDati() throws IOException, ClassNotFoundException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(buffer)) {
            out.writeObject(aula);
        }
        Aula letta;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(buffer.toByteArray()))) {
            letta = (Aula) in.readObject();
        }
        assertEquals(aula.getCodice(), letta.getCodice());
        assertEquals(aula.getNome(), letta.getNome());
        assertEquals(aula.getEdificio(), letta.getEdificio());
        assertEquals(aula.getPiano(), letta.getPiano());
        assertEquals(aula.getCapienza(), letta.getCapienza());
    }
}