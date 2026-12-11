/**
 * @file TipoEventoNotificaTest.java
 * @brief Test di unita' dell'enumerazione TipoEventoNotifica.
 *
 * Verifica che l'enumerazione definisca tutte e sole le tipologie di evento
 * previste per l'invio delle notifiche e-mail ai docenti (UC17) e che il
 * recupero per nome tramite valueOf() funzioni correttamente.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 11/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author sere
 */

/**
 * @brief Test JUnit 5 per TipoEventoNotifica.
 *
 * @see TipoEventoNotifica
 * @see EventoNotifiche
 * @see GeneratoreNotifiche
 */
public class TipoEventoNotificaTest {
    
    /**
     * @brief Verifica che values() restituisca tutte e 7 le tipologie di evento nell'ordine previsto (UC17).
     */
    @Test
    public void testValues() {
        // Esecuzione: recuperiamo l'array completo delle costanti dell'enumerazione
        TipoEventoNotifica[] valori = TipoEventoNotifica.values();

        // Verifica: devono essere presenti esattamente le 7 costanti previste dal design
        TipoEventoNotifica[] attesi = {
            TipoEventoNotifica.REGISTRAZIONE_DOCENTE,
            TipoEventoNotifica.NUOVA_PRENOTAZIONE,
            TipoEventoNotifica.MODIFICA_PRENOTAZIONE,
            TipoEventoNotifica.CANCELLAZIONE_PRENOTAZIONE,
            TipoEventoNotifica.SERIE_RICORRENTE,
            TipoEventoNotifica.RIDUZIONE_CAPIENZA,
            TipoEventoNotifica.CANCELLAZIONE_AULA
        };

        assertEquals(7, valori.length, "TipoEventoNotifica deve contenere esattamente 7 tipologie di evento");
        assertArrayEquals(attesi, valori, "Le costanti restituite da values() devono corrispondere a quelle previste dal design");
    }

    /**
     * @brief Verifica che valueOf() recuperi la costante corrispondente al nome e rifiute nomi inesistenti.
     */
    @Test
    public void testValueOf() {
        // Esecuzione e verifica: ogni nome valido deve restituire la costante corrispondente
        assertEquals(TipoEventoNotifica.REGISTRAZIONE_DOCENTE, TipoEventoNotifica.valueOf("REGISTRAZIONE_DOCENTE"));
        assertEquals(TipoEventoNotifica.NUOVA_PRENOTAZIONE, TipoEventoNotifica.valueOf("NUOVA_PRENOTAZIONE"));
        assertEquals(TipoEventoNotifica.MODIFICA_PRENOTAZIONE, TipoEventoNotifica.valueOf("MODIFICA_PRENOTAZIONE"));
        assertEquals(TipoEventoNotifica.CANCELLAZIONE_PRENOTAZIONE, TipoEventoNotifica.valueOf("CANCELLAZIONE_PRENOTAZIONE"));
        assertEquals(TipoEventoNotifica.SERIE_RICORRENTE, TipoEventoNotifica.valueOf("SERIE_RICORRENTE"));
        assertEquals(TipoEventoNotifica.RIDUZIONE_CAPIENZA, TipoEventoNotifica.valueOf("RIDUZIONE_CAPIENZA"));
        assertEquals(TipoEventoNotifica.CANCELLAZIONE_AULA, TipoEventoNotifica.valueOf("CANCELLAZIONE_AULA"));

        // Verifica caso limite: un nome non valido deve sollevare IllegalArgumentException
        assertThrows(IllegalArgumentException.class,
                () -> TipoEventoNotifica.valueOf("EVENTO_INESISTENTE"),
                "valueOf() deve sollevare IllegalArgumentException per un nome non presente nell'enum");
    }
    
}
