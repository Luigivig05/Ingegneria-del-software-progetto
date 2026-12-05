/**
 * @file RegistroEmail.java
 * @brief Definizione della classe RegistroEmail.
 *
 * Implementa il recapito simulato delle notifiche e-mail tramite scrittura
 * in coda su un file di log testuale locale.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.notifiche;

import java.nio.file.Path;
import java.util.List;

/**
 * @brief Gestore del recapito simulato delle e-mail su file di log locale (IS2.1, NF2, NF13, UC17).
 *
 * Riceve i messaggi gia' predisposti dalla logica applicativa e li accoda
 * al file di log indicato, registrando per ciascuno data, ora, destinatario,
 * oggetto e corpo. Isola il meccanismo di recapito dal resto del sistema,
 * permettendo in futuro di sostituirlo con un invio reale via server SMTP.
 *
 * @invariant `percorsoLog != null`
 *
 * @see Email
 * @see GestoreNotifiche
 * @see ErroreRegistrazioneEmailException
 */
public class RegistroEmail {
    private Path percorsoLog; ///< Percorso del file di log locale su cui accodare le notifiche.

   /**
     * @brief Costruttore. Crea un nuovo registro e-mail associato al percorso di log specificato.
     *
     * @pre `percorsoLog != null`
     * @post L'istanza e' inizializzata e pronta a scrivere le notifiche nel file indicato.
     *
     * @param[in] percorsoLog Percorso del file di log locale su cui accodare le e-mail.
     *
     * @see registraTutte(List)
     */
    public RegistroEmail(Path percorsoLog) {
        this.percorsoLog = percorsoLog;
    }

    /**
     * @brief Registra sul file di log tutte le e-mail indicate.
     *
     * Per ciascun messaggio nella lista accoda al file di log data, ora,
     * destinatario, oggetto e corpo. Se la scrittura non va a buon fine
     * solleva ErroreRegistrazioneEmailException.
     *
     * @pre `email != null`
     * @post Se non vengono sollevate eccezioni, tutte le e-mail della lista sono accodate al file di log.
     *
     * @param[in] email Lista dei messaggi di posta elettronica da registrare.
     * @throws ErroreRegistrazioneEmailException Se si verifica un errore di I/O durante la scrittura sul file di log.
     *
     * @see Email
     * @see ErroreRegistrazioneEmailException
     */
    public void registraTutte(List<Email> email) throws ErroreRegistrazioneEmailException {
        throw new UnsupportedOperationException("Da implementare");
    }
}
