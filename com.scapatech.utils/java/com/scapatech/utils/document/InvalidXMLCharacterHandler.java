package com.scapatech.utils.document;

/**
 * Implement this interface in order to provide a replacement for characters
 * that are invalid in the context of XML, but may be part of application
 * specific data.
 * <BR>
 * Provide a custom implementation of this character handler to
 * getCharacterReplacement() in DocumentHelper in order to retrieve
 * an appropriate replacement.  
 */
public interface InvalidXMLCharacterHandler {
	
	public char getCharacterReplacement(char invalidXMLCharacter) throws NullPointerException;
}
