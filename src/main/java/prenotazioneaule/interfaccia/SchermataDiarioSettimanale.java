/**
 * @file SchermataDiarioSettimanale.java
 * @brief Visualizzazione del Diario Settimanale.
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
 */
public class SchermataDiarioSettimanale {
    private SchermataPrenotazioni schermataPrenotazioni;
    private DiarioSettimanale diario;
    private Aula aula;

    /**
     * @brief Costruttore.
     * @param[in] schermataPrenotazioni La schermata a cui comunicare lo slot
     *            selezionato (SchermataPrenotazioni#impostaSlot).
     * @param[in] aula L'aula visualizzata.
     * @param[in] diario Il diario da visualizzare.
     */
    public SchermataDiarioSettimanale(SchermataPrenotazioni schermataPrenotazioni,
                                      Aula aula, DiarioSettimanale diario) {
        this.schermataPrenotazioni = schermataPrenotazioni;
        this.aula = aula;
        this.diario = diario;
    }

    /**
     * @brief Visualizza la griglia settimanale.
     */
    public void visualizza() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Seleziona lo slot di inizio della prenotazione.
     * @param[in] data Giorno dello slot.
     * @param[in] oraInizio Ora di inizio.
     * @pre
     * Lo slot e' LIBERO (vedi DiarioSettimanale#getStato).
     */
    public void selezionaSlot(LocalDate data, LocalTime oraInizio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Seleziona l'ora di fine della prenotazione.
     * @param[in] oraFine Ora di fine.
     * @pre
     * oraFine e' tra quelle selezionabili (vedi
     * DiarioSettimanale#getOreFineSelezionabili).
     */
    public void selezionaOraFine(LocalTime oraFine) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
