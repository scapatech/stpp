package com.scapatech.utils.type;

/**
 * <code>PrimitiveType</code> must be implemented by classes validating 
 * primitive types as defined be Scapa Technologies Task Language version 2.0.
 * 
 * @author Stefan Daume, Scapa Technologies Limited 
 * @since  13-Sep-02
 */
public interface PrimitiveType extends Type {
    
    
    /**
     * The core method of this interface. The implementation of this
     * method must verify whether the object given as an argument does 
     * conform with the type that the implementation of this interface
     * represents. 
     * <BR>
     * In the case of primitive type's the value should always be an
     * instance of <code>String</code>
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
    
    
    /**
     * Returns the default value for this type, if any. In the case of
     * primitive types the values can always be represented by String's.
     */
    public String getDefaultValue();
}
