package it.unicam.cs.ids.smarttraffic.eccezioni;

/** L'elemento cercato (tratto, segnalazione, cittadino o strada OSM) non esiste. */
public class ElementoNonTrovatoException extends SmartTrafficException {

    private static final long serialVersionUID = 1L;

    public ElementoNonTrovatoException(String messaggio) {
        super(messaggio);
    }
}
