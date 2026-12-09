/**
 * @file SchermataDiarioSettimanale.java
 * @brief Definizione della classe SchermataDiarioSettimanale.
 * 
 * Modella la schermata che mostra la griglia settimanale delle occupazioni
 * di un'aula e consente all'utente di selezionare data e fascia oraria libera
 * per una nuova prenotazione.
 * 
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.interfaccia;

import java.time.LocalDate;
import java.time.LocalTime;
import prenotazioneaule.modello.Aula;
import prenotazioneaule.modello.DiarioSettimanale;

/**
 * @brief Visualizzazione tabellare della settimana di un'aula, con
 *        selezione degli slot liberi (IU1.5, IU2.2a, IU2.2b).
 * 
 * Mostra lo stato degli slot orari dell'aula nei diversi giorni della
 * settimana e guida l'utente nella scelta dell'orario di inizio e di fine,
 * comunicando poi l'intervallo selezionato a SchermataPrenotazioni.
 *
 * @see SchermataPrenotazioni
 * @see DiarioSettimanale
 * @see Aula
 */
public class SchermataDiarioSettimanale {
    private SchermataPrenotazioni schermataPrenotazioni;
    private DiarioSettimanale diario;
    private Aula aula;

    /**
     * @brief Costruttore della schermata del diario settimanale.
     *
     * Associa alla schermata il riferimento a SchermataPrenotazioni per la
     * trasmissione dello slot scelto, l'aula di riferimento e il relativo
     * diario settimanale da visualizzare.
     *
     * @param[in] schermataPrenotazioni Schermata a cui comunicare lo slot selezionato
     *            (vedi SchermataPrenotazioni#impostaSlot).
     * @param[in] aula Aula di cui visualizzare la settimana.
     * @param[in] diario Diario settimanale contenente lo stato degli slot dell'aula.
     * @pre `schermataPrenotazioni != null && aula != null && diario != null`.
     * @post La schermata è inizializzata con la schermata delle prenotazioni,
     *       l'aula e il diario settimanale associati.
     */
    public SchermataDiarioSettimanale(SchermataPrenotazioni schermataPrenotazioni,
                                      Aula aula, DiarioSettimanale diario) {
        this.schermataPrenotazioni = schermataPrenotazioni;
        this.aula = aula;
        this.diario = diario;
    }

    /**
     * @brief Visualizza la griglia settimanale (IU1.5).
     *
     * Mostra la tabella dei giorni e delle fasce orarie del diario settimanale,
     * evidenziando gli slot liberi e quelli già occupati.
     *
     * @post La griglia settimanale dell'aula è visibile sullo schermo.
     */
    public void visualizza() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Seleziona la data e l'ora di inizio della prenotazione (IU2.2a).
     *
     * Registra lo slot iniziale scelto dall'utente nella griglia settimanale,
     * abilitando la successiva selezione delle ore di fine disponibili.
     *
     * @param[in] data Giorno dello slot selezionato.
     * @param[in] oraInizio Ora di inizio dello slot selezionato.
     * @pre `data != null && oraInizio != null` e lo slot corrispondente è
     *      LIBERO (vedi DiarioSettimanale#getStato).
     * @post Lo slot iniziale (`data`, `oraInizio`) risulta selezionato e sono
     *       determinabili le ore di fine compatibili.
     */
    public void selezionaSlot(LocalDate data, LocalTime oraInizio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Seleziona l'ora di fine della prenotazione e comunica lo slot (IU2.2b).
     *
     * Completa la scelta dell'intervallo orario e trasmette data, ora di inizio
     * e ora di fine a SchermataPrenotazioni tramite SchermataPrenotazioni#impostaSlot.
     *
     * @param[in] oraFine Ora di fine della prenotazione.
     * @pre `oraFine != null` ed è compresa tra le ore selezionabili per lo slot
     *      iniziale scelto (vedi DiarioSettimanale#getOreFineSelezionabili).
     * @post L'intervallo selezionato viene comunicato a `schermataPrenotazioni`.
     */
    public void selezionaOraFine(LocalTime oraFine) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
