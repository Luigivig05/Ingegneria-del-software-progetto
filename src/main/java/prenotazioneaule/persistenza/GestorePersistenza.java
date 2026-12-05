/**
 * @file GestorePersistenza.java
 * @brief Lettura e scrittura dell'archivio su file binario.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.persistenza;

import java.nio.file.Path;
import prenotazioneaule.modello.Archivio;

/**
 * @brief Memorizza in modo permanente l'Archivio su un unico file
 *        binario locale tramite serializzazione Java (FI6.1a).
 */
public class GestorePersistenza {
    private Path percorsoFile;

    /**
     * @brief Costruttore.
     * @param[in] percorsoFile Percorso del file di archivio.
     */
    public GestorePersistenza(Path percorsoFile) {
        this.percorsoFile = percorsoFile;
    }

    /**
     * @brief Carica l'archivio dal file (FI6.2a, IS1.1).
     *
     * Se il file non esiste (primo avvio) restituisce un archivio vuoto
     * (FI6.2b, IS1.2). Se il file e' illeggibile, corrotto o contiene
     * riferimenti incoerenti (vedi Archivio#isCoerente) solleva
     * ErrorePersistenzaException senza sovrascrivere il file (FI6.2c).
     *
     * @return L'archivio caricato.
     */
    public Archivio carica() throws ErrorePersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Salva l'archivio sul file (IS1.3).
     *
     * In caso di errore di scrittura solleva ErrorePersistenzaException.
     * Se l'errore avviene prima dell'apertura in scrittura il file
     * precedente resta integro (NF4, FI6.3b).
     *
     * @param[in] archivio L'archivio da salvare.
     * @post
     * Il file contiene lo stato corrente dell'archivio.
     */
    public void salva(Archivio archivio) throws ErrorePersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }
}
