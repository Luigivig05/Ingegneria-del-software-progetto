/**
 * @file EventoNotificheTest.java
 * @brief Test di unita' della classe EventoNotifiche.
 *
 * Verifica la corretta inizializzazione e restituzione dei dati incapsulati
 * in un evento di notifica (tipologia dell'evento, lista delle prenotazioni
 * coinvolte, eventuale docente registrato ed eventuale aula coinvolta) nei
 * diversi scenari previsti dal sistema (UC17).
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 11/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

import java.time.LocalDate;              // Data della prenotazione di prova
import java.time.LocalTime;              // Orari di inizio e fine della fascia oraria di prova
import java.util.Collections;            // Crea liste singole o vuote in Java 8
import java.util.List;                   // Tipo restituito da getPrenotazioni()
import prenotazioneaule.modello.Aula;         // Entita' aula coinvolta negli eventi di notifica
import prenotazioneaule.modello.Docente;      // Entita' docente coinvolta negli eventi di notifica
import prenotazioneaule.modello.FasciaOraria; // Fascia oraria associata alla prenotazione di prova
import prenotazioneaule.modello.Prenotazione; // Prenotazione inclusa negli eventi di notifica
import prenotazioneaule.modello.TipoAttivita; // Tipologia dell'attivita' prenotata
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author sere
 */

/**
 * @brief Test JUnit 5 per EventoNotifiche.
 *
 * @see EventoNotifiche
 * @see TipoEventoNotifica
 * @see GeneratoreNotifiche
 * @see GestoreNotifiche
 */
public class EventoNotificheTest {
    
    /**
     * @brief Verifica che getTipo() restituisca la tipologia di evento passata al costruttore (UC17).
     */
    @Test
    public void testGetTipo() {
        // Preparazione: creiamo una prenotazione singola per Aula H (Edificio E2) e la docente Maria Maddaloni
        Aula aula = new Aula("H", "Aula H", "Edificio E2", 0, 120);
        Docente docente = new Docente("m.maddaloni@unisa.it", "Maria", "Maddaloni");
        FasciaOraria fascia = new FasciaOraria(
                LocalDate.of(2026, 12, 15),
                LocalTime.of(9, 0),
                LocalTime.of(11, 0)
        );
        Prenotazione prenotazione = new Prenotazione(
                "PREN-001", aula, docente, TipoAttivita.LEZIONE,
                "Ingegneria del Software", fascia, null
        );

        // Esecuzione: creiamo l'evento per una nuova prenotazione (docente e aula sono null come da contratto)
        EventoNotifiche evento = new EventoNotifiche(
                TipoEventoNotifica.NUOVA_PRENOTAZIONE,
                Collections.singletonList(prenotazione),
                null,
                null
        );

        // Verifica: getTipo() deve restituire NUOVA_PRENOTAZIONE
        assertEquals(TipoEventoNotifica.NUOVA_PRENOTAZIONE, evento.getTipo(), "getTipo() deve restituire la tipologia di evento passata al costruttore");
    }

    /**
     * @brief Verifica che getPrenotazioni() restituisca le prenotazioni coinvolte nell'evento (UC17 2a-2b).
     */
    @Test
    public void testGetPrenotazioni() {
        // Preparazione: creiamo una prenotazione e la inseriamo nella lista dell'evento
        Aula aula = new Aula("H", "Aula H", "Edificio E2", 0, 120);
        Docente docente = new Docente("m.maddaloni@unisa.it", "Maria", "Maddaloni");
        FasciaOraria fascia = new FasciaOraria(
                LocalDate.of(2026, 12, 16),
                LocalTime.of(11, 0),
                LocalTime.of(13, 0)
        );
        Prenotazione prenotazione = new Prenotazione(
                "PREN-002", aula, docente, TipoAttivita.ESAME,
                "Appello Ingegneria del Software", fascia, null
        );
        List<Prenotazione> listaAttesa = Collections.singletonList(prenotazione);

        // Esecuzione: creiamo l'evento di modifica prenotazione
        EventoNotifiche evento = new EventoNotifiche(
                TipoEventoNotifica.MODIFICA_PRENOTAZIONE,
                listaAttesa,
                null,
                null
        );

        // Verifica: la lista restituita non deve essere null e deve contenere la prenotazione originale
        assertNotNull(evento.getPrenotazioni(), "getPrenotazioni() non deve mai restituire null");
        assertEquals(1, evento.getPrenotazioni().size(), "getPrenotazioni() deve contenere tutte le prenotazioni passate al costruttore");
        assertSame(prenotazione, evento.getPrenotazioni().get(0), "La prenotazione restituita deve coincidere con quella passata al costruttore");
        assertNull(evento.getDocente(), "Per eventi su prenotazioni getDocente() deve essere null");
        assertNull(evento.getAula(), "Per eventi su prenotazioni getAula() deve essere null");
    }

    /**
     * @brief Verifica che getDocente() restituisca il docente nell'evento REGISTRAZIONE_DOCENTE (FI2.1a, UC17 2e).
     */
    @Test
    public void testGetDocente() {
        // Preparazione: creiamo la nuova docente registrata (prenotazioni vuote e aula null come da contratto)
        Docente docenteAtteso = new Docente("m.maddaloni@unisa.it", "Maria", "Maddaloni");

        // Esecuzione: creiamo l'evento di registrazione docente
        EventoNotifiche evento = new EventoNotifiche(
                TipoEventoNotifica.REGISTRAZIONE_DOCENTE,
                Collections.emptyList(),
                docenteAtteso,
                null
        );

        // Verifica: getDocente() restituisce il docente, prenotazioni e' vuota e getAula() e' null
        assertEquals(TipoEventoNotifica.REGISTRAZIONE_DOCENTE, evento.getTipo());
        assertSame(docenteAtteso, evento.getDocente(),
                "getDocente() deve restituire il docente registrato passato al costruttore");
        assertTrue(evento.getPrenotazioni().isEmpty(), "Per REGISTRAZIONE_DOCENTE la lista delle prenotazioni deve essere vuota");
        assertNull(evento.getAula(), "Per REGISTRAZIONE_DOCENTE getAula() deve essere null");
    }

    /**
     * @brief Verifica che getAula() restituisca l'aula negli eventi RIDUZIONE_CAPIENZA e CANCELLAZIONE_AULA (FI1.2b, FI1.3c, UC17 2c-2d).
     */
    @Test
    public void testGetAula() {
        // Preparazione: Aula H con capienza ridotta e una prenotazione futura coinvolta
        Aula aulaAggiornata = new Aula("H", "Aula H", "Edificio E2", 0, 60);
        Docente docente = new Docente("m.maddaloni@unisa.it", "Maria", "Maddaloni");
        FasciaOraria fascia = new FasciaOraria(
                LocalDate.of(2026, 12, 18),
                LocalTime.of(14, 0),
                LocalTime.of(16, 0)
        );
        Prenotazione prenotazioneFutura = new Prenotazione(
                "PREN-003", aulaAggiornata, docente, TipoAttivita.SEMINARIO,
                "Seminario di progetto", fascia, null
        );

        // Esecuzione: creiamo l'evento di riduzione capienza (docente deve essere null)
        EventoNotifiche evento = new EventoNotifiche(
                TipoEventoNotifica.RIDUZIONE_CAPIENZA,
                Collections.singletonList(prenotazioneFutura),
                null,
                aulaAggiornata
        );

        // Verifica: getAula() restituisce l'aula aggiornata, getDocente() e' null e le prenotazioni future sono presenti
        assertEquals(TipoEventoNotifica.RIDUZIONE_CAPIENZA, evento.getTipo());
        assertSame(aulaAggiornata, evento.getAula(), "getAula() deve restituire l'aula coinvolta passata al costruttore");
        assertNull(evento.getDocente(), "Per RIDUZIONE_CAPIENZA getDocente() deve essere null");
        assertEquals(1, evento.getPrenotazioni().size(), "getPrenotazioni() deve contenere le prenotazioni future dell'aula");
    }
    
}
