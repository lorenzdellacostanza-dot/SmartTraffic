package it.unicam.cs.ids.smarttraffic.applicazione;

import it.unicam.cs.ids.smarttraffic.dominio.CategoriaSegnalazione;
import it.unicam.cs.ids.smarttraffic.dominio.Cittadino;
import it.unicam.cs.ids.smarttraffic.dominio.Segnalazione;
import it.unicam.cs.ids.smarttraffic.dominio.TrattoStradale;
import it.unicam.cs.ids.smarttraffic.eccezioni.DatiNonValidiException;
import it.unicam.cs.ids.smarttraffic.eccezioni.ElementoNonTrovatoException;
import it.unicam.cs.ids.smarttraffic.persistenza.CittadinoRepository;
import it.unicam.cs.ids.smarttraffic.persistenza.SegnalazioneRepository;
import it.unicam.cs.ids.smarttraffic.persistenza.TrattoRepository;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Controller dei casi d'uso sulle segnalazioni dei cittadini:
 * UC5 Inviare una segnalazione e UC6 Consultare le proprie segnalazioni.
 *
 * <p>La mappa e la scelta del tratto di UC5 (messaggi 1 e 2) passano da {@link ControllerTratti}.</p>
 */
public class ControllerSegnalazioni {

    private final SegnalazioneRepository segnalazioni;
    private final TrattoRepository tratti;
    private final CittadinoRepository cittadini;
    private final Clock orologio;

    public ControllerSegnalazioni(SegnalazioneRepository segnalazioni, TrattoRepository tratti,
                                  CittadinoRepository cittadini) {
        this(segnalazioni, tratti, cittadini, Clock.systemDefaultZone());
    }

    /** L'orologio si può passare per avere date prevedibili nei test. */
    public ControllerSegnalazioni(SegnalazioneRepository segnalazioni, TrattoRepository tratti,
                                  CittadinoRepository cittadini, Clock orologio) {
        this.segnalazioni = Objects.requireNonNull(segnalazioni);
        this.tratti = Objects.requireNonNull(tratti);
        this.cittadini = Objects.requireNonNull(cittadini);
        this.orologio = Objects.requireNonNull(orologio);
    }

    /** UC5, messaggio 3: controlla categoria e descrizione prima del riepilogo (scenario 5a). */
    public void inserisciDettagli(CategoriaSegnalazione categoria, String descrizione) {
        List<String> mancanti = new ArrayList<>();
        if (categoria == null) {
            mancanti.add("la categoria");
        }
        if (descrizione == null || descrizione.isBlank()) {
            mancanti.add("la descrizione");
        }
        if (mancanti.size() == 1) {
            throw new DatiNonValidiException("Manca " + mancanti.get(0) + ".");
        }
        if (mancanti.size() == 2) {
            throw new DatiNonValidiException("Mancano " + mancanti.get(0) + " e " + mancanti.get(1) + ".");
        }
    }

    /** UC5, messaggio 4: registra la segnalazione nello stato INVIATA. */
    public Segnalazione confermaInvio(long idCittadino, long idTratto, CategoriaSegnalazione categoria,
                                      String descrizione) {
        inserisciDettagli(categoria, descrizione);
        Cittadino cittadino = trovaCittadino(idCittadino);
        TrattoStradale tratto = tratti.trovaPerId(idTratto).orElseThrow(() -> new ElementoNonTrovatoException(
                "Non esiste un tratto con identificativo " + idTratto + "."));
        Segnalazione segnalazione =
                new Segnalazione(cittadino, tratto, categoria, descrizione, LocalDateTime.now(orologio));
        return segnalazioni.salva(segnalazione);
    }

    /** UC6, messaggio 1: le segnalazioni del cittadino, dalla più recente. */
    public List<Segnalazione> visualizzaMieSegnalazioni(long idCittadino) {
        trovaCittadino(idCittadino);
        return segnalazioni.trovaPerCittadino(idCittadino).stream()
                .sorted(Comparator.comparing(Segnalazione::getDataOraInvio)
                        .thenComparing(Segnalazione::getId)
                        .reversed())
                .toList();
    }

    /** UC6, messaggio 2: una segnalazione del cittadino. Quelle degli altri cittadini non si vedono. */
    public Segnalazione selezionaSegnalazione(long idCittadino, long idSegnalazione) {
        return segnalazioni.trovaPerId(idSegnalazione)
                .filter(segnalazione -> segnalazione.appartieneA(idCittadino))
                .orElseThrow(() -> new ElementoNonTrovatoException(
                        "Non hai una segnalazione con identificativo " + idSegnalazione + "."));
    }

    private Cittadino trovaCittadino(long idCittadino) {
        return cittadini.trovaPerId(idCittadino).orElseThrow(() -> new ElementoNonTrovatoException(
                "Non esiste un cittadino con identificativo " + idCittadino + "."));
    }
}
