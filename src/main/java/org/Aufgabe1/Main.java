package org.Aufgabe1;

import java.sql.*;
import java.util.ArrayList;
import java.util.Random;
import java.io.FileWriter;
import java.io.IOException;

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
            conn.setAutoCommit(true);

            insert_into_h_toy(conn);
            insert_into_v_toy_string(conn);
            insert_into_v_toy_int(conn);
            insert_into_v_toy_null(conn);
            createView_v2h(conn);
            createToyAllView(conn);

            generate(conn, 1000, 0.85, 6); // table name: h
            view_for_checking_generate(conn, "a6");

            h2v(conn, "h", "attributes");
            merge_into_one_vertical(conn, "attributes");
            v2h(conn, "v_all", "attributes");

            //benchmark(conn, "attributes");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        System.out.println("Data loaded!");
    }

    private static void dropTables(Connection connection) throws SQLException {
        String dropSQL1 = "DROP VIEW IF EXISTS v2h_toy";
        String dropSQL2 = "DROP VIEW IF EXISTS v_toy_all";
        String dropSQL3 = "DROP VIEW IF EXISTS h_view CASCADE";
        String dropSQL4 = "DROP VIEW IF EXISTS check_generate1";
        String dropSQL5 = "DROP VIEW IF EXISTS check_generate2";
        String dropSQL6 = "DROP TABLE IF EXISTS attributes";
        String dropSQL7 = "DROP TABLE IF EXISTS v_varchar";
        String dropSQL8 = "DROP TABLE IF EXISTS v_int4";
        String dropSQL9 = "DROP TABLE IF EXISTS v_all";
        String dropSQL10 = "DROP TABLE IF EXISTS h_toy";
        String dropSQL11 = "DROP TABLE IF EXISTS v_toy_string";
        String dropSQL12 = "DROP TABLE IF EXISTS v_toy_int";
        String dropSQL13 = "DROP TABLE IF EXISTS v_toy_null";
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
            stmt.executeUpdate(dropSQL11);
            stmt.executeUpdate(dropSQL12);
            stmt.executeUpdate(dropSQL13);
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

        stmt.executeUpdate("DROP TABLE IF EXISTS h CASCADE");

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
                                generatedInt = random.nextInt(1, 500);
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
    }

    private static void view_for_checking_generate(Connection conn, String attr_name) throws SQLException{
        Statement stmt = conn.createStatement();
        stmt.executeUpdate("DROP VIEW IF EXISTS check_generate1");
        stmt.executeUpdate("CREATE VIEW check_generate1 AS SELECT "+attr_name+", COUNT(*) as occurrence_count\n" +
                "FROM h\n" +
                "GROUP BY "+attr_name+"\n" +
                "HAVING COUNT(*) > 5;");
        stmt.executeUpdate("DROP VIEW IF EXISTS check_generate2");
        stmt.executeUpdate("CREATE VIEW check_generate2 AS SELECT \n" +
                "    COUNT(*) AS total_rows,\n" +
                "    SUM(CASE WHEN "+attr_name+" IS NULL THEN 1 ELSE 0 END) AS null_count,\n" +
                "    (SUM(CASE WHEN "+attr_name+" IS NULL THEN 1 ELSE 0 END) * 100.0 / COUNT(*)) AS sparsity_percentage\n" +
                "FROM h;");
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

    private static void h2v(Connection conn, String table_name, String attributes_table_name) throws SQLException{
        DatabaseMetaData metaData = conn.getMetaData();
        ResultSet columns1 = metaData.getColumns(null, null, table_name, null);

        Statement stmt1 = conn.createStatement();
        stmt1.executeUpdate("CREATE TABLE "+attributes_table_name+" (key varchar PRIMARY KEY, datatype varchar)");
        stmt1.close();

        Statement stmt2 = conn.createStatement();
        while (columns1.next()){
            stmt2.executeUpdate("INSERT INTO "+attributes_table_name+" VALUES (\'"+columns1.getString("COLUMN_NAME")+"\',\'"+columns1.getString("TYPE_NAME")+"\')");
        }
        stmt2.close();

        Statement stmt3 = conn.createStatement();
        ResultSet datatype = stmt3.executeQuery("SELECT DISTINCT datatype FROM "+attributes_table_name);

        StringBuilder result=new StringBuilder("");
        while (datatype.next()) {
            String datatype_string=datatype.getString("datatype");
            result.append("CREATE TABLE v_"+datatype_string+" AS ");

            Statement stmt4 = conn.createStatement();
            ResultSet attributes_current_type = stmt4.executeQuery("SELECT key FROM "+attributes_table_name+" WHERE datatype=\'"+datatype_string+"\' AND key<>\'oid\'");
            while(attributes_current_type.next()){
                String attr_name=attributes_current_type.getString("key");
                result.append("SELECT oid, CAST (\'"+attr_name+"\' AS varchar) AS key, "+attr_name+" AS val FROM "+table_name+" WHERE "+attr_name+" IS NOT NULL ");
                result.append(" UNION ");
            }
            stmt4.close();
            result.append(" SELECT * FROM (SELECT oid FROM "+table_name+" WHERE ");

            Statement stmt5 = conn.createStatement();
            ResultSet all_attr = stmt5.executeQuery("SELECT key FROM "+attributes_table_name+" WHERE key<>\'oid\'");
            while (all_attr.next()){
                String attr_name=all_attr.getString("key");
                result.append(attr_name+" IS NULL AND ");
            }
            stmt5.close();
            result.append(" 1=1) AS x, (");

            Statement stmt6 = conn.createStatement();
            ResultSet attributes_current_type1 = stmt6.executeQuery("SELECT key FROM "+attributes_table_name+" WHERE datatype=\'"+datatype_string+"\' AND key<>\'oid\'");
            while (attributes_current_type1.next()){
                String attr_name=attributes_current_type1.getString("key");
                result.append("SELECT CAST (\'"+attr_name+"\' AS varchar) AS key ");
                result.append("UNION ");
            }
            stmt6.close();
            result.setLength(result.length() - 6); // remove the last UNION
            result.append(") AS y, (select CAST(NULL AS "+datatype_string+") AS value) AS z order by oid, key ASC; ");

        }
        stmt3.close();

        Statement stmt = conn.createStatement();
        stmt.executeUpdate(result.toString());
        stmt.close();
    }

    private static void v2h(Connection conn, String table_name, String attributes_table_name) throws SQLException{
        Statement stmt1 = conn.createStatement();
        ResultSet rs1 = stmt1.executeQuery("SELECT * FROM "+attributes_table_name+" where key<>\'oid\'");
        ArrayList<Attribute> attributes=new ArrayList<>();
        while (rs1.next()) {
            attributes.add(new Attribute(rs1.getString("key"),rs1.getString("datatype")));
        }
        stmt1.close();

        StringBuilder result=new StringBuilder("");
        result.append("CREATE VIEW h_view AS SELECT v0.oid");
        for (int i=0;i<attributes.size();i++){
            result.append(", v"+(i+1)+".val::"+attributes.get(i).getType()+" AS "+attributes.get(i).getName());
        }
        result.append(" FROM (SELECT distinct oid FROM "+table_name+") AS v0");

        for(int i=0;i< attributes.size();i++){
            result.append(" LEFT OUTER JOIN "+table_name+" AS v"+(i+1)+" ON (v0.oid = v"+(i+1)+".oid AND v"+(i+1)+".key = \'"+attributes.get(i).getName()+"\')");
        }
        result.append(" order by oid asc");

        Statement stmt2=conn.createStatement();
        stmt2.executeUpdate(result.toString());
        stmt2.close();
    }

//    private static void v2h(Connection conn, String table_name, String attributes_table_name) throws SQLException {
//        Statement stmt1 = conn.createStatement();
//        ResultSet rs1 = stmt1.executeQuery("SELECT * FROM " + attributes_table_name + " WHERE key <> 'oid'");
//        ArrayList<Attribute> attributes = new ArrayList<>();
//
//        while (rs1.next()) {
//            attributes.add(new Attribute(rs1.getString("key"), rs1.getString("datatype")));
//        }
//        stmt1.close();
//
//        StringBuilder result = new StringBuilder();
//        result.append("CREATE VIEW h_view AS SELECT oid");
//
//        for (Attribute attr : attributes) {
//            result.append(", MAX(CASE WHEN key = '").append(attr.getName())
//                    .append("' THEN val::").append(attr.getType()).append(" END) AS ").append(attr.getName());
//        }
//
//        result.append(" FROM ").append(table_name).append(" GROUP BY oid ORDER BY oid ASC");
//
//        Statement stmt2 = conn.createStatement();
//        stmt2.executeUpdate(result.toString());
//        stmt2.close();
//    }

    private static void benchmark(Connection conn, String attributes_table_name) throws SQLException{
        int[] arr_H={1000, 2000, 4000, 8000}; // int[] arr_H={1000, 2000, 4000, 8000, 16000, 32000};
        int[] arr_A={5, 10, 15, 20}; //int[] arr_A={5, 10, 15, 20, 25, 30};
        double[] arr_S= new double[4]; // 0.5335  ,  0.6701,  0.7667,  0.8351, 0.8834, 0.9175

        int jot=0;
        double idx=1.1;
        while(jot<arr_S.length){
            arr_S[jot]=1-Math.pow(2, -idx);
            jot++;
            idx=idx+0.5;
        }

        Statement stmt = conn.createStatement();
        String filePath = "benchmark_results.csv";
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.append("Rows,Attributes,Sparsity,q_i_h_queries_ms,q_ii_h_queries_ms,q_i_v_queries_ms,q_ii_v_queries_ms,q_i_h_api_queries_ms,q_ii_h_api_queries_ms,q_i_v_api_queries_ms,q_ii_v_api_queries_ms,h_size,v_size\n");
            System.out.println("Writing results to csv file...");
            for (int i=0;i<arr_H.length;i++){
            for(int j=0;j<arr_S.length;j++){
                for(int z=0;z<arr_A.length;z++){
                    dropTables(conn);
                    generate(conn, arr_H[i], arr_S[j], arr_A[z]);
                    h2v(conn, "h", attributes_table_name);
                    merge_into_one_vertical(conn, attributes_table_name);
                    v2h(conn, "v_all", attributes_table_name);

                    // index each of the 3 columns in vertical table
                    //stmt.executeUpdate("CREATE INDEX idx_v_all_oid ON v_all (oid)");
                    //stmt.executeUpdate("CREATE INDEX idx_v_all_key ON v_all (key)");
                    //stmt.executeUpdate("CREATE INDEX idx_v_all_val ON v_all (val)");

                    // cluster horizontal table by oid
                    //stmt.executeUpdate("CREATE INDEX idx_h_oid ON h (oid)");
                    //stmt.executeUpdate("CLUSTER h USING idx_h_oid");

                    // vertical clustered by oid vs key
                    //stmt.executeUpdate("CLUSTER v_all USING idx_v_all_oid");
                    //stmt.executeUpdate("CLUSTER v_all USING idx_v_all_key");

                    stmt.executeUpdate("CREATE OR REPLACE FUNCTION q_h_i(oid_param INT)\n" +
                            "RETURNS SETOF h AS $$\n" +
                            "BEGIN\n" +
                            "    RETURN QUERY\n" +
                            "    SELECT * FROM h\n" +
                            "    WHERE h.oid = oid_param;\n" +
                            "END;\n" +
                            "$$ LANGUAGE plpgsql;");
                    stmt.executeUpdate("CREATE OR REPLACE FUNCTION q_h_ii(attr_name VARCHAR, attr_value VARCHAR)\n" +
                            "RETURNS TABLE (oid INT) AS $$\n" +
                            "BEGIN\n" +
                            "    RETURN QUERY\n" +
                            "    EXECUTE format('SELECT h.oid FROM h WHERE %I = %L', attr_name, attr_value);\n" +
                            "END;\n" +
                            "$$ LANGUAGE plpgsql;");
                    stmt.executeUpdate("CREATE OR REPLACE FUNCTION q_v_i(oid_param INT)\n" +
                            "RETURNS SETOF h_view AS $$\n" +
                            "BEGIN\n" +
                            "    RETURN QUERY\n" +
                            "    SELECT * FROM h_view\n" +
                            "    WHERE h_view.oid = oid_param;\n" +
                            "END;\n" +
                            "$$ LANGUAGE plpgsql;\n");
                    stmt.executeUpdate("CREATE OR REPLACE FUNCTION q_v_ii(key_param VARCHAR, val_param VARCHAR)\n" +
                            "RETURNS TABLE (oid INT) AS $$\n" +
                            "BEGIN\n" +
                            "    RETURN QUERY\n" +
                            "    EXECUTE format('SELECT h_view.oid FROM h_view WHERE %I = %L', key_param, val_param);\n" +
                            "END;\n" +
                            "$$ LANGUAGE plpgsql;");

                    // horizontal table
                    long total_time_1=0;
                    long total_time_2=0;
                    long total_time_3=0;
                    long total_time_4=0;
                    long total_time_5=0;
                    long total_time_6=0;
                    long total_time_7=0;
                    long total_time_8=0;
                    int no_queries=50;
                    for(int a=0;a<no_queries;a++){
                        int attr_nr = (int) (Math.random() * arr_A[z]) + 1; // random no between 1 and # attributes
                        int rnd_oid = (int) (Math.random() * arr_H[i]) + 1;
                        String key="a"+attr_nr;
                        Object val=getRandomValueFromColumn(conn, key);

                        // index every column involved in a query on the horizontal table
                        //stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_h_"+key+" ON h ("+key+")");

                        // horizontal modelling
                        // Query i
                        long startTime_1 = System.nanoTime();
                        stmt.executeQuery("select * from h where oid = " + rnd_oid);
                        long endTime_1 = System.nanoTime(); // End time
                        total_time_1 += (endTime_1 - startTime_1)/1000000; // Duration in ms (nanoseconds without the division)

                        // Query ii
                        long startTime_2 = System.nanoTime();
                        stmt.executeQuery("select oid from h where "+key+"=\'"+val+"\'");
                        long endTime_2 = System.nanoTime(); // End time
                        total_time_2 += (endTime_2 - startTime_2)/1000000; // Duration in ms (nanoseconds without the division)

                        // vertical modelling
                        // Query i
                        long startTime_3 = System.nanoTime();
                        stmt.executeQuery("select * from h_view where oid = " + rnd_oid);
                        long endTime_3 = System.nanoTime(); // End time
                        total_time_3 += (endTime_3 - startTime_3)/1000000; // Duration in ms (nanoseconds without the division)
                        // Query ii
                        long startTime_4 = System.nanoTime();
                        stmt.executeQuery("select oid from h_view where "+key+"=\'"+val+"\'");
                        long endTime_4 = System.nanoTime(); // End time
                        total_time_4 += (endTime_4 - startTime_4)/1000000; // Duration in ms (nanoseconds without the division)

                        // API q_h_i
                        long startTime_5 = System.nanoTime();
                        stmt.executeQuery("select * from q_h_i("+rnd_oid+")");
                        long endTime_5 = System.nanoTime(); // End time
                        total_time_5 += (endTime_5 - startTime_5)/1000000; // Duration in ms (nanoseconds without the division)

                        // API q_h_ii
                        long startTime_6 = System.nanoTime();
                        stmt.executeQuery("select * from q_h_ii(\'"+key+"\', \'"+val+"\')");
                        long endTime_6 = System.nanoTime(); // End time
                        total_time_6 += (endTime_6 - startTime_6)/1000000; // Duration in ms (nanoseconds without the division)

                        // API q_v_i
                        long startTime_7 = System.nanoTime();
                        stmt.executeQuery("select * from q_v_i("+rnd_oid+")");
                        long endTime_7 = System.nanoTime(); // End time
                        total_time_7 += (endTime_7 - startTime_7)/1000000; // Duration in ms (nanoseconds without the division)

                        // API q_v_ii
                        long startTime_8 = System.nanoTime();
                        stmt.executeQuery("select * from q_v_ii(\'"+key+"\', \'"+val+"\')");
                        long endTime_8 = System.nanoTime(); // End time
                        total_time_8 += (endTime_8 - startTime_8)/1000000; // Duration in ms (nanoseconds without the division)

                    }
                    //System.out.format("For %d rows, %d attributes and %.4f sparsity: %.4f queries/ms in i(H), %.4f queries/ms in ii(H), %.4f queries/ms in i(V), %.4f queries/ms in ii(V), %s h, %s v \n", arr_H[i], arr_A[z], arr_S[j], (10.0/total_time_1), (10.0/total_time_2),(10.0/total_time_3),(10.0/total_time_4), getTableSize(conn, "h"), getTableSize(conn, "v_all"));
                    writer.append(String.format("%d,%d,%.4f,%.4f,%.4f,%.4f,%.4f,%.4f,%.4f,%.4f,%.4f,%s,%s\n",arr_H[i], arr_A[z], arr_S[j], ((double)no_queries/total_time_1), ((double)no_queries/total_time_2),((double)no_queries/total_time_3),((double)no_queries/total_time_4),((double)no_queries/total_time_5),((double)no_queries/total_time_6),((double)no_queries/total_time_7),((double)no_queries/total_time_8), getTableSize(conn, "h"), getTableSize(conn, "v_all")));

                }
                //System.out.println("-------");
            }
        }
            System.out.println("CSV file written successfully!");
        }catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Method to fetch a random value from a given column (string or integer)
    private static Object getRandomValueFromColumn(Connection conn, String columnName) throws SQLException {
        ArrayList<Object> values = new ArrayList<>();
        String query = "SELECT DISTINCT " + columnName + " FROM h WHERE " + columnName + " IS NOT NULL";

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


    private static void merge_into_one_vertical(Connection conn, String attributes_table_name) throws SQLException{
        StringBuilder result1=new StringBuilder("CREATE TABLE v_all AS ");
        StringBuilder result2=new StringBuilder("");

        Statement stmt1 = conn.createStatement();
        ResultSet datatype = stmt1.executeQuery("SELECT DISTINCT datatype FROM "+attributes_table_name);
        while (datatype.next()){
            String t=datatype.getString("datatype");
            result1.append("SELECT oid, key, val::varchar AS val FROM v_"+t+" WHERE val IS NOT NULL UNION ");
            result2.append("select oid from v_"+t+" where val is null union ");
        }
        result1.setLength(result1.length() - 6); // remove the last UNION
        result2.setLength(result2.length() - 6); // remove the last UNION
        stmt1.close();
        result1.append("ORDER BY oid ASC");

        Statement stmt2 = conn.createStatement();
        stmt2.executeUpdate(result1.toString());

        Statement stmt3 = conn.createStatement();
        ResultSet rs_oid=stmt3.executeQuery(result2.toString());
        while (rs_oid.next()) {
            Statement stmt4 = conn.createStatement();
            stmt4.executeUpdate("insert into v_all values ("+rs_oid.getInt("oid")+", null, null)");
            stmt4.close();
        }
        stmt3.close();
    }

}