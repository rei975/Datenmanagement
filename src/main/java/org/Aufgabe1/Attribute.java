package org.Aufgabe1ph1;

public class Attribute {
    private String name;
    private String datatype;

    public Attribute(String name, String type){
        this.name=name;
        datatype=type;
    }

    public String getName(){
        return name;
    }

    public String getType(){
        return datatype;
    }
}
