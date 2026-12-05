/**
 * @file GestoreNotifiche.java
 * @brief Coordinamento della generazione e registrazione delle notifiche.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

import prenotazioneaule.notifiche.RegistroEmail;

/**
 * @brief Coordina la composizione delle e-mail (GeneratoreNotifiche) e
 *        il loro recapito (RegistroEmail) (FI3.6b, FI4.4b, FI7.4b).
 */
public class GestoreNotifiche {
    private GeneratoreNotifiche generatore;
    private RegistroEmail registroEmail;

    /**
     * @brief Costruttore.
     * @param[in] generatore Il generatore delle e-mail.
     * @param[in] registroEmail Il registro su cui recapitarle.
     */
    public GestoreNotifiche(GeneratoreNotifiche generatore, RegistroEmail registroEmail) {
        this.generatore = generatore;
        this.registroEmail = registroEmail;
    }

    /**
     * @brief Genera e registra le e-mail relative a un evento.
     *
     * Un errore di registrazione non viene propagato: e' riportato
     * nell'esito restituito (UC17, flusso 4c).
     *
     * @param[in] evento L'evento da notificare.
     * @return L'esito della registrazione.
     */
    public EsitoNotifica generaERegistra(EventoNotifiche evento) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
