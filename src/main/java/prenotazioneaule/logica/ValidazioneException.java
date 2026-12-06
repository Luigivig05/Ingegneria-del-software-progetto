/**
 * @file ValidazioneException.java
 * 
 * @brief Definizione della classe ValidazioneException.
 *
 * Modella l'eccezione sollevata dalla logica applicativa quando i dati
 * inseriti non superano i controlli di validazione.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

import prenotazioneaule.modello.ErroriValidazione;

/**
 * @brief Eccezione sollevata quando i dati inseriti non superano la validazione (IU3.1).
 *
 * Estende OperazioneRifiutataException e incapsula gli errori rilevati sui
 * singoli campi tramite ErroriValidazione, cosi' che l'interfaccia grafica
 * possa mostrarli accanto a ciascun campo errato.
 *
 * @invariant `errori != null && !errori.isVuoto()`
 *
 * @see OperazioneRifiutataException
 * @see ErroriValidazione
 */
public class ValidazioneException extends OperazioneRifiutataException {
    private final ErroriValidazione errori;

    /**
     * @brief Costruttore. Crea una nuova eccezione con gli errori di validazione rilevati.
     *
     * @pre `errori != null && !errori.isVuoto()`
     * @post L'istanza e' inizializzata e `getErrori()` restituisce gli errori forniti.
     *
     * @param[in] errori Raccolta non vuota degli errori rilevati sui singoli campi.
     *
     * @see ErroriValidazione
     * @see ErroriValidazione#isVuoto()
     * @see #getErrori()
     */
    public ValidazioneException(ErroriValidazione errori) {
        super("Dati non validi");
        this.errori = errori;
    }

    /**
     * @brief Restituisce gli errori di validazione rilevati sui singoli campi.
     *
     * @return Istanza non nulla e non vuota di ErroriValidazione.
     *
     * @see #ValidazioneException(ErroriValidazione)
     * @see ErroriValidazione
     */
    public ErroriValidazione getErrori() {
        return errori;
    }
}
