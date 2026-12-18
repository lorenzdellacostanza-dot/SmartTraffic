# UC6 · Consultare le proprie segnalazioni

## ID

UC6

## Breve descrizione

Il cittadino visualizza l’elenco delle segnalazioni che ha inviato e ne apre una per controllarne lo stato e i dettagli.

## Attori primari

Cittadino

## Attori secondari

Nessuno

## Precondizioni

Il sistema conosce il cittadino. Nella demo l’account di prova è già selezionato. La consultazione è disponibile anche quando il cittadino non ha ancora inviato segnalazioni.

## Sequenza degli eventi principale

1. Il cittadino sceglie **4 · Le mie segnalazioni**.
2. Il sistema recupera le segnalazioni del cittadino e le ordina dalla più recente. A parità di data e ora, mostra prima quella con ID maggiore.
3. La console mostra ID, data e ora di invio, tratto, categoria e stato di ogni segnalazione.
4. Il cittadino indica l’ID della segnalazione da aprire.
5. Il sistema verifica che la segnalazione appartenga al cittadino e mostra il dettaglio, inclusa la descrizione del problema.

## Postcondizioni

Il cittadino può leggere esclusivamente le proprie segnalazioni. I dati e lo stato delle segnalazioni restano invariati.

## Sequenze degli eventi alternative

| Passo | Condizione | Risposta del sistema |
| --- | --- | --- |
| 2a | Cittadino non presente nel sistema | Interrompe la consultazione e segnala l’errore. |
| 2b | Il cittadino non ha inviato segnalazioni | Mostra un messaggio e torna al menu. |
| 4a | Il cittadino preme Invio senza scegliere | Torna al menu. |
| 4b | L’identificativo non è numerico | Segnala il formato errato e torna al menu. |
| 5a | La segnalazione non esiste o appartiene a un altro cittadino | Restituisce lo stesso messaggio nei due casi, senza esporre dati di terzi. |

**Esempio verificato** — Dopo [UC5](UC5.md), selezionando `1` nella stessa sessione, il cittadino ritrova Via Adelaide Lucaferri, la categoria «ostacolo», la descrizione di prova e lo stato `INVIATA`.

[Indice dell’iterazione](../../README.md)
