package org.Aufgabe3;

import java.util.ArrayList;

public class Node {
    protected int id, post, new_id, new_post;
    protected String s_id;
    protected String type;
    protected String content;

    protected ArrayList<Node> children;
    protected Node parent;

    public Node(String s_id, String type, String content){
        this.s_id=s_id;
        this.type=type;
        this.content=content;

        if(s_id!=null){
            children=new ArrayList<>();
        }
    }

    public void setParent(Node parent){
        this.parent=parent;
    }

    public void addChild(Node child){
        children.add(child);
    }
}
