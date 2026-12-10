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
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import prenotazioneaule.modello.Archivio;
import prenotazioneaule.modello.Aula;
import prenotazioneaule.modello.Conflitto;
import prenotazioneaule.modello.Docente;
import prenotazioneaule.modello.FasciaOraria;
import prenotazioneaule.modello.Prenotazione;
import prenotazioneaule.modello.TipoAttivita;
import prenotazioneaule.modello.TipoConflitto;

/**
 * @brief Test di unita' della classe VerificatoreConflitti.
 *
 * Casi di test black-box ricavati dal contratto di trovaConflitti:
 * - precondizioni: dati e archivio non null, dati validi (i casi che le
 *   violano non vengono testati);
 * - postcondizioni (oracolo): lista non null dei conflitti per aula e per
 *   docente, fasce consecutive ammesse, prenotazioni escluse ignorate,
 *   archivio non modificato.
 *
 * Classi di equivalenza e valori limite:
 * - risorsa in comune con la prenotazione esistente: stessa aula, stesso
 *   docente, entrambi, nessuno;
 * - relazione tra le fasce: sovrapposte (parzialmente, contenuta,
 *   contenente), consecutive prima e dopo (limiti senza conflitto),
 *   sovrapposte di una sola ora (limite con conflitto), stessa fascia in
 *   un'altra data;
 * - prenotazioni escluse: null, vuota, contenente la prenotazione in
 *   conflitto (stesso oggetto o oggetto diverso con lo stesso codice),
 *   contenente solo una di piu' prenotazioni in conflitto.
 *
 * Le date sono fisse: il controllo delle sovrapposizioni non dipende dal
 * momento corrente.
 *
 * @see VerificatoreConflitti
 */
public class VerificatoreConflittiTest {

    /** Data comune delle fasce usate nei test. */
    private static final LocalDate DATA = LocalDate.of(2027, 3, 10);

    // Oggetti della fixture, ricreati prima di ogni test da setUp().
    private VerificatoreConflitti verificatore;
    private Archivio archivio;
    private Aula aulaA;
    private Aula aulaB;
    private Docente rossi;
    private Docente bianchi;
    /** Prenotazione gia' registrata: aula A, docente Rossi, DATA 09:00-11:00. */
    private Prenotazione esistente;

    /**
     * @brief Fixture: archivio con una sola prenotazione registrata (aula A,
     *        docente Rossi, 10/03/2027 dalle 09:00 alle 11:00) e una seconda
     *        aula e un secondo docente liberi.
     */
    @BeforeEach
    public void setUp() {
        verificatore = new VerificatoreConflitti();
        aulaA = new Aula("A1", "Aula A", "Edificio E", 0, 100);
        aulaB = new Aula("B1", "Aula B", "Edificio E", 1, 50);
        rossi = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        bianchi = new Docente("anna.bianchi@unisa.it", "Anna", "Bianchi");

        archivio = new Archivio();
        esistente = new Prenotazione("P1", aulaA, rossi, TipoAttivita.LEZIONE,
                "Ingegneria del Software", fascia(9, 11), null);
        archivio.aggiungiPrenotazione(esistente);
    }

    /**
     * @brief Metodo di supporto: fascia in DATA con le ore intere indicate.
     *
     * @param[in] inizio Ora di inizio.
     * @param[in] fine Ora di fine.
     * @return La fascia oraria.
     */
    private static FasciaOraria fascia(int inizio, int fine) {
        return new FasciaOraria(DATA, LocalTime.of(inizio, 0), LocalTime.of(fine, 0));
    }

    /**
     * @brief Metodo di supporto: dati di una prenotazione singola valida.
     *
     * @param[in] aula Aula richiesta.
     * @param[in] docente Docente responsabile.
     * @param[in] fascia Fascia oraria richiesta.
     * @return I dati della prenotazione candidata.
     */
    private static DatiPrenotazione dati(Aula aula, Docente docente, FasciaOraria fascia) {
        return new DatiPrenotazione(docente, aula, "Seminario", TipoAttivita.SEMINARIO,
                fascia, false, null);
    }

    // ------------------------------------------------------------------
    // Nessun conflitto
    // ------------------------------------------------------------------

    /**
     * UTCn.1 - Archivio senza prenotazioni.
     *
     * Test items: trovaConflitti.
     * Input: archivio vuoto; candidata aula A, Rossi, 09-11.
     * Oracle: lista non null e vuota.
     */
    @Test
    public void testArchivioVuoto() {
        // Input: archivio vuoto.
        List<Conflitto> conflitti = verificatore.trovaConflitti(
                dati(aulaA, rossi, fascia(9, 11)), new Archivio(), null);

        // Oracle: nessun conflitto.
        assertNotNull(conflitti);
        assertTrue(conflitti.isEmpty());
    }

    /**
     * UTCn.2 - Fasce sovrapposte ma aula e docente diversi.
     *
     * Test items: trovaConflitti.
     * Input: candidata aula B, Bianchi, 10-12.
     * Oracle: lista vuota.
     */
    @Test
    public void testRisorseDiverse() {
        // Input: nessuna risorsa in comune con la prenotazione esistente.
        List<Conflitto> conflitti = verificatore.trovaConflitti(
                dati(aulaB, bianchi, fascia(10, 12)), archivio, null);

        // Oracle: nessun conflitto.
        assertTrue(conflitti.isEmpty());
    }

    /**
     * UTCn.3 - Fascia consecutiva successiva (valore limite: la nuova
     * inizia quando l'esistente finisce).
     *
     * Test items: trovaConflitti.
     * Input: candidata aula A, Rossi, 11-13.
     * Oracle: lista vuota.
     */
    @Test
    public void testFasciaConsecutivaDopo() {
        // Input: stessa aula e stesso docente, fascia subito dopo.
        List<Conflitto> conflitti = verificatore.trovaConflitti(
                dati(aulaA, rossi, fascia(11, 13)), archivio, null);

        // Oracle: le fasce consecutive non sono in conflitto.
        assertTrue(conflitti.isEmpty());
    }

    /**
     * UTCn.4 - Fascia consecutiva precedente (valore limite: la nuova
     * finisce quando l'esistente inizia).
     *
     * Test items: trovaConflitti.
     * Input: candidata aula A, Rossi, 08-09.
     * Oracle: lista vuota.
     */
    @Test
    public void testFasciaConsecutivaPrima() {
        // Input: stessa aula e stesso docente, fascia subito prima.
        List<Conflitto> conflitti = verificatore.trovaConflitti(
                dati(aulaA, rossi, fascia(8, 9)), archivio, null);

        // Oracle: le fasce consecutive non sono in conflitto.
        assertTrue(conflitti.isEmpty());
    }

    /**
     * UTCn.5 - Stessa fascia oraria in un'altra data.
     *
     * Test items: trovaConflitti.
     * Input: candidata aula A, Rossi, 09-11 del giorno successivo.
     * Oracle: lista vuota.
     */
    @Test
    public void testStessaFasciaAltraData() {
        // Input: stessi orari, data diversa.
        FasciaOraria altroGiorno = fascia(9, 11).conData(DATA.plusDays(1));
        List<Conflitto> conflitti = verificatore.trovaConflitti(
                dati(aulaA, rossi, altroGiorno), archivio, null);

        // Oracle: nessun conflitto.
        assertTrue(conflitti.isEmpty());
    }

    // ------------------------------------------------------------------
    // Conflitti per aula e per docente
    // ------------------------------------------------------------------

    /**
     * UTCn.6 - Stessa aula, docente diverso, fasce sovrapposte.
     *
     * Test items: trovaConflitti.
     * Input: candidata aula A, Bianchi, 10-12.
     * Oracle: un conflitto AULA_OCCUPATA, nella data della candidata, con
     *         la prenotazione esistente.
     */
    @Test
    public void testAulaOccupata() {
        // Input: aula gia' occupata da un altro docente.
        List<Conflitto> conflitti = verificatore.trovaConflitti(
                dati(aulaA, bianchi, fascia(10, 12)), archivio, null);

        // Oracle: un solo conflitto per aula.
        assertEquals(1, conflitti.size());
        assertEquals(TipoConflitto.AULA_OCCUPATA, conflitti.get(0).getTipo());
        assertEquals(DATA, conflitti.get(0).getData());
        assertTrue(conflitti.get(0).getPrenotazione() == esistente);
    }

    /**
     * UTCn.7 - Aula diversa, stesso docente, fasce sovrapposte.
     *
     * Test items: trovaConflitti.
     * Input: candidata aula B, Rossi, 10-12.
     * Oracle: un conflitto DOCENTE_IMPEGNATO con la prenotazione esistente.
     */
    @Test
    public void testDocenteImpegnato() {
        // Input: docente gia' impegnato in un'altra aula.
        List<Conflitto> conflitti = verificatore.trovaConflitti(
                dati(aulaB, rossi, fascia(10, 12)), archivio, null);

        // Oracle: un solo conflitto per docente.
        assertEquals(1, conflitti.size());
        assertEquals(TipoConflitto.DOCENTE_IMPEGNATO, conflitti.get(0).getTipo());
        assertTrue(conflitti.get(0).getPrenotazione() == esistente);
    }

    /**
     * UTCn.8 - Stessa aula e stesso docente, fasce sovrapposte.
     *
     * Test items: trovaConflitti.
     * Input: candidata aula A, Rossi, 10-12.
     * Oracle: due conflitti sulla stessa prenotazione, uno AULA_OCCUPATA e
     *         uno DOCENTE_IMPEGNATO.
     */
    @Test
    public void testAulaEDocenteInConflitto() {
        // Input: entrambe le risorse in comune.
        List<Conflitto> conflitti = verificatore.trovaConflitti(
                dati(aulaA, rossi, fascia(10, 12)), archivio, null);

        // Oracle: un conflitto per ciascun tipo.
        assertEquals(2, conflitti.size());
        assertEquals(TipoConflitto.AULA_OCCUPATA, conflitti.get(0).getTipo());
        assertEquals(TipoConflitto.DOCENTE_IMPEGNATO, conflitti.get(1).getTipo());
        assertTrue(conflitti.get(0).getPrenotazione() == esistente);
        assertTrue(conflitti.get(1).getPrenotazione() == esistente);
    }

    /**
     * UTCn.9 - Sovrapposizione di una sola ora (valore limite con
     * conflitto).
     *
     * Test items: trovaConflitti.
     * Input: candidata aula A, Bianchi, 08-10 (si sovrappone dalle 09 alle 10).
     * Oracle: un conflitto AULA_OCCUPATA.
     */
    @Test
    public void testSovrapposizioneUnOra() {
        // Input: la candidata termina un'ora dopo l'inizio dell'esistente.
        List<Conflitto> conflitti = verificatore.trovaConflitti(
                dati(aulaA, bianchi, fascia(8, 10)), archivio, null);

        // Oracle: c'e' conflitto.
        assertEquals(1, conflitti.size());
        assertEquals(TipoConflitto.AULA_OCCUPATA, conflitti.get(0).getTipo());
    }

    /**
     * UTCn.10 - Fascia candidata contenuta nell'esistente.
     *
     * Test items: trovaConflitti.
     * Input: candidata aula A, Bianchi, 09-10.
     * Oracle: un conflitto AULA_OCCUPATA.
     */
    @Test
    public void testFasciaContenuta() {
        // Input: la candidata cade dentro la fascia esistente.
        List<Conflitto> conflitti = verificatore.trovaConflitti(
                dati(aulaA, bianchi, fascia(9, 10)), archivio, null);

        // Oracle: c'e' conflitto.
        assertEquals(1, conflitti.size());
        assertEquals(TipoConflitto.AULA_OCCUPATA, conflitti.get(0).getTipo());
    }

    /**
     * UTCn.11 - Fascia candidata che contiene l'esistente.
     *
     * Test items: trovaConflitti.
     * Input: candidata aula B, Rossi, 08-12.
     * Oracle: un conflitto DOCENTE_IMPEGNATO.
     */
    @Test
    public void testFasciaContenente() {
        // Input: la candidata comprende tutta la fascia esistente.
        List<Conflitto> conflitti = verificatore.trovaConflitti(
                dati(aulaB, rossi, fascia(8, 12)), archivio, null);

        // Oracle: c'e' conflitto.
        assertEquals(1, conflitti.size());
        assertEquals(TipoConflitto.DOCENTE_IMPEGNATO, conflitti.get(0).getTipo());
    }

    // ------------------------------------------------------------------
    // Prenotazioni escluse
    // ------------------------------------------------------------------

    /**
     * UTCn.12 - Prenotazione in conflitto esclusa (caso della modifica).
     *
     * Test items: trovaConflitti.
     * Input: candidata aula A, Rossi, 10-12; escluse = [prenotazione
     *        esistente].
     * Oracle: lista vuota.
     */
    @Test
    public void testPrenotazioneEsclusa() {
        // Input: la prenotazione esistente e' quella in modifica.
        List<Conflitto> conflitti = verificatore.trovaConflitti(
                dati(aulaA, rossi, fascia(10, 12)), archivio,
                Collections.singletonList(esistente));

        // Oracle: nessun conflitto con se stessa.
        assertTrue(conflitti.isEmpty());
    }

    /**
     * UTCn.13 - Prenotazione esclusa indicata con un oggetto diverso ma con
     * lo stesso codice (es. proveniente da una copia dell'archivio).
     *
     * Test items: trovaConflitti.
     * Input: candidata aula A, Rossi, 10-12; escluse = [nuovo oggetto
     *        Prenotazione con codice "P1", uguale a quello dell'esistente].
     * Oracle: lista vuota: l'esclusione avviene per codice, non per
     *         riferimento.
     */
    @Test
    public void testEsclusaPerCodice() {
        // Input: oggetto distinto che rappresenta la stessa prenotazione (stesso codice).
        Prenotazione stessaPrenotazione = new Prenotazione("P1", aulaA, rossi, TipoAttivita.LEZIONE,
                "Ingegneria del Software", fascia(9, 11), null);
        List<Conflitto> conflitti = verificatore.trovaConflitti(
                dati(aulaA, rossi, fascia(10, 12)), archivio,
                Collections.singletonList(stessaPrenotazione));

        // Oracle: la prenotazione con lo stesso codice e' ignorata.
        assertTrue(conflitti.isEmpty());
    }

    /**
     * UTCn.14 - Collezione di escluse vuota.
     *
     * Test items: trovaConflitti.
     * Input: candidata aula A, Rossi, 10-12; escluse = lista vuota.
     * Oracle: due conflitti, come senza esclusioni.
     */
    @Test
    public void testEscluseVuota() {
        // Input: nessuna prenotazione da ignorare.
        List<Conflitto> conflitti = verificatore.trovaConflitti(
                dati(aulaA, rossi, fascia(10, 12)), archivio, new ArrayList<Prenotazione>());

        // Oracle: i conflitti sono rilevati normalmente.
        assertEquals(2, conflitti.size());
    }

    /**
     * UTCn.15 - Piu' prenotazioni in conflitto, una sola esclusa.
     *
     * Test items: trovaConflitti.
     * Input: oltre all'esistente, una seconda prenotazione (aula B, Rossi,
     *        10-12) e una terza in un altro giorno (aula A, Rossi); candidata
     *        aula A, Rossi, 10-11; escluse = [prenotazione esistente].
     * Oracle: un solo conflitto, DOCENTE_IMPEGNATO, con la seconda
     *         prenotazione; l'esistente (esclusa) e la terza (altro giorno)
     *         non generano conflitti.
     */
    @Test
    public void testPiuPrenotazioniUnaEsclusa() {
        // Input: tre prenotazioni registrate, una delle quali esclusa.
        Prenotazione seconda = new Prenotazione("P2", aulaB, rossi, TipoAttivita.ESAME,
                "Analisi I", fascia(10, 12), null);
        Prenotazione terza = new Prenotazione("P3", aulaA, rossi, TipoAttivita.LEZIONE,
                "Ingegneria del Software", fascia(9, 11).conData(DATA.plusDays(7)), null);
        archivio.aggiungiPrenotazione(seconda);
        archivio.aggiungiPrenotazione(terza);

        List<Conflitto> conflitti = verificatore.trovaConflitti(
                dati(aulaA, rossi, fascia(10, 11)), archivio,
                Collections.singletonList(esistente));

        // Oracle: solo il conflitto con la seconda prenotazione.
        assertEquals(1, conflitti.size());
        assertEquals(TipoConflitto.DOCENTE_IMPEGNATO, conflitti.get(0).getTipo());
        assertTrue(conflitti.get(0).getPrenotazione() == seconda);
    }

    // ------------------------------------------------------------------
    // Postcondizione: archivio non modificato
    // ------------------------------------------------------------------

    /**
     * UTCn.16 - trovaConflitti non modifica l'archivio.
     *
     * Test items: trovaConflitti, Archivio#getPrenotazioni.
     * Input: candidata aula A, Rossi, 10-12 (in conflitto).
     * Oracle: dopo la chiamata l'archivio contiene ancora solo la
     *         prenotazione esistente.
     */
    @Test
    public void testArchivioNonModificato() {
        // Input: verifica di una candidata in conflitto.
        verificatore.trovaConflitti(dati(aulaA, rossi, fascia(10, 12)), archivio, null);

        // Oracle: l'archivio e' invariato.
        assertEquals(1, archivio.getPrenotazioni().size());
        assertTrue(archivio.getPrenotazioni().get(0) == esistente);
    }
}

