/**
 * @file Criterio.java
 *
 * @brief Definizione dell'interfaccia generica Criterio.
 *
 * Definisce il contratto comune per i criteri di ricerca e filtraggio delle entita' di dominio (aule, docenti e prenotazioni), consentendo di estendere i filtri senza modificare i metodi di selezione di Archivio.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

/**
 * @brief Interfaccia generica per un criterio di selezione su elementi di tipo T.
 *
 * Permette di incapsulare regole di filtraggio riutilizzabili per le interrogazioni sull'archivio (principio Open/Closed), separando la logica del predicato dalla collezione su cui viene applicato.
 *
 * @tparam T Tipo degli elementi di dominio su cui valutare il criterio.
 *
 * @see CriteriRicercaAula
 * @see CriteriRicercaDocente
 * @see FiltroPrenotazioni
 * @see Archivio
 */
public interface Criterio<T> {
    
    /**
     * @brief Verifica se l'elemento specificato soddisfa il criterio di selezione.
     *
     * Valuta il predicato definito dall'implementazione concreta sull'elemento passato come argomento senza alterarne lo stato.
     *
     * @pre elemento != null
     *
     * @post Lo stato dell'elemento verificato e del criterio rimangono invariati.
     *
     * @param[in] elemento L'elemento di tipo T da sottoporre a verifica.
     *
     * @return true se l'elemento soddisfa il criterio, false altrimenti.
     */
    boolean soddisfattoDa(T elemento);
}
