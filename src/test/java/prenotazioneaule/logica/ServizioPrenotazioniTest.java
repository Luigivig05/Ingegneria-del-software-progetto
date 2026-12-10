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

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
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
import prenotazioneaule.modello.Conflitto;
import prenotazioneaule.modello.Docente;
import prenotazioneaule.modello.FasciaOraria;
import prenotazioneaule.modello.FiltroPrenotazioni;
import prenotazioneaule.modello.Prenotazione;
import prenotazioneaule.modello.SerieRicorrente;
import prenotazioneaule.modello.TipoAttivita;
import prenotazioneaule.modello.TipoConflitto;
import prenotazioneaule.persistenza.ErrorePersistenzaException;

/**
 * @brief Test di unita' della classe ServizioPrenotazioni.
 *
 * Casi di test black-box ricavati dal contratto dei metodi:
 * - elenca: prenotazioni che soddisfano il filtro, in ordine cronologico;
 * - inserisciSingola, inserisciRicorrente: validazione, conflitti, limiti
 *   della serie (30 occorrenze, 20% di conflitti), salvataggio, notifica;
 * - modificaOccorrenza, modificaSerieFutura: aula e docente invariati,
 *   esclusione delle occorrenze modificate dal controllo dei conflitti,
 *   occorrenze passate invariate;
 * - cancellaSingola, contaOccorrenzeFuture, cancellaSerieFutura: solo le
 *   prenotazioni future, le altre occorrenze e lo storico restano intatti.
 *
 * Classi di equivalenza e valori limite principali:
 * - dati: validi / non validi; data didattica / festiva / domenica;
 * - sovrapposizione: nessuna, fascia adiacente (limite), stessa aula,
 *   stesso docente;
 * - serie: 30 occorrenze (limite ammesso) / 31; conflitti al 20% (limite
 *   ammesso) / oltre il 20%; nessuna data didattica;
 * - prenotazione: futura / passata; presente / assente in archivio;
 * - salvataggio: riuscito / fallito; notifica: riuscita / non riuscita.
 *
 * Isolamento con test stub (Lez. 18): GestorePersistenzaStub al posto della
 * persistenza, GestoreNotificheStub al posto delle notifiche e, per elenca,
 * una sottoclasse di FiltroPrenotazioni che accetta le prenotazioni con i
 * codici indicati. Si usano le classi reali GestoreArchivio,
 * VerificatoreConflitti, PianificatoreSerie e CalendarioAccademico, gia'
 * verificate (integrazione bottom-up). Le date sono calcolate rispetto al
 * giorno di esecuzione (dal prossimo lunedi' in poi), cosi' restano future.
 * Le eccezioni attese sono verificate con lo schema try / fail / catch.
 *
 * @see ServizioPrenotazioni
 */
public class ServizioPrenotazioniTest {

    // Orari usati dai casi di test.
    private static final LocalTime ORE_10 = LocalTime.of(10, 0);
    private static final LocalTime ORE_11 = LocalTime.of(11, 0);
    private static final LocalTime ORE_12 = LocalTime.of(12, 0);
    private static final LocalTime ORE_13 = LocalTime.of(13, 0);
    private static final LocalTime ORE_14 = LocalTime.of(14, 0);
    private static final LocalTime ORE_16 = LocalTime.of(16, 0);

    // Oggetti della fixture, ricreati prima di ogni test da setUp().
    private GestorePersistenzaStub persistenza;
    private GestoreNotificheStub notifiche;
    private GestoreArchivio gestoreArchivio;
    private ServizioPrenotazioni servizio;
    private Aula aulaA;
    private Aula aulaB;
    private Docente rossi;
    private Docente bianchi;
    // Prossimo lunedi' (sempre futuro e didattico) e unico giorno di sospensione del calendario.
    private LocalDate lunedi;
    private LocalDate festivo;

    /**
     * @brief Stub di FiltroPrenotazioni: accetta solo le prenotazioni con i
     *        codici indicati, cosi' il test di elenca non dipende
     *        dall'implementazione di FiltroPrenotazioni#soddisfattoDa.
     */
    private static class FiltroAccettaCodici extends FiltroPrenotazioni {
        private final Set<String> codiciAccettati;

        FiltroAccettaCodici(String... codici) {
            super(null, null, null, null, null, null);
            codiciAccettati = new HashSet<>(Arrays.asList(codici));
        }

        @Override
        public boolean soddisfattoDa(Prenotazione prenotazione) {
            return codiciAccettati.contains(prenotazione.getCodice());
        }
    }

    /**
     * @brief Fixture: archivio con due aule e due docenti caricato in un
     *        GestoreArchivio tramite lo stub di persistenza; calendario con
     *        un solo giorno di sospensione (un lunedi', 10 settimane dopo);
     *        servizio con lo stub delle notifiche.
     */
    @BeforeEach
    public void setUp() throws ErrorePersistenzaException {
        aulaA = new Aula("A1", "Aula A", "Edificio E", 0, 100);
        aulaB = new Aula("B1", "Aula B", "Edificio E", 1, 50);
        rossi = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        bianchi = new Docente("anna.bianchi@unisa.it", "Anna", "Bianchi");
        lunedi = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        festivo = lunedi.plusWeeks(10);

        Archivio archivio = new Archivio();
        archivio.aggiungiAula(aulaA);
        archivio.aggiungiAula(aulaB);
        archivio.aggiungiDocente(rossi);
        archivio.aggiungiDocente(bianchi);

        persistenza = new GestorePersistenzaStub();
        persistenza.setArchivioDaCaricare(archivio);
        gestoreArchivio = new GestoreArchivio(persistenza);
        gestoreArchivio.caricaArchivio();

        notifiche = new GestoreNotificheStub();
        CalendarioAccademico calendario = new CalendarioAccademico(Collections.singleton(festivo));
        VerificatoreConflitti verificatore = new VerificatoreConflitti();
        PianificatoreSerie pianificatore = new PianificatoreSerie(calendario, verificatore);
        servizio = new ServizioPrenotazioni(gestoreArchivio, notifiche, verificatore,
                pianificatore, calendario);
    }

    /**
     * @brief Metodo di supporto: dati di una prenotazione singola (lezione).
     *
     * @param[in] aula Aula da prenotare.
     * @param[in] docente Docente responsabile.
     * @param[in] data Data della prenotazione.
     * @param[in] inizio Ora di inizio.
     * @param[in] fine Ora di fine.
     * @return I dati della prenotazione singola.
     */
    private static DatiPrenotazione singola(Aula aula, Docente docente, LocalDate data,
                                            LocalTime inizio, LocalTime fine) {
        return new DatiPrenotazione(docente, aula, "Analisi 1", TipoAttivita.LEZIONE,
                new FasciaOraria(data, inizio, fine), false, null);
    }

    /**
     * @brief Metodo di supporto: dati di una serie ricorrente (lezione,
     *        dalle 10 alle 12).
     *
     * @param[in] aula Aula da prenotare.
     * @param[in] docente Docente responsabile.
     * @param[in] primaData Data della prima occorrenza.
     * @param[in] dataFine Data di termine della serie.
     * @return I dati della serie ricorrente.
     */
    private static DatiPrenotazione serie(Aula aula, Docente docente, LocalDate primaData,
                                          LocalDate dataFine) {
        return new DatiPrenotazione(docente, aula, "Analisi 1", TipoAttivita.LEZIONE,
                new FasciaOraria(primaData, ORE_10, ORE_12), true, dataFine);
    }

    /**
     * @brief Metodo di supporto: registra direttamente in archivio una
     *        prenotazione dalle 10 alle 12.
     *
     * @param[in] codice Codice della prenotazione (prefisso "T", diverso da
     *            quello dei codici generati dall'archivio).
     * @param[in] aula Aula prenotata.
     * @param[in] docente Docente responsabile.
     * @param[in] data Data della prenotazione.
     * @param[in] serie Serie di appartenenza, oppure null.
     * @return La prenotazione registrata.
     */
    private Prenotazione registra(String codice, Aula aula, Docente docente, LocalDate data,
                                  SerieRicorrente serie) {
        Prenotazione p = new Prenotazione(codice, aula, docente, TipoAttivita.LEZIONE, "Analisi 1",
                new FasciaOraria(data, ORE_10, ORE_12), serie);
        gestoreArchivio.getArchivio().aggiungiPrenotazione(p);
        return p;
    }

    /**
     * @brief Metodo di supporto: registra la serie "TS1" (aula A, docente
     *        Rossi) con un'occorrenza passata (ieri, "T10") e tre future
     *        (lunedi', +1 e +2 settimane: "T11", "T12", "T13").
     *
     * @return La serie registrata.
     */
    private SerieRicorrente registraSerieConPassata() {
        SerieRicorrente s = new SerieRicorrente("TS1", LocalDate.now().minusDays(1), lunedi.plusWeeks(2));
        registra("T10", aulaA, rossi, LocalDate.now().minusDays(1), s);
        registra("T11", aulaA, rossi, lunedi, s);
        registra("T12", aulaA, rossi, lunedi.plusWeeks(1), s);
        registra("T13", aulaA, rossi, lunedi.plusWeeks(2), s);
        return s;
    }

    /**
     * @brief Metodo di supporto: prenotazione registrata con il codice indicato.
     *
     * @param[in] codice Codice da cercare.
     * @return La prenotazione presente nell'archivio corrente, oppure null.
     */
    private Prenotazione inArchivio(String codice) {
        return gestoreArchivio.getArchivio().trovaPrenotazione(codice).orElse(null);
    }

    /**
     * @brief Metodo di supporto: prenotazioni dell'archivio corrente che
     *        appartengono alla serie con il codice indicato.
     *
     * @param[in] codiceSerie Codice della serie.
     * @return Numero di prenotazioni della serie.
     */
    private int contaInSerie(String codiceSerie) {
        int n = 0;
        for (Prenotazione p : gestoreArchivio.getArchivio().getPrenotazioni()) {
            if (p.getSerie() != null && p.getSerie().getCodice().equals(codiceSerie)) {
                n++;
            }
        }
        return n;
    }

    // ------------------------------------------------------------------
    // elenca
    // ------------------------------------------------------------------

    /**
     * UTCn.1 - Elenco in ordine cronologico.
     *
     * Test items: elenca.
     * Input: prenotazioni inserite nell'ordine T3 (lunedi'+2), T1 (lunedi'),
     *        T2 (lunedi'+1); filtro che le accetta tutte.
     * Oracle: [T1, T2, T3].
     */
    @Test
    public void testElencaOrdineCronologico() {
        // Input
        registra("T3", aulaA, rossi, lunedi.plusDays(2), null);
        registra("T1", aulaA, rossi, lunedi, null);
        registra("T2", aulaA, rossi, lunedi.plusDays(1), null);

        List<Prenotazione> risultato = servizio.elenca(new FiltroAccettaCodici("T1", "T2", "T3"));

        // Oracle
        assertEquals(3, risultato.size());
        assertEquals("T1", risultato.get(0).getCodice());
        assertEquals("T2", risultato.get(1).getCodice());
        assertEquals("T3", risultato.get(2).getCodice());
    }

    /**
     * UTCn.2 - Elenco filtrato senza modifiche all'archivio.
     *
     * Test items: elenca.
     * Input: prenotazioni T1, T2, T3; filtro che accetta solo T1 e T3.
     * Oracle: [T1, T3]; l'archivio contiene ancora 3 prenotazioni e non
     *         e' stato salvato.
     */
    @Test
    public void testElencaFiltrato() {
        // Input
        registra("T1", aulaA, rossi, lunedi, null);
        registra("T2", aulaA, rossi, lunedi.plusDays(1), null);
        registra("T3", aulaA, rossi, lunedi.plusDays(2), null);

        List<Prenotazione> risultato = servizio.elenca(new FiltroAccettaCodici("T1", "T3"));

        // Oracle
        assertEquals(2, risultato.size());
        assertEquals("T1", risultato.get(0).getCodice());
        assertEquals("T3", risultato.get(1).getCodice());
        assertEquals(3, gestoreArchivio.getArchivio().getPrenotazioni().size());
        assertEquals(0, persistenza.getNumeroSalvataggi());
    }

    /**
     * UTCn.3 - Nessuna prenotazione corrispondente.
     *
     * Test items: elenca.
     * Input: prenotazione T1; filtro che non accetta alcun codice.
     * Oracle: lista non nulla e vuota.
     */
    @Test
    public void testElencaNessunaCorrispondenza() {
        // Input
        registra("T1", aulaA, rossi, lunedi, null);

        List<Prenotazione> risultato = servizio.elenca(new FiltroAccettaCodici());

        // Oracle
        assertNotNull(risultato);
        assertTrue(risultato.isEmpty());
    }

    // ------------------------------------------------------------------
    // inserisciSingola
    // ------------------------------------------------------------------

    /**
     * UTCn.4 - Inserimento di una prenotazione singola valida.
     *
     * Test items: inserisciSingola.
     * Input: aula A, docente Rossi, lunedi' dalle 10 alle 12; archivio vuoto.
     * Oracle: una prenotazione registrata con i dati indicati e senza serie;
     *         un salvataggio; un evento NUOVA_PRENOTAZIONE per Rossi con la
     *         prenotazione; esito con salvataggio riuscito, nessun conflitto
     *         e l'esito della notifica restituito dal gestore.
     */
    @Test
    public void testInserisciSingolaValida() throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Input
        EsitoOperazione esito = servizio.inserisciSingola(singola(aulaA, rossi, lunedi, ORE_10, ORE_12));

        // Oracle
        List<Prenotazione> prenotazioni = gestoreArchivio.getArchivio().getPrenotazioni();
        assertEquals(1, prenotazioni.size());
        Prenotazione p = prenotazioni.get(0);
        assertEquals("A1", p.getAula().getCodice());
        assertEquals("mario.rossi@unisa.it", p.getDocente().getEmail());
        assertEquals(lunedi, p.getFascia().getData());
        assertEquals(ORE_10, p.getFascia().getOraInizio());
        assertEquals(ORE_12, p.getFascia().getOraFine());
        assertNull(p.getSerie());
        assertEquals(1, persistenza.getNumeroSalvataggi());

        assertEquals(1, notifiche.getEventiRicevuti().size());
        EventoNotifiche evento = notifiche.getEventiRicevuti().get(0);
        assertEquals(TipoEventoNotifica.NUOVA_PRENOTAZIONE, evento.getTipo());
        assertEquals("mario.rossi@unisa.it", evento.getDocente().getEmail());
        assertEquals(1, evento.getPrenotazioni().size());
        assertEquals(p.getCodice(), evento.getPrenotazioni().get(0).getCodice());

        assertTrue(esito.getEsitoSalvataggio().isRiuscito());
        assertTrue(esito.getConflitti().isEmpty());
        assertTrue(esito.getEsitoNotifica() == notifiche.getEsitoDaRestituire());
    }

    /**
     * UTCn.5 - Dati non validi.
     *
     * Test items: inserisciSingola.
     * Input: denominazione composta da soli spazi.
     * Oracle: ValidazioneException con errore sul campo denominazione;
     *         archivio vuoto, nessun salvataggio, nessuna notifica.
     */
    @Test
    public void testInserisciSingolaDatiNonValidi() throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Input
        DatiPrenotazione dati = new DatiPrenotazione(rossi, aulaA, "   ", TipoAttivita.LEZIONE,
                new FasciaOraria(lunedi, ORE_10, ORE_12), false, null);

        try {
            servizio.inserisciSingola(dati);
            fail("Era attesa ValidazioneException");
        } catch (ValidazioneException e) {
            // Oracle
            assertNotNull(e.getErrori().getMessaggio(DatiPrenotazione.CAMPO_DENOMINAZIONE));
        }
        assertTrue(gestoreArchivio.getArchivio().getPrenotazioni().isEmpty());
        assertEquals(0, persistenza.getNumeroSalvataggi());
        assertTrue(notifiche.getEventiRicevuti().isEmpty());
    }

    /**
     * UTCn.6 - Data di sospensione didattica.
     *
     * Test items: inserisciSingola.
     * Input: data presente tra i giorni di sospensione del calendario.
     * Oracle: ValidazioneException con errore sul campo data; archivio vuoto,
     *         nessun salvataggio, nessuna notifica.
     */
    @Test
    public void testInserisciSingolaGiornoSospensione() throws OperazioneRifiutataException, ErrorePersistenzaException {
        try {
            // Input
            servizio.inserisciSingola(singola(aulaA, rossi, festivo, ORE_10, ORE_12));
            fail("Era attesa ValidazioneException");
        } catch (ValidazioneException e) {
            // Oracle
            assertNotNull(e.getErrori().getMessaggio(DatiPrenotazione.CAMPO_DATA));
        }
        assertTrue(gestoreArchivio.getArchivio().getPrenotazioni().isEmpty());
        assertEquals(0, persistenza.getNumeroSalvataggi());
        assertTrue(notifiche.getEventiRicevuti().isEmpty());
    }

    /**
     * UTCn.7 - Domenica (giorno festivo settimanale).
     *
     * Test items: inserisciSingola.
     * Input: domenica successiva al prossimo lunedi'.
     * Oracle: ValidazioneException con errore sul campo data; archivio vuoto.
     */
    @Test
    public void testInserisciSingolaDomenica() throws OperazioneRifiutataException, ErrorePersistenzaException {
        try {
            // Input
            servizio.inserisciSingola(singola(aulaA, rossi, lunedi.plusDays(6), ORE_10, ORE_12));
            fail("Era attesa ValidazioneException");
        } catch (ValidazioneException e) {
            // Oracle
            assertNotNull(e.getErrori().getMessaggio(DatiPrenotazione.CAMPO_DATA));
        }
        assertTrue(gestoreArchivio.getArchivio().getPrenotazioni().isEmpty());
    }

    /**
     * UTCn.8 - Aula gia' occupata.
     *
     * Test items: inserisciSingola.
     * Input: T1 (aula A, Bianchi, lunedi' 10-12); nuova prenotazione aula A,
     *        Rossi, lunedi' 11-13.
     * Oracle: ConflittiException con un conflitto AULA_OCCUPATA su T1;
     *         archivio con la sola T1, nessun salvataggio, nessuna notifica.
     */
    @Test
    public void testInserisciSingolaAulaOccupata() throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Input
        registra("T1", aulaA, bianchi, lunedi, null);

        try {
            servizio.inserisciSingola(singola(aulaA, rossi, lunedi, ORE_11, ORE_13));
            fail("Era attesa ConflittiException");
        } catch (ConflittiException e) {
            // Oracle
            assertEquals(1, e.getConflitti().size());
            assertEquals(TipoConflitto.AULA_OCCUPATA, e.getConflitti().get(0).getTipo());
            assertEquals("T1", e.getConflitti().get(0).getPrenotazione().getCodice());
        }
        assertEquals(1, gestoreArchivio.getArchivio().getPrenotazioni().size());
        assertEquals(0, persistenza.getNumeroSalvataggi());
        assertTrue(notifiche.getEventiRicevuti().isEmpty());
    }

    /**
     * UTCn.9 - Docente gia' impegnato.
     *
     * Test items: inserisciSingola.
     * Input: T1 (aula B, Rossi, lunedi' 10-12); nuova prenotazione aula A,
     *        Rossi, lunedi' 10-12.
     * Oracle: ConflittiException con un conflitto DOCENTE_IMPEGNATO;
     *         archivio con la sola T1.
     */
    @Test
    public void testInserisciSingolaDocenteImpegnato() throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Input
        registra("T1", aulaB, rossi, lunedi, null);

        try {
            servizio.inserisciSingola(singola(aulaA, rossi, lunedi, ORE_10, ORE_12));
            fail("Era attesa ConflittiException");
        } catch (ConflittiException e) {
            // Oracle
            assertEquals(1, e.getConflitti().size());
            assertEquals(TipoConflitto.DOCENTE_IMPEGNATO, e.getConflitti().get(0).getTipo());
        }
        assertEquals(1, gestoreArchivio.getArchivio().getPrenotazioni().size());
    }

    /**
     * UTCn.10 - Fascia adiacente (valore limite).
     *
     * Test items: inserisciSingola.
     * Input: T1 (aula A, Rossi, lunedi' 10-12); nuova prenotazione aula A,
     *        Rossi, lunedi' 12-14.
     * Oracle: nessuna eccezione; archivio con 2 prenotazioni.
     */
    @Test
    public void testInserisciSingolaFasciaAdiacente() throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Input
        registra("T1", aulaA, rossi, lunedi, null);

        EsitoOperazione esito = servizio.inserisciSingola(singola(aulaA, rossi, lunedi, ORE_12, ORE_14));

        // Oracle
        assertTrue(esito.getConflitti().isEmpty());
        assertEquals(2, gestoreArchivio.getArchivio().getPrenotazioni().size());
    }

    /**
     * UTCn.11 - Salvataggio non riuscito.
     *
     * Test items: inserisciSingola.
     * Input: dati validi; lo stub di persistenza fallisce il salvataggio.
     * Oracle: ErrorePersistenzaException; archivio in memoria vuoto;
     *         ultimo salvataggio non riuscito; nessuna notifica.
     */
    @Test
    public void testInserisciSingolaSalvataggioFallito() throws OperazioneRifiutataException {
        // Input
        persistenza.setSalvataggioFallisce(true);

        try {
            servizio.inserisciSingola(singola(aulaA, rossi, lunedi, ORE_10, ORE_12));
            fail("Era attesa ErrorePersistenzaException");
        } catch (ErrorePersistenzaException e) {
            // Oracle
            assertTrue(gestoreArchivio.getArchivio().getPrenotazioni().isEmpty());
            assertFalse(gestoreArchivio.getUltimoSalvataggio().isRiuscito());
            assertTrue(notifiche.getEventiRicevuti().isEmpty());
        }
    }

    /**
     * UTCn.12 - Invio della notifica non riuscito.
     *
     * Test items: inserisciSingola.
     * Input: dati validi; lo stub delle notifiche restituisce un esito non
     *        riuscito.
     * Oracle: nessuna eccezione; la prenotazione resta registrata e salvata;
     *         l'esito riporta la notifica non riuscita.
     */
    @Test
    public void testInserisciSingolaNotificaNonRiuscita() throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Input
        notifiche.setEsitoDaRestituire(new EsitoNotifica(false, "Invio non riuscito"));

        EsitoOperazione esito = servizio.inserisciSingola(singola(aulaA, rossi, lunedi, ORE_10, ORE_12));

        // Oracle
        assertEquals(1, gestoreArchivio.getArchivio().getPrenotazioni().size());
        assertTrue(esito.getEsitoSalvataggio().isRiuscito());
        assertFalse(esito.getEsitoNotifica().isRiuscita());
    }

    // ------------------------------------------------------------------
    // inserisciRicorrente
    // ------------------------------------------------------------------

    /**
     * UTCn.13 - Serie valida senza conflitti.
     *
     * Test items: inserisciRicorrente.
     * Input: serie aula A, Rossi, dal prossimo lunedi' per 4 settimane
     *        (lunedi' + 3 settimane).
     * Oracle: 4 prenotazioni con lo stesso codice di serie; un salvataggio;
     *         un solo evento SERIE_RICORRENTE con le 4 prenotazioni; esito
     *         senza conflitti e con il numero di occorrenze nel messaggio.
     */
    @Test
    public void testInserisciRicorrenteValida() throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Input
        EsitoOperazione esito = servizio.inserisciRicorrente(serie(aulaA, rossi, lunedi, lunedi.plusWeeks(3)));

        // Oracle
        List<Prenotazione> prenotazioni = gestoreArchivio.getArchivio().getPrenotazioni();
        assertEquals(4, prenotazioni.size());
        String codiceSerie = prenotazioni.get(0).getSerie().getCodice();
        assertEquals(4, contaInSerie(codiceSerie));
        assertEquals(1, persistenza.getNumeroSalvataggi());

        assertEquals(1, notifiche.getEventiRicevuti().size());
        assertEquals(TipoEventoNotifica.SERIE_RICORRENTE, notifiche.getEventiRicevuti().get(0).getTipo());
        assertEquals(4, notifiche.getEventiRicevuti().get(0).getPrenotazioni().size());

        assertTrue(esito.getConflitti().isEmpty());
        assertTrue(esito.getEsitoSalvataggio().isRiuscito());
        assertTrue(esito.getMessaggio().contains("4"));
    }

    /**
     * UTCn.14 - Giorno di sospensione saltato.
     *
     * Test items: inserisciRicorrente.
     * Input: serie dal lunedi' +8 settimane al lunedi' +11 settimane (4 date,
     *        di cui la terza e' il giorno di sospensione).
     * Oracle: 3 prenotazioni registrate, nessuna nel giorno di sospensione;
     *         nessun conflitto.
     */
    @Test
    public void testInserisciRicorrenteSaltaGiornoSospensione() throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Input
        EsitoOperazione esito = servizio.inserisciRicorrente(
                serie(aulaA, rossi, lunedi.plusWeeks(8), lunedi.plusWeeks(11)));

        // Oracle
        List<Prenotazione> prenotazioni = gestoreArchivio.getArchivio().getPrenotazioni();
        assertEquals(3, prenotazioni.size());
        for (Prenotazione p : prenotazioni) {
            assertFalse(p.getFascia().getData().equals(festivo));
        }
        assertTrue(esito.getConflitti().isEmpty());
    }

    /**
     * UTCn.15 - Conflitti pari al 20% (valore limite ammesso).
     *
     * Test items: inserisciRicorrente.
     * Input: T1 (aula A, Bianchi, lunedi' +2 settimane 10-12); serie aula A,
     *        Rossi, 5 date dal prossimo lunedi' (1 data su 5 in conflitto).
     * Oracle: 4 occorrenze registrate oltre a T1; esito con un conflitto
     *         AULA_OCCUPATA sulla data di T1; una sola notifica con 4
     *         prenotazioni.
     */
    @Test
    public void testInserisciRicorrenteConflittiAlLimite() throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Input
        registra("T1", aulaA, bianchi, lunedi.plusWeeks(2), null);

        EsitoOperazione esito = servizio.inserisciRicorrente(serie(aulaA, rossi, lunedi, lunedi.plusWeeks(4)));

        // Oracle
        assertEquals(5, gestoreArchivio.getArchivio().getPrenotazioni().size());
        assertEquals(1, esito.getConflitti().size());
        Conflitto c = esito.getConflitti().get(0);
        assertEquals(lunedi.plusWeeks(2), c.getData());
        assertEquals(TipoConflitto.AULA_OCCUPATA, c.getTipo());
        assertEquals(1, notifiche.getEventiRicevuti().size());
        assertEquals(4, notifiche.getEventiRicevuti().get(0).getPrenotazioni().size());
    }

    /**
     * UTCn.16 - Conflitti oltre il 20%.
     *
     * Test items: inserisciRicorrente.
     * Input: T1 e T2 (aula A, Bianchi, lunedi' +1 e +2 settimane); serie
     *        aula A, Rossi, 5 date dal prossimo lunedi' (2 su 5 = 40%).
     * Oracle: ConflittiException con 2 conflitti; archivio con le sole T1 e
     *         T2; nessun salvataggio, nessuna notifica.
     */
    @Test
    public void testInserisciRicorrenteConflittiOltreSoglia() throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Input
        registra("T1", aulaA, bianchi, lunedi.plusWeeks(1), null);
        registra("T2", aulaA, bianchi, lunedi.plusWeeks(2), null);

        try {
            servizio.inserisciRicorrente(serie(aulaA, rossi, lunedi, lunedi.plusWeeks(4)));
            fail("Era attesa ConflittiException");
        } catch (ConflittiException e) {
            // Oracle
            assertEquals(2, e.getConflitti().size());
        }
        assertEquals(2, gestoreArchivio.getArchivio().getPrenotazioni().size());
        assertEquals(0, persistenza.getNumeroSalvataggi());
        assertTrue(notifiche.getEventiRicevuti().isEmpty());
    }

    /**
     * UTCn.17 - Nessuna data didattica.
     *
     * Test items: inserisciRicorrente.
     * Input: serie con prima data e data di termine nel giorno di sospensione.
     * Oracle: OperazioneRifiutataException che non e' ne' ValidazioneException
     *         ne' ConflittiException; archivio vuoto, nessun salvataggio.
     */
    @Test
    public void testInserisciRicorrenteNessunaDataDidattica() throws ErrorePersistenzaException {
        try {
            // Input
            servizio.inserisciRicorrente(serie(aulaA, rossi, festivo, festivo));
            fail("Era attesa OperazioneRifiutataException");
        } catch (OperazioneRifiutataException e) {
            // Oracle
            assertFalse(e instanceof ValidazioneException);
            assertFalse(e instanceof ConflittiException);
        }
        assertTrue(gestoreArchivio.getArchivio().getPrenotazioni().isEmpty());
        assertEquals(0, persistenza.getNumeroSalvataggi());
    }

    /**
     * UTCn.18 - 30 occorrenze (valore limite ammesso).
     *
     * Test items: inserisciRicorrente.
     * Input: serie dal lunedi' +11 settimane al lunedi' +40 settimane
     *        (30 date didattiche).
     * Oracle: 30 prenotazioni registrate.
     */
    @Test
    public void testInserisciRicorrenteTrentaOccorrenze() throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Input
        servizio.inserisciRicorrente(serie(aulaA, rossi, lunedi.plusWeeks(11), lunedi.plusWeeks(40)));

        // Oracle
        assertEquals(30, gestoreArchivio.getArchivio().getPrenotazioni().size());
    }

    /**
     * UTCn.19 - 31 occorrenze.
     *
     * Test items: inserisciRicorrente.
     * Input: serie dal lunedi' +11 settimane al lunedi' +41 settimane
     *        (31 date didattiche).
     * Oracle: OperazioneRifiutataException che non e' ne' ValidazioneException
     *         ne' ConflittiException; archivio vuoto, nessun salvataggio.
     */
    @Test
    public void testInserisciRicorrenteTrentunoOccorrenze() throws ErrorePersistenzaException {
        try {
            // Input
            servizio.inserisciRicorrente(serie(aulaA, rossi, lunedi.plusWeeks(11), lunedi.plusWeeks(41)));
            fail("Era attesa OperazioneRifiutataException");
        } catch (OperazioneRifiutataException e) {
            // Oracle
            assertFalse(e instanceof ValidazioneException);
            assertFalse(e instanceof ConflittiException);
        }
        assertTrue(gestoreArchivio.getArchivio().getPrenotazioni().isEmpty());
        assertEquals(0, persistenza.getNumeroSalvataggi());
    }

    /**
     * UTCn.20 - Data di termine precedente alla prima occorrenza.
     *
     * Test items: inserisciRicorrente.
     * Input: prima data lunedi' +1 settimana, data di termine lunedi'.
     * Oracle: ValidazioneException con errore sul campo data di termine;
     *         archivio vuoto.
     */
    @Test
    public void testInserisciRicorrenteDataFineNonValida() throws OperazioneRifiutataException, ErrorePersistenzaException {
        try {
            // Input
            servizio.inserisciRicorrente(serie(aulaA, rossi, lunedi.plusWeeks(1), lunedi));
            fail("Era attesa ValidazioneException");
        } catch (ValidazioneException e) {
            // Oracle
            assertNotNull(e.getErrori().getMessaggio(DatiPrenotazione.CAMPO_DATA_FINE_RICORRENZA));
        }
        assertTrue(gestoreArchivio.getArchivio().getPrenotazioni().isEmpty());
    }

    /**
     * UTCn.21 - Salvataggio non riuscito.
     *
     * Test items: inserisciRicorrente.
     * Input: serie valida di 4 date; lo stub di persistenza fallisce il
     *        salvataggio.
     * Oracle: ErrorePersistenzaException; archivio in memoria vuoto; nessuna
     *         notifica.
     */
    @Test
    public void testInserisciRicorrenteSalvataggioFallito() throws OperazioneRifiutataException {
        // Input
        persistenza.setSalvataggioFallisce(true);

        try {
            servizio.inserisciRicorrente(serie(aulaA, rossi, lunedi, lunedi.plusWeeks(3)));
            fail("Era attesa ErrorePersistenzaException");
        } catch (ErrorePersistenzaException e) {
            // Oracle
            assertTrue(gestoreArchivio.getArchivio().getPrenotazioni().isEmpty());
            assertTrue(notifiche.getEventiRicevuti().isEmpty());
        }
    }

    // ------------------------------------------------------------------
    // modificaOccorrenza
    // ------------------------------------------------------------------

    /**
     * UTCn.22 - Modifica valida con aula e docente invariati.
     *
     * Test items: modificaOccorrenza.
     * Input: T1 (aula A, Rossi, lunedi' 10-12); nuovi dati con aula B,
     *        Bianchi, esame "Fisica", lunedi' +1 giorno 14-16.
     * Oracle: T1 ha tipo ESAME, denominazione "Fisica" e la nuova fascia,
     *         ma resta in aula A con Rossi; un salvataggio; un evento
     *         MODIFICA_PRENOTAZIONE per Rossi.
     */
    @Test
    public void testModificaOccorrenzaValida() throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Input
        Prenotazione t1 = registra("T1", aulaA, rossi, lunedi, null);
        DatiPrenotazione nuovi = new DatiPrenotazione(bianchi, aulaB, "Fisica", TipoAttivita.ESAME,
                new FasciaOraria(lunedi.plusDays(1), ORE_14, ORE_16), false, null);

        EsitoOperazione esito = servizio.modificaOccorrenza(t1, nuovi);

        // Oracle
        Prenotazione modificata = inArchivio("T1");
        assertEquals(TipoAttivita.ESAME, modificata.getTipo());
        assertEquals("Fisica", modificata.getDenominazione());
        assertEquals(lunedi.plusDays(1), modificata.getFascia().getData());
        assertEquals(ORE_14, modificata.getFascia().getOraInizio());
        assertEquals("A1", modificata.getAula().getCodice());
        assertEquals("mario.rossi@unisa.it", modificata.getDocente().getEmail());
        assertEquals(1, persistenza.getNumeroSalvataggi());
        assertEquals(1, notifiche.getEventiRicevuti().size());
        assertEquals(TipoEventoNotifica.MODIFICA_PRENOTAZIONE, notifiche.getEventiRicevuti().get(0).getTipo());
        assertEquals("mario.rossi@unisa.it", notifiche.getEventiRicevuti().get(0).getDocente().getEmail());
        assertTrue(esito.getEsitoSalvataggio().isRiuscito());
    }

    /**
     * UTCn.23 - Nuova fascia sovrapposta alla prenotazione stessa.
     *
     * Test items: modificaOccorrenza.
     * Input: T1 (aula A, Rossi, lunedi' 10-12); nuova fascia lunedi' 11-13.
     * Oracle: nessuna ConflittiException; T1 inizia alle 11.
     */
    @Test
    public void testModificaOccorrenzaSovrappostaASeStessa() throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Input
        Prenotazione t1 = registra("T1", aulaA, rossi, lunedi, null);

        servizio.modificaOccorrenza(t1, singola(aulaA, rossi, lunedi, ORE_11, ORE_13));

        // Oracle
        assertEquals(ORE_11, inArchivio("T1").getFascia().getOraInizio());
    }

    /**
     * UTCn.24 - Aula e docente dei nuovi dati ignorati nel controllo dei conflitti.
     *
     * Test items: modificaOccorrenza.
     * Input: T1 (aula A, Rossi, lunedi' 10-12) e T2 (aula B, Bianchi,
     *        lunedi' 14-16); nuovi dati con aula B, Bianchi, lunedi' 14-16.
     * Oracle: nessuna ConflittiException, perche' T1 resta in aula A con
     *         Rossi; T1 inizia alle 14.
     */
    @Test
    public void testModificaOccorrenzaConflittiSuAulaOriginale() throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Input
        Prenotazione t1 = registra("T1", aulaA, rossi, lunedi, null);
        gestoreArchivio.getArchivio().aggiungiPrenotazione(new Prenotazione("T2", aulaB, bianchi,
                TipoAttivita.LEZIONE, "Fisica", new FasciaOraria(lunedi, ORE_14, ORE_16), null));

        EsitoOperazione esito = servizio.modificaOccorrenza(t1, singola(aulaB, bianchi, lunedi, ORE_14, ORE_16));

        // Oracle
        assertTrue(esito.getConflitti().isEmpty());
        assertEquals(ORE_14, inArchivio("T1").getFascia().getOraInizio());
        assertEquals("A1", inArchivio("T1").getAula().getCodice());
    }

    /**
     * UTCn.25 - Prenotazione passata.
     *
     * Test items: modificaOccorrenza.
     * Input: T1 di ieri; nuovi dati validi per lunedi'.
     * Oracle: ValidazioneException; T1 invariata, nessun salvataggio,
     *         nessuna notifica.
     */
    @Test
    public void testModificaOccorrenzaPassata() throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Input
        Prenotazione t1 = registra("T1", aulaA, rossi, LocalDate.now().minusDays(1), null);

        try {
            servizio.modificaOccorrenza(t1, singola(aulaA, rossi, lunedi, ORE_14, ORE_16));
            fail("Era attesa ValidazioneException");
        } catch (ValidazioneException e) {
            // Oracle
            assertEquals(LocalDate.now().minusDays(1), inArchivio("T1").getFascia().getData());
        }
        assertEquals(0, persistenza.getNumeroSalvataggi());
        assertTrue(notifiche.getEventiRicevuti().isEmpty());
    }

    /**
     * UTCn.26 - Nuova fascia in conflitto con un'altra prenotazione.
     *
     * Test items: modificaOccorrenza.
     * Input: T1 (aula A, Rossi, lunedi' 10-12) e T2 (aula A, Bianchi,
     *        martedi' 10-12); T1 spostata a martedi' 11-13.
     * Oracle: ConflittiException con conflitto AULA_OCCUPATA su T2; T1
     *         resta lunedi' alle 10; nessun salvataggio.
     */
    @Test
    public void testModificaOccorrenzaConflitto() throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Input
        Prenotazione t1 = registra("T1", aulaA, rossi, lunedi, null);
        registra("T2", aulaA, bianchi, lunedi.plusDays(1), null);

        try {
            servizio.modificaOccorrenza(t1, singola(aulaA, rossi, lunedi.plusDays(1), ORE_11, ORE_13));
            fail("Era attesa ConflittiException");
        } catch (ConflittiException e) {
            // Oracle
            assertEquals(1, e.getConflitti().size());
            assertEquals(TipoConflitto.AULA_OCCUPATA, e.getConflitti().get(0).getTipo());
            assertEquals("T2", e.getConflitti().get(0).getPrenotazione().getCodice());
        }
        assertEquals(lunedi, inArchivio("T1").getFascia().getData());
        assertEquals(ORE_10, inArchivio("T1").getFascia().getOraInizio());
        assertEquals(0, persistenza.getNumeroSalvataggi());
    }

    /**
     * UTCn.27 - Nuova data di sospensione didattica.
     *
     * Test items: modificaOccorrenza.
     * Input: T1 (lunedi'); nuova data nel giorno di sospensione.
     * Oracle: ValidazioneException con errore sul campo data; T1 invariata.
     */
    @Test
    public void testModificaOccorrenzaGiornoSospensione() throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Input
        Prenotazione t1 = registra("T1", aulaA, rossi, lunedi, null);

        try {
            servizio.modificaOccorrenza(t1, singola(aulaA, rossi, festivo, ORE_10, ORE_12));
            fail("Era attesa ValidazioneException");
        } catch (ValidazioneException e) {
            // Oracle
            assertNotNull(e.getErrori().getMessaggio(DatiPrenotazione.CAMPO_DATA));
        }
        assertEquals(lunedi, inArchivio("T1").getFascia().getData());
    }

    /**
     * UTCn.28 - Prenotazione non presente in archivio.
     *
     * Test items: modificaOccorrenza.
     * Input: prenotazione futura "T9" non registrata; nuovi dati validi.
     * Oracle: OperazioneRifiutataException che non e' ne' ValidazioneException
     *         ne' ConflittiException; nessun salvataggio.
     */
    @Test
    public void testModificaOccorrenzaNonPresente() throws ErrorePersistenzaException {
        // Input
        Prenotazione t9 = new Prenotazione("T9", aulaA, rossi, TipoAttivita.LEZIONE, "Analisi 1",
                new FasciaOraria(lunedi, ORE_10, ORE_12), null);

        try {
            servizio.modificaOccorrenza(t9, singola(aulaA, rossi, lunedi, ORE_14, ORE_16));
            fail("Era attesa OperazioneRifiutataException");
        } catch (OperazioneRifiutataException e) {
            // Oracle
            assertFalse(e instanceof ValidazioneException);
            assertFalse(e instanceof ConflittiException);
        }
        assertEquals(0, persistenza.getNumeroSalvataggi());
    }

    /**
     * UTCn.29 - Salvataggio non riuscito.
     *
     * Test items: modificaOccorrenza.
     * Input: T1 (lunedi' 10-12); nuova fascia lunedi' 14-16; lo stub di
     *        persistenza fallisce il salvataggio.
     * Oracle: ErrorePersistenzaException; nell'archivio in memoria T1 resta
     *         alle 10; nessuna notifica.
     */
    @Test
    public void testModificaOccorrenzaSalvataggioFallito() throws OperazioneRifiutataException {
        // Input
        Prenotazione t1 = registra("T1", aulaA, rossi, lunedi, null);
        persistenza.setSalvataggioFallisce(true);

        try {
            servizio.modificaOccorrenza(t1, singola(aulaA, rossi, lunedi, ORE_14, ORE_16));
            fail("Era attesa ErrorePersistenzaException");
        } catch (ErrorePersistenzaException e) {
            // Oracle
            assertEquals(ORE_10, inArchivio("T1").getFascia().getOraInizio());
            assertTrue(notifiche.getEventiRicevuti().isEmpty());
        }
    }

    // ------------------------------------------------------------------
    // modificaSerieFutura
    // ------------------------------------------------------------------

    /**
     * UTCn.30 - Modifica delle occorrenze future con data di termine della serie.
     *
     * Test items: modificaSerieFutura.
     * Input: serie TS1 (T10 passata; T11, T12, T13 future, 10-12) e T1
     *        futura non in serie (aula B, Bianchi, lunedi' 10-12); nuovi
     *        dati non ricorrenti: lunedi' 14-16, aula B, Bianchi.
     * Oracle: T10 e T1 invariate; 3 occorrenze future della serie TS1, tutte
     *         alle 14 in aula A con Rossi; un salvataggio; un solo evento
     *         MODIFICA_PRENOTAZIONE con 3 prenotazioni.
     */
    @Test
    public void testModificaSerieFuturaValida() throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Input
        SerieRicorrente s = registraSerieConPassata();
        registra("T1", aulaB, bianchi, lunedi, null);

        servizio.modificaSerieFutura(s, singola(aulaB, bianchi, lunedi, ORE_14, ORE_16));

        // Oracle
        assertEquals(ORE_10, inArchivio("T10").getFascia().getOraInizio());
        assertNotNull(inArchivio("T1"));
        assertEquals(ORE_10, inArchivio("T1").getFascia().getOraInizio());
        assertEquals(4, contaInSerie("TS1"));
        assertEquals(3, servizio.contaOccorrenzeFuture(s));
        for (Prenotazione p : gestoreArchivio.getArchivio().getPrenotazioni()) {
            if (p.getSerie() != null && !p.getCodice().equals("T10")) {
                assertEquals(ORE_14, p.getFascia().getOraInizio());
                assertEquals("A1", p.getAula().getCodice());
                assertEquals("mario.rossi@unisa.it", p.getDocente().getEmail());
            }
        }
        assertEquals(1, persistenza.getNumeroSalvataggi());
        assertEquals(1, notifiche.getEventiRicevuti().size());
        assertEquals(TipoEventoNotifica.MODIFICA_PRENOTAZIONE, notifiche.getEventiRicevuti().get(0).getTipo());
        assertEquals(3, notifiche.getEventiRicevuti().get(0).getPrenotazioni().size());
    }

    /**
     * UTCn.31 - Nuova data di termine.
     *
     * Test items: modificaSerieFutura.
     * Input: serie TS1; nuovi dati ricorrenti dal lunedi' al lunedi' +3
     *        settimane.
     * Oracle: 4 occorrenze future della serie.
     */
    @Test
    public void testModificaSerieFuturaNuovaDataFine() throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Input
        SerieRicorrente s = registraSerieConPassata();

        servizio.modificaSerieFutura(s, serie(aulaA, rossi, lunedi, lunedi.plusWeeks(3)));

        // Oracle
        assertEquals(4, servizio.contaOccorrenzeFuture(s));
        assertEquals(5, contaInSerie("TS1"));
    }

    /**
     * UTCn.32 - Nuova fascia sovrapposta alle occorrenze della serie stessa.
     *
     * Test items: modificaSerieFutura.
     * Input: serie TS1 (future 10-12); nuova fascia lunedi' 11-13.
     * Oracle: nessuna ConflittiException; 3 occorrenze future alle 11.
     */
    @Test
    public void testModificaSerieFuturaSovrappostaASeStessa() throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Input
        SerieRicorrente s = registraSerieConPassata();

        EsitoOperazione esito = servizio.modificaSerieFutura(s, singola(aulaA, rossi, lunedi, ORE_11, ORE_13));

        // Oracle
        assertTrue(esito.getConflitti().isEmpty());
        assertEquals(3, servizio.contaOccorrenzeFuture(s));
        for (Prenotazione p : gestoreArchivio.getArchivio().getPrenotazioni()) {
            if (!p.getCodice().equals("T10")) {
                assertEquals(ORE_11, p.getFascia().getOraInizio());
            }
        }
    }

    /**
     * UTCn.33 - Nessuna occorrenza futura.
     *
     * Test items: modificaSerieFutura.
     * Input: serie "TS2" con la sola occorrenza di ieri.
     * Oracle: OperazioneRifiutataException che non e' ne' ValidazioneException
     *         ne' ConflittiException; nessun salvataggio.
     */
    @Test
    public void testModificaSerieFuturaSenzaFuture() throws ErrorePersistenzaException {
        // Input
        SerieRicorrente s = new SerieRicorrente("TS2", LocalDate.now().minusDays(1), LocalDate.now().minusDays(1));
        registra("T20", aulaA, rossi, LocalDate.now().minusDays(1), s);

        try {
            servizio.modificaSerieFutura(s, singola(aulaA, rossi, lunedi, ORE_14, ORE_16));
            fail("Era attesa OperazioneRifiutataException");
        } catch (OperazioneRifiutataException e) {
            // Oracle
            assertFalse(e instanceof ValidazioneException);
            assertFalse(e instanceof ConflittiException);
        }
        assertEquals(0, persistenza.getNumeroSalvataggi());
    }

    /**
     * UTCn.34 - Conflitti oltre il 20%.
     *
     * Test items: modificaSerieFutura.
     * Input: serie TS1; T1 e T2 (aula A, Bianchi, 14-16 nelle date di T11 e
     *        T12); nuova fascia 14-16 (2 date su 3 in conflitto).
     * Oracle: ConflittiException con 2 conflitti; le occorrenze future
     *         restano alle 10; nessun salvataggio, nessuna notifica.
     */
    @Test
    public void testModificaSerieFuturaConflittiOltreSoglia() throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Input
        SerieRicorrente s = registraSerieConPassata();
        gestoreArchivio.getArchivio().aggiungiPrenotazione(new Prenotazione("T1", aulaA, bianchi,
                TipoAttivita.LEZIONE, "Fisica", new FasciaOraria(lunedi, ORE_14, ORE_16), null));
        gestoreArchivio.getArchivio().aggiungiPrenotazione(new Prenotazione("T2", aulaA, bianchi,
                TipoAttivita.LEZIONE, "Fisica", new FasciaOraria(lunedi.plusWeeks(1), ORE_14, ORE_16), null));

        try {
            servizio.modificaSerieFutura(s, singola(aulaA, rossi, lunedi, ORE_14, ORE_16));
            fail("Era attesa ConflittiException");
        } catch (ConflittiException e) {
            // Oracle
            assertEquals(2, e.getConflitti().size());
        }
        assertEquals(ORE_10, inArchivio("T11").getFascia().getOraInizio());
        assertEquals(ORE_10, inArchivio("T13").getFascia().getOraInizio());
        assertEquals(0, persistenza.getNumeroSalvataggi());
        assertTrue(notifiche.getEventiRicevuti().isEmpty());
    }

    /**
     * UTCn.35 - Dati non validi.
     *
     * Test items: modificaSerieFutura.
     * Input: serie TS1; nuovi dati con fine 12 e inizio 14.
     * Oracle: ValidazioneException; occorrenze future invariate (T11 alle
     *         10), nessun salvataggio.
     */
    @Test
    public void testModificaSerieFuturaDatiNonValidi() throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Input
        SerieRicorrente s = registraSerieConPassata();

        try {
            servizio.modificaSerieFutura(s, singola(aulaA, rossi, lunedi, ORE_14, ORE_12));
            fail("Era attesa ValidazioneException");
        } catch (ValidazioneException e) {
            // Oracle
            assertEquals(ORE_10, inArchivio("T11").getFascia().getOraInizio());
        }
        assertEquals(0, persistenza.getNumeroSalvataggi());
    }

    // ------------------------------------------------------------------
    // cancellaSingola
    // ------------------------------------------------------------------

    /**
     * UTCn.36 - Cancellazione di un'occorrenza futura di una serie.
     *
     * Test items: cancellaSingola.
     * Input: serie TS1; cancellazione di T12.
     * Oracle: T12 assente; T10, T11 e T13 presenti; un salvataggio; un
     *         evento CANCELLAZIONE_PRENOTAZIONE con T12.
     */
    @Test
    public void testCancellaSingolaValida() throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Input
        registraSerieConPassata();

        EsitoOperazione esito = servizio.cancellaSingola(inArchivio("T12"));

        // Oracle
        assertNull(inArchivio("T12"));
        assertNotNull(inArchivio("T10"));
        assertNotNull(inArchivio("T11"));
        assertNotNull(inArchivio("T13"));
        assertEquals(1, persistenza.getNumeroSalvataggi());
        assertEquals(1, notifiche.getEventiRicevuti().size());
        EventoNotifiche evento = notifiche.getEventiRicevuti().get(0);
        assertEquals(TipoEventoNotifica.CANCELLAZIONE_PRENOTAZIONE, evento.getTipo());
        assertEquals("T12", evento.getPrenotazioni().get(0).getCodice());
        assertTrue(esito.getEsitoSalvataggio().isRiuscito());
    }

    /**
     * UTCn.37 - Prenotazione passata.
     *
     * Test items: cancellaSingola.
     * Input: T1 di ieri.
     * Oracle: OperazioneRifiutataException; T1 presente, nessun salvataggio,
     *         nessuna notifica.
     */
    @Test
    public void testCancellaSingolaPassata() throws ErrorePersistenzaException {
        // Input
        Prenotazione t1 = registra("T1", aulaA, rossi, LocalDate.now().minusDays(1), null);

        try {
            servizio.cancellaSingola(t1);
            fail("Era attesa OperazioneRifiutataException");
        } catch (OperazioneRifiutataException e) {
            // Oracle
            assertNotNull(inArchivio("T1"));
        }
        assertEquals(0, persistenza.getNumeroSalvataggi());
        assertTrue(notifiche.getEventiRicevuti().isEmpty());
    }

    /**
     * UTCn.38 - Prenotazione non presente in archivio.
     *
     * Test items: cancellaSingola.
     * Input: prenotazione futura "T9" non registrata; archivio con T1.
     * Oracle: OperazioneRifiutataException; T1 presente, nessun salvataggio.
     */
    @Test
    public void testCancellaSingolaNonPresente() throws ErrorePersistenzaException {
        // Input
        registra("T1", aulaA, rossi, lunedi, null);
        Prenotazione t9 = new Prenotazione("T9", aulaA, rossi, TipoAttivita.LEZIONE, "Analisi 1",
                new FasciaOraria(lunedi, ORE_14, ORE_16), null);

        try {
            servizio.cancellaSingola(t9);
            fail("Era attesa OperazioneRifiutataException");
        } catch (OperazioneRifiutataException e) {
            // Oracle
            assertNotNull(inArchivio("T1"));
        }
        assertEquals(0, persistenza.getNumeroSalvataggi());
    }

    /**
     * UTCn.39 - Salvataggio non riuscito.
     *
     * Test items: cancellaSingola.
     * Input: T1 futura; lo stub di persistenza fallisce il salvataggio.
     * Oracle: ErrorePersistenzaException; T1 ancora presente nell'archivio
     *         in memoria; nessuna notifica.
     */
    @Test
    public void testCancellaSingolaSalvataggioFallito() throws OperazioneRifiutataException {
        // Input
        Prenotazione t1 = registra("T1", aulaA, rossi, lunedi, null);
        persistenza.setSalvataggioFallisce(true);

        try {
            servizio.cancellaSingola(t1);
            fail("Era attesa ErrorePersistenzaException");
        } catch (ErrorePersistenzaException e) {
            // Oracle
            assertNotNull(inArchivio("T1"));
            assertTrue(notifiche.getEventiRicevuti().isEmpty());
        }
    }

    // ------------------------------------------------------------------
    // contaOccorrenzeFuture
    // ------------------------------------------------------------------

    /**
     * UTCn.40 - Serie con occorrenze passate e future.
     *
     * Test items: contaOccorrenzeFuture.
     * Input: serie TS1 (1 passata, 3 future) e T1 futura non in serie.
     * Oracle: 3; archivio con 5 prenotazioni, nessun salvataggio.
     */
    @Test
    public void testContaOccorrenzeFuture() {
        // Input
        SerieRicorrente s = registraSerieConPassata();
        registra("T1", aulaB, bianchi, lunedi, null);

        int n = servizio.contaOccorrenzeFuture(s);

        // Oracle
        assertEquals(3, n);
        assertEquals(5, gestoreArchivio.getArchivio().getPrenotazioni().size());
        assertEquals(0, persistenza.getNumeroSalvataggi());
    }

    /**
     * UTCn.41 - Serie con sole occorrenze passate (valore limite).
     *
     * Test items: contaOccorrenzeFuture.
     * Input: serie "TS2" con la sola occorrenza di ieri.
     * Oracle: 0.
     */
    @Test
    public void testContaOccorrenzeFutureNessuna() {
        // Input
        SerieRicorrente s = new SerieRicorrente("TS2", LocalDate.now().minusDays(1), LocalDate.now().minusDays(1));
        registra("T20", aulaA, rossi, LocalDate.now().minusDays(1), s);

        // Oracle
        assertEquals(0, servizio.contaOccorrenzeFuture(s));
    }

    // ------------------------------------------------------------------
    // cancellaSerieFutura
    // ------------------------------------------------------------------

    /**
     * UTCn.42 - Cancellazione delle occorrenze future.
     *
     * Test items: cancellaSerieFutura.
     * Input: serie TS1 (1 passata, 3 future) e T1 futura non in serie.
     * Oracle: restano T10 e T1; un salvataggio; un solo evento
     *         CANCELLAZIONE_PRENOTAZIONE con 3 prenotazioni; il messaggio
     *         riporta il numero 3.
     */
    @Test
    public void testCancellaSerieFutura() throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Input
        SerieRicorrente s = registraSerieConPassata();
        registra("T1", aulaB, bianchi, lunedi, null);

        EsitoOperazione esito = servizio.cancellaSerieFutura(s);

        // Oracle
        assertEquals(2, gestoreArchivio.getArchivio().getPrenotazioni().size());
        assertNotNull(inArchivio("T10"));
        assertNotNull(inArchivio("T1"));
        assertEquals(1, persistenza.getNumeroSalvataggi());
        assertEquals(1, notifiche.getEventiRicevuti().size());
        assertEquals(TipoEventoNotifica.CANCELLAZIONE_PRENOTAZIONE, notifiche.getEventiRicevuti().get(0).getTipo());
        assertEquals(3, notifiche.getEventiRicevuti().get(0).getPrenotazioni().size());
        assertTrue(esito.getMessaggio().contains("3"));
    }

    /**
     * UTCn.43 - Nessuna occorrenza futura.
     *
     * Test items: cancellaSerieFutura.
     * Input: serie "TS2" con la sola occorrenza di ieri.
     * Oracle: OperazioneRifiutataException; T20 presente, nessun
     *         salvataggio, nessuna notifica.
     */
    @Test
    public void testCancellaSerieFuturaSenzaFuture() throws ErrorePersistenzaException {
        // Input
        SerieRicorrente s = new SerieRicorrente("TS2", LocalDate.now().minusDays(1), LocalDate.now().minusDays(1));
        registra("T20", aulaA, rossi, LocalDate.now().minusDays(1), s);

        try {
            servizio.cancellaSerieFutura(s);
            fail("Era attesa OperazioneRifiutataException");
        } catch (OperazioneRifiutataException e) {
            // Oracle
            assertNotNull(inArchivio("T20"));
        }
        assertEquals(0, persistenza.getNumeroSalvataggi());
        assertTrue(notifiche.getEventiRicevuti().isEmpty());
    }

    /**
     * UTCn.44 - Salvataggio non riuscito.
     *
     * Test items: cancellaSerieFutura.
     * Input: serie TS1; lo stub di persistenza fallisce il salvataggio.
     * Oracle: ErrorePersistenzaException; le 3 occorrenze future restano
     *         nell'archivio in memoria; nessuna notifica.
     */
    @Test
    public void testCancellaSerieFuturaSalvataggioFallito() throws OperazioneRifiutataException {
        // Input
        SerieRicorrente s = registraSerieConPassata();
        persistenza.setSalvataggioFallisce(true);

        try {
            servizio.cancellaSerieFutura(s);
            fail("Era attesa ErrorePersistenzaException");
        } catch (ErrorePersistenzaException e) {
            // Oracle
            assertEquals(3, servizio.contaOccorrenzeFuture(s));
            assertTrue(notifiche.getEventiRicevuti().isEmpty());
        }
    }
}
