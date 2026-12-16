package it.unicam.cs.ids.smarttraffic.persistenza;

import it.unicam.cs.ids.smarttraffic.dominio.Segnalazione;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Segnalazioni salvate in memoria: si perdono quando il programma termina. */
public class SegnalazioneRepositoryInMemoria implements SegnalazioneRepository {

    private final Map<Long, Segnalazione> segnalazioni = new LinkedHashMap<>();
    private long ultimoId = 0;

    @Override
    public Segnalazione salva(Segnalazione segnalazione) {
        if (segnalazione.getId() == null) {
            segnalazione.setId(++ultimoId);
        }
        segnalazioni.put(segnalazione.getId(), segnalazione);
        return segnalazione;
    }

    @Override
    public Optional<Segnalazione> trovaPerId(long id) {
        return Optional.ofNullable(segnalazioni.get(id));
    }

    @Override
    public List<Segnalazione> trovaPerCittadino(long idCittadino) {
        return segnalazioni.values().stream()
                .filter(segnalazione -> segnalazione.appartieneA(idCittadino))
                .toList();
    }
}
