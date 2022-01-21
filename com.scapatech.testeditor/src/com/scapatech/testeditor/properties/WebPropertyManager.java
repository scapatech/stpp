package com.scapatech.testeditor.properties;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.StringTokenizer;

/**
 *	This object will provide access to a properties file.
 */
public final class WebPropertyManager
{    
	String defaultPropertiesFilePath;
	
	public static final String CAPTURE = "CAPTURE";//$NON-NLS-1$
	public static final String REPLAY = "REPLAY";//$NON-NLS-1$
	
	public static final String HTTP_CAPTURE_PORT = "WEB_HTTP_CAPTURE_PORT";//$NON-NLS-1$
	public static final String TARGET_PROXY_HOST = "WEB_TARGET_PROXY_HOST";//$NON-NLS-1$
	public static final String TARGET_PROXY_PORT = "WEB_TARGET_PROXY_PORT";//$NON-NLS-1$
	public static final String DEBUG = "WEB_DEBUG";//$NON-NLS-1$
	public static final String DEBUG_ERRORS = "WEB_DEBUG_ERRORS";//$NON-NLS-1$
	public static final String DEBUG_PROPERTIES = "WEB_DEBUG_PROPERTIES";//$NON-NLS-1$
	public static final String DEBUG_CAPTURE_TO_FILE = "WEB_DEBUG_CAPTURE_TO_FILE";//$NON-NLS-1$
	public static final String DEBUG_IMAGES = "WEB_DEBUG_IMAGES";//$NON-NLS-1$
	public static final String DEBUG_FILE_URI_CAPTURE = "WEB_DEBUG_FILE_URI_CAPTURE"; //$NON-NLS-1$
	public static final String DEBUG_LOG_LEVEL = "WEB_DEBUG_LOG_LEVEL"; //$NON-NLS-1$
	public static final String DEBUG_LOG_FILE_PER_CONNECTION = "WEB_DEBUG_LOG_FILE_PER_CONNECTION"; //$NON-NLS-1$
	
	public static final String SSL = "WEB_SSL";//$NON-NLS-1$
	public static final String KEYSTORE = "WEB_KEYSTORE";//$NON-NLS-1$
	public static final String KEYSTORE_PASSWORD = "WEB_KEYSTORE_PASSWORD";//$NON-NLS-1$
	public static final String KEYSTORE_TYPE = "WEB_KEYSTORE_TYPE";//$NON-NLS-1$
	public static final String KEYSTORE_ROOT_ALIAS = "WEB_KEYSTORE_ROOT_ALIAS";//$NON-NLS-1$
	public static final String KEYSTORE_ALIAS_PASSWORD = "WEB_KEYSTORE_ALIAS_PASSWORD";//$NON-NLS-1$
	public static final String CLIENT_AUTHENTICATION = "WEB_CLIENT_AUTHENTICATION";//$NON-NLS-1$
	public static final String KEYSTORE_CLIENT = "WEB_KEYSTORE_CLIENT";//$NON-NLS-1$
	public static final String KEYSTORE_PASSWORD_CLIENT = "WEB_KEYSTORE_PASSWORD_CLIENT";//$NON-NLS-1$
	public static final String KEYSTORE_TYPE_CLIENT = "WEB_KEYSTORE_TYPE_CLIENT";//$NON-NLS-1$
	public static final String KEYSTORE_CAPTURE_ALIAS_CLIENT = "WEB_KEYSTORE_CAPTURE_ALIAS_CLIENT";//$NON-NLS-1$
	public static final String KEYSTORE_ALIAS_PASSWORD_CLIENT = "WEB_KEYSTORE_ALIAS_PASSWORD_CLIENT";//$NON-NLS-1$
	public static final String KEYSTORE_CACERTS = "WEB_KEYSTORE_CACERTS";//$NON-NLS-1$
	public static final String KEYSTORE_CACERTS_PASSWORD = "WEB_KEYSTORE_CACERTS_PASSWORD";//$NON-NLS-1$
	public static final String KEYSTORE_CACERTS_TYPE = "WEB_KEYSTORE_CACERTS_TYPE";//$NON-NLS-1$
	public static final String SECURE_CIPHER_SUITE_CLIENT = "WEB_SECURE_CIPHER_SUITE_CLIENT";//$NON-NLS-1$
	public static final String SECURE_CIPHER_SUITE_SERVER = "WEB_SECURE_CIPHER_SUITE_SERVER";//$NON-NLS-1$
	public static final String SECURE_ALGORITHM = "WEB_SECURE_ALGORITHM";					 //$NON-NLS-1$
	public static final String SECURE_ALGORITHM_2 = "WEB_SECURE_ALGORITHM_2";//$NON-NLS-1$
	public static final String SECURE_PROVIDER = "WEB_SECURE_PROVIDER";//$NON-NLS-1$
	public static final String SECURE_KEY_ALG = "WEB_SECURE_KEY_ALG";//$NON-NLS-1$
	public static final String SECURE_KEY_SIZE = "WEB_SECURE_KEY_SIZE";//$NON-NLS-1$
	public static final String SECURE_SIG_ALG = "WEB_SECURE_SIG_ALG"; //$NON-NLS-1$
	public static final String SECURE_VALIDITY = "WEB_SECURE_VALIDITY";//$NON-NLS-1$
	public static final String TARGET_SERVER_HTTP_VERSION = "WEB_TARGET_SERVER_HTTP_VERSION";//$NON-NLS-1$
	public static final String CLIENT_HTTP_VERSION = "WEB_CLIENT_HTTP_VERSION";//$NON-NLS-1$
	public static final String SECURITY_PROVIDER = "WEB_SECURITY_PROVIDER";//$NON-NLS-1$
	public static final String SECURE_CLASSPATH = "WEB_SECURE_CLASSPATH";//$NON-NLS-1$
	public static final String HTTP_HEADER_CHANGE_1 = "WEB_HTTP_HEADER_CHANGE_1";//$NON-NLS-1$
	public static final String HTTP_HEADER_CHANGE_2 = "WEB_HTTP_HEADER_CHANGE_2";//$NON-NLS-1$
	public static final String HTTP_HEADER_CHANGE_3 = "WEB_HTTP_HEADER_CHANGE_3";//$NON-NLS-1$
	public static final String HTTP_HEADER_CHANGE_4 = "WEB_HTTP_HEADER_CHANGE_4";//$NON-NLS-1$
	public static final String HTTP_HEADER_CHANGE_5 = "WEB_HTTP_HEADER_CHANGE_5";//$NON-NLS-1$
	public static final String IGNORE_REQUEST_WITH_THESE_RESPONSE_CODES = "WEB_IGNORE_REQUEST_WITH_THESE_RESPONSE_CODES";//$NON-NLS-1$
	public static final String BACKCHANNEL_API = "WEB_BACKCHANNEL_API";//$NON-NLS-1$

	public static final String GUNZIP_RESPONSES = "WEB_GUNZIP_RESPONSES";//$NON-NLS$
	
	
	public static final String AUTO_URLENCODE_GETS = "WEB_AUTO_URLENCODE_GETS"; //$NON-NLS-1$
	public static final String AUTO_URLENCODE_POSTS = "WEB_AUTO_URLENCODE_POSTS"; //$NON-NLS-1$
	public static final String AUTO_URLENCODE_COOKIES = "WEB_AUTO_URLENCODE_COOKIES"; //$NON-NLS-1$
	
	public static final String AUTO_URLENCODE_MINIMAL = "WEB_AUTO_URLENCODE_MINIMAL"; //$NON-NLS-1$

	
	public WebPropertyManager(String defaultPropertiesFilePath)
	{
		this.defaultPropertiesFilePath = defaultPropertiesFilePath;
	}
	
    /**
     *   Function to get a property from the properties file.
     *   This will return the first prefix/key found in the properties file.
     *
     *	@param in_prefix					The prefix.
     *	@param inkey						The key.
     *	@return property					The property string.
     *	@throws HttpCollatorException		Error!
     */
	public static final String[] keys = new String[]{		//get the properties
			HTTP_CAPTURE_PORT,
			TARGET_PROXY_HOST,
			TARGET_PROXY_PORT,
			AUTO_URLENCODE_GETS,
			AUTO_URLENCODE_POSTS,
			AUTO_URLENCODE_COOKIES,
			AUTO_URLENCODE_MINIMAL,
			BACKCHANNEL_API,
			DEBUG,
			DEBUG_ERRORS,
			DEBUG_PROPERTIES,
			DEBUG_LOG_LEVEL,
			DEBUG_LOG_FILE_PER_CONNECTION,
			DEBUG_IMAGES,
			DEBUG_CAPTURE_TO_FILE,
			DEBUG_FILE_URI_CAPTURE,
			GUNZIP_RESPONSES
		}; 
	
	public static final String[] advancedKeys = new String[]{		//get the properties
			SSL,
			KEYSTORE,
			KEYSTORE_PASSWORD,
			KEYSTORE_TYPE,
			KEYSTORE_ROOT_ALIAS,
			KEYSTORE_ALIAS_PASSWORD,
			CLIENT_AUTHENTICATION,
			KEYSTORE_CLIENT,
			KEYSTORE_PASSWORD_CLIENT,
			KEYSTORE_TYPE_CLIENT,
			KEYSTORE_CAPTURE_ALIAS_CLIENT,
			KEYSTORE_ALIAS_PASSWORD_CLIENT,
			KEYSTORE_CACERTS,
			KEYSTORE_CACERTS_PASSWORD,
			KEYSTORE_CACERTS_TYPE,
			SECURE_CIPHER_SUITE_CLIENT,
			SECURE_CIPHER_SUITE_SERVER,
			SECURE_ALGORITHM,					 
			SECURE_ALGORITHM_2,
			SECURE_PROVIDER,
			SECURE_KEY_ALG,
			SECURE_KEY_SIZE,
			SECURE_SIG_ALG, 
			SECURE_VALIDITY,
			TARGET_SERVER_HTTP_VERSION,
			CLIENT_HTTP_VERSION,
			SECURITY_PROVIDER,
			SECURE_CLASSPATH,
			HTTP_HEADER_CHANGE_1,
			HTTP_HEADER_CHANGE_2,
			HTTP_HEADER_CHANGE_3,
			HTTP_HEADER_CHANGE_4,
			HTTP_HEADER_CHANGE_5,
			IGNORE_REQUEST_WITH_THESE_RESPONSE_CODES
		}; 
	
	public final String getPropertyFromFile(String in_prefix, String in_key)throws IOException, FileNotFoundException 
    {
    	String property = "";//$NON-NLS-1$
    	
        int lineNumber = 0;            
        
        BufferedReader buffy = new BufferedReader(new FileReader(defaultPropertiesFilePath));
                    
        String line = buffy.readLine();
        
        //go through each line in the properties file.
        while(line != null)
        {
        	//remove junk.
        	line = removeJunk(line);
                 	            	
            ++lineNumber;
            StringTokenizer tokenizer = new StringTokenizer(line, "#");//$NON-NLS-1$
                            
            //if the line starts with '#','rem','REM', move to the next line.
            if(  line.equals("") //$NON-NLS-1$
              || line.startsWith("#") //$NON-NLS-1$
              || line.startsWith("rem")//$NON-NLS-1$
              || line.startsWith("REM")//$NON-NLS-1$
              )
            {    
            	//System.out.println("Skipping " + lineNumber);
                line = buffy.readLine();
                continue;
            }//if.
                            
            //there should be 3 tokens in each line.
            if(((int)tokenizer.countTokens()) != ((int)3))
            {                	                	
                //skip this line and try the next.
            	
                line = buffy.readLine();
                continue;
            }//if.
                            
            //go through all the tokens.
            for(int a=0; (((int)a)<((int)tokenizer.countTokens())); ++a)
            {                                        
                String prefix = tokenizer.nextToken();
                String key = tokenizer.nextToken();
                property = tokenizer.nextToken();
                
                //
                //check the prefix and key
                //
                if(    prefix.equalsIgnoreCase(in_prefix) 
                    && key.equalsIgnoreCase(in_key) 
                  )
                {
                	//match!
                    buffy.close();
                    
                    //remove junk.
                	property = removeJunk(property);
                    
                    //remove any double quotes.
                    property = removeQuotes(property);                                                                                               
                    
                    return (property);
                }//if.
                
            }//for.
            
            //get the next line.
            line = buffy.readLine();
            
        }//for.
        
        buffy.close();
        
        //no match.
        property = null;
        return (property);
		
			//System.out.println("FileNotFound " + fnf);
		
    }//function.
    
    /**
     *	Removes any junk from the start and end of the string.
     *
     *	@param str		The old string.
     *	@return rtn		The new string.
     */
    private final String removeJunk(String str)
    {
    	String rtn = "";//$NON-NLS-1$
    	
    	if(str == null)
    	{
    		rtn = str;
    		return (rtn);
    	}//if.
    	
    	if(str.equalsIgnoreCase(""))//$NON-NLS-1$
    	{
    		rtn = str;
    		return (rtn);
    	}//if.
    	
		//remove any ' ' or '\t' or '\r' from the start of the string.
		while(	str.startsWith(" ")//$NON-NLS-1$
				||
				str.startsWith("\t")//$NON-NLS-1$
				||
				str.startsWith("\r"))//$NON-NLS-1$
		{
			if(((int)str.length()) == ((int)1))
			{
				break;
			}//if.			
			
			str = str.substring(1, str.length());
		}//while.
		
		//remove any ' ' or '\t' or '\r' from the end of the string.
		while(	str.endsWith(" ")//$NON-NLS-1$
				||
				str.endsWith("\t")//$NON-NLS-1$
				||
				str.endsWith("\r"))//$NON-NLS-1$
		{
			if(((int)str.length()) == ((int)1))
			{
				break;
			}//if.			
			
			str = str.substring(0, (str.length()-1));
		}//while.
		
		rtn = str;    	
    	return (rtn);
    	
    }//function.
    
    
    /**
     *	This function will remove any double quotes from the supplied string.
     *
     *	@param str		The string with double quotes.
     *	@return rtn		The string without any double quotes.
     */
    private final String removeQuotes(String str)
    {
    	String rtn = "";//$NON-NLS-1$
    	
    	if(str == null)
    	{
    		rtn = str;
    		return (rtn);
    	}//if.
    	
    	if(str.equalsIgnoreCase(""))//$NON-NLS-1$
    	{
    		rtn = str;
    		return (rtn);
    	}//if.
    	
    	if(str.startsWith("\"") && str.endsWith("\""))//$NON-NLS-1$ $NON-NLS-2$
    	{
    		rtn = str.substring(1, (str.length()-1));
    		return (rtn);
    	}
    	else
    	{
    		rtn = str;
    		return (str);
    	}//if/else.
    	
    }//function.
    
                /*public String toString(){
                	String str = "alalala";
                	return str;
                }*/
}//class.
