package com.scapatech.sdom.parser;




public interface UnicodeCharacterSet {
    // characters with meta-meaning
    public static char DOUBLEQUOTE      = '"';
    public static char SINGLEQUOTE      = '\'';
    public static char LESSTHAN         = '<';
    public static char GREATERTHAN      = '>';
    public static char AMPERSAND        = '&';
    
    // whitespace or control characters
    public static char NEWLINE          = '\n';
    public static char TABULATOR        = '\t';
    public static char BACKSPACE        = '\b';
    public static char CARRIAGERETURN   = '\r';
    public static char FORMFEED         = '\f';
    
    // other unicode characters (locale-specific?)
    public static char NOT					= '¬';
    
    // german "umlaut" characters
    public static char AE_LC_UMLAUT		= 'ä';
    public static char OE_LC_UMLAUT		= 'ö';
    public static char UE_LC_UMLAUT		= 'ü';
    public static char SZ_LC_UMLAUT		= 'ß';
    public static char AE_UC_UMLAUT		= 'Ä';
    public static char OE_UC_UMLAUT		= 'Ö';
    public static char UE_UC_UMLAUT		= 'Ü';
    
    public static char PARAGRAPH_CHAR	= '§';
}