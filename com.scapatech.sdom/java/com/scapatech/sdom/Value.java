package com.scapatech.sdom;


public abstract class Value implements Cloneable{
    
    private StringBuffer val;
    //private Type type = null;   
    
    public Value() {
        val = new StringBuffer();   
    }
    
    public void setValue(String newVal) {
        val.delete(0, Integer.MAX_VALUE);
        val.append(newVal);
    }
    
    public void setValue(StringBuffer newVal) {
        val = newVal;   
    }
    
    public void setValue(char[] newVal) {
        val.delete(0, Integer.MAX_VALUE);
        val.append(newVal);
    }
    
    public String getValueString() {
        return val.toString();   
    }
    
    public StringBuffer getValue() {
        return val;   
    } 
    
    /*
    private void setType(Type valType) {
        this.type = valType;
    }    
    */
    public String toString() {
        return getValueString();   
    }
    
    public Object clone() {
        Value o = null;
        
        try {
           o = (Value)super.clone();   
        } catch(CloneNotSupportedException ex) {
           ex.printStackTrace(); 
        }
        // clone handles
        if (o.val != null) {
           o.val = new StringBuffer( new String(o.val) );
        }
        
        return o;
    }
}