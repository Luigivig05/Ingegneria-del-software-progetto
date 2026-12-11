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

import java.io.IOException;                 // Eccezione di Java catturata in caso di errori di scrittura su disco
import java.nio.charset.StandardCharsets;   // Codifica UTF-8 per conservare correttamente tutti i caratteri nel log
import java.nio.file.Files;                 // Crea le cartelle mancanti e apre il writer sul file di log
import java.nio.file.Path;                  // Rappresenta il percorso del file di log locale
import java.nio.file.StandardOpenOption;    // Opzioni CREATE e APPEND per creare il file e scrivere in coda
import java.time.LocalDateTime;             // Fornisce data e ora correnti da registrare accanto a ogni e-mail
import java.time.format.DateTimeFormatter;  // Formatta data e ora in formato leggibile (dd/MM/yyyy HH:mm:ss)
import java.util.List;                      // Lista dei messaggi Email da registrare nel log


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
    
    // Formato italiano per data e ora di registrazione della singola notifica nel log
    private static final DateTimeFormatter FORMATO_DATA_ORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    
    private Path percorsoLog; 

   /**
     * @brief Costruttore. Crea un nuovo registro e-mail associato al percorso di log specificato.
     *
     * @pre `percorsoLog != null`
     * @post L'istanza e' inizializzata e pronta a scrivere le notifiche nel file indicato.
     *
     * @param[in] percorsoLog Percorso del file di log locale su cui accodare le e-mail.
     *
     * @see #registraTutte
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
        
// Se non ci sono messaggi da inviare non occorre aprire o modificare il file di log
        if (email.isEmpty()) {
            return;
        }

        // 1. Costruiamo tutto il testo delle notifiche in memoria tramite StringBuffer
        StringBuffer buffer = new StringBuffer();
        String dataOra = LocalDateTime.now().format(FORMATO_DATA_ORA);
        String aCapo = System.lineSeparator();

        for (Email messaggio : email) {
            buffer.append("Data e ora: ").append(dataOra).append(aCapo);
            buffer.append("Destinatario: ").append(messaggio.getDestinatario()).append(aCapo);
            buffer.append("Oggetto: ").append(messaggio.getOggetto()).append(aCapo);
            buffer.append("Corpo:").append(aCapo);
            buffer.append(messaggio.getCorpo()).append(aCapo);
            buffer.append("----------------------------------------").append(aCapo);
        }

        // 2. Scriviamo il contenuto del StringBuffer sul file di log su disco
        try {
            Path cartellaPadre = percorsoLog.getParent();
            if (cartellaPadre != null) {
                Files.createDirectories(cartellaPadre);
            }

            Files.write(
                    percorsoLog,
                    buffer.toString().getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            throw new ErroreRegistrazioneEmailException(
                    "Impossibile registrare le notifiche e-mail nel file di log locale.");
        }
    }
}
