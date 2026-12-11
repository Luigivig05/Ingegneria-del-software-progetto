/**
 * @file GeneratoreNotificheTest.java
 * @brief Test di unita' della classe GeneratoreNotifiche.
 *
 * Verifica la composizione delle e-mail di notifica destinate ai docenti per
 * tutte e 7 le tipologie di evento previste dal sistema (UC17, NF2, NF10):
 * nuova prenotazione singola, serie ricorrente, modifica e cancellazione
 * (singola e ricorrente), riduzione capienza aula, cancellazione aula con
 * raggruppamento per docente distinto e registrazione nuovo docente.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 11/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

import java.time.LocalDate;              // Date delle prenotazioni di prova
import java.time.LocalTime;              // Orari di inizio e fine delle fasce orarie di prova
import java.util.Arrays;                 // Crea liste di piu' prenotazioni in Java 8
import java.util.Collections;            // Crea liste singole o vuote in Java 8
import java.util.List;                   // Liste di Prenotazione in ingresso ed Email in uscita
import prenotazioneaule.modello.Aula;         // Entita' aula coinvolta negli eventi di notifica
import prenotazioneaule.modello.Docente;      // Entita' docente destinatario delle notifiche
import prenotazioneaule.modello.FasciaOraria; // Fascia oraria associata a ciascuna prenotazione
import prenotazioneaule.modello.Prenotazione; // Prenotazione singola o occorrenza di serie ricorrente
import prenotazioneaule.modello.TipoAttivita; // Tipologia dell'attivita' prenotata
import prenotazioneaule.notifiche.Email;      // Messaggio e-mail restituito da GeneratoreNotifiche
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author sere
 */

/**
 * @brief Suite di test JUnit 5 per GeneratoreNotifiche.
 *
 * @see GeneratoreNotifiche
 * @see EventoNotifiche
 * @see TipoEventoNotifica
 * @see Email
 */
public class GeneratoreNotificheTest {
    
    // Metodi privati di supporto per creare dati di prova coerenti e senza duplicazioni

    private Aula creaAulaH() {
        return new Aula("H", "Aula H", "Edificio E2", 0, 120);
    }

    private Docente creaDocenteMaddaloni() {
        return new Docente("m.maddaloni@unisa.it", "Maria", "Maddaloni");
    }

    private Docente creaDocenteRossi() {
        return new Docente("l.rossi@unisa.it", "Luigi", "Rossi");
    }

    private Prenotazione creaPrenotazione(String codice, Aula aula, Docente docente,
                                          TipoAttivita tipo, String denominazione,
                                          LocalDate data, LocalTime inizio, LocalTime fine) {
        FasciaOraria fascia = new FasciaOraria(data, inizio, fine);
        return new Prenotazione(codice, aula, docente, tipo, denominazione, fascia, null);
    }

    /**
     * @brief Verifica la composizione dell'e-mail per una nuova prenotazione singola (UC12 passo 9, UC17 2a, FI3.6a).
     */
    @Test
    public void testPrenotazione() {
        // Preparazione: evento NUOVA_PRENOTAZIONE con una singola prenotazione in Aula H
        GeneratoreNotifiche generatore = new GeneratoreNotifiche();
        Aula aula = creaAulaH();
        Docente docente = creaDocenteMaddaloni();
        Prenotazione p = creaPrenotazione(
                "PREN-001", aula, docente, TipoAttivita.LEZIONE,
                "Ingegneria del Software",
                LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), LocalTime.of(11, 0)
        );
        EventoNotifiche evento = new EventoNotifiche(
                TipoEventoNotifica.NUOVA_PRENOTAZIONE,
                Collections.singletonList(p),
                null,
                null
        );

        // Esecuzione: generiamo la lista delle e-mail
        List<Email> emails = generatore.prenotazione(evento);

        // Verifica: una sola e-mail al docente responsabile con tutti gli 8 dati previsti da UC17 2a
        assertEquals(1, emails.size(), "Deve essere generata una sola e-mail per la prenotazione singola");
        Email email = emails.get(0);
        assertEquals("m.maddaloni@unisa.it", email.getDestinatario());
        assertTrue(email.getOggetto().contains("PREN-001"));
        assertTrue(email.getOggetto().contains("Ingegneria del Software"));

        String corpo = email.getCorpo();
        assertTrue(corpo.contains("PREN-001"), "Il corpo deve riportare il codice prenotazione");
        assertTrue(corpo.contains("Aula H"), "Il corpo deve riportare il nome dell'aula");
        assertTrue(corpo.contains("Edificio E2"), "Il corpo deve riportare l'edificio dell'aula");
        assertTrue(corpo.contains("Lezione"), "Il corpo deve riportare il tipo di attivita'");
        assertTrue(corpo.contains("Ingegneria del Software"), "Il corpo deve riportare la denominazione");
        assertTrue(corpo.contains("15/12/2026"), "Il corpo deve riportare la data formattata");
        assertTrue(corpo.contains("09:00"), "Il corpo deve riportare l'ora di inizio");
        assertTrue(corpo.contains("11:00"), "Il corpo deve riportare l'ora di fine");
        assertTrue(corpo.contains("Maria Maddaloni"), "Il corpo deve riportare il docente responsabile");
    }

    /**
     * @brief Verifica la composizione dell'unica e-mail riepilogativa per una serie ricorrente (UC13 passo 14, UC17 2b, FI3.6a).
     */
    @Test
    public void testSerie() {
        // Preparazione: serie ricorrente con 3 occorrenze effettivamente salvate
        GeneratoreNotifiche generatore = new GeneratoreNotifiche();
        Aula aula = creaAulaH();
        Docente docente = creaDocenteMaddaloni();
        Prenotazione p1 = creaPrenotazione(
                "PREN-010", aula, docente, TipoAttivita.LEZIONE, "Programmazione ad Oggetti",
                LocalDate.of(2026, 12, 15), LocalTime.of(11, 0), LocalTime.of(13, 0)
        );
        Prenotazione p2 = creaPrenotazione(
                "PREN-011", aula, docente, TipoAttivita.LEZIONE, "Programmazione ad Oggetti",
                LocalDate.of(2026, 12, 22), LocalTime.of(11, 0), LocalTime.of(13, 0)
        );
        Prenotazione p3 = creaPrenotazione(
                "PREN-012", aula, docente, TipoAttivita.LEZIONE, "Programmazione ad Oggetti",
                LocalDate.of(2027, 1, 12), LocalTime.of(11, 0), LocalTime.of(13, 0)
        );
        EventoNotifiche evento = new EventoNotifiche(
                TipoEventoNotifica.SERIE_RICORRENTE,
                Arrays.asList(p1, p2, p3),
                null,
                null
        );

        // Esecuzione: generiamo l'e-mail riepilogativa
        List<Email> emails = generatore.serie(evento);

        // Verifica: un'unica e-mail con tutte le date registrate, aula, attivita', orari e docente
        assertEquals(1, emails.size(), "Per una serie ricorrente deve essere composta un'unica e-mail riepilogativa");
        Email email = emails.get(0);
        assertEquals("m.maddaloni@unisa.it", email.getDestinatario());
        assertTrue(email.getOggetto().contains("Programmazione ad Oggetti"));

        String corpo = email.getCorpo();
        assertTrue(corpo.contains("Aula H"));
        assertTrue(corpo.contains("Lezione"));
        assertTrue(corpo.contains("Programmazione ad Oggetti"));
        assertTrue(corpo.contains("15/12/2026"), "Il riepilogo deve includere la prima data");
        assertTrue(corpo.contains("22/12/2026"), "Il riepilogo deve includere la seconda data");
        assertTrue(corpo.contains("12/01/2027"), "Il riepilogo deve includere la terza data");
        assertTrue(corpo.contains("11:00"));
        assertTrue(corpo.contains("13:00"));
        assertTrue(corpo.contains("Maria Maddaloni"));
    }

    /**
     * @brief Verifica la composizione dell'e-mail per la modifica di una prenotazione singola (UC18 passo 10, UC17 2a, FI7.4a).
     */
    @Test
    public void testModificaPrenotazione() {
        // Preparazione: evento MODIFICA_PRENOTAZIONE con una sola prenotazione aggiornata
        GeneratoreNotifiche generatore = new GeneratoreNotifiche();
        Aula aula = creaAulaH();
        Docente docente = creaDocenteMaddaloni();
        Prenotazione p = creaPrenotazione(
                "PREN-020", aula, docente, TipoAttivita.ESAME,
                "Appello Ingegneria del Software",
                LocalDate.of(2026, 12, 18), LocalTime.of(14, 0), LocalTime.of(17, 0)
        );
        EventoNotifiche evento = new EventoNotifiche(
                TipoEventoNotifica.MODIFICA_PRENOTAZIONE,
                Collections.singletonList(p),
                null,
                null
        );

        // Esecuzione: generiamo l'e-mail di conferma modifica
        List<Email> emails = generatore.modificaPrenotazione(evento);

        // Verifica: 1 e-mail con codice e dati aggiornati della singola prenotazione
        assertEquals(1, emails.size());
        Email email = emails.get(0);
        assertEquals("m.maddaloni@unisa.it", email.getDestinatario());
        assertTrue(email.getOggetto().contains("Modifica prenotazione PREN-020"));
        assertTrue(email.getCorpo().contains("PREN-020"));
        assertTrue(email.getCorpo().contains("Esame"));
        assertTrue(email.getCorpo().contains("18/12/2026"));
        assertTrue(email.getCorpo().contains("14:00"));
        assertTrue(email.getCorpo().contains("17:00"));
    }

    /**
     * @brief Verifica la composizione dell'e-mail riepilogativa per la modifica delle occorrenze future di una serie (UC18, UC17 2b, FI7.4a).
     */
    @Test
    public void testModificaPrenotazioneSerie() {
        // Preparazione: evento MODIFICA_PRENOTAZIONE con due occorrenze future aggiornate
        GeneratoreNotifiche generatore = new GeneratoreNotifiche();
        Aula aula = creaAulaH();
        Docente docente = creaDocenteMaddaloni();
        Prenotazione p1 = creaPrenotazione(
                "PREN-021", aula, docente, TipoAttivita.SEMINARIO, "Seminario AI",
                LocalDate.of(2026, 12, 19), LocalTime.of(15, 0), LocalTime.of(17, 0)
        );
        Prenotazione p2 = creaPrenotazione(
                "PREN-022", aula, docente, TipoAttivita.SEMINARIO, "Seminario AI",
                LocalDate.of(2026, 12, 26), LocalTime.of(15, 0), LocalTime.of(17, 0)
        );
        EventoNotifiche evento = new EventoNotifiche(
                TipoEventoNotifica.MODIFICA_PRENOTAZIONE,
                Arrays.asList(p1, p2),
                null,
                null
        );

        // Esecuzione
        List<Email> emails = generatore.modificaPrenotazione(evento);

        // Verifica: e-mail riepilogativa unica con entrambe le date modificate
        assertEquals(1, emails.size());
        String corpo = emails.get(0).getCorpo();
        assertTrue(corpo.contains("Date modificate"));
        assertTrue(corpo.contains("19/12/2026"));
        assertTrue(corpo.contains("26/12/2026"));
        assertTrue(corpo.contains("Seminario AI"));
    }

    /**
     * @brief Verifica la composizione dell'e-mail per la cancellazione di una prenotazione singola (UC15 passo 5, UC17 2a, FI4.4a).
     */
    @Test
    public void testCancellazionePrenotazione() {
        // Preparazione: evento CANCELLAZIONE_PRENOTAZIONE con una sola prenotazione
        GeneratoreNotifiche generatore = new GeneratoreNotifiche();
        Aula aula = creaAulaH();
        Docente docente = creaDocenteMaddaloni();
        Prenotazione p = creaPrenotazione(
                "PREN-030", aula, docente, TipoAttivita.ALTRO,
                "Riunione di Dipartimento",
                LocalDate.of(2026, 12, 20), LocalTime.of(10, 0), LocalTime.of(12, 0)
        );
        EventoNotifiche evento = new EventoNotifiche(
                TipoEventoNotifica.CANCELLAZIONE_PRENOTAZIONE,
                Collections.singletonList(p),
                null,
                null
        );

        // Esecuzione
        List<Email> emails = generatore.cancellazionePrenotazione(evento);

        // Verifica: 1 e-mail con codice e dettagli della prenotazione cancellata
        assertEquals(1, emails.size());
        Email email = emails.get(0);
        assertEquals("m.maddaloni@unisa.it", email.getDestinatario());
        assertTrue(email.getOggetto().contains("Cancellazione prenotazione PREN-030"));
        assertTrue(email.getCorpo().contains("PREN-030"));
        assertTrue(email.getCorpo().contains("Riunione di Dipartimento"));
        assertTrue(email.getCorpo().contains("20/12/2026"));
    }

    /**
     * @brief Verifica la composizione dell'e-mail riepilogativa per la cancellazione delle occorrenze future di una serie (UC16 passo 6, UC17 2b, FI4.4a).
     */
    @Test
    public void testCancellazionePrenotazioneSerie() {
        // Preparazione: evento CANCELLAZIONE_PRENOTAZIONE con due occorrenze future di una serie
        GeneratoreNotifiche generatore = new GeneratoreNotifiche();
        Aula aula = creaAulaH();
        Docente docente = creaDocenteMaddaloni();
        Prenotazione p1 = creaPrenotazione(
                "PREN-031", aula, docente, TipoAttivita.LEZIONE, "Basi di Dati",
                LocalDate.of(2026, 12, 21), LocalTime.of(9, 0), LocalTime.of(11, 0)
        );
        Prenotazione p2 = creaPrenotazione(
                "PREN-032", aula, docente, TipoAttivita.LEZIONE, "Basi di Dati",
                LocalDate.of(2026, 12, 28), LocalTime.of(9, 0), LocalTime.of(11, 0)
        );
        EventoNotifiche evento = new EventoNotifiche(
                TipoEventoNotifica.CANCELLAZIONE_PRENOTAZIONE,
                Arrays.asList(p1, p2),
                null,
                null
        );

        // Esecuzione
        List<Email> emails = generatore.cancellazionePrenotazione(evento);

        // Verifica: e-mail riepilogativa unica con entrambe le date cancellate
        assertEquals(1, emails.size());
        String corpo = emails.get(0).getCorpo();
        assertTrue(corpo.contains("Date cancellate"));
        assertTrue(corpo.contains("21/12/2026"));
        assertTrue(corpo.contains("28/12/2026"));
        assertTrue(corpo.contains("Basi di Dati"));
    }

    /**
     * @brief Verifica la composizione di una e-mail per ciascun docente distinto in caso di riduzione capienza (UC3 flusso 6a, UC17 2c, FI1.2b).
     */
    @Test
    public void testRiduzioneCapienza() {
        // Preparazione: Aula H ridotta a 60 posti con 2 prenotazioni di Maddaloni e 1 di Rossi
        GeneratoreNotifiche generatore = new GeneratoreNotifiche();
        Aula aulaAggiornata = new Aula("H", "Aula H", "Edificio E2", 0, 60);
        Docente maddaloni = creaDocenteMaddaloni();
        Docente rossi = creaDocenteRossi();

        Prenotazione pMaddaloni1 = creaPrenotazione(
                "PREN-040", aulaAggiornata, maddaloni, TipoAttivita.LEZIONE, "Ingegneria del Software",
                LocalDate.of(2026, 12, 22), LocalTime.of(9, 0), LocalTime.of(11, 0)
        );
        Prenotazione pRossi = creaPrenotazione(
                "PREN-041", aulaAggiornata, rossi, TipoAttivita.ESAME, "Appello Reti",
                LocalDate.of(2026, 12, 23), LocalTime.of(10, 0), LocalTime.of(13, 0)
        );
        Prenotazione pMaddaloni2 = creaPrenotazione(
                "PREN-042", aulaAggiornata, maddaloni, TipoAttivita.SEMINARIO, "Seminario Cloud",
                LocalDate.of(2026, 12, 24), LocalTime.of(15, 0), LocalTime.of(17, 0)
        );

        EventoNotifiche evento = new EventoNotifiche(
                TipoEventoNotifica.RIDUZIONE_CAPIENZA,
                Arrays.asList(pMaddaloni1, pRossi, pMaddaloni2),
                null,
                aulaAggiornata
        );

        // Esecuzione
        List<Email> emails = generatore.riduzioneCapienza(evento);

        // Verifica: esattamente 2 e-mail (una per docente distinto), ciascuna solo con le proprie prenotazioni
        assertEquals(2, emails.size(), "Deve essere generata esattamente una e-mail per ciascun docente distinto");

        Email emailMaddaloni = emails.get(0);
        assertEquals("m.maddaloni@unisa.it", emailMaddaloni.getDestinatario());
        assertTrue(emailMaddaloni.getCorpo().contains("60 posti"), "Deve riportare la nuova capienza dell'aula");
        assertTrue(emailMaddaloni.getCorpo().contains("PREN-040"));
        assertTrue(emailMaddaloni.getCorpo().contains("PREN-042"));
        assertFalse(emailMaddaloni.getCorpo().contains("PREN-041"),
                "L'e-mail di Maddaloni non deve includere le prenotazioni di un altro docente");

        Email emailRossi = emails.get(1);
        assertEquals("l.rossi@unisa.it", emailRossi.getDestinatario());
        assertTrue(emailRossi.getCorpo().contains("60 posti"));
        assertTrue(emailRossi.getCorpo().contains("PREN-041"));
        assertFalse(emailRossi.getCorpo().contains("PREN-040"),
                "L'e-mail di Rossi non deve includere le prenotazioni di un altro docente");
    }

    /**
     * @brief Verifica la composizione di una e-mail per ciascun docente distinto in caso di cancellazione aula (UC4 flusso 8a, UC17 2d, FI1.3c).
     */
    @Test
    public void testCancellazioneAula() {
        // Preparazione: Aula H eliminata con prenotazioni future rimosse per Maddaloni e Rossi
        GeneratoreNotifiche generatore = new GeneratoreNotifiche();
        Aula aulaCancellata = creaAulaH();
        Docente maddaloni = creaDocenteMaddaloni();
        Docente rossi = creaDocenteRossi();

        Prenotazione pMaddaloni = creaPrenotazione(
                "PREN-050", aulaCancellata, maddaloni, TipoAttivita.LEZIONE, "Ingegneria del Software",
                LocalDate.of(2026, 12, 27), LocalTime.of(9, 0), LocalTime.of(11, 0)
        );
        Prenotazione pRossi = creaPrenotazione(
                "PREN-051", aulaCancellata, rossi, TipoAttivita.ESAME, "Appello Sistemi Operativi",
                LocalDate.of(2026, 12, 28), LocalTime.of(14, 0), LocalTime.of(16, 0)
        );

        EventoNotifiche evento = new EventoNotifiche(
                TipoEventoNotifica.CANCELLAZIONE_AULA,
                Arrays.asList(pMaddaloni, pRossi),
                null,
                aulaCancellata
        );

        // Esecuzione
        List<Email> emails = generatore.cancellazioneAula(evento);

        // Verifica: 2 e-mail distinte con aula cancellata e sole prenotazioni rimosse del destinatario
        assertEquals(2, emails.size(), "Deve essere generata una e-mail per ciascun docente coinvolto");

        Email emailMaddaloni = emails.get(0);
        assertEquals("m.maddaloni@unisa.it", emailMaddaloni.getDestinatario());
        assertTrue(emailMaddaloni.getCorpo().contains("Aula H"));
        assertTrue(emailMaddaloni.getCorpo().contains("Lezione"));
        assertTrue(emailMaddaloni.getCorpo().contains("Ingegneria del Software"));
        assertTrue(emailMaddaloni.getCorpo().contains("27/12/2026"));
        assertTrue(emailMaddaloni.getCorpo().contains("09:00-11:00"));
        assertFalse(emailMaddaloni.getCorpo().contains("Appello Sistemi Operativi"));

        Email emailRossi = emails.get(1);
        assertEquals("l.rossi@unisa.it", emailRossi.getDestinatario());
        assertTrue(emailRossi.getCorpo().contains("Aula H"));
        assertTrue(emailRossi.getCorpo().contains("Esame"));
        assertTrue(emailRossi.getCorpo().contains("Appello Sistemi Operativi"));
        assertTrue(emailRossi.getCorpo().contains("28/12/2026"));
        assertTrue(emailRossi.getCorpo().contains("14:00-16:00"));
        assertFalse(emailRossi.getCorpo().contains("Ingegneria del Software"));
    }

    /**
     * @brief Verifica la composizione dell'e-mail di conferma registrazione docente (UC7 passo 8, UC17 2e, FI2.1a).
     */
    @Test
    public void testRegistrazioneDocente() {
        // Preparazione: evento REGISTRAZIONE_DOCENTE per Maria Maddaloni
        GeneratoreNotifiche generatore = new GeneratoreNotifiche();
        Docente docente = creaDocenteMaddaloni();
        EventoNotifiche evento = new EventoNotifiche(
                TipoEventoNotifica.REGISTRAZIONE_DOCENTE,
                Collections.emptyList(),
                docente,
                null
        );

        // Esecuzione
        List<Email> emails = generatore.registrazioneDocente(evento);

        // Verifica: 1 e-mail all'indirizzo istituzionale del nuovo docente con conferma registrazione
        assertEquals(1, emails.size(), "Deve essere generata una sola e-mail di conferma registrazione");
        Email email = emails.get(0);
        assertEquals("m.maddaloni@unisa.it", email.getDestinatario());
        assertTrue(email.getOggetto().contains("Conferma registrazione docente"));
        assertTrue(email.getCorpo().contains("Maria Maddaloni"));
        assertTrue(email.getCorpo().contains("m.maddaloni@unisa.it"));
    }
}
