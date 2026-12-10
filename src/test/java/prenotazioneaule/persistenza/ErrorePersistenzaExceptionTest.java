/**
 * @file ErrorePersistenzaExceptionTest.java
 * @brief Test di unita' della classe ErrorePersistenzaException.
 *
 * La classe non contiene logica propria oltre al costruttore: i test verificano
 * che il messaggio per l'utente venga conservato e che l'eccezione sia
 * controllata, cosi' che chi chiama GestorePersistenza sia obbligato a gestirla.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 09/12/2026
 * @version 1.0
 */
package prenotazioneaule.persistenza;

import org.junit.jupiter.api.Test; // Identifica i metodi di test eseguiti da JUnit 5
import static org.junit.jupiter.api.Assertions.*; // Importa tutte le asserzioni JUnit (assertEquals, assertThrows, ecc.)

/**
 *
 * @author sere 
 */

/**
 * @brief Test JUnit 5 per ErrorePersistenzaException.
 *
 * @see ErrorePersistenzaException
 * @see GestorePersistenza
 */

public class ErrorePersistenzaExceptionTest {
    
   
    
    /**
     * @brief Verifica che il costruttore conservi il messaggio destinato all'utente.
     */
    @Test
    public void testCostruttoreConservaMessaggio() {
        
        // Preparazione: definiamo un messaggio chiaro e privo di dettagli tecnici (NF14)
        String messaggioAtteso = "Impossibile leggere il file dell'archivio.";
        
        // Esecuzione: creiamo l'istanza dell'eccezione tramite il costruttore
        ErrorePersistenzaException eccezione = new ErrorePersistenzaException(messaggioAtteso);
        
        // Verifica: il messaggio deve coincidere con quello passato e non devono esserci cause tecniche interne
        assertEquals(messaggioAtteso, eccezione.getMessage(),
                "getMessage() deve restituire esattamente il messaggio passato al costruttore");
        assertNull(eccezione.getCause(),
                "L'eccezione non deve esporre cause tecniche interne");
    }
    
    
    /**
     * @brief Verifica che ErrorePersistenzaException sia un'eccezione controllata (checked).
     */
    @Test
    public void testEccezioneControllata() {
        // Verifica tramite reflection: deve estendere direttamente Exception e NON RuntimeException.
        // Questo obbliga GestoreArchivio e Main a gestirla esplicitamente con try-catch o throws.
        assertEquals(Exception.class, ErrorePersistenzaException.class.getSuperclass(),
                "ErrorePersistenzaException deve estendere direttamente Exception");
        assertFalse(RuntimeException.class.isAssignableFrom(ErrorePersistenzaException.class),
                "ErrorePersistenzaException non deve essere una RuntimeException");
    }
    
    
    /**
     * @brief Verifica il corretto lancio e la cattura dell'eccezione tramite assertThrows.
     */
    @Test
    public void testLancioECattura() {
        
        // Preparazione: messaggio di errore simulato in fase di caricamento
        String messaggioAtteso = "File di archivio corrotto o non leggibile.";

        // Esecuzione e verifica: controlliamo che il blocco sollevi esattamente ErrorePersistenzaException
        ErrorePersistenzaException catturata = assertThrows(
                ErrorePersistenzaException.class,
                () -> {
                    throw new ErrorePersistenzaException(messaggioAtteso);
                },
                "Il blocco deve sollevare ErrorePersistenzaException"
        );
        
        // Verifica finale: anche dopo il lancio e la cattura il messaggio resta intatto
        assertEquals(messaggioAtteso, catturata.getMessage(),
                "L'eccezione catturata deve conservare il messaggio originale");
    }
    
    
    
}
