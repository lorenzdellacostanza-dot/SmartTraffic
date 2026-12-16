package it.unicam.cs.ids.smarttraffic.persistenza;

import it.unicam.cs.ids.smarttraffic.dominio.Segnalazione;

import java.util.List;
import java.util.Optional;

/** Archivio delle segnalazioni dei cittadini. */
public interface SegnalazioneRepository {

    /** Salva la segnalazione e, se è nuova, le assegna un identificativo. */
    Segnalazione salva(Segnalazione segnalazione);

    Optional<Segnalazione> trovaPerId(long id);

    List<Segnalazione> trovaPerCittadino(long idCittadino);
}
