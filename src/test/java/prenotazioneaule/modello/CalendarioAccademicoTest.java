/**
 * @file CalendarioAccademicoTest.java
 * @brief Test di unita' della classe CalendarioAccademico.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 08/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica l'interfaccia pubblica di CalendarioAccademico.
 *
 * Copre le tre cause di giorno non didattico (domenica, festivita', sospensione didattica),
 * i giorni ai margini di un periodo di sospensione (valori limite), il calendario vuoto
 * e l'indipendenza del calendario dall'insieme passato al costruttore (copia difensiva).
 */
public class CalendarioAccademicoTest {

    // Settimana di riferimento: lunedi' 14/12/2026 - domenica 20/12/2026.
    private static final LocalDate LUNEDI = LocalDate.of(2026, 12, 14);
    private static final LocalDate SABATO = LocalDate.of(2026, 12, 19);
    private static final LocalDate DOMENICA = LocalDate.of(2026, 12, 20);
    private static final LocalDate NATALE = LocalDate.of(2026, 12, 25);              // venerdi'
    private static final LocalDate INIZIO_SOSPENSIONE = LocalDate.of(2026, 12, 28);  // lunedi'
    private static final LocalDate FINE_SOSPENSIONE = LocalDate.of(2026, 12, 30);    // mercoledi'

    private CalendarioAccademico calendario; // Calendario con Natale e una sospensione 28-30/12.

    @BeforeEach
    public void setUp() {
        Set<LocalDate> giorni = new HashSet<>();
        giorni.add(NATALE);
        for (LocalDate d = INIZIO_SOSPENSIONE; !d.isAfter(FINE_SOSPENSIONE); d = d.plusDays(1)) {
            giorni.add(d);
        }
        calendario = new CalendarioAccademico(giorni);
    }

    /** Verifica che le date costanti del test cadano davvero nei giorni dichiarati. */
    @Test
    public void testDateDiRiferimentoCoerenti() {
        assertEquals(DayOfWeek.MONDAY, LUNEDI.getDayOfWeek());
        assertEquals(DayOfWeek.SATURDAY, SABATO.getDayOfWeek());
        assertEquals(DayOfWeek.SUNDAY, DOMENICA.getDayOfWeek());
    }

    // =====================================================================
    // Giorni didattici
    // =====================================================================

    @Test
    public void testGiornoFerialeDidattico() {
        assertFalse(calendario.isNonDidattico(LUNEDI));
    }

    /** Il sabato non e' escluso: solo la domenica e' festiva per regola fissa. */
    @Test
    public void testSabatoDidattico() {
        assertFalse(calendario.isNonDidattico(SABATO));
    }

    // =====================================================================
    // Domenica: sempre non didattica
    // =====================================================================

    @Test
    public void testDomenicaNonDidattica() {
        assertTrue(calendario.isNonDidattico(DOMENICA));
    }

    /** La regola della domenica vale anche per anni non presenti nell'insieme. */
    @Test
    public void testDomenicaDiUnAltroAnnoNonDidattica() {
        assertTrue(calendario.isNonDidattico(LocalDate.of(2030, 6, 2)));
    }

    /** Condizione speciale: anche con un calendario vuoto la domenica resta esclusa. */
    @Test
    public void testDomenicaNonDidatticaConCalendarioVuoto() {
        CalendarioAccademico vuoto = new CalendarioAccademico(new HashSet<LocalDate>());
        assertTrue(vuoto.isNonDidattico(DOMENICA));
    }

    @Test
    public void testCalendarioVuotoFerialeDidattico() {
        CalendarioAccademico vuoto = new CalendarioAccademico(new HashSet<LocalDate>());
        assertFalse(vuoto.isNonDidattico(NATALE));
    }

    // =====================================================================
    // Festivita' e periodi di sospensione (valori limite)
    // =====================================================================

    @Test
    public void testFestivitaInFerialeNonDidattica() {
        assertTrue(calendario.isNonDidattico(NATALE));
    }

    @Test
    public void testGiornoDopoFestivitaDidattico() {
        assertFalse(calendario.isNonDidattico(NATALE.plusDays(1)));
    }

    /** Valore limite: primo giorno del periodo di sospensione. */
    @Test
    public void testPrimoGiornoSospensione() {
        assertTrue(calendario.isNonDidattico(INIZIO_SOSPENSIONE));
    }

    /** Valore limite: ultimo giorno del periodo di sospensione. */
    @Test
    public void testUltimoGiornoSospensione() {
        assertTrue(calendario.isNonDidattico(FINE_SOSPENSIONE));
    }

    /** Valore limite: giorno immediatamente successivo alla sospensione. */
    @Test
    public void testGiornoDopoSospensioneDidattico() {
        assertFalse(calendario.isNonDidattico(FINE_SOSPENSIONE.plusDays(1)));
    }

    /** Valore limite: stessa data del giorno festivo ma in un altro anno (le festivita' non si ripetono da sole). */
    @Test
    public void testStessaDataAnnoDiversoDidattica() {
        assertFalse(calendario.isNonDidattico(LocalDate.of(2027, 12, 28)));
    }

    // =====================================================================
    // Incapsulamento
    // =====================================================================

    /** Modificare l'insieme dopo la costruzione non deve alterare il calendario (copia difensiva). */
    @Test
    public void testModificaInsiemeEsternoNonAlteraIlCalendario() {
        Set<LocalDate> giorni = new HashSet<>();
        giorni.add(NATALE);
        CalendarioAccademico cal = new CalendarioAccademico(giorni);

        giorni.remove(NATALE);
        giorni.add(LUNEDI);

        assertTrue(cal.isNonDidattico(NATALE));
        assertFalse(cal.isNonDidattico(LUNEDI));
    }

    @Test
    public void testIsNonDidatticoNonModificaLoStato() {
        calendario.isNonDidattico(NATALE);
        calendario.isNonDidattico(LUNEDI);
        assertTrue(calendario.isNonDidattico(NATALE));
        assertFalse(calendario.isNonDidattico(LUNEDI));
    }
}