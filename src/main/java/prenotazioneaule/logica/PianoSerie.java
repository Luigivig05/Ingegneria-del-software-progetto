/**
 * @file PianoSerie.java
 * @brief Risultato della pianificazione di una serie ricorrente.
 *
 * Oggetto di esito del package logica: viene prodotto da
 * PianificatoreSerie#generaOccorrenze e usato da ServizioPrenotazioni
 * per decidere se registrare la serie (UC13) o le nuove occorrenze
 * future della serie modificata (UC18), e quali date segnalare come
 * saltate.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 06/12/2026
 * @version 1.1
 */
package prenotazioneaule.logica;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import prenotazioneaule.modello.Conflitto;
import prenotazioneaule.modello.Prenotazione;

/**
 * @brief Risultato immutabile del calcolo delle occorrenze di una serie
 *        ricorrente.
 *
 * Nel piano si distinguono:
 * - le occorrenze generate: le date della serie che cadono in giorni
 *   didattici (le "occorrenze valide" dei requisiti, FI3.4c);
 * - le occorrenze valide (#getOccorrenzeValide): le occorrenze generate
 *   prive di conflitti, gia' complete di codice e serie, da registrare;
 * - i conflitti (#getConflitti): le sovrapposizioni delle occorrenze
 *   generate rimanenti, da segnalare come date saltate.
 * Il limite di 30 e la soglia del 20% si calcolano sempre sulle
 * occorrenze generate.
 *
 * Se il piano non e' ammissibile (#isValido restituisce false) il
 * servizio non registra alcuna occorrenza e rifiuta l'operazione con
 * OperazioneRifiutataException, mostrando il motivo e le date in
 * conflitto (FI3.4c, FI3.4d, FI7.3a, FI7.3b; UC13 flussi 9a, 10a, 12b;
 * UC18 flussi 8b, 8c). Se e' ammissibile registra le sole occorrenze
 * valide e riporta i conflitti in EsitoOperazione#getConflitti (FI3.4e,
 * FI7.3a; UC13 flusso 12a, UC18 flusso 8a).
 *
 * @invariant `0 <= getPercentualeConflitti() <= 100`.
 * @invariant Se #isValido restituisce true, #getOccorrenzeValide non e'
 *            vuota.
 *
 * @see PianificatoreSerie#generaOccorrenze
 */
public class PianoSerie {
    // Le liste sono copie in sola lettura di quelle ricevute: ne' il chiamante ne' chi usa
    // i getter possono modificare il piano dopo la creazione (postcondizione del costruttore).
    private final List<Prenotazione> occorrenzeValide;
    private final List<Conflitto> conflitti;
    private final double percentualeConflitti;
    private final boolean valido;

    /**
     * @brief Crea il piano di una serie ricorrente.
     *
     * @pre `occorrenzeValide != null` e `conflitti != null`.
     * @pre `0 <= percentualeConflitti <= 100`.
     * @pre Se `valido` e' true, `occorrenzeValide` non e' vuota.
     * @post I getter restituiscono i valori ricevuti; il piano non puo'
     *       piu' essere modificato.
     * @post Le liste restituite da #getOccorrenzeValide e #getConflitti
     *       contengono gli stessi elementi, nello stesso ordine, delle liste
     *       ricevute, ma sono copie in sola lettura: le modifiche successive
     *       alle liste ricevute non alterano il piano e un tentativo di
     *       modificare le liste restituite solleva
     *       UnsupportedOperationException.
     *
     * @param[in] occorrenzeValide Occorrenze generate prive di conflitti,
     *            in ordine cronologico, ciascuna con il proprio codice e
     *            la serie di appartenenza.
     * @param[in] conflitti Conflitti delle occorrenze generate escluse
     *            dalla registrazione, ciascuno con la data e il tipo di
     *            sovrapposizione (aula occupata o docente impegnato); una
     *            stessa data puo' comparire con entrambi i tipi.
     * @param[in] percentualeConflitti Percentuale delle date in conflitto
     *            rispetto alle occorrenze generate; 0 se non e' stata
     *            generata alcuna occorrenza.
     * @param[in] valido true se la serie e' ammissibile: occorrenze
     *            generate tra 1 e 30 e `percentualeConflitti <= 20`
     *            (FI3.4c, FI3.4d, UC13 flusso 9a).
     */
    public PianoSerie(List<Prenotazione> occorrenzeValide, List<Conflitto> conflitti,
                      double percentualeConflitti, boolean valido) {
        // Copia difensiva + vista non modificabile: il piano resta immutabile ({readOnly}).
        this.occorrenzeValide = Collections.unmodifiableList(new ArrayList<>(occorrenzeValide));
        this.conflitti = Collections.unmodifiableList(new ArrayList<>(conflitti));
        this.percentualeConflitti = percentualeConflitti;
        this.valido = valido;
    }

    /**
     * @brief Restituisce le occorrenze da registrare.
     *
     * Da usare solo se #isValido restituisce true: in caso contrario
     * nessuna occorrenza deve essere registrata.
     *
     * @return Le occorrenze generate prive di conflitti, in ordine
     *         cronologico; lista vuota se nessuna, mai null.
     */
    public List<Prenotazione> getOccorrenzeValide() {
        return occorrenzeValide;
    }

    /**
     * @brief Restituisce i conflitti delle occorrenze escluse.
     *
     * Usati per mostrare al Segretario le date saltate o in conflitto,
     * con il relativo tipo di sovrapposizione (IU3.2).
     *
     * @return I conflitti rilevati; lista vuota se nessuno, mai null.
     */
    public List<Conflitto> getConflitti() {
        return conflitti;
    }

    /**
     * @brief Restituisce la percentuale delle date in conflitto.
     *
     * @return La percentuale, tra 0 e 100, delle occorrenze generate che
     *         presentano almeno un conflitto.
     */
    public double getPercentualeConflitti() {
        return percentualeConflitti;
    }

    /**
     * @brief Indica se la serie e' ammissibile.
     *
     * @return true se le occorrenze generate sono tra 1 e 30 e i
     *         conflitti non superano il 20% (il 20% esatto e' ammesso);
     *         false altrimenti, nel qual caso la serie va rifiutata
     *         senza registrare alcuna occorrenza (FI3.4c, FI3.4d,
     *         FI7.3a, FI7.3b; UC13 flussi 9a, 10a, 12b; UC18 flussi 8b,
     *         8c).
     */
    public boolean isValido() {
        return valido;
    }
}