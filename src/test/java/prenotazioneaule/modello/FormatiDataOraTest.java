/**
 * @file FormatiDataOraTest.java
 * @brief Test di unita' della classe FormatiDataOra.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 08/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica che i pattern di FormatiDataOra producano i formati richiesti dall'interfaccia utente.
 *
 * Non si confronta il testo delle costanti, ma il risultato della formattazione e della lettura:
 * date GG/MM/AAAA con zeri iniziali (IU4.2) e orari HH:mm nel sistema a 24 ore (IU4.3).
 */
public class FormatiDataOraTest {

    private DateTimeFormatter formatoData;
    private DateTimeFormatter formatoOra;

    @BeforeEach
    public void setUp() {
        formatoData = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_DATA);
        formatoOra = DateTimeFormatter.ofPattern(FormatiDataOra.FORMATO_ORA);
    }

    // =====================================================================
    // Date
    // =====================================================================

    @Test
    public void testFormattazioneData() {
        assertEquals("15/12/2026", LocalDate.of(2026, 12, 15).format(formatoData));
    }

    /** Valore limite: giorno e mese di una sola cifra devono avere lo zero iniziale. */
    @Test
    public void testFormattazioneDataConZeriIniziali() {
        assertEquals("05/03/2027", LocalDate.of(2027, 3, 5).format(formatoData));
    }

    @Test
    public void testLetturaData() {
        assertEquals(LocalDate.of(2026, 12, 15), LocalDate.parse("15/12/2026", formatoData));
    }

    /** Scrivere e rileggere una data deve restituire la stessa data (formato coerente nei due sensi). */
    @Test
    public void testDataFormattaERileggi() {
        LocalDate data = LocalDate.of(2027, 1, 1);
        assertEquals(data, LocalDate.parse(data.format(formatoData), formatoData));
    }

    // =====================================================================
    // Orari
    // =====================================================================

    /** Valore limite: ora di apertura. */
    @Test
    public void testFormattazioneOraApertura() {
        assertEquals("08:00", FasciaOraria.ORA_APERTURA.format(formatoOra));
    }

    /** Valore limite: ora di chiusura. */
    @Test
    public void testFormattazioneOraChiusura() {
        assertEquals("18:00", FasciaOraria.ORA_CHIUSURA.format(formatoOra));
    }

    /** Condizione speciale: il pomeriggio deve usare il sistema a 24 ore (14:00 e non 02:00). */
    @Test
    public void testFormattazioneOraSistema24Ore() {
        assertEquals("14:00", LocalTime.of(14, 0).format(formatoOra));
    }

    @Test
    public void testLetturaOra() {
        assertEquals(LocalTime.of(9, 0), LocalTime.parse("09:00", formatoOra));
    }

    @Test
    public void testOraFormattaERileggi() {
        LocalTime ora = LocalTime.of(17, 0);
        assertEquals(ora, LocalTime.parse(ora.format(formatoOra), formatoOra));
    }
}