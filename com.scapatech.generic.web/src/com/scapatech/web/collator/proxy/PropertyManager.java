package com.scapatech.web.collator.proxy;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.StringTokenizer;

import com.scapatech.testeditor.properties.WebPropertyManager;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.iui.properties.UICheckProperty;
import com.scapatech.web.collator.WebCollatorException;

/**
 *	This object will provide access to a properties file. 
 */
public class PropertyManager
{    
	WebProperties webProperties;
	
	private String propertiesFilePath = "";

	public PropertyManager() throws WebCollatorException
    {             		
		propertiesFilePath = Utilities.stdPath("applications\\" + WebHelperCertificates.CONNECTOR_NAME + "\\" + WebHelperCertificates.CONNECTOR_SHORTNAME + ".properties");
		
        if(propertiesFilePath == null || propertiesFilePath.equalsIgnoreCase(""))
        	throw new WebCollatorException("Cannot determine " + WebHelperCertificates.CONNECTOR_SHORTNAME + ".properties file location - Utilities.stdPath may not have been initialised.");
    }
    
    public PropertyManager(WebProperties webProperties)
    {
    	this.webProperties = webProperties;
    }
    
    
    /**
     *	Function to set the value of a named property in the properties file.
     *
     *	@param prefix						The prefix.
     *	@param key							The key.
     *	@param value						The value.
     *	@param append						Append to file.
     *	@throws WebCollatorException		Error!
     */    
    public final void setProperty(	
    										String prefix, 
    										String key, 
    										String value, 
    										boolean append)
    													throws WebCollatorException
    {
        try
        {
            //null check            
            if( prefix==null || key==null || value==null )
            {
                String err_msg = WebProxyPresentationStrings.get("PROPERTY_MANAGER_ERR_MSG_UNABLE_SET_VALUE");
                throw (new WebCollatorException(err_msg));
            }//if.            
                        
            //if 'append' is true the property will be appended to the properties file.
            FileWriter buffy = new FileWriter(this.propertiesFilePath, append);
                            
            //the format of the file is:
            //
            // #CAPTURE#KEY#VALUE#
            // #REPLAY#KEY#VALUE# ..........etc
            //
            buffy.write( "#" );//$NON-NLS-1$
            buffy.write( prefix );
            buffy.write( "#" );//$NON-NLS-1$
            buffy.write( key );
            buffy.write( "#" );//$NON-NLS-1$
            buffy.write( value );
            buffy.write( "#" );//$NON-NLS-1$
            buffy.write( "\r\n" );//$NON-NLS-1$
                
            buffy.flush();
            buffy.close();
            
        }catch(IOException ioex)
        {            
            throw (new WebCollatorException(ioex));
        }//try/catch.
        
    }//function.
    
    
    /**
     *   Function to get a property from the properties file.
     *   This will return the first prefix/key found in the properties file.
     *
     *	@param in_prefix					The prefix.
     *	@param inkey						The key.
     *	@return property					The property string.
     *	@throws WebCollatorException		Error!
     */
    public final String getPropertyFromFile(
    								String in_prefix, 
    								String in_key)
    											throws WebCollatorException
    {
        try
        {
        	String property = "";//$NON-NLS-1$
        	
            int lineNumber = 0;            
            
            BufferedReader buffy = new BufferedReader(new FileReader(this.propertiesFilePath));
                        
            String line = buffy.readLine();
                        
            //go through each line in the properties file.
            while(line != null)
            {   
            	//remove junk.
            	line = removeJunk(line);
                     	            	
                ++lineNumber;
                StringTokenizer tokenizer = new StringTokenizer(line, "#");//$NON-NLS-1$
                                
                //if the line starts with '#','rem','REM', move to the next line.
                if(  line.equals("")//$NON-NLS-1$ 
                  || line.startsWith("#")//$NON-NLS-1$ 
                  || line.startsWith("rem")//$NON-NLS-1$
                  || line.startsWith("REM")//$NON-NLS-1$
                  )
                {                    	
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
            
        }catch(IOException ioex)
        {
            throw (new WebCollatorException(ioex));
        }//try/catch.
                     
    }//function.

    
    public String getProperty(String in_prefix, String in_key) throws WebCollatorException
	{
    	if (webProperties != null)
    	{
			if (	in_key.equals(WebPropertyManager.GUNZIP_RESPONSES) ||
					in_key.equals(WebPropertyManager.DEBUG) ||
					in_key.equals(WebPropertyManager.DEBUG_ERRORS) ||
					in_key.equals(WebPropertyManager.DEBUG_PROPERTIES) ||
					in_key.equals(WebPropertyManager.DEBUG_LOG_FILE_PER_CONNECTION) ||
					in_key.equals(WebPropertyManager.CLIENT_AUTHENTICATION) ||
					in_key.equalsIgnoreCase(WebPropertyManager.DEBUG_CAPTURE_TO_FILE) ||
					in_key.equalsIgnoreCase(WebPropertyManager.DEBUG_IMAGES) ||
					in_key.equalsIgnoreCase(WebPropertyManager.BACKCHANNEL_API) ||
					in_key.equalsIgnoreCase(WebPropertyManager.AUTO_URLENCODE_GETS) ||
					in_key.equalsIgnoreCase(WebPropertyManager.AUTO_URLENCODE_POSTS) ||
					in_key.equalsIgnoreCase(WebPropertyManager.AUTO_URLENCODE_COOKIES) ||
					in_key.equalsIgnoreCase(WebPropertyManager.AUTO_URLENCODE_MINIMAL))
				return ((UICheckProperty)webProperties.getUIProperty(in_key)).getValue() ? "ON" : "OFF";
			else
				return webProperties.getUIProperty(in_key).getValueAsString();
    	}

    	return getPropertyFromFile(in_prefix, in_key);
	}
    
	/**
	 *   Function to get a property from the properties file.
	 *   This will return ALL the prefixs/keys found in the properties file.
	 *
	 *	@param in_prefix					The prefix.
	 *	@param in_key						The key.
	 *	@return property_list				The list of properties.
	 *	@return HttpCollatorExeption		Error!
	 */
    public final ArrayList getProperties(
    											String in_prefix, 
    											String in_key)throws WebCollatorException
    {
        try
        {
            ArrayList property_list = new ArrayList();
            
            int lineNumber = 0;            
            
            BufferedReader buffy = new BufferedReader(new FileReader(this.propertiesFilePath));
                        
            String line = buffy.readLine();
                        
            //go through each line in the properties file.
            while(line != null)
            {
            	//remove junk.
            	line = removeJunk(line);
            	
                ++lineNumber;
                StringTokenizer tokenizer = new StringTokenizer(line, "#");//$NON-NLS-1$                
                                
                //if the line starts with '#','rem','REM', move to the next line.
                if(  line.equals("")//$NON-NLS-1$ 
                  || line.startsWith("#")//$NON-NLS-1$
                  || line.startsWith("rem")//$NON-NLS-1$
                  || line.startsWith("REM")//$NON-NLS-1$
                  )
                {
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
                    String value = tokenizer.nextToken();                    
                    
                    //check the prefix and key.
                    if(    prefix.equalsIgnoreCase(in_prefix) 
                        && key.equalsIgnoreCase(in_key) 
                      )
                    {
                    	//match!
                    	
                    	//remove junk.
                    	value = removeJunk(value);
                    	
                    	//remove any double quotes.
                        value = removeQuotes(value);
                        
                        property_list.add(value);
                    }//if.
                }//for.
                
                //get the next line.
                line = buffy.readLine();
                
            }//while.
            
            buffy.close();                        
                                    
            return (property_list);
                                    
        }catch(IOException ioex)
        {
            throw (new WebCollatorException(ioex));
        }//try/catch.
                        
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
    	
    	if(str.startsWith("\"") && str.endsWith("\""))//$NON-NLS-1$ //$NON-NLS-2$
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