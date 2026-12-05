/**
 * @file DatiPrenotazione.java
 * @brief Dati inseriti per una nuova prenotazione.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

import java.time.LocalDate;
import prenotazioneaule.modello.*;

/**
 * @brief Oggetto immutabile con i dati di una prenotazione da inserire
 *        o modificare.
 */
public class DatiPrenotazione {
    private final Docente docente;
    private final Aula aula;
    private final String denominazioneAttivita;
    private final TipoAttivita tipoAttivita;
    private final FasciaOraria fasciaOraria;
    private final boolean ricorrente;
    private final LocalDate dataFineRicorrenza;

    /**
     * @brief Costruttore.
     * @param[in] docente Docente responsabile.
     * @param[in] aula Aula da prenotare.
     * @param[in] denominazioneAttivita Denominazione dell'attivita'.
     * @param[in] tipoAttivita Tipologia di attivita'.
     * @param[in] fasciaOraria Fascia oraria (della prima occorrenza, se ricorrente).
     * @param[in] ricorrente true per una prenotazione ricorrente settimanale.
     * @param[in] dataFineRicorrenza Data di termine della serie, oppure
     *                               null se non ricorrente.
     */
    public DatiPrenotazione(Docente docente, Aula aula, String denominazioneAttivita,
                            TipoAttivita tipoAttivita, FasciaOraria fasciaOraria,
                            boolean ricorrente, LocalDate dataFineRicorrenza) {
        this.docente = docente;
        this.aula = aula;
        this.denominazioneAttivita = denominazioneAttivita;
        this.tipoAttivita = tipoAttivita;
        this.fasciaOraria = fasciaOraria;
        this.ricorrente = ricorrente;
        this.dataFineRicorrenza = dataFineRicorrenza;
    }

    /**
     * @brief Verifica la validita' dei dati.
     *
     * Controlla l'obbligatorieta' dei campi, la validita' dell'intervallo
     * orario (vedi FasciaOraria#isOrarioValido) e, se ricorrente, la
     * presenza della data di termine.
     *
     * @return Gli errori rilevati (vuoto se i dati sono validi).
     */
    public ErroriValidazione verifica() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il docente.
     * @return Il docente.
     */
    public Docente getDocente() {
        return docente;
    }

    /**
     * @brief Restituisce l'aula.
     * @return L'aula.
     */
    public Aula getAula() {
        return aula;
    }

    /**
     * @brief Restituisce la denominazione dell'attivita'.
     * @return La denominazione.
     */
    public String getDenominazioneAttivita() {
        return denominazioneAttivita;
    }

    /**
     * @brief Restituisce la tipologia di attivita'.
     * @return La tipologia.
     */
    public TipoAttivita getTipoAttivita() {
        return tipoAttivita;
    }

    /**
     * @brief Restituisce la fascia oraria.
     * @return La fascia oraria.
     */
    public FasciaOraria getFasciaOraria() {
        return fasciaOraria;
    }

    /**
     * @brief Indica se la prenotazione e' ricorrente.
     * @return true se ricorrente.
     */
    public boolean isRicorrente() {
        return ricorrente;
    }

    /**
     * @brief Restituisce la data di termine della serie.
     * @return La data di termine, oppure null se non ricorrente.
     */
    public LocalDate getDataFineRicorrenza() {
        return dataFineRicorrenza;
    }
}
