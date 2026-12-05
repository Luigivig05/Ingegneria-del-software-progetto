/**
 * @file BarraStato.java
 * @brief Barra di stato con l'esito dell'ultimo salvataggio.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.interfaccia;

import java.time.LocalDateTime;
import prenotazioneaule.logica.EsitoSalvataggio;

/**
 * @brief Componente grafico che mostra l'esito dell'ultimo salvataggio
 *        (FI6.1d, IU1.1b).
 */
public class BarraStato {
    private String messaggio;
    private LocalDateTime dataOraUltimoSalvataggio;

    /**
     * @brief Aggiorna la barra in base all'esito di un salvataggio.
     * @param[in] esito L'esito del salvataggio.
     */
    public void aggiorna(EsitoSalvataggio esito) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra un messaggio nella barra di stato.
     * @param[in] messaggio Il messaggio.
     */
    public void mostraMessaggio(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce data e ora dell'ultimo salvataggio riuscito.
     * @return Data e ora, oppure null se non disponibili.
     */
    public LocalDateTime getDataOraUltimoSalvataggio() {
        return dataOraUltimoSalvataggio;
    }
}
