package com.scapatech.utils.xentool;

import java.io.UnsupportedEncodingException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;

import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.entity.StringEntity;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.protocol.HTTP;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.w3c.dom.Text;

import com.scapatech.utils.xentool.exceptions.ScapaXenToolAuthenticationException;
import com.scapatech.utils.xentool.exceptions.ScapaXenToolException;
import com.scapatech.utils.xentool.exceptions.ScapaXenToolParseException;
import com.scapatech.utils.xentool.exceptions.ScapaXenToolUseageException;

public class StoreFrontServicesAuthentication 
{
	public static final String CONTENT_TYPE_REQ_TOKEN 			= "application/vnd.citrix.requesttoken+xml";
	public static final String CONTENT_TYPE_RES_TOKEN 			= "application/vnd.citrix.requesttokenresponse+xml";
	public static final String CONTENT_TYPE_REQ_TOKEN_CHOICES	= "application/vnd.citrix.requesttokenchoices+xml";
	public static final String CONTENT_TYPE_RES_AUTHENTCATER	= "application/vnd.citrix.authenticateresponse-1+xml";
	
	static String go(ScapaXenTool xt, String methodDesc, String resourcesURL) throws ScapaXenToolException, UnsupportedEncodingException, UnknownHostException
	{
		String [] res = null;
		int sectionCounter = 1;
		String resourcesToken = null;
		String tokenService = null;
		String tokenServiceURL = null;
		String protocols = null;
		String protocolsURL = null;
		
		// GET https://HOST/Citrix/ACCOUNT/resources/v2
		xt.sub = methodDesc + "-" + sectionCounter++ + "::Resources";
		xt.url = resourcesURL;
		res = xt.runRequest(xt.sub, xt.url, null, false);
		tokenService = xt.parseHeaders(xt.sub, res[0], "WWW-Authenticate", 0, "CitrixAuth realm");
		tokenServiceURL = xt.parseHeaders(xt.sub, res[0], "WWW-Authenticate", 0, "locations");
		xt.logger.log(xt.sub, "Succeeded. TokensService:[" + tokenService + "] - URL:[" + tokenServiceURL + "]");
		
		// POST https://HOST/Citrix/Authentication/auth/v1/token
		xt.sub = methodDesc + "-" + sectionCounter++ + "::TokenService";
		xt.url = tokenServiceURL;
		xt.customHeaders.put("Content-Type", CONTENT_TYPE_REQ_TOKEN);
		xt.customHeaders.put("Accept", CONTENT_TYPE_RES_TOKEN + ", " + CONTENT_TYPE_REQ_TOKEN_CHOICES);
		res = xt.runRequest(xt.sub, xt.url, createStorefrontRequestToken(tokenService, resourcesURL), false);
		protocols = xt.parseHeaders(xt.sub, res[0], "WWW-Authenticate", 0, "CitrixAuth realm");
		protocolsURL = xt.parseHeaders(xt.sub, res[0], "WWW-Authenticate", 0, "locations");
		xt.logger.log(xt.sub, "Succeeded. ProtocolsService:[" + protocols + "] - URL:[" + protocolsURL + "]");
		

		// POST https://HOST/Citrix/Authentication/auth/v1/protocols
		xt.sub = methodDesc + "-" + sectionCounter++ + "::AuthProtocols";
		xt.url = protocolsURL;
		res = xt.runRequest(xt.sub, xt.url, createStorefrontRequestToken(protocols, tokenServiceURL), true);
		xt.url = null;
		
		NodeList choices = xt.getFirstElementByTagName(xt.sub, xt.getDocumentElement(xt.sub, ScapaXenTool.RESPONSE_BODY_DESC, res[1]), "choices").getElementsByTagName("choice");
		HashMap<String, String>authOptions = new HashMap<String, String>();
		for (int i=0; i<choices.getLength(); i++)
			authOptions.put(xt.getTextNodeValue(xt.sub, (Element)choices.item(i), "protocol"),
							xt.getTextNodeValue(xt.sub, (Element)choices.item(i), "location"));

		xt.url = authOptions.get("ExplicitForms");
		if (xt.url != null)
		{
			xt.logger.log(xt.sub, "Succeeded. ExplicitFormsURL:[" + xt.url + "]");
			
			try
			{
				int cookieCount = 0;
				
				String h = null;
				String value = null;
				String cookieName = "Citrix_AuthSvc";
				int cookieNamelen = cookieName.length() + 1;
				
				while ((h = xt.parseHeaders(methodDesc, res[0], "Set-Cookie", cookieCount, null)) != null && value == null)
				{
					if (h.startsWith(cookieName))
					{
						int semiColonIndex = h.indexOf(";");
						
						if (semiColonIndex > cookieNamelen)
							value = h.substring(cookieNamelen, semiColonIndex);
						else
							value = h.substring(cookieNamelen);
						
						xt.customHeaders.put("Cookie", cookieName + "=" + value);
						
						
					}
					cookieCount++;
				}
			}
			catch(ScapaXenToolParseException ignore)
			{
				
			}
			
			xt.sub = methodDesc + "-" + sectionCounter++ + "::ExplicitForms";
			resourcesToken = explicitForms(xt, xt.sub, resourcesURL, tokenService, tokenServiceURL, protocols, protocolsURL);
		}
		else
		{
			Iterator<String> iterator = authOptions.keySet().iterator();
			StringBuffer buffer = new StringBuffer();
			while (iterator.hasNext()) 
				buffer.append((buffer.length()>0?", ":"") + iterator.next());
			
			throw new ScapaXenToolAuthenticationException(methodDesc + " - Authentication Failed! - Authentication method 'ExplicitForms' not found. Available methods:{" + (buffer.length()>0?buffer.toString():"<none>") + "} not supported.");
		}
		
		return resourcesToken;
	}
	
	static String explicitForms(ScapaXenTool xt, String methodDesc, String resourcesURL, String tokenService, String tokenServiceURL, String protocols, String protocolsURL) throws ScapaXenToolException, UnsupportedEncodingException, UnknownHostException
	{
		String [] res = null;
		int sectionCounter = 1;
		String resourcesToken = null;
		
		if (xt.username == null || xt.username.length() == 0)
			throw new ScapaXenToolUseageException(methodDesc + " - Username is " + (xt.username==null?"null":"empty") + ". Missing required command line arg:[-user <MY_CITRIX_USERNAME>]");
		
		if (xt.password == null)
			throw new ScapaXenToolUseageException(methodDesc + " - Password is null. Missing required command line arg:[-passwd <MY_CITRIX_PASSWORD>]");

		
		// POST https://HOST/Citrix/Authentication/ExplicitForms/Authenticate
		xt.sub = methodDesc + "-" + sectionCounter++ + "::GetForm";
		xt.customHeaders.put("Accept", CONTENT_TYPE_RES_AUTHENTCATER + ", " + CONTENT_TYPE_RES_TOKEN);
		res = xt.runRequest(xt.sub, xt.url, createStorefrontRequestToken(protocols, tokenServiceURL), true);
		Element element = xt.getDocumentElement(xt.sub, ScapaXenTool.RESPONSE_BODY_DESC, res[1]);
		xt.url = xt.httpHost + xt.getTextNodeValue(xt.sub, xt.getFirstElementByTagName(xt.sub, element, "AuthenticationRequirements"), "PostBack");

		boolean explicitDomain = false;
		NodeList idNodes = element.getElementsByTagName("ID");
		for (int i=0; i<idNodes.getLength() && !explicitDomain; i++)
			if (idNodes.item(i).getFirstChild() instanceof Text)
				explicitDomain = idNodes.item(i).getFirstChild().getNodeValue().equalsIgnoreCase("domain");
		
		xt.logger.log(xt.sub, "Succeeded. PostBackURL:[" + xt.url + "], FormIncludesDomain:[" + explicitDomain + "]");

		// POST https://HOST/Citrix/Authentication/ExplicitForms/AuthenticateAttempt
		xt.sub = methodDesc + "-" + sectionCounter++ + "::LoginAndGetTokenForProtocols";
		xt.customHeaders.put("Content-Type", "application/x-www-form-urlencoded");
		
		ArrayList<BasicNameValuePair> formValues = new ArrayList<BasicNameValuePair>();
		ArrayList<BasicNameValuePair> formValuesLogSafe = new ArrayList<BasicNameValuePair>();
		
		formValues.add(new BasicNameValuePair("StateContext", ""));
		formValuesLogSafe.add(new BasicNameValuePair("StateContext", ""));
		
		formValues.add(new BasicNameValuePair("loginBtn", "Log On"));
		formValuesLogSafe.add(new BasicNameValuePair("loginBtn", "Log On"));
		
		formValues.add(new BasicNameValuePair("password", xt.password));
		formValuesLogSafe.add(new BasicNameValuePair("password", xt.redact(xt.password)));

		formValues.add(new BasicNameValuePair("saveCredentials", "false"));
		formValuesLogSafe.add(new BasicNameValuePair("saveCredentials", "false"));

		if (explicitDomain)
		{
			formValues.add(new BasicNameValuePair("username", xt.username));
			formValuesLogSafe.add(new BasicNameValuePair("username", xt.username));
			
			formValues.add(new BasicNameValuePair("domain", xt.domain==null||xt.domain.length()==0 ? "" : xt.domain));
			formValuesLogSafe.add(new BasicNameValuePair("domain", xt.domain==null||xt.domain.length()==0 ? "" : xt.domain));
		}
		else
		{
			formValues.add(new BasicNameValuePair("username", ((xt.domain==null||xt.domain.length()==0) ? "" : (xt.domain + "\\")) + xt.username));
			formValuesLogSafe.add(new BasicNameValuePair("username", ((xt.domain==null||xt.domain.length()==0) ? "" : (xt.domain + "\\")) + xt.username));
		}
		
		Enumeration<String> customPairNames = xt.loginCustom.keys();
		while (customPairNames.hasMoreElements())
		{
			String name = customPairNames.nextElement();
			formValues.add(new BasicNameValuePair(name, xt.loginCustom.get(name)));
			formValuesLogSafe.add(new BasicNameValuePair(name, xt.loginCustom.get(name)));
		}
		
		UrlEncodedFormEntity formEntity = new UrlEncodedFormEntity(formValues, HTTP.UTF_8);
		UrlEncodedFormEntity formEntityLogSafe = new UrlEncodedFormEntity(formValuesLogSafe, HTTP.UTF_8);
		
		res = xt.runRequest(xt.sub, xt.url, formEntity, formEntityLogSafe, true);
		
		try
		{
			String protocolsToken = xt.getTextNodeValue(xt.sub, xt.getDocumentElement(xt.sub, ScapaXenTool.RESPONSE_BODY_DESC, res[1]), "token");
			xt.logger.log(xt.sub, "Succeeded. *** Authenticated ***. Protocols Token:[" + protocolsToken + "]");
			
	
			// POST https://HOST/Citrix/Authentication/auth/v1/token
			xt.sub = methodDesc + "-" + sectionCounter++ + "::GetTokenForResources";
			xt.url = tokenServiceURL;
			xt.customHeaders.put("Content-Type", CONTENT_TYPE_REQ_TOKEN);
			xt.customHeaders.put("Accept", CONTENT_TYPE_RES_TOKEN + ", " + CONTENT_TYPE_REQ_TOKEN_CHOICES);
			xt.customHeaders.put("Authorization", "CitrixAuth" + " " + protocolsToken);
			res = xt.runRequest(xt.sub, xt.url, createStorefrontRequestToken(tokenService, resourcesURL), true);
			resourcesToken = xt.getTextNodeValue(xt.sub, xt.getDocumentElement(xt.sub, ScapaXenTool.RESPONSE_BODY_DESC, res[1]), "token");
			xt.logger.log(xt.sub, "Succeeded. Resources Token:[" + resourcesToken + "]");
		}
		catch (ScapaXenToolParseException pe)
		{
			throw new ScapaXenToolAuthenticationException(xt.sub + " - Authentication Failed!", pe);
		}
		
		return resourcesToken;
	}
		
	static StringEntity createStorefrontRequestToken(String service, String url) throws UnsupportedEncodingException
	{
		return new StringEntity(
			  "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"no\"?>\r\n"
			+ "<requesttoken xmlns=\"http://citrix.com/delivery-services/1-0/auth/requesttoken\">\r\n"
			+ "  <for-service>" + service + "</for-service>\r\n"
			+ "  <for-service-url>" + url + "</for-service-url>\r\n"
			+ "  <reqtokentemplate></reqtokentemplate>\r\n"
			+ "  <requested-lifetime>0.01:00:00</requested-lifetime>\r\n"
			+ "</requesttoken>");
	}
}
