/**
 * @file Aula.java
 * @brief Definizione della classe Aula.
 * 
 * Modella l'entita' aula universitaria del dipartimento con i relativi dati anagrafici, le costanti per la validazione dei campi e il criterio di ordinamento alfabetico.
 * 
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import java.io.Serializable;
import java.util.Comparator;

/**
 * @brief Un'aula universitaria del dipartimento (ED1.1).
 *
 * Raccoglie i dati identificativi e logistici di un'aula (codice univoco, nome, edificio, piano e capienza) e mette a disposizione le costanti per la segnalazione degli errori di validazione e il comparatore per l'ordinamento alfabetico.
 *
 * @invariant Il codice identificativo dell'aula non e' nullo ne' vuoto e non cambia dopo la creazione.
 * @invariant La capienza dell'aula e' compresa tra 1 e 400.
 * @invariant Il piano dell'aula e' compreso tra -2 e 5 (0 = piano terra).
 *
 * @see ErroriValidazione
 * @see Archivio
 */
public class Aula implements Serializable {
    private static final long serialVersionUID = 1L;
    
    /**
     * @brief Identificativo del campo codice utilizzato nella validazione dei dati.
     *
     * @see ErroriValidazione
     */
    public static final String CAMPO_CODICE = "codice";
    
    /**
     * @brief Identificativo del campo nome utilizzato nella validazione dei dati.
     *
     * @see ErroriValidazione
     */
    public static final String CAMPO_NOME = "nome";
    
    /**
     * @brief Identificativo del campo edificio utilizzato nella validazione dei dati.
     *
     * @see ErroriValidazione
     */
    public static final String CAMPO_EDIFICIO = "edificio";
    
    /**
     * @brief Identificativo del campo piano utilizzato nella validazione dei dati.
     *
     * @see ErroriValidazione
     */
    public static final String CAMPO_PIANO = "piano";
    
    /**
     * @brief Identificativo del campo capienza utilizzato nella validazione dei dati.
     *
     * @see ErroriValidazione
     */
    public static final String CAMPO_CAPIENZA = "capienza";
    
    /**
     * @brief Comparatore per l'ordinamento alfabetico crescente delle aule in base al nome (senza distinzione tra maiuscole e minuscole).
     */
    public static final Comparator<Aula> ORDINE_PER_NOME = Comparator.comparing(Aula::getNome, String.CASE_INSENSITIVE_ORDER);
    
    private static final int PIANO_MINIMO = -2;     // due piani interrati (ED1.1)
    private static final int PIANO_MASSIMO = 5;     // 0 = piano terra (ED1.1)
    private static final int CAPIENZA_MINIMA = 1;   // la capienza deve essere maggiore di zero (FI1.1d)
    private static final int CAPIENZA_MASSIMA = 400; // limite superiore della capienza (ED1.1)

    private final String codice;
    private String nome;
    private String edificio;
    private int piano;
    private int capienza;

    /**
     * @brief Costruisce una nuova istanza di Aula con i dati anagrafici specificati.
     *
     * @pre I dati forniti sono formalmente validi secondo #verificaDati (campi testuali non nulli ne' vuoti con almeno una lettera o cifra, -2 <= piano <= 5 e 1 <= capienza <= 400).
     *
     * @post L'aula e' inizializzata con i valori passati come argomenti e soddisfa gli invarianti della classe.
     *
     * @param[in] codice Codice identificativo univoco dell'aula.
     * @param[in] nome Nome dell'aula.
     * @param[in] edificio Edificio in cui si trova l'aula.
     * @param[in] piano Piano in cui si trova l'aula (0 indica il piano terra).
     * @param[in] capienza Numero massimo di posti a sedere dell'aula.
     *
     * @see #verificaDati
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza) {
        this.codice = codice;
        this.nome = nome;
        this.edificio = edificio;
        this.piano = piano;
        this.capienza = capienza;
    }

    /**
     * @brief Verifica la validita' formale dei dati anagrafici di un'aula.
     *
     * Controlla l'obbligatorieta' dei campi testuali (codice, nome ed edificio non nulli ne' costituiti da soli spazi e che contengono almeno una lettera o una cifra), verifica che il piano sia compreso tra -2 e 5 e che la capienza sia compresa tra 1 e 400 (FI1.1a-FI1.1d, ED1.1).
     *
     * @post Lo stato del sistema rimane invariato (metodo statico privo di effetti collaterali).
     *
     * @param[in] codice Codice identificativo da validare.
     * @param[in] nome Nome dell'aula da validare.
     * @param[in] edificio Edificio dell'aula da validare.
     * @param[in] piano Numero del piano da validare.
     * @param[in] capienza Capienza in posti da validare.
     *
     * @return Un oggetto ErroriValidazione contenente gli eventuali errori rilevati associati ai rispettivi campi (risulta vuoto se tutti i dati sono validi).
     *
     * @see ErroriValidazione
     */
    public static ErroriValidazione verificaDati(String codice, String nome, String edificio, int piano, int capienza) {
        ErroriValidazione errori = new ErroriValidazione();
        // I controlli seguono l'ordine dei campi nel modulo, cosi' i messaggi compaiono nello stesso ordine.
        if (isTestoVuoto(codice)) {
            errori.aggiungi(CAMPO_CODICE, "Il codice identificativo e' obbligatorio.");
        } else if (!contieneLetteraOCifra(codice)) {
            errori.aggiungi(CAMPO_CODICE, "Il codice identificativo deve contenere almeno una lettera o una cifra.");
        }
        if (isTestoVuoto(nome)) {
            errori.aggiungi(CAMPO_NOME, "Il nome dell'aula e' obbligatorio.");
        } else if (!contieneLetteraOCifra(nome)) {
            errori.aggiungi(CAMPO_NOME, "Il nome dell'aula deve contenere almeno una lettera o una cifra.");
        }
        if (isTestoVuoto(edificio)) {
            errori.aggiungi(CAMPO_EDIFICIO, "L'edificio e' obbligatorio.");
        } else if (!contieneLetteraOCifra(edificio)) {
            errori.aggiungi(CAMPO_EDIFICIO, "L'edificio deve contenere almeno una lettera o una cifra.");
        }
        if (piano < PIANO_MINIMO || piano > PIANO_MASSIMO) {
            errori.aggiungi(CAMPO_PIANO, "Il piano deve essere un numero intero compreso tra "
                    + PIANO_MINIMO + " e " + PIANO_MASSIMO + ".");
        }
        if (capienza < CAPIENZA_MINIMA || capienza > CAPIENZA_MASSIMA) {
            errori.aggiungi(CAMPO_CAPIENZA, "La capienza deve essere un numero intero compreso tra "
                    + CAPIENZA_MINIMA + " e " + CAPIENZA_MASSIMA + ".");
        }
        // L'unicita' del codice non si controlla qui: richiede l'archivio, quindi spetta al livello logica (FI1.1b).
        return errori;
    }

    private static boolean isTestoVuoto(String testo) {
        // Un campo composto da soli spazi conta come non compilato.
        return testo == null || testo.trim().isEmpty();
    }
    
    private static boolean contieneLetteraOCifra(String testo) {
        // Un testo fatto solo di punteggiatura o simboli (es. ".", "---") non identifica nulla.
        // Si cerca almeno un carattere alfanumerico, cosi' restano validi trattini, spazi e lettere accentate.
        for (int i = 0; i < testo.length(); i++) {
            if (Character.isLetterOrDigit(testo.charAt(i))) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * @brief Verifica se l'aula possiede il codice identificativo indicato (senza distinzione tra maiuscole e minuscole).
     *
     * @post Lo stato dell'aula rimane invariato.
     *
     * @param[in] altroCodice Il codice identificativo da confrontare con quello dell'aula.
     *
     * @return true se altroCodice non e' nullo e coincide con il codice dell'aula ignorando maiuscole e minuscole, false altrimenti.
     *
     * @see #getCodice
     */
    public boolean haCodice(String altroCodice) {
        // equalsIgnoreCase: il codice e' univoco senza distinzione tra maiuscole e minuscole (FI1.1b, ED1.1).
        return altroCodice != null && codice.equalsIgnoreCase(altroCodice);
    }

    /**
     * @brief Restituisce il codice identificativo univoco dell'aula.
     *
     * @post Lo stato dell'aula rimane invariato.
     *
     * @return Il codice identificativo dell'aula.
     */
    public String getCodice() {
        return codice;
    }

    /**
     * @brief Restituisce il nome dell'aula.
     *
     * @post Lo stato dell'aula rimane invariato.
     *
     * @return Il nome dell'aula.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula.
     *
     * @post Lo stato dell'aula rimane invariato.
     *
     * @return Il nome o identificativo dell'edificio.
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Restituisce il piano in cui si trova l'aula.
     *
     * @post Lo stato dell'aula rimane invariato.
     *
     * @return Il numero del piano (0 indica il piano terra).
     */
    public int getPiano() {
        return piano;
    }

    /**
     * @brief Restituisce la capienza massima dell'aula.
     *
     * @post Lo stato dell'aula rimane invariato.
     *
     * @return Il numero massimo di posti a sedere (sempre > 0).
     */
    public int getCapienza() {
        return capienza;
    }

    /**
     * @brief Aggiorna i dati anagrafici modificabili dell'aula.
     *
     * @pre I nuovi dati forniti sono formalmente validi secondo #verificaDati (campi testuali non nulli ne' vuoti con almeno una lettera o cifra, -2 <= piano <= 5 e 1 <= capienza <= 400).
     *
     * @post Il codice identificativo dell'aula (#getCodice) resta invariato, mentre nome, edificio, piano e capienza sono aggiornati ai nuovi valori e soddisfano gli invarianti della classe.
     *
     * @param[in] nome Nuovo nome dell'aula.
     * @param[in] edificio Nuovo edificio in cui si trova l'aula.
     * @param[in] piano Nuovo numero del piano (0 indica il piano terra).
     * @param[in] capienza Nuova capienza massima in posti a sedere.
     *
     * @see #verificaDati
     * @see #getCodice
     */
    public void aggiornaDati(String nome, String edificio, int piano, int capienza) {
        // Il codice non viene toccato: e' l'identificativo dell'aula e resta invariato (FI1.2a).
        this.nome = nome;
        this.edificio = edificio;
        this.piano = piano;
        this.capienza = capienza;
    }
}
