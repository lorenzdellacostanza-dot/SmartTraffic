package it.unicam.cs.ids.smarttraffic.persistenza;

import it.unicam.cs.ids.smarttraffic.dominio.TrattoStradale;

import java.util.List;
import java.util.Optional;

/**
 * Archivio dei tratti stradali. Nell'iterazione 1 i dati stanno in memoria;
 * con Spring Boot questa interfaccia sarà implementata con JPA e i controller non cambieranno.
 */
public interface TrattoRepository {

    /** Salva il tratto e, se è nuovo, gli assegna un identificativo. */
    TrattoStradale salva(TrattoStradale tratto);

    Optional<TrattoStradale> trovaPerId(long id);

    Optional<TrattoStradale> trovaPerIdStradaOsm(long idStradaOsm);

    List<TrattoStradale> trovaTutti();
}
