package prenotazioneaule.logica;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test di unita' della classe OperazioneRifiutataException.
 *
 * Casi di test black-box ricavati dal contratto del costruttore:
 * - precondizione: messaggio non null e non vuoto (i casi che la violano
 *   non vengono testati);
 * - postcondizione (oracolo): getMessage() restituisce il messaggio
 *   ricevuto.
 *
 * Classi di equivalenza sul messaggio (non vuoto): messaggio tipico,
 * cioe' un testo destinato all'utente, e valore limite, cioe' un messaggio
 * di un solo carattere (il piu' corto ammesso dalla precondizione).
 *
 * @see OperazioneRifiutataException
 */
public class OperazioneRifiutataExceptionTest {

    /**
     * UTCn.1 - Costruttore e getMessage con un messaggio tipico.
     *
     * Test items: OperazioneRifiutataException(String), getMessage().
     * Input: new OperazioneRifiutataException("Codice aula gia' presente").
     * Oracle: getMessage() restituisce "Codice aula gia' presente".
     */
    @Test
    public void testCostruttoreMessaggioTipico() {
        // Input: eccezione creata con un messaggio destinato all'utente.
        OperazioneRifiutataException e =
                new OperazioneRifiutataException("Codice aula gia' presente");

        // Oracle: il messaggio restituito e' quello ricevuto.
        assertEquals("Codice aula gia' presente", e.getMessage());
    }

    /**
     * UTCn.2 - Costruttore e getMessage con un messaggio di un solo
     * carattere (valore limite).
     *
     * Test items: OperazioneRifiutataException(String), getMessage().
     * Input: new OperazioneRifiutataException("X").
     * Oracle: getMessage() restituisce "X".
     */
    @Test
    public void testCostruttoreMessaggioUnCarattere() {
        // Input: messaggio piu' corto ammesso dalla precondizione.
        OperazioneRifiutataException e = new OperazioneRifiutataException("X");

        // Oracle: il messaggio restituito e' quello ricevuto.
        assertEquals("X", e.getMessage());
    }

    /**
     * UTCn.3 - Il messaggio non e' fisso: eccezioni diverse conservano
     * ciascuna il proprio messaggio.
     *
     * Test items: OperazioneRifiutataException(String), getMessage().
     * Input: due eccezioni create con i messaggi
     *        "Nessuna prenotazione futura da cancellare per questa serie"
     *        e "E-mail gia' registrata".
     * Oracle: ciascuna getMessage() restituisce il messaggio con cui e'
     *         stata creata la rispettiva eccezione.
     */
    @Test
    public void testCostruttoreMessaggiDiversi() {
        // Input: due eccezioni con messaggi diversi, presi dal Javadoc della classe.
        OperazioneRifiutataException prima = new OperazioneRifiutataException(
                "Nessuna prenotazione futura da cancellare per questa serie");
        OperazioneRifiutataException seconda =
                new OperazioneRifiutataException("E-mail gia' registrata");

        // Oracle: ogni eccezione conserva il proprio messaggio.
        assertEquals("Nessuna prenotazione futura da cancellare per questa serie",
                prima.getMessage());
        assertEquals("E-mail gia' registrata", seconda.getMessage());
    }
}
