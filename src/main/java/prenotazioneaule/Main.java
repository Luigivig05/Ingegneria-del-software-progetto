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
public class Main {

    /**
     * @brief Punto di ingresso dell'applicazione (UC1).
     *
     * Istanzia GestorePersistenza e RegistroEmail, inizializza
     * CalendarioAccademico e li collega ai gestori e ai servizi di logica.
     * Avvia il caricamento iniziale dell'archivio, crea la BarraStato e le
     * quattro schermate passando a ciascuna i servizi necessari e la
     * BarraStato condivisa, e infine apre FinestraPrincipale.
     *
     * @post Se il caricamento riesce, o al primo avvio con archivio vuoto, FinestraPrincipale e' visibile;
     * se il file e' corrotto, non leggibile o incoerente, viene mostrato un messaggio di errore,
     * l'avvio viene interrotto e il file non viene modificato.
     *
     * @param[in] args Argomenti da riga di comando (non utilizzati).
     *
     * @see GestorePersistenza
     * @see RegistroEmail
     * @see CalendarioAccademico
     * @see GestoreArchivio
     * @see BarraStato
     * @see FinestraPrincipale
     */
    public static void main(String[] args) {
        // Da implementare nella fase di implementazione.
    }
}
