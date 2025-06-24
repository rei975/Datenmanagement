package org.Aufgabe3;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class SmallBibHandler extends DefaultHandler {
    private final Set<String> venues;
    private final String fileNameToWrite;
    private BufferedWriter writer;

    private boolean allowedVenue = false;
    private final StringBuilder contentBuilder = new StringBuilder();

    public SmallBibHandler(String[] venues, String fileNameToWrite) {
        this.venues = new HashSet<>(Arrays.asList(venues));
        this.fileNameToWrite = fileNameToWrite;
    }

    @Override
    public void startDocument() throws SAXException {
        System.out.println("Start document");
        try {
            writer = new BufferedWriter(new FileWriter("./src/main/java/org/Aufgabe3/my_small_bib/" + fileNameToWrite));
            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            writer.write("<!DOCTYPE dblp SYSTEM \"dblp.dtd\">\n");
            writer.write("<bib>\n");
        } catch (IOException e) {
            throw new SAXException("Error opening file for writing", e);
        }
    }

    @Override
    public void startElement(String uri, String localName, String qName, Attributes atts) throws SAXException {
        contentBuilder.setLength(0); // clear previous content

        if ("dblp".equals(qName)) return;

        String key = atts.getValue("key");
        if (key != null) {
            String[] parts = key.split("/");
            if (parts.length >= 2 && venues.contains(parts[1])) {
                allowedVenue = true;
                try {
                    writer.write("   <" + qName + " key=\"" + key + "\">\n");
                } catch (IOException e) {
                    throw new SAXException(e);
                }
            } else {
                allowedVenue = false;
            }
        }
    }

    @Override
    public void characters(char[] ch, int start, int length) {
        contentBuilder.append(ch, start, length);
    }

    @Override
    public void endElement(String uri, String localName, String qName) throws SAXException {
        if (!allowedVenue) return;

        try {
            // Skip the container nodes
            if (List.of("article", "inproceedings", "proceedings", "book", "incollection", "phdthesis",
                    "mastersthesis", "www", "person", "data", "ncollection").contains(qName)) {
                writer.write("   </" + qName + ">\n");
            } else if (!"bib".equals(qName)) {
                String content = escapeXml(contentBuilder.toString().trim());
                writer.write("      <" + qName + ">" + content + "</" + qName + ">\n");
            }
        } catch (IOException e) {
            throw new SAXException("Error writing end element", e);
        }
    }

    @Override
    public void endDocument() throws SAXException {
        try {
            writer.write("</bib>");
            writer.close();
            System.out.println("XML written to " + fileNameToWrite);
        } catch (IOException e) {
            throw new SAXException("Error finishing file write", e);
        }
    }

    private String escapeXml(String input) {
        return input.replace("&", "&amp;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
                //.replace("<", "&lt;")
                //.replace(">", "&gt;");
    }
}
