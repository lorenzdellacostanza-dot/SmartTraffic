package it.unicam.cs.ids.smarttraffic.cartografia;

import it.unicam.cs.ids.smarttraffic.eccezioni.DatiNonValidiException;

import java.math.BigDecimal;

/**
 * La zona inquadrata sulla mappa: un rettangolo (bounding box) nell'ordine usato dall'API di
 * OpenStreetMap, cioè longitudine minima, latitudine minima, longitudine massima, latitudine massima.
 */
public record Zona(double minLon, double minLat, double maxLon, double maxLat) {

    /** Il centro di Camerino: è la zona di prova della guida OSM. */
    public static final Zona CENTRO_CAMERINO = new Zona(13.06, 43.13, 13.08, 43.14);

    public Zona {
        if (minLon < -180 || maxLon > 180 || minLat < -90 || maxLat > 90) {
            throw new DatiNonValidiException("La zona esce dai limiti di latitudine e longitudine.");
        }
        if (!(minLon < maxLon) || !(minLat < maxLat)) {
            throw new DatiNonValidiException("La zona non è valida: i valori minimi devono essere minori dei massimi.");
        }
    }

    /** Legge una zona scritta come "minLon,minLat,maxLon,maxLat", per esempio "13.06,43.13,13.08,43.14". */
    public static Zona daBbox(String testo) {
        String[] parti = testo.split(",");
        if (parti.length != 4) {
            throw new DatiNonValidiException("Scrivi la zona come minLon,minLat,maxLon,maxLat.");
        }
        try {
            return new Zona(Double.parseDouble(parti[0].strip()), Double.parseDouble(parti[1].strip()),
                    Double.parseDouble(parti[2].strip()), Double.parseDouble(parti[3].strip()));
        } catch (NumberFormatException e) {
            throw new DatiNonValidiException("La zona contiene un numero non valido: " + testo);
        }
    }

    /** La zona nel formato del parametro bbox dell'API OSM, con il punto come separatore decimale. */
    public String comeBbox() {
        return numero(minLon) + "," + numero(minLat) + "," + numero(maxLon) + "," + numero(maxLat);
    }

    /** Vero se il punto cade dentro la zona, bordi compresi. */
    public boolean contiene(Coordinata punto) {
        return punto.lon() >= minLon && punto.lon() <= maxLon
                && punto.lat() >= minLat && punto.lat() <= maxLat;
    }

    private static String numero(double valore) {
        return BigDecimal.valueOf(valore).stripTrailingZeros().toPlainString();
    }
}
