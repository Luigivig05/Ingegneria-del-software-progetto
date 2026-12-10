/**
 * @file FasciaOraria.java
 * @brief Definizione della classe FasciaOraria.
 *
 * Modella l'oggetto valore immutabile che rappresenta la data e l'intervallo orario di una prenotazione all'interno dell'orario di apertura delle aule (08:00-18:00), fornendo i metodi di validazione, confronto e verifica di sovrapposizione.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * @brief Oggetto valore immutabile che rappresenta data e intervallo orario di una prenotazione (ED3.1, FI3.2b).
 *
 * Incapsula una data di calendario e una coppia di orari (inizio e fine) compresi nell'orario di apertura delle aule (08:00-18:00), impedendo prenotazioni a cavallo della mezzanotte e consentendo fasce consecutive senza sovrapposizioni.
 *
 * @invariant data != null && oraInizio != null && oraFine != null
 * @invariant ORA_APERTURA <= oraInizio < oraFine <= ORA_CHIUSURA e nessuno dei tre attributi cambia dopo la creazione.
 *
 * @see Prenotazione
 */
public class FasciaOraria implements Serializable {
    private static final long serialVersionUID = 1L;
    
    /**
     * @brief Ora minima di apertura delle aule prenotabili (08:00).
     */
    public static final LocalTime ORA_APERTURA = LocalTime.of(8, 0);
    
    /**
     * @brief Ora massima di chiusura delle aule prenotabili (18:00).
     */
    public static final LocalTime ORA_CHIUSURA = LocalTime.of(18, 0);

    private final LocalDate data;
    private final LocalTime oraInizio;
    private final LocalTime oraFine;

    /**
     * @brief Costruisce una nuova fascia oraria immutabile con data e intervallo orario specificati.
     *
     * @pre data != null && isOrarioValido(oraInizio, oraFine)
     *
     * @post La fascia oraria e' inizializzata con i valori specificati, e' immutabile e soddisfa gli invarianti della classe.
     *
     * @param[in] data Data della fascia oraria.
     * @param[in] oraInizio Ora di inizio della fascia oraria (inclusa).
     * @param[in] oraFine Ora di fine della fascia oraria (esclusa).
     *
     * @see #isOrarioValido
     */
    public FasciaOraria(LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
    }

    /**
     * @brief Verifica se l'intervallo orario definito da oraInizio e oraFine e' valido e ammesso.
     *
     * Controlla che entrambi gli orari non siano nulli, che oraInizio sia strettamente precedente a oraFine, che entrambi siano orari interi (minuti e secondi a zero) e che l'intero intervallo ricada entro la fascia di apertura [ORA_APERTURA, ORA_CHIUSURA] (FI3.2b, ED3.1).
     *
     * @post Lo stato del sistema rimane invariato (metodo statico privo di effetti collaterali).
     *
     * @param[in] oraInizio Ora di inizio da verificare.
     * @param[in] oraFine Ora di fine da verificare.
     *
     * @return true se oraInizio != null, oraFine != null, entrambi sono orari interi, oraInizio < oraFine ed entrambi sono compresi tra #ORA_APERTURA e #ORA_CHIUSURA, false altrimenti.
     *
     * @see #ORA_APERTURA
     * @see #ORA_CHIUSURA
     */
    public static boolean isOrarioValido(LocalTime oraInizio, LocalTime oraFine) {
        if (oraInizio == null || oraFine == null) {
            return false;
        }
        // Gli estremi coincidenti con apertura e chiusura sono ammessi (08:00-18:00 e' una fascia valida),
        // per questo si usano !isBefore / !isAfter invece di isAfter / isBefore.
        boolean dentroOrarioApertura = !oraInizio.isBefore(ORA_APERTURA) && !oraFine.isAfter(ORA_CHIUSURA);
        // Le prenotazioni occupano solo slot orari interi (ED3.1).
        boolean orariInteri = isOraIntera(oraInizio) && isOraIntera(oraFine);
        // oraInizio < oraFine esclude sia le fasce di durata nulla sia quelle invertite.
        return dentroOrarioApertura && orariInteri && oraInizio.isBefore(oraFine);
    }
    
    
    private static boolean isOraIntera(LocalTime ora) {
        // Troncare all'ora elimina minuti, secondi e nanosecondi: se il risultato coincide con l'ora
        // di partenza, l'orario e' intero (es. 10:00 si', 10:30 e 10:00:30 no).
        return ora.equals(ora.truncatedTo(ChronoUnit.HOURS));
    }

    /**
     * @brief Restituisce la data della fascia oraria.
     *
     * @post Lo stato della fascia oraria rimane invariato.
     *
     * @return La data della fascia oraria.
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * @brief Restituisce l'ora di inizio della fascia oraria.
     *
     * @post Lo stato della fascia oraria rimane invariato.
     *
     * @return L'ora di inizio della fascia oraria (inclusa).
     */
    public LocalTime getOraInizio() {
        return oraInizio;
    }

    /**
     * @brief Restituisce l'ora di fine della fascia oraria.
     *
     * @post Lo stato della fascia oraria rimane invariato.
     *
     * @return L'ora di fine della fascia oraria (esclusa).
     */
    public LocalTime getOraFine() {
        return oraFine;
    }

    /**
     * @brief Restituisce la combinazione di data e ora di inizio della fascia oraria.
     *
     * @post Lo stato della fascia oraria rimane invariato.
     *
     * @return Un oggetto LocalDateTime corrispondente all'istante di inizio della fascia.
     *
     * @see #getData
     * @see #getOraInizio
     */
    public LocalDateTime getInizio() {
        return LocalDateTime.of(data, oraInizio);
    }

    /**
     * @brief Restituisce la combinazione di data e ora di fine della fascia oraria.
     *
     * @post Lo stato della fascia oraria rimane invariato.
     *
     * @return Un oggetto LocalDateTime corrispondente all'istante di fine della fascia.
     *
     * @see #getData
     * @see #getOraFine
     */
    public LocalDateTime getFine() {
        return LocalDateTime.of(data, oraFine);
    }

    /**
     * @brief Verifica se questa fascia oraria si sovrappone temporalmente a un'altra fascia.
     *
     * Due fasce sono considerate sovrapposte se ricadono nella stessa data e i rispettivi intervalli semi-aperti [oraInizio, oraFine) hanno intersezione non vuota. Due fasce consecutive (in cui l'ora di fine di una coincide con l'ora di inizio dell'altra) non sono considerate sovrapposte (FI3.4a, FI3.4b).
     *
     * @pre altra != null
     *
     * @post Lo stato di entrambe le fasce orarie rimane invariato.
     *
     * @param[in] altra La fascia oraria da confrontare con quella corrente.
     *
     * @return true se le due fasce hanno la stessa data e presentano una sovrapposizione oraria effettiva, false altrimenti.
     */
    public boolean siSovrapponeA(FasciaOraria altra) {
        if (!data.equals(altra.data)) {
            return false;
        }
        // Intervalli semi-aperti [inizio, fine): si sovrappongono se ciascuno inizia prima che l'altro finisca.
        // Con il confronto stretto, due fasce consecutive (es. 09:00-11:00 e 11:00-13:00) non risultano in conflitto.
        return oraInizio.isBefore(altra.oraFine) && altra.oraInizio.isBefore(oraFine);
    }

    /**
     * @brief Restituisce una nuova fascia oraria con lo stesso intervallo orario traslato alla data specificata.
     *
     * Consente di generare in modo immutabile le singole occorrenze settimanali a partire dalla fascia oraria iniziale di una serie ricorrente (FI3.3c).
     *
     * @pre nuovaData != null
     *
     * @post Lo stato della fascia oraria corrente rimane invariato; l'oggetto restituito ha data pari a nuovaData e gli stessi oraInizio e oraFine della fascia originale.
     *
     * @param[in] nuovaData La data da assegnare alla nuova fascia oraria.
     *
     * @return Una nuova istanza di FasciaOraria con data nuovaData e lo stesso intervallo orario.
     *
     * @see SerieRicorrente
     */
    public FasciaOraria conData(LocalDate nuovaData) {
        // FasciaOraria e' immutabile: la traslazione produce un nuovo oggetto invece di modificare quello corrente.
        return new FasciaOraria(nuovaData, oraInizio, oraFine);
    }

    /**
     * @brief Verifica l'uguaglianza strutturale tra questa fascia oraria e un altro oggetto.
     *
     * @post Lo stato di entrambi gli oggetti rimane invariato.
     *
     * @param[in] o L'oggetto da confrontare con la fascia oraria corrente.
     *
     * @return true se o e' un'istanza di FasciaOraria avente stessa data, ora di inizio e ora di fine, false altrimenti.
     *
     * @see #hashCode
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof FasciaOraria)) {
            return false;
        }
        FasciaOraria altra = (FasciaOraria) o;
        return data.equals(altra.data) && oraInizio.equals(altra.oraInizio) && oraFine.equals(altra.oraFine);
    }

    /**
     * @brief Calcola il codice hash della fascia oraria in modo coerente con #equals.
     *
     * @post Lo stato della fascia oraria rimane invariato.
     *
     * @return Il valore intero del codice hash calcolato su data, ora di inizio e ora di fine.
     *
     * @see #equals
     */
    @Override
    public int hashCode() {
        // Calcolato sugli stessi tre campi di equals: due fasce uguali devono avere lo stesso hash.
        return Objects.hash(data, oraInizio, oraFine);
    }
}
