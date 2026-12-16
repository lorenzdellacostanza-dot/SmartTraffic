package it.unicam.cs.ids.smarttraffic.applicazione;

import it.unicam.cs.ids.smarttraffic.cartografia.Coordinata;
import it.unicam.cs.ids.smarttraffic.cartografia.StradaOsm;
import it.unicam.cs.ids.smarttraffic.cartografia.Zona;
import it.unicam.cs.ids.smarttraffic.dominio.StatoTratto;
import it.unicam.cs.ids.smarttraffic.dominio.TrattoStradale;
import it.unicam.cs.ids.smarttraffic.eccezioni.DatiNonValidiException;
import it.unicam.cs.ids.smarttraffic.eccezioni.ElementoNonTrovatoException;
import it.unicam.cs.ids.smarttraffic.eccezioni.StradaGiaRegistrataException;
import it.unicam.cs.ids.smarttraffic.persistenza.TrattoRepository;
import it.unicam.cs.ids.smarttraffic.persistenza.TrattoRepositoryInMemoria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Test di UC14 (registrare un tratto) e UC1 (consultare la mappa). */
class ControllerTrattiTest {

    private static final StradaOsm VIA_ALFA = new StradaOsm(101, "Via Alfa",
            List.of(new Coordinata(43.135, 13.065), new Coordinata(43.136, 13.066)));
    private static final StradaOsm SENZA_NOME = new StradaOsm(102, null,
            List.of(new Coordinata(43.137, 13.070), new Coordinata(43.138, 13.071)));
    private static final StradaOsm FUORI_ZONA = new StradaOsm(103, "Viale Gamma",
            List.of(new Coordinata(43.150, 13.100), new Coordinata(43.151, 13.101)));

    private ServizioCartograficoFinto cartografia;
    private TrattoRepository tratti;
    private ControllerTratti controller;

    @BeforeEach
    void prepara() {
        cartografia = new ServizioCartograficoFinto(SENZA_NOME, FUORI_ZONA, VIA_ALFA);
        tratti = new TrattoRepositoryInMemoria();
        controller = new ControllerTratti(cartografia, tratti);
    }

    @Test
    void cercaStradeRestituisceLeStradeDellaZonaPrimaQuelleConNome() {
        assertEquals(List.of(VIA_ALFA, SENZA_NOME), controller.cercaStrade(Zona.CENTRO_CAMERINO));
    }

    @Test
    void selezionaStradaRestituisceIlNomeDaProporre() {
        assertEquals("Via Alfa", controller.selezionaStrada(101).nome());
    }

    @Test
    void confermaRegistrazioneUsaIlNomeOsmSeLOperatoreNonNeScriveUnoNuovo() {
        TrattoStradale tratto = controller.confermaRegistrazione(101, "  ");

        assertNotNull(tratto.getId());
        assertEquals("Via Alfa", tratto.getNome());
        assertEquals(101L, tratto.getIdStradaOsm());
        assertEquals(StatoTratto.REGOLARE, tratto.getStato());
    }

    @Test
    void confermaRegistrazioneUsaIlNomeScrittoDallOperatore() {
        TrattoStradale tratto = controller.confermaRegistrazione(101, "Via Alfa, tratto centrale");
        assertEquals("Via Alfa, tratto centrale", tratto.getNome());
    }

    @Test
    void unaStradaGiaRegistrataNonSiRegistraDueVolte() {
        controller.confermaRegistrazione(101, "");

        assertThrows(StradaGiaRegistrataException.class, () -> controller.selezionaStrada(101));
        assertThrows(StradaGiaRegistrataException.class, () -> controller.confermaRegistrazione(101, "Altro nome"));
        assertEquals(1, tratti.trovaTutti().size());
    }

    @Test
    void perUnaStradaSenzaNomeIlNomeDelTrattoVaScritto() {
        assertThrows(DatiNonValidiException.class, () -> controller.confermaRegistrazione(102, ""));

        TrattoStradale tratto = controller.confermaRegistrazione(102, "Accesso al parcheggio");
        assertEquals("Accesso al parcheggio", tratto.getNome());
    }

    @Test
    void unaStradaCheNonEsisteSuOsmNonSiPuoScegliere() {
        assertThrows(ElementoNonTrovatoException.class, () -> controller.selezionaStrada(999));
    }

    @Test
    void apriMappaMostraSoloITrattiDellaZonaConIlLoroPercorso() {
        TrattoStradale alfa = controller.confermaRegistrazione(101, "");
        controller.confermaRegistrazione(103, "");

        MappaViabilita mappa = controller.apriMappa(Zona.CENTRO_CAMERINO);

        assertTrue(mappa.cartografiaDisponibile());
        assertEquals(1, mappa.tratti().size());
        assertEquals(alfa, mappa.tratti().get(0).tratto());
        assertEquals(VIA_ALFA.percorso(), mappa.tratti().get(0).percorso());
    }

    @Test
    void seOsmNonRispondeLaMappaDiventaUnElencoDiTrattiSenzaPercorso() {
        controller.confermaRegistrazione(101, "");
        controller.confermaRegistrazione(103, "");
        cartografia.spegni();

        MappaViabilita mappa = controller.apriMappa(Zona.CENTRO_CAMERINO);

        assertFalse(mappa.cartografiaDisponibile());
        assertEquals(2, mappa.tratti().size());
        assertTrue(mappa.tratti().get(0).percorso().isEmpty());
    }

    @Test
    void selezionaTrattoTrovaSoloITrattiRegistrati() {
        TrattoStradale alfa = controller.confermaRegistrazione(101, "");

        assertEquals(alfa, controller.selezionaTratto(alfa.getId()));
        assertThrows(ElementoNonTrovatoException.class, () -> controller.selezionaTratto(42));
    }
}
