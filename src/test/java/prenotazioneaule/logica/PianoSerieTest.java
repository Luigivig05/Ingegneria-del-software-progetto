/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 *
 * @author rizzi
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
 * @brief Test di unita' della classe PianoSerie.
 *
 * Casi di test black-box ricavati dal contratto del costruttore:
 * - precondizioni: liste non null, 0 <= percentuale <= 100, occorrenze
 *   non vuote se il piano e' valido (i casi che le violano non vengono
 *   testati);
 * - postcondizioni (oracolo): i getter restituiscono i valori ricevuti
 *   (stessi elementi, nello stesso ordine) e il piano non puo' piu'
 *   essere modificato.
 *
 * Classi di equivalenza e valori limite:
 * - piano valido (con o senza conflitti) / piano non valido (nessuna
 *   occorrenza da registrare);
 * - percentuale: 0 (limite inferiore, nessuna occorrenza generata), 20
 *   (soglia massima ammessa), 100 (limite superiore);
 * - immutabilita': modifica della lista ricevuta dopo la creazione,
 *   tentativo di modifica della lista restituita dai getter.
 *
 * @see PianoSerie
 */
public class PianoSerieTest {

    // Oggetti della fixture, ricreati prima di ogni test da setUp().
    private Prenotazione primaOccorrenza;
    private Prenotazione secondaOccorrenza;
    private Conflitto conflittoAula;
    private Conflitto conflittoDocente;

    /**
     * @brief Fixture: due occorrenze di una serie (settimane consecutive) e
     *        due conflitti, uno per ciascun tipo, sulla stessa data.
     */
    @BeforeEach
    public void setUp() {
        Aula aula = new Aula("A1", "Aula Magna", "Edificio E", 0, 100);
        Docente docente = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        LocalDate data = LocalDate.of(2027, 3, 1);
        FasciaOraria fascia = new FasciaOraria(data, LocalTime.of(9, 0), LocalTime.of(11, 0));

        primaOccorrenza = new Prenotazione("P1", aula, docente, TipoAttivita.LEZIONE,
                "Ingegneria del Software", fascia, null);
        secondaOccorrenza = new Prenotazione("P2", aula, docente, TipoAttivita.LEZIONE,
                "Ingegneria del Software", fascia.conData(data.plusDays(7)), null);

        // Prenotazione gia' esistente che provoca i conflitti sulla terza settimana.
        Prenotazione esistente = new Prenotazione("P9", aula, docente, TipoAttivita.ESAME,
                "Analisi I", fascia.conData(data.plusDays(14)), null);
        conflittoAula = new Conflitto(data.plusDays(14), TipoConflitto.AULA_OCCUPATA, esistente);
        conflittoDocente = new Conflitto(data.plusDays(14), TipoConflitto.DOCENTE_IMPEGNATO, esistente);
    }

    /**
     * @brief Metodo di supporto: crea una lista con gli elementi indicati.
     *
     * @param[in] elementi Gli elementi da inserire, nell'ordine indicato.
     * @return Una nuova lista modificabile.
     */
    @SafeVarargs
    private static <T> List<T> lista(T... elementi) {
        List<T> risultato = new ArrayList<>();
        for (T e : elementi) {
            risultato.add(e);
        }
        return risultato;
    }

    // ------------------------------------------------------------------
    // Costruttore e getter
    // ------------------------------------------------------------------

    /**
     * UTCn.1 - Piano valido senza conflitti (caso tipico).
     *
     * Test items: PianoSerie(...), getOccorrenzeValide, getConflitti,
     *             getPercentualeConflitti, isValido.
     * Input: due occorrenze valide, nessun conflitto, percentuale 0,
     *        valido true.
     * Oracle: i getter restituiscono le due occorrenze nello stesso
     *         ordine, una lista di conflitti vuota, 0 e true.
     */
    @Test
    public void testPianoValidoSenzaConflitti() {
        // Input: piano valido senza conflitti.
        PianoSerie piano = new PianoSerie(lista(primaOccorrenza, secondaOccorrenza),
                new ArrayList<Conflitto>(), 0, true);

        // Oracle: i getter restituiscono i valori ricevuti.
        assertEquals(2, piano.getOccorrenzeValide().size());
        assertTrue(piano.getOccorrenzeValide().get(0) == primaOccorrenza);
        assertTrue(piano.getOccorrenzeValide().get(1) == secondaOccorrenza);
        assertTrue(piano.getConflitti().isEmpty());
        assertEquals(0.0, piano.getPercentualeConflitti());
        assertTrue(piano.isValido());
    }

    /**
     * UTCn.2 - Piano valido con conflitti esattamente al 20% (valore limite
     * della soglia ammessa).
     *
     * Test items: PianoSerie(...), getter.
     * Input: due occorrenze valide, due conflitti (stessa data, tipi
     *        diversi), percentuale 20, valido true.
     * Oracle: i getter restituiscono gli stessi elementi nello stesso
     *         ordine, 20 e true.
     */
    @Test
    public void testPianoValidoConConflittiAlVentiPerCento() {
        // Input: piano valido con conflitti alla soglia del 20%.
        PianoSerie piano = new PianoSerie(lista(primaOccorrenza, secondaOccorrenza),
                lista(conflittoAula, conflittoDocente), 20, true);

        // Oracle: i getter restituiscono i valori ricevuti.
        assertEquals(2, piano.getOccorrenzeValide().size());
        assertEquals(2, piano.getConflitti().size());
        assertTrue(piano.getConflitti().get(0) == conflittoAula);
        assertTrue(piano.getConflitti().get(1) == conflittoDocente);
        assertEquals(20.0, piano.getPercentualeConflitti());
        assertTrue(piano.isValido());
    }

    /**
     * UTCn.3 - Piano non valido senza occorrenze generate (valore limite:
     * percentuale 0).
     *
     * Test items: PianoSerie(...), getter.
     * Input: liste vuote, percentuale 0, valido false.
     * Oracle: liste vuote (non null), 0 e false.
     */
    @Test
    public void testPianoNonValidoSenzaOccorrenze() {
        // Input: nessuna occorrenza generata (es. solo giorni non didattici).
        PianoSerie piano = new PianoSerie(new ArrayList<Prenotazione>(),
                new ArrayList<Conflitto>(), 0, false);

        // Oracle: liste vuote ma non null, piano non valido.
        assertNotNull(piano.getOccorrenzeValide());
        assertTrue(piano.getOccorrenzeValide().isEmpty());
        assertNotNull(piano.getConflitti());
        assertTrue(piano.getConflitti().isEmpty());
        assertEquals(0.0, piano.getPercentualeConflitti());
        assertFalse(piano.isValido());
    }

    /**
     * UTCn.4 - Piano non valido con tutte le occorrenze in conflitto
     * (valore limite: percentuale 100).
     *
     * Test items: PianoSerie(...), getter.
     * Input: nessuna occorrenza valida, un conflitto, percentuale 100,
     *        valido false.
     * Oracle: lista delle occorrenze vuota, il conflitto ricevuto, 100 e
     *         false.
     */
    @Test
    public void testPianoNonValidoTuttiInConflitto() {
        // Input: l'unica occorrenza generata e' in conflitto.
        PianoSerie piano = new PianoSerie(new ArrayList<Prenotazione>(),
                lista(conflittoAula), 100, false);

        // Oracle: i getter restituiscono i valori ricevuti.
        assertTrue(piano.getOccorrenzeValide().isEmpty());
        assertEquals(1, piano.getConflitti().size());
        assertTrue(piano.getConflitti().get(0) == conflittoAula);
        assertEquals(100.0, piano.getPercentualeConflitti());
        assertFalse(piano.isValido());
    }

    // ------------------------------------------------------------------
    // Immutabilita' (postcondizione: il piano non puo' piu' essere modificato)
    // ------------------------------------------------------------------

    /**
     * UTCn.5 - Le modifiche alle liste ricevute dopo la creazione non
     * alterano il piano.
     *
     * Test items: PianoSerie(...), getOccorrenzeValide, getConflitti.
     * Input: piano creato con una occorrenza e un conflitto; poi alle
     *        liste originali si aggiunge un elemento e si svuotano.
     * Oracle: il piano contiene ancora esattamente l'occorrenza e il
     *         conflitto iniziali.
     */
    @Test
    public void testModificaListeRicevuteNonAlteraPiano() {
        // Input: piano creato, poi modifica delle liste originali.
        List<Prenotazione> occorrenze = lista(primaOccorrenza);
        List<Conflitto> conflitti = lista(conflittoAula);
        PianoSerie piano = new PianoSerie(occorrenze, conflitti, 20, true);

        occorrenze.add(secondaOccorrenza);
        conflitti.clear();

        // Oracle: il contenuto del piano e' rimasto quello iniziale.
        assertEquals(1, piano.getOccorrenzeValide().size());
        assertTrue(piano.getOccorrenzeValide().get(0) == primaOccorrenza);
        assertEquals(1, piano.getConflitti().size());
        assertTrue(piano.getConflitti().get(0) == conflittoAula);
    }

    /**
     * UTCn.6 - La lista delle occorrenze restituita non e' modificabile.
     *
     * Test items: getOccorrenzeValide().
     * Input: piano valido con una occorrenza; tentativo di aggiungere
     *        un'occorrenza alla lista restituita.
     * Oracle: viene sollevata UnsupportedOperationException e il piano
     *         contiene ancora una sola occorrenza.
     */
    @Test
    public void testOccorrenzeNonModificabili() {
        // Input: piano valido con una occorrenza.
        PianoSerie piano = new PianoSerie(lista(primaOccorrenza),
                new ArrayList<Conflitto>(), 0, true);

        // Oracle: la modifica e' rifiutata e il piano non cambia.
        try {
            piano.getOccorrenzeValide().add(secondaOccorrenza);
            fail("Era attesa una UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            assertEquals(1, piano.getOccorrenzeValide().size());
        }
    }

    /**
     * UTCn.7 - La lista dei conflitti restituita non e' modificabile.
     *
     * Test items: getConflitti().
     * Input: piano con un conflitto; tentativo di svuotare la lista
     *        restituita.
     * Oracle: viene sollevata UnsupportedOperationException e il piano
     *         contiene ancora il conflitto.
     */
    @Test
    public void testConflittiNonModificabili() {
        // Input: piano con un conflitto.
        PianoSerie piano = new PianoSerie(lista(primaOccorrenza),
                lista(conflittoAula), 20, true);

        // Oracle: la modifica e' rifiutata e il piano non cambia.
        try {
            piano.getConflitti().clear();
            fail("Era attesa una UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            assertEquals(1, piano.getConflitti().size());
        }
    }
}
