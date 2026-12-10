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
import prenotazioneaule.modello.CriteriRicercaDocente;
import prenotazioneaule.modello.Docente;
import prenotazioneaule.modello.FasciaOraria;
import prenotazioneaule.modello.Prenotazione;
import prenotazioneaule.modello.TipoAttivita;
import prenotazioneaule.persistenza.ErrorePersistenzaException;

/**
 * @brief Test di unita' della classe ServizioDocenti.
 *
 * Casi di test black-box ricavati dal contratto dei metodi:
 * - elenco e cerca: docenti attivi (filtrati dai criteri) ordinati per
 *   cognome e, a parita' di cognome, per nome;
 * - contaPrenotazioniFuture: prenotazioni non ancora iniziate del docente;
 * - inserisci: validazione, e-mail univoca, salvataggio, notifica
 *   REGISTRAZIONE_DOCENTE;
 * - modifica: solo nome e cognome, e-mail invariata, nessuna notifica;
 * - elimina: docente e prenotazioni future rimossi, storico conservato,
 *   nessuna notifica (UC9).
 *
 * Classi di equivalenza principali:
 * - dati del docente: validi / non validi (e-mail fuori dominio, cognome
 *   vuoto); e-mail nuova / gia' presente (anche con maiuscole diverse);
 *   docente presente / assente;
 * - prenotazioni del docente: nessuna, solo passate, future e passate;
 * - salvataggio: riuscito / fallito; notifica: riuscita / non riuscita.
 *
 * Isolamento con test stub (Lez. 18): GestorePersistenzaStub,
 * GestoreNotificheStub e, per cerca, una sottoclasse di
 * CriteriRicercaDocente che accetta le e-mail indicate. Si usa il
 * GestoreArchivio reale, gia' verificato. Le eccezioni attese sono
 * verificate con lo schema try / fail / catch.
 *
 * @see ServizioDocenti
 */
public class ServizioDocentiTest {

    // Oggetti della fixture, ricreati prima di ogni test da setUp().
    private GestorePersistenzaStub persistenza;
    private GestoreNotificheStub notifiche;
    private GestoreArchivio gestoreArchivio;
    private ServizioDocenti servizio;
    private Aula aula;
    private Docente rossiMario;
    private Docente rossiAnna;
    private Docente bianchi;

    /**
     * @brief Stub di CriteriRicercaDocente: accetta solo i docenti con le
     *        e-mail indicate, cosi' il test di cerca non dipende
     *        dall'implementazione di CriteriRicercaDocente#soddisfattoDa.
     */
    private static class CriteriAccettaEmail extends CriteriRicercaDocente {
        private final Set<String> emailAccettate;

        CriteriAccettaEmail(String... email) {
            super(null, null);
            emailAccettate = new HashSet<>(Arrays.asList(email));
        }

        @Override
        public boolean soddisfattoDa(Docente docente) {
            return emailAccettate.contains(docente.getEmail());
        }
    }

    /**
     * @brief Fixture: archivio con un'aula e tre docenti (Rossi Mario,
     *        Bianchi Luca, Rossi Anna, inseriti in quest'ordine) caricato in
     *        un GestoreArchivio tramite lo stub di persistenza.
     */
    @BeforeEach
    public void setUp() throws ErrorePersistenzaException {
        aula = new Aula("A1", "Aula A", "Edificio E", 0, 100);
        rossiMario = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        bianchi = new Docente("luca.bianchi@unisa.it", "Luca", "Bianchi");
        rossiAnna = new Docente("anna.rossi@unisa.it", "Anna", "Rossi");

        Archivio archivio = new Archivio();
        archivio.aggiungiAula(aula);
        archivio.aggiungiDocente(rossiMario);
        archivio.aggiungiDocente(bianchi);
        archivio.aggiungiDocente(rossiAnna);

        persistenza = new GestorePersistenzaStub();
        persistenza.setArchivioDaCaricare(archivio);
        gestoreArchivio = new GestoreArchivio(persistenza);
        gestoreArchivio.caricaArchivio();

        notifiche = new GestoreNotificheStub();
        servizio = new ServizioDocenti(gestoreArchivio, notifiche);
    }

    /**
     * @brief Metodo di supporto: registra una prenotazione del docente,
     *        dalle 10 alle 12 della data indicata.
     *
     * @param[in] codice Codice della prenotazione.
     * @param[in] docente Docente responsabile.
     * @param[in] data Data della prenotazione.
     * @return La prenotazione registrata.
     */
    private Prenotazione registra(String codice, Docente docente, LocalDate data) {
        Prenotazione p = new Prenotazione(codice, aula, docente, TipoAttivita.LEZIONE, "Lezione",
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
     * UTCn.1 - Elenco ordinato per cognome e, a parita', per nome.
     *
     * Test items: elenco.
     * Input: docenti inseriti nell'ordine Rossi Mario, Bianchi Luca, Rossi Anna.
     * Oracle: [Bianchi Luca, Rossi Anna, Rossi Mario]; svuotando la lista
     *         l'archivio conserva i 3 docenti.
     */
    @Test
    public void testElencoOrdinato() {
        // Input: elenco dei docenti.
        List<Docente> docenti = servizio.elenco();

        // Oracle: ordine per cognome e nome, lista indipendente dall'archivio.
        assertEquals(3, docenti.size());
        assertTrue(docenti.get(0) == bianchi);
        assertTrue(docenti.get(1) == rossiAnna);
        assertTrue(docenti.get(2) == rossiMario);
        docenti.clear();
        assertEquals(3, gestoreArchivio.getArchivio().getDocenti().size());
    }

    /**
     * UTCn.2 - Elenco di un archivio senza docenti.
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

        // Oracle: nessun docente.
        assertTrue(new ServizioDocenti(vuoto, notifiche).elenco().isEmpty());
    }

    /**
     * UTCn.3 - Ricerca: solo i docenti che soddisfano i criteri, ordinati.
     *
     * Test items: cerca.
     * Input: criteri che accettano Rossi Mario e Bianchi Luca.
     * Oracle: [Bianchi Luca, Rossi Mario].
     */
    @Test
    public void testCercaFiltraEOrdina() {
        // Input: criteri soddisfatti da due docenti.
        List<Docente> trovati = servizio.cerca(
                new CriteriAccettaEmail("mario.rossi@unisa.it", "luca.bianchi@unisa.it"));

        // Oracle: solo quei docenti, in ordine.
        assertEquals(2, trovati.size());
        assertTrue(trovati.get(0) == bianchi);
        assertTrue(trovati.get(1) == rossiMario);
    }

    /**
     * UTCn.4 - Ricerca senza risultati.
     *
     * Test items: cerca.
     * Input: criteri che non accettano alcun docente.
     * Oracle: lista vuota.
     */
    @Test
    public void testCercaNessunRisultato() {
        // Input: criteri mai soddisfatti.
        // Oracle: nessun docente.
        assertTrue(servizio.cerca(new CriteriAccettaEmail()).isEmpty());
    }

    // ------------------------------------------------------------------
    // contaPrenotazioniFuture
    // ------------------------------------------------------------------

    /**
     * UTCn.5 - Conteggio delle prenotazioni future del docente.
     *
     * Test items: contaPrenotazioniFuture.
     * Input: Rossi Mario con due prenotazioni future e una passata; Bianchi
     *        con una prenotazione futura.
     * Oracle: 2.
     */
    @Test
    public void testContaPrenotazioniFuture() {
        // Input: prenotazioni future e passate di due docenti.
        registra("P1", rossiMario, domani());
        registra("P2", rossiMario, domani().plusDays(1));
        registra("P3", rossiMario, ieri());
        registra("P4", bianchi, domani());

        // Oracle: solo le future di Rossi Mario.
        assertEquals(2, servizio.contaPrenotazioniFuture(rossiMario));
    }

    /**
     * UTCn.6 - Nessuna prenotazione futura.
     *
     * Test items: contaPrenotazioniFuture.
     * Input: Rossi Mario con una sola prenotazione passata.
     * Oracle: 0.
     */
    @Test
    public void testContaNessunaFutura() {
        // Input: solo storico.
        registra("P1", rossiMario, ieri());

        // Oracle: nessuna prenotazione futura.
        assertEquals(0, servizio.contaPrenotazioniFuture(rossiMario));
    }

    // ------------------------------------------------------------------
    // inserisci
    // ------------------------------------------------------------------

    /**
     * UTCn.7 - Registrazione di un docente valido.
     *
     * Test items: inserisci.
     * Input: docente Verdi Giulia, e-mail giulia.verdi@unisa.it.
     * Oracle: il docente e' in archivio; un salvataggio; un evento
     *         REGISTRAZIONE_DOCENTE con il docente, nessuna prenotazione e
     *         aula null; esito con salvataggio riuscito e con l'esito di
     *         notifica restituito dal gestore delle notifiche.
     */
    @Test
    public void testInserisciValido() throws Exception {
        // Input: nuovo docente con dati validi.
        Docente nuovo = new Docente("giulia.verdi@unisa.it", "Giulia", "Verdi");

        EsitoOperazione esito = servizio.inserisci(nuovo);

        // Oracle: docente registrato, salvato e avvisato via e-mail.
        assertTrue(gestoreArchivio.getArchivio().trovaDocente("giulia.verdi@unisa.it").isPresent());
        assertEquals(1, persistenza.getNumeroSalvataggi());
        assertEquals(1, notifiche.getEventiRicevuti().size());
        EventoNotifiche evento = notifiche.getEventiRicevuti().get(0);
        assertEquals(TipoEventoNotifica.REGISTRAZIONE_DOCENTE, evento.getTipo());
        assertTrue(evento.getDocente() == nuovo);
        assertTrue(evento.getPrenotazioni().isEmpty());
        assertNull(evento.getAula());
        assertTrue(esito.getEsitoSalvataggio().isRiuscito());
        assertTrue(esito.getEsitoNotifica() == notifiche.getEsitoDaRestituire());
        assertTrue(esito.getConflitti().isEmpty());
        assertFalse(esito.getMessaggio().trim().isEmpty());
    }

    /**
     * UTCn.8 - Registrazione con e-mail non istituzionale.
     *
     * Test items: inserisci.
     * Input: docente con e-mail giulia.verdi@gmail.com.
     * Oracle: ValidazioneException con errore su Docente.CAMPO_EMAIL; nessun
     *         docente aggiunto, nessun salvataggio, nessun evento.
     */
    @Test
    public void testInserisciEmailNonValida() throws ErrorePersistenzaException {
        // Input: dominio diverso da unisa.it.
        try {
            servizio.inserisci(new Docente("giulia.verdi@gmail.com", "Giulia", "Verdi"));
            fail("Era attesa una ValidazioneException");
        } catch (ValidazioneException e) {
            // Oracle: rifiuto per validazione, nessun effetto.
            assertNotNull(e.getErrori().getMessaggio(Docente.CAMPO_EMAIL));
            assertEquals(3, gestoreArchivio.getArchivio().getDocenti().size());
            assertEquals(0, persistenza.getNumeroSalvataggi());
            assertTrue(notifiche.getEventiRicevuti().isEmpty());
        } catch (OperazioneRifiutataException e) {
            fail("Era attesa proprio una ValidazioneException");
        }
    }

    /**
     * UTCn.9 - Registrazione con e-mail gia' presente (maiuscole diverse).
     *
     * Test items: inserisci.
     * Input: docente con e-mail MARIO.ROSSI@unisa.it (gia' registrata in
     *        minuscolo).
     * Oracle: OperazioneRifiutataException (non di validazione); 3 docenti in
     *         archivio; nessun salvataggio; nessun evento.
     */
    @Test
    public void testInserisciEmailDuplicata() throws ErrorePersistenzaException {
        // Input: e-mail uguale a una esistente, senza distinzione di maiuscole.
        try {
            servizio.inserisci(new Docente("MARIO.ROSSI@unisa.it", "Marco", "Rossi"));
            fail("Era attesa una OperazioneRifiutataException");
        } catch (ValidazioneException e) {
            fail("L'e-mail duplicata non e' un errore di validazione dei campi");
        } catch (OperazioneRifiutataException e) {
            // Oracle: rifiuto, archivio invariato, nessuna e-mail.
            assertEquals(3, gestoreArchivio.getArchivio().getDocenti().size());
            assertEquals(0, persistenza.getNumeroSalvataggi());
            assertTrue(notifiche.getEventiRicevuti().isEmpty());
        }
    }

    /**
     * UTCn.10 - Registrazione con salvataggio fallito.
     *
     * Test items: inserisci.
     * Input: lo stub fa fallire il salvataggio; docente valido.
     * Oracle: ErrorePersistenzaException; il docente non e' in archivio;
     *         nessun evento (l'e-mail segue solo un salvataggio riuscito).
     */
    @Test
    public void testInserisciSalvataggioFallito() throws OperazioneRifiutataException {
        // Input: scrittura su file che fallisce.
        persistenza.setSalvataggioFallisce(true);

        try {
            servizio.inserisci(new Docente("giulia.verdi@unisa.it", "Giulia", "Verdi"));
            fail("Era attesa una ErrorePersistenzaException");
        } catch (ErrorePersistenzaException e) {
            // Oracle: registrazione annullata, nessuna e-mail.
            assertFalse(gestoreArchivio.getArchivio().trovaDocente("giulia.verdi@unisa.it").isPresent());
            assertTrue(notifiche.getEventiRicevuti().isEmpty());
        }
    }

    /**
     * UTCn.11 - Registrazione con notifica non riuscita.
     *
     * Test items: inserisci.
     * Input: lo stub delle notifiche restituisce un esito negativo; docente
     *        valido.
     * Oracle: il docente resta registrato; esito di salvataggio riuscito ed
     *         esito di notifica negativo (UC17 flusso 4c).
     */
    @Test
    public void testInserisciNotificaNonRiuscita() throws Exception {
        // Input: e-mail che non viene registrata.
        notifiche.setEsitoDaRestituire(new EsitoNotifica(false,
                "Docente registrato correttamente, ma l'e-mail non e' stata inviata"));

        EsitoOperazione esito = servizio.inserisci(new Docente("giulia.verdi@unisa.it", "Giulia", "Verdi"));

        // Oracle: operazione salvata, avviso di mancato invio.
        assertTrue(gestoreArchivio.getArchivio().trovaDocente("giulia.verdi@unisa.it").isPresent());
        assertTrue(esito.getEsitoSalvataggio().isRiuscito());
        assertFalse(esito.getEsitoNotifica().isRiuscita());
    }

    // ------------------------------------------------------------------
    // modifica
    // ------------------------------------------------------------------

    /**
     * UTCn.12 - Modifica di nome e cognome.
     *
     * Test items: modifica.
     * Input: docente con e-mail mario.rossi@unisa.it, nome "Marco" e cognome
     *        "Russo".
     * Oracle: il docente in archivio ha nome "Marco", cognome "Russo" e la
     *         stessa e-mail; esito con salvataggio riuscito e senza notifica;
     *         nessun evento.
     */
    @Test
    public void testModificaValida() throws Exception {
        // Input: nuovi nome e cognome.
        EsitoOperazione esito = servizio.modifica(new Docente("mario.rossi@unisa.it", "Marco", "Russo"));

        // Oracle: dati aggiornati, e-mail invariata, nessuna e-mail inviata.
        Docente registrato = gestoreArchivio.getArchivio().trovaDocente("mario.rossi@unisa.it").get();
        assertEquals("Marco", registrato.getNome());
        assertEquals("Russo", registrato.getCognome());
        assertEquals("mario.rossi@unisa.it", registrato.getEmail());
        assertTrue(esito.getEsitoSalvataggio().isRiuscito());
        assertNull(esito.getEsitoNotifica());
        assertTrue(notifiche.getEventiRicevuti().isEmpty());
    }

    /**
     * UTCn.13 - Modifica con cognome non valido.
     *
     * Test items: modifica.
     * Input: docente mario.rossi@unisa.it con cognome composto da soli spazi.
     * Oracle: ValidazioneException con errore su Docente.CAMPO_COGNOME; il
     *         cognome in archivio resta "Rossi"; nessun salvataggio.
     */
    @Test
    public void testModificaDatiNonValidi() throws ErrorePersistenzaException {
        // Input: cognome non compilato.
        try {
            servizio.modifica(new Docente("mario.rossi@unisa.it", "Mario", "   "));
            fail("Era attesa una ValidazioneException");
        } catch (ValidazioneException e) {
            // Oracle: rifiuto per validazione, archivio invariato.
            assertNotNull(e.getErrori().getMessaggio(Docente.CAMPO_COGNOME));
            assertEquals("Rossi", gestoreArchivio.getArchivio().trovaDocente("mario.rossi@unisa.it").get().getCognome());
            assertEquals(0, persistenza.getNumeroSalvataggi());
        } catch (OperazioneRifiutataException e) {
            fail("Era attesa proprio una ValidazioneException");
        }
    }

    /**
     * UTCn.14 - Modifica di un docente non presente.
     *
     * Test items: modifica.
     * Input: docente con e-mail assente dall'archivio.
     * Oracle: OperazioneRifiutataException; 3 docenti; nessun salvataggio.
     */
    @Test
    public void testModificaDocenteAssente() throws ErrorePersistenzaException {
        // Input: e-mail non registrata.
        try {
            servizio.modifica(new Docente("nessuno@unisa.it", "Nessuno", "Assente"));
            fail("Era attesa una OperazioneRifiutataException");
        } catch (OperazioneRifiutataException e) {
            // Oracle: archivio invariato.
            assertEquals(3, gestoreArchivio.getArchivio().getDocenti().size());
            assertEquals(0, persistenza.getNumeroSalvataggi());
        }
    }

    /**
     * UTCn.15 - Modifica con salvataggio fallito.
     *
     * Test items: modifica.
     * Input: lo stub fa fallire il salvataggio; nuovi nome e cognome.
     * Oracle: ErrorePersistenzaException propagata. Il ripristino dei dati
     *         del docente e' verificato in GestoreArchivioTest.
     */
    @Test
    public void testModificaSalvataggioFallito() throws OperazioneRifiutataException {
        // Input: scrittura su file che fallisce.
        persistenza.setSalvataggioFallisce(true);

        try {
            servizio.modifica(new Docente("mario.rossi@unisa.it", "Marco", "Russo"));
            fail("Era attesa una ErrorePersistenzaException");
        } catch (ErrorePersistenzaException e) {
            // Oracle: l'eccezione arriva al chiamante, nessuna e-mail.
            assertTrue(notifiche.getEventiRicevuti().isEmpty());
        }
    }

    // ------------------------------------------------------------------
    // elimina
    // ------------------------------------------------------------------

    /**
     * UTCn.16 - Eliminazione di un docente con prenotazioni future e passate.
     *
     * Test items: elimina.
     * Input: Rossi Mario con una prenotazione futura e una passata; Bianchi
     *        con una prenotazione futura.
     * Oracle: Rossi Mario non e' piu' tra i docenti attivi; la sua
     *         prenotazione futura e' rimossa, quella passata resta (con il
     *         riferimento al docente); la prenotazione di Bianchi resta;
     *         nessun evento ed esito di notifica null (UC9).
     */
    @Test
    public void testEliminaConPrenotazioni() throws Exception {
        // Input: docente con prenotazioni future e passate.
        registra("P1", rossiMario, domani());
        registra("P2", rossiMario, ieri());
        registra("P3", bianchi, domani());

        EsitoOperazione esito = servizio.elimina(rossiMario);

        // Oracle: docente e prenotazioni future rimossi, storico conservato, nessuna e-mail.
        Archivio dopo = gestoreArchivio.getArchivio();
        assertFalse(dopo.trovaDocente("mario.rossi@unisa.it").isPresent());
        assertFalse(dopo.trovaPrenotazione("P1").isPresent());
        assertTrue(dopo.trovaPrenotazione("P2").isPresent());
        assertEquals("mario.rossi@unisa.it", dopo.trovaPrenotazione("P2").get().getDocente().getEmail());
        assertTrue(dopo.trovaPrenotazione("P3").isPresent());
        assertTrue(notifiche.getEventiRicevuti().isEmpty());
        assertNull(esito.getEsitoNotifica());
        assertTrue(esito.getEsitoSalvataggio().isRiuscito());
    }

    /**
     * UTCn.17 - Eliminazione di un docente non presente.
     *
     * Test items: elimina.
     * Input: docente con e-mail assente dall'archivio.
     * Oracle: OperazioneRifiutataException; 3 docenti; nessun salvataggio.
     */
    @Test
    public void testEliminaDocenteAssente() throws ErrorePersistenzaException {
        // Input: docente inesistente.
        try {
            servizio.elimina(new Docente("nessuno@unisa.it", "Nessuno", "Assente"));
            fail("Era attesa una OperazioneRifiutataException");
        } catch (OperazioneRifiutataException e) {
            // Oracle: archivio invariato.
            assertEquals(3, gestoreArchivio.getArchivio().getDocenti().size());
            assertEquals(0, persistenza.getNumeroSalvataggi());
        }
    }

    /**
     * UTCn.18 - Eliminazione con salvataggio fallito.
     *
     * Test items: elimina.
     * Input: lo stub fa fallire il salvataggio; Rossi Mario con una
     *        prenotazione futura.
     * Oracle: ErrorePersistenzaException; il docente e la sua prenotazione
     *         futura sono ancora in archivio.
     */
    @Test
    public void testEliminaSalvataggioFallito() throws OperazioneRifiutataException {
        // Input: eliminazione con scrittura su file che fallisce.
        registra("P1", rossiMario, domani());
        persistenza.setSalvataggioFallisce(true);

        try {
            servizio.elimina(rossiMario);
            fail("Era attesa una ErrorePersistenzaException");
        } catch (ErrorePersistenzaException e) {
            // Oracle: eliminazione annullata.
            assertTrue(gestoreArchivio.getArchivio().trovaDocente("mario.rossi@unisa.it").isPresent());
            assertTrue(gestoreArchivio.getArchivio().trovaPrenotazione("P1").isPresent());
        }
    }
}

