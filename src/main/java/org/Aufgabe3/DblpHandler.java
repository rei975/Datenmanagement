package org.Aufgabe3;

import org.Aufgabe3.Node;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class DblpHandler extends DefaultHandler {
    private StringBuilder contentBuilder = new StringBuilder();
    private StringBuilder xmlBuilder = new StringBuilder();

    public Node bibNode;
    private Node venueNode, yearNode, articleNode;

    private final Map<String, Node> venueMap = new HashMap<>();
    private final Map<String, Node> yearMap = new HashMap<>();

    @Override
    public void startDocument() {
        xmlBuilder.setLength(0);  // reset
        xmlBuilder.append("<bib>\n   ");
        bibNode = new Node("bib", "bib", null);
    }

    @Override
    public void startElement(String uri, String localName, String qName, Attributes atts) {
        contentBuilder.setLength(0);  // clear buffer

        if (qName.equals("bib")) return;

        String key = atts.getValue("key");
        if (key != null) {
            xmlBuilder.append("<").append(qName).append(" key=\"").append(key).append("\">\n      ");
            String[] parts = key.split("/");
            if (parts.length >= 3) {
                String venueId = parts[1];
                String articleId = parts[2];

                // Venue
                venueNode = venueMap.computeIfAbsent(venueId, id -> {
                    Node node = new Node(id, "venue", null);
                    node.setParent(bibNode);
                    bibNode.addChild(node);
                    return node;
                });

                // Artikel
                articleNode = new Node(articleId, qName, null);
            }
        }
    }

    @Override
    public void characters(char[] ch, int start, int length) {
        contentBuilder.append(ch, start, length);
    }

    @Override
    public void endElement(String uri, String localName, String qName) {
        String content = contentBuilder.toString().trim();

        // leaf
        if (!Set.of("bib", "article", "inproceedings", "proceedings", "book", "ncollection",
                "incollection", "phdthesis", "mastersthesis", "www", "person", "data").contains(qName)) {

            xmlBuilder.append("<").append(qName).append(">").append(content)
                    .append("</").append(qName).append(">\n      ");

            Node leaf = new Node(null, qName, content);
            leaf.setParent(articleNode);
            articleNode.addChild(leaf);

            // year → neue Ebene
            if (qName.equals("year")) {
                String yearKey = venueNode.s_id + "_" + content;

                yearNode = yearMap.computeIfAbsent(yearKey, id -> {
                    Node node = new Node(id, "year", null);
                    node.setParent(venueNode);
                    venueNode.addChild(node);
                    return node;
                });

                articleNode.setParent(yearNode);
                yearNode.addChild(articleNode);
            }
        } else if (!qName.equals("bib")) {
            xmlBuilder.append("</").append(qName).append(">\n   ");
        } else {
            xmlBuilder.append("</bib>");
        }
    }

    public String getXml() {
        return xmlBuilder.toString();
    }
}
