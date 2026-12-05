/**
 * @file EsitoOperazione.java
 * @brief Esito di un'operazione restituito all'interfaccia.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

import java.util.List;
import prenotazioneaule.modello.Conflitto;

/**
 * @brief Esito immutabile di un'operazione completata, restituito
 *        all'interfaccia grafica.
 */
public class EsitoOperazione {
    private final String messaggio;
    private final EsitoSalvataggio esitoSalvataggio;
    private final List<Conflitto> conflitti;
    private final EsitoNotifica esitoNotifica;

    /**
     * @brief Costruttore.
     * @param[in] messaggio Messaggio riepilogativo.
     * @param[in] esitoSalvataggio Esito del salvataggio su file.
     * @param[in] conflitti Date saltate per conflitto in una serie
     *                      ricorrente (lista vuota se nessuna).
     * @param[in] esitoNotifica Esito delle notifiche, oppure null se
     *                          l'operazione non prevede notifiche.
     */
    public EsitoOperazione(String messaggio, EsitoSalvataggio esitoSalvataggio,
                           List<Conflitto> conflitti, EsitoNotifica esitoNotifica) {
        this.messaggio = messaggio;
        this.esitoSalvataggio = esitoSalvataggio;
        this.conflitti = conflitti;
        this.esitoNotifica = esitoNotifica;
    }

    /**
     * @brief Restituisce il messaggio riepilogativo.
     * @return Il messaggio.
     */
    public String getMessaggio() {
        return messaggio;
    }

    /**
     * @brief Restituisce l'esito del salvataggio.
     * @return L'esito del salvataggio.
     */
    public EsitoSalvataggio getEsitoSalvataggio() {
        return esitoSalvataggio;
    }

    /**
     * @brief Restituisce le date saltate per conflitto.
     * @return La lista dei conflitti.
     */
    public List<Conflitto> getConflitti() {
        return conflitti;
    }

    /**
     * @brief Restituisce l'esito delle notifiche.
     * @return L'esito, oppure null se non previsto.
     */
    public EsitoNotifica getEsitoNotifica() {
        return esitoNotifica;
    }
}
