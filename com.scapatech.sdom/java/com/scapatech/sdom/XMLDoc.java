package com.scapatech.sdom;


import java.util.ArrayList;
import java.util.List;

import com.scapatech.sdom.parser.XMLCharacterHandler;
import com.scapatech.sdom.utils.version.tasklang.Versions;

/**
 * <code>XMLDoc</code> represents XML documents in the context of the Scapa
 * StressTest software. Client programmers may operate at this level or use
 * the more specific extensions of this class. 
 * <BR>
 * NOTE that a document's root node and its documents element are not 
 * equivalent. The root node is an abstract super node which has the 
 * document element as its child as well as the XML declaration, potential
 * processing instructions and comment nodes.
 * <BR>
 * Most client application will access retrieve the document <code>Element</code>
 * which
 * provides methods to traverse, search and edit the documents main content.
 * <BR><BR>
 * @see com.scapatech.sdom.task.TaskDoc
 * @see com.scapatech.sdom.app.AppDoc
 * @see com.scapatech.sdom.Element
 *
 * 	@author Stefan Daume, Steven McGovern.
 *	@version	2.0, 04/04/03
 */
public abstract class XMLDoc implements Cloneable {
    private Element root;
    private Element documentElement;
    private boolean validating;
    
    /**
     * Creates an instance of XMLDoc with no document element set and syntactic 
     * validation switched on.
     *
     * @exception com.scapatech.sdom.SDOMException
     */
    protected XMLDoc() throws SDOMException {
        this(null, true);   
    }
    
    
    /**
     * Creates an instance of XMLDoc with the given document element and syntactic 
     * validation switched on.
     *
     * @param documentElement the document of this XML document
     * @exception com.scapatech.sdom.SDOMException
     */
    protected XMLDoc(Element documentElement) throws SDOMException  {
        this(documentElement, true);   
    }
    
    
    /**
     * Creates an instance of XMLDoc with no document element set and syntactic 
     * validation set to the provided argument.
     *
     * @param validating validation policy of this <code>XMLDoc</code>; validates if
     *        true, validates not if false
     * @exception com.scapatech.sdom.SDOMException
     */
    protected XMLDoc(boolean validating) throws SDOMException  {
        validatingSyntax(validating);
    }
    
    
    /**
     * Creates an instance of XMLDoc with the given document element and syntactic 
     * validation set to the provided argument.
     *
     * @param documentElement the document of this XML document
     * @param validating validation policy of this <code>XMLDoc</code>; validates if
     *        true, validates not if false
     * @exception com.scapatech.sdom.SDOMException
     */
    protected XMLDoc(Element documentElement, boolean validating) throws SDOMException  {
        setDocumentElement(documentElement);
        validatingSyntax(validating);
        documentElement.setVersionNumber( getVersionNumber() );
    }
    
    
    /**
     * Replaces the current document element with the new one. Note that this 
     * affects all elements contained within the current document element.
     * The current validation policy will be applied to the new document 
     * element.
     *
     * @param documentElement the new document of this XML document
     * @return the old document element
     */
    public Element setDocumentElement(Element documentElement) {
        //System.out.println("\n\n\n\nSetting DOC element: "+documentElement.toString()+"\n\n\n\n");
        Element oldDocumentElement = this.documentElement;
        this.documentElement = documentElement;
        validatingSyntax(validating);
        return oldDocumentElement;
    }
    
    
    /**
     * Sets the validation policy for this <code>XMLDoc</code>.
     * <BR><BR>
     * NOTE that this will not result in an automatic revalidation of the 
     * document if the validation policy has been set to <code>true</code>.
     * Thus the document might be syntactically invalid. Call the validateDocumentElement
     * to initiate a syntactic revalidation of the document.
     *
     * @param validating validation policy of this <code>XMLDoc</code>; validates if
     *        true, validates not if false
     */
    public void validatingSyntax(boolean validating) {
        this.validating = validating;
        if (documentElement != null) {
           documentElement.setSyntacticValidation(validating);
        }
    }
    
    
    /**
     * Returns the current validation policy for this <code>XMLDoc</code>.
     * True if validation is activated, false otherwise.
     *
     * @return validation policy - true if validation is activated, false otherwise.
     */
    public boolean getValidationPolicy() {
        return this.validating;   
    }
    
    
    /**
     * Validates the document element tree of this <code>XMLDoc</code>
     *
     * @exception com.scapatech.sdom.SDOMException if validation is not switched
     *            on or if a syntactic error was encountered
     *
    private void validateDocumentElement() throws SDOMException {
        
    }*/
    
    
    /**
     * Confirms the validity of this document.
     *
     * @return true if this is a valid document; exception otherwise
     * @exception SDOMException if this is not a valid document; this should
     *            be an instance of SyntaxException
     */
    public abstract boolean isValidDocument() throws SDOMException;
    
    
    /**
     * Implement this method to retrieve the version number of the 
     * applicable "Task Language" version. The version identifier may be stored in 
     * different elements for different document types. The version number
     * is required such that the document an be validated against the correct
     * language version.
     *
     * @return a String representing the version identifier
     */
    public String getVersionNumber() {
        if (documentElement == null) {
           //return null;
           // return the deafult instead
           return Versions.vn_Default;  
        } else {
           String v;
           if (((v = documentElement.getVersionNumber()) != null) && (v.length() > 0)) {
              return v;
           } else {
              return null;
           }
        }
    }
    
    
    /**
     * Returns the current document element of this <code>XMLDoc</code>.
     *
     * @return the current document element
     */
    public Element getDocumentElement() {
        return documentElement;   
    }
    
    
    public abstract Element createElement(String localName, Namespace ns) throws SDOMException;
    
    public abstract Attribute createAttribute(String localName, Namespace ns, String value) throws SDOMException;

    public abstract ElmtVal createElementValue(String localName) throws SDOMException;
    
    /**
     * Returns a String representation of this <code>XMLDoc</code>. This is
     * equivalent to the content that will be written to a file if this
     * instance of <code>XMLDoc</code> is saved.
     * 
     * @return String representation of this <code>XMLDoc</code>
     */
    public final String toString() {
        StringBuffer docBuffer = new StringBuffer();
        docBuffer.append("<?xml version=\"1.0\" encoding=\"Cp1252\"?>");
        docBuffer.append("\n");
        docBuffer.append(documentElement.toString());
        
        return docBuffer.toString();   
    }
    
    public final String toXMLString(XMLCharacterHandler charHandler) {
        StringBuffer docBuffer = new StringBuffer();
        docBuffer.append("<?xml version=\"1.0\" encoding=\"Cp1252\"?>");
        docBuffer.append("\n");
        docBuffer.append(documentElement.toXMLString(charHandler));
        
        return docBuffer.toString();   
    }


    public Object clone() {
        XMLDoc o = null;
        
        try {
           o = (XMLDoc)super.clone();   
        } catch(CloneNotSupportedException ex) {
           ex.printStackTrace(); 
        }
        // clone handles
        if (o.root != null) {
           o.root = (Element)o.root.clone();   
        }
        if (o.documentElement != null) {
           o.documentElement = (Element)o.documentElement.clone();   
        }
        // validating is a primitive, thus no need to clone it explicitly
        
        return o;
    }
    
    
   public final List getElementsByTagName(String name) {
       ArrayList ls = new ArrayList();
       
       if (documentElement != null) {
          if (documentElement.getQName().getQualifiedName().equals(name)) {
             ls.add(documentElement);
          }
		  ls.addAll( documentElement.getElementsByTagName(name) );
       }
       
       return ls;
   }
}