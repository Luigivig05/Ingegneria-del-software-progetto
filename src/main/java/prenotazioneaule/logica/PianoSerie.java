/**
 * @file PianoSerie.java
 * @brief Risultato della pianificazione di una serie.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

import java.util.List;
import prenotazioneaule.modello.Conflitto;
import prenotazioneaule.modello.Prenotazione;

/**
 * @brief Risultato immutabile del calcolo delle occorrenze di una serie
 *        ricorrente.
 */
public class PianoSerie {
    private final List<Prenotazione> occorrenzeValide;
    private final List<Conflitto> conflitti;
    private final double percentualeConflitti;
    private final boolean valido;

    /**
     * @brief Costruttore.
     * @param[in] occorrenzeValide Occorrenze senza conflitti.
     * @param[in] conflitti Occorrenze saltate per conflitto.
     * @param[in] percentualeConflitti Percentuale di occorrenze in conflitto.
     * @param[in] valido true se la serie e' ammissibile (al massimo 30
     *                   occorrenze e conflitti non oltre il 20%).
     */
    public PianoSerie(List<Prenotazione> occorrenzeValide, List<Conflitto> conflitti,
                      double percentualeConflitti, boolean valido) {
        this.occorrenzeValide = occorrenzeValide;
        this.conflitti = conflitti;
        this.percentualeConflitti = percentualeConflitti;
        this.valido = valido;
    }

    /**
     * @brief Restituisce le occorrenze senza conflitti.
     * @return Le occorrenze valide.
     */
    public List<Prenotazione> getOccorrenzeValide() {
        return occorrenzeValide;
    }

    /**
     * @brief Restituisce i conflitti rilevati.
     * @return I conflitti.
     */
    public List<Conflitto> getConflitti() {
        return conflitti;
    }

    /**
     * @brief Restituisce la percentuale di occorrenze in conflitto.
     * @return La percentuale (tra 0 e 100).
     */
    public double getPercentualeConflitti() {
        return percentualeConflitti;
    }

    /**
     * @brief Indica se la serie e' ammissibile.
     * @return true se la serie puo' essere inserita.
     */
    public boolean isValido() {
        return valido;
    }
}
