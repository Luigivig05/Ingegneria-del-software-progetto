/**
 * @file DiarioSettimanale.java
 * @brief Definizione della classe DiarioSettimanale.
 * Modella la griglia settimanale delle occupazioni di un'aula e degli impegni di un docente nell'intervallo orario 08:00-18:00, a supporto della verifica della disponibilita' e della selezione interattiva degli slot.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @brief Griglia settimanale delle occupazioni di un'aula e degli impegni di un docente (FI3.1d, FI3.1e, IU2.2a, IU2.2b).
 *
 * Rappresenta la vista settimanale (nella fascia oraria 08:00-18:00) relativa alla settimana che contiene la data di riferimento, distinguendo per ciascuno slot tra disponibilita' libera, occupazione dell'aula, impegno del docente o giorno non prenotabile.
 *
 * @invariant aula != null && dataRiferimento != null; ogni slot della griglia possiede uno stato coerente definito da StatoSlot.
 *
 * @see Aula
 * @see Docente
 * @see StatoSlot
 * @see TipoConflitto
 * @see Prenotazione
 */
public class DiarioSettimanale {
    private static final int GIORNI_SETTIMANA = DayOfWeek.values().length;
    private static final int PASSO_ORE_SLOT = 1;

    private final Aula aula;
    private final Docente docente;
    private final LocalDate dataRiferimento;
    private final LocalDate inizioSettimana;
    private final Map<LocalDateTime, SlotInfo> griglia;

    // Associa atomicamente stato e prenotazione per ogni cella oraria ed evita due mappe parallele
    private static final class SlotInfo {
        private StatoSlot stato;
        private Prenotazione prenotazione;

        private SlotInfo(StatoSlot stato, Prenotazione prenotazione) {
            this.stato = stato;
            this.prenotazione = prenotazione;
        }
    }
    /**
     * @brief Costruisce una nuova griglia settimanale per l'aula, il docente e la settimana indicati.
     *
     * Inizializza la struttura della settimana contenente la data di riferimento prima dell'applicazione delle prenotazioni e dei giorni non didattici.
     *
     * @pre aula != null && dataRiferimento != null
     *
     * @post Tutti gli slot della settimana sono inizializzati nello stato StatoSlot#LIBERO e l'oggetto soddisfa l'invariante della classe.
     *
     * @param[in] aula L'aula di cui rappresentare le occupazioni nella griglia settimanale.
     * @param[in] docente Il docente di cui evidenziare eventuali impegni concomitanti in altre aule, oppure null in sola consultazione.
     * @param[in] dataRiferimento Una data qualsiasi appartenente alla settimana da visualizzare.
     *
     * @see StatoSlot
     */
    public DiarioSettimanale(Aula aula, Docente docente, LocalDate dataRiferimento) {
        this.aula = aula;
        // Docente facoltativo: null in sola consultazione (vedi ServizioDisponibilita#generaDiario).
        this.docente = docente;
        this.dataRiferimento = dataRiferimento;

        // Ancoriamo la griglia al lunedi' della settimana che contiene la data di riferimento
        this.inizioSettimana = dataRiferimento.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        this.griglia = new HashMap<>();
        inizializzaGrigliaSettimanale();
    }
    /**
     * @brief Restituisce lo stato di disponibilita' dello slot identificato da data e ora di inizio.
     *
     * Consente di determinare se lo slot nella settimana di riferimento e' libero, occupato dall'aula, impegnato dal docente oppure non prenotabile (ad esempio per giorno festivo o non didattico).
     *
     * @pre data != null && oraInizio != null && lo slot appartiene alla settimana di riferimento e alla fascia 08:00-18:00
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
        return getSlotInfo(data, oraInizio).stato;
    }

    /**
     * @brief Restituisce la causa del conflitto o dell'occupazione dello slot specificato.
     *
     * Indica se l'indisponibilita' dello slot e' dovuta a una prenotazione esistente sull'aula selezionata oppure a un impegno concomitante del docente in un'altra aula.
     *
     * @pre data != null && oraInizio != null && getStato(data, oraInizio) != StatoSlot.LIBERO && getStato(data, oraInizio) != StatoSlot.NON_PRENOTABILE && lo slot appartiene alla settimana di riferimento e alla fascia 08:00-18:00
     *
     * @post Lo stato del diario settimanale rimane invariato.
     *
     * @param[in] data Giorno dello slot occupato da interrogare.
     * @param[in] oraInizio Ora di inizio dello slot occupato da interrogare.
     *
     * @return TipoConflitto#AULA_OCCUPATA se l'aula risulta gia' prenotata nello slot, oppure TipoConflitto#DOCENTE_IMPEGNATO se il docente e' impegnato altrove.
     *
     * @see #getStato
     * @see TipoConflitto
     */
    public TipoConflitto getCausa(LocalDate data, LocalTime oraInizio) {
        // Per precondizione lo slot e' occupato: se non e' l'aula, e' il docente a essere impegnato altrove.
        return getStato(data, oraInizio) == StatoSlot.AULA_OCCUPATA
                ? TipoConflitto.AULA_OCCUPATA
                : TipoConflitto.DOCENTE_IMPEGNATO;
    }

    /**
     * @brief Restituisce la prenotazione associata allo slot specificato.
     *
     * Consente di recuperare i dettagli della prenotazione che occupa lo slot nella settimana di riferimento (sia in caso di aula occupata sia in caso di docente impegnato altrove, FI3.4b).
     *
     * @pre data != null && oraInizio != null && lo slot appartiene alla settimana di riferimento e alla fascia 08:00-18:00
     *
     * @post Lo stato del diario settimanale rimane invariato.
     *
     * @param[in] data Giorno dello slot da interrogare all'interno della settimana di riferimento.
     * @param[in] oraInizio Ora di inizio dello slot da interrogare.
     *
     * @return Un Optional contenente la prenotazione che occupa lo slot, oppure Optional#empty() se lo slot e' libero o non prenotabile.
     *
     * @see Prenotazione
     * @see #getStato
     */
    public Optional<Prenotazione> getPrenotazione(LocalDate data, LocalTime oraInizio) {
        return Optional.ofNullable(getSlotInfo(data, oraInizio).prenotazione);
    }

    /**
     * @brief Imposta lo stato degli slot compresi nell'intervallo orario specificato come occupati dalla prenotazione.
     *
     * Aggiorna gli slot orari tra oraInizio (inclusa) e oraFine (esclusa) nel giorno indicato, registrando la prenotazione e distinguendo tra occupazione dell'aula e impegno concomitante del docente. Le prenotazioni che non riguardano ne' l'aula ne' il docente del diario vengono ignorate.
     *
     * @pre data != null && oraInizio != null && oraFine != null && FasciaOraria.isOrarioValido(oraInizio, oraFine) && prenotazione != null && lo slot appartiene alla settimana di riferimento e alla fascia 08:00-18:00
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
    public void impostaSlot(LocalDate data, LocalTime oraInizio, LocalTime oraFine, Prenotazione prenotazione) {
        boolean stessaAula = aula.haCodice(prenotazione.getAula().getCodice());
        boolean stessoDocente = docente != null && prenotazione.getDocente().haEmail(docente.getEmail());
        // Una prenotazione che non riguarda ne' l'aula ne' il docente del diario non occupa nessuno slot.
        if (!stessaAula && !stessoDocente) {
            return;
        }
        StatoSlot nuovoStato = stessaAula ? StatoSlot.AULA_OCCUPATA : StatoSlot.DOCENTE_IMPEGNATO;

        for (LocalTime corrente = oraInizio; corrente.isBefore(oraFine); corrente = corrente.plusHours(PASSO_ORE_SLOT)) {
            SlotInfo slot = getSlotInfo(data, corrente);
            // L'occupazione diretta dell'aula ha priorita' visiva su un impegno concomitante del docente in un'altra aula
            if (stessaAula || slot.stato != StatoSlot.AULA_OCCUPATA) {
                slot.stato = nuovoStato;
                slot.prenotazione = prenotazione;
            }
        }
    }

    /**
     * @brief Restituisce le ore di fine selezionabili a partire dallo slot libero indicato.
     *
     * Determina gli orari di fine validi successivi a oraInizio fino all'orario di chiusura (FasciaOraria#ORA_CHIUSURA) interrompendo la selezione prima di eventuali slot successivi gia' occupati dall'aula (FI3.1e, FI3.4a).
     *
     * @pre data != null && oraInizio != null && getStato(data, oraInizio) == StatoSlot.LIBERO && lo slot appartiene alla settimana di riferimento e alla fascia 08:00-18:00
     *
     * @post Lo stato del diario settimanale rimane invariato.
     *
     * @param[in] data Giorno della settimana di riferimento in cui inizia la selezione.
     * @param[in] oraInizio Ora di inizio dello slot libero selezionato come partenza.
     *
     * @return Lista ordinata delle ore di fine selezionabili che non generano sovrapposizioni per l'aula.
     *
     * @see #getStato
     * @see StatoSlot
     * @see FasciaOraria#ORA_CHIUSURA
     */
    public List<LocalTime> getOreFineSelezionabili(LocalDate data, LocalTime oraInizio) {
        List<LocalTime> oreFine = new ArrayList<>();
        LocalTime corrente = oraInizio;

        while (corrente.isBefore(FasciaOraria.ORA_CHIUSURA)) {
            StatoSlot statoCorrente = getStato(data, corrente);
            // Interrompiamo la selezione prima del primo slot indisponibile per evitare sovrapposizioni sull'aula
            if (statoCorrente == StatoSlot.AULA_OCCUPATA || statoCorrente == StatoSlot.NON_PRENOTABILE) {
                break;
            }
            LocalTime fineCandidata = corrente.plusHours(PASSO_ORE_SLOT);
            oreFine.add(fineCandidata);
            corrente = fineCandidata;
        }

        return Collections.unmodifiableList(oreFine);
    }
    
    /**
     * @brief Segna come non prenotabile uno slot libero (giorno non didattico o orario gia' trascorso).
     *
     * @pre data != null && oraInizio != null && getStato(data, oraInizio) == StatoSlot.LIBERO && lo slot appartiene alla settimana di riferimento e alla fascia 08:00-18:00
     *
     * @post getStato(data, oraInizio) restituisce StatoSlot#NON_PRENOTABILE e getPrenotazione(data, oraInizio) e' vuoto.
     *
     * @param[in] data Giorno dello slot, all'interno della settimana di riferimento.
     * @param[in] oraInizio Ora di inizio dello slot.
     *
     * @see StatoSlot#NON_PRENOTABILE
     */
    public void impostaNonPrenotabile(LocalDate data, LocalTime oraInizio) {
        SlotInfo slot = getSlotInfo(data, oraInizio);
        slot.stato = StatoSlot.NON_PRENOTABILE;
        slot.prenotazione = null;
    }

    // Popola tutti gli slot orari dei 7 giorni della settimana nello stato iniziale LIBERO
    private void inizializzaGrigliaSettimanale() {
        for (int giorno = 0; giorno < GIORNI_SETTIMANA; giorno++) {
            LocalDate dataGiorno = inizioSettimana.plusDays(giorno);
            for (int ora = FasciaOraria.ORA_APERTURA.getHour(); ora < FasciaOraria.ORA_CHIUSURA.getHour(); ora += PASSO_ORE_SLOT) {
                LocalDateTime chiave = LocalDateTime.of(dataGiorno, LocalTime.of(ora, 0));
                griglia.put(chiave, new SlotInfo(StatoSlot.LIBERO, null));
            }
        }
    }

    // Centralizza il recupero della cella dalla griglia: per precondizione lo slot appartiene
    // alla settimana di riferimento e alla fascia 08:00-18:00.
    private SlotInfo getSlotInfo(LocalDate data, LocalTime oraInizio) {
        return griglia.get(LocalDateTime.of(data, oraInizio));
    }
}