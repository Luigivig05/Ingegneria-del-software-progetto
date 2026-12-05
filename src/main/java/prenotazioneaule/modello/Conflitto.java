/**
 * @file Conflitto.java
 * @brief Conflitto rilevato su una data.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import java.time.LocalDate;

/**
 * @brief Sovrapposizione rilevata in una data rispetto a una
 *        prenotazione esistente.
 */
public class Conflitto {
    private final LocalDate data;
    private final TipoConflitto tipo;
    private final Prenotazione prenotazione;

    /**
     * @brief Costruttore.
     * @param[in] data Data del conflitto.
     * @param[in] tipo Causa del conflitto.
     * @param[in] prenotazione Prenotazione esistente in conflitto.
     */
    public Conflitto(LocalDate data, TipoConflitto tipo, Prenotazione prenotazione) {
        this.data = data;
        this.tipo = tipo;
        this.prenotazione = prenotazione;
    }

    /**
     * @brief Restituisce la data del conflitto.
     * @return La data.
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * @brief Restituisce la causa del conflitto.
     * @return AULA_OCCUPATA oppure DOCENTE_IMPEGNATO.
     */
    public TipoConflitto getTipo() {
        return tipo;
    }

    /**
     * @brief Restituisce la prenotazione esistente in conflitto.
     * @return La prenotazione.
     */
    public Prenotazione getPrenotazione() {
        return prenotazione;
    }
}
