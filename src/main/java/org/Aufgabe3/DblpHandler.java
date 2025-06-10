package org.Aufgabe3;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import java.util.ArrayList;

// http://www.saxproject.org/quickstart.html
// https://www.baeldung.com/java-sax-parser
public class DblpHandler extends DefaultHandler{
    protected String content;
    protected Node bibNode, venueNode, yearNode, articleNode;

    protected String xml; // to prove correctness of parsing (before the structure change=exactly as in toy example)


    // invoked when parsing begins
    public void startDocument () throws SAXException {
        //System.out.println("Start document");
        xml ="";
    }

    // before any starting tag
    public void startElement (String uri, String name,
                              String qName, Attributes atts) throws SAXException{
        content ="";
        if(qName=="bib"){
            bibNode=new Node("bib", "bib", null);
            xml +="<bib>\n   ";
        }

        String key=atts.getValue("key");
        if (key!=null){
            xml +="<"+qName+" key=\""+key+"\">\n      ";
            String[] splitted=key.split("/");  // for example in <article mdate="2024-02-05" key="journals/pvldb/SchmittKAMM23">
            String venue_s_id=splitted[1];
            String article_s_id=splitted[2];

            boolean new_venue=false;
            venueNode=getSpecificChildNode(bibNode, venue_s_id);
            if(venueNode==null){
                venueNode=new Node(venue_s_id, "venue",null);
                new_venue=true;
            }
            articleNode=new Node(article_s_id, qName,null);

            if(new_venue){
                bibNode.addChild(venueNode);
                venueNode.setParent(bibNode);
            }
        }
    }

    // to parse the text inside the tags
    @Override
    public void characters (char ch[], int start, int length)
    {
        for (int i = start; i < start + length; i++) {
            content +=ch[i];
        }

    }

    // before every ending tag
    public void endElement (String uri, String name, String qName) {
        // consider only leaf nodes
        if (qName!="bib" && qName!="article" && qName!="inproceedings" && qName!="proceedings" && qName!="book"
                && qName!="ncollection" && qName!="incollection" && qName!="phdthesis" && qName!= "mastersthesis" && qName!= "www"
                && qName!= "person" && qName!="data"){
            xml +="<"+qName+">"+content+"</"+qName+">\n      ";
            Node leafNode=new Node(null, qName, content);
            leafNode.setParent(articleNode);
            articleNode.addChild(leafNode);

            if(qName=="year"){
                boolean new_year=false;
                yearNode=getSpecificChildNode(venueNode, venueNode.s_id+"_"+content);
                if(yearNode==null){
                    yearNode=new Node(venueNode.s_id+"_"+content, "year",null);
                    new_year=true;
                }
                if(new_year) {
                    yearNode.setParent(venueNode);
                    venueNode.addChild(yearNode);
                }
                articleNode.setParent(yearNode);
                yearNode.addChild(articleNode);
            }

        } else if(qName!="bib"){
            xml +="\b\b\b</"+qName+">\n   ";
        } else{
            xml +="\b\b\b</bib>";
        }
    }

    // executed at the end of the document
    public void endDocument ()
    {
        //System.out.println("End document");
        //System.out.println(xml);
    }

    // in case another venue is encountered, which is same as another vanue previously created, it should not be inserted again in the tree structure
    public Node getSpecificChildNode(Node parentNode, String venue_or_year_s_id){
        for(Node child:parentNode.children){
            if(child.s_id.equals(venue_or_year_s_id)){
                return child;
            }
        }
        return null;
    }

    public void print_children(Node node){
        for(Node child:node.children){
            System.out.print(child.s_id+", ");
        }
        System.out.println();
    }
}
