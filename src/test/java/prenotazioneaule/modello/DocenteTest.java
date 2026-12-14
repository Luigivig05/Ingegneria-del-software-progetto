/**
 * @file DocenteTest.java
 * @brief Test di unita' della classe Docente.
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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica l'interfaccia pubblica di Docente.
 *
 * Copre il formato dell'e-mail istituzionale (FI2.1d, ED2.1) con i casi limite della parte locale
 * e del dominio, la validazione dei campi obbligatori (FI2.1c), il confronto dell'e-mail senza
 * distinzione tra maiuscole e minuscole (FI2.1b), l'aggiornamento con e-mail invariata (FI2.2),
 * l'ordinamento per cognome e nome (FI2.4) e la serializzazione.
 */
public class DocenteTest {

    private Docente docente; // Docente di riferimento: mrossi@unisa.it, Mario Rossi.

    @BeforeEach
    public void setUp() {
        docente = new Docente("mrossi@unisa.it", "Mario", "Rossi");
    }

    // =====================================================================
    // isEmailValida (FI2.1d, ED2.1)
    // =====================================================================

    @Test
    public void testEmailValida() {
        assertTrue(Docente.isEmailValida("mrossi@unisa.it"));
    }

    /** Il dominio e' riconosciuto senza distinzione tra maiuscole e minuscole. */
    @Test
    public void testEmailValidaDominioMaiuscolo() {
        assertTrue(Docente.isEmailValida("MRossi@UNISA.IT"));
    }

    /** Valore limite: parte locale di un solo carattere. */
    @Test
    public void testEmailValidaParteLocaleUnCarattere() {
        assertTrue(Docente.isEmailValida("m@unisa.it"));
    }

    @Test
    public void testEmailNull() {
        assertFalse(Docente.isEmailValida(null));
    }

    @Test
    public void testEmailVuota() {
        assertFalse(Docente.isEmailValida(""));
    }

    /** Valore limite: parte locale vuota. */
    @Test
    public void testEmailSenzaParteLocale() {
        assertFalse(Docente.isEmailValida("@unisa.it"));
    }

    @Test
    public void testEmailSenzaChiocciola() {
        assertFalse(Docente.isEmailValida("mrossi.unisa.it"));
    }

    @Test
    public void testEmailDominioDiverso() {
        assertFalse(Docente.isEmailValida("mrossi@gmail.com"));
    }

    /** Condizione speciale: un sottodominio di unisa.it non e' il dominio istituzionale. */
    @Test
    public void testEmailSottodominio() {
        assertFalse(Docente.isEmailValida("mrossi@studenti.unisa.it"));
    }

    /** Condizione speciale: un dominio che contiene "unisa.it" ma e' diverso. */
    @Test
    public void testEmailDominioSimile() {
        assertFalse(Docente.isEmailValida("mrossi@unisa.it.com"));
        assertFalse(Docente.isEmailValida("mrossi@xunisa.it"));
    }

    @Test
    public void testEmailDueChiocciole() {
        assertFalse(Docente.isEmailValida("m@rossi@unisa.it"));
    }

    @Test
    public void testEmailConSpazi() {
        assertFalse(Docente.isEmailValida("m rossi@unisa.it"));
        assertFalse(Docente.isEmailValida(" mrossi@unisa.it"));
    }

    /** Condizione speciale: parte locale di sole cifre (nessuna lettera). */
    @Test
    public void testEmailParteLocaleSoloCifre() {
        assertFalse(Docente.isEmailValida("1@unisa.it"));
        assertFalse(Docente.isEmailValida("123@unisa.it"));
    }

    /** Condizione speciale: parte locale di soli simboli (nessuna lettera). */
    @Test
    public void testEmailParteLocaleSoloSimboli() {
        assertFalse(Docente.isEmailValida("...@unisa.it"));
        assertFalse(Docente.isEmailValida("-_.@unisa.it"));
    }

    /** Lettere insieme a cifre, punti e trattini sono ammesse nella parte locale. */
    @Test
    public void testEmailParteLocaleLettereECifre() {
        assertTrue(Docente.isEmailValida("mario1@unisa.it"));
        assertTrue(Docente.isEmailValida("m.rossi-2@unisa.it"));
    }
    
    // =====================================================================
    // verificaDati (FI2.1c, FI2.1d)
    // =====================================================================

    @Test
    public void testVerificaDatiTuttiValidi() {
        assertTrue(Docente.verificaDati("mrossi@unisa.it", "Mario", "Rossi").isVuoto());
    }

    @Test
    public void testVerificaDatiEmailVuota() {
        ErroriValidazione errori = Docente.verificaDati("", "Mario", "Rossi");
        assertNotNull(errori.getMessaggio(Docente.CAMPO_EMAIL));
    }

    @Test
    public void testVerificaDatiEmailFormatoErrato() {
        ErroriValidazione errori = Docente.verificaDati("mrossi@gmail.com", "Mario", "Rossi");
        assertNotNull(errori.getMessaggio(Docente.CAMPO_EMAIL));
    }

    /** E-mail vuota e formato errato producono messaggi diversi, cosi' l'utente sa cosa correggere. */
    @Test
    public void testVerificaDatiMessaggiEmailDistinti() {
        String vuota = Docente.verificaDati("", "Mario", "Rossi").getMessaggio(Docente.CAMPO_EMAIL);
        String errata = Docente.verificaDati("mrossi", "Mario", "Rossi").getMessaggio(Docente.CAMPO_EMAIL);
        assertNotEquals(vuota, errata);
    }

    @Test
    public void testVerificaDatiNomeNull() {
        ErroriValidazione errori = Docente.verificaDati("mrossi@unisa.it", null, "Rossi");
        assertNotNull(errori.getMessaggio(Docente.CAMPO_NOME));
    }

    /** Condizione speciale: un campo di soli spazi conta come non compilato. */
    @Test
    public void testVerificaDatiCognomeSoloSpazi() {
        ErroriValidazione errori = Docente.verificaDati("mrossi@unisa.it", "Mario", "   ");
        assertNotNull(errori.getMessaggio(Docente.CAMPO_COGNOME));
    }
    
    /** Condizione speciale: un nome di sola punteggiatura non e' ammesso. */
    @Test
    public void testVerificaDatiNomeSoloPunteggiatura() {
        ErroriValidazione errori = Docente.verificaDati("mrossi@unisa.it", ".", "Rossi");
        assertNotNull(errori.getMessaggio(Docente.CAMPO_NOME));
    }

    @Test
    public void testVerificaDatiCognomeSoloSimboli() {
        ErroriValidazione errori = Docente.verificaDati("mrossi@unisa.it", "Mario", "--'");
        assertNotNull(errori.getMessaggio(Docente.CAMPO_COGNOME));
    }

    /** Un nome di sole cifre non contiene lettere e non e' ammesso. */
    @Test
    public void testVerificaDatiNomeSoloCifre() {
        ErroriValidazione errori = Docente.verificaDati("mrossi@unisa.it", "123", "Rossi");
        assertNotNull(errori.getMessaggio(Docente.CAMPO_NOME));
    }

    /** Apostrofi, trattini, spazi e lettere accentate sono ammessi insieme alle lettere. */
    @Test
    public void testVerificaDatiNomiConApostrofoTrattinoEAccento() {
        assertTrue(Docente.verificaDati("ndamico@unisa.it", "Niccolò", "D'Amico-De Luca").isVuoto());
    }

    /** Il campo vuoto e il campo di soli simboli producono messaggi diversi. */
    @Test
    public void testVerificaDatiMessaggiNomeDistinti() {
        String vuoto = Docente.verificaDati("mrossi@unisa.it", "", "Rossi").getMessaggio(Docente.CAMPO_NOME);
        String simboli = Docente.verificaDati("mrossi@unisa.it", ".", "Rossi").getMessaggio(Docente.CAMPO_NOME);
        assertNotEquals(vuoto, simboli);
    }

    /** Un errore su un campo non deve segnalare errori sugli altri campi validi. */
    @Test
    public void testVerificaDatiErroreSoloSulCampoSbagliato() {
        ErroriValidazione errori = Docente.verificaDati("mrossi@unisa.it", "", "Rossi");
        assertNull(errori.getMessaggio(Docente.CAMPO_EMAIL));
        assertNull(errori.getMessaggio(Docente.CAMPO_COGNOME));
    }

    @Test
    public void testVerificaDatiTuttiErrati() {
        ErroriValidazione errori = Docente.verificaDati(null, "", " ");
        assertNotNull(errori.getMessaggio(Docente.CAMPO_EMAIL));
        assertNotNull(errori.getMessaggio(Docente.CAMPO_NOME));
        assertNotNull(errori.getMessaggio(Docente.CAMPO_COGNOME));
    }

    // =====================================================================
    // haEmail (FI2.1b)
    // =====================================================================

    @Test
    public void testHaEmailUguale() {
        assertTrue(docente.haEmail("mrossi@unisa.it"));
    }

    @Test
    public void testHaEmailMaiuscoleMinuscoleDiverse() {
        assertTrue(docente.haEmail("MROSSI@Unisa.IT"));
    }

    @Test
    public void testHaEmailDiversa() {
        assertFalse(docente.haEmail("lbianchi@unisa.it"));
    }

    /** Condizione speciale: una parte dell'e-mail non e' la stessa e-mail. */
    @Test
    public void testHaEmailParziale() {
        assertFalse(docente.haEmail("mrossi"));
    }

    @Test
    public void testHaEmailNull() {
        assertFalse(docente.haEmail(null));
    }

    // =====================================================================
    // Costruttore, getter e aggiornaDati (FI2.2)
    // =====================================================================

    @Test
    public void testGetterRestituisconoIValoriDelCostruttore() {
        assertEquals("mrossi@unisa.it", docente.getEmail());
        assertEquals("Mario", docente.getNome());
        assertEquals("Rossi", docente.getCognome());
    }

    @Test
    public void testAggiornaDatiModificaNomeECognome() {
        docente.aggiornaDati("Maria", "Russo");
        assertEquals("Maria", docente.getNome());
        assertEquals("Russo", docente.getCognome());
    }

    /** L'e-mail identificativa non cambia con l'aggiornamento dei dati. */
    @Test
    public void testAggiornaDatiMantieneLEmail() {
        docente.aggiornaDati("Maria", "Russo");
        assertEquals("mrossi@unisa.it", docente.getEmail());
    }

    // =====================================================================
    // ORDINE_COGNOME_NOME (FI2.4)
    // =====================================================================

    @Test
    public void testOrdinePerCognome() {
        Docente bianchi = new Docente("b@unisa.it", "Luca", "Bianchi");
        Docente verdi = new Docente("v@unisa.it", "Anna", "Verdi");
        List<Docente> docenti = new ArrayList<>(Arrays.asList(verdi, docente, bianchi));
        docenti.sort(Docente.ORDINE_COGNOME_NOME);
        assertEquals(Arrays.asList(bianchi, docente, verdi), docenti);
    }

    /** A parita' di cognome si ordina per nome. */
    @Test
    public void testOrdineStessoCognomePerNome() {
        Docente luigi = new Docente("l@unisa.it", "Luigi", "Rossi");
        Docente anna = new Docente("a@unisa.it", "Anna", "Rossi");
        List<Docente> docenti = new ArrayList<>(Arrays.asList(luigi, docente, anna));
        docenti.sort(Docente.ORDINE_COGNOME_NOME);
        assertEquals(Arrays.asList(anna, luigi, docente), docenti);
    }

    /** L'ordinamento non distingue maiuscole e minuscole. */
    @Test
    public void testOrdineIgnoraMaiuscole() {
        Docente minuscolo = new Docente("d@unisa.it", "Paolo", "de luca");
        Docente maiuscolo = new Docente("c@unisa.it", "Paolo", "Conti");
        List<Docente> docenti = new ArrayList<>(Arrays.asList(minuscolo, maiuscolo));
        docenti.sort(Docente.ORDINE_COGNOME_NOME);
        assertEquals(Arrays.asList(maiuscolo, minuscolo), docenti);
    }

    // =====================================================================
    // Serializzazione (salvataggio dell'archivio su file)
    // =====================================================================

    @Test
    public void testSerializzazioneConservaIDati() throws IOException, ClassNotFoundException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(buffer)) {
            out.writeObject(docente);
        }
        Docente letto;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(buffer.toByteArray()))) {
            letto = (Docente) in.readObject();
        }
        assertEquals(docente.getEmail(), letto.getEmail());
        assertEquals(docente.getNome(), letto.getNome());
        assertEquals(docente.getCognome(), letto.getCognome());
    }
}