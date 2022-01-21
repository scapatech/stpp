package com.scapatech.utils.xentool;

import java.io.UnsupportedEncodingException;
import java.net.UnknownHostException;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;

import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.protocol.HTTP;
import org.w3c.dom.Element;

import com.scapatech.utils.json.JSONArray;
import com.scapatech.utils.json.JSONObject;
import com.scapatech.utils.xentool.exceptions.ScapaXenToolException;
import com.scapatech.utils.xentool.exceptions.ScapaXenToolNotFoundException;
import com.scapatech.utils.xentool.exceptions.ScapaXenToolParseException;

public class StoreFrontWebApi
{
	public static String LANDING_URL = "/Home/Configuration";
	
	static String go(ScapaXenTool xt, String methodDesc) throws ScapaXenToolException, UnsupportedEncodingException, UnknownHostException, KeyManagementException, NoSuchAlgorithmException
	{
		String rtn = null; 
		String [] res = null;
		int sectionCounter = 1;
		Element element = null;
		String csrfToken = null;
		String listURL = null;
		String authMethod = xt.sfauth;
		
		xt.cleanHttpClient();
		
		if (xt.vpnUsername != null)
		{
			xt.sub = methodDesc + "-" + sectionCounter++ + "::VPN";
			res = xt.vpn(xt.sub);
			xt.logger.log(xt.sub, "Succeeded");
			authMethod = "CitrixAGBasic";
		}
		
		xt.addCookie("CtxsDeviceId", xt.getDeviceID());
		
		xt.customHeaders.put("X-Citrix-IsUsingHTTPS", xt.secure?"Yes":"No");
		xt.customHeaders.put("X-Requested-With", "XMLHttpRequest");
		
		try
		{
			xt.addCookie("CtxsPluginAssistantState", "Done");
			//AA skip this as it is not in the Web API
			// POST https://HOST/Citrix/ACCOUNT
			//xt.sub = methodDesc + "-" + sectionCounter++ + "::WebHome";
			//xt.customHeaders.put("Accept", "application/xml, text/xml, */*; q=0.01");			
			//xt.url = xt.httpHost + xt.home;
			//res = xt.runRequest(xt.sub, xt.url, null, true);
			//xt.logger.log(xt.sub, "Succeeded.");

			// POST https://HOST/Citrix/ACCOUNT/Home/Configuration
			xt.sub = methodDesc + "-" + sectionCounter++ + "::ClientConfiguration";
			xt.customHeaders.put("Accept", "application/xml, text/xml, */*; q=0.01");			
			xt.url = xt.httpHost + xt.home + LANDING_URL;
			res = xt.runRequest(xt.sub, xt.url, xt.emptyBody, true);
			csrfToken = xt.parse(xt.sub, res[0], "CsrfToken=(.*?);", 2, 0)[1];
			element = xt.getDocumentElement(xt.sub, ScapaXenTool.RESPONSE_BODY_DESC, res[1]);
			listURL = xt.httpHost + xt.home + "/" + xt.getFirstElementByTagName(xt.sub, element, "resourcesProxy").getAttribute("listURL");
			//usernameURL = xt.httpHost + xt.home + "/" + xt.getFirstElementByTagName(xt.sub, element, "authManager").getAttribute("getUsernameURL"); 	//empty post
			//logoffURL = xt.httpHost + xt.home + "/" + xt.getFirstElementByTagName(xt.sub, element, "authManager").getAttribute("logoffURL"); 			//empty post
			xt.logger.log(xt.sub, "Succeeded. CsrfToken:[" + csrfToken + "], ListURL:[" + listURL + "]");
			
			xt.customHeaders.put("Csrf-Token", csrfToken);
		}
		catch (ScapaXenToolException xte)
		{
			String msg = "Citrix StoreFront Web API not detected!";
			xt.logger.log(xt.sub, msg);
			throw new ScapaXenToolNotFoundException(xt.sub + " - " + msg, xte);
		}
		
		// Authentication
		xt.sub = methodDesc + "-" + sectionCounter++ + "::Authentication";		
		StoreFrontWebAuthentication.go(xt, xt.sub, listURL, authMethod);
		
		// List existing sessions - could be used to reconnect 
		boolean listsessions = false;
		if (listsessions)
		{
			xt.sub = methodDesc + "-" + sectionCounter++ + "::ListSessions";	
			// WARNING before XenDesktopn 7 this would disconnect all active sessions. Will get URL to reconnect
			String listAvailableSessionsURL = xt.httpHost + xt.home + "/" + xt.getFirstElementByTagName(xt.sub, element, "sessionsProxy").getAttribute("listAvailableURL");
			xt.url = listAvailableSessionsURL;
			//Application
			ArrayList<BasicNameValuePair> ApplicationForm = new ArrayList<BasicNameValuePair>();
			ApplicationForm.add(new BasicNameValuePair("resourceTypes", "Citrix.MPS.Application"));
			ApplicationForm.add(new BasicNameValuePair("excludeActive", "false"));
			//jsonApplication may be empty {}
			JSONObject jsonApplication = xt.runRequestGetJSON(xt.sub, xt.url, new UrlEncodedFormEntity(ApplicationForm, HTTP.UTF_8), true);
			//Desktop
			ArrayList<BasicNameValuePair> DesktopForm = new ArrayList<BasicNameValuePair>();
			DesktopForm.add(new BasicNameValuePair("resourceTypes", "Citrix.MPS.Desktop"));
			DesktopForm.add(new BasicNameValuePair("excludeActive", "false"));
			//jsonDesktop may be empty
			JSONObject jsonDesktop = xt.runRequestGetJSON(xt.sub, xt.url, new UrlEncodedFormEntity(DesktopForm, HTTP.UTF_8), true);
		}
		
		// Logoff existing sessions - only web api
		if (xt.action == xt.ACTION_LOGOFF_SESSIONS)
		{
			//disconnectSessionsURL = xt.httpHost + xt.home + "/" + xt.getFirstElementByTagName(xt.sub, element, "sessionsProxy").getAttribute("disconnectURL");
			xt.sub = methodDesc + "-" + sectionCounter++ + "::LogoffSessions";
			String logoffSessionsURL = xt.httpHost + xt.home + "/" + xt.getFirstElementByTagName(xt.sub, element, "sessionsProxy").getAttribute("logoffURL");
			xt.url = logoffSessionsURL;
			//TODO remove comment. added to stop logging off sessions from customer system
			//JSONObject jsonStatus = xt.runRequestGetJSON(xt.sub, xt.url,  xt.emptyBody, true);  // {"status":"success"} {"status":"partial"}
			JSONObject jsonStatus = new JSONObject("{}");
			String ret;
			if (jsonStatus.isNull("status") )
				xt.logger.error(xt.sub, ret = "Failed to retrieve status from json response.");
			else 
				xt.logger.log(xt.sub, ret = "Status: '" + jsonStatus.getString("status") +"'");
			return "Logoff all existig sessions - " + ret;
		}

		// POST https://HOST/Citrix/ACCOUNT/Home/Resources/List
		xt.sub = methodDesc + "-" + sectionCounter++ + "::ResourceEnumeration";
		//AA replaced empty body post with a data POST as per API
		//xt.url = listURL + "?resourcesDetails=Full";
		//JSONObject jsonObject = xt.runRequestGetJSON(xt.sub, xt.url, xt.emptyBody, true);	
		
		xt.url = listURL;
		ArrayList<BasicNameValuePair> ListForm = new ArrayList<BasicNameValuePair>();
		ListForm.add(new BasicNameValuePair("format", "json"));
		ListForm.add(new BasicNameValuePair("resourceDetails", "Full"));
		JSONObject jsonObject = xt.runRequestGetJSON(xt.sub, xt.url, new UrlEncodedFormEntity(ListForm, HTTP.UTF_8), true);
		String statusURL = null;
		String launchURL = null;
		if (jsonObject.length() == 0)
			throw new ScapaXenToolParseException(xt.sub + " - Could not construct a JSON object. Received an empty result set.");
		JSONArray resources = jsonObject.getJSONArray("resources");
		
		HashMap<String, String> desktops = new HashMap<String, String>();
		HashMap<String, String> applications = new HashMap<String, String>();

		for (int i=0; i<resources.length(); i++)
		{
			JSONObject resource = resources.getJSONObject(i);
			String title = resource.getString("name");
			String id = resource.getString("id");
			boolean desktop = false;
			
			if (resource.has("isdesktop"))
				desktop = resource.getBoolean("isdesktop");
			else if (resource.has("type"))
				desktop = resource.getString("type").equals("Citrix.MPS.Desktop");
			
			if (desktop)
				desktops.put(title, id);
			else
				applications.put(title, id);
			
			if (xt.action != ScapaXenTool.ACTION_LIST_APPLICATIONS_DESKTOPS)
			{	
				if (resource.getString("name").equals(xt.app))
				{
					statusURL = xt.httpHost + xt.home + "/" + resource.getString("launchstatusurl").replace("\\", ""); 
					launchURL = xt.httpHost + xt.home + "/" + resource.getString("launchurl").replace("\\", "");
				}
			}
		}
		
		if (xt.action == ScapaXenTool.ACTION_LIST_APPLICATIONS_DESKTOPS)
		{
			xt.logger.log(xt.sub, "Succeeded.");
			
			rtn = StoreFront.getApplicationsDesktopsReport(applications, desktops);
		}
		else if (statusURL != null && launchURL != null)
		{
			xt.logger.log(xt.sub, "Succeeded. StatusURL:[" + statusURL + "], LaunchURL:[" + launchURL + "]");
			
			String statusSubBase = methodDesc + "-" + sectionCounter++ + "::GetLaunchStatus";
			xt.sub = statusSubBase;
			xt.customHeaders.put("Accept", "application/xml, text/xml, */*; q=0.01");
			xt.url = statusURL;
			
			int retryCount = 0;
			String status = "retry";
			
			while (status.equalsIgnoreCase("retry"))
			{
				// POST https://HOST/Citrix/ACCOUNT/Resources/GetLaunchStatus/Q1RYLVNFRUQtQ09OVFJPTExFUjAyLlNjYXBhIERlc2t0b3AgJFM5LTE3			
				res = xt.runRequest(xt.sub, xt.url, xt.emptyBody, true);
				
				jsonObject= new JSONObject(res[1]);
				status = jsonObject.getString("status");
				
				if (status.equalsIgnoreCase("success"))
				{
					xt.logger.log(xt.sub, "Succeeded. '" + xt.app + "' is ready to be launched.");
				}
				else if (status.equalsIgnoreCase("retry"))
				{
					if (retryCount <= xt.retries)
					{
						int pollTimeout = xt.retryDelay;
						try
						{
							pollTimeout = Integer.parseInt(xt.parse(xt.sub, res[1], "\"pollTimeout\":(\\d+)", 2, 0)[1]) * 1000;
						}
						catch (ScapaXenToolParseException pe){}
						
						if (pollTimeout <= 0)
							pollTimeout = ScapaXenTool.DEFAULT_RETRY_DELAY;
						
						xt.logger.warning(xt.sub, "'" + xt.app + "' is not ready. Retrying in " + pollTimeout + " ms...");
						
						try{Thread.sleep(pollTimeout);}catch (Throwable t){}
						
						retryCount++;
						
						xt.sub = statusSubBase + " (retry " + retryCount + " of " + xt.retries + ")";
					}
					else
						throw new ScapaXenToolException(xt.sub + " - '" + xt.app + "' is not ready. Reached max retries (" + xt.retries + ")");
				}
				else if (status.equalsIgnoreCase("failure"))
				{
					throw new ScapaXenToolException(xt.sub + " - '" + xt.app + "' is not available.");
				}
				else
					throw new ScapaXenToolException(xt.sub + " - Unexpected launch result type '" + status + "' in Response:[\r\n" + res[1] + "\r\n]");
			}
			
			if (status.equalsIgnoreCase("success"))
			{
				xt.sub = methodDesc + "-" + sectionCounter++ + "::GetLaunch";
				xt.url = launchURL;
				res = xt.runRequest(xt.sub, xt.url, null, true);
				
				if (xt.validICA(res[0], res[1]))
				{
					rtn = res[1];
					
					xt.logger.log(xt.sub, "Succeeded. Received ICA connection data for '" + xt.app + "'" );
				}
				else
					throw new ScapaXenToolException(xt.sub + " - Received invalid ICA connection data in Response Body:[\r\n" + res[1] + "\r\n]");
			}
		}
		else
			throw new ScapaXenToolException(xt.sub + " - Resource '" + xt.app + "' not found. Available Resources:\n" + StoreFront.getApplicationsDesktopsReport(applications, desktops));
			
		
		if (rtn == null)
			xt.logger.error(methodDesc, "Failed");
		else
			xt.logger.log(methodDesc, "Succeeded");
	
		return rtn;
	}
}
