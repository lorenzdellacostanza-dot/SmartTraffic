package it.unicam.cs.ids.smarttraffic.dominio;

/**
 * Categoria del problema segnalato da un cittadino.
 */
public enum CategoriaSegnalazione {
    INCIDENTE("incidente"),
    OSTACOLO("ostacolo"),
    DISSESTO_STRADALE("dissesto stradale"),
    ALTRO("altro");

    private final String etichetta;

    CategoriaSegnalazione(String etichetta) {
        this.etichetta = etichetta;
    }

    /** Il nome da mostrare all'utente. */
    public String etichetta() {
        return etichetta;
    }
}
