package it.unicam.cs.ids.smarttraffic.cartografia;

import java.util.List;

/**
 * Una strada letta da OpenStreetMap: una way con il tag highway.
 * Sono dati cartografici: SmartTraffic li legge, ma non li salva e non li modifica.
 *
 * @param id       identificativo della way su OSM
 * @param nome     nome della strada, oppure null se su OSM non ce l'ha
 * @param percorso i punti della strada, nell'ordine della way
 */
public record StradaOsm(long id, String nome, List<Coordinata> percorso) {

    public StradaOsm {
        nome = (nome == null || nome.isBlank()) ? null : nome.strip();
        percorso = List.copyOf(percorso);
    }

    /** Su OSM molte strade minori non hanno un nome. */
    public boolean haNome() {
        return nome != null;
    }

    /** Vero se almeno un punto del percorso cade nella zona. */
    public boolean attraversa(Zona zona) {
        return percorso.stream().anyMatch(zona::contiene);
    }
}
