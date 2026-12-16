package it.unicam.cs.ids.smarttraffic.applicazione;

import it.unicam.cs.ids.smarttraffic.cartografia.Coordinata;
import it.unicam.cs.ids.smarttraffic.cartografia.Zona;
import it.unicam.cs.ids.smarttraffic.dominio.TrattoStradale;

import java.util.List;

/**
 * Quello che serve per disegnare la mappa della viabilità di una zona: i tratti registrati,
 * ciascuno con il suo stato e il percorso preso da OpenStreetMap.
 *
 * @param zona                   la zona inquadrata
 * @param cartografiaDisponibile falso se OSM non ha risposto: in quel caso i percorsi sono vuoti
 * @param tratti                 i tratti da mostrare
 */
public record MappaViabilita(Zona zona, boolean cartografiaDisponibile, List<TrattoSullaMappa> tratti) {

    public MappaViabilita {
        tratti = List.copyOf(tratti);
    }

    /** Un tratto con il percorso da disegnare (la /posizione del modello di dominio). */
    public record TrattoSullaMappa(TrattoStradale tratto, List<Coordinata> percorso) {

        public TrattoSullaMappa {
            percorso = List.copyOf(percorso);
        }
    }
}
