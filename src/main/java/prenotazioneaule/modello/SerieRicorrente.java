/**
 * @file SerieRicorrente.java
 * @brief Dati di una serie di prenotazioni ricorrenti.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * @brief Metadati comuni a un insieme di prenotazioni generate con
 *        cadenza settimanale (ED3.2).
 * @invariant
 * `dataInizio <= dataTermine`
 */
public class SerieRicorrente implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * @brief Distanza in giorni tra due occorrenze consecutive.
     */
    public static final int CADENZA_GIORNI = 7;

    private final String codice;
    private final LocalDate dataInizio;
    private final LocalDate dataTermine;

    /**
     * @brief Costruttore.
     * @param[in] codice Codice identificativo della serie.
     * @param[in] dataInizio Data della prima occorrenza.
     * @param[in] dataTermine Data limite della serie.
     */
    public SerieRicorrente(String codice, LocalDate dataInizio, LocalDate dataTermine) {
        this.codice = codice;
        this.dataInizio = dataInizio;
        this.dataTermine = dataTermine;
    }

    /**
     * @brief Restituisce il codice della serie.
     * @return Il codice.
     */
    public String getCodice() {
        return codice;
    }

    /**
     * @brief Restituisce la data di inizio.
     * @return La data di inizio.
     */
    public LocalDate getDataInizio() {
        return dataInizio;
    }

    /**
     * @brief Restituisce la data di termine.
     * @return La data di termine.
     */
    public LocalDate getDataTermine() {
        return dataTermine;
    }
}
