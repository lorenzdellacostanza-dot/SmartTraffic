package it.unicam.cs.ids.smarttraffic.cartografia;

import it.unicam.cs.ids.smarttraffic.eccezioni.CartografiaNonDisponibileException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Test della lettura dell'XML dell'API OSM 0.6. */
class LettoreXmlOsmTest {

    /** Una risposta OSM ridotta: due strade, un sentiero e un edificio. */
    static final String XML = """
            <?xml version="1.0" encoding="UTF-8"?>
            <osm version="0.6" generator="test">
              <node id="1" lat="43.1342" lon="13.0645"/>
              <node id="2" lat="43.1346" lon="13.0662"/>
              <node id="3" lat="43.1351" lon="13.0680"/>
              <way id="10">
                <nd ref="1"/>
                <nd ref="2"/>
                <nd ref="3"/>
                <tag k="highway" v="residential"/>
                <tag k="name" v="Via Alfa"/>
              </way>
              <way id="11">
                <nd ref="3"/>
                <nd ref="1"/>
                <tag k="highway" v="service"/>
              </way>
              <way id="12">
                <nd ref="1"/>
                <nd ref="3"/>
                <tag k="highway" v="footway"/>
                <tag k="name" v="Sentiero"/>
              </way>
              <way id="13">
                <nd ref="1"/>
                <nd ref="2"/>
                <nd ref="3"/>
                <nd ref="1"/>
                <tag k="building" v="yes"/>
              </way>
            </osm>
            """;

    private final LettoreXmlOsm lettore = new LettoreXmlOsm();

    @Test
    void tieneSoloLeStradePercorribiliDaiVeicoli() {
        List<StradaOsm> strade = lettore.leggiStrade(XML);
        assertEquals(List.of(10L, 11L), strade.stream().map(StradaOsm::id).toList());
    }

    @Test
    void leggeNomeEPercorsoNellOrdineDellaWay() {
        StradaOsm viaAlfa = lettore.leggiStrade(XML).get(0);

        assertEquals("Via Alfa", viaAlfa.nome());
        assertEquals(List.of(new Coordinata(43.1342, 13.0645), new Coordinata(43.1346, 13.0662),
                new Coordinata(43.1351, 13.0680)), viaAlfa.percorso());
    }

    @Test
    void unaStradaSenzaTagNameNonHaNome() {
        assertFalse(lettore.leggiStrade(XML).get(1).haNome());
    }

    @Test
    void unXmlNonValidoVieneSegnalato() {
        assertThrows(CartografiaNonDisponibileException.class, () -> lettore.leggiStrade("<osm><way"));
    }

    @Test
    void unXmlConDoctypeVieneRifiutatoPerSicurezza() {
        String xml = "<?xml version=\"1.0\"?><!DOCTYPE osm [<!ENTITY x SYSTEM \"file:///etc/passwd\">]><osm>&x;</osm>";
        assertThrows(CartografiaNonDisponibileException.class, () -> lettore.leggiStrade(xml));
    }

    @Test
    void iDatiDiEsempioDelProgettoSiLeggono() {
        ServizioCartograficoDiEsempio esempio = ServizioCartograficoDiEsempio.carica();
        List<Long> ids = esempio.stradeNellaZona(Zona.CENTRO_CAMERINO).stream().map(StradaOsm::id).toList();
        assertEquals(List.of(1001L, 1002L, 1003L, 1004L), ids);
    }
}
