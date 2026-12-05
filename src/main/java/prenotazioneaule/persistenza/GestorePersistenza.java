/**
 * @file GestorePersistenza.java
 * 
 * @brief Definizione della classe GestorePersistenza.
 *
 * Implementa il caricamento e il salvataggio dell'archivio su un unico file
 * binario locale mediante serializzazione Java.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.persistenza;

import java.nio.file.Path;
import prenotazioneaule.modello.Archivio;

/**
 * @brief Gestore della persistenza dell'archivio su file binario locale (FI6.1a, FI6.1b, FI6.2a, FI6.2b, FI6.2c, FI6.3b, IS1.1, IS1.2, IS1.3, NF4).
 *
 * Salva e carica l'intero stato dell'Archivio su un unico file binario
 * locale tramite serializzazione Java. In caso di file danneggiato, non
 * leggibile o con riferimenti incoerenti interrompe il caricamento senza
 * sovrascrivere il file esistente; segnala eventuali errori di lettura o
 * scrittura sollevando ErrorePersistenzaException.
 *
 * @invariant `percorsoFile != null`
 *
 * @see prenotazioneaule.modello.Archivio
 * @see GestoreArchivio
 * @see ErrorePersistenzaException
 */
public class GestorePersistenza {
    private Path percorsoFile;

    /**
     * @brief Costruttore. Crea un nuovo gestore della persistenza associato al file indicato.
     *
     * @pre `percorsoFile != null`
     * @post L'istanza e' inizializzata e pronta a leggere e salvare l'archivio sul percorso specificato.
     *
     * @param[in] percorsoFile Percorso del file binario locale dell'archivio.
     *
     * @see carica()
     * @see salva(Archivio)
     */
    public GestorePersistenza(Path percorsoFile) {
        this.percorsoFile = percorsoFile; ///< Percorso del file binario locale su cui salvare e caricare l'archivio.
    }

    
    
    /**
     * @brief Carica l'archivio dal file binario locale (UC1, FI6.2a, FI6.2b, FI6.2c, IS1.1, IS1.2).
     *
     * Legge e deserializza l'archivio dal percorso configurato, verificando
     * la coerenza dei riferimenti tramite Archivio#isCoerente(). Se il file
     * non esiste ancora (primo avvio), restituisce un nuovo archivio vuoto.
     * Se il file e' illeggibile, corrotto o incoerente, interrompe il
     * caricamento sollevando ErrorePersistenzaException senza sovrascrivere il file.
     *
     * @post Se il file non esiste restituisce un archivio vuoto; se esiste ed e' valido restituisce l'archivio deserializzato senza alterare il file su disco.
     *
     * @return L'istanza di Archivio caricata dal file oppure vuota al primo avvio.
     * @throws ErrorePersistenzaException Se si verifica un errore di I/O, se il file e' corrotto o se contiene riferimenti incoerenti.
     *
     * @see prenotazioneaule.modello.Archivio#isCoerente()
     * @see ErrorePersistenzaException
     */
    public Archivio carica() throws ErrorePersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    
    /**
     * @brief Salva l'archivio sul file binario locale (UC19, FI6.1a, FI6.1b, FI6.3b, IS1.3, NF4).
     *
     * Serializza lo stato corrente dell'archivio direttamente sul file locale.
     * In caso di errore solleva ErrorePersistenzaException; se l'errore
     * si verifica prima dell'apertura del file in scrittura, il file
     * precedente rimane integro.
     *
     * @pre `archivio != null`
     * @post Se non vengono sollevate eccezioni, il file contiene lo stato aggiornato dell'archivio.
     *
     * @param[in] archivio L'istanza di Archivio da serializzare su file.
     * @throws ErrorePersistenzaException Se si verifica un errore di I/O durante la scrittura sul file.
     *
     * @see carica()
     * @see ErrorePersistenzaException
     */
    public void salva(Archivio archivio) throws ErrorePersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }
}
