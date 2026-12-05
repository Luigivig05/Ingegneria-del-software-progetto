/**
 * @file RegistroEmail.java
 * @brief Recapito simulato delle e-mail su file di log.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.notifiche;

import java.nio.file.Path;
import java.util.List;

/**
 * @brief Recapita le notifiche e-mail in forma simulata, accodandole a
 *        un file di log testuale (IS2.1 simulato, IS2.2).
 */
public class RegistroEmail {
    private Path percorsoLog;

    /**
     * @brief Costruttore.
     * @param[in] percorsoLog Percorso del file di log.
     */
    public RegistroEmail(Path percorsoLog) {
        this.percorsoLog = percorsoLog;
    }

    /**
     * @brief Registra sul file di log tutte le e-mail indicate.
     *
     * Per ogni e-mail vengono registrati data, ora, destinatario,
     * oggetto e corpo. Se la scrittura sul file di log non va a buon
     * fine solleva ErroreRegistrazioneEmailException.
     *
     * @param[in] email Le e-mail da registrare.
     * @post
     * Le e-mail sono accodate al file di log.
     */
    public void registraTutte(List<Email> email) throws ErroreRegistrazioneEmailException {
        throw new UnsupportedOperationException("Da implementare");
    }
}
