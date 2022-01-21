package com.scapatech.utils;

public class StringCleaner
{

	/**
	 * A general-purpose String cleaning method.
	 * 
	 * Useful for converting general strings (such as file paths, or user-defined strings) into strings
	 * that, because they will contain only alphanumeric characters and the underscore character, are
	 * likely to be useable as valid tokens within some broader context. 
	 * 
	 * Returns a 'clean' version of the 'dirty' input string by replacing any characters other than alphanumeric
	 * characters or the underscore character, with the underscore character. 
	 *  
	 * @param dirty - the string to be cleaned
	 * @return the clean string
	 */
	public static String cleanString(String dirty)
	{
		StringBuffer cleanString = new StringBuffer();
		
		char [] chars = dirty.toCharArray();
		
		for (int i=0; i<chars.length; i++)
			if (Character.isLetterOrDigit(chars[i]) || chars[i] == '_')
				cleanString.append(chars[i]);
			else
				cleanString.append('_');
		
		return cleanString.toString();
	}
	
}