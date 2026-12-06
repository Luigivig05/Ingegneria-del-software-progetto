/**
 * @file SchermataDocenti.java
 * @brief Definizione della classe SchermataDocenti.
 *
 * Modella la schermata dedicata alla consultazione, ricerca e gestione
 * dell'anagrafica dei docenti, delegando le operazioni a ServizioDocenti
 * e aggiornando la vista e la barra di stato.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.interfaccia;

import java.util.List;
import prenotazioneaule.logica.EsitoOperazione;
import prenotazioneaule.logica.ServizioDocenti;
import prenotazioneaule.modello.CriteriRicercaDocente;
import prenotazioneaule.modello.Docente;

/**
 * @brief Pannello di consultazione e gestione dell'anagrafica docenti.
 *
 * Non contiene regole applicative: delega ogni operazione a ServizioDocenti,
 * richiede conferma all'utente per l'eliminazione tramite FinestraConferma,
 * mostra i messaggi tramite GestoreMessaggi e aggiorna BarraStato.
 * In fase di modifica il campo e-mail è mantenuto in sola lettura.
 *
 * @see ServizioDocenti
 * @see BarraStato
 * @see FinestraConferma
 * @see GestoreMessaggi
 */
public class SchermataDocenti {
    private ServizioDocenti servizioDocenti;
    private BarraStato barraStato;
    private Docente docenteSelezionato;

    /**
     * @brief Costruttore della schermata docenti con il servizio e la barra di stato.
     *
     * Associa alla schermata il servizio applicativo per la gestione dei docenti
     * e la barra di stato su cui mostrare gli aggiornamenti delle operazioni.
     *
     * @param[in] servizioDocenti Servizio applicativo per le operazioni sui docenti.
     * @param[in] barraStato Barra di stato da aggiornare dopo le operazioni.
     * @pre `servizioDocenti != null && barraStato != null`.
     * @post La schermata è inizializzata con il servizio dei docenti e la barra
     *       di stato associati.
     */
    public SchermataDocenti(ServizioDocenti servizioDocenti, BarraStato barraStato) {
        this.servizioDocenti = servizioDocenti;
        this.barraStato = barraStato;
    }

    /**
     * @brief Visualizza l'elenco aggiornato dei docenti.
     *
     * Recupera i docenti registrati tramite ServizioDocenti e aggiorna
     * la tabella mostrata nella schermata.
     *
     * @post La schermata mostra l'elenco aggiornato dei docenti presenti nel sistema.
     */
    public void visualizzaElenco() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Registra un nuovo docente tramite il servizio e aggiorna la schermata.
     *
     * Inoltra la richiesta di inserimento a ServizioDocenti; se la notifica
     * di registrazione non viene inviata avvisa l'utente tramite GestoreMessaggi,
     * mentre in caso di rifiuto mostra il relativo messaggio di errore.
     *
     * @param[in] docente Docente da registrare nell'anagrafica.
     * @return Esito dell'operazione, oppure `null` se l'inserimento è stato rifiutato.
     * @pre `docente != null`.
     * @post Se l'inserimento va a buon fine, il docente è aggiunto e la vista è
     *       aggiornata; in caso contrario viene mostrato un messaggio di errore.
     */
    public EsitoOperazione inserisciDocente(Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica i dati di un docente esistente tramite il servizio e aggiorna 
     *        la schermata.
     * 
     * Inoltra l'aggiornamento dei dati modificabili (mantenendo l'e-mail in sola
     * lettura) a ServizioDocenti; in caso di esito positivo aggiorna l'elenco e
     * la barra di stato, altrimenti mostra l'errore tramite GestoreMessaggi.
     *
     * @param[in] docente Docente contenente i dati aggiornati.
     * @return Esito dell'operazione, oppure `null` se l'operazione è stata rifiutata.
     * @pre `docente != null`.
     * @post Se l'operazione va a buon fine, i dati del docente sono aggiornati nella
     *       vista; se rifiutata, lo stato resta invariato e viene mostrato un errore.
     */
    public EsitoOperazione modificaDocente(Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Elimina un docente dopo aver ottenuto conferma dall'utente.
     *
     * Chiede conferma tramite FinestraConferma prima di procedere; se l'utente
     * conferma, delega l'eliminazione a ServizioDocenti e aggiorna la vista e la
     * barra di stato.
     *
     * @param[in] docente Docente da eliminare dall'anagrafica.
     * @return Esito dell'operazione, oppure `null` se rifiutata o annullata dall'utente.
     * @pre `docente != null`.
     * @post Se l'eliminazione è confermata e va a buon fine, il docente è rimosso
     *       dalla vista; se annullata o rifiutata, il docente resta presente.
     */
    public EsitoOperazione eliminaDocente(Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca i docenti secondo i criteri indicati e aggiorna la tabella.
     *
     * Filtra l'elenco dei docenti delegando la ricerca a ServizioDocenti e aggiorna
     * la tabella con i risultati ottenuti.
     *
     * @param[in] criteri Criteri di filtro per la ricerca dei docenti.
     * @return Lista dei docenti che soddisfano i criteri specificati.
     * @pre `criteri != null`.
     * @post La tabella della schermata mostra i docenti restituiti corrispondenti
     *       ai criteri di ricerca.
     */
    public List<Docente> cercaDocenti(CriteriRicercaDocente criteri) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
