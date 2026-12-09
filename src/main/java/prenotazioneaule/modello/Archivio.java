/**
 * @file Archivio.java
 * @brief Archivio in memoria dei dati del sistema.
 *
 * Definisce il contenitore centrale delle entita' del dominio (aule, docenti
 * e prenotazioni) e fornisce le operazioni di consultazione, aggiornamento,
 * generazione di codici univoci, verifica di coerenza e clonazione.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @brief Contenitore in memoria di aule, docenti e prenotazioni;
 *        costituisce l'unita' logica salvata su file (FI6.1a).
 *
 * Fornisce le operazioni di inserimento, ricerca, aggiornamento e rimozione delle
 * entità in memoria.
 * In particolare l'eliminazione di un'aula o di un docente lo rimuove dalle 
 * anagrafiche attive, lasciando intatti i riferimenti nelle prenotazioni gia'
 * registrate, che restano consultabili nello storico (ED4.1).
 *
 * @invariant Le collezioni interne di aule, docenti e prenotazioni non sono
 *            mai null; i codici di aule e prenotazioni e le e-mail dei
 *            docenti presenti nelle rispettive anagrafiche sono univoci.
 *
 * @see Aula
 * @see Docente
 * @see Prenotazione
 */
public class Archivio implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String PREFISSO_CODICE_PRENOTAZIONE = "PREN-";
    private static final String PREFISSO_CODICE_SERIE = "SER-";
    private static final String FORMATO_PROGRESSIVO = "%06d";

    private long ultimoNumeroPrenotazione;
    private long ultimoNumeroSerie;
    private List<Aula> aule;
    private List<Docente> docenti;
    private List<Prenotazione> prenotazioni;
    
    // Costruttore privato di supporto alla clonazione controllata in copia()
    private Archivio(Archivio originale) {
        this.ultimoNumeroPrenotazione = originale.ultimoNumeroPrenotazione;
        this.ultimoNumeroSerie = originale.ultimoNumeroSerie;
        this.aule = new ArrayList<>(originale.aule);
        this.docenti = new ArrayList<>(originale.docenti);
        this.prenotazioni = new ArrayList<>();

        // Ricreiamo istanze distinte di Prenotazione perche' aggiornaDati() ne muta lo stato interno
        for (Prenotazione p : originale.prenotazioni) {
            this.prenotazioni.add(new Prenotazione(
                    p.getCodice(), p.getAula(), p.getDocente(),
                    p.getTipo(), p.getDenominazione(), p.getFascia(), p.getSerie()));
        }
    }
    
    /**
     * @brief Costruttore di default.
     *
     * Inizializza un archivio vuoto pronto ad accogliere anagrafiche e
     * prenotazioni.
     *
     * @post Le liste di aule, docenti e prenotazioni sono vuote e i
     *       contatori progressivi sono inizializzati a 0.
     */
    public Archivio() {
        ultimoNumeroPrenotazione = 0;
        ultimoNumeroSerie = 0;
        aule = new ArrayList<>();
        docenti = new ArrayList<>();
        prenotazioni = new ArrayList<>();
    }

    /**
     * @brief Restituisce le aule attualmente attive in archivio.
     *
     * @post Lo stato dell'archivio rimane invariato.
     * @return La lista delle aule attive.
     * @see Aula
     */
    public List<Aula> getAule() {
        return Collections.unmodifiableList(aule);
    }

    /**
     * @brief Restituisce i docenti attualmente attivi in archivio.
     *
     * @post Lo stato dell'archivio rimane invariato.
     * @return La lista dei docenti attivi.
     * @see Docente
     */
    public List<Docente> getDocenti() {
        return Collections.unmodifiableList(docenti);
    }

    /**
     * @brief Restituisce tutte le prenotazioni registrate in archivio.
     *
     * @post Lo stato dell'archivio rimane invariato.
     * @return La lista delle prenotazioni registrate.
     * @see Prenotazione
     */
    public List<Prenotazione> getPrenotazioni() {
        return Collections.unmodifiableList(prenotazioni);
    }
    
    /**
     * @brief Cerca un'aula per codice identificativo (senza distinzione
     *        tra maiuscole e minuscole).
     *
     * @pre codice != null
     * @post Lo stato dell'archivio rimane invariato.
     *
     * @param[in] codice Il codice identificativo dell'aula da cercare.
     * @return Un Optional contenente l'aula trovata, oppure un Optional
     *         vuoto se nessuna aula corrisponde al codice indicato.
     * @see Aula
     */
    public Optional<Aula> trovaAula(String codice) {
        Objects.requireNonNull(codice, "Il codice dell'aula non puo' essere null.");
        for (Aula aula : aule) {
            if (aula.getCodice().equalsIgnoreCase(codice)) {
                return Optional.of(aula);
            }
        }
        return Optional.empty();
    }

    /**
     * @brief Cerca un docente per indirizzo e-mail istituzionale (senza
     *        distinzione tra maiuscole e minuscole).
     *
     * @pre email != null
     * @post Lo stato dell'archivio rimane invariato.
     *
     * @param[in] email L'indirizzo e-mail del docente da cercare.
     * @return Un Optional contenente il docente trovato, oppure un Optional
     *         vuoto se nessun docente corrisponde all'e-mail indicata.
     * @see Docente
     */
    public Optional<Docente> trovaDocente(String email) {
        Objects.requireNonNull(email, "L'e-mail del docente non puo' essere null.");
        for (Docente docente : docenti) {
            if (docente.getEmail().equalsIgnoreCase(email)) {
                return Optional.of(docente);
            }
        }
        return Optional.empty();
    }

    /**
     * @brief Cerca una prenotazione per codice identificativo.
     *
     * @pre codice != null
     * @post Lo stato dell'archivio rimane invariato.
     *
     * @param[in] codice Il codice identificativo della prenotazione da cercare.
     * @return Un Optional contenente la prenotazione trovata, oppure un
     *         Optional vuoto se nessuna prenotazione corrisponde al codice
     *         indicato.
     * @see Prenotazione
     */
    public Optional<Prenotazione> trovaPrenotazione(String codice) {
        Objects.requireNonNull(codice, "Il codice della prenotazione non puo' essere null.");
        for (Prenotazione prenotazione : prenotazioni) {
            if (prenotazione.getCodice().equalsIgnoreCase(codice)) {
                return Optional.of(prenotazione);
            }
        }
        return Optional.empty();
    }

    /**
     * @brief Seleziona tutte le prenotazioni che soddisfano un determinato
     *        criterio di filtraggio.
     *
     * @pre criterio != null
     * @post Lo stato dell'archivio rimane invariato.
     *
     * @param[in] criterio Il criterio di selezione da valutare su ciascuna
     *              prenotazione registrata.
     * @return La lista delle prenotazioni che soddisfano il criterio
     *         (eventualmente vuota se nessuna prenotazione corrisponde).
     * @see Criterio
     * @see Prenotazione
     */
    public List<Prenotazione> selezionaPrenotazioni(Criterio<Prenotazione> criterio) {
        Objects.requireNonNull(criterio, "Il criterio di selezione non puo' essere null.");
        List<Prenotazione> risultato = new ArrayList<>();
        for (Prenotazione prenotazione : prenotazioni) {
            if (criterio.soddisfattoDa(prenotazione)) {
                risultato.add(prenotazione);
            }
        }
        return risultato;
    }

    /**
     * @brief Aggiunge una nuova aula all'anagrafica attiva dell'archivio.
     *
     * @pre aula != null e in archivio non esiste gia' un'aula con lo stesso
     *      codice identificativo (vedi #trovaAula).
     * @post L'aula e' presente nella lista restituita da #getAule.
     *
     * @param[in] aula L'aula da inserire in archivio.
     * @see Aula
     * @see #trovaAula
     * @see #getAule
     */
    public void aggiungiAula(Aula aula) {
        Objects.requireNonNull(aula, "L'aula non puo' essere null.");
        if (trovaAula(aula.getCodice()).isPresent()) {
            throw new IllegalArgumentException("Esiste gia' un'aula con codice: " + aula.getCodice());
        }
        aule.add(aula);
    }

    /**
     * @brief Rimuove un'aula dalle anagrafiche attive dell'archivio.
     *
     * @pre aula != null
     * @post L'aula non e' piu' presente nella lista restituita da #getAule;
     *       le prenotazioni gia' registrate mantengono intatto il riferimento
     *       all'aula per la consultazione dello storico.
     *
     * @param[in] aula L'aula da rimuovere dalle anagrafiche attive.
     * @see Aula
     * @see #getAule
     */
    public void rimuoviAula(Aula aula) {
        Objects.requireNonNull(aula, "L'aula non puo' essere null.");
        // Rimuoviamo solo dall'anagrafica attiva; le prenotazioni storiche conservano il riferimento
        aule.removeIf(a -> a.getCodice().equalsIgnoreCase(aula.getCodice()));
    }

    /**
     * @brief Aggiunge un nuovo docente all'anagrafica attiva dell'archivio.
     *
     * @pre docente != null e in archivio non esiste gia' un docente con la
     *      stessa e-mail istituzionale (vedi #trovaDocente).
     * @post Il docente e' presente nella lista restituita da #getDocenti.
     *
     * @param[in] docente Il docente da inserire in archivio.
     * @see Docente
     * @see #trovaDocente
     * @see #getDocenti
     */
    public void aggiungiDocente(Docente docente) {
        Objects.requireNonNull(docente, "Il docente non puo' essere null.");
        if (trovaDocente(docente.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Esiste gia' un docente con e-mail: " + docente.getEmail());
        }
        docenti.add(docente);
    }

    /**
     * @brief Rimuove un docente dalle anagrafiche attive dell'archivio.
     *
     * @pre docente != null
     * @post Il docente non e' piu' presente nella lista restituita da
     *       #getDocenti; le prenotazioni gia' registrate mantengono intatto
     *       il riferimento al docente per la consultazione dello storico.
     *
     * @param[in] docente Il docente da rimuovere dalle anagrafiche attive.
     * @see Docente
     * @see #getDocenti
     */
    public void rimuoviDocente(Docente docente) {
        Objects.requireNonNull(docente, "Il docente non puo' essere null.");
        // Rimuoviamo solo dall'anagrafica attiva; le prenotazioni storiche conservano il riferimento
        docenti.removeIf(d -> d.getEmail().equalsIgnoreCase(docente.getEmail()));
    }

    /**
     * @brief Aggiunge una nuova prenotazione all'archivio.
     *
     * @pre prenotazione != null e in archivio non esiste gia' una prenotazione
     *      con lo stesso codice identificativo (vedi #trovaPrenotazione).
     * @post La prenotazione e' presente nella lista restituita da
     *       #getPrenotazioni.
     *
     * @param[in] prenotazione La prenotazione da inserire in archivio.
     * @see Prenotazione
     * @see #trovaPrenotazione
     * @see #getPrenotazioni
     */
    public void aggiungiPrenotazione(Prenotazione prenotazione) {
        Objects.requireNonNull(prenotazione, "La prenotazione non puo' essere null.");
        if (trovaPrenotazione(prenotazione.getCodice()).isPresent()) {
            throw new IllegalArgumentException("Esiste gia' una prenotazione con codice: " + prenotazione.getCodice());
        }
        prenotazioni.add(prenotazione);
    }

    /**
     * @brief Rimuove una prenotazione dall'archivio.
     *
     * @pre prenotazione != null
     * @post La prenotazione non e' piu' presente nella lista restituita
     *       da #getPrenotazioni.
     *
     * @param[in] prenotazione La prenotazione da rimuovere.
     * @see Prenotazione
     * @see #getPrenotazioni
     */
    public void rimuoviPrenotazione(Prenotazione prenotazione) {
        Objects.requireNonNull(prenotazione, "La prenotazione non puo' essere null.");
        prenotazioni.removeIf(p -> p.getCodice().equalsIgnoreCase(prenotazione.getCodice()));
    }

    /**
     * @brief Rimuove dall'archivio le prenotazioni future che soddisfano
     *        un determinato criterio.
     *
     * @pre criterio != null && adesso != null
     * @post Nessuna prenotazione futura rispetto ad adesso che soddisfa
     *       criterio e' piu' presente in #getPrenotazioni; le prenotazioni
     *       passate o gia' iniziate restano intatte nello storico.
     *
     * @param[in] criterio Il criterio di selezione da valutare su ciascuna
     *                     prenotazione.
     * @param[in] adesso L'istante temporale di riferimento per stabilire se
     *                   una prenotazione e' futura.
     * @return La lista delle prenotazioni effettivamente rimosse (utilizzata
     *         per l'invio delle notifiche).
     * @see Criterio
     * @see Prenotazione
     * @see #getPrenotazioni
     */
    public List<Prenotazione> rimuoviPrenotazioniFuture(Criterio<Prenotazione> criterio, LocalDateTime adesso) {
        Objects.requireNonNull(criterio, "Il criterio non puo' essere null.");
        Objects.requireNonNull(adesso, "L'istante di riferimento non puo' essere null.");

        List<Prenotazione> rimosse = new ArrayList<>();
        // Usiamo l'iteratore esplicito per rimuovere elementi in sicurezza durante la scansione
        Iterator<Prenotazione> it = prenotazioni.iterator();
        while (it.hasNext()) {
            Prenotazione corrente = it.next();
            if (corrente.isFutura(adesso) && criterio.soddisfattoDa(corrente)) {
                it.remove();
                rimosse.add(corrente);
            }
        }
        return rimosse;
    }

    /**
     * @brief Genera un nuovo codice identificativo univoco per una prenotazione.
     *
     * @post Il codice restituito e' diverso da tutti i codici di prenotazione
     *       generati in precedenza dall'archivio.
     * @return Il nuovo codice univoco di prenotazione.
     */
    public String generaCodicePrenotazione() {
        ultimoNumeroPrenotazione++;
        return PREFISSO_CODICE_PRENOTAZIONE + String.format(FORMATO_PROGRESSIVO, ultimoNumeroPrenotazione);
    }

    /**
     * @brief Genera un nuovo codice identificativo univoco per una serie
     *        ricorrente.
     *
     * @post Il codice restituito e' diverso da tutti i codici di serie
     *       ricorrente generati in precedenza dall'archivio.
     * @return Il nuovo codice univoco di serie ricorrente.
     */
    public String generaCodiceSerie() {
        ultimoNumeroSerie++;
        return PREFISSO_CODICE_SERIE + String.format(FORMATO_PROGRESSIVO, ultimoNumeroSerie);
    }
    

    /**
     * @brief Verifica la coerenza dei riferimenti tra le entita' (FI6.2a).
     *
     * Controlla che ogni prenotazione futura rispetto all'istante indicato
     * faccia riferimento a un'aula e a un docente presenti nelle rispettive
     * anagrafiche attive.
     *
     * @pre adesso != null
     * @post Lo stato dell'archivio rimane invariato.
     *
     * @param[in] adesso L'istante temporale di riferimento per individuare le
     *                   prenotazioni future.
     * @return true se tutte le prenotazioni future riferiscono aule e docenti
     *         attivi, false altrimenti.
     * @see Aula
     * @see Docente
     * @see Prenotazione
     */
    public boolean isCoerente(LocalDateTime adesso) {
        Objects.requireNonNull(adesso, "L'istante di riferimento non puo' essere null.");
        for (Prenotazione prenotazione : prenotazioni) {
            if (prenotazione.isFutura(adesso)) {
                boolean aulaAttiva = trovaAula(prenotazione.getAula().getCodice()).isPresent();
                boolean docenteAttivo = trovaDocente(prenotazione.getDocente().getEmail()).isPresent();
                if (!aulaAttiva || !docenteAttivo) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * @brief Crea una copia indipendente dell'archivio, utilizzata per il
     *        ripristino (rollback) in caso di errore di salvataggio.
     *
     * @post Lo stato dell'archivio originale rimane invariato e le modifiche
     *       successive alla copia non alterano l'originale (e viceversa).
     * @return Una nuova istanza di Archivio con stato equivalente ma
     *         indipendente.
     */
    public Archivio copia() {
        return new Archivio(this);
    }
}
