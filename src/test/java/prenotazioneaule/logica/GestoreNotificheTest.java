/**
 * @file GestoreNotificheTest.java
 * @brief Test di unita' della classe GestoreNotifiche.
 *
 * Verifica il coordinamento tra composizione delle e-mail (GeneratoreNotifiche)
 * e recapito simulato sul file di log locale (RegistroEmail) tramite il metodo
 * generaERegistra(EventoNotifiche), controllando sia il flusso di successo
 * (UC17 passo 5, IU3.9) sia la gestione tollerante agli errori senza propagazione
 * di eccezioni ne' ritentativi (UC17 flusso 4c, NF14).
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 11/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

import java.nio.charset.StandardCharsets; // Codifica UTF-8 per leggere il file di log in Java 8
import java.nio.file.Files;               // Verifica esistenza e lettura del file di log temporaneo
import java.nio.file.Path;                // Percorso del file di log nella cartella temporanea JUnit
import java.time.LocalDate;               // Data della prenotazione di prova
import java.time.LocalTime;               // Orari della fascia oraria di prova
import java.util.Arrays;                  // Crea liste di prenotazioni in Java 8
import java.util.Collections;             // Crea liste singole o vuote in Java 8
import java.util.List;                    // Tipo parametrico usato nello stub di RegistroEmail
import java.util.concurrent.atomic.AtomicInteger; // Conta i tentativi di invio nel test di errore
import org.junit.jupiter.api.io.TempDir;  // Fornisce una directory temporanea pulita per ogni test
import prenotazioneaule.modello.Aula;         // Entita' aula usata negli eventi di prova
import prenotazioneaule.modello.Docente;      // Entita' docente destinatario delle notifiche
import prenotazioneaule.modello.FasciaOraria; // Fascia oraria della prenotazione di prova
import prenotazioneaule.modello.Prenotazione; // Prenotazione inclusa negli eventi di notifica
import prenotazioneaule.modello.TipoAttivita; // Tipologia dell'attivita' prenotata
import prenotazioneaule.notifiche.Email;      // Messaggio e-mail passato a RegistroEmail
import prenotazioneaule.notifiche.ErroreRegistrazioneEmailException; // Eccezione simulata nel flusso 4c
import prenotazioneaule.notifiche.RegistroEmail; // Componente di registrazione e-mail su file di log
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author sere
 */

/**
 * @brief Test JUnit 5 per GestoreNotifiche.
 *
 * @see GestoreNotifiche
 * @see GeneratoreNotifiche
 * @see RegistroEmail
 * @see EsitoNotifica
 */

public class GestoreNotificheTest {
    
    // Metodi privati di supporto per creare dati di prova coerenti

    private Aula creaAulaH() {
        return new Aula("H", "Aula H", "Edificio E2", 0, 120);
    }

    private Docente creaDocenteMaddaloni() {
        return new Docente("m.maddaloni@unisa.it", "Maria", "Maddaloni");
    }

    private Prenotazione creaPrenotazioneSingola() {
        Aula aula = creaAulaH();
        Docente docente = creaDocenteMaddaloni();
        FasciaOraria fascia = new FasciaOraria(
                LocalDate.of(2026, 12, 15),
                LocalTime.of(9, 0),
                LocalTime.of(11, 0)
        );
        return new Prenotazione(
                "PREN-001", aula, docente, TipoAttivita.LEZIONE,
                "Ingegneria del Software", fascia, null
        );
    }
    
    /**
     * @brief Verifica la composizione e la registrazione riuscita sul file di log (UC17 passo 5, IU3.9).
     */
    @Test
    public void testGeneraERegistra(@TempDir Path tempDir) throws Exception {
        // Preparazione: predisponiamo il file di log temporaneo, i collaboratori e un evento NUOVA_PRENOTAZIONE
        Path fileLog = tempDir.resolve("notifiche_test.log");
        GeneratoreNotifiche generatore = new GeneratoreNotifiche();
        RegistroEmail registroEmail = new RegistroEmail(fileLog);
        GestoreNotifiche gestore = new GestoreNotifiche(generatore, registroEmail);

        Prenotazione prenotazione = creaPrenotazioneSingola();
        EventoNotifiche evento = new EventoNotifiche(
                TipoEventoNotifica.NUOVA_PRENOTAZIONE,
                Collections.singletonList(prenotazione),
                null,
                null
        );

        // Esecuzione: componiamo e registriamo la notifica
        EsitoNotifica esito = gestore.generaERegistra(evento);

        // Verifica esito: deve essere positivo con il messaggio di conferma per il Segretario
        assertNotNull(esito, "generaERegistra() non deve mai restituire null");
        assertTrue(esito.isRiuscita(), "isRiuscita() deve essere true quando il log viene scritto correttamente");
        assertEquals("E-mail inviata", esito.getMessaggio(), "Il messaggio di conferma deve corrispondere a quello atteso dall'interfaccia (IU3.9)");

        // Verifica effetto sul file di log: la comunicazione deve risultare accodata nel file
        assertTrue(Files.exists(fileLog), "Il file di log deve essere creato dopo la registrazione");
        String contenutoLog = new String(Files.readAllBytes(fileLog), StandardCharsets.UTF_8);
        assertTrue(contenutoLog.contains("m.maddaloni@unisa.it"), "Il file di log deve riportare l'indirizzo istituzionale del destinatario");
        assertTrue(contenutoLog.contains("PREN-001"), "Il file di log deve riportare i dettagli della prenotazione notificata");
    }
    
    /**
     * @brief Verifica che generaERegistra() gestisca correttamente tutte le 7 tipologie di evento (UC17 2a-2e).
     */
    @Test
    public void testGeneraERegistraTutteLeTipologie(@TempDir Path tempDir) throws Exception {
        // Preparazione: file di log temporaneo e dati per i diversi tipi di evento
        Path fileLog = tempDir.resolve("tutti_eventi.log");
        GestoreNotifiche gestore = new GestoreNotifiche(
                new GeneratoreNotifiche(),
                new RegistroEmail(fileLog)
        );

        Aula aula = creaAulaH();
        Docente docente = creaDocenteMaddaloni();
        Prenotazione p1 = creaPrenotazioneSingola();
        Prenotazione p2 = new Prenotazione(
                "PREN-002", aula, docente, TipoAttivita.LEZIONE,
                "Ingegneria del Software",
                new FasciaOraria(LocalDate.of(2026, 12, 22), LocalTime.of(9, 0), LocalTime.of(11, 0)),
                null
        );

        List<EventoNotifiche> eventi = Arrays.asList(
                new EventoNotifiche(TipoEventoNotifica.REGISTRAZIONE_DOCENTE, Collections.emptyList(), docente, null),
                new EventoNotifiche(TipoEventoNotifica.NUOVA_PRENOTAZIONE, Collections.singletonList(p1), null, null),
                new EventoNotifiche(TipoEventoNotifica.MODIFICA_PRENOTAZIONE, Collections.singletonList(p1), null, null),
                new EventoNotifiche(TipoEventoNotifica.CANCELLAZIONE_PRENOTAZIONE, Collections.singletonList(p1), null, null),
                new EventoNotifiche(TipoEventoNotifica.SERIE_RICORRENTE, Arrays.asList(p1, p2), null, null),
                new EventoNotifiche(TipoEventoNotifica.RIDUZIONE_CAPIENZA, Collections.singletonList(p1), null, aula),
                new EventoNotifiche(TipoEventoNotifica.CANCELLAZIONE_AULA, Collections.singletonList(p1), null, aula)
        );

        // Esecuzione e verifica: ogni tipologia viene smistata senza eccezioni e produce esito positivo
        for (EventoNotifiche evento : eventi) {
            EsitoNotifica esito = gestore.generaERegistra(evento);
            assertTrue(esito.isRiuscita(), "La registrazione deve riuscire per la tipologia " + evento.getTipo());
            assertEquals("E-mail inviata", esito.getMessaggio());
        }
    }
    
    /**
     * @brief Verifica che in caso di ErroreRegistrazioneEmailException l'eccezione non venga propagata,
     *        non ci siano ritentativi e venga restituito un avviso chiaro senza dettagli tecnici (UC17 flusso 4c, NF14).
     */
    @Test
    public void testGeneraERegistraFallimentoLogSenzaRitentativi(@TempDir Path tempDir) {
        // Preparazione: stub di RegistroEmail che conta le chiamate e simula un errore di scrittura sul log
        AtomicInteger numeroTentativi = new AtomicInteger(0);
        RegistroEmail registroDifettoso = new RegistroEmail(tempDir.resolve("inaccessibile.log")) {
            @Override
            public void registraTutte(List<Email> email) throws ErroreRegistrazioneEmailException {
                numeroTentativi.incrementAndGet();
                throw new ErroreRegistrazioneEmailException("java.io.IOException: Disk full at C:\\logs\\secret.log");
            }
        };

        GestoreNotifiche gestore = new GestoreNotifiche(new GeneratoreNotifiche(), registroDifettoso);
        EventoNotifiche evento = new EventoNotifiche(
                TipoEventoNotifica.NUOVA_PRENOTAZIONE,
                Collections.singletonList(creaPrenotazioneSingola()),
                null,
                null
        );

        // Esecuzione: il metodo non deve sollevare alcuna eccezione verso il servizio chiamante
        EsitoNotifica esito = assertDoesNotThrow(
                () -> gestore.generaERegistra(evento), "generaERegistra() non deve propagare ErroreRegistrazioneEmailException (UC17 flusso 4c)"
        );

        // Verifica: esito negativo, esattamente 1 tentativo (nessun retry) e messaggio privo di dettagli tecnici (NF14)
        assertNotNull(esito);
        assertFalse(esito.isRiuscita(), "isRiuscita() deve essere false quando la scrittura sul log fallisce");
        assertEquals(1, numeroTentativi.get(), "GestoreNotifiche non deve ritentare automaticamente l'invio in caso di errore (UC17 flusso 4c)");
        assertEquals("Prenotazione salvata correttamente, ma l'e-mail di conferma non e' stata inviata", esito.getMessaggio());
        assertFalse(esito.getMessaggio().contains("IOException"), "Il messaggio per il Segretario non deve contenere dettagli tecnici (NF14)");
        assertFalse(esito.getMessaggio().contains("secret.log"), "Il messaggio per il Segretario non deve esporre percorsi di file (NF14)");
    }
    
}
