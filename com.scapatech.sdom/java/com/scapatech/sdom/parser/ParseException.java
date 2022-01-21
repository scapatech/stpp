package com.scapatech.sdom.parser;


import com.scapatech.sdom.SDOMException;


public class ParseException extends SDOMException {
    
    public ParseException() {
    }
    
    
    public ParseException(String message) {
        super(message);   
    }
}