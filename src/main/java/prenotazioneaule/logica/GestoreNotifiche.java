/**
 * @file GestoreNotifiche.java
 * @brief Coordinamento della composizione e della registrazione delle notifiche e-mail.
 *
 * Componente del package logica che i servizi (ServizioAule,
 * ServizioDocenti, ServizioPrenotazioni) invocano dopo il salvataggio
 * riuscito di un'operazione. Fa da tramite tra la composizione delle
 * e-mail (GeneratoreNotifiche, package logica) e il loro recapito
 * simulato su file di log (RegistroEmail, package notifiche), cosi' che
 * i servizi non dipendano direttamente dal package notifiche.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 05/12/2026
 * @version 1.1
 */
package prenotazioneaule.logica;

import prenotazioneaule.notifiche.RegistroEmail;

/**
 * @brief Coordina la composizione delle e-mail (GeneratoreNotifiche) e
 *        il loro recapito (RegistroEmail), restituendone l'esito (UC17;
 *        FI3.6b, FI4.4b, FI7.4b).
 *
 * Un errore di recapito non annulla l'operazione che ha generato la
 * notifica, gia' salvata su file, e non comporta un nuovo tentativo di
 * invio: viene soltanto riportato nell'esito, cosi' che l'interfaccia
 * possa avvisare il Segretario (UC17 flusso 4c).
 *
 * @see GeneratoreNotifiche
 * @see EsitoNotifica
 */
public class GestoreNotifiche {
    private GeneratoreNotifiche generatore;
    private RegistroEmail registroEmail;

    /**
     * @brief Crea il gestore collegandolo al generatore e al registro delle e-mail.
     *
     * @param[in] generatore Il componente che compone le e-mail a partire
     *            dagli eventi.
     * @param[in] registroEmail Il componente che recapita le e-mail
     *            registrandole sul file di log (IS2.1).
     * @pre `generatore != null` e `registroEmail != null`.
     */
    public GestoreNotifiche(GeneratoreNotifiche generatore, RegistroEmail registroEmail) {
        this.generatore = generatore;
        this.registroEmail = registroEmail;
    }

    /**
     * @brief Compone e registra le e-mail relative a un evento (UC17).
     *
     * In base a EventoNotifiche#getTipo invoca il metodo corrispondente di
     * GeneratoreNotifiche (es. GeneratoreNotifiche#prenotazione per
     * TipoEventoNotifica#NUOVA_PRENOTAZIONE), poi passa le e-mail ottenute
     * a RegistroEmail#registraTutte. Se la registrazione solleva
     * ErroreRegistrazioneEmailException, l'eccezione non viene propagata:
     * l'errore e' riportato nell'esito restituito.
     *
     * @param[in] evento L'evento da notificare.
     * @pre `evento != null`, con i campi compilati come indicato in
     *      EventoNotifiche per il suo tipo.
     * @pre L'operazione che ha generato l'evento e' gia' stata salvata su
     *      file (UC17, precondizioni; vedi GestoreArchivio#esegui).
     * @return L'esito della registrazione:
     *         - riuscito, con il messaggio di conferma da mostrare al
     *           Segretario (es. "E-mail inviata", UC17 passo 5, IU3.9),
     *           se tutte le e-mail sono state registrate;
     *         - non riuscito, con un messaggio di avviso privo di dettagli
     *           tecnici (NF14), se la registrazione non e' andata a buon
     *           fine (UC17 flusso 4c).
     *
     *         Mai null.
     * @post Non solleva eccezioni e non ritenta l'invio.
     * @post L'archivio non viene modificato.
     */
    public EsitoNotifica generaERegistra(EventoNotifiche evento) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
