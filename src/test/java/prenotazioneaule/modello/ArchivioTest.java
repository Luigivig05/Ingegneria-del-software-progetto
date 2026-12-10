/**
 * @file ArchivioTest.java
 * @brief Test di unita' della classe Archivio.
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica l'interfaccia pubblica di Archivio (ED4.1, FI6.1a, FI6.2a).
 *
 * Copre l'inizializzazione, le operazioni CRUD e l'univocita' su aule, docenti e prenotazioni,
 * la ricerca case-insensitive, la conservazione dello storico alla rimozione dalle anagrafiche,
 * il filtraggio tramite Criterio, la rimozione selettiva delle prenotazioni future,
 * la generazione dei codici progressivi, la verifica di coerenza, la copia profonda e la serializzazione.
 */
public class ArchivioTest {

    private static final LocalDate DATA_PASSATA = LocalDate.of(2026, 12, 1);
    private static final LocalDate DATA_FUTURA = LocalDate.of(2026, 12, 20);
    private static final LocalDateTime ADESSO = LocalDateTime.of(2026, 12, 10, 12, 0);

    private Archivio archivio;
    private Aula aulaP3;
    private Aula aulaF1;
    private Docente docenteRossi;
    private Docente docenteBianchi;

    @BeforeEach
    public void setUp() {
        archivio = new Archivio();
        aulaP3 = new Aula("P3", "Aula P3", "Edificio E", 1, 120);
        aulaF1 = new Aula("F1", "Aula F1", "Edificio F3", 0, 180);
        docenteRossi = new Docente("mrossi@unisa.it", "Mario", "Rossi");
        docenteBianchi = new Docente("lbianchi@unisa.it", "Laura", "Bianchi");
    }

    // =====================================================================
    // Costruttore e incapsulamento delle collezioni
    // =====================================================================

    @Test
    public void testArchivioInizialmenteVuotoEListeNonModificabili() {
        assertTrue(archivio.getAule().isEmpty());
        assertTrue(archivio.getDocenti().isEmpty());
        assertTrue(archivio.getPrenotazioni().isEmpty());

        assertThrows(UnsupportedOperationException.class, () -> archivio.getAule().add(aulaP3));
        assertThrows(UnsupportedOperationException.class, () -> archivio.getDocenti().add(docenteRossi));
        assertThrows(UnsupportedOperationException.class, () -> archivio.getPrenotazioni().clear());
    }

    // =====================================================================
    // Gestione Aule e Docenti (univocita', ricerca case-insensitive, storico)
    // =====================================================================

    @Test
    public void testAggiungiETrovaAulaCaseInsensitive() {
        archivio.aggiungiAula(aulaP3);

        assertEquals(1, archivio.getAule().size());
        assertEquals(Optional.of(aulaP3), archivio.trovaAula("p3"));
        assertEquals(Optional.empty(), archivio.trovaAula("INESISTENTE"));

        // Duplicato anche con maiuscole/minuscole diverse rifiutato
        Aula duplicata = new Aula("p3", "Altro nome", "Edificio F", 2, 80);
        assertThrows(IllegalArgumentException.class, () -> archivio.aggiungiAula(duplicata));
    }

    @Test
    public void testAggiungiETrovaDocenteCaseInsensitive() {
        archivio.aggiungiDocente(docenteRossi);

        assertEquals(1, archivio.getDocenti().size());
        assertEquals(Optional.of(docenteRossi), archivio.trovaDocente("MROSSI@UNISA.IT"));
        assertEquals(Optional.empty(), archivio.trovaDocente("nessuno@unisa.it"));

        Docente duplicato = new Docente("MROSSI@unisa.it", "Mario", "Rossi");
        assertThrows(IllegalArgumentException.class, () -> archivio.aggiungiDocente(duplicato));
    }

    @Test
    public void testRimozioneAulaEDocentePreservaStoricoPrenotazioni() {
        archivio.aggiungiAula(aulaP3);
        archivio.aggiungiDocente(docenteRossi);

        FasciaOraria fasciaPassata = new FasciaOraria(DATA_PASSATA, LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione storica = new Prenotazione("PREN-000001", aulaP3, docenteRossi,
                TipoAttivita.LEZIONE, "Ingegneria del Software", fasciaPassata, null);
        archivio.aggiungiPrenotazione(storica);

        archivio.rimuoviAula(aulaP3);
        archivio.rimuoviDocente(docenteRossi);

        assertTrue(archivio.getAule().isEmpty());
        assertTrue(archivio.getDocenti().isEmpty());
        assertEquals(1, archivio.getPrenotazioni().size());
        assertSame(aulaP3, archivio.getPrenotazioni().get(0).getAula());
        assertSame(docenteRossi, archivio.getPrenotazioni().get(0).getDocente());
    }

    // =====================================================================
    // Gestione Prenotazioni, selezionaPrenotazioni e rimuoviPrenotazioniFuture
    // =====================================================================

    @Test
    public void testAggiungiTrovaERimuoviPrenotazione() {
        FasciaOraria fascia = new FasciaOraria(DATA_FUTURA, LocalTime.of(10, 0), LocalTime.of(12, 0));
        Prenotazione pren = new Prenotazione("PREN-000001", aulaP3, docenteRossi,
                TipoAttivita.ESAME, "Appello IS", fascia, null);

        archivio.aggiungiPrenotazione(pren);
        assertEquals(Optional.of(pren), archivio.trovaPrenotazione("pren-000001"));
        assertThrows(IllegalArgumentException.class, () -> archivio.aggiungiPrenotazione(pren));

        archivio.rimuoviPrenotazione(pren);
        assertEquals(Optional.empty(), archivio.trovaPrenotazione("PREN-000001"));
    }

    @Test
    public void testSelezionaPrenotazioniConCriterio() {
        FasciaOraria f1 = new FasciaOraria(DATA_FUTURA, LocalTime.of(9, 0), LocalTime.of(11, 0));
        FasciaOraria f2 = new FasciaOraria(DATA_FUTURA, LocalTime.of(11, 0), LocalTime.of(13, 0));

        Prenotazione p1 = new Prenotazione("PREN-000001", aulaP3, docenteRossi,
                TipoAttivita.LEZIONE, "Corso A", f1, null);
        Prenotazione p2 = new Prenotazione("PREN-000002", aulaF1, docenteBianchi,
                TipoAttivita.ESAME, "Esame B", f2, null);

        archivio.aggiungiPrenotazione(p1);
        archivio.aggiungiPrenotazione(p2);

        Criterio<Prenotazione> criterioAulaP3 = p -> p.getAula().equals(aulaP3);
        List<Prenotazione> filtrate = archivio.selezionaPrenotazioni(criterioAulaP3);

        assertEquals(1, filtrate.size());
        assertSame(p1, filtrate.get(0));
    }

    @Test
    public void testRimuoviPrenotazioniFutureMantienePassateEInCorso() {
        FasciaOraria fPassata = new FasciaOraria(DATA_PASSATA, LocalTime.of(9, 0), LocalTime.of(11, 0));
        // Prenotazione iniziata esattamente ad ADESSO (non piu' futura)
        FasciaOraria fInCorso = new FasciaOraria(ADESSO.toLocalDate(), ADESSO.toLocalTime(), LocalTime.of(14, 0));
        FasciaOraria fFuturaAula = new FasciaOraria(DATA_FUTURA, LocalTime.of(9, 0), LocalTime.of(11, 0));
        FasciaOraria fFuturaAltra = new FasciaOraria(DATA_FUTURA, LocalTime.of(14, 0), LocalTime.of(16, 0));

        Prenotazione pPassata = new Prenotazione("PREN-1", aulaP3, docenteRossi, TipoAttivita.LEZIONE, "C1", fPassata, null);
        Prenotazione pInCorso = new Prenotazione("PREN-2", aulaP3, docenteRossi, TipoAttivita.LEZIONE, "C2", fInCorso, null);
        Prenotazione pFuturaP3 = new Prenotazione("PREN-3", aulaP3, docenteRossi, TipoAttivita.LEZIONE, "C3", fFuturaAula, null);
        Prenotazione pFuturaF1 = new Prenotazione("PREN-4", aulaF1, docenteRossi, TipoAttivita.LEZIONE, "C4", fFuturaAltra, null);

        archivio.aggiungiPrenotazione(pPassata);
        archivio.aggiungiPrenotazione(pInCorso);
        archivio.aggiungiPrenotazione(pFuturaP3);
        archivio.aggiungiPrenotazione(pFuturaF1);

        Criterio<Prenotazione> criterioAulaP3 = p -> p.getAula().equals(aulaP3);
        List<Prenotazione> rimosse = archivio.rimuoviPrenotazioniFuture(criterioAulaP3, ADESSO);

        assertEquals(1, rimosse.size());
        assertSame(pFuturaP3, rimosse.get(0));
        assertEquals(3, archivio.getPrenotazioni().size());
        assertTrue(archivio.trovaPrenotazione("PREN-1").isPresent());
        assertTrue(archivio.trovaPrenotazione("PREN-2").isPresent());
        assertTrue(archivio.trovaPrenotazione("PREN-4").isPresent());
    }

    // =====================================================================
    // Generazione codici univoci
    // =====================================================================

    @Test
    public void testGenerazioneCodiciUnivociProgressivi() {
        assertEquals("PREN-000001", archivio.generaCodicePrenotazione());
        assertEquals("PREN-000002", archivio.generaCodicePrenotazione());
        assertEquals("SER-000001", archivio.generaCodiceSerie());
        assertEquals("SER-000002", archivio.generaCodiceSerie());
    }

    // =====================================================================
    // isCoerente (FI6.2a)
    // =====================================================================

    @Test
    public void testIsCoerenteVerificaSoloPrenotazioniFuture() {
        archivio.aggiungiAula(aulaP3);
        archivio.aggiungiDocente(docenteRossi);

        FasciaOraria fPassata = new FasciaOraria(DATA_PASSATA, LocalTime.of(9, 0), LocalTime.of(11, 0));
        FasciaOraria fFutura = new FasciaOraria(DATA_FUTURA, LocalTime.of(9, 0), LocalTime.of(11, 0));

        // Prenotazione passata su aula/docente non piu' in anagrafica: resta coerente (storico)
        Prenotazione storica = new Prenotazione("PREN-1", aulaF1, docenteBianchi,
                TipoAttivita.LEZIONE, "Vecchio Corso", fPassata, null);
        Prenotazione futuraValida = new Prenotazione("PREN-2", aulaP3, docenteRossi,
                TipoAttivita.LEZIONE, "Nuovo Corso", fFutura, null);

        archivio.aggiungiPrenotazione(storica);
        archivio.aggiungiPrenotazione(futuraValida);
        assertTrue(archivio.isCoerente(ADESSO));

        // Se una prenotazione futura riferisce un'aula non attiva, l'archivio non e' coerente
        Prenotazione futuraIncoerente = new Prenotazione("PREN-3", aulaF1, docenteRossi,
                TipoAttivita.ESAME, "Esame Orfano", fFutura, null);
        archivio.aggiungiPrenotazione(futuraIncoerente);
        assertFalse(archivio.isCoerente(ADESSO));
    }

    // =====================================================================
    // copia (rollback) e serializzazione (FI6.1a)
    // =====================================================================

    @Test
    public void testCopiaIndipendentePerRollback() {
        archivio.aggiungiAula(aulaP3);
        archivio.aggiungiDocente(docenteRossi);
        FasciaOraria fascia = new FasciaOraria(DATA_FUTURA, LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione originale = new Prenotazione("PREN-000001", aulaP3, docenteRossi,
                TipoAttivita.LEZIONE, "Corso Originale", fascia, null);
        archivio.aggiungiPrenotazione(originale);

        Archivio snapshot = archivio.copia();

        // Modifichiamo l'archivio originale e la prenotazione al suo interno
        archivio.aggiungiAula(aulaF1);
        originale.aggiornaDati(TipoAttivita.ESAME, "Corso Modificato", fascia);

        // Lo snapshot resta completamente inalterato
        assertEquals(1, snapshot.getAule().size());
        assertEquals("Corso Originale", snapshot.getPrenotazioni().get(0).getDenominazione());
        assertEquals(TipoAttivita.LEZIONE, snapshot.getPrenotazioni().get(0).getTipo());
    }

    @Test
    public void testSerializzazioneConservaStatoEContatori() throws IOException, ClassNotFoundException {
        archivio.aggiungiAula(aulaP3);
        archivio.aggiungiDocente(docenteRossi);
        String c1 = archivio.generaCodicePrenotazione();
        String s1 = archivio.generaCodiceSerie();

        FasciaOraria fascia = new FasciaOraria(DATA_FUTURA, LocalTime.of(9, 0), LocalTime.of(11, 0));
        archivio.aggiungiPrenotazione(new Prenotazione(c1, aulaP3, docenteRossi,
                TipoAttivita.LEZIONE, "IS", fascia, new SerieRicorrente(s1, DATA_FUTURA, DATA_FUTURA.plusWeeks(2))));

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(buffer)) {
            out.writeObject(archivio);
        }

        Archivio ripristinato;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(buffer.toByteArray()))) {
            ripristinato = (Archivio) in.readObject();
        }

        assertEquals(1, ripristinato.getAule().size());
        assertEquals(1, ripristinato.getDocenti().size());
        assertEquals(1, ripristinato.getPrenotazioni().size());
        // I contatori progressivi riprendono dal punto in cui erano stati salvati
        assertEquals("PREN-000002", ripristinato.generaCodicePrenotazione());
        assertEquals("SER-000002", ripristinato.generaCodiceSerie());
    }
}