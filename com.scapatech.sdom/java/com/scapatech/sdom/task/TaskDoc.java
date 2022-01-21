package com.scapatech.sdom.task;


import com.scapatech.sdom.*;
import com.scapatech.sdom.validate.SyntaxException;


public class TaskDoc extends XMLDoc {
    
    public TaskDoc() throws SDOMException  {
        
    }
    
    public TaskDoc(boolean validate) throws SDOMException  {
        super(validate);
    }
    
    
    public TaskDoc(Element documentElement, boolean validate) throws SDOMException {
        super(documentElement, validate);
        if (!(documentElement instanceof UsecaseElement)) {
           throw new SyntaxException();   
        }
    }
    
    
    public Element createElement(String name, Namespace ns) throws SDOMException{
        return TaskElementFactory.createElement(name, ns, getVersionNumber(), getValidationPolicy());   
    }
    
    public Attribute createAttribute(String name, Namespace ns, String value) throws SDOMException {
        return TaskElementFactory.createAttribute(name, ns, value);
    }

    public ElmtVal createElementValue(String value) throws SDOMException {
        return (ElmtVal)TaskElementFactory.createElementValue(value);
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
    
    //public String getVersionNumber() {
      //  return Versions.vn_2_0; 
        //return getDocumentElement().getAttributeValue("baseVersion");
        //return null;   
    //}
}
