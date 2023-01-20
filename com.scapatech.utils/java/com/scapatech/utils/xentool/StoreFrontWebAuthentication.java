package com.scapatech.utils.xentool;

import java.io.UnsupportedEncodingException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;

import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.protocol.HTTP;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.w3c.dom.Text;

import com.scapatech.utils.xentool.exceptions.ScapaXenToolAuthenticationException;
import com.scapatech.utils.xentool.exceptions.ScapaXenToolException;
import com.scapatech.utils.xentool.exceptions.ScapaXenToolUseageException;

public class StoreFrontWebAuthentication 
{
	static void go(ScapaXenTool xt, String methodDesc, String resourcesListURL, String authMethod) throws ScapaXenToolException, UnsupportedEncodingException, UnknownHostException
	{
		String [] res = null;
		Element element = null;
		int sectionCounter = 1;
	

		// POST https://HOST/Citrix/ACCOUNT/Home/Resources/List
		xt.sub = methodDesc + "-" + sectionCounter++ + "::AuthChallenge";
		xt.url = resourcesListURL;
		res = xt.runRequest(xt.sub, xt.url, xt.emptyBody, true);
		xt.url = xt.httpHost + xt.home + "/" + xt.parseHeaders(xt.sub, res[0], "CitrixWebReceiver-Authenticate", 0, "location");
		xt.logger.log(xt.sub, "Succeeded. AuthMethodsURL:[" + xt.url + "]");
		

		// POST https://HOST/Citrix/ACCOUNT/Authentication/GetAuthMethods
		xt.sub = methodDesc + "-" + sectionCounter++ + "::GetAuthMethods";
		element = xt.runRequestGetElement(xt.sub, xt.url, xt.emptyBody, true);
		xt.logger.log(xt.sub, "Succeeded.");
		

		NodeList methods = element.getElementsByTagName("method");
		HashMap<String, String>authOptions = new HashMap<String, String>();
		
		for (int i=0; i<methods.getLength(); i++)
			authOptions.put(((Element)methods.item(i)).getAttribute("name"),
							xt.httpHost + xt.home + "/" + ((Element)methods.item(i)).getAttribute("url"));
		
		xt.url = authOptions.get(authMethod);
		if (xt.url != null)
		{
			xt.logger.log(xt.sub, authMethod + " FormsURL:[" + xt.url + "]");
			xt.sub = methodDesc + "-" + sectionCounter++ + "::" + authMethod;
			if (authMethod.equalsIgnoreCase("CitrixAGBasic"))
				citrixAGBasic(xt, xt.sub);
			else if (authMethod.equalsIgnoreCase("ExplicitForms"))
				explicitForms(xt, xt.sub);
			else
				throw new ScapaXenToolAuthenticationException(xt.sub + " - Authentication Failed! - Authentication method '" + authMethod + "' not supported by xentool.");
		}
		else
		{
			Iterator<String> iterator = authOptions.keySet().iterator();
			StringBuffer buffer = new StringBuffer();
			while (iterator.hasNext()) 
				buffer.append((buffer.length()>0?", ":"") + iterator.next());
			
			throw new ScapaXenToolAuthenticationException(xt.sub + " - Authentication Failed! - Authentication method '" + authMethod + "' not found. Available methods:{" + (buffer.length()>0?buffer.toString():"<none>") + "} not supported.");
		}
	}
	
	static void citrixAGBasic(ScapaXenTool xt, String methodDesc) throws ScapaXenToolException, UnsupportedEncodingException
	{
		boolean authenticated = false;
		Element element = null;
		
		xt.sub = methodDesc + "::Login";
		// POST https://HOST/Citrix/ACCOUNT/GatewayAuth/Login;
		element = xt.runRequestGetElement(xt.sub, xt.url, xt.emptyBody, true);
		
		if (element.getNodeName().equalsIgnoreCase("AuthenticationStatus"))
			authenticated = xt.getTextNodeValue(xt.sub, element, "Result").equalsIgnoreCase("success");
		
		if (authenticated)
		{
			xt.logger.log(xt.sub, "Succeeded. *** Authenticated ***");
			xt.addCookie("isGatewaySession","True");
		}
		else
			throw new ScapaXenToolAuthenticationException(xt.sub + " - Authentication Failed!");
	}
	
	static void explicitForms(ScapaXenTool xt, String methodDesc) throws ScapaXenToolException, UnsupportedEncodingException
	{
		boolean authenticated = false;
		Element element = null;
		int sectionCounter = 1;
		
		if (xt.username == null || xt.username.length() == 0)
			throw new ScapaXenToolUseageException(methodDesc + " - Username is " + (xt.username==null?"null":"empty") + ". Missing required command line arg:[-user <MY_CITRIX_USERNAME>]");
		
		if (xt.password == null)
			throw new ScapaXenToolUseageException(methodDesc + " - Password is null. Missing required command line arg:[-passwd <MY_CITRIX_PASSWORD>]");
		

		// POST https://HOST/Citrix/ACCOUNT/ExplicitAuth/Login
		xt.sub = methodDesc + "-" + sectionCounter++ + "::Login";
		element = xt.runRequestGetElement(xt.sub, xt.url, xt.emptyBody, true);
		xt.url = xt.httpHost + xt.home + "/" + xt.getTextNodeValue(xt.sub, xt.getFirstElementByTagName(xt.sub, element, "AuthenticationRequirements"), "PostBack");
		
		boolean explicitDomain = false;
		NodeList idNodes = element.getElementsByTagName("ID");
		for (int i=0; i<idNodes.getLength() && !explicitDomain; i++)
			if (idNodes.item(i).getFirstChild() instanceof Text)
				explicitDomain = idNodes.item(i).getFirstChild().getNodeValue().equalsIgnoreCase("domain");
		
		xt.logger.log(xt.sub, "Succeeded. PostBackURL:[" + xt.url + "], FormIncludesDomain:[" + explicitDomain + "]");
		
		// POST https://HOST/Citrix/Authentication/ExplicitForms/AuthenticateAttempt
		xt.sub = methodDesc + "-" + sectionCounter++ + "::LoginAttempt";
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

		element = xt.runRequestGetElement(xt.sub, xt.url, formEntity, formEntityLogSafe, true);
		
		if (element.getNodeName().equalsIgnoreCase("AuthenticationStatus"))
			authenticated = xt.getTextNodeValue(xt.sub, element, "Result").equalsIgnoreCase("success");
		
		if (authenticated)
			xt.logger.log(xt.sub, "Succeeded. *** Authenticated ***");
		else
			throw new ScapaXenToolAuthenticationException(xt.sub + " - Authentication Failed!");
	}
}
