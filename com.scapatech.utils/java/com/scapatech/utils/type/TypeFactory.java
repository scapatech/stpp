package com.scapatech.utils.type;


/**
 * <code>TypeFactory</code> can be used to retrieve validators for complex
 * and primitive type. Those must implement the ComplexType or PrimitiveType
 * interface. TypeFactory provides implementations for the built-in primitive
 * and complex types as defined in Task Language 2.0. 
 *
 * 	@author Stefan Daume, Steven McGovern, Scapa Technologies Limited 
 *	@version	2.0, 12/11/02
 */
public class TypeFactory {
	// built-in primitive types
    public static final String 	BYTE     	= "byte",
                                 	SHORT    	= "short",
                                 	INT      	= "int",
                                 	LONG     	= "long",
                                 	FLOAT    	= "float",
                                 	DOUBLE   	= "double",
                                 	BOOLEAN  	= "boolean",
                                 	CHAR     	= "char",
                                 	CHAR16     	= "char16";
    // built-in complex types                           
    public static final String 	OBJECT		= "object",
    								OPAQUE		= "opaque",
   									STRING		= "string",
    							 	BLOCK   	= "block";
    							 	
    public static final String	DEFAULT		= STRING;


    private static boolean useFallback 		= true;

    
    private static final PrimitiveType byteType = 
                                    new PrimitiveType() {
                                        public boolean isOfType(Object value) {
                                            try {
                                                Byte.valueOf((String)value);
                                            } catch(NumberFormatException ex) {
                                                return false;   
                                            } catch(ClassCastException ex) {
                                            	return false;	
                                            }
                                            return true;
                                        }
                                        public String getTypeName() {
                                            return BYTE;   
                                        }
                                        public String getDefaultValue() {
                                            return "0";   
                                        }
                                    };
    private static final PrimitiveType shortType = 
                                    new PrimitiveType() {
                                        public boolean isOfType(Object value) {
                                            try {
                                                Short.valueOf((String)value);
                                            } catch(NumberFormatException ex) {
                                                return false;   
                                            } catch(ClassCastException ex) {
                                            	return false;	
                                            }
                                            return true;
                                        }
                                        public String getTypeName() {
                                            return SHORT;   
                                        }
                                        public String getDefaultValue() {
                                            return "0";   
                                        }
                                    };
    private static final PrimitiveType intType = 
                                    new PrimitiveType() {
                                        public boolean isOfType(Object value) {
                                            try {
                                                Integer.valueOf((String)value);
                                            } catch(NumberFormatException ex) {
                                                return false;   
                                            } catch(ClassCastException ex) {
                                            	return false;	
                                            }
                                            return true;
                                        }
                                        public String getTypeName() {
                                            return INT;   
                                        }
                                        public String getDefaultValue() {
                                            return "0";   
                                        }
                                    };
    private static final PrimitiveType longType = 
                                    new PrimitiveType() {
                                        public boolean isOfType(Object value) {
                                            try {
                                                Long.valueOf((String)value);
                                            } catch(NumberFormatException ex) {
                                                return false;   
                                            } catch(ClassCastException ex) {
                                            	return false;	
                                            }
                                            return true;
                                        }
                                        public String getTypeName() {
                                            return LONG;   
                                        }
                                        public String getDefaultValue() {
                                            return "0";   
                                        }
                                    };
    private static final PrimitiveType floatType = 
                                    new PrimitiveType() {
                                        public boolean isOfType(Object value) {
                                            try {
                                                Float.valueOf((String)value);
                                            } catch(NumberFormatException ex) {
                                                return false;   
                                            } catch(ClassCastException ex) {
                                            	return false;	
                                            }
                                            return true;
                                        }
                                        public String getTypeName() {
                                            return FLOAT;   
                                        }
                                        public String getDefaultValue() {
                                            return "0";   
                                        }
                                    };
    private static final PrimitiveType doubleType = 
                                    new PrimitiveType() {
                                        public boolean isOfType(Object value) {
                                            try {
                                                Double.valueOf((String)value);
                                            } catch(NumberFormatException ex) {
                                                return false;   
                                            } catch(ClassCastException ex) {
                                            	return false;	
                                            }
                                            return true;
                                        }
                                        public String getTypeName() {
                                            return DOUBLE;   
                                        }
                                        public String getDefaultValue() {
                                            return "0";   
                                        }
                                    };
    private static final PrimitiveType booleanType = 
                                    new PrimitiveType() {
                                        public boolean isOfType(Object value) {
                                        	try {
                                            	if (   ((String)value).equalsIgnoreCase("true")
                                                	|| ((String)value).equalsIgnoreCase("false")) {
                                               		return true;
                                            	} else {
                                               		return false;
                                            	}
                                        	} catch(NullPointerException ex) {
                                        		return false;	
                                        	} catch(ClassCastException ex) {
                                        		return false;	
                                        	}                                            
                                        }
                                        public String getTypeName() {
                                            return BOOLEAN;   
                                        }
                                        public String getDefaultValue() {
                                            return "true";   
                                        }
                                    };
    private static final PrimitiveType charType = 
                                    new PrimitiveType() {
                                        public boolean isOfType(Object value) {
                                        	try {
                                            	if (((String)value).length() == 1) {
                                                	return true;
                                            	} else {
                                                	return false;   
                                            	}
                                        	} catch(NullPointerException ex) {
                                        		return false;	
                                        	} catch(ClassCastException ex) {
                                        		return false;	
                                        	}
                                        }
                                        public String getTypeName() {
                                            return CHAR;   
                                        }
                                        public String getDefaultValue() {
                                            return "0";   
                                        }
                                    };
    private static final PrimitiveType char16Type = 
                                    new PrimitiveType() {
                                        public boolean isOfType(Object value) {
                                        	try {
                                            	if (((String)value).length() == 1) {
                                                	return true;
                                            	} else {
                                                	return false;   
                                            	}
                                        	} catch(NullPointerException ex) {
                                        		return false;	
                                        	} catch(ClassCastException ex) {
                                        		return false;	
                                        	}
                                        }
                                        public String getTypeName() {
                                            return CHAR16;   
                                        }
                                        public String getDefaultValue() {
                                            return "0";   
                                        }
                                    };       
    private static final PrimitiveType primitiveStringType = 
                                    new PrimitiveType() {
                                        public boolean isOfType(Object value) {
                                            if (value != null) {
                                                return true;
                                            } else {
                                                return false;   
                                            }
                                        }
                                        public String getTypeName() {
                                            return STRING;   
                                        }
                                        public String getDefaultValue() {
                                            return "";   
                                        }
                                    };
                                    
    
    // the complex types                                
    private static final ComplexType objectType = 
                                    new ComplexType() {
                                        public boolean isOfType(Object value) {
                                            if (value != null) {
                                                return true;
                                            } else {
                                                return false;   
                                            }
                                        }
                                        public String getTypeName() {
                                            return OBJECT;   
                                        }
                                        public Object getDefaultValue(org.w3c.dom.Document ownerDocument) {
                                            return "";   
                                        }
                                    };
    private static final ComplexType opaqueType = 
                                    new ComplexType() {
                                        public boolean isOfType(Object value) {
                                            if (value != null) {
                                                return true;
                                            } else {
                                                return false;   
                                            }
                                        }
                                        public String getTypeName() {
                                            return OPAQUE;   
                                        }
                                        public Object getDefaultValue(org.w3c.dom.Document ownerDocument) {
                                            return "";   
                                        }
                                    };
    private static final ComplexType complexStringType = 
                                    new ComplexType() {
                                        public boolean isOfType(Object value) {
                                            if (value != null) {
                                                return true;
                                            } else {
                                                return false;   
                                            }
                                        }
                                        public String getTypeName() {
                                            return STRING;   
                                        }
                                        public Object getDefaultValue(org.w3c.dom.Document ownerDocument) {
                                            return "";   
                                        }
                                    };                                                                
    private static final ComplexType blockType = 
                                    new ComplexType() {
                                        public boolean isOfType(Object value) {
                                            if (value != null) {
                                                return true;
                                            } else {
                                                return false;   
                                            }
                                        }
                                        public String getTypeName() {
                                            return STRING;   
                                        }
                                        public Object getDefaultValue(org.w3c.dom.Document ownerDocument) {
                                            return "";   
                                        }
                                    };
    
    // fallback in case we don't know a type 
    // this should be made optional; if an instance of TypeFactory is created
    // the cosntructor must take a TypeHelper which can then be used to access
    // the complex and primitive type elements and query the "validator" attribute
    private static ComplexType complexFallbackType 		= complexStringType;
    private static PrimitiveType primitiveFallbackType	= primitiveStringType; 
    
    
    
    
    
    
    /*
    public static Type getType(String typeName) throws TypeHelperException {
    	try {
    		return getPrimitiveType(typeName);	
    	} catch(TypeHelperException ex1) {
    		try {
    			return getComplexType(typeName);
    		} catch(TypeHelperException ex2) {
    			throw new TypeHelperException("Type error: this is neither a known built-in complex or primitive type \'"+typeName+"\'.");	
    		}
    	}
    }
    */
    
    public static ComplexType getComplexType(String typeName, String validatorClassName) throws TypeHelperException {
    	if ((validatorClassName == null) || (validatorClassName.equals(""))) {
    		return getComplexType(typeName);
    	} else {
    		return getCustomComplexType(typeName, validatorClassName);	
    	}
    } 
    
    public static ComplexType getComplexType(String typeName) throws TypeHelperException {
        if (        typeName.equals( OBJECT ) ) {
           return getObjectType();
        } else if ( typeName.equals( OPAQUE ) ) {
           return getOpaqueType();
        } else if ( typeName.equals( STRING ) ) {
           return getComplexStringType();
        } else if ( typeName.equals( BLOCK ) ) {
           return getBlockType();
        } else {
           if (useFallback) {
           	   return getComplexFallbackType();
           } else {	
           	  throw new TypeHelperException("Type error: unknown built-in complex type \'"+typeName+"\'.");         	
           }
        }
    } 
    
    
    public static PrimitiveType getPrimitiveType(String typeName, String validatorClassName) throws TypeHelperException {
    	if ((validatorClassName == null) || (validatorClassName.equals(""))) {
    		return getPrimitiveType(typeName);
    	} else {
    		return getCustomPrimitiveType(typeName, validatorClassName);	
    	}
    } 
    
                                    
    public static PrimitiveType getPrimitiveType(String typeName) throws TypeHelperException {
        if (        typeName.equals( BYTE ) ) {
           return getByteType();
        } else if ( typeName.equals( SHORT ) ) {
           return getShortType();
        } else if ( typeName.equals( INT ) ) {
           return getIntType();
        } else if ( typeName.equals( LONG ) ) {
           return getLongType();
        } else if ( typeName.equals( FLOAT ) ) {
           return getFloatType();
        } else if ( typeName.equals( DOUBLE ) ) {
           return getDoubleType();
        } else if ( typeName.equals( BOOLEAN ) ) {
           return getBooleanType();
        } else if ( typeName.equals( CHAR ) ) {
           return getCharType();
        } else if ( typeName.equals( CHAR16 ) ) {
           return getChar16Type();    
        } else if ( typeName.equals( STRING ) ) {
           return getPrimitiveStringType();                             
        } 
        else {
           if (useFallback) {	
           	  return getPrimitiveFallbackType();
           } else {
              throw new TypeHelperException("Type error: unknown primitive type \'"+typeName+"\'.");            	
           }
        }
    }
    
    public static PrimitiveType getByteType() {
        return byteType;
    }
    
    public static PrimitiveType getShortType() {
        return shortType;
    }
    
    public static PrimitiveType getIntType() {
        return intType;
    }
    
    public static PrimitiveType getLongType() {
        return longType;
    }
    
    public static PrimitiveType getFloatType() {
        return floatType;
    }
    
    public static PrimitiveType getDoubleType() {
        return doubleType;
    }
    
    public static PrimitiveType getBooleanType() {
        return booleanType;
    }
    
    public static PrimitiveType getCharType() {
        return charType;
    }
    
    public static PrimitiveType getChar16Type() {
        return char16Type;
    }
    
    public static PrimitiveType getPrimitiveStringType() {
        return primitiveStringType;
    }
    
    public static PrimitiveType getPrimitiveFallbackType() {
    	return primitiveFallbackType;	
    }

	public static PrimitiveType getCustomPrimitiveType(String typeName, String className) {
		PrimitiveType primitiveType = null;
		
		try {
			Class primitiveTypeClass = Class.forName(className);
			primitiveType = (PrimitiveType)(primitiveTypeClass.newInstance());	
		} catch(ClassNotFoundException ex) {
			System.out.println("Validator class - "+className+" - for type "+typeName+" is not on the classpath.");
			primitiveType = null;	
		} catch(ClassCastException ex) {
			System.out.println("Validator class - "+className+" - for type "+typeName+" does not implement interface com.scapatech.utils.type.PrimitiveType.");
			primitiveType = null;	
		} catch(IllegalAccessException ex) {
			System.out.println("Validator class - "+className+" - for type "+typeName+" can not be instantiated.");
			primitiveType = null;	
		} catch(InstantiationException ex) {
			System.out.println("Validator class - "+className+" - for type "+typeName+" can not be instantiated.");
			primitiveType = null;	
		}
		
		return primitiveType;
	}


        
    public static ComplexType getObjectType() {
        return objectType;
    }

    public static ComplexType getOpaqueType() {
        return opaqueType;
    }

    public static ComplexType getComplexStringType() {
        return complexStringType;
    }

    public static ComplexType getBlockType() {
        return blockType;
    }
    
    public static ComplexType getComplexFallbackType() {
    	return complexFallbackType;	
    }

	public static ComplexType getCustomComplexType(String typeName, String className) {
		ComplexType complexType = null;
		
		try {
			Class complexTypeClass = Class.forName(className);
			complexType = (ComplexType)(complexTypeClass.newInstance());	
		} catch(ClassNotFoundException ex) {
			System.out.println("Validator class - "+className+" - for type "+typeName+" is not on the classpath.");
			complexType = null;	
		} catch(ClassCastException ex) {
			System.out.println("Validator class - "+className+" - for type "+typeName+" does not implement interface com.scapatech.utils.type.ComplexType.");
			complexType = null;	
		} catch(IllegalAccessException ex) {
			System.out.println("Validator class - "+className+" - for type "+typeName+" can not be instantiated.");
			complexType = null;	
		} catch(InstantiationException ex) {
			System.out.println("Validator class - "+className+" - for type "+typeName+" can not be instantiated.");
			complexType = null;	
		}
		
		return complexType;
	}
}
