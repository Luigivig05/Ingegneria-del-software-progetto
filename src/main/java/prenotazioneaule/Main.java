
/**
 * @file Main.java
 * 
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
import prenotazioneaule.interfaccia.*;     // FinestraPrincipale, BarraStato, GestoreMessaggi e le quattro schermate
import prenotazioneaule.logica.*;          // Gestori (Archivio, Notifiche), GeneratoreNotifiche e i tre servizi applicativi
import prenotazioneaule.modello.*;         // Entita' del dominio e CalendarioAccademico
import prenotazioneaule.notifiche.*;       // RegistroEmail per il recapito simulato delle notifiche su file di log
import prenotazioneaule.persistenza.*;     // GestorePersistenza ed ErrorePersistenzaException per il file binario
import java.util.Collections;              // Fornisce emptySet() per inizializzare CalendarioAccademico senza giorni festivi
import javafx.application.Platform;        // Esegue l'avvio sul thread grafico JavaFX (runLater) e chiude il toolkit in caso di errore (exit)
import javafx.application.Application;     // Classe base delle applicazioni JavaFX
import javafx.stage.Stage;                 // Finestra primaria fornita dal runtime JavaFX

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
public class Main extends Application{

   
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
     * CalendarioAccademico e li collega ai gestori e ai servizi di logica.
     * Avvia il caricamento iniziale dell'archivio, crea la BarraStato e le
     * quattro schermate passando a ciascuna i servizi necessari e la
     * BarraStato condivisa, e infine apre FinestraPrincipale.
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
        CalendarioAccademico calendario = new CalendarioAccademico(Collections.emptySet());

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
                home, aule, docenti, prenotazioni);
        finestraPrincipale.mostra();
    }
}
