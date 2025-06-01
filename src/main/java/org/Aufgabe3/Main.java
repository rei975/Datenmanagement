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
import java.util.*;
import java.io.FileWriter;
import java.io.IOException;

public class Main {

    private static final String DB_HOST = "localhost";
    private static final String DB_NAME = "Datenmanagement_3";
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "ffo10feom";

    private static Connection connection;
    public static void main(String[] args) {
        String url = "jdbc:postgresql://" + DB_HOST + "/" + DB_NAME;

        try (Connection conn = DriverManager.getConnection(url, DB_USER, DB_PASSWORD)) {
            connection = conn;

            // Phase 1
            dropTables();
            createTables();
            DblpHandler handler = parse_xml("toy_example.txt");
            to_edge_model(handler);

            // Phase 1 Punkt 2
            calculateXPathAxes();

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

    public static void calculateXPathAxes() throws SQLException {
        // i. Ancestor für "Daniel Ulrich Schmitt"
        System.out.println("Ancestors of 'Daniel Ulrich Schmitt':");
        List<Integer> ancestors = getAncestors("Daniel Ulrich Schmitt");
        printNodes(ancestors);

        // ii. Descendants für VLDB 2023 (id=2)
        System.out.println("\nDescendants of VLDB 2023 (id=2):");
        List<Integer> descendants = getDescendants(2);
        printNodes(descendants);

        // iii. Siblings für SchmittKAMM23 und SchalerHS23
        System.out.println("\nFollowing siblings of SchmittKAMM23:");
        List<Integer> followingSiblings = getFollowingSiblings("SchmittKAMM23");
        printNodes(followingSiblings);

        System.out.println("\nPreceding siblings of SchalerHS23:");
        List<Integer> precedingSiblings = getPrecedingSiblings("SchalerHS23");
        printNodes(precedingSiblings);
    }

    private static List<Integer> getAncestors(String authorName) throws SQLException {
        List<Integer> ancestors = new ArrayList<>();
        String sql = "WITH RECURSIVE ancestor_nodes AS (" +
                "  SELECT n.id, e.fromId FROM node n " +
                "  JOIN edge e ON n.id = e.toId " +
                "  WHERE n.content = ? " +
                "  UNION " +
                "  SELECT n.id, e.fromId FROM node n " +
                "  JOIN edge e ON n.id = e.toId " +
                "  JOIN ancestor_nodes an ON n.id = an.fromId" +
                ") SELECT id FROM ancestor_nodes";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, authorName);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                ancestors.add(rs.getInt("id"));
            }
        }
        return ancestors;
    }

    private static List<Integer> getDescendants(int nodeId) throws SQLException {
        List<Integer> descendants = new ArrayList<>();
        String sql = "WITH RECURSIVE descendant_nodes AS (" +
                "  SELECT toId FROM edge WHERE fromId = ? " +
                "  UNION " +
                "  SELECT e.toId FROM edge e " +
                "  JOIN descendant_nodes dn ON e.fromId = dn.toId" +
                ") SELECT toId FROM descendant_nodes";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, nodeId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                descendants.add(rs.getInt("toId"));
            }
        }
        return descendants;
    }

    private static List<Integer> getFollowingSiblings(String s_id) throws SQLException {
        List<Integer> siblings = new ArrayList<>();
        String sql = "SELECT n2.id FROM node n1 " +
                "JOIN edge e1 ON n1.id = e1.toId " +
                "JOIN edge e2 ON e1.fromId = e2.fromId " +
                "JOIN node n2 ON e2.toId = n2.id " +
                "WHERE n1.s_id = ? AND e2.toId > e1.toId " +
                "ORDER BY e2.toId";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, s_id);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                siblings.add(rs.getInt("id"));
            }
        }
        return siblings;
    }

    private static List<Integer> getPrecedingSiblings(String s_id) throws SQLException {
        List<Integer> siblings = new ArrayList<>();
        String sql = "SELECT n2.id FROM node n1 " +
                "JOIN edge e1 ON n1.id = e1.toId " +
                "JOIN edge e2 ON e1.fromId = e2.fromId " +
                "JOIN node n2 ON e2.toId = n2.id " +
                "WHERE n1.s_id = ? AND e2.toId < e1.toId " +
                "ORDER BY e2.toId DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, s_id);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                siblings.add(rs.getInt("id"));
            }
        }
        return siblings;
    }

    private static void printNodes(List<Integer> nodeIds) throws SQLException {
        String sql = "SELECT id, s_id, type, content FROM node WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            for (int id : nodeIds) {
                stmt.setInt(1, id);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    System.out.printf("ID: %d, s_id: %s, type: %s, content: %s%n",
                            rs.getInt("id"),
                            rs.getString("s_id"),
                            rs.getString("type"),
                            rs.getString("content"));
                }
            }
        }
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
