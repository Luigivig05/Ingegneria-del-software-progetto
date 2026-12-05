/**
 * @file TipoAttivita.java
 * @brief Tipologie di attivita' prenotabili.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

/**
 * @brief Tipologie di attivita' per cui un'aula puo' essere prenotata (FI3.1f).
 */
public enum TipoAttivita {
    LEZIONE("Lezione"),       ///< Lezione del corso
    ESAME("Esame"),           ///< Prova d'esame
    SEMINARIO("Seminario"),   ///< Seminario
    ALTRO("Altro");           ///< Altra attivita'

    private final String etichetta;

    private TipoAttivita(String etichetta) {
        this.etichetta = etichetta;
    }

    /**
     * @brief Restituisce l'etichetta testuale da mostrare all'utente.
     * @return L'etichetta della tipologia (es. "Lezione").
     */
    public String getEtichetta() {
        return etichetta;
    }
}
