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
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import prenotazioneaule.modello.Archivio;
import prenotazioneaule.modello.Aula;
import prenotazioneaule.modello.CalendarioAccademico;
import prenotazioneaule.modello.Docente;
import prenotazioneaule.modello.FasciaOraria;
import prenotazioneaule.modello.Prenotazione;
import prenotazioneaule.modello.TipoAttivita;
import prenotazioneaule.modello.TipoConflitto;

/**
 * @brief Test di unita' della classe PianificatoreSerie.
 *
 * Casi di test black-box ricavati dal contratto di generaOccorrenze:
 * - precondizioni: parametri non null, dati ricorrenti e validi (i casi
 *   che le violano non vengono testati);
 * - postcondizioni (oracolo): date settimanali dalla prima occorrenza alla
 *   data di termine inclusa, giorni non didattici scartati, occorrenze
 *   senza conflitti complete di codice e serie, conflitti riportati nel
 *   piano, ammissibilita' (occorrenze generate tra 1 e 30, date in
 *   conflitto non oltre il 20%), archivio senza prenotazioni aggiunte o
 *   rimosse, codici univoci.
 *
 * Classi di equivalenza e valori limite:
 * - numero di occorrenze generate: 0 (non ammissibile), 1 (limite
 *   inferiore), tipico, 30 (limite superiore), 31 (oltre il limite);
 * - data di termine: uguale alla prima data, allineata alla cadenza, non
 *   allineata;
 * - giorni non didattici: assenti, alcuni, tutti;
 * - date in conflitto: 0%, 20% esatto (limite ammesso), 25% (oltre la
 *   soglia), data con due conflitti (aula e docente) contata una volta;
 * - prenotazioni escluse: vuota, contenente la prenotazione in conflitto.
 *
 * Si usano il VerificatoreConflitti e il CalendarioAccademico reali, gia'
 * verificati dai rispettivi test (approccio bottom-up). Le date sono fisse
 * e partono da lunedi' 01/03/2027, cosi' nessuna occorrenza cade di
 * domenica, che il calendario considera sempre non didattica.
 *
 * @see PianificatoreSerie
 */
public class PianificatoreSerieTest {

    /** Data della prima occorrenza (lunedi'). */
    private static final LocalDate INIZIO = LocalDate.of(2027, 3, 1);

    // Oggetti della fixture, ricreati prima di ogni test da setUp().
    private Archivio archivio;
    private Aula aula;
    private Docente rossi;
    private Docente bianchi;
    private VerificatoreConflitti verificatore;
    /** Pianificatore con calendario senza giorni festivi (solo le domeniche). */
    private PianificatoreSerie pianificatore;

    /**
     * @brief Fixture: archivio vuoto, un'aula, due docenti e un
     *        pianificatore con calendario privo di festivita'.
     */
    @BeforeEach
    public void setUp() {
        archivio = new Archivio();
        aula = new Aula("A1", "Aula A", "Edificio E", 0, 100);
        rossi = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        bianchi = new Docente("anna.bianchi@unisa.it", "Anna", "Bianchi");
        verificatore = new VerificatoreConflitti();
        pianificatore = new PianificatoreSerie(
                new CalendarioAccademico(new HashSet<LocalDate>()), verificatore);
    }

    /**
     * @brief Metodo di supporto: data della k-esima settimana della serie.
     *
     * @param[in] settimana Numero della settimana (0 = prima occorrenza).
     * @return INIZIO + 7 * settimana giorni.
     */
    private static LocalDate settimana(int settimana) {
        return INIZIO.plusDays(7L * settimana);
    }

    /**
     * @brief Metodo di supporto: dati di una serie del docente Rossi
     *        nell'aula della fixture, dalle 09:00 alle 11:00.
     *
     * @param[in] dataTermine Data di termine della serie.
     * @return I dati della serie.
     */
    private DatiPrenotazione serieFinoA(LocalDate dataTermine) {
        FasciaOraria prima = new FasciaOraria(INIZIO, LocalTime.of(9, 0), LocalTime.of(11, 0));
        return new DatiPrenotazione(rossi, aula, "Ingegneria del Software",
                TipoAttivita.LEZIONE, prima, true, dataTermine);
    }

    /**
     * @brief Metodo di supporto: registra in archivio una prenotazione
     *        esistente, dalle 10:00 alle 12:00 della data indicata.
     *
     * @param[in] codice Codice della prenotazione.
     * @param[in] docente Docente della prenotazione.
     * @param[in] data Data della prenotazione.
     * @return La prenotazione registrata.
     */
    private Prenotazione registraEsistente(String codice, Docente docente, LocalDate data) {
        Prenotazione p = new Prenotazione(codice, aula, docente, TipoAttivita.ESAME, "Esame",
                new FasciaOraria(data, LocalTime.of(10, 0), LocalTime.of(12, 0)), null);
        archivio.aggiungiPrenotazione(p);
        return p;
    }

    /**
     * @brief Metodo di supporto: pianificatore con le festivita' indicate.
     *
     * @param[in] festivi Date non didattiche.
     * @return Il pianificatore.
     */
    private PianificatoreSerie pianificatoreConFestivi(LocalDate... festivi) {
        Set<LocalDate> giorni = new HashSet<>(Arrays.asList(festivi));
        return new PianificatoreSerie(new CalendarioAccademico(giorni), verificatore);
    }

    // ------------------------------------------------------------------
    // Generazione delle date
    // ------------------------------------------------------------------

    /**
     * UTCn.1 - Serie tipica senza festivita' ne' conflitti, con data di
     * termine allineata alla cadenza (inclusa).
     *
     * Test items: generaOccorrenze.
     * Input: serie dal 01/03/2027 al 22/03/2027 (4 settimane), archivio
     *        vuoto, escluse vuota.
     * Oracle: 4 occorrenze valide nelle date 01, 08, 15, 22 marzo, con gli
     *         stessi orari, aula, docente, tipo e denominazione dei dati;
     *         nessun conflitto, percentuale 0, piano ammissibile.
     */
    @Test
    public void testSerieTipica() {
        // Input: quattro settimane consecutive.
        PianoSerie piano = pianificatore.generaOccorrenze(serieFinoA(settimana(3)), archivio,
                Collections.<Prenotazione>emptyList());

        // Oracle: quattro occorrenze settimanali complete.
        assertEquals(4, piano.getOccorrenzeValide().size());
        for (int k = 0; k < 4; k++) {
            Prenotazione p = piano.getOccorrenzeValide().get(k);
            assertEquals(settimana(k), p.getFascia().getData());
            assertEquals(LocalTime.of(9, 0), p.getFascia().getOraInizio());
            assertEquals(LocalTime.of(11, 0), p.getFascia().getOraFine());
            assertTrue(p.getAula() == aula);
            assertTrue(p.getDocente() == rossi);
            assertEquals(TipoAttivita.LEZIONE, p.getTipo());
            assertEquals("Ingegneria del Software", p.getDenominazione());
        }
        assertTrue(piano.getConflitti().isEmpty());
        assertEquals(0.0, piano.getPercentualeConflitti());
        assertTrue(piano.isValido());
    }

    /**
     * UTCn.2 - Codici e serie delle occorrenze.
     *
     * Test items: generaOccorrenze.
     * Input: serie di 4 settimane, archivio vuoto.
     * Oracle: ogni occorrenza ha un codice non nullo e diverso dagli altri;
     *         tutte fanno riferimento alla stessa serie, con data di inizio
     *         01/03/2027 e data di termine 22/03/2027.
     */
    @Test
    public void testCodiciESerie() {
        // Input: quattro settimane consecutive.
        PianoSerie piano = pianificatore.generaOccorrenze(serieFinoA(settimana(3)), archivio,
                Collections.<Prenotazione>emptyList());

        // Oracle: codici univoci e serie comune.
        List<Prenotazione> occorrenze = piano.getOccorrenzeValide();
        Set<String> codici = new HashSet<>();
        for (Prenotazione p : occorrenze) {
            assertNotNull(p.getCodice());
            codici.add(p.getCodice());
            assertTrue(p.getSerie() == occorrenze.get(0).getSerie());
        }
        assertEquals(4, codici.size());
        assertNotNull(occorrenze.get(0).getSerie());
        assertNotNull(occorrenze.get(0).getSerie().getCodice());
        assertEquals(INIZIO, occorrenze.get(0).getSerie().getDataInizio());
        assertEquals(settimana(3), occorrenze.get(0).getSerie().getDataTermine());
    }

    /**
     * UTCn.3 - Data di termine uguale alla prima data (valore limite: una
     * sola occorrenza).
     *
     * Test items: generaOccorrenze.
     * Input: serie dal 01/03/2027 al 01/03/2027.
     * Oracle: una occorrenza valida, piano ammissibile.
     */
    @Test
    public void testUnaSolaOccorrenza() {
        // Input: serie di un solo giorno.
        PianoSerie piano = pianificatore.generaOccorrenze(serieFinoA(INIZIO), archivio,
                Collections.<Prenotazione>emptyList());

        // Oracle: una occorrenza, piano ammissibile.
        assertEquals(1, piano.getOccorrenzeValide().size());
        assertEquals(INIZIO, piano.getOccorrenzeValide().get(0).getFascia().getData());
        assertTrue(piano.isValido());
    }

    /**
     * UTCn.4 - Data di termine non allineata alla cadenza settimanale.
     *
     * Test items: generaOccorrenze.
     * Input: serie dal 01/03/2027 all'11/03/2027 (10 giorni).
     * Oracle: due occorrenze (01 e 08 marzo): la data successiva (15 marzo)
     *         supera la data di termine.
     */
    @Test
    public void testDataTermineNonAllineata() {
        // Input: data di termine a meta' della seconda settimana.
        PianoSerie piano = pianificatore.generaOccorrenze(serieFinoA(INIZIO.plusDays(10)), archivio,
                Collections.<Prenotazione>emptyList());

        // Oracle: solo le date entro la data di termine.
        assertEquals(2, piano.getOccorrenzeValide().size());
        assertEquals(settimana(1), piano.getOccorrenzeValide().get(1).getFascia().getData());
    }

    /**
     * UTCn.5 - Giorno non didattico nella serie.
     *
     * Test items: generaOccorrenze.
     * Input: serie di 4 settimane; calendario con l'08/03/2027 festivo.
     * Oracle: 3 occorrenze valide (01, 15, 22 marzo); la data festiva non
     *         e' ne' un'occorrenza ne' un conflitto; percentuale 0, piano
     *         ammissibile.
     */
    @Test
    public void testGiornoNonDidatticoScartato() {
        // Input: la seconda settimana cade in un giorno festivo.
        PianoSerie piano = pianificatoreConFestivi(settimana(1)).generaOccorrenze(
                serieFinoA(settimana(3)), archivio, Collections.<Prenotazione>emptyList());

        // Oracle: la data festiva e' saltata senza contare come conflitto.
        assertEquals(3, piano.getOccorrenzeValide().size());
        assertEquals(INIZIO, piano.getOccorrenzeValide().get(0).getFascia().getData());
        assertEquals(settimana(2), piano.getOccorrenzeValide().get(1).getFascia().getData());
        assertEquals(settimana(3), piano.getOccorrenzeValide().get(2).getFascia().getData());
        assertTrue(piano.getConflitti().isEmpty());
        assertEquals(0.0, piano.getPercentualeConflitti());
        assertTrue(piano.isValido());
    }

    /**
     * UTCn.6 - Tutte le date non didattiche (nessuna occorrenza generata).
     *
     * Test items: generaOccorrenze.
     * Input: serie di 2 settimane; calendario con entrambe le date festive.
     * Oracle: nessuna occorrenza ne' conflitto, percentuale 0, piano non
     *         ammissibile (UC13 flusso 9a).
     */
    @Test
    public void testNessunaOccorrenzaGenerata() {
        // Input: tutte le date della serie sono festive.
        PianoSerie piano = pianificatoreConFestivi(INIZIO, settimana(1)).generaOccorrenze(
                serieFinoA(settimana(1)), archivio, Collections.<Prenotazione>emptyList());

        // Oracle: piano vuoto e non ammissibile.
        assertTrue(piano.getOccorrenzeValide().isEmpty());
        assertTrue(piano.getConflitti().isEmpty());
        assertEquals(0.0, piano.getPercentualeConflitti());
        assertFalse(piano.isValido());
    }

    // ------------------------------------------------------------------
    // Limite di 30 occorrenze generate
    // ------------------------------------------------------------------

    /**
     * UTCn.7 - 30 occorrenze generate (valore limite ammesso).
     *
     * Test items: generaOccorrenze.
     * Input: serie dal 01/03/2027 per 30 settimane.
     * Oracle: 30 occorrenze valide, piano ammissibile.
     */
    @Test
    public void testTrentaOccorrenze() {
        // Input: trenta settimane.
        PianoSerie piano = pianificatore.generaOccorrenze(serieFinoA(settimana(29)), archivio,
                Collections.<Prenotazione>emptyList());

        // Oracle: piano ammissibile.
        assertEquals(30, piano.getOccorrenzeValide().size());
        assertTrue(piano.isValido());
    }

    /**
     * UTCn.8 - 31 occorrenze generate (oltre il limite).
     *
     * Test items: generaOccorrenze.
     * Input: serie dal 01/03/2027 per 31 settimane.
     * Oracle: piano non ammissibile (FI3.4c).
     */
    @Test
    public void testTrentunoOccorrenze() {
        // Input: trentuno settimane.
        PianoSerie piano = pianificatore.generaOccorrenze(serieFinoA(settimana(30)), archivio,
                Collections.<Prenotazione>emptyList());

        // Oracle: piano non ammissibile.
        assertFalse(piano.isValido());
    }

    /**
     * UTCn.9 - I giorni non didattici non contano nel limite di 30.
     *
     * Test items: generaOccorrenze.
     * Input: serie per 31 settimane, con l'ultima data festiva.
     * Oracle: 30 occorrenze generate e valide, piano ammissibile.
     */
    @Test
    public void testFestivoNonContaNelLimite() {
        // Input: 31 date, di cui una festiva.
        PianoSerie piano = pianificatoreConFestivi(settimana(30)).generaOccorrenze(
                serieFinoA(settimana(30)), archivio, Collections.<Prenotazione>emptyList());

        // Oracle: 30 occorrenze generate, piano ammissibile.
        assertEquals(30, piano.getOccorrenzeValide().size());
        assertTrue(piano.isValido());
    }

    // ------------------------------------------------------------------
    // Conflitti e soglia del 20%
    // ------------------------------------------------------------------

    /**
     * UTCn.10 - Date in conflitto esattamente al 20% (valore limite ammesso).
     *
     * Test items: generaOccorrenze.
     * Input: serie di 5 settimane; in archivio una prenotazione della stessa
     *        aula (docente Bianchi) il 15/03/2027 dalle 10 alle 12.
     * Oracle: 4 occorrenze valide (senza il 15 marzo), un conflitto
     *         AULA_OCCUPATA in quella data, percentuale 20, piano
     *         ammissibile.
     */
    @Test
    public void testConflittiVentiPerCento() {
        // Input: una data su cinque e' in conflitto.
        Prenotazione esistente = registraEsistente("E1", bianchi, settimana(2));

        PianoSerie piano = pianificatore.generaOccorrenze(serieFinoA(settimana(4)), archivio,
                Collections.<Prenotazione>emptyList());

        // Oracle: data saltata e piano ancora ammissibile.
        assertEquals(4, piano.getOccorrenzeValide().size());
        assertEquals(1, piano.getConflitti().size());
        assertEquals(TipoConflitto.AULA_OCCUPATA, piano.getConflitti().get(0).getTipo());
        assertEquals(settimana(2), piano.getConflitti().get(0).getData());
        assertTrue(piano.getConflitti().get(0).getPrenotazione() == esistente);
        assertEquals(20.0, piano.getPercentualeConflitti());
        assertTrue(piano.isValido());
    }

    /**
     * UTCn.11 - Date in conflitto oltre il 20%.
     *
     * Test items: generaOccorrenze.
     * Input: serie di 4 settimane; una prenotazione della stessa aula il
     *        15/03/2027.
     * Oracle: percentuale 25, piano non ammissibile (FI3.4d).
     */
    @Test
    public void testConflittiOltreSoglia() {
        // Input: una data su quattro e' in conflitto.
        registraEsistente("E1", bianchi, settimana(2));

        PianoSerie piano = pianificatore.generaOccorrenze(serieFinoA(settimana(3)), archivio,
                Collections.<Prenotazione>emptyList());

        // Oracle: soglia superata.
        assertEquals(25.0, piano.getPercentualeConflitti());
        assertFalse(piano.isValido());
    }

    /**
     * UTCn.12 - Una data con aula occupata e docente impegnato conta una
     * sola volta.
     *
     * Test items: generaOccorrenze.
     * Input: serie di 5 settimane; in archivio una prenotazione della stessa
     *        aula e dello stesso docente (Rossi) il 15/03/2027.
     * Oracle: due conflitti (AULA_OCCUPATA e DOCENTE_IMPEGNATO) nella stessa
     *         data, ma percentuale 20 (una data su cinque), piano
     *         ammissibile.
     */
    @Test
    public void testDataConDueConflittiContataUnaVolta() {
        // Input: conflitto su aula e docente nella stessa data.
        registraEsistente("E1", rossi, settimana(2));

        PianoSerie piano = pianificatore.generaOccorrenze(serieFinoA(settimana(4)), archivio,
                Collections.<Prenotazione>emptyList());

        // Oracle: due conflitti, una sola data in conflitto.
        assertEquals(2, piano.getConflitti().size());
        assertEquals(4, piano.getOccorrenzeValide().size());
        assertEquals(20.0, piano.getPercentualeConflitti());
        assertTrue(piano.isValido());
    }

    /**
     * UTCn.13 - La percentuale si calcola sulle occorrenze generate, senza i
     * giorni non didattici.
     *
     * Test items: generaOccorrenze.
     * Input: serie di 6 settimane con l'08/03/2027 festivo (5 occorrenze
     *        generate) e una prenotazione della stessa aula il 15/03/2027.
     * Oracle: percentuale 20 (1 su 5, non 1 su 6), piano ammissibile.
     */
    @Test
    public void testPercentualeSulleOccorrenzeGenerate() {
        // Input: un giorno festivo e una data in conflitto.
        registraEsistente("E1", bianchi, settimana(2));

        PianoSerie piano = pianificatoreConFestivi(settimana(1)).generaOccorrenze(
                serieFinoA(settimana(5)), archivio, Collections.<Prenotazione>emptyList());

        // Oracle: 1 data in conflitto su 5 occorrenze generate.
        assertEquals(4, piano.getOccorrenzeValide().size());
        assertEquals(20.0, piano.getPercentualeConflitti());
        assertTrue(piano.isValido());
    }

    /**
     * UTCn.14 - Prenotazione in conflitto esclusa (modifica di una serie).
     *
     * Test items: generaOccorrenze.
     * Input: serie di 4 settimane; prenotazione della stessa aula il
     *        15/03/2027, indicata tra le escluse.
     * Oracle: 4 occorrenze valide, nessun conflitto, piano ammissibile.
     */
    @Test
    public void testPrenotazioneEsclusa() {
        // Input: la prenotazione in conflitto e' tra quelle da ignorare.
        Prenotazione esistente = registraEsistente("E1", bianchi, settimana(2));

        PianoSerie piano = pianificatore.generaOccorrenze(serieFinoA(settimana(3)), archivio,
                Collections.singletonList(esistente));

        // Oracle: nessun conflitto.
        assertEquals(4, piano.getOccorrenzeValide().size());
        assertTrue(piano.getConflitti().isEmpty());
        assertTrue(piano.isValido());
    }

    // ------------------------------------------------------------------
    // Postcondizioni sull'archivio
    // ------------------------------------------------------------------

    /**
     * UTCn.15 - Nessuna prenotazione aggiunta o rimossa dall'archivio.
     *
     * Test items: generaOccorrenze, Archivio#getPrenotazioni.
     * Input: archivio con una prenotazione; serie di 4 settimane in
     *        conflitto con essa.
     * Oracle: dopo la chiamata l'archivio contiene ancora solo quella
     *         prenotazione.
     */
    @Test
    public void testArchivioSenzaPrenotazioniAggiunte() {
        // Input: pianificazione con un archivio non vuoto.
        Prenotazione esistente = registraEsistente("E1", bianchi, settimana(2));

        pianificatore.generaOccorrenze(serieFinoA(settimana(3)), archivio,
                Collections.<Prenotazione>emptyList());

        // Oracle: archivio invariato.
        assertEquals(1, archivio.getPrenotazioni().size());
        assertTrue(archivio.getPrenotazioni().get(0) == esistente);
    }

    /**
     * UTCn.16 - I contatori dei codici sono avanzati: i codici successivi
     * non coincidono con quelli usati.
     *
     * Test items: generaOccorrenze, Archivio#generaCodicePrenotazione.
     * Input: serie di 4 settimane; poi si genera un nuovo codice di
     *        prenotazione dall'archivio.
     * Oracle: il nuovo codice e' diverso dai codici delle 4 occorrenze.
     */
    @Test
    public void testCodiciSuccessiviUnivoci() {
        // Input: pianificazione, poi nuovo codice dall'archivio.
        PianoSerie piano = pianificatore.generaOccorrenze(serieFinoA(settimana(3)), archivio,
                Collections.<Prenotazione>emptyList());
        String nuovoCodice = archivio.generaCodicePrenotazione();

        // Oracle: nessun codice riutilizzato.
        List<String> usati = new ArrayList<>();
        for (Prenotazione p : piano.getOccorrenzeValide()) {
            usati.add(p.getCodice());
        }
        assertFalse(usati.contains(nuovoCodice));
    }
}
