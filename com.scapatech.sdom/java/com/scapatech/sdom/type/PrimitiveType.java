package com.scapatech.sdom.type;



public interface PrimitiveType extends Type {
    
    public boolean isOfType(String value);
    
    public String getTypeName();
}