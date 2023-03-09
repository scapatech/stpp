package com.scapatech.utils.xentool;

import java.io.UnsupportedEncodingException;
import java.net.UnknownHostException;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Iterator;

import com.scapatech.utils.xentool.exceptions.ScapaXenToolException;

public class StoreFront
{
	public static final String WEB = "Web";
	public static final String WEB_API = "WebApi";
	public static final String SRV_API = "ServicesApi";
	
	static String sf(ScapaXenTool xt, String methodDesc, String api, String home) throws UnknownHostException, UnsupportedEncodingException, ScapaXenToolException, KeyManagementException, NoSuchAlgorithmException
	{
		String rtn = null;
		String homeCache = xt.home;

		xt.home = home;
		
		try
		{
			if (api.equals(WEB_API))
			{
				xt.sub = methodDesc + WEB_API + "(" + home + ")" ;
				rtn = StoreFrontWebApi.go(xt, xt.sub);
				
			}
			else
			{
				xt.sub = methodDesc + SRV_API + "(" + home + ")";
				rtn = StoreFrontServicesApi.go(xt, xt.sub);
			}
		}
		catch (UnknownHostException e){xt.home = homeCache;throw e;}
		catch (UnsupportedEncodingException e){xt.home = homeCache;throw e;}
		catch (KeyManagementException e){xt.home = homeCache;throw e;}
		catch (NoSuchAlgorithmException e){xt.home = homeCache;throw e;}
		catch (ScapaXenToolException e)
		{
			xt.logger.warning(xt.sub, "Failed", e);
			xt.failsList.add(new XenToolFailure(e, xt.sub, xt.url, "StoreFront" + api));
		}
		
		xt.home = homeCache;
		
		return rtn;
	}
	
	static String go(ScapaXenTool xt, String methodDesc) throws UnknownHostException, UnsupportedEncodingException, ScapaXenToolException, KeyManagementException, NoSuchAlgorithmException
	{
		String rtn = null;
		
		boolean endsWithWeb = xt.home.regionMatches(true, xt.home.length()- 3, "Web", 0, 3);
		
		// First try both Storefront Apis with the user-specified Web Directory
		
		if (endsWithWeb)
		{
			// Try Web Api before Services Api

			if (xt.useStorefrontWebApi)
				rtn = sf(xt, methodDesc, WEB_API, xt.home);
			else
				xt.logger.warning(xt.sub, "Home directory '" + xt.home + " has 'Web' ending, but " + xt.NAME + "'s use of Storefront Web Api is turned-off in configuration.");

			if (rtn == null && xt.useStorefrontServicesApi)
				rtn = sf(xt, methodDesc, SRV_API, xt.home);
		}		
		else 
		{
			// Try Services Api before Web Api
			
			if (xt.useStorefrontServicesApi)
				rtn = sf(xt, methodDesc, SRV_API, xt.home);
			else
				xt.logger.warning(xt.sub, "Home directory '" + xt.home + " has no 'Web' ending, but " + xt.NAME + "'s use of Storefront Services Api is turned-off in configuration.");
			
			if (rtn == null && xt.useStorefrontWebApi)
				rtn = sf(xt, methodDesc, WEB_API, xt.home);
		}			
		
		if (rtn == null)
		{
			String modifiedHome = null;
			
			if (endsWithWeb)
			{
				// Try removing the 'Web' ending
				
				char prev = xt.home.charAt(xt.home.length() - 4);
				if (!(prev == '/' || prev == '\\'))	// Make sure home does not end with "/Web" or "\Web"
					modifiedHome = xt.home.substring(0, xt.home.length() - 3);
				else
					xt.logger.log(xt.sub, "Home directory '" + xt.home + " is not a valid candidate for retrying with 'Web' postfix removed");
			}
			else
			{
				// Try adding a 'Web' ending
				
				modifiedHome = xt.home + WEB;
			}
			
			if (modifiedHome != null && !modifiedHome.equals(""))
			{
				xt.logger.log(xt.sub, "Trying alternate Home directory - Replaced '" + xt.home + "' with '" + modifiedHome + "'...");
				
				endsWithWeb = modifiedHome.regionMatches(true, modifiedHome.length()- 3, "Web", 0, 3);
				
				if (endsWithWeb)
				{
					if (xt.useStorefrontWebApi)
						rtn = sf(xt, methodDesc, WEB_API, modifiedHome);
	
					if (rtn == null && xt.useStorefrontServicesApi)
						rtn = sf(xt, methodDesc, SRV_API, modifiedHome);
				}		
				else 
				{
					if (xt.useStorefrontServicesApi)
						rtn = sf(xt, methodDesc, SRV_API, modifiedHome);
					
					if (rtn == null && xt.useStorefrontWebApi)
						rtn = sf(xt, methodDesc, WEB_API, modifiedHome);
				}
			}
		}

		return rtn;
	}

	static String getApplicationsDesktopsReport(HashMap<String, String> applications, HashMap<String, String> desktops)
	{
		StringBuffer report = new StringBuffer();
		for (int i=0; i<2; i++)
		{
			report.append((i==0?"APPLICATIONS":"DESKTOPS") + "\n[");
			HashMap<String, String> collection = i==0?applications:desktops;
			
			Iterator<String> keys = collection.keySet().iterator();
			while(keys.hasNext())
			{
				String key = keys.next();
				report.append("\n" + (i==0?"Application":"Desktop") + ": " + collection.get(key) + "\t\tFriendly Name: " + key+"\n" + (keys.hasNext()?",":""));	
			}
			
			report.append("]\n" + (i==0?"\n":""));
		}
		return report.toString();
	}
}
