package it.unicam.cs.ids.smarttraffic.cartografia;

import it.unicam.cs.ids.smarttraffic.eccezioni.CartografiaNonDisponibileException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.ErrorHandler;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Legge l'XML dell'API OSM 0.6 e ne ricava le strade.
 *
 * <p>Nel formato OSM un nodo è un punto (id, lat, lon) e una way è una sequenza di nodi con dei
 * tag. Teniamo solo le way con il tag highway di un tipo percorribile dai veicoli: sentieri,
 * marciapiedi, edifici e simili vengono scartati.</p>
 */
public class LettoreXmlOsm {

    /** I valori del tag highway che consideriamo strade per il traffico. */
    static final Set<String> TIPI_STRADA = Set.of(
            "motorway", "trunk", "primary", "secondary", "tertiary", "unclassified", "residential",
            "living_street", "service", "road",
            "motorway_link", "trunk_link", "primary_link", "secondary_link", "tertiary_link");

    public List<StradaOsm> leggiStrade(String xml) {
        Document documento = analizza(xml);
        Map<Long, Coordinata> nodi = leggiNodi(documento);

        List<StradaOsm> strade = new ArrayList<>();
        NodeList way = documento.getElementsByTagName("way");
        for (int i = 0; i < way.getLength(); i++) {
            Element elemento = (Element) way.item(i);
            Map<String, String> tag = leggiTag(elemento);
            String tipo = tag.get("highway");
            if (tipo == null || !TIPI_STRADA.contains(tipo)) {
                continue;
            }
            List<Coordinata> percorso = new ArrayList<>();
            NodeList riferimenti = elemento.getElementsByTagName("nd");
            for (int j = 0; j < riferimenti.getLength(); j++) {
                long ref = Long.parseLong(((Element) riferimenti.item(j)).getAttribute("ref"));
                Coordinata punto = nodi.get(ref);
                if (punto != null) {
                    percorso.add(punto);
                }
            }
            if (percorso.size() >= 2) {
                strade.add(new StradaOsm(Long.parseLong(elemento.getAttribute("id")), tag.get("name"), percorso));
            }
        }
        return strade;
    }

    private Map<Long, Coordinata> leggiNodi(Document documento) {
        Map<Long, Coordinata> nodi = new HashMap<>();
        NodeList elenco = documento.getElementsByTagName("node");
        for (int i = 0; i < elenco.getLength(); i++) {
            Element nodo = (Element) elenco.item(i);
            if (nodo.hasAttribute("lat") && nodo.hasAttribute("lon")) {
                nodi.put(Long.parseLong(nodo.getAttribute("id")), new Coordinata(
                        Double.parseDouble(nodo.getAttribute("lat")), Double.parseDouble(nodo.getAttribute("lon"))));
            }
        }
        return nodi;
    }

    private Map<String, String> leggiTag(Element way) {
        Map<String, String> tag = new HashMap<>();
        NodeList figli = way.getChildNodes();
        for (int i = 0; i < figli.getLength(); i++) {
            Node figlio = figli.item(i);
            if (figlio instanceof Element elemento && elemento.getTagName().equals("tag")) {
                tag.put(elemento.getAttribute("k"), elemento.getAttribute("v"));
            }
        }
        return tag;
    }

    private Document analizza(String xml) {
        try {
            DocumentBuilderFactory fabbrica = DocumentBuilderFactory.newInstance();
            fabbrica.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            fabbrica.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            fabbrica.setExpandEntityReferences(false);
            DocumentBuilder costruttore = fabbrica.newDocumentBuilder();
            costruttore.setErrorHandler(new ErrorHandler() {
                @Override
                public void warning(SAXParseException e) {
                }

                @Override
                public void error(SAXParseException e) throws SAXException {
                    throw e;
                }

                @Override
                public void fatalError(SAXParseException e) throws SAXException {
                    throw e;
                }
            });
            return costruttore.parse(new InputSource(new StringReader(xml)));
        } catch (ParserConfigurationException | SAXException | IOException | NumberFormatException e) {
            throw new CartografiaNonDisponibileException("La risposta di OpenStreetMap non è un XML valido.", e);
        }
    }
}
