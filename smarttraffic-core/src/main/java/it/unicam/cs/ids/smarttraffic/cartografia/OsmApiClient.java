package it.unicam.cs.ids.smarttraffic.cartografia;

import it.unicam.cs.ids.smarttraffic.eccezioni.CartografiaNonDisponibileException;
import it.unicam.cs.ids.smarttraffic.eccezioni.ZonaTroppoGrandeException;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;

/**
 * Chiamate HTTP all'API 0.6 di OpenStreetMap. Restituisce le risposte così come arrivano, in XML.
 *
 * <p>È l'<b>Adaptee</b> del pattern Adapter: parla la "lingua" di OSM (indirizzi, codici HTTP, XML),
 * che il resto dell'applicazione non conosce. {@link OsmAdapter} la traduce in {@link ServizioCartografico}.</p>
 */
public class OsmApiClient {

    /** L'indirizzo del server OSM installato in locale con la guida. */
    public static final URI INDIRIZZO_LOCALE = URI.create("http://localhost:3000");

    private final URI indirizzo;
    private final HttpClient http;

    public OsmApiClient() {
        this(INDIRIZZO_LOCALE);
    }

    public OsmApiClient(URI indirizzo) {
        this.indirizzo = indirizzo;
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    }

    /**
     * GET /api/0.6/map?bbox=... : tutti i dati della zona (nodi e way).
     *
     * @throws ZonaTroppoGrandeException se OSM rifiuta la zona (codici 400 e 509)
     */
    public String scaricaZona(Zona zona) {
        HttpResponse<String> risposta = richiedi("/api/0.6/map?bbox=" + zona.comeBbox());
        if (risposta.statusCode() == 400 || risposta.statusCode() == 509) {
            throw new ZonaTroppoGrandeException(
                    "OpenStreetMap rifiuta la zona: restringila e riprova (" + risposta.body().strip() + ").");
        }
        controllaRisposta(risposta);
        return risposta.body();
    }

    /** GET /api/0.6/way/{id}/full : la way con tutti i suoi nodi, oppure niente se non esiste. */
    public Optional<String> scaricaStrada(long idOsm) {
        HttpResponse<String> risposta = richiedi("/api/0.6/way/" + idOsm + "/full");
        if (risposta.statusCode() == 404 || risposta.statusCode() == 410) {
            return Optional.empty();
        }
        controllaRisposta(risposta);
        return Optional.of(risposta.body());
    }

    public URI getIndirizzo() {
        return indirizzo;
    }

    private HttpResponse<String> richiedi(String percorso) {
        HttpRequest richiesta = HttpRequest.newBuilder(indirizzo.resolve(percorso))
                .timeout(Duration.ofSeconds(30))
                .GET()
                .build();
        try {
            return http.send(richiesta, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new CartografiaNonDisponibileException(
                    "Il server OpenStreetMap non risponde all'indirizzo " + indirizzo + ": è acceso?", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CartografiaNonDisponibileException("La richiesta a OpenStreetMap è stata interrotta.", e);
        }
    }

    private void controllaRisposta(HttpResponse<String> risposta) {
        if (risposta.statusCode() != 200) {
            throw new CartografiaNonDisponibileException(
                    "OpenStreetMap ha risposto con il codice " + risposta.statusCode() + ".");
        }
    }
}
