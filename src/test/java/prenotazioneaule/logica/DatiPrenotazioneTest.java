
/**
 * @file DatiPrenotazioneTest.java
 * @brief Test di unita' della classe DatiPrenotazione.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */

package prenotazioneaule.logica;

import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import prenotazioneaule.modello.Aula;
import prenotazioneaule.modello.Docente;
import prenotazioneaule.modello.ErroriValidazione;
import prenotazioneaule.modello.FasciaOraria;
import prenotazioneaule.modello.TipoAttivita;

/**
 * @brief Test di unita' della classe DatiPrenotazione.
 *
 * Casi di test black-box ricavati dal contratto:
 * - costruttore (nessuna precondizione): i getter restituiscono i valori
 *   ricevuti;
 * - verifica(): segnala un errore per ogni campo non valido, associato al
 *   campo corrispondente (CAMPO_DOCENTE, CAMPO_AULA, CAMPO_DENOMINAZIONE,
 *   CAMPO_TIPO, CAMPO_DATA, CAMPO_ORA_INIZIO, CAMPO_ORA_FINE,
 *   CAMPO_DATA_FINE_RICORRENZA), e non modifica i dati.
 *
 * Classi di equivalenza e valori limite:
 * - docente, aula, tipologia: presenti (validi) / null (non validi);
 * - denominazione: testo con almeno una lettera, anche con cifre e
 *   trattini (valido) / null, vuota, solo spazi, solo cifre, solo
 *   simboli (non validi); 
 * - fascia: presente (valida) / null (non valida);
 * - data della fascia: futura (valida) / ieri (limite, non valida);
 * - orari: 09-11, 08-18 (limiti di apertura e chiusura) (validi) / inizio
 *   prima delle 08:00, fine dopo le 18:00, inizio non intero, fine non
 *   intera, durata nulla, intervallo invertito (non validi);
 * - serie ricorrente: data di termine successiva o uguale (limite) alla
 *   data della fascia (valide) / null, giorno precedente (limite) (non
 *   valide); per una prenotazione singola la data di termine è ignorata.
 *
 * Le date sono calcolate rispetto al giorno di esecuzione, perchè la
 * specifica confronta l'inizio della fascia con il momento corrente.
 * Per gli orari non validi si costruiscono FasciaOraria che non rispettano
 * la precondizione del loro costruttore: è necessario, perchè il
 * costruttore di DatiPrenotazione ammette valori non validi e il compito
 * di verifica() è proprio segnalarli.
 *
 * Non è verificato il caso "data odierna con ora di inizio già
 * trascorsa": il suo esito dipende dall'ora in cui si eseguono i test
 * (alle 07:00 nessuna fascia di oggi è trascorsa, alle 19:00 lo sono
 * tutte), quindi non avrebbe un oracolo fisso.
 *
 * @see DatiPrenotazione
 */
public class DatiPrenotazioneTest {

    /** Docente valido della fixture. */
    private Docente docente;
    /** Aula valida della fixture. */
    private Aula aula;
    /** Giorno successivo a oggi (data futura, caso tipico valido). */
    private LocalDate domani;
    /** Giorno precedente a oggi (valore limite non valido). */
    private LocalDate ieri;
    /** Fascia valida della fixture: domani dalle 09:00 alle 11:00. */
    private FasciaOraria fasciaValida;

    /**
     * @brief Fixture: prima di ogni test crea docente, aula e una fascia
     *        oraria valida, con le date calcolate rispetto al giorno di
     *        esecuzione.
     */
    @BeforeEach
    public void setUp() {
        docente = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        aula = new Aula("A1", "Aula Magna", "Edificio E", 0, 100);
        domani = LocalDate.now().plusDays(1);
        ieri = LocalDate.now().minusDays(1);
        fasciaValida = new FasciaOraria(domani, LocalTime.of(9, 0), LocalTime.of(11, 0));
    }

    /**
     * @brief Metodo di supporto: indica se verifica() ha segnalato un errore
     *        sul campo indicato.
     *
     * @param[in] errori Risultato di DatiPrenotazione#verifica.
     * @param[in] campo Identificativo del campo (es. CAMPO_DATA).
     * @return true se per il campo è presente un messaggio di errore.
     */
    private static boolean haErrore(ErroriValidazione errori, String campo) {
        // ErroriValidazione#getMessaggio(campo) restituisce null se il campo non ha errori.
        return errori.getMessaggio(campo) != null;
    }

    /**
     * @brief Metodo di supporto: dati di una prenotazione singola valida,
     *        tranne la fascia indicata.
     *
     * @param[in] fascia Fascia oraria da usare (anche non valida o null).
     * @return I dati costruiti.
     */
    private DatiPrenotazione singolaConFascia(FasciaOraria fascia) {
        return new DatiPrenotazione(docente, aula, "Ingegneria del Software",
                TipoAttivita.LEZIONE, fascia, false, null);
    }

    /**
     * @brief Metodo di supporto: dati di una prenotazione ricorrente valida
     *        (fascia della fixture), tranne la data di termine indicata.
     *
     * @param[in] dataFine Data di termine della serie (anche null).
     * @return I dati costruiti.
     */
    private DatiPrenotazione ricorrenteConDataFine(LocalDate dataFine) {
        return new DatiPrenotazione(docente, aula, "Ingegneria del Software",
                TipoAttivita.LEZIONE, fasciaValida, true, dataFine);
    }

    /**
     * @brief Metodo di supporto: dati di una prenotazione singola valida,
     *        tranne la fascia con gli orari indicati (data: domani).
     *
     * @param[in] inizio Ora di inizio.
     * @param[in] fine Ora di fine.
     * @return I dati costruiti.
     */
    private DatiPrenotazione singolaConOrari(LocalTime inizio, LocalTime fine) {
        return singolaConFascia(new FasciaOraria(domani, inizio, fine));
    }

    // ------------------------------------------------------------------
    // Costruttore e getter
    // ------------------------------------------------------------------

    /**
     * UTCn.1 - Costruttore con tutti i valori di una prenotazione ricorrente.
     *
     * Test items: DatiPrenotazione(...), tutti i getter.
     * Input: docente, aula, "Ingegneria del Software", LEZIONE, fascia di
     *        domani 09-11, ricorrente true, data di termine domani + 28 giorni.
     * Oracle: ogni getter restituisce il valore ricevuto dal costruttore.
     */
    @Test
    public void testCostruttoreRicorrente() {
        // Input: tutti i valori, prenotazione ricorrente.
        LocalDate dataFine = domani.plusDays(28);
        DatiPrenotazione dati = new DatiPrenotazione(docente, aula, "Ingegneria del Software",
                TipoAttivita.LEZIONE, fasciaValida, true, dataFine);

        // Oracle: i getter restituiscono i valori ricevuti.
        assertTrue(dati.getDocente() == docente);
        assertTrue(dati.getAula() == aula);
        assertEquals("Ingegneria del Software", dati.getDenominazioneAttivita());
        assertEquals(TipoAttivita.LEZIONE, dati.getTipoAttivita());
        assertTrue(dati.getFasciaOraria() == fasciaValida);
        assertTrue(dati.isRicorrente());
        assertEquals(dataFine, dati.getDataFineRicorrenza());
    }

    /**
     * UTCn.2 - Costruttore con una prenotazione singola.
     *
     * Test items: DatiPrenotazione(...), isRicorrente, getDataFineRicorrenza.
     * Input: dati validi, ricorrente false, data di termine null.
     * Oracle: isRicorrente() restituisce false e getDataFineRicorrenza()
     *         restituisce null.
     */
    @Test
    public void testCostruttoreSingola() {
        // Input: prenotazione singola senza data di termine.
        DatiPrenotazione dati = singolaConFascia(fasciaValida);

        // Oracle: non ricorrente, nessuna data di termine.
        assertFalse(dati.isRicorrente());
        assertNull(dati.getDataFineRicorrenza());
    }

    // ------------------------------------------------------------------
    // verifica(): dati validi
    // ------------------------------------------------------------------

    /**
     * UTCn.3 - Prenotazione singola valida (caso tipico).
     *
     * Test items: verifica().
     * Input: docente, aula, denominazione, LEZIONE, domani 09-11, singola.
     * Oracle: nessun errore (isVuoto() == true).
     */
    @Test
    public void testVerificaSingolaValida() {
        // Input: tutti i dati validi.
        DatiPrenotazione dati = singolaConFascia(fasciaValida);

        // Oracle: nessun errore.
        assertTrue(dati.verifica().isVuoto());
    }

    /**
     * UTCn.4 - Fascia 08:00-18:00 (estremi dell'orario di apertura).
     *
     * Test items: verifica().
     * Input: dati validi con fascia domani 08:00-18:00.
     * Oracle: nessun errore.
     */
    @Test
    public void testVerificaOrarioEstremiApertura() {
        // Input: fascia che coincide con l'intero orario di apertura.
        DatiPrenotazione dati = singolaConOrari(LocalTime.of(8, 0), LocalTime.of(18, 0));

        // Oracle: nessun errore.
        assertTrue(dati.verifica().isVuoto());
    }

    /**
     * UTCn.5 - Serie ricorrente valida (caso tipico).
     *
     * Test items: verifica().
     * Input: dati validi, ricorrente, data di termine domani + 28 giorni.
     * Oracle: nessun errore.
     */
    @Test
    public void testVerificaRicorrenteValida() {
        // Input: serie di circa un mese.
        DatiPrenotazione dati = ricorrenteConDataFine(domani.plusDays(28));

        // Oracle: nessun errore.
        assertTrue(dati.verifica().isVuoto());
    }

    /**
     * UTCn.6 - Serie con data di termine uguale alla data della fascia
     * (valore limite valido).
     *
     * Test items: verifica().
     * Input: dati validi, ricorrente, data di termine = data della fascia.
     * Oracle: nessun errore.
     */
    @Test
    public void testVerificaRicorrenteDataFineUgualeInizio() {
        // Input: data di termine che coincide con la prima occorrenza.
        DatiPrenotazione dati = ricorrenteConDataFine(domani);

        // Oracle: nessun errore.
        assertTrue(dati.verifica().isVuoto());
    }

    /**
     * UTCn.7 - Prenotazione singola con data di termine (ignorata).
     *
     * Test items: verifica().
     * Input: dati validi, ricorrente false, data di termine = ieri.
     * Oracle: nessun errore: per una prenotazione singola la data di
     *         termine non viene controllata.
     */
    @Test
    public void testVerificaSingolaIgnoraDataFine() {
        // Input: prenotazione singola con una data di termine non coerente.
        DatiPrenotazione dati = new DatiPrenotazione(docente, aula, "Ingegneria del Software",
                TipoAttivita.LEZIONE, fasciaValida, false, ieri);

        // Oracle: nessun errore.
        assertTrue(dati.verifica().isVuoto());
    }

    // ------------------------------------------------------------------
    // verifica(): campi obbligatori
    // ------------------------------------------------------------------

    /**
     * UTCn.8 - Docente non specificato.
     *
     * Test items: verifica().
     * Input: docente null, altri dati validi.
     * Oracle: errore sul campo CAMPO_DOCENTE.
     */
    @Test
    public void testVerificaDocenteNull() {
        // Input: docente mancante.
        DatiPrenotazione dati = new DatiPrenotazione(null, aula, "Ingegneria del Software",
                TipoAttivita.LEZIONE, fasciaValida, false, null);

        // Oracle: errore sul campo docente.
        assertTrue(haErrore(dati.verifica(), DatiPrenotazione.CAMPO_DOCENTE));
    }

    /**
     * UTCn.9 - Aula non specificata.
     *
     * Test items: verifica().
     * Input: aula null, altri dati validi.
     * Oracle: errore sul campo CAMPO_AULA.
     */
    @Test
    public void testVerificaAulaNull() {
        // Input: aula mancante.
        DatiPrenotazione dati = new DatiPrenotazione(docente, null, "Ingegneria del Software",
                TipoAttivita.LEZIONE, fasciaValida, false, null);

        // Oracle: errore sul campo aula.
        assertTrue(haErrore(dati.verifica(), DatiPrenotazione.CAMPO_AULA));
    }

    /**
     * UTCn.10 - Denominazione non specificata.
     *
     * Test items: verifica().
     * Input: denominazione null, altri dati validi.
     * Oracle: errore sul campo CAMPO_DENOMINAZIONE.
     */
    @Test
    public void testVerificaDenominazioneNull() {
        // Input: denominazione mancante.
        DatiPrenotazione dati = new DatiPrenotazione(docente, aula, null,
                TipoAttivita.LEZIONE, fasciaValida, false, null);

        // Oracle: errore sul campo denominazione.
        assertTrue(haErrore(dati.verifica(), DatiPrenotazione.CAMPO_DENOMINAZIONE));
    }

    /**
     * UTCn.11 - Denominazione vuota (valore limite).
     *
     * Test items: verifica().
     * Input: denominazione "", altri dati validi.
     * Oracle: errore sul campo CAMPO_DENOMINAZIONE.
     */
    @Test
    public void testVerificaDenominazioneVuota() {
        // Input: denominazione di lunghezza zero.
        DatiPrenotazione dati = new DatiPrenotazione(docente, aula, "",
                TipoAttivita.LEZIONE, fasciaValida, false, null);

        // Oracle: errore sul campo denominazione.
        assertTrue(haErrore(dati.verifica(), DatiPrenotazione.CAMPO_DENOMINAZIONE));
    }

    /**
     * UTCn.12 - Denominazione composta da soli spazi.
     *
     * Test items: verifica().
     * Input: denominazione "   ", altri dati validi.
     * Oracle: errore sul campo CAMPO_DENOMINAZIONE.
     */
    @Test
    public void testVerificaDenominazioneSoloSpazi() {
        // Input: denominazione con soli spazi.
        DatiPrenotazione dati = new DatiPrenotazione(docente, aula, "   ",
                TipoAttivita.LEZIONE, fasciaValida, false, null);

        // Oracle: errore sul campo denominazione.
        assertTrue(haErrore(dati.verifica(), DatiPrenotazione.CAMPO_DENOMINAZIONE));
    }

    
    /**
     * UTCn.12a - Denominazione composta solo da punteggiatura o simboli.
     *
     * Test items: verifica().
     * Input: denominazione "...--", altri dati validi.
     * Oracle: errore sul campo CAMPO_DENOMINAZIONE.
     */
    @Test
    public void testVerificaDenominazioneSoloSimboli() {
        // Input: denominazione senza lettere.
        DatiPrenotazione dati = new DatiPrenotazione(docente, aula, "...--",
                TipoAttivita.LEZIONE, fasciaValida, false, null);

        // Oracle: errore sul campo denominazione.
        assertTrue(haErrore(dati.verifica(), DatiPrenotazione.CAMPO_DENOMINAZIONE));
    }

    /**
     * UTCn.12b - Denominazione composta da sole cifre.
     *
     * Test items: verifica().
     * Input: denominazione "1", altri dati validi.
     * Oracle: errore sul campo CAMPO_DENOMINAZIONE.
     */
    @Test
    public void testVerificaDenominazioneSoloCifre() {
        // Input: denominazione senza lettere.
        DatiPrenotazione dati = new DatiPrenotazione(docente, aula, "1",
                TipoAttivita.LEZIONE, fasciaValida, false, null);

        // Oracle: errore sul campo denominazione.
        assertTrue(haErrore(dati.verifica(), DatiPrenotazione.CAMPO_DENOMINAZIONE));
    }

    /**
     * UTCn.12c - Denominazione con lettere e cifre attaccate (valida).
     *
     * Test items: verifica().
     * Input: denominazione "esame1", altri dati validi.
     * Oracle: nessun errore sul campo CAMPO_DENOMINAZIONE.
     */
    @Test
    public void testVerificaDenominazioneLettereECifre() {
        // Input: denominazione con almeno una lettera e una cifra.
        DatiPrenotazione dati = new DatiPrenotazione(docente, aula, "esame1",
                TipoAttivita.ESAME, fasciaValida, false, null);

        // Oracle: nessun errore sul campo denominazione.
        assertFalse(haErrore(dati.verifica(), DatiPrenotazione.CAMPO_DENOMINAZIONE));
    }

    /**
     * UTCn.12d - Denominazione con trattini e cifre (valida).
     *
     * Test items: verifica().
     * Input: denominazione "Esame OOP - I appello 2027", altri dati validi.
     * Oracle: nessun errore sul campo CAMPO_DENOMINAZIONE.
     */
    @Test
    public void testVerificaDenominazioneConTrattiniECifre() {
        // Input: denominazione con lettere, cifre, spazi e trattino.
        DatiPrenotazione dati = new DatiPrenotazione(docente, aula, "Esame OOP - I appello 2027",
                TipoAttivita.ESAME, fasciaValida, false, null);

        // Oracle: nessun errore sul campo denominazione.
        assertFalse(haErrore(dati.verifica(), DatiPrenotazione.CAMPO_DENOMINAZIONE));
    }
    
    
    /**
     * UTCn.13 - Tipologia non specificata.
     *
     * Test items: verifica().
     * Input: tipologia null, altri dati validi.
     * Oracle: errore sul campo CAMPO_TIPO.
     */
    @Test
    public void testVerificaTipoNull() {
        // Input: tipologia mancante.
        DatiPrenotazione dati = new DatiPrenotazione(docente, aula, "Ingegneria del Software",
                null, fasciaValida, false, null);

        // Oracle: errore sul campo tipologia.
        assertTrue(haErrore(dati.verifica(), DatiPrenotazione.CAMPO_TIPO));
    }

    /**
     * UTCn.14 - Fascia oraria non specificata.
     *
     * Test items: verifica().
     * Input: fascia null, altri dati validi.
     * Oracle: errore sul campo CAMPO_DATA.
     */
    @Test
    public void testVerificaFasciaNull() {
        // Input: fascia mancante.
        DatiPrenotazione dati = singolaConFascia(null);

        // Oracle: errore sul campo data.
        assertTrue(haErrore(dati.verifica(), DatiPrenotazione.CAMPO_DATA));
    }

    // ------------------------------------------------------------------
    // verifica(): data e orari della fascia
    // ------------------------------------------------------------------

    /**
     * UTCn.15 - Data della fascia precedente alla data corrente (valore
     * limite non valido).
     *
     * Test items: verifica().
     * Input: dati validi con fascia ieri 09-11.
     * Oracle: errore sul campo CAMPO_DATA; nessun errore sugli orari, che
     *         sono validi.
     */
    @Test
    public void testVerificaDataIeri() {
        // Input: fascia nel giorno precedente.
        DatiPrenotazione dati = singolaConFascia(
                new FasciaOraria(ieri, LocalTime.of(9, 0), LocalTime.of(11, 0)));

        ErroriValidazione errori = dati.verifica();

        // Oracle: errore solo sulla data.
        assertTrue(haErrore(errori, DatiPrenotazione.CAMPO_DATA));
        assertFalse(haErrore(errori, DatiPrenotazione.CAMPO_ORA_INIZIO));
        assertFalse(haErrore(errori, DatiPrenotazione.CAMPO_ORA_FINE));
    }

    /**
     * UTCn.16 - Ora di inizio precedente all'apertura.
     *
     * Test items: verifica().
     * Input: fascia domani 07:00-09:00.
     * Oracle: errore sul campo CAMPO_ORA_INIZIO; nessun errore sul campo
     *         CAMPO_ORA_FINE.
     */
    @Test
    public void testVerificaInizioPrimaApertura() {
        // Input: inizio prima delle 08:00, fine corretta.
        ErroriValidazione errori = singolaConOrari(LocalTime.of(7, 0), LocalTime.of(9, 0)).verifica();

        // Oracle: errore solo sull'ora di inizio.
        assertTrue(haErrore(errori, DatiPrenotazione.CAMPO_ORA_INIZIO));
        assertFalse(haErrore(errori, DatiPrenotazione.CAMPO_ORA_FINE));
    }

    /**
     * UTCn.17 - Ora di fine successiva alla chiusura.
     *
     * Test items: verifica().
     * Input: fascia domani 17:00-19:00.
     * Oracle: errore sul campo CAMPO_ORA_FINE; nessun errore sul campo
     *         CAMPO_ORA_INIZIO.
     */
    @Test
    public void testVerificaFineDopoChiusura() {
        // Input: fine dopo le 18:00, inizio corretto.
        ErroriValidazione errori = singolaConOrari(LocalTime.of(17, 0), LocalTime.of(19, 0)).verifica();

        // Oracle: errore solo sull'ora di fine.
        assertTrue(haErrore(errori, DatiPrenotazione.CAMPO_ORA_FINE));
        assertFalse(haErrore(errori, DatiPrenotazione.CAMPO_ORA_INIZIO));
    }

    /**
     * UTCn.18 - Ora di inizio non intera.
     *
     * Test items: verifica().
     * Input: fascia domani 09:30-11:00.
     * Oracle: errore sul campo CAMPO_ORA_INIZIO; nessun errore sul campo
     *         CAMPO_ORA_FINE.
     */
    @Test
    public void testVerificaInizioNonIntero() {
        // Input: inizio alla mezz'ora, fine corretta.
        ErroriValidazione errori = singolaConOrari(LocalTime.of(9, 30), LocalTime.of(11, 0)).verifica();

        // Oracle: errore solo sull'ora di inizio.
        assertTrue(haErrore(errori, DatiPrenotazione.CAMPO_ORA_INIZIO));
        assertFalse(haErrore(errori, DatiPrenotazione.CAMPO_ORA_FINE));
    }

    /**
     * UTCn.19 - Ora di fine non intera.
     *
     * Test items: verifica().
     * Input: fascia domani 09:00-10:30.
     * Oracle: errore sul campo CAMPO_ORA_FINE; nessun errore sul campo
     *         CAMPO_ORA_INIZIO.
     */
    @Test
    public void testVerificaFineNonIntera() {
        // Input: fine alla mezz'ora, inizio corretto.
        ErroriValidazione errori = singolaConOrari(LocalTime.of(9, 0), LocalTime.of(10, 30)).verifica();

        // Oracle: errore solo sull'ora di fine.
        assertTrue(haErrore(errori, DatiPrenotazione.CAMPO_ORA_FINE));
        assertFalse(haErrore(errori, DatiPrenotazione.CAMPO_ORA_INIZIO));
    }

    /**
     * UTCn.20 - Ora di fine uguale all'ora di inizio (durata nulla).
     *
     * Test items: verifica().
     * Input: fascia domani 11:00-11:00.
     * Oracle: errore sul campo CAMPO_ORA_FINE; nessun errore sul campo
     *         CAMPO_ORA_INIZIO.
     */
    @Test
    public void testVerificaDurataNulla() {
        // Input: orari corretti singolarmente ma uguali tra loro.
        ErroriValidazione errori = singolaConOrari(LocalTime.of(11, 0), LocalTime.of(11, 0)).verifica();

        // Oracle: errore sull'ora di fine, che non segue l'inizio.
        assertTrue(haErrore(errori, DatiPrenotazione.CAMPO_ORA_FINE));
        assertFalse(haErrore(errori, DatiPrenotazione.CAMPO_ORA_INIZIO));
    }

    /**
     * UTCn.21 - Ora di fine precedente all'ora di inizio (intervallo invertito).
     *
     * Test items: verifica().
     * Input: fascia domani 11:00-09:00.
     * Oracle: errore sul campo CAMPO_ORA_FINE; nessun errore sul campo
     *         CAMPO_ORA_INIZIO.
     */
    @Test
    public void testVerificaOrarioInvertito() {
        // Input: orari corretti singolarmente ma in ordine inverso.
        ErroriValidazione errori = singolaConOrari(LocalTime.of(11, 0), LocalTime.of(9, 0)).verifica();

        // Oracle: errore sull'ora di fine, che non segue l'inizio.
        assertTrue(haErrore(errori, DatiPrenotazione.CAMPO_ORA_FINE));
        assertFalse(haErrore(errori, DatiPrenotazione.CAMPO_ORA_INIZIO));
    }

    // ------------------------------------------------------------------
    // verifica(): serie ricorrente
    // ------------------------------------------------------------------

    /**
     * UTCn.22 - Serie senza data di termine.
     *
     * Test items: verifica().
     * Input: dati validi, ricorrente, data di termine null.
     * Oracle: errore sul campo CAMPO_DATA_FINE_RICORRENZA.
     */
    @Test
    public void testVerificaRicorrenteSenzaDataFine() {
        // Input: serie senza data di termine.
        DatiPrenotazione dati = ricorrenteConDataFine(null);

        // Oracle: errore sul campo data di termine.
        assertTrue(haErrore(dati.verifica(), DatiPrenotazione.CAMPO_DATA_FINE_RICORRENZA));
    }

    /**
     * UTCn.23 - Data di termine precedente alla data della fascia (valore
     * limite non valido).
     *
     * Test items: verifica().
     * Input: dati validi, ricorrente, data di termine = giorno prima della
     *        data della fascia (cioè oggi).
     * Oracle: errore sul campo CAMPO_DATA_FINE_RICORRENZA; nessun errore
     *         sul campo CAMPO_DATA.
     */
    @Test
    public void testVerificaRicorrenteDataFinePrecedente() {
        // Input: data di termine un giorno prima della prima occorrenza.
        DatiPrenotazione dati = ricorrenteConDataFine(domani.minusDays(1));

        ErroriValidazione errori = dati.verifica();

        // Oracle: errore solo sulla data di termine.
        assertTrue(haErrore(errori, DatiPrenotazione.CAMPO_DATA_FINE_RICORRENZA));
        assertFalse(haErrore(errori, DatiPrenotazione.CAMPO_DATA));
    }

    // ------------------------------------------------------------------
    // verifica(): piu' errori e postcondizione
    // ------------------------------------------------------------------

    /**
     * UTCn.24 - Piu' campi non validi: un errore per ciascun campo.
     *
     * Test items: verifica().
     * Input: docente null, denominazione "", tipologia null, fascia
     *        valida, ricorrente con data di termine null.
     * Oracle: errori sui campi CAMPO_DOCENTE, CAMPO_DENOMINAZIONE,
     *         CAMPO_TIPO e CAMPO_DATA_FINE_RICORRENZA; nessun errore sui
     *         campi CAMPO_AULA, CAMPO_DATA, CAMPO_ORA_INIZIO e
     *         CAMPO_ORA_FINE, che sono validi.
     */
    @Test
    public void testVerificaPiuCampiNonValidi() {
        // Input: quattro campi non validi, gli altri validi.
        DatiPrenotazione dati = new DatiPrenotazione(null, aula, "", null,
                fasciaValida, true, null);

        ErroriValidazione errori = dati.verifica();

        // Oracle: errori solo sui campi non validi.
        assertTrue(haErrore(errori, DatiPrenotazione.CAMPO_DOCENTE));
        assertTrue(haErrore(errori, DatiPrenotazione.CAMPO_DENOMINAZIONE));
        assertTrue(haErrore(errori, DatiPrenotazione.CAMPO_TIPO));
        assertTrue(haErrore(errori, DatiPrenotazione.CAMPO_DATA_FINE_RICORRENZA));
        assertFalse(haErrore(errori, DatiPrenotazione.CAMPO_AULA));
        assertFalse(haErrore(errori, DatiPrenotazione.CAMPO_DATA));
        assertFalse(haErrore(errori, DatiPrenotazione.CAMPO_ORA_INIZIO));
        assertFalse(haErrore(errori, DatiPrenotazione.CAMPO_ORA_FINE));
    }

    /**
     * UTCn.25 - verifica() non modifica i dati.
     *
     * Test items: verifica(), getter.
     * Input: dati con valori sia validi sia non validi (denominazione
     *        "", fascia ieri, ricorrente con data di termine null); si
     *        invoca verifica().
     * Oracle: dopo la chiamata ogni getter restituisce lo stesso valore
     *         ricevuto dal costruttore.
     */
    @Test
    public void testVerificaNonModificaDati() {
        // Input: dati con piu' valori non validi, poi chiamata a verifica().
        FasciaOraria fasciaIeri = new FasciaOraria(ieri, LocalTime.of(9, 0), LocalTime.of(11, 0));
        DatiPrenotazione dati = new DatiPrenotazione(docente, aula, "",
                TipoAttivita.ESAME, fasciaIeri, true, null);

        dati.verifica();

        // Oracle: i dati sono rimasti quelli ricevuti dal costruttore.
        assertTrue(dati.getDocente() == docente);
        assertTrue(dati.getAula() == aula);
        assertEquals("", dati.getDenominazioneAttivita());
        assertEquals(TipoAttivita.ESAME, dati.getTipoAttivita());
        assertTrue(dati.getFasciaOraria() == fasciaIeri);
        assertTrue(dati.isRicorrente());
        assertNull(dati.getDataFineRicorrenza());
    }
}
