/**
 * @file EsitoSalvataggio.java
 * @brief Esito dell'ultimo salvataggio su file.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

import java.time.LocalDateTime;

/**
 * @brief Esito immutabile di un salvataggio su file, mostrato nella
 *        barra di stato (FI6.1d, IU1.1b).
 */
public class EsitoSalvataggio {
    private final boolean riuscito;
    private final LocalDateTime dataOra;
    private final String messaggio;

    /**
     * @brief Costruttore.
     * @param[in] riuscito true se il salvataggio e' riuscito.
     * @param[in] dataOra Data e ora del salvataggio.
     * @param[in] messaggio Messaggio per l'utente.
     */
    public EsitoSalvataggio(boolean riuscito, LocalDateTime dataOra, String messaggio) {
        this.riuscito = riuscito;
        this.dataOra = dataOra;
        this.messaggio = messaggio;
    }

    /**
     * @brief Indica se il salvataggio e' riuscito.
     * @return true se riuscito.
     */
    public boolean isRiuscito() {
        return riuscito;
    }

    /**
     * @brief Restituisce data e ora del salvataggio.
     * @return Data e ora.
     */
    public LocalDateTime getDataOra() {
        return dataOra;
    }

    /**
     * @brief Restituisce il messaggio per l'utente.
     * @return Il messaggio.
     */
    public String getMessaggio() {
        return messaggio;
    }
}
