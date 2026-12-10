/**
 * @file TipoAttivitaTest.java
 * @brief Test di unita' dell'enumerazione TipoAttivita.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 08/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica le etichette mostrate all'utente per ciascuna tipologia di attivita'.
 *
 * Oltre al valore atteso di ogni etichetta, controlla l'invariante della classe (etichetta non nulla
 * e non vuota) su tutte le costanti, cosi' il test resta valido anche se in futuro se ne aggiungono altre.
 */
public class TipoAttivitaTest {

    @Test
    public void testEtichettaLezione() {
        assertEquals("Lezione", TipoAttivita.LEZIONE.getEtichetta());
    }

    @Test
    public void testEtichettaEsame() {
        assertEquals("Esame", TipoAttivita.ESAME.getEtichetta());
    }

    @Test
    public void testEtichettaSeminario() {
        assertEquals("Seminario", TipoAttivita.SEMINARIO.getEtichetta());
    }

    @Test
    public void testEtichettaAltro() {
        assertEquals("Altro", TipoAttivita.ALTRO.getEtichetta());
    }

    /** Invariante: nessuna costante deve avere un'etichetta nulla o composta solo da spazi. */
    @Test
    public void testOgniCostanteHaEtichettaNonVuota() {
        for (TipoAttivita tipo : TipoAttivita.values()) {
            assertNotNull(tipo.getEtichetta(), tipo.name());
            assertFalse(tipo.getEtichetta().trim().isEmpty(), tipo.name());
        }
    }

    /** Etichette uguali renderebbero indistinguibili due tipologie nei menu a tendina e nei filtri. */
    @Test
    public void testEtichetteTutteDistinte() {
        Set<String> etichette = new HashSet<>();
        for (TipoAttivita tipo : TipoAttivita.values()) {
            assertTrue(etichette.add(tipo.getEtichetta()), "etichetta duplicata: " + tipo.getEtichetta());
        }
    }
}