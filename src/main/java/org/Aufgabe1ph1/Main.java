package org.Aufgabe1ph1;

import java.sql.*;
import java.util.Random;

public class Main {

    private static final String DB_HOST = "localhost";
    private static final String DB_NAME = "Datenmanagement_1";
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = System.getenv("password");

    public static void main(String[] args) {
        String url = "jdbc:postgresql://" + DB_HOST + "/" + DB_NAME;

        try (Connection conn = DriverManager.getConnection(url, DB_USER, DB_PASSWORD)) {
            dropTables(conn);
            createTables(conn);

            // SQL statements won't be committed automatically, need to call conn.commit(); to save changes permanently
            // you can roll back a transaction using conn.rollback()
            conn.setAutoCommit(false);

            insert_into_h_toy(conn);
            insert_into_v_toy_string(conn);
            insert_into_v_toy_int(conn);
            insert_into_v_toy_null(conn);

            conn.commit(); // permanently saves all changes made in the current database transaction

            createView_v2h(conn);
            createToyAllView(conn);
            conn.commit();

            generate(conn, 200, 0.5, 5);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        System.out.println("Data loaded!");
    }

    private static void dropTables(Connection connection) throws SQLException {
        String dropSQL1 = "DROP VIEW IF EXISTS v2h_toy";
        String dropSQL2 = "DROP VIEW IF EXISTS v_toy_all";
        String dropSQL3 = "DROP TABLE IF EXISTS h_toy";
        String dropSQL4 = "DROP TABLE IF EXISTS v_toy_string";
        String dropSQL5 = "DROP TABLE IF EXISTS v_toy_int";
        String dropSQL6 = "DROP TABLE IF EXISTS v_toy_null";
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(dropSQL1);
            stmt.executeUpdate(dropSQL2);
            stmt.executeUpdate(dropSQL3);
            stmt.executeUpdate(dropSQL4);
            stmt.executeUpdate(dropSQL5);
            stmt.executeUpdate(dropSQL6);
        }
    }

    private static void createTables(Connection connection) throws SQLException {
        String createSQL1 = "CREATE TABLE h_toy (" +
                "oid INT PRIMARY KEY, " +
                "a1 VARCHAR(10), " +
                "a2 VARCHAR(10), " +
                "a3 INT)";
        String createSQL2 = "CREATE TABLE v_toy_string (" +
                "oid INT, " +
                "key VARCHAR(10), " +
                "val VARCHAR(10))";
        String createSQL3 = "CREATE TABLE v_toy_int (" +
                "oid INT, " +
                "key VARCHAR(10), " +
                "val INT)";
        String createSQL4 = "CREATE TABLE v_toy_null (" +
                "oid INT, " +
                "key VARCHAR(10), " +
                "val VARCHAR(10))";
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(createSQL1);
            stmt.executeUpdate(createSQL2);
            stmt.executeUpdate(createSQL3);
            stmt.executeUpdate(createSQL4);
        }
    }

    private static void insert_into_h_toy(Connection conn) {
        String sql = "INSERT INTO h_toy (oid, a1, a2, a3) VALUES (?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, 1);
            pstmt.setString(2, "a");
            pstmt.setString(3, "b");
            pstmt.setNull(4, Types.INTEGER);
            pstmt.addBatch();

            pstmt.setInt(1, 2);
            pstmt.setNull(2, Types.VARCHAR);
            pstmt.setString(3, "c");
            pstmt.setInt(4, 2);
            pstmt.addBatch();

            pstmt.setInt(1, 3);
            pstmt.setNull(2, Types.VARCHAR);
            pstmt.setNull(3, Types.VARCHAR);
            pstmt.setInt(4, 3);
            pstmt.addBatch();

            pstmt.setInt(1, 4);
            pstmt.setNull(2, Types.VARCHAR);
            pstmt.setNull(3, Types.VARCHAR);
            pstmt.setNull(4, Types.INTEGER);  // FIXED
            pstmt.addBatch();

            pstmt.executeBatch();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void insert_into_v_toy_string(Connection conn) {
        String sql = "INSERT INTO v_toy_string (oid, key, val) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, 1);
            pstmt.setString(2, "a1");
            pstmt.setString(3, "a");
            pstmt.addBatch();

            pstmt.setInt(1, 1);
            pstmt.setString(2, "a2");
            pstmt.setString(3, "b");
            pstmt.addBatch();

            pstmt.setInt(1, 2);
            pstmt.setString(2, "a2");
            pstmt.setString(3, "c");
            pstmt.addBatch();

            pstmt.setInt(1, 4);
            pstmt.setString(2, "a1");
            pstmt.setString(3, null);
            pstmt.addBatch();

            pstmt.setInt(1, 4);
            pstmt.setString(2, "a2");
            pstmt.setString(3, null);
            pstmt.addBatch();

            pstmt.executeBatch();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    private static void insert_into_v_toy_null(Connection conn) {
        String sql = "INSERT INTO v_toy_null (oid, key, val) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, 4);
            pstmt.setString(2, null);
            pstmt.setString(3, null);
            pstmt.addBatch();

            pstmt.executeBatch();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    private static void insert_into_v_toy_int(Connection conn) {
        String sql = "INSERT INTO v_toy_int (oid, key, val) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, 2);
            pstmt.setString(2, "a3");
            pstmt.setInt(3, 2);
            pstmt.addBatch();

            pstmt.setInt(1, 3);
            pstmt.setString(2, "a3");
            pstmt.setInt(3, 3);
            pstmt.addBatch();

            pstmt.setInt(1, 4);
            pstmt.setString(2, "a3");
            pstmt.setNull(3, java.sql.Types.INTEGER);
            pstmt.addBatch();

            pstmt.executeBatch();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

//        CREATE VIEW v2h_toy AS
//        SELECT v0.oid, v1.val AS a1, v2.val AS a2, v3.val AS a3
//        FROM (SELECT DISTINCT oid FROM v_toy_string UNION SELECT DISTINCT oid FROM v_toy_int) AS v0
//        LEFT OUTER JOIN v_toy_string AS v1 ON (V0.oid = v1.oid AND v1.key = 'a1')
//        LEFT OUTER JOIN v_toy_string AS v2 ON (V0.oid = v2.oid AND v2.key = 'a2')
//        LEFT OUTER JOIN v_toy_int AS v3 ON (V0.oid = v3.oid AND v3.key = 'a3');
    private static void createView_v2h(Connection connection) {
        String sql = "CREATE VIEW v2h_toy AS " +
                "SELECT v0.oid, v1.val AS a1, v2.val AS a2, v3.val AS a3 " +
                "FROM (SELECT DISTINCT oid FROM v_toy_string UNION SELECT DISTINCT oid FROM v_toy_int) AS v0 " +
                "LEFT OUTER JOIN v_toy_string AS v1 ON (v0.oid = v1.oid AND v1.key = 'a1') " +
                "LEFT OUTER JOIN v_toy_string AS v2 ON (v0.oid = v2.oid AND v2.key = 'a2') " +
                "LEFT OUTER JOIN v_toy_int AS v3 ON (v0.oid = v3.oid AND v3.key = 'a3')";

        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(sql);
            System.out.println("View v2h_toy created.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

//    CREATE VIEW v_toy_all AS
//    SELECT
//            oid,
//            key,
//    val AS val_string,
//    NULL::integer AS val_int
//    FROM v_toy_string
//    UNION ALL
//    SELECT
//            oid,
//            key,
//    NULL::varchar(10) AS val_string,
//    val AS val_int
//    FROM v_toy_int;

    private static void createToyAllView(Connection connection) {
         String createSQL = "CREATE VIEW v_toy_all AS \n" +
                 "SELECT oid, key, val AS val_combined FROM v_toy_string \n" +
                 "WHERE val IS NOT null  \n" +
                 "UNION \n" +
                 "SELECT oid, key, val::varchar(10) AS val_combined FROM v_toy_int \n" +
                 "WHERE val IS NOT null \n" +
                 "UNION \n" +
                 "SELECT oid, key, val AS val_combined " +
                 "FROM v_toy_null\n" +
                 "ORDER BY oid ASC";

        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(createSQL);
            System.out.println("View v_toy_all created.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void generate(Connection connection, int num_tuples, double sparsity, int num_attributes) throws SQLException {
        final int MAX_REPETITIONS = 5;

        if (num_attributes <= 0 || num_attributes > 1600) {
            throw new IllegalArgumentException("num_attributes must be > 0 and <= 1600.");
        }
        if (sparsity < 0.0 || sparsity > 1.0) {
            throw new IllegalArgumentException("sparsity must be between 0 and 1 (inclusive).");
        }

        Random random = new Random();
        Statement stmt = connection.createStatement();

        stmt.executeUpdate("DROP TABLE IF EXISTS h");

        StringBuilder createSQL = new StringBuilder("CREATE TABLE h (oid INT PRIMARY KEY");
        for (int i = 1; i <= num_attributes; i++) {
            createSQL.append(", a").append(i).append(" VARCHAR(10)");
            if ((i+1)%2==0 && (i+1)<=num_attributes){
                createSQL.append(", a").append(i+1).append(" INT");
                i++;
            }
        }
        createSQL.append(")");
        stmt.executeUpdate(createSQL.toString());

        StringBuilder columns = new StringBuilder("oid");
        for (int i = 1; i <= num_attributes; i++) {
            columns.append(", a").append(i);
        }

        StringBuilder placeholders = new StringBuilder("?");
        for (int i = 1; i <= num_attributes; i++) {
            placeholders.append(", ?");
        }

        String insertSQL = "INSERT INTO h (" + columns + ") VALUES (" + placeholders + ")";

        try (PreparedStatement pstmt = connection.prepareStatement(insertSQL)){
            for (int i = 1; i <= num_tuples; i++) {
                pstmt.setInt(1, i); // oid
                for (int j = 1; j <= num_attributes; j++) {
                    if (random.nextDouble() < sparsity) {
                        if (j%2==0)
                            pstmt.setNull(j + 1, Types.INTEGER);
                        else
                            pstmt.setNull(j + 1, Types.VARCHAR);
                    } else {
                        if (j%2==0){
                            int generatedInt;
                            do {
                                generatedInt = random.nextInt(1, 100);
                            } while (countOccurrences(connection, "a" + j, generatedInt) >= MAX_REPETITIONS);
                            pstmt.setInt(j + 1, generatedInt);
                        } else
                            pstmt.setString(j + 1, "val" + i + "_" + j);
                    }
                }
                pstmt.addBatch();
            }
            pstmt.executeBatch();
        }
        connection.commit();
    }

    private static int countOccurrences(Connection connection, String columnName, int value) throws SQLException {
        String query = "SELECT COUNT(*) FROM h WHERE " + columnName + " ="+value;
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }
}