/**
 * @file Docente.java
 * @brief Entita' Docente.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import java.io.Serializable;
import java.util.Comparator;

/**
 * @brief Un docente titolare di attivita' didattiche (ED2.1).
 * @invariant
 * L'e-mail istituzionale non cambia dopo la registrazione.
 */
public class Docente implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * @brief Dominio obbligatorio dell'e-mail istituzionale.
     */
    public static final String DOMINIO_ISTITUZIONALE = "unisa.it";
    /**
     * @brief Identificativo del campo e-mail (per ErroriValidazione).
     */
    public static final String CAMPO_EMAIL = "email";
    /**
     * @brief Identificativo del campo nome.
     */
    public static final String CAMPO_NOME = "nome";
    /**
     * @brief Identificativo del campo cognome.
     */
    public static final String CAMPO_COGNOME = "cognome";
    /**
     * @brief Ordinamento per cognome e poi per nome.
     */
    public static final Comparator<Docente> ORDINE_COGNOME_NOME =
            Comparator.comparing(Docente::getCognome, String.CASE_INSENSITIVE_ORDER)
                      .thenComparing(Docente::getNome, String.CASE_INSENSITIVE_ORDER);

    private final String email;
    private String nome;
    private String cognome;

    /**
     * @brief Costruttore.
     * @param[in] email E-mail istituzionale.
     * @param[in] nome Nome.
     * @param[in] cognome Cognome.
     * @pre
     * I dati sono validi (vedi #verificaDati).
     */
    public Docente(String email, String nome, String cognome) {
        this.email = email;
        this.nome = nome;
        this.cognome = cognome;
    }

    /**
     * @brief Verifica la validita' formale dei dati di un docente.
     * @param[in] email E-mail istituzionale.
     * @param[in] nome Nome.
     * @param[in] cognome Cognome.
     * @return Gli errori rilevati (vuoto se i dati sono validi).
     * @see isEmailValida()
     */
    public static ErroriValidazione verificaDati(String email, String nome, String cognome) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Verifica che un'e-mail appartenga al dominio istituzionale.
     * @param[in] email L'indirizzo da verificare.
     * @return true se l'indirizzo e' ben formato e termina con
     *         "@" + DOMINIO_ISTITUZIONALE.
     */
    public static boolean isEmailValida(String email) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Verifica se il docente ha l'e-mail indicata.
     *
     * Il confronto non distingue maiuscole e minuscole.
     *
     * @param[in] altraEmail L'e-mail da confrontare.
     * @return true se le e-mail coincidono.
     */
    public boolean haEmail(String altraEmail) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'e-mail istituzionale.
     * @return L'e-mail.
     */
    public String getEmail() {
        return email;
    }

    /**
     * @brief Restituisce il nome.
     * @return Il nome.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce il cognome.
     * @return Il cognome.
     */
    public String getCognome() {
        return cognome;
    }

    /**
     * @brief Aggiorna nome e cognome del docente.
     * @param[in] nome Nuovo nome.
     * @param[in] cognome Nuovo cognome.
     * @pre
     * I dati sono validi (vedi #verificaDati).
     * @post
     * L'e-mail resta invariata.
     */
    public void aggiornaDati(String nome, String cognome) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
