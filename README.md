<p align="center">
  <img src="src/main/resources/prenotazioneaule/interfaccia/immagini/logo.png" alt="Logo DIEM RoomManager" width="110">
</p>

<h1 align="center">DIEM RoomManager</h1>

<p align="center">
  Sistema di prenotazione delle aule universitarie del DIEM – Università degli Studi di Salerno<br>
  Progetto del corso di <b>Ingegneria del Software</b> · A.A. 2026/2027 · Gruppo 21
</p>

---

## Scopo

Applicazione desktop Java con interfaccia grafica (JavaFX) che permette al **Segretario di dipartimento** di gestire aule, docenti e prenotazioni, verificando la disponibilità degli spazi ed **evitando sovrapposizioni** sia per l'aula sia per il docente. I dati sono salvati automaticamente su file locale e il docente responsabile riceve un'e-mail di notifica a ogni inserimento, modifica o cancellazione.

## Funzionalità principali

- **Aule**: inserimento, modifica, cancellazione, elenco ordinato per nome e ricerca per nome, codice e capienza minima.
- **Docenti**: inserimento (e-mail istituzionale `@unisa.it`), modifica, cancellazione, elenco ordinato per cognome e nome e ricerca.
- **Prenotazioni**: percorso guidato *docente → edificio → aula → Diario Settimanale*, prenotazioni singole o ricorrenti settimanali (08:00–18:00, slot di un'ora), controllo dei conflitti, esclusione di domeniche, festivi e sospensioni didattiche, consultazione con filtri, modifica e cancellazione.
- **Archivio**: salvataggio automatico su file binario dopo ogni operazione, con l'esito sempre visibile nella barra di stato.

## Requisiti ed esecuzione

- **JDK 8 o superiore** (NF15), con JavaFX incluso (es. Oracle JDK 8); con JDK 11 o superiore JavaFX viene aggiunto automaticamente da Maven
- **Maven 3**.

```bash
mvn clean compile        # compilazione
mvn test                 # esecuzione dei test JUnit 5
mvn compile exec:java    # avvio dell'applicazione
mvn package              # crea il file eseguibile in target/
java -jar target/prenotazioneAule-1.0-SNAPSHOT.jar
```

In alternativa si può aprire il progetto in NetBeans ed eseguirlo con *Run Project*. Al primo avvio l'archivio è vuoto; i file `archivio.dat` (dati) e `notifiche.log` (registro delle e-mail inviate) vengono creati nella cartella del progetto.

## Architettura

L'applicazione segue un'architettura **MVC** suddivisa in cinque package, con dipendenze in un solo verso:

| Package | Ruolo |
|---|---|
| `interfaccia` | Schermate JavaFX, Diario Settimanale, barra di stato e messaggi (vista) |
| `logica` | Servizi applicativi, verifica dei conflitti, serie ricorrenti, notifiche (controllo) |
| `modello` | Entità del dominio e regole intrinseche: aule, docenti, prenotazioni, fasce orarie, archivio |
| `persistenza` | Salvataggio e caricamento dell'archivio tramite serializzazione |
| `notifiche` | Composizione e registrazione delle e-mail destinate ai docenti |

## Struttura del repository

```
├── docs/
│   ├── Documento di Progettazione/
│   │   ├── Documento_di_Progettazione.pdf      # documento dei progettazione (tutte le versioni)
│   │   └── Diagrammi/                          # ogni figura in formato .png e .svg
│   │       ├── Diagramma dei Package/          # Figura 1
│   │       ├── Diagramma delle Classi/         # Figure 2.1–2.6 (generale e un diagramma per package)
│   │       ├── Diagrammi di Sequenza/          # Figure 3.1–3.6
│   │       ├── Diagrammi delle attività/       # Figure 3.7–3.9
│   │       └── Design interfaccia utente/      # Figure 4.1–4.6 (schermate dell'applicazione)
│   ├── Documento di Specifica dei Requisiti/   # documento dei requisiti (tutte le versioni)
│   ├── html/                                   # documentazione Doxygen generata (GitHub Pages)
│   └── .nojekyll                               # pubblica la cartella html così com'è su GitHub Pages
├── src/
│   ├── main/
│   │   ├── java/prenotazioneaule/              # codice sorgente: Main, Launcher + 5 package
│   │   │   ├── modello/
│   │   │   ├── logica/
│   │   │   ├── persistenza/
│   │   │   ├── notifiche/
│   │   │   └── interfaccia/
│   │   └── resources/prenotazioneaule/interfaccia/immagini/
│   │       ├── logo.png                        # logo nella barra laterale e icona della finestra
│   │       ├── home.png, home_attiva.png       # icone del menu laterale (normale / voce selezionata)
│   │       ├── prenotazioni.png, prenotazioni_attiva.png
│   │       ├── aule.png, aule_attiva.png
│   │       ├── docenti.png, docenti_attiva.png
│   │       └── aule_scheda.png, docenti_scheda.png, prenotazioni_scheda.png   # icone delle schede riepilogo della Home
│   └── test/java/prenotazioneaule/             # 42 classi di test JUnit (536 casi) e 2 stub
├── .gitignore                                  # esclude target/, file di NetBeans, archivio.dat e notifiche.log
├── Doxyfile                                    # configurazione di Doxygen
├── README.md
└── pom.xml                                     # configurazione Maven
```

## Documentazione

- **Documento di Specifica dei Requisiti** e **Documento di Progettazione**: cartella [`docs/`](docs/).
- **Documentazione delle classi (Doxygen)**: [consultabile online](https://luigivig05.github.io/Ingegneria-del-software-progetto/html/index.html).

## Gruppo 21

Piro Serena · Salerno Giorgia · Rizzi Ayumi · Viggiano Luigi
