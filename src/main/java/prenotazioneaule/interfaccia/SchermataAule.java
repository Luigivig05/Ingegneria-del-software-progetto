/**
 * @file SchermataAule.java
 * @brief Definizione della classe SchermataAule.
 * 
 * Modella la schermata dedicata alla consultazione, ricerca e gestione
 * delle aule, delegando le operazioni alla logica applicativa e aggiornando
 * la vista e la barra di stato.
 * 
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
 * Non contiene regole applicative: delega ogni operazione a ServizioAule,
 * richiede conferma all'utente nei casi previsti tramite FinestraConferma,
 * mostra i messaggi di errore con GestoreMessaggi e aggiorna BarraStato.
 * 
 * @see ServizioAule
 * @see BarraStato
 * @see FinestraConferma
 * @see GestoreMessaggi
 */
public class SchermataAule {
    private ServizioAule servizioAule;
    private Aula aulaSelezionata;
    private BarraStato barraStato;

    /**
     * @brief Costruttore della schermata aule con il servizio e la barra di stato.
     * 
     * Associa alla schermata il servizio applicativo per la gestione delle aule
     * e la barra di stato su cui mostrare gli aggiornamenti delle operazioni.
     *
     * @param[in] servizioAule Servizio applicativo per le operazioni sulle aule.
     * @param[in] barraStato Barra di stato da aggiornare dopo le operazioni.
     * @pre `servizioAule != null && barraStato != null`.
     * @post La schermata è inizializzata con il servizio delle aule e la barra
     *       di stato associati.
     */
    public SchermataAule(ServizioAule servizioAule, BarraStato barraStato) {
        this.servizioAule = servizioAule;
        this.barraStato = barraStato;
    }

    /**
     * @brief Visualizza l'elenco aggiornato delle aule (IU1.2a-IU1.2c).
     * 
     * Recupera le aule disponibili tramite il servizio applicativo e aggiorna
     * la tabella mostrata nella schermata.
     *
     * @post La schermata mostra l'elenco aggiornato delle aule presenti nel sistema.
     */
    public void visualizzaElenco() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Inserisce una nuova aula tramite il servizio e aggiorna la vista (IU2.1-IU2.2b).
     *
     * Inoltra la richiesta di inserimento a ServizioAule; in caso di esito
     * positivo aggiorna l'elenco e la barra di stato, mentre in caso di
     * rifiuto mostra il messaggio di errore tramite GestoreMessaggi.
     *
     * @param[in] aula Aula da inserire nell'anagrafica.
     * @return Esito dell'operazione, oppure `null` se l'inserimento è stato rifiutato.
     * @pre `aula != null`.
     * @post Se l'inserimento va a buon fine, l'aula è aggiunta e la vista è aggiornata;
     *       in caso contrario viene mostrato un messaggio di errore.
     */
    public EsitoOperazione inserisciAula(Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica un'aula esistente tramite il servizio e aggiorna la vista (IU2.3-IU2.4c).
     *
     * Se la modifica comporta una riduzione della capienza
     * (vedi ServizioAule#richiedeConfermaRiduzioneCapienza), chiede prima
     * conferma all'utente tramite FinestraConferma. Se confermata, esegue
     * l'aggiornamento e aggiorna la vista e la barra di stato.
     *
     * @param[in] aula Aula contenente i dati aggiornati.
     * @return Esito dell'operazione, oppure `null` se rifiutata o annullata dall'utente.
     * @pre `aula != null`.
     * @post Se l'operazione è confermata e va a buon fine, i dati dell'aula sono
     *       aggiornati nella vista; se annullata o rifiutata, lo stato resta invariato.
     */
    public EsitoOperazione modificaAula(Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Elimina un'aula dopo aver ottenuto conferma dall'utente (IU2.5-IU2.6c).
     *
     * Chiede conferma tramite FinestraConferma prima di procedere; se l'utente
     * conferma, delega l'eliminazione a ServizioAule e aggiorna la vista e la
     * barra di stato.
     *
     * @param[in] aula Aula da eliminare dall'anagrafica.
     * @return Esito dell'operazione, oppure `null` se rifiutata o annullata dall'utente.
     * @pre `aula != null`.
     * @post Se l'eliminazione è confermata e va a buon fine, l'aula è rimossa
     *       dalla vista; se annullata o rifiutata, l'aula resta presente.
     */
    public EsitoOperazione eliminaAula(Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca le aule secondo i criteri indicati e aggiorna la tabella (IU1.3a-IU1.4d).
     *
     * Filtra l'elenco delle aule delegando la ricerca a ServizioAule e aggiorna
     * la tabella con i risultati ottenuti.
     *
     * @param[in] criteri Criteri di filtro per la ricerca delle aule.
     * @return Lista delle aule che soddisfano i criteri specificati.
     * @pre `criteri != null`.
     * @post La tabella della schermata mostra le aule corrispondenti ai criteri
     *       di ricerca.
     */
    public List<Aula> cercaAule(CriteriRicercaAula criteri) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
