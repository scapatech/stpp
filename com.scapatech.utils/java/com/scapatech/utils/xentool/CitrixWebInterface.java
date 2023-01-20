package com.scapatech.utils.xentool;

import java.io.UnsupportedEncodingException;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.protocol.HTTP;
import org.apache.http.protocol.HttpContext;

import com.scapatech.utils.xentool.exceptions.ScapaXenToolCommsException;
import com.scapatech.utils.xentool.exceptions.ScapaXenToolException;
import com.scapatech.utils.xentool.exceptions.ScapaXenToolParseException;

public class CitrixWebInterface
{
	static String go(ScapaXenTool xt, String methodDesc) throws ScapaXenToolCommsException, ScapaXenToolParseException, KeyManagementException, NoSuchAlgorithmException, UnsupportedEncodingException
	{
		String [] res = null;
		String rtn = null;
		String sessionToken = null;
		int stageCounter = 1;
		
		xt.cleanHttpClient();
		
		if (xt.vpnUsername != null)
		{
			xt.sub = methodDesc + "-" + stageCounter++ + "::VPN";
			xt.vpn(xt.sub);
			xt.logger.log(xt.sub, "Succeeded");
		}
		
		if(xt.autoDetectHTTPServerType)
		{
			xt.sub = methodDesc + "-" + stageCounter++ + "::AutoDetectServerType";
			xt.url = xt.httpHost + xt.home;
			
			try
			{
				res = xt.runRequest(xt.sub, xt.url, null, true);
	
				xt.jsp = true;
					
				try
				{
					xt.parse(xt.sub, res[0], "Server: Microsoft-IIS", 1, Pattern.CASE_INSENSITIVE);
					xt.jsp = false;
					
					if (xt.jsp)
					{
						xt.parse(xt.sub, res[0] + res[1], "\\.aspx?", 1, Pattern.CASE_INSENSITIVE);
						xt.jsp = false;
					}
					
					xt.logger.log(xt.sub, "Succeeded. Server-Type:[" + (xt.jsp?ScapaXenTool.WI_APACHE:ScapaXenTool.WI_IIS) + "]");
				}
				catch (ScapaXenToolParseException pe)
				{
					xt.logger.warning(xt.sub, "Failed. Assuming default Server-Type:[" + (xt.jsp?ScapaXenTool.WI_APACHE:ScapaXenTool.WI_IIS) + "]", pe);
				}
			}
			catch (ScapaXenToolCommsException e)
			{
				xt.logger.warning(xt.sub, "Failed. Assuming default Server-Type:[" + (xt.jsp?ScapaXenTool.WI_APACHE:ScapaXenTool.WI_IIS) + "]", e);
			}
			
			//if(autoDetectNFuse)
			//	xt.nfuse = Pattern.compile("NFuse_").matcher(res[0] + res[1]).find();
		}
		
		// GET https://HOST/Citix/XenApp/auth/login.xt.jsp
		boolean authenticatedLogin = xt.username != null && xt.password != null && xt.domain != null;
		xt.sub = methodDesc + "-" + stageCounter++ + "::" + (authenticatedLogin?"Explicit":"Implicit") + "Login";
		xt.url = xt.httpHost + xt.home + "/auth/login." + (xt.jsp?"jsp":"aspx");

		ArrayList<BasicNameValuePair> loginFormValues = new ArrayList<BasicNameValuePair>();
		ArrayList<BasicNameValuePair> loginFormValuesLogSafe = new ArrayList<BasicNameValuePair>();
		
		if (authenticatedLogin)
		{
			loginFormValues.add(new BasicNameValuePair("LoginType", "Explicit"));
			loginFormValuesLogSafe.add(new BasicNameValuePair("LoginType", "Explicit"));
		}
		if (xt.username != null)
		{
			loginFormValues.add(new BasicNameValuePair("user", xt.username));
			loginFormValuesLogSafe.add(new BasicNameValuePair("user", xt.username));
		}
		if (xt.password != null)
		{
			loginFormValues.add(new BasicNameValuePair("password", xt.password));
			loginFormValuesLogSafe.add(new BasicNameValuePair("password", xt.redact(xt.password)));
		}
		if (xt.domain != null)
		{
			loginFormValues.add(new BasicNameValuePair("domain", xt.domain));
			loginFormValuesLogSafe.add(new BasicNameValuePair("domain", xt.domain));
		}
		
		UrlEncodedFormEntity formEntity = authenticatedLogin ? new UrlEncodedFormEntity(loginFormValues, HTTP.UTF_8) : null;
		UrlEncodedFormEntity formEntityLogSafe =  authenticatedLogin ? new UrlEncodedFormEntity(loginFormValuesLogSafe, HTTP.UTF_8) : null;

		res = xt.runRequest(xt.sub, xt.url, formEntity, formEntityLogSafe, true);
		xt.logger.log(xt.sub, "Succeeded.");
		
		
		
		// GET https://HOST/Citix/XenApp/auth/silentDetection.xt.jsp
		xt.sub = methodDesc + "-" + stageCounter++ + "::SilentDetection";
		xt.url = xt.httpHost + xt.home + "/auth/silentDetection." + (xt.jsp?"jsp":"aspx");
		res = xt.runRequest(xt.sub, xt.url, null, true);
		String sessionTokenRegex = "name=\"(SESSION_TOKEN|SessionToken)\"\\svalue=\"([^\"]+)\"";
		try
		{
			sessionToken = xt.parse(xt.sub, res[1], sessionTokenRegex, 3, 0)[2];
		}
		catch (ScapaXenToolParseException pe)
		{
			xt.logger.log(xt.sub, "Failed. Trying ClientDetection...");
			

			// GET https://HOST/Citix/XenApp/auth/clientDetectionPreInputs.xt.jsp
			xt.sub = methodDesc + "-" + stageCounter++ + "::ClientDetection";	
			xt.url = xt.httpHost + xt.home + "/auth/clientDetectionPreInputs." + (xt.jsp?"jsp":"aspx");
			res = xt.runRequest(xt.sub, xt.url, null, true);
			sessionToken = xt.parse(xt.sub, res[1], sessionTokenRegex, 3, 0)[2];
		}
		
		xt.logger.log(xt.sub, "Succeeded. Session-Token:[" + sessionToken + "]");
		
		loginFormValues.add(new BasicNameValuePair("SESSION_TOKEN", sessionToken));
		
		String prefix = xt.nfuse?"NFuse":"CTX";
		
		//switch (xt.action)
		//{
			//case ScapaXenTool.ACTION_LIST_APPLICATIONS_DESKTOPS: 
			if ((xt.action & ScapaXenTool.ACTION_LIST_APPLICATIONS_DESKTOPS) !=0 )
			{
				// GET https://HOST/Citix/XenApp/site/default.xt.jsp?NFuse_CurrentTab=Applications&JSP_CurrentViewStyle=Icons
				xt.sub = methodDesc + "-" + stageCounter++ + "::QueryApplications";
				res = webInterfaceQuery(xt, xt.sub, xt.httpClient, xt.localContext, null, 0);
				String applications = res[0];
				prefix = res[1];
				xt.logger.log(xt.sub, "Succeeded.");
				
				
				// GET https://HOST/Citix/XenApp/site/default.xt.jsp?NFuse_CurrentTab=Applications&JSP_CurrentViewStyle=Icons
				xt.sub = methodDesc + "-" + stageCounter++ + "::QueryDesktops";
				res = webInterfaceQuery(xt, xt.sub, xt.httpClient, xt.localContext, prefix, 1);
				String desktops = res[0];
				xt.logger.log(xt.sub, "Succeeded.");
				
				rtn = applications + "\n\n" + desktops;
			}
			//break;
			
			//case ScapaXenTool.ACTION_GET_ICA_FILE:
			//default:
			else
			{
				int attempts = 0;
				
				xt.sub = methodDesc + "-" + stageCounter++ + "::GetXenAppNames";
				String [] appNames = getAppNames(xt, xt.sub, xt.httpClient, xt.localContext);
				
				prefix = appNames[2];
				
				xt.logger.log(xt.sub, "Succeeded. Application:[" + appNames[0] + "], Friendly-Name:[" + appNames[1] + "], Prefix:[" + prefix + "]");

				while (rtn == null && attempts <= xt.retries)
				{
					xt.sub = methodDesc + "-" + stageCounter++ + "::Launch" + (attempts > 0 ?("(retry " + attempts + " of " + xt.retries + ")"):"");
					
					xt.url	= xt.httpHost + xt.home + "/site/launch." + (xt.jsp?"jsp":"ica")
							+ "?" + prefix + "_Application=" + appNames[0]
							+ "&" + prefix + "_AppFriendlyNameURLENcoded=" + appNames[1]
							+ "&" + prefix + "_Token=" + sessionToken
							+ "&LaunchId=" + System.currentTimeMillis()
							+ "&" + prefix + "_LaunchOnly=y";
							
					res = xt.runRequest(xt.sub, xt.url, null, false);

					if (xt.validICA(res[0], res[1]))
					{
						//	*** SUCCESS ***
						
						rtn = res[1];
						xt.logger.log(xt.sub, "Succeeded. Got valid ICA connection data" );
					}
					else if (xt.xenDesktop)
					{
						try
						{
							String regex = "document\\.location\\.replace\\(['\"]([^'\"\\)]+?)['\"]\\)"; 
							xt.url = xt.httpHost + xt.parse(xt.sub, res[1], regex, 2, Pattern.DOTALL)[1];
							
							if(xt.url.indexOf("/appembed." + (xt.jsp?"jsp":"aspx")) >= 0)
							{
								xt.sub += "::XenDesktop_AppEmbed";
								
								if ((res = xt.runRequest(xt.sub, xt.url, null, true)) != null)
								{
									regex = "name=['\"]ICAfile['\"].*?value=['\"]([^'\"]+?)['\"]";
									xt.url = xt.httpHost + xt.parse(xt.sub, res[1], regex, 2, Pattern.DOTALL)[1];
									
									if ((res = xt.runRequest(xt.sub, xt.url, null, true)) != null)
									{
										if (xt.validICA(res[0], res[1]))
										{
											//	*** SUCCESS ***
											
											rtn = res[1];
											xt.logger.log(xt.sub, "Succeeded. Got valid ICA connection data" );
										}
									}
								}
							}
						}
						catch (ScapaXenToolException pe)
						{
							xt.logger.warning(xt.sub, pe.getMessage());
						}
					}

					if(rtn == null)
					{
						if(attempts < xt.retries && xt.retryDelay > 0)
						{
							xt.logger.log(xt.sub, "Sleeping for " + xt.retryDelay + " ms before next attempt...");
							try{Thread.sleep(xt.retryDelay);}catch (InterruptedException ie){}
						}

						attempts++;
					}
				}
			}
		//}
		
		if (rtn != null)
			xt.logger.log(methodDesc, "Succeeded");
		else
			xt.logger.error(methodDesc, "Failed");

		return rtn;
	}
	
	static String [] getAppNames(ScapaXenTool xt, String methodDesc, DefaultHttpClient httpClient, HttpContext localContext) throws ScapaXenToolCommsException, ScapaXenToolParseException
	{
		String [] names = null;
		String [] res = null;
		int maxAttempts = 4;
		String prefix = null;
		
		for (int i=0; i<maxAttempts && names==null; i++)
		{
			if (xt.nfuse)
				prefix = i<2 ? "NFuse":"CTX";
			else
				prefix = i<2 ? "CTX":"NFuse";
			
			xt.url = xt.httpHost + xt.home + "/site/default." + (xt.jsp?"jsp":"aspx") + (xt.xenDesktop?"":("?" + prefix + "_CurrentTab=Applications&" + prefix + "_CurrentViewStyle=Icons"));
			
			res = xt.runRequest(methodDesc, xt.url, null, true);
			
			String response = res[1];
			
			String regex = "launcher\\." + (xt.jsp?"jsp":"aspx") + "\\?" + prefix + "_Application=([^&]*?\\.(" + xt.app + "[^&]*?))&.*?title=['\"][^'\"]+['\"]";
			
			xt.logger.log(methodDesc, "Created regular expression:[" + regex + "]");

			try
			{
				if ((res = xt.parse(methodDesc, response, regex, 3, Pattern.DOTALL)) != null)
				{
					names = new String[3];
					
					names[0] = res[1]; // long name
					names[1] = res[2]; // short name
					
					int index = names[1].lastIndexOf("%20%24");
					if (index > 0)
						names[1] = names[1].substring(0, index);
					
					names[2] = prefix; // Web Interface Prefix (CTX or NFuse).
				}
			}
			catch (ScapaXenToolParseException pe)
			{
				if (i >= (maxAttempts-1))
					throw pe;
			}
		}
		
		return names;
	}
	
	static String [] webInterfaceQuery(ScapaXenTool xt, String methodDesc, DefaultHttpClient httpClient, HttpContext localContext, String prefix, int type) throws ScapaXenToolCommsException, ScapaXenToolParseException
	{
		String [] queryResult = new String[2];
		
		ArrayList<String> names = new ArrayList<String>();
		String [] res = null;
		int maxAttempts = prefix == null ? 4 : 1;
		String myPrefix = prefix;
		
		String defaultURL = xt.httpHost + xt.home + "/site/default." + (xt.jsp?"jsp":"aspx");
		
		for (int i=0; i<maxAttempts && names.isEmpty(); i++)
		{
			if (prefix == null)
			{
				if (xt.nfuse)
					myPrefix = i<2 ? "NFuse":"CTX";
				else
					myPrefix = i<2 ? "CTX":"NFuse";
			}
			
			if (type == 0)
				xt.url = defaultURL + "?" + myPrefix + "_CurrentTab=Applications&" + myPrefix + "_CurrentViewStyle=Icons";
			else
				xt.url = defaultURL + "?" + myPrefix + "_CurrentTab=Desktops";
			
			res = xt.runRequest(methodDesc, xt.url, null, true);
			names = parseNames(res[1], myPrefix, type);
		}
		
		queryResult[0] = (type==0?"APPLICATIONS":"DESKTOPS") + "\n" + names.toString();
		queryResult[1] = names.size() > 0 ? myPrefix : null;
		
		return queryResult;
	}

	static ArrayList<String> parseNames(String doc, String prefix, int type)
	{
		ArrayList<String>rtn = new ArrayList<String>();

		Pattern p1 = Pattern.compile(prefix+"_" + (type==0?"Application":"Desktop") + "=([^&]*?\\.([^&\\.]+))&.*?title=['\"][^'\"]+['\"]", Pattern.DOTALL);
		Matcher m1 = p1.matcher(doc);

		while (m1.find())
		{
			String longName = m1.group(1);
			String shortName = m1.group(2);
			
			if(shortName.lastIndexOf("%20%24") != -1)
				shortName = shortName.substring(0,shortName.lastIndexOf("%20%24"));
			
			rtn.add("\n"+prefix+"_" + (type==0?"Application":"Desktop") + ": " + longName + "\t\tFriendly Name: " + shortName+"\n");
		}

		return rtn;
	}
	
}
