package com.scapatech.sdom.parser;


import com.scapatech.sdom.utils.version.tasklang.Versions;
import com.scapatech.sdom.utils.version.tasklang.VersionTable;
import com.scapatech.sdom.utils.version.UnsupportedVersionException;
import java.util.Locale;


public class XMLCharacterHandlerFactory implements Versions {
    public  static Locale LOCALE_UK         = Locale.UK;
    public  static Locale LOCALE_US         = Locale.US;
    private static Locale LOCALE_DEFAULT    = LOCALE_UK; // must be one of the above
    
    private static XMLCharacterHandler xch_1_0_UK = new XMLCharacterHandler_2_0_UK();
    private static XMLCharacterHandler xch_2_0_UK = new XMLCharacterHandler_2_0_UK();
    
    private static XMLCharacterHandler xch_1_0_US = new XMLCharacterHandler_2_0_UK();
    private static XMLCharacterHandler xch_2_0_US = new XMLCharacterHandler_2_0_UK();
    
    
    public static XMLCharacterHandler getXMLCharacterHandler(short version, Locale locale) 
                                                         throws UnsupportedVersionException {
        if (locale == LOCALE_UK) {
           switch(version) {
              case V1_0 : 
                    return xch_1_0_UK;
              case V2_0 :
                    return xch_2_0_UK;
              default :
                    throw new UnsupportedVersionException("XMLCharacterHandler - unknown version requested.");
           }
        } else if (locale == LOCALE_US) {
           switch(version) {
              case V1_0 : 
                    return xch_1_0_US;
              case V2_0 :
                    return xch_2_0_US;
              default :
                    throw new UnsupportedVersionException("XMLCharacterHandler - unknown version requested.");
           }
        } else { // use the default locale
           switch(version) {
              case V1_0 : 
                    return xch_1_0_UK;
              case V2_0 :
                    return xch_2_0_UK;
              default :
                    throw new UnsupportedVersionException("XMLCharacterHandler - unknown version requested.");
           }
        }
    }
    
    
    public static XMLCharacterHandler getXMLCharacterHandler(String version, Locale locale) 
                                                         throws UnsupportedVersionException {
        return getXMLCharacterHandler( VersionTable.getVersion(version), locale );
    }
    
    
    public static XMLCharacterHandler getXMLCharacterHandler(String version) 
                                                         throws UnsupportedVersionException {
        return getXMLCharacterHandler( VersionTable.getVersion(version) );
    }
 
 
    public static XMLCharacterHandler getXMLCharacterHandler(short version) 
                                                         throws UnsupportedVersionException {
        return getXMLCharacterHandler(version, LOCALE_DEFAULT);
    } 
}