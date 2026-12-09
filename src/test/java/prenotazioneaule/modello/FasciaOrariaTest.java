/**
 * @file FasciaOrariaTest.java
 * @brief Test di unita' della classe FasciaOraria.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 08/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica l'interfaccia pubblica di FasciaOraria.
 *
 * Lo spazio di input e' coperto con particolare attenzione ai valori limite dell'orario di apertura
 * (08:00 e 18:00, e un minuto oltre ciascun estremo), agli orari non interi (ED3.1) e alle condizioni speciali della sovrapposizione:
 * fasce consecutive, fasce identiche, fasce contenute e fasce in date diverse (FI3.2b, FI3.4a, FI3.4b).
 *
 * Si usano date fisse (non LocalDate.now()) per rendere i test ripetibili.
 */
public class FasciaOrariaTest {

    private static final LocalDate GIORNO = LocalDate.of(2026, 12, 14);
    private static final LocalDate ALTRO_GIORNO = GIORNO.plusDays(1);

    private FasciaOraria riferimento; // Fascia 10:00-12:00 usata come termine di confronto.

    @BeforeEach
    public void setUp() {
        riferimento = fascia(GIORNO, 10, 0, 12, 0);
    }

    /** Crea una fascia oraria in modo compatto, per rendere leggibili i casi di test. */
    private static FasciaOraria fascia(LocalDate data, int hInizio, int mInizio, int hFine, int mFine) {
        return new FasciaOraria(data, LocalTime.of(hInizio, mInizio), LocalTime.of(hFine, mFine));
    }

    // =====================================================================
    // isOrarioValido: classi valide, valori limite e condizioni speciali
    // =====================================================================

    @Test
    public void testIsOrarioValidoFasciaInterna() {
        assertTrue(FasciaOraria.isOrarioValido(LocalTime.of(9, 0), LocalTime.of(11, 0)));
    }

    /** Valore limite: l'intera giornata di apertura e' una fascia ammessa. */
    @Test
    public void testIsOrarioValidoEstremiApertura() {
        assertTrue(FasciaOraria.isOrarioValido(FasciaOraria.ORA_APERTURA, FasciaOraria.ORA_CHIUSURA));
    }

    /** Valore limite: un minuto prima dell'apertura. */
    @Test
    public void testIsOrarioValidoInizioPrimaApertura() {
        assertFalse(FasciaOraria.isOrarioValido(LocalTime.of(7, 59), LocalTime.of(9, 0)));
    }

    /** Valore limite: un minuto dopo la chiusura. */
    @Test
    public void testIsOrarioValidoFineDopoChiusura() {
        assertFalse(FasciaOraria.isOrarioValido(LocalTime.of(17, 0), LocalTime.of(18, 1)));
    }

    /** Valore limite: la durata minima ammessa e' di un solo slot orario. */
    @Test
    public void testIsOrarioValidoDurataMinimaUnOra() {
        assertTrue(FasciaOraria.isOrarioValido(LocalTime.of(10, 0), LocalTime.of(11, 0)));
    }

    /** Condizione speciale: ora di inizio non intera (ED3.1). */
    @Test
    public void testIsOrarioValidoInizioNonIntero() {
        assertFalse(FasciaOraria.isOrarioValido(LocalTime.of(10, 30), LocalTime.of(12, 0)));
    }

    /** Condizione speciale: ora di fine non intera (ED3.1). */
    @Test
    public void testIsOrarioValidoFineNonIntera() {
        assertFalse(FasciaOraria.isOrarioValido(LocalTime.of(10, 0), LocalTime.of(11, 30)));
    }

    /** Valore limite: un solo minuto oltre l'ora intera. */
    @Test
    public void testIsOrarioValidoUnMinutoOltreLOra() {
        assertFalse(FasciaOraria.isOrarioValido(LocalTime.of(10, 1), LocalTime.of(12, 0)));
    }

    /** Condizione speciale: minuti a zero ma secondi diversi da zero (10:00:30 non e' un'ora intera). */
    @Test
    public void testIsOrarioValidoSecondiNonNulli() {
        assertFalse(FasciaOraria.isOrarioValido(LocalTime.of(10, 0, 30), LocalTime.of(12, 0)));
    }

    /** Condizione speciale: fascia di durata nulla. */
    @Test
    public void testIsOrarioValidoInizioUgualeFine() {
        assertFalse(FasciaOraria.isOrarioValido(LocalTime.of(10, 0), LocalTime.of(10, 0)));
    }

    /** Condizione speciale: estremi invertiti. */
    @Test
    public void testIsOrarioValidoInizioDopoFine() {
        assertFalse(FasciaOraria.isOrarioValido(LocalTime.of(12, 0), LocalTime.of(10, 0)));
    }

    /** Condizione speciale: fascia che parte alla chiusura (nessuno spazio residuo). */
    @Test
    public void testIsOrarioValidoInizioAllaChiusura() {
        assertFalse(FasciaOraria.isOrarioValido(FasciaOraria.ORA_CHIUSURA, LocalTime.of(19, 0)));
    }

    @Test
    public void testIsOrarioValidoOraInizioNull() {
        assertFalse(FasciaOraria.isOrarioValido(null, LocalTime.of(10, 0)));
    }

    @Test
    public void testIsOrarioValidoOraFineNull() {
        assertFalse(FasciaOraria.isOrarioValido(LocalTime.of(10, 0), null));
    }

    // =====================================================================
    // Costruttore e metodi di accesso
    // =====================================================================

    @Test
    public void testGetterRestituisconoIValoriDelCostruttore() {
        assertEquals(GIORNO, riferimento.getData());
        assertEquals(LocalTime.of(10, 0), riferimento.getOraInizio());
        assertEquals(LocalTime.of(12, 0), riferimento.getOraFine());
    }

    @Test
    public void testGetInizio() {
        assertEquals(LocalDateTime.of(2026, 12, 14, 10, 0), riferimento.getInizio());
    }

    @Test
    public void testGetFine() {
        assertEquals(LocalDateTime.of(2026, 12, 14, 12, 0), riferimento.getFine());
    }

    // =====================================================================
    // siSovrapponeA: tutte le posizioni reciproche di due intervalli
    // =====================================================================

    @Test
    public void testSovrapposizioneFasceIdentiche() {
        assertTrue(riferimento.siSovrapponeA(fascia(GIORNO, 10, 0, 12, 0)));
    }

    @Test
    public void testSovrapposizioneParzialeASinistra() {
        assertTrue(riferimento.siSovrapponeA(fascia(GIORNO, 9, 0, 11, 0)));
    }

    @Test
    public void testSovrapposizioneParzialeADestra() {
        assertTrue(riferimento.siSovrapponeA(fascia(GIORNO, 11, 0, 13, 0)));
    }

    /** Fascia contenuta che inizia insieme alla fascia di riferimento. */
    @Test
    public void testSovrapposizioneFasciaContenuta() {
        assertTrue(riferimento.siSovrapponeA(fascia(GIORNO, 10, 0, 11, 0)));
    }

    @Test
    public void testSovrapposizioneFasciaContenente() {
        assertTrue(riferimento.siSovrapponeA(fascia(GIORNO, 8, 0, 18, 0)));
    }

    /** Valore limite: un solo slot orario in comune (11:00-12:00) basta per il conflitto. */
    @Test
    public void testSovrapposizioneDiUnSoloSlot() {
        assertTrue(riferimento.siSovrapponeA(fascia(GIORNO, 11, 0, 12, 0)));
    }

    /** Condizione speciale: fascia consecutiva successiva (fine dell'una = inizio dell'altra). */
    @Test
    public void testNessunaSovrapposizioneFasciaConsecutivaDopo() {
        assertFalse(riferimento.siSovrapponeA(fascia(GIORNO, 12, 0, 14, 0)));
    }

    /** Condizione speciale: fascia consecutiva precedente. */
    @Test
    public void testNessunaSovrapposizioneFasciaConsecutivaPrima() {
        assertFalse(riferimento.siSovrapponeA(fascia(GIORNO, 8, 0, 10, 0)));
    }

    @Test
    public void testNessunaSovrapposizioneFasceDisgiunte() {
        assertFalse(riferimento.siSovrapponeA(fascia(GIORNO, 14, 0, 16, 0)));
    }

    /** Condizione speciale: stesso orario ma data diversa. */
    @Test
    public void testNessunaSovrapposizioneDataDiversa() {
        assertFalse(riferimento.siSovrapponeA(fascia(ALTRO_GIORNO, 10, 0, 12, 0)));
    }

    /** La relazione di sovrapposizione deve essere simmetrica. */
    @Test
    public void testSovrapposizioneSimmetrica() {
        FasciaOraria parziale = fascia(GIORNO, 11, 0, 13, 0);
        FasciaOraria consecutiva = fascia(GIORNO, 12, 0, 14, 0);
        assertEquals(riferimento.siSovrapponeA(parziale), parziale.siSovrapponeA(riferimento));
        assertEquals(riferimento.siSovrapponeA(consecutiva), consecutiva.siSovrapponeA(riferimento));
    }

    // =====================================================================
    // conData: traslazione immutabile usata per le serie ricorrenti
    // =====================================================================

    @Test
    public void testConDataMantieneOrariECambiaData() {
        LocalDate settimanaDopo = GIORNO.plusDays(SerieRicorrente.CADENZA_GIORNI);
        FasciaOraria traslata = riferimento.conData(settimanaDopo);
        assertEquals(settimanaDopo, traslata.getData());
        assertEquals(riferimento.getOraInizio(), traslata.getOraInizio());
        assertEquals(riferimento.getOraFine(), traslata.getOraFine());
    }

    @Test
    public void testConDataNonModificaLaFasciaOriginale() {
        riferimento.conData(ALTRO_GIORNO);
        assertEquals(GIORNO, riferimento.getData());
    }

    @Test
    public void testConDataRestituisceNuovaIstanza() {
        assertNotSame(riferimento, riferimento.conData(GIORNO));
    }

    // =====================================================================
    // equals / hashCode
    // =====================================================================

    @Test
    public void testEqualsStessiValori() {
        FasciaOraria uguale = fascia(GIORNO, 10, 0, 12, 0);
        assertEquals(riferimento, uguale);
        assertEquals(riferimento.hashCode(), uguale.hashCode());
    }

    @Test
    public void testEqualsRiflessivo() {
        assertEquals(riferimento, riferimento);
    }

    @Test
    public void testEqualsDataDiversa() {
        assertNotEquals(riferimento, fascia(ALTRO_GIORNO, 10, 0, 12, 0));
    }

    @Test
    public void testEqualsOraInizioDiversa() {
        assertNotEquals(riferimento, fascia(GIORNO, 9, 0, 12, 0));
    }

    @Test
    public void testEqualsOraFineDiversa() {
        assertNotEquals(riferimento, fascia(GIORNO, 10, 0, 13, 0));
    }

    @Test
    public void testEqualsConNull() {
        assertFalse(riferimento.equals(null));
    }

    @Test
    public void testEqualsConTipoDiverso() {
        assertFalse(riferimento.equals("10:00-12:00"));
    }
}