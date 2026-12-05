/**
 * @file SchermataDocenti.java
 * @brief Pannello di gestione dei docenti.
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
 * Non contiene regole applicative: delega ogni operazione a
 * ServizioDocenti e, in caso di errore, mostra il messaggio tramite
 * GestoreMessaggi. In modifica il campo e-mail e' in sola lettura.
 */
public class SchermataDocenti {
    private ServizioDocenti servizioDocenti;
    private BarraStato barraStato;
    private Docente docenteSelezionato;

    /**
     * @brief Costruttore.
     * @param[in] servizioDocenti Il servizio dei docenti.
     * @param[in] barraStato La barra di stato da aggiornare.
     */
    public SchermataDocenti(ServizioDocenti servizioDocenti, BarraStato barraStato) {
        this.servizioDocenti = servizioDocenti;
        this.barraStato = barraStato;
    }

    /**
     * @brief Visualizza l'elenco aggiornato dei docenti.
     */
    public void visualizzaElenco() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Registra un docente tramite il servizio e aggiorna la vista.
     *
     * Se la notifica non e' stata registrata avvisa l'utente.
     *
     * @param[in] docente Il docente da registrare.
     * @return L'esito dell'operazione, oppure null se rifiutata.
     */
    public EsitoOperazione inserisciDocente(Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica un docente tramite il servizio e aggiorna la vista.
     * @param[in] docente Il docente con i dati aggiornati.
     * @return L'esito dell'operazione, oppure null se rifiutata.
     */
    public EsitoOperazione modificaDocente(Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Elimina un docente dopo la conferma dell'utente.
     * @param[in] docente Il docente da eliminare.
     * @return L'esito dell'operazione, oppure null se rifiutata o annullata.
     */
    public EsitoOperazione eliminaDocente(Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca i docenti e aggiorna la tabella.
     * @param[in] criteri I criteri di ricerca.
     * @return I docenti trovati.
     */
    public List<Docente> cercaDocenti(CriteriRicercaDocente criteri) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
