package com.scapatech.sdom.type;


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
                                 	CHAR16		= "char16";
    // built-in complex types                           
    public static final String 	OBJECT		= "object",
    								OPAQUE		= "opaque",
   									STRING		= "string",
    							 	BLOCK   	= "block";

    
    private static final PrimitiveType byteType = 
                                    new PrimitiveType() {
                                        public boolean isOfType(String value) {
                                            try {
                                                Byte.valueOf(value);
                                            } catch(NumberFormatException ex) {
                                                return false;   
                                            }
                                            return true;
                                        }
                                        public String getTypeName() {
                                            return BYTE;   
                                        }
                                    };
    private static final PrimitiveType shortType = 
                                    new PrimitiveType() {
                                        public boolean isOfType(String value) {
                                            try {
                                                Short.valueOf(value);
                                            } catch(NumberFormatException ex) {
                                                return false;   
                                            }
                                            return true;
                                        }
                                        public String getTypeName() {
                                            return SHORT;   
                                        }
                                    };
    private static final PrimitiveType intType = 
                                    new PrimitiveType() {
                                        public boolean isOfType(String value) {
                                            try {
                                                Integer.valueOf(value);
                                            } catch(NumberFormatException ex) {
                                                return false;   
                                            }
                                            return true;
                                        }
                                        public String getTypeName() {
                                            return INT;   
                                        }
                                    };
    private static final PrimitiveType longType = 
                                    new PrimitiveType() {
                                        public boolean isOfType(String value) {
                                            try {
                                                Long.valueOf(value);
                                            } catch(NumberFormatException ex) {
                                                return false;   
                                            }
                                            return true;
                                        }
                                        public String getTypeName() {
                                            return LONG;   
                                        }
                                    };
    private static final PrimitiveType floatType = 
                                    new PrimitiveType() {
                                        public boolean isOfType(String value) {
                                            try {
                                                Float.valueOf(value);
                                            } catch(NumberFormatException ex) {
                                                return false;   
                                            }
                                            return true;
                                        }
                                        public String getTypeName() {
                                            return FLOAT;   
                                        }
                                    };
    private static final PrimitiveType doubleType = 
                                    new PrimitiveType() {
                                        public boolean isOfType(String value) {
                                            try {
                                                Double.valueOf(value);
                                            } catch(NumberFormatException ex) {
                                                return false;   
                                            }
                                            return true;
                                        }
                                        public String getTypeName() {
                                            return DOUBLE;   
                                        }
                                    };
    private static final PrimitiveType booleanType = 
                                    new PrimitiveType() {
                                        public boolean isOfType(String value) {
                                            if (   value.equalsIgnoreCase("true")
                                                || value.equalsIgnoreCase("false")) {
                                               return true;
                                            } else {
                                               return false;
                                            }
                                        }
                                        public String getTypeName() {
                                            return BOOLEAN;   
                                        }
                                    };
    private static final PrimitiveType charType = 
                                    new PrimitiveType() {
                                        public boolean isOfType(String value) {
                                            if (value.length() == 1) {
                                                return true;
                                            } else {
                                                return false;   
                                            }
                                        }
                                        public String getTypeName() {
                                            return CHAR;   
                                        }
                                    };
    private static final PrimitiveType char16Type = 
                                    new PrimitiveType() {
                                        public boolean isOfType(String value) {
                                            if (value.length() == 1) {
                                                return true;
                                            } else {
                                                return false;   
                                            }
                                        }
                                        public String getTypeName() {
                                            return CHAR16;   
                                        }
                                    };
                                    
    private static final PrimitiveType stringType = 
                                    new PrimitiveType() {
                                        public boolean isOfType(String value) {
                                            if (value != null) {
                                                return true;
                                            } else {
                                                return false;   
                                            }
                                        }
                                        public String getTypeName() {
                                            return STRING;   
                                        }
                                    };
                                    
                                    
    public static PrimitiveType getPrimitiveType(String typeName) throws TypeException {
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
           return getStringType();
        } else {
           throw new TypeException(); 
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
    
    public static PrimitiveType getStringType() {
        return stringType;
    }
}