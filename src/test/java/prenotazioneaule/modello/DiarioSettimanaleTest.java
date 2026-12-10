/**
 * @file DiarioSettimanaleTest.java
 * @brief Test di unita' della classe DiarioSettimanale.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 09/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica l'interfaccia pubblica di DiarioSettimanale (FI3.1a-FI3.1e, FI3.4a-FI3.4b).
 *
 * Copre l'inizializzazione della griglia settimanale (lunedi'-domenica, 08:00-18:00),
 * la distinzione tra aula occupata e docente impegnato in un'altra aula, la priorita'
 * dell'occupazione aula, il calcolo dinamico delle ore di fine selezionabili e i valori limite.
 */
public class DiarioSettimanaleTest {

    // Mercoledi' 16 dicembre 2026 -> settimana da lunedi' 14/12 a domenica 20/12
    private static final LocalDate MERCOLEDI = LocalDate.of(2026, 12, 16);
    private static final LocalDate LUNEDI = LocalDate.of(2026, 12, 14);
    private static final LocalDate DOMENICA = LocalDate.of(2026, 12, 20);

    private Aula aulaPrincipale;
    private Aula altraAula;
    private Docente docente;
    private DiarioSettimanale diario;

    @BeforeEach
    public void setUp() {
        aulaPrincipale = new Aula("P3", "Aula P3", "Edificio E", 1, 120);
        altraAula = new Aula("F1", "Aula F1", "Edificio F3", 0, 180);
        docente = new Docente("mrossi@unisa.it", "Mario", "Rossi");
        diario = new DiarioSettimanale(aulaPrincipale, docente, MERCOLEDI);
    }

    // =====================================================================
    // Inizializzazione della settimana e valori limite (08:00 - 18:00)
    // =====================================================================

    @Test
    public void testInizializzazioneTuttiSlotLiberiNellaSettimana() {
        // Verifica dal primo slot del lunedi' (08:00) all'ultimo della domenica (17:00)
        assertEquals(StatoSlot.LIBERO, diario.getStato(LUNEDI, LocalTime.of(8, 0)));
        assertEquals(StatoSlot.LIBERO, diario.getStato(MERCOLEDI, LocalTime.of(12, 0)));
        assertEquals(StatoSlot.LIBERO, diario.getStato(DOMENICA, LocalTime.of(17, 0)));
        assertEquals(Optional.empty(), diario.getPrenotazione(LUNEDI, LocalTime.of(8, 0)));
    }

    // =====================================================================
    // impostaSlot, getStato, getCausa e getPrenotazione
    // =====================================================================

    @Test
    public void testImpostaSlotOccupazioneAula() {
        FasciaOraria fascia = new FasciaOraria(MERCOLEDI, LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione prenAula = new Prenotazione("PREN-01", aulaPrincipale, docente,
                TipoAttivita.LEZIONE, "Ingegneria del Software", fascia, null);

        diario.impostaSlot(MERCOLEDI, LocalTime.of(9, 0), LocalTime.of(11, 0), prenAula);

        // Gli slot 09:00 e 10:00 risultano occupati dall'aula; 08:00 e 11:00 restano liberi
        assertEquals(StatoSlot.LIBERO, diario.getStato(MERCOLEDI, LocalTime.of(8, 0)));
        assertEquals(StatoSlot.AULA_OCCUPATA, diario.getStato(MERCOLEDI, LocalTime.of(9, 0)));
        assertEquals(StatoSlot.AULA_OCCUPATA, diario.getStato(MERCOLEDI, LocalTime.of(10, 0)));
        assertEquals(StatoSlot.LIBERO, diario.getStato(MERCOLEDI, LocalTime.of(11, 0)));

        assertEquals(TipoConflitto.AULA_OCCUPATA, diario.getCausa(MERCOLEDI, LocalTime.of(9, 0)));
        assertEquals(Optional.of(prenAula), diario.getPrenotazione(MERCOLEDI, LocalTime.of(10, 0)));
    }

    @Test
    public void testImpostaSlotDocenteImpegnatoInAltraAula() {
        FasciaOraria fascia = new FasciaOraria(MERCOLEDI, LocalTime.of(14, 0), LocalTime.of(16, 0));
        Prenotazione prenAltraAula = new Prenotazione("PREN-02", altraAula, docente,
                TipoAttivita.ESAME, "Appello Programmazione", fascia, null);

        diario.impostaSlot(MERCOLEDI, LocalTime.of(14, 0), LocalTime.of(16, 0), prenAltraAula);

        assertEquals(StatoSlot.DOCENTE_IMPEGNATO, diario.getStato(MERCOLEDI, LocalTime.of(14, 0)));
        assertEquals(StatoSlot.DOCENTE_IMPEGNATO, diario.getStato(MERCOLEDI, LocalTime.of(15, 0)));
        assertEquals(TipoConflitto.DOCENTE_IMPEGNATO, diario.getCausa(MERCOLEDI, LocalTime.of(14, 0)));
        assertEquals(Optional.of(prenAltraAula), diario.getPrenotazione(MERCOLEDI, LocalTime.of(15, 0)));
    }

    @Test
    public void testOccupazioneAulaHaPrioritaSuImpegnoDocente() {
        FasciaOraria fascia = new FasciaOraria(MERCOLEDI, LocalTime.of(10, 0), LocalTime.of(11, 0));
        Prenotazione prenAula = new Prenotazione("PREN-A", aulaPrincipale, docente,
                TipoAttivita.LEZIONE, "Corso A", fascia, null);
        Prenotazione prenDocente = new Prenotazione("PREN-D", altraAula, docente,
                TipoAttivita.SEMINARIO, "Seminario B", fascia, null);

        diario.impostaSlot(MERCOLEDI, LocalTime.of(10, 0), LocalTime.of(11, 0), prenAula);
        diario.impostaSlot(MERCOLEDI, LocalTime.of(10, 0), LocalTime.of(11, 0), prenDocente);

        assertEquals(StatoSlot.AULA_OCCUPATA, diario.getStato(MERCOLEDI, LocalTime.of(10, 0)));
        assertEquals(TipoConflitto.AULA_OCCUPATA, diario.getCausa(MERCOLEDI, LocalTime.of(10, 0)));
        assertEquals(Optional.of(prenAula), diario.getPrenotazione(MERCOLEDI, LocalTime.of(10, 0)));
    }

    /** Senza docente (sola consultazione) una prenotazione in un'altra aula non occupa nessuno slot. */
    @Test
    public void testDiarioSenzaDocenteIgnoraPrenotazioniDiAltreAule() {
        DiarioSettimanale consultazione = new DiarioSettimanale(aulaPrincipale, null, MERCOLEDI);
        FasciaOraria fascia = new FasciaOraria(MERCOLEDI, LocalTime.of(14, 0), LocalTime.of(16, 0));
        Prenotazione prenAltraAula = new Prenotazione("PREN-05", altraAula, docente,
                TipoAttivita.ESAME, "Appello", fascia, null);

        consultazione.impostaSlot(MERCOLEDI, LocalTime.of(14, 0), LocalTime.of(16, 0), prenAltraAula);

        assertEquals(StatoSlot.LIBERO, consultazione.getStato(MERCOLEDI, LocalTime.of(14, 0)));
    }

    /** Senza docente l'occupazione dell'aula viene comunque mostrata. */
    @Test
    public void testDiarioSenzaDocenteMostraOccupazioneAula() {
        DiarioSettimanale consultazione = new DiarioSettimanale(aulaPrincipale, null, MERCOLEDI);
        FasciaOraria fascia = new FasciaOraria(MERCOLEDI, LocalTime.of(9, 0), LocalTime.of(10, 0));
        Prenotazione prenAula = new Prenotazione("PREN-06", aulaPrincipale, docente,
                TipoAttivita.LEZIONE, "Reti", fascia, null);

        consultazione.impostaSlot(MERCOLEDI, LocalTime.of(9, 0), LocalTime.of(10, 0), prenAula);

        assertEquals(StatoSlot.AULA_OCCUPATA, consultazione.getStato(MERCOLEDI, LocalTime.of(9, 0)));
    }

    /** Condizione speciale: una prenotazione di un altro docente in un'altra aula non riguarda il diario. */
    @Test
    public void testPrenotazioneDiAltroDocenteInAltraAulaIgnorata() {
        Docente altroDocente = new Docente("lbianchi@unisa.it", "Laura", "Bianchi");
        FasciaOraria fascia = new FasciaOraria(MERCOLEDI, LocalTime.of(9, 0), LocalTime.of(10, 0));
        Prenotazione estranea = new Prenotazione("PREN-07", altraAula, altroDocente,
                TipoAttivita.LEZIONE, "Analisi", fascia, null);

        diario.impostaSlot(MERCOLEDI, LocalTime.of(9, 0), LocalTime.of(10, 0), estranea);

        assertEquals(StatoSlot.LIBERO, diario.getStato(MERCOLEDI, LocalTime.of(9, 0)));
        assertEquals(Optional.empty(), diario.getPrenotazione(MERCOLEDI, LocalTime.of(9, 0)));
    }

    /** Il confronto dell'aula non distingue maiuscole e minuscole nel codice. */
    @Test
    public void testStessaAulaConCodiceInMinuscolo() {
        Aula stessaAula = new Aula("p3", "Aula P3", "Edificio E", 1, 120);
        FasciaOraria fascia = new FasciaOraria(MERCOLEDI, LocalTime.of(9, 0), LocalTime.of(10, 0));
        Prenotazione pren = new Prenotazione("PREN-08", stessaAula, docente,
                TipoAttivita.LEZIONE, "Reti", fascia, null);

        diario.impostaSlot(MERCOLEDI, LocalTime.of(9, 0), LocalTime.of(10, 0), pren);

        assertEquals(StatoSlot.AULA_OCCUPATA, diario.getStato(MERCOLEDI, LocalTime.of(9, 0)));
    }

    // =====================================================================
    // impostaNonPrenotabile (FI3.2c, FI3.2d)
    // =====================================================================

    @Test
    public void testImpostaNonPrenotabile() {
        diario.impostaNonPrenotabile(DOMENICA, LocalTime.of(8, 0));

        assertEquals(StatoSlot.NON_PRENOTABILE, diario.getStato(DOMENICA, LocalTime.of(8, 0)));
        assertEquals(Optional.empty(), diario.getPrenotazione(DOMENICA, LocalTime.of(8, 0)));
    }

    /** Segnare uno slot non modifica gli altri slot della stessa giornata. */
    @Test
    public void testImpostaNonPrenotabileNonToccaGliAltriSlot() {
        diario.impostaNonPrenotabile(DOMENICA, LocalTime.of(8, 0));

        assertEquals(StatoSlot.LIBERO, diario.getStato(DOMENICA, LocalTime.of(9, 0)));
        assertEquals(StatoSlot.LIBERO, diario.getStato(DOMENICA, LocalTime.of(17, 0)));
    }

    /** Valore limite: anche l'ultimo slot della giornata (17:00-18:00) puo' essere reso non prenotabile. */
    @Test
    public void testImpostaNonPrenotabileUltimoSlot() {
        diario.impostaNonPrenotabile(MERCOLEDI, LocalTime.of(17, 0));
        assertEquals(StatoSlot.NON_PRENOTABILE, diario.getStato(MERCOLEDI, LocalTime.of(17, 0)));
    }

    // =====================================================================
    // getOreFineSelezionabili (FI3.1e, FI3.4a)
    // =====================================================================

    @Test
    public void testGetOreFineSelezionabiliGiornataCompletamenteLibera() {
        List<LocalTime> oreFine = diario.getOreFineSelezionabili(MERCOLEDI, LocalTime.of(15, 0));

        assertEquals(Arrays.asList(
                LocalTime.of(16, 0),
                LocalTime.of(17, 0),
                LocalTime.of(18, 0)
        ), oreFine);
    }

    @Test
    public void testGetOreFineSelezionabiliSiInterrompePrimaDiSlotOccupato() {
        FasciaOraria fascia = new FasciaOraria(MERCOLEDI, LocalTime.of(11, 0), LocalTime.of(13, 0));
        Prenotazione pren = new Prenotazione("PREN-03", aulaPrincipale, docente,
                TipoAttivita.LEZIONE, "Basi di Dati", fascia, null);
        diario.impostaSlot(MERCOLEDI, LocalTime.of(11, 0), LocalTime.of(13, 0), pren);

        // Partendo dalle 09:00, ci si ferma alle 11:00 perche' lo slot 11:00-12:00 e' occupato
        List<LocalTime> oreFine = diario.getOreFineSelezionabili(MERCOLEDI, LocalTime.of(9, 0));

        assertEquals(Arrays.asList(
                LocalTime.of(10, 0),
                LocalTime.of(11, 0)
        ), oreFine);
    }

    @Test
    public void testGetOreFineSelezionabiliUltimoSlotPrimaDiChiusura() {
        List<LocalTime> oreFine = diario.getOreFineSelezionabili(MERCOLEDI, LocalTime.of(17, 0));
        assertEquals(Collections.singletonList(LocalTime.of(18, 0)), oreFine);
    }

    /** Da uno slot libero, la selezione si ferma prima di uno slot non prenotabile. */
    @Test
    public void testGetOreFineSelezionabiliSiInterrompePrimaDiSlotNonPrenotabile() {
        diario.impostaNonPrenotabile(MERCOLEDI, LocalTime.of(12, 0));

        List<LocalTime> oreFine = diario.getOreFineSelezionabili(MERCOLEDI, LocalTime.of(10, 0));

        assertEquals(Arrays.asList(
                LocalTime.of(11, 0),
                LocalTime.of(12, 0)
        ), oreFine);
    }
}