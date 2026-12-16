package it.unicam.cs.ids.smarttraffic.eccezioni;

/**
 * Errore previsto dai casi d'uso. Il messaggio è scritto per l'utente
 * e si può mostrare così com'è.
 */
public class SmartTrafficException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public SmartTrafficException(String messaggio) {
        super(messaggio);
    }

    public SmartTrafficException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}
