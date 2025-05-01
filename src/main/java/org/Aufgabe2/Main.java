package org.Aufgabe2;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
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
            generate(conn, 3, 0.4);

        } catch (SQLException e) {
            e.printStackTrace();
        }
        System.out.println("Data loaded!");
    }

    public static void generate(Connection connection, int l, double sparsity){
        double[][] matrixA=generateRandomMatrix(l-1, l, sparsity);
        double[][] matrixB=generateRandomMatrix(l, l-1, sparsity);
        System.out.println("A:");
        printMatrix(matrixA);
        System.out.println("-------");
        System.out.println("B:");
        printMatrix(matrixB);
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
}
