package com.scapatech.sdom;



public class ValueTypeException extends Exception {
    private String expected;
    private String received;
    
    public ValueTypeException(String e, String r) {
        super();
        expected = e;
        received = r;
    }
    
    public ValueTypeException(String e, String r, String message) {
        super(message);
        expected = e;
        received = r;
    }
    
    
    public void setExpectedType(String e) {
        expected = e;   
    }
    
    public void setReceivedType(String r) {
        received = r;   
    }
    
    public String getExpectedType(String e) {
        return e;   
    }
    
    public String getReceivedType(String r) {
        return r;   
    }
    
}