package it.unicam.cs.ids.smarttraffic.dominio;

/**
 * Stati del ciclo di vita di una segnalazione.
 * Nell'iterazione 1 una segnalazione nasce INVIATA; gli altri stati arrivano con l'iterazione 2.
 */
public enum StatoSegnalazione {
    INVIATA,
    IN_VERIFICA,
    RISOLTA,
    RESPINTA
}
