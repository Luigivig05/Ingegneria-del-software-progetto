/**
 * @file Criterio.java
 * @brief Interfaccia generica dei criteri di selezione.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

/**
 * @brief Criterio di selezione generico su elementi di tipo T.
 *
 * Permette di definire nuovi criteri di ricerca e filtraggio
 * (vedi CriteriRicercaAula, CriteriRicercaDocente, FiltroPrenotazioni)
 * senza modificare i metodi di selezione di Archivio.
 *
 * Il parametro di tipo `T` indica il tipo degli elementi da selezionare.
 */
public interface Criterio<T> {
    /**
     * @brief Verifica se un elemento soddisfa il criterio.
     * @param[in] elemento L'elemento da verificare.
     * @return true se l'elemento soddisfa il criterio, false altrimenti.
     */
    boolean soddisfattoDa(T elemento);
}
