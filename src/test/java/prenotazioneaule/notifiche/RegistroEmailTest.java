/**
 * @file RegistroEmailTest.java
 * @brief Test di unita' della classe RegistroEmail.
 *
 * Verifica il recapito simulato delle notifiche e-mail tramite accodamento
 * su file di log testuale locale, includendo la registrazione di una o piu'
 * e-mail, il mantenimento dei messaggi precedenti (modalita' append),
 * la gestione di liste vuote, la creazione automatica delle cartelle padre
 * e il sollevamento di ErroreRegistrazioneEmailException in caso di errore di I/O.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 10/12/2026
 * @version 1.0
 */
package prenotazioneaule.notifiche;

import java.nio.charset.StandardCharsets; // Codifica UTF-8 per rileggere e verificare il contenuto del log
import java.nio.file.Files;             // Utile per creare, leggere e verificare l'esistenza del file di log
import java.nio.file.Path;              // Rappresenta il percorso del file di log di prova
import java.util.Arrays;                // Crea liste di piu' oggetti Email in Java 8
import java.util.Collections;           // Crea liste singole o vuote di Email in Java 8
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;       
import org.junit.jupiter.api.io.TempDir; // Crea una cartella di prova isolata per ogni test e la rimuove alla fine
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author sere
 */

/**
 * @brief Test JUnit 5 per RegistroEmail.
 *
 * @see RegistroEmail
 * @see Email
 * @see ErroreRegistrazioneEmailException
 */
public class RegistroEmailTest {
    
    // JUnit 5 crea una cartella di prova isolata prima di ogni test e la elimina automaticamente alla fine
    @TempDir
    Path cartellaTest;

    // Attributi condivisi inizializzati da capo in setUp() prima di ciascun metodo @Test
    private Path fileLog;
    private RegistroEmail registro;

    /**
     * @brief Prepara il percorso del file di log di prova e l'istanza di RegistroEmail prima di ogni test.
     */
    @BeforeEach
    public void setUp() {
        // Definiamo il percorso del file di log nella cartella isolata del singolo test
        fileLog = cartellaTest.resolve("email_log.txt");
        registro = new RegistroEmail(fileLog);
    }
    
    /**
     * @brief Verifica che registraTutte() crei il file di log e scriva data, ora, destinatario, oggetto e corpo (UC17, IS2.1, NF2).
     */
    @Test
    public void testRegistraTutteSingolaEmail() throws Exception {
        // Preparazione: creiamo una notifica di conferma per la docente Maria Maddaloni
        Email notifica = new Email(
                "m.maddaloni@unisa.it",
                "Conferma prenotazione Aula H",
                "Prenotazione confermata per Aula H (Edificio E2)."
        );

        // Esecuzione: registriamo la lista con la singola e-mail sul file di log
        registro.registraTutte(Collections.singletonList(notifica));

        // Verifica: il file deve esistere e contenere tutti i campi previsti
        assertTrue(Files.exists(fileLog), "Il file di log deve essere creato alla prima registrazione");

        String contenutoLog = new String(Files.readAllBytes(fileLog), StandardCharsets.UTF_8);
        assertTrue(contenutoLog.contains("Data e ora: "), "Il log deve registrare data e ora della notifica");
        assertTrue(contenutoLog.contains("Destinatario: m.maddaloni@unisa.it"), "Il log deve contenere l'indirizzo del destinatario");
        assertTrue(contenutoLog.contains("Oggetto: Conferma prenotazione Aula H"), "Il log deve contenere l'oggetto della notifica");
        assertTrue(contenutoLog.contains("Prenotazione confermata per Aula H (Edificio E2)."), "Il log deve contenere il corpo del messaggio");
        assertTrue(contenutoLog.contains("----------------------------------------"), "Il log deve includere il separatore tra i messaggi");
    }
    
    /**
     * @brief Verifica la registrazione di piu' e-mail e l'accodamento senza sovrascrivere le precedenti (IS2.1).
     */
    @Test
    public void testRegistraTuttePiuEmailEAccodamento() throws Exception {
        // Preparazione: due notifiche nel primo invio (es. riduzione capienza Aula H) e una nel secondo invio
        Email primaEmail = new Email("m.maddaloni@unisa.it", "Avviso Aula H", "Capienza ridotta per Aula H.");
        Email secondaEmail = new Email("l.rossi@unisa.it", "Avviso Aula H", "Capienza ridotta per Aula H.");
        Email terzaEmail = new Email("a.bianchi@unisa.it", "Conferma registrazione", "Benvenuto nel sistema.");

        // Esecuzione: effettuiamo due chiamate successive a registraTutte()
        registro.registraTutte(Arrays.asList(primaEmail, secondaEmail));
        registro.registraTutte(Collections.singletonList(terzaEmail));

        // Verifica: tutti e tre i messaggi devono essere presenti in coda nello stesso file
        String contenutoLog = new String(Files.readAllBytes(fileLog), StandardCharsets.UTF_8);
        assertTrue(contenutoLog.contains("Destinatario: m.maddaloni@unisa.it"), "La prima e-mail non deve essere sovrascritta");
        assertTrue(contenutoLog.contains("Destinatario: l.rossi@unisa.it"), "La seconda e-mail della lista deve essere registrata");
        assertTrue(contenutoLog.contains("Destinatario: a.bianchi@unisa.it"), "La terza e-mail deve essere accodata in fondo al log");
    }
    
    /**
     * @brief Verifica che con una lista vuota registraTutte() termini senza errori e senza creare file inutili.
     */
    @Test
    public void testRegistraTutteListaVuota() throws Exception {
        // Esecuzione: passiamo una lista vuota (es. modifica docente senza cambio e-mail)
        registro.registraTutte(Collections.emptyList());

        // Verifica: nessuna eccezione e nessun file vuoto creato su disco
        assertTrue(Files.notExists(fileLog), "Con una lista vuota registraTutte() non deve creare il file di log");
    }
    
    /**
     * @brief Verifica che registraTutte() crei automaticamente le eventuali cartelle intermedie mancanti.
     */
    @Test
    public void testRegistraTutteCreaCartelleMancanti() throws Exception {
        // Preparazione: percorso del log dentro sottocartelle non ancora create
        Path percorsoAnnidato = cartellaTest.resolve("notifiche/log/email_log.txt");
        RegistroEmail registroAnnidato = new RegistroEmail(percorsoAnnidato);
        Email notifica = new Email("m.maddaloni@unisa.it", "Test cartelle", "Corpo messaggio.");

        // Esecuzione: registriamo la notifica
        registroAnnidato.registraTutte(Collections.singletonList(notifica));

        // Verifica: cartelle padre e file devono essere stati creati
        assertTrue(Files.exists(percorsoAnnidato), "registraTutte() deve creare automaticamente le cartelle padre mancanti");
    }
    
    /**
     * @brief Verifica che un errore di scrittura su file in sola lettura sollevi ErroreRegistrazioneEmailException (UC17 flusso 4c, NF14).
     */
    @Test
    public void testRegistraTutteErroreFileInSolaLettura() throws Exception {
        // Preparazione: creiamo prima il file di log e lo impostiamo in sola lettura
        Files.createFile(fileLog);
        assertTrue(fileLog.toFile().setReadOnly(), "Il file di log di prova deve poter essere impostato in sola lettura");

        try {
            Email notifica = new Email("m.maddaloni@unisa.it", "Oggetto", "Corpo");

            // Esecuzione e verifica: il tentativo di scrittura deve sollevare ErroreRegistrazioneEmailException
            ErroreRegistrazioneEmailException ex = assertThrows(
                    ErroreRegistrazioneEmailException.class,
                    () -> registro.registraTutte(Collections.singletonList(notifica)),
                    "La scrittura su file di log in sola lettura deve sollevare ErroreRegistrazioneEmailException"
            );
            assertNotNull(ex.getMessage(), "L'eccezione deve contenere un messaggio descrittivo");
        } finally {
            // Ripristiniamo i permessi di scrittura per permettere a JUnit di eliminare la cartella a fine test
            fileLog.toFile().setWritable(true);
        }
    }
    
    /**
     * @brief Verifica che passando una directory al posto di un file venga sollevata ErroreRegistrazioneEmailException.
     */
    @Test
    public void testRegistraTuttePercorsoDirectorySollevaEccezione() {
        // Preparazione: passiamo il percorso di una cartella al posto del file di log
        RegistroEmail registroSuCartella = new RegistroEmail(cartellaTest);
        Email notifica = new Email("m.maddaloni@unisa.it", "Oggetto", "Corpo");

        // Esecuzione e verifica: scrivere su una cartella causa IOException, convertita in ErroreRegistrazioneEmailException
        assertThrows(
                ErroreRegistrazioneEmailException.class,
                () -> registroSuCartella.registraTutte(Collections.singletonList(notifica)),
                "Tentare di registrare e-mail su una directory deve sollevare ErroreRegistrazioneEmailException"
        );
    }
    
}
