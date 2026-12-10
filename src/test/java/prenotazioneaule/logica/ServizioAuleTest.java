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
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import prenotazioneaule.modello.Archivio;
import prenotazioneaule.modello.Aula;
import prenotazioneaule.modello.CriteriRicercaAula;
import prenotazioneaule.modello.Docente;
import prenotazioneaule.modello.FasciaOraria;
import prenotazioneaule.modello.Prenotazione;
import prenotazioneaule.modello.TipoAttivita;
import prenotazioneaule.persistenza.ErrorePersistenzaException;

/**
 * @brief Test di unita' della classe ServizioAule.
 *
 * Casi di test black-box ricavati dal contratto dei metodi:
 * - elenco e cerca: aule attive (filtrate dai criteri) ordinate per nome;
 * - richiedeConfermaRiduzioneCapienza: true solo se la capienza si riduce
 *   e l'aula ha prenotazioni future;
 * - contaPrenotazioniFuture: prenotazioni non ancora iniziate dell'aula;
 * - inserisci, modifica, elimina: validazione, rifiuti, salvataggio,
 *   notifiche (RIDUZIONE_CAPIENZA, CANCELLAZIONE_AULA) ed esito.
 *
 * Classi di equivalenza e valori limite principali:
 * - capienza nuova: minore (riduzione), uguale (limite), maggiore;
 * - prenotazioni dell'aula: nessuna, solo passate, future e passate;
 * - dati dell'aula: validi / non validi; codice nuovo / gia' presente
 *   (anche con maiuscole diverse); aula presente / assente;
 * - salvataggio: riuscito / fallito; notifica: riuscita / non riuscita.
 *
 * Isolamento con test stub (Lez. 18): GestorePersistenzaStub al posto della
 * persistenza, GestoreNotificheStub al posto delle notifiche e, per cerca,
 * una sottoclasse di CriteriRicercaAula che accetta le aule indicate. Si
 * usa il GestoreArchivio reale, gia' verificato. Le prenotazioni future e
 * passate sono create rispetto al giorno di esecuzione (domani, ieri). Le
 * eccezioni attese sono verificate con lo schema try / fail / catch.
 *
 * @see ServizioAule
 */
public class ServizioAuleTest {

    // Oggetti della fixture, ricreati prima di ogni test da setUp().
    private Archivio archivio;
    private GestorePersistenzaStub persistenza;
    private GestoreNotificheStub notifiche;
    private GestoreArchivio gestoreArchivio;
    private ServizioAule servizio;
    private Aula aulaA;
    private Aula aulaB;
    private Aula aulaC;
    private Docente rossi;

    /**
     * @brief Stub di CriteriRicercaAula: accetta solo le aule con i codici
     *        indicati, cosi' il test di cerca non dipende
     *        dall'implementazione di CriteriRicercaAula#soddisfattoDa.
     */
    private static class CriteriAccettaCodici extends CriteriRicercaAula {
        private final Set<String> codiciAccettati;

        CriteriAccettaCodici(String... codici) {
            super(null, null, null);
            codiciAccettati = new HashSet<>(Arrays.asList(codici));
        }

        @Override
        public boolean soddisfattoDa(Aula aula) {
            return codiciAccettati.contains(aula.getCodice());
        }
    }

    /**
     * @brief Fixture: archivio con tre aule (inserite non in ordine di
     *        nome) caricato in un GestoreArchivio tramite lo stub di
     *        persistenza; servizio con lo stub delle notifiche.
     */
    @BeforeEach
    public void setUp() throws ErrorePersistenzaException {
        aulaA = new Aula("A1", "Aula A", "Edificio E", 0, 100);
        aulaB = new Aula("B1", "Aula B", "Edificio E", 1, 50);
        aulaC = new Aula("C1", "Aula C", "Edificio F", 2, 30);
        rossi = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");

        archivio = new Archivio();
        archivio.aggiungiAula(aulaC);
        archivio.aggiungiAula(aulaA);
        archivio.aggiungiAula(aulaB);

        persistenza = new GestorePersistenzaStub();
        persistenza.setArchivioDaCaricare(archivio);
        gestoreArchivio = new GestoreArchivio(persistenza);
        gestoreArchivio.caricaArchivio();

        notifiche = new GestoreNotificheStub();
        servizio = new ServizioAule(gestoreArchivio, notifiche);
    }

    /**
     * @brief Metodo di supporto: registra una prenotazione dell'aula,
     *        dalle 10 alle 12 della data indicata.
     *
     * @param[in] codice Codice della prenotazione.
     * @param[in] aula Aula prenotata.
     * @param[in] data Data della prenotazione.
     * @return La prenotazione registrata.
     */
    private Prenotazione registra(String codice, Aula aula, LocalDate data) {
        Prenotazione p = new Prenotazione(codice, aula, rossi, TipoAttivita.LEZIONE, "Lezione",
                new FasciaOraria(data, LocalTime.of(10, 0), LocalTime.of(12, 0)), null);
        gestoreArchivio.getArchivio().aggiungiPrenotazione(p);
        return p;
    }

    /** @brief Data di domani (prenotazione futura). @return Domani. */
    private static LocalDate domani() {
        return LocalDate.now().plusDays(1);
    }

    /** @brief Data di ieri (prenotazione passata). @return Ieri. */
    private static LocalDate ieri() {
        return LocalDate.now().minusDays(1);
    }

    // ------------------------------------------------------------------
    // elenco e cerca
    // ------------------------------------------------------------------

    /**
     * UTCn.1 - Elenco ordinato per nome.
     *
     * Test items: elenco.
     * Input: archivio con le aule inserite nell'ordine C, A, B.
     * Oracle: [Aula A, Aula B, Aula C]; svuotando la lista restituita
     *         l'archivio conserva le 3 aule.
     */
    @Test
    public void testElencoOrdinato() {
        // Input: elenco delle aule.
        List<Aula> aule = servizio.elenco();

        // Oracle: ordine alfabetico e lista indipendente dall'archivio.
        assertEquals(3, aule.size());
        assertTrue(aule.get(0) == aulaA);
        assertTrue(aule.get(1) == aulaB);
        assertTrue(aule.get(2) == aulaC);
        aule.clear();
        assertEquals(3, gestoreArchivio.getArchivio().getAule().size());
    }

    /**
     * UTCn.2 - Elenco di un archivio senza aule.
     *
     * Test items: elenco.
     * Input: servizio su un archivio vuoto.
     * Oracle: lista vuota.
     */
    @Test
    public void testElencoVuoto() throws ErrorePersistenzaException {
        // Input: archivio vuoto.
        GestoreArchivio vuoto = new GestoreArchivio(new GestorePersistenzaStub());
        vuoto.caricaArchivio();

        // Oracle: nessuna aula.
        assertTrue(new ServizioAule(vuoto, notifiche).elenco().isEmpty());
    }

    /**
     * UTCn.3 - Ricerca: solo le aule che soddisfano i criteri, ordinate.
     *
     * Test items: cerca.
     * Input: criteri che accettano le aule C1 e A1.
     * Oracle: [Aula A, Aula C].
     */
    @Test
    public void testCercaFiltraEOrdina() {
        // Input: criteri soddisfatti da due aule.
        List<Aula> trovate = servizio.cerca(new CriteriAccettaCodici("C1", "A1"));

        // Oracle: solo quelle aule, in ordine di nome.
        assertEquals(2, trovate.size());
        assertTrue(trovate.get(0) == aulaA);
        assertTrue(trovate.get(1) == aulaC);
    }

    /**
     * UTCn.4 - Ricerca senza risultati.
     *
     * Test items: cerca.
     * Input: criteri che non accettano alcuna aula.
     * Oracle: lista vuota.
     */
    @Test
    public void testCercaNessunRisultato() {
        // Input: criteri mai soddisfatti.
        List<Aula> trovate = servizio.cerca(new CriteriAccettaCodici());

        // Oracle: nessuna aula.
        assertTrue(trovate.isEmpty());
    }

    // ------------------------------------------------------------------
    // contaPrenotazioniFuture e richiedeConfermaRiduzioneCapienza
    // ------------------------------------------------------------------

    /**
     * UTCn.5 - Conteggio delle prenotazioni future dell'aula.
     *
     * Test items: contaPrenotazioniFuture.
     * Input: aula A con due prenotazioni future (domani e tra due giorni) e
     *        una passata (ieri); aula B con una prenotazione futura.
     * Oracle: 2.
     */
    @Test
    public void testContaPrenotazioniFuture() {
        // Input: prenotazioni future e passate di due aule.
        registra("P1", aulaA, domani());
        registra("P2", aulaA, domani().plusDays(1));
        registra("P3", aulaA, ieri());
        registra("P4", aulaB, domani());

        // Oracle: solo le future dell'aula A.
        assertEquals(2, servizio.contaPrenotazioniFuture(aulaA));
    }

    /**
     * UTCn.6 - Nessuna prenotazione futura.
     *
     * Test items: contaPrenotazioniFuture.
     * Input: aula A con una sola prenotazione passata.
     * Oracle: 0.
     */
    @Test
    public void testContaNessunaFutura() {
        // Input: solo storico.
        registra("P1", aulaA, ieri());

        // Oracle: nessuna prenotazione futura.
        assertEquals(0, servizio.contaPrenotazioniFuture(aulaA));
    }

    /**
     * UTCn.7 - Riduzione di capienza con prenotazioni future.
     *
     * Test items: richiedeConfermaRiduzioneCapienza.
     * Input: aula A (100 posti) con una prenotazione futura; nuova capienza 80.
     * Oracle: true.
     */
    @Test
    public void testConfermaRiduzioneConFuture() {
        // Input: riduzione con docenti da avvisare.
        registra("P1", aulaA, domani());

        // Oracle: serve conferma.
        assertTrue(servizio.richiedeConfermaRiduzioneCapienza(aulaA, 80));
    }

    /**
     * UTCn.8 - Riduzione di capienza senza prenotazioni future.
     *
     * Test items: richiedeConfermaRiduzioneCapienza.
     * Input: aula A con una sola prenotazione passata; nuova capienza 80.
     * Oracle: false.
     */
    @Test
    public void testConfermaRiduzioneSenzaFuture() {
        // Input: riduzione senza docenti da avvisare.
        registra("P1", aulaA, ieri());

        // Oracle: nessuna conferma.
        assertFalse(servizio.richiedeConfermaRiduzioneCapienza(aulaA, 80));
    }

    /**
     * UTCn.9 - Capienza invariata (valore limite).
     *
     * Test items: richiedeConfermaRiduzioneCapienza.
     * Input: aula A (100 posti) con una prenotazione futura; nuova capienza 100.
     * Oracle: false.
     */
    @Test
    public void testConfermaCapienzaUguale() {
        // Input: capienza uguale a quella attuale.
        registra("P1", aulaA, domani());

        // Oracle: non e' una riduzione.
        assertFalse(servizio.richiedeConfermaRiduzioneCapienza(aulaA, 100));
    }

    /**
     * UTCn.10 - Aumento di capienza.
     *
     * Test items: richiedeConfermaRiduzioneCapienza.
     * Input: aula A (100 posti) con una prenotazione futura; nuova capienza 120.
     * Oracle: false.
     */
    @Test
    public void testConfermaAumentoCapienza() {
        // Input: capienza maggiore.
        registra("P1", aulaA, domani());

        // Oracle: nessuna conferma.
        assertFalse(servizio.richiedeConfermaRiduzioneCapienza(aulaA, 120));
    }

    // ------------------------------------------------------------------
    // inserisci
    // ------------------------------------------------------------------

    /**
     * UTCn.11 - Inserimento di un'aula valida.
     *
     * Test items: inserisci.
     * Input: aula D1 valida.
     * Oracle: l'aula e' in archivio; un salvataggio; esito con messaggio,
     *         salvataggio riuscito, nessun conflitto, nessuna notifica (e
     *         nessun evento inviato).
     */
    @Test
    public void testInserisciValida() throws Exception {
        // Input: nuova aula con dati validi.
        Aula nuova = new Aula("D1", "Aula D", "Edificio F", 3, 40);

        EsitoOperazione esito = servizio.inserisci(nuova);

        // Oracle: aula registrata e salvata, nessuna e-mail.
        assertTrue(gestoreArchivio.getArchivio().trovaAula("D1").isPresent());
        assertEquals(1, persistenza.getNumeroSalvataggi());
        assertFalse(esito.getMessaggio().trim().isEmpty());
        assertTrue(esito.getEsitoSalvataggio().isRiuscito());
        assertTrue(esito.getConflitti().isEmpty());
        assertNull(esito.getEsitoNotifica());
        assertTrue(notifiche.getEventiRicevuti().isEmpty());
    }

    /**
     * UTCn.12 - Inserimento con dati non validi.
     *
     * Test items: inserisci.
     * Input: aula D1 con capienza 0.
     * Oracle: ValidazioneException con errore sul campo Aula.CAMPO_CAPIENZA;
     *         l'aula non e' in archivio; nessun salvataggio tentato.
     */
    @Test
    public void testInserisciDatiNonValidi() throws ErrorePersistenzaException {
        // Input: capienza non valida.
        Aula nonValida = new Aula("D1", "Aula D", "Edificio F", 3, 0);

        // Oracle: rifiuto per validazione, archivio invariato.
        try {
            servizio.inserisci(nonValida);
            fail("Era attesa una ValidazioneException");
        } catch (ValidazioneException e) {
            assertNotNull(e.getErrori().getMessaggio(Aula.CAMPO_CAPIENZA));
            assertFalse(gestoreArchivio.getArchivio().trovaAula("D1").isPresent());
            assertEquals(0, persistenza.getNumeroSalvataggi());
        } catch (OperazioneRifiutataException e) {
            fail("Era attesa proprio una ValidazioneException");
        }
    }

    /**
     * UTCn.13 - Inserimento con codice gia' presente (maiuscole diverse).
     *
     * Test items: inserisci.
     * Input: aula con codice "a1" (l'archivio contiene gia' "A1").
     * Oracle: OperazioneRifiutataException (non di validazione); l'archivio
     *         contiene ancora 3 aule; nessun salvataggio tentato.
     */
    @Test
    public void testInserisciCodiceDuplicato() throws ErrorePersistenzaException {
        // Input: codice uguale a uno esistente, senza distinzione di maiuscole.
        Aula duplicata = new Aula("a1", "Altra aula", "Edificio G", 0, 20);

        // Oracle: rifiuto, archivio invariato.
        try {
            servizio.inserisci(duplicata);
            fail("Era attesa una OperazioneRifiutataException");
        } catch (ValidazioneException e) {
            fail("Il codice duplicato non e' un errore di validazione dei campi");
        } catch (OperazioneRifiutataException e) {
            assertEquals(3, gestoreArchivio.getArchivio().getAule().size());
            assertEquals(0, persistenza.getNumeroSalvataggi());
        }
    }

    /**
     * UTCn.14 - Inserimento con salvataggio fallito.
     *
     * Test items: inserisci.
     * Input: lo stub fa fallire il salvataggio; aula D1 valida.
     * Oracle: ErrorePersistenzaException; l'aula non e' in archivio.
     */
    @Test
    public void testInserisciSalvataggioFallito() throws OperazioneRifiutataException {
        // Input: scrittura su file che fallisce.
        persistenza.setSalvataggioFallisce(true);

        // Oracle: eccezione propagata e inserimento annullato.
        try {
            servizio.inserisci(new Aula("D1", "Aula D", "Edificio F", 3, 40));
            fail("Era attesa una ErrorePersistenzaException");
        } catch (ErrorePersistenzaException e) {
            assertFalse(gestoreArchivio.getArchivio().trovaAula("D1").isPresent());
        }
    }

    // ------------------------------------------------------------------
    // modifica
    // ------------------------------------------------------------------

    /**
     * UTCn.15 - Modifica senza riduzione di capienza.
     *
     * Test items: modifica.
     * Input: aula A1 con nome "Aula Magna", edificio "Edificio H", piano 1 e
     *        capienza 100 (invariata); l'aula ha una prenotazione futura.
     * Oracle: l'aula A1 in archivio ha i nuovi dati e lo stesso codice;
     *         esito con salvataggio riuscito e senza notifica; nessun evento.
     */
    @Test
    public void testModificaSenzaRiduzione() throws Exception {
        // Input: nuovi dati con la stessa capienza.
        registra("P1", aulaA, domani());

        EsitoOperazione esito = servizio.modifica(new Aula("A1", "Aula Magna", "Edificio H", 1, 100));

        // Oracle: dati aggiornati, nessuna e-mail.
        Aula registrata = gestoreArchivio.getArchivio().trovaAula("A1").get();
        assertEquals("A1", registrata.getCodice());
        assertEquals("Aula Magna", registrata.getNome());
        assertEquals("Edificio H", registrata.getEdificio());
        assertEquals(1, registrata.getPiano());
        assertTrue(esito.getEsitoSalvataggio().isRiuscito());
        assertNull(esito.getEsitoNotifica());
        assertTrue(notifiche.getEventiRicevuti().isEmpty());
    }

    /**
     * UTCn.16 - Riduzione di capienza con prenotazioni future.
     *
     * Test items: modifica.
     * Input: aula A1 (100 posti) con una prenotazione futura e una passata;
     *        modifica con capienza 60.
     * Oracle: capienza aggiornata a 60; un evento RIDUZIONE_CAPIENZA con
     *         l'aula aggiornata e la sola prenotazione futura; l'esito di
     *         notifica e' quello restituito dal gestore delle notifiche.
     */
    @Test
    public void testModificaRiduzioneConFuture() throws Exception {
        // Input: riduzione con una prenotazione futura e una passata.
        Prenotazione futura = registra("P1", aulaA, domani());
        registra("P2", aulaA, ieri());

        EsitoOperazione esito = servizio.modifica(new Aula("A1", "Aula A", "Edificio E", 0, 60));

        // Oracle: capienza aggiornata e notifica ai docenti delle prenotazioni future.
        assertEquals(60, gestoreArchivio.getArchivio().trovaAula("A1").get().getCapienza());
        assertEquals(1, notifiche.getEventiRicevuti().size());
        EventoNotifiche evento = notifiche.getEventiRicevuti().get(0);
        assertEquals(TipoEventoNotifica.RIDUZIONE_CAPIENZA, evento.getTipo());
        assertEquals("A1", evento.getAula().getCodice());
        assertEquals(60, evento.getAula().getCapienza());
        assertEquals(1, evento.getPrenotazioni().size());
        assertEquals(futura.getCodice(), evento.getPrenotazioni().get(0).getCodice());
        assertNull(evento.getDocente());
        assertTrue(esito.getEsitoNotifica() == notifiche.getEsitoDaRestituire());
    }

    /**
     * UTCn.17 - Riduzione di capienza senza prenotazioni future.
     *
     * Test items: modifica.
     * Input: aula A1 con una sola prenotazione passata; capienza 60.
     * Oracle: capienza aggiornata; nessun evento; esito di notifica null.
     */
    @Test
    public void testModificaRiduzioneSenzaFuture() throws Exception {
        // Input: riduzione senza docenti da avvisare.
        registra("P1", aulaA, ieri());

        EsitoOperazione esito = servizio.modifica(new Aula("A1", "Aula A", "Edificio E", 0, 60));

        // Oracle: nessuna e-mail.
        assertEquals(60, gestoreArchivio.getArchivio().trovaAula("A1").get().getCapienza());
        assertTrue(notifiche.getEventiRicevuti().isEmpty());
        assertNull(esito.getEsitoNotifica());
    }

    /**
     * UTCn.18 - Notifica non riuscita dopo una riduzione di capienza.
     *
     * Test items: modifica.
     * Input: lo stub delle notifiche restituisce un esito negativo; aula A1
     *        con una prenotazione futura; capienza 60.
     * Oracle: la modifica resta salvata (capienza 60, esito di salvataggio
     *         riuscito) e l'esito di notifica e' negativo (UC3 flusso 7b).
     */
    @Test
    public void testModificaNotificaNonRiuscita() throws Exception {
        // Input: e-mail che non viene registrata.
        notifiche.setEsitoDaRestituire(new EsitoNotifica(false,
                "Aula modificata correttamente, ma l'e-mail non e' stata inviata"));
        registra("P1", aulaA, domani());

        EsitoOperazione esito = servizio.modifica(new Aula("A1", "Aula A", "Edificio E", 0, 60));

        // Oracle: operazione salvata, avviso di mancato invio.
        assertEquals(60, gestoreArchivio.getArchivio().trovaAula("A1").get().getCapienza());
        assertTrue(esito.getEsitoSalvataggio().isRiuscito());
        assertFalse(esito.getEsitoNotifica().isRiuscita());
    }

    /**
     * UTCn.19 - Modifica con dati non validi.
     *
     * Test items: modifica.
     * Input: aula A1 con nome vuoto.
     * Oracle: ValidazioneException con errore su Aula.CAMPO_NOME; il nome in
     *         archivio resta "Aula A"; nessun salvataggio tentato.
     */
    @Test
    public void testModificaDatiNonValidi() throws ErrorePersistenzaException {
        // Input: nome non compilato.
        try {
            servizio.modifica(new Aula("A1", "  ", "Edificio E", 0, 100));
            fail("Era attesa una ValidazioneException");
        } catch (ValidazioneException e) {
            // Oracle: rifiuto per validazione, archivio invariato.
            assertNotNull(e.getErrori().getMessaggio(Aula.CAMPO_NOME));
            assertEquals("Aula A", gestoreArchivio.getArchivio().trovaAula("A1").get().getNome());
            assertEquals(0, persistenza.getNumeroSalvataggi());
        } catch (OperazioneRifiutataException e) {
            fail("Era attesa proprio una ValidazioneException");
        }
    }

    /**
     * UTCn.20 - Modifica di un'aula non presente.
     *
     * Test items: modifica.
     * Input: aula Z9 (codice assente) con dati validi.
     * Oracle: OperazioneRifiutataException; nessun salvataggio riuscito.
     */
    @Test
    public void testModificaAulaAssente() throws ErrorePersistenzaException {
        // Input: codice inesistente.
        try {
            servizio.modifica(new Aula("Z9", "Aula Z", "Edificio Z", 0, 10));
            fail("Era attesa una OperazioneRifiutataException");
        } catch (OperazioneRifiutataException e) {
            // Oracle: nessuna aula aggiunta, salvataggio non tentato.
            assertEquals(3, gestoreArchivio.getArchivio().getAule().size());
            assertEquals(0, persistenza.getNumeroSalvataggi());
        }
    }

    /**
     * UTCn.21 - Modifica con salvataggio fallito: nessuna notifica.
     *
     * Test items: modifica.
     * Input: lo stub fa fallire il salvataggio; aula A1 con una
     *        prenotazione futura; capienza 60.
     * Oracle: ErrorePersistenzaException; nessun evento notificato (la
     *         notifica segue solo un salvataggio riuscito, UC17). Il
     *         ripristino dei dati dell'aula e' verificato in
     *         GestoreArchivioTest.
     */
    @Test
    public void testModificaSalvataggioFallito() throws OperazioneRifiutataException {
        // Input: riduzione con scrittura su file che fallisce.
        registra("P1", aulaA, domani());
        persistenza.setSalvataggioFallisce(true);

        // Oracle: eccezione propagata e nessuna e-mail.
        try {
            servizio.modifica(new Aula("A1", "Aula A", "Edificio E", 0, 60));
            fail("Era attesa una ErrorePersistenzaException");
        } catch (ErrorePersistenzaException e) {
            assertTrue(notifiche.getEventiRicevuti().isEmpty());
        }
    }

    // ------------------------------------------------------------------
    // elimina
    // ------------------------------------------------------------------

    /**
     * UTCn.22 - Eliminazione di un'aula con prenotazioni future e passate.
     *
     * Test items: elimina.
     * Input: aula A1 con una prenotazione futura e una passata; aula B1 con
     *        una prenotazione futura.
     * Oracle: A1 non e' piu' tra le aule attive; la sua prenotazione futura
     *         e' rimossa, quella passata resta (con il riferimento all'aula);
     *         la prenotazione di B1 resta; un evento CANCELLAZIONE_AULA con
     *         l'aula A1 e la sola prenotazione futura; esito di notifica
     *         restituito dal gestore delle notifiche.
     */
    @Test
    public void testEliminaConPrenotazioni() throws Exception {
        // Input: aula con prenotazioni future e passate.
        Prenotazione futura = registra("P1", aulaA, domani());
        registra("P2", aulaA, ieri());
        registra("P3", aulaB, domani());

        EsitoOperazione esito = servizio.elimina(aulaA);

        // Oracle: aula e prenotazioni future rimosse, storico conservato, notifica inviata.
        Archivio dopo = gestoreArchivio.getArchivio();
        assertFalse(dopo.trovaAula("A1").isPresent());
        assertFalse(dopo.trovaPrenotazione("P1").isPresent());
        assertTrue(dopo.trovaPrenotazione("P2").isPresent());
        assertEquals("A1", dopo.trovaPrenotazione("P2").get().getAula().getCodice());
        assertTrue(dopo.trovaPrenotazione("P3").isPresent());
        assertEquals(1, notifiche.getEventiRicevuti().size());
        EventoNotifiche evento = notifiche.getEventiRicevuti().get(0);
        assertEquals(TipoEventoNotifica.CANCELLAZIONE_AULA, evento.getTipo());
        assertEquals("A1", evento.getAula().getCodice());
        assertEquals(1, evento.getPrenotazioni().size());
        assertEquals(futura.getCodice(), evento.getPrenotazioni().get(0).getCodice());
        assertTrue(esito.getEsitoNotifica() == notifiche.getEsitoDaRestituire());
        assertTrue(esito.getEsitoSalvataggio().isRiuscito());
    }

    /**
     * UTCn.23 - Eliminazione di un'aula senza prenotazioni future.
     *
     * Test items: elimina.
     * Input: aula C1 con una sola prenotazione passata.
     * Oracle: C1 non e' piu' attiva; nessun evento; esito di notifica null.
     */
    @Test
    public void testEliminaSenzaFuture() throws Exception {
        // Input: solo storico.
        registra("P1", aulaC, ieri());

        EsitoOperazione esito = servizio.elimina(aulaC);

        // Oracle: nessuna e-mail.
        assertFalse(gestoreArchivio.getArchivio().trovaAula("C1").isPresent());
        assertTrue(notifiche.getEventiRicevuti().isEmpty());
        assertNull(esito.getEsitoNotifica());
    }

    /**
     * UTCn.24 - Eliminazione di un'aula non presente.
     *
     * Test items: elimina.
     * Input: aula Z9 non registrata.
     * Oracle: OperazioneRifiutataException; archivio con 3 aule; nessun
     *         salvataggio tentato.
     */
    @Test
    public void testEliminaAulaAssente() throws ErrorePersistenzaException {
        // Input: aula inesistente.
        try {
            servizio.elimina(new Aula("Z9", "Aula Z", "Edificio Z", 0, 10));
            fail("Era attesa una OperazioneRifiutataException");
        } catch (OperazioneRifiutataException e) {
            // Oracle: archivio invariato.
            assertEquals(3, gestoreArchivio.getArchivio().getAule().size());
            assertEquals(0, persistenza.getNumeroSalvataggi());
        }
    }

    /**
     * UTCn.25 - Eliminazione con salvataggio fallito.
     *
     * Test items: elimina.
     * Input: lo stub fa fallire il salvataggio; aula A1 con una
     *        prenotazione futura.
     * Oracle: ErrorePersistenzaException; A1 e la sua prenotazione futura
     *         sono ancora in archivio; nessun evento notificato.
     */
    @Test
    public void testEliminaSalvataggioFallito() throws OperazioneRifiutataException {
        // Input: eliminazione con scrittura su file che fallisce.
        registra("P1", aulaA, domani());
        persistenza.setSalvataggioFallisce(true);

        // Oracle: eliminazione annullata, nessuna e-mail.
        try {
            servizio.elimina(aulaA);
            fail("Era attesa una ErrorePersistenzaException");
        } catch (ErrorePersistenzaException e) {
            assertTrue(gestoreArchivio.getArchivio().trovaAula("A1").isPresent());
            assertTrue(gestoreArchivio.getArchivio().trovaPrenotazione("P1").isPresent());
            assertTrue(notifiche.getEventiRicevuti().isEmpty());
        }
    }
}
