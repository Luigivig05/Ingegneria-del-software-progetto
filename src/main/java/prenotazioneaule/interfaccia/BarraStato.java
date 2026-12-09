/**
 * @file BarraStato.java
 * @brief Definizione della classe BarraStato.
 * 
 * Modella la barra di stato permanente della finestra principale, incaricata
 * di mostrare costantemente nella parte inferiore dell'interfaccia l'esito
 * dell'ultimo salvataggio dell'archivio.
 * 
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.interfaccia;

import java.time.LocalDateTime;
import prenotazioneaule.logica.EsitoSalvataggio;

/**
 * @brief Componente grafico permanente che mostra l'esito dell'ultimo salvataggio
 *        (FI6.1d, IU1.1b).
 * 
 * Visualizza costantemente nella parte inferiore della finestra principale
 * la conferma dell'ultimo salvataggio dell'archivio andato a buon fine corredata
 * di data e ora, oppure la segnalazione testuale di mancato salvataggio in caso
 * di errore (UC19).
 * 
 * @see FinestraPrincipale
 * @see EsitoSalvataggio
 */
public class BarraStato {
    private String messaggio;
    private LocalDateTime dataOraUltimoSalvataggio;

    /**
     * @brief Aggiorna la barra di stato in base all'esito di un salvataggio (IU1.1b, UC19).
     *
     * Se il salvataggio è riuscito, registra data e ora dell'operazione e
     * aggiorna il testo della barra con la conferma indicando data e ora; in caso
     * di fallimento, segnala il mancato salvataggio senza sovrascrivere data e 
     * ora dell'ultimo salvataggio riuscito.
     *
     * @param[in] esito Esito del salvataggio dell'archivio, con data, ora e
     *                  relativo messaggio.
     * @pre `esito != null`.
     * @post Se `esito.isRiuscito()` è true, `getDataOraUltimoSalvataggio()`
     *       restituisce `esito.getDataOra()` e il testo della barra riporta la conferma.
     * @post Se `esito.isRiuscito()` è false, il testo della barra segnala il mancato
     *       salvataggio mantenendo invariato `getDataOraUltimoSalvataggio()`.
     * @see EsitoSalvataggio
     * @see #getDataOraUltimoSalvataggio()
     */
    public void aggiorna(EsitoSalvataggio esito) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Mostra un messaggio testuale nella barra di stato.
     * 
     * Aggiorna il testo visualizzato nella barra senza modificare
     * data e ora dell'ultimo salvataggio registrato.
     * 
     * @param[in] messaggio Testo da visualizzare nella barra di stato.
     * @pre `messaggio != null && !messaggio.trim().isEmpty()`.
     * @post Il testo mostrato nella barra di stato è aggiornato con `messaggio`.
     * @post `getDataOraUltimoSalvataggio()` resta invariato.
     */
    public void mostraMessaggio(String messaggio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce data e ora dell'ultimo salvataggio riuscito (FI6.1c, FI6.1d).
     *
     * @return Data e ora (`LocalDateTime`) dell'ultimo salvataggio completato
     *         con successo, oppure `null` se nella sessione corrente non è
     *         ancora stato effettuato alcun salvataggio riuscito.
     * @post Lo stato interno della barra di stato non viene modificato.
     * @see #aggiorna(EsitoSalvataggio)
     */
    public LocalDateTime getDataOraUltimoSalvataggio() {
        return dataOraUltimoSalvataggio;
    }
}
