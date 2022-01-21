package com.scapatech.sdom.utils.version.tasklang;


import java.util.HashMap;
import com.scapatech.sdom.utils.version.UnsupportedVersionException;


/**
 *	@author		Stefan Daume, Steven McGovern etc..
 *	@version	2.0, 04/11/03
 **/
public class VersionTable implements Versions {
	
    public static final String NO_VERSION_NUMBER_FOUND_MSG = "No Version Number Found";
    public static final String OLD_TASK_WITH_NESTED_IN_MSG = 
						"Nested <in> nodes are not valid in Task Language 2.0.";
    private HashMap versionMap;
    private static VersionTable vt = new VersionTable();
    
    
    private VersionTable() {
        versionMap = new HashMap();
        versionMap.put(vn_1_0, new Short(V1_0));
        versionMap.put(vn_2_0, new Short(V2_0));
    }
    
    public static final short getVersion(String versionString) throws UnsupportedVersionException {
        return vt.getVersionNumber(versionString);   
    }
    
    public static final short getDefaultVersion() {
        return Versions.V_DEFAULT;   
    }
    
    protected final short getVersionNumber(String versionString) throws UnsupportedVersionException 
    {
    	//System.out.println("Bibble");
        try
        {
           return ((Short)versionMap.get( versionString.trim() )).shortValue(); 
        }
        catch(NullPointerException ex) 
        {
           throw new UnsupportedVersionException(NO_VERSION_NUMBER_FOUND_MSG);   
        }
        catch(NumberFormatException ex)
        {
           throw new UnsupportedVersionException("Non-numeric version number found");        	
        }
    }
}


