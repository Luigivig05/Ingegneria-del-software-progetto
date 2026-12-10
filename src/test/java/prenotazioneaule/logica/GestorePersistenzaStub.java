/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 *
 * @author rizzi
 */
package prenotazioneaule.logica;

import java.nio.file.Paths;
import prenotazioneaule.modello.Archivio;
import prenotazioneaule.persistenza.ErrorePersistenzaException;
import prenotazioneaule.persistenza.GestorePersistenza;

/**
 * @brief Test stub di GestorePersistenza, usato nei test di GestoreArchivio.
 *
 * Sostituisce il componente reale di persistenza senza leggere ne' scrivere
 * file (Lez. 18, test stub). Essendo una sottoclasse di GestorePersistenza,
 * puo' essere passato a GestoreArchivio al posto del componente reale
 * (principio di sostituzione di Liskov, LSP). Permette di:
 * - stabilire in anticipo l'archivio restituito da #carica, oppure di far
 *   fallire il caricamento;
 * - far fallire il salvataggio, per verificare il ripristino (FI6.3a);
 * - sapere quante volte e' stato chiamato #salva e con quale archivio.
 *
 * Si trova solo nella cartella dei test: non fa parte dell'applicazione.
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
     * @brief Crea lo stub. Il percorso passato alla superclasse non viene
     *        mai usato, perche' #carica e #salva sono ridefiniti.
     */
    public GestorePersistenzaStub() {
        super(Paths.get("archivio-non-usato.dat"));
    }

    /**
     * @brief Imposta l'archivio che #carica restituira'.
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
     * @brief Restituisce quante volte e' stato chiamato #salva (anche senza successo).
     * @return Il numero di chiamate a #salva.
     */
    public int getNumeroSalvataggi() {
        return numeroSalvataggi;
    }

    /**
     * @brief Restituisce l'archivio ricevuto dall'ultimo salvataggio riuscito.
     * @return L'archivio salvato, oppure null se nessun salvataggio e' riuscito.
     */
    public Archivio getUltimoArchivioSalvato() {
        return ultimoArchivioSalvato;
    }

    /**
     * @brief Simula il caricamento: restituisce l'archivio impostato oppure
     *        solleva l'eccezione, senza leggere alcun file.
     */
    @Override
    public Archivio carica() throws ErrorePersistenzaException {
        if (caricamentoFallisce) {
            throw new ErrorePersistenzaException(MESSAGGIO_ERRORE);
        }
        return archivioDaCaricare;
    }

    /**
     * @brief Simula il salvataggio: conta la chiamata e memorizza l'archivio
     *        oppure solleva l'eccezione, senza scrivere alcun file.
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
