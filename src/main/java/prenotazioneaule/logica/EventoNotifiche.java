/**
 * @file EventoNotifiche.java
 * @brief Dati di un evento che richiede l'invio di notifiche e-mail.
 *
 * Oggetto parametro del package logica: viene creato dai servizi
 * (ServizioAule, ServizioDocenti, ServizioPrenotazioni) dopo il
 * salvataggio riuscito di un'operazione e passato a
 * GestoreNotifiche#generaERegistra, che lo trasforma con
 * GeneratoreNotifiche nelle e-mail da registrare (UC17).
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 06/12/2026
 * @version 1.1
 */
package prenotazioneaule.logica;

import java.util.List;
import prenotazioneaule.modello.Aula;
import prenotazioneaule.modello.Docente;
import prenotazioneaule.modello.Prenotazione;

/**
 * @brief Oggetto immutabile con i dati di un evento da notificare ai
 *        docenti via e-mail (UC17).
 *
 * I campi compilati dipendono dal tipo dell'evento e corrispondono ai
 * dati che l'e-mail deve contenere (UC17 passo 2):
 * - TipoEventoNotifica#NUOVA_PRENOTAZIONE: `prenotazioni` contiene la
 *   sola prenotazione inserita (FI3.6a, UC17 2a);
 * - TipoEventoNotifica#SERIE_RICORRENTE: `prenotazioni` contiene le
 *   occorrenze salvate della serie (FI3.6a, UC17 2b);
 * - TipoEventoNotifica#MODIFICA_PRENOTAZIONE: `prenotazioni` contiene la
 *   prenotazione modificata o le occorrenze future modificate della
 *   serie (FI7.4a, UC17 2a-2b);
 * - TipoEventoNotifica#CANCELLAZIONE_PRENOTAZIONE: `prenotazioni`
 *   contiene la prenotazione cancellata o le occorrenze future
 *   cancellate della serie (FI4.4a, UC17 2a-2b);
 * - TipoEventoNotifica#RIDUZIONE_CAPIENZA: `aula` e' l'aula con i dati
 *   aggiornati e `prenotazioni` contiene le sue prenotazioni future
 *   (FI1.2b, UC17 2c);
 * - TipoEventoNotifica#CANCELLAZIONE_AULA: `aula` e' l'aula cancellata e
 *   `prenotazioni` contiene le prenotazioni future rimosse (FI1.3c,
 *   UC17 2d);
 * - TipoEventoNotifica#REGISTRAZIONE_DOCENTE: `docente` e' il docente
 *   registrato, `prenotazioni` e' vuota e `aula` e' null (FI2.1a,
 *   UC17 2e).
 *
 * Negli eventi che riguardano prenotazioni, `docente` e' null: il
 * docente responsabile e l'aula si ricavano da ciascuna prenotazione.
 * Gli eventi RIDUZIONE_CAPIENZA e CANCELLAZIONE_AULA si creano solo se
 * l'aula ha prenotazioni future (UC3 flusso 6a, UC4 flusso 8a).
 *
 * @see TipoEventoNotifica
 * @see GeneratoreNotifiche
 * @see GestoreNotifiche
 */
public class EventoNotifiche {
    private final TipoEventoNotifica tipo;
    private final List<Prenotazione> prenotazioni;
    private final Docente docente;
    private final Aula aula;

    /**
     * @brief Crea un evento da notificare.
     *
     * @pre `tipo != null` e `prenotazioni != null`.
     * @pre I campi sono compilati come indicato nella descrizione della
     *      classe per il tipo `tipo`; in particolare `prenotazioni` non
     *      e' vuota per tutti i tipi tranne REGISTRAZIONE_DOCENTE.
     * @pre L'operazione che ha generato l'evento e' gia' stata salvata su
     *      file (UC17, precondizioni).
     * @post I getter restituiscono i valori ricevuti; l'evento non puo'
     *       piu' essere modificato.
     *
     * @param[in] tipo Tipologia dell'evento.
     * @param[in] prenotazioni Prenotazioni coinvolte; lista vuota per
     *            TipoEventoNotifica#REGISTRAZIONE_DOCENTE.
     * @param[in] docente Docente registrato per
     *            TipoEventoNotifica#REGISTRAZIONE_DOCENTE; null negli
     *            altri casi.
     * @param[in] aula Aula coinvolta per
     *            TipoEventoNotifica#RIDUZIONE_CAPIENZA e
     *            TipoEventoNotifica#CANCELLAZIONE_AULA; null negli altri
     *            casi.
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
     *
     * Determina il metodo di GeneratoreNotifiche usato per comporre le
     * e-mail.
     *
     * @return La tipologia; mai null.
     */
    public TipoEventoNotifica getTipo() {
        return tipo;
    }

    /**
     * @brief Restituisce le prenotazioni coinvolte nell'evento.
     *
     * @return Le prenotazioni; lista vuota solo per
     *         TipoEventoNotifica#REGISTRAZIONE_DOCENTE, mai null.
     */
    public List<Prenotazione> getPrenotazioni() {
        return prenotazioni;
    }

    /**
     * @brief Restituisce il docente registrato.
     *
     * @return Il docente per TipoEventoNotifica#REGISTRAZIONE_DOCENTE;
     *         null negli altri casi.
     */
    public Docente getDocente() {
        return docente;
    }

    /**
     * @brief Restituisce l'aula coinvolta.
     *
     * @return L'aula per TipoEventoNotifica#RIDUZIONE_CAPIENZA e
     *         TipoEventoNotifica#CANCELLAZIONE_AULA; null negli altri
     *         casi.
     */
    public Aula getAula() {
        return aula;
    }
}