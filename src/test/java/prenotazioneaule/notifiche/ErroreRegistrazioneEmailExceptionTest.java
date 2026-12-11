/**
 * @file ErroreRegistrazioneEmailExceptionTest.java
 * @brief Test di unita' della classe ErroreRegistrazioneEmailException.
 *
 * Verifica la corretta creazione dell'eccezione controllata, la conservazione
 * del messaggio descrittivo dell'errore di scrittura sul file di log e il suo
 * comportamento quando viene sollevata e intercettata.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 10/12/2026
 * @version 1.0
 */
package prenotazioneaule.notifiche;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author sere
 */

/**
 * @brief Test JUnit 5 per ErroreRegistrazioneEmailException.
 *
 * @see ErroreRegistrazioneEmailException
 * @see RegistroEmail
 */
public class ErroreRegistrazioneEmailExceptionTest {
    
    /**
     * @brief Verifica che il costruttore memorizzi correttamente il messaggio d'errore (UC17, IS2.1, NF14).
     */
    @Test
    public void testCostruttoreEMessaggio() {
        // Preparazione: definiamo un messaggio chiaro e privo di dettagli tecnici
        String messaggioAtteso = "Impossibile registrare la notifica nel file di log locale.";

        // Esecuzione: creiamo l'istanza dell'eccezione
        ErroreRegistrazioneEmailException eccezione =
                new ErroreRegistrazioneEmailException(messaggioAtteso);

        // Verifica: il messaggio deve corrispondere a quello fornito e la causa iniziale deve essere null
        assertNotNull(eccezione, "L'eccezione creata non deve essere null");
        assertEquals(messaggioAtteso, eccezione.getMessage(), "getMessage() deve restituire esattamente il messaggio passato al costruttore");
        assertNull(eccezione.getCause(), "La causa iniziale deve essere null");
    }
    
    /**
     * @brief Verifica che l'eccezione sia controllata (checked) e possa essere sollevata e intercettata.
     */
    @Test
    public void testSollevamentoECattura() {
        // Preparazione: messaggio di errore per simulare il fallimento della scrittura sul log
        String messaggio = "Errore durante la scrittura sul file di log delle notifiche.";

        // Esecuzione e verifica: controlliamo che venga sollevata e intercettata correttamente
        ErroreRegistrazioneEmailException sollevata = assertThrows(
                ErroreRegistrazioneEmailException.class,
                () -> {
                    throw new ErroreRegistrazioneEmailException(messaggio);
                },
                "Deve essere sollevata un'istanza di ErroreRegistrazioneEmailException"
        );

        assertEquals(messaggio, sollevata.getMessage(), "L'eccezione intercettata deve conservare il messaggio originale");
        assertTrue(sollevata instanceof Exception, "ErroreRegistrazioneEmailException deve estendere Exception");
        assertFalse(RuntimeException.class.isAssignableFrom(ErroreRegistrazioneEmailException.class), "ErroreRegistrazioneEmailException deve essere un'eccezione controllata (non RuntimeException)");
    }
        
        
    /**
     * @brief Verifica il comportamento con un messaggio minimo valido (caso limite).
     */
    @Test
    public void testMessaggioMinimoValido() {
        // Preparazione: stringa minima non vuota ammessa dalla precondizione
        String messaggioMinimo = "E";

        // Esecuzione: creiamo l'eccezione con un messaggio di un solo carattere
        ErroreRegistrazioneEmailException eccezione =
                new ErroreRegistrazioneEmailException(messaggioMinimo);

        // Verifica: il messaggio viene conservato senza alterazioni
        assertEquals(messaggioMinimo, eccezione.getMessage(),
                "Un messaggio minimo non vuoto deve essere conservato integralmente");
    }    
        
    
}
