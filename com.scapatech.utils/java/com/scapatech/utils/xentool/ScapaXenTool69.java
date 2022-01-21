package com.scapatech.utils.xentool;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.io.StringReader;
import java.io.Writer;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLException;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import org.apache.http.Header;
import org.apache.http.HeaderIterator;
import org.apache.http.HttpEntity;
import org.apache.http.HttpMessage;
import org.apache.http.HttpResponse;
import org.apache.http.client.CookieStore;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.client.protocol.ClientContext;
import org.apache.http.conn.ClientConnectionManager;
import org.apache.http.conn.scheme.Scheme;
import org.apache.http.conn.ssl.SSLSocketFactory;
import org.apache.http.conn.ssl.X509HostnameVerifier;
import org.apache.http.cookie.Cookie;
import org.apache.http.impl.client.BasicCookieStore;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.impl.cookie.BasicClientCookie;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.protocol.BasicHttpContext;
import org.apache.http.protocol.HTTP;
import org.apache.http.protocol.HttpContext;

import com.scapatech.utils.apps.ScapaAppException;
import com.scapatech.utils.apps.license.ScapaAppLicense;

public final class ScapaXenTool69 {

	
	private static final int ACTION_GET_ICA_FILE = 1;

	private static final int ACTION_LIST_APPLICATIONS_DESKTOPS = 2;

	private static final String ERROR_INVALID_ICA_MSG = "Invalid ICA file";
	
	private static final String ERROR_LAUNCHER_MSG = "Error finding URL for launch";
	
	private static final String ERROR_LAUNCHER2_MSG = "Error finding URL for appembed launch";
	
	private static final int ERROR_NO_SESSION_TOKEN_FOUND = 101;

	private static final int ERROR_LOGIN = 102;

	private static final int ERROR_LAUNCH_ICA = 103;

	private static final int ERROR_LIST_APPLICATIONS_DESKTOPS = 104;

	private static final int ERROR_LAUNCHER = 105;
	
	private static final int ERROR_LAUNCHER2 = 106;
	
	private static final int ERROR_VPN_LOGIN = 107;
	
	public static String USAGE = null;

	public static final boolean DEFAULT_USE_SSL = true;
	
	public static final boolean IS_XEN_DESKTOP = false;

	public static final String DEFAULT_ICA_FILE = "launch.ica";

	public static final String DEFAULT_SCREEN_RESOLUTION = "1280x800";

	public static final int DEFAULT_MAX_RETRIES = 0;
	
	public static final int DEFAULT_RETRY_DELAY = 0;
	
	public static final String DEFAULT_XEN_APP_HOME = "/Citrix/XenApp";
	
	public static final String DEFAULT_WI = ScapaXenTool69.WI_APACHE;
	
	public static final String WI_APACHE = "Apache";
	
	public static final String WI_IIS = "IIS";
	
	private ScapaAppLicense L = null;
	
	private static String README = "README.txt";
	
	private static String XEN_TOOL_EULA = "license/Scapa Software License Agreement.txt";
	
	static{
		try{
			String path = ScapaXenTool69.class.getProtectionDomain().getCodeSource().getLocation().getPath();
			String decodedPath = URLDecoder.decode(path, "UTF-8");
			decodedPath = decodedPath.substring(0, decodedPath.lastIndexOf("/lib/")+1);
			README = decodedPath + README;
			XEN_TOOL_EULA = decodedPath + XEN_TOOL_EULA; 
		}catch(Throwable t){
		}
	}
	
	private synchronized final void pl()throws ScapaAppException{
		if(L == null){
			L = new ScapaAppLicense(ScapaAppLicense.SCAPA_XEN_TOOL, XEN_TOOL_EULA);
		}
		
		L.pl();
	}
	
	private synchronized final void cl()throws ScapaAppException{
		if(L == null){
			L = new ScapaAppLicense(ScapaAppLicense.SCAPA_XEN_TOOL, XEN_TOOL_EULA);
		}
		
		L.cl();
	}
	
	public ScapaXenTool69()throws Exception{
		cl();
	}
	
	public static final void main(String[] args) {	
		try {			
			ScapaXenTool69 tool = new ScapaXenTool69();
			tool.cl();
			
			boolean verbose = false;
			String hostname = null;
			String user = null;
			String passwd = null;
			String domain = null;
			boolean useSSL = ScapaXenTool69.DEFAULT_USE_SSL;
			boolean useJSP = false;
			String citrixAppFriendlyName = null;
			String icaFile = ScapaXenTool69.DEFAULT_ICA_FILE;
			String res = ScapaXenTool69.DEFAULT_SCREEN_RESOLUTION;
			int action = ScapaXenTool69.ACTION_GET_ICA_FILE;
			int retries = ScapaXenTool69.DEFAULT_MAX_RETRIES;
			int delay = ScapaXenTool69.DEFAULT_RETRY_DELAY;
			String replace = null;
			String home = ScapaXenTool69.DEFAULT_XEN_APP_HOME;
			boolean xenDesktop = false;
			String vpnUser = null;
			String vpnPasswd = null;
			boolean nfuse = false;
			boolean storefront = false;
			String userid  = null;
			String loggingDir = null;
			int runNumber = -1;
			String replaceSection = null;
			
			boolean autoDetectHTTPServerType = true;
			boolean autoDetectNFuse = true;
			boolean autoDetectStorefront = true;
			
			try {				
				if(args.length == 0){
					throw new Exception();
				}
				
				for (int a = 0; a < args.length; a++) {
					
					if (args[a].equalsIgnoreCase("-ver") || args[a].equalsIgnoreCase("-version")) {
						String usage = tool.setUsage();
						BufferedReader reader = new BufferedReader(new StringReader(usage));
						tool.echo("\r\n"+reader.readLine());
						reader.close();
						return;
					}
					else if (args[a].equalsIgnoreCase("-runnumber")) {
						a++;
						runNumber = Integer.parseInt(args[a]);
					}
					else			if (args[a].equalsIgnoreCase("-userid")) {
						a++;
						userid = args[a];
					}
					else if (args[a].equalsIgnoreCase("-loggingdir")) {
						a++;
						loggingDir = args[a];
					}
					else	if (args[a].equalsIgnoreCase("-h") || args[a].equalsIgnoreCase("-hostname")) {
						a++;
						hostname = args[a];
					} else if (args[a].equalsIgnoreCase("-u") || args[a].equalsIgnoreCase("-user")) {
						a++;
						user = args[a];
					} else if (args[a].equalsIgnoreCase("-p")
							|| args[a].equalsIgnoreCase("-passwd")) {
						a++;
						passwd = args[a];
					} else if (args[a].equalsIgnoreCase("-d")
							|| args[a].equalsIgnoreCase("-domain")) {
						a++;
						domain = args[a];
					} else if (args[a].equalsIgnoreCase("-s") || args[a].equalsIgnoreCase("-ssl")) {
						a++;
						useSSL = Boolean.parseBoolean(args[a]);
					}else if (args[a].equalsIgnoreCase("-wi")
							|| args[a].equalsIgnoreCase("-webinterface")) {
						a++;
						useJSP = args[a].equalsIgnoreCase(ScapaXenTool69.WI_APACHE);
						autoDetectHTTPServerType = false;
					}else if (args[a].equalsIgnoreCase("-v") || args[a].equalsIgnoreCase("-verbose")) {
						verbose = true;
					}else if (args[a].equalsIgnoreCase("-mr")
							|| args[a].equalsIgnoreCase("-maxretries")) {
						a++;
						retries = Integer.parseInt(args[a]);
					}else if (args[a].equalsIgnoreCase("-rd")
							|| args[a].equalsIgnoreCase("-retrydelay")) {
						a++;
						delay = Integer.parseInt(args[a]);
					}else if (args[a].equalsIgnoreCase("-rep")
							|| args[a].equalsIgnoreCase("-replace")) {
						a++;
						replace = args[a];
					}else if (args[a].equalsIgnoreCase("-repsection")
							|| args[a].equalsIgnoreCase("-replacesection")) {
						a++;
						replaceSection = args[a];
					}else if (args[a].equalsIgnoreCase("-ho")
							|| args[a].equalsIgnoreCase("-home")) {
						a++;
						home = args[a];
					}else if (args[a].equalsIgnoreCase("-xd") || args[a].equalsIgnoreCase("-xendesktop")) {
						xenDesktop = true;
					} else if (args[a].equalsIgnoreCase("-f")
							|| args[a].equalsIgnoreCase("-appfriendlyname")) {
						a++;
						citrixAppFriendlyName = args[a];
					} else if (args[a].equalsIgnoreCase("-i")
							|| args[a].equalsIgnoreCase("-icafile")) {
						a++;
						icaFile = args[a];
					} else if (args[a].equalsIgnoreCase("-r")
							|| args[a].equalsIgnoreCase("-screenresolution")) {
						a++;
						res = args[a];
					} else if (args[a].equalsIgnoreCase("-l") || args[a].equalsIgnoreCase("-list")) {
						action = ScapaXenTool69.ACTION_LIST_APPLICATIONS_DESKTOPS;
					} else if (args[a].equalsIgnoreCase("-vu") || args[a].equalsIgnoreCase("-vpnuser")) {
						a++;
						vpnUser = args[a];
					} else if (args[a].equalsIgnoreCase("-vp")
							|| args[a].equalsIgnoreCase("-vpnpasswd")) {
						a++;
						vpnPasswd = args[a];
					}else if (args[a].equalsIgnoreCase("-nfuse")) {
						nfuse = true;
						autoDetectNFuse = false;
					}else if (args[a].equalsIgnoreCase("-storefront")) {
						storefront = true;
						autoDetectStorefront = false;
					}
				}
				try{
					if(autoDetectHTTPServerType || autoDetectNFuse || autoDetectStorefront){
						DefaultHttpClient httpClient = new DefaultHttpClient();
						httpClient = tool.wrapClient(httpClient);
						String url1 = "http" + (useSSL ? "s" : "") + "://" + hostname + home;
						
						if(verbose){ tool.echo("HTTP REQUEST:\n"+url1);}
						
						HttpResponse resp1 = tool.doHTTPGET(new BasicHttpContext(), httpClient, url1, null, verbose);
						String respStr1 = tool.getHTTPReponseAsString(resp1);
						
						if(verbose){tool.echo("HTTP Response Headers: \n"+tool.getHTTPHeadersAsString(resp1));}
						if(verbose){tool.echo("HTTP RESPONSE:\n"+respStr1);}
						
						if(autoDetectHTTPServerType){
							Pattern p1 = Pattern.compile("Server: Microsoft-IIS", Pattern.CASE_INSENSITIVE);
							Matcher m1 = p1.matcher(respStr1);
							
							Pattern p2 = Pattern.compile("\\.aspx?", Pattern.CASE_INSENSITIVE);
							Matcher m2 = p2.matcher(respStr1);
							
							if(m1.find() || m2.find()){
								useJSP = false;
							}else{
								useJSP = true;
							}
						}
						
						if(autoDetectNFuse){
							Pattern p1 = Pattern.compile("NFuse_");
							Matcher m1 = p1.matcher(respStr1);
							
							if(m1.find()){
								nfuse = true;
							}else{
								nfuse = false;
							}
						}
						
						if(autoDetectStorefront){
							String url2 = url1 + "/Home/Configuration";
							
							ArrayList nvps = new ArrayList();
							
							if(verbose){ tool.echo("HTTP REQUEST:\n"+url2+ "\nBody Params: "+nvps.toString());}
							
							HashMap mappy = new HashMap();
							mappy.put("Origin", url1);
							mappy.put("X-Requested-With", "XMLHttpRequest");
							mappy.put("X-Citrix-IsUsingHTTPS", useSSL ? "Yes" : "No");
							
							HttpResponse resp2 = tool.doHTTPPOST(new BasicHttpContext(), httpClient, url2, nvps, url1, verbose, mappy);
							String respStr2 = tool.getHTTPReponseAsString(resp2);
							
							if(verbose){tool.echo("HTTP Response Headers: \n"+tool.getHTTPHeadersAsString(resp2));}
							if(verbose){tool.echo("HTTP RESPONSE:\n"+respStr2);}
							
							Header[] headers = resp2.getAllHeaders();
							
							for(int a=0; a<headers.length; a++){
								if(headers[a].getName().equals("X-Citrix-Application") && headers[a].getValue().equals("Receiver for Web")){
									storefront = true;
									break;
								}
								
								storefront = false;
							}
						}
					}
				}catch(Exception err){				
				}
			} catch (Exception ex) {
				tool.printUsage();
				return;
			}

			tool.echo(tool.go(hostname, user, passwd, domain, useSSL,
					 citrixAppFriendlyName, icaFile, res, action, verbose, retries, delay, replace, home, vpnUser, vpnPasswd, useJSP, xenDesktop,nfuse,userid,loggingDir,runNumber,replaceSection,storefront));
		} catch (Throwable thr) {
			System.err.println("Error running " + ScapaXenTool69.class.getSimpleName());
		}
	}

	private final synchronized String setUsage()throws Exception {
		cl();
		
		String readmeString = "";
		
		if(USAGE == null){
			InputStream input = new BufferedInputStream(new FileInputStream(README));
			int x = -1;
			StringBuilder readme = new StringBuilder();
			
			while((x = input.read()) != -1){
				readme.append((char)x);
			}
			
			input.close();
			readmeString = readme.toString();
			USAGE = readmeString;
		}else{
			readmeString = USAGE;
		}
		
		return(readmeString);
	}
	
	private final synchronized void printUsage()throws Exception {
		cl();
		pl();
		
		if(USAGE == null){
			setUsage();
		}
		
		echo("\n\n"+USAGE+"\n\n");
	}

	public final void echo(String arg0)throws Exception {
		cl();
		System.out.println(arg0+"\n");
	};
	
	private static final Cookie getCookie(CookieStore cookieStore, String name){
		List allCookies = cookieStore.getCookies();
		for(int a=0; a<allCookies.size(); a++){
			Cookie c = (Cookie)allCookies.get(a);
						
			if(c.getName().equals(name)){
				return c;
			}
		}
		
		return null;
	}
	
	private final synchronized void log(String dir, String userid, int attempt, int runNo, String result, boolean isError)throws Exception{
		cl();
		try{
				
				if(dir == null) return;
			
				if(userid == null) userid = String.valueOf(new Random(System.currentTimeMillis()).nextLong());
				if(runNo == -1) runNo = 1;
			
				File f = new File(dir+File.separator+userid+File.separator+runNo);
				
				if(!f.exists()) f.mkdirs();
				
				File outFile = new File(f, "run_attempt_"+attempt+"_"+(isError?"error":"success")+".html");
				
				Writer out = new OutputStreamWriter(new FileOutputStream(outFile), "UTF8");
				out.write(result);
				out.close();
			
		}catch(Exception e){
			e.printStackTrace();
		}
	}
	
	public final String go(String hostname, String user,
			String passwd, String domain, boolean useSSL,
			String citrixAppFriendlyName, String icaFile, String res, int action,
			boolean verbose, int retries, int delay, String replace, String home, String vpnUser, String vpnPasswd, boolean useJSP, boolean xenDesktop, boolean nfuse,String userid,String loggingDir, int runNumber,
			String replaceSection,
			boolean storefront)
			throws Exception {
		cl();
		DefaultHttpClient httpClient = null;
		String sessionToken = null;
		String rtn = null;
		boolean error = false;
		
		int attemptNo = 1;
		
		try {
			if(verbose){
				echo("ScapaXenTool.go():\n"
						+"hostname="+hostname+"\n"
						+"user="+user+"\n"
						+"passwd="+passwd+"\n"
						+"domain="+domain+"\n"
						+"useSSL="+useSSL+"\n"
						+"citrixAppFriendlyName="+citrixAppFriendlyName+"\n"
						+"icaFile="+icaFile+"\n"
						+"res="+res+"\n"
						+"action="+action+"\n"
						+"verbose="+verbose+"\n"
						+"retries="+retries+"\n"
						+"delay="+delay+"\n"
						+"replace="+replace+"\n"
						+"home="+home+"\n"
						+"vpnUser="+vpnUser+"\n"
						+"vpnPasswd="+vpnPasswd+"\n"
						+"useJSP="+useJSP+"\n"
						+"xenDesktop="+xenDesktop+"\n"
						+"nfuse="+nfuse+"\n"
				+"userid="+userid+"\n"
				+"runNumber="+runNumber+"\n"
				+"loggingDir="+loggingDir+"\n"
				+"replaceSection="+replaceSection+"\n"
				+"storefront="+storefront+"\n"
				);
			}
			
			httpClient = new DefaultHttpClient();

			httpClient = wrapClient(httpClient);
			
			String url1 = "http" + (useSSL ? "s" : "") + "://" + hostname;

			Pattern p2 = Pattern.compile("[^\\.]+(\\..*)");
			Matcher m2 = p2.matcher(hostname);
			
			String cookieDomain = hostname;
			
			if(m2.find()){
				cookieDomain = m2.group(1);
			}
			
			CookieStore cookieStore = new BasicCookieStore();		
			httpClient.setCookieStore(cookieStore);

			HttpContext localContext = new BasicHttpContext();
			localContext.setAttribute(ClientContext.COOKIE_STORE, cookieStore);

			
			if(storefront){
				try{
					//
					// Request 1
					//
					/*
					String requestURL = url1+home;
					
					if(verbose){ echo("HTTP REQUEST:\n"+requestURL);}
					
					HttpResponse respA1 = doHTTPGET(localContext, httpClient, requestURL, null, verbose);
					String respStrA1 = getHTTPReponseAsString(respA1);
					rtn = respStrA1;
					
					if(verbose){echo("HTTP Response Headers: \n"+getHTTPHeadersAsString(respA1));}
					if(verbose){ echo("HTTP RESPONSE:\n"+respStrA1);}
					*/
					
					//
					// Request 2
					//
					String requestURL = url1+home+"/Home/Configuration";
					
					List nvps = new ArrayList();
					
					HashMap mappy = new HashMap();
					mappy.put("Origin", url1);
					mappy.put("X-Requested-With", "XMLHttpRequest");
					mappy.put("X-Citrix-IsUsingHTTPS", useSSL ? "Yes" : "No");	
					
					//mappy.put("Accept", "application/json, text/javascript, */*; q=0.01");
					//mappy.put("Accept-Charset", "ISO-8859-1,utf-8;q=0.7,*;q=0.3");
					//mappy.put("Accept-Language", "en-US,en;q=0.8");
					//mappy.put("Accept-Encoding", "gzip,deflate,sdch");
					//mappy.put("Cache-Control", "no-cache");
					//mappy.put("Host", hostname);
					
					if(verbose){ echo("HTTP REQUEST:\n"+requestURL+ "\nBody Params: "+nvps.toString());}
					
					HttpResponse respA1 = doHTTPPOST(localContext, httpClient, requestURL, nvps, url1+home, verbose, mappy);
					String respStrA1 = getHTTPReponseAsString(respA1);
					rtn = respStrA1;
					
					if(verbose){echo("HTTP Response Headers: \n"+getHTTPHeadersAsString(respA1));}
					if(verbose){ echo("HTTP RESPONSE:\n"+respStrA1);}
					
					//
					// Request 3
					//
					requestURL = url1+home+"/Resources/List";			
					
					BasicClientCookie cookie = new BasicClientCookie("CtxsPluginAssistantState", "Done");
					cookie.setDomain(cookieDomain);
					cookie.setPath("/");
					cookieStore.addCookie(cookie);
					
					Cookie c = getCookie(cookieStore, "CsrfToken");

					mappy.put("Csrf-Token", c.getValue());	
					
					nvps.add(new BasicNameValuePair("format", "json"));
					nvps.add(new BasicNameValuePair("resourceDetails", "*"));
					nvps.add(new BasicNameValuePair("resourceTypes", "application%2Cdocument%2Cdesktop"));
					
					if(verbose){ echo("HTTP REQUEST:\n"+requestURL+ "\nBody Params: "+nvps.toString());}
					
					respA1 = doHTTPPOST(localContext, httpClient, requestURL, nvps, url1+home, verbose, mappy);
					respStrA1 = getHTTPReponseAsString(respA1);
					rtn = respStrA1;
					
					if(verbose){echo("HTTP Response Headers: \n"+getHTTPHeadersAsString(respA1));}
					if(verbose){ echo("HTTP RESPONSE:\n"+respStrA1);}
					
					//
					// Request 4
					//
					requestURL = url1+home+"/Authentication/Login";			
					
					nvps = new ArrayList();
					
					if(verbose){ echo("HTTP REQUEST:\n"+requestURL+ "\nBody Params: "+nvps.toString());}
					
					respA1 = doHTTPPOST(localContext, httpClient, requestURL, nvps, url1+home, verbose, mappy);
					respStrA1 = getHTTPReponseAsString(respA1);
					rtn = respStrA1;
					
					if(verbose){echo("HTTP Response Headers: \n"+getHTTPHeadersAsString(respA1));}
					if(verbose){ echo("HTTP RESPONSE:\n"+respStrA1);}
					
					//
					// Request 5
					//
					requestURL = url1+home+"/Authentication/LoginAttempt";			
					
					nvps = new ArrayList();
					nvps.add(new BasicNameValuePair("username", ((domain != null && domain.length() > 0) ? domain+"\\" : "")+user));
					nvps.add(new BasicNameValuePair("password", passwd));
					
					//nvps.add(new BasicNameValuePair("buttonLabel", "Log On"));
					//nvps.add(new BasicNameValuePair("stateContext", ""));
							
					
					if(verbose){ echo("HTTP REQUEST:\n"+requestURL+ "\nBody Params: "+nvps.toString());}
					
					respA1 = doHTTPPOST(localContext, httpClient, requestURL, nvps, url1+home, verbose, mappy);
					respStrA1 = getHTTPReponseAsString(respA1);
					rtn = respStrA1;
					
					if(verbose){echo("HTTP Response Headers: \n"+getHTTPHeadersAsString(respA1));}
					if(verbose){ echo("HTTP RESPONSE:\n"+respStrA1);}
					
					//
					// Request 6
					//
					requestURL = url1+home+"/Resources/List";			
					
					nvps = new ArrayList();
					
					cookie = new BasicClientCookie("AGSSOHasOccurred", "");
					cookie.setDomain(cookieDomain);
					cookie.setPath("/");
					cookieStore.addCookie(cookie);
					
					if(verbose){ echo("HTTP REQUEST:\n"+requestURL+ "\nBody Params: "+nvps.toString());}
					
					respA1 = doHTTPPOST(localContext, httpClient, requestURL, nvps, url1+home, verbose, mappy);
					respStrA1 = getHTTPReponseAsString(respA1);
					rtn = respStrA1;
					String appList = rtn;
					
					if(verbose){echo("HTTP Response Headers: \n"+getHTTPHeadersAsString(respA1));}
					if(verbose){ echo("HTTP RESPONSE:\n"+respStrA1);}
					
					//
					// Request 7
					//
					/*requestURL = url1+home+"/Sessions/ListAvailable";			
					
					nvps = new ArrayList();
					
					if(verbose){ echo("HTTP REQUEST:\n"+requestURL+ "\nBody Params: "+nvps.toString());}
					
					respA1 = doHTTPPOST(localContext, httpClient, requestURL, nvps, url1+home, verbose, mappy);
					respStrA1 = getHTTPReponseAsString(respA1);
					rtn = respStrA1;
					
					if(verbose){echo("HTTP Response Headers: \n"+getHTTPHeadersAsString(respA1));}
					if(verbose){ echo("HTTP RESPONSE:\n"+respStrA1);}
					
					//
					// Request 8
					//
					requestURL = url1+home+"/Authentication/GetUserName";			
					
					nvps = new ArrayList();
					
					if(verbose){ echo("HTTP REQUEST:\n"+requestURL+ "\nBody Params: "+nvps.toString());}
					
					respA1 = doHTTPPOST(localContext, httpClient, requestURL, nvps, url1+home, verbose, mappy);
					respStrA1 = getHTTPReponseAsString(respA1);
					rtn = respStrA1;
					
					if(verbose){echo("HTTP Response Headers: \n"+getHTTPHeadersAsString(respA1));}
					if(verbose){ echo("HTTP RESPONSE:\n"+respStrA1);}*/
					
					switch (action) {
						case ScapaXenTool69.ACTION_LIST_APPLICATIONS_DESKTOPS: {
							Pattern pattern1 = Pattern.compile("\"launchurl\":\"[^\"]+\",\"name\":\"([^\"]+)\"");
							Matcher match1 = pattern1.matcher(appList);
							
							echo("Listing all Applications / Desktops...");
							
							while(match1.find()){
									echo(match1.group(1));
							}
							
							rtn = "";
							break;
						}
					
						default:
						case ScapaXenTool69.ACTION_GET_ICA_FILE: {
							//
							// Request 9
							//		
							Pattern p1 = Pattern.compile("\"launchurl\":\"([^\"]+)\",\"name\":\""+citrixAppFriendlyName+"\"");
							Matcher m1 = p1.matcher(appList);
							
							if(!m1.find()){
								throw new Exception("Unable to find "+citrixAppFriendlyName);
							}
							
							String launchID = m1.group(1).replace("\\","");
							
							requestURL = url1+home+"/"+launchID;
							
							nvps = new ArrayList();
							
							if(verbose){ echo("HTTP REQUEST:\n"+requestURL+ "\nBody Params: "+nvps.toString());}
							
							respA1 = doHTTPPOST(localContext, httpClient, requestURL, nvps, url1+home, verbose, mappy);
							respStrA1 = getHTTPReponseAsString(respA1);
							rtn = respStrA1;
							
							if(verbose){echo("HTTP Response Headers: \n"+getHTTPHeadersAsString(respA1));}
							if(verbose){ echo("HTTP RESPONSE:\n"+respStrA1);}
							
							if(replace != null && replace.length()>0){
								rtn = icaReplace(rtn, replace, replaceSection);
							}
							
							break;
						}
					}
				}catch(Exception ex){
					if(verbose){ ex.printStackTrace();}
					error = true;
					throw new ScapaAppException(ex.getMessage());
				}
			}else{
				BasicClientCookie cookie = new BasicClientCookie("WIClientInfo",
						"Cookies_On#true~icaScreenResolution#" + res
								+ "~clientConnSecure#"
								+ (useSSL ? "true" : "false"));
				cookie.setDomain(cookieDomain);
				cookie.setPath("/");
				cookieStore.addCookie(cookie);
				
			List nvps = new ArrayList();
			if(user != null && passwd != null && domain != null) nvps.add(new BasicNameValuePair("LoginType", "Explicit"));
			if(user != null) nvps.add(new BasicNameValuePair("user", user));
			if(passwd != null) nvps.add(new BasicNameValuePair("password", passwd));
			if(domain != null) nvps.add(new BasicNameValuePair("domain", domain));

			String prefix = nfuse?"NFuse":"CTX";
			
			if(vpnUser != null){
				try{
					
				List vpn_nvps = new ArrayList();
				vpn_nvps.add(new BasicNameValuePair("login", vpnUser));
				vpn_nvps.add(new BasicNameValuePair("passwd", vpnPasswd));
				
				if(verbose){
					echo("HTTP REQUEST:\n"+url1
							+ "/cgi/login\nBody Params: "+vpn_nvps.toString());
				}
				
				HttpResponse respA1 = doHTTPPOST(localContext, httpClient, url1
						+ "/cgi/login", vpn_nvps, url1+"/vpn/index.html",verbose);
				String respStrA1 = getHTTPReponseAsString(respA1);
				rtn = respStrA1;
				
				if(verbose){echo("HTTP Response Headers: \n"+getHTTPHeadersAsString(respA1));}
				
				if(verbose){
					echo("HTTP RESPONSE:\n"+respStrA1);
				}
				
				if(verbose){
					echo("HTTP REQUEST:\n"+url1
							+"/cgi/setclient?wica");
				}
				
				HttpResponse respA2 = doHTTPGET(localContext, httpClient, url1
						+"/cgi/setclient?wica", url1+"/vpn/index.html", verbose);
				String respStrA2 = getHTTPReponseAsString(respA2);
				rtn = respStrA2;
				
				if(verbose){echo("HTTP Response Headers: \n"+getHTTPHeadersAsString(respA2));}
				
				if(verbose){
					echo("HTTP RESPONSE:\n"+respStrA2);
				}
				
				}catch (Exception ex) {
					error = true;
					throw new ScapaAppException(ex.getMessage(),
							ScapaXenTool69.ERROR_VPN_LOGIN);
				}
			}
			
			
			if(user != null && passwd != null && domain != null){
			try {
				if(verbose){
					echo("HTTP REQUEST:\n"+url1
							+ home+"/auth/login"+(useJSP ? ".jsp" : ".aspx")+"\nBody Params: "+nvps.toString());
				}
				
				HttpResponse resp2 = doHTTPPOST(localContext, httpClient, url1
						+ home+"/auth/login"+(useJSP ? ".jsp" : ".aspx"), nvps, null,verbose);
				String respStr2 = getHTTPReponseAsString(resp2);
				rtn = respStr2;
				
				if(verbose){echo("HTTP Response Headers: \n"+getHTTPHeadersAsString(resp2));}
				
				if(verbose){
					echo("HTTP RESPONSE:\n"+respStr2);
				}
			} catch (Exception ex) {
				error = true;
				throw new ScapaAppException(ex.getMessage(),
						ScapaXenTool69.ERROR_LOGIN);
			}
			}else{
				try {
					if(verbose){
						echo("HTTP REQUEST:\n"+url1
								+ home+"/auth/login"+(useJSP ? ".jsp" : ".aspx"));
					}
					
					HttpResponse resp2 = doHTTPGET(localContext, httpClient, url1
						+ home+"/auth/login"+(useJSP ? ".jsp" : ".aspx"), null, verbose);
					String respStr2 = getHTTPReponseAsString(resp2);
					rtn = respStr2;
					
					if(verbose){echo("HTTP Response Headers: \n"+getHTTPHeadersAsString(resp2));}
					
					if(verbose){
						echo("HTTP RESPONSE:\n"+respStr2);
					}
				} catch (Exception ex) {
					error = true;
					throw new ScapaAppException(ex.getMessage(),
							ScapaXenTool69.ERROR_LOGIN);
				}
			}
			
			try {
				if(verbose){
					echo("HTTP REQUEST:\n"+url1
							+ home+"/auth/silentDetection"+(useJSP ? ".jsp" : ".aspx"));
				}
				
				HttpResponse resp1 = doHTTPGET(localContext, httpClient, url1
						+ home+"/auth/silentDetection"+(useJSP ? ".jsp" : ".aspx"), null, verbose);
				String respStr1 = getHTTPReponseAsString(resp1);
				rtn = respStr1;
				
				if(verbose){echo("HTTP Response Headers: \n"+getHTTPHeadersAsString(resp1));}
				
				if(verbose){
					echo("HTTP RESPONSE:\n"+respStr1);
				}
				
				Pattern p1 = Pattern
						.compile("name=\"(SESSION_TOKEN|SessionToken)\"\\svalue=\"([^\"]+)\"");
				Matcher m1 = p1.matcher(respStr1);
				
				if(m1.find()){	
					sessionToken = m1.group(2);
				}else{
					if(verbose){
						echo("HTTP REQUEST:\n"+url1
								+ home+"/auth/clientDetectionPreInputs"+(useJSP ? ".jsp" : ".aspx"));
					}
					
					HttpResponse resp1b = doHTTPGET(localContext, httpClient, url1
							+ home+"/auth/clientDetectionPreInputs"+(useJSP ? ".jsp" : ".aspx"), null, verbose);
					String respStr1b = getHTTPReponseAsString(resp1b);
					rtn = respStr1b;
					
					if(verbose){echo("HTTP Response Headers: \n"+getHTTPHeadersAsString(resp1b));}
					
					if(verbose){
						echo("HTTP RESPONSE:\n"+respStr1b);
					}
					
					Pattern p1b = Pattern
							.compile("name=\"(SESSION_TOKEN|SessionToken)\"\\svalue=\"([^\"]+)\"");
					Matcher m1b = p1b.matcher(respStr1b);
					m1b.find();
					sessionToken = m1b.group(2);
				}
				
				nvps.add(new BasicNameValuePair("SESSION_TOKEN", sessionToken));
			} catch (Exception ex) {
				error = true;
				throw new ScapaAppException(ex.getMessage(),
						ScapaXenTool69.ERROR_NO_SESSION_TOKEN_FOUND);
			}
			
			switch (action) {
			case ScapaXenTool69.ACTION_LIST_APPLICATIONS_DESKTOPS: {
				try {
					ArrayList appNames = new ArrayList();
					
			
						if(verbose){
							echo("HTTP REQUEST:\n"+url1
									+ home+"/site/default"+(useJSP ? ".jsp" : ".aspx")+"?"+prefix+"_CurrentTab=Applications&"+prefix+"_CurrentViewStyle=Icons");
						}
						
						HttpResponse resp3 = doHTTPGET(
								localContext,
								httpClient,
								url1
										+ home+"/site/default"+(useJSP ? ".jsp" : ".aspx")+"?"+prefix+"_CurrentTab=Applications&"+prefix+"_CurrentViewStyle=Icons",null,verbose);
						
						String respStr3 = getHTTPReponseAsString(resp3);
						rtn = respStr3;
						
						if(verbose){echo("HTTP Response Headers: \n"+getHTTPHeadersAsString(resp3));}
						
						if(verbose){
							echo("HTTP RESPONSE:\n"+respStr3);
						}
						
						appNames = parseNames(respStr3,prefix);					

					if(verbose){
						echo("HTTP REQUEST:\n"+url1
								+ home+"/site/default"+(useJSP ? ".jsp" : ".aspx")+(xenDesktop ? "" : "?"+prefix+"_CurrentTab=Desktops"));
					}
					
					HttpResponse resp4 = doHTTPGET(
							localContext,
							httpClient,
							url1
									+ home+"/site/default"+(useJSP ? ".jsp" : ".aspx")+(xenDesktop ? "" : "?"+prefix+"_CurrentTab=Desktops"),null,verbose);
					
					String respStr4 = getHTTPReponseAsString(resp4);
					rtn = respStr4;
					
					if(verbose){echo("HTTP Response Headers: \n"+getHTTPHeadersAsString(resp4));}
					
					if(verbose){
						echo("HTTP RESPONSE:\n"+respStr4);
					}
					
					ArrayList desktopNames = parseNames(respStr4,prefix);

					rtn = "APPLICATIONS\n" + appNames.toString()
							+ "\n\nDESKTOPS\n" + desktopNames.toString();
				} catch (Exception ex) {
					error = true;
					throw new ScapaAppException(ex.getMessage(),
							ScapaXenTool69.ERROR_LIST_APPLICATIONS_DESKTOPS);
				}
				break;
			}

			case ScapaXenTool69.ACTION_GET_ICA_FILE:
			default: {
				try {
					String ica = null;
					
					for(int a=0;a<=retries;a++){
						try{
							attemptNo = a+1;
							
							if(attemptNo > 1){
								log(loggingDir, userid, attemptNo, runNumber,rtn, error);
							}
							
							error = false;
							rtn = null;
							ica = null;
							
							HashMap names = getXenNames(httpClient,localContext,url1
												+ home+"/site/default"+(useJSP ? ".jsp" : ".aspx")+(xenDesktop?"":"?"+prefix+"_CurrentTab=Applications&"+prefix+"_CurrentViewStyle=Icons")
												,citrixAppFriendlyName,verbose,home,url1,useJSP,prefix);
							
							if(names.get("longAppName") == null || names.get("shortAppName") == null){
								names = getXenNames(httpClient,localContext,url1
										+ home+"/site/default"+(useJSP ? ".jsp" : ".aspx")+(xenDesktop?"":"?"+prefix+"_CurrentTab=Applications&"+prefix+"_CurrentViewStyle=Icons")
										,citrixAppFriendlyName,verbose,home,url1,useJSP,prefix);
							}
							
							rtn = (String)names.get("HTTPResponse");
							String longAppName = (String)names.get("longAppName");
							String shortAppName = (String)names.get("shortAppName");							
							
							if(verbose){
								echo("longAppName="+longAppName+"\n"+"shortAppName="+shortAppName);
							}
							
							String launchURL = home+"/site/launch"+(useJSP ? ".jsp" : ".ica")+"?"
							+ prefix+"_Application="
							+ longAppName
							+ "&"+prefix+"_AppFriendlyNameURLENcoded="
							+ shortAppName
							+ "&"+prefix+"_Token="
							+ sessionToken + "&LaunchId="
							+ System.currentTimeMillis()
							+ "&"+prefix+"_LaunchOnly=y";
							
							if(xenDesktop){
								
								if(verbose){
									echo("HTTP REQUEST:\n"+url1
											+ home+"/site/launcher"+(useJSP ? ".jsp" : ".aspx")+"?"
											+ prefix+"_Application="
											+ longAppName
											+ "&"+prefix+"_AppFriendlyNameURLENcoded="
											+ shortAppName
											+ "&"+prefix+"_Token="
											+ sessionToken + "&LaunchId="
											+ System.currentTimeMillis()
											+ "&"+prefix+"_LaunchOnly=y");
								}
								
								HttpResponse respX = doHTTPGET(localContext, httpClient,
										url1
												+ home+"/site/launcher"+(useJSP ? ".jsp" : ".aspx")+"?"
												+ ""+prefix+"_Application="
												+ longAppName
												+ "&"+prefix+"_AppFriendlyNameURLENcoded="
												+ shortAppName
												+ "&"+prefix+"_Token="
												+ sessionToken + "&LaunchId="
												+ System.currentTimeMillis()
												+ "&"+prefix+"_LaunchOnly=y"
												,null,verbose);
								String respXStr = getHTTPReponseAsString(respX);
								rtn = respXStr;
								
								if(verbose){echo("HTTP Response Headers: \n"+getHTTPHeadersAsString(respX));}
								
								if(verbose){
									echo("HTTP RESPONSE:\n"+respXStr);
								}
								
								if(!validICA(respX,rtn)){
								
									Pattern p1 = Pattern
											.compile("document\\.location\\.replace\\(['\"]([^'\"\\)]+?)['\"]\\)",
													Pattern.DOTALL);
									Matcher m1 = p1.matcher(respXStr);
									
									if(!m1.find()){
										throw new ScapaAppException(ScapaXenTool69.ERROR_LAUNCHER_MSG,
												ScapaXenTool69.ERROR_LAUNCHER);
									}							
									
									launchURL = m1.group(1);
									
									if(verbose){
											echo("Launch URL 1="+launchURL);
										}
									
									if(launchURL.indexOf("/appembed"+(useJSP ? ".jsp" : ".aspx")) != -1){								
										HttpResponse respY = doHTTPGET(localContext, httpClient,
												url1 + launchURL,null,verbose);
										String respYStr = getHTTPReponseAsString(respY);
										rtn = respYStr;
										
										if(verbose){echo("HTTP Response Headers: \n"+getHTTPHeadersAsString(respY));}
										
										if(verbose){
											echo("HTTP RESPONSE:\n"+respYStr);
										}
										
										Pattern pY = Pattern
												.compile(
														"name=['\"]ICAfile['\"].*?value=['\"]([^'\"]+?)['\"]",
														Pattern.DOTALL);
										Matcher mY = pY.matcher(respYStr);
										
										if(!mY.find()){
											throw new ScapaAppException(ScapaXenTool69.ERROR_LAUNCHER2_MSG,
													ScapaXenTool69.ERROR_LAUNCHER2);
										}							
										
										launchURL = mY.group(1);
										
										if(verbose){
												echo("Launch URL 2="+launchURL);
											}
									}
								}else{
									ica = respXStr;
								}
							}
							
							if(ica == null){
								if(verbose){
									echo("HTTP REQUEST:\n"+url1
											+ launchURL);
								}
								
								HttpResponse resp3 = doHTTPGET(localContext, httpClient,
										url1
												+ launchURL,null,verbose);
								ica = getHTTPReponseAsString(resp3);
								rtn = ica;
								
								if(verbose){echo("HTTP Response Headers: \n"+getHTTPHeadersAsString(resp3));}
								
								if(verbose){
									echo("HTTP RESPONSE:\n"+ica);
								}
								
								if(!validICA(resp3,ica)){
									if(verbose){
										echo("Error: Invalid ICA file.");
									}
									
									throw new ScapaAppException(ScapaXenTool69.ERROR_INVALID_ICA_MSG,
											ScapaXenTool69.ERROR_LAUNCH_ICA);
								}
							}
							
							if(replace != null && replace.length()>0){
								ica = icaReplace(ica,replace,replaceSection);
							}
							
							break;
						}catch(Exception ex){
							if((a+1)<=retries){
								if(verbose){
									echo("Exception catch: Will retry (a="+a+", retries="+retries+").");
								}
								
								if(delay>0){
									if(verbose){
										echo("Will delay before retry for "+delay+" ms.");
									}
									
									Thread.sleep(delay);
								}
							}
							else{
								error = true;
								
								if(ex instanceof ScapaAppException && ((ScapaAppException)ex).getExtraMessage() != null){
									rtn = ((ScapaAppException)ex).getExtraMessage();
									}
								
									throw ex;
							}
						}
					}
					
					rtn = ica;
					
				} catch (Exception ex) {
					error = true;
					throw new ScapaAppException(ex.getMessage(),
							ScapaXenTool69.ERROR_LAUNCH_ICA);
				}

				break;
			}
			}
		}
		}catch (Exception ex) {
			error = true;
			ex.printStackTrace();
		} 
		finally {
			if (httpClient != null && httpClient.getConnectionManager() != null) {
				httpClient.getConnectionManager().shutdown();
			}
		}

		if(action == ScapaXenTool69.ACTION_GET_ICA_FILE){
			toFile(icaFile+(error?"_error.html":""), rtn);
			log(loggingDir, userid, attemptNo, runNumber, rtn, error);
		}
		
		return rtn;
	}

	private final HashMap getXenNames(DefaultHttpClient httpClient, HttpContext localContext, String url, String appName, boolean verbose, String home, String url1, boolean useJSP,String prefix)throws Exception{
		cl();
		HashMap rtn = null;
		String respStr1 = null;
		
		try{
			
	
		
		if(verbose){
			echo("HTTP REQUEST:\n"+url);
		}
		
		HttpResponse resp1 = doHTTPGET(
				localContext,
				httpClient,
				url,null,verbose);
		rtn = new HashMap();
		respStr1 = getHTTPReponseAsString(resp1);
		rtn.put("HTTPResponse", respStr1);
		
		if(verbose){echo("HTTP Response Headers: \n"+getHTTPHeadersAsString(resp1));}
		
		if(verbose){
			echo("HTTP RESPONSE:\n"+respStr1);
		}
		
		String regexp = prefix+"_Application=([^&]*?\\.("+appName+"[^&]*?))&.*?title=['\"][^'\"]+['\"]";
		
		if(verbose){
			echo("Get XenNames regexp=\n"+regexp);
		}
		
		Pattern p1 = Pattern.compile(regexp,Pattern.DOTALL);
		Matcher m1 = p1.matcher(respStr1);
		
		if(m1.find()){
			
			String shortName = m1.group(2);
			
			if(shortName.lastIndexOf("%20%24") != -1){
				shortName = shortName.substring(0,shortName.lastIndexOf("%20%24"));
			}
			
			rtn.put("longAppName",m1.group(1));
			rtn.put("shortAppName",shortName);
		}
		}catch(Exception ex){
			throw new ScapaAppException(ex.getMessage(), respStr1);
		}
		
		return rtn;
	}
	


	private final ArrayList parseNames(String doc,String prefix) throws Exception {
		cl();
		ArrayList rtn = new ArrayList();

		Pattern p1 = Pattern
				.compile(
						prefix+"_Application=([^&]*?\\.([^&\\.]+))&.*?title=['\"][^'\"]+['\"]",
						Pattern.DOTALL);
		Matcher m1 = p1.matcher(doc);

		while (m1.find()) {
			String shortName = m1.group(2);
			
			if(shortName.lastIndexOf("%20%24") != -1){
				shortName = shortName.substring(0,shortName.lastIndexOf("%20%24"));
			}
			
			rtn.add("\n"+prefix+"_Application: " + m1.group(1)
					+ "\t\tFriendly Name: "
					+ shortName+"\n");
		}

		return rtn;
	}

	private final void toFile(String icaFile, String icaData)throws Exception  {
		cl();
		
		try{
		Writer out = new OutputStreamWriter(new FileOutputStream(new File(
				icaFile)), "UTF8");
		out.write(icaData);
		out.close();
		}catch(Exception ex){ex.printStackTrace();}
	}

	private final String getHTTPHeadersAsString(HttpMessage req)throws Exception{
		cl();
		StringBuffer rtn = new StringBuffer();
		HeaderIterator itchy = req.headerIterator();
		
		while(itchy.hasNext()){
				Header h = itchy.nextHeader();
				rtn.append(h.getName()+": "+h.getValue()+"\r\n");
			}
		
		return rtn.toString();
	}
	
	private final String getHTTPReponseAsString(HttpResponse resp)
			throws Exception {
		cl();
		HttpEntity respBody = resp.getEntity();
		BufferedInputStream in = new BufferedInputStream(respBody.getContent());
		StringBuffer buffy = new StringBuffer();
		for (int a = 0; a < respBody.getContentLength(); a++) {
			buffy.append((char) in.read());
		}
		in.close();
		return buffy.toString();
	}

	private final boolean validICA(HttpResponse resp, String body)throws Exception{
		cl();
		
		if(resp.getStatusLine().getStatusCode() != 200){
			return false;
		}else if(!resp.getEntity().getContentType().getValue().equals("application/x-ica")){
			return false;
		}else if(body != null && body.indexOf("redirectToMainFrame") != -1){
			return false;
		}
		
		return true;
	}
	
	private final String icaReplace(String ica, String replace, String replaceSection)throws Exception{
		cl();
		String rtn = ica;
		Pattern p1 = Pattern
				.compile("([^=]+?)=([^;$]*)[;$]*");
		Matcher m1 = p1.matcher(replace);
		
		HashMap replaceMap = new HashMap();
		
		while (m1.find()) {
			replaceMap.put(m1.group(1), m1.group(2));
		}
		
		Iterator itchy = replaceMap.keySet().iterator();
		
		HashMap notMatched = new HashMap();
		
		while(itchy.hasNext()){
			String key = (String)itchy.next();
			String value = (String)replaceMap.get(key);
			
			Pattern p2 = Pattern.compile(key+"=\\S*");
			Matcher m2 = p2.matcher(rtn);
	
			String prop = key+"="+value;
			
			if(rtn.indexOf(key+"=") == -1){
				if(replaceSection == null){
					rtn = new StringBuilder(rtn).append("\r\n"+prop+"\r\n").toString();
				}else{
					notMatched.put(key,value);
				}
			}else{
				rtn = m2.replaceFirst(prop);
			}
		}
		
		if(notMatched.size() > 0){
			boolean foundSection = false;
			
			BufferedReader reader = new BufferedReader(new StringReader(rtn));
			rtn = "";
			String aLine = reader.readLine();
			
			while(aLine != null){
				rtn += aLine+"\r\n";
				
				if(aLine.startsWith("[") && aLine.startsWith("["+replaceSection)){
					foundSection = true;
					Iterator itchyFeet = notMatched.keySet().iterator();
					
					while(itchyFeet.hasNext()){
						String keyX = (String)itchyFeet.next();
						String valueX = (String)notMatched.get(keyX);
					
						rtn += keyX+"="+valueX+"\r\n";
					}
				}
				
				aLine = reader.readLine();
			}
			
			if(!foundSection){
				Iterator itchyFeet = notMatched.keySet().iterator();
				
				while(itchyFeet.hasNext()){
					String keyX = (String)itchyFeet.next();
					String valueX = (String)notMatched.get(keyX);
				
					rtn += keyX+"="+valueX+"\r\n";
				}
			}
		}
		
		return rtn;
	}
	
	private final void setHeaders(HttpRequestBase base)throws Exception {
		cl();
		base.setHeader("Accept", "text/html, application/xhtml+xml, */*");
		base.setHeader("Accept-Language", "en-GB");
		base.setHeader("User-Agent",
						//
						//TODO: Allow setting of HTTP headers including this one.
						//
						"Mozilla/5.0 (compatible; MSIE 9.0; Windows NT 6.1; Trident/5.0)");
						//"Mozilla/4.0 (compatible; MSIE 8.0; Windows NT 6.1; WOW64; Trident/4.0; SLCC2; .NET CLR 2.0.50727; .NET4.0C; .NET4.0E)");
		base.setHeader("Connection", "Keep-Alive");
		base.setHeader("Proxy-Connection", "Keep-Alive");
	}

	private final void setPOSTHeaders(HttpRequestBase base)throws Exception {
		cl();
		setHeaders(base);
		base.setHeader("Pragma", "no-cache");
		base.setHeader("Content-Type", "application/x-www-form-urlencoded");
	}

	private final HttpResponse doHTTPGET(HttpContext localContext,
			HttpClient httpClient, String url) throws Exception {
		cl();
		return doHTTPGET(localContext,httpClient,url,null);
	}
	
	private final HttpResponse doHTTPGET(HttpContext localContext,
			HttpClient httpClient, String url, String referer) throws Exception {
		cl();
		return doHTTPGET(localContext,
				httpClient, url, referer, false);
	}
	
	private final HttpResponse doHTTPGET(HttpContext localContext,
			HttpClient httpClient, String url, String referer, boolean verbose) throws Exception {
		cl();
		HttpGet req = new HttpGet(url);
		setHeaders(req);
		
		if(referer != null){
			req.setHeader("Referer", referer);
		}
		
		HttpResponse resp = httpClient.execute(req, localContext);
		
		if(verbose){
			echo("HTTP Request Headers: \n"+getHTTPHeadersAsString(req));
		}
		
		return resp;
	}

	private final HttpResponse doHTTPPOST(HttpContext localContext,
			HttpClient httpClient, String url, List bodyParams)
			throws Exception {
		cl();
			return doHTTPPOST(localContext, httpClient, url, bodyParams, null);
		}
	
	private final HttpResponse doHTTPPOST(HttpContext localContext,
			HttpClient httpClient, String url, List bodyParams, String referer)
			throws Exception {
		cl();
	return 	doHTTPPOST( localContext,
			 httpClient,  url,  bodyParams, referer,false);
	}
	
	private final HttpResponse doHTTPPOST(HttpContext localContext,
			HttpClient httpClient, String url, List bodyParams, String referer,boolean verbose)
			throws Exception {
		cl();
		return 	doHTTPPOST( localContext,
				 httpClient,  url,  bodyParams, referer,verbose, null);
	}
	
	private final HttpResponse doHTTPPOST(HttpContext localContext,
			HttpClient httpClient, String url, List bodyParams, String referer,boolean verbose, HashMap extraHeaders)
			throws Exception {
		cl();
		HttpPost post = new HttpPost(url);
		setPOSTHeaders(post);
		
		if(referer != null){
			post.setHeader("Referer", referer);
		}
		
		if(extraHeaders != null){
			Iterator itchy = extraHeaders.keySet().iterator();
			
			while(itchy.hasNext()){
				String key = (String)itchy.next();
				String value = (String)extraHeaders.get(key);
				
				post.setHeader(key,value);
			}
		}
		
		post.setEntity(new UrlEncodedFormEntity(bodyParams, HTTP.UTF_8));
		
		HttpResponse resp = httpClient.execute(post, localContext);
		
		if(verbose){
			echo("HTTP Request Headers: \n"+getHTTPHeadersAsString(post));
		}
		
		return resp;
	}
	
	public final DefaultHttpClient wrapClient(DefaultHttpClient base)throws Exception {
		cl();
		
        try {
            SSLContext ctx = SSLContext.getInstance("TLS");
            X509TrustManager tm = new X509TrustManager() {
 
                public void checkClientTrusted(X509Certificate[] xcs, String string) throws CertificateException {
                }
 
                public void checkServerTrusted(X509Certificate[] xcs, String string) throws CertificateException {
                }
 
                public X509Certificate[] getAcceptedIssuers() {
                    return null;
                }
            };
            X509HostnameVerifier verifier = new X509HostnameVerifier() {
 

                public void verify(String string, SSLSocket ssls) throws IOException {
                }
 

                public void verify(String string, X509Certificate xc) throws SSLException {
                }
 

                public void verify(String string, String[] strings, String[] strings1) throws SSLException {
                }
 

                public boolean verify(String string, SSLSession ssls) {
                    return true;
                }
            };
            ctx.init(null, new TrustManager[]{tm}, null);
            SSLSocketFactory ssf = new SSLSocketFactory(ctx, SSLSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER); 
            
            ClientConnectionManager ccm = base.getConnectionManager();
            
            Scheme https = new Scheme("https", 443, ssf);
            ccm.getSchemeRegistry().register(https);
            
            return new DefaultHttpClient(ccm, base.getParams());
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }
}
