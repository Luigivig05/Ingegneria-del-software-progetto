/**
 * @file ModificaArchivio.java
 * @brief Operazione di modifica dell'archivio eseguita con salvataggio
 *        automatico.
 *
 * Interfaccia del package logica che rappresenta una singola operazione
 * di modifica dell'Archivio. I servizi (ServizioAule, ServizioDocenti,
 * ServizioPrenotazioni) la implementano per ogni operazione che modifica
 * l'archivio e la passano a GestoreArchivio#esegui, che la applica, salva
 * l'archivio su file e ne ripristina lo stato in caso di errore.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 06/12/2026
 * @version 1.1
 */
package prenotazioneaule.logica;

import prenotazioneaule.modello.Archivio;

/**
 * @brief Operazione di modifica dell'archivio, eseguita da
 *        GestoreArchivio#esegui con salvataggio automatico e ripristino
 *        in caso di errore (UC19, FI6.1b, FI6.3a).
 *
 * Astrae qualsiasi operazione di scrittura sull'archivio, cosi' che
 * GestoreArchivio#esegui possa centralizzare in un unico punto la copia
 * di sicurezza, il salvataggio su file e il ripristino. Le sole
 * consultazioni, come quelle di ServizioDisponibilita, non passano da
 * questa interfaccia.
 *
 * Un'implementazione raccoglie in un unico passo i controlli che
 * dipendono dall'archivio e la modifica vera e propria: ad esempio il
 * controllo di univocita' del codice di un'aula e il suo inserimento
 * (FI1.1b), oppure la generazione del codice e la registrazione di una
 * prenotazione (FI3.5a). In questo modo l'archivio viene salvato su file
 * solo se la modifica e' andata a buon fine.
 *
 * Un'implementazione deve:
 * - modificare soltanto l'archivio ricevuto come parametro;
 * - segnalare il rifiuto dell'operazione sollevando
 *   OperazioneRifiutataException (o una sua sottoclasse).
 *
 * Un'implementazione non deve:
 * - salvare l'archivio su file, operazione svolta da
 *   GestoreArchivio#esegui dopo #applica;
 * - registrare notifiche e-mail, che il servizio genera solo dopo il
 *   salvataggio riuscito (UC17, precondizioni);
 * - invocare a sua volta GestoreArchivio#esegui.
 *
 * Il parametro di tipo `R` e' il tipo del risultato restituito al
 * servizio: ad esempio la prenotazione registrata o l'elenco delle
 * prenotazioni rimosse, usato poi per le notifiche.
 *
 * @see GestoreArchivio#esegui
 */
public interface ModificaArchivio<R> {
    /**
     * @brief Applica la modifica all'archivio.
     *
     * Invocato esclusivamente da GestoreArchivio#esegui, dopo aver creato
     * una copia di sicurezza dell'archivio.
     *
     * @pre `archivio != null` ed e' l'archivio corrente fornito da
     *      GestoreArchivio#esegui.
     * @post Se termina normalmente, l'archivio contiene la modifica
     *       completa.
     * @post Se solleva OperazioneRifiutataException, l'archivio puo'
     *       essere stato modificato solo in parte: GestoreArchivio#esegui
     *       ripristina la copia di sicurezza e propaga l'eccezione.
     *
     * @param[inout] archivio L'archivio in memoria da modificare: in
     *               ingresso contiene lo stato corrente, in uscita lo
     *               stato dopo la modifica.
     * @return Il risultato dell'operazione, utilizzato dal servizio per
     *         costruire l'esito e le eventuali notifiche.
     */
    R applica(Archivio archivio) throws OperazioneRifiutataException;
}