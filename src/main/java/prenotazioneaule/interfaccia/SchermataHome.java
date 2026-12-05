/**
 * @file SchermataHome.java
 * @brief Schermata iniziale di riepilogo.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.interfaccia;

import prenotazioneaule.logica.ServizioAule;
import prenotazioneaule.logica.ServizioDocenti;
import prenotazioneaule.logica.ServizioPrenotazioni;

/**
 * @brief Vista iniziale di riepilogo dell'applicazione (IU1.1a).
 */
public class SchermataHome {
    private ServizioAule servizioAule;
    private ServizioDocenti servizioDocenti;
    private ServizioPrenotazioni servizioPrenotazioni;

    /**
     * @brief Costruttore.
     * @param[in] servizioAule Il servizio delle aule.
     * @param[in] servizioDocenti Il servizio dei docenti.
     * @param[in] servizioPrenotazioni Il servizio delle prenotazioni.
     */
    public SchermataHome(ServizioAule servizioAule, ServizioDocenti servizioDocenti,
                         ServizioPrenotazioni servizioPrenotazioni) {
        this.servizioAule = servizioAule;
        this.servizioDocenti = servizioDocenti;
        this.servizioPrenotazioni = servizioPrenotazioni;
    }

    /**
     * @brief Visualizza il riepilogo.
     */
    public void visualizza() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
