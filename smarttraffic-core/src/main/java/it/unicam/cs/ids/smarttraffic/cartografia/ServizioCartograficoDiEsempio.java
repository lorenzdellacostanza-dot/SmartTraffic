package it.unicam.cs.ids.smarttraffic.cartografia;

import it.unicam.cs.ids.smarttraffic.eccezioni.CartografiaNonDisponibileException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

/**
 * Un {@link ServizioCartografico} che usa strade inventate, lette dal file
 * {@code src/main/resources/osm/dati-esempio.osm}. Serve per provare SmartTraffic quando il server
 * OSM non è acceso (console con l'opzione --offline). Per la demo d'esame si usa {@link OsmAdapter}.
 */
public class ServizioCartograficoDiEsempio implements ServizioCartografico {

    private static final String RISORSA = "/osm/dati-esempio.osm";

    private final List<StradaOsm> strade;

    public ServizioCartograficoDiEsempio(List<StradaOsm> strade) {
        this.strade = List.copyOf(strade);
    }

    /** Carica le strade del file di esempio incluso nel progetto. */
    public static ServizioCartograficoDiEsempio carica() {
        try (InputStream in = ServizioCartograficoDiEsempio.class.getResourceAsStream(RISORSA)) {
            if (in == null) {
                throw new CartografiaNonDisponibileException("Manca il file di esempio " + RISORSA + ".");
            }
            String xml = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            return new ServizioCartograficoDiEsempio(new LettoreXmlOsm().leggiStrade(xml));
        } catch (IOException e) {
            throw new CartografiaNonDisponibileException("Non riesco a leggere il file di esempio " + RISORSA + ".", e);
        }
    }

    @Override
    public List<StradaOsm> stradeNellaZona(Zona zona) {
        return strade.stream().filter(strada -> strada.attraversa(zona)).toList();
    }

    @Override
    public Optional<StradaOsm> strada(long idOsm) {
        return strade.stream().filter(strada -> strada.id() == idOsm).findFirst();
    }
}
