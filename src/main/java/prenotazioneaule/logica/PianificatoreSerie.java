/**
 * @file PianificatoreSerie.java
 * @brief Calcolo delle occorrenze di una serie ricorrente settimanale.
 *
 * Componente del package logica usato da ServizioPrenotazioni per
 * l'inserimento di una serie ricorrente (UC13) e per la modifica delle
 * occorrenze future di una serie (UC18). Genera le occorrenze
 * settimanali, esclude i giorni non didattici e le occorrenze in
 * conflitto, applica i limiti di ammissibilita' e restituisce il
 * risultato in un PianoSerie.
 *
 * @author Gruppo 21 (Piro, Salerno, Rizzi, Viggiano)
 * @date 06/12/2026
 * @version 1.1
 */
package prenotazioneaule.logica;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import prenotazioneaule.modello.*;

/**
 * @brief Calcola le occorrenze settimanali di una serie ricorrente,
 *        escludendo i giorni non didattici e quelli in conflitto
 *        (FI3.3c, FI3.4a-FI3.4e).
 *
 * Il pianificatore crea gia' complete la SerieRicorrente e le occorrenze
 * Prenotazione, con il proprio codice e il riferimento alla serie: il
 * servizio si limita a registrarle nell'archivio e a salvarle, se il
 * piano e' ammissibile (vedi PianoSerie#isValido).
 *
 * La pianificazione avviene prima di GestoreArchivio#esegui,
 * sull'archivio fornito da GestoreArchivio#getArchivio: solo la
 * registrazione delle occorrenze ammesse e' incapsulata nella
 * ModificaArchivio eseguita dal servizio.
 *
 * @see PianoSerie
 * @see VerificatoreConflitti
 */
public class PianificatoreSerie {
    /** Numero massimo di occorrenze generate ammesse per una serie (FI3.4c, FI7.3b). */
    private static final int MAX_OCCORRENZE = 30;
    /** Percentuale massima di date in conflitto ammessa; il valore esatto e' ammesso (FI3.4d). */
    private static final double SOGLIA_CONFLITTI = 20.0;

    // Collaboratori ricevuti dal costruttore (dipendenze di PianificatoreSerie nel diagramma delle classi).
    private CalendarioAccademico calendario;
    private VerificatoreConflitti verificatore;

    /**
     * @brief Crea il pianificatore collegandolo al calendario accademico
     *        e al verificatore dei conflitti.
     *
     * @pre `calendario != null` e `verificatore != null`.
     * @post Il pianificatore e' pronto a generare occorrenze tramite
     *       #generaOccorrenze.
     *
     * @param[in] calendario Il calendario che indica i giorni festivi e
     *            di sospensione didattica.
     * @param[in] verificatore Il componente che rileva le sovrapposizioni
     *            di ciascuna occorrenza.
     */
    public PianificatoreSerie(CalendarioAccademico calendario, VerificatoreConflitti verificatore) {
        this.calendario = calendario;
        this.verificatore = verificatore;
    }

    /**
     * @brief Genera le occorrenze di una serie ricorrente e ne valuta
     *        l'ammissibilita'.
     *
     * Procede cosi':
     * - crea la SerieRicorrente, con un nuovo codice generato
     *   dall'archivio (vedi Archivio#generaCodiceSerie, FI3.5b);
     * - considera le date a partire dalla data della fascia di `dati`
     *   fino alla data di termine inclusa, ogni
     *   SerieRicorrente#CADENZA_GIORNI giorni, con gli stessi orari
     *   (FI3.3c);
     * - scarta le date festive o di sospensione didattica (vedi
     *   CalendarioAccademico#isNonDidattico): le restanti sono le
     *   occorrenze generate;
     * - per ogni occorrenza generata crea un DatiPrenotazione con la
     *   propria fascia e ne verifica le sovrapposizioni con
     *   VerificatoreConflitti#trovaConflitti, ignorando le prenotazioni
     *   `escluse`;
     * - per le occorrenze senza conflitti crea una Prenotazione con un
     *   nuovo codice (vedi Archivio#generaCodicePrenotazione, FI3.5a) e
     *   la serie creata; le occorrenze in conflitto sono riportate tra i
     *   conflitti del piano.
     *
     * Il piano e' ammissibile se le occorrenze generate (le "occorrenze
     * valide" dei requisiti) sono almeno una e non piu' di 30 (UC13
     * flusso 9a, FI3.4c, FI7.3b) e le date in conflitto non superano il
     * 20% delle occorrenze generate; il 20% esatto e' ammesso (FI3.4d,
     * FI3.4e, FI7.3a, UC18 flusso 8a).
     *
     * @pre `dati`, `archivio` ed `escluse` non sono null.
     * @pre `dati.isRicorrente()` e `dati.verifica()` non rileva errori
     *      (vedi DatiPrenotazione#verifica).
     * @post Nessuna prenotazione viene aggiunta o rimossa dall'archivio.
     * @post I contatori dei codici dell'archivio sono avanzati: anche se
     *       il piano non e' ammissibile, alcuni codici restano
     *       inutilizzati, ma l'univocita' dei codici e' garantita.
     * @post La percentuale dei conflitti e' calcolata sulle date in
     *       conflitto, non sul numero di Conflitto: una data con l'aula
     *       occupata e il docente impegnato conta una sola volta, ma compare
     *       nel piano con entrambi i conflitti.
     *
     * @param[in] dati I dati della serie: fascia della prima occorrenza,
     *            data di termine, aula, docente, tipo e denominazione.
     * @param[inout] archivio L'archivio corrente: in ingresso fornisce le
     *               prenotazioni con cui verificare i conflitti; in
     *               uscita ha i contatori dei codici avanzati, senza
     *               prenotazioni aggiunte o rimosse.
     * @param[in] escluse Prenotazioni da ignorare nella verifica dei
     *            conflitti: in modifica, le occorrenze future della serie
     *            modificata (FI7.3a); collezione vuota in inserimento.
     * @return Il piano della serie, mai null: occorrenze senza conflitti,
     *         conflitti rilevati, percentuale dei conflitti e
     *         ammissibilita' (vedi PianoSerie).
     */
    public PianoSerie generaOccorrenze(DatiPrenotazione dati, Archivio archivio,
                                       Collection<Prenotazione> escluse) {
        FasciaOraria primaFascia = dati.getFasciaOraria();
        LocalDate dataTermine = dati.getDataFineRicorrenza();

        // La serie viene creata subito, cosi' ogni occorrenza ammessa nasce gia' collegata ad essa (FI3.5b).
        SerieRicorrente serie = new SerieRicorrente(archivio.generaCodiceSerie(),
                primaFascia.getData(), dataTermine);

        List<Prenotazione> occorrenzeValide = new ArrayList<>();
        List<Conflitto> conflitti = new ArrayList<>();
        int occorrenzeGenerate = 0;
        int dateInConflitto = 0;

        // Date settimanali dalla prima occorrenza alla data di termine inclusa (FI3.3c).
        for (LocalDate data = primaFascia.getData(); !data.isAfter(dataTermine);
                data = data.plusDays(SerieRicorrente.CADENZA_GIORNI)) {
            // I giorni festivi e di sospensione non sono occorrenze generate e non contano nei limiti.
            if (calendario.isNonDidattico(data)) {
                continue;
            }
            occorrenzeGenerate++;

            // Stessi dati della serie, con la fascia (stessi orari) spostata nella data dell'occorrenza.
            FasciaOraria fascia = primaFascia.conData(data);
            DatiPrenotazione occorrenza = new DatiPrenotazione(dati.getDocente(), dati.getAula(),
                    dati.getDenominazioneAttivita(), dati.getTipoAttivita(), fascia,
                    dati.isRicorrente(), dataTermine);

            List<Conflitto> conflittiOccorrenza = verificatore.trovaConflitti(occorrenza, archivio, escluse);
            if (conflittiOccorrenza.isEmpty()) {
                // Occorrenza ammessa: nasce completa di codice e serie, pronta per la registrazione (FI3.5a).
                occorrenzeValide.add(new Prenotazione(archivio.generaCodicePrenotazione(),
                        dati.getAula(), dati.getDocente(), dati.getTipoAttivita(),
                        dati.getDenominazioneAttivita(), fascia, serie));
            } else {
                // Data saltata: si conta una volta sola, anche con aula occupata e docente impegnato.
                dateInConflitto++;
                conflitti.addAll(conflittiOccorrenza);
            }
        }

        // Percentuale sulle occorrenze generate; 0 se non ne e' stata generata alcuna.
        double percentuale = occorrenzeGenerate == 0 ? 0 : dateInConflitto * 100.0 / occorrenzeGenerate;
        boolean valido = occorrenzeGenerate >= 1 && occorrenzeGenerate <= MAX_OCCORRENZE
                && percentuale <= SOGLIA_CONFLITTI;
        return new PianoSerie(occorrenzeValide, conflitti, percentuale, valido);
    }
}