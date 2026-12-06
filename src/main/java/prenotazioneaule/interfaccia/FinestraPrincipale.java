/**
 * @file FinestraPrincipale.java
 * @brief Definizione della classe FinestraPrincipale.
 * 
 * Modella la finestra principale dell'applicazione, che organizza le diverse
 * schermate e la barra di stato condivisa in un'unica interfaccia grafica.
 * 
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.interfaccia;

/**
 * @brief Contenitore grafico principale con le sezioni Home, Aule,
 *        Docenti e Prenotazioni e la barra di stato (IU1.1a, IU1.1b).
 * 
 * Aggrega e coordina i pannelli delle quattro sezioni principali del sistema
 * insieme alla barra di stato inferiore, consentendo all'utente di navigare
 * tra le funzionalità e monitorare lo stato delle operazioni.
 * 
 * @see BarraStato
 * @see SchermataHome
 * @see SchermataAule
 * @see SchermataDocenti
 * @see SchermataPrenotazioni
 */
public class FinestraPrincipale {
    private String titolo;
    private BarraStato barraStato;
    private SchermataHome home;
    private SchermataAule aule;
    private SchermataDocenti docenti;
    private SchermataPrenotazioni prenotazioni;

    /**
     * @brief Costruttore della finestra principale con le componenti dell'interfaccia.
     * 
     * Associa alla finestra principale la barra di stato condivisa e i pannelli
     * delle quattro sezioni dell'applicazione.
     *
     * @param[in] barraStato Barra di stato condivisa creata all'avvio dell'applicazione.
     * @param[in] home Schermata iniziale di riepilogo e accesso rapido.
     * @param[in] aule Schermata dedicata alla gestione delle aule.
     * @param[in] docenti Schermata dedicata alla gestione dei docenti.
     * @param[in] prenotazioni Schermata dedicata alla gestione delle prenotazioni.
     * @pre `barraStato != null && home != null && aule != null && docenti != null && prenotazioni != null`.
     * @post La finestra principale è inizializzata con tutte le schermate e la barra
     *       di stato associate e pronte per la visualizzazione.
     */
    public FinestraPrincipale(BarraStato barraStato, SchermataHome home, SchermataAule aule,
                              SchermataDocenti docenti, SchermataPrenotazioni prenotazioni) {
        this.barraStato = barraStato;
        this.home = home;
        this.aule = aule;
        this.docenti = docenti;
        this.prenotazioni = prenotazioni;
    }

    /**
     * @brief Rende visibile la finestra principale dell'applicazione (IU1.1a, IU1.1b).
     *
     * Visualizza l'interfaccia grafica principale a schermo permettendo all'utente
     * di interagire con le sezioni e visualizzare i messaggi nella barra di stato.
     *
     * @post La finestra principale è aperta e visibile sullo schermo.
     */
    public void mostra() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
