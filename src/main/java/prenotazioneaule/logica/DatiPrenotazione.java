/**
 * @file DatiPrenotazione.java
 * @brief Dati di una prenotazione da inserire o da modificare.
 *
 * Oggetto parametro del package logica: raccoglie in un unico oggetto
 * immutabile i dati compilati dal Segretario nel modulo di
 * prenotazione (SchermataPrenotazioni) e li trasporta ai metodi di
 * ServizioPrenotazioni. E' usato anche da PianificatoreSerie, che ne
 * crea uno per ciascuna occorrenza di una serie, e da
 * VerificatoreConflitti, che lo confronta con le prenotazioni esistenti.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 06/12/2026
 * @version 1.1
 */
package prenotazioneaule.logica;

import java.time.LocalDate;
import prenotazioneaule.modello.*;

/**
 * @brief Oggetto immutabile con i dati di una prenotazione singola o
 *        ricorrente, da inserire o da modificare.
 *
 * Contiene i dati richiesti da ED3.1 tranne il codice, che viene
 * generato dall'archivio solo al momento della registrazione (FI3.5a).
 * Il significato dei campi dipende dall'operazione:
 * - inserimento singolo (ServizioPrenotazioni#inserisciSingola):
 *   `ricorrente` e' false e la fascia e' quella della prenotazione;
 * - inserimento ricorrente (ServizioPrenotazioni#inserisciRicorrente):
 *   `ricorrente` e' true, la fascia e' quella della prima occorrenza e
 *   la data di termine chiude la serie (FI3.3a);
 * - occorrenza di una serie (PianificatoreSerie#generaOccorrenze): la
 *   fascia e' quella della singola occorrenza generata, che viene
 *   confrontata con le prenotazioni esistenti;
 * - modifica (ServizioPrenotazioni#modificaOccorrenza e
 *   ServizioPrenotazioni#modificaSerieFutura): aula e docente sono
 *   quelli della prenotazione esistente, che non possono cambiare
 *   (FI7.2b).
 *
 * Il costruttore memorizza i valori senza controllarli: prima di usare
 * i dati il chiamante invoca #verifica. I controlli che dipendono
 * dall'archivio o dal calendario accademico (sovrapposizioni, giorni
 * non didattici, limite di 30 occorrenze, soglia del 20% di conflitti)
 * non sono compito di questa classe, ma di ServizioPrenotazioni,
 * VerificatoreConflitti e PianificatoreSerie.
 *
 * @see ServizioPrenotazioni
 * @see PianificatoreSerie#generaOccorrenze
 * @see VerificatoreConflitti#trovaConflitti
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
     * @brief Crea i dati di una prenotazione con i valori indicati.
     *
     * Nessuna precondizione: valori null o non validi sono ammessi e
     * vengono segnalati da #verifica.
     *
     * @post I getter restituiscono i valori ricevuti, senza modifiche.
     *
     * @param[in] docente Docente responsabile dell'attivita'.
     * @param[in] aula Aula da prenotare.
     * @param[in] denominazioneAttivita Denominazione dell'attivita'
     *            (es. nome del corso o titolo del seminario).
     * @param[in] tipoAttivita Tipologia di attivita' (Lezione, Esame,
     *            Seminario o Altro, FI3.1f).
     * @param[in] fasciaOraria Data, ora di inizio e ora di fine della
     *            prenotazione; per una serie, della prima occorrenza.
     * @param[in] ricorrente true per una prenotazione ricorrente
     *            settimanale, false per una prenotazione singola.
     * @param[in] dataFineRicorrenza Data di termine della serie, inclusa;
     *            null se `ricorrente` e' false.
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
     * @brief Verifica la validita' dei dati prima della registrazione.
     *
     * I dati sono validi se sono rispettate tutte le condizioni:
     * - docente, aula, tipologia e fascia oraria sono specificati e la
     *   denominazione non e' vuota (FI3.2a);
     * - gli orari della fascia sono ore intere e formano un intervallo
     *   valido tra le 08:00 e le 18:00, con ora di fine successiva
     *   all'ora di inizio nella stessa giornata (FI3.2b, IU4.3);
     * - l'inizio della fascia e' strettamente successivo al momento
     *   corrente: un inizio gia' trascorso o coincidente con l'istante
     *   attuale e' rifiutato (FI3.2c, FI7.3b);
     * - se `ricorrente` e' true, la data di termine e' specificata e non
     *   e' precedente alla data della fascia (FI3.3a, FI3.3b).
     *
     * Non controlla i giorni festivi o di sospensione didattica, le
     * sovrapposizioni ne' i limiti delle serie (vedi la descrizione
     * della classe).
     *
     * @post I dati non vengono modificati.
     *
     * @return Gli errori rilevati, uno per ogni campo non valido, da
     *         mostrare accanto al campo corrispondente (IU3.1); un
     *         oggetto vuoto se i dati sono validi.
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
     * @brief Restituisce l'aula da prenotare.
     *
     * @return L'aula; non null se #verifica non ha rilevato errori.
     */
    public Aula getAula() {
        return aula;
    }

    /**
     * @brief Restituisce la denominazione dell'attivita'.
     *
     * @return La denominazione; non vuota se #verifica non ha rilevato
     *         errori.
     */
    public String getDenominazioneAttivita() {
        return denominazioneAttivita;
    }

    /**
     * @brief Restituisce la tipologia di attivita'.
     *
     * @return La tipologia; non null se #verifica non ha rilevato errori.
     */
    public TipoAttivita getTipoAttivita() {
        return tipoAttivita;
    }

    /**
     * @brief Restituisce la fascia oraria.
     *
     * @return La fascia della prenotazione o, per una serie, della prima
     *         occorrenza; non null se #verifica non ha rilevato errori.
     */
    public FasciaOraria getFasciaOraria() {
        return fasciaOraria;
    }

    /**
     * @brief Indica se si tratta di una prenotazione ricorrente
     *        settimanale.
     *
     * @return true per una prenotazione ricorrente, false per una
     *         prenotazione singola.
     */
    public boolean isRicorrente() {
        return ricorrente;
    }

    /**
     * @brief Restituisce la data di termine della serie.
     *
     * @return La data di termine, inclusa nella serie (FI3.3c); null se
     *         la prenotazione non e' ricorrente.
     */
    public LocalDate getDataFineRicorrenza() {
        return dataFineRicorrenza;
    }
}