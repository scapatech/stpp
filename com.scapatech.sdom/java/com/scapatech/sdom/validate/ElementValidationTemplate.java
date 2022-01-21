package com.scapatech.sdom.validate;



/**
 * Classes extending <code>ElementValidationTemplate</code> should implement
 * the default constructor such that it sets the values for the fields that define
 * the valid syntax of an element in the context of SDOM.
 */
public abstract class ElementValidationTemplate {
    ///// the class that this template describes
    protected Class describedClass = null;
    
    ///// some constants to define certain encodings;
    public static final byte ONCE_ONLY       		=  1;  // 'A'
    public static final byte ONCE_OR_NOT     		=  0;  // 'A?'
    public static final byte ONCE_OR_MORE			=  2;  // 'A+'
    public static final byte ONCE_OR_MORE_ANYWHERE	=  3;  // '(A | B)+'
    public static final byte ONCE_OR_MORE_BLOCK		=  4;  // '(A+ , B+)'
    public static final byte ZERO_OR_MORE    		= -1;  // 'A*'
    public static final byte ZERO_OR_MORE_ANYWHERE	= -2;  // '(A | B)*'
    public static final byte ZERO_OR_MORE_BLOCK 		= -3;  // '(A* , B*)'

    ///// child element validation information
    protected Class[]       validChildren       = null;
    protected byte[]        childCardinality    = null;
    
    ///// attribute validation information
    protected String[]      validAttributes     = null;
    protected boolean[]     mandatory           = null;
    protected String[]      defaultValues       = null;
    protected String[]      attributeTypes      = null;
    protected String[][]    enumAttrValues      = null;
    
    ///// value validation information
    protected Boolean       mixedContent        = null;
    protected String        valueType           = null;
    protected String        defaultValue        = null;
    protected String[]      enumValValues       = null;
    
    
    public Class[] getValidChildElements() {
        return validChildren;   
    }
    
    public byte[] getChildCardinality() {
        return childCardinality;   
    }
    
    public String[] getValidAttributes() {
        return validAttributes;   
    }
    
    public boolean[] getAttributePolicy() {
        return mandatory;   
    }
    
    /**
     * Returns a String array specifying the complex or primitive types each attribute
     * must conform to. This must be one of the types listed in TypeFactory.
     *
     * @see com.scapatech.sdom.TypeFactory
     */
    public String[] getAttributeTypes() {
        return attributeTypes;   
    }
    
    public String[] getDefaultAttributeValues() {
        return defaultValues;   
    }
    
    public String[][] getValidAttributeValues() {
        return enumAttrValues;   
    }

    public Boolean getMixedContentPolicy() {
        return mixedContent;   
    }

    /**
     * Returns a String specifying the complex or primitive type this element
     * must conform to. This must be one of the types listed in TypeFactory.
     *
     * @see com.scapatech.sdom.TypeFactory
     */
    public String getValueType() {
        return valueType;   
    }

    public String getDefaultElementValue() {
        return defaultValue;   
    }

    public String[] getValidElementValues() {
        return enumValValues;   
    }
    
    public String getElementName() {
    	if (describedClass == null) {
    		return null;	
    	} else {
    		try {
    			return ((com.scapatech.sdom.Element)describedClass.newInstance()).getQName().getQualifiedName();	
    		} catch(IllegalAccessException ex) {
    			return null;	
    		} catch(InstantiationException ex) {
    			return null;	
    		}
    	}
    }
}
