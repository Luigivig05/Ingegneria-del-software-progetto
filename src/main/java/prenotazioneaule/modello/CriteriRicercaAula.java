/**
 * @file CriteriRicercaAula.java
 * @brief Definizione della classe CriteriRicercaAula.
 * 
 * Modella i criteri combinabili di ricerca e filtraggio delle aule per nome, codice identificativo e capienza minima, implementando l'interfaccia generica Criterio.
 * 
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

/**
 * @brief Criterio di ricerca delle aule per nome, codice identificativo e capienza minima (FI1.5a-FI1.5d).
 *
 * Incapsula i parametri opzionali di filtraggio applicati all'elenco delle aule in archivio. I criteri impostati a null non vengono applicati, mentre i criteri valorizzati vengono valutati in congiunzione logica (ricerca parziale e senza distinzione tra maiuscole e minuscole per nome e codice; soglia minima di posti per la capienza).
 *
 * @invariant Ciascun criterio (nome, codice, capienzaMinima) puo' essere null per indicare che il relativo filtro non e' attivo; tutti i criteri attivi vengono valutati in congiunzione logica (AND).
 *
 * @see Criterio
 * @see Aula
 */
public class CriteriRicercaAula implements Criterio<Aula> {
    // final perchè i parametri della ricerca non cambiano dopo la creazione dell'oggetto
    private final String nome;
    private final String codice;
    //Integer invece di int così può valere null quando non si filtra per capienza minima
    private final Integer capienzaMinima; 

    /**
     * @brief Costruisce un nuovo insieme di criteri di ricerca per le aule.
     *
     * @post L'oggetto CriteriRicercaAula e' inizializzato con i filtri specificati per nome, codice e capienza minima e soddisfa l'invariante della classe.
     *
     * @param[in] nome Testo da cercare parzialmente (senza distinzione tra maiuscole e minuscole) nel nome dell'aula, oppure null per ignorare il filtro.
     * @param[in] codice Testo da cercare parzialmente (senza distinzione tra maiuscole e minuscole) nel codice identificativo dell'aula, oppure null per ignorare il filtro.
     * @param[in] capienzaMinima Capienza minima richiesta in numero di posti, oppure null per ignorare il filtro.
     */
    public CriteriRicercaAula(String nome, String codice, Integer capienzaMinima) {
        this.nome = nome;
        this.codice = codice;
        this.capienzaMinima = capienzaMinima;
    }

    /**
     * @brief Verifica se l'aula specificata soddisfa tutti i criteri di ricerca impostati.
     *
     * Controlla in congiunzione logica (AND) che l'aula rispetti ciascun criterio non nullo: corrispondenza parziale e case-insensitive su nome e codice, e capienza maggiore o uguale a capienzaMinima. I criteri impostati a null vengono ignorati.
     *
     * @pre aula != null
     *
     * @post Lo stato dell'oggetto CriteriRicercaAula e quello dell'aula verificata rimangono invariati.
     *
     * @param[in] aula L'aula da verificare rispetto ai criteri configurati.
     *
     * @return true se l'aula soddisfa tutti i criteri attivi (o se nessun criterio e' impostato), false altrimenti.
     *
     * @see Aula
     */
    @Override
    public boolean soddisfattoDa(Aula aula) {

    //I criteri impostati a null vengono saltati; basta che uno attivo fallisca per scartare l'aula.
        if (nome != null) {
            if (!aula.getNome().toLowerCase().contains(nome.toLowerCase())) {
                return false;
            }
        }
        
        if (codice != null) {
            if (!aula.getCodice().toLowerCase().contains(codice.toLowerCase())) {
                return false;
            }
        }
        
        if (capienzaMinima != null) {
            // superano il filtro le aule con capienza >= capienzaMinima (FI1.5d)
            if (aula.getCapienza() < capienzaMinima) {
                return false;
            }
        }
        return true;
    }
}
