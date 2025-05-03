package org.Aufgabe2;

import java.sql.*;
import java.util.ArrayList;
import java.util.Random;
import java.util.SplittableRandom;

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

            // phase 1/point 3
            importMatrix(conn, "A_toy",generateToyMatrix(l-1,l));
            importMatrix(conn, "B_toy",generateToyMatrix(l,l-1));
            System.out.println("A_toy:");
            double[][] A_toy = generateToyMatrix(l-1,l);
            printMatrix(A_toy);
            System.out.println("-------");
            System.out.println("B_toy:");
            double[][] B_toy = generateToyMatrix(l,l-1);
            printMatrix(B_toy);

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
            System.out.println("Multiply approach0 correct?: "+areMatricesEqual(c_toy, multiply_approach0(A_toy, B_toy)));
            System.out.println("Multiply approach1 correct?: "+areMatricesEqual(c_toy, multiply_approach1(conn, "A_toy", "B_toy")));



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
    public static double[][] multiply_approach0(double[][] m1, double[][] m2) {
        int m = m1.length;
        int l = m1[0].length;
        int n = m2[0].length;

        double[][] result = new double[m][n];

        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                for (int k = 0; k < l; k++) {
                    result[i][j] += m1[i][k] * m2[k][j];
                }
            }
        }

        return result;
    }

    //ph1 point5
    public static ResultSet multiply_approach1(Connection conn, String A, String B){
        String multiplySQL = "SELECT " + A + ".i, " + B + ".j, SUM(" + A + ".val*" + B + ".val)\n" +
                "FROM " + A + ", " + B +"\n" +
                "WHERE " + A + ".j =" + B + ".i\n" +
                "GROUP BY " + A + ".i, " + B + ".j;";
        try{
            Statement stmt = conn.createStatement();
            ResultSet result = stmt.executeQuery(multiplySQL);
            return result;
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

}
