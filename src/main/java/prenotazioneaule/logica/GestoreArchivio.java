/**
 * @file GestoreArchivio.java
 * @brief Accesso all'archivio in memoria e salvataggio automatico.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

import prenotazioneaule.modello.Archivio;
import prenotazioneaule.persistenza.ErrorePersistenzaException;
import prenotazioneaule.persistenza.GestorePersistenza;

/**
 * @brief Coordina l'accesso all'archivio in memoria e la sua persistenza
 *        (UC1, UC19, FI6.1b, FI6.1d, FI6.3a).
 */
public class GestoreArchivio {
    private GestorePersistenza gestorePersistenza;

    /**
     * @brief Costruttore.
     * @param[in] gestorePersistenza Il componente di persistenza.
     */
    public GestoreArchivio(GestorePersistenza gestorePersistenza) {
        this.gestorePersistenza = gestorePersistenza;
    }

    /**
     * @brief Carica l'archivio all'avvio (UC1).
     *
     * Solleva ErrorePersistenzaException se il file non puo' essere letto.
     *
     * @post
     * L'archivio caricato e' disponibile tramite #getArchivio.
     */
    public void caricaArchivio() throws ErrorePersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'archivio in memoria.
     * @return L'archivio.
     * @pre
     * L'archivio e' stato caricato (vedi #caricaArchivio).
     */
    public Archivio getArchivio() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Esegue una modifica dell'archivio e la salva su file.
     *
     * Crea una copia di sicurezza (vedi Archivio#copia), applica la
     * modifica e salva l'archivio. Se la modifica viene rifiutata o il
     * salvataggio fallisce, ripristina la copia (rollback) e propaga
     * l'eccezione.
     *
     * @param[in] modifica La modifica da eseguire.
     * @return Il risultato della modifica.
     * @post
     * In caso di successo l'archivio su file coincide con quello in
     * memoria; in caso di errore l'archivio in memoria e' invariato.
     */
    public <R> R esegui(ModificaArchivio<R> modifica)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'esito dell'ultimo salvataggio.
     * @return L'esito, oppure null se non e' stato ancora effettuato
     *         alcun salvataggio.
     */
    public EsitoSalvataggio getUltimoSalvataggio() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
