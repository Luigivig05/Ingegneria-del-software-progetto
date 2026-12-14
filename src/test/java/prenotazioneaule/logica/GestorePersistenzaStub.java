/**
 * @file GestorePersistenzaStub.java
 * @brief Test stub di GestorePersistenza.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */

package prenotazioneaule.logica;

import java.nio.file.Paths;
import prenotazioneaule.modello.Archivio;
import prenotazioneaule.persistenza.ErrorePersistenzaException;
import prenotazioneaule.persistenza.GestorePersistenza;

/**
 * @brief Test stub di GestorePersistenza, usato nei test di GestoreArchivio
 *        e dei servizi (ServizioAule, ServizioDocenti, ServizioPrenotazioni,
 *        ServizioDisponibilita).
 *
 * Questa classe ha la stessa interfaccia di GestorePersistenza
 * ma non legge né scrive alcun file (test stub).
 * Essendone una sottoclasse, può essere passata a
 * GestoreArchivio al posto del componente reale (principio di sostituzione
 * di Liskov). Permette di:
 * - stabilire in anticipo l'archivio restituito da #carica, oppure di far
 *   fallire il caricamento;
 * - far fallire il salvataggio, per verificare il ripristino (FI6.3a);
 * - sapere quante volte è stato chiamato #salva e con quale archivio.
 *
 * Così i test sono ripetibili e non modificano il file archivio.dat
 * dell'applicazione. La classe si trova solo nella cartella dei test: non
 * fa parte dell'applicazione consegnata.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 14/12/2026
 * @version 1.1
 *
 * @see GestorePersistenza
 * @see GestoreArchivio
 */
public class GestorePersistenzaStub extends GestorePersistenza {

    /** Messaggio dell'eccezione simulata in caso di errore. */
    public static final String MESSAGGIO_ERRORE = "Errore simulato di accesso al file.";

    private Archivio archivioDaCaricare = new Archivio();
    private boolean caricamentoFallisce;
    private boolean salvataggioFallisce;
    private int numeroSalvataggi;
    private Archivio ultimoArchivioSalvato;

    /**
     * @brief Crea lo stub: archivio vuoto da caricare, caricamento e
     *        salvataggio riusciti.
     *
     * Il percorso passato alla superclasse non viene mai usato, perché
     * #carica e #salva sono ridefiniti.
     */
    public GestorePersistenzaStub() {
        super(Paths.get("archivio-non-usato.dat"));
    }

    /**
     * @brief Imposta l'archivio che #carica restituirà.
     * @param[in] archivio L'archivio da restituire.
     */
    public void setArchivioDaCaricare(Archivio archivio) {
        this.archivioDaCaricare = archivio;
    }

    /**
     * @brief Stabilisce se #carica deve sollevare ErrorePersistenzaException.
     * @param[in] fallisce true per simulare un file illeggibile o corrotto.
     */
    public void setCaricamentoFallisce(boolean fallisce) {
        this.caricamentoFallisce = fallisce;
    }

    /**
     * @brief Stabilisce se #salva deve sollevare ErrorePersistenzaException.
     * @param[in] fallisce true per simulare un errore di scrittura.
     */
    public void setSalvataggioFallisce(boolean fallisce) {
        this.salvataggioFallisce = fallisce;
    }

    /**
     * @brief Restituisce quante volte è stato chiamato #salva (anche senza successo).
     * @return Il numero di chiamate a #salva.
     */
    public int getNumeroSalvataggi() {
        return numeroSalvataggi;
    }

    /**
     * @brief Restituisce l'archivio ricevuto dall'ultimo salvataggio riuscito.
     * @return L'archivio salvato, oppure null se nessun salvataggio è riuscito.
     */
    public Archivio getUltimoArchivioSalvato() {
        return ultimoArchivioSalvato;
    }

    /**
     * @brief Simula il caricamento senza leggere alcun file.
     * @return L'archivio impostato con #setArchivioDaCaricare.
     * @throws ErrorePersistenzaException Se è stato impostato il fallimento
     *         del caricamento.
     */
    @Override
    public Archivio carica() throws ErrorePersistenzaException {
        if (caricamentoFallisce) {
            throw new ErrorePersistenzaException(MESSAGGIO_ERRORE);
        }
        return archivioDaCaricare;
    }

    /**
     * @brief Simula il salvataggio senza scrivere alcun file: conta la
     *        chiamata e memorizza l'archivio ricevuto.
     * @param[in] archivio L'archivio da salvare.
     * @throws ErrorePersistenzaException Se è stato impostato il fallimento
     *         del salvataggio (la chiamata viene comunque contata).
     */
    @Override
    public void salva(Archivio archivio) throws ErrorePersistenzaException {
        numeroSalvataggi++;
        if (salvataggioFallisce) {
            throw new ErrorePersistenzaException(MESSAGGIO_ERRORE);
        }
        ultimoArchivioSalvato = archivio;
    }
}
