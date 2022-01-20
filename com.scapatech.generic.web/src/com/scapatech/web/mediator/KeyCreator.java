package com.scapatech.web.mediator;

import java.security.Provider;

import com.scapatech.testeditor.properties.WebPropertyManager;
import com.scapatech.web.collator.proxy.PropertyManager;
import com.scapatech.web.collator.proxy.WebHelperSecurityProviders;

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
	 *	The main function.
	 *
	 *	@param args		The array of arguments.
	 */
	public final static void main(String[] args)
	{				
		boolean debug_errors = false;
		
		try
		{		
			
			PropertyManager props = new PropertyManager();
			String tmp = null;
			if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.DEBUG_ERRORS)) != null)
				debug_errors = tmp.equalsIgnoreCase("ON");

			//create the http helper.
			WebHelperSecurityProviders http_helper = new WebHelperSecurityProviders(null);			
			
			//check for the required security providers.
			Provider[] original_providers = http_helper.checkSecurityProviders();						
			
			//just invoke the main function of the keytool and pass in the args.
			sun.security.tools.KeyTool.main(args);
			
			try
			{
				//restore the original providers.
				http_helper.restoreSecurityProviders(original_providers);						
			}
			catch(Throwable thr)
			{
				if(debug_errors)
					thr.printStackTrace();
			}
		}
		catch(Throwable thr)
		{					
			thr.printStackTrace();									
		}
	}
}