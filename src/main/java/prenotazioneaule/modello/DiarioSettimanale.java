/**
 * @file DiarioSettimanale.java
 * @brief Griglia settimanale delle occupazioni.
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
 * @brief Griglia settimanale delle occupazioni di un'aula e degli
 *        impegni di un docente (FI3.1a-FI3.1e, IU1.5).
 *
 * La settimana rappresentata e' quella che contiene la data di
 * riferimento.
 */
public class DiarioSettimanale {
    private final Aula aula;
    private final Docente docente;
    private final LocalDate dataRiferimento;

    /**
     * @brief Costruttore.
     * @param[in] aula L'aula visualizzata.
     * @param[in] docente Il docente di cui considerare gli impegni.
     * @param[in] dataRiferimento Una data della settimana da visualizzare.
     * @post
     * Tutti gli slot sono nello stato LIBERO.
     */
    public DiarioSettimanale(Aula aula, Docente docente, LocalDate dataRiferimento) {
        this.aula = aula;
        this.docente = docente;
        this.dataRiferimento = dataRiferimento;
    }

    /**
     * @brief Restituisce lo stato di uno slot.
     * @param[in] data Giorno dello slot.
     * @param[in] oraInizio Ora di inizio dello slot.
     * @return Lo stato dello slot.
     */
    public StatoSlot getStato(LocalDate data, LocalTime oraInizio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la causa dell'occupazione di uno slot.
     * @param[in] data Giorno dello slot.
     * @param[in] oraInizio Ora di inizio dello slot.
     * @return AULA_OCCUPATA oppure DOCENTE_IMPEGNATO.
     * @pre
     * Lo slot non e' LIBERO ne' NON_PRENOTABILE (vedi #getStato).
     */
    public TipoConflitto getCausa(LocalDate data, LocalTime oraInizio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la prenotazione che occupa uno slot.
     * @param[in] data Giorno dello slot.
     * @param[in] oraInizio Ora di inizio dello slot.
     * @return La prenotazione, oppure un Optional vuoto se lo slot e' libero.
     */
    public Optional<Prenotazione> getPrenotazione(LocalDate data, LocalTime oraInizio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Imposta lo stato degli slot compresi in un intervallo.
     * @param[in] data Giorno.
     * @param[in] oraInizio Ora di inizio dell'intervallo.
     * @param[in] oraFine Ora di fine dell'intervallo.
     * @param[in] prenotazione La prenotazione che occupa gli slot.
     * @post
     * Gli slot dell'intervallo risultano occupati da prenotazione.
     */
    public void impostaSlot(LocalDate data, LocalTime oraInizio, LocalTime oraFine,
                            Prenotazione prenotazione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce le ore di fine selezionabili a partire da uno slot.
     * @param[in] data Giorno.
     * @param[in] oraInizio Ora di inizio selezionata.
     * @return Le ore di fine che non generano sovrapposizioni.
     * @pre
     * Lo slot di inizio e' LIBERO (vedi #getStato).
     */
    public List<LocalTime> getOreFineSelezionabili(LocalDate data, LocalTime oraInizio) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
