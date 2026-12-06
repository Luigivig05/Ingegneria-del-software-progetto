/**
 * @file ConflittiException.java
 * @brief Eccezione che segnala sovrapposizioni temporali con prenotazioni
 *        esistenti.
 *
 * Specializza OperazioneRifiutataException per il caso in cui una
 * prenotazione singola, da inserire o da modificare, si sovrappone a
 * prenotazioni gia' registrate per la stessa aula o per lo stesso
 * docente. Oltre al messaggio per l'utente, trasporta l'elenco dei
 * conflitti rilevati, cosi' che l'interfaccia grafica possa mostrare il
 * tipo di ciascuna sovrapposizione.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 06/12/2026
 * @version 1.1
 */
package prenotazioneaule.logica;

import java.util.List;
import prenotazioneaule.modello.Conflitto;

/**
 * @brief Segnala che una prenotazione singola si sovrappone a
 *        prenotazioni esistenti dell'aula o del docente.
 *
 * Viene sollevata da:
 * - ServizioPrenotazioni#inserisciSingola, se nella fascia richiesta
 *   l'aula e' gia' occupata (FI3.4a) o il docente e' gia' impegnato in
 *   un'altra aula (FI3.4b);
 * - ServizioPrenotazioni#modificaOccorrenza, se la nuova fascia si
 *   sovrappone ad altre prenotazioni, esclusa quella in modifica
 *   (FI7.3a).
 *
 * Nel normale utilizzo dell'interfaccia questa eccezione non si
 * verifica: il Diario Settimanale non consente di selezionare slot gia'
 * occupati dall'aula o in cui il docente e' impegnato (IU2.2a, IU2.2b).
 * Il servizio ripete comunque il controllo prima della registrazione,
 * cosi' che i vincoli FI3.4a e FI3.4b siano garantiti dalla logica
 * applicativa indipendentemente dall'interfaccia che la utilizza.
 *
 * Non viene sollevata per le serie ricorrenti: le date in conflitto
 * vengono saltate e riportate in EsitoOperazione#getConflitti (FI3.4e);
 * se i conflitti superano il 20% delle occorrenze generate, la serie e'
 * rifiutata con una OperazioneRifiutataException (FI3.4d).
 *
 * Quando viene sollevata, l'archivio in memoria non viene modificato
 * (vedi GestoreArchivio#esegui) e non viene inviata alcuna e-mail.
 * Due fasce consecutive non costituiscono un conflitto (vedi
 * FasciaOraria#siSovrapponeA).
 *
 * @see OperazioneRifiutataException
 * @see VerificatoreConflitti#trovaConflitti
 * @see Conflitto
 */
public class ConflittiException extends OperazioneRifiutataException {
    private final List<Conflitto> conflitti;

    /**
     * @brief Crea un'eccezione a partire dai conflitti rilevati.
     *
     * Il messaggio dell'eccezione e' fisso, in italiano e privo di
     * dettagli tecnici (NF14); i dettagli delle singole sovrapposizioni
     * sono accessibili attraverso #getConflitti.
     *
     * @pre `conflitti != null`.
     * @pre `conflitti` non e' vuota.
     * @pre Nessun elemento di `conflitti` e' null.
     * @post `getMessage()` restituisce
     *       "Sovrapposizione con prenotazioni esistenti".
     * @post `getConflitti()` restituisce il riferimento alla lista
     *       ricevuta come parametro.
     *
     * @param[in] conflitti Elenco dei conflitti rilevati da
     *            VerificatoreConflitti#trovaConflitti.
     */
    public ConflittiException(List<Conflitto> conflitti) {
        super("Sovrapposizione con prenotazioni esistenti");
        this.conflitti = conflitti;
    }

    /**
     * @brief Restituisce l'elenco dei conflitti che hanno causato il
     *        rifiuto dell'operazione.
     *
     * Consente all'interfaccia grafica di mostrare, per ciascuna
     * sovrapposizione, la prenotazione esistente coinvolta e il tipo di
     * conflitto (aula occupata o docente impegnato), tramite
     * GestoreMessaggi#mostraErrore.
     *
     * @return Il riferimento alla lista dei conflitti ricevuta dal
     *         costruttore; mai null e mai vuota.
     *
     * @see TipoConflitto
     */
    public List<Conflitto> getConflitti() {
        return conflitti;
    }
}