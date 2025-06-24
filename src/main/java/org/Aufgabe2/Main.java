package org.Aufgabe2;

import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;
import java.util.Arrays;
import java.util.Random;
import java.io.FileWriter;
import java.io.IOException;

public class Main {

    private static final String DB_HOST = "localhost";
    private static final String DB_NAME = "Datenmanagement_2";
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "cat987";
    public static void main(String[] args) {
        String url = "jdbc:postgresql://" + DB_HOST + "/" + DB_NAME;

        try (Connection conn = DriverManager.getConnection(url, DB_USER, DB_PASSWORD)) {
            int l=3;
            generate(conn, l, 0.4);
            double[][] toy_matrixA=generateToyMatrix(l-1,l);
            double[][] toy_matrixB=generateToyMatrix(l,l-1);

            // phase 1
            importMatrix(conn, "A_toy",toy_matrixA);
            importMatrix(conn, "B_toy",toy_matrixB);
            System.out.println("A_toy:");
            printMatrix(toy_matrixA);
            System.out.println("-------");
            System.out.println("B_toy:");
            printMatrix(toy_matrixB);

            // generate C_toy by hand (designed for l=3)
            double[][] c_toy=new double[l-1][l-1];
            c_toy[0][0]=10.0;
            c_toy[0][1]=-7.0;
            c_toy[1][0]=20.0;
            c_toy[1][1]=-28.0;
            importMatrix(conn, "C_toy",c_toy);
            System.out.println("-------");
            System.out.println("C_toy:");
            printMatrix(c_toy);
            System.out.println("-------");
            System.out.println("Multiply approach0 correct?: "+areMatricesEqual(c_toy, multiply_approach0(toy_matrixA, toy_matrixB).result_approach0));
            System.out.println("Multiply approach1 correct?: "+areMatricesEqual(c_toy, multiply_approach1(conn, "A_toy", "B_toy").result_approach1_or_2));

            // phase 2
            importMatrix2(conn, "A_toy2", toy_matrixA, true); // row based
            importMatrix2(conn, "B_toy2", toy_matrixB, false); // col based
            create_dotprod(conn);
            System.out.println("Multiply approach2 correct?: "+areMatricesEqual(c_toy, multiply_approach2(conn, "A_toy2", "B_toy2").result_approach1_or_2));

            //test_max_size(conn);
            benchmark(conn);


        } catch (SQLException e) {
            e.printStackTrace();
        }
        System.out.println("Data loaded!");
    }

    public static void generate(Connection connection, int l, double sparsity){
        double[][] matrixA=generateRandomMatrix(l-1, l, sparsity);
        double[][] matrixB=generateRandomMatrix(l, l-1, sparsity);
        //System.out.println("A:");
        //printMatrix(matrixA);
        //System.out.println("-------");
        //System.out.println("B:");
        //printMatrix(matrixB);
        try{
            importMatrix(connection, "A", matrixA);
            importMatrix(connection, "B", matrixB);
        }catch (SQLException e){
            System.out.println("Exception: "+e);
        }
    }

    public static double[][] generateRandomMatrix(int rows, int columns, double sparsity) {

        double[][] matrix=new double[rows][columns];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                Random random = new Random();
                double dice = random.nextDouble();	// double value between 0.0 (inclusive) and 1.0 (exclusive).
                if (dice > sparsity) {
                    matrix[i][j] = (double) random.nextInt(1, 10);	// according to the examples
                } else {
                    matrix[i][j] = 0.0;
                }
            }
        }

        return matrix;
    }

    public static void printMatrix(double[][] matrix){
        for(double[] row:matrix){
            for(double element: row){
                System.out.print(element+", ");
            }
            System.out.println();
        }
    }

    public static void importMatrix(Connection connection, String matrixName, double[][] matrix) throws SQLException{
        Statement stmt = connection.createStatement();
        String drop_table="DROP TABLE IF EXISTS "+matrixName;
        stmt.executeUpdate(drop_table);
        String create_table = "CREATE TABLE "+ matrixName+" (" +
                "i INT, " +
                "j INT, " +
                "vaL DOUBlE PRECISION)";
        stmt.executeUpdate(create_table);

        for(int i=0;i<matrix.length;i++){
            for(int j=0;j<matrix[i].length;j++){
                if(matrix[i][j]!=0){
                    stmt.executeUpdate("INSERT INTO "+matrixName+" VALUES ("+(i+1)+","+(j+1)+","+matrix[i][j]+")");
                }
            }
        }
    }


    // phase1/point 3
    // toy example
    public static double[][] generateToyMatrix (int rows, int columns) {
        double[][] matrix=new double[rows][columns];

        int counter=0;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                if ((counter+i)%5==0)
                    matrix[i][j]=0;
                else if((counter+j)%3==0)
                    matrix[i][j]=-counter;
                else
                    matrix[i][j]=counter;
                counter++;
            }
        }

        return matrix;
    }

    //ph1 point4
    public static TimedMatrixResult multiply_approach0(double[][] m1, double[][] m2) {
        int m = m1.length;
        int l = m1[0].length;
        int n = m2[0].length;

        double[][] result = new double[m][n];

        long startTime = System.nanoTime();
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                for (int k = 0; k < l; k++) {
                    result[i][j] += m1[i][k] * m2[k][j];
                }
            }
        }
        long endTime = System.nanoTime();
        return new TimedMatrixResult(result, endTime-startTime);
    }

    //ph1 point5
    public static TimedMatrixResult multiply_approach1(Connection conn, String A, String B){
        String multiplySQL = "SELECT " + A + ".i, " + B + ".j, SUM(" + A + ".val*" + B + ".val)\n" +
                "FROM " + A + ", " + B +"\n" +
                "WHERE " + A + ".j =" + B + ".i\n" +
                "GROUP BY " + A + ".i, " + B + ".j;";
        try{
            Statement stmt = conn.createStatement();
            long startTime = System.nanoTime();
            ResultSet result = stmt.executeQuery(multiplySQL);
            long endTime = System.nanoTime();
            return new TimedMatrixResult(result, endTime-startTime);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static boolean areMatricesEqual(double[][] matrix1, ResultSet matrix2){
        try {
            while(matrix2.next()) {
                int i = matrix2.getInt(1);
                int j = matrix2.getInt(2);
                double val = matrix2.getDouble(3);
                if (matrix1[i-1][j-1] != val) { // starts from 1 according to the example
                    return false;
                }
            }
            matrix2.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return true;
    }

    public static boolean areMatricesEqual(double[][] a, double[][] b) {
        if (a.length != b.length) return false;
        if (a[0].length != b[0].length) return false;

        int rows = a.length;
        int cols = a[0].length;

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (a[i][j]!=b[i][j]) {
                    return false;
                }
            }
        }

        return true;
    }

    // phase 2
    public static void importMatrix2(Connection connection, String matrixName, double[][] matrix, boolean row) throws SQLException {
        Statement stmt = connection.createStatement();

        // Tabelle löschen und neu erstellen
        stmt.executeUpdate("DROP TABLE IF EXISTS " + matrixName);

        if (row) {
            // Als Zeilen speichern (i, row)
            stmt.executeUpdate("CREATE TABLE " + matrixName + " (i INT PRIMARY KEY, row DOUBLE PRECISION[])");

            // Zeilenweise einfügen
            for (int i = 0; i < matrix.length; i++) {
                // Array in PostgreSQL-kompatibles Format konvertieren
                StringBuilder arrayBuilder = new StringBuilder("{");
                for (int j = 0; j < matrix[i].length; j++) {
                    if (j > 0) arrayBuilder.append(",");
                    arrayBuilder.append(matrix[i][j]);
                }
                arrayBuilder.append("}");

                stmt.executeUpdate("INSERT INTO " + matrixName + " VALUES (" + (i+1) + ", '" + arrayBuilder.toString() + "')");
            }
        } else {
            // Als Spalten speichern (j, col)
            stmt.executeUpdate("CREATE TABLE " + matrixName + " (j INT PRIMARY KEY, col DOUBLE PRECISION[])");

            // Spaltenweise einfügen (Matrix transponieren)
            for (int j = 0; j < matrix[0].length; j++) {
                StringBuilder arrayBuilder = new StringBuilder("{");
                for (int i = 0; i < matrix.length; i++) {
                    if (i > 0) arrayBuilder.append(",");
                    arrayBuilder.append(matrix[i][j]);
                }
                arrayBuilder.append("}");

                stmt.executeUpdate("INSERT INTO " + matrixName + " VALUES (" + (j+1) + ", '" + arrayBuilder.toString() + "')");
            }
        }
    }

    public static void create_dotprod(Connection conn) throws SQLException {
        String dotprod = "CREATE OR REPLACE FUNCTION dotprod(arr1 double precision[], arr2 double precision[])\n" +
                "RETURNS double precision AS $$\n" +
                "DECLARE\n" +
                "result double precision := 0;\n" +
                "i integer;\n" +
                "BEGIN\n" +
                "IF array_length (arr1, 1) != array_length(arr2, 1) THEN\n" +
                "RAISE EXCEPTION 'Arrays must be of the same length';\n" +
                "END IF;\n" +
                "FOR i IN 1..array_length(arr1, 1) LOOP\n" +
                "result:=result + arr1[i] * arr2[i];\n" +
                "END LOOP;\n" +
                "RETURN result;\n" +
                "END;\n" +
                "$$ LANGUAGE plpgsql;";
        Statement stmt =  conn.createStatement();
        stmt.executeUpdate(dotprod);
    }

    public static TimedMatrixResult multiply_approach2(Connection conn, String A, String B) {
        String multiplySQL = "SELECT " + A + ".i, " + B + ".j, dotprod(" + A + ".row, " + B + ".col)\n" +
                "FROM " + A + ", " + B +";";
        try{
            Statement stmt = conn.createStatement();

            long startTime = System.nanoTime();
            ResultSet result = stmt.executeQuery(multiplySQL);
            long endTime = System.nanoTime();
            return new TimedMatrixResult(result, endTime-startTime);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private static void benchmark(Connection conn) throws SQLException{
        double[] sparsities={0.1, 0.4, 0.7, 0.9};
        int[] sizes=new int[9]; // between 2^3 and 2^10 are 8 values

        int i=0;
        while(i<sizes.length){
            int size = (int) Math.pow(2, i+3);
            sizes[i]=size;
            i++;
        }

        String filePath = "benchmark_results.csv";
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.append("l,sparsity,approach0_micro_s,approach1_micro_s,approach2_micro_s\n");
            System.out.println("Writing results to csv file...");

            for (double sparsity:sparsities){
                for(int l:sizes){
                    double[][] matrixA=generateRandomMatrix(l-1, l, sparsity);
                    double[][] matrixB=generateRandomMatrix(l, l-1, sparsity);
                    importMatrix(conn, "A", matrixA);
                    importMatrix(conn, "B", matrixB);
                    importMatrix2(conn, "A2", matrixA, true);
                    importMatrix2(conn, "B2", matrixB, false);

                    TimedMatrixResult approach0=multiply_approach0(matrixA, matrixB);
                    long time_approach0=approach0.timeNano;
                    TimedMatrixResult approach1=multiply_approach1(conn, "A", "B");
                    long time_approach1=approach1.timeNano;
                    TimedMatrixResult approach2=multiply_approach2(conn, "A2", "B2");
                    long time_approach2=approach2.timeNano;
                    System.out.println("In progress with sparcity: " + sparsity + " and size: " + l);
                    writer.append(String.format("%d,%.1f,%d,%d,%d\n",l,sparsity,time_approach0/1000,time_approach1/1000,time_approach2/1000)); // in microsec
                }
            }

            System.out.println("CSV file written successfully!");
        }catch (IOException e) {
            e.printStackTrace();
        }
    }

    // decide max l to be 2^10=1024 for benchmark (very ok for RAM and <5min execution time)
    private static void test_max_size(Connection conn) throws SQLException{
        int l=(int)(Math.pow(2, 10));
        double sparsity=0.1;
        double[][] test_matrix=generateRandomMatrix(l-1, l, sparsity);
        //importMatrix(conn, "testmatrix", test_matrix); // 40 MB is very ok for 8 GB RAM (l=2^10 and sparsity=0.1) and <5min
        importMatrix2(conn, "testmatrix", test_matrix, true); // 1440 kB is very ok for 8 GB RAM (l=2^10 and sparsity=0.1) and <1min

        System.out.println(getTableSize(conn, "testmatrix"));
    }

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
}
