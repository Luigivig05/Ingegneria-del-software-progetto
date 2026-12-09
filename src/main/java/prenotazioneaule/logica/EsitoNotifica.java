/**
 * @file EsitoNotifica.java
 * @brief Esito della registrazione delle notifiche e-mail di
 *        un'operazione.
 *
 * Oggetto di esito del package logica: viene prodotto da
 * GestoreNotifiche#generaERegistra dopo il salvataggio riuscito di
 * un'operazione e raggiunge l'interfaccia grafica all'interno di
 * EsitoOperazione. In questa versione l'invio delle e-mail al Server
 * E-mail SMTP e' simulato: le e-mail vengono accodate a un file di log
 * tramite RegistroEmail (IS2.1).
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 06/12/2026
 * @version 1.1
 */
package prenotazioneaule.logica;

/**
 * @brief Esito immutabile della registrazione delle notifiche e-mail
 *        destinate ai docenti (UC17).
 *
 * Un esito negativo indica che la registrazione sul file di log non e'
 * andata a buon fine (RegistroEmail ha sollevato
 * ErroreRegistrazioneEmailException). Non annulla l'operazione, che e'
 * gia' stata salvata su file prima della notifica, e non comporta un
 * nuovo tentativo di invio: l'interfaccia mostra al Segretario, tramite
 * GestoreMessaggi, un avviso che comunica il completamento
 * dell'operazione e il mancato invio dell'e-mail (UC17 flusso 4c;
 * FI3.6b, FI4.4b, FI7.4b; IU3.9).
 *
 * Viene creato solo per le operazioni che prevedono l'invio di
 * e-mail; per le altre EsitoOperazione#getEsitoNotifica restituisce
 * null.
 *
 * @see GestoreNotifiche#generaERegistra
 * @see EsitoOperazione#getEsitoNotifica
 */
public class EsitoNotifica {
    private final boolean riuscita;
    private final String messaggio;

    /**
     * @brief Crea l'esito della registrazione delle notifiche.
     *
     * @pre `messaggio != null` e non vuoto.
     * @post #isRiuscita restituisce `riuscita` e #getMessaggio
     *       restituisce `messaggio`; l'esito non puo' piu' essere
     *       modificato.
     *
     * @param[in] riuscita true se tutte le e-mail dell'evento sono state
     *            registrate; false se la registrazione non e' andata a
     *            buon fine.
     * @param[in] messaggio Messaggio da mostrare al Segretario,
     *            comprensibile e privo di dettagli tecnici (NF14): ad
     *            esempio "E-mail inviata" (IU3.9) oppure "Prenotazione
     *            salvata correttamente, ma l'e-mail di conferma non e'
     *            stata inviata" (UC12 flusso 9a).
     */
    public EsitoNotifica(boolean riuscita, String messaggio) {
        this.riuscita = riuscita;
        this.messaggio = messaggio;
    }

    /**
     * @brief Indica se le notifiche sono state registrate.
     *
     * @return true se tutte le e-mail dell'evento sono state registrate;
     *         false se la registrazione non e' andata a buon fine, nel
     *         qual caso il Segretario deve essere avvisato (UC17 4c).
     */
    public boolean isRiuscita() {
        return riuscita;
    }

    /**
     * @brief Restituisce il messaggio per il Segretario.
     *
     * @return Il messaggio ricevuto dal costruttore; mai null.
     */
    public String getMessaggio() {
        return messaggio;
    }
}