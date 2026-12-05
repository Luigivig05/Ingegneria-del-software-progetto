/**
 * @file ModificaArchivio.java
 * @brief Operazione di modifica dell'archivio.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

import prenotazioneaule.modello.Archivio;

/**
 * @brief Operazione di modifica dell'archivio, eseguita da
 *        GestoreArchivio#esegui con salvataggio automatico e ripristino
 *        in caso di errore.
 *
 * Il parametro di tipo `R` indica il tipo del risultato dell'operazione.
 */
public interface ModificaArchivio<R> {
    /**
     * @brief Applica la modifica all'archivio.
     * @param[inout] archivio L'archivio da modificare.
     * @return Il risultato dell'operazione.
     */
    R applica(Archivio archivio) throws OperazioneRifiutataException;
}
