/**
 * @file Conflitto.java
 *
 * @brief Definizione della classe Conflitto.
 *
 * Modella una sovrapposizione temporale rilevata su una specifica data rispetto a una prenotazione gia' registrata, distinguendo tra indisponibilita' dell'aula e impegno del docente.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import java.time.LocalDate;

/**
 * @brief Sovrapposizione rilevata in una data rispetto a una prenotazione esistente.
 *
 * Oggetto immutabile che incapsula i dettagli di un conflitto individuato durante la verifica di disponibilita' o la pianificazione di una serie ricorrente (data, causa del conflitto e prenotazione gia' presente in archivio).
 *
 * @invariant La data, il tipo di conflitto e la prenotazione associata non sono mai null e non cambiano dopo la creazione.
 *
 * @see TipoConflitto
 * @see Prenotazione
 */
public class Conflitto {
    private final LocalDate data;
    private final TipoConflitto tipo;
    private final Prenotazione prenotazione;

    /**
     * @brief Costruisce una nuova istanza di Conflitto con i dettagli della sovrapposizione rilevata.
     *
     * @pre data != null && tipo != null && prenotazione != null
     *
     * @post Il conflitto e' inizializzato con i valori specificati, e' immutabile e soddisfa l'invariante della classe.
     *
     * @param[in] data Data in cui si verifica la sovrapposizione.
     * @param[in] tipo Causa del conflitto (aula occupata o docente impegnato).
     * @param[in] prenotazione Prenotazione gia' registrata che genera il conflitto.
     *
     * @see TipoConflitto
     * @see Prenotazione
     */
    public Conflitto(LocalDate data, TipoConflitto tipo, Prenotazione prenotazione) {
        this.data = data;
        this.tipo = tipo;
        this.prenotazione = prenotazione;
    }

    /**
     * @brief Restituisce la data in cui e' stato rilevato il conflitto.
     *
     * @post Lo stato del conflitto rimane invariato.
     *
     * @return La data del conflitto.
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * @brief Restituisce la causa del conflitto rilevato.
     *
     * @post Lo stato del conflitto rimane invariato.
     *
     * @return Il tipo di conflitto (AULA_OCCUPATA oppure DOCENTE_IMPEGNATO).
     *
     * @see TipoConflitto
     */
    public TipoConflitto getTipo() {
        return tipo;
    }

    /**
     * @brief Restituisce la prenotazione esistente che causa il conflitto.
     *
     * @post Lo stato del conflitto rimane invariato.
     *
     * @return La prenotazione gia' registrata in sovrapposizione.
     *
     * @see Prenotazione
     */
    public Prenotazione getPrenotazione() {
        return prenotazione;
    }
}
