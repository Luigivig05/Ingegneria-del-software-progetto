/**
 * @file Main.java
 * @brief Definizione della classe Main, punto di ingresso dell'applicazione.
 *
 * Configura e collega i moduli del sistema all'avvio, carica l'archivio
 * iniziale e avvia l'interfaccia grafica.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule;

import java.nio.file.Paths;                // Costruisce i percorsi relativi multi-piattaforma (Windows, macOS, Linux)
import java.time.LocalDate;                 // Rappresenta le date festive e i periodi di sospensione didattica
import java.util.HashSet;                   // Struttura dati per raccogliere senza duplicati le date non didattiche
import java.util.Set;                       // Interfaccia dell'insieme passato a CalendarioAccademico
import javafx.application.Application;      // Classe base delle applicazioni JavaFX
import javafx.application.Platform;         // Chiude il toolkit JavaFX in caso di errore all'avvio (exit)
import javafx.stage.Stage;                  // Finestra primaria fornita dal runtime JavaFX
import prenotazioneaule.interfaccia.*;     // FinestraPrincipale, BarraStato, GestoreMessaggi e le quattro schermate
import prenotazioneaule.logica.*;          // Gestori (Archivio, Notifiche), GeneratoreNotifiche e servizi applicativi
import prenotazioneaule.modello.*;         // Entita' del dominio e CalendarioAccademico
import prenotazioneaule.notifiche.*;       // RegistroEmail per il recapito simulato delle notifiche su file di log
import prenotazioneaule.persistenza.*;     // GestorePersistenza ed ErrorePersistenzaException per il file binario

/**
 * @brief Classe di avvio che assembla i moduli del sistema e apre la finestra principale (UC1).
 *
 * Collocata nel package radice al di fuori dei moduli applicativi, funge da
 * punto unico di composizione delle dipendenze: istanzia i componenti di
 * persistenza, notifiche, modello e logica, avvia il caricamento dell'archivio
 * e inizializza l'interfaccia grafica.
 *
 * @see GestorePersistenza
 * @see RegistroEmail
 * @see CalendarioAccademico
 * @see GestoreArchivio
 * @see GestoreNotifiche
 * @see FinestraPrincipale
 */
public class Main extends Application {

    private static final int ANNO_INIZIO_CALENDARIO = 2025;
    private static final int ANNO_FINE_CALENDARIO = LocalDate.now().getYear() + 50;

    /**
     * @brief Punto di ingresso dell'applicazione (UC1).
     *
     * Avvia il runtime grafico JavaFX delegando l'inizializzazione dei moduli
     * e l'apertura dell'interfaccia a {@link #start(Stage)}.
     *
     * @param[in] args Argomenti da riga di comando (non utilizzati).
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * @brief Inizializza i servizi, carica l'archivio e apre FinestraPrincipale (UC1).
     *
     * Istanzia GestorePersistenza e RegistroEmail, inizializza
     * CalendarioAccademico con le festivita' e le sospensioni didattiche
     * UNISA e li collega ai gestori e ai servizi di logica. Avvia il
     * caricamento iniziale dell'archivio, crea la BarraStato e le quattro
     * schermate passando a ciascuna i servizi necessari e la BarraStato
     * condivisa, e infine apre FinestraPrincipale.
     *
     * @post Se il caricamento riesce, o al primo avvio con archivio vuoto, FinestraPrincipale e' visibile;
     *       se il file e' corrotto, non leggibile o incoerente, viene mostrato un messaggio di errore,
     *       l'avvio viene interrotto e il file non viene modificato.
     *
     * @param[in] primaryStage Finestra primaria fornita dal runtime JavaFX.
     *
     * @see GestorePersistenza
     * @see RegistroEmail
     * @see CalendarioAccademico
     * @see BarraStato
     * @see FinestraPrincipale
     */
    @Override
    public void start(Stage primaryStage) {
        // 1. Persistenza, notifiche e calendario accademico
        GestorePersistenza gestorePersistenza = new GestorePersistenza(Paths.get("archivio.dat"));
        RegistroEmail registroEmail = new RegistroEmail(Paths.get("notifiche.log"));
        CalendarioAccademico calendario = new CalendarioAccademico(creaGiorniNonDidattici());

        // 2. Gestori e componenti di supporto
        GestoreArchivio gestoreArchivio = new GestoreArchivio(gestorePersistenza);
        GestoreNotifiche gestoreNotifiche = new GestoreNotifiche(new GeneratoreNotifiche(), registroEmail);
        VerificatoreConflitti verificatore = new VerificatoreConflitti();
        PianificatoreSerie pianificatore = new PianificatoreSerie(calendario, verificatore);

        // 3. Servizi del package logica
        ServizioAule servizioAule = new ServizioAule(gestoreArchivio, gestoreNotifiche);
        ServizioDocenti servizioDocenti = new ServizioDocenti(gestoreArchivio, gestoreNotifiche);
        ServizioPrenotazioni servizioPrenotazioni = new ServizioPrenotazioni(
                gestoreArchivio, gestoreNotifiche, verificatore, pianificatore, calendario);
        ServizioDisponibilita servizioDisponibilita = new ServizioDisponibilita(gestoreArchivio, calendario);

        // 4. Caricamento iniziale dell'archivio (UC1)
        try {
            gestoreArchivio.caricaArchivio();
        } catch (ErrorePersistenzaException e) {
            new GestoreMessaggi().mostraErrore(e.getMessage());
            Platform.exit();
            System.exit(0);
            return;
        }

        // 5. Componenti dell'interfaccia grafica
        BarraStato barraStato = new BarraStato();
        SchermataHome home = new SchermataHome(servizioAule, servizioDocenti, servizioPrenotazioni);
        SchermataAule aule = new SchermataAule(servizioAule, barraStato);
        SchermataDocenti docenti = new SchermataDocenti(servizioDocenti, barraStato);
        SchermataPrenotazioni prenotazioni = new SchermataPrenotazioni(
                servizioPrenotazioni, servizioDisponibilita, servizioAule, servizioDocenti, barraStato);

        // 6. Apertura finestra principale
        FinestraPrincipale finestraPrincipale = new FinestraPrincipale(
                barraStato, home, aule, docenti, prenotazioni);
        finestraPrincipale.mostra();
    }

    /**
     * @brief Costruisce l'insieme delle date non didattiche (festivita' e pause accademiche UNISA).
     *
     * Include le festivita' nazionali italiane, la festa del Santo Patrono (21 settembre),
     * le vacanze natalizie (23 dicembre - 6 gennaio), le vacanze estive (1 - 31 agosto),
     * le vacanze pasquali del calendario didattico UNISA e le ricorrenze mobili di
     * Pasqua e Pasquetta calcolate automaticamente per ciascun anno.
     *
     * @return Insieme delle date da considerare non prenotabili.
     */
    private static Set<LocalDate> creaGiorniNonDidattici() {
        Set<LocalDate> giorni = new HashSet<>();

        // Coda delle vacanze natalizie a inizio 2025 (1 - 6 gennaio 2025)
        aggiungiIntervallo(giorni, LocalDate.of(ANNO_INIZIO_CALENDARIO, 1, 1), LocalDate.of(ANNO_INIZIO_CALENDARIO, 1, 6));

        for (int anno = ANNO_INIZIO_CALENDARIO; anno <= ANNO_FINE_CALENDARIO; anno++) {
            // Festivita' nazionali fuori dagli intervalli di pausa
            giorni.add(LocalDate.of(anno, 4, 25));   // Festa della Liberazione
            giorni.add(LocalDate.of(anno, 5, 1));    // Festa dei Lavoratori
            giorni.add(LocalDate.of(anno, 6, 2));    // Festa della Repubblica
            giorni.add(LocalDate.of(anno, 11, 1));   // Ognissanti
            giorni.add(LocalDate.of(anno, 12, 8));   // Immacolata Concezione

            // Festa del Santo Patrono UNISA (San Matteo)
            giorni.add(LocalDate.of(anno, 9, 21));

            // Pasqua e Lunedi' dell'Angelo (Pasquetta) calcolate dinamicamente per ogni anno
            LocalDate pasqua = calcolaPasqua(anno);
            giorni.add(pasqua);
            giorni.add(pasqua.plusDays(1));

            // Vacanze natalizie UNISA: 23 dicembre - 6 gennaio (include Natale, S. Stefano, Capodanno ed Epifania)
            aggiungiIntervallo(giorni, LocalDate.of(anno, 12, 23), LocalDate.of(anno + 1, 1, 6));

            // Vacanze estive UNISA: 1 - 31 agosto (include Ferragosto)
            aggiungiIntervallo(giorni, LocalDate.of(anno, 8, 1), LocalDate.of(anno, 8, 31));
        }

        // Vacanze pasquali specifiche del calendario didattico UNISA (A.A. 2025/2026 e 2026/2027)
        aggiungiIntervallo(giorni, LocalDate.of(2026, 4, 2), LocalDate.of(2026, 4, 7));
        aggiungiIntervallo(giorni, LocalDate.of(2027, 3, 25), LocalDate.of(2027, 3, 30));

        return giorni;
    }

    /**
     * @brief Aggiunge all'insieme tutte le date comprese tra inizio e fine (inclusi).
     *
     * @param[in,out] giorni Insieme delle date non didattiche da popolare.
     * @param[in] inizio Prima data dell'intervallo di sospensione.
     * @param[in] fine Ultima data dell'intervallo di sospensione.
     */
    private static void aggiungiIntervallo(Set<LocalDate> giorni, LocalDate inizio, LocalDate fine) {
        for (LocalDate giorno = inizio; !giorno.isAfter(fine); giorno = giorno.plusDays(1)) {
            giorni.add(giorno);
        }
    }

    /**
     * @brief Calcola la data della domenica di Pasqua secondo il calendario gregoriano.
     *
     * @param[in] anno Anno di riferimento.
     * @return Data della domenica di Pasqua per l'anno specificato.
     */
    private static LocalDate calcolaPasqua(int anno) {
        int a = anno % 19;
        int b = anno / 100;
        int c = anno % 100;
        int d = b / 4;
        int e = b % 4;
        int f = (b + 8) / 25;
        int g = (b - f + 1) / 3;
        int h = (19 * a + b - d - g + 15) % 30;
        int i = c / 4;
        int k = c % 4;
        int l = (32 + 2 * e + 2 * i - h - k) % 7;
        int m = (a + 11 * h + 22 * l) / 451;
        int mese = (h + l - 7 * m + 114) / 31;
        int giorno = ((h + l - 7 * m + 114) % 31) + 1;
        return LocalDate.of(anno, mese, giorno);
    }
}