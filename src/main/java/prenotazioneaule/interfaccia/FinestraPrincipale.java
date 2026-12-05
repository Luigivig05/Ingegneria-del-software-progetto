/**
 * @file FinestraPrincipale.java
 * @brief Finestra principale dell'applicazione.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.interfaccia;

/**
 * @brief Contenitore grafico principale con le sezioni Home, Aule,
 *        Docenti e Prenotazioni e la barra di stato (IU1.1a, IU1.1b).
 */
public class FinestraPrincipale {
    private String titolo;
    private BarraStato barraStato;
    private SchermataHome home;
    private SchermataAule aule;
    private SchermataDocenti docenti;
    private SchermataPrenotazioni prenotazioni;

    /**
     * @brief Costruttore.
     * @param[in] barraStato La barra di stato condivisa, creata da Main.
     * @param[in] home La schermata Home.
     * @param[in] aule La schermata Aule.
     * @param[in] docenti La schermata Docenti.
     * @param[in] prenotazioni La schermata Prenotazioni.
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
     * @brief Mostra la finestra principale.
     */
    public void mostra() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
