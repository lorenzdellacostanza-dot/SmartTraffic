package it.unicam.cs.ids.smarttraffic.cartografia;

import java.util.List;
import java.util.Optional;

/**
 * Quello che SmartTraffic chiede al sistema cartografico.
 *
 * <p>È il <b>Target</b> del pattern Adapter: il resto dell'applicazione dipende solo da questa
 * interfaccia e non sa come risponde OpenStreetMap. L'implementazione vera è {@link OsmAdapter};
 * {@link ServizioCartograficoDiEsempio} serve per provare l'applicazione senza il server OSM.</p>
 */
public interface ServizioCartografico {

    /**
     * Le strade che attraversano la zona.
     *
     * @throws it.unicam.cs.ids.smarttraffic.eccezioni.ZonaTroppoGrandeException         se la zona è troppo grande
     * @throws it.unicam.cs.ids.smarttraffic.eccezioni.CartografiaNonDisponibileException se OSM non risponde
     */
    List<StradaOsm> stradeNellaZona(Zona zona);

    /**
     * La strada con questo identificativo, se esiste ed è una strada.
     *
     * @throws it.unicam.cs.ids.smarttraffic.eccezioni.CartografiaNonDisponibileException se OSM non risponde
     */
    Optional<StradaOsm> strada(long idOsm);
}
