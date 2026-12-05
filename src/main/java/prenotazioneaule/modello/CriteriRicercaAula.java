/**
 * @file CriteriRicercaAula.java
 * @brief Criteri di ricerca delle aule.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

/**
 * @brief Criterio di ricerca delle aule per nome, codice e capienza
 *        minima (FI1.5a-FI1.5d).
 *
 * I criteri non impostati (null) non vengono applicati.
 */
public class CriteriRicercaAula implements Criterio<Aula> {
    private String nome;
    private String codice;
    private Integer capienzaMinima;

    /**
     * @brief Costruttore.
     * @param[in] nome Testo da cercare nel nome, oppure null.
     * @param[in] codice Testo da cercare nel codice, oppure null.
     * @param[in] capienzaMinima Capienza minima richiesta, oppure null.
     */
    public CriteriRicercaAula(String nome, String codice, Integer capienzaMinima) {
        this.nome = nome;
        this.codice = codice;
        this.capienzaMinima = capienzaMinima;
    }

    /**
     * @brief Verifica se un'aula soddisfa tutti i criteri impostati.
     * @param[in] aula L'aula da verificare.
     * @return true se l'aula soddisfa i criteri.
     */
    @Override
    public boolean soddisfattoDa(Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
