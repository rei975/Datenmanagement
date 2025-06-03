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
    private static final String DB_PASSWORD = "cat987"; //"ffo10feom";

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
            create_functions();

            createViewsAncestors("author", "Daniel Ulrich Schmitt");
            createViewDescendants(2);
            createViewFollowing("SchmittKAMM23");
            createViewPreciding("SchalerHS23");

            //createViewFollowing("SchalerHS23");
            //createViewPreciding("SchmittKAMM23");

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
        String drop3 = "DROP VIEW IF EXISTS ancestors_view1;";
        String drop4 = "DROP VIEW IF EXISTS ancestors_view2;";

        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(drop1); // Drop Edge first due to possible foreign key dependencies
            stmt.executeUpdate(drop2);
            stmt.executeUpdate(drop3);
            stmt.executeUpdate(drop4);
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

    private static void create_functions() throws SQLException {
        String sql1 =
                "CREATE OR REPLACE FUNCTION get_ancestors(start_node_id INTEGER) " +
                        "RETURNS TABLE (ancestor_id INTEGER, s_id VARCHAR, type VARCHAR, content VARCHAR) AS $$ " +
                        "BEGIN " +
                        "    RETURN QUERY " +
                        "    WITH RECURSIVE ancestor_nodes AS ( " +
                        "        SELECT e.fromId " +
                        "        FROM edge e " +
                        "        WHERE e.toId = start_node_id " +
                        "        UNION " +
                        "        SELECT e.fromId " +
                        "        FROM edge e " +
                        "        INNER JOIN ancestor_nodes an ON e.toId = an.fromId " +
                        "    ) " +
                        "    SELECT fromId AS ancestor_id, n.s_id, n.type, n.content FROM ancestor_nodes " +
                        "    INNER JOIN node n on n.id=ancestor_nodes.fromId; " +
                        "END; " +
                        "$$ LANGUAGE plpgsql;";

        String sql2 =
                "CREATE OR REPLACE FUNCTION get_descendants(start_node_id INTEGER) " +
                        "RETURNS TABLE (descendant_id INTEGER, s_id VARCHAR, type VARCHAR, content VARCHAR) AS $$ " +
                        "BEGIN " +
                        "    RETURN QUERY " +
                        "    WITH RECURSIVE descendant_nodes AS ( " +
                        "        SELECT e.toId " +
                        "        FROM edge e " +
                        "        WHERE e.fromId = start_node_id " +
                        "        UNION " +
                        "        SELECT e.toId " +
                        "        FROM edge e " +
                        "        INNER JOIN descendant_nodes dn ON e.fromId = dn.toId " +
                        "    ) " +
                        "    SELECT toId AS descendant_id, n.s_id, n.type, n.content FROM descendant_nodes" +
                        "    INNER JOIN node n on n.id=descendant_nodes.toId; " +
                        "END; " +
                        "$$ LANGUAGE plpgsql;";

        String sql3 =
                "CREATE OR REPLACE FUNCTION get_following_siblings(node_id INTEGER) " +
                        "RETURNS TABLE (sibling_id INTEGER, s_id VARCHAR, type VARCHAR, content VARCHAR) AS $$ " +
                        "BEGIN " +
                        "    RETURN QUERY " +
                        "    SELECT n2.id, n2.s_id, n2.type, n2.content " +
                        "    FROM edge e1 " +
                        "    JOIN edge e2 ON e1.fromId = e2.fromId " +
                        "    JOIN node n2 ON e2.toId = n2.id " +
                        "    WHERE e1.toId = node_id AND e2.toId > e1.toId " +
                        "    ORDER BY e2.toId; " +
                        "END; " +
                        "$$ LANGUAGE plpgsql;";

        String sql4 =
                "CREATE OR REPLACE FUNCTION get_preceding_siblings(node_id INTEGER) " +
                        "RETURNS TABLE (sibling_id INTEGER, s_id VARCHAR, type VARCHAR, content VARCHAR) AS $$ " +
                        "BEGIN " +
                        "    RETURN QUERY " +
                        "    SELECT n2.id, n2.s_id, n2.type, n2.content " +
                        "    FROM edge e1 " +
                        "    JOIN edge e2 ON e1.fromId = e2.fromId " +
                        "    JOIN node n2 ON e2.toId = n2.id " +
                        "    WHERE e1.toId = node_id AND e2.toId < e1.toId " +
                        "    ORDER BY e2.toId DESC; " +
                        "END; " +
                        "$$ LANGUAGE plpgsql;";

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql1);
            stmt.execute(sql2);
            stmt.execute(sql3);
            stmt.execute(sql4);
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

    public static void createViewsAncestors(String type, String content) {
        String query = "SELECT id FROM node WHERE type = ? AND content = ?";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, type);
            pst.setString(2, content);
            ResultSet rs = pst.executeQuery();

            int index = 1;
            while (rs.next()) {
                int id = rs.getInt("id");
                String viewName = "ancestors_view" + index;

                String viewSQL = "CREATE OR REPLACE VIEW " + viewName + " AS " +
                        "SELECT * FROM get_ancestors(" + id + ");";

                try (Statement st = connection.createStatement()) {
                    st.executeUpdate(viewSQL);
                }
                index++;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void createViewDescendants(int nodeId) {
        String viewName = "descendants_view";

        String viewSQL = "CREATE OR REPLACE VIEW " + viewName + " AS " +
                "SELECT * FROM get_descendants(" + nodeId + ");";

        try (Statement st = connection.createStatement()) {
            st.executeUpdate(viewSQL);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void createViewFollowing(String s_id) {
        String query = "SELECT id FROM node WHERE s_id = ?";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, s_id);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                int id = rs.getInt("id");
                String viewName = "following_view";

                String viewSQL = "CREATE OR REPLACE VIEW " + viewName + " AS " +
                        "SELECT * FROM get_following_siblings(" + id + ");";

                try (Statement st = connection.createStatement()) {
                    st.executeUpdate(viewSQL);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void createViewPreciding(String s_id) {
        String query = "SELECT id FROM node WHERE s_id = ?";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, s_id);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                int id = rs.getInt("id");
                String viewName = "preciding_view";

                String viewSQL = "CREATE OR REPLACE VIEW " + viewName + " AS " +
                        "SELECT * FROM get_preceding_siblings(" + id + ");";

                try (Statement st = connection.createStatement()) {
                    st.executeUpdate(viewSQL);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

}
