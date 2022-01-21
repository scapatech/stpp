package com.scapatech.utils.desktone;

import java.io.BufferedReader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.http.client.CookieStore;
import org.apache.http.client.protocol.ClientContext;
import org.apache.http.impl.client.BasicCookieStore;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.protocol.BasicHttpContext;
import org.apache.http.protocol.HttpContext;

import com.scapatech.utils.apps.ScapaAppException;
import com.scapatech.utils.apps.WebTool;
import com.scapatech.utils.apps.license.ScapaAppLicense;

public class ScapaDesktoneTool extends WebTool{
		
	protected String protocol = null;
	
	protected static final int ACTION_GET_LAUNCH_FILE = 1;
	protected static final int ACTION_LIST_DESKTOPS = 2;
	
	protected ScapaDesktoneTool()throws Exception{
		super(ScapaAppLicense.SCAPA_DESKTONE_TOOL);
		cl();
	}
	
	protected void init(boolean verbose, String username, String password, String hostname, String domain, boolean useSSL,
			int retry, int delay, String userid, String loggingDir, int runNumber, String launchFile, String replace, String replaceSection, String protocol, int action, String desktopName, String applicationName)throws Exception{
		super.init( verbose,  username,  password,  hostname,  domain,  useSSL,
				 retry,  delay,  userid,  loggingDir,  runNumber,  launchFile,  replace, replaceSection, action, desktopName, applicationName);
		this.protocol = protocol;
			
		if(this.verbose){
			echo("init():\n"
					+"verbose="+verbose+"\n"
					+"username="+username+"\n"
					+"password="+password+"\n"
					+"hostname="+hostname+"\n"
					+"domain="+domain+"\n"
					+"usessl="+useSSL+"\n"
					+"retry="+retry+"\n"
					+"delay="+delay+"\n"
					+"userid="+userid+"\n"
					+"loggingdir="+loggingDir+"\n"
					+"runnumber="+runNumber+"\n"
					+"launchfile="+launchFile+"\n"
					+"replace="+replace+"\n"
					+"replaceSection="+replaceSection+"\n"
					+"protocol="+protocol+"\n"
					+"action="+action+"\n"
					+"desktopName="+desktopName+"\n"
					+"applicationName="+applicationName+"\n"
					);
		}
	}
	
	public static final void main(String[] args) {	
		try {			
			ScapaDesktoneTool tool = new ScapaDesktoneTool();
			tool.cl();
			
			boolean verbose = false;
			String user = null;
			String passwd = null;
			String hostname = null;
			String domain = null;
			boolean useSSL = true;
			int maxRetries = 0;
			int retryDelay = 0;
			String userid = String.valueOf(new Random(System.currentTimeMillis()).nextLong());
			String loggingDir = null;
			int runNumber = 1;
			String launchFile = null;
			String replace = null;
			String protocol = "undefined";
			String replaceSection = null;
			int action = ACTION_GET_LAUNCH_FILE;
			String desktopName = null;
			String applicationName = null;
			
			try {
				if(args.length == 0){
					throw new Exception();
				}
				
				for (int a = 0; a < args.length; a++) {
					if (args[a].equals("-version")) {
						String usage = tool.setUsage();
						BufferedReader reader = new BufferedReader(new StringReader(usage));
						tool.echo("\n"+reader.readLine());
						reader.close();
						return;
					}
					else if (args[a].equalsIgnoreCase("-verbose")) {
						a++;
						verbose = Boolean.parseBoolean(args[a]);
					}
					else if (args[a].equalsIgnoreCase("-list")) {
						action = ACTION_LIST_DESKTOPS;
					}
					else if (args[a].equalsIgnoreCase("-user")) {
						a++;
						user = args[a];
					}else if (args[a].equalsIgnoreCase("-passwd")) {
						a++;
						passwd = args[a];
					} else if (args[a].equalsIgnoreCase("-hostname")) {
						a++;
						hostname = args[a];
					} else if (args[a].equalsIgnoreCase("-domain")) {
						a++;
						domain = args[a];
					}
					else if (args[a].equalsIgnoreCase("-usessl")) {
						a++;
						useSSL = Boolean.parseBoolean(args[a]);
					}
					else if (args[a].equalsIgnoreCase("-maxretries")) {
						a++;
						maxRetries = Integer.parseInt(args[a]);
					}
					else if (args[a].equalsIgnoreCase("-retrydelay")) {
						a++;
						retryDelay = Integer.parseInt(args[a]);
					}
					else if (args[a].equalsIgnoreCase("-userid")) {
						a++;
						userid = args[a];
					}
					else if (args[a].equalsIgnoreCase("-loggingdir")) {
						a++;
						loggingDir = args[a];
					}
					else if (args[a].equalsIgnoreCase("-runnumber")) {
						a++;
						runNumber = Integer.parseInt(args[a]);
					}
					else if (args[a].equalsIgnoreCase("-launchfile")) {
						a++;
						launchFile = args[a];
					}
					else if (args[a].equalsIgnoreCase("-protocol")) {
						a++;
						protocol = args[a];
					}
					else if (args[a].equalsIgnoreCase("-replace")) {
						a++;
						replace = args[a];
					}
					else if (args[a].equalsIgnoreCase("-replacesection")) {
						a++;
						replaceSection = args[a];
					}
					else if (args[a].equalsIgnoreCase("-desktopname")) {
						a++;
						desktopName = args[a];
					}
					else if (args[a].equalsIgnoreCase("-applicationname")) {
						a++;
						applicationName = args[a];
					}
				}
				
				if(launchFile == null) launchFile = "launch." + (protocol.equalsIgnoreCase("ICA") ? "ica" : "rdp");
				
			} catch (Exception ex) {
				tool.printUsage();
				return;
			}
			
			tool.init(verbose, user, passwd, hostname, domain, useSSL, maxRetries, retryDelay, userid, loggingDir, runNumber, launchFile, replace, replaceSection, protocol, action, desktopName, applicationName);
			tool.go();
		} catch (Throwable thr) {
			System.err.println("Error running ScapaDesktoneTool.");
			thr.printStackTrace();
		}
	}
	
	protected String go()
			throws Exception {
		cl();
		DefaultHttpClient httpClient = null;
		String rtn = null;
		boolean error = false;
		
		int attemptNo = -1;
		
		try {
			httpClient = new DefaultHttpClient();

			httpClient = wrapClient(httpClient);
			
			String url1 = "http" + (useSSL ? "s" : "") + "://" + hostname;
			
			CookieStore cookieStore = new BasicCookieStore();
			httpClient.setCookieStore(cookieStore);

			HttpContext localContext = new BasicHttpContext();
			localContext.setAttribute(ClientContext.COOKIE_STORE, cookieStore);			
			
			String allDesktops = null;
			HashMap desktopsNames = new HashMap();
			HashMap availableDesktops = new HashMap();
			
			try {
				//
				// TODO: Capture with IE and add/modify HTTP headers & these POST name/value pairs?
				//
				List postData = new ArrayList();
				postData.add(new BasicNameValuePair("agent", "false"));
				postData.add(new BasicNameValuePair("userName", username));
				postData.add(new BasicNameValuePair("msie", "false"));
				postData.add(new BasicNameValuePair("login_userName", username));
				postData.add(new BasicNameValuePair("password", password));
				postData.add(new BasicNameValuePair("domain", domain));
				postData.add(new BasicNameValuePair("__checkbox_toSSP", "true"));
				
				String webPage1 = url1+"/login.action";
				String webPage1ResponseString = doHTTPPOST(localContext, httpClient, webPage1, postData, null, null);
				rtn = webPage1ResponseString;
			} catch (Exception ex) {
				error = true;
				throw new ScapaAppException(ex);
			}
			
			try{
				String webPage2 = url1+"/myDesktop.action";
				String webPage2ResponseString = doHTTPGET(localContext, httpClient, webPage2, url1+"/index.action", null);;
				rtn = webPage2ResponseString;
				
				Pattern regExp = Pattern.compile("launchRDPSession\\('([^']*)', '([^']*)', '([^']*)'\\)");
				Matcher matcher = regExp.matcher(webPage2ResponseString);
				
				if(!matcher.find()){
					error = true;
					throw new ScapaAppException("No desktops found.");
				}
				
				StringBuilder sb = new StringBuilder();
				
				do{
				ArrayList appNames  = new ArrayList();
				String patternId = matcher.group(1);
				String poolId = matcher.group(2);
				String connectProtocol = matcher.group(3);
				
				String dName = null;
				
				if(!desktopsNames.containsKey(poolId)){
					Pattern dNameRegExp = Pattern.compile("id=\"desktopName-"+poolId+"\"\\s+dName=\"([^\"]+)\"");
					Matcher dNameMatcher = dNameRegExp.matcher(webPage2ResponseString);
					
					if(!dNameMatcher.find()){
						error = true;
						throw new ScapaAppException("Couldn't find name of desktop.");
					}
					
					dName = dNameMatcher.group(1);
					
					Pattern dAppsRegExp = Pattern.compile("<div\\s+?id=\"appsMenu_"+poolId+"\">(.+?)</div>", Pattern.DOTALL);
					Matcher dAppsMatcher = dAppsRegExp.matcher(webPage2ResponseString);
					
					if(dAppsMatcher.find()){
						String appsString = dAppsMatcher.group(1);						
						Pattern appRegExp = Pattern.compile("setSelectedConnOption\\('([^']+)', this\\)");				
						Matcher appMat = appRegExp.matcher(appsString);
						
						while(appMat.find()){
							appNames.add(appMat.group(1));
						}
					}
				}else{
					dName = (String)desktopsNames.get(poolId);
				}
				
				sb.append("desktopName: \""+dName+"\""
							+", patternId: "+patternId
							+", poolId: "+poolId
							+", connectProtocol: \""+connectProtocol+"\""
							+"\n");					
				
				for(int a=0; a<appNames.size(); a++){
					sb.append("desktopName: \""+dName+"\""
							+", applicationName=\""+(String)appNames.get(a)+"\""
							+", patternId: "+patternId
							+", poolId: "+poolId
							+", connectProtocol: \""+connectProtocol+"\""
							+"\n");
				}
				
				HashMap data = new HashMap();
				data.put("poolId", poolId);
				data.put("patternId", patternId);
				data.put("apps", appNames);
				availableDesktops.put(dName+":::undefined", data);
				availableDesktops.put(dName+":::"+connectProtocol, data);
				
				}while(matcher.find());
				
				allDesktops = sb.toString();
				
				if(verbose){ echo("allDesktops:\n"+allDesktops); }
				
			}catch (Exception ex) {
				error = true;
				throw new ScapaAppException(ex);
			}
			
			switch(action){
				default:
				case(ACTION_LIST_DESKTOPS):{
					try{
						echo(allDesktops);				
					}catch (Exception ex) {
						error = true;
						throw new ScapaAppException(ex);
					}
					
					break;
				}
				
				case(ACTION_GET_LAUNCH_FILE):{
					try{
						String launchFileString = null;
						
						for(int a=0;a<=retry;a++){
							try{
								attemptNo = a+1;
								
								if(attemptNo > 1){
									log(loggingDir, userid, attemptNo, runNumber,rtn, error);
								}
								
								error = false;
								rtn = null;
								launchFileString = null;
								
								try {
									List postData = new ArrayList();
									
									HashMap dData = (HashMap)availableDesktops.get(desktopName+":::"+protocol);
									
									if(dData == null){
										error = true;
										throw new ScapaAppException("No desktop launch data could be found.");
									}
									
									String patternId = (String)dData.get("patternId");
									String poolId = (String)dData.get("poolId");
									
									if(patternId != null && patternId.length() > 0){
										postData.add(new BasicNameValuePair("patternId", patternId));
									}else if(poolId != null && poolId.length() > 0){
										postData.add(new BasicNameValuePair("poolId", poolId));
									}
									
									//
									// TODO: IE?
									//
									postData.add(new BasicNameValuePair("msie", "false"));
									postData.add(new BasicNameValuePair("connectProtocol", protocol));
									
									String webPage3 = url1+"/connect.action";					
									String webPage3ResponseString = doHTTPPOST(localContext, httpClient, webPage3, postData, url1+"/myDesktop.action");
									rtn = webPage3ResponseString;
									
									if(protocol.equalsIgnoreCase("ICA") && !validICA()){
										throw new ScapaAppException("Invalid ICA file.");
									}else{
										launchFileString = rtn;
									}
								} catch (Exception ex) {
									error = true;
									throw new ScapaAppException(ex);
								}
								
								break;
							}catch(Exception ex){
								if((a+1)<=retry){
									if(verbose){
										echo("Exception catch: Will retry (a="+a+", retries="+retry+").");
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
						
						rtn = launchFileString;
					}catch (Exception ex) {
						error = true;
						throw new ScapaAppException(ex);
					}
					
					break;
				}
			}	
				
			if(protocol.equalsIgnoreCase("RDP")){
				rtn = modifyRDP(rtn);
			}
			
			if(replace != null && replace.length()>0 && protocol.equalsIgnoreCase("RDP")){
				rtn = replaceInRDP(rtn, replace, null);
			}else if(replace != null && replace.length()>0){
				rtn = replaceInICA(rtn, replace, replaceSection);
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
		
		if(action == ACTION_GET_LAUNCH_FILE){
			toFile(launchFile+(error?"_error.html":""), rtn);
			log(loggingDir, userid, attemptNo, runNumber, rtn, error);
		}
		
		if(verbose) echo("\n\nrtn:\n"+rtn);
		
		return rtn;
	}
}
