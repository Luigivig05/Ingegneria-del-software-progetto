/**
 * @file TipoConflitto.java
 * @brief Definizione dell'enumerazione TipoConflitto.
 *
 * Elenca le possibili tipologie di conflitto temporale rilevabili durante la verifica di disponibilita' per l'inserimento o la modifica di una prenotazione.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

/**
 * @brief Causa di un conflitto rilevato su una fascia oraria durante la validazione di una prenotazione (FI3.4a, FI3.4b).
 *
 * Classifica il motivo per cui una fascia oraria risulta non disponibile a causa della sovrapposizione con una prenotazione gia' registrata in archivio.
 *
 * @see Conflitto
 * @see Prenotazione
 */
public enum TipoConflitto {
    
    /**
     * @brief L'aula selezionata risulta gia' occupata da un'altra prenotazione nella fascia oraria richiesta (FI3.4a).
     */
    AULA_OCCUPATA,
    
    /**
     * @brief Il docente responsabile selezionato risulta gia' impegnato in un'altra prenotazione nella stessa fascia oraria (FI3.4b).
     */
    DOCENTE_IMPEGNATO
}
