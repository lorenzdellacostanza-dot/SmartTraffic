package it.unicam.cs.ids.smarttraffic.console;

import it.unicam.cs.ids.smarttraffic.applicazione.ControllerSegnalazioni;
import it.unicam.cs.ids.smarttraffic.applicazione.ControllerTratti;
import it.unicam.cs.ids.smarttraffic.applicazione.MappaViabilita;
import it.unicam.cs.ids.smarttraffic.cartografia.OsmAdapter;
import it.unicam.cs.ids.smarttraffic.cartografia.OsmApiClient;
import it.unicam.cs.ids.smarttraffic.cartografia.ServizioCartografico;
import it.unicam.cs.ids.smarttraffic.cartografia.ServizioCartograficoDiEsempio;
import it.unicam.cs.ids.smarttraffic.cartografia.StradaOsm;
import it.unicam.cs.ids.smarttraffic.cartografia.Zona;
import it.unicam.cs.ids.smarttraffic.dominio.CategoriaSegnalazione;
import it.unicam.cs.ids.smarttraffic.dominio.Cittadino;
import it.unicam.cs.ids.smarttraffic.dominio.Segnalazione;
import it.unicam.cs.ids.smarttraffic.dominio.TrattoStradale;
import it.unicam.cs.ids.smarttraffic.eccezioni.DatiNonValidiException;
import it.unicam.cs.ids.smarttraffic.eccezioni.ElementoNonTrovatoException;
import it.unicam.cs.ids.smarttraffic.eccezioni.SmartTrafficException;
import it.unicam.cs.ids.smarttraffic.eccezioni.StradaGiaRegistrataException;
import it.unicam.cs.ids.smarttraffic.eccezioni.ZonaTroppoGrandeException;
import it.unicam.cs.ids.smarttraffic.persistenza.CittadinoRepository;
import it.unicam.cs.ids.smarttraffic.persistenza.CittadinoRepositoryInMemoria;
import it.unicam.cs.ids.smarttraffic.persistenza.SegnalazioneRepositoryInMemoria;
import it.unicam.cs.ids.smarttraffic.persistenza.TrattoRepository;
import it.unicam.cs.ids.smarttraffic.persistenza.TrattoRepositoryInMemoria;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.URI;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Interfaccia a riga di comando dell'iterazione 1: un menu con i quattro casi d'uso.
 *
 * <pre>
 *   mvn compile exec:java                                       usa OpenStreetMap su http://localhost:3000
 *   mvn compile exec:java -Dexec.args="--offline"               usa i dati di esempio, senza OSM
 *   mvn compile exec:java -Dexec.args="--osm=http://host:porta" usa un altro indirizzo per OSM
 * </pre>
 *
 * <p>Il login arriva nell'iterazione 4: per ora la console usa un cittadino di prova già registrato.
 * La mappa vera arriverà con la pagina web: qui i tratti sono mostrati come elenco con i loro punti.</p>
 */
public class SmartTrafficConsole {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ControllerTratti controllerTratti;
    private final ControllerSegnalazioni controllerSegnalazioni;
    private final long idCittadino;
    private final BufferedReader in;
    private final PrintStream out;

    public SmartTrafficConsole(ControllerTratti controllerTratti, ControllerSegnalazioni controllerSegnalazioni,
                               long idCittadino, BufferedReader in, PrintStream out) {
        this.controllerTratti = controllerTratti;
        this.controllerSegnalazioni = controllerSegnalazioni;
        this.idCittadino = idCittadino;
        this.in = in;
        this.out = out;
    }

    public static void main(String[] args) {
        List<String> opzioni = List.of(args);
        boolean offline = opzioni.contains("--offline");
        URI indirizzo = opzioni.stream()
                .filter(opzione -> opzione.startsWith("--osm="))
                .map(opzione -> URI.create(opzione.substring("--osm=".length())))
                .findFirst()
                .orElse(OsmApiClient.INDIRIZZO_LOCALE);

        ServizioCartografico cartografia = offline
                ? ServizioCartograficoDiEsempio.carica()
                : new OsmAdapter(new OsmApiClient(indirizzo));
        TrattoRepository tratti = new TrattoRepositoryInMemoria();
        CittadinoRepository cittadini = new CittadinoRepositoryInMemoria();
        Cittadino diProva = cittadini.salva(new Cittadino("Mario Rossi", "mario.rossi@example.com"));

        ControllerTratti controllerTratti = new ControllerTratti(cartografia, tratti);
        ControllerSegnalazioni controllerSegnalazioni =
                new ControllerSegnalazioni(new SegnalazioneRepositoryInMemoria(), tratti, cittadini);

        System.out.println("SmartTraffic - iterazione 1");
        System.out.println(offline
                ? "Cartografia: dati di esempio inventati (senza server OSM)"
                : "Cartografia: OpenStreetMap su " + indirizzo);
        System.out.println("Cittadino di prova: " + diProva.getNome() + " (id " + diProva.getId() + ")");

        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        new SmartTrafficConsole(controllerTratti, controllerSegnalazioni, diProva.getId(), in, System.out).avvia();
    }

    /** Mostra il menu finché l'utente non sceglie 0. */
    public void avvia() {
        try {
            while (true) {
                out.println();
                out.println("1  Operatore: registra un tratto da OSM (UC14)");
                out.println("2  Visitatore: mappa della viabilità (UC1)");
                out.println("3  Cittadino: invia una segnalazione (UC5)");
                out.println("4  Cittadino: le mie segnalazioni (UC6)");
                out.println("0  Esci");
                String scelta = chiedi("Scelta: ");
                if (scelta.equals("0")) {
                    break;
                }
                try {
                    switch (scelta) {
                        case "1" -> registraTratto();
                        case "2" -> consultaMappa();
                        case "3" -> inviaSegnalazione();
                        case "4" -> visualizzaMieSegnalazioni();
                        default -> out.println("Scelta non valida.");
                    }
                } catch (SmartTrafficException e) {
                    out.println("Errore: " + e.getMessage());
                }
            }
        } catch (FineInput e) {
            out.println();
        }
        out.println("Arrivederci.");
    }

    /** UC14 - Registrare un tratto a partire da OSM. */
    private void registraTratto() {
        List<StradaOsm> strade = cercaStradeInUnaZona();
        out.println("Strade nella zona:");
        for (StradaOsm strada : strade) {
            out.printf("  %-12d %s%n", strada.id(), strada.haNome() ? strada.nome() : "(senza nome)");
        }

        StradaOsm strada = scegliStrada();
        String nome = strada.haNome()
                ? chiedi("Nome del tratto [invio = " + strada.nome() + "]: ")
                : chiediNomeObbligatorio();
        if (!conferma("Confermi la registrazione?")) {
            out.println("Registrazione annullata.");
            return;
        }
        TrattoStradale tratto = controllerTratti.confermaRegistrazione(strada.id(), nome);
        out.println("Registrato il tratto " + tratto.getId() + " «" + tratto.getNome() + "», stato "
                + tratto.getStato() + ".");
    }

    /** UC14, passi 2-4 con gli scenari 4b e 4c: si chiede la zona finché ha delle strade. */
    private List<StradaOsm> cercaStradeInUnaZona() {
        while (true) {
            Zona zona = chiediZona();
            try {
                List<StradaOsm> strade = controllerTratti.cercaStrade(zona);
                if (!strade.isEmpty()) {
                    return strade;
                }
                out.println("Nella zona non ci sono strade: inquadra un'altra zona.");
            } catch (ZonaTroppoGrandeException | DatiNonValidiException e) {
                out.println(e.getMessage());
            }
        }
    }

    /** UC14, passo 5 con lo scenario 5a: si chiede la strada finché non è valida e libera. */
    private StradaOsm scegliStrada() {
        while (true) {
            try {
                return controllerTratti.selezionaStrada(chiediNumero("Identificativo della strada da registrare: "));
            } catch (StradaGiaRegistrataException | ElementoNonTrovatoException | DatiNonValidiException e) {
                out.println(e.getMessage());
            }
        }
    }

    /** UC14, scenario 6a: la strada non ha un nome su OSM, quindi l'operatore deve scriverlo. */
    private String chiediNomeObbligatorio() {
        while (true) {
            String nome = chiedi("La strada non ha un nome su OSM. Nome del tratto: ");
            if (!nome.isBlank()) {
                return nome;
            }
            out.println("Il nome è obbligatorio.");
        }
    }

    /** UC1 - Consultare lo stato dei tratti sulla mappa. */
    private void consultaMappa() {
        MappaViabilita mappa = controllerTratti.apriMappa(chiediZona());
        mostra(mappa);
        if (mappa.tratti().isEmpty()) {
            return;
        }
        String scelta = chiedi("Identificativo del tratto da vedere [invio = menu]: ");
        if (scelta.isEmpty()) {
            return;
        }
        TrattoStradale tratto = controllerTratti.selezionaTratto(numero(scelta));
        out.println("Tratto " + tratto.getId() + ": " + tratto.getNome() + ", stato " + tratto.getStato() + ".");
    }

    /** UC5 - Inviare una segnalazione. */
    private void inviaSegnalazione() {
        mostra(controllerTratti.apriMappa(chiediZona()));
        TrattoStradale tratto = scegliTratto(chiedi("Identificativo del tratto, oppure parte del nome per cercarlo: "));

        CategoriaSegnalazione categoria;
        String descrizione;
        while (true) {
            categoria = chiediCategoria();
            descrizione = chiedi("Descrizione del problema: ");
            try {
                controllerSegnalazioni.inserisciDettagli(categoria, descrizione);
                break;
            } catch (DatiNonValidiException e) {
                out.println(e.getMessage() + " Riprova.");
            }
        }

        out.println("Riepilogo: tratto «" + tratto.getNome() + "», categoria " + categoria.etichetta()
                + ", descrizione: " + descrizione);
        if (!conferma("Confermi l'invio?")) {
            out.println("Segnalazione annullata.");
            return;
        }
        Segnalazione segnalazione =
                controllerSegnalazioni.confermaInvio(idCittadino, tratto.getId(), categoria, descrizione);
        out.println("Segnalazione " + segnalazione.getId() + " inviata, stato " + segnalazione.getStato() + ".");
    }

    /** UC5, passo 3 con lo scenario 3a: il tratto si sceglie per identificativo o cercandolo per nome. */
    private TrattoStradale scegliTratto(String scelta) {
        if (scelta.matches("\\d+")) {
            return controllerTratti.selezionaTratto(Long.parseLong(scelta));
        }
        String cercato = scelta.toLowerCase(Locale.ROOT);
        List<TrattoStradale> trovati = controllerTratti.elencoTratti().stream()
                .filter(tratto -> tratto.getNome().toLowerCase(Locale.ROOT).contains(cercato))
                .toList();
        if (trovati.isEmpty()) {
            throw new ElementoNonTrovatoException("Nessun tratto registrato contiene «" + scelta + "» nel nome.");
        }
        for (TrattoStradale tratto : trovati) {
            out.printf("  %-4d %s%n", tratto.getId(), tratto.getNome());
        }
        return controllerTratti.selezionaTratto(chiediNumero("Identificativo del tratto: "));
    }

    /** UC6 - Consultare le proprie segnalazioni. */
    private void visualizzaMieSegnalazioni() {
        List<Segnalazione> mie = controllerSegnalazioni.visualizzaMieSegnalazioni(idCittadino);
        if (mie.isEmpty()) {
            out.println("Non hai ancora inviato segnalazioni.");
            return;
        }
        for (Segnalazione segnalazione : mie) {
            out.printf("  %-4d %s  %-28s %-18s %s%n", segnalazione.getId(),
                    DATA.format(segnalazione.getDataOraInvio()), segnalazione.getTratto().getNome(),
                    segnalazione.getCategoria().etichetta(), segnalazione.getStato());
        }
        String scelta = chiedi("Identificativo della segnalazione da vedere [invio = menu]: ");
        if (scelta.isEmpty()) {
            return;
        }
        Segnalazione segnalazione = controllerSegnalazioni.selezionaSegnalazione(idCittadino, numero(scelta));
        out.println("Segnalazione " + segnalazione.getId());
        out.println("  Tratto:      " + segnalazione.getTratto().getNome());
        out.println("  Categoria:   " + segnalazione.getCategoria().etichetta());
        out.println("  Descrizione: " + segnalazione.getDescrizione());
        out.println("  Inviata il:  " + DATA.format(segnalazione.getDataOraInvio()));
        out.println("  Stato:       " + segnalazione.getStato());
    }

    private void mostra(MappaViabilita mappa) {
        if (!mappa.cartografiaDisponibile()) {
            out.println("OpenStreetMap non risponde: ecco l'elenco dei tratti, senza mappa.");
        }
        if (mappa.tratti().isEmpty()) {
            out.println("Nella zona non ci sono tratti registrati.");
            return;
        }
        out.println("Tratti nella zona:");
        for (MappaViabilita.TrattoSullaMappa voce : mappa.tratti()) {
            TrattoStradale tratto = voce.tratto();
            String percorso = voce.percorso().isEmpty() ? "" : "  da " + voce.percorso().get(0) + " a "
                    + voce.percorso().get(voce.percorso().size() - 1) + ", " + voce.percorso().size() + " punti";
            out.printf("  %-4d %-28s %-14s%s%n", tratto.getId(), tratto.getNome(), tratto.getStato(), percorso);
        }
    }

    private CategoriaSegnalazione chiediCategoria() {
        CategoriaSegnalazione[] categorie = CategoriaSegnalazione.values();
        for (int i = 0; i < categorie.length; i++) {
            out.printf("  %d %s%n", i + 1, categorie[i].etichetta());
        }
        String scelta = chiedi("Categoria: ");
        if (scelta.matches("[1-" + categorie.length + "]")) {
            return categorie[Integer.parseInt(scelta) - 1];
        }
        return null;
    }

    private Zona chiediZona() {
        String testo = chiedi("Zona minLon,minLat,maxLon,maxLat [invio = centro di Camerino "
                + Zona.CENTRO_CAMERINO.comeBbox() + "]: ");
        return testo.isEmpty() ? Zona.CENTRO_CAMERINO : Zona.daBbox(testo);
    }

    private long chiediNumero(String domanda) {
        return numero(chiedi(domanda));
    }

    private long numero(String testo) {
        try {
            return Long.parseLong(testo.strip());
        } catch (NumberFormatException e) {
            throw new DatiNonValidiException("«" + testo + "» non è un identificativo valido.");
        }
    }

    private boolean conferma(String domanda) {
        String risposta = chiedi(domanda + " (s/n): ").toLowerCase(Locale.ROOT);
        return risposta.equals("s") || risposta.equals("si") || risposta.equals("sì");
    }

    private String chiedi(String domanda) {
        out.print(domanda);
        out.flush();
        try {
            String riga = in.readLine();
            if (riga == null) {
                throw new FineInput();
            }
            return riga.strip();
        } catch (IOException e) {
            throw new FineInput();
        }
    }

    /** L'input è finito (per esempio Ctrl+D): si esce dal programma. */
    private static final class FineInput extends RuntimeException {

        private static final long serialVersionUID = 1L;
    }
}
