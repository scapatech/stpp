package com.scapatech.utils.type;

/**
 * <code>Type</code>
 * 
 * @author Stefan Daume, Scapa Technologies Limited 
 * @since  13-Sep-02
 */
public interface Type {
    
    /**
     * The core method of this interface. The implementation of this
     * method must verify whether the object given as an argument does 
     * conform with the type that the implementation of this interface
     * represents. 
     * 
     * @param	value the object which should be validated
     * @return true if the <code>value</code> is of the specified type,
     * 			false otherwise
     */
    public boolean isOfType(Object value);
        
    /**
     * Returns a <code>String</code> representing the alias by which 
     * this type is referenced, i.e. in the application document.
     */        
    public String getTypeName();
    
}