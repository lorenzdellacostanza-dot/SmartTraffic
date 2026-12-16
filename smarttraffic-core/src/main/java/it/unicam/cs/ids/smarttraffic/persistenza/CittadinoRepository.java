package it.unicam.cs.ids.smarttraffic.persistenza;

import it.unicam.cs.ids.smarttraffic.dominio.Cittadino;

import java.util.Optional;

/** Archivio dei cittadini registrati. */
public interface CittadinoRepository {

    /** Salva il cittadino e, se è nuovo, gli assegna un identificativo. */
    Cittadino salva(Cittadino cittadino);

    Optional<Cittadino> trovaPerId(long id);
}
