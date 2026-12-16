package it.unicam.cs.ids.smarttraffic.dominio;

import it.unicam.cs.ids.smarttraffic.eccezioni.DatiNonValidiException;

/**
 * Un tratto della rete stradale gestito da SmartTraffic.
 *
 * <p>Il tratto conserva solo i dati operativi (nome e stato) e l'identificativo della strada di
 * OpenStreetMap a cui corrisponde. La posizione non è salvata qui: si ricava dal percorso della
 * strada OSM, ed è l'attributo derivato /posizione del modello di dominio.</p>
 */
public class TrattoStradale {

    private Long id;
    private final String nome;
    private final long idStradaOsm;
    private StatoTratto stato;

    /** Crea un tratto nello stato REGOLARE. */
    public TrattoStradale(String nome, long idStradaOsm) {
        if (nome == null || nome.isBlank()) {
            throw new DatiNonValidiException("Il nome del tratto è obbligatorio.");
        }
        if (idStradaOsm <= 0) {
            throw new DatiNonValidiException("L'identificativo della strada OSM non è valido.");
        }
        this.nome = nome.strip();
        this.idStradaOsm = idStradaOsm;
        this.stato = StatoTratto.REGOLARE;
    }

    public Long getId() {
        return id;
    }

    /** Usato dal repository quando salva il tratto per la prima volta. */
    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public long getIdStradaOsm() {
        return idStradaOsm;
    }

    /** Lo stato cambierà con UC12 e con i sensori (iterazione 3). */
    public StatoTratto getStato() {
        return stato;
    }

    @Override
    public String toString() {
        return "Tratto " + id + " «" + nome + "» (" + stato + ")";
    }
}
