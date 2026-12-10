/**
 * @file GestorePersistenzaTest.java
 * @brief Test di unita' della classe GestorePersistenza.
 *
 * Verifica il caricamento e il salvataggio dell'archivio binario su file locale,
 * includendo il primo avvio con file assente, la serializzazione e deserializzazione
 * di un archivio popolato, la gestione di file corrotti, non leggibili o incoerenti
 * e la conservazione del file preesistente in caso di errore di scrittura.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 09/12/2026
 * @version 1.0
 */
package prenotazioneaule.persistenza;

import java.io.IOException;               // Gestione eccezioni di I/O nella preparazione dei file di test
import java.io.ObjectOutputStream;      // Usato nei test per scrivere un oggetto di tipo errato sul file
import java.nio.charset.StandardCharsets; // Codifica UTF-8 per scrivere testo corrotto nel file di test
import java.nio.file.Files;             // Utile per creare, leggere, verificare e confrontare i file temporanei
import java.nio.file.Path;              // Rappresenta il percorso del file di archivio temporaneo
import java.time.LocalDateTime;         // Parametro richiesto da isCoerente(...) per simulare dati incoerenti
import org.junit.jupiter.api.BeforeEach; // Esegue la preparazione prima di ogni singolo metodo @Test
import org.junit.jupiter.api.Test;       // Identifica i metodi di test eseguiti da JUnit 5
import org.junit.jupiter.api.io.TempDir; // Crea e pulisce automaticamente una cartella temporanea per ogni test
import static org.junit.jupiter.api.Assertions.*; // Importa tutte le asserzioni JUnit (assertEquals, assertThrows, ecc.)
import prenotazioneaule.modello.Archivio; // Classe radice serializzata e deserializzata da GestorePersistenza
import prenotazioneaule.modello.Aula;     // Entita' di esempio inserita nell'archivio per testare il salvataggio
import prenotazioneaule.modello.Docente;  // Entita' di esempio inserita nell'archivio per testare il salvataggio


/**
 *
 * @author sere
 */

/**
 * @brief Suite di test JUnit 5 per GestorePersistenza.
 *
 * @see GestorePersistenza
 * @see ErrorePersistenzaException
 * @see Archivio
 */
public class GestorePersistenzaTest {
    
    public GestorePersistenzaTest() {
    }
    
    

    /**
     * Test of carica method, of class GestorePersistenza.
     */
    @Test
    public void testCarica() throws Exception {
    }

    /**
     * Test of salva method, of class GestorePersistenza.
     */
    @Test
    public void testSalva() throws Exception {
    }
    
    // JUnit 5 crea una cartella di prova isolata prima di ogni test e la elimina alla fine
    @TempDir
    Path cartellaTest;
    
    // Attributi condivisi inizializzati da capo in setUp() prima di ciascun metodo @Test
    private Path fileArchivio;
    private GestorePersistenza gestore;
    
    /**
     * @brief Stub di Archivio usato per simulare riferimenti incoerenti al caricamento.
     */
    private static class ArchivioIncoerenteStub extends Archivio {
        @Override
        public boolean isCoerente(LocalDateTime riferimento) {
            return false;
        }
    }
    
    /**
     * @brief Prepara il percorso del file di archivio di prova e l'istanza di GestorePersistenza prima di ogni test.
     */
    @BeforeEach
    public void setUp() {
        // Definiamo il percorso dell'unico file binario di prova per il singolo test
        fileArchivio = cartellaTest.resolve("archivio_test.dat");
        gestore = new GestorePersistenza(fileArchivio);
    }
    
    
    /**
     * @brief Verifica che al primo avvio, se il file non esiste, carica() restituisca un archivio vuoto senza creare il file (UC1 flusso 2a, FI6.2b, IS1.2).
     */
    @Test
    public void testCaricaPrimoAvvioFileInesistente() throws Exception {
        
        // Verifica: il file di archivio non esiste ancora su disco
        assertTrue(Files.notExists(fileArchivio),
                "Prima del caricamento il file di archivio non deve esistere");

        // Esecuzione: simuliamo il primo avvio dell'applicazione tramite il gestore preparato in setUp()
        Archivio caricato = gestore.carica();

        // Verifica: deve tornare un archivio valido ma completamente vuoto
        assertNotNull(caricato, "L'archivio restituito al primo avvio non deve essere null");
        assertTrue(caricato.getAule().isEmpty(), "L'archivio iniziale non deve contenere aule");
        assertTrue(caricato.getDocenti().isEmpty(), "L'archivio iniziale non deve contenere docenti");
        assertTrue(caricato.getPrenotazioni().isEmpty(), "L'archivio iniziale non deve contenere prenotazioni");

        // Verifica: il file su disco non va creato durante carica(), ma solo al primo salva()
        assertTrue(Files.notExists(fileArchivio),
                "carica() non deve creare il file su disco al primo avvio");
    }
    
    
    /**
     * @brief Verifica il salvataggio e il successivo caricamento di un archivio popolato (UC1, UC19, FI6.1a, FI6.2a, IS1.1, IS1.3).
     */
    @Test
    public void testSalvaECaricaArchivioValido() throws Exception {
        // Preparazione: creiamo un archivio con Aula H (Edificio E2) e la docente Maria Maddaloni
        Archivio archivioOriginale = new Archivio();
        Aula aula = new Aula("H", "Aula H", "Edificio E2", 0, 120);
        Docente docente = new Docente("m.maddaloni@unisa.it", "Maria", "Maddaloni");
        archivioOriginale.aggiungiAula(aula);
        archivioOriginale.aggiungiDocente(docente);

        // Esecuzione: salviamo sull'unico file binario e lo ricarichiamo tramite un nuovo gestore
        gestore.salva(archivioOriginale);
        assertTrue(Files.exists(fileArchivio), "Il file binario deve essere stato creato dopo salva()");

        GestorePersistenza nuovoGestore = new GestorePersistenza(fileArchivio);
        Archivio archivioCaricato = nuovoGestore.carica();

        // Verifica: i dati deserializzati devono corrispondere a quelli salvati
        assertNotNull(archivioCaricato, "L'archivio caricato non deve essere null");
        assertEquals(1, archivioCaricato.getAule().size(), "Deve essere presente l'aula salvata");
        assertEquals(1, archivioCaricato.getDocenti().size(), "Deve essere presente il docente salvato");

        Aula aulaCaricata = archivioCaricato.getAule().iterator().next();
        assertEquals(aula.getCodice(), aulaCaricata.getCodice(), "Il codice dell'aula H deve essere ripristinato");
        assertEquals(aula.getNome(), aulaCaricata.getNome(), "Il nome dell'aula H deve essere ripristinato");
        assertEquals(aula.getEdificio(), aulaCaricata.getEdificio(), "L'edificio E2 deve essere ripristinato");
        assertEquals(aula.getPiano(), aulaCaricata.getPiano(), "Il piano dell'aula deve essere ripristinato");
        assertEquals(aula.getCapienza(), aulaCaricata.getCapienza(), "La capienza dell'aula deve essere ripristinata");

        Docente docenteCaricato = archivioCaricato.getDocenti().iterator().next();
        assertEquals(docente.getEmail(), docenteCaricato.getEmail(), "L'e-mail della docente deve essere ripristinata");
        assertEquals(docente.getNome(), docenteCaricato.getNome(), "Il nome Maria deve essere ripristinato");
        assertEquals(docente.getCognome(), docenteCaricato.getCognome(), "Il cognome Maddaloni deve essere ripristinato");
    }
    
    /**
     * @brief Verifica che salva() crei automaticamente le eventuali cartelle intermedie mancanti.
     */
    @Test
    public void testSalvaCreaCartelleMancanti() throws Exception {
        // Preparazione: definiamo un percorso annidato dentro sottocartelle non ancora esistenti
        Path percorsoAnnidato = cartellaTest.resolve("dati/sottocartella/archivio.dat");
        GestorePersistenza gestoreAnnidato = new GestorePersistenza(percorsoAnnidato);

        // Esecuzione: salviamo un archivio vuoto
        gestoreAnnidato.salva(new Archivio());

        // Verifica: cartelle intermedie e file devono essere stati creati
        assertTrue(Files.exists(percorsoAnnidato),
                "salva() deve creare automaticamente le cartelle padre mancanti e il file");
    }
    
    /**
     * @brief Verifica che carica() sollevi ErrorePersistenzaException su file corrotto senza sovrascriverlo (UC1 flusso 4a, FI6.2c).
     */
    @Test
    public void testCaricaFileCorrottoNonSovrascrive() throws Exception {
        // Preparazione: scriviamo byte casuali non validi sul file di archivio predisposto da setUp()
        byte[] contenutoCorrotto = "Contenuto non valido e corrotto".getBytes(StandardCharsets.UTF_8);
        Files.write(fileArchivio, contenutoCorrotto);

        // Esecuzione e verifica: carica() deve fallire con ErrorePersistenzaException
        assertThrows(ErrorePersistenzaException.class,
                () -> gestore.carica(),
                "Un file corrotto deve sollevare ErrorePersistenzaException");

        // Verifica integrita': il file danneggiato su disco non deve essere stato sovrascritto ne' eliminato
        assertTrue(Files.exists(fileArchivio), "Il file corrotto non deve essere eliminato");
        assertArrayEquals(contenutoCorrotto, Files.readAllBytes(fileArchivio),
                "Il contenuto del file corrotto su disco deve restare inalterato");
    }
    
    /**
     * @brief Verifica che carica() sollevi ErrorePersistenzaException se il file contiene un oggetto diverso da Archivio (UC1 flusso 4a).
     */
    @Test
    public void testCaricaFileConTipoOggettoErrato() throws Exception {
        // Preparazione: serializziamo una semplice String al posto di un oggetto Archivio
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(fileArchivio))) {
            out.writeObject("Non sono un Archivio");
        }

        // Esecuzione e verifica: il controllo instanceof Archivio deve bloccare il caricamento
        assertThrows(ErrorePersistenzaException.class,
                () -> gestore.carica(),
                "Un file contenente un oggetto diverso da Archivio deve sollevare ErrorePersistenzaException");
    }
    
    /**
     * @brief Verifica che carica() sollevi ErrorePersistenzaException se l'archivio ha riferimenti incoerenti (UC1 flusso 4b, FI6.2c).
     */
    @Test
    public void testCaricaArchivioIncoerenteNonSovrascrive() throws Exception {
        // Preparazione: salviamo uno stub di Archivio il cui metodo isCoerente() restituisce false
        gestore.salva(new ArchivioIncoerenteStub());
        byte[] byteOriginali = Files.readAllBytes(fileArchivio);

        // Esecuzione e verifica: carica() deve rilevare l'incoerenza e bloccare l'avvio
        assertThrows(ErrorePersistenzaException.class,
                () -> gestore.carica(),
                "Un archivio con riferimenti incoerenti deve sollevare ErrorePersistenzaException");

        // Verifica: il file esistente non viene sovrascritto
        assertArrayEquals(byteOriginali, Files.readAllBytes(fileArchivio),
                "In caso di dati incoerenti il file su disco deve restare intatto");
    }
    
    /**
     * @brief Verifica che carica() sollevi ErrorePersistenzaException se il percorso punta a una cartella invece che a un file (UC1 flusso 3a).
     */
    @Test
    public void testCaricaPercorsoNonValido() {
        // Preparazione: passiamo il percorso della cartella invece di un file regolare
        GestorePersistenza gestoreSuCartella = new GestorePersistenza(cartellaTest);

        // Esecuzione e verifica: deve fallire perche' il percorso non e' un file regolare
        assertThrows(ErrorePersistenzaException.class,
                () -> gestoreSuCartella.carica(),
                "Passare una directory al posto del file deve sollevare ErrorePersistenzaException");
    }
    
    /**
     * @brief Verifica che in caso di errore di apertura in scrittura il file precedente resti integro (UC19 flusso 2a, FI6.3b, NF4).
     */
    @Test
    public void testSalvaSuFileInSolaLetturaPreservaPrecedente() throws Exception {
        // Preparazione: salviamo prima un archivio valido con Aula H (Edificio E2)
        Archivio archivioValido = new Archivio();
        Aula aulaOriginale = new Aula("H", "Aula H", "Edificio E2", 1, 80);
        archivioValido.aggiungiAula(aulaOriginale);
        gestore.salva(archivioValido);

        // Rendiamo il file di sola lettura per impedire l'apertura dello stream in scrittura
        assertTrue(fileArchivio.toFile().setReadOnly(),
                "Il file di prova deve poter essere impostato in sola lettura");

        try {
            // Prepariamo un secondo archivio modificato
            Archivio archivioModificato = new Archivio();
            archivioModificato.aggiungiAula(new Aula("P1", "Aula P1", "Edificio E2", 2, 100));

            // Esecuzione e verifica: il tentativo di salvataggio deve fallire con ErrorePersistenzaException
            assertThrows(ErrorePersistenzaException.class,
                    () -> gestore.salva(archivioModificato),
                    "Il salvataggio su file in sola lettura deve sollevare ErrorePersistenzaException");

            // Verifica integrita': ricaricando l'archivio dobbiamo trovare ancora i dati originali (Aula H)
            Archivio archivioRicaricato = gestore.carica();
            assertEquals(1, archivioRicaricato.getAule().size());
            Aula aulaRicaricata = archivioRicaricato.getAule().iterator().next();
            assertEquals(aulaOriginale.getCodice(), aulaRicaricata.getCodice(),
                    "Il file preesistente deve restare integro se la scrittura non puo' avviarsi");
            assertEquals(aulaOriginale.getNome(), aulaRicaricata.getNome(),
                    "I dati dell'aula preesistente non devono essere alterati");
        } finally {
            // Ripristiniamo i permessi di scrittura per consentire a JUnit di eliminare la cartella a fine test
            fileArchivio.toFile().setWritable(true);
        }
    }
}
