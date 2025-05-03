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
            int l=3;
            generate(conn, l, 0.4);

            // phase 1/point 3
            importMatrix(conn, "A_toy",generateToyMatrix(l-1,l));
            importMatrix(conn, "B_toy",generateToyMatrix(l,l-1));
            System.out.println("A_toy:");
            printMatrix(generateToyMatrix(l-1,l));
            System.out.println("-------");
            System.out.println("B_toy:");
            printMatrix(generateToyMatrix(l,l-1));

            // generate C_toy by hand (designed for l=3)
            double[][] c_toy=new double[l-1][l-1];
            c_toy[0][0]=9.0;
            c_toy[0][1]=-7.0;
            c_toy[1][0]=20.0;
            c_toy[1][1]=-27.0;
            importMatrix(conn, "C_toy",c_toy);
            System.out.println("-------");
            System.out.println("C_toy:");
            printMatrix(c_toy);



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



}
