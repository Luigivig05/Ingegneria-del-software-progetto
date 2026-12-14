# Prenotazione Aule

Applicazione Java con GUI per la gestione e prenotazione di aule universitarie per un dipartimento. Consente di gestire aule, docenti e prenotazioni (singole o ricorrenti) evitando sovrapposizioni, con salvataggio su file. Progetto compilabile con Maven realizzato per il corso di Ingegneria del Software (UNISA).

**Gruppo 21:** Serena Piro, Giorgia Salerno, Ayumi Rizzi, Luigi Viggiano

## Funzionalità principali

- Gestione delle **aule**: inserimento, modifica ed eliminazione. Una riduzione di capienza o l'eliminazione di un'aula avvisa i docenti con prenotazioni future.
- Gestione dei **docenti**: inserimento, modifica ed eliminazione, con e-mail di conferma della registrazione.
- **Prenotazioni singole e ricorrenti** (cadenza settimanale) tramite il Diario Settimanale dell'aula, con controllo delle sovrapposizioni per aula e per docente.
- **Modifica e cancellazione** di una prenotazione o delle occorrenze future di una serie.
- **Consultazione** delle prenotazioni con filtri per aula, docente, data, orario e tipologia.
- **Notifiche e-mail simulate**, registrate nel file `notifiche.log`.

## Requisiti

- **JDK 8 con JavaFX incluso**, consigliato. Con JDK 11 o successivo, Maven scarica automaticamente JavaFX 17.
- **Apache NetBeans 12.4** o successivo, con Maven incluso.

## Avvio

Da NetBeans: *File → Open Project* sulla cartella del repository, poi **Run** (F6).

Al primo avvio l'archivio è vuoto. I dati vengono salvati nel file `archivio.dat` nella cartella del progetto.

## Test

I test di unità (JUnit 5) coprono i package `logica`, `modello`, `persistenza` e `notifiche`.

- **Da NetBeans:** tasto destro sul progetto, poi **Test** (Alt+F6).
- **Da riga di comando:** `mvn test`

## Struttura del codice

| Package | Contenuto |
|---|---|
| `prenotazioneaule` | `Main`: avvio e collegamento dei moduli |
| `prenotazioneaule.interfaccia` | Finestra principale, schermate (Home, Aule, Docenti, Prenotazioni, Diario Settimanale), barra di stato e messaggi |
| `prenotazioneaule.logica` | Servizi applicativi, verifica dei conflitti, pianificazione delle serie, gestione dell'archivio e delle notifiche |
| `prenotazioneaule.modello` | Entità del dominio (Aula, Docente, Prenotazione, FasciaOraria, …) e criteri di ricerca |
| `prenotazioneaule.persistenza` | Salvataggio e caricamento dell'archivio su file binario |
| `prenotazioneaule.notifiche` | E-mail e registro delle notifiche su file di log |

## File generati dall'applicazione

| File | Contenuto |
|---|---|
| `archivio.dat` | Archivio di aule, docenti e prenotazioni |
| `notifiche.log` | E-mail inviate ai docenti (invio simulato) |

Questi file non fanno parte del repository.

## Documentazione

- **Documentazione Doxygen (HTML):** [Consulta la documentazione delle classi e dei package](https://luigivig05.github.io/Ingegneria-del-software-progetto/html/index.html)
- **Documenti di progetto** (specifica dei requisiti, documento di progettazione, diagrammi): cartella [`docs`](docs)
