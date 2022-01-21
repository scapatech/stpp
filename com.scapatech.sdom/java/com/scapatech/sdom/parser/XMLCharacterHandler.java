package com.scapatech.sdom.parser;


public interface XMLCharacterHandler {
    
    public String decodeElementValue(String value) throws ParseException;
    
    public String decodeAttributeValue(String value);
    
    public String quoteElementValue(String value);
    
    public String encodeElementValue(String value);
    
    public String encodeAttributeValue(String value);
    
    public String unquoteElementValue(String value);
}