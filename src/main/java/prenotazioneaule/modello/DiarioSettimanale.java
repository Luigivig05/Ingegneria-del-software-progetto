/**
 * @file DiarioSettimanale.java
 * @brief Definizione della classe DiarioSettimanale.
 * Modella la griglia settimanale delle occupazioni di un'aula e degli impegni di un docente nell'intervallo orario 08:00-18:00, a supporto della verifica della disponibilita' e della selezione interattiva degli slot.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * @brief Griglia settimanale delle occupazioni di un'aula e degli impegni di un docente (FI3.1a-FI3.1e, IU1.5).
 *
 * Rappresenta la vista settimanale (nella fascia oraria 08:00-18:00) relativa alla settimana che contiene la data di riferimento, distinguendo per ciascuno slot tra disponibilita' libera, occupazione dell'aula, impegno del docente o giorno non prenotabile.
 *
 * @invariant aula != null && docente != null && dataRiferimento != null; ogni slot della griglia possiede uno stato coerente definito da StatoSlot.
 *
 * @see Aula
 * @see Docente
 * @see StatoSlot
 * @see TipoConflitto
 * @see Prenotazione
 */
public class DiarioSettimanale {
    private final Aula aula;
    private final Docente docente;
    private final LocalDate dataRiferimento;

    /**
     * @brief Costruisce una nuova griglia settimanale per l'aula, il docente e la settimana indicati.
     *
     * Inizializza la struttura della settimana contenente la data di riferimento prima dell'applicazione delle prenotazioni e dei giorni non didattici.
     *
     * @pre aula != null && docente != null && dataRiferimento != null
     *
     * @post Tutti gli slot della settimana sono inizializzati nello stato StatoSlot#LIBERO e l'oggetto soddisfa l'invariante della classe.
     *
     * @param[in] aula L'aula di cui rappresentare le occupazioni nella griglia settimanale.
     * @param[in] docente Il docente di cui evidenziare eventuali impegni concomitanti in altre aule.
     * @param[in] dataRiferimento Una data qualsiasi appartenente alla settimana da visualizzare.
     *
     * @see StatoSlot
     */
    public DiarioSettimanale(Aula aula, Docente docente, LocalDate dataRiferimento) {
        this.aula = aula;
        this.docente = docente;
        this.dataRiferimento = dataRiferimento;
    }
/**
     * @brief Restituisce lo stato di disponibilita' dello slot identificato da data e ora di inizio.
     *
     * Consente di determinare se lo slot nella settimana di riferimento e' libero, occupato dall'aula, impegnato dal docente oppure non prenotabile (ad esempio per giorno festivo o non didattico).
     *
     * @pre data != null && oraInizio != null
     *
     * @post Lo stato del diario settimanale rimane invariato.
     *
     * @param[in] data Giorno dello slot da interrogare all'interno della settimana di riferimento.
     * @param[in] oraInizio Ora di inizio dello slot da interrogare.
     *
     * @return Lo stato dello slot come valore dell'enumerazione StatoSlot.
     *
     * @see StatoSlot
     */
    public StatoSlot getStato(LocalDate data, LocalTime oraInizio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la causa del conflitto o dell'occupazione dello slot specificato.
     *
     * Indica se l'indisponibilita' dello slot e' dovuta a una prenotazione esistente sull'aula selezionata oppure a un impegno concomitante del docente in un'altra aula.
     *
     * @pre data != null && oraInizio != null && getStato(data, oraInizio) != StatoSlot.LIBERO && getStato(data, oraInizio) != StatoSlot.NON_PRENOTABILE
     *
     * @post Lo stato del diario settimanale rimane invariato.
     *
     * @param[in] data Giorno dello slot occupato da interrogare.
     * @param[in] oraInizio Ora di inizio dello slot occupato da interrogare.
     *
     * @return TipoConflitto#AULA_OCCUPATA se l'aula risulta gia' prenotata nello slot, oppure TipoConflitto#DOCENTE_IMPEGNATO se il docente e' impegnato altrove.
     *
     * @see getStato
     * @see TipoConflitto
     */
    public TipoConflitto getCausa(LocalDate data, LocalTime oraInizio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la prenotazione associata allo slot specificato.
     *
     * Consente di recuperare i dettagli della prenotazione che occupa lo slot nella settimana di riferimento (sia in caso di aula occupata sia in caso di docente impegnato altrove, FI3.4b).
     *
     * @pre data != null && oraInizio != null
     *
     * @post Lo stato del diario settimanale rimane invariato.
     *
     * @param[in] data Giorno dello slot da interrogare all'interno della settimana di riferimento.
     * @param[in] oraInizio Ora di inizio dello slot da interrogare.
     *
     * @return Un Optional contenente la prenotazione che occupa lo slot, oppure Optional#empty() se lo slot e' libero o non prenotabile.
     *
     * @see Prenotazione
     * @see getStato
     */
    public Optional<Prenotazione> getPrenotazione(LocalDate data, LocalTime oraInizio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Imposta lo stato degli slot compresi nell'intervallo orario specificato come occupati dalla prenotazione.
     *
     * Aggiorna gli slot orari tra oraInizio (inclusa) e oraFine (esclusa) nel giorno indicato, registrando la prenotazione e distinguendo tra occupazione dell'aula e impegno concomitante del docente.
     *
     * @pre data != null && oraInizio != null && oraFine != null && FasciaOraria.isOrarioValido(oraInizio, oraFine) && prenotazione != null
     *
     * @post Gli slot dell'intervallo [oraInizio, oraFine) nel giorno data risultano associati a prenotazione nello stato StatoSlot#AULA_OCCUPATA oppure StatoSlot#DOCENTE_IMPEGNATO.
     *
     * @param[in] data Giorno della settimana di riferimento in cui ricade l'intervallo.
     * @param[in] oraInizio Ora di inizio dell'intervallo di occupazione (inclusa).
     * @param[in] oraFine Ora di fine dell'intervallo di occupazione (esclusa).
     * @param[in] prenotazione La prenotazione che occupa gli slot nell'intervallo indicato.
     *
     * @see Prenotazione
     * @see StatoSlot
     * @see FasciaOraria#isOrarioValido
     */
    public void impostaSlot(LocalDate data, LocalTime oraInizio, LocalTime oraFine,
                            Prenotazione prenotazione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce le ore di fine selezionabili a partire dallo slot libero indicato.
     *
     * Determina gli orari di fine validi successivi a oraInizio fino all'orario di chiusura (FasciaOraria#ORA_CHIUSURA) interrompendo la selezione prima di eventuali slot successivi gia' occupati dall'aula (FI3.1e, FI3.4a).
     *
     * @pre data != null && oraInizio != null && getStato(data, oraInizio) == StatoSlot.LIBERO
     *
     * @post Lo stato del diario settimanale rimane invariato.
     *
     * @param[in] data Giorno della settimana di riferimento in cui inizia la selezione.
     * @param[in] oraInizio Ora di inizio dello slot libero selezionato come partenza.
     *
     * @return Lista ordinata delle ore di fine selezionabili che non generano sovrapposizioni per l'aula.
     *
     * @see getStato
     * @see StatoSlot
     * @see FasciaOraria#ORA_CHIUSURA
     */
    public List<LocalTime> getOreFineSelezionabili(LocalDate data, LocalTime oraInizio) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
