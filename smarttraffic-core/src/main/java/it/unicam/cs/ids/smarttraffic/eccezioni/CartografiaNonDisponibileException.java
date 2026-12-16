package it.unicam.cs.ids.smarttraffic.eccezioni;

/** Il Sistema OSM non risponde o risponde con un errore (UC14 4a, UC1 2a, UC5 2a). */
public class CartografiaNonDisponibileException extends SmartTrafficException {

    private static final long serialVersionUID = 1L;

    public CartografiaNonDisponibileException(String messaggio) {
        super(messaggio);
    }

    public CartografiaNonDisponibileException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}
