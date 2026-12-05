/**
 * @file FiltroPrenotazioni.java
 * @brief Filtro di consultazione delle prenotazioni.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * @brief Filtro delle prenotazioni per aula, docente, data, intervallo
 *        orario e tipologia (FI5.1a-FI5.2i).
 *
 * I criteri non impostati (null) non vengono applicati.
 */
public class FiltroPrenotazioni implements Criterio<Prenotazione> {
    private Aula aula;
    private Docente docente;
    private LocalDate data;
    private LocalTime oraDa;
    private LocalTime oraA;
    private TipoAttivita tipo;

    /**
     * @brief Costruttore.
     * @param[in] aula Aula, oppure null.
     * @param[in] docente Docente, oppure null.
     * @param[in] data Data, oppure null.
     * @param[in] oraDa Inizio dell'intervallo orario, oppure null.
     * @param[in] oraA Fine dell'intervallo orario, oppure null.
     * @param[in] tipo Tipologia di attivita', oppure null.
     */
    public FiltroPrenotazioni(Aula aula, Docente docente, LocalDate data,
                              LocalTime oraDa, LocalTime oraA, TipoAttivita tipo) {
        this.aula = aula;
        this.docente = docente;
        this.data = data;
        this.oraDa = oraDa;
        this.oraA = oraA;
        this.tipo = tipo;
    }

    /**
     * @brief Verifica la coerenza dei criteri impostati.
     * @return Gli errori rilevati (es. oraDa successiva a oraA).
     */
    public ErroriValidazione verifica() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Verifica se una prenotazione soddisfa tutti i criteri impostati.
     * @param[in] prenotazione La prenotazione da verificare.
     * @return true se la prenotazione soddisfa i criteri.
     * @pre
     * Il filtro e' valido (vedi #verifica).
     */
    @Override
    public boolean soddisfattoDa(Prenotazione prenotazione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Indica se nessun criterio e' impostato.
     * @return true se tutti i criteri valgono null.
     */
    public boolean isVuoto() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
