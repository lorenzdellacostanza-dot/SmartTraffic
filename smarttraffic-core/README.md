# SmartTraffic – core in Java (iterazione 1)

Codice dell'iterazione 1 in Java puro: i casi d'uso UC14, UC1, UC5 e UC6.

## Cosa serve

- JDK 25 LTS
- Maven 3.9, oppure IntelliJ IDEA, che lo include
- Per le strade vere: il server OpenStreetMap in locale con l'area di Camerino, installato con la guida del corso (risponde su `http://localhost:3000`)

## Comandi

| Cosa | Comando |
| --- | --- |
| Compilare e far girare i test | `mvn test` |
| Avviare la console con OpenStreetMap | `mvn compile exec:java` |
| Avviare la console con i dati di esempio, senza OSM | `mvn compile exec:java -Dexec.args="--offline"` |
| Usare un altro indirizzo per OSM | `mvn compile exec:java -Dexec.args="--osm=http://localhost:3000"` |

Da terminale verifica con `mvn -version` che Maven usi Java 25. In IntelliJ apri la cartella `smarttraffic-core` come progetto Maven, seleziona JDK 25 come *Project SDK* ed esegui la classe `SmartTrafficConsole`. Per la modalità senza OSM scrivi `--offline` in *Program arguments*.

La console usa un cittadino di prova, Mario Rossi, perché il login arriva nell'iterazione 4. La mappa vera arriverà con la pagina web: per ora la console mostra i tratti come elenco, con il primo e l'ultimo punto del percorso.

## Package

| Package | Contenuto |
| --- | --- |
| `dominio` | `TrattoStradale`, `Segnalazione`, `Cittadino` e le enumerazioni del modello di dominio |
| `applicazione` | `ControllerTratti` (UC14, UC1), `ControllerSegnalazioni` (UC5, UC6) e `MappaViabilita` |
| `persistenza` | interfacce dei repository e implementazioni in memoria |
| `cartografia` | collegamento a OpenStreetMap con il pattern Adapter |
| `eccezioni` | errori previsti dai casi d'uso, con messaggi da mostrare all'utente |
| `console` | interfaccia a riga di comando |

## Dai diagrammi di sequenza al codice

| Caso d'uso | Messaggio del diagramma di sequenza | Metodo |
| --- | --- | --- |
| UC14 | 1: avviaRegistrazioneTratto() | solo interfaccia: la console chiede la zona |
| UC14 | 2: cercaStrade(zona) | `ControllerTratti.cercaStrade(zona)` |
| UC14 | 2.1: richiediDati(zona) | `ServizioCartografico.stradeNellaZona(zona)`, cioè `OsmApiClient.scaricaZona(zona)` |
| UC14 | 3: selezionaStrada(idOsm) | `ControllerTratti.selezionaStrada(idOsm)` |
| UC14 | 4: confermaRegistrazione(nome) | `ControllerTratti.confermaRegistrazione(idOsm, nome)` |
| UC1 | 1: apriMappa(zona) | `ControllerTratti.apriMappa(zona)` |
| UC1 | 2: selezionaTratto(idTratto) | `ControllerTratti.selezionaTratto(idTratto)` |
| UC5 | 1: avviaSegnalazione() | `ControllerTratti.apriMappa(zona)` |
| UC5 | 2: selezionaTratto(idTratto) | `ControllerTratti.selezionaTratto(idTratto)` |
| UC5 | 3: inserisciDettagli(categoria, descrizione) | `ControllerSegnalazioni.inserisciDettagli(categoria, descrizione)` |
| UC5 | 4: confermaInvio() | `ControllerSegnalazioni.confermaInvio(idCittadino, idTratto, categoria, descrizione)` |
| UC6 | 1: visualizzaMieSegnalazioni() | `ControllerSegnalazioni.visualizzaMieSegnalazioni(idCittadino)` |
| UC6 | 2: selezionaSegnalazione(idSegnalazione) | `ControllerSegnalazioni.selezionaSegnalazione(idCittadino, idSegnalazione)` |

I controller non ricordano nulla tra una chiamata e l'altra, perché con Spring Boot li useranno anche le API REST. Per questo alcuni metodi ricevono in più gli identificativi scelti nei passi precedenti.

## Design pattern

**Adapter** (package `cartografia`): il resto dell'applicazione non sa come risponde OpenStreetMap (indirizzi, codici HTTP, XML).

| Ruolo | Classe |
| --- | --- |
| Client | `ControllerTratti` |
| Target | `ServizioCartografico` |
| Adapter | `OsmAdapter` |
| Adaptee | `OsmApiClient` |

Anche i repository seguono la stessa idea: i controller dipendono dalle interfacce, quindi con Spring Boot le implementazioni in memoria si sostituiscono con JPA senza toccare i controller. Gli altri pattern arrivano con le prossime iterazioni: State per i cicli di vita (iterazione 2), Observer e Strategy per notifiche e sensori (iterazione 3).

## Test

31 test JUnit 5: i due controller, la lettura dell'XML di OSM, la zona e l'adapter, provato con un piccolo server HTTP finto che risponde come l'API di OSM. Si lanciano con `mvn test`.

## Limiti dell'iterazione 1

- I dati stanno in memoria e si perdono alla chiusura: con Spring Boot passeranno a un database con JPA.
- Il file `src/main/resources/osm/dati-esempio.osm` contiene strade inventate e serve solo per provare senza il server OSM.
