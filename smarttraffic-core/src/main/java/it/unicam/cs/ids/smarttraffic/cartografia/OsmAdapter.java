package it.unicam.cs.ids.smarttraffic.cartografia;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Collega SmartTraffic a OpenStreetMap.
 *
 * <p>È l'<b>Adapter</b> del pattern Adapter: implementa {@link ServizioCartografico} (il Target)
 * usando {@link OsmApiClient} (l'Adaptee) e traduce l'XML di OSM in oggetti {@link StradaOsm}
 * con {@link LettoreXmlOsm}. Se un giorno si cambia fornitore di mappe, basta scrivere un altro
 * adapter: i controller non cambiano.</p>
 */
public class OsmAdapter implements ServizioCartografico {

    private final OsmApiClient client;
    private final LettoreXmlOsm lettore;

    public OsmAdapter(OsmApiClient client) {
        this(client, new LettoreXmlOsm());
    }

    public OsmAdapter(OsmApiClient client, LettoreXmlOsm lettore) {
        this.client = Objects.requireNonNull(client);
        this.lettore = Objects.requireNonNull(lettore);
    }

    @Override
    public List<StradaOsm> stradeNellaZona(Zona zona) {
        String xml = client.scaricaZona(zona);
        return lettore.leggiStrade(xml);
    }

    @Override
    public Optional<StradaOsm> strada(long idOsm) {
        return client.scaricaStrada(idOsm)
                .flatMap(xml -> lettore.leggiStrade(xml).stream()
                        .filter(strada -> strada.id() == idOsm)
                        .findFirst());
    }
}
