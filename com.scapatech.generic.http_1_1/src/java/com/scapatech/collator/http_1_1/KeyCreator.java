package com.scapatech.collator.http_1_1;


import java.security.*;

import com.scapatech.testeditor.properties.HTTPPropertyManager;


/**
 *	This is used to generate keys. It should not be run in the same JVM as
 *	anything else because the class it uses ("sun.security.tools.KeyTool")
 *	contains "System.exit(x)" calls that will shutdown the JVM. It should run
 *	in another process.
 *
 *	@author		Steven McGovern.
 *	@version	3.0, 11/21/03
 */
public final class KeyCreator
{
	
	
	/**
	 *	Constructor.
	 */	 		
	private KeyCreator()
	{
	}//constructor.
	
	
	/**
	 *	The main function.
	 *
	 *	@param args		The array of arguments.
	 */
	public final static void main(String[] args)
	{				
		boolean debug_errors = false;
		
		try
		{						
			//read the required properties.
			PropertyManager property_manager = new PropertyManager();			
			String dbe = property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.DEBUG_ERRORS);//$NON-NLS-1$ //$NON-NLS-2$
			if(dbe != null)
			{
				if(dbe.equalsIgnoreCase("ON"))//$NON-NLS-1$
				{
					debug_errors = true;
				}//if.
			}//if.
			
			//create the http helper.
			HttpHelper http_helper = new HttpHelper(false);			
			
			//check for the required security providers.
			Provider[] original_providers = http_helper.checkSecurityProviders();						
			
			//just invoke the main function of the keytool and pass in the args.
			//sun.security.tools.KeyTool.main(args);
			
			try
			{
				//restore the original providers.
				http_helper.restoreSecurityProviders(original_providers);						
			}
			catch(Throwable thr)
			{
				if(debug_errors)
				{
					thr.printStackTrace();
				}
			}//try/catch.
		}
		catch(Throwable thr)
		{					
			thr.printStackTrace();									
		}//try/catch.
		
	}//main function.
	
	
}//class.