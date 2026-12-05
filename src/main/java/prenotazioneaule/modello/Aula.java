/**
 * @file Aula.java
 * @brief Entita' Aula.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import java.io.Serializable;
import java.util.Comparator;

/**
 * @brief Un'aula universitaria del dipartimento (ED1.1).
 * @invariant
 * Il codice identificativo non cambia dopo la creazione.
 * @invariant
 * La capienza e' strettamente positiva.
 */
public class Aula implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * @brief Identificativo del campo codice (per ErroriValidazione).
     */
    public static final String CAMPO_CODICE = "codice";
    /**
     * @brief Identificativo del campo nome.
     */
    public static final String CAMPO_NOME = "nome";
    /**
     * @brief Identificativo del campo edificio.
     */
    public static final String CAMPO_EDIFICIO = "edificio";
    /**
     * @brief Identificativo del campo piano.
     */
    public static final String CAMPO_PIANO = "piano";
    /**
     * @brief Identificativo del campo capienza.
     */
    public static final String CAMPO_CAPIENZA = "capienza";
    /**
     * @brief Ordinamento alfabetico per nome.
     */
    public static final Comparator<Aula> ORDINE_PER_NOME =
            Comparator.comparing(Aula::getNome, String.CASE_INSENSITIVE_ORDER);

    private final String codice;
    private String nome;
    private String edificio;
    private int piano;
    private int capienza;

    /**
     * @brief Costruttore.
     * @param[in] codice Codice identificativo univoco.
     * @param[in] nome Nome dell'aula.
     * @param[in] edificio Edificio in cui si trova.
     * @param[in] piano Piano.
     * @param[in] capienza Numero di posti.
     * @pre
     * I dati sono validi (vedi #verificaDati).
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza) {
        this.codice = codice;
        this.nome = nome;
        this.edificio = edificio;
        this.piano = piano;
        this.capienza = capienza;
    }

    /**
     * @brief Verifica la validita' formale dei dati di un'aula.
     *
     * Controlla l'obbligatorieta' dei campi e che la capienza sia
     * strettamente positiva (FI1.1a-FI1.1d).
     *
     * @param[in] codice Codice identificativo.
     * @param[in] nome Nome.
     * @param[in] edificio Edificio.
     * @param[in] piano Piano.
     * @param[in] capienza Capienza.
     * @return Gli errori rilevati (vuoto se i dati sono validi).
     */
    public static ErroriValidazione verificaDati(String codice, String nome, String edificio,
                                                 int piano, int capienza) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Verifica se l'aula ha il codice indicato.
     *
     * Il confronto non distingue maiuscole e minuscole.
     *
     * @param[in] altroCodice Il codice da confrontare.
     * @return true se i codici coincidono.
     */
    public boolean haCodice(String altroCodice) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il codice identificativo.
     * @return Il codice.
     */
    public String getCodice() {
        return codice;
    }

    /**
     * @brief Restituisce il nome.
     * @return Il nome.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce l'edificio.
     * @return L'edificio.
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Restituisce il piano.
     * @return Il piano.
     */
    public int getPiano() {
        return piano;
    }

    /**
     * @brief Restituisce la capienza.
     * @return Il numero di posti.
     */
    public int getCapienza() {
        return capienza;
    }

    /**
     * @brief Aggiorna i dati modificabili dell'aula.
     * @param[in] nome Nuovo nome.
     * @param[in] edificio Nuovo edificio.
     * @param[in] piano Nuovo piano.
     * @param[in] capienza Nuova capienza.
     * @pre
     * I dati sono validi (vedi #verificaDati).
     * @post
     * Il codice identificativo resta invariato.
     */
    public void aggiornaDati(String nome, String edificio, int piano, int capienza) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
