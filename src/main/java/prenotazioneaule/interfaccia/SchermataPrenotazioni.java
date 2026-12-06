/**
 * @file SchermataPrenotazioni.java
 * @brief Definizione della classe SchermataPrenotazioni.
 *
 * Modella la schermata dedicata alla consultazione, ricerca delle disponibilità,
 * creazione, modifica e cancellazione delle prenotazioni, delegando le
 * operazioni a ServizioPrenotazioni, ServizioDisponibilita, ServizioAule e
 * ServizioDocenti.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.interfaccia;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import prenotazioneaule.logica.*;
import prenotazioneaule.modello.*;

/**
 * @brief Pannello per consultazione, ricerca delle disponibilità,
 *        creazione, modifica e cancellazione delle prenotazioni
 *        (IU1.5, IU2.2a, IU2.2b).
 *
 * Non contiene regole applicative: delega ogni operazione a
 * ServizioPrenotazioni e ServizioDisponibilita (avvalendosi di ServizioAule e
 * ServizioDocenti per le anagrafiche), richiede conferma per la cancellazione
 * tramite FinestraConferma, mostra i messaggi con GestoreMessaggi e aggiorna
 * BarraStato. In fase di modifica l'aula è mantenuta in sola lettura.
 *
 * @see ServizioPrenotazioni
 * @see ServizioDisponibilita
 * @see ServizioAule
 * @see ServizioDocenti
 * @see SchermataDiarioSettimanale
 * @see FinestraConferma
 * @see GestoreMessaggi
 * @see BarraStato
 */
public class SchermataPrenotazioni {
    private ServizioPrenotazioni servizioPrenotazioni;
    private ServizioDisponibilita servizioDisponibilita;
    private ServizioAule servizioAule;
    private ServizioDocenti servizioDocenti;
    private BarraStato barraStato;
    private Prenotazione prenotazioneSelezionata;
    private boolean flagRicorrenza;
    private LocalDate dataFineRicorrenza;

    /**
     * @brief Costruttore della schermata prenotazioni con i servizi e la barra di stato.
     *
     * Associa alla schermata ServizioPrenotazioni, ServizioDisponibilita,
     * ServizioAule, ServizioDocenti e la barra di stato su cui mostrare gli
     * aggiornamenti delle operazioni.
     *
     * @param[in] servizioPrenotazioni Servizio per la gestione delle prenotazioni.
     * @param[in] servizioDisponibilita Servizio per la verifica delle disponibilità e dei diari.
     * @param[in] servizioAule Servizio per la consultazione delle aule.
     * @param[in] servizioDocenti Servizio per la consultazione dei docenti.
     * @param[in] barraStato Barra di stato da aggiornare dopo le operazioni.
     * @pre `servizioPrenotazioni != null && servizioDisponibilita != null && servizioAule != null && servizioDocenti != null && barraStato != null`.
     * @post La schermata è inizializzata con tutti i servizi di gestione e la
     *       barra di stato associati.
     */
    public SchermataPrenotazioni(ServizioPrenotazioni servizioPrenotazioni,
                                 ServizioDisponibilita servizioDisponibilita,
                                 ServizioAule servizioAule, ServizioDocenti servizioDocenti,
                                 BarraStato barraStato) {
        this.servizioPrenotazioni = servizioPrenotazioni;
        this.servizioDisponibilita = servizioDisponibilita;
        this.servizioAule = servizioAule;
        this.servizioDocenti = servizioDocenti;
        this.barraStato = barraStato;
    }

    /**
     * @brief Visualizza le prenotazioni che soddisfano il filtro indicato.
     *
     * Recupera le prenotazioni filtrate tramite ServizioPrenotazioni e aggiorna
     * l'elenco mostrato nella schermata.
     *
     * @param[in] filtro Criteri di filtro per la consultazione delle prenotazioni.
     * @return Lista delle prenotazioni restituite corrispondenti al filtro.
     * @pre `filtro != null`.
     * @post La schermata mostra le prenotazioni corrispondenti al filtro specificato.
     */
    public List<Prenotazione> visualizzaPrenotazioni(FiltroPrenotazioni filtro) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca e visualizza le aule disponibili secondo i criteri indicati.
     *
     * Interroga ServizioDisponibilita con i parametri richiesti e mostra
     * l'elenco delle aule libere compatibili.
     *
     * @param[in] criteri Criteri di ricerca delle disponibilità (fascia oraria, capienza, dotazioni).
     * @return Lista delle aule disponibili che soddisfano i criteri.
     * @pre `criteri != null`.
     * @post La schermata mostra le aule disponibili restituite corrispondenti ai criteri.
     */
    public List<Aula> cercaAuleDisponibili(CriteriDisponibilita criteri) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Visualizza il Diario Settimanale di un'aula (IU1.5).
     *
     * Recupera il diario della settimana relativa alla data indicata tramite
     * ServizioDisponibilita e apre la schermata tabellare tramite SchermataDiarioSettimanale.
     *
     * @param[in] aula Aula di cui visualizzare il diario settimanale.
     * @param[in] docente Docente associato alla sessione di prenotazione.
     * @param[in] data Data appartenente alla settimana da visualizzare.
     * @return Diario settimanale dell'aula per la settimana selezionata.
     * @pre `aula != null && data != null`.
     * @post Viene visualizzato il diario settimanale dell'aula per la settimana
     *       che contiene `data`.
     */
    public DiarioSettimanale visualizzaDiario(Aula aula, Docente docente, LocalDate data) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Inserisce una nuova prenotazione singola o ricorrente.
     *
     * Inoltra i dati della prenotazione a ServizioPrenotazioni; se alcune date
     * di una serie ricorrente sono state saltate per conflitto avvisa l'utente
     * tramite GestoreMessaggi, mentre in caso di rifiuto mostra il messaggio di errore.
     *
     * @param[in] dati Dati della prenotazione da registrare.
     * @return Esito dell'operazione, oppure `null` se l'inserimento è stato rifiutato.
     * @pre `dati != null`.
     * @post Se l'inserimento va a buon fine, la prenotazione è registrata e la
     *       vista è aggiornata; in caso contrario viene mostrato un messaggio di errore.
     */
    public EsitoOperazione inserisciPrenotazione(DatiPrenotazione dati) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica la prenotazione attualmente selezionata.
     *
     * Delega l'aggiornamento della prenotazione singola o delle occorrenze future
     * a ServizioPrenotazioni (mantenendo l'aula in sola lettura) e aggiorna la
     * vista e la barra di stato in caso di successo.
     *
     * @param[in] dati Nuovi dati della prenotazione.
     * @param[in] tutteLeOccorrenzeFuture `true` per applicare la modifica a tutte le
     *                                    occorrenze future della serie, `false` per la sola occorrenza.
     * @return Esito dell'operazione, oppure `null` se l'operazione è stata rifiutata.
     * @pre `dati != null && prenotazioneSelezionata != null`.
     * @post Se l'operazione va a buon fine, la prenotazione (o le occorrenze future)
     *       risulta aggiornata nella vista; se rifiutata, lo stato resta invariato.
     */
    public EsitoOperazione modificaPrenotazione(DatiPrenotazione dati,
                                                boolean tutteLeOccorrenzeFuture) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cancella la prenotazione selezionata dopo aver ottenuto conferma dall'utente.
     *
     * Chiede conferma tramite FinestraConferma prima di procedere; se l'utente
     * conferma, delega la cancellazione a ServizioPrenotazioni e aggiorna la
     * vista e la barra di stato.
     *
     * @param[in] tutteLeOccorrenzeFuture `true` per cancellare tutte le occorrenze
     *                                    future della serie, `false` per la sola occorrenza.
     * @return Esito dell'operazione, oppure `null` se rifiutata o annullata dall'utente.
     * @pre `prenotazioneSelezionata != null`.
     * @post Se la cancellazione è confermata e va a buon fine, la prenotazione è
     *       rimossa dalla vista; se annullata o rifiutata, resta presente.
     */
    public EsitoOperazione cancellaPrenotazione(boolean tutteLeOccorrenzeFuture) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Attiva o disattiva la modalità di prenotazione ricorrente settimanale.
     *
     * Aggiorna il flag interno di ricorrenza della schermata in base alla
     * scelta dell'utente nel modulo di prenotazione.
     *
     * @param[in] attiva `true` per attivare la ricorrenza settimanale, `false` per disattivarla.
     * @post `flagRicorrenza == attiva`.
     */
    public void impostaRicorrenza(boolean attiva) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Imposta la data di termine della prenotazione ricorrente.
     *
     * Registra nel modulo di prenotazione la data entro cui ripetere
     * settimanalmente gli incontri della serie.
     *
     * @param[in] data Data di fine ricorrenza.
     * @pre `data != null`.
     * @post `dataFineRicorrenza` è impostata a `data`.
     */
    public void selezionaDataFineRicorrenza(LocalDate data) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Imposta nel modulo lo slot selezionato nel Diario Settimanale (IU2.2a, IU2.2b).
     *
     * Compila automaticamente nel modulo di prenotazione il giorno, l'ora di
     * inizio e l'ora di fine scelti dall'utente nella griglia del diario.
     *
     * @param[in] data Giorno dello slot selezionato.
     * @param[in] oraInizio Ora di inizio della prenotazione.
     * @param[in] oraFine Ora di fine della prenotazione.
     * @pre `data != null && oraInizio != null && oraFine != null`, lo slot è LIBERO
     *      e `oraFine` è tra quelle selezionabili per lo slot scelto.
     * @post I campi data, ora di inizio e ora di fine del modulo risultano
     *       compilati con i valori selezionati.
     */
    public void impostaSlot(LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Visualizza un'altra settimana nel Diario Settimanale (IU1.5).
     *
     * Aggiorna la vista del diario settimanale caricando la settimana che
     * contiene la nuova data di riferimento indicata dall'utente.
     *
     * @param[in] nuovaDataRiferimento Data appartenente alla nuova settimana da visualizzare.
     * @pre `nuovaDataRiferimento != null`.
     * @post Il diario settimanale visualizzato si aggiorna sulla settimana
     *       contenente `nuovaDataRiferimento`.
     */
    public void cambiaSettimana(LocalDate nuovaDataRiferimento) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
