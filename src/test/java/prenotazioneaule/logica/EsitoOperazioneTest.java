/**
 * @file EsitoOperazioneTest.java
 * @brief Test di unita' della classe EsitoOperazione.
 *
 * Verifica la corretta inizializzazione e restituzione dei dati incapsulati
 * nell'esito di un'operazione completata (messaggio di conferma, esito del
 * salvataggio su file, elenco delle eventuali date saltate per conflitto ed
 * esito della registrazione delle notifiche e-mail).
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 11/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

import java.time.LocalDate;              // Data dei conflitti rilevati nelle serie ricorrenti
import java.time.LocalDateTime;          // Data e ora dell'ultimo salvataggio in EsitoSalvataggio
import java.util.Arrays;                 // Crea liste di piu' conflitti in Java 8
import java.util.Collections;            // Crea liste vuote di conflitti in Java 8
import java.util.List;                   // Tipo restituito da getConflitti()
import prenotazioneaule.modello.Conflitto;     // Modella una data saltata per sovrapposizione nella serie
import prenotazioneaule.modello.TipoConflitto; // Indica la causa del conflitto (aula occupata o docente impegnato)
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author sere
 */

/**
 * @brief Test JUnit 5 per EsitoOperazione.
 *
 * @see EsitoOperazione
 * @see EsitoSalvataggio
 * @see EsitoNotifica
 * @see Conflitto
 */

public class EsitoOperazioneTest {
    
    // Dati di riferimento inizializzati in setUp() prima di ciascun @Test
    private static final String MESSAGGIO_ATTESO = "Serie ricorrente registrata: 8 occorrenze salvate, 1 saltata.";
    private EsitoSalvataggio salvataggioAtteso;
    private List<Conflitto> conflittiAttesi;
    private EsitoNotifica notificaAttesa;
    private EsitoOperazione esito;

    /**
     * @brief Prepara un'istanza completa di EsitoOperazione prima di ogni test.
     */
    @BeforeEach
    public void setUp() {
        salvataggioAtteso = new EsitoSalvataggio(
                true,
                LocalDateTime.of(2026, 12, 11, 10, 30),
                "Archivio salvato"
        );
        conflittiAttesi = Collections.singletonList(
                new Conflitto(LocalDate.of(2026, 12, 18), TipoConflitto.AULA_OCCUPATA, null)
        );
        notificaAttesa = new EsitoNotifica(true, "E-mail inviata");

        esito = new EsitoOperazione(
                MESSAGGIO_ATTESO,
                salvataggioAtteso,
                conflittiAttesi,
                notificaAttesa
        );
    }

    /**
     * @brief Verifica che getMessaggio() restituisca il messaggio di conferma passato al costruttore.
     */
    @Test
    public void testGetMessaggio() {
        assertEquals(MESSAGGIO_ATTESO, esito.getMessaggio(), "getMessaggio() deve restituire il messaggio di conferma dell'operazione");
    }

    /**
     * @brief Verifica che getEsitoSalvataggio() restituisca l'esito del salvataggio passato al costruttore.
     */
    @Test
    public void testGetEsitoSalvataggio() {
        assertSame(salvataggioAtteso, esito.getEsitoSalvataggio(), "getEsitoSalvataggio() deve restituire l'esito del salvataggio passato al costruttore");
        assertTrue(esito.getEsitoSalvataggio().isRiuscito(), "L'esito del salvataggio contenuto in EsitoOperazione deve essere riuscito");
    }

    /**
     * @brief Verifica che getConflitti() restituisca l'elenco delle date saltate per conflitto (IU3.2).
     */
    @Test
    public void testGetConflitti() {
        assertEquals(1, esito.getConflitti().size(), "getConflitti() deve restituire i conflitti passati al costruttore");
        assertEquals(TipoConflitto.AULA_OCCUPATA, esito.getConflitti().get(0).getTipo());
    }

    /**
     * @brief Verifica che getEsitoNotifica() restituisca l'esito delle notifiche passato al costruttore (UC17).
     */
    @Test
    public void testGetEsitoNotifica() {
        assertSame(notificaAttesa, esito.getEsitoNotifica(), "getEsitoNotifica() deve restituire l'esito della notifica passato al costruttore");
        assertTrue(esito.getEsitoNotifica().isRiuscita());
    }

    /**
     * @brief Verifica i casi limite: operazione senza notifiche (null) e senza conflitti (lista vuota).
     */
    @Test
    public void testOperazioneSenzaConflittiENotifiche() {
        // Preparazione e esecuzione: operazione semplice (es. inserimento Aula H, UC2)
        EsitoOperazione esitoSemplice = new EsitoOperazione(
                "Aula H inserita correttamente.",
                salvataggioAtteso,
                Collections.emptyList(),
                null
        );

        // Verifica: conflitti vuoti e esitoNotifica null come previsto dal contratto
        assertNotNull(esitoSemplice.getConflitti(), "getConflitti() non deve mai restituire null");
        assertTrue(esitoSemplice.getConflitti().isEmpty(), "La lista dei conflitti deve essere vuota");
        assertNull(esitoSemplice.getEsitoNotifica(), "getEsitoNotifica() deve restituire null se l'operazione non prevede e-mail");
    }
}
