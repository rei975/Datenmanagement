package org.Aufgabe3;

import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.DefaultHandler;

import javax.xml.XMLConstants;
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

            create_functions();

            createViewsAncestors("author", "Daniel Ulrich Schmitt");
            createViewDescendants(2);
            createViewFollowing("SchmittKAMM23");
            createViewPreceding("SchalerHS23");

            //createViewFollowing("SchalerHS23");
            //createViewPreceding("SchmittKAMM23");

            System.out.println("Is the axis calculation of accel correct? "+correctness_accel());

            // ----------------------------------------------------------------------------------------
/*
            // Phase 2

            // create the file my_small_bib.xml
            //parse_xml_dblp(new String[]{"pvldb","vldb","pacmmod","sigmod","icde"}, "my_small_bib.xml");
            System.out.println("Are all publications of toy_example in my_small_bib.xml? "+are_toy_example_publications_inside());

            // parse my_small_bib.xml to construct the tree structure
            dropTables();
            createTables();
            DblpHandler handler1=parse_xml("my_small_bib/my_small_bib.xml");
            to_edge_model(handler1);

            create_view_nikolaus();

*/
            // Phase 3.1 direkt nach correctness_accel()
            test_fenster_optimierung();

            // Phase 3.2
            test_ff30();

        } catch (SQLException e) {
            e.printStackTrace();
        }
        System.out.println("Data loaded!");
    }

    public static DblpHandler parse_xml(String fileName){
        try{
            SAXParserFactory factory = SAXParserFactory.newInstance();

            // Enable DTD validation
            factory.setValidating(false);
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

    // no DTD validation, because we want just to create another xml file with the specified venues, which will be parsed again to create the tree structure
    public static SmallBibHandler parse_xml_dblp(String[] venues, String file_name_to_write){
        try{
            SAXParserFactory factory = SAXParserFactory.newInstance();
            //factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, false); // allow full DTD/entity expansion and external references
            factory.setValidating(false);
            factory.setNamespaceAware(true);

            // Disable loading external DTDs
            factory.setFeature("http://xml.org/sax/features/namespaces", false);
            factory.setFeature("http://xml.org/sax/features/validation", false);
            factory.setFeature("http://apache.org/xml/features/nonvalidating/load-dtd-grammar", false);
            factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
            SAXParser saxParser = factory.newSAXParser();

            InputStream inputStream = new FileInputStream("src/main/java/org/Aufgabe3/dblp.xml");
            SmallBibHandler handler = new SmallBibHandler(venues, file_name_to_write);

            saxParser.parse(inputStream, handler);
            return handler;

        } catch (ParserConfigurationException | SAXException e){
            e.printStackTrace();
        } catch (IOException e){
            throw new RuntimeException(e);
        }
        return null;
    }

    private static void dropTables() throws SQLException {
        String drop1 = "DROP VIEW IF EXISTS ancestors_view1;";
        String drop2 = "DROP VIEW IF EXISTS ancestors_view2;";
        String drop3 = "DROP VIEW IF EXISTS following_view;";
        String drop4 = "DROP VIEW IF EXISTS descendants_view;";
        String drop5 = "DROP VIEW IF EXISTS preceding_view;";
        String drop6 = "DROP VIEW IF EXISTS nikolaus_view;";
        String drop7 = "DROP TABLE IF EXISTS Edge;";
        String drop8 = "DROP TABLE IF EXISTS Node;";
        String drop9 = "DROP TABLE IF EXISTS accel;";
        String drop10 = "DROP TABLE IF EXISTS content;";

        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(drop1); // Drop Edge first due to possible foreign key dependencies
            stmt.executeUpdate(drop2);
            stmt.executeUpdate(drop3);
            stmt.executeUpdate(drop4);
            stmt.executeUpdate(drop5);
            stmt.executeUpdate(drop6);
            stmt.executeUpdate(drop7);
            stmt.executeUpdate(drop8);
            stmt.executeUpdate(drop9);
            stmt.executeUpdate(drop10);
        }
    }

    private static void createTables() throws SQLException {
        String createSQL1 = "CREATE TABLE IF NOT EXISTS Node(" +
                    "id INTEGER PRIMARY KEY, " +
                    "s_id VARCHAR(50), " +
                    "type VARCHAR(20), " +
                    "content VARCHAR(600)" +
                    ");";
        String createSQL2 = "CREATE TABLE IF NOT EXISTS Edge(fromId INTEGER, toId INTEGER);";
        String createSQL3 = "CREATE TABLE IF NOT EXISTS accel(" +
                "id INTEGER PRIMARY KEY," +
                "post INTEGER, " +
                "s_id VARCHAR(50), " +
                "parent INTEGER, " +
                "type VARCHAR(20)" +
                ");";
        String createSQL4 = "CREATE TABLE IF NOT EXISTS content(id INTEGER PRIMARY KEY, text VARCHAR(600));";
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(createSQL1);
            stmt.executeUpdate(createSQL2);
            stmt.executeUpdate(createSQL3);
            stmt.executeUpdate(createSQL4);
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

        String sql5="CREATE OR REPLACE FUNCTION accel(axis TEXT, node_id INTEGER)\n" +
                "RETURNS TABLE(id INTEGER, post INTEGER, s_id VARCHAR, parent INTEGER, type VARCHAR) AS $$\n" +
                "DECLARE\n" +
                "    vPre INTEGER;\n" +
                "    vPost INTEGER;\n" +
                "    vParent INTEGER;\n" +
                "BEGIN\n" +
                "    SELECT a.id, a.post, a.parent INTO vPre, vPost, vParent FROM accel a WHERE a.id = node_id;\n" +
                "\n" +
                "    IF axis = 'descendants' THEN\n" +
                "        RETURN QUERY\n" +
                "        SELECT * FROM accel a\n" +
                "        WHERE a.id > vPre AND a.post < vPost;\n" +
                "\n" +
                "    ELSIF axis = 'ancestors' THEN\n" +
                "        RETURN QUERY\n" +
                "        SELECT * FROM accel a\n" +
                "        WHERE a.id < vPre AND a.post > vPost;\n" +
                "\n" +
                "    ELSIF axis = 'following_siblings' THEN\n" +
                "        RETURN QUERY\n" +
                "        SELECT * FROM accel a\n" +
                "        WHERE a.id > vPre AND a.post > vPost\n" +
                "        AND a.parent = vParent;\n" +
                "\n" +
                "    ELSIF axis = 'preceding_siblings' THEN\n" +
                "        RETURN QUERY\n" +
                "        SELECT * FROM accel a\n" +
                "        WHERE a.id < vPre AND a.post < vPost\n" +
                "        AND a.parent = vParent;\n" +
                "\n" +
                "    ELSE\n" +
                "        RAISE EXCEPTION 'Unsupported axis: %', axis;\n" +
                "    END IF;\n" +
                "END;\n" +
                "$$ LANGUAGE plpgsql;";

        String sql6 =
                        "CREATE OR REPLACE FUNCTION get_tree_height() " +
                        "RETURNS INTEGER AS $$ " +
                        "DECLARE max_depth INTEGER; BEGIN " +
                        "WITH RECURSIVE tree_path AS ( " +
                        "    SELECT id, parent, 1 AS depth FROM accel WHERE parent IS NULL " +
                        "    UNION ALL " +
                        "    SELECT a.id, a.parent, tp.depth + 1 FROM accel a JOIN tree_path tp ON a.parent = tp.id " +
                        ") " +
                        "SELECT MAX(depth) INTO max_depth FROM tree_path; " +
                        "RETURN max_depth; END; $$ LANGUAGE plpgsql;";

        String sql7 =
                        "CREATE OR REPLACE FUNCTION accel_optimized(axis TEXT, node_id INTEGER) " +
                        "RETURNS TABLE(id INTEGER, post INTEGER, s_id VARCHAR, parent INTEGER, type VARCHAR) AS $$ " +
                        "DECLARE " +
                        "    vPre INTEGER; vPost INTEGER; vParent INTEGER; tree_height INTEGER; " +
                        "BEGIN " +
                        "    SELECT a.id, a.post, a.parent INTO vPre, vPost, vParent FROM accel a WHERE a.id = node_id; " +
                        "    IF axis = 'descendants' THEN " +
                        "        SELECT get_tree_height() INTO tree_height; " +
                        "        RETURN QUERY SELECT * FROM accel a " +
                        "        WHERE a.id > vPre AND a.id <= (vPost + tree_height) " +
                        "          AND a.post >= (vPre - tree_height) AND a.post < vPost; " +
                        "    ELSIF axis = 'ancestors' THEN " +
                        "        RETURN QUERY SELECT * FROM accel a WHERE a.id < vPre AND a.post > vPost; " +
                        "    ELSIF axis = 'following_siblings' THEN " +
                        "        RETURN QUERY SELECT * FROM accel a WHERE a.id > vPre AND a.post > vPost AND a.parent = vParent; " +
                        "    ELSIF axis = 'preceding_siblings' THEN " +
                        "        RETURN QUERY SELECT * FROM accel a WHERE a.id < vPre AND a.post < vPost AND a.parent = vParent; " +
                        "    ELSE RAISE EXCEPTION 'Unbekannte Achse: %', axis; END IF; " +
                        "END; $$ LANGUAGE plpgsql;";

        String sql8 =
                        "CREATE OR REPLACE FUNCTION accel_single_axis_ff30(\n" +
                        "    p_axis TEXT, \n" +
                        "    p_node_id INTEGER\n" +
                        ")\n" +
                        "RETURNS TABLE(\n" +
                        "    out_id INTEGER, \n" +
                        "    out_post INTEGER,\n" +
                        "    out_s_id VARCHAR,\n" +
                        "    out_parent INTEGER,\n" +
                        "    out_type VARCHAR\n" +
                        ") AS $$\n" +
                        "DECLARE\n" +
                        "    v_id INTEGER;\n" +
                        "    v_post INTEGER;\n" +
                        "    v_parent INTEGER;\n" +
                        "BEGIN\n" +
                        "    SELECT a.id, a.post, a.parent INTO v_id, v_post, v_parent \n" +
                        "    FROM accel a \n" +
                        "    WHERE a.id = p_node_id;\n" +
                        "    \n" +
                        "    IF p_axis = 'descendants' THEN\n" +
                        "        RETURN QUERY\n" +
                        "        SELECT \n" +
                        "            a.id AS out_id,\n" +
                        "            a.post AS out_post,\n" +
                        "            a.s_id AS out_s_id,\n" +
                        "            a.parent AS out_parent,\n" +
                        "            a.type AS out_type\n" +
                        "        FROM accel a\n" +
                        "        WHERE \n" +
                        "            a.id > v_id AND\n" +
                        "            a.id < (SELECT MIN(a2.id) FROM accel a2 WHERE a2.id > v_id AND a2.post > v_post)\n" +
                        "        ORDER BY a.id;\n" +
                        "    \n" +
                        "    ELSIF p_axis = 'ancestors' THEN\n" +
                        "        RETURN QUERY\n" +
                        "        SELECT \n" +
                        "            a.id AS out_id,\n" +
                        "            a.post AS out_post,\n" +
                        "            a.s_id AS out_s_id,\n" +
                        "            a.parent AS out_parent,\n" +
                        "            a.type AS out_type\n" +
                        "        FROM accel a\n" +
                        "        WHERE \n" +
                        "            a.post > v_post AND\n" +
                        "            a.id < v_id\n" +
                        "        ORDER BY a.post DESC;\n" +
                        "    \n" +
                        "    ELSE\n" +
                        "        RAISE EXCEPTION 'Unbekannte Achse: %', p_axis;\n" +
                        "    END IF;\n" +
                        "END;\n" +
                        "$$ LANGUAGE plpgsql;";

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql1);
            stmt.execute(sql2);
            stmt.execute(sql3);
            stmt.execute(sql4);
            stmt.execute(sql5);
            stmt.execute(sql6);
            stmt.execute(sql7);
            stmt.execute(sql8);
        }
    }

    // 2. Neue Testmethode für Phase 3.1
    private static void test_fenster_optimierung() throws SQLException {
        System.out.println("\n=== Phase 3.1 - Fenstergrößen-Optimierung ===");

        // Test für descendants (Knoten-ID 2)
        String testDescendants = """
        SELECT 
            (SELECT COUNT(*) FROM accel('descendants', 2)) AS original_count,
            (SELECT COUNT(*) FROM accel_optimized('descendants', 2)) AS optimized_count,
            (SELECT NOT EXISTS (
                (SELECT id FROM accel('descendants', 2) EXCEPT SELECT id FROM accel_optimized('descendants', 2))
                UNION
                (SELECT id FROM accel_optimized('descendants', 2) EXCEPT SELECT id FROM accel('descendants', 2))
            )) AS is_correct
        """;

        // Test für ancestors (Knoten-ID 4)
        String testAncestors = """
        SELECT 
            (SELECT COUNT(*) FROM accel('ancestors', 4)) AS original_count,
            (SELECT COUNT(*) FROM accel_optimized('ancestors', 4)) AS optimized_count,
            (SELECT NOT EXISTS (
                (SELECT id FROM accel('ancestors', 4) EXCEPT SELECT id FROM accel_optimized('ancestors', 4))
                UNION
                (SELECT id FROM accel_optimized('ancestors', 4) EXCEPT SELECT id FROM accel('ancestors', 4))
            )) AS is_correct
        """;

        try (Statement stmt = connection.createStatement()) {
            // Test descendants
            ResultSet rs = stmt.executeQuery(testDescendants);
            if (rs.next()) {
                System.out.println("Test für descendants (Knoten 2):");
                System.out.println("Originale Knoten: " + rs.getInt("original_count"));
                System.out.println("Optimierte Knoten: " + rs.getInt("optimized_count"));
                System.out.println("Ergebnisse identisch? " + rs.getBoolean("is_correct"));
            }

            // Test ancestors
            rs = stmt.executeQuery(testAncestors);
            if (rs.next()) {
                System.out.println("Test für ancestors (Knoten 4):");
                System.out.println("Originale Knoten: " + rs.getInt("original_count"));
                System.out.println("Optimierte Knoten: " + rs.getInt("optimized_count"));
                System.out.println("Ergebnisse identisch? " + rs.getBoolean("is_correct"));
            }
        }
    }

    // 2. Neue Testmethode für Phase 3.2
    private static void test_ff30() throws SQLException {
        System.out.println("\n=== Phase 3.2 - Single-Axis-Zugriff (FF30) ===");

        // Test für descendants (Knoten-ID 2)
        String testDescendants = """
        SELECT 
            (SELECT COUNT(*) FROM accel_optimized('descendants', 2)) = 
            (SELECT COUNT(*) FROM accel_single_axis_ff30('descendants', 2)) AS is_correct
        """;

        // Test für ancestors (Knoten-ID 4)
        String testAncestors = """
        SELECT 
            (SELECT COUNT(*) FROM accel_optimized('ancestors', 4)) = 
            (SELECT COUNT(*) FROM accel_single_axis_ff30('ancestors', 4)) AS is_correct
        """;

        try (Statement stmt = connection.createStatement()) {
            // Test descendants
            ResultSet rs = stmt.executeQuery(testDescendants);
            if (rs.next()) {
                System.out.println("Single-Axis (descendants) korrekt? " + rs.getBoolean("is_correct"));
            }

            // Test ancestors
            rs = stmt.executeQuery(testAncestors);
            if (rs.next()) {
                System.out.println("Single-Axis (ancestors) korrekt? " + rs.getBoolean("is_correct"));
            }
        }
    }

    public static void to_edge_model(DblpHandler handler) throws SQLException {
        Node rootNode=handler.bibNode;

        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("<bib>\n   ");

        assignIdsDFS_insert(rootNode, new int[]{0}, xmlBuilder);
        assign_postorder_insert(rootNode, new int[]{0});

        xmlBuilder.append("\b\b\b</bib>");
        //System.out.println(xmlBuilder.toString()); // to prove correctness of parsing (after the structure change)
    }
    private static final Set<String> allowedTypes = Set.of(
            "article", "inproceedings", "proceedings", "book",
            "ncollection","incollection", "phdthesis", "mastersthesis", "www",
            "person", "data"
    );

    private static void assignIdsDFS_insert(Node node, int[] counter, StringBuilder xml) throws SQLException {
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
                assignIdsDFS_insert(child, counter, xml);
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

    private static void assign_postorder_insert(Node node, int[] counter) throws SQLException {

        if (node.children != null) {
            for (Node child : node.children) {
                assign_postorder_insert(child, counter);
            }
        }

        node.post = counter[0]++;
        insertIntoAccel(node);
        insertIntoContent(node);

        if (node.parent == null) return;
    }

    private static void insertNodeIntoDatabase(Node node) throws SQLException {
        String sql= "INSERT INTO node (id, s_id, type, content) VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, node.id);
            stmt.setString(2, node.s_id);
            stmt.setString(3, node.type);
            stmt.setString(4, node.content);
            stmt.executeUpdate();
        }
    }

    private static void insertEdgeIntoDatabase(Node toNode) throws SQLException {
        String sql="INSERT INTO edge (fromId, toId) VALUES (?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, toNode.parent.id);
            stmt.setInt(2, toNode.id);
            stmt.executeUpdate();
        }
    }

    private static void insertIntoAccel(Node node) throws SQLException {
        String sql="INSERT INTO accel (id, post, s_id, parent, type) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, node.id);
            stmt.setInt(2, node.post);
            stmt.setString(3, node.s_id);
            if(node.parent==null) // bib node does not have a parent
                stmt.setNull(4, java.sql.Types.INTEGER);
            else
                stmt.setInt(4, node.parent.id);
            stmt.setString(5, node.type);
            stmt.executeUpdate();
        }
    }

    private static void insertIntoContent(Node node) throws SQLException {
        String sql="INSERT INTO content (id, text) VALUES (?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, node.id);
            stmt.setString(2, node.content);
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

    public static void createViewPreceding(String s_id) {
        String query = "SELECT id FROM node WHERE s_id = ?";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, s_id);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                int id = rs.getInt("id");
                String viewName = "preceding_view";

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

    public static void create_view_nikolaus() throws SQLException{
        String sql="CREATE OR REPLACE VIEW nikolaus_view AS\n" +
                "WITH author_publications AS (\n" +
                "    SELECT id\n" +
                "    FROM node\n" +
                "    WHERE content = 'Nikolaus Augsten'\n" +
                "),\n" +
                "venues AS (\n" +
                "    SELECT \n" +
                "        ap.id AS pub_id,\n" +
                "        ga.s_id AS venue\n" +
                "    FROM author_publications ap\n" +
                "    JOIN get_ancestors(ap.id) ga\n" +
                "        ON ga.type = 'venue'\n" +
                ")\n" +
                "SELECT \n" +
                "    venue,\n" +
                "    COUNT(*) AS publication_count\n" +
                "FROM venues\n" +
                "GROUP BY venue\n" +
                "ORDER BY publication_count DESC;";

        Statement st = connection.createStatement();
        st.executeUpdate(sql);
    }

    private static boolean are_toy_example_publications_inside(){
        try (BufferedReader reader = new BufferedReader(new FileReader("./src/main/java/org/Aufgabe3/my_small_bib/my_small_bib.xml"))) {
            String line;
            boolean publ1=false;
            boolean publ2=false;
            boolean publ3=false;
            boolean publ4=false;

            while ((line = reader.readLine()) != null) {
                if (line.contains("key=\"journals/pvldb/SchmittKAMM23\"")) {
                    publ1=true;
                } else if(line.contains("key=\"conf/sigmod/HutterAK0L22\"")){
                    publ2=true;
                } else if(line.contains("key=\"journals/pacmmod/ThielKAHMS23\"")){
                    publ3=true;
                } else if(line.contains("key=\"journals/pvldb/SchalerHS23\"")){
                    publ4=true;
                }
            }
            return publ1 && publ2 && publ3 && publ4;

        } catch (IOException e) {
            e.printStackTrace();
        }

        return false;
    }

    private static boolean correctness_accel() throws SQLException{
        boolean ancestors_same=false;
        boolean descendants_same=false;
        boolean followings_same=false;
        boolean precedings_same=false;

        String sql_ancestors = """
            (
              (SELECT ancestor_id FROM ancestors_view1)
              EXCEPT
              (SELECT id FROM accel('ancestors', 4))
            )
            UNION
            (
              (SELECT id FROM accel('ancestors', 4))
              EXCEPT
              (SELECT ancestor_id FROM ancestors_view1)
            );
        """;

        String sql_descendants="(\n" +
                "  (SELECT descendant_id FROM descendants_view)\n" +
                "  EXCEPT\n" +
                "  (SELECT id FROM accel('descendants', 2))\n" +
                ")\n" +
                "UNION\n" +
                "(\n" +
                "  (SELECT id FROM accel('descendants', 2))\n" +
                "  EXCEPT\n" +
                "  (SELECT descendant_id FROM descendants_view)\n" +
                ");";

        String sql_following="(\n" +
                "  (SELECT sibling_id FROM following_view)\n" +
                "  EXCEPT\n" +
                "  (SELECT id FROM accel('following_siblings', 3))\n" +
                ")\n" +
                "UNION\n" +
                "(\n" +
                "  (SELECT id FROM accel('following_siblings', 3))\n" +
                "  EXCEPT\n" +
                "  (SELECT sibling_id FROM following_view)\n" +
                ");";

        String sql_preceding="(\n" +
                "  (SELECT sibling_id FROM preceding_view)\n" +
                "  EXCEPT\n" +
                "  (SELECT id FROM accel('preceding_siblings', 18))\n" +
                ")\n" +
                "UNION\n" +
                "(\n" +
                "  (SELECT id FROM accel('preceding_siblings', 18))\n" +
                "  EXCEPT\n" +
                "  (SELECT sibling_id FROM preceding_view)\n" +
                ");";

        try (PreparedStatement stmt = connection.prepareStatement(sql_ancestors);
             ResultSet rs = stmt.executeQuery()) {
            ancestors_same=!rs.next(); // true if result set is empty, which means the queries have same results
        }
        try (PreparedStatement stmt = connection.prepareStatement(sql_descendants);
             ResultSet rs = stmt.executeQuery()) {
            descendants_same=!rs.next();
        }
        try (PreparedStatement stmt = connection.prepareStatement(sql_following);
             ResultSet rs = stmt.executeQuery()) {
            followings_same=!rs.next();
        }
        try (PreparedStatement stmt = connection.prepareStatement(sql_preceding);
             ResultSet rs = stmt.executeQuery()) {
            precedings_same=!rs.next();
        }
        return ancestors_same && descendants_same && followings_same && precedings_same;
    }

}
