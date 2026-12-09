/**
 * @file TipoAttivita.java
 * @brief Definizione dell'enumerazione TipoAttivita.
 *
 * Elenca le tipologie di attivita' didattiche e accademiche per cui e' possibile effettuare la prenotazione di un'aula, associando a ciascuna costante la corrispondente etichetta leggibile per l'interfaccia utente.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

/**
 * @brief Tipologie di attivita' per cui un'aula puo' essere prenotata (FI3.1f, ED3.1).
 *
 * Definisce i valori ammessi per classificare una prenotazione e fornisce per ciascuno la descrizione testuale visualizzata nei moduli di inserimento, modifica e consultazione.
 *
 * @invariant Ogni costante enumerativa ha un'etichetta testuale non nulla, non vuota e immutabile.
 *
 * @see Prenotazione
 * @see FiltroPrenotazioni
 */
public enum TipoAttivita {
    
    /**
     * @brief Lezione ordinaria di un insegnamento o corso universitario.
     */
    LEZIONE("Lezione"),
    
    /**
     * @brief Prova d'esame scritta, orale o di laboratorio.
     */
    ESAME("Esame"),
    
    /**
     * @brief Seminario didattico, conferenza o evento accademico.
     */
    SEMINARIO("Seminario"),
    
    /**
     * @brief Altra tipologia di attivita' istituzionale non rientrante nelle precedenti categorie.
     */
    ALTRO("Altro");

    private final String etichetta;

    /**
     * @brief Costruisce una costante TipoAttivita associandole la relativa etichetta testuale.
     *
     * @pre etichetta != null && !etichetta.trim().isEmpty()
     *
     * @post L'istanza enumerativa e' inizializzata con l'etichetta specificata.
     *
     * @param[in] etichetta Descrizione leggibile della tipologia di attivita'.
     */
    private TipoAttivita(String etichetta) {
        this.etichetta = etichetta;
    }

    /**
     * @brief Restituisce l'etichetta testuale della tipologia di attivita' da mostrare all'utente.
     *
     * @post Lo stato dell'istanza enumerativa rimane invariato.
     *
     * @return L'etichetta testuale leggibile della tipologia (es. "Lezione", "Esame").
     */
    public String getEtichetta() {
        return etichetta;
    }
}
