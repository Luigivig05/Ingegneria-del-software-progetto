/**
 * @file StatoSlotTest.java
 * @brief Test di unita' dell'enumerazione StatoSlot.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 08/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica gli stati possibili di uno slot del Diario Settimanale (IU2.2a, FI3.2d).
 *
 * L'enumerazione non contiene logica: il test controlla che gli stati siano esattamente i quattro
 * previsti e che ogni causa di conflitto abbia lo stato dello slot corrispondente.
 */
public class StatoSlotTest {

    /** Gli stati sono quattro e mutuamente esclusivi: libero, aula occupata, docente impegnato, non prenotabile. */
    @Test
    public void testNumeroDiStati() {
        assertEquals(4, StatoSlot.values().length);
    }

    @Test
    public void testStatiPrevisti() {
        assertEquals(StatoSlot.LIBERO, StatoSlot.valueOf("LIBERO"));
        assertEquals(StatoSlot.AULA_OCCUPATA, StatoSlot.valueOf("AULA_OCCUPATA"));
        assertEquals(StatoSlot.DOCENTE_IMPEGNATO, StatoSlot.valueOf("DOCENTE_IMPEGNATO"));
        assertEquals(StatoSlot.NON_PRENOTABILE, StatoSlot.valueOf("NON_PRENOTABILE"));
    }

    /**
     * Ogni causa di conflitto deve avere uno stato dello slot con lo stesso nome: una cella occupata
     * nel diario deve poter mostrare il motivo (aula occupata o docente impegnato).
     */
    @Test
    public void testOgniCausaDiConflittoHaUnoStatoCorrispondente() {
        for (TipoConflitto causa : TipoConflitto.values()) {
            assertEquals(causa.name(), StatoSlot.valueOf(causa.name()).name());
        }
    }

    /** Condizione speciale: un nome non previsto non corrisponde ad alcuno stato. */
    @Test
    public void testStatoInesistente() {
        assertThrows(IllegalArgumentException.class, () -> StatoSlot.valueOf("OCCUPATO"));
    }
}