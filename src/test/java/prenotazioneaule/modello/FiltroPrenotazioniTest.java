/**
 * @file FiltroPrenotazioniTest.java
 * @brief Test di unita' della classe FiltroPrenotazioni.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 11/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Casi di test per la classe FiltroPrenotazioni (FI5.1a-FI5.2i).
 *
 * Verifica la rilevazione del filtro vuoto (isVuoto), la validazione della coerenza
 * dell'intervallo orario (verifica) e il filtraggio delle prenotazioni per singolo
 * criterio (aula, docente, data, oraDa, oraA, tipo) e in congiunzione logica AND,
 * inclusi i casi di oggetti copiati e l'invarianza dello stato.
 */
public class FiltroPrenotazioniTest {
    private static final LocalDate DATA_1 = LocalDate.of(2026, 12, 15);
    private static final LocalDate DATA_2 = LocalDate.of(2026, 12, 16);

    private Aula aulaP3;
    private Aula aulaF1;
    private Docente docenteRossi;
    private Docente docenteBianchi;
    private Prenotazione prenLezione; // Aula P3, Rossi, 15/12/2026, 09:00-11:00, LEZIONE
    private Prenotazione prenEsame;   // Aula F1, Bianchi, 16/12/2026, 14:00-16:00, ESAME
    
    @BeforeEach
    public void setUp() {
        aulaP3 = new Aula("P3", "Aula P3", "Edificio E", 1, 120);
        aulaF1 = new Aula("F1", "Aula F1", "Edificio F3", 0, 180);
        docenteRossi = new Docente("mrossi@unisa.it", "Mario", "Rossi");
        docenteBianchi = new Docente("lbianchi@unisa.it", "Laura", "Bianchi");

        FasciaOraria fascia1 = new FasciaOraria(DATA_1, LocalTime.of(9, 0), LocalTime.of(11, 0));
        FasciaOraria fascia2 = new FasciaOraria(DATA_2, LocalTime.of(14, 0), LocalTime.of(16, 0));

        prenLezione = new Prenotazione("PREN-001", aulaP3, docenteRossi,
                TipoAttivita.LEZIONE, "Ingegneria del Software", fascia1, null);
        prenEsame = new Prenotazione("PREN-002", aulaF1, docenteBianchi,
                TipoAttivita.ESAME, "Appello Programmazione", fascia2, null);
    }

    // -----------------------------------------------------------------
    //          isVuoto (FI5.1a)
    // -----------------------------------------------------------------

    @Test
    public void testIsVuotoConTuttiICriteriNull() {
        FiltroPrenotazioni filtro = new FiltroPrenotazioni(null, null, null, null, null, null);
        assertTrue(filtro.isVuoto());
    }

    // Basta che un solo criterio sia valorizzato perchè il filtro non sia vuoto. 
    @Test
    public void testIsVuotoFalseSeAlmenoUnCriterioAttivo() {
        assertFalse(new FiltroPrenotazioni(aulaP3, null, null, null, null, null).isVuoto());
        assertFalse(new FiltroPrenotazioni(null, docenteRossi, null, null, null, null).isVuoto());
        assertFalse(new FiltroPrenotazioni(null, null, DATA_1, null, null, null).isVuoto());
        assertFalse(new FiltroPrenotazioni(null, null, null, LocalTime.of(9, 0), null, null).isVuoto());
        assertFalse(new FiltroPrenotazioni(null, null, null, null, LocalTime.of(12, 0), null).isVuoto());
        assertFalse(new FiltroPrenotazioni(null, null, null, null, null, TipoAttivita.LEZIONE).isVuoto());
    }

    // -----------------------------------------------------------------
    //          verifica: coerenza intervallo orario (FI5.2e)
    // -----------------------------------------------------------------

    @Test
    public void testVerificaIntervalloOrarioValido() {
        FiltroPrenotazioni filtro = new FiltroPrenotazioni(
                null, null, null, LocalTime.of(9, 0), LocalTime.of(12, 0), null);
        assertTrue(filtro.verifica().isVuoto());
    }

    // Con un solo estremo orario valorizzato (o entrambi null) non viene segnalato errore. 
    @Test
    public void testVerificaSoloUnEstremoOrarioValorizzato() {
        FiltroPrenotazioni soloDa = new FiltroPrenotazioni(
                null, null, null, LocalTime.of(9, 0), null, null);
        FiltroPrenotazioni soloA = new FiltroPrenotazioni(
                null, null, null, null, LocalTime.of(12, 0), null);

        assertTrue(soloDa.verifica().isVuoto());
        assertTrue(soloA.verifica().isVuoto());
    }

    /** Valore limite--> oraDa uguale a oraA non e' valido (oraDa deve essere strettamente precedente). */
    @Test
    public void testVerificaOraDaUgualeOraA() {
        FiltroPrenotazioni filtro = new FiltroPrenotazioni(
                null, null, null, LocalTime.of(10, 0), LocalTime.of(10, 0), null);
        ErroriValidazione errori = filtro.verifica();

        assertFalse(errori.isVuoto());
        assertNotNull(errori.getMessaggio(FiltroPrenotazioni.CAMPO_ORARIO));
    }

    @Test
    public void testVerificaOraDaSuccessivaAOraA() {
        FiltroPrenotazioni filtro = new FiltroPrenotazioni(
                null, null, null, LocalTime.of(15, 0), LocalTime.of(10, 0), null);
        ErroriValidazione errori = filtro.verifica();

        assertFalse(errori.isVuoto());
        assertNotNull(errori.getMessaggio(FiltroPrenotazioni.CAMPO_ORARIO));
    }

    // -----------------------------------------------------------------
    //          soddisfattoDa: singolo criterio (FI5.2a-FI5.2i)
    // -----------------------------------------------------------------

    @Test
    public void testNessunFiltroAttivo() {
        FiltroPrenotazioni filtro = new FiltroPrenotazioni(null, null, null, null, null, null);

        assertTrue(filtro.soddisfattoDa(prenLezione));
        assertTrue(filtro.soddisfattoDa(prenEsame));
    }

    // Il filtro per aula riconosce l'aula per codice (anche su copie o maiuscole/minuscole diverse). 
    @Test
    public void testFiltroPerAula() {
        Aula copiaAulaP3 = new Aula("p3", "Aula P3", "Edificio E", 1, 120);
        FiltroPrenotazioni filtro = new FiltroPrenotazioni(copiaAulaP3, null, null, null, null, null);

        assertTrue(filtro.soddisfattoDa(prenLezione));
        assertFalse(filtro.soddisfattoDa(prenEsame));
    }

    // Il filtro per docente riconosce il docente per e-mail (anche su copie o maiuscole/minuscole diverse). 
    @Test
    public void testFiltroPerDocente() {
        Docente copiaRossi = new Docente("MROSSI@UNISA.IT", "Mario", "Rossi");
        FiltroPrenotazioni filtro = new FiltroPrenotazioni(null, copiaRossi, null, null, null, null);

        assertTrue(filtro.soddisfattoDa(prenLezione));
        assertFalse(filtro.soddisfattoDa(prenEsame));
    }

    @Test
    public void testFiltroPerData() {
        FiltroPrenotazioni filtro = new FiltroPrenotazioni(null, null, DATA_1, null, null, null);

        assertTrue(filtro.soddisfattoDa(prenLezione));
        assertFalse(filtro.soddisfattoDa(prenEsame));
    }

    // Valore limite--> accetta una prenotazione con inizio e fine identici all'intervallo cercato.
    @Test
    public void testFiltroIntervalloOrarioCoincidente() {
        FiltroPrenotazioni filtro = new FiltroPrenotazioni(
                null, null, null, LocalTime.of(9, 0), LocalTime.of(11, 0), null);

        assertTrue(filtro.soddisfattoDa(prenLezione));
        assertFalse(filtro.soddisfattoDa(prenEsame));
    }

    // FI5.2d: una prenotazione 09:00-11:00 si sovrappone in parte al filtro 10:00-12:00, quindi viene selezionata.
    @Test
    public void testFiltroIntervalloOrarioSovrapposizioneParziale() {
        FiltroPrenotazioni filtro = new FiltroPrenotazioni(
                null, null, null, LocalTime.of(10, 0), LocalTime.of(12, 0), null);

        assertTrue(filtro.soddisfattoDa(prenLezione));
        assertFalse(filtro.soddisfattoDa(prenEsame));
    }

    // FI5.2d: un filtro 09:00-10:00 tutto interno alla prenotazione 09:00-11:00 la seleziona.
    @Test
    public void testFiltroIntervalloOrarioInternoAllaPrenotazione() {
        FiltroPrenotazioni filtro = new FiltroPrenotazioni(
                null, null, null, LocalTime.of(9, 0), LocalTime.of(10, 0), null);

        assertTrue(filtro.soddisfattoDa(prenLezione));
    }

    // Valore limite--> le fasce consecutive non si sovrappongono: 09:00-11:00 è esclusa dai filtri 11:00-13:00 e 08:00-09:00.
    @Test
    public void testFiltroIntervalloOrarioFasceConsecutive() {
        FiltroPrenotazioni dopo = new FiltroPrenotazioni(
                null, null, null, LocalTime.of(11, 0), LocalTime.of(13, 0), null);
        FiltroPrenotazioni prima = new FiltroPrenotazioni(
                null, null, null, LocalTime.of(8, 0), LocalTime.of(9, 0), null);

        assertFalse(dopo.soddisfattoDa(prenLezione));
        assertFalse(prima.soddisfattoDa(prenLezione));
    }

    @Test
    public void testFiltroPerTipoAttivita() {
        FiltroPrenotazioni filtro = new FiltroPrenotazioni(
                null, null, null, null, null, TipoAttivita.ESAME);

        assertFalse(filtro.soddisfattoDa(prenLezione));
        assertTrue(filtro.soddisfattoDa(prenEsame));
    }

    // -----------------------------------------------------------------
    //          Filtri combinati e invarianza dello stato
    // -----------------------------------------------------------------

    @Test
    public void testCombinazioneCriteriTuttiSoddisfatti() {
        FiltroPrenotazioni filtro = new FiltroPrenotazioni(
                aulaP3, docenteRossi, DATA_1, LocalTime.of(8, 0), LocalTime.of(12, 0), TipoAttivita.LEZIONE);

        assertTrue(filtro.soddisfattoDa(prenLezione));
        assertFalse(filtro.soddisfattoDa(prenEsame));
    }

    // Basta che uno solo dei criteri attivi non sia soddisfatto per escludere la prenotazione. 
    @Test
    public void testCombinazioneCriteriUnoNonSoddisfatto() {
        FiltroPrenotazioni tipoDiverso = new FiltroPrenotazioni(
                aulaP3, docenteRossi, DATA_1, LocalTime.of(8, 0), LocalTime.of(12, 0), TipoAttivita.SEMINARIO);

        assertFalse(tipoDiverso.soddisfattoDa(prenLezione));
    }

    // Verifica la postcondizione: verifica(), isVuoto() e soddisfattoDa() non alterano lo stato. 
    @Test
    public void testMetodiNonModificanoLoStato() {
        FiltroPrenotazioni filtro = new FiltroPrenotazioni(
                aulaP3, docenteRossi, DATA_1, LocalTime.of(9, 0), LocalTime.of(11, 0), TipoAttivita.LEZIONE);

        assertFalse(filtro.isVuoto());
        assertTrue(filtro.verifica().isVuoto());
        assertTrue(filtro.soddisfattoDa(prenLezione));
        assertEquals("PREN-001", prenLezione.getCodice());
        assertEquals(TipoAttivita.LEZIONE, prenLezione.getTipo());
    }
}