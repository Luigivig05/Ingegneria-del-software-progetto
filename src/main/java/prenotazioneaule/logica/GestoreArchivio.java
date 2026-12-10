/**
 * @file GestoreArchivio.java
 * @brief Accesso all'archivio in memoria, salvataggio automatico e
 *        ripristino in caso di errore.
 *
 * Componente del package logica che fa da unico punto di accesso
 * all'Archivio in memoria per i servizi (ServizioAule, ServizioDocenti,
 * ServizioPrenotazioni, ServizioDisponibilita). Coordina il caricamento
 * iniziale (UC1) e il salvataggio automatico dopo ogni modifica (UC19),
 * delegando la lettura e la scrittura del file a GestorePersistenza.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 06/12/2026
 * @version 1.1
 */
package prenotazioneaule.logica;

import java.time.LocalDateTime;
import prenotazioneaule.modello.Archivio;
import prenotazioneaule.persistenza.ErrorePersistenzaException;
import prenotazioneaule.persistenza.GestorePersistenza;

/**
 * @brief Coordina l'accesso all'archivio in memoria e la sua persistenza
 *        su file (UC1, UC19, FI6.1b, FI6.1d, FI6.3a).
 *
 * Ogni modifica alle aule, ai docenti e alle prenotazioni deve avvenire
 * tramite GestoreArchivio#esegui, che la applica, salva l'archivio su file e, in caso
 * di errore, ripristina lo stato precedente: in questo modo l'archivio
 * in memoria e quello su file restano allineati (FI6.1b, NF3) e una
 * modifica non salvata non resta in memoria (FI6.3a). L'archivio
 * restituito da #getArchivio va usato per le consultazioni e, durante
 * la pianificazione di una serie, per la sola generazione dei codici
 * (vedi #getArchivio).
 *
 * Il servizio che ha richiesto la modifica registra le notifiche e-mail
 * solo dopo che GestoreArchivio#esegui e' terminato con successo (UC17, precondizioni).
 *
 * @see ModificaArchivio
 * @see GestorePersistenza
 */
public class GestoreArchivio {
    /** Messaggio mostrato nella barra di stato dopo un salvataggio riuscito (FI6.1d). */
    private static final String MESSAGGIO_SALVATAGGIO_RIUSCITO = "Archivio salvato correttamente.";
    /** Messaggio per un salvataggio non riuscito: comprensibile e senza dettagli tecnici (NF14). */
    private static final String MESSAGGIO_SALVATAGGIO_FALLITO =
            "Salvataggio non riuscito: l'ultima modifica e' stata annullata.";

    private GestorePersistenza gestorePersistenza;
    // Archivio in memoria: null finche' non e' stato caricato con caricaArchivio().
    private Archivio archivio;
    // Esito dell'ultimo tentativo di salvataggio: null finche' non ne e' stato tentato alcuno.
    private EsitoSalvataggio ultimoSalvataggio;

    /**
     * @brief Crea il gestore collegandolo al componente di persistenza.
     *
     * L'archivio non e' ancora disponibile: va caricato con
     * #caricaArchivio all'avvio dell'applicazione.
     *
     * @pre `gestorePersistenza != null`.
     * @post Nessun archivio e' caricato e #getUltimoSalvataggio
     *       restituisce null.
     *
     * @param[in] gestorePersistenza Il componente che legge e scrive il
     *            file di archivio.
     */
    public GestoreArchivio(GestorePersistenza gestorePersistenza) {
        this.gestorePersistenza = gestorePersistenza;
    }

    /**
     * @brief Carica l'archivio dal file all'avvio dell'applicazione
     *        (UC1, FI6.2a, IS1.1).
     *
     * Delega la lettura a GestorePersistenza#carica:
     * - se il file non esiste (primo avvio, UC1 flusso 2a), inizializza
     *   un archivio vuoto; il file verra' creato al primo salvataggio
     *   (FI6.2b, IS1.2);
     * - se il file non e' leggibile, e' corrotto o contiene riferimenti
     *   incoerenti tra prenotazioni, aule e docenti (vedi
     *   Archivio#isCoerente), solleva ErrorePersistenzaException e non
     *   modifica ne' sovrascrive il file (FI6.2c, UC1 flussi 3a, 4a, 4b).
     *   In questo caso Main mostra un messaggio di errore e interrompe
     *   l'avvio.
     *
     * @pre E' invocato una sola volta, all'avvio, prima di qualsiasi
     *      altra operazione (vedi Main#main).
     * @post In caso di successo l'archivio caricato e' disponibile
     *       tramite #getArchivio; in caso di errore nessun archivio e'
     *       disponibile e l'avvio deve essere interrotto.
     */
    public void caricaArchivio() throws ErrorePersistenzaException {
        // Primo avvio (file assente) e file danneggiato sono gestiti da GestorePersistenza#carica:
        // se solleva l'eccezione, l'assegnazione non avviene e nessun archivio e' disponibile.
        archivio = gestorePersistenza.carica();
    }

    /**
     * @brief Restituisce l'archivio in memoria.
     *
     * L'archivio restituito non deve essere modificato direttamente: ogni
     * modifica alle aule, ai docenti e alle prenotazioni va eseguita
     * tramite GestoreArchivio#esegui, altrimenti non viene salvata su file. Fa eccezione
     * la generazione dei codici durante la pianificazione di una serie
     * (vedi PianificatoreSerie#generaOccorrenze), che fa solo avanzare i
     * contatori. Dopo un ripristino l'archivio in memoria puo' essere un
     * oggetto diverso, quindi il chiamante non deve conservarne il
     * riferimento tra un'operazione e l'altra.
     *
     * @pre L'archivio e' stato caricato (vedi #caricaArchivio).
     *
     * @return L'archivio corrente; mai null.
     */
    public Archivio getArchivio() {
        return archivio;
    }

    /**
     * @brief Esegue una modifica dell'archivio e la salva automaticamente
     *        su file (UC19, NF3, IS1.3).
     *
     * Crea una copia di sicurezza dell'archivio (vedi Archivio#copia),
     * applica la modifica (vedi ModificaArchivio#applica) e salva
     * l'archivio tramite GestorePersistenza#salva. Se la modifica viene
     * rifiutata (OperazioneRifiutataException, comprese
     * ValidazioneException e ConflittiException) o il salvataggio fallisce
     * (ErrorePersistenzaException), ripristina la copia (rollback) e
     * propaga l'eccezione al chiamante.
     *
     * Il metodo e' generico: `R` e' il tipo del risultato prodotto dalla
     * modifica (ad esempio l'aula inserita o le prenotazioni registrate),
     * che viene restituito al servizio senza conversioni.
     *
     * @pre `modifica != null`.
     * @pre L'archivio e' stato caricato (vedi #caricaArchivio).
     * @post In caso di successo l'archivio su file coincide con quello in
     *       memoria e #getUltimoSalvataggio restituisce un esito riuscito
     *       (FI6.1b).
     * @post In caso di eccezione l'archivio in memoria e' identico a
     *       quello precedente alla chiamata (FI6.3a).
     * @post Se il salvataggio e' stato tentato, #getUltimoSalvataggio ne
     *       restituisce l'esito, riuscito o no.
     * @post Se la modifica viene rifiutata il salvataggio non e' tentato e
     *       #getUltimoSalvataggio restituisce lo stesso esito di prima della
     *       chiamata.
     *
     * Anche un'eccezione non controllata sollevata dalla modifica o dal
     * salvataggio provoca il ripristino della copia e viene propagata, cosi'
     * che l'archivio in memoria non resti mai in uno stato parziale.
     *
     * @param[in] modifica La modifica da applicare all'archivio.
     * @return Il risultato restituito da ModificaArchivio#applica.
     */
    public <R> R esegui(ModificaArchivio<R> modifica)
            throws OperazioneRifiutataException, ErrorePersistenzaException {
        // Copia di sicurezza prima di qualsiasi modifica (FI6.3a).
        Archivio copiaDiSicurezza = archivio.copia();

        R risultato;
        try {
            risultato = modifica.applica(archivio);
        } catch (OperazioneRifiutataException | RuntimeException e) {
            // Modifica rifiutata (o interrotta da un errore imprevisto): si annulla quanto applicato.
            // Il salvataggio non e' stato tentato, quindi ultimoSalvataggio non cambia.
            archivio = copiaDiSicurezza;
            throw e;
        }

        try {
            gestorePersistenza.salva(archivio);
        } catch (ErrorePersistenzaException | RuntimeException e) {
            // Salvataggio fallito: si registra l'esito e la modifica non resta in memoria (FI6.3a).
            ultimoSalvataggio = new EsitoSalvataggio(false, LocalDateTime.now(), MESSAGGIO_SALVATAGGIO_FALLITO);
            archivio = copiaDiSicurezza;
            throw e;
        }

        // Memoria e file ora coincidono (FI6.1b): l'esito riuscito alimenta la barra di stato (FI6.1d).
        ultimoSalvataggio = new EsitoSalvataggio(true, LocalDateTime.now(), MESSAGGIO_SALVATAGGIO_RIUSCITO);
        return risultato;
    }

    /**
     * @brief Restituisce l'esito dell'ultimo tentativo di salvataggio.
     *
     * Usato dai servizi per costruire l'EsitoOperazione restituito
     * all'interfaccia, che lo mostra nella barra di stato (FI6.1d,
     * IU1.1b).
     *
     * @return L'esito dell'ultimo salvataggio, oppure null se non e'
     *         ancora stato tentato alcun salvataggio.
     */
    public EsitoSalvataggio getUltimoSalvataggio() {
        return ultimoSalvataggio;
    }
}