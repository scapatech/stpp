package com.scapatech.utils.document;

/**
 * Provides a listing of characters according to the XML specification,
 * thus must not appear in an XML document and would cause a parser error
 * if they do.
 */
public interface InvalidXMLCharacters {
	public static char	END_OF_MESSAGE		= '\u0004',
						END_OF_TEXT			= '\u0003';
}
