package it.unicam.cs.ids.smarttraffic.eccezioni;

/** Dati mancanti o non validi inseriti dall'utente. */
public class DatiNonValidiException extends SmartTrafficException {

    private static final long serialVersionUID = 1L;

    public DatiNonValidiException(String messaggio) {
        super(messaggio);
    }
}
