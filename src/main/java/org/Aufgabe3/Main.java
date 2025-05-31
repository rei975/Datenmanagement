package org.Aufgabe3;

import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.DefaultHandler;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import java.io.*;
import java.sql.*;
import java.util.Arrays;
import java.util.Random;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Set;

public class Main {

    private static final String DB_HOST = "localhost";
    private static final String DB_NAME = "Datenmanagement_3";
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "cat987";

    private static Connection connection;
    public static void main(String[] args) {
        String url = "jdbc:postgresql://" + DB_HOST + "/" + DB_NAME;

        try (Connection conn = DriverManager.getConnection(url, DB_USER, DB_PASSWORD)) {
            connection=conn;

            // Phase 1

            dropTables();
            createTables();
            DblpHandler handler=parse_xml("toy_example.txt");
            to_edge_model(handler);


        } catch (SQLException e) {
            e.printStackTrace();
        }
        System.out.println("Data loaded!");
    }

    public static DblpHandler parse_xml(String fileName){
        try{
            SAXParserFactory factory = SAXParserFactory.newInstance();

            // Enable DTD validation
            factory.setValidating(true);
            factory.setNamespaceAware(false);

            SAXParser saxParser = factory.newSAXParser();

            XMLReader reader = saxParser.getXMLReader();
            reader.setErrorHandler(new DefaultHandler());

            // needed to add the following to dblp.dtd in order to integrate it with SAX parser:
            //       <?xml version="1.0" encoding="UTF-8"?>
            //       <!DOCTYPE dblp SYSTEM "dblp.dtd">

            reader.setEntityResolver((publicId, systemId) -> {
                if (systemId.endsWith("dblp.dtd")) {
                    return new InputSource(new FileReader("./src/main/java/org/Aufgabe3/dblp.dtd"));
                }
                return null;
            });

            DblpHandler handler = new DblpHandler();
            reader.setContentHandler(handler);
            reader.parse("file:./src/main/java/org/Aufgabe3/"+fileName);

            return handler;
        } catch (ParserConfigurationException | SAXException e){
            e.printStackTrace();
        } catch (IOException e){
            throw new RuntimeException(e);
        }
        return null;
    }

    private static void dropTables() throws SQLException {
        String drop1 = "DROP TABLE IF EXISTS Edge;";
        String drop2 = "DROP TABLE IF EXISTS Node;";

        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(drop1); // Drop Edge first due to possible foreign key dependencies
            stmt.executeUpdate(drop2);
        }
    }

    private static void createTables() throws SQLException {
        String createSQL1 = "CREATE TABLE IF NOT EXISTS Node(" +
                    "id INTEGER PRIMARY KEY, " +
                    "s_id VARCHAR(60), " +
                    "type VARCHAR(20), " +
                    "content VARCHAR(700)" +
                    ");";
        String createSQL2 = "CREATE TABLE IF NOT EXISTS Edge(fromId INTEGER, toId INTEGER);";
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(createSQL1);
            stmt.executeUpdate(createSQL2);
        }
    }

    public static void to_edge_model(DblpHandler handler) throws SQLException {
        Node rootNode = handler.bibNode;
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("<bib>\n   ");

        assignIdsDFS_insert_returnTreeStructureXML(rootNode, new int[]{0}, xmlBuilder);

        xmlBuilder.append("\b\b\b</bib>");
        System.out.println(xmlBuilder.toString()); // to prove correctness of parsing (after the structure change)
    }

    private static final Set<String> allowedTypes = Set.of(
            "article", "inproceedings", "proceedings", "book",
            "ncollection", "phdthesis", "mastersthesis", "www",
            "person", "data"
    );

    private static void assignIdsDFS_insert_returnTreeStructureXML(Node node, int[] counter, StringBuilder xml) throws SQLException {
        if (node == null) return;

        node.id = counter[0]++;
        insertNodeIntoDatabase(node);
        if (node.id > 0) {
            insertEdgeIntoDatabase(node);
        }

        if (node.type.equals("venue")) {
            xml.append("<").append(node.s_id).append(">\n      ");
        } else if (node.type.equals("year") && node.content==null) {
            xml.append("<").append(node.s_id).append(">\n         ");
        } else if (allowedTypes.contains(node.type)) {
            xml.append("<").append(node.s_id).append(">\n            ");
        } else if (node.s_id == null) {
            xml.append("<").append(node.type).append(">")
                    .append(node.content)
                    .append("</").append(node.type).append(">\n            ");
        }

        if (node.children != null) {
            for (Node child : node.children) {
                assignIdsDFS_insert_returnTreeStructureXML(child, counter, xml);
            }
        }

        if (node.type.equals("venue")) {
            xml.append("\b\b\b</").append(node.s_id).append(">\n   ");
        } else if (node.type.equals("year") && node.content==null) {
            xml.append("\b\b\b</").append(node.s_id).append(">\n      ");
        } else if (allowedTypes.contains(node.type)) {
            xml.append("\b\b\b</").append(node.s_id).append(">\n         ");
        }
    }

    private static void insertNodeIntoDatabase(Node node) throws SQLException {
        String sql = "INSERT INTO node (id, s_id, type, content) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, node.id);
            stmt.setString(2, node.s_id);
            stmt.setString(3, node.type);
            stmt.setString(4, node.content);
            stmt.executeUpdate();
        }
    }

    private static void insertEdgeIntoDatabase(Node toNode) throws SQLException {
        String sql = "INSERT INTO edge (fromId, toId) VALUES (?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, toNode.parent.id);
            stmt.setInt(2, toNode.id);
            stmt.executeUpdate();
        }
    }



}
