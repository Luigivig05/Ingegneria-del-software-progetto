/**
 * @file EsitoOperazione.java
 * @brief Esito di un'operazione completata, restituito all'interfaccia
 *        grafica.
 *
 * Oggetto di esito del package logica: e' il valore restituito dai
 * metodi di ServizioAule, ServizioDocenti e ServizioPrenotazioni che
 * modificano l'archivio. Raccoglie in un unico oggetto immutabile tutto
 * cio' che l'interfaccia deve mostrare al Segretario dopo l'operazione,
 * cosi' che l'interfaccia non debba comunicare direttamente con
 * GestoreArchivio, con la persistenza o con le notifiche.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 06/12/2026
 * @version 1.1
 */
package prenotazioneaule.logica;

import java.util.List;
import prenotazioneaule.modello.Conflitto;

/**
 * @brief Esito immutabile di un'operazione completata e salvata su
 *        file, restituito all'interfaccia grafica.
 *
 * Viene creato solo al termine di un'operazione riuscita, dopo il
 * salvataggio dell'archivio e l'eventuale registrazione delle
 * notifiche. Se l'operazione viene rifiutata o il salvataggio fallisce,
 * il servizio non restituisce un esito ma solleva un'eccezione
 * (OperazioneRifiutataException o ErrorePersistenzaException), che
 * l'interfaccia comunica con un messaggio di errore (IU3.6, IU3.7).
 *
 * L'esito contiene:
 * - il messaggio di conferma dell'operazione (es. UC13 passo 15,
 *   UC16 passo 7);
 * - l'esito del salvataggio, da mostrare nella barra di stato
 *   (FI6.1d, IU1.1b);
 * - le date saltate per conflitto, solo per le serie ricorrenti
 *   (FI3.4e, FI7.3a, IU3.2);
 * - l'esito delle notifiche e-mail, se l'operazione le prevede (UC17).
 *
 * La conferma di un'operazione riuscita non apre finestre di dialogo
 * modali: viene mostrata tramite la barra di stato e l'aggiornamento
 * delle viste. Le date saltate e il mancato invio dell'e-mail sono
 * invece comunicati con una finestra di dialogo tramite GestoreMessaggi.
 *
 * @invariant `getEsitoSalvataggio().isRiuscito()` e' true.
 * @invariant #getConflitti non restituisce mai null.
 *
 * @see EsitoSalvataggio
 * @see EsitoNotifica
 * @see BarraStato#aggiorna
 */
public class EsitoOperazione {
    private final String messaggio;
    private final EsitoSalvataggio esitoSalvataggio;
    private final List<Conflitto> conflitti;
    private final EsitoNotifica esitoNotifica;

    /**
     * @brief Crea l'esito di un'operazione completata.
     *
     * @pre `messaggio != null` e non vuoto.
     * @pre `esitoSalvataggio != null` e `esitoSalvataggio.isRiuscito()`.
     * @pre `conflitti != null`.
     * @post I getter restituiscono i valori ricevuti; l'esito non puo'
     *       piu' essere modificato.
     *
     * @param[in] messaggio Messaggio di conferma per il Segretario,
     *            comprensibile e privo di dettagli tecnici (NF14); per le
     *            serie indica il numero di occorrenze registrate,
     *            modificate o cancellate (UC13 passo 15, UC16 passo 7).
     * @param[in] esitoSalvataggio Esito del salvataggio dell'archivio su
     *            file, prodotto da GestoreArchivio#esegui.
     * @param[in] conflitti Date saltate per conflitto, ciascuna con il
     *            tipo di sovrapposizione (aula occupata o docente
     *            impegnato); lista vuota se nessuna data e' stata saltata
     *            o se l'operazione non riguarda una serie ricorrente.
     * @param[in] esitoNotifica Esito della registrazione delle e-mail
     *            (vedi GestoreNotifiche#generaERegistra), oppure null se
     *            l'operazione non prevede notifiche.
     */
    public EsitoOperazione(String messaggio, EsitoSalvataggio esitoSalvataggio,
                           List<Conflitto> conflitti, EsitoNotifica esitoNotifica) {
        this.messaggio = messaggio;
        this.esitoSalvataggio = esitoSalvataggio;
        this.conflitti = conflitti;
        this.esitoNotifica = esitoNotifica;
    }

    /**
     * @brief Restituisce il messaggio di conferma dell'operazione.
     *
     * L'interfaccia lo mostra senza finestre modali, tramite
     * BarraStato#mostraMessaggio.
     *
     * @return Il messaggio da mostrare al Segretario; mai null.
     */
    public String getMessaggio() {
        return messaggio;
    }

    /**
     * @brief Restituisce l'esito del salvataggio dell'archivio.
     *
     * L'interfaccia lo passa a BarraStato#aggiorna per mostrare la
     * conferma e l'orario dell'ultimo salvataggio (FI6.1d, IU1.1b).
     *
     * @return L'esito del salvataggio; mai null e sempre riuscito.
     */
    public EsitoSalvataggio getEsitoSalvataggio() {
        return esitoSalvataggio;
    }

    /**
     * @brief Restituisce le date saltate per conflitto in una serie
     *        ricorrente.
     *
     * Le date sono quelle non registrate nell'inserimento di una serie
     * (FI3.4e, UC13 flusso 12a) o non modificate nella modifica delle
     * occorrenze future (FI7.3a, UC18 flusso 8a), quando i conflitti non
     * superano il 20%. L'interfaccia le mostra con il relativo tipo di
     * sovrapposizione tramite GestoreMessaggi (IU3.2).
     *
     * @return La lista dei conflitti; vuota se nessuna data e' stata
     *         saltata o se l'operazione non riguarda una serie. Mai null.
     */
    public List<Conflitto> getConflitti() {
        return conflitti;
    }

    /**
     * @brief Restituisce l'esito delle notifiche e-mail.
     *
     * Se l'esito e' negativo, l'interfaccia avvisa il Segretario che
     * l'operazione e' stata completata ma l'e-mail non e' stata inviata
     * (UC17 flusso 4c; FI3.6b, FI4.4b, FI7.4b).
     *
     * @return L'esito delle notifiche, oppure null se l'operazione non
     *         prevede e-mail (es. inserimento di un'aula, UC2;
     *         eliminazione di un docente, UC9).
     */
    public EsitoNotifica getEsitoNotifica() {
        return esitoNotifica;
    }
}