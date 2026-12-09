/**
 * @file CriteriDisponibilita.java
 * @brief Criteri di ricerca delle aule disponibili per una nuova
 *        prenotazione.
 *
 * Oggetto parametro del package logica: raccoglie in un unico oggetto
 * immutabile i dati inseriti dal Segretario nel primo passaggio del
 * percorso guidato di «+ Nuova prenotazione» (IU1.5), cioe' il docente
 * responsabile e i filtri facoltativi, e li trasporta da
 * SchermataPrenotazioni a ServizioDisponibilita#cercaAuleDisponibili.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 06/12/2026
 * @version 1.1
 */
package prenotazioneaule.logica;

import java.time.LocalDate;
import java.time.LocalTime;
import prenotazioneaule.modello.Docente;
import prenotazioneaule.modello.ErroriValidazione;

/**
 * @brief Oggetto immutabile con il docente responsabile e i filtri di
 *        ricerca delle aule libere (FI3.1a, FI3.1b).
 *
 * Il docente e' obbligatorio (FI3.1a); data, ora di inizio, ora di fine
 * e capienza minima sono facoltativi (FI3.1b) e valgono null se non
 * specificati. La data, se presente, determina anche la settimana
 * mostrata nel Diario Settimanale dell'aula scelta (FI3.1d).
 *
 * Il costruttore memorizza i valori senza controllarli: prima di usare
 * i criteri il chiamante invoca #verifica, che segnala ogni campo non
 * valido (IU3.1). Non sono controllati da questa classe:
 * - i giorni festivi e di sospensione didattica, che l'interfaccia
 *   esclude dal calendario tramite
 *   ServizioDisponibilita#isDataSelezionabile (IU4.2);
 * - un orario gia' trascorso nella data odierna: gli slot trascorsi
 *   sono disabilitati nel Diario Settimanale (UC12, passo 3).
 *
 * @see ServizioDisponibilita#cercaAuleDisponibili
 */
public class CriteriDisponibilita {
    private final Docente docente;
    private final LocalDate data;
    private final LocalTime oraInizio;
    private final LocalTime oraFine;
    private final Integer capienzaMinima;

    /**
     * @brief Crea i criteri di ricerca con i valori indicati.
     *
     * Nessuna precondizione: valori null o non validi sono ammessi e
     * vengono segnalati da #verifica.
     *
     * @post I getter restituiscono i valori ricevuti, senza modifiche.
     *
     * @param[in] docente Docente responsabile dell'attivita', di cui
     *            considerare gli impegni; obbligatorio per la ricerca.
     * @param[in] data Data dell'attivita', oppure null se non
     *            specificata.
     * @param[in] oraInizio Ora di inizio della fascia, oppure null.
     * @param[in] oraFine Ora di fine della fascia, oppure null.
     * @param[in] capienzaMinima Numero minimo di posti richiesto, oppure
     *            null se non specificato.
     */
    public CriteriDisponibilita(Docente docente, LocalDate data, LocalTime oraInizio,
                                LocalTime oraFine, Integer capienzaMinima) {
        this.docente = docente;
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.capienzaMinima = capienzaMinima;
    }

    /**
     * @brief Verifica la validita' dei criteri prima della ricerca.
     *
     * I criteri sono validi se sono rispettate tutte le condizioni:
     * - il docente e' specificato (FI3.1a);
     * - la data, se specificata, non e' precedente alla data corrente
     *   (IU4.2);
     * - ora di inizio e ora di fine sono entrambe specificate oppure
     *   entrambe null;
     * - se gli orari sono specificati, e' specificata anche la data;
     * - se gli orari sono specificati, sono ore intere e formano un
     *   intervallo valido tra le 08:00 e le 18:00, con ora di fine
     *   successiva all'ora di inizio (IU4.3);
     * - la capienza minima, se specificata, e' `> 0`.
     *
     * @post I criteri non vengono modificati.
     *
     * @return Gli errori rilevati, uno per ogni campo non valido, da
     *         mostrare accanto al campo corrispondente (IU3.1); un
     *         oggetto vuoto se i criteri sono validi.
     *
     * @see FasciaOraria#isOrarioValido
     * @see ErroriValidazione#isVuoto
     */
    public ErroriValidazione verifica() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il docente responsabile.
     *
     * @return Il docente; non null se #verifica non ha rilevato errori.
     */
    public Docente getDocente() {
        return docente;
    }

    /**
     * @brief Restituisce la data dell'attivita'.
     *
     * @return La data, oppure null se non specificata.
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * @brief Restituisce l'ora di inizio della fascia.
     *
     * @return L'ora di inizio, oppure null se non specificata.
     */
    public LocalTime getOraInizio() {
        return oraInizio;
    }

    /**
     * @brief Restituisce l'ora di fine della fascia.
     *
     * @return L'ora di fine, oppure null se non specificata.
     */
    public LocalTime getOraFine() {
        return oraFine;
    }

    /**
     * @brief Restituisce la capienza minima richiesta.
     *
     * @return La capienza minima, oppure null se non specificata.
     */
    public Integer getCapienzaMinima() {
        return capienzaMinima;
    }
}