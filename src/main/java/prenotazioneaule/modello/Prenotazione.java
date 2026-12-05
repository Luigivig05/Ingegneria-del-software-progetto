/**
 * @file Prenotazione.java
 * @brief Entita' Prenotazione.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Comparator;

/**
 * @brief Una singola occupazione di un'aula da parte di un docente (ED3.1).
 * @invariant
 * Codice, aula e docente non cambiano dopo la creazione.
 */
public class Prenotazione implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * @brief Ordinamento cronologico per data e ora di inizio.
     */
    public static final Comparator<Prenotazione> ORDINE_CRONOLOGICO =
            Comparator.comparing((Prenotazione p) -> p.getFascia().getInizio());

    private final String codice;
    private final Aula aula;
    private final Docente docente;
    private final SerieRicorrente serie;
    private TipoAttivita tipo;
    private String denominazione;
    private FasciaOraria fascia;

    /**
     * @brief Costruttore.
     * @param[in] codice Codice identificativo univoco.
     * @param[in] aula Aula prenotata.
     * @param[in] docente Docente responsabile.
     * @param[in] tipo Tipologia di attivita'.
     * @param[in] denominazione Denominazione dell'attivita'.
     * @param[in] fascia Fascia oraria.
     * @param[in] serie Serie di appartenenza, oppure null per una
     *                  prenotazione singola.
     */
    public Prenotazione(String codice, Aula aula, Docente docente, TipoAttivita tipo,
                        String denominazione, FasciaOraria fascia, SerieRicorrente serie) {
        this.codice = codice;
        this.aula = aula;
        this.docente = docente;
        this.tipo = tipo;
        this.denominazione = denominazione;
        this.fascia = fascia;
        this.serie = serie;
    }

    /**
     * @brief Restituisce il codice identificativo.
     * @return Il codice.
     */
    public String getCodice() {
        return codice;
    }

    /**
     * @brief Restituisce l'aula prenotata.
     * @return L'aula.
     */
    public Aula getAula() {
        return aula;
    }

    /**
     * @brief Restituisce il docente responsabile.
     * @return Il docente.
     */
    public Docente getDocente() {
        return docente;
    }

    /**
     * @brief Restituisce la tipologia di attivita'.
     * @return La tipologia.
     */
    public TipoAttivita getTipo() {
        return tipo;
    }

    /**
     * @brief Restituisce la denominazione dell'attivita'.
     * @return La denominazione.
     */
    public String getDenominazione() {
        return denominazione;
    }

    /**
     * @brief Restituisce la fascia oraria.
     * @return La fascia oraria.
     */
    public FasciaOraria getFascia() {
        return fascia;
    }

    /**
     * @brief Restituisce la serie di appartenenza.
     * @return La serie, oppure null se la prenotazione e' singola.
     */
    public SerieRicorrente getSerie() {
        return serie;
    }

    /**
     * @brief Indica se la prenotazione appartiene a una serie ricorrente.
     * @return true se #getSerie non restituisce null.
     */
    public boolean isRicorrente() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Indica se la prenotazione non e' ancora iniziata.
     * @param[in] adesso Istante di riferimento.
     * @return true se l'inizio della fascia e' successivo ad adesso.
     */
    public boolean isFutura(LocalDateTime adesso) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Indica se la prenotazione e' gia' terminata.
     * @param[in] adesso Istante di riferimento.
     * @return true se la fine della fascia e' precedente o uguale ad adesso.
     */
    public boolean isConclusa(LocalDateTime adesso) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna i dati modificabili della prenotazione.
     * @param[in] tipo Nuova tipologia.
     * @param[in] denominazione Nuova denominazione.
     * @param[in] fascia Nuova fascia oraria.
     * @post
     * Aula e docente restano invariati.
     */
    public void aggiornaDati(TipoAttivita tipo, String denominazione, FasciaOraria fascia) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
