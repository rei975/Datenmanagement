package org.Aufgabe1ph1;

import java.sql.*;
import java.util.ArrayList;
import java.util.Random;
import java.util.Comparator;

public class Main {

    private static final String DB_HOST = "localhost";
    private static final String DB_NAME = "Datenmanagement_1";
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "cat987";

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

            generate(conn, 1000, 0.8, 9); // table name: h

            h2v(conn, "h");
            conn.commit();
            v2h(conn, "h2v_string", "h2v_int", null);
            conn.commit();

            benchmark(conn);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        System.out.println("Data loaded!");
    }

    private static void dropTables(Connection connection) throws SQLException {
        String dropSQL1 = "DROP VIEW IF EXISTS v2h_toy";
        String dropSQL2 = "DROP VIEW IF EXISTS v_toy_all";
        String dropSQL3 = "DROP VIEW IF EXISTS v2h_string_int";
        String dropSQL4 = "DROP TABLE IF EXISTS h2v_string";
        String dropSQL5 = "DROP TABLE IF EXISTS h2v_int";
        String dropSQL6 = "DROP TABLE IF EXISTS h2v_all";
        String dropSQL7 = "DROP TABLE IF EXISTS h_toy";
        String dropSQL8 = "DROP TABLE IF EXISTS v_toy_string";
        String dropSQL9 = "DROP TABLE IF EXISTS v_toy_int";
        String dropSQL10 = "DROP TABLE IF EXISTS v_toy_null";
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(dropSQL1);
            stmt.executeUpdate(dropSQL2);
            stmt.executeUpdate(dropSQL3);
            stmt.executeUpdate(dropSQL4);
            stmt.executeUpdate(dropSQL5);
            stmt.executeUpdate(dropSQL6);
            stmt.executeUpdate(dropSQL7);
            stmt.executeUpdate(dropSQL8);
            stmt.executeUpdate(dropSQL9);
            stmt.executeUpdate(dropSQL10);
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
            //System.out.println("View v2h_toy created.");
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
            //System.out.println("View v_toy_all created.");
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
            createSQL.append(", a").append(i).append(" VARCHAR(15)");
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

    private static void h2v(Connection conn, String table_name) throws SQLException{
        DatabaseMetaData metaData = conn.getMetaData();
        ResultSet columns = metaData.getColumns(null, null, table_name, null);

        ArrayList<String> instructions_int = new ArrayList<>();
        ArrayList<String> instructions_string = new ArrayList<>();
        ArrayList<String> attr_names_int = new ArrayList<>();
        ArrayList<String> attr_names_string = new ArrayList<>();

        columns.next(); // let out the first attribute "oid" with a primary key
        String oid = columns.getString("COLUMN_NAME");

        instructions_string.add("CREATE TABLE h2v_string AS ");
        instructions_int.add("CREATE TABLE h2v_int AS ");
        int count = 0;
        while (columns.next()) {
            String attr_name = columns.getString("COLUMN_NAME");
            //String columnType = columns.getString("TYPE_NAME");
            int attr_type = columns.getInt("DATA_TYPE");
            if (attr_type==4){ // int
                attr_names_int.add(attr_name);

                instructions_int.add("SELECT oid, CAST(\'"+attr_name+"\' AS character varying(15)) AS key,"+attr_name+" AS val FROM "+table_name+" WHERE "+attr_name+" IS NOT NULL ");
                instructions_int.add(" UNION ");
            } else if (attr_type==12){ //varchar
                attr_names_string.add(attr_name);

                instructions_string.add("SELECT oid, CAST(\'"+attr_name+"\' AS character varying(15)) AS key,"+attr_name+" AS val FROM "+table_name+" WHERE "+attr_name+" IS NOT NULL ");
                instructions_string.add(" UNION ");
            }
            count++;
        }

        instructions_string.add(" SELECT * FROM (SELECT "+oid+" FROM "+table_name+" WHERE ");
        instructions_int.add(" SELECT * FROM (SELECT "+oid+" FROM "+table_name+" WHERE ");

        ArrayList<String> all_attr_names = new ArrayList<>(attr_names_int);
        all_attr_names.addAll(attr_names_string);
        for (String attr_name: all_attr_names){
            instructions_string.add(attr_name+" IS NULL AND ");
            instructions_int.add(attr_name+" IS NULL AND ");
        }
        instructions_string.add(" 1=1) AS x, (");
        instructions_int.add(" 1=1) AS x, (");
        for (String attr_name: attr_names_string) {
            instructions_string.add("SELECT CAST (\'"+attr_name+"\' AS character varying(15)) AS key ");
            instructions_string.add("UNION ");
        }
        for (String attr_name: attr_names_int) {
            instructions_int.add("SELECT CAST (\'"+attr_name+"\' AS character varying(15)) AS key ");
            instructions_int.add("UNION ");
        }
        // remove last UNION
        instructions_string.remove(instructions_string.size()-1);
        instructions_int.remove(instructions_int.size()-1);
        instructions_string.add(") AS y, (select CAST(NULL AS character varying(15)) AS value) AS z order by "+oid+", key ASC");
        instructions_int.add(") AS y, (select CAST(NULL AS integer) AS value) AS z order by "+oid+", key ASC");

        String sql_result_string = String.join("", instructions_string);
        String sql_result_int = String.join("", instructions_int);
//        for (String i:instructions_string){
//            System.out.println(i);
//        }
        Statement stmt = conn.createStatement();
        stmt.executeUpdate(sql_result_string);
        stmt.executeUpdate(sql_result_int);
    }

    private static void v2h(Connection conn, String table_name_string, String table_name_int, String table_name_another_type) throws SQLException{
        DatabaseMetaData metaData = conn.getMetaData();
        ResultSet columns = metaData.getColumns(null, null, table_name_string, null);
        columns.next(); // let out the first attribute "oid" with a primary key
        String oid = columns.getString("COLUMN_NAME");

        ArrayList<Attribute> attrb_string = new ArrayList<>();
        ArrayList<Attribute> attrb_int = new ArrayList<>();

        Statement stmt = conn.createStatement();
        ResultSet rs_string = stmt.executeQuery("SELECT DISTINCT key FROM " + table_name_string);
        while (rs_string.next()) {
            attrb_string.add(new Attribute(rs_string.getString(1),12));
        }
        ResultSet rs_int = stmt.executeQuery("SELECT DISTINCT key FROM " + table_name_int);
        while (rs_int.next()) {
            attrb_int.add(new Attribute(rs_int.getString(1),4));
        }
        ArrayList<Attribute> all_attrb = new ArrayList<>(attrb_int);
        all_attrb.addAll(attrb_string);
        all_attrb.sort(Comparator.comparing(attribute -> attribute.getName()));

        ArrayList<String> sql_select = new ArrayList<>();
        sql_select.add("CREATE VIEW v2h_string_int AS SELECT v0."+oid);
        for (int i=0;i<all_attrb.size();i++){
            sql_select.add(", v"+(i+1)+".val AS "+all_attrb.get(i).getName());
        }

        ArrayList<String> sql_remaining = new ArrayList<>();
        sql_remaining.add(" FROM (SELECT DISTINCT "+ oid+" FROM "+table_name_string+" UNION SELECT DISTINCT "+oid+" FROM "+table_name_int+") AS v0");
        for(int i=0;i< all_attrb.size();i++){
            if(all_attrb.get(i).getType()==12) { // string
                sql_remaining.add(" LEFT OUTER JOIN "+table_name_string+" AS v"+(i+1)+" ON (v0.oid = v"+(i+1)+".oid AND v"+(i+1)+".key = \'"+all_attrb.get(i).getName()+"\')");
            } else if (all_attrb.get(i).getType()==4) { // int
                sql_remaining.add(" LEFT OUTER JOIN "+table_name_int+" AS v"+(i+1)+" ON (v0.oid = v"+(i+1)+".oid AND v"+(i+1)+".key = \'"+all_attrb.get(i).getName()+"\')");
            }
        }
        sql_remaining.add(" order by "+oid+" asc");

        ArrayList<String> result_array = new ArrayList<>(sql_select);
        result_array.addAll(sql_remaining);

//        for(String i:result_array){
//            System.out.println(i+"\n");
//        }

        String result = String.join("", result_array);
        stmt.executeUpdate(result);
    }

    private static void benchmark(Connection conn) throws SQLException{
        int[] arr_H={1000, 2000, 4000}; // int[] arr_H={1000, 2000, 4000, 8000, 16000, 32000};
        int[] arr_A={5, 10, 15}; //int[] arr_A={5, 10, 15, 20, 25, 30};
        double[] arr_S= new double[3]; // 0.5334835042315963  ,  0.6701230223067765,  0.7667417521157982,  0.8350615111533882, 0.8833708760578991, 0.9175307555766941

        int jot=0;
        double idx=1.1;
        while(jot<arr_S.length){
            arr_S[jot]=1-Math.pow(2, -idx);
            jot++;
            idx=idx+0.5;
        }

        Statement stmt = conn.createStatement();
        for (int i=0;i<arr_H.length;i++){
            for(int j=0;j<arr_S.length;j++){
                for(int z=0;z<arr_A.length;z++){
                    dropTables(conn);
                    generate(conn, arr_H[i], arr_S[j], arr_A[z]);
                    h2v(conn, "h");
                    v2h(conn, "h2v_string", "h2v_int", null);
                    merge_into_one_vertical(conn, "h2v_string", "h2v_int");
//                    stmt.executeUpdate("CREATE INDEX idx_h2v_all_oid ON h2v_all (oid)");
//                    stmt.executeUpdate("CREATE INDEX idx_h2v_int_key_val ON h2v_int (key, val)");
//                    stmt.executeUpdate("CREATE INDEX idx_h2v_string_key_val ON h2v_string (key, val)");
//
//                    stmt.executeUpdate("CLUSTER h2v_all USING idx_h2v_all_oid");
//                    stmt.executeUpdate("CLUSTER h2v_int USING idx_h2v_int_key_val");
//                    stmt.executeUpdate("CLUSTER h2v_string USING idx_h2v_string_key_val");
                    conn.commit();

                    // horizontal table
                    long total_time_1=0;
                    long total_time_2=0;
                    long total_time_3=0;
                    long total_time_4=0;
                    for(int a=0;a<10;a++){ // 10 executions of query with different random values of ai
                        int attr_nr = (int) (Math.random() * arr_A[z]) + 1; // random no between 1 and # attributes
                        int rnd_oid = (int) (Math.random() * arr_H[i]) + 1;
                        String key="a"+attr_nr;
                        Object val=getRandomValueFromColumn(conn, key);

                        // execution in horizontal
                        // Query i
                        long startTime_1 = System.nanoTime();
                        stmt.executeQuery("select * from v2h_string_int where oid = " + rnd_oid);
                        long endTime_1 = System.nanoTime(); // End time
                        total_time_1 += (endTime_1 - startTime_1)/1000000; // Duration in ms (nanoseconds without the division)
                        // Query ii
                        long startTime_2 = System.nanoTime();
                        stmt.executeQuery("select oid from v2h_string_int where "+key+"=\'"+val+"\'");
                        long endTime_2 = System.nanoTime(); // End time
                        total_time_2 += (endTime_2 - startTime_2)/1000000; // Duration in ms (nanoseconds without the division)

                        // execution in vertical
                        // Query i
                        long startTime_3 = System.nanoTime();
                        stmt.executeQuery("select * from h2v_all where oid = " + rnd_oid);
                        long endTime_3 = System.nanoTime(); // End time
                        total_time_3 += (endTime_3 - startTime_3)/1000000; // Duration in ms (nanoseconds without the division)

                        // Query ii
                        long startTime_4 = System.nanoTime();
                        if (attr_nr%2==0) // int
                            stmt.executeQuery("select oid from h2v_int where key=\'"+key+"\' and val="+val);
                        else // string
                            stmt.executeQuery("select oid from h2v_string where key=\'"+key+"\' and val=\'"+val+"\'");
                        long endTime_4 = System.nanoTime(); // End time
                        total_time_4 += (endTime_4 - startTime_4)/1000000; // Duration in ms (nanoseconds without the division)

                    }
                    System.out.println("h: "+getTableSize(conn, "h")+", h2v_all: "+getTableSize(conn, "h2v_all"));
                    System.out.format("For %d rows, %d attributes and %.4f sparsity: %.4f queries/ms in i(H), %.4f queries/ms in ii(H), %.4f queries/ms in i(V), %.4f queries/ms in ii(V) \n", arr_H[i], arr_A[z], arr_S[j], (10.0/total_time_1), (10.0/total_time_2),(10.0/total_time_3),(10.0/total_time_4));

                }
                System.out.println("-------");
            }
        }
    }

    // Method to fetch a random value from a given column (string or integer)
    private static Object getRandomValueFromColumn(Connection conn, String columnName) throws SQLException {
        ArrayList<Object> values = new ArrayList<>();
        String query = "SELECT DISTINCT " + columnName + " FROM v2h_string_int WHERE " + columnName + " IS NOT NULL";

        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                try {
                    int intValue = rs.getInt(1);
                    values.add(intValue);
                } catch (SQLException e) {
                    String stringValue = rs.getString(1);
                    values.add(stringValue);
                }
            }
        }

        if (values.isEmpty()) {
            return null; // No values found
        }

        // Select a random value from the list
        Random rand = new Random();
        return values.get(rand.nextInt(values.size()));
    }

    // Methode zur Berechnung und Ausgabe der Speichergröße einer Tabelle (inkl. Indizes)
    private static String getTableSize(Connection conn, String tableName) throws SQLException {
        String query = "SELECT pg_size_pretty(pg_total_relation_size(?))";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, tableName);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString(1);
                }
            }
        }
        return null;
    }


    private static void merge_into_one_vertical(Connection conn, String table_string, String table_int) throws SQLException{
        Statement stmt = conn.createStatement();

        String createSQL = "CREATE TABLE h2v_all AS \n" +
                "SELECT oid, key, val AS val FROM "+table_string +"\n" +
                "WHERE val IS NOT null  \n" +
                "UNION \n" +
                "SELECT oid, key, val::varchar(10) AS val FROM "+table_int +"\n" +
                "WHERE val IS NOT null \n" +
                "ORDER BY oid ASC";

        stmt.executeUpdate(createSQL);
        conn.commit();

        Statement stmt1 = conn.createStatement();
        ResultSet rs=stmt1.executeQuery("select oid from "+table_string+" where val is null union select oid from "+table_int+" where val is null");
        Statement stmt2 = conn.createStatement();
        while (rs.next()) {
            stmt2.executeUpdate("insert into h2v_all values ("+rs.getInt("oid")+", null, null)");
        }
        conn.commit();
    }

}