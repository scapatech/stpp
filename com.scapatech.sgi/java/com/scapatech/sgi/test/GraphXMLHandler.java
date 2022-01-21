package com.scapatech.sgi.test;

import org.xml.sax.helpers.DefaultHandler;
import org.xml.sax.SAXException;
import org.xml.sax.Attributes;

import com.scapatech.sgi.SGIProblemInstance;
import com.scapatech.sgi.graph.*;

import java.util.ArrayList;
import java.util.HashMap;


/**
 * @author stefan
 *
 * To change this generated comment edit the template variable "typecomment":
 * Window>Preferences>Java>Templates.
 * To enable and disable the creation of type comments go to
 * Window>Preferences>Java>Code Generation.
 */

public class GraphXMLHandler extends DefaultHandler {
	private static final String 	ISOMORPHISM	=	"isomorphism",
									PROBLEM		=	"problem",
									MODEL		=	"model",
									PATTERN		= 	"pattern",
									GRAPH		=	"graph",
									NODE		=	"node",
									EDGE		=	"edge",
									LABEL		=	"label",
									PROPERTY	=	"property",
									DIRECTION	=	"direction";
										
    protected String propertyType = null;
    protected String propertyValue = null;

	
    protected ArrayList patternGraph;
    protected ArrayList modelGraph;
    protected ArrayList currentList;
    protected ArrayList openList;
    protected int 	modelNodeCount = 0,
    					modelEdgeCount = 0,
    					patternNodeCount = 0,
    					patternEdgeCount = 0;
    protected HashMap nsMap; // maps URIs on NameSpace instances
    protected HashMap qnMap; // maps URIs+localName on QName instances
    protected StringBuffer characterBuffer = new StringBuffer();;
    
    public GraphXMLHandler() {
        patternGraph = new ArrayList();
        modelGraph = new ArrayList();
        openList = new ArrayList();
        nsMap = new HashMap();
    }
        
    
    public SGIProblemInstance getSGIProblemInstance() {
    	SGIProblemInstance sgiProblemInstance = null;
    	
    	sgiProblemInstance = new SGIProblemInstance(patternGraph, modelGraph);
    	
        return sgiProblemInstance;   
    }
    
    
    public void startDocument() throws SAXException {
        // create a new document instance and set the current validation made (ON/OFF)
    }
  
    public void endDocument() throws SAXException {
        // do some sanity checks to make sure that everything was handled fine
    }
    
    public void startElement(String namespaceURI, String localName, 
                               String qName, Attributes atts)
                                                     throws SAXException {
                                                        
        // at the start of a new element we must empty the characterBuffer
        // it can only contain ignorable whitespace or is empty anyway
        characterBuffer.delete(0, characterBuffer.length());
        
        MetaDataNode node = null;
        MetaDataEdge edge = null;
        
        if (localName.equals(MODEL)) {
        	currentList = modelGraph;	
        } else if (localName.equals(PATTERN)) {
        	currentList = patternGraph;
        } else if (localName.equals(NODE)) {
        	node = new MetaDataNode();
        	node.setIndex(atts.getValue("", "index"));
        	//System.out.println("Found node: "+node.toString());
        	openList.add(0, node);
        } else if (localName.equals(EDGE)) {
        	edge = new MetaDataEdge();
        	edge.setIndex(atts.getValue("", "index"));
        	edge.setNode1(atts.getValue("", "node1"));
        	edge.setNode2(atts.getValue("", "node2"));
        	//System.out.println("Found edge: "+edge.toString());
        	openList.add(0, edge);
        } else if (localName.equals(DIRECTION)) {
        	if (openList.get(0) instanceof MetaDataEdge) {
        		edge = (MetaDataEdge)openList.get(0);
        		edge.setDirection(atts.getValue("", "type"));	
        	} else {
        		throw new SAXException("Invalid tag <direction> in <"+localName+">.");
        	}
        } else if (localName.equals(PROPERTY)) {
        	propertyType = atts.getValue("", "type");
        }
    }
        
    
    public void endElement(String namespaceURI, String localName, String qName)
                                                            throws SAXException {
        MetaDataNode node = null;
        MetaDataEdge edge = null;
        
        
        try {
        	if (localName.equals(MODEL)) {
        		currentList = null;	
        	} else if (localName.equals(PATTERN)) {
        		currentList = null;
        	} else if (localName.equals(NODE)) {
        		node = (MetaDataNode)openList.get(0);
        		//System.out.println("Closed node: "+node.toString());
        		currentList.add(node);
        		openList.remove(0);
        	} else if (localName.equals(EDGE)) {
        		edge = (MetaDataEdge)openList.get(0);
        		currentList.add(edge);
        		//System.out.println("Closed edge: "+edge.toString());
        		openList.remove(0);
        	} else if (localName.equals(DIRECTION)) {
        		// do nothing
        	} else if (localName.equals(PROPERTY)) {
        		propertyValue = characterBuffer.toString();
        		Object openItem = openList.get(0);
        		if (openItem instanceof MetaDataNode) {
        			((MetaDataNode)openItem).addProperty(new MetaDataProperty(propertyType, propertyValue));
        			propertyType = null;
        			propertyValue = null;
        		} else if (openItem instanceof MetaDataEdge) { 
        			((MetaDataEdge)openItem).addProperty(new MetaDataProperty(propertyType, propertyValue));
        			propertyType = null;
        			propertyValue = null;
        				
        		} else {
        			throw new SAXException("Orphaned property.");
        		}
        	}
        } catch (ClassCastException ex) {
        	//ex.printStackTrace();
        	throw new SAXException(ex.getMessage());	
        }
    } 
    
    /**
     * Convenience method to test whether the given String contains only whitespace
     * as defined by the Java API.
     *
     * @return true if for each char in s the method Character.isWhiteSpace(char)
     *         would return true, false otherwise
     */
    private boolean isWhitespaceOnly(String s) {
        char[] c = s.toCharArray();
        
        for (int i = 0; i < c.length; i++) {
           if (!Character.isWhitespace(c[i])) {
              return false;
           }
        }
        
        return true;
    }
    
    
    public void startPrefixMapping (String prefix, String namespaceURI) throws SAXException {
    } 
   
    public void endPrefixMapping (String prefix) throws SAXException {
        //System.out.println ("End namespace prefix: " + prefix);
    }
    
    public void processingInstruction(String target, String data) throws SAXException {
        System.out.println("PROCESSING: ");
        System.out.println("   "+target);
        System.out.println("   "+data);
    }
    
    public void skippedEntity(String target) throws SAXException {
        System.out.println("SKIPPED: ");
        System.out.println("   "+target);
    }
    
    
    public void notationDecl(String name, String publicID, String systemID) throws SAXException {
        System.out.println("NOTATION: ");
        System.out.println("   "+name);
        System.out.println("   "+publicID);
        System.out.println("   "+systemID);
    }
    
    public void characters (char[] chars, int start, int length) throws SAXException {     
        //String text = new String (chars, start, length) ;
        characterBuffer.append(chars, start, length) ;
        //System.out.println("Reporting new chars: "+text) ;
        //System.out.println("CharacterBuffer contains: "+characterBuffer.toString());
        /*
        System.out.println ("characters: >>" + text + "<<");
        //if (!text.trim().equals("")) {
            System.out.println("TEXT IS: "+text);
            try {
                Element element = (Element)openTags.get(0);
                ElmtVal ev;
                if ((ev = element.getElmtVal()) == null) {
                   ev = new ElmtVal();
                   ev.setValue(text);
                } else {
                   ev.setValue(ev.getValueString()+text);
                }
                element.setElmtVal(ev);
                System.out.println("VALUE: "+element+"\n");
            } catch (SDOMException ex) {
                ex.printStackTrace();  
            }
        //} 
        */
    } 
  
    public void ignorableWhitespace (char[] chars, int start, int length) throws SAXException  {
        //System.out.println (length + " characters of ignorable whitespace") ;
    }
  
    public void error (SAXException e) throws SAXException {
        System.out.println("\n\n\n\n\nUIIH AN ERROR\n\n\n\n\n\n");
        //System.out.println ("Recoverable error on line " + locator.getLineNumber () + 
        //                    ", column " + locator.getColumnNumber () + "\n\t" + e.getMessage ()) ;
    }
  
    public void warning (SAXException e) throws SAXException {
        System.out.println("\n\n\n\n\nUIIH A WARNING\n\n\n\n\n\n");
        
        //System.out.println ("Warning on line " + locator.getLineNumber () + ", column " +
        //                    locator.getColumnNumber () + "\n\t" + e.getMessage ()) ;
    }
  
    public void fatalError (SAXException e) throws SAXException {
        //System.out.println ("Fatal error on line " + locator.getLineNumber () + ", column " +
        //                    locator.getColumnNumber () + "\n\t" + e.getMessage ());
        System.out.println("\n\n\n\n\nUIIH A FATAL ERROR\n\n\n\n\n\n");
        throw e ;
    }
}
