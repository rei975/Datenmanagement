package org.Aufgabe2;

import java.util.Arrays;
import java.util.stream.Collectors;

public class Vector {
    private final double[] components;

    public Vector(double[] components) {
        this.components = components;
    }

    public double[] getComponents() {
        return components;
    }

    public int size() {
        return components.length;
    }

    @Override
    public String toString() {
        return Arrays.stream(components)
                .mapToObj(Double::toString)
                .collect(Collectors.joining(","));
    }

    public static Vector parse(String input) {
        if (input == null || input.trim().isEmpty()) {
            return new Vector(new double[0]);
        }

        String[] parts = input.split(",");
        double[] values = new double[parts.length];
        for (int i = 0; i < parts.length; i++) {
            values[i] = Double.parseDouble(parts[i].trim());
        }
        return new Vector(values);
    }
}