package it.unicam.cs.ids.smarttraffic.eccezioni;

/** La strada OSM scelta è già registrata come tratto (UC14, scenario 5a). */
public class StradaGiaRegistrataException extends SmartTrafficException {

    private static final long serialVersionUID = 1L;

    public StradaGiaRegistrataException(String messaggio) {
        super(messaggio);
    }
}
