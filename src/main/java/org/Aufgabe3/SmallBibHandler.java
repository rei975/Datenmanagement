package org.Aufgabe3;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;

// http://www.saxproject.org/quickstart.html
// https://www.baeldung.com/java-sax-parser
public class SmallBibHandler extends DefaultHandler{
    protected String content;

    protected String xml; // to prove correctness of parsing (before the structure change=exactly as in toy example)

    protected boolean allowed_venue; // to include only elements from the specified allowed venues VLDB, SIGMOD und ICDE

    protected ArrayList<String> venues;
    protected String file_name_to_write;

    public SmallBibHandler(String[] venues, String file_name_to_write){
        this.venues=new ArrayList<>();
        this.venues.addAll(Arrays.asList(venues));
        this.file_name_to_write=file_name_to_write;
    }


    // invoked when parsing begins
    public void startDocument () throws SAXException {
        System.out.println("Start document");
        xml ="";
    }

    // before any starting tag
    public void startElement (String uri, String name,
                              String qName, Attributes atts) throws SAXException{
        content ="";
        if(qName=="dblp"){
            xml +="<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                    "<!DOCTYPE dblp SYSTEM \"dblp.dtd\">\n<bib>\n   ";
        }

        String key=atts.getValue("key");
        if (key!=null){
            String[] splitted=key.split("/");  // for example in <article mdate="2024-02-05" key="journals/pvldb/SchmittKAMM23">
            String venue_s_id=splitted[1];

            // only allowed venues should be in my_small_bib.xml
            if(venues.contains(venue_s_id)){
                allowed_venue=true;
                String article_s_id=splitted[2];
                xml +="<"+qName+" key=\""+key+"\">\n      ";
            } else{ // should not appear in the my_small_bib.xml
                allowed_venue=false;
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
                && qName!= "person" && qName!="data" && allowed_venue){
            content=content.replace("&", "&amp;");
            content=content.replace("\"", "&quot;");
            content=content.replace("\'", "&apos;");
            xml +="<"+qName+">"+content+"</"+qName+">\n      ";
        } else if(qName!="bib" && allowed_venue){
            xml +="</"+qName+">\n   ";
        } else if(qName=="dblp"){
            xml +="</bib>";
        }
    }

    // executed at the end of the document
    public void endDocument ()
    {
        System.out.println("End document");
        //System.out.println(xml);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("./src/main/java/org/Aufgabe3/my_small_bib/"+file_name_to_write))) {
            writer.write(xml);
            System.out.println("XML written to "+file_name_to_write);
        } catch (IOException e) {
            System.err.println("Error writing XML to file: " + e.getMessage());
        }
    }
}
