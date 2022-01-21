package com.scapatech.utils.document;

/**
 * Default implementation of the com.scapatech.utils.document.InvalidXMLCharacterHandler
 * interface. Replaces invalid characters with a non-breaking whitespace.
 */
public class DefaultInvalidXMLCharacterHandler
	implements InvalidXMLCharacterHandler, InvalidXMLCharacters {

	/**
	 * @see com.scapatech.utils.document.InvalidXMLCharacterHandler#getCharacterReplacement(char)
	 */
	public char getCharacterReplacement(char invalidXMLCharacter) throws NullPointerException {
		switch (invalidXMLCharacter) {
			case END_OF_MESSAGE	: return ' ';
			case END_OF_TEXT		: return ' ';
			default					: return invalidXMLCharacter;
		}
	}

}
