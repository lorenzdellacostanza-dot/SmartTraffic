package it.unicam.cs.ids.smarttraffic.applicazione;

import it.unicam.cs.ids.smarttraffic.dominio.CategoriaSegnalazione;
import it.unicam.cs.ids.smarttraffic.dominio.Cittadino;
import it.unicam.cs.ids.smarttraffic.dominio.Segnalazione;
import it.unicam.cs.ids.smarttraffic.dominio.StatoSegnalazione;
import it.unicam.cs.ids.smarttraffic.dominio.TrattoStradale;
import it.unicam.cs.ids.smarttraffic.eccezioni.DatiNonValidiException;
import it.unicam.cs.ids.smarttraffic.eccezioni.ElementoNonTrovatoException;
import it.unicam.cs.ids.smarttraffic.persistenza.CittadinoRepository;
import it.unicam.cs.ids.smarttraffic.persistenza.CittadinoRepositoryInMemoria;
import it.unicam.cs.ids.smarttraffic.persistenza.SegnalazioneRepositoryInMemoria;
import it.unicam.cs.ids.smarttraffic.persistenza.TrattoRepository;
import it.unicam.cs.ids.smarttraffic.persistenza.TrattoRepositoryInMemoria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Test di UC5 (inviare una segnalazione) e UC6 (consultare le proprie segnalazioni). */
class ControllerSegnalazioniTest {

    private static final Clock OROLOGIO =
            Clock.fixed(Instant.parse("2026-12-16T10:00:00Z"), ZoneId.of("Europe/Rome"));

    private ControllerSegnalazioni controller;
    private Cittadino mario;
    private Cittadino anna;
    private TrattoStradale viaAlfa;

    @BeforeEach
    void prepara() {
        TrattoRepository tratti = new TrattoRepositoryInMemoria();
        CittadinoRepository cittadini = new CittadinoRepositoryInMemoria();
        controller = new ControllerSegnalazioni(new SegnalazioneRepositoryInMemoria(), tratti, cittadini, OROLOGIO);
        mario = cittadini.salva(new Cittadino("Mario Rossi", "mario.rossi@example.com"));
        anna = cittadini.salva(new Cittadino("Anna Bianchi", "anna.bianchi@example.com"));
        viaAlfa = tratti.salva(new TrattoStradale("Via Alfa", 101));
    }

    @Test
    void confermaInvioRegistraUnaSegnalazioneInviata() {
        Segnalazione segnalazione = controller.confermaInvio(mario.getId(), viaAlfa.getId(),
                CategoriaSegnalazione.OSTACOLO, "Ramo caduto sulla carreggiata");

        assertNotNull(segnalazione.getId());
        assertEquals(StatoSegnalazione.INVIATA, segnalazione.getStato());
        assertEquals(LocalDateTime.of(2026, 12, 16, 11, 0), segnalazione.getDataOraInvio());
        assertEquals(viaAlfa, segnalazione.getTratto());
        assertEquals(mario, segnalazione.getCittadino());
    }

    @Test
    void inserisciDettagliDiceCosaManca() {
        DatiNonValidiException errore =
                assertThrows(DatiNonValidiException.class, () -> controller.inserisciDettagli(null, " "));
        assertEquals("Mancano la categoria e la descrizione.", errore.getMessage());

        errore = assertThrows(DatiNonValidiException.class,
                () -> controller.inserisciDettagli(CategoriaSegnalazione.ALTRO, ""));
        assertEquals("Manca la descrizione.", errore.getMessage());

        controller.inserisciDettagli(CategoriaSegnalazione.ALTRO, "Semaforo spento");
    }

    @Test
    void nonSiPuoSegnalareUnTrattoCheNonEsiste() {
        assertThrows(ElementoNonTrovatoException.class, () -> controller.confermaInvio(mario.getId(), 999,
                CategoriaSegnalazione.INCIDENTE, "Tamponamento"));
    }

    @Test
    void ogniCittadinoVedeSoloLeProprieSegnalazioniDallaPiuRecente() {
        Segnalazione prima = controller.confermaInvio(mario.getId(), viaAlfa.getId(),
                CategoriaSegnalazione.INCIDENTE, "Tamponamento");
        controller.confermaInvio(anna.getId(), viaAlfa.getId(), CategoriaSegnalazione.ALTRO, "Semaforo spento");
        Segnalazione seconda = controller.confermaInvio(mario.getId(), viaAlfa.getId(),
                CategoriaSegnalazione.DISSESTO_STRADALE, "Buca profonda");

        assertEquals(List.of(seconda, prima), controller.visualizzaMieSegnalazioni(mario.getId()));
        assertEquals(1, controller.visualizzaMieSegnalazioni(anna.getId()).size());
    }

    @Test
    void unCittadinoNonPuoAprireLaSegnalazioneDiUnAltro() {
        Segnalazione diAnna = controller.confermaInvio(anna.getId(), viaAlfa.getId(),
                CategoriaSegnalazione.ALTRO, "Semaforo spento");

        assertEquals(diAnna, controller.selezionaSegnalazione(anna.getId(), diAnna.getId()));
        assertThrows(ElementoNonTrovatoException.class,
                () -> controller.selezionaSegnalazione(mario.getId(), diAnna.getId()));
    }

    @Test
    void unCittadinoSenzaSegnalazioniHaUnElencoVuoto() {
        assertTrue(controller.visualizzaMieSegnalazioni(mario.getId()).isEmpty());
    }
}
