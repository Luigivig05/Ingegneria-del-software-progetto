/**
 * @file PrenotazioneTest.java
 * @brief Test di unita' della classe Prenotazione.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 09/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica l'interfaccia pubblica di Prenotazione (ED3.1, FI3.2a, FI5.1a).
 *
 * Copre la creazione singola e ricorrente, i valori limite temporali di isFutura e isConclusa
 * (istante di inizio, istante intermedio, istante di fine), l'aggiornamento dei campi modificabili
 * con invariabilita' di codice, aula, docente e serie, l'ordinamento cronologico e la serializzazione.
 */
public class PrenotazioneTest {

    private static final LocalDate DATA = LocalDate.of(2026, 12, 15);
    private static final LocalDateTime INIZIO = LocalDateTime.of(DATA, LocalTime.of(9, 0));
    private static final LocalDateTime FINE = LocalDateTime.of(DATA, LocalTime.of(11, 0));

    private Aula aula;
    private Docente docente;
    private FasciaOraria fascia;
    private SerieRicorrente serie;
    private Prenotazione singola;
    private Prenotazione ricorrente;

    @BeforeEach
    public void setUp() {
        aula = new Aula("P3", "Aula P3", "Edificio E", 1, 120);
        docente = new Docente("mrossi@unisa.it", "Mario", "Rossi");
        fascia = new FasciaOraria(DATA, LocalTime.of(9, 0), LocalTime.of(11, 0));
        serie = new SerieRicorrente("SER-01", DATA, DATA.plusWeeks(4));

        singola = new Prenotazione("PREN-001", aula, docente, TipoAttivita.LEZIONE,
                "Ingegneria del Software", fascia, null);
        ricorrente = new Prenotazione("PREN-002", aula, docente, TipoAttivita.LEZIONE,
                "Ingegneria del Software", fascia, serie);
    }

    // =====================================================================
    // Costruttore, getter e isRicorrente
    // =====================================================================

    @Test
    public void testGetterPrenotazioneSingola() {
        assertEquals("PREN-001", singola.getCodice());
        assertEquals(aula, singola.getAula());
        assertEquals(docente, singola.getDocente());
        assertEquals(TipoAttivita.LEZIONE, singola.getTipo());
        assertEquals("Ingegneria del Software", singola.getDenominazione());
        assertEquals(fascia, singola.getFascia());
        assertNull(singola.getSerie());
        assertFalse(singola.isRicorrente());
    }

    @Test
    public void testPrenotazioneRicorrente() {
        assertEquals(serie, ricorrente.getSerie());
        assertTrue(ricorrente.isRicorrente());
    }

    // =====================================================================
    // isFutura e isConclusa (valori limite sugli estremi della fascia)
    // =====================================================================

    @Test
    public void testIsFuturaPrimaDellInizio() {
        assertTrue(singola.isFutura(INIZIO.minusMinutes(1)));
    }

    /** Valore limite: nell'istante esatto di inizio la prenotazione non e' piu' futura. */
    @Test
    public void testIsFuturaAllIstanteDiInizio() {
        assertFalse(singola.isFutura(INIZIO));
    }

    @Test
    public void testIsFuturaDuranteSvolgimento() {
        assertFalse(singola.isFutura(LocalDateTime.of(DATA, LocalTime.of(10, 0))));
    }

    @Test
    public void testIsConclusaDuranteSvolgimento() {
        assertFalse(singola.isConclusa(FINE.minusMinutes(1)));
    }

    /** Valore limite: nell'istante esatto di fine la prenotazione risulta conclusa. */
    @Test
    public void testIsConclusaAllIstanteDiFine() {
        assertTrue(singola.isConclusa(FINE));
    }

    @Test
    public void testIsConclusaDopoLaFine() {
        assertTrue(singola.isConclusa(FINE.plusMinutes(1)));
    }

    // =====================================================================
    // aggiornaDati
    // =====================================================================

    @Test
    public void testAggiornaDatiModificaCampiConsentitiEMantieneIdentita() {
        FasciaOraria nuovaFascia = new FasciaOraria(DATA.plusDays(1), LocalTime.of(14, 0), LocalTime.of(16, 0));

        ricorrente.aggiornaDati(TipoAttivita.ESAME, "Appello Ingegneria", nuovaFascia);

        assertEquals("PREN-002", ricorrente.getCodice());
        assertEquals(aula, ricorrente.getAula());
        assertEquals(docente, ricorrente.getDocente());
        assertEquals(serie, ricorrente.getSerie());
        assertEquals(TipoAttivita.ESAME, ricorrente.getTipo());
        assertEquals("Appello Ingegneria", ricorrente.getDenominazione());
        assertEquals(nuovaFascia, ricorrente.getFascia());
    }

    // =====================================================================
    // ORDINE_CRONOLOGICO (FI5.1a) e serializzazione
    // =====================================================================

    @Test
    public void testOrdineCronologico() {
        FasciaOraria mattina = new FasciaOraria(DATA, LocalTime.of(9, 0), LocalTime.of(11, 0));
        FasciaOraria pomeriggio = new FasciaOraria(DATA, LocalTime.of(15, 0), LocalTime.of(17, 0));
        FasciaOraria giornoDopo = new FasciaOraria(DATA.plusDays(1), LocalTime.of(8, 0), LocalTime.of(10, 0));

        Prenotazione p1 = new Prenotazione("P1", aula, docente, TipoAttivita.LEZIONE, "Corso A", mattina, null);
        Prenotazione p2 = new Prenotazione("P2", aula, docente, TipoAttivita.ESAME, "Esame B", pomeriggio, null);
        Prenotazione p3 = new Prenotazione("P3", aula, docente, TipoAttivita.SEMINARIO, "Seminario C", giornoDopo, null);

        List<Prenotazione> lista = new ArrayList<>(Arrays.asList(p3, p1, p2));
        lista.sort(Prenotazione.ORDINE_CRONOLOGICO);

        assertEquals(Arrays.asList(p1, p2, p3), lista);
    }

    @Test
    public void testSerializzazioneConservaIDati() throws IOException, ClassNotFoundException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(buffer)) {
            out.writeObject(ricorrente);
        }
        Prenotazione letta;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(buffer.toByteArray()))) {
            letta = (Prenotazione) in.readObject();
        }
        assertEquals(ricorrente.getCodice(), letta.getCodice());
        assertEquals(ricorrente.getTipo(), letta.getTipo());
        assertEquals(ricorrente.getDenominazione(), letta.getDenominazione());
        assertEquals(ricorrente.getFascia(), letta.getFascia());
        assertTrue(letta.isRicorrente());
        assertEquals(serie.getCodice(), letta.getSerie().getCodice());
    }
}