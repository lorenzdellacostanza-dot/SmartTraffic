package it.unicam.cs.ids.smarttraffic.applicazione;

import it.unicam.cs.ids.smarttraffic.cartografia.ServizioCartografico;
import it.unicam.cs.ids.smarttraffic.cartografia.StradaOsm;
import it.unicam.cs.ids.smarttraffic.cartografia.Zona;
import it.unicam.cs.ids.smarttraffic.eccezioni.CartografiaNonDisponibileException;

import java.util.List;
import java.util.Optional;

/** Sistema cartografico finto per i test: strade fisse, e si può "spegnere". */
class ServizioCartograficoFinto implements ServizioCartografico {

    private final List<StradaOsm> strade;
    private boolean acceso = true;

    ServizioCartograficoFinto(StradaOsm... strade) {
        this.strade = List.of(strade);
    }

    void spegni() {
        acceso = false;
    }

    @Override
    public List<StradaOsm> stradeNellaZona(Zona zona) {
        controllaAcceso();
        return strade.stream().filter(strada -> strada.attraversa(zona)).toList();
    }

    @Override
    public Optional<StradaOsm> strada(long idOsm) {
        controllaAcceso();
        return strade.stream().filter(strada -> strada.id() == idOsm).findFirst();
    }

    private void controllaAcceso() {
        if (!acceso) {
            throw new CartografiaNonDisponibileException("OSM spento per il test.");
        }
    }
}
