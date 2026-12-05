/**
 * @file SchermataAule.java
 * @brief Pannello di gestione delle aule.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.interfaccia;

import java.util.List;
import prenotazioneaule.logica.EsitoOperazione;
import prenotazioneaule.logica.ServizioAule;
import prenotazioneaule.modello.Aula;
import prenotazioneaule.modello.CriteriRicercaAula;

/**
 * @brief Pannello di consultazione e gestione dell'anagrafica aule
 *        (IU1.2a-IU1.4d, IU2.1-IU2.6c).
 *
 * Non contiene regole applicative: delega ogni operazione a ServizioAule
 * e, in caso di errore, mostra il messaggio tramite GestoreMessaggi.
 */
public class SchermataAule {
    private ServizioAule servizioAule;
    private Aula aulaSelezionata;
    private BarraStato barraStato;

    /**
     * @brief Costruttore.
     * @param[in] servizioAule Il servizio delle aule.
     * @param[in] barraStato La barra di stato da aggiornare.
     */
    public SchermataAule(ServizioAule servizioAule, BarraStato barraStato) {
        this.servizioAule = servizioAule;
        this.barraStato = barraStato;
    }

    /**
     * @brief Visualizza l'elenco aggiornato delle aule.
     */
    public void visualizzaElenco() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Inserisce un'aula tramite il servizio e aggiorna la vista.
     * @param[in] aula L'aula da inserire.
     * @return L'esito dell'operazione, oppure null se l'operazione e'
     *         stata rifiutata.
     */
    public EsitoOperazione inserisciAula(Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica un'aula tramite il servizio e aggiorna la vista.
     *
     * In caso di riduzione della capienza chiede conferma all'utente
     * (vedi ServizioAule#richiedeConfermaRiduzioneCapienza).
     *
     * @param[in] aula L'aula con i dati aggiornati.
     * @return L'esito dell'operazione, oppure null se rifiutata o annullata.
     */
    public EsitoOperazione modificaAula(Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Elimina un'aula dopo la conferma dell'utente.
     * @param[in] aula L'aula da eliminare.
     * @return L'esito dell'operazione, oppure null se rifiutata o annullata.
     */
    public EsitoOperazione eliminaAula(Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca le aule e aggiorna la tabella.
     * @param[in] criteri I criteri di ricerca.
     * @return Le aule trovate.
     */
    public List<Aula> cercaAule(CriteriRicercaAula criteri) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
