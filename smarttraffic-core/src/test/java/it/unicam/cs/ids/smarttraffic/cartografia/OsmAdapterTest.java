package it.unicam.cs.ids.smarttraffic.cartografia;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import it.unicam.cs.ids.smarttraffic.eccezioni.CartografiaNonDisponibileException;
import it.unicam.cs.ids.smarttraffic.eccezioni.ZonaTroppoGrandeException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test dell'Adapter verso OSM con un piccolo server HTTP finto, che risponde come l'API 0.6:
 * così si prova la vera chiamata HTTP senza bisogno del server OSM.
 */
class OsmAdapterTest {

    private HttpServer server;
    private OsmAdapter adapter;

    @BeforeEach
    void avviaServerFinto() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/api/0.6/map", scambio -> {
            Zona zona = Zona.daBbox(scambio.getRequestURI().getQuery().replace("bbox=", ""));
            double area = (zona.maxLon() - zona.minLon()) * (zona.maxLat() - zona.minLat());
            if (area > 0.25) {
                rispondi(scambio, 400, "The maximum bbox size is 0.25, and your request was too large.");
            } else {
                rispondi(scambio, 200, LettoreXmlOsmTest.XML);
            }
        });
        server.createContext("/api/0.6/way/", scambio -> {
            if (scambio.getRequestURI().getPath().equals("/api/0.6/way/10/full")) {
                rispondi(scambio, 200, LettoreXmlOsmTest.XML);
            } else {
                rispondi(scambio, 404, "Not found");
            }
        });
        server.start();
        adapter = new OsmAdapter(new OsmApiClient(URI.create("http://127.0.0.1:" + server.getAddress().getPort())));
    }

    @AfterEach
    void fermaServerFinto() {
        server.stop(0);
    }

    @Test
    void stradeNellaZonaChiamaLApiMapELeggeLeStrade() {
        List<StradaOsm> strade = adapter.stradeNellaZona(Zona.CENTRO_CAMERINO);
        assertEquals(List.of(10L, 11L), strade.stream().map(StradaOsm::id).toList());
    }

    @Test
    void stradaChiamaLApiWayFull() {
        assertEquals("Via Alfa", adapter.strada(10).orElseThrow().nome());
        assertTrue(adapter.strada(77).isEmpty());
    }

    @Test
    void unaZonaTroppoGrandeVieneRifiutata() {
        assertThrows(ZonaTroppoGrandeException.class, () -> adapter.stradeNellaZona(new Zona(12.0, 42.0, 14.0, 44.0)));
    }

    @Test
    void seIlServerNonRispondeLaCartografiaNonEDisponibile() throws IOException {
        int portaLibera;
        try (ServerSocket socket = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            portaLibera = socket.getLocalPort();
        }
        OsmAdapter senzaServer = new OsmAdapter(new OsmApiClient(URI.create("http://127.0.0.1:" + portaLibera)));

        assertThrows(CartografiaNonDisponibileException.class, () -> senzaServer.stradeNellaZona(Zona.CENTRO_CAMERINO));
    }

    private static void rispondi(HttpExchange scambio, int codice, String corpo) throws IOException {
        byte[] dati = corpo.getBytes(StandardCharsets.UTF_8);
        scambio.getResponseHeaders().add("Content-Type", "text/xml; charset=utf-8");
        scambio.sendResponseHeaders(codice, dati.length);
        try (OutputStream uscita = scambio.getResponseBody()) {
            uscita.write(dati);
        }
    }
}
