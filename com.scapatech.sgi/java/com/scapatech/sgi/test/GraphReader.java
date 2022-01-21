package com.scapatech.sgi.test;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import com.scapatech.sgi.SGIProblemInstance;

/**
 * @author stefan
 *
 * To change this generated comment edit the template variable "typecomment":
 * Window>Preferences>Java>Templates.
 * To enable and disable the creation of type comments go to
 * Window>Preferences>Java>Code Generation.
 */
public class GraphReader {
    private SAXParser saxParser;
    private InputSource inputSource;
    private GraphXMLHandler graphXMLHandler;
    
    

    public GraphReader() {
        SAXParserFactory factory = SAXParserFactory.newInstance();
        factory.setValidating(false);
        factory.setNamespaceAware(true);
        try {
           saxParser = factory.newSAXParser();
           //xmlReader = saxParser.getXMLReader();
        } catch(ParserConfigurationException ex) {
           //ex.printStackTrace();
           System.out.println("Errors are bad !!!");    
        } catch(SAXException ex) {
           //ex.printStackTrace();
           //System.out.println("Errors are very bad !!!");    
        }
    }


    public SGIProblemInstance readGraph(String file) {
         try {
            inputSource = new InputSource(
                                new BufferedReader( 
                                    new FileReader (file) ) );
            
            graphXMLHandler = new GraphXMLHandler();                                    
            saxParser.parse(inputSource, graphXMLHandler);
         } catch(SAXException ex) {
            //ex.printStackTrace();
            System.out.println("Errors are bad !!!");    
         } catch(FileNotFoundException ex) {
            //ex.printStackTrace();
            System.out.println("Errors are very bad !!!");   
         } catch(IOException ex) {
            //ex.printStackTrace();
            System.out.println("Errors are very very bad !!!");  
         }
         
         return graphXMLHandler.getSGIProblemInstance();
    }

}
