/**
 * @file Prenotazione.java
 * @brief Definizione della classe Prenotazione.
 *
 * Modella l'entita' prenotazione che rappresenta una singola occupazione di un'aula da parte di un docente responsabile in una determinata fascia oraria, eventualmente collegata a una serie ricorrente settimanale.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Comparator;

/**
 * @brief Una singola occupazione di un'aula da parte di un docente (ED3.1, FI3.2a).
 *
 * Raccoglie tutti i dati identificativi e temporali di una prenotazione (codice univoco, aula, docente responsabile, tipologia e denominazione dell'attivita', fascia oraria ed eventuale riferimento alla serie ricorrente) e mette a disposizione il comparatore per l'ordinamento cronologico.
 *
 * @invariant codice != null && !codice.isBlank() && aula != null && docente != null && tipo != null && denominazione != null && !denominazione.isBlank() && fascia != null
 * @invariant Il codice identificativo, l'aula, il docente e l'eventuale serie di appartenenza non cambiano dopo la creazione.
 *
 * @see Aula
 * @see Docente
 * @see TipoAttivita
 * @see FasciaOraria
 * @see SerieRicorrente
 */
public class Prenotazione implements Serializable {
    private static final long serialVersionUID = 1L;
    
    /**
     * @brief Comparatore per l'ordinamento cronologico crescente delle prenotazioni in base a data e ora di inizio della fascia oraria (FI5.1a).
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
     * @brief Costruisce una nuova istanza di Prenotazione con i dati specificati.
     *
     * @pre codice != null && !codice.isBlank() && aula != null && docente != null && tipo != null && denominazione != null && !denominazione.isBlank() && fascia != null
     *
     * @post La prenotazione e' inizializzata con i valori specificati e soddisfa gli invarianti della classe.
     *
     * @param[in] codice Codice identificativo univoco della prenotazione.
     * @param[in] aula Aula oggetto della prenotazione.
     * @param[in] docente Docente responsabile dell'attivita'.
     * @param[in] tipo Tipologia di attivita' didattica o accademica.
     * @param[in] denominazione Denominazione dell'attivita' (es. nome del corso o titolo del seminario).
     * @param[in] fascia Data e intervallo orario dell'occupazione.
     * @param[in] serie Serie ricorrente di appartenenza, oppure null se si tratta di una prenotazione singola.
     *
     * @see Aula
     * @see Docente
     * @see TipoAttivita
     * @see FasciaOraria
     * @see SerieRicorrente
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
     * @brief Restituisce il codice identificativo univoco della prenotazione.
     *
     * @post Lo stato della prenotazione rimane invariato.
     *
     * @return Il codice identificativo della prenotazione.
     */
    public String getCodice() {
        return codice;
    }

    /**
     * @brief Restituisce l'aula oggetto della prenotazione.
     *
     * @post Lo stato della prenotazione rimane invariato.
     *
     * @return L'aula prenotata.
     *
     * @see Aula
     */
    public Aula getAula() {
        return aula;
    }

    /**
     * @brief Restituisce il docente responsabile della prenotazione.
     *
     * @post Lo stato della prenotazione rimane invariato.
     *
     * @return Il docente responsabile dell'attivita'.
     *
     * @see Docente
     */
    public Docente getDocente() {
        return docente;
    }

    /**
     * @brief Restituisce la tipologia di attivita' prenotata.
     *
     * @post Lo stato della prenotazione rimane invariato.
     *
     * @return La tipologia di attivita' (Lezione, Esame, Seminario o Altro).
     *
     * @see TipoAttivita
     */
    public TipoAttivita getTipo() {
        return tipo;
    }

    /**
     * @brief Restituisce la denominazione dell'attivita' prenotata.
     *
     * @post Lo stato della prenotazione rimane invariato.
     *
     * @return La denominazione dell'attivita'.
     */
    public String getDenominazione() {
        return denominazione;
    }

    /**
     * @brief Restituisce la fascia oraria della prenotazione.
     *
     * @post Lo stato della prenotazione rimane invariato.
     *
     * @return La fascia oraria contenente data, ora di inizio e ora di fine.
     *
     * @see FasciaOraria
     */
    public FasciaOraria getFascia() {
        return fascia;
    }

    /**
     * @brief Restituisce la serie ricorrente di appartenenza della prenotazione.
     *
     * @post Lo stato della prenotazione rimane invariato.
     *
     * @return La serie ricorrente associata, oppure null se si tratta di una prenotazione singola.
     *
     * @see SerieRicorrente
     */
    public SerieRicorrente getSerie() {
        return serie;
    }

    /**
     * @brief Indica se la prenotazione fa parte di una serie ricorrente settimanale.
     *
     * @post Lo stato della prenotazione rimane invariato.
     *
     * @return true se #getSerie restituisce un riferimento non nullo, false se e' una prenotazione singola.
     *
     * @see #getSerie
     */
    public boolean isRicorrente() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Indica se la prenotazione non e' ancora iniziata rispetto all'istante di riferimento indicato.
     *
     * @pre adesso != null
     *
     * @post Lo stato della prenotazione rimane invariato.
     *
     * @param[in] adesso Istante temporale corrente o di riferimento rispetto al quale valutare l'inizio.
     *
     * @return true se l'istante di inizio della fascia oraria (FasciaOraria#getInizio) e' strettamente successivo ad adesso, false altrimenti.
     *
     * @see FasciaOraria#getInizio
     */
    public boolean isFutura(LocalDateTime adesso) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Indica se la prenotazione e' gia' terminata rispetto all'istante di riferimento indicato.
     *
     * @pre adesso != null
     *
     * @post Lo stato della prenotazione rimane invariato.
     *
     * @param[in] adesso Istante temporale corrente o di riferimento rispetto al quale valutare la conclusione.
     *
     * @return true se l'istante di fine della fascia oraria (FasciaOraria#getFine) e' precedente o uguale ad adesso, false altrimenti.
     *
     * @see FasciaOraria#getFine
     */
    public boolean isConclusa(LocalDateTime adesso) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna i dati modificabili della prenotazione.
     *
     * @pre tipo != null && denominazione != null && !denominazione.isBlank() && fascia != null
     *
     * @post Il codice identificativo (#getCodice), l'aula (#getAula), il docente (#getDocente) e la serie (#getSerie) restano invariati, mentre tipologia, denominazione e fascia oraria sono aggiornati ai nuovi valori e soddisfano gli invarianti della classe.
     *
     * @param[in] tipo Nuova tipologia di attivita'.
     * @param[in] denominazione Nuova denominazione dell'attivita'.
     * @param[in] fascia Nuova fascia oraria della prenotazione.
     *
     * @see #getCodice
     * @see #getAula
     * @see #getDocente
     */
    public void aggiornaDati(TipoAttivita tipo, String denominazione, FasciaOraria fascia) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
