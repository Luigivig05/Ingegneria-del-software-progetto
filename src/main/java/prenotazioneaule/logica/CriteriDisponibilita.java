/**
 * @file CriteriDisponibilita.java
 * @brief Criteri di ricerca delle aule disponibili.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

import java.time.LocalDate;
import java.time.LocalTime;
import prenotazioneaule.modello.Docente;
import prenotazioneaule.modello.ErroriValidazione;

/**
 * @brief Oggetto immutabile con i parametri di ricerca delle aule
 *        libere in una fascia oraria (FI3.1a-FI3.1e).
 */
public class CriteriDisponibilita {
    private final Docente docente;
    private final LocalDate data;
    private final LocalTime oraInizio;
    private final LocalTime oraFine;
    private final Integer capienzaMinima;

    /**
     * @brief Costruttore.
     * @param[in] docente Docente che terra' l'attivita'.
     * @param[in] data Data richiesta.
     * @param[in] oraInizio Ora di inizio.
     * @param[in] oraFine Ora di fine.
     * @param[in] capienzaMinima Capienza minima, oppure null.
     */
    public CriteriDisponibilita(Docente docente, LocalDate data, LocalTime oraInizio,
                                LocalTime oraFine, Integer capienzaMinima) {
        this.docente = docente;
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.capienzaMinima = capienzaMinima;
    }

    /**
     * @brief Verifica la validita' dei criteri.
     * @return Gli errori rilevati (vuoto se i criteri sono validi).
     */
    public ErroriValidazione verifica() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il docente.
     * @return Il docente.
     */
    public Docente getDocente() {
        return docente;
    }

    /**
     * @brief Restituisce la data.
     * @return La data.
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * @brief Restituisce l'ora di inizio.
     * @return L'ora di inizio.
     */
    public LocalTime getOraInizio() {
        return oraInizio;
    }

    /**
     * @brief Restituisce l'ora di fine.
     * @return L'ora di fine.
     */
    public LocalTime getOraFine() {
        return oraFine;
    }

    /**
     * @brief Restituisce la capienza minima.
     * @return La capienza minima, oppure null se non specificata.
     */
    public Integer getCapienzaMinima() {
        return capienzaMinima;
    }
}
