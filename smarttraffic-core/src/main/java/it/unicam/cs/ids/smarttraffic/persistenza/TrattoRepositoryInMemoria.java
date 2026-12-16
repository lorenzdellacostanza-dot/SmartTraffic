package it.unicam.cs.ids.smarttraffic.persistenza;

import it.unicam.cs.ids.smarttraffic.dominio.TrattoStradale;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Tratti salvati in memoria: si perdono quando il programma termina. */
public class TrattoRepositoryInMemoria implements TrattoRepository {

    private final Map<Long, TrattoStradale> tratti = new LinkedHashMap<>();
    private long ultimoId = 0;

    @Override
    public TrattoStradale salva(TrattoStradale tratto) {
        if (tratto.getId() == null) {
            tratto.setId(++ultimoId);
        }
        tratti.put(tratto.getId(), tratto);
        return tratto;
    }

    @Override
    public Optional<TrattoStradale> trovaPerId(long id) {
        return Optional.ofNullable(tratti.get(id));
    }

    @Override
    public Optional<TrattoStradale> trovaPerIdStradaOsm(long idStradaOsm) {
        return tratti.values().stream()
                .filter(tratto -> tratto.getIdStradaOsm() == idStradaOsm)
                .findFirst();
    }

    @Override
    public List<TrattoStradale> trovaTutti() {
        return List.copyOf(tratti.values());
    }
}
