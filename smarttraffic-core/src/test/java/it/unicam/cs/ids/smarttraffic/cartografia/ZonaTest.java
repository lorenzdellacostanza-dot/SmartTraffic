package it.unicam.cs.ids.smarttraffic.cartografia;

import it.unicam.cs.ids.smarttraffic.eccezioni.DatiNonValidiException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Test della zona inquadrata (il bbox dell'API OSM). */
class ZonaTest {

    @Test
    void comeBboxProduceIlParametroDellaGuidaOsm() {
        assertEquals("13.06,43.13,13.08,43.14", Zona.CENTRO_CAMERINO.comeBbox());
    }

    @Test
    void daBboxLeggeUnaZonaScrittaDallUtente() {
        assertEquals(Zona.CENTRO_CAMERINO, Zona.daBbox("13.06, 43.13, 13.08, 43.14"));
    }

    @Test
    void unaZonaConIMinimiMaggioriDeiMassimiNonEValida() {
        assertThrows(DatiNonValidiException.class, () -> new Zona(13.08, 43.13, 13.06, 43.14));
    }

    @Test
    void unaZonaScrittaMaleVieneRifiutata() {
        assertThrows(DatiNonValidiException.class, () -> Zona.daBbox("13.06,43.13,13.08"));
        assertThrows(DatiNonValidiException.class, () -> Zona.daBbox("a,b,c,d"));
    }

    @Test
    void contieneControllaSePuntoCadeNellaZona() {
        assertTrue(Zona.CENTRO_CAMERINO.contiene(new Coordinata(43.135, 13.07)));
        assertFalse(Zona.CENTRO_CAMERINO.contiene(new Coordinata(43.15, 13.07)));
    }
}
