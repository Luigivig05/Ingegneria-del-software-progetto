/**
 * @file CriteriRicercaDocente.java
 * @brief Criteri di ricerca dei docenti.
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

/**
 * @brief Criterio di ricerca dei docenti per cognome ed e-mail
 *        (FI2.5a-FI2.5c).
 *
 * I criteri non impostati (null) non vengono applicati.
 */
public class CriteriRicercaDocente implements Criterio<Docente> {
    private String cognome;
    private String email;

    /**
     * @brief Costruttore.
     * @param[in] cognome Testo da cercare nel cognome, oppure null.
     * @param[in] email Testo da cercare nell'e-mail, oppure null.
     */
    public CriteriRicercaDocente(String cognome, String email) {
        this.cognome = cognome;
        this.email = email;
    }

    /**
     * @brief Verifica se un docente soddisfa tutti i criteri impostati.
     * @param[in] docente Il docente da verificare.
     * @return true se il docente soddisfa i criteri.
     */
    @Override
    public boolean soddisfattoDa(Docente docente) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
