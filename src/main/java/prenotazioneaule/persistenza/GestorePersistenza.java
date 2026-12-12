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

import java.io.BufferedInputStream;   // Velocizza la lettura dal file tramite un buffer in memoria
import java.io.BufferedOutputStream;  // Velocizza la scrittura su file tramite un buffer in memoria
import java.io.IOException;           // Eccezione di Java catturata in caso di errori di lettura/scrittura su disco
import java.io.ObjectInputStream;     // Deserializza i byte del file ricostruendo l'oggetto Archivio
import java.io.ObjectOutputStream;    // Serializza l'oggetto Archivio in byte da scrivere sul file
import java.nio.file.Files;           // Controlla esistenza e permessi del file, crea le cartelle e apre gli stream
import java.nio.file.Path;            // Rappresenta il percorso del file binario locale dell'archivio
import java.time.LocalDateTime;       // Fornisce data e ora correnti (LocalDateTime.now()) per archivio.isCoerente(...)
import prenotazioneaule.modello.Archivio; // Contenitore di aule, docenti e prenotazioni da salvare e caricare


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
 * @see Archivio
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
     * @see #carica()
     * @see #salva(Archivio) 
     */
    public GestorePersistenza(Path percorsoFile) {
        this.percorsoFile = percorsoFile; 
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
     * @see Archivio#isCoerente(LocalDateTime)
     * @see ErrorePersistenzaException
     */
    public Archivio carica() throws ErrorePersistenzaException {
        
        // Primo avvio: se il file non esiste ancora si parte con un archivio vuoto
        // senza creare subito il file su disco (verra' creato al primo salvataggio).
        if (Files.notExists(percorsoFile)) {
            return new Archivio();
        }
        
        // Verifica che il percorso punti a un file regolare leggibile.
        if (!Files.isRegularFile(percorsoFile) || !Files.isReadable(percorsoFile)) {
            throw new ErrorePersistenzaException("Impossibile leggere il file di archivio: accesso negato o percorso non valido.");
        }
        
        // Apertura in sola lettura: in caso di errore il file su disco non viene mai sovrascritto.
        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(percorsoFile)))) {

            Object oggettoLetto = in.readObject();
            if (!(oggettoLetto instanceof Archivio)) {
                throw new ErrorePersistenzaException("Il file di archivio e' corrotto o non contiene dati validi.");
            }
            
            Archivio archivio = (Archivio) oggettoLetto;

            // Controllo di integrita' logica: ogni prenotazione deve riferirsi ad aule e docenti esistenti.
            if (!archivio.isCoerente(LocalDateTime.now())) {
                throw new ErrorePersistenzaException("Il file di archivio contiene dati incoerenti e non puo' essere caricato.");
            }
            
            return archivio;

        } catch (ErrorePersistenzaException e) {
            // Rilancia direttamente le eccezioni applicative gia' formattate per l'utente.
            throw e;
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            // Nasconde i dettagli tecnici di Java e segnala un messaggio comprensibile (NF14).
            throw new ErrorePersistenzaException("Impossibile caricare l'archivio: il file risulta corrotto o non leggibile.");
        }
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
     * @see #carica()
     * @see ErrorePersistenzaException
     */
    public void salva(Archivio archivio) throws ErrorePersistenzaException {
        
        try {
            // Crea le eventuali cartelle intermedie se il percorso non esiste ancora.
            Path cartellaPadre = percorsoFile.getParent();
            if (cartellaPadre != null) {
                Files.createDirectories(cartellaPadre);
            }

            // Se l'apertura in scrittura fallisce (es. file in sola lettura), l'eccezione viene
            // sollevata prima di alterare il file esistente su disco.
            try (ObjectOutputStream out = new ObjectOutputStream(
                    new BufferedOutputStream(Files.newOutputStream(percorsoFile)))) {
                out.writeObject(archivio);
                out.flush();
            }

        } catch (IOException e) {
            throw new ErrorePersistenzaException("Impossibile salvare l'archivio su file.");
        }
    }
}
