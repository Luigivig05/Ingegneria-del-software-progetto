package prenotazioneaule.logica;

import java.time.LocalDateTime;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import prenotazioneaule.modello.Archivio;
import prenotazioneaule.modello.Aula;
import prenotazioneaule.modello.ErroriValidazione;
import prenotazioneaule.persistenza.ErrorePersistenzaException;

/**
 * @brief Test di unita' della classe GestoreArchivio (e, attraverso di
 *        essa, dell'interfaccia ModificaArchivio).
 *
 * Casi di test black-box ricavati dal contratto della classe:
 * - costruttore: nessun salvataggio tentato;
 * - caricaArchivio: l'archivio caricato e' disponibile; un errore di
 *   caricamento viene propagato;
 * - esegui: applica la modifica, salva, restituisce il risultato e
 *   registra l'esito; se la modifica e' rifiutata o il salvataggio
 *   fallisce ripristina lo stato precedente (FI6.3a) e propaga
 *   l'eccezione.
 *
 * Classi di equivalenza: modifica riuscita e salvataggio riuscito;
 * modifica rifiutata (OperazioneRifiutataException e sottoclasse
 * ValidazioneException); errore imprevisto nella modifica; salvataggio
 * fallito; modifica che altera un'entita' gia' presente (aggiornaDati)
 * seguita da salvataggio fallito.
 *
 * GestorePersistenza e' sostituito da GestorePersistenzaStub (test stub,
 * Lez. 18), cosi' il test non legge ne' scrive file e puo' simulare gli
 * errori. Le modifiche sono espresse come espressioni lambda che
 * realizzano ModificaArchivio. Le eccezioni attese sono verificate con lo
 * schema try / fail / catch.
 *
 * @see GestoreArchivio
 * @see ModificaArchivio
 */
public class GestoreArchivioTest {

    // Oggetti della fixture, ricreati prima di ogni test da setUp().
    private GestorePersistenzaStub persistenza;
    private GestoreArchivio gestore;
    private Aula aulaA;
    private Aula aulaB;

    /**
     * @brief Fixture: stub di persistenza con un archivio contenente
     *        l'aula A1 (capienza 100) e gestore gia' caricato.
     */
    @BeforeEach
    public void setUp() throws ErrorePersistenzaException {
        aulaA = new Aula("A1", "Aula A", "Edificio E", 0, 100);
        aulaB = new Aula("B1", "Aula B", "Edificio E", 1, 50);

        Archivio iniziale = new Archivio();
        iniziale.aggiungiAula(aulaA);

        persistenza = new GestorePersistenzaStub();
        persistenza.setArchivioDaCaricare(iniziale);
        gestore = new GestoreArchivio(persistenza);
        gestore.caricaArchivio();
    }

    // ------------------------------------------------------------------
    // Costruttore e caricaArchivio
    // ------------------------------------------------------------------

    /**
     * UTCn.1 - Costruttore: nessun salvataggio ancora tentato.
     *
     * Test items: GestoreArchivio(GestorePersistenza), getUltimoSalvataggio.
     * Input: nuovo gestore costruito con lo stub.
     * Oracle: getUltimoSalvataggio() restituisce null.
     */
    @Test
    public void testCostruttoreNessunSalvataggio() {
        // Input: gestore appena creato.
        GestoreArchivio nuovo = new GestoreArchivio(new GestorePersistenzaStub());

        // Oracle: nessun esito di salvataggio.
        assertNull(nuovo.getUltimoSalvataggio());
    }

    /**
     * UTCn.2 - Caricamento riuscito.
     *
     * Test items: caricaArchivio, getArchivio, getUltimoSalvataggio.
     * Input: lo stub restituisce un archivio; si invoca caricaArchivio().
     * Oracle: getArchivio() restituisce proprio quell'archivio; il
     *         caricamento non e' un salvataggio, quindi
     *         getUltimoSalvataggio() resta null.
     */
    @Test
    public void testCaricamentoRiuscito() throws ErrorePersistenzaException {
        // Input: archivio fornito dallo stub.
        Archivio daCaricare = new Archivio();
        GestorePersistenzaStub stub = new GestorePersistenzaStub();
        stub.setArchivioDaCaricare(daCaricare);
        GestoreArchivio nuovo = new GestoreArchivio(stub);

        nuovo.caricaArchivio();

        // Oracle: archivio disponibile, nessun salvataggio.
        assertTrue(nuovo.getArchivio() == daCaricare);
        assertNull(nuovo.getUltimoSalvataggio());
    }

    /**
     * UTCn.3 - Caricamento fallito (file illeggibile, corrotto o incoerente).
     *
     * Test items: caricaArchivio.
     * Input: lo stub solleva ErrorePersistenzaException in carica().
     * Oracle: caricaArchivio() propaga la stessa eccezione, con il suo
     *         messaggio.
     */
    @Test
    public void testCaricamentoFallito() {
        // Input: caricamento che fallisce.
        GestorePersistenzaStub stub = new GestorePersistenzaStub();
        stub.setCaricamentoFallisce(true);
        GestoreArchivio nuovo = new GestoreArchivio(stub);

        // Oracle: l'eccezione arriva al chiamante.
        try {
            nuovo.caricaArchivio();
            fail("Era attesa una ErrorePersistenzaException");
        } catch (ErrorePersistenzaException e) {
            assertEquals(GestorePersistenzaStub.MESSAGGIO_ERRORE, e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // esegui: modifica e salvataggio riusciti
    // ------------------------------------------------------------------

    /**
     * UTCn.4 - Modifica e salvataggio riusciti.
     *
     * Test items: esegui, ModificaArchivio#applica, getArchivio.
     * Input: modifica che aggiunge l'aula B1 e la restituisce.
     * Oracle: esegui restituisce l'aula B1 (risultato della modifica);
     *         l'archivio contiene B1; lo stub ha ricevuto un salvataggio
     *         proprio dell'archivio in memoria.
     */
    @Test
    public void testEseguiRiuscito() throws Exception {
        // Input: inserimento dell'aula B1.
        Aula risultato = gestore.esegui(archivio -> {
            archivio.aggiungiAula(aulaB);
            return aulaB;
        });

        // Oracle: risultato restituito, modifica applicata e salvata.
        assertTrue(risultato == aulaB);
        assertTrue(gestore.getArchivio().trovaAula("B1").isPresent());
        assertEquals(1, persistenza.getNumeroSalvataggi());
        assertTrue(persistenza.getUltimoArchivioSalvato() == gestore.getArchivio());
    }

    /**
     * UTCn.5 - Esito di un salvataggio riuscito.
     *
     * Test items: esegui, getUltimoSalvataggio.
     * Input: modifica che aggiunge l'aula B1; si registra l'istante prima
     *        e dopo la chiamata.
     * Oracle: esito riuscito, con data e ora comprese tra i due istanti e
     *         messaggio non vuoto.
     */
    @Test
    public void testEsitoSalvataggioRiuscito() throws Exception {
        // Input: modifica riuscita, con istanti di riferimento.
        LocalDateTime prima = LocalDateTime.now();
        gestore.esegui(archivio -> {
            archivio.aggiungiAula(aulaB);
            return null;
        });
        LocalDateTime dopo = LocalDateTime.now();

        // Oracle: esito riuscito nell'intervallo della chiamata.
        EsitoSalvataggio esito = gestore.getUltimoSalvataggio();
        assertNotNull(esito);
        assertTrue(esito.isRiuscito());
        assertFalse(esito.getDataOra().isBefore(prima));
        assertFalse(esito.getDataOra().isAfter(dopo));
        assertFalse(esito.getMessaggio().trim().isEmpty());
    }

    // ------------------------------------------------------------------
    // esegui: modifica rifiutata
    // ------------------------------------------------------------------

    /**
     * UTCn.6 - Modifica rifiutata dopo aver gia' modificato l'archivio.
     *
     * Test items: esegui, getArchivio, getUltimoSalvataggio.
     * Input: modifica che aggiunge l'aula B1 e poi solleva
     *        OperazioneRifiutataException.
     * Oracle: esegui propaga la stessa eccezione; l'archivio non contiene
     *         B1 (ripristino); il salvataggio non e' stato tentato e
     *         getUltimoSalvataggio() resta null.
     */
    @Test
    public void testModificaRifiutata() throws ErrorePersistenzaException {
        // Input: modifica che altera l'archivio e poi viene rifiutata.
        OperazioneRifiutataException rifiuto = new OperazioneRifiutataException("Codice aula gia' presente");

        // Oracle: eccezione propagata, archivio ripristinato, nessun salvataggio.
        try {
            gestore.esegui(archivio -> {
                archivio.aggiungiAula(aulaB);
                throw rifiuto;
            });
            fail("Era attesa una OperazioneRifiutataException");
        } catch (OperazioneRifiutataException e) {
            assertTrue(e == rifiuto);
            assertFalse(gestore.getArchivio().trovaAula("B1").isPresent());
            assertTrue(gestore.getArchivio().trovaAula("A1").isPresent());
            assertEquals(0, persistenza.getNumeroSalvataggi());
            assertNull(gestore.getUltimoSalvataggio());
        }
    }

    /**
     * UTCn.7 - Modifica rifiutata con una sottoclasse (ValidazioneException).
     *
     * Test items: esegui.
     * Input: modifica che aggiunge B1 e solleva ValidazioneException.
     * Oracle: viene propagata la ValidazioneException (stesso tipo e stessi
     *         errori) e l'archivio non contiene B1.
     */
    @Test
    public void testModificaRifiutataValidazione() throws ErrorePersistenzaException {
        // Input: errore di validazione su un campo.
        ErroriValidazione errori = new ErroriValidazione();
        errori.aggiungi("capienza", "La capienza deve essere maggiore di zero.");

        // Oracle: la sottoclasse arriva intatta al chiamante e l'archivio e' ripristinato.
        try {
            gestore.esegui(archivio -> {
                archivio.aggiungiAula(aulaB);
                throw new ValidazioneException(errori);
            });
            fail("Era attesa una ValidazioneException");
        } catch (ValidazioneException e) {
            assertTrue(e.getErrori() == errori);
            assertFalse(gestore.getArchivio().trovaAula("B1").isPresent());
        } catch (OperazioneRifiutataException e) {
            fail("Era attesa proprio una ValidazioneException");
        }
    }

    /**
     * UTCn.8 - Un rifiuto non cambia l'esito dell'ultimo salvataggio.
     *
     * Test items: esegui, getUltimoSalvataggio.
     * Input: una modifica riuscita (B1), poi una modifica rifiutata.
     * Oracle: dopo il rifiuto getUltimoSalvataggio() restituisce ancora lo
     *         stesso esito riuscito della prima modifica.
     */
    @Test
    public void testRifiutoNonCambiaUltimoSalvataggio() throws Exception {
        // Input: prima una modifica riuscita.
        gestore.esegui(archivio -> {
            archivio.aggiungiAula(aulaB);
            return null;
        });
        EsitoSalvataggio esitoPrecedente = gestore.getUltimoSalvataggio();

        // Oracle: dopo il rifiuto l'esito e' quello precedente.
        try {
            gestore.esegui(archivio -> {
                throw new OperazioneRifiutataException("Operazione non ammessa");
            });
            fail("Era attesa una OperazioneRifiutataException");
        } catch (OperazioneRifiutataException e) {
            assertTrue(gestore.getUltimoSalvataggio() == esitoPrecedente);
            assertTrue(gestore.getArchivio().trovaAula("B1").isPresent());
        }
    }

    /**
     * UTCn.9 - Errore imprevisto (eccezione non controllata) nella modifica.
     *
     * Test items: esegui.
     * Input: modifica che aggiunge B1 e poi solleva IllegalStateException.
     * Oracle: l'eccezione viene propagata e l'archivio non contiene B1.
     */
    @Test
    public void testErroreImprevistoNellaModifica() throws Exception {
        // Input: modifica interrotta da un errore non previsto.
        try {
            gestore.esegui(archivio -> {
                archivio.aggiungiAula(aulaB);
                throw new IllegalStateException("errore imprevisto");
            });
            fail("Era attesa una IllegalStateException");
        } catch (IllegalStateException e) {
            // Oracle: archivio ripristinato.
            assertFalse(gestore.getArchivio().trovaAula("B1").isPresent());
        }
    }

    // ------------------------------------------------------------------
    // esegui: salvataggio fallito
    // ------------------------------------------------------------------

    /**
     * UTCn.10 - Salvataggio fallito.
     *
     * Test items: esegui, getArchivio, getUltimoSalvataggio.
     * Input: lo stub fa fallire salva(); modifica che aggiunge B1.
     * Oracle: esegui propaga ErrorePersistenzaException; l'archivio non
     *         contiene B1 (FI6.3a); l'ultimo esito e' non riuscito, con
     *         messaggio non vuoto.
     */
    @Test
    public void testSalvataggioFallito() throws OperazioneRifiutataException {
        // Input: scrittura su file che fallisce.
        persistenza.setSalvataggioFallisce(true);

        // Oracle: eccezione propagata, modifica annullata, esito non riuscito.
        try {
            gestore.esegui(archivio -> {
                archivio.aggiungiAula(aulaB);
                return null;
            });
            fail("Era attesa una ErrorePersistenzaException");
        } catch (ErrorePersistenzaException e) {
            assertFalse(gestore.getArchivio().trovaAula("B1").isPresent());
            assertTrue(gestore.getArchivio().trovaAula("A1").isPresent());
            assertEquals(1, persistenza.getNumeroSalvataggi());
            assertNotNull(gestore.getUltimoSalvataggio());
            assertFalse(gestore.getUltimoSalvataggio().isRiuscito());
            assertFalse(gestore.getUltimoSalvataggio().getMessaggio().trim().isEmpty());
        }
    }

    /**
     * UTCn.11 - Salvataggio fallito dopo una modifica riuscita: resta lo
     * stato della modifica riuscita.
     *
     * Test items: esegui, getArchivio.
     * Input: modifica riuscita che aggiunge B1; poi lo stub fa fallire
     *        salva() e una seconda modifica rimuove A1.
     * Oracle: la seconda chiamata propaga ErrorePersistenzaException;
     *         l'archivio contiene ancora sia A1 sia B1.
     */
    @Test
    public void testSalvataggioFallitoDopoModificaRiuscita() throws Exception {
        // Input: prima modifica riuscita, poi seconda modifica con salvataggio fallito.
        gestore.esegui(archivio -> {
            archivio.aggiungiAula(aulaB);
            return null;
        });
        persistenza.setSalvataggioFallisce(true);

        // Oracle: si torna allo stato dopo la prima modifica, non a quello iniziale.
        try {
            gestore.esegui(archivio -> {
                archivio.rimuoviAula(aulaA);
                return null;
            });
            fail("Era attesa una ErrorePersistenzaException");
        } catch (ErrorePersistenzaException e) {
            assertTrue(gestore.getArchivio().trovaAula("A1").isPresent());
            assertTrue(gestore.getArchivio().trovaAula("B1").isPresent());
        }
    }

    /**
     * UTCn.12 - Ripristino di un'entita' modificata direttamente
     * (aggiornaDati) quando il salvataggio fallisce.
     *
     * Test items: esegui, getArchivio.
     * Input: lo stub fa fallire salva(); modifica che porta la capienza
     *        dell'aula A1 da 100 a 10 con Aula#aggiornaDati.
     * Oracle: esegui propaga ErrorePersistenzaException e l'aula A1
     *         nell'archivio ha di nuovo capienza 100: l'archivio in memoria
     *         e' identico a quello precedente alla chiamata (FI6.3a).
     */
    @Test
    public void testRipristinoEntitaModificata() throws OperazioneRifiutataException {
        // Input: riduzione della capienza con salvataggio che fallisce.
        persistenza.setSalvataggioFallisce(true);

        // Oracle: la capienza torna al valore precedente.
        try {
            gestore.esegui(archivio -> {
                Aula aula = archivio.trovaAula("A1").get();
                aula.aggiornaDati(aula.getNome(), aula.getEdificio(), aula.getPiano(), 10);
                return null;
            });
            fail("Era attesa una ErrorePersistenzaException");
        } catch (ErrorePersistenzaException e) {
            assertEquals(100, gestore.getArchivio().trovaAula("A1").get().getCapienza());
        }
    }
}
