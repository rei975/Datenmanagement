package org.Aufgabe1ph1;

public class Attribute {
    private String name;
    private int type;

    public Attribute(String name, int type){
        this.name=name;
        this.type=type;
    }

    public String getName(){
        return name;
    }

    public int getType(){
        return type;
    }
}
