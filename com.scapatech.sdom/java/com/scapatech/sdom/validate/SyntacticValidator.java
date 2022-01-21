package com.scapatech.sdom.validate;

import com.scapatech.sdom.Element;
import com.scapatech.sdom.Attribute;
import com.scapatech.sdom.Value;


public interface SyntacticValidator {
    
    public void validate(Element contextElement, Element child) throws SyntaxException;
    
    public void validate(Element contextElement, Attribute attr) throws SyntaxException;
    
    public void validate(Element contextElement, Value value) throws SyntaxException;
    
    public void setVersion(short versionIdentifier);
    
    public short getVersion();

}
