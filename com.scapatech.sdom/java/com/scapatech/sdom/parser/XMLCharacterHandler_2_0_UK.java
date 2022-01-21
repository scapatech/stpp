package com.scapatech.sdom.parser;

class XMLCharacterHandler_2_0_UK implements XMLCharacterHandler, UnicodeCharacterSet 
{
    static final int XML_SAFE_VALUE_1 		= Integer.parseInt("9", 16);
    static final int XML_SAFE_VALUE_2 		= Integer.parseInt("A", 16);
    static final int XML_SAFE_VALUE_3 		= Integer.parseInt("D", 16);
    static final int XML_SAFE_RANGE_START_1 = Integer.parseInt("20", 16);
    static final int XML_SAFE_RANGE_END_1 	= Integer.parseInt("D7FF", 16);
    static final int XML_SAFE_RANGE_START_2 = Integer.parseInt("E000", 16);
    static final int XML_SAFE_RANGE_END_2 	= Integer.parseInt("FFFD", 16);
    static final int XML_SAFE_RANGE_START_3 = Integer.parseInt("10000", 16);
    static final int XML_SAFE_RANGE_END_3 	= Integer.parseInt("10FFFF", 16);
    
    static final int HIGH_SURROGATE_START 	= 0xD800;
    static final int HIGH_SURROGATE_END 	= 0xDBFF;
    static final int LOW_SURROGATE_START 	= 0xDC00;
    static final int LOW_SURROGATE_END 		= 0xDFFF;

    public String decodeElementValue(String value) throws ParseException
	{
        // we have to take care of our special char references representing 
        // formfeed and backspace here
        char[] chars = value.toCharArray();
        StringBuffer decodedValue = new StringBuffer();
        char[] fF = DeclaredInternalEntities.FORMFEED_ENTITY_VALUE.toCharArray();
        char[] bS = DeclaredInternalEntities.BACKSPACE_ENTITY_VALUE.toCharArray();
        boolean entityMatch = false;
        
        for (int i = 0; i < chars.length; i++) {
        	entityMatch = false;
        	 	
        	if (chars[i] == fF[0]) {
        		int fFL = fF.length;
        		entityMatch = true;
        		if ((chars.length - i) > fFL) {
        			for (int ii = 1; ii < fFL; ii++) {
        				if (!(chars[i+ii] == fF[ii])) {
        					entityMatch = false;
        					break;		
        				}	
        			} 	
        			if (entityMatch) {
        				decodedValue.append(UnicodeCharacterSet.FORMFEED);
        				i = i + fFL - 1;
        			}
        		} else {
        			entityMatch = false;	
        		}
        	} 
        	
        	if ((chars[i] == bS[0]) && !entityMatch) {
        		int bSL = bS.length;
        		entityMatch = true;
        		if ((chars.length - i) > bSL) {
        			for (int ii = 1; ii < bSL; ii++) {
        				if (!(chars[i+ii] == bS[ii])) {
        					entityMatch = false;
        					break;		
        				}	
        			} 	
        			if (entityMatch) {
        				decodedValue.append(UnicodeCharacterSet.BACKSPACE);
        				i = i + bSL - 1;
        			}
        		} else {
        			entityMatch = false;	
        		}
        	}
        	
        	if (!entityMatch) {
        		decodedValue.append(chars[i]);	
        	}
        }        
             
        return unquoteElementValue(decodedValue.toString());   
    }
    
    public String decodeAttributeValue(String value) 
    {
        return value;    
    }
    
    /**
     * Removes the quotes in this element. This method will be called by the
     * decodeElementValue method.
     */
    public String unquoteElementValue(String value) {
        char[] charr = value.toCharArray();
        StringBuffer sb = new StringBuffer();
        
        int mark1 = -1,
            mark2 = -1; 
        
        for (int i = 0; i < charr.length; i++) {
            if (mark2 != -1) {
               if (charr[i] == DOUBLEQUOTE) {
                  mark2 = i;
               } else if (!Character.isWhitespace(charr[i])) {
                  mark2 = -1;
               }
            } else if (mark1 != -1) {
               if (charr[i] == DOUBLEQUOTE) {
                  mark2 = i;
               }
            } else if (mark1 == -1) {
               if (!Character.isWhitespace( charr[i] )) {
                  if (charr[i] == DOUBLEQUOTE) {
                     mark1 = i; 
                  } else {
                     sb.append(charr);
                     return sb.toString();
                  }
               }
            }
        }
        
        if ((mark1 == -1) || (mark2 == -1)) {
           sb.append(charr);
        } else {
           sb.append(charr, mark1+1, (mark2-(mark1+1))); 
        }
        
        return sb.toString();
    }
    
    public String encodeElementValue(String value)
    {
    	return quoteElementValue(encodeString(value));
    }
    
    public String encodeAttributeValue(String value)
    {
    	return encodeString(value);
    }

    private String encodeString(String raw)
    {
    	StringBuffer sb = new StringBuffer();
    	char[] cs = raw.toCharArray();
        
        for (int i=0; i<cs.length; i++)
        	if (isSurrogate(cs[i], true) && i<cs.length-1 && isSurrogate(cs[i+1], false))
        		sb.append("&#x" + hexadecimalise(0x10000 + (((cs[i] & 0x3ff) << 10) | (cs[++i] & 0x3ff))) + ";");	// Current char is first in a unicode surrogate pair
        	else
        		sb.append(encodeCharacter(cs[i]));
        
        return sb.toString();
    }
    
    private String encodeCharacter(char c) 
	{
		String encoded = CharacterXMLReferenceTable.getXMLReferenceForChar(c);
		
		if (encoded == null && c >= 32 && c <= 126 && c != 93)
			encoded = String.valueOf(c);
			
		if (encoded == null && isXmlEncodingSafe(c))
			encoded = "&#x" + hexadecimalise(c) + ";";
		
		if (encoded == null)
			encoded = "SCAPA[" + (int)c + "]";	// This should perhaps never be reached now, not since we started correctly (hopefully) encoding unicode surrogate pairs.

		return encoded;
	}
    
    private boolean isSurrogate(int c, boolean high)
    {
    	if (high)
    		return c >= HIGH_SURROGATE_START && c <= HIGH_SURROGATE_END;
   		else
			return c >= LOW_SURROGATE_START && c <= LOW_SURROGATE_END;
    }
	
	private boolean isXmlEncodingSafe(int c)
	{
		if (c == XML_SAFE_VALUE_1 || c == XML_SAFE_VALUE_2 || c == XML_SAFE_VALUE_3)
			return true;

		if (c >= XML_SAFE_RANGE_START_1 && c <= XML_SAFE_RANGE_END_1)
			return true;

		if (c >= XML_SAFE_RANGE_START_2 && c <= XML_SAFE_RANGE_END_2)
			return true;

		if (c >= XML_SAFE_RANGE_START_3 && c <= XML_SAFE_RANGE_END_3)
			return true;

		return false;
	}
	
	private String hexadecimalise(int c)
	{
    	String hexString = Integer.toHexString(c).toUpperCase();
    	
    	while (hexString.length() < 4)
    		hexString = "0" + hexString;
    	
    	return hexString;
	}
    
    public String encodeElementValue_Old(String value)
    {
        char[] cs = value.toCharArray();
        StringBuffer sb = new StringBuffer();
        
        String next;
        
        for(int i = 0; i<cs.length; i++)
        {
           if ((next = CharacterXMLReferenceTable.getXMLReferenceForChar(cs[i])) != null)
           {
              sb.append(next);
           }
           else
           {
	           	if(((int)cs[i]) > 126 || ((int)cs[i]) < 32)
	           	{	           		
					/*//Need to further encode certain ranges of characters (limit imposed by XML 1.0 W3C specification).
	           		
	           		//#x9 | #xA | #xD | [#x20-#xD7FF] | [#xE000-#xFFFD] | [#x10000-#x10FFFF]
	           		int value_1 = Integer.parseInt("9", 16);
	           		int value_2 = Integer.parseInt("A", 16);
	           		int value_3 = Integer.parseInt("D", 16);
	           		
	           		int range_1_start = Integer.parseInt("20", 16);
	           		int range_1_end = Integer.parseInt("D7FF", 16);
	           		
	           		int range_2_start = Integer.parseInt("E000", 16);
	           		int range_2_end = Integer.parseInt("FFFD", 16);
	           		
	           		int range_3_start = Integer.parseInt("10000", 16);
	           		int range_3_end = Integer.parseInt("10FFFF", 16);
	           		
	           		if( (((int)cs[i])==value_1)
						||
						(((int)cs[i])==value_2)
						||
						(((int)cs[i])==value_3)
						||
						((((int)cs[i])>=range_1_start) && (((int)cs[i])<=range_1_end))
						||
						((((int)cs[i])>=range_2_start) && (((int)cs[i])<=range_2_end))
						||
						((((int)cs[i])>=range_3_start) && (((int)cs[i])<=range_3_end))
						)
	           		{
						sb.append("&#x"+Integer.toHexString((int)cs[i])+";");
	           		}
	           		else
	           		{*/
						//String err_msg = new StringBuffer().append("XMLCharacterHandler_2_0_UK.encodeElementValue() Error: Invalid character. Numeric value[").append((int)cs[i]).append("].").toString();
						//System.err.println(err_msg);						
						
						//sb.append("SCAPAXMLBAD[");
	           	    
	           	    	// Scapa custom encoding.
	           	    //////////
						//sb.append("SCAPA[");
						//sb.append((int)cs[i]);
						//sb.append("]");	           	    	           	   
					//////////	
	           	    
	           	    	// Replacement for Scapa custom encoding. Use hexadecimal numeric character references.
					//////////
	           	    	sb.append("&#x");	           	    		           	    		           	    		           	   	           	    	
	           	    	String temp1 = Integer.toHexString((int)cs[i]).toUpperCase();
	           	    	
	           	    	for(int a=0; a<(4-temp1.length()); a++)
	           	    	{
	           	    	    sb.append("0");
	           	    	}
	           	    	
	           	    	sb.append(temp1);
	           	    	sb.append(";");
	           	    //////////
						
	           		/*}*/
	           	}
	           	else
	           	{
					//printable ASCII character.
					sb.append(cs[i]);
	           	}
           }
        }
        
        return quoteElementValue(sb.toString());
    }
    
    public String encodeAttributeValue_Old(String value) {
        char[] cs = value.toCharArray();
        StringBuffer sb = new StringBuffer();
        
        String next;
        
        for (int i = 0; i < cs.length; i++)
        {
           if ((next = CharacterXMLReferenceTable.getXMLReferenceForChar(cs[i])) != null)
           {
              sb.append(next);
           }
           else
           {
				if(((int)cs[i]) > 126 || ((int)cs[i]) < 32)
	           	{
					/*//Need to further encode certain ranges of characters (limit imposed by XML 1.0 W3C specification).
	           		
	           		//#x9 | #xA | #xD | [#x20-#xD7FF] | [#xE000-#xFFFD] | [#x10000-#x10FFFF]
	           		int value_1 = Integer.parseInt("9", 16);
	           		int value_2 = Integer.parseInt("A", 16);
	           		int value_3 = Integer.parseInt("D", 16);
	           		
	           		int range_1_start = Integer.parseInt("20", 16);
	           		int range_1_end = Integer.parseInt("D7FF", 16);
	           		
	           		int range_2_start = Integer.parseInt("E000", 16);
	           		int range_2_end = Integer.parseInt("FFFD", 16);
	           		
	           		int range_3_start = Integer.parseInt("10000", 16);
	           		int range_3_end = Integer.parseInt("10FFFF", 16);
	           		
	           		if( (((int)cs[i])==value_1)
						||
						(((int)cs[i])==value_2)
						||
						(((int)cs[i])==value_3)
						||
						((((int)cs[i])>=range_1_start) && (((int)cs[i])<=range_1_end))
						||
						((((int)cs[i])>=range_2_start) && (((int)cs[i])<=range_2_end))
						||
						((((int)cs[i])>=range_3_start) && (((int)cs[i])<=range_3_end))
						)
	           		{
						sb.append("&#x"+Integer.toHexString((int)cs[i])+";");
	           		}
	           		else
	           		{*/
						//String err_msg = new StringBuffer().append("XMLCharacterHandler_2_0_UK.encodeElementValue() Error: Invalid character. Numeric value[").append((int)cs[i]).append("].").toString();
						//System.err.println(err_msg);						
						
						//sb.append("SCAPAXMLBAD[");
				    
				    	// Scapa custom encoding.
	           	    //////////
						//sb.append("SCAPA[");
						//sb.append((int)cs[i]);
						//sb.append("]");	           	    	           	   
					//////////	
	           	    
	           	    	// Replacement for Scapa custom encoding. Use hexadecimal numeric character references.
					//////////
	           	    	sb.append("&#x");	           	    		           	    		           	    		           	   	           	    	
	           	    	String temp1 = Integer.toHexString((int)cs[i]).toUpperCase();
	           	    	
	           	    	for(int a=0; a<(4-temp1.length()); a++)
	           	    	{
	           	    	    sb.append("0");
	           	    	}
	           	    	
	           	    	sb.append(temp1);
	           	    	sb.append(";");
	           	    //////////
						
	           		/*}*/
	           	}
	           	else
	           	{
					//printable ASCII character.
					sb.append(cs[i]);
	           	}
           }
        }
        
        return sb.toString();
    }
    
    public String quoteElementValue(String value)
    {
        StringBuffer sb = new StringBuffer();
        
        //sb.append(EntityReferences.DOUBLEQUOTE);
        sb.append("\"");
        sb.append(value);
        sb.append("\"");
        //sb.append(EntityReferences.DOUBLEQUOTE);
        
        return sb.toString();
    }
}