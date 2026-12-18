# UC1 · Consultare lo stato dei tratti sulla mappa

## ID

UC1

## Breve descrizione

Il visitatore indica una zona, vede sulla mappa i tratti registrati colorati in base allo stato e ne seleziona uno per conoscerne nome e stato.

## Attori primari

Visitatore. Cittadino e Operatore seguono gli stessi passi del Visitatore.

## Attori secondari

Sistema OSM (OpenStreetMap)

## Precondizioni

La consultazione è pubblica. L’elenco può essere vuoto. Per vedere un tratto nella demo, l’operatore deve averlo registrato con [UC14](UC14.md) nella stessa sessione.

## Sequenza degli eventi principale

1. Il visitatore sceglie **2 · Mappa della viabilità** e indica una zona, oppure accetta il centro di Camerino con Invio.
2. SmartTraffic richiede la cartografia e associa le strade ai tratti registrati tramite l’ID OSM.
3. Il sistema presenta i tratti della zona in ordine di nome. In questa iterazione la console mostra ID locale, nome, stato, coordinate iniziali e finali e numero di punti del percorso.
4. Il visitatore seleziona un tratto mediante il suo ID locale.
5. Il sistema visualizza nome e stato del tratto e torna al menu.

## Postcondizioni

Il visitatore conosce lo stato del tratto selezionato. La consultazione lascia invariati i dati operativi.

## Sequenze degli eventi alternative

| Passo | Condizione | Risposta del sistema |
| --- | --- | --- |
| 1a | La zona non è valida | Mostra l’errore e torna al menu. |
| 2a | Il servizio cartografico non risponde | Avvisa il visitatore ed elenca tutti i tratti registrati senza percorso. Il filtro geografico non è disponibile. |
| 2b | Il servizio rifiuta una zona troppo grande | Mostra l’errore e torna al menu. |
| 3a | Nessun tratto da mostrare | Informa il visitatore e termina la consultazione. |
| 4a | Il visitatore preme Invio senza indicare un ID | Torna al menu. |
| 4b | L’ID è errato o inesistente | Mostra un errore senza modificare i dati. |

**Esempio verificato** — Per il tratto `1`, Via Adelaide Lucaferri, la console mostra lo stato `REGOLARE` e un percorso di 12 punti, da `(43.135214, 13.070190)` a `(43.134647, 13.069225)` nella copia locale di OSM.

[Indice dell’iterazione](../../README.md)
