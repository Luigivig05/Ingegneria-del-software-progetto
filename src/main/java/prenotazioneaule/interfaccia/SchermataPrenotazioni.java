/**
 * @file SchermataPrenotazioni.java
 * @brief Pannello di gestione delle prenotazioni.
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
 * @brief Pannello per consultazione, ricerca delle disponibilita',
 *        creazione, modifica e cancellazione delle prenotazioni
 *        (IU1.5, IU2.2a, IU2.2b).
 *
 * Non contiene regole applicative: delega ogni operazione ai servizi di
 * logica e, in caso di errore, mostra il messaggio tramite
 * GestoreMessaggi. In modifica l'aula e' in sola lettura.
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
     * @brief Costruttore.
     * @param[in] servizioPrenotazioni Il servizio delle prenotazioni.
     * @param[in] servizioDisponibilita Il servizio delle disponibilita'.
     * @param[in] servizioAule Il servizio delle aule.
     * @param[in] servizioDocenti Il servizio dei docenti.
     * @param[in] barraStato La barra di stato da aggiornare.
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
     * @brief Visualizza le prenotazioni che soddisfano un filtro.
     * @param[in] filtro Il filtro di consultazione.
     * @return Le prenotazioni visualizzate.
     */
    public List<Prenotazione> visualizzaPrenotazioni(FiltroPrenotazioni filtro) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca e visualizza le aule disponibili.
     * @param[in] criteri I criteri di ricerca.
     * @return Le aule disponibili.
     */
    public List<Aula> cercaAuleDisponibili(CriteriDisponibilita criteri) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Visualizza il Diario Settimanale di un'aula.
     * @param[in] aula L'aula.
     * @param[in] docente Il docente.
     * @param[in] data Una data della settimana da visualizzare.
     * @return Il diario visualizzato.
     */
    public DiarioSettimanale visualizzaDiario(Aula aula, Docente docente, LocalDate data) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Inserisce una prenotazione singola o ricorrente.
     *
     * Se alcune date sono state saltate per conflitto, avvisa l'utente.
     *
     * @param[in] dati I dati della prenotazione.
     * @return L'esito dell'operazione, oppure null se rifiutata.
     */
    public EsitoOperazione inserisciPrenotazione(DatiPrenotazione dati) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Modifica la prenotazione selezionata.
     * @param[in] dati I nuovi dati.
     * @param[in] tutteLeOccorrenzeFuture true per modificare tutte le
     *                                    occorrenze future della serie.
     * @return L'esito dell'operazione, oppure null se rifiutata.
     * @pre
     * Una prenotazione e' selezionata.
     */
    public EsitoOperazione modificaPrenotazione(DatiPrenotazione dati,
                                                boolean tutteLeOccorrenzeFuture) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cancella la prenotazione selezionata dopo la conferma dell'utente.
     * @param[in] tutteLeOccorrenzeFuture true per cancellare tutte le
     *                                    occorrenze future della serie.
     * @return L'esito dell'operazione, oppure null se rifiutata o annullata.
     * @pre
     * Una prenotazione e' selezionata.
     */
    public EsitoOperazione cancellaPrenotazione(boolean tutteLeOccorrenzeFuture) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Attiva o disattiva la ricorrenza settimanale.
     * @param[in] attiva true per una prenotazione ricorrente.
     */
    public void impostaRicorrenza(boolean attiva) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Imposta la data di termine della ricorrenza.
     * @param[in] data La data di termine.
     */
    public void selezionaDataFineRicorrenza(LocalDate data) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Imposta nel modulo lo slot selezionato nel Diario Settimanale
     *        (data, ora di inizio e ora di fine).
     * @param[in] data Giorno dello slot.
     * @param[in] oraInizio Ora di inizio.
     * @param[in] oraFine Ora di fine.
     * @pre
     * Lo slot e' LIBERO e oraFine e' tra quelle selezionabili.
     */
    public void impostaSlot(LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Visualizza un'altra settimana nel Diario Settimanale.
     * @param[in] nuovaDataRiferimento Una data della settimana da visualizzare.
     */
    public void cambiaSettimana(LocalDate nuovaDataRiferimento) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
