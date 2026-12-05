/**
 * @file EventoNotifiche.java
 * @brief Dati di un evento da notificare.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

import java.util.List;
import prenotazioneaule.modello.Aula;
import prenotazioneaule.modello.Docente;
import prenotazioneaule.modello.Prenotazione;

/**
 * @brief Dati di un evento che richiede l'invio di notifiche e-mail.
 */
public class EventoNotifiche {
    private final TipoEventoNotifica tipo;
    private final List<Prenotazione> prenotazioni;
    private final Docente docente;
    private final Aula aula;

    /**
     * @brief Costruttore.
     * @param[in] tipo Tipologia dell'evento.
     * @param[in] prenotazioni Prenotazioni coinvolte (eventualmente vuota).
     * @param[in] docente Docente coinvolto, oppure null.
     * @param[in] aula Aula coinvolta, oppure null.
     */
    public EventoNotifiche(TipoEventoNotifica tipo, List<Prenotazione> prenotazioni,
                           Docente docente, Aula aula) {
        this.tipo = tipo;
        this.prenotazioni = prenotazioni;
        this.docente = docente;
        this.aula = aula;
    }

    /**
     * @brief Restituisce la tipologia dell'evento.
     * @return La tipologia.
     */
    public TipoEventoNotifica getTipo() {
        return tipo;
    }

    /**
     * @brief Restituisce le prenotazioni coinvolte.
     * @return Le prenotazioni.
     */
    public List<Prenotazione> getPrenotazioni() {
        return prenotazioni;
    }

    /**
     * @brief Restituisce il docente coinvolto.
     * @return Il docente, oppure null.
     */
    public Docente getDocente() {
        return docente;
    }

    /**
     * @brief Restituisce l'aula coinvolta.
     * @return L'aula, oppure null.
     */
    public Aula getAula() {
        return aula;
    }
}
