/**
 * @file OperazioneRifiutataException.java
 * @brief Eccezione che segnala il rifiuto di un'operazione da parte
 *        della logica applicativa.
 *
 * E' la radice della gerarchia delle eccezioni applicative del package
 * logica, specializzata da ValidazioneException (dati non validi) e da
 * ConflittiException (sovrapposizioni con prenotazioni esistenti).
 * Viene sollevata dai servizi (ServizioAule, ServizioDocenti,
 * ServizioPrenotazioni) e dalle implementazioni di ModificaArchivio,
 * propagata da GestoreArchivio#esegui e intercettata dall'interfaccia
 * grafica, che ne mostra il messaggio tramite GestoreMessaggi (IU3.6).
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 06/12/2026
 * @version 1.1
 */
package prenotazioneaule.logica;

/**
 * @brief Segnala che un'operazione richiesta dall'utente viola un
 *        vincolo applicativo e quindi non viene eseguita.
 *
 * Esempi di rifiuto:
 * - codice di un'aula gia' presente nell'archivio (FI1.1b);
 * - e-mail di un docente gia' registrata (FI2.1b);
 * - cancellazione o modifica di una prenotazione gia' iniziata o
 *   passata (FI4.1b, FI7.1b);
 * - serie ricorrente non ammissibile: nessuna occorrenza generata nei
 *   giorni didattici, piu' di 30 occorrenze generate o conflitti oltre
 *   il 20% (vedi PianoSerie#isValido; UC13 flusso 9a, FI3.4c, FI3.4d,
 *   FI7.3a, FI7.3b);
 * - cancellazione delle occorrenze future di una serie che non ne ha,
 *   con il messaggio informativo "Nessuna prenotazione futura da
 *   cancellare per questa serie" (UC16 flusso 2a, IU3.8).
 *
 * Alcuni di questi casi sono gia' impediti dall'interfaccia grafica (ad
 * esempio, i comandi Modifica e Cancella sono disabilitati per le
 * prenotazioni gia' iniziate, IU4.1): la logica applicativa ripete
 * comunque il controllo, cosi' che il vincolo sia garantito
 * indipendentemente dall'interfaccia che la utilizza.
 *
 * Se l'eccezione viene sollevata durante GestoreArchivio#esegui,
 * l'archivio in memoria viene ripristinato e non viene inviata alcuna
 * e-mail: per il chiamante l'operazione non e' avvenuta.
 *
 * Il messaggio e' destinato all'utente: deve essere in italiano (NF10),
 * comprensibile e privo di dettagli tecnici come stack trace o nomi di
 * classi (NF14).
 *
 * @see ValidazioneException
 * @see ConflittiException
 */
public class OperazioneRifiutataException extends Exception {
    /**
     * @brief Crea l'eccezione con il motivo del rifiuto.
     *
     * Il messaggio viene mostrato all'utente cosi' com'e', come esito
     * dell'operazione non riuscita (IU3.6; vedi GestoreMessaggi).
     *
     * @pre `messaggio != null` e non vuoto.
     * @post `getMessage()` restituisce `messaggio`.
     *
     * @param[in] messaggio Motivo del rifiuto, comprensibile per l'utente
     *            (es. "Codice aula gia' presente").
     */
    public OperazioneRifiutataException(String messaggio) {
        super(messaggio);
    }
}