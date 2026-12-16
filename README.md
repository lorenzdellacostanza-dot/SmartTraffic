# SmartTraffic · Iterazione 1

SmartTraffic consente a un operatore di registrare una strada da OpenStreetMap e a un cittadino di segnalare un problema sul tratto registrato. Questa versione usa una console Java e conserva i dati in memoria fino all’uscita.

## Scenari e diagrammi

| Menu | Caso d’uso | Attore principale | Risultato |
| --- | --- | --- | --- |
| 1 | [UC14 · Registrare un tratto da OSM](docs/iterazione-1/UC14.md) | Operatore | Un tratto con ID locale e stato iniziale `REGOLARE` |
| 2 | [UC1 · Consultare la viabilità](docs/iterazione-1/UC1.md) | Visitatore | Percorso e stato dei tratti registrati nella zona |
| 3 | [UC5 · Inviare una segnalazione](docs/iterazione-1/UC5.md) | Cittadino | Una segnalazione in stato `INVIATA` |
| 4 | [UC6 · Consultare le proprie segnalazioni](docs/iterazione-1/UC6.md) | Cittadino | Elenco personale e dettaglio della segnalazione |

Il [progetto Visual Paradigm](uml/SmartTraffic.vpp) raccoglie tre diagrammi dei casi d’uso, il modello di dominio, quattro sequenze e due diagrammi delle classi di progetto. Il [README del modulo Java](smarttraffic-core/README.md) collega i messaggi delle sequenze ai metodi dei controller e descrive l’Adapter verso OSM.

## Avvio

Dalla radice del repository, con JDK 25 LTS e Maven 3.9 disponibili nel terminale, eseguire i test e avviare la console con i dati di esempio.

```sh
cd smarttraffic-core
mvn clean test
mvn compile exec:java "-Dexec.args=--offline"
```

Per provare la cartografia reale, avviare il server OSM locale con i dati di Camerino e verificare che risponda su `http://localhost:3000`. Dalla cartella `smarttraffic-core` eseguire `mvn compile exec:java` senza l’opzione `--offline`.

## Demo in una sessione

Usare le quattro voci di menu in ordine senza chiudere la console. **Invio** accetta la zona proposta o il nome della strada. Gli ID locali indicati sotto si riferiscono a una sessione nuova.

1. **Registrare il tratto.** Scegliere `1`, premere Invio per la zona e inserire `1001` (Via Alfa) in modalità offline. Con il server locale usare `1487245697` (Via Adelaide Lucaferri) oppure scegliere una strada con nome dall’elenco. Premere Invio per il nome e confermare con `s`. Il tratto riceve l’ID locale `1`.
2. **Consultare la viabilità.** Scegliere `2`, premere Invio per la zona e digitare `1` per il tratto. La console mostra lo stato `REGOLARE`. In questa versione il percorso è rappresentato dagli estremi e dal numero di punti.
3. **Inviare una segnalazione.** Scegliere `3`, premere Invio per la zona e digitare `1` per il tratto. Scegliere `2` (ostacolo), scrivere «Prova didattica - ostacolo sulla carreggiata» e confermare con `s`. Annotare l’ID della segnalazione.
4. **Riaprire la segnalazione.** Scegliere `4` e inserire l’ID della segnalazione, in questo esempio `1`. Controllare tratto, categoria, descrizione e stato `INVIATA`. Con `0` si esce e si perdono i dati della sessione.

## Verifica dell’iterazione

Il 16 dicembre 2026 con Eclipse Temurin 25.0.5 LTS e Maven 3.9.9 sono passati tutti i 31 test JUnit, senza errori o test saltati. La demo è stata eseguita sia offline sia con il server OSM locale. La verifica con il server reale è separata dai test automatici, che simulano il servizio HTTP.

| Richiesta GET al server locale | Risposta osservata |
| --- | --- |
| `/api/0.6/map?bbox=13.06,43.13,13.08,43.14` | HTTP 200, 10.467 nodi e 1.505 elementi *way* prima del filtro sulle strade |
| `/api/0.6/way/1487245697/full` | HTTP 200, Via Adelaide Lucaferri con 12 punti |

I conteggi possono variare con la versione dei dati. Le segnalazioni di prova restano in SmartTraffic. Il client consulta OpenStreetMap in sola lettura.

Cartografia © [collaboratori di OpenStreetMap](https://www.openstreetmap.org/copyright).
