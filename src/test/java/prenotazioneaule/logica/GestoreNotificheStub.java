/**
 * @file GestoreNotificheStub.java
 * @brief Test stub di GestoreNotifiche.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */

package prenotazioneaule.logica;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Test stub di GestoreNotifiche, usato nei test dei servizi
 *        (ServizioAule, ServizioDocenti, ServizioPrenotazioni).
 *
 * Questa classe ha la stessa interfaccia di GestoreNotifiche ma non compone né registra
 * e-mail (test stub). Essendone una sottoclasse, può essere passata ai
 * servizi al posto del componente reale (principio di sostituzione di
 * Liskov). Permette di:
 * - sapere quali eventi sono stati notificati, e in che ordine;
 * - stabilire in anticipo l'esito restituito (riuscito o no), per
 *   verificare il caso di e-mail non inviata (UC17 flusso 4c).
 *
 * Così i test non scrivono sul file notifiche.log dell'applicazione. Il
 * generatore e il registro passati alla superclasse sono null perché non
 * vengono mai usati: #generaERegistra è ridefinito. La classe reale è
 * verificata a parte in GestoreNotificheTest. Questa classe si trova solo
 * nella cartella dei test: non fa parte dell'applicazione consegnata.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 14/12/2026
 * @version 1.1
 *
 * @see GestoreNotifiche
 * @see GestoreNotificheTest
 */
public class GestoreNotificheStub extends GestoreNotifiche {

    private final List<EventoNotifiche> eventiRicevuti = new ArrayList<>();
    private EsitoNotifica esitoDaRestituire = new EsitoNotifica(true, "E-mail inviata");

    /**
     * @brief Crea lo stub; per impostazione predefinita le notifiche
     *        risultano riuscite.
     */
    public GestoreNotificheStub() {
        super(null, null);
    }

    /**
     * @brief Imposta l'esito che #generaERegistra restituirà.
     * @param[in] esito L'esito da restituire.
     */
    public void setEsitoDaRestituire(EsitoNotifica esito) {
        this.esitoDaRestituire = esito;
    }

    /**
     * @brief Restituisce l'esito che lo stub restituisce.
     * @return L'esito impostato.
     */
    public EsitoNotifica getEsitoDaRestituire() {
        return esitoDaRestituire;
    }

    /**
     * @brief Restituisce gli eventi ricevuti, nell'ordine di arrivo.
     * @return La lista degli eventi notificati.
     */
    public List<EventoNotifiche> getEventiRicevuti() {
        return eventiRicevuti;
    }

    /**
     * @brief Simula la notifica senza comporre né registrare e-mail.
     * @param[in] evento L'evento da notificare, che viene memorizzato.
     * @return L'esito impostato con #setEsitoDaRestituire.
     */
    @Override
    public EsitoNotifica generaERegistra(EventoNotifiche evento) {
        eventiRicevuti.add(evento);
        return esitoDaRestituire;
    }
}
