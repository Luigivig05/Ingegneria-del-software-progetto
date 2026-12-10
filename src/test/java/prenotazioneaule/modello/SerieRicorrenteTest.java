/**
 * @file SerieRicorrenteTest.java
 * @brief Test di unita' della classe SerieRicorrente.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 08/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica l'interfaccia pubblica di SerieRicorrente.
 *
 * Copre la corretta memorizzazione dei metadati, il valore della cadenza settimanale,
 * il caso limite della serie con una sola data (inizio = termine) e la serializzazione,
 * necessaria perche' le serie vengono salvate su file insieme all'archivio.
 */
public class SerieRicorrenteTest {

    private static final String CODICE = "S-0001";
    private static final LocalDate INIZIO = LocalDate.of(2026, 9, 21);
    private static final LocalDate TERMINE = LocalDate.of(2026, 12, 21);

    private SerieRicorrente serie; // Serie di riferimento (21/09/2026 - 21/12/2026).

    @BeforeEach
    public void setUp() {
        serie = new SerieRicorrente(CODICE, INIZIO, TERMINE);
    }

    @Test
    public void testGetCodice() {
        assertEquals(CODICE, serie.getCodice());
    }

    @Test
    public void testGetDataInizio() {
        assertEquals(INIZIO, serie.getDataInizio());
    }

    @Test
    public void testGetDataTermine() {
        assertEquals(TERMINE, serie.getDataTermine());
    }

    /** La ricorrenza prevista dai requisiti e' settimanale (ED3.2). */
    @Test
    public void testCadenzaSettimanale() {
        assertEquals(7, SerieRicorrente.CADENZA_GIORNI);
    }

    /** Valore limite: inizio e termine coincidenti (serie con una sola occorrenza). */
    @Test
    public void testSerieConInizioUgualeATermine() {
        SerieRicorrente singola = new SerieRicorrente(CODICE, INIZIO, INIZIO);
        assertEquals(singola.getDataInizio(), singola.getDataTermine());
    }

    /** Le letture ripetute restituiscono sempre gli stessi valori (oggetto immutabile). */
    @Test
    public void testLettureRipetuteStessiValori() {
        serie.getCodice();
        serie.getDataInizio();
        assertEquals(CODICE, serie.getCodice());
        assertEquals(INIZIO, serie.getDataInizio());
        assertEquals(TERMINE, serie.getDataTermine());
    }

    /** La serie deve sopravvivere al salvataggio e al ricaricamento dell'archivio (persistenza su file). */
    @Test
    public void testSerializzazioneConservaIDati() throws IOException, ClassNotFoundException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(buffer)) {
            out.writeObject(serie);
        }
        SerieRicorrente letta;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(buffer.toByteArray()))) {
            letta = (SerieRicorrente) in.readObject();
        }
        assertEquals(CODICE, letta.getCodice());
        assertEquals(INIZIO, letta.getDataInizio());
        assertEquals(TERMINE, letta.getDataTermine());
    }
}