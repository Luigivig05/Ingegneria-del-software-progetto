/**
 * @file EmailTest.java
 * @brief Test di unita' della classe Email.
 *
 * Verifica la corretta inizializzazione e restituzione dei dati di un
 * messaggio di posta elettronica (destinatario, oggetto e corpo)
 * destinato al file di log delle notifiche.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 10/12/2026
 * @version 1.0
 */
package prenotazioneaule.notifiche;

import org.junit.jupiter.api.BeforeEach; // Esegue setUp() prima di ogni singolo metodo @Test
import org.junit.jupiter.api.Test;       // Identifica i metodi di test eseguiti da JUnit 5
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author sere
 */

/**
 * @brief Test JUnit 5 per Email.
 *
 * @see Email
 * @see RegistroEmail
 */
public class EmailTest {
    
    // Dati di riferimento condivisi tra i test dei metodi getter
    private static final String DESTINATARIO_ATTESO = "m.maddaloni@unisa.it";
    private static final String OGGETTO_ATTESO = "Conferma prenotazione Aula H";
    private static final String CORPO_ATTESO = "Gentile Prof.ssa Maria Maddaloni, la prenotazione per Aula H (Edificio E2) e' stata registrata.";

    // Istanza di Email ricreata da zero prima di ciascun @Test
    private Email email;
    
    
    /**
     * @brief Prepara un'istanza valida di Email prima dell'esecuzione di ogni test.
     */
    @BeforeEach
    public void setUp() {
        // Inizializziamo un messaggio di notifica standard da verificare nei test dei getter
        email = new Email(DESTINATARIO_ATTESO, OGGETTO_ATTESO, CORPO_ATTESO);
    }

    /**
     * @brief Verifica che getDestinatario() restituisca l'indirizzo e-mail passato al costruttore.
     */
    @Test
    public void testGetDestinatario() {
        // Esecuzione: leggiamo il destinatario dall'oggetto preparato in setUp()
        String risultato = email.getDestinatario();

        // Verifica: l'indirizzo deve corrispondere esattamente a quello fornito
        assertEquals(DESTINATARIO_ATTESO, risultato, "getDestinatario() deve restituire l'indirizzo e-mail passato al costruttore");
    }

    /**
     * @brief Verifica che getOggetto() restituisca l'oggetto del messaggio passato al costruttore.
     */
    @Test
    public void testGetOggetto() {
        // Esecuzione: leggiamo l'oggetto della comunicazione
        String risultato = email.getOggetto();

        // Verifica: l'oggetto deve corrispondere esattamente a quello fornito
        assertEquals(OGGETTO_ATTESO, risultato, "getOggetto() deve restituire l'oggetto passato al costruttore");
    }

    
    /**
     * @brief Verifica che getCorpo() restituisca il testo completo del messaggio passato al costruttore.
     */
    @Test
    public void testGetCorpo() {
        // Esecuzione: leggiamo il corpo del messaggio
        String risultato = email.getCorpo();

        // Verifica: il testo deve corrispondere esattamente a quello fornito
        assertEquals(CORPO_ATTESO, risultato, "getCorpo() deve restituire il corpo passato al costruttore");
    }
    
    /**
     * @brief Verifica il comportamento con casi limite ammessi dal contratto (oggetto e corpo vuoti o multiriga).
     */
    @Test
    public void testCasiLimiteOggettoECorpo() {
        // Preparazione: il contratto di Email consente oggetto e corpo vuoti (non null) e testo su piu' righe
        String corpoMultiriga = "Aula: Aula H (Edificio E2)\nData: 15/12/2026\nOrario: 09:00 - 11:00";

        // Esecuzione: creiamo due istanze con valori limite
        Email emailVuota = new Email("docente@unisa.it", "", "");
        Email emailMultiriga = new Email("docente@unisa.it", "Riepilogo", corpoMultiriga);

        // Verifica: i valori vengono conservati integralmente senza alterazioni
        assertEquals("", emailVuota.getOggetto(), "Un oggetto vuoto deve essere conservato come stringa vuota");
        assertEquals("", emailVuota.getCorpo(), "Un corpo vuoto deve essere conservato come stringa vuota");
        assertEquals(corpoMultiriga, emailMultiriga.getCorpo(),
                "Un corpo multiriga deve conservare i ritorni a capo");
    }
    
    
}
