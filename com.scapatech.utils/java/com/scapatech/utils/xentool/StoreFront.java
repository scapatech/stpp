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
	
	static String go(ScapaXenTool xt, String methodDesc) throws UnknownHostException, UnsupportedEncodingException, ScapaXenToolException, KeyManagementException, NoSuchAlgorithmException
	{
		String rtn = null;
		
		try
		{
			if (xt.home.endsWith(WEB) && xt.sfweb)
			{
				xt.logger.verbose(xt.sub, "Using Storefront WEB api");
				xt.sub = methodDesc + WEB_API;				
				rtn = StoreFrontWebApi.go(xt, xt.sub);
				
			}
			else if (xt.sfservices)
			{
				xt.logger.verbose(xt.sub, "Using Storefront services api");
				xt.sub = methodDesc + SRV_API;
				rtn = StoreFrontServicesApi.go(xt, xt.sub);
			}
			else 
				rtn = "ERROR: Invalid 'storefront API' / 'Home URL' combination. Check command line parameters";
		}
		catch (ScapaXenToolException xte1)
		{
			xt.logger.warning(xt.sub, "Failed with " + xte1.getClass().getSimpleName() + ". Alternate API (Storefront" + (xt.home.endsWith(WEB) ? SRV_API : WEB_API) + ") will be tried.");
			
			String homeCache = xt.home;	// Keep a record of the xt.home variable value because we may be about to mess with it...
			
			try
			{
				if (xt.home.endsWith(WEB) && xt.sfservices)
				{
					try
					{
						xt.sub = methodDesc + SRV_API;
						rtn = StoreFrontServicesApi.go(xt, xt.sub);
					}
					catch (ScapaXenToolException xte3)
					{
						if (!xt.home.endsWith("/" + WEB) && !xt.home.endsWith("\\" + WEB))
						{
							String noWebHome = xt.home.substring(0, xt.home.lastIndexOf(WEB));
							xt.logger.warning(xt.sub, "Failed with " + xte3.getClass().getSimpleName() + ". Replacing:[" + xt.home + "] with:[" + noWebHome + "] and retrying.");
							xt.sub = methodDesc + SRV_API;
							xt.home = noWebHome;
							rtn = StoreFrontServicesApi.go(xt, xt.sub);
						}
						else
							throw xte3;
					}
				}
				else if (xt.sfweb)
				{
					try
					{
						xt.sub = methodDesc + WEB_API;				
						rtn = StoreFrontWebApi.go(xt, xt.sub);
					}
					catch (ScapaXenToolException xte4)
					{
						xt.logger.warning(xt.sub, "Failed with " + xte4.getClass().getSimpleName() + ". Replacing:[" + xt.home + "] with:[" + xt.home + WEB + "] and retrying.");
						xt.sub = methodDesc + WEB_API;
						xt.home += WEB;
						rtn = StoreFrontWebApi.go(xt, xt.sub);
					}
				}
			}
			catch (ScapaXenToolException xte2)
			{
				xt.home = homeCache;	// On failure, always reset the the xt.home variable value after messing with it.
				throw xte2;
			}
			
			if (rtn == null)
				xt.home = homeCache;	// On failure, always reset the the xt.home variable value after messing with it.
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
