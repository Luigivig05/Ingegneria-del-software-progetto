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
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import prenotazioneaule.modello.Docente;
import prenotazioneaule.modello.ErroriValidazione;

/**
 * @brief Test di unita' della classe CriteriDisponibilita.
 *
 * Casi di test black-box ricavati dal contratto:
 * - costruttore (nessuna precondizione): i getter restituiscono i valori
 *   ricevuti;
 * - verifica(): segnala un errore per ogni campo non valido, associato al
 *   campo corrispondente (CAMPO_DOCENTE, CAMPO_DATA, CAMPO_ORA_INIZIO,
 *   CAMPO_ORA_FINE, CAMPO_CAPIENZA_MINIMA), e non modifica i criteri.
 *
 * Classi di equivalenza e valori limite:
 * - docente: presente (valido) / null (non valido);
 * - data: null, oggi (limite), futura (validi) / ieri (limite, non valido);
 * - orari: entrambi null, 09-11, 08-18 (limiti di apertura e chiusura)
 *   (validi) / solo inizio, solo fine, inizio prima delle 08:00, fine
 *   dopo le 18:00, inizio non intero, fine non intera, durata nulla,
 *   intervallo invertito, entrambi fuori orario (non validi);
 * - orari senza data (non valido);
 * - capienza minima: null, 1 (limite) (validi) / 0 (limite, non valido).
 *
 * Le date sono calcolate rispetto al giorno di esecuzione, perche' la
 * specifica confronta la data con la data corrente.
 *
 * @see CriteriDisponibilita
 */
public class CriteriDisponibilitaTest {

    /** Docente valido usato come docente responsabile nei criteri. */
    private Docente docente;
    /** Data di esecuzione del test (valore limite valido per la data). */
    private LocalDate oggi;
    /** Giorno successivo a oggi (data futura, caso tipico valido). */
    private LocalDate domani;
    /** Giorno precedente a oggi (valore limite non valido per la data). */
    private LocalDate ieri;

    /**
     * @brief Fixture: prima di ogni test crea un docente valido e calcola le
     *        date di riferimento rispetto al giorno di esecuzione.
     *
     * Le date sono ricalcolate a ogni test, cosi' i casi restano corretti
     * in qualunque giorno vengano eseguiti.
     */
    @BeforeEach
    public void setUp() {
        docente = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        oggi = LocalDate.now();
        domani = oggi.plusDays(1);
        ieri = oggi.minusDays(1);
    }

    /**
     * @brief Metodo di supporto: indica se verifica() ha segnalato un errore
     *        sul campo indicato.
     *
     * @param[in] errori Risultato di CriteriDisponibilita#verifica.
     * @param[in] campo Identificativo del campo (es. CAMPO_DATA).
     * @return true se per il campo e' presente un messaggio di errore.
     */
    private static boolean haErrore(ErroriValidazione errori, String campo) {
        // ErroriValidazione#getMessaggio(campo) restituisce null se il campo non ha errori.
        return errori.getMessaggio(campo) != null;
    }

    /**
     * @brief Metodo di supporto: crea criteri con il docente della fixture,
     *        la data e gli orari indicati, senza capienza minima.
     *
     * @param[in] data Data dei criteri (anche null).
     * @param[in] inizio Ora di inizio (anche null).
     * @param[in] fine Ora di fine (anche null).
     * @return I criteri costruiti.
     */
    private CriteriDisponibilita criteriConOrario(LocalDate data, LocalTime inizio, LocalTime fine) {
        return new CriteriDisponibilita(docente, data, inizio, fine, null);
    }

    // ------------------------------------------------------------------
    // Costruttore e getter
    // ------------------------------------------------------------------

    /**
     * UTCn.1 - Costruttore con tutti i valori specificati.
     *
     * Test items: CriteriDisponibilita(...), getDocente, getData,
     *             getOraInizio, getOraFine, getCapienzaMinima.
     * Input: docente, domani, 09:00, 11:00, capienza 30.
     * Oracle: ogni getter restituisce il valore ricevuto dal costruttore.
     */
    @Test
    public void testCostruttoreTuttiIValori() {
        // Input: tutti i criteri specificati.
        LocalTime inizio = LocalTime.of(9, 0);
        LocalTime fine = LocalTime.of(11, 0);
        Integer capienza = 30;

        CriteriDisponibilita criteri = new CriteriDisponibilita(docente, domani, inizio, fine, capienza);

        // Oracle: i getter restituiscono i valori ricevuti.
        assertTrue(criteri.getDocente() == docente);
        assertEquals(domani, criteri.getData());
        assertEquals(inizio, criteri.getOraInizio());
        assertEquals(fine, criteri.getOraFine());
        assertEquals(capienza, criteri.getCapienzaMinima());
    }

    /**
     * UTCn.2 - Costruttore con i soli valori obbligatori.
     *
     * Test items: CriteriDisponibilita(...), getter.
     * Input: docente; data, orari e capienza null.
     * Oracle: getDocente() restituisce il docente; gli altri getter
     *         restituiscono null.
     */
    @Test
    public void testCostruttoreSoloDocente() {
        // Input: solo il docente, filtri facoltativi assenti.
        CriteriDisponibilita criteri = new CriteriDisponibilita(docente, null, null, null, null);

        // Oracle: docente presente, filtri facoltativi null.
        assertTrue(criteri.getDocente() == docente);
        assertNull(criteri.getData());
        assertNull(criteri.getOraInizio());
        assertNull(criteri.getOraFine());
        assertNull(criteri.getCapienzaMinima());
    }

    // ------------------------------------------------------------------
    // verifica(): criteri validi
    // ------------------------------------------------------------------

    /**
     * UTCn.3 - Solo il docente (filtri facoltativi assenti).
     *
     * Test items: verifica().
     * Input: docente; data, orari e capienza null.
     * Oracle: nessun errore (isVuoto() == true).
     */
    @Test
    public void testVerificaSoloDocente() {
        // Input: solo il docente.
        CriteriDisponibilita criteri = new CriteriDisponibilita(docente, null, null, null, null);

        // Oracle: nessun errore.
        assertTrue(criteri.verifica().isVuoto());
    }

    /**
     * UTCn.4 - Tutti i criteri specificati e validi (caso tipico).
     *
     * Test items: verifica().
     * Input: docente, domani, 09:00-11:00, capienza 30.
     * Oracle: nessun errore.
     */
    @Test
    public void testVerificaTuttiValidi() {
        // Input: tutti i criteri validi.
        CriteriDisponibilita criteri = new CriteriDisponibilita(docente, domani,
                LocalTime.of(9, 0), LocalTime.of(11, 0), 30);

        // Oracle: nessun errore.
        assertTrue(criteri.verifica().isVuoto());
    }

    /**
     * UTCn.5 - Data uguale alla data corrente (valore limite valido).
     *
     * Test items: verifica().
     * Input: docente, data = oggi.
     * Oracle: nessun errore.
     */
    @Test
    public void testVerificaDataOggi() {
        // Input: data odierna, la piu' vicina ammessa.
        CriteriDisponibilita criteri = new CriteriDisponibilita(docente, oggi, null, null, null);

        // Oracle: nessun errore.
        assertTrue(criteri.verifica().isVuoto());
    }

    /**
     * UTCn.6 - Fascia 08:00-18:00 (estremi dell'orario di apertura).
     *
     * Test items: verifica().
     * Input: docente, domani, 08:00-18:00.
     * Oracle: nessun errore.
     */
    @Test
    public void testVerificaOrarioEstremiApertura() {
        // Input: fascia che coincide con l'intero orario di apertura.
        CriteriDisponibilita criteri = criteriConOrario(domani, LocalTime.of(8, 0), LocalTime.of(18, 0));

        // Oracle: nessun errore.
        assertTrue(criteri.verifica().isVuoto());
    }

    /**
     * UTCn.7 - Capienza minima pari a 1 (valore limite valido).
     *
     * Test items: verifica().
     * Input: docente, capienza minima 1.
     * Oracle: nessun errore.
     */
    @Test
    public void testVerificaCapienzaUno() {
        // Input: capienza minima piu' piccola ammessa.
        CriteriDisponibilita criteri = new CriteriDisponibilita(docente, null, null, null, 1);

        // Oracle: nessun errore.
        assertTrue(criteri.verifica().isVuoto());
    }

    // ------------------------------------------------------------------
    // verifica(): docente, data e capienza non validi
    // ------------------------------------------------------------------

    /**
     * UTCn.8 - Docente non specificato.
     *
     * Test items: verifica().
     * Input: docente null, altri criteri assenti.
     * Oracle: errore sul campo CAMPO_DOCENTE.
     */
    @Test
    public void testVerificaDocenteNull() {
        // Input: docente mancante.
        CriteriDisponibilita criteri = new CriteriDisponibilita(null, null, null, null, null);

        ErroriValidazione errori = criteri.verifica();

        // Oracle: errore sul campo docente.
        assertFalse(errori.isVuoto());
        assertTrue(haErrore(errori, CriteriDisponibilita.CAMPO_DOCENTE));
    }

    /**
     * UTCn.9 - Data precedente alla data corrente (valore limite non valido).
     *
     * Test items: verifica().
     * Input: docente, data = ieri.
     * Oracle: errore sul campo CAMPO_DATA.
     */
    @Test
    public void testVerificaDataIeri() {
        // Input: data di ieri, la piu' vicina non ammessa.
        CriteriDisponibilita criteri = new CriteriDisponibilita(docente, ieri, null, null, null);

        // Oracle: errore sul campo data.
        assertTrue(haErrore(criteri.verifica(), CriteriDisponibilita.CAMPO_DATA));
    }

    /**
     * UTCn.10 - Orari specificati senza data.
     *
     * Test items: verifica().
     * Input: docente, data null, 09:00-11:00.
     * Oracle: errore sul campo CAMPO_DATA; nessun errore sui campi
     *         CAMPO_ORA_INIZIO e CAMPO_ORA_FINE, perche' l'intervallo e'
     *         valido.
     */
    @Test
    public void testVerificaOrariSenzaData() {
        // Input: fascia valida ma senza data.
        CriteriDisponibilita criteri = criteriConOrario(null, LocalTime.of(9, 0), LocalTime.of(11, 0));

        ErroriValidazione errori = criteri.verifica();

        // Oracle: errore solo sulla data, non sugli orari.
        assertTrue(haErrore(errori, CriteriDisponibilita.CAMPO_DATA));
        assertFalse(haErrore(errori, CriteriDisponibilita.CAMPO_ORA_INIZIO));
        assertFalse(haErrore(errori, CriteriDisponibilita.CAMPO_ORA_FINE));
    }

    /**
     * UTCn.11 - Capienza minima pari a 0 (valore limite non valido).
     *
     * Test items: verifica().
     * Input: docente, capienza minima 0.
     * Oracle: errore sul campo CAMPO_CAPIENZA_MINIMA.
     */
    @Test
    public void testVerificaCapienzaZero() {
        // Input: capienza minima nulla, la piu' grande non ammessa.
        CriteriDisponibilita criteri = new CriteriDisponibilita(docente, null, null, null, 0);

        // Oracle: errore sul campo capienza minima.
        assertTrue(haErrore(criteri.verifica(), CriteriDisponibilita.CAMPO_CAPIENZA_MINIMA));
    }

    // ------------------------------------------------------------------
    // verifica(): orari non validi
    // ------------------------------------------------------------------

    /**
     * UTCn.12 - Solo l'ora di inizio specificata.
     *
     * Test items: verifica().
     * Input: docente, domani, ora di inizio 09:00, ora di fine null.
     * Oracle: errore sul campo CAMPO_ORA_FINE (mancante); nessun errore sul
     *         campo CAMPO_ORA_INIZIO.
     */
    @Test
    public void testVerificaSoloOraInizio() {
        // Input: manca l'ora di fine.
        CriteriDisponibilita criteri = criteriConOrario(domani, LocalTime.of(9, 0), null);

        ErroriValidazione errori = criteri.verifica();

        // Oracle: errore sul campo da completare (ora di fine).
        assertTrue(haErrore(errori, CriteriDisponibilita.CAMPO_ORA_FINE));
        assertFalse(haErrore(errori, CriteriDisponibilita.CAMPO_ORA_INIZIO));
    }

    /**
     * UTCn.13 - Solo l'ora di fine specificata.
     *
     * Test items: verifica().
     * Input: docente, domani, ora di inizio null, ora di fine 11:00.
     * Oracle: errore sul campo CAMPO_ORA_INIZIO (mancante); nessun errore
     *         sul campo CAMPO_ORA_FINE.
     */
    @Test
    public void testVerificaSoloOraFine() {
        // Input: manca l'ora di inizio.
        CriteriDisponibilita criteri = criteriConOrario(domani, null, LocalTime.of(11, 0));

        ErroriValidazione errori = criteri.verifica();

        // Oracle: errore sul campo da completare (ora di inizio).
        assertTrue(haErrore(errori, CriteriDisponibilita.CAMPO_ORA_INIZIO));
        assertFalse(haErrore(errori, CriteriDisponibilita.CAMPO_ORA_FINE));
    }

    /**
     * UTCn.14 - Ora di inizio precedente all'apertura.
     *
     * Test items: verifica().
     * Input: docente, domani, 07:00-09:00.
     * Oracle: errore sul campo CAMPO_ORA_INIZIO; nessun errore sul campo
     *         CAMPO_ORA_FINE.
     */
    @Test
    public void testVerificaInizioPrimaApertura() {
        // Input: inizio prima delle 08:00, fine corretta.
        CriteriDisponibilita criteri = criteriConOrario(domani, LocalTime.of(7, 0), LocalTime.of(9, 0));

        ErroriValidazione errori = criteri.verifica();

        // Oracle: errore solo sull'ora di inizio.
        assertTrue(haErrore(errori, CriteriDisponibilita.CAMPO_ORA_INIZIO));
        assertFalse(haErrore(errori, CriteriDisponibilita.CAMPO_ORA_FINE));
    }

    /**
     * UTCn.15 - Ora di fine successiva alla chiusura.
     *
     * Test items: verifica().
     * Input: docente, domani, 17:00-19:00.
     * Oracle: errore sul campo CAMPO_ORA_FINE; nessun errore sul campo
     *         CAMPO_ORA_INIZIO.
     */
    @Test
    public void testVerificaFineDopoChiusura() {
        // Input: fine dopo le 18:00, inizio corretto.
        CriteriDisponibilita criteri = criteriConOrario(domani, LocalTime.of(17, 0), LocalTime.of(19, 0));

        ErroriValidazione errori = criteri.verifica();

        // Oracle: errore solo sull'ora di fine.
        assertTrue(haErrore(errori, CriteriDisponibilita.CAMPO_ORA_FINE));
        assertFalse(haErrore(errori, CriteriDisponibilita.CAMPO_ORA_INIZIO));
    }

    /**
     * UTCn.16 - Ora di inizio non intera.
     *
     * Test items: verifica().
     * Input: docente, domani, 09:30-11:00.
     * Oracle: errore sul campo CAMPO_ORA_INIZIO; nessun errore sul campo
     *         CAMPO_ORA_FINE.
     */
    @Test
    public void testVerificaInizioNonIntero() {
        // Input: inizio alla mezz'ora, fine corretta.
        CriteriDisponibilita criteri = criteriConOrario(domani, LocalTime.of(9, 30), LocalTime.of(11, 0));

        ErroriValidazione errori = criteri.verifica();

        // Oracle: errore solo sull'ora di inizio.
        assertTrue(haErrore(errori, CriteriDisponibilita.CAMPO_ORA_INIZIO));
        assertFalse(haErrore(errori, CriteriDisponibilita.CAMPO_ORA_FINE));
    }

    /**
     * UTCn.17 - Ora di fine non intera.
     *
     * Test items: verifica().
     * Input: docente, domani, 09:00-10:30.
     * Oracle: errore sul campo CAMPO_ORA_FINE; nessun errore sul campo
     *         CAMPO_ORA_INIZIO.
     */
    @Test
    public void testVerificaFineNonIntera() {
        // Input: fine alla mezz'ora, inizio corretto.
        CriteriDisponibilita criteri = criteriConOrario(domani, LocalTime.of(9, 0), LocalTime.of(10, 30));

        ErroriValidazione errori = criteri.verifica();

        // Oracle: errore solo sull'ora di fine.
        assertTrue(haErrore(errori, CriteriDisponibilita.CAMPO_ORA_FINE));
        assertFalse(haErrore(errori, CriteriDisponibilita.CAMPO_ORA_INIZIO));
    }

    /**
     * UTCn.18 - Ora di fine uguale all'ora di inizio (durata nulla).
     *
     * Test items: verifica().
     * Input: docente, domani, 11:00-11:00.
     * Oracle: errore sul campo CAMPO_ORA_FINE (non successiva all'inizio);
     *         nessun errore sul campo CAMPO_ORA_INIZIO.
     */
    @Test
    public void testVerificaDurataNulla() {
        // Input: orari corretti singolarmente ma uguali tra loro.
        CriteriDisponibilita criteri = criteriConOrario(domani, LocalTime.of(11, 0), LocalTime.of(11, 0));

        ErroriValidazione errori = criteri.verifica();

        // Oracle: errore sull'ora di fine, che non segue l'inizio.
        assertTrue(haErrore(errori, CriteriDisponibilita.CAMPO_ORA_FINE));
        assertFalse(haErrore(errori, CriteriDisponibilita.CAMPO_ORA_INIZIO));
    }

    /**
     * UTCn.19 - Ora di fine precedente all'ora di inizio (intervallo invertito).
     *
     * Test items: verifica().
     * Input: docente, domani, 11:00-09:00.
     * Oracle: errore sul campo CAMPO_ORA_FINE (non successiva all'inizio);
     *         nessun errore sul campo CAMPO_ORA_INIZIO.
     */
    @Test
    public void testVerificaOrarioInvertito() {
        // Input: orari corretti singolarmente ma in ordine inverso.
        CriteriDisponibilita criteri = criteriConOrario(domani, LocalTime.of(11, 0), LocalTime.of(9, 0));

        ErroriValidazione errori = criteri.verifica();

        // Oracle: errore sull'ora di fine, che non segue l'inizio.
        assertTrue(haErrore(errori, CriteriDisponibilita.CAMPO_ORA_FINE));
        assertFalse(haErrore(errori, CriteriDisponibilita.CAMPO_ORA_INIZIO));
    }

    /**
     * UTCn.20 - Entrambi gli orari fuori dall'orario di apertura.
     *
     * Test items: verifica().
     * Input: docente, domani, 07:00-19:00.
     * Oracle: errori su entrambi i campi CAMPO_ORA_INIZIO e CAMPO_ORA_FINE.
     */
    @Test
    public void testVerificaEntrambiOrariFuoriApertura() {
        // Input: inizio prima delle 08:00 e fine dopo le 18:00.
        CriteriDisponibilita criteri = criteriConOrario(domani, LocalTime.of(7, 0), LocalTime.of(19, 0));

        ErroriValidazione errori = criteri.verifica();

        // Oracle: errore su entrambi i campi orari.
        assertTrue(haErrore(errori, CriteriDisponibilita.CAMPO_ORA_INIZIO));
        assertTrue(haErrore(errori, CriteriDisponibilita.CAMPO_ORA_FINE));
    }

    // ------------------------------------------------------------------
    // verifica(): piu' errori e postcondizione
    // ------------------------------------------------------------------

    /**
     * UTCn.21 - Piu' campi non validi: un errore per ciascun campo.
     *
     * Test items: verifica().
     * Input: docente null, data domani, orari assenti, capienza minima 0.
     * Oracle: errori sui campi CAMPO_DOCENTE e CAMPO_CAPIENZA_MINIMA;
     *         nessun errore sui campi CAMPO_DATA, CAMPO_ORA_INIZIO e
     *         CAMPO_ORA_FINE, che sono validi.
     */
    @Test
    public void testVerificaPiuCampiNonValidi() {
        // Input: due campi non validi (docente e capienza), gli altri validi.
        CriteriDisponibilita criteri = new CriteriDisponibilita(null, domani, null, null, 0);

        ErroriValidazione errori = criteri.verifica();

        // Oracle: errori solo sui due campi non validi.
        assertTrue(haErrore(errori, CriteriDisponibilita.CAMPO_DOCENTE));
        assertTrue(haErrore(errori, CriteriDisponibilita.CAMPO_CAPIENZA_MINIMA));
        assertFalse(haErrore(errori, CriteriDisponibilita.CAMPO_DATA));
        assertFalse(haErrore(errori, CriteriDisponibilita.CAMPO_ORA_INIZIO));
        assertFalse(haErrore(errori, CriteriDisponibilita.CAMPO_ORA_FINE));
    }

    /**
     * UTCn.22 - verifica() non modifica i criteri.
     *
     * Test items: verifica(), getter.
     * Input: criteri con valori sia validi sia non validi (data ieri,
     *        orario 11:00-09:00, capienza 0); si invoca verifica().
     * Oracle: dopo la chiamata ogni getter restituisce lo stesso valore
     *         ricevuto dal costruttore.
     */
    @Test
    public void testVerificaNonModificaCriteri() {
        // Input: criteri con piu' valori non validi, poi chiamata a verifica().
        LocalTime inizio = LocalTime.of(11, 0);
        LocalTime fine = LocalTime.of(9, 0);
        Integer capienza = 0;
        CriteriDisponibilita criteri = new CriteriDisponibilita(docente, ieri, inizio, fine, capienza);

        criteri.verifica();

        // Oracle: i criteri sono rimasti quelli ricevuti dal costruttore.
        assertTrue(criteri.getDocente() == docente);
        assertEquals(ieri, criteri.getData());
        assertEquals(inizio, criteri.getOraInizio());
        assertEquals(fine, criteri.getOraFine());
        assertEquals(capienza, criteri.getCapienzaMinima());
    }
}
