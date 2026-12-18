# UC5 · Inviare una segnalazione

## ID

UC5

## Breve descrizione

Il cittadino sceglie un tratto sulla mappa, indica categoria e descrizione del problema e invia la segnalazione, ricevendo la conferma dell’invio.

## Attori primari

Cittadino

## Attori secondari

Sistema OSM (OpenStreetMap), per la consultazione della zona

## Precondizioni

Il sistema conosce il cittadino. La console utilizza l’account di prova di Mario Rossi. Per completare l’invio deve esistere almeno un tratto registrato con [UC14](UC14.md) nella stessa sessione.

## Sequenza degli eventi principale

1. Il cittadino sceglie **3 · Invia una segnalazione** e indica la zona.
2. Il sistema presenta i tratti registrati come in [UC1](UC1.md).
3. Il cittadino inserisce l’ID locale del tratto. Il sistema ne verifica l’esistenza.
4. Il cittadino sceglie una categoria fra incidente, ostacolo, dissesto stradale e altro, poi descrive il problema.
5. Il sistema verifica la presenza della categoria e di una descrizione non vuota. Mostra un riepilogo con tratto, categoria e descrizione.
6. Il cittadino conferma l’invio.
7. Il sistema verifica i riferimenti al cittadino e al tratto, registra data e ora, assegna alla segnalazione un ID e mostra lo stato iniziale `INVIATA`.

## Postcondizioni

La segnalazione è associata al cittadino e al tratto ed è consultabile con [UC6](UC6.md). L’invio lascia invariato lo stato della viabilità.

## Sequenze degli eventi alternative

| Passo | Condizione | Risposta del sistema |
| --- | --- | --- |
| 1a | Zona non valida o troppo estesa | Mostra l’errore e torna al menu. |
| 2a | Il servizio cartografico non risponde | Mostra l’elenco dei tratti registrati senza percorso e consente la scelta. |
| 3a | Il cittadino scrive parte del nome | Cerca fra tutti i tratti registrati, senza distinguere maiuscole e minuscole, e chiede l’ID fra i risultati. |
| 3b | Nessun risultato o ID inesistente | Mostra l’errore e torna al menu. Se non esistono tratti, occorre prima eseguire UC14. |
| 5a | Categoria non valida o descrizione mancante | Indica i dati da correggere e ripete il passo 4. |
| 6a | Il cittadino annulla | Torna al menu senza salvare. |
| 7a | Cittadino o tratto non più disponibile | Interrompe l’invio senza creare la segnalazione. |

**Esempio verificato** — Sul tratto `1` il cittadino sceglie la categoria `2` (ostacolo) e scrive «Prova didattica - ostacolo sulla carreggiata». Dopo la conferma la console restituisce la segnalazione `1` in stato `INVIATA`. Il messaggio resta nella memoria della demo.

[Indice dell’iterazione](../../README.md)
