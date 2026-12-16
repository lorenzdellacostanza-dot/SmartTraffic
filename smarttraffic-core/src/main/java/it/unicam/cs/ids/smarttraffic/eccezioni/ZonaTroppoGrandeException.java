package it.unicam.cs.ids.smarttraffic.eccezioni;

/** Il Sistema OSM rifiuta la zona perché è troppo grande (UC14, scenario 4b). */
public class ZonaTroppoGrandeException extends SmartTrafficException {

    private static final long serialVersionUID = 1L;

    public ZonaTroppoGrandeException(String messaggio) {
        super(messaggio);
    }
}
