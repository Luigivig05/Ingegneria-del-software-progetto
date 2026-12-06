/**
 * @file VerificatoreConflitti.java
 *
 * @brief Definizione della classe VerificatoreConflitti.
 *
 * Implementa il controllo delle sovrapposizioni temporali tra una nuova
 * prenotazione (o una prenotazione in modifica) e quelle gia' presenti
 * nell'archivio, sia per aula sia per docente responsabile.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

import java.util.Collection;
import java.util.List;
import prenotazioneaule.modello.*;

/**
 * @brief Rileva le sovrapposizioni temporali per aula e per docente (UC12, UC13, UC18).
 *
 * Confronta una prenotazione candidata con quelle gia' presenti in archivio,
 * segnalando conflitti se l'aula e' occupata o il docente e' impegnato nella
 * stessa fascia oraria. Ammette fasce consecutive e ignora le prenotazioni
 * escluse (ad esempio quella in fase di modifica).
 *
 * @see Conflitto
 * @see DatiPrenotazione
 * @see Archivio
 * @see Prenotazione
 * @see FasciaOraria#siSovrapponeA(FasciaOraria)
 */
public class VerificatoreConflitti {

    /**
     * @brief Cerca i conflitti temporali di una prenotazione con quelle presenti in archivio.
     *
     * Verifica se la fascia oraria indicata in `dati` si sovrappone ad altre
     * prenotazioni dell'archivio riguardanti la stessa aula oppure lo stesso
     * docente responsabile, ignorando le eventuali prenotazioni contenute in
     * `escluse`. Le prenotazioni contigue (fine di una coincidente con l'inizio
     * dell'altra) non generano conflitto.
     *
     * @pre `dati != null`
     * @pre `archivio != null`
     * @post Restituisce una lista non nulla dei conflitti rilevati, senza alterare lo stato dell'archivio.
     *
     * @param[in] dati Dati della prenotazione da verificare (aula, docente, data e fascia oraria).
     * @param[in] archivio Archivio corrente contenente le prenotazioni gia' registrate.
     * @param[in] escluse Collezione delle prenotazioni da ignorare nel controllo (es. quella in modifica); se vuota o null non esclude alcuna prenotazione.
     *
     * @return Lista non nulla di Conflitto rilevati per aula e per docente (lista vuota se non ci sono sovrapposizioni).
     *
     * @see Conflitto
     * @see DatiPrenotazione
     * @see Archivio
     * @see Prenotazione
     * @see FasciaOraria#siSovrapponeA(FasciaOraria)
     */
    public List<Conflitto> trovaConflitti(DatiPrenotazione dati, Archivio archivio, Collection<Prenotazione> escluse) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
