package it.unicam.cs.ids.smarttraffic.dominio;

import it.unicam.cs.ids.smarttraffic.eccezioni.DatiNonValidiException;

/**
 * Un cittadino registrato. Nell'iterazione 1 il login non c'è ancora:
 * la console usa un cittadino di prova già registrato.
 */
public class Cittadino {

    private Long id;
    private final String nome;
    private final String email;

    public Cittadino(String nome, String email) {
        if (nome == null || nome.isBlank()) {
            throw new DatiNonValidiException("Il nome del cittadino è obbligatorio.");
        }
        if (email == null || !email.contains("@")) {
            throw new DatiNonValidiException("L'email del cittadino non è valida.");
        }
        this.nome = nome.strip();
        this.email = email.strip();
    }

    public Long getId() {
        return id;
    }

    /** Usato dal repository quando salva il cittadino per la prima volta. */
    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String toString() {
        return "Cittadino " + id + " " + nome;
    }
}
