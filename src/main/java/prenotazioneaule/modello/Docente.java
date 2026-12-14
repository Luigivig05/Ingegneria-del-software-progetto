/**
 * @file Docente.java
 * @brief Definizione della classe Docente.
 *
 * Modella l'entita' docente titolare di attivita' didattiche con i relativi dati anagrafici, le costanti per la validazione dell'e-mail istituzionale e dei campi e il criterio di ordinamento alfabetico.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

import java.io.Serializable;
import java.util.Comparator;

/**
 * @brief Un docente titolare di attivita' didattiche (ED2.1).
 *
 * Raccoglie i dati identificativi e anagrafici di un docente (e-mail istituzionale univoca, nome e cognome) e mette a disposizione le costanti per la validazione dei campi e il comparatore per l'ordinamento alfabetico.
 *
 * @invariant L'e-mail istituzionale del docente non e' nulla, rispetta il dominio istituzionale unisa.it e non cambia dopo la registrazione.
 * @invariant Il nome e il cognome del docente non sono nulli ne' costituiti da soli spazi e contenenti almeno una lettera.
 *
 * @see ErroriValidazione
 * @see Archivio
 */
public class Docente implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * @brief Dominio obbligatorio dell'e-mail istituzionale dei docenti (unisa.it).
     */
    public static final String DOMINIO_ISTITUZIONALE = "unisa.it";
    
    /**
     * @brief Identificativo del campo e-mail utilizzato nella validazione dei dati.
     *
     * @see ErroriValidazione
     */
    public static final String CAMPO_EMAIL = "email";
    
    /**
     * @brief Identificativo del campo nome utilizzato nella validazione dei dati.
     *
     * @see ErroriValidazione
     */
    public static final String CAMPO_NOME = "nome";
    
    /**
     * @brief Identificativo del campo cognome utilizzato nella validazione dei dati.
     *
     * @see ErroriValidazione
     */
    public static final String CAMPO_COGNOME = "cognome";
    
    /**
     * @brief Comparatore per l'ordinamento alfabetico crescente dei docenti per cognome e, a parita' di cognome, per nome (senza distinzione tra maiuscole e minuscole).
     */
    public static final Comparator<Docente> ORDINE_COGNOME_NOME = Comparator.comparing(Docente::getCognome, String.CASE_INSENSITIVE_ORDER).thenComparing(Docente::getNome, String.CASE_INSENSITIVE_ORDER);

    private final String email;
    private String nome;
    private String cognome;

    /**
     * @brief Costruisce una nuova istanza di Docente con i dati anagrafici specificati.
     *
     * @pre I dati forniti sono formalmente validi secondo #verificaDati (e-mail istituzionale valida, nome e cognome non nulli ne' costituiti da soli spazi e contenenti almeno una lettera).
     *
     * @post Il docente e' inizializzato con i valori passati come argomenti e soddisfa gli invarianti della classe.
     *
     * @param[in] email E-mail istituzionale univoca del docente.
     * @param[in] nome Nome del docente.
     * @param[in] cognome Cognome del docente.
     *
     * @see #verificaDati
     */
    public Docente(String email, String nome, String cognome) {
        this.email = email;
        this.nome = nome;
        this.cognome = cognome;
    }

    /**
     * @brief Verifica la validita' formale dei dati anagrafici di un docente.
     *
     * Controlla l'obbligatorieta' e il formato istituzionale dell'indirizzo e-mail tramite #isEmailValida e verifica che nome e cognome non siano nulli ne' costituiti da soli spazi e contenenti almeno una lettera (FI2.1a-FI2.1c).
     *
     * @post Lo stato del sistema rimane invariato (metodo statico privo di effetti collaterali).
     *
     * @param[in] email Indirizzo e-mail istituzionale da validare.
     * @param[in] nome Nome del docente da validare.
     * @param[in] cognome Cognome del docente da validare.
     *
     * @return Un oggetto ErroriValidazione contenente gli eventuali errori rilevati associati ai rispettivi campi (risulta vuoto se tutti i dati sono validi).
     *
     * @see #isEmailValida
     * @see ErroriValidazione
     */
    public static ErroriValidazione verificaDati(String email, String nome, String cognome) {
        ErroriValidazione errori = new ErroriValidazione();
        // Ordine dei controlli = ordine dei campi nel modulo (e-mail, nome, cognome).
        // Per l'e-mail si distingue il campo vuoto dal formato errato, cosi' il messaggio dice cosa correggere.
        if (isTestoVuoto(email)) {
            errori.aggiungi(CAMPO_EMAIL, "L'e-mail istituzionale e' obbligatoria.");
        } else if (!isEmailValida(email)) {
            errori.aggiungi(CAMPO_EMAIL, "L'e-mail deve essere nel formato nome@" + DOMINIO_ISTITUZIONALE + ".");
        }
        if (isTestoVuoto(nome)) {
            errori.aggiungi(CAMPO_NOME, "Il nome e' obbligatorio.");
        } else if (!contieneLettera(nome)) {
            errori.aggiungi(CAMPO_NOME, "Il nome deve contenere almeno una lettera.");
        }
        if (isTestoVuoto(cognome)) {
            errori.aggiungi(CAMPO_COGNOME, "Il cognome e' obbligatorio.");
        } else if (!contieneLettera(cognome)) {
            errori.aggiungi(CAMPO_COGNOME, "Il cognome deve contenere almeno una lettera.");
        }
        // L'unicita' dell'e-mail non si controlla qui: richiede l'archivio, quindi spetta al livello logica (FI2.1b).
        return errori;
    }
    
    private static boolean isTestoVuoto(String testo) {
        // Un campo composto da soli spazi conta come non compilato.
        return testo == null || testo.trim().isEmpty();
    }
    
    private static boolean contieneLettera(String testo) {
        // Nome e cognome fatti solo di punteggiatura o simboli (es. ".", "--") non sono validi.
        // Basta una lettera: restano ammessi apostrofi, trattini, spazi e accenti (D'Amico, De Luca, Niccolo').
        for (int i = 0; i < testo.length(); i++) {
            if (Character.isLetter(testo.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    /**
     * @brief Verifica che un indirizzo e-mail sia formalmente valido e appartenga al dominio istituzionale.
     *
     * Controlla che l'indirizzo non sia nullo, non contenga spazi, contenga un solo carattere "@", presenti una parte locale (prima della "@") che contiene almeno una lettera e che il dominio coincida esattamente con #DOMINIO_ISTITUZIONALE (senza distinzione tra maiuscole e minuscole).
     *
     * @post Lo stato del sistema rimane invariato (metodo statico privo di effetti collaterali).
     *
     * @param[in] email L'indirizzo e-mail da sottoporre a verifica.
     *
     * @return true se l'indirizzo e' ben formato e appartiene al dominio istituzionale, false altrimenti.
     *
     * @see #DOMINIO_ISTITUZIONALE
     */
    public static boolean isEmailValida(String email) {
        if (email == null) {
            return false;
        }
        int chiocciola = email.indexOf('@');
        // Una sola chiocciola: indexOf e lastIndexOf coincidono solo se ce n'e' esattamente una.
        boolean unaSolaChiocciola = chiocciola >= 0 && chiocciola == email.lastIndexOf('@');
        if (!unaSolaChiocciola || email.contains(" ")) {
            return false;
        }
        String parteLocale = email.substring(0, chiocciola);
        String dominio = email.substring(chiocciola + 1);
        // La parte prima della "@" deve contenere almeno una lettera: "mario1@unisa.it" si', "1@unisa.it" o "...@unisa.it" no.
        // Il dominio deve essere esattamente unisa.it: sottodomini come studenti.unisa.it non sono ammessi.
        return contieneLettera(parteLocale) && dominio.equalsIgnoreCase(DOMINIO_ISTITUZIONALE);
    }

    /**
     * @brief Verifica se il docente possiede l'indirizzo e-mail indicato (senza distinzione tra maiuscole e minuscole).
     *
     * @post Lo stato del docente rimane invariato.
     *
     * @param[in] altraEmail L'indirizzo e-mail da confrontare con quello del docente.
     *
     * @return true se altraEmail non e' nullo e coincide con l'e-mail del docente ignorando maiuscole e minuscole, false altrimenti.
     *
     * @see #getEmail
     */
    public boolean haEmail(String altraEmail) {
        // equalsIgnoreCase: l'e-mail e' univoca senza distinzione tra maiuscole e minuscole (FI2.1b, ED2.1).
        return altraEmail != null && email.equalsIgnoreCase(altraEmail);
    }

    /**
     * @brief Restituisce l'indirizzo e-mail istituzionale del docente.
     *
     * @post Lo stato del docente rimane invariato.
     *
     * @return L'indirizzo e-mail istituzionale del docente.
     */
    public String getEmail() {
        return email;
    }

    /**
     * @brief Restituisce il nome del docente.
     *
     * @post Lo stato del docente rimane invariato.
     *
     * @return Il nome del docente.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce il cognome del docente.
     *
     * @post Lo stato del docente rimane invariato.
     *
     * @return Il cognome del docente.
     */
    public String getCognome() {
        return cognome;
    }

    /**
     * @brief Aggiorna i dati anagrafici modificabili del docente.
     *
     * @pre I nuovi dati forniti sono formalmente validi secondo #verificaDati (nome e cognome non nulli ne' costituiti da soli spazi e contenenti almeno una lettera).
     *
     * @post L'indirizzo e-mail istituzionale del docente (#getEmail) resta invariato, mentre nome e cognome sono aggiornati ai nuovi valori e soddisfano gli invarianti della classe.
     *
     * @param[in] nome Nuovo nome del docente.
     * @param[in] cognome Nuovo cognome del docente.
     *
     * @see #verificaDati
     * @see #getEmail
     */
    public void aggiornaDati(String nome, String cognome) {
        // L'e-mail non viene toccata: e' l'identificativo del docente e resta invariata (FI2.2).
        this.nome = nome;
        this.cognome = cognome;
    }
}
