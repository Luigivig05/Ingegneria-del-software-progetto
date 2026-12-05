/**
 * @file GeneratoreNotifiche.java
 * @brief Composizione delle e-mail di notifica.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

import java.util.List;
import prenotazioneaule.notifiche.Email;

/**
 * @brief Stabilisce destinatari e contenuto delle e-mail di notifica
 *        a partire da un EventoNotifiche (UC17, NF2).
 */
public class GeneratoreNotifiche {

    /**
     * @brief Compone l'e-mail di benvenuto al docente registrato.
     * @param[in] evento L'evento da notificare.
     * @return Le e-mail da registrare.
     * @pre
     * `evento.getTipo()` vale REGISTRAZIONE_DOCENTE.
     */
    public List<Email> registrazioneDocente(EventoNotifiche evento) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Compone l'e-mail di conferma di una nuova prenotazione.
     * @param[in] evento L'evento da notificare.
     * @return Le e-mail da registrare.
     * @pre
     * `evento.getTipo()` vale NUOVA_PRENOTAZIONE.
     */
    public List<Email> prenotazione(EventoNotifiche evento) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Compone l'e-mail di avviso di modifica di una prenotazione.
     * @param[in] evento L'evento da notificare.
     * @return Le e-mail da registrare.
     * @pre
     * `evento.getTipo()` vale MODIFICA_PRENOTAZIONE.
     */
    public List<Email> modificaPrenotazione(EventoNotifiche evento) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Compone l'e-mail di avviso di cancellazione di una prenotazione.
     * @param[in] evento L'evento da notificare.
     * @return Le e-mail da registrare.
     * @pre
     * `evento.getTipo()` vale CANCELLAZIONE_PRENOTAZIONE.
     */
    public List<Email> cancellazionePrenotazione(EventoNotifiche evento) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Compone l'e-mail di riepilogo di una serie ricorrente.
     * @param[in] evento L'evento da notificare.
     * @return Le e-mail da registrare.
     * @pre
     * `evento.getTipo()` vale SERIE_RICORRENTE.
     */
    public List<Email> serie(EventoNotifiche evento) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Compone le e-mail ai docenti con prenotazioni future nell'aula di cui e' stata ridotta la capienza.
     * @param[in] evento L'evento da notificare.
     * @return Le e-mail da registrare.
     * @pre
     * `evento.getTipo()` vale RIDUZIONE_CAPIENZA.
     */
    public List<Email> riduzioneCapienza(EventoNotifiche evento) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Compone le e-mail ai docenti le cui prenotazioni future sono state rimosse per la cancellazione dell'aula.
     * @param[in] evento L'evento da notificare.
     * @return Le e-mail da registrare.
     * @pre
     * `evento.getTipo()` vale CANCELLAZIONE_AULA.
     */
    public List<Email> cancellazioneAula(EventoNotifiche evento) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
