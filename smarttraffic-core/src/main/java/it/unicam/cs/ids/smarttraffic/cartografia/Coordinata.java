package it.unicam.cs.ids.smarttraffic.cartografia;

import it.unicam.cs.ids.smarttraffic.eccezioni.DatiNonValidiException;

import java.util.Locale;

/**
 * Un punto geografico: latitudine e longitudine in gradi.
 */
public record Coordinata(double lat, double lon) {

    public Coordinata {
        if (lat < -90 || lat > 90 || lon < -180 || lon > 180) {
            throw new DatiNonValidiException("Coordinate non valide: " + lat + ", " + lon + ".");
        }
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "(%.6f, %.6f)", lat, lon);
    }
}
