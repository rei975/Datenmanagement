package org.Aufgabe2;

public class VectorType {

    public static Vector vector_in(String input) {
        return Vector.parse(input);
    }

    public static String vector_out(Vector v) {
        return v.toString();
    }
}

//cd Datenmanagement
// mvn clean package