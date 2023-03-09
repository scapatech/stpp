package com.scapatech.utils.xentool;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.StringReader;
import java.io.UnsupportedEncodingException;
import java.io.Writer;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import javax.swing.JOptionPane;

import org.apache.http.Header;
import org.apache.http.HeaderIterator;
import org.apache.http.HttpEntity;
import org.apache.http.HttpMessage;
import org.apache.http.HttpResponse;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.client.params.ClientPNames;
import org.apache.http.client.params.CookiePolicy;
import org.apache.http.client.protocol.ClientContext;
import org.apache.http.conn.ClientConnectionManager;
import org.apache.http.conn.scheme.Scheme;
import org.apache.http.conn.ssl.SSLSocketFactory;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.BasicCookieStore;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.impl.cookie.BasicClientCookie;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.protocol.BasicHttpContext;
import org.apache.http.protocol.HTTP;
import org.apache.http.protocol.HttpContext;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.w3c.dom.Text;

import com.scapatech.japi.ScapaJapi;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;
import com.scapatech.utils.json.JSONObject;
import com.scapatech.utils.logger.FileLogger;
import com.scapatech.utils.logger.Logger;
import com.scapatech.utils.xentool.exceptions.ScapaXenToolCommsException;
import com.scapatech.utils.xentool.exceptions.ScapaXenToolException;
import com.scapatech.utils.xentool.exceptions.ScapaXenToolParseException;
import com.scapatech.utils.xentool.exceptions.ScapaXenToolUseageException;

public final class ScapaXenTool 
{
	static final String NAME = ScapaXenTool.class.getSimpleName();
	
	static final int ACTION_NONE 						= 0;
	static final int ACTION_USEAGE 						= 1;
	static final int ACTION_GET_ICA_FILE 				= 2;
	static final int ACTION_LIST_APPLICATIONS_DESKTOPS 	= 4;
	static final int ACTION_LOGOFF_SESSIONS 			= 8;
	static final int ACTION_LIST_SESSIONS				= 16;

	static final String WI_APACHE = "Apache";
	static final String WI_IIS = 	"IIS";
	
	static final String BROWSER = "Mozilla/5.0 (compatible; MSIE 9.0; Windows NT 6.1; Trident/5.0)"; //"Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1; WOW64; Trident/4.0; SLCC2; .NET CLR 2.0.50727; .NET4.0C; .NET4.0E)"

	public static final boolean DEFAULT_USE_SSL				= true;
	public static final String 	DEFAULT_ICA_FILE 			= "launch.ica";
	public static final String 	DEFAULT_AUTH_METHOD			= "ExplicitForms";
	public static final int 	DEFAULT_HRES 				= 1024;
	public static final int 	DEFAULT_VRES 				= 768;
	public static final String 	DEFAULT_SCREEN_RESOLUTION 	= "" + DEFAULT_HRES + "x" + DEFAULT_VRES;
	public static final int 	DEFAULT_MAX_RETRIES 		= 3;
	public static final int 	DEFAULT_RETRY_DELAY 		= 2000;
	public static final String 	DEFAULT_XEN_APP_HOME 		= "/Citrix/XenApp";
	public static final String 	DEFAULT_WI 					= ScapaXenTool.WI_APACHE;
	
	static final String RESPONSE_HEAD_DESC = "Response Headers";
	static final String RESPONSE_BODY_DESC = "Response Body";
	
	FileLogger logger;

	ScapaJapi scapi;
	
	// -- User-Specified Properties -----------------------
	
	//int action = ScapaXenTool.ACTION_GET_ICA_FILE;
	int action = ACTION_NONE;
	
	String	hostname	= null;
	String	domain		= null;
	boolean secure		= DEFAULT_USE_SSL;
	String	home		= DEFAULT_XEN_APP_HOME;
	String 	app			= null;
	String	username	= null;
	String	password	= null;
	Hashtable<String, String> loginCustom = new Hashtable<String, String>();
	
	boolean useStorefront			= true;
	boolean useStorefrontWebApi		= true;
	boolean useStorefrontServicesApi	= true;
	boolean useLegacyWebinterface	= true;

	String sfauth		= DEFAULT_AUTH_METHOD;
	int retries 		= DEFAULT_MAX_RETRIES;
	int retryDelay 		= DEFAULT_RETRY_DELAY;
	
	String vpnUsername	= null;
	String vpnPassword	= null;
	Hashtable<String, String> vpnLoginCustom = new Hashtable<String, String>();
	int hRes			= 0;
	int vRes			= 0;
	boolean xenDesktop	= false;
	boolean jsp			= false;
	boolean nfuse		= false;

	String icaFile			= ScapaXenTool.DEFAULT_ICA_FILE;
	boolean replaceStd	= true;
	String replace			= null;
	String replaceSection	= null;
	

	// -- Unused User-Specified Properties -------------

	String userid		= null;
	String loggingDir	= null;
	int runNumber		= -1;


	// -- Derived/Transient Properties --------------------------
	
	int vres = 1024;
	int hres = 768;
	
	String cookieDomain = null;
	String httpHost		= null;
	
	boolean autoDetectHTTPServerType	= true;
	boolean autoDetectNFuse				= true;

	String sub = null;
	String url = null;
	String ref = null;
	
	DefaultHttpClient httpClient = null;
	HttpContext localContext = null;
	HttpEntity emptyBody = null;
	HashMap<String, String> customHeaders = new HashMap<String, String>();
	String userAgent = BROWSER;
	
	String cookiePolicy = null;
	
	ArrayList<XenToolFailure> failsList = new ArrayList<XenToolFailure>();
	
	//	---- Main/Constructor/Destructor --------------------------------------
	
	public static final void main(String[] args)
	{	
		ScapaXenTool tool = new ScapaXenTool();
		System.exit(tool.close(tool.go(args)));
	}
	
	public ScapaXenTool()
	{
		logger = new FileLogger(NAME);
		logger.setLogToStdOut(false);
		
		logger.log(NAME, "Started");
		
		scapi = new ScapaJapi();
	}
	
	public int close(int exitCode)
	{
		logger.log(NAME, "Completed. Exit-Code:" + exitCode + " (" + (exitCode==0?"SUCCESS":"FAILURE") + ")");
		logger.close();
		
		return exitCode;
	}
	
	//	---- Overall Program Logic -----------------------------------------------
	
	public int go(String [] args)
	{
		int result = 0;
		String actionDesc = NAME;
		String rtn = null;

		try
		{
			sub = actionDesc + "::ParseArgs";
			parseArgs(sub, args);
			logger.log(sub, "Succeeded. Command line args valid");
			
			sub = actionDesc + "::CheckConfiguration";
			checkConfiguration(sub);
			logger.log(sub, "Succeeded. Configuration is valid");

			if (action == ACTION_USEAGE)
			{
				actionDesc += "::DisplayUseage";
				sub = actionDesc;
				String useage = getUseage();
				JOptionPane.showMessageDialog(null, useage, NAME + " Useage", JOptionPane.INFORMATION_MESSAGE);
				logger.log(sub, "Useage...\n" + useage);
			}
			else
			{
				actionDesc += "::" + (action == ACTION_LIST_APPLICATIONS_DESKTOPS? "QueryResources":(action==ACTION_LOGOFF_SESSIONS?"LogoffSessions":"GetICAFile"));
				
				sub = actionDesc + "::CreateHttpClient";
				createHttpClient();
				logger.log(sub, "Succeeded");
				
				if (useStorefront)
				{
					sub = actionDesc + "::StoreFront";
					if ((rtn = StoreFront.go(this, sub)) == null)	// StoreFront.go should catch and handle ScapaXenToolExceptions internally.
						logger.log(actionDesc + "::StoreFront", "Failed");
				}
				
				if (rtn == null && useLegacyWebinterface)
				{
					sub = actionDesc + "::CitrixWebInterface";
					String subCache = sub;
					try
					{
						if ((rtn = CitrixWebInterface.go(this, sub)) == null)	// CitrixWebInterface.go should throw a ScapaXenToolException on failure.
							logger.log(subCache, "Failed");
					}
					catch (ScapaXenToolException sxte)
					{
						logger.warning(subCache, "Failed", sxte);
						failsList.add(new XenToolFailure(sxte, subCache, url, "CitrixWebInterface"));
					}
				}
				
				if (rtn != null && !rtn.equals(""))
				{
					String desc = "Status";
					
					failsList.clear(); // The last attempt must've worked, so we'll forget any previous failed attempts.
					
					if(action == ScapaXenTool.ACTION_GET_ICA_FILE)
					{
						if (replaceStd)
						{
							sub = actionDesc + "::ReplaceStandardICAProperties";
							rtn = icaReplaceStandard(sub, rtn);
							logger.log(sub, "Succeeded");
						}

						if (replace != null && replace.length() > 0)
						{
							sub = actionDesc + "::ReplaceUserDefinedICAProperties";
							rtn = icaReplaceUserDefinedProperties(sub, rtn, replace, replaceSection, false);
							logger.log(sub, "Succeeded");
						}
						
						desc = "ICA";
					}
					else if (action == ScapaXenTool.ACTION_LIST_APPLICATIONS_DESKTOPS)
						desc = "ResourcesList";

					sub = actionDesc + "::Send" + desc + "ToStdOut";
					System.out.println(rtn);
					logger.log(sub, "Succeeded");
					
					if(action == ScapaXenTool.ACTION_GET_ICA_FILE)
					{
						sub = actionDesc + "::Create" + desc + "File";
						createFile(sub, icaFile, rtn);
						logger.log(sub, "Succeeded");
					}
				}
			}
		}
		catch (Throwable t)
		{
			logger.error(sub, "Failed", t);
			failsList.add(new XenToolFailure(t, sub, null, null));
			rtn = null;
		}
		
		String shutdownSub = actionDesc + "::DestroyHttpClient";
		destroyHttpClient();
		logger.log(shutdownSub, "Succeeded");
		
		if (rtn != null && failsList.isEmpty())
			logger.log(actionDesc, "Succeeded");
		else
		{
			result = 1;
			
			if(action == ScapaXenTool.ACTION_GET_ICA_FILE)
			{
				String errorReportingSub = actionDesc + "::CreateScapaXenToolErrorHTMLFile";
				try
				{
					StringBuffer html = new StringBuffer();
					
					html.append("<!DOCTYPE html>\n");
					html.append("<html>\n");
					html.append("<head>\n");
					html.append("<title>" + getClass().getSimpleName() + " Failure Report</title>\n");
					html.append("</head>\n");
					html.append("<body>\n");
					int failsCount = failsList.size();
					if (failsCount > 0)
					{	
						XenToolFailure fa;
						Throwable cause;
						int attemptsCount = 0;
						
						for (int i = 0; i<failsCount; i++)
						{
							fa = failsList.get(i);
							
							if (fa.interfaceName != null)
							{	
								attemptsCount ++;
								
								html.append("<h2>Attempt " + attemptsCount + ": " + fa.sub + " - Failed.</h2>\n");

								if (fa.url != null && !fa.url.equals(""))
									html.append("<h3>URL: " + fa.url + "</h2>\n");
							}
							else
								html.append("<h2>" + fa.sub + " - Failed.</h2>\n");

							if (fa.throwable != null)
							{
								html.append("<p>Failure: " + fa.throwable.getClass().getSimpleName() + " - " + fa.throwable.getMessage() + "</p>\n");
								
								cause = fa.throwable.getCause();
								
								while (cause != null)
								{
									html.append("<p>Caused-by: " + cause.getClass().getSimpleName() + " - " + cause.getMessage() + "</p>\n");
									cause = cause.getCause();
								}
							}
						}
					}
					html.append("<p>See '" + logger.getFile().getPath() + "' for more details</p>\n");
					html.append("</body>\n");
					html.append("</html>");
					
					createFile(errorReportingSub, icaFile + "_error.html", html.toString());

					/*	Old, non-html method
					String msg = failed.getMessage();
					if (msg == null || msg.equals(""))
						msg = "No error message available";
					createFile(errorReportingSub, icaFile + "_error.html", sub + (url==null?"":(" - URL:[" + url + "]")) + " - Failed." + failed.getClass().getSimpleName() + " - " + msg + "\r\nSee LogFile: '" + logger.getFile().getPath() + "' for more details.");
					*/
					
					logger.log(errorReportingSub, "Succeeded");
				}
				catch (IOException ioe)
				{
					logger.error(errorReportingSub, "Unexpected " + ioe.getClass().getSimpleName(), ioe);
				}
			}
			
			logger.error(actionDesc, "Failed");
		}
		
		return result;
	}
	

	//	---- Generic Web Transaction ------------------------------------- 
	
	String [] runRequest(String methodDesc, String url, HttpEntity entity, boolean validate) throws ScapaXenToolCommsException
	{
		return runRequest(methodDesc, url, entity, null, validate);
	}

	String [] runRequest(String methodDesc, String url, HttpEntity entity, HttpEntity logSafeEntity, boolean validate) throws ScapaXenToolCommsException
	{
		methodDesc += "::runRequest";
		
		HttpRequestBase request = null;
		
		if (entity != null)
		{
			request = new HttpPost(url);
			((HttpPost)request).setEntity(entity);
			
			request.setHeader("Pragma", "no-cache");
			request.setHeader("Content-Type", "application/x-www-form-urlencoded");
		}
		else
			request = new HttpGet(url);
		
		request.setHeader("Origin", httpHost);
		request.setHeader("Accept", "*/*");
		request.setHeader("Accept-Language", "en-GB, en-US");
		request.setHeader("User-Agent", userAgent);
		request.setHeader("Connection", "Keep-Alive");
		request.setHeader("Proxy-Connection", "Keep-Alive");
		
		if(ref != null)
			request.setHeader("Referer", ref);

		setHeaders(request, customHeaders);
		
		String requestString = getHttpRequestAsString(request, logSafeEntity);
		
		if (logger.getLogLevel() >= Logger.DEBUG)
			logger.debug(methodDesc, "Request:[" + requestString + "]");
		else
			logger.verbose(methodDesc, "Request:[" + request.getRequestLine() + "]");

		try
		{
			ref = url;
			
			HttpResponse response = httpClient.execute(request, localContext);
			
			String [] result = new String[]{getHTTPHeadersAsString(response), getHTTPReponseEntityAsString(response)};
			
			String responseString = getHttpResponseAsString(response, result[0], result[1]);
			
			if (logger.getLogLevel() >= Logger.DEBUG)
				logger.debug(methodDesc, "Response:[" + responseString + "]");
			else
				logger.verbose(methodDesc, "Response:[" + response.getStatusLine() + "]");
			
			int status = response.getStatusLine().getStatusCode();
			if (validate && (status >= 400 && status <= 599))
				throw new ScapaXenToolCommsException("Response specifies http failure code:[" + status + "] (" + response.getStatusLine() + ")\r\nWebRequest...\r\n" + requestString + "\r\nWebResponse...\r\n" + responseString);
			
			try
			{
				String contentEncoding = parseHeaders(methodDesc, result[0], "Content-Encoding", 0, null);
				if (contentEncoding != null && contentEncoding.equals("gzip"))
				{
					GZIPInputStream gin = new GZIPInputStream(new ByteArrayInputStream(result[1].getBytes()));
			        int gz = -1;
			        StringBuilder sb = new StringBuilder();
			 
			        while((gz=gin.read()) != -1)
			        	sb.append((char)gz);
			 
			        gin.close();
			        
			        result[1] = sb.toString();
				}
			}
			catch (ScapaXenToolParseException pe){}
 
			return result;
		}
		catch (IOException ioe)
		{
			throw new ScapaXenToolCommsException("Web request failed - Request:[" + requestString + "]", ioe);
		}
	}
	
	Element runRequestGetElement(String methodDesc, String url, HttpEntity entity, HttpEntity logSafeEntity, boolean validate, String xmlType) throws ScapaXenToolCommsException, ScapaXenToolParseException
	{
		String existingType = customHeaders.get("Accept");
		
		customHeaders.put("Accept", xmlType);
		
		String [] res = runRequest(methodDesc, url, entity, logSafeEntity, validate);
		
		if (existingType == null)
			customHeaders.remove("Accept");
		else
			customHeaders.put("Accept", existingType);
		
		String contentType = parseHeaders(methodDesc, res[0], "Content-Type", 0, null);
		
		if (contentType != null && contentType.indexOf("xml") >= 0)
			return getDocumentElement(methodDesc, ScapaXenTool.RESPONSE_BODY_DESC, res[1]);
		else
			throw new ScapaXenToolParseException("Could not construct XML Document from " + ScapaXenTool.RESPONSE_BODY_DESC + ". ContentType:[" + contentType + "] does not indicate xml content. Content:[" + res[1] + "]");
	}
	
	Element runRequestGetElement(String methodDesc, String url, HttpEntity entity, boolean validate) throws ScapaXenToolCommsException, ScapaXenToolParseException
	{
		return runRequestGetElement(methodDesc, url, entity, null, validate);
	}

	Element runRequestGetElement(String methodDesc, String url, HttpEntity entity, HttpEntity logSafeEntity, boolean validate) throws ScapaXenToolCommsException, ScapaXenToolParseException
	{
		return runRequestGetElement(methodDesc, url, entity, logSafeEntity, validate, "Accept: application/xml, text/xml, */*; q=0.01");
	}
	
	JSONObject runRequestGetJSON(String methodDesc, String url, HttpEntity entity, boolean validate) throws ScapaXenToolCommsException, ScapaXenToolParseException
	{
		String existingType = customHeaders.get("Accept");
		
		customHeaders.put("Accept", "application/json, text/javascript, */*; q=0.01");
		
		String [] res = runRequest(methodDesc, url, entity, validate);
		
		if (existingType == null)
			customHeaders.remove("Accept");
		else
			customHeaders.put("Accept", existingType);
		
		String contentType = parseHeaders(methodDesc, res[0], "Content-Type", 0, null);
		//String contentLength = parseHeaders(methodDesc, res[0], "Content-Length", null);
		
		if (contentType != null && contentType.indexOf("json") >= 0 )
		{
			if (res[1].length() > 2) //check if not []
				return new JSONObject(res[1]);
			else
				return new JSONObject("{}");
		}
		else
			throw new ScapaXenToolParseException("Could not construct JSON object from " + ScapaXenTool.RESPONSE_BODY_DESC + ". ContentType:[" + contentType + "] does not indicate json content. Content:[" + res[1] + "]");
	}

	
	void setHeaders(HttpRequestBase request, HashMap <String,String> headers)
	{
		if(headers != null)
		{
			Iterator <String> itchy = headers.keySet().iterator();
			
			while(itchy.hasNext())
			{
				String key = itchy.next();
				request.setHeader(key, headers.get(key));
			}
		}
	}
	
	void addCookie(String name, String value)
	{
		BasicClientCookie cookie = new BasicClientCookie(name, value);
		cookie.setDomain(cookieDomain);
		cookie.setPath("/");
		httpClient.getCookieStore().addCookie(cookie);
	}
	
	
	//	---- Web Request/Response Serialization -------------------------------------	
	
	String getHttpRequestAsString(HttpRequestBase req, HttpEntity logSafeEntity) throws ScapaXenToolCommsException
	{
		StringBuffer buf = new StringBuffer(req.getRequestLine().toString());
		buf.append("\r\n" + getHTTPHeadersAsString(req));
		if (req instanceof HttpPost)
			buf.append("\r\n" + getHttpEntityAsString(logSafeEntity != null ? logSafeEntity : ((HttpPost)req).getEntity()));

		return buf.toString();
	}
	
	String getHttpResponseAsString(HttpResponse resp, String headers, String content)
	{
		StringBuffer buf = new StringBuffer(resp.getStatusLine().toString());
		buf.append("\r\n" + headers);
		if (content != null && content.length() > 0)
			buf.append("\r\n" + content);
		
		return buf.toString();
	}

	String getHTTPHeadersAsString(HttpMessage req)
	{
		StringBuffer rtn = new StringBuffer();
		HeaderIterator itchy = req.headerIterator();
		
		while(itchy.hasNext())
		{
			Header h = itchy.nextHeader();
			rtn.append(h.getName()+": "+h.getValue()+"\r\n");
		}
		
		return rtn.toString();
	}
	
	String getHTTPReponseEntityAsString(HttpResponse resp) throws ScapaXenToolCommsException
	{
		return getHttpEntityAsString(resp.getEntity());
	}
	
	String getHttpEntityAsString(HttpEntity entity) throws ScapaXenToolCommsException
	{
		try
		{
			long len = entity.getContentLength();
			BufferedInputStream in = new BufferedInputStream(entity.getContent());
			StringBuffer buffy = new StringBuffer();
			for (long i=0; i<len; i++)
				buffy.append((char)in.read());
			in.close();
			
			return buffy.toString();
		}
		catch (Throwable t)
		{
			throw new ScapaXenToolCommsException("getHttpEntityAsString() failed.", t);
		}
	}
	

	//	---- XML Based Response Parsing -------------------------------------------
	
	Element getDocumentElement(String methodDesc, String xmlDesc, String xml) throws ScapaXenToolParseException
	{
		methodDesc += "::getDocumentElement";
		
		try
		{
			return new DocumentHelper().fetchDocumentFromXMLContainer(xml, false).getDocumentElement();
		}
		catch (DocumentHelperException e)
		{
			throw new ScapaXenToolParseException("Could not construct XML Document from " + xmlDesc + ":[" + xml + "]", e);
		}
	}
	
	String getTextNodeValue(String methodDesc, Element parent, String textElementName) throws ScapaXenToolParseException
	{
		methodDesc += "::getTextNodeValue";
		
		Element e = getFirstElementByTagName(methodDesc, parent, textElementName);
		
		if (e.getFirstChild() instanceof Text)
			return e.getFirstChild().getNodeValue();
		else
			throw new ScapaXenToolParseException("Element <" + parent.getNodeName() + ">'s descendant element <" + textElementName + "> is not a Text element.");
	}
	
	Element getFirstElementByTagName(String methodDesc, Element parent, String elementName) throws ScapaXenToolParseException
	{
		methodDesc += "::getFirstElementByTagName";
		
		NodeList namedElements = parent.getElementsByTagName(elementName);
		
		if (namedElements.getLength() > 0)
			return (Element)namedElements.item(0);
		else
			throw new ScapaXenToolParseException("Element <" + parent.getNodeName() + "> has no <" + elementName + "> descendant elements");
	}

	Element getElementByAttributeValue(String methodDesc, Element parent, String elementName, String attributeName, String attributeValue) throws ScapaXenToolParseException
	{
		methodDesc += "::getElementByAttributeValue";
		
		Element result = null;
		
		NodeList nodes = parent.getElementsByTagName(elementName);
		
		for (int i=0; i<nodes.getLength() && result == null; i++)
			if (((Element)nodes.item(i)).getAttribute(attributeName).equals(attributeValue))
				result = (Element)nodes.item(i);
		
		if (result != null)
			return result;
		else
			throw new ScapaXenToolParseException("Element <" + parent.getNodeName() + "> has no <" + elementName + "> descendant elements with attribute " + attributeName + "=" + attributeValue);
	}
	

	//	---- Regular Expression Based Response Parsing ----------------------------
	
	String [] parse(String methodDesc, String str, String regex, int groups, int flags) throws ScapaXenToolParseException
	{
		methodDesc += "::parse";
		
		String [] result = null;
		Matcher matcher = null;
				
		if (flags > 0)
			matcher = Pattern.compile(regex, flags).matcher(str);
		else
			matcher = Pattern.compile(regex).matcher(str);
		
		if (matcher.find())
		{
			if (matcher.groupCount() >= (groups - 1))
			{
				result = new String[groups];
				
				for (int i=0; i<groups; i++)
					result[i] = matcher.group(i);
				
				return result;
			}
			else
				throw new ScapaXenToolParseException("Response parsing failed. " + groups + " matching groups required (including group 0), but only " + (matcher.groupCount() + 1) + " matched. Regex:[" + regex + "], Response:[\r\n" + str + "\r\n]");
		}
		else
			throw new ScapaXenToolParseException("Response parsing failed. No match found. Regex:[" + regex + "], Response:[\r\n" + str + "\r\n]");
	}
	
	
	//  ---- Search For Values In Headers --------------------------------------------------
	
	String parseHeaders(String methodDesc, String str, String headerName, int occurrence, String attributeName) throws ScapaXenToolParseException
	{
		String result = null;
		
		String [] headersArray = str.split("\r\n");
		if (headersArray == null)
			headersArray = new String[]{str};
		
		int i=0;
		int matchCount = 0;
		while (i<headersArray.length && result == null)
		{
			if (headersArray[i].startsWith(headerName + ":") && occurrence == matchCount++)
				result = headersArray[i].substring(headerName.length() + 1).trim();
			i++;
		}
		
		if (result != null)
		{
			if (attributeName != null)
			{
				String [] fieldsArray = result.split(",");
				if (fieldsArray == null)
					fieldsArray = new String[]{result};

				i=0;
				result = null;
				while (i<fieldsArray.length && result==null)
				{
					String field = fieldsArray[i].trim();
					
					if (field.startsWith(attributeName + "="))
						result = field.substring(attributeName.length() + 1).trim();
					i++;
				}
			}
		}
		
		if (result != null)
		{
			if (result.startsWith("\"") && result.endsWith("\""))
				result = result.substring(1, result.length() - 1);
		}
		else
			throw new ScapaXenToolParseException("Headers parsing failed. No match found. Header:[" + headerName + "], Occurrence:[" + occurrence + "], Attribute:[" + attributeName + "], Headers:[\r\n" + str + "\r\n]");
		
		return result;
	}
	
	
	//	---- Unique Device ID ---------------------------------------------
	
	String getDeviceID()
	{
		return "SXT_P" + Integer.toHexString(Utilities.getPID()) + "O" +  Integer.toHexString(hashCode());
	}
	
	String redact(String s)
	{
		if (s != null)
		{
			int len = s.length();
			char redacted[] = new char[len];
			for (int i=0; i<len; i++)
				redacted[i]= '*';
			
			return new String(redacted);
		}
		
		return s;
	}
	
	
	//	---- ICA Connection File -------------------------------------------
	
	boolean validICA(String headers, String body)
	{
		return 		headers != null
				&&	body != null
				&&	headers.indexOf("Content-Type: application/x-ica") >= 0
				&&	body.indexOf("redirectToMainFrame") < 0;
	}
	
	String icaReplaceStandard(String methodDesc, String ica) throws ScapaXenToolException
	{
		StringBuffer rtn = new StringBuffer();
		
		Matcher sectionsMatcher = Pattern.compile("(?s)\\[(.+?)\\]([^\\[]*)").matcher(ica); // group1 gives block names, group2 gives block content (note : "(?s)" is not a group, it just turns on dotall mode).
		
		String appSectionName = null;
		
		while (sectionsMatcher.find())
		{
			if (sectionsMatcher.groupCount() > 1)
			{
				String sectionName = sectionsMatcher.group(1);
				String sectionProperties = sectionsMatcher.group(2);
							
				if (sectionName.equals("WFClient"))
				{
					sectionProperties = addReplaceProperty(methodDesc, sectionName, sectionProperties, "RemoveICAFile", logger.getLogLevel()>Logger.WARNING?"no":"yes");
				}
				else if (sectionName.equals("ApplicationServers"))
				{
					Matcher appNameMatcher = Pattern.compile("(.+)=").matcher(sectionProperties);
					
					if(appNameMatcher.find())
						appSectionName = appNameMatcher.group(1);
				}
				else if (appSectionName != null && sectionName.equals(appSectionName))
				{
					if (username != null)
						sectionProperties = addReplaceProperty(methodDesc, sectionName, sectionProperties, "Title", username);
					if (hRes > 0)
						sectionProperties = addReplaceProperty(methodDesc, sectionName, sectionProperties, "DesiredHRES", Integer.toString(hRes));
					if (vRes > 0)
						sectionProperties = addReplaceProperty(methodDesc, sectionName, sectionProperties, "DesiredVRES", Integer.toString(vRes));
					if (hRes > 0 && vRes > 0)
						sectionProperties = removeProperty(methodDesc, sectionName, sectionProperties, "ScreenPercent");
					
					sectionProperties = addReplaceProperty(methodDesc, sectionName, sectionProperties, "TWIMode", "Off");
					sectionProperties = addReplaceProperty(methodDesc, sectionName, sectionProperties, "ConnectionBar", "0");
				}
				else
				{
					/*
					Matcher propsMatcher = Pattern.compile("(.+)=(.*)").matcher(sectionProperties);
					while(propsMatcher.find())
						for (int j=0; j<=propsMatcher.groupCount(); j++)
							logger.log(methodDesc, "Section " + j + ": " + propsMatcher.group(j));
					*/
				}
				
				rtn.append("[" + sectionName + "]" + sectionProperties);
			}
		}
		
		return rtn.toString();
	}
	
	String addReplaceProperty(String methodDesc, String sectionName, String properties, String propertyName, String newValue)
	{
		Matcher propMatcher = Pattern.compile(propertyName + "=(.*)").matcher(properties);
		
		if (propMatcher.find())
		{
			String value = propMatcher.group(1);
			
			logger.log(methodDesc, "Replaced existing property in section:[" + sectionName + "] - Old value:[" + propertyName + "=" + value +"], New value:[" + propertyName + "=" + newValue + "]" + (value.equals(newValue)?" (unchanged)":""));
			
			properties = propMatcher.replaceFirst(propertyName + "=" + newValue);
		}
		else
		{
			String linebreak = properties.indexOf("\r\n")>=0?"\r\n":(properties.indexOf("\n")>=0?"\n":null);
			
			int count = 0;
			
			while (properties.endsWith(linebreak))
			{
				properties = properties.substring(0, properties.length() - linebreak.length());
				count++;
			}
			properties = properties + linebreak + propertyName + "=" + newValue;
			
			for (int i=0; i<count; i++)
				properties += linebreak;
			
			logger.log(methodDesc, "Added new property to section:[" + sectionName + "] - New value:[" + propertyName + "=" + newValue + "]");
		}
			
		return properties;
	}
	
	String removeProperty(String methodDesc, String sectionName, String properties, String propertyName)
	{
		Matcher propMatcher = Pattern.compile(propertyName + "=(.*)").matcher(properties);
		
		if (propMatcher.find())
		{
			String value = propMatcher.group(1);
			StringBuffer buf = new StringBuffer();
			int start = propMatcher.start();
			int end = propMatcher.end();
			
			// Make sure we remove the line break at the end of the match, but only one line break (whether its '\n' or '\r\n').
			int newlinecount = 0;
			while ((end+1) < properties.length() && (properties.charAt(end) == '\r' || properties.charAt(end) == '\n') && newlinecount < 1)
			{
				if (properties.charAt(end) == '\n')
					newlinecount++;
				end++;
			}

			buf.append(properties.substring(0, start));
			buf.append(properties.substring(end));
			
			properties = buf.toString();
			
			logger.log(methodDesc, "Removed existing property in section:[" + sectionName + "] - Property:[" + propertyName + "=" + value +"]");
		}
		
		return properties;
	}
	
	
	String icaReplaceUserDefinedProperties(String methodDesc, String ica, String replacementProps, String replacementSection, boolean replaceOnly) throws ScapaXenToolException
	{
		String rtn = ica;
		
		if (rtn != null)
		{
			Pattern p1 = Pattern.compile("([^=]+?)=([^;$]*)[;$]*");
			Matcher m1 = p1.matcher(replacementProps);
			
			HashMap<String, String>replaceMap = new HashMap<String, String>();
			
			while (m1.find())
				replaceMap.put(m1.group(1), m1.group(2));
			
			Iterator<String>replacements = replaceMap.keySet().iterator();
			
			HashMap<String, String> notMatched = new HashMap<String, String>();
			
			while(replacements.hasNext())
			{
				String key = (String)replacements.next();
				String value = (String)replaceMap.get(key);
				
				Pattern p2 = Pattern.compile(key+"=\\S*");
				Matcher m2 = p2.matcher(rtn);
		
				String prop = key+"="+value;
				
				if (m2.find())
				{
					String oldVal = m2.group();
					
					rtn = m2.replaceFirst(prop);
					logger.log(methodDesc, "Replaced existing property - Old value:[" + oldVal + "], New value:[" + prop + "]");
				}
				else if (!replaceOnly)
				{
					if(replacementSection == null)
					{
						rtn = new StringBuilder(rtn).append("\r\n"+prop+"\r\n").toString();
						logger.log(methodDesc, "Added new property. Value:[" + prop + "]");
					}
					else
						notMatched.put(key,value);
				}
				else
					logger.warning(methodDesc, "Cannot add new property value:[" + prop + "] - Found no matching existing property to replace.");
			}
			
			if(notMatched.size() > 0)
			{
				boolean foundSection = false;
				
				try
				{
					BufferedReader reader = new BufferedReader(new StringReader(rtn));
					rtn = "";
					String aLine = reader.readLine();
					
					while(aLine != null)
					{
						rtn += aLine+"\r\n";
						
						if(aLine.startsWith("[" + replacementSection))
						{
							foundSection = true;
							Iterator<String> unmatched = notMatched.keySet().iterator();
							
							while(unmatched.hasNext())
							{
								String keyX = (String)unmatched.next();
								String valueX = (String)notMatched.get(keyX);
							
								rtn += keyX+"="+valueX+"\r\n";
								
								logger.log(methodDesc, "Added new property to section:[" + replacementSection + "] - Value:[" + keyX+"="+valueX + "]");
							}
						}
						
						aLine = reader.readLine();
					}
				}
				catch (IOException ioe)
				{
					throw new ScapaXenToolException("Unexpected " + ioe.getClass().getSimpleName() + " while adding unmatched properties.", ioe);
				}
				
				if(!foundSection)
				{
					Iterator<String> unmatched = notMatched.keySet().iterator();
					
					while(unmatched.hasNext())
					{
						String keyX = (String)unmatched.next();
						String valueX = (String)notMatched.get(keyX);
					
						rtn += keyX+"="+valueX+"\r\n";
						
						logger.log(methodDesc, "Added new property. Value:[" + keyX+"="+valueX + "]");
					}
				}
			}
		}
		
		return rtn;
	}
	
	void createFile(String methodDesc, String icaFile, String icaData) throws IOException
	{
		if (icaFile != null && icaFile.length() > 0)
		{
			File f = new File(icaFile);
			
			File p = f.getParentFile();
			
			if (p != null)
				p.mkdirs();
			
			Writer out = new OutputStreamWriter(new FileOutputStream(f), "UTF8");
			out.write(icaData==null?"":icaData);
			out.close();
			
			logger.log(methodDesc, "Created File:[" + f.getCanonicalPath() + "]");
		}
		else
			throw new IOException("File path cannot be " + icaFile==null?"null":"empty");
	}
	

	// ---- Web Client ---------------------------------------------------
	
	DefaultHttpClient wrapHttpClient(DefaultHttpClient base) throws NoSuchAlgorithmException, KeyManagementException
	{
		SSLContext ctx = SSLContext.getInstance("TLS");
            
		X509TrustManager tm = new X509TrustManager() 
		{
			public void checkClientTrusted(X509Certificate[] xcs, String string) throws CertificateException {}
	
			public void checkServerTrusted(X509Certificate[] xcs, String string) throws CertificateException {}
	
			public X509Certificate[] getAcceptedIssuers() 
			{
				return null;
			}
		};
            
		/*
		X509HostnameVerifier verifier = new X509HostnameVerifier()
		{
			public void verify(String string, SSLSocket ssls) throws IOException {}

			public void verify(String string, X509Certificate xc) throws SSLException {}

			public void verify(String string, String[] strings, String[] strings1) throws SSLException {}

			public boolean verify(String string, SSLSession ssls) 
			{
				return true;
			}
		};
		*/
        
        ctx.init(null, new TrustManager[]{tm}, null);
        
        SSLSocketFactory ssf = new SSLSocketFactory(ctx, SSLSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER); 
        
        ClientConnectionManager ccm = base.getConnectionManager();
        
        Scheme https = new Scheme("https", 443, ssf);
        
        ccm.getSchemeRegistry().register(https);
        
        return new DefaultHttpClient(ccm, base.getParams());
    }
	
	void createHttpClient() throws KeyManagementException, NoSuchAlgorithmException, UnsupportedEncodingException
	{
		httpClient = wrapHttpClient(new DefaultHttpClient());				
		
		httpHost = "http" + (secure ? "s" : "") + "://" + hostname;
		
		userAgent = BROWSER;
		ref = null;
		
		Pattern p2 = Pattern.compile("[^\\.]+(\\..*)");
		Matcher m2 = p2.matcher(hostname);
		
		cookieDomain = hostname;
		
		if(m2.find())
			cookieDomain = m2.group(1);
		
		emptyBody = new StringEntity("");
		
		if (cookiePolicy != null)
			httpClient.getParams().setParameter(ClientPNames.COOKIE_POLICY, cookiePolicy);
		
		httpClient.setCookieStore(new BasicCookieStore());
		
		localContext = new BasicHttpContext();
		localContext.setAttribute(ClientContext.COOKIE_STORE, httpClient.getCookieStore());
	}
	
	void cleanHttpClient() throws KeyManagementException, NoSuchAlgorithmException, UnsupportedEncodingException
	{
		destroyHttpClient();
		createHttpClient();
	}
	
	void destroyHttpClient()
	{
		if (httpClient != null)
		{
			if(httpClient.getConnectionManager() != null)
				httpClient.getConnectionManager().shutdown();
		
			httpClient = null;
		}
	}
	
	String[] vpn(String methodDesc) throws UnsupportedEncodingException, ScapaXenToolCommsException
	{
		int stageCounter = 1;
		String [] res = null;
		
		// POST https://HOST/cgi/login
		sub = methodDesc + "-" + stageCounter++ + "::Login";
		url = httpHost + "/cgi/login";
		if (ref == null)
			ref = httpHost+"/vpn/index.html";
		
		StringBuffer clientInfo = new StringBuffer("Cookies_On#true");
		clientInfo.append("~icaScreenResolution#" + (hRes>0?hres:ScapaXenTool.DEFAULT_HRES) + "x" + (vRes>0?vres:ScapaXenTool.DEFAULT_VRES));
		clientInfo.append("~clientConnSecure#" + (secure ? "true" : "false"));
		//xt.addCookie("WIClientInfo", "Cookies_On#true~icaScreenResolution#" + xt.hRes + "x" + xt.vres + "~clientConnSecure#" + (xt.secure ? "true" : "false"));
		addCookie("WIClientInfo", clientInfo.toString());
		
		ArrayList<BasicNameValuePair> vpnLoginForm = new ArrayList<BasicNameValuePair>();
		vpnLoginForm.add(new BasicNameValuePair("login", vpnUsername));
		if (vpnPassword != null)
			vpnLoginForm.add(new BasicNameValuePair("passwd", vpnPassword));
		
		Enumeration<String> customPairNames = vpnLoginCustom.keys();
		while (customPairNames.hasMoreElements())
		{
			String name = customPairNames.nextElement();
			vpnLoginForm.add(new BasicNameValuePair(name, vpnLoginCustom.get(name)));
		}
		
		runRequest(sub, url, new UrlEncodedFormEntity(vpnLoginForm, HTTP.UTF_8), true);
		logger.log(sub, "Succeeded. Logged in as VPN User:[" + vpnUsername + "]");
		

		// GET https://HOST/cgi/setclient?wica
		sub = methodDesc + "-" + stageCounter++ + "::SetClient";
		url = httpHost + "/cgi/setclient?wica";
		res = runRequest(sub, url, null, true);
		logger.log(sub, "Succeeded. Client:[wica]");
		//AA check for redirects ??
		/*
		try {
			String location = parse(sub, res[1], "onLoad='location=\"(.*?)\"", 2, 0)[1];
			logger.log(sub, location);
			url = httpHost + location;
			res = runRequest(sub, url, null, true);
		} catch (ScapaXenToolParseException e) {
			// TODO Auto-generated catch block
			logger.log(sub, e.getMessage());
		}*/
		
		
		return res;
	}
	

	
	//	---- Command Line Arguments ---------------------------------------------
	
	void parseArgs(String methodDesc, String [] args) throws ScapaXenToolUseageException
	{
		String argName = null;
		String argValue = null;
		boolean argKnown = true;
		boolean argValid = true;
		
		if (args.length == 0)
			action = ACTION_USEAGE;
		else
		{
			for (int a=0; a<args.length; a++) 
			{
				argName = args[a];
				argValue = null;
				argKnown = true;
				argValid = true;
				
				if (argName.equalsIgnoreCase("-help") || argName.equalsIgnoreCase("-ver") || argName.equalsIgnoreCase("-version"))
				{
					action = action | ACTION_USEAGE;
				}
				else if (argName.equalsIgnoreCase("-v") || argName.equalsIgnoreCase("-verbose"))
				{
					logger.setLogToStdOut(true);
				}
				else if (argName.equalsIgnoreCase("-xd") || argName.equalsIgnoreCase("-xendesktop"))
				{
					xenDesktop = true;
				}
				else if (argName.equalsIgnoreCase("-l") || argName.equalsIgnoreCase("-list"))
				{
					action = action | ACTION_LIST_APPLICATIONS_DESKTOPS;
				}
				else if (argName.equalsIgnoreCase("-logoff"))
				{
					action = action | ACTION_LOGOFF_SESSIONS;
				}
				else if (argName.equalsIgnoreCase("-nfuse"))
				{
					nfuse = true;
					autoDetectNFuse = false;
				}
				else if (argName.equalsIgnoreCase("-sf") || argName.equalsIgnoreCase("-storefront"))
				{
					useLegacyWebinterface = false;
					int value = a+1;
					if ((value < args.length) && ((args[value]).indexOf("-") != 0))
					{
						++a;
						argValue = args[a];
						if (argValue.equalsIgnoreCase("web"))
							useStorefrontServicesApi = false;
						else if (argValue.equalsIgnoreCase("services"))
							useStorefrontWebApi = false;
						else if (argValue.equalsIgnoreCase("false") || argValue.equalsIgnoreCase("0"))
						{
							useStorefront = false;
					    	useLegacyWebinterface = true;
						}
						else if (argValue.equalsIgnoreCase("true") || argValue.equalsIgnoreCase("all") || argValue.equalsIgnoreCase("1"))
						{
							//same as blank
						}
						else
						{
					    	useLegacyWebinterface = true;
					    	argValid = false;
						}
					}
				}

				else
				{
					if (++a <= args.length)
					{
						argValue = args[a];
						
						if (argName.equalsIgnoreCase("-runnumber"))
							runNumber = Integer.parseInt(argValue);
						else if (argName.equalsIgnoreCase("-s") || argName.equalsIgnoreCase("-ssl"))
							secure = Boolean.parseBoolean(argValue);
						else if (argName.equalsIgnoreCase("-wi") || argName.equalsIgnoreCase("-webinterface"))
						{
							jsp = argValue.equalsIgnoreCase(ScapaXenTool.WI_APACHE);
							autoDetectHTTPServerType = false;
						}
						else if (argName.equalsIgnoreCase("-log") || argName.equalsIgnoreCase("-loglevel"))
							logger.setLogLevel(Integer.parseInt(argValue));
						else if (argName.equalsIgnoreCase("-mr") || argName.equalsIgnoreCase("-maxretries"))
							retries = Integer.parseInt(argValue);
						else if (argName.equalsIgnoreCase("-rd") || argName.equalsIgnoreCase("-retrydelay"))
							retryDelay = Integer.parseInt(argValue);
						else if (argName.equalsIgnoreCase("-userid"))
							userid = argValue;
						else if (argName.equalsIgnoreCase("-loggingdir"))
							loggingDir = argValue;
						else if (argName.equalsIgnoreCase("-h") || argName.equalsIgnoreCase("-hostname"))
							hostname = argValue;
						else if (argName.equalsIgnoreCase("-u") || argName.equalsIgnoreCase("-user"))
							username = argValue;
						else if (argName.equalsIgnoreCase("-p") || argName.equalsIgnoreCase("-passwd"))
						{
							try
							{
								password = scapi.shOutIntrnl((short)5, argValue);
							}
							catch (Exception e)
							{
								String msg = e.getMessage();
								
								password = argValue;
								
								if (e instanceof ScapaJapiException)
									logger.log(methodDesc, "Password could not be decrypted" + (msg == null || msg.equals("") ? "" : (" (" + msg + ")")) + " - plaintext inferred.");
								else
									logger.error(methodDesc, "Password decrytion failed - Unexpected " + e.getClass().getSimpleName() + (msg == null || msg.equals("") ? "" : (" (" + msg + ")")) + " - plaintext inferred.");
							}
							
							argValue = redact(password);	// redact for later logging
						}
						else if ((argName.length() > 4 && argName.substring(0, 4).equalsIgnoreCase("-lc_")) || (argName.length() > 13 && argName.substring(0, 13).equalsIgnoreCase("-loginCustom_")))
							loginCustom.put(argName.substring(argName.substring(0, 4).equalsIgnoreCase("-lc_") ? 4 : 13), argValue);
						else if (argName.equalsIgnoreCase("-d") || argName.equalsIgnoreCase("-domain"))
							domain = argValue;
						else if (argName.equalsIgnoreCase("-repstd") || argName.equalsIgnoreCase("-replacestd"))
							replaceStd = Boolean.parseBoolean(argValue);
						else if (argName.equalsIgnoreCase("-rep") || argName.equalsIgnoreCase("-replace"))
							replace = argValue;
						else if (argName.equalsIgnoreCase("-repsection") || argName.equalsIgnoreCase("-replacesection"))
							replaceSection = argValue;
						else if (argName.equalsIgnoreCase("-ho") || argName.equalsIgnoreCase("-home"))
							home = argValue;
						else if (argName.equalsIgnoreCase("-f") || argName.equalsIgnoreCase("-appfriendlyname"))
							app = argValue;
						else if (argName.equalsIgnoreCase("-i") || argName.equalsIgnoreCase("-icafile"))
						{
							icaFile = argValue;
							action = action | ACTION_GET_ICA_FILE;
						}
						else if (argName.equalsIgnoreCase("-r") || argName.equalsIgnoreCase("-screenresolution"))
							setResolution(argValue);
						else if (argName.equalsIgnoreCase("-vu") || argName.equalsIgnoreCase("-vpnuser"))
							vpnUsername = argValue;
						else if (argName.equalsIgnoreCase("-vp") || argName.equalsIgnoreCase("-vpnpasswd"))
							vpnPassword = argValue;
						else if ((argName.length() > 5 && argName.substring(0, 5).equalsIgnoreCase("-vlc_")) || (argName.length() > 16 && argName.substring(0, 16).equalsIgnoreCase("-vpnLoginCustom_")))
							vpnLoginCustom.put(argName.substring(argName.substring(0, 5).equalsIgnoreCase("-vlc_") ? 5 : 16), argValue);
						else if (argName.equalsIgnoreCase("-cp") || argName.equalsIgnoreCase("-cookiepolicy"))
							setCookiePolicy(argValue);
						else
							argKnown = false;
					}
					else
						argValid = false;
				}
				
				if (argValid)
				{
					if (argKnown)
						logger.log(methodDesc, "Argument:[" + argName + "]" + (argValue != null ? " Value:[" + argValue + "]" : ""));
					else
						logger.warning(methodDesc, "Unrecognised Argument:[" + argName + "]" + (argValue != null ? " Value:[" + argValue + "]" : "") + ". Argument ignored");
				}
				else
					logger.warning(methodDesc, "Argument:[" + argName + "]" + " is the last argument. No value argument follows it. Argument ignored.");
			}
		}
	}
	
	void checkConfiguration(String methodDesc) throws ScapaXenToolUseageException
	{
		//for action least work wins if multiple switches picked up
		if ((action & ACTION_USEAGE) != 0 )
			action = ACTION_USEAGE;
		else if ((action & ACTION_LIST_APPLICATIONS_DESKTOPS) != 0)
			action = ACTION_LIST_APPLICATIONS_DESKTOPS; // or we could allow multiple actions by removing bad combinations action = action ^ ACTION_GET_ICA_FILE;
		else if (((action & ACTION_LOGOFF_SESSIONS) != 0))
		{
			action = ACTION_LOGOFF_SESSIONS;
			useStorefront = true;
			useLegacyWebinterface = false;
			useStorefrontWebApi = true; //we can only do this in web api for now
			useStorefrontServicesApi = false;
		}
		else
			action = ACTION_GET_ICA_FILE;
			
		logger.log(methodDesc, "Function:[" + (action==ACTION_USEAGE?"DisplayUseage":(action==ACTION_LIST_APPLICATIONS_DESKTOPS?"QueryResources":(action==ACTION_LOGOFF_SESSIONS?"LogoffSessions":"GetICAFile"))) + "]");
		
		if (action != ACTION_USEAGE)
		{
			logger.log(methodDesc, "Hostname:[" + hostname + "]");
			logger.log(methodDesc, "Secure:[" + String.valueOf(secure) + "]");

			Enumeration<String> vpnCustomPairNames = vpnLoginCustom.keys();
			Enumeration<String> customPairNames = loginCustom.keys();
			if (vpnUsername != null)
			{
				//There are 3 solutions to wrap ICA sessions into SSL and route them to a single point of access
				//Citrix AccessGateway AG, CitrixSecureGateway CSG, and NetScaler. Only last one is still supported
				logger.log(methodDesc, "Connecting through VPN (NetScaler) using");
				logger.log(methodDesc, "VPN_Username:[" + vpnUsername + "]");
				logger.log(methodDesc, "VPN_Password:[" + vpnPassword + "]");
				int i=0;
				while (vpnCustomPairNames.hasMoreElements())
				{
					String name = vpnCustomPairNames.nextElement();
					logger.log(methodDesc, "VPN_Login_Custom_#" + ++i + " - " + name + ":[" + vpnLoginCustom.get(name) + "]");
				}
				if (username == null)
					logger.log(methodDesc, "and forward to Citrix using method CitrixAGBasic");
				else
					logger.log(methodDesc, "and again to Citrix using method ExplicitForms");
			}
			else if (vpnLoginCustom.size() > 0)
					logger.warning(methodDesc, "Note: VPN support is not activated in " + NAME + " unless the vpn username is set (using -vpnuser|-vu switch).");
			
			if (username != null)
			{
				logger.log(methodDesc, "Explicit Citrix login");
				
				logger.log(methodDesc, "Username:[" + username + "]");

				logger.log(methodDesc, "Password:[" + redact(password) + "]");

				logger.log(methodDesc, "Domain:[" + domain + "]");
				
				int i=0;
				customPairNames = loginCustom.keys();
				while (customPairNames.hasMoreElements())
				{
					String name = customPairNames.nextElement();
					logger.log(methodDesc, "Login_Custom_#" + ++i + " - " + name + ":[" + loginCustom.get(name) + "]");
				}
			}
			else if (loginCustom.size() > 0)
				logger.warning(methodDesc, "Note: Explicit Citrix login is not activated in " + NAME + " unless the username is set (using -u switch).");
			
			if (home != null)
			{
				int trimCount = 0;
				
				if (!(home.startsWith("/") || home.startsWith("\\")))
				{
					home = "/" + home;
					logger.warning(methodDesc, "Added required leading slash to Home path - New Value:[" + home + "]");
				}
				
				while (home.endsWith("/") || home.endsWith("\\"))
				{
					home = home.substring(0, home.length() - 1);
					trimCount++;
				}
				
				if (trimCount > 0)
					logger.warning(methodDesc, "Trimmed" + (trimCount == 1 ? "" : (" " + trimCount)) + " trailing slash" + (trimCount == 1 ? "":"es") + " from Home path - New Value:[" + home + "]");
			}
			
			logger.log(methodDesc, "Home:[" + home + "]");
			if (action == ACTION_GET_ICA_FILE)
			{
				logger.log(methodDesc, "Resource:[" + app + "]");
				logger.log(methodDesc, "Retries:[" + retries + "]");
				if (retries > 0)
					logger.log(methodDesc, "RetryDelay:[" + retryDelay + "]");
				if (hRes > 0)
					logger.log(methodDesc, "DesiredHRes:[" + hRes + "]");
				if (vRes > 0)
					logger.log(methodDesc, "DesiredVRes:[" + vRes + "]");
				logger.log(methodDesc, "ReplaceStdProps:[" + replaceStd + "]");
				logger.log(methodDesc, "ReplaceProps:[" + replace + "]");
				logger.log(methodDesc, "ReplaceSection:[" + replaceSection + "]");
			}
			logger.log(methodDesc, "Connection File:[" + icaFile + "]");
			logger.log(methodDesc, "TryStorefront:[" + String.valueOf(useStorefront) + "]");
			if (useStorefront)
			{
				logger.log(methodDesc,"TryStorefrontWebApi:[" + String.valueOf(useStorefrontWebApi) + "]");
				logger.log(methodDesc,"TryStorefrontServicesApi:[" + String.valueOf(useStorefrontServicesApi) + "]");
			}
			logger.log(methodDesc, "TryCitrixWebInterface:[" + String.valueOf(useLegacyWebinterface) + "]");
			if (useLegacyWebinterface)
			{	
				logger.log(methodDesc, "AutoDetectWebProvider:[" + String.valueOf(autoDetectHTTPServerType) + "] (Citrix Web Interface only)");
				logger.log(methodDesc, "TryNFuseFirst:[" + String.valueOf(autoDetectNFuse) + "] (Citrix Web Interface only)");
				logger.log(methodDesc, "isXenDesktop:[" + String.valueOf(xenDesktop) + "] (Citrix Web Interface only)");
			}
			
			if (hostname == null)
				throw new ScapaXenToolUseageException("Missing required command line arg:[-hostname <MY_CITRIX_SERVER_HOSTNAME>]");

			if (action == ScapaXenTool.ACTION_GET_ICA_FILE)
				if (app == null)
					throw new ScapaXenToolUseageException("Missing required command line arg:[-appfriendlyname <MY_CITRIX_APP_FRIENDLY_NAME>]");
		}
	}
	
	void setResolution(String resolution)
	{
		int splindex = resolution.indexOf('x');
		if (splindex < 0)
			splindex = resolution.indexOf('X');
			
		if (splindex > 0 && splindex < (resolution.length() - 1))
		{
			hRes = Integer.parseInt(resolution.substring(0, splindex).trim());
			vRes = Integer.parseInt(resolution.substring(splindex + 1).trim());
		}
	}
	
	void setCookiePolicy(String policy)
	{
		if (policy.equalsIgnoreCase(CookiePolicy.BEST_MATCH))
			cookiePolicy = CookiePolicy.BEST_MATCH;
		else if (policy.equalsIgnoreCase(CookiePolicy.BROWSER_COMPATIBILITY))
			cookiePolicy = CookiePolicy.BROWSER_COMPATIBILITY;
		else if (policy.equalsIgnoreCase(CookiePolicy.IGNORE_COOKIES))
			cookiePolicy = CookiePolicy.IGNORE_COOKIES;
		else if (policy.equalsIgnoreCase(CookiePolicy.NETSCAPE))
			cookiePolicy = CookiePolicy.NETSCAPE;
		else if (policy.equalsIgnoreCase(CookiePolicy.RFC_2965))
			cookiePolicy = CookiePolicy.RFC_2965;
		else
			cookiePolicy = CookiePolicy.RFC_2109;
	}
	
	String getUseage()
	{
		StringBuffer useage = new StringBuffer();
		
		useage.append(NAME + " retrieves an ICA connection file via either Storefront Web API, Storefront Services API,\nor (legacy) Citrix Web Interface.");
				
		useage.append("\n\nOne of four possible actions are defined through:");
		useage.append("\n-ver (display help); -l (list applications); -logoff (logoff existig sessions); -i or no action specified (get ICA file)");
		
		useage.append("\n\nNote: When using StoreFront Web API, If -vu switch is used, NetScaler will be used for authentication and -u switch ignored.");
		
		useage.append("\n\nCommand line arguments...");
		
		useage.append("\n-h|-hostname XXX    // Xen server host name or IP.");
		useage.append("\n-d|-domain XXX    // Xen server domain name.");
		useage.append("\n-s|-ssl TRUE|FALSE    // Xen server is secure (https) - Default:[TRUE].");		
		useage.append("\n-ho|-home XXX    // Xen home directory - Default:[" + DEFAULT_XEN_APP_HOME + "].");
		useage.append("\n-f|-appfriendlyname XXX    // Xen application/desktop friendly name.");
		useage.append("\n-u|-user XXX    // Xen user name.");
		useage.append("\n-p|-passwd XXX    // Xen user password.");
		useage.append("\n-lc_<NAME> XXX    // additional login parameters sent as <NAME>=XXX where <NAME> is custom string.");
		
		useage.append("\n-sf|-storefront XXX    // Controls/restricts use of specific Citrix interfaces. Valid values are...");
		useage.append("\n    WEB    // Try Storefront Web API only (never try Storefront Services API or Citrix Web Interface).");
		useage.append("\n    SERVICES    // Try Storefront Services API only (never try Storefront Web API or Citrix Web Interface).");
		useage.append("\n    ALL|TRUE|1|<empty-string>    // Try both Storefront APIs only (never try Citrix Web Interface).");
		useage.append("\n    FALSE|0    // Try Citrix Web Interface only (never try Storefront APIs).");
		useage.append("\n    Note1: Omit -sf switch entirely to try all 3 possible Citrix interfaces.");
		useage.append("\n    Note2: If trying both Storefront APIs then if Xen Home Directory ends with 'Web' then Storefront Web API will be tried first.");
		
		useage.append("\n-mr|-maxretries N    // Maximum retries when requesting ICA connection file - Default:[" + DEFAULT_MAX_RETRIES + "].");
		useage.append("\n-rd|-retrydelay N    // Delay between retries, in milliseconds - Default:[" + DEFAULT_RETRY_DELAY + "] (Citrix Web Interface only).");
		useage.append("\n-r|-screenresolution NxN    // Desired screen resolution - Default:[" + DEFAULT_SCREEN_RESOLUTION + "].");
		
		useage.append("\n-vu|-vpnuser XXX    // VPN user name (NetScaler login).");
		useage.append("\n-vp|-vpnpasswd XXX    // VPN user password (NetScaler login).");
		useage.append("\n-vlc_<NAME> XXX    // VPN additional login parameters sent as <NAME>=XXX where <NAME> is custom string (NetScaler login).");

		useage.append("\n-xd|-xendesktop    // Xen server type is XenDesktop - Default:[XenApp] (Citrix Web Interface only).");
		useage.append("\n-wi|-webinterface IIS|APACHE    // Force web server type (IIS or Apache), i.e. don't auto-detect it (Citrix Web Interface only).");
		useage.append("\n-nfuse    // Optimize auto-detection for NFuse servers. (Citrix Web Interface only).");
		useage.append("\n-cp|-cookiepolicy    // best-match, compatibility, ignoreCookies, netscape, rfc2965, or rfc2109 (default).");

		useage.append("\n-i|-icafile XXX    // Local ICA connection file to create - Default:[./launch.ica].");
		useage.append("\n-repstd|-replacestd TRUE|FALSE    // Whether or not to replace certain, 'standard' properties in ICA file - Default:[TRUE].");
		useage.append("\n-rep|-replace XXX    // List of connection properties (e.g. 'name1=value1;name2=value2') to replace in ICA file.");
		useage.append("\n-repsection|-replacesection XXX    // Entire properties section to replace in ICA file.");
		
		useage.append("\n-log|-loglevel N    // Logging level - 0=error, 1=warning, 2=info, 3=verbose, 4=debug - Default:[1].");
		useage.append("\n-v|-verbose    // Log to stdout - Default:[Log only to '%allusersprofile%/Scapa/Logs/ScapaXenTool_<datetime>.log']");
		
		useage.append("\n-l|-list    // Alternate function - Retrieve a list of Xen Applications and Desktops and write it to stdout.");
		useage.append("\n-ver|-version|-help    // Alternate function - Display this useage dialog. This switch is inferred if args list is empty.");
		
		return useage.toString();
	}
}
