/**
 * @file SerieRicorrente.java
 * @brief Definizione della classe SerieRicorrente.
 *
 * Modella l'entita' che raggruppa i metadati comuni a un insieme di prenotazioni generate con cadenza settimanale (codice identificativo della serie, data di inizio e data di termine).
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * @brief Metadati comuni a un insieme di prenotazioni generate con cadenza settimanale (ED3.2, FI3.3a, FI3.5b).
 *
 * Oggetto immutabile che identifica una serie ricorrente mediante un codice univoco e l'intervallo di date entro cui vengono generate le singole occorrenze settimanali.
 *
 * @invariant codice != null && !codice.trim().isEmpty() && dataInizio != null && dataTermine != null
 * @invariant dataInizio <= dataTermine e tutti gli attributi sono immutabili dopo la creazione.
 *
 * @see Prenotazione
 */
public class SerieRicorrente implements Serializable {
    private static final long serialVersionUID = 1L;
    
    /**
     * @brief Distanza fissa in giorni tra due occorrenze settimanali consecutive (7 giorni).
     */
    public static final int CADENZA_GIORNI = 7;

    private final String codice;
    private final LocalDate dataInizio;
    private final LocalDate dataTermine;

    /**
     * @brief Costruisce una nuova istanza di SerieRicorrente con i metadati specificati.
     *
     * @pre codice != null && !codice.trim().isEmpty() && dataInizio != null && dataTermine != null && !dataInizio.isAfter(dataTermine)
     *
     * @post La serie ricorrente e' inizializzata con i valori specificati, e' immutabile e soddisfa gli invarianti della classe.
     *
     * @param[in] codice Codice identificativo univoco della serie ricorrente.
     * @param[in] dataInizio Data di riferimento della prima occorrenza della serie.
     * @param[in] dataTermine Data limite entro cui generare le occorrenze della serie.
     */
    public SerieRicorrente(String codice, LocalDate dataInizio, LocalDate dataTermine) {
        this.codice = codice;
        this.dataInizio = dataInizio;
        this.dataTermine = dataTermine;
    }

    /**
     * @brief Restituisce il codice identificativo univoco della serie ricorrente.
     *
     * @post Lo stato della serie ricorrente rimane invariato.
     *
     * @return Il codice della serie ricorrente.
     */
    public String getCodice() {
        return codice;
    }

    /**
     * @brief Restituisce la data di inizio della serie ricorrente.
     *
     * @post Lo stato della serie ricorrente rimane invariato.
     *
     * @return La data della prima occorrenza della serie.
     */
    public LocalDate getDataInizio() {
        return dataInizio;
    }

    /**
     * @brief Restituisce la data di termine della serie ricorrente.
     *
     * @post Lo stato della serie ricorrente rimane invariato.
     *
     * @return La data limite della serie.
     */
    public LocalDate getDataTermine() {
        return dataTermine;
    }
}
