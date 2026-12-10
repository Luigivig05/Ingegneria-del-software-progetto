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
import prenotazioneaule.modello.FasciaOraria;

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

    /**
     * @brief Identificativo del campo docente utilizzato nella validazione
     *        dei criteri.
     *
     * @see ErroriValidazione
     */
    public static final String CAMPO_DOCENTE = "docente";

    /**
     * @brief Identificativo del campo data utilizzato nella validazione
     *        dei criteri.
     *
     * @see ErroriValidazione
     */
    public static final String CAMPO_DATA = "data";

    /**
     * @brief Identificativo del campo ora di inizio utilizzato nella
     *        validazione dei criteri.
     *
     * @see ErroriValidazione
     */
    public static final String CAMPO_ORA_INIZIO = "oraInizio";

    /**
     * @brief Identificativo del campo ora di fine utilizzato nella
     *        validazione dei criteri.
     *
     * @see ErroriValidazione
     */
    public static final String CAMPO_ORA_FINE = "oraFine";

    /**
     * @brief Identificativo del campo capienza minima utilizzato nella
     *        validazione dei criteri.
     *
     * @see ErroriValidazione
     */
    public static final String CAMPO_CAPIENZA_MINIMA = "capienzaMinima";

    // Valori ricevuti dal costruttore e mai modificati (oggetto immutabile).
    // docente e' obbligatorio per la ricerca; gli altri valgono null se non specificati.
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
     * Ogni errore e' associato al campo a cui si riferisce:
     * - #CAMPO_DOCENTE: docente non specificato;
     * - #CAMPO_DATA: data precedente alla data corrente, oppure orari
     *   specificati senza data;
     * - #CAMPO_ORA_INIZIO: ora di inizio mancante (con ora di fine
     *   presente), non intera, precedente alle 08:00 o non precedente
     *   alle 18:00;
     * - #CAMPO_ORA_FINE: ora di fine mancante (con ora di inizio
     *   presente), non intera, successiva alle 18:00 o non successiva
     *   alle 08:00, oppure non successiva all'ora di inizio (segnalato
     *   solo se i due orari sono singolarmente validi);
     * - #CAMPO_CAPIENZA_MINIMA: capienza minima `<= 0`.
     *
     * Per ciascun campo e' riportato al massimo un errore. Gli orari
     * risultano privi di errori se e solo se
     * FasciaOraria#isOrarioValido(oraInizio, oraFine) restituisce true.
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
        ErroriValidazione errori = new ErroriValidazione();
        // I controlli seguono l'ordine dei campi nel modulo, cosi' i messaggi compaiono nello stesso ordine.
        if (docente == null) {
            errori.aggiungi(CAMPO_DOCENTE, "Il docente responsabile e' obbligatorio.");
        }

        // Basta un solo orario indicato perche' servano sia la data sia l'altro orario.
        boolean orarioIndicato = oraInizio != null || oraFine != null;
        if (data == null) {
            // Senza data la fascia oraria non individua un giorno preciso in cui cercare.
            if (orarioIndicato) {
                errori.aggiungi(CAMPO_DATA, "Indicare la data per cercare in una fascia oraria.");
            }
        } else if (data.isBefore(LocalDate.now())) {
            // La data odierna e' ammessa: si rifiutano solo le date gia' trascorse (IU4.2).
            errori.aggiungi(CAMPO_DATA, "La data non puo' essere precedente alla data odierna.");
        }

        // Gli orari sono facoltativi: si controllano solo se ne e' stato indicato almeno uno.
        if (orarioIndicato) {
            verificaOrari(errori);
        }

        // La capienza minima e' facoltativa: si controlla solo se specificata.
        if (capienzaMinima != null && capienzaMinima <= 0) {
            errori.aggiungi(CAMPO_CAPIENZA_MINIMA, "La capienza minima deve essere un numero intero maggiore di zero.");
        }
        return errori;
    }

    /**
     * @brief Controlla ora di inizio e ora di fine e registra gli eventuali
     *        errori sui rispettivi campi.
     *
     * Metodo di supporto di #verifica, invocato solo se almeno uno dei due
     * orari e' specificato. Prima controlla ciascun orario da solo
     * (presenza, ora intera, orario di apertura); se entrambi sono
     * corretti, controlla che l'ora di fine sia successiva all'ora di
     * inizio.
     *
     * @pre errori != null && (oraInizio != null || oraFine != null)
     * @post Su #CAMPO_ORA_INIZIO e #CAMPO_ORA_FINE e' registrato al massimo
     *       un errore ciascuno; i criteri non vengono modificati.
     *
     * @param[in,out] errori Contenitore in cui registrare gli errori rilevati.
     *
     * @see FasciaOraria#isOrarioValido
     */
    private void verificaOrari(ErroriValidazione errori) {
        // Ogni orario e' controllato da solo, cosi' l'errore compare accanto al campo da correggere.
        // L'inizio puo' valere al massimo 17:00, perche' la fascia deve chiudersi entro le 18:00.
        if (oraInizio == null) {
            errori.aggiungi(CAMPO_ORA_INIZIO, "Indicare anche l'ora di inizio.");
        } else if (!isOraIntera(oraInizio) || oraInizio.isBefore(FasciaOraria.ORA_APERTURA)
                || !oraInizio.isBefore(FasciaOraria.ORA_CHIUSURA)) {
            errori.aggiungi(CAMPO_ORA_INIZIO, "L'ora di inizio deve essere un'ora intera dalle 08:00 alle 17:00.");
        }

        // La fine puo' valere al minimo 09:00, perche' la fascia deve iniziare dalle 08:00.
        if (oraFine == null) {
            errori.aggiungi(CAMPO_ORA_FINE, "Indicare anche l'ora di fine.");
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
        // Le fasce occupano solo slot orari interi (ED3.1).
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
