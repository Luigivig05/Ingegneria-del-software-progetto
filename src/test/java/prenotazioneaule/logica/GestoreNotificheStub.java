/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 *
 * @author rizzi
 */
package prenotazioneaule.logica;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Test stub di GestoreNotifiche, usato nei test dei servizi.
 *
 * Sostituisce il componente reale delle notifiche senza comporre ne'
 * registrare e-mail (Lez. 18, test stub). Essendo una sottoclasse di
 * GestoreNotifiche, puo' essere passato ai servizi al posto del componente
 * reale (principio di sostituzione di Liskov, LSP). Permette di:
 * - sapere quali eventi sono stati notificati, e in che ordine;
 * - stabilire in anticipo l'esito restituito (riuscito o no), per
 *   verificare il caso di e-mail non inviata (UC17 flusso 4c).
 *
 * Il generatore e il registro passati alla superclasse sono null perche'
 * non vengono mai usati: #generaERegistra e' ridefinito.
 * Si trova solo nella cartella dei test: non fa parte dell'applicazione.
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
     * @brief Imposta l'esito che #generaERegistra restituira'.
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
     * @brief Simula la notifica: memorizza l'evento e restituisce l'esito
     *        impostato, senza comporre ne' registrare e-mail.
     */
    @Override
    public EsitoNotifica generaERegistra(EventoNotifiche evento) {
        eventiRicevuti.add(evento);
        return esitoDaRestituire;
    }
}
