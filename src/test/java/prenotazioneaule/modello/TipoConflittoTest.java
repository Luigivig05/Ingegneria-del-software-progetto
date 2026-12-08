/**
 * @file TipoConflittoTest.java
 * @brief Test di unita' dell'enumerazione TipoConflitto.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 08/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica l'insieme delle cause di conflitto previste dai requisiti (FI3.4a, FI3.4b).
 *
 * L'enumerazione non contiene logica: il test controlla che le cause siano esattamente
 * quelle richieste, cosi' un'aggiunta o una rimozione non prevista viene segnalata subito.
 */
public class TipoConflittoTest {

    /** Le cause di conflitto sono esattamente due: aula occupata e docente impegnato. */
    @Test
    public void testNumeroDiCause() {
        assertEquals(2, TipoConflitto.values().length);
    }

    @Test
    public void testCausaAulaOccupata() {
        assertEquals(TipoConflitto.AULA_OCCUPATA, TipoConflitto.valueOf("AULA_OCCUPATA"));
    }

    @Test
    public void testCausaDocenteImpegnato() {
        assertEquals(TipoConflitto.DOCENTE_IMPEGNATO, TipoConflitto.valueOf("DOCENTE_IMPEGNATO"));
    }

    /** Condizione speciale: un nome non previsto non corrisponde ad alcuna causa. */
    @Test
    public void testCausaInesistente() {
        assertThrows(IllegalArgumentException.class, () -> TipoConflitto.valueOf("AULA_LIBERA"));
    }
}