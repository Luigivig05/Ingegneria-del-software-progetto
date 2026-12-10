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

import java.util.ArrayList;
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
     * @pre `dati.verifica()` non ha rilevato errori su aula, docente e fascia
     *      oraria (in particolare aula, docente e fascia non sono null).
     * @post Restituisce una lista non nulla dei conflitti rilevati, senza alterare lo stato dell'archivio.
     * @post Per ogni prenotazione non esclusa la cui fascia si sovrappone a
     *       quella di `dati`, la lista contiene un Conflitto di tipo
     *       AULA_OCCUPATA se l'aula coincide e uno di tipo DOCENTE_IMPEGNATO
     *       se il docente coincide (entrambi, se coincidono tutti e due);
     *       ogni conflitto riporta la data della fascia di `dati` e la
     *       prenotazione esistente. I conflitti seguono l'ordine delle
     *       prenotazioni in Archivio#getPrenotazioni.
     *
     * Aula, docente e prenotazioni escluse sono confrontati tramite i
     * rispettivi identificativi (codice dell'aula, e-mail del docente,
     * codice della prenotazione), cosi' il confronto resta corretto anche
     * se gli oggetti provengono da una copia dell'archivio (Archivio#copia).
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
        List<Conflitto> conflitti = new ArrayList<>();
        FasciaOraria fascia = dati.getFasciaOraria();

        for (Prenotazione esistente : archivio.getPrenotazioni()) {
            // La prenotazione in modifica (o le altre escluse) non deve entrare in conflitto con se stessa.
            if (isEsclusa(esistente, escluse)) {
                continue;
            }
            // siSovrapponeA considera anche la data e ammette le fasce consecutive (FI3.4a, FI3.4b).
            if (!esistente.getFascia().siSovrapponeA(fascia)) {
                continue;
            }
            // Stessa aula: l'aula e' gia' occupata in quella fascia (FI3.4a).
            if (esistente.getAula().haCodice(dati.getAula().getCodice())) {
                conflitti.add(new Conflitto(fascia.getData(), TipoConflitto.AULA_OCCUPATA, esistente));
            }
            // Stesso docente: il docente e' gia' impegnato, anche in un'altra aula (FI3.4b).
            if (esistente.getDocente().haEmail(dati.getDocente().getEmail())) {
                conflitti.add(new Conflitto(fascia.getData(), TipoConflitto.DOCENTE_IMPEGNATO, esistente));
            }
        }
        return conflitti;
    }

    /**
     * @brief Indica se una prenotazione fa parte di quelle da ignorare.
     *
     * Il confronto avviene sul codice identificativo della prenotazione, non
     * sul riferimento all'oggetto: una prenotazione esclusa e' riconosciuta
     * anche se l'oggetto proviene da una copia dell'archivio.
     *
     * @pre prenotazione != null
     * @post Lo stato del sistema rimane invariato.
     *
     * @param[in] prenotazione La prenotazione da controllare.
     * @param[in] escluse Le prenotazioni da ignorare; null equivale a nessuna.
     * @return true se escluse contiene una prenotazione con lo stesso codice,
     *         false altrimenti.
     */
    private static boolean isEsclusa(Prenotazione prenotazione, Collection<Prenotazione> escluse) {
        if (escluse == null) {
            return false;
        }
        for (Prenotazione esclusa : escluse) {
            // Stesso confronto usato da Archivio#trovaPrenotazione (senza distinzione tra maiuscole e minuscole).
            if (esclusa.getCodice().equalsIgnoreCase(prenotazione.getCodice())) {
                return true;
            }
        }
        return false;
    }
}
