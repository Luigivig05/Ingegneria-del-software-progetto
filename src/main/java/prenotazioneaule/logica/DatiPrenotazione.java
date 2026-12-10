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
import java.time.LocalDateTime;
import java.time.LocalTime;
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

    /**
     * @brief Identificativo del campo docente utilizzato nella validazione
     *        dei dati.
     *
     * @see ErroriValidazione
     */
    public static final String CAMPO_DOCENTE = "docente";

    /**
     * @brief Identificativo del campo aula utilizzato nella validazione dei
     *        dati.
     *
     * @see ErroriValidazione
     */
    public static final String CAMPO_AULA = "aula";

    /**
     * @brief Identificativo del campo denominazione dell'attivita'
     *        utilizzato nella validazione dei dati.
     *
     * @see ErroriValidazione
     */
    public static final String CAMPO_DENOMINAZIONE = "denominazione";

    /**
     * @brief Identificativo del campo tipologia di attivita' utilizzato
     *        nella validazione dei dati.
     *
     * @see ErroriValidazione
     */
    public static final String CAMPO_TIPO = "tipo";

    /**
     * @brief Identificativo del campo data della fascia oraria utilizzato
     *        nella validazione dei dati.
     *
     * @see ErroriValidazione
     */
    public static final String CAMPO_DATA = "data";

    /**
     * @brief Identificativo del campo ora di inizio utilizzato nella
     *        validazione dei dati.
     *
     * @see ErroriValidazione
     */
    public static final String CAMPO_ORA_INIZIO = "oraInizio";

    /**
     * @brief Identificativo del campo ora di fine utilizzato nella
     *        validazione dei dati.
     *
     * @see ErroriValidazione
     */
    public static final String CAMPO_ORA_FINE = "oraFine";

    /**
     * @brief Identificativo del campo data di termine della serie
     *        utilizzato nella validazione dei dati.
     *
     * @see ErroriValidazione
     */
    public static final String CAMPO_DATA_FINE_RICORRENZA = "dataFineRicorrenza";

    // Valori ricevuti dal costruttore e mai modificati (oggetto immutabile).
    // Possono essere null o non validi: li segnala #verifica.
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
     * Ogni errore e' associato al campo a cui si riferisce:
     * - #CAMPO_DOCENTE, #CAMPO_AULA, #CAMPO_TIPO: valore non specificato;
     * - #CAMPO_DENOMINAZIONE: denominazione null o composta da soli spazi;
     * - #CAMPO_DATA: fascia oraria non specificata (o senza data), oppure
     *   data precedente alla data corrente;
     * - #CAMPO_ORA_INIZIO: ora di inizio mancante, non intera, precedente
     *   alle 08:00 o non precedente alle 18:00, oppure, nella data
     *   corrente, non successiva al momento attuale;
     * - #CAMPO_ORA_FINE: ora di fine mancante, non intera, successiva alle
     *   18:00 o non successiva alle 08:00, oppure non successiva all'ora di
     *   inizio (segnalato solo se i due orari sono singolarmente validi);
     * - #CAMPO_DATA_FINE_RICORRENZA: per una prenotazione ricorrente, data
     *   di termine non specificata o precedente alla data della fascia.
     *
     * Per ciascun campo e' riportato al massimo un errore. La data di
     * termine coincidente con la data della fascia e' ammessa (serie di
     * una sola occorrenza); se `ricorrente` e' false la data di termine non
     * viene controllata.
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
        ErroriValidazione errori = new ErroriValidazione();
        // I controlli seguono l'ordine dei campi nel modulo, cosi' i messaggi compaiono nello stesso ordine.
        if (docente == null) {
            errori.aggiungi(CAMPO_DOCENTE, "Il docente responsabile e' obbligatorio.");
        }
        if (aula == null) {
            errori.aggiungi(CAMPO_AULA, "L'aula e' obbligatoria.");
        }
        // Una denominazione composta da soli spazi conta come non compilata (come in Aula e Docente).
        if (denominazioneAttivita == null || denominazioneAttivita.trim().isEmpty()) {
            errori.aggiungi(CAMPO_DENOMINAZIONE, "La denominazione dell'attivita' e' obbligatoria.");
        }
        if (tipoAttivita == null) {
            errori.aggiungi(CAMPO_TIPO, "La tipologia di attivita' e' obbligatoria.");
        }

        if (fasciaOraria == null || fasciaOraria.getData() == null) {
            errori.aggiungi(CAMPO_DATA, "Selezionare la data e la fascia oraria.");
        } else {
            verificaFascia(errori);
        }

        // La data di termine conta solo per le serie ricorrenti (FI3.3a, FI3.3b).
        if (ricorrente) {
            if (dataFineRicorrenza == null) {
                errori.aggiungi(CAMPO_DATA_FINE_RICORRENZA, "Indicare la data di termine della serie.");
            } else if (fasciaOraria != null && fasciaOraria.getData() != null
                    && dataFineRicorrenza.isBefore(fasciaOraria.getData())) {
                errori.aggiungi(CAMPO_DATA_FINE_RICORRENZA,
                        "La data di termine non puo' essere precedente alla data della prima occorrenza.");
            }
        }
        return errori;
    }

    /**
     * @brief Controlla data e orari della fascia e registra gli eventuali
     *        errori sui rispettivi campi.
     *
     * Metodo di supporto di #verifica. Prima controlla ciascun orario da
     * solo (presenza, ora intera, orario di apertura); se entrambi sono
     * corretti, controlla che l'ora di fine sia successiva all'ora di
     * inizio. Infine controlla che l'inizio della fascia non sia gia'
     * trascorso rispetto al momento corrente.
     *
     * @pre errori != null && fasciaOraria != null && fasciaOraria.getData() != null
     * @post Su #CAMPO_DATA, #CAMPO_ORA_INIZIO e #CAMPO_ORA_FINE e' registrato
     *       al massimo un errore ciascuno; i dati non vengono modificati.
     *
     * @param[in,out] errori Contenitore in cui registrare gli errori rilevati.
     *
     * @see FasciaOraria#isOrarioValido
     */
    private void verificaFascia(ErroriValidazione errori) {
        LocalDate data = fasciaOraria.getData();
        LocalTime oraInizio = fasciaOraria.getOraInizio();
        LocalTime oraFine = fasciaOraria.getOraFine();

        // Ogni orario e' controllato da solo, cosi' l'errore compare accanto al campo da correggere.
        // L'inizio puo' valere al massimo 17:00, perche' la fascia deve chiudersi entro le 18:00.
        if (oraInizio == null) {
            errori.aggiungi(CAMPO_ORA_INIZIO, "Indicare l'ora di inizio.");
        } else if (!isOraIntera(oraInizio) || oraInizio.isBefore(FasciaOraria.ORA_APERTURA)
                || !oraInizio.isBefore(FasciaOraria.ORA_CHIUSURA)) {
            errori.aggiungi(CAMPO_ORA_INIZIO, "L'ora di inizio deve essere un'ora intera dalle 08:00 alle 17:00.");
        }

        // La fine puo' valere al minimo 09:00, perche' la fascia deve iniziare dalle 08:00.
        if (oraFine == null) {
            errori.aggiungi(CAMPO_ORA_FINE, "Indicare l'ora di fine.");
        } else if (!isOraIntera(oraFine) || oraFine.isAfter(FasciaOraria.ORA_CHIUSURA)
                || !oraFine.isAfter(FasciaOraria.ORA_APERTURA)) {
            errori.aggiungi(CAMPO_ORA_FINE, "L'ora di fine deve essere un'ora intera dalle 09:00 alle 18:00.");
        }

        // L'ordine tra i due orari si controlla solo quando entrambi sono corretti presi singolarmente;
        // a quel punto la regola coincide con FasciaOraria#isOrarioValido.
        if (errori.getMessaggio(CAMPO_ORA_INIZIO) == null && errori.getMessaggio(CAMPO_ORA_FINE) == null
                && !FasciaOraria.isOrarioValido(oraInizio, oraFine)) {
            errori.aggiungi(CAMPO_ORA_FINE, "L'ora di fine deve essere successiva all'ora di inizio.");
        }

        // L'inizio deve essere strettamente successivo al momento corrente (FI3.2c, FI7.3b):
        // se la data e' passata l'errore va sulla data, se e' oggi sull'ora di inizio.
        LocalDateTime adesso = LocalDateTime.now();
        if (data.isBefore(adesso.toLocalDate())) {
            errori.aggiungi(CAMPO_DATA, "La data non puo' essere precedente alla data odierna.");
        } else if (oraInizio != null && !LocalDateTime.of(data, oraInizio).isAfter(adesso)) {
            // aggiungi non sovrascrive un errore gia' presente sull'ora di inizio.
            errori.aggiungi(CAMPO_ORA_INIZIO, "L'ora di inizio e' gia' trascorsa.");
        }
    }

    /**
     * @brief Indica se un orario e' un'ora intera (es. 10:00 si', 10:30 no).
     *
     * @pre ora != null
     * @post Lo stato del sistema rimane invariato.
     *
     * @param[in] ora L'orario da controllare.
     * @return true se minuti, secondi e nanosecondi sono pari a zero, false
     *         altrimenti.
     */
    private static boolean isOraIntera(LocalTime ora) {
        // Le prenotazioni occupano solo slot orari interi (ED3.1).
        return ora.getMinute() == 0 && ora.getSecond() == 0 && ora.getNano() == 0;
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