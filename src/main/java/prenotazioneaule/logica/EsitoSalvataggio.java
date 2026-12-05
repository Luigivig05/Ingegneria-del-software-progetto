/**
 * @file EsitoSalvataggio.java
 * @brief Esito di un salvataggio dell'archivio su file.
 *
 * Oggetto di esito del package logica: viene prodotto da
 * GestoreArchivio#esegui a ogni tentativo di salvataggio automatico
 * dell'archivio (UC19) e serve a mostrare al Segretario, nella barra di
 * stato, l'esito e l'orario dell'ultimo salvataggio (FI6.1d, IU1.1b).
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 05/12/2026
 * @version 1.1
 */
package prenotazioneaule.logica;

import java.time.LocalDateTime;

/**
 * @brief Esito immutabile di un tentativo di salvataggio dell'archivio su file (UC19).
 *
 * Rappresenta sia un salvataggio riuscito, mostrato nella barra di
 * stato come conferma con il relativo orario (UC19 passo 4), sia un
 * salvataggio non riuscito, segnalato come mancato salvataggio (UC19
 * flussi 2a e 2b).
 *
 * L'esito restituito all'interfaccia tramite
 * EsitoOperazione#getEsitoSalvataggio e' sempre riuscito: se il
 * salvataggio fallisce, il servizio solleva ErrorePersistenzaException e
 * l'interfaccia segnala il mancato salvataggio con BarraStato#mostraMessaggio.
 *
 * @see GestoreArchivio#getUltimoSalvataggio
 * @see BarraStato#aggiorna
 */
public class EsitoSalvataggio {
    private final boolean riuscito;
    private final LocalDateTime dataOra;
    private final String messaggio;

    /**
     * @brief Crea l'esito di un tentativo di salvataggio.
     *
     * @param[in] riuscito true se l'archivio e' stato scritto
     *            correttamente sul file; false se la scrittura non e'
     *            stata avviata o non e' stata completata (UC19 flussi 2a
     *            e 2b).
     * @param[in] dataOra Data e ora del tentativo di salvataggio.
     * @param[in] messaggio Messaggio da mostrare al Segretario,
     *            comprensibile e privo di dettagli tecnici (NF4, NF14).
     * @pre `dataOra != null`.
     * @pre `messaggio != null` e non vuoto.
     * @post I getter restituiscono i valori ricevuti; l'esito non puo'
     *       piu' essere modificato.
     */
    public EsitoSalvataggio(boolean riuscito, LocalDateTime dataOra, String messaggio) {
        this.riuscito = riuscito;
        this.dataOra = dataOra;
        this.messaggio = messaggio;
    }

    /**
     * @brief Indica se il salvataggio e' riuscito.
     * @return true se l'archivio e' stato scritto correttamente sul file;
     *         false se il salvataggio non e' riuscito e l'operazione e'
     *         stata annullata in memoria (FI6.3a).
     */
    public boolean isRiuscito() {
        return riuscito;
    }

    /**
     * @brief Restituisce data e ora del tentativo di salvataggio.
     *
     * Per un salvataggio riuscito e' l'orario mostrato nella barra di
     * stato come conferma dell'ultimo salvataggio (FI6.1d, IU1.1b).
     *
     * @return Data e ora del tentativo; mai null.
     */
    public LocalDateTime getDataOra() {
        return dataOra;
    }

    /**
     * @brief Restituisce il messaggio per il Segretario.
     * @return Il messaggio ricevuto dal costruttore, privo di dettagli
     *         tecnici; mai null.
     */
    public String getMessaggio() {
        return messaggio;
    }
}
