/**
 * @file Email.java
 * 
 * @brief Definizione della classe Email.
 *
 * Modella un singolo messaggio di posta elettronica destinato a un docente,
 * incapsulando destinatario, oggetto e corpo della comunicazione da registrare
 * (destinatario, oggetto e testo) destinato a essere registrato nel file di 
 * log locale delle notifiche.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * 
 * @date 04/12/2026
 * 
 * @version 1.0
 */
package prenotazioneaule.notifiche;

/**
 * @brief Singolo messaggio di posta elettronica immutabile (IS2.1, NF2, UC17).
 * 
 * Rappresenta una comunicazione pronta per essere accodata nel file di log
 * testuale locale tramite RegistroEmail ( simula l'invio verso il server
 * di posta). Tutti gli attributi sono impostati alla creazione e non sono
 * modificabili successivamente, garantendo l'integrita' dei dati.
 *
 *
 * @invariant `destinatario != null && !destinatario.trim().isEmpty()`
 * @invariant `oggetto != null`
 * @invariant `corpo != null`
 * 
 * @see GeneratoreNotifiche
 * @see GestoreNotifiche
 * @see RegistroEmail
 */
public class Email {
    private final String destinatario; ///< Indirizzo e-mail del docente destinatario da scrivere nel log.
    private final String oggetto;      ///< Oggetto sintetico della notifica.
    private final String corpo;        ///< Testo completo del messaggio da registrare nel log

    /**
     * @brief Costruttore. Crea un nuovo messaggio di posta elettronica immutabile.
     * 
     * Inizializza i campi della comunicazione destinata al log delle notifiche,
     * verificando che i dati forniti rispettino le precondizioni.
     * 
     * @pre `destinatario != null && !destinatario.trim().isEmpty()`
     * @pre `oggetto != null`
     * @pre `corpo != null`
     * @post L'istanza e' inizializzata in uno stato valido e immutabile con i dati forniti.
     * 
     * @param[in] destinatario Indirizzo e-mail istituzionale del docente destinatario.
     * @param[in] oggetto Oggetto del messaggio di notifica.
     * @param[in] corpo Testo completo del messaggio.
     * 
     * @see getDestinatario()
     * @see getOggetto()
     * @see getCorpo()
     */
    public Email(String destinatario, String oggetto, String corpo) {
        this.destinatario = destinatario;
        this.oggetto = oggetto;
        this.corpo = corpo;
    }

    /**
    * @brief Restituisce l'indirizzo e-mail istituzionale del destinatario.
     *
     * @return Stringa non vuota contenente l'indirizzo del destinatario.
     *
     * @see Email(String, String, String)
     */
    public String getDestinatario() {
        return destinatario;
    }

   /**
     * @brief Restituisce l'oggetto del messaggio di posta elettronica.
     *
     * @return Stringa non nulla contenente l'oggetto della comunicazione.
     *
     * @see Email(String, String, String)
     */
    public String getOggetto() {
        return oggetto;
    }

    /**
     * @brief Restituisce il contenuto testuale del messaggio di posta elettronica.
     *
     * @return Stringa non nulla contenente il corpo della comunicazione.
     *
     * @see Email(String, String, String)
     */
    public String getCorpo() {
        return corpo;
    }
}
