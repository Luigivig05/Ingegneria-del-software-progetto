/**
 * @file FormatiDataOra.java
 * @brief Definizione della classe FormatiDataOra.
 *
 * Centralizza i pattern testuali condivisi per la formattazione uniforme di date e orari in tutto il sistema, evitando la duplicazione di stringhe di formato tra i diversi package.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

/**
 * @brief Centralizza i pattern testuali condivisi di date e orari (IU4.2, IU4.3).
 *
 * Classe di utilita' del dominio che espone come costanti pubbliche immutabili i formati standard utilizzati per rappresentare e analizzare date (gg/mm/aaaa) e orari (HH:mm) nell'interfaccia utente, nelle notifiche e nei filtri.
 *
 * @see FasciaOraria
 * @see FiltroPrenotazioni
 */
public class FormatiDataOra {
    
    /**
     * @brief Pattern standard di formattazione e parsing delle date (dd/MM/yyyy).
     */
    public static final String FORMATO_DATA = "dd/MM/yyyy";
    
    /**
     * @brief Pattern standard di formattazione e parsing degli orari (HH:mm).
     */
    public static final String FORMATO_ORA = "HH:mm";
    
    /**
     * @brief Costruttore privato per impedire l'istanziazione della classe di utilita'.
     */
    private FormatiDataOra() {
    }
    
}
