package it.unicam.cs.ids.smarttraffic.dominio;

import it.unicam.cs.ids.smarttraffic.eccezioni.DatiNonValidiException;

import java.time.LocalDateTime;

/**
 * Una segnalazione inviata da un cittadino su un tratto stradale.
 * Nasce nello stato INVIATA.
 */
public class Segnalazione {

    private Long id;
    private final Cittadino cittadino;
    private final TrattoStradale tratto;
    private final CategoriaSegnalazione categoria;
    private final String descrizione;
    private final LocalDateTime dataOraInvio;
    private StatoSegnalazione stato;

    public Segnalazione(Cittadino cittadino, TrattoStradale tratto, CategoriaSegnalazione categoria,
                        String descrizione, LocalDateTime dataOraInvio) {
        if (cittadino == null || tratto == null || dataOraInvio == null) {
            throw new DatiNonValidiException("Una segnalazione deve avere cittadino, tratto e data di invio.");
        }
        if (categoria == null) {
            throw new DatiNonValidiException("Manca la categoria della segnalazione.");
        }
        if (descrizione == null || descrizione.isBlank()) {
            throw new DatiNonValidiException("Manca la descrizione del problema.");
        }
        this.cittadino = cittadino;
        this.tratto = tratto;
        this.categoria = categoria;
        this.descrizione = descrizione.strip();
        this.dataOraInvio = dataOraInvio;
        this.stato = StatoSegnalazione.INVIATA;
    }

    /** Vero se la segnalazione è stata inviata dal cittadino con questo identificativo. */
    public boolean appartieneA(long idCittadino) {
        return cittadino.getId() != null && cittadino.getId() == idCittadino;
    }

    public Long getId() {
        return id;
    }

    /** Usato dal repository quando salva la segnalazione per la prima volta. */
    public void setId(Long id) {
        this.id = id;
    }

    public Cittadino getCittadino() {
        return cittadino;
    }

    public TrattoStradale getTratto() {
        return tratto;
    }

    public CategoriaSegnalazione getCategoria() {
        return categoria;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public LocalDateTime getDataOraInvio() {
        return dataOraInvio;
    }

    /** Lo stato cambierà con la presa in carico e la verifica (iterazione 2). */
    public StatoSegnalazione getStato() {
        return stato;
    }

    @Override
    public String toString() {
        return "Segnalazione " + id + " su «" + tratto.getNome() + "» (" + stato + ")";
    }
}
