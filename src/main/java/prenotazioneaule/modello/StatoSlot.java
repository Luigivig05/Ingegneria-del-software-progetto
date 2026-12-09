/**
 * @file StatoSlot.java
 * @brief Definizione dell'enumerazione StatoSlot.
 *
 * Elenca i possibili stati di disponibilita' o impedimento di uno slot orario all'interno del Diario Settimanale per una determinata aula e un eventuale docente selezionato.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.modello;

/**
 * @brief Stato di uno slot orario nel Diario Settimanale (IU2.2a, IU4.3, FI3.1e, FI3.2c, FI3.2d, FI3.4a, FI3.4b).
 *
 * Rappresenta le quattro condizioni mutuamente esclusive in cui puo' trovarsi ciascun intervallo orario della griglia settimanale, determinando sia la resa cromatica nell'interfaccia utente sia la possibilita' di avviare direttamente una nuova prenotazione.
 *
 * @see DiarioSettimanale
 */
public enum StatoSlot {
    
    /**
     * @brief Lo slot e' disponibile e prenotabile (sia l'aula sia l'eventuale docente selezionato sono liberi in un giorno didattico futuro).
     */
    LIBERO,
    
    /**
     * @brief L'aula risulta gia' occupata da un'altra prenotazione nello slot orario considerato.
     */
    AULA_OCCUPATA,
    
    /**
     * @brief Il docente selezionato risulta gia' impegnato in un'altra prenotazione nello stesso slot orario (mentre l'aula e' libera).
     */
    DOCENTE_IMPEGNATO,
    
    /**
     * @brief Lo slot non e' prenotabile perche' ricade in un giorno non didattico (domenica o chiusura accademica) oppure in un intervallo temporale gia' trascorso.
     */
    NON_PRENOTABILE
}
