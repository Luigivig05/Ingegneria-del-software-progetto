/**
 * @file ServizioDisponibilita.java
 * @brief Disponibilita' delle aule e Diario Settimanale.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import prenotazioneaule.modello.*;

/**
 * @brief Calcola le aule disponibili e prepara i dati del Diario
 *        Settimanale (FI3.1a-FI3.1e).
 */
public class ServizioDisponibilita {
    private GestoreArchivio gestoreArchivio;
    private CalendarioAccademico calendario;

    /**
     * @brief Costruttore.
     * @param[in] gestoreArchivio Il gestore dell'archivio.
     * @param[in] calendario Il calendario accademico.
     */
    public ServizioDisponibilita(GestoreArchivio gestoreArchivio, CalendarioAccademico calendario) {
        this.gestoreArchivio = gestoreArchivio;
        this.calendario = calendario;
    }

    /**
     * @brief Indica se una data puo' essere selezionata per una prenotazione.
     * @param[in] data La data.
     * @return true se la data non e' passata e non e' un giorno non didattico.
     */
    public boolean isDataSelezionabile(LocalDate data) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca le aule libere nella fascia indicata.
     * @param[in] criteri I criteri di ricerca.
     * @return Le aule libere con capienza sufficiente, in cui il docente
     *         non risulta impegnato nella stessa fascia.
     * @pre
     * I criteri sono validi (vedi CriteriDisponibilita#verifica).
     */
    public List<Aula> cercaAuleDisponibili(CriteriDisponibilita criteri) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Costruisce il Diario Settimanale di un'aula.
     * @param[in] aula L'aula.
     * @param[in] docente Il docente di cui considerare gli impegni.
     * @param[in] data Una data della settimana da visualizzare.
     * @param[in] escluse Prenotazioni da non considerare (es. quella in modifica).
     * @return Il diario della settimana.
     */
    public DiarioSettimanale generaDiario(Aula aula, Docente docente, LocalDate data,
                                          Collection<Prenotazione> escluse) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
