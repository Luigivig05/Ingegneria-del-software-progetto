/**
 * @file CriteriRicercaDocente.java
 *
 * @brief Definizione della classe CriteriRicercaDocente.
 *
 * Modella i criteri combinabili di ricerca e filtraggio dei docenti per cognome ed e-mail istituzionale, implementando l'interfaccia generica Criterio.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

/**
 * @brief Criterio di ricerca dei docenti per cognome ed e-mail istituzionale (FI2.5a-FI2.5c).
 *
 * Incapsula i parametri opzionali di filtraggio applicati all'elenco dei docenti in archivio. I criteri impostati a null non vengono applicati, mentre i criteri valorizzati vengono valutati in congiunzione logica (ricerca parziale e senza distinzione tra maiuscole e minuscole sia sul cognome sia sull'indirizzo e-mail).
 *
 * @invariant Ciascun criterio (cognome, email) puo' essere null per indicare che il relativo filtro non e' attivo; tutti i criteri attivi vengono valutati in congiunzione logica (AND).
 *
 * @see Criterio
 * @see Docente
 */
public class CriteriRicercaDocente implements Criterio<Docente> {
    // final perchè i parametri della ricerca non cambiano dopo la creazione dell'oggetto
    private final String cognome;
    private final String email;

    /**
     * @brief Costruisce un nuovo insieme di criteri di ricerca per i docenti.
     *
     * @post L'oggetto CriteriRicercaDocente e' inizializzato con i filtri specificati per cognome ed e-mail istituzionale e soddisfa l'invariante della classe.
     *
     * @param[in] cognome Testo da cercare parzialmente (senza distinzione tra maiuscole e minuscole) nel cognome del docente, oppure null per ignorare il filtro.
     * @param[in] email Testo da cercare parzialmente (senza distinzione tra maiuscole e minuscole) nell'indirizzo e-mail del docente, oppure null per ignorare il filtro.
     */
    public CriteriRicercaDocente(String cognome, String email) {
        this.cognome = cognome;
        this.email = email;
    }

    /**
     * @brief Verifica se il docente specificato soddisfa tutti i criteri di ricerca impostati.
     *
     * Controlla in congiunzione logica (AND) che il docente rispetti ciascun criterio non nullo: corrispondenza parziale e case-insensitive su cognome ed e-mail istituzionale. I criteri impostati a null vengono ignorati.
     *
     * @pre docente != null
     *
     * @post Lo stato dell'oggetto CriteriRicercaDocente e quello del docente verificato rimangono invariati.
     *
     * @param[in] docente Il docente da verificare rispetto ai criteri configurati.
     *
     * @return true se il docente soddisfa tutti i criteri attivi (o se nessun criterio e' impostato), false altrimenti.
     *
     * @see Docente
     */
    @Override
    public boolean soddisfattoDa(Docente docente) {
        // I criteri impostati a null vengono saltati; basta che uno attivo fallisca per scartare il docente.
        if (cognome != null) {
            if (!docente.getCognome().toLowerCase().contains(cognome.toLowerCase())) {
                return false;
            }
        }

        if (email != null) {
            if (!docente.getEmail().toLowerCase().contains(email.toLowerCase())) {
                return false;
            }
        }
        return true;
    }
}
