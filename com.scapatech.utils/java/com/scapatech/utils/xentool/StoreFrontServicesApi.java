package com.scapatech.utils.xentool;

import java.io.UnsupportedEncodingException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;

import org.apache.http.HttpEntity;
import org.apache.http.entity.StringEntity;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.utils.xentool.exceptions.ScapaXenToolException;
import com.scapatech.utils.xentool.exceptions.ScapaXenToolNotFoundException;

public class StoreFrontServicesApi 
{
	static final String RECEIVER = "CitrixReceiver Windows/6.1 SelfService/4.1.0.41738 AuthManager/5.1.0.62606 (Release)";
	
	public static final String CONTENT_TYPE_DISCOVERY 		= "application/vnd.citrix.discovery+xml";
	public static final String CONTENT_TYPE_ENDPOINTS 		= "application/vnd.citrix.endpoints+xml";
	public static final String CONTENT_TYPE_REQTOKEN 		= "application/vnd.citrix.requesttoken+xml";
	public static final String CONTENT_TYPE_LAUNCHPARAMS	= "application/vnd.citrix.launchparams+xml";
	
	public static String LANDING_URL = "/discovery";
	
	static String go(ScapaXenTool xt, String methodDesc) throws ScapaXenToolException, UnsupportedEncodingException, UnknownHostException, KeyManagementException, NoSuchAlgorithmException
	{
		String rtn = null; 
		String [] res = null;
		Element element = null;
		int sectionCounter = 1;
		String resourcesURL = null;
		
		xt.cleanHttpClient();
		
		if (xt.vpnUsername != null)
		{
			xt.sub = methodDesc + "-" + sectionCounter++ + "::VPN";
			xt.vpn(xt.sub);
			xt.logger.log(xt.sub, "Succeeded");
		}
		
		xt.userAgent = RECEIVER;
		
		try
		{
			// GET https://HOST/Citrix/STORE/discovery
			xt.sub = methodDesc + "-" + sectionCounter++ + "::Discovery";
			xt.url = xt.httpHost + xt.home + LANDING_URL;
			element = xt.runRequestGetElement(xt.sub, xt.url, null, null, true, CONTENT_TYPE_DISCOVERY);
			xt.url = xt.getTextNodeValue(xt.sub, element, "End-point");
			xt.logger.log(xt.sub, "Succeeded. EndPointsURL:[" + xt.url + "]");
		}
		catch (ScapaXenToolException xte)
		{
			String msg = "Citrix StoreFront Services API not detected!";
			xt.logger.log(xt.sub, msg);
			
			throw new ScapaXenToolNotFoundException(xt.sub + " - " + msg, xte);
		}
		
		// GET https://HOST/Citrix/ACCOUNT/endpoints/v1
		xt.sub = methodDesc + "-" + sectionCounter++ +"::EndPoints";
		element = xt.runRequestGetElement(xt.sub, xt.url, null, null, true, CONTENT_TYPE_ENDPOINTS);
		resourcesURL = xt.getTextNodeValue(xt.sub,xt.getElementByAttributeValue(xt.sub, element, "endpoint", "id", "ListResourcesWithAutoProvision"), "url");
		xt.logger.log(xt.sub, "Succeeded. ResourcesURL:[" + resourcesURL + "]");
		
		
		// Authentication
		xt.sub = methodDesc + "-" + sectionCounter++ + "::Authentication";		
		String resourcesToken = StoreFrontServicesAuthentication.go(xt, xt.sub, resourcesURL);
			
			
		// GET https://HOST/Citrix/begone/resources/v2
		xt.sub = methodDesc + "-" + sectionCounter++ + "::GetResources";
		xt.url = resourcesURL;
		xt.customHeaders.remove("Content-Type");
		xt.customHeaders.remove("Accept");
		xt.customHeaders.put("Authorization", "CitrixAuth" + " " + resourcesToken);
		res = xt.runRequest(xt.sub, xt.url, null, true);
		
		NodeList resources = xt.getDocumentElement(xt.sub, ScapaXenTool.RESPONSE_BODY_DESC, res[1]).getElementsByTagName("resource");
		
		HashMap<String, String> desktops = new HashMap<String, String>();
		HashMap<String, String> applications = new HashMap<String, String>();
		xt.url = null;
		for (int i=0; i<resources.getLength(); i++)
		{
			Element resource = (Element)resources.item(i);
			String type = xt.getTextNodeValue(xt.sub, resource, "resourcetype");
			String title = xt.getTextNodeValue(xt.sub, resource, "title");
			String id = xt.getTextNodeValue(xt.sub, resource, "id");
			
			if (type.equals("Citrix.MPS.Application"))
				applications.put(title, id);
			
			else if (type.equals("Citrix.MPS.Desktop"))
				desktops.put(title, id);
			
			if (xt.action != ScapaXenTool.ACTION_LIST_APPLICATIONS_DESKTOPS)
				if (title.equals(xt.app))
					xt.url = xt.getTextNodeValue(xt.sub, xt.getFirstElementByTagName(xt.sub, (Element)resources.item(i), "launchica"), "url");
		}
		
		if (xt.action == ScapaXenTool.ACTION_LIST_APPLICATIONS_DESKTOPS)
		{
			xt.logger.log(xt.sub, "Succeeded.");
			
			rtn = StoreFront.getApplicationsDesktopsReport(applications, desktops);
		}
		else if (xt.url != null)
		{
			xt.logger.log(xt.sub, "Succeeded. LaunchURL:[" + xt.url + "]");
			

			// POST https://HOST/Citrix/begone/resources/v2/U2NhcGEgWGVuQXBwLkFkb2JlIFJlYWRlcg--/launch/ica
			String launchSubBase = methodDesc + "-" + sectionCounter++ + "::GetICAFile";
			xt.sub = launchSubBase;
			xt.customHeaders.put("Content-Type", CONTENT_TYPE_LAUNCHPARAMS);

			HttpEntity launchToken = createStorefrontLaunchToken(xt);
			
			int retryCount = 0;
			String status = "retry";
			
			while (status.equalsIgnoreCase("retry"))
			{
				res = xt.runRequest(xt.sub, xt.url, launchToken, true);
				Element result = xt.getFirstElementByTagName(xt.sub, xt.getDocumentElement(xt.sub, ScapaXenTool.RESPONSE_BODY_DESC, res[1]), "result");
				status = result.getAttribute("type");
				
				if (status.equalsIgnoreCase("ica"))
				{
					//	*** SUCCESS ***
					
					rtn = xt.getTextNodeValue(xt.sub, result, "ica");

					xt.logger.log(xt.sub, "Succeeded. Received ICA connection data for '" + xt.app + "'" );
				}
				else if (status.equalsIgnoreCase("retry"))
				{
					if (retryCount <= xt.retries)
					{
						Element retryElement = xt.getFirstElementByTagName(xt.sub, result, "retry");

						xt.url = xt.getTextNodeValue(xt.sub, retryElement, "url");
						String after = xt.getTextNodeValue(xt.sub, retryElement, "after");
						String reason = xt.getTextNodeValue(xt.sub, retryElement, "reason");
						
						xt.logger.warning(xt.sub, "'" + xt.app + "' is not ready. Reason:[" + reason + "]. RetryURL:[" + xt.url + "]. Retrying in " + after + " seconds...");
						
						try{Thread.sleep(Integer.valueOf(after).intValue() * 1000);}catch (Throwable t){}
						
						retryCount++;
						
						xt.sub = launchSubBase + " (retry " + retryCount + " of " + xt.retries + ")";
					}
					else
						throw new ScapaXenToolException(xt.sub + " - '" + xt.app + "' is not ready/available. Reached max retries (" + xt.retries + ")");
				}
				else if (status.equalsIgnoreCase("error"))
				{
					Element errorElement = xt.getFirstElementByTagName(xt.sub, result, "error");
					
					String id = xt.getTextNodeValue(xt.sub, errorElement, "id");
					String text = xt.getTextNodeValue(xt.sub, errorElement, "text");
					
					throw new ScapaXenToolException(xt.sub + " - '" + xt.app + "' is not available. ErrorID:[" + id + "]. ErrorMsg:[" + text + "]");
				}
				else
					throw new ScapaXenToolException(xt.sub + " - Unexpected launch result type '" + status + "' in Response:[\r\n" + res[1] + "\r\n]");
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
	
	static StringEntity createStorefrontLaunchToken(ScapaXenTool xt) throws UnknownHostException, UnsupportedEncodingException
	{
		String deviceId = InetAddress.getLocalHost().getHostName();
		String clientName = xt.getDeviceID();
		
		return new StringEntity(
				  "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\r\n"
				+ "<launchparams xmlns=\"http://citrix.com/delivery-services/1-0/launchparams\">\r\n"
				+ "  <deviceId>" + deviceId + "</deviceId>\r\n"
				+ "  <clientName>" + clientName + "</clientName>\r\n"
				+ "  <display>percent</display>\r\n"
				+ "  <displayPercent>90</displayPercent>\r\n"
				+ "  <colourDepth>high</colourDepth>\r\n"
				+ "  <audio>off</audio>\r\n"
				+ "  <clientPrinter>false</clientPrinter>\r\n"
				+ "  <showDesktopViewer>true</showDesktopViewer>\r\n"
				+ "</launchparams>");
	}
	
}
