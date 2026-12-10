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
import java.util.Collections;
import java.time.temporal.TemporalAdjusters;
import prenotazioneaule.modello.DiarioSettimanale;
import prenotazioneaule.modello.StatoSlot;
import prenotazioneaule.modello.TipoConflitto;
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
import prenotazioneaule.persistenza.ErrorePersistenzaException;

/**
 * @brief Test di unita' della classe ServizioDisponibilita (metodi
 *        isDataSelezionabile, cercaAuleDisponibili e generaDiario).
 *
 * Casi di test black-box ricavati dal contratto:
 * - isDataSelezionabile: true se la data non e' passata ed e' didattica;
 * - cercaAuleDisponibili: aule attive con capienza sufficiente, libere
 *   nella fascia indicata, purche' il docente non sia impegnato; risultato
 *   ordinato per nome; archivio invariato.
 *
 * Classi di equivalenza e valori limite:
 * - data: ieri (limite, passata), oggi (limite), futura didattica, futura
 *   festiva, domenica;
 * - capienza minima: assente, uguale alla capienza di un'aula (limite
 *   ammesso), superiore a tutte;
 * - fascia: assente, solo data, completa; prenotazione dell'aula
 *   sovrapposta, consecutiva (limite senza conflitto), in altra data;
 * - docente: libero / impegnato in un'altra aula nella fascia;
 * - generaDiario: prenotazione dell'aula, del docente in un'altra aula,
 *   di altre aule e docenti, fuori settimana, esclusa; docente null;
 *   giorno festivo, domenica, settimana passata; precedenza dell'aula
 *   occupata; slot ai bordi di una prenotazione.
 *
 * L'archivio e' fornito da un GestoreArchivio reale (gia' verificato)
 * caricato tramite GestorePersistenzaStub, quindi senza file. Per
 * cercaAuleDisponibili le date sono fisse (mercoledi' 10/03/2027): il
 * metodo non dipende dal momento corrente. Per isDataSelezionabile le date
 * sono calcolate rispetto al giorno di esecuzione. Per generaDiario si
 * usa una settimana futura (che inizia il lunedi' almeno due settimane
 * dopo oggi), cosi' nessuno slot risulta trascorso, oppure una settimana
 * interamente passata, quando si verifica proprio quel caso.
 *
 * @see ServizioDisponibilita
 */
public class ServizioDisponibilitaTest {

    /** Data fissa delle prenotazioni usate per cercaAuleDisponibili (mercoledi'). */
    private static final LocalDate DATA = LocalDate.of(2027, 3, 10);

    // Oggetti della fixture, ricreati prima di ogni test da setUp().
    private Archivio archivio;
    private Aula aulaA;
    private Aula aulaB;
    private Aula aulaC;
    private Docente rossi;
    private Docente bianchi;
    private Set<LocalDate> festivi;
    private ServizioDisponibilita servizio;

    /**
     * @brief Fixture: archivio con tre aule (inserite non in ordine di
     *        nome) e due docenti, caricato in un GestoreArchivio tramite lo
     *        stub; calendario senza festivita' (solo le domeniche).
     */
    @BeforeEach
    public void setUp() throws ErrorePersistenzaException {
        aulaA = new Aula("A1", "Aula A", "Edificio E", 0, 100);
        aulaB = new Aula("B1", "Aula B", "Edificio E", 1, 50);
        aulaC = new Aula("C1", "Aula C", "Edificio F", 2, 30);
        rossi = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        bianchi = new Docente("anna.bianchi@unisa.it", "Anna", "Bianchi");

        archivio = new Archivio();
        // Ordine di inserimento diverso dall'ordine alfabetico, per verificare l'ordinamento.
        archivio.aggiungiAula(aulaC);
        archivio.aggiungiAula(aulaA);
        archivio.aggiungiAula(aulaB);

        GestorePersistenzaStub stub = new GestorePersistenzaStub();
        stub.setArchivioDaCaricare(archivio);
        GestoreArchivio gestore = new GestoreArchivio(stub);
        gestore.caricaArchivio();

        festivi = new HashSet<>();
        servizio = new ServizioDisponibilita(gestore, new CalendarioAccademico(festivi));
    }

    /**
     * @brief Metodo di supporto: registra una prenotazione esistente in DATA.
     *
     * @param[in] codice Codice della prenotazione.
     * @param[in] aula Aula occupata.
     * @param[in] docente Docente responsabile.
     * @param[in] inizio Ora di inizio (intera).
     * @param[in] fine Ora di fine (intera).
     */
    private void registra(String codice, Aula aula, Docente docente, int inizio, int fine) {
        archivio.aggiungiPrenotazione(new Prenotazione(codice, aula, docente, TipoAttivita.LEZIONE,
                "Lezione", new FasciaOraria(DATA, LocalTime.of(inizio, 0), LocalTime.of(fine, 0)), null));
    }

    /**
     * @brief Metodo di supporto: criteri del docente indicato in DATA, nella
     *        fascia indicata, senza capienza minima.
     *
     * @param[in] docente Docente responsabile.
     * @param[in] inizio Ora di inizio (intera).
     * @param[in] fine Ora di fine (intera).
     * @return I criteri di ricerca.
     */
    private static CriteriDisponibilita criteriFascia(Docente docente, int inizio, int fine) {
        return new CriteriDisponibilita(docente, DATA, LocalTime.of(inizio, 0),
                LocalTime.of(fine, 0), null);
    }

    /**
     * @brief Metodo di supporto: primo giorno dopo oggi che non e' domenica.
     *
     * @return Una data futura didattica (in assenza di festivita').
     */
    private static LocalDate prossimoGiornoFeriale() {
        LocalDate data = LocalDate.now().plusDays(1);
        if (data.getDayOfWeek() == DayOfWeek.SUNDAY) {
            data = data.plusDays(1);
        }
        return data;
    }

    // ------------------------------------------------------------------
    // isDataSelezionabile
    // ------------------------------------------------------------------

    /**
     * UTCn.1 - Data futura didattica.
     *
     * Test items: isDataSelezionabile.
     * Input: primo giorno dopo oggi che non e' domenica, nessuna festivita'.
     * Oracle: true.
     */
    @Test
    public void testDataFuturaDidattica() {
        // Input: giorno feriale futuro.
        LocalDate data = prossimoGiornoFeriale();

        // Oracle: selezionabile.
        assertTrue(servizio.isDataSelezionabile(data));
    }

    /**
     * UTCn.2 - Data passata (valore limite: ieri).
     *
     * Test items: isDataSelezionabile.
     * Input: ieri.
     * Oracle: false.
     */
    @Test
    public void testDataIeri() {
        // Input: giorno precedente a oggi.
        LocalDate ieri = LocalDate.now().minusDays(1);

        // Oracle: non selezionabile.
        assertFalse(servizio.isDataSelezionabile(ieri));
    }

    /**
     * UTCn.3 - Data odierna (valore limite).
     *
     * Test items: isDataSelezionabile.
     * Input: oggi.
     * Oracle: la data non e' scartata come passata, quindi il risultato
     *         coincide con il fatto che oggi sia didattico per il calendario
     *         (gia' verificato da CalendarioAccademicoTest): true, salvo che
     *         oggi sia domenica.
     */
    @Test
    public void testDataOggi() {
        // Input: data odierna.
        LocalDate oggi = LocalDate.now();

        // Oracle: dipende solo dal calendario, non dal fatto di essere oggi.
        assertEquals(oggi.getDayOfWeek() != DayOfWeek.SUNDAY, servizio.isDataSelezionabile(oggi));
    }

    /**
     * UTCn.4 - Data futura festiva o di sospensione didattica.
     *
     * Test items: isDataSelezionabile.
     * Input: giorno feriale futuro inserito tra le date non didattiche del
     *        calendario.
     * Oracle: false.
     */
    @Test
    public void testDataFuturaFestiva() throws ErrorePersistenzaException {
        // Input: calendario con il giorno feriale futuro festivo.
        LocalDate data = prossimoGiornoFeriale();
        Set<LocalDate> giorni = new HashSet<>();
        giorni.add(data);
        GestorePersistenzaStub stub = new GestorePersistenzaStub();
        GestoreArchivio gestore = new GestoreArchivio(stub);
        gestore.caricaArchivio();
        ServizioDisponibilita conFestivo = new ServizioDisponibilita(gestore, new CalendarioAccademico(giorni));

        // Oracle: non selezionabile.
        assertFalse(conFestivo.isDataSelezionabile(data));
    }

    /**
     * UTCn.5 - Domenica futura.
     *
     * Test items: isDataSelezionabile.
     * Input: la prima domenica dopo oggi.
     * Oracle: false (la domenica e' sempre non didattica).
     */
    @Test
    public void testDomenicaFutura() {
        // Input: prossima domenica.
        LocalDate data = LocalDate.now().plusDays(1);
        while (data.getDayOfWeek() != DayOfWeek.SUNDAY) {
            data = data.plusDays(1);
        }

        // Oracle: non selezionabile.
        assertFalse(servizio.isDataSelezionabile(data));
    }

    // ------------------------------------------------------------------
    // cercaAuleDisponibili: filtri su aule e capienza
    // ------------------------------------------------------------------

    /**
     * UTCn.6 - Solo il docente: tutte le aule, ordinate per nome.
     *
     * Test items: cercaAuleDisponibili.
     * Input: criteri con il solo docente; aule inserite nell'ordine C, A, B.
     * Oracle: [Aula A, Aula B, Aula C].
     */
    @Test
    public void testSoloDocenteTutteLeAuleOrdinate() {
        // Input: nessun filtro facoltativo.
        List<Aula> aule = servizio.cercaAuleDisponibili(
                new CriteriDisponibilita(rossi, null, null, null, null));

        // Oracle: tutte le aule in ordine alfabetico.
        assertEquals(3, aule.size());
        assertTrue(aule.get(0) == aulaA);
        assertTrue(aule.get(1) == aulaB);
        assertTrue(aule.get(2) == aulaC);
    }

    /**
     * UTCn.7 - Capienza minima uguale alla capienza di un'aula (valore limite).
     *
     * Test items: cercaAuleDisponibili.
     * Input: capienza minima 50 (aule da 100, 50 e 30 posti).
     * Oracle: [Aula A, Aula B]: la capienza uguale e' ammessa.
     */
    @Test
    public void testCapienzaMinimaUguale() {
        // Input: capienza minima pari a quella dell'aula B.
        List<Aula> aule = servizio.cercaAuleDisponibili(
                new CriteriDisponibilita(rossi, null, null, null, 50));

        // Oracle: escluse solo le aule con capienza inferiore.
        assertEquals(2, aule.size());
        assertTrue(aule.get(0) == aulaA);
        assertTrue(aule.get(1) == aulaB);
    }

    /**
     * UTCn.8 - Capienza minima superiore a tutte le aule.
     *
     * Test items: cercaAuleDisponibili.
     * Input: capienza minima 101.
     * Oracle: lista vuota.
     */
    @Test
    public void testCapienzaMinimaTroppoAlta() {
        // Input: nessuna aula abbastanza grande.
        List<Aula> aule = servizio.cercaAuleDisponibili(
                new CriteriDisponibilita(rossi, null, null, null, 101));

        // Oracle: nessuna aula.
        assertTrue(aule.isEmpty());
    }

    // ------------------------------------------------------------------
    // cercaAuleDisponibili: disponibilita' nella fascia
    // ------------------------------------------------------------------

    /**
     * UTCn.9 - Aula occupata nella fascia richiesta.
     *
     * Test items: cercaAuleDisponibili.
     * Input: aula A occupata da Bianchi dalle 10 alle 12; criteri di Rossi
     *        dalle 09 alle 11.
     * Oracle: [Aula B, Aula C].
     */
    @Test
    public void testAulaOccupataEsclusa() {
        // Input: sovrapposizione 10-11 sull'aula A.
        registra("P1", aulaA, bianchi, 10, 12);

        List<Aula> aule = servizio.cercaAuleDisponibili(criteriFascia(rossi, 9, 11));

        // Oracle: l'aula A non e' disponibile.
        assertEquals(2, aule.size());
        assertTrue(aule.get(0) == aulaB);
        assertTrue(aule.get(1) == aulaC);
    }

    /**
     * UTCn.10 - Prenotazione dell'aula consecutiva alla fascia (valore limite).
     *
     * Test items: cercaAuleDisponibili.
     * Input: aula A occupata dalle 11 alle 13; criteri dalle 09 alle 11.
     * Oracle: tutte e tre le aule (le fasce consecutive non si sovrappongono).
     */
    @Test
    public void testPrenotazioneConsecutiva() {
        // Input: l'aula A si libera proprio alle 11.
        registra("P1", aulaA, bianchi, 11, 13);

        List<Aula> aule = servizio.cercaAuleDisponibili(criteriFascia(rossi, 9, 11));

        // Oracle: nessuna aula esclusa.
        assertEquals(3, aule.size());
    }

    /**
     * UTCn.11 - Prenotazione dell'aula in un'altra data.
     *
     * Test items: cercaAuleDisponibili.
     * Input: aula A occupata dalle 09 alle 11 del giorno dopo DATA; criteri
     *        dalle 09 alle 11 di DATA.
     * Oracle: tutte e tre le aule.
     */
    @Test
    public void testPrenotazioneAltraData() {
        // Input: stessa fascia, data diversa.
        archivio.aggiungiPrenotazione(new Prenotazione("P1", aulaA, bianchi, TipoAttivita.LEZIONE,
                "Lezione", new FasciaOraria(DATA.plusDays(1), LocalTime.of(9, 0), LocalTime.of(11, 0)), null));

        List<Aula> aule = servizio.cercaAuleDisponibili(criteriFascia(rossi, 9, 11));

        // Oracle: nessuna aula esclusa.
        assertEquals(3, aule.size());
    }

    /**
     * UTCn.12 - Docente gia' impegnato nella fascia in un'altra aula.
     *
     * Test items: cercaAuleDisponibili.
     * Input: Rossi ha una prenotazione nell'aula B dalle 09 alle 10;
     *        criteri di Rossi dalle 09 alle 11.
     * Oracle: lista vuota: con il docente impegnato nessuna aula e'
     *         utilizzabile.
     */
    @Test
    public void testDocenteImpegnato() {
        // Input: il docente e' gia' impegnato nella fascia.
        registra("P1", aulaB, rossi, 9, 10);

        List<Aula> aule = servizio.cercaAuleDisponibili(criteriFascia(rossi, 9, 11));

        // Oracle: nessuna aula.
        assertTrue(aule.isEmpty());
    }

    /**
     * UTCn.13 - Solo la data, senza orari: nessun filtro di disponibilita'.
     *
     * Test items: cercaAuleDisponibili.
     * Input: aula A occupata da Bianchi in DATA dalle 10 alle 12 e Rossi
     *        impegnato in DATA nell'aula B; criteri di Rossi con DATA e senza
     *        orari.
     * Oracle: tutte e tre le aule.
     */
    @Test
    public void testSoloDataSenzaOrari() {
        // Input: prenotazioni nella data, ma criteri senza fascia oraria.
        registra("P1", aulaA, bianchi, 10, 12);
        registra("P2", aulaB, rossi, 14, 16);

        List<Aula> aule = servizio.cercaAuleDisponibili(
                new CriteriDisponibilita(rossi, DATA, null, null, null));

        // Oracle: la data da sola non esclude aule.
        assertEquals(3, aule.size());
    }

    /**
     * UTCn.14 - Capienza minima e fascia combinate.
     *
     * Test items: cercaAuleDisponibili.
     * Input: aula B occupata da Bianchi dalle 09 alle 11; criteri di Rossi
     *        dalle 09 alle 11 con capienza minima 50.
     * Oracle: [Aula A]: B e' occupata, C e' troppo piccola.
     */
    @Test
    public void testCapienzaEFasciaCombinate() {
        // Input: due filtri insieme.
        registra("P1", aulaB, bianchi, 9, 11);

        List<Aula> aule = servizio.cercaAuleDisponibili(new CriteriDisponibilita(rossi, DATA,
                LocalTime.of(9, 0), LocalTime.of(11, 0), 50));

        // Oracle: resta solo l'aula A.
        assertEquals(1, aule.size());
        assertTrue(aule.get(0) == aulaA);
    }

    /**
     * UTCn.15 - L'archivio non viene modificato.
     *
     * Test items: cercaAuleDisponibili.
     * Input: archivio con 3 aule e una prenotazione; ricerca con fascia e
     *        capienza; poi si svuota la lista restituita.
     * Oracle: l'archivio contiene ancora 3 aule nello stesso ordine di
     *         inserimento e 1 prenotazione: la lista restituita e' nuova e
     *         non e' collegata all'archivio.
     */
    @Test
    public void testArchivioNonModificato() {
        // Input: ricerca e modifica della lista restituita.
        registra("P1", aulaA, bianchi, 10, 12);
        List<Aula> aule = servizio.cercaAuleDisponibili(new CriteriDisponibilita(rossi, DATA,
                LocalTime.of(9, 0), LocalTime.of(11, 0), 30));
        aule.clear();

        // Oracle: archivio invariato.
        assertEquals(3, archivio.getAule().size());
        assertTrue(archivio.getAule().get(0) == aulaC);
        assertEquals(1, archivio.getPrenotazioni().size());
    }

    // ------------------------------------------------------------------
    // generaDiario
    // ------------------------------------------------------------------

    /**
     * @brief Metodo di supporto: lunedi' di una settimana futura (almeno due
     *        settimane dopo oggi), in cui nessuno slot e' gia' trascorso.
     *
     * @return Il lunedi' della settimana futura.
     */
    private static LocalDate lunediFuturo() {
        return LocalDate.now().plusWeeks(2).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    /**
     * @brief Metodo di supporto: registra una prenotazione nella data indicata.
     *
     * @param[in] codice Codice della prenotazione.
     * @param[in] aula Aula occupata.
     * @param[in] docente Docente responsabile.
     * @param[in] data Data della prenotazione.
     * @param[in] inizio Ora di inizio (intera).
     * @param[in] fine Ora di fine (intera).
     * @return La prenotazione registrata.
     */
    private Prenotazione registraIl(String codice, Aula aula, Docente docente, LocalDate data,
                                    int inizio, int fine) {
        Prenotazione p = new Prenotazione(codice, aula, docente, TipoAttivita.LEZIONE, "Lezione",
                new FasciaOraria(data, LocalTime.of(inizio, 0), LocalTime.of(fine, 0)), null);
        archivio.aggiungiPrenotazione(p);
        return p;
    }

    /**
     * @brief Metodo di supporto: slot alle ore indicate (intere).
     *
     * @param[in] ora Ora di inizio dello slot.
     * @return L'orario corrispondente.
     */
    private static LocalTime ore(int ora) {
        return LocalTime.of(ora, 0);
    }

    /**
     * UTCn.16 - Settimana futura senza prenotazioni.
     *
     * Test items: generaDiario.
     * Input: aula A, docente Rossi, mercoledi' di una settimana futura,
     *        archivio senza prenotazioni, nessun festivo.
     * Oracle: gli slot da lunedi' a sabato (es. 08:00 e 17:00) sono LIBERO;
     *         gli slot della domenica sono NON_PRENOTABILE.
     */
    @Test
    public void testDiarioSettimanaVuota() {
        // Input: settimana futura vuota.
        LocalDate lunedi = lunediFuturo();
        DiarioSettimanale diario = servizio.generaDiario(aulaA, rossi, lunedi.plusDays(2), null);

        // Oracle: giorni feriali liberi, domenica non prenotabile.
        assertEquals(StatoSlot.LIBERO, diario.getStato(lunedi, ore(8)));
        assertEquals(StatoSlot.LIBERO, diario.getStato(lunedi.plusDays(5), ore(17)));
        assertEquals(StatoSlot.NON_PRENOTABILE, diario.getStato(lunedi.plusDays(6), ore(8)));
        assertEquals(StatoSlot.NON_PRENOTABILE, diario.getStato(lunedi.plusDays(6), ore(17)));
    }

    /**
     * UTCn.17 - Prenotazione dell'aula nella settimana.
     *
     * Test items: generaDiario.
     * Input: aula A occupata da Bianchi il mercoledi' dalle 10 alle 12;
     *        diario dell'aula A per il docente Rossi.
     * Oracle: slot 10:00 e 11:00 AULA_OCCUPATA, con quella prenotazione e
     *         causa AULA_OCCUPATA; slot 09:00 e 12:00 (bordi) LIBERO.
     */
    @Test
    public void testDiarioAulaOccupata() {
        // Input: una prenotazione dell'aula.
        LocalDate mercoledi = lunediFuturo().plusDays(2);
        Prenotazione p = registraIl("P1", aulaA, bianchi, mercoledi, 10, 12);

        DiarioSettimanale diario = servizio.generaDiario(aulaA, rossi, mercoledi, null);

        // Oracle: occupati solo gli slot della prenotazione.
        assertEquals(StatoSlot.AULA_OCCUPATA, diario.getStato(mercoledi, ore(10)));
        assertEquals(StatoSlot.AULA_OCCUPATA, diario.getStato(mercoledi, ore(11)));
        assertTrue(diario.getPrenotazione(mercoledi, ore(10)).get() == p);
        assertEquals(TipoConflitto.AULA_OCCUPATA, diario.getCausa(mercoledi, ore(11)));
        assertEquals(StatoSlot.LIBERO, diario.getStato(mercoledi, ore(9)));
        assertEquals(StatoSlot.LIBERO, diario.getStato(mercoledi, ore(12)));
    }

    /**
     * UTCn.18 - Docente impegnato in un'altra aula.
     *
     * Test items: generaDiario.
     * Input: Rossi ha una prenotazione nell'aula B il martedi' dalle 14
     *        alle 15; diario dell'aula A per Rossi.
     * Oracle: slot 14:00 del martedi' DOCENTE_IMPEGNATO, con quella
     *         prenotazione e causa DOCENTE_IMPEGNATO.
     */
    @Test
    public void testDiarioDocenteImpegnato() {
        // Input: impegno del docente altrove.
        LocalDate martedi = lunediFuturo().plusDays(1);
        Prenotazione p = registraIl("P1", aulaB, rossi, martedi, 14, 15);

        DiarioSettimanale diario = servizio.generaDiario(aulaA, rossi, martedi, null);

        // Oracle: slot segnato come impegno del docente.
        assertEquals(StatoSlot.DOCENTE_IMPEGNATO, diario.getStato(martedi, ore(14)));
        assertTrue(diario.getPrenotazione(martedi, ore(14)).get() == p);
        assertEquals(TipoConflitto.DOCENTE_IMPEGNATO, diario.getCausa(martedi, ore(14)));
    }

    /**
     * UTCn.19 - Prenotazione di un'altra aula e di un altro docente.
     *
     * Test items: generaDiario.
     * Input: Bianchi ha una prenotazione nell'aula B il martedi' dalle 14
     *        alle 15; diario dell'aula A per Rossi.
     * Oracle: lo slot resta LIBERO.
     */
    @Test
    public void testDiarioPrenotazioneEstranea() {
        // Input: prenotazione che non riguarda ne' l'aula ne' il docente.
        LocalDate martedi = lunediFuturo().plusDays(1);
        registraIl("P1", aulaB, bianchi, martedi, 14, 15);

        DiarioSettimanale diario = servizio.generaDiario(aulaA, rossi, martedi, null);

        // Oracle: slot libero.
        assertEquals(StatoSlot.LIBERO, diario.getStato(martedi, ore(14)));
    }

    /**
     * UTCn.20 - Aula occupata e docente impegnato nello stesso slot.
     *
     * Test items: generaDiario.
     * Input: il giovedi' dalle 09 alle 10 l'aula A e' occupata da Bianchi e
     *        Rossi e' impegnato nell'aula B; diario dell'aula A per Rossi.
     * Oracle: AULA_OCCUPATA con la prenotazione dell'aula (l'occupazione
     *         dell'aula ha la precedenza).
     */
    @Test
    public void testDiarioPrecedenzaAulaOccupata() {
        // Input: due prenotazioni nello stesso slot (prima quella del docente).
        LocalDate giovedi = lunediFuturo().plusDays(3);
        registraIl("P1", aulaB, rossi, giovedi, 9, 10);
        Prenotazione inAula = registraIl("P2", aulaA, bianchi, giovedi, 9, 10);

        DiarioSettimanale diario = servizio.generaDiario(aulaA, rossi, giovedi, null);

        // Oracle: prevale l'aula occupata.
        assertEquals(StatoSlot.AULA_OCCUPATA, diario.getStato(giovedi, ore(9)));
        assertTrue(diario.getPrenotazione(giovedi, ore(9)).get() == inAula);
    }

    /**
     * UTCn.21 - Prenotazione dell'aula nella settimana successiva.
     *
     * Test items: generaDiario.
     * Input: aula A occupata il mercoledi' della settimana dopo, dalle 10
     *        alle 12; diario dell'aula A della settimana futura.
     * Oracle: lo slot 10:00 del mercoledi' della settimana richiesta e'
     *         LIBERO.
     */
    @Test
    public void testDiarioPrenotazioneFuoriSettimana() {
        // Input: prenotazione nella settimana successiva.
        LocalDate mercoledi = lunediFuturo().plusDays(2);
        registraIl("P1", aulaA, bianchi, mercoledi.plusWeeks(1), 10, 12);

        DiarioSettimanale diario = servizio.generaDiario(aulaA, rossi, mercoledi, null);

        // Oracle: la settimana richiesta non ne risente.
        assertEquals(StatoSlot.LIBERO, diario.getStato(mercoledi, ore(10)));
    }

    /**
     * UTCn.22 - Prenotazione esclusa (prenotazione in modifica).
     *
     * Test items: generaDiario.
     * Input: aula A occupata il mercoledi' dalle 10 alle 12; la stessa
     *        prenotazione e' indicata tra le escluse.
     * Oracle: gli slot 10:00 e 11:00 sono LIBERO.
     */
    @Test
    public void testDiarioPrenotazioneEsclusa() {
        // Input: la prenotazione da modificare non occupa il proprio slot.
        LocalDate mercoledi = lunediFuturo().plusDays(2);
        Prenotazione p = registraIl("P1", aulaA, rossi, mercoledi, 10, 12);

        DiarioSettimanale diario = servizio.generaDiario(aulaA, rossi, mercoledi,
                Collections.singletonList(p));

        // Oracle: slot liberi.
        assertEquals(StatoSlot.LIBERO, diario.getStato(mercoledi, ore(10)));
        assertEquals(StatoSlot.LIBERO, diario.getStato(mercoledi, ore(11)));
    }

    /**
     * UTCn.23 - Docente null (sola consultazione).
     *
     * Test items: generaDiario.
     * Input: Rossi impegnato nell'aula B il martedi' dalle 14 alle 15 e aula
     *        A occupata il martedi' dalle 09 alle 10; diario dell'aula A con
     *        docente null.
     * Oracle: slot 09:00 AULA_OCCUPATA; slot 14:00 LIBERO (nessun docente
     *         di cui segnalare impegni).
     */
    @Test
    public void testDiarioDocenteNull() {
        // Input: consultazione senza docente.
        LocalDate martedi = lunediFuturo().plusDays(1);
        registraIl("P1", aulaB, rossi, martedi, 14, 15);
        registraIl("P2", aulaA, bianchi, martedi, 9, 10);

        DiarioSettimanale diario = servizio.generaDiario(aulaA, null, martedi, null);

        // Oracle: solo le occupazioni dell'aula.
        assertEquals(StatoSlot.AULA_OCCUPATA, diario.getStato(martedi, ore(9)));
        assertEquals(StatoSlot.LIBERO, diario.getStato(martedi, ore(14)));
    }

    /**
     * UTCn.24 - Giorno festivo nella settimana.
     *
     * Test items: generaDiario.
     * Input: calendario con il mercoledi' della settimana futura festivo;
     *        archivio senza prenotazioni.
     * Oracle: tutti gli slot del mercoledi' (08:00 e 17:00) sono
     *         NON_PRENOTABILE; il martedi' resta LIBERO.
     */
    @Test
    public void testDiarioGiornoFestivo() {
        // Input: mercoledi' festivo.
        LocalDate mercoledi = lunediFuturo().plusDays(2);
        festivi.add(mercoledi);
        ServizioDisponibilita conFestivo = new ServizioDisponibilita(gestoreFixture(), new CalendarioAccademico(festivi));

        DiarioSettimanale diario = conFestivo.generaDiario(aulaA, rossi, mercoledi, null);

        // Oracle: giorno festivo non prenotabile.
        assertEquals(StatoSlot.NON_PRENOTABILE, diario.getStato(mercoledi, ore(8)));
        assertEquals(StatoSlot.NON_PRENOTABILE, diario.getStato(mercoledi, ore(17)));
        assertEquals(StatoSlot.LIBERO, diario.getStato(mercoledi.minusDays(1), ore(8)));
    }

    /**
     * UTCn.25 - Settimana passata.
     *
     * Test items: generaDiario.
     * Input: aula A occupata il mercoledi' di due settimane fa dalle 10
     *        alle 11; diario di quella settimana.
     * Oracle: gli slot liberi sono NON_PRENOTABILE (orario trascorso); lo
     *         slot occupato resta AULA_OCCUPATA, consultabile nello storico.
     */
    @Test
    public void testDiarioSettimanaPassata() {
        // Input: settimana interamente trascorsa.
        LocalDate mercolediPassato = LocalDate.now().minusWeeks(2)
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).plusDays(2);
        registraIl("P1", aulaA, bianchi, mercolediPassato, 10, 11);

        DiarioSettimanale diario = servizio.generaDiario(aulaA, rossi, mercolediPassato, null);

        // Oracle: slot trascorsi non prenotabili, occupazione visibile.
        assertEquals(StatoSlot.NON_PRENOTABILE, diario.getStato(mercolediPassato, ore(9)));
        assertEquals(StatoSlot.AULA_OCCUPATA, diario.getStato(mercolediPassato, ore(10)));
    }

    /**
     * UTCn.26 - Data di riferimento di domenica: la settimana parte dal
     * lunedi' precedente.
     *
     * Test items: generaDiario.
     * Input: aula A occupata il lunedi' della settimana futura dalle 08 alle
     *        09; diario richiesto con la domenica della stessa settimana.
     * Oracle: lo slot 08:00 del lunedi' e' AULA_OCCUPATA.
     */
    @Test
    public void testDiarioDataRiferimentoDomenica() {
        // Input: data di riferimento all'ultimo giorno della settimana.
        LocalDate lunedi = lunediFuturo();
        registraIl("P1", aulaA, bianchi, lunedi, 8, 9);

        DiarioSettimanale diario = servizio.generaDiario(aulaA, rossi, lunedi.plusDays(6), null);

        // Oracle: il lunedi' appartiene alla stessa settimana.
        assertEquals(StatoSlot.AULA_OCCUPATA, diario.getStato(lunedi, ore(8)));
    }

    /**
     * UTCn.27 - generaDiario non modifica l'archivio.
     *
     * Test items: generaDiario.
     * Input: archivio con 3 aule e 2 prenotazioni; generazione del diario.
     * Oracle: l'archivio contiene ancora 3 aule e 2 prenotazioni.
     */
    @Test
    public void testDiarioArchivioNonModificato() {
        // Input: generazione del diario su un archivio non vuoto.
        LocalDate mercoledi = lunediFuturo().plusDays(2);
        registraIl("P1", aulaA, bianchi, mercoledi, 10, 12);
        registraIl("P2", aulaB, rossi, mercoledi, 14, 15);

        servizio.generaDiario(aulaA, rossi, mercoledi, null);

        // Oracle: archivio invariato.
        assertEquals(3, archivio.getAule().size());
        assertEquals(2, archivio.getPrenotazioni().size());
    }

    /**
     * @brief Metodo di supporto: GestoreArchivio caricato con l'archivio
     *        della fixture tramite lo stub.
     *
     * @return Il gestore caricato.
     */
    private GestoreArchivio gestoreFixture() {
        GestorePersistenzaStub stub = new GestorePersistenzaStub();
        stub.setArchivioDaCaricare(archivio);
        GestoreArchivio gestore = new GestoreArchivio(stub);
        try {
            gestore.caricaArchivio();
        } catch (ErrorePersistenzaException e) {
            fail("Lo stub non deve fallire nel caricamento");
        }
        return gestore;
    }
}
