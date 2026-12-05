/**
 * @file FasciaOraria.java
 * @brief Data e intervallo orario di una prenotazione.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * @brief Oggetto valore immutabile che rappresenta data e intervallo
 *        orario di una prenotazione.
 * @invariant
 * `ORA_APERTURA <= oraInizio < oraFine <= ORA_CHIUSURA`
 */
public class FasciaOraria implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * @brief Ora di apertura delle aule.
     */
    public static final LocalTime ORA_APERTURA = LocalTime.of(8, 0);
    /**
     * @brief Ora di chiusura delle aule.
     */
    public static final LocalTime ORA_CHIUSURA = LocalTime.of(18, 0);

    private final LocalDate data;
    private final LocalTime oraInizio;
    private final LocalTime oraFine;

    /**
     * @brief Costruttore.
     * @param[in] data Data della fascia.
     * @param[in] oraInizio Ora di inizio.
     * @param[in] oraFine Ora di fine.
     * @pre
     * L'intervallo e' valido (vedi #isOrarioValido).
     */
    public FasciaOraria(LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
    }

    /**
     * @brief Verifica se un intervallo orario e' ammesso.
     * @param[in] oraInizio Ora di inizio.
     * @param[in] oraFine Ora di fine.
     * @return true se `oraInizio < oraFine` ed entrambe sono comprese
     *         tra ORA_APERTURA e ORA_CHIUSURA.
     */
    public static boolean isOrarioValido(LocalTime oraInizio, LocalTime oraFine) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la data della fascia.
     * @return La data.
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * @brief Restituisce l'ora di inizio.
     * @return L'ora di inizio.
     */
    public LocalTime getOraInizio() {
        return oraInizio;
    }

    /**
     * @brief Restituisce l'ora di fine.
     * @return L'ora di fine.
     */
    public LocalTime getOraFine() {
        return oraFine;
    }

    /**
     * @brief Restituisce data e ora di inizio.
     * @return Data e ora di inizio della fascia.
     */
    public LocalDateTime getInizio() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce data e ora di fine.
     * @return Data e ora di fine della fascia.
     */
    public LocalDateTime getFine() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Verifica se questa fascia si sovrappone a un'altra.
     *
     * Due fasce consecutive (la fine di una coincide con l'inizio
     * dell'altra) non sono considerate sovrapposte.
     *
     * @param[in] altra La fascia da confrontare.
     * @return true se le due fasce hanno la stessa data e intervalli
     *         orari con intersezione non vuota.
     */
    public boolean siSovrapponeA(FasciaOraria altra) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Crea una fascia con lo stesso orario in un'altra data.
     *
     * Utilizzato per generare le occorrenze di una serie ricorrente.
     *
     * @param[in] nuovaData La data della nuova fascia.
     * @return Una nuova FasciaOraria con data nuovaData e stesso orario.
     */
    public FasciaOraria conData(LocalDate nuovaData) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Confronta due fasce orarie.
     * @param[in] o L'oggetto da confrontare.
     * @return true se o e' una FasciaOraria con stessa data, ora di
     *         inizio e ora di fine.
     */
    @Override
    public boolean equals(Object o) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Calcola il codice hash, coerente con #equals.
     * @return Il codice hash.
     */
    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
