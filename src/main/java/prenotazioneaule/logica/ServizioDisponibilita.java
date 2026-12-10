/**
 * @file ServizioDisponibilita.java
 * @brief Definizione della classe ServizioDisponibilita.
 * 
 * Modella la logica per verificare le date prenotabili, individuare le
 * aule libere in una determinata fascia oraria e generare i dati del Diario
 * Settimanale incrociando l'archivio delle prenotazioni con il calendario accademico.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 04/12/2026
 * @version 1.0
 */
package prenotazioneaule.logica;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import prenotazioneaule.modello.*;

/**
 * @brief Calcola le aule disponibili e prepara i dati del Diario
 *        Settimanale (FI3.1a-FI3.1e).
 *
 * Verifica se una data è selezionabile tramite CalendarioAccademico, ricerca
 * le aule libere e compatibili in GestoreArchivio e costruisce la griglia del
 * DiarioSettimanale evidenziando slot liberi, occupati, impegni del docente e
 * giorni non didattici.
 *
 * @see GestoreArchivio
 * @see CalendarioAccademico
 * @see CriteriDisponibilita
 * @see DiarioSettimanale
 * @see Aula
 * @see Docente
 * @see Prenotazione
 */
public class ServizioDisponibilita {
    // Collaboratori ricevuti dal costruttore: archivio (consultato in sola lettura) e calendario.
    private GestoreArchivio gestoreArchivio;
    private CalendarioAccademico calendario;

    /**
     * @brief Costruttore della classe ServizioDisponibilita.
     *
     * Inizializza il servizio collegandolo al gestore dell'archivio per
     * consultare aule e prenotazioni e al calendario accademico per verificare
     * i giorni didattici.
     *
     * @param[in] gestoreArchivio Gestore dell'archivio dati.
     * @param[in] calendario Calendario accademico di riferimento.
     * @pre `gestoreArchivio != null && calendario != null`.
     * @post L'istanza è pronta all'uso con archivio e calendario configurati.
     */
    public ServizioDisponibilita(GestoreArchivio gestoreArchivio, CalendarioAccademico calendario) {
        this.gestoreArchivio = gestoreArchivio;
        this.calendario = calendario;
    }

    /**
     * @brief Indica se una data può essere selezionata per una prenotazione.
     *
     * Controlla che la data indicata non sia antecedente al giorno corrente e
     * che non ricada in una festività o chiusura prevista da CalendarioAccademico.
     *
     * La data odierna e' selezionabile se e' un giorno didattico: gli slot
     * gia' trascorsi della giornata sono gestiti dal Diario Settimanale.
     *
     * @param[in] data Data da verificare.
     * @return `true` se la data non è passata e corrisponde a un giorno didattico,
     *         `false` altrimenti.
     * @pre `data != null`.
     * @post Lo stato dell'archivio e del calendario resta invariato.
     */
    public boolean isDataSelezionabile(LocalDate data) {
        // Le date passate e i giorni festivi o di sospensione non sono prenotabili (IU4.2, FI3.2d).
        return !data.isBefore(LocalDate.now()) && !calendario.isNonDidattico(data);
    }

    /**
     * @brief Cerca le aule libere nella fascia oraria indicata.
     *
     * Interroga GestoreArchivio per individuare le aule attive che soddisfano
     * capienza e dotazioni richieste, risultano libere nell'intervallo specificato
     * e non presentano sovrapposizioni con altri impegni del docente.
     *
     * @param[in] criteri Criteri di ricerca delle disponibilità.
     * @return Lista delle aule libere compatibili, in cui il docente non risulta
     *         impegnato nella stessa fascia oraria.
     * @pre `criteri != null` e i criteri sono validi (vedi CriteriDisponibilita#verifica).
     * @post Lo stato dell'archivio resta invariato.
     * @post La lista e' nuova (modificabile dal chiamante) e ordinata
     *       alfabeticamente per nome (Aula#ORDINE_PER_NOME), come gli altri
     *       elenchi di aule (FI1.4).
     *
     * Regole applicate (FI3.1b):
     * - sono considerate solo le aule attive (Archivio#getAule);
     * - se la capienza minima e' specificata, sono escluse le aule con
     *   capienza inferiore (il valore uguale e' ammesso);
     * - il controllo di disponibilita' si applica solo se sono specificati
     *   data e orari: un'aula e' esclusa se in quella fascia ha una
     *   prenotazione che si sovrappone; se nella fascia il docente e' gia'
     *   impegnato (in qualunque aula) la lista e' vuota, perche' nessuna
     *   aula e' utilizzabile. Le fasce consecutive sono ammesse
     *   (FasciaOraria#siSovrapponeA);
     * - se e' specificata solo la data, senza orari, non si applica alcun
     *   filtro di disponibilita': la data serve a scegliere la settimana del
     *   Diario Settimanale (FI3.1d).
     * Le "dotazioni" citate sopra non sono un attributo di Aula (ED1.1),
     * quindi non vengono filtrate.
     */
    public List<Aula> cercaAuleDisponibili(CriteriDisponibilita criteri) {
        Archivio archivio = gestoreArchivio.getArchivio();

        // La disponibilita' si verifica solo se la fascia e' completa (data e orari).
        FasciaOraria fascia = null;
        if (criteri.getData() != null && criteri.getOraInizio() != null && criteri.getOraFine() != null) {
            fascia = new FasciaOraria(criteri.getData(), criteri.getOraInizio(), criteri.getOraFine());
            // Docente gia' impegnato nella fascia: nessuna aula e' utilizzabile (FI3.4b).
            if (isDocenteImpegnato(archivio, criteri.getDocente(), fascia)) {
                return new ArrayList<>();
            }
        }

        List<Aula> disponibili = new ArrayList<>();
        for (Aula aula : archivio.getAule()) {
            // Capienza minima facoltativa: il valore uguale e' ammesso (FI1.5c).
            if (criteri.getCapienzaMinima() != null && aula.getCapienza() < criteri.getCapienzaMinima()) {
                continue;
            }
            if (fascia != null && isAulaOccupata(archivio, aula, fascia)) {
                continue;
            }
            disponibili.add(aula);
        }
        // Stesso ordinamento degli altri elenchi di aule (FI1.4).
        Collections.sort(disponibili, Aula.ORDINE_PER_NOME);
        return disponibili;
    }

    /**
     * @brief Costruisce il Diario Settimanale di un'aula.
     *
     * Elabora la settimana contenente `data` incrociando le prenotazioni
     * registrate in GestoreArchivio e i giorni non didattici di
     * CalendarioAccademico, ignorando le eventuali prenotazioni passate in `escluse`.
     *
     * @param[in] aula Aula di cui generare il diario settimanale.
     * @param[in] docente Docente di cui segnalare eventuali impegni concomitanti
     *                    (può essere `null` in sola consultazione).
     * @param[in] data Data appartenente alla settimana da visualizzare.
     * @param[in] escluse Collezione di prenotazioni da escludere dal calcolo
     *                    (ad esempio la prenotazione attualmente in modifica).
     * @return Diario settimanale popolato per l'aula e la settimana richieste.
     * @pre `aula != null && data != null`.
     * @post Lo stato dell'archivio e del calendario resta invariato.
     * @post Nel diario restituito, per la settimana (lunedi'-domenica) che
     *       contiene `data`:
     *       - gli slot coperti da una prenotazione non esclusa dell'aula sono
     *         StatoSlot#AULA_OCCUPATA;
     *       - se `docente` non e' null, gli slot coperti da una sua
     *         prenotazione non esclusa in un'altra aula sono
     *         StatoSlot#DOCENTE_IMPEGNATO (l'aula occupata ha la precedenza,
     *         vedi DiarioSettimanale#impostaSlot);
     *       - gli slot rimasti liberi che cadono in un giorno non didattico
     *         (CalendarioAccademico#isNonDidattico) o il cui inizio non e'
     *         successivo al momento corrente sono StatoSlot#NON_PRENOTABILE
     *         (FI3.2c, FI3.2d, UC12 passo 3);
     *       - tutti gli altri slot sono StatoSlot#LIBERO.
     *
     * Le prenotazioni escluse sono riconosciute dal codice identificativo,
     * come in VerificatoreConflitti; `escluse` null equivale a nessuna
     * esclusione.
     */
    public DiarioSettimanale generaDiario(Aula aula, Docente docente, LocalDate data,
                                          Collection<Prenotazione> escluse) {
        Archivio archivio = gestoreArchivio.getArchivio();
        DiarioSettimanale diario = new DiarioSettimanale(aula, docente, data);

        // La settimana va dal lunedi' alla domenica che contengono la data (come in DiarioSettimanale).
        LocalDate lunedi = data.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate domenica = lunedi.plusDays(6);

        // 1) Occupazioni: prenotazioni della settimana dell'aula o del docente, tranne le escluse.
        for (Prenotazione p : archivio.getPrenotazioni()) {
            LocalDate giorno = p.getFascia().getData();
            if (giorno.isBefore(lunedi) || giorno.isAfter(domenica) || isEsclusa(p, escluse)) {
                continue;
            }
            boolean stessaAula = p.getAula().haCodice(aula.getCodice());
            boolean stessoDocente = docente != null && p.getDocente().haEmail(docente.getEmail());
            if (stessaAula || stessoDocente) {
                // impostaSlot distingue da solo aula occupata e docente impegnato (precedenza all'aula).
                diario.impostaSlot(giorno, p.getFascia().getOraInizio(), p.getFascia().getOraFine(), p);
            }
        }

        // 2) Slot non prenotabili: solo tra quelli rimasti liberi, cosi' le occupazioni restano visibili.
        LocalDateTime adesso = LocalDateTime.now();
        for (LocalDate giorno = lunedi; !giorno.isAfter(domenica); giorno = giorno.plusDays(1)) {
            boolean nonDidattico = calendario.isNonDidattico(giorno);
            for (LocalTime ora = FasciaOraria.ORA_APERTURA; ora.isBefore(FasciaOraria.ORA_CHIUSURA); ora = ora.plusHours(1)) {
                boolean trascorso = !LocalDateTime.of(giorno, ora).isAfter(adesso);
                if ((nonDidattico || trascorso) && diario.getStato(giorno, ora) == StatoSlot.LIBERO) {
                    diario.impostaNonPrenotabile(giorno, ora);
                }
            }
        }
        return diario;
    }

    /**
     * @brief Indica se l'aula ha una prenotazione che si sovrappone alla fascia.
     *
     * @pre archivio, aula e fascia non sono null.
     * @post Lo stato dell'archivio resta invariato.
     *
     * @param[in] archivio Archivio da consultare.
     * @param[in] aula Aula da controllare (confrontata per codice).
     * @param[in] fascia Fascia oraria richiesta.
     * @return true se l'aula e' occupata in almeno una parte della fascia.
     */
    private static boolean isAulaOccupata(Archivio archivio, Aula aula, FasciaOraria fascia) {
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (p.getAula().haCodice(aula.getCodice()) && p.getFascia().siSovrapponeA(fascia)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @brief Indica se il docente ha una prenotazione che si sovrappone alla
     *        fascia, in qualunque aula.
     *
     * @pre archivio, docente e fascia non sono null.
     * @post Lo stato dell'archivio resta invariato.
     *
     * @param[in] archivio Archivio da consultare.
     * @param[in] docente Docente da controllare (confrontato per e-mail).
     * @param[in] fascia Fascia oraria richiesta.
     * @return true se il docente e' impegnato in almeno una parte della fascia.
     */
    private static boolean isDocenteImpegnato(Archivio archivio, Docente docente, FasciaOraria fascia) {
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (p.getDocente().haEmail(docente.getEmail()) && p.getFascia().siSovrapponeA(fascia)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @brief Indica se una prenotazione fa parte di quelle da ignorare.
     *
     * Il confronto avviene sul codice identificativo (senza distinzione tra
     * maiuscole e minuscole), come in VerificatoreConflitti.
     *
     * @pre prenotazione != null
     * @post Lo stato del sistema rimane invariato.
     *
     * @param[in] prenotazione La prenotazione da controllare.
     * @param[in] escluse Le prenotazioni da ignorare; null equivale a nessuna.
     * @return true se escluse contiene una prenotazione con lo stesso codice.
     */
    private static boolean isEsclusa(Prenotazione prenotazione, Collection<Prenotazione> escluse) {
        if (escluse == null) {
            return false;
        }
        for (Prenotazione esclusa : escluse) {
            if (esclusa.getCodice().equalsIgnoreCase(prenotazione.getCodice())) {
                return true;
            }
        }
        return false;
    }
}
