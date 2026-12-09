/**
 * @file SchermataHome.java
 * @brief Definizione della classe SchermataHome.
 *
 * Modella la schermata iniziale di riepilogo dell'applicazione, recuperando
 * i dati sintetici da ServizioAule, ServizioDocenti e ServizioPrenotazioni
 * per presentarli all'utente all'avvio.
 *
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
 *
 * Presenta una panoramica sullo stato del sistema (aule, docenti e
 * prenotazioni) interrogando ServizioAule, ServizioDocenti e
 * ServizioPrenotazioni.
 *
 * @see ServizioAule
 * @see ServizioDocenti
 * @see ServizioPrenotazioni
 */
public class SchermataHome {
    private ServizioAule servizioAule;
    private ServizioDocenti servizioDocenti;
    private ServizioPrenotazioni servizioPrenotazioni;

    /**
     * @brief Costruttore della schermata iniziale con i servizi di gestione.
     *
     * Associa alla schermata ServizioAule, ServizioDocenti e
     * ServizioPrenotazioni da cui ricavare i dati per il riepilogo.
     *
     * @param[in] servizioAule Servizio per la consultazione delle aule.
     * @param[in] servizioDocenti Servizio per la consultazione dei docenti.
     * @param[in] servizioPrenotazioni Servizio per la consultazione delle prenotazioni.
     * @pre `servizioAule != null && servizioDocenti != null && servizioPrenotazioni != null`.
     * @post La schermata è inizializzata con i servizi per aule, docenti e
     *       prenotazioni associati.
     */
    public SchermataHome(ServizioAule servizioAule, ServizioDocenti servizioDocenti,
                         ServizioPrenotazioni servizioPrenotazioni) {
        this.servizioAule = servizioAule;
        this.servizioDocenti = servizioDocenti;
        this.servizioPrenotazioni = servizioPrenotazioni;
    }

    /**
     * @brief Visualizza il riepilogo iniziale dell'applicazione (IU1.1a).
     *
     * Recupera le informazioni aggregate tramite ServizioAule, ServizioDocenti
     * e ServizioPrenotazioni e le mostra nella schermata principale.
     *
     * @post La schermata mostra il riepilogo aggiornato di aule, docenti e
     *       prenotazioni del sistema.
     */
    public void visualizza() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
