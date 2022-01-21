package com.scapatech.sdom.parser;

import java.util.HashMap;

class CharacterXMLReferenceTable 
{
    private static CharacterXMLReferenceTable t = new CharacterXMLReferenceTable();
    private static HashMap lookup;
    
    private CharacterXMLReferenceTable()
    {
        lookup = new HashMap(); 
    
        lookup.put(new Character(UnicodeCharacterSet.DOUBLEQUOTE),		EntityReferences.DOUBLEQUOTE);
        lookup.put(new Character(UnicodeCharacterSet.SINGLEQUOTE),		EntityReferences.SINGLEQUOTE);
        lookup.put(new Character(UnicodeCharacterSet.LESSTHAN),			EntityReferences.LESSTHAN);
        lookup.put(new Character(UnicodeCharacterSet.GREATERTHAN),		EntityReferences.GREATERTHAN);
        lookup.put(new Character(UnicodeCharacterSet.AMPERSAND),		EntityReferences.AMPERSAND);
        lookup.put(new Character(UnicodeCharacterSet.AE_LC_UMLAUT),		EntityReferences.AE_LOWERCASE_UMLAUT);
        lookup.put(new Character(UnicodeCharacterSet.AE_UC_UMLAUT),		EntityReferences.AE_UPPERCASE_UMLAUT);
        lookup.put(new Character(UnicodeCharacterSet.OE_LC_UMLAUT),		EntityReferences.OE_LOWERCASE_UMLAUT);
        lookup.put(new Character(UnicodeCharacterSet.OE_UC_UMLAUT),		EntityReferences.OE_UPPERCASE_UMLAUT);
        lookup.put(new Character(UnicodeCharacterSet.UE_LC_UMLAUT),		EntityReferences.UE_LOWERCASE_UMLAUT);
        lookup.put(new Character(UnicodeCharacterSet.UE_UC_UMLAUT),		EntityReferences.UE_UPPERCASE_UMLAUT);
        lookup.put(new Character(UnicodeCharacterSet.SZ_LC_UMLAUT),		EntityReferences.SZ_LOWERCASE_UMLAUT);
        lookup.put(new Character(UnicodeCharacterSet.PARAGRAPH_CHAR),	EntityReferences.PARAGRAPH_SYMBOL);
        lookup.put(new Character(UnicodeCharacterSet.TABULATOR),		ControlCharacterReferences.TABULATOR);
        lookup.put(new Character(UnicodeCharacterSet.NEWLINE),			ControlCharacterReferences.NEWLINE);
        lookup.put(new Character(UnicodeCharacterSet.CARRIAGERETURN),	ControlCharacterReferences.CARRIAGERETURN);
        lookup.put(new Character(UnicodeCharacterSet.NOT),				UnicodeCharacterReferences.NOT);
        
        //lookup.put(new Character(UnicodeCharacterSet.BACKSPACE), DeclaredInternalEntities.BACKSPACE);
        //lookup.put(new Character(UnicodeCharacterSet.FORMFEED), DeclaredInternalEntities.FORMFEED);
    }
    
    public static String getXMLReferenceForChar(char c) 
    {
        return (String)lookup.get(new Character(c));   
    }
}