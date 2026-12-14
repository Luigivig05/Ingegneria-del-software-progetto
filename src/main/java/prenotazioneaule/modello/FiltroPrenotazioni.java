/**
 * @file FiltroPrenotazioni.java
 * @brief Definizione della classe FiltroPrenotazioni.
 *
 * Modella i criteri combinabili di ricerca e filtraggio delle prenotazioni per aula, docente, data, intervallo orario e tipologia di attivita', implementando l'interfaccia generica Criterio.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * @brief Filtro delle prenotazioni per aula, docente, data, intervallo orario e tipologia di attivita' (FI5.1a-FI5.2i).
 *
 * Incapsula i parametri opzionali di consultazione applicati all'elenco delle prenotazioni in archivio. I criteri impostati a null non vengono applicati, mentre i criteri valorizzati vengono valutati in congiunzione logica (AND).
 *
 * @invariant Ciascun criterio (aula, docente, data, oraDa, oraA, tipo) puo' essere null per indicare che il relativo filtro non e' attivo; tutti i criteri attivi vengono valutati in congiunzione logica (AND).
 *
 * @see Criterio
 * @see Prenotazione
 * @see ErroriValidazione
 */
public class FiltroPrenotazioni implements Criterio<Prenotazione> {
    /** Identificativo del campo intervallo orario negli errori di validazione (ErroriValidazione). */
    public static final String CAMPO_ORARIO = "orario";

    // final perché i parametri del filtro non cambiano dopo la creazione dell'oggetto
    private final Aula aula;
    private final Docente docente;
    private final LocalDate data;
    private final LocalTime oraDa;
    private final LocalTime oraA;
    private final TipoAttivita tipo;

    /**
     * @brief Costruisce un nuovo filtro per la consultazione delle prenotazioni.
     *
     * @post L'oggetto FiltroPrenotazioni e' inizializzato con i criteri specificati e soddisfa l'invariante della classe.
     *
     * @param[in] aula Aula da filtrare, oppure null per ignorare il criterio.
     * @param[in] docente Docente responsabile da filtrare, oppure null per ignorare il criterio.
     * @param[in] data Data specifica da filtrare, oppure null per ignorare il criterio.
     * @param[in] oraDa Ora di inizio dell'intervallo orario da filtrare (vengono selezionate le prenotazioni che si sovrappongono all'intervallo), oppure null per non imporre limite inferiore.
     * @param[in] oraA Ora di fine dell'intervallo orario da filtrare (vengono selezionate le prenotazioni che si sovrappongono all'intervallo), oppure null per non imporre limite superiore.
     * @param[in] tipo Tipologia di attivita' da filtrare, oppure null per ignorare il criterio.
     *
     * @see Aula
     * @see Docente
     * @see TipoAttivita
     */
    public FiltroPrenotazioni(Aula aula, Docente docente, LocalDate data,
                              LocalTime oraDa, LocalTime oraA, TipoAttivita tipo) {
        this.aula = aula;
        this.docente = docente;
        this.data = data;
        this.oraDa = oraDa;
        this.oraA = oraA;
        this.tipo = tipo;
    }

    /**
     * @brief Verifica la coerenza formale dei criteri di filtraggio impostati.
     *
     * Controlla in particolare che, qualora siano valorizzati entrambi gli estremi dell'intervallo orario (oraDa e oraA), oraDa sia strettamente precedente a oraA (FI5.2e).
     *
     * @post Lo stato del filtro rimane invariato.
     *
     * @return Un oggetto ErroriValidazione contenente gli eventuali errori rilevati (risulta vuoto se tutti i criteri sono coerenti).
     *
     * @see ErroriValidazione
     */
    public ErroriValidazione verifica() {
        ErroriValidazione errori = new ErroriValidazione();

        // Segnala errore solo se entrambi gli estremi sono presenti e l'inizio non precede la fine (FI5.2e)
        if (oraDa != null && oraA != null && !oraDa.isBefore(oraA)) {
            errori.aggiungi(CAMPO_ORARIO, "L'ora di inizio deve essere precedente all'ora di fine.");
        }
        return errori;
    }

    /**
     * @brief Verifica se la prenotazione specificata soddisfa tutti i criteri di filtraggio impostati.
     *
     * Controlla in congiunzione logica (AND) che la prenotazione rispetti ciascun criterio non nullo configurato nel filtro (aula, docente, data, fascia oraria e tipologia di attivita'). Per l'intervallo orario passano tutte le prenotazioni che si sovrappongono alla fascia [oraDa, oraA) (FI5.2d); due fasce consecutive non si sovrappongono.
     *
     * @pre prenotazione != null && verifica().isVuoto()
     *
     * @post Lo stato dell'oggetto FiltroPrenotazioni e quello della prenotazione verificata rimangono invariati.
     *
     * @param[in] prenotazione La prenotazione da verificare rispetto ai criteri impostati.
     *
     * @return true se la prenotazione soddisfa tutti i criteri attivi (o se #isVuoto restituisce true), false altrimenti.
     *
     * @see #verifica
     * @see #isVuoto
     * @see Prenotazione
     */
    @Override
    public boolean soddisfattoDa(Prenotazione prenotazione) {

        // I criteri impostati a null vengono saltati; basta che uno attivo fallisca per scartare la prenotazione
        if (aula != null && !prenotazione.getAula().haCodice(aula.getCodice())) {
            return false;
        }
        if (docente != null && !prenotazione.getDocente().haEmail(docente.getEmail())) {
            return false;
        }
        if (data != null && !prenotazione.getFascia().getData().equals(data)) {
            return false;
        }
        // Intervallo orario: passa ogni prenotazione che si sovrappone alla fascia [oraDa, oraA) (FI5.2d).
        // Le fasce consecutive non si sovrappongono: con il filtro 11:00-13:00 una lezione 09:00-11:00 è esclusa.
        if (oraDa != null && !prenotazione.getFascia().getOraFine().isAfter(oraDa)) {
            return false;
        }
        if (oraA != null && !prenotazione.getFascia().getOraInizio().isBefore(oraA)) {
            return false;
        }
        if (tipo != null && prenotazione.getTipo() != tipo) {
            return false;
        }
        return true;
    }

    /**
     * @brief Indica se nessun criterio di filtraggio e' attualmente impostato.
     *
     * @post Lo stato del filtro rimane invariato.
     *
     * @return true se tutti i criteri (aula, docente, data, oraDa, oraA, tipo) valgono null, false se almeno un filtro e' attivo.
     */
    public boolean isVuoto() {
        return aula == null && docente == null && data == null && oraDa == null && oraA == null && tipo == null;
    }
}
