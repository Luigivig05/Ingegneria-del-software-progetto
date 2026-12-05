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
import java.util.List;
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

    private long ultimoNumeroPrenotazione;
    private long ultimoNumeroSerie;
    private List<Aula> aule;
    private List<Docente> docenti;
    private List<Prenotazione> prenotazioni;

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
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce i docenti attualmente attivi in archivio.
     *
     * @post Lo stato dell'archivio rimane invariato.
     * @return La lista dei docenti attivi.
     * @see Docente
     */
    public List<Docente> getDocenti() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce tutte le prenotazioni registrate.
     * @return La lista delle prenotazioni.
     */
    public List<Prenotazione> getPrenotazioni() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca un'aula per codice (senza distinzione tra maiuscole e minuscole).
     * @param[in] codice Il codice dell'aula.
     * @return L'aula trovata, oppure un Optional vuoto.
     */
    public Optional<Aula> trovaAula(String codice) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca un docente per e-mail (senza distinzione tra maiuscole e minuscole).
     * @param[in] email L'e-mail del docente.
     * @return Il docente trovato, oppure un Optional vuoto.
     */
    public Optional<Docente> trovaDocente(String email) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Cerca una prenotazione per codice.
     * @param[in] codice Il codice della prenotazione.
     * @return La prenotazione trovata, oppure un Optional vuoto.
     */
    public Optional<Prenotazione> trovaPrenotazione(String codice) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Seleziona le prenotazioni che soddisfano un criterio.
     * @param[in] criterio Il criterio di selezione.
     * @return Le prenotazioni selezionate.
     * @see Criterio
     */
    public List<Prenotazione> selezionaPrenotazioni(Criterio<Prenotazione> criterio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiunge un'aula.
     * @param[in] aula L'aula da aggiungere.
     * @pre
     * Non esiste un'aula con lo stesso codice (vedi #trovaAula).
     * @post
     * L'aula e' presente in #getAule.
     */
    public void aggiungiAula(Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Rimuove un'aula dalle anagrafiche attive.
     * @param[in] aula L'aula da rimuovere.
     * @post
     * L'aula non e' piu' presente in #getAule; le prenotazioni gia'
     * registrate mantengono il riferimento all'aula.
     */
    public void rimuoviAula(Aula aula) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiunge un docente.
     * @param[in] docente Il docente da aggiungere.
     * @pre
     * Non esiste un docente con la stessa e-mail (vedi #trovaDocente).
     * @post
     * Il docente e' presente in #getDocenti.
     */
    public void aggiungiDocente(Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Rimuove un docente dalle anagrafiche attive.
     * @param[in] docente Il docente da rimuovere.
     * @post
     * Il docente non e' piu' presente in #getDocenti; le prenotazioni
     * gia' registrate mantengono il riferimento al docente.
     */
    public void rimuoviDocente(Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiunge una prenotazione.
     * @param[in] prenotazione La prenotazione da aggiungere.
     * @post
     * La prenotazione e' presente in #getPrenotazioni.
     */
    public void aggiungiPrenotazione(Prenotazione prenotazione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Rimuove una prenotazione.
     * @param[in] prenotazione La prenotazione da rimuovere.
     * @post
     * La prenotazione non e' piu' presente in #getPrenotazioni.
     */
    public void rimuoviPrenotazione(Prenotazione prenotazione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Rimuove le prenotazioni future che soddisfano un criterio.
     * @param[in] criterio Il criterio di selezione.
     * @param[in] adesso Istante di riferimento per stabilire se una
     *                   prenotazione e' futura.
     * @return Le prenotazioni rimosse (usate per le notifiche).
     * @post
     * Le prenotazioni passate restano nello storico.
     */
    public List<Prenotazione> rimuoviPrenotazioniFuture(Criterio<Prenotazione> criterio,
                                                       LocalDateTime adesso) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Genera un nuovo codice univoco di prenotazione.
     * @return Il nuovo codice.
     * @post
     * Il contatore delle prenotazioni e' incrementato.
     */
    public String generaCodicePrenotazione() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Genera un nuovo codice univoco di serie ricorrente.
     * @return Il nuovo codice.
     * @post
     * Il contatore delle serie e' incrementato.
     */
    public String generaCodiceSerie() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Verifica la coerenza dei riferimenti tra le entita' (FI6.2a).
     *
     * Ogni prenotazione futura deve riferire un'aula e un docente attivi.
     *
     * @param[in] adesso Istante di riferimento.
     * @return true se i riferimenti sono coerenti.
     */
    public boolean isCoerente(LocalDateTime adesso) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Crea una copia dell'archivio, usata per il ripristino
     *        (rollback) in caso di errore di salvataggio.
     * @return Una copia indipendente dell'archivio.
     */
    public Archivio copia() {
        throw new UnsupportedOperationException("Da implementare");
    }
}
