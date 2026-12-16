package it.unicam.cs.ids.smarttraffic.applicazione;

import it.unicam.cs.ids.smarttraffic.cartografia.ServizioCartografico;
import it.unicam.cs.ids.smarttraffic.cartografia.StradaOsm;
import it.unicam.cs.ids.smarttraffic.cartografia.Zona;
import it.unicam.cs.ids.smarttraffic.dominio.TrattoStradale;
import it.unicam.cs.ids.smarttraffic.eccezioni.CartografiaNonDisponibileException;
import it.unicam.cs.ids.smarttraffic.eccezioni.DatiNonValidiException;
import it.unicam.cs.ids.smarttraffic.eccezioni.ElementoNonTrovatoException;
import it.unicam.cs.ids.smarttraffic.eccezioni.StradaGiaRegistrataException;
import it.unicam.cs.ids.smarttraffic.persistenza.TrattoRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Controller dei casi d'uso sui tratti stradali:
 * UC14 Registrare un tratto a partire da OSM e UC1 Consultare lo stato dei tratti sulla mappa.
 *
 * <p>I metodi pubblici corrispondono ai messaggi dei diagrammi di sequenza di sistema. Il controller
 * non ricorda nulla tra una chiamata e l'altra: per questo {@link #confermaRegistrazione(long, String)}
 * riceve anche l'identificativo della strada scelta.</p>
 */
public class ControllerTratti {

    private static final Comparator<StradaOsm> PRIMA_QUELLE_CON_NOME =
            Comparator.comparing((StradaOsm strada) -> !strada.haNome())
                    .thenComparing(strada -> strada.haNome() ? strada.nome() : "", String.CASE_INSENSITIVE_ORDER)
                    .thenComparingLong(StradaOsm::id);

    private final ServizioCartografico cartografia;
    private final TrattoRepository tratti;

    public ControllerTratti(ServizioCartografico cartografia, TrattoRepository tratti) {
        this.cartografia = Objects.requireNonNull(cartografia);
        this.tratti = Objects.requireNonNull(tratti);
    }

    /** UC14, messaggio 2: le strade della zona inquadrata, prima quelle con il nome. */
    public List<StradaOsm> cercaStrade(Zona zona) {
        return cartografia.stradeNellaZona(zona).stream().sorted(PRIMA_QUELLE_CON_NOME).toList();
    }

    /** UC14, messaggio 3: la strada scelta; il suo nome è quello proposto per il tratto. */
    public StradaOsm selezionaStrada(long idOsm) {
        verificaNonRegistrata(idOsm);
        return cartografia.strada(idOsm).orElseThrow(() -> new ElementoNonTrovatoException(
                "Su OpenStreetMap non c'è una strada con identificativo " + idOsm + "."));
    }

    /**
     * UC14, messaggio 4: registra il tratto nello stato REGOLARE. Se il nome è vuoto si usa quello
     * della strada OSM; se manca anche quello (scenario 6a), l'operatore deve scriverlo.
     */
    public TrattoStradale confermaRegistrazione(long idOsm, String nome) {
        StradaOsm strada = selezionaStrada(idOsm);
        String nomeTratto = (nome == null || nome.isBlank()) ? strada.nome() : nome;
        if (nomeTratto == null) {
            throw new DatiNonValidiException(
                    "La strada non ha un nome su OpenStreetMap: scrivi tu il nome del tratto.");
        }
        return tratti.salva(new TrattoStradale(nomeTratto, idOsm));
    }

    /**
     * UC1, messaggio 1 (lo usa anche UC5, messaggio 1): i tratti registrati nella zona, con il
     * percorso preso da OpenStreetMap. Se OSM non risponde (scenario 2a) restituisce tutti i tratti
     * senza percorso e segna che la cartografia non è disponibile.
     */
    public MappaViabilita apriMappa(Zona zona) {
        List<TrattoStradale> registrati = elencoTratti();
        try {
            Map<Long, StradaOsm> strade = cartografia.stradeNellaZona(zona).stream()
                    .collect(Collectors.toMap(StradaOsm::id, Function.identity(), (prima, seconda) -> prima));
            List<MappaViabilita.TrattoSullaMappa> sullaMappa = registrati.stream()
                    .filter(tratto -> strade.containsKey(tratto.getIdStradaOsm()))
                    .map(tratto -> new MappaViabilita.TrattoSullaMappa(
                            tratto, strade.get(tratto.getIdStradaOsm()).percorso()))
                    .toList();
            return new MappaViabilita(zona, true, sullaMappa);
        } catch (CartografiaNonDisponibileException e) {
            List<MappaViabilita.TrattoSullaMappa> senzaPercorso = registrati.stream()
                    .map(tratto -> new MappaViabilita.TrattoSullaMappa(tratto, List.of()))
                    .toList();
            return new MappaViabilita(zona, false, senzaPercorso);
        }
    }

    /** UC1, messaggio 2 (lo usa anche UC5, messaggio 2): il tratto scelto. */
    public TrattoStradale selezionaTratto(long idTratto) {
        return tratti.trovaPerId(idTratto).orElseThrow(() -> new ElementoNonTrovatoException(
                "Non esiste un tratto con identificativo " + idTratto + "."));
    }

    /** Tutti i tratti registrati in ordine di nome: servono per cercare un tratto per nome (UC5, scenario 3a). */
    public List<TrattoStradale> elencoTratti() {
        return tratti.trovaTutti().stream()
                .sorted(Comparator.comparing(TrattoStradale::getNome, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    private void verificaNonRegistrata(long idOsm) {
        tratti.trovaPerIdStradaOsm(idOsm).ifPresent(tratto -> {
            throw new StradaGiaRegistrataException(
                    "La strada " + idOsm + " è già registrata come tratto «" + tratto.getNome() + "».");
        });
    }
}
