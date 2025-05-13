package org.Aufgabe2;

import java.sql.ResultSet;

public class TimedMatrixResult {
    public double[][] result_approach0;
    public ResultSet result_approach1_or_2;
    public long timeNano;

    public TimedMatrixResult(double[][] result_approach0, long timeNano) {
        this.result_approach0 = result_approach0;
        this.timeNano = timeNano;
    }

    public TimedMatrixResult(ResultSet result_approach1_or_2, long timeNano) {
        this.result_approach1_or_2=result_approach1_or_2;
        this.timeNano = timeNano;
    }
}