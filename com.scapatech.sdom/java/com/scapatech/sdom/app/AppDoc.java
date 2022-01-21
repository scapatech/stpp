package com.scapatech.sdom.app;


import com.scapatech.sdom.*;
import com.scapatech.sdom.validate.SyntaxException;

public class AppDoc extends XMLDoc {
    
    public AppDoc() throws SDOMException  {
        
    }
    
    public AppDoc(boolean validate) throws SDOMException  {
        super(validate);
    }
    
    
    
    public AppDoc(Element root, boolean validate) throws SDOMException {
        super(root, validate);
        if (!(root instanceof ApplicationElement)) {
           throw new SyntaxException();   
        }
    }
    
    public Element createElement(String name, Namespace ns) throws SDOMException{
        return AppElementFactory.createElement(name, ns, getVersionNumber(), getValidationPolicy());   
    }
    
    public Attribute createAttribute(String name, Namespace ns, String value) throws SDOMException {
        return AppElementFactory.createAttribute(name, ns, value);
    }

    public ElmtVal createElementValue(String value) throws SDOMException {
        return (ElmtVal)AppElementFactory.createElementValue(value);
    }
    
    public boolean isValidDocument() throws SDOMException {
        return getDocumentElement().isValidSyntax(true);   
    }
    
    /*
    public TaskDoc(UsecaseElement root) throws SDOMException {
        super(root);
        if (!(root instanceof UsecaseElement)) {
           throw new SyntaxException();   
        }
    }
    
    public TaskDoc(Element root, boolean validating) throws SDOMException {
        super(root, validating);
        if (!(root instanceof UsecaseElement)) {
           throw new SyntaxException();   
        }
    }*/
}
