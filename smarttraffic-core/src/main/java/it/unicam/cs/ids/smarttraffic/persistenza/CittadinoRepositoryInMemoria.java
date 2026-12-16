package it.unicam.cs.ids.smarttraffic.persistenza;

import it.unicam.cs.ids.smarttraffic.dominio.Cittadino;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Cittadini salvati in memoria: si perdono quando il programma termina. */
public class CittadinoRepositoryInMemoria implements CittadinoRepository {

    private final Map<Long, Cittadino> cittadini = new LinkedHashMap<>();
    private long ultimoId = 0;

    @Override
    public Cittadino salva(Cittadino cittadino) {
        if (cittadino.getId() == null) {
            cittadino.setId(++ultimoId);
        }
        cittadini.put(cittadino.getId(), cittadino);
        return cittadino;
    }

    @Override
    public Optional<Cittadino> trovaPerId(long id) {
        return Optional.ofNullable(cittadini.get(id));
    }
}
