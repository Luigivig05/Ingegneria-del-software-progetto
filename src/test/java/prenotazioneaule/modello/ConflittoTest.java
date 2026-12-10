/**
 * @file ConflittoTest.java
 * @brief Test di unita' della classe Conflitto.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 09/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica l'interfaccia pubblica di Conflitto (FI3.2d, FI3.4d, FI3.4e).
 *
 * Copre l'inizializzazione e l'accesso in sola lettura a data, tipologia di conflitto
 * (aula occupata e docente impegnato) e prenotazione esistente che ha generato la sovrapposizione.
 */
public class ConflittoTest {

    private LocalDate data;
    private Prenotazione prenotazioneEsistente;

    @BeforeEach
    public void setUp() {
        data = LocalDate.of(2026, 12, 16);
        Aula aula = new Aula("F1", "Aula F1", "Edificio F3", 0, 180);
        Docente docente = new Docente("mrossi@unisa.it", "Mario", "Rossi");
        FasciaOraria fascia = new FasciaOraria(data, LocalTime.of(10, 0), LocalTime.of(12, 0));
        prenotazioneEsistente = new Prenotazione("PREN-010", aula, docente,
                TipoAttivita.LEZIONE, "Analisi Matematica I", fascia, null);
    }

    // =====================================================================
    // Costruttore e metodi di accesso
    // =====================================================================

    @Test
    public void testConflittoAulaOccupata() {
        Conflitto conflitto = new Conflitto(data, TipoConflitto.AULA_OCCUPATA, prenotazioneEsistente);

        assertEquals(data, conflitto.getData());
        assertEquals(TipoConflitto.AULA_OCCUPATA, conflitto.getTipo());
        assertSame(prenotazioneEsistente, conflitto.getPrenotazione());
    }

    @Test
    public void testConflittoDocenteImpegnato() {
        Conflitto conflitto = new Conflitto(data, TipoConflitto.DOCENTE_IMPEGNATO, prenotazioneEsistente);

        assertEquals(data, conflitto.getData());
        assertEquals(TipoConflitto.DOCENTE_IMPEGNATO, conflitto.getTipo());
        assertSame(prenotazioneEsistente, conflitto.getPrenotazione());
    }
}