package com.scapatech.utils.apps;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.StringReader;
import java.io.Writer;
import java.net.URLDecoder;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Hashtable;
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

import org.apache.commons.codec.binary.Hex;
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
import org.apache.http.conn.ClientConnectionManager;
import org.apache.http.conn.scheme.Scheme;
import org.apache.http.conn.ssl.SSLSocketFactory;
import org.apache.http.conn.ssl.X509HostnameVerifier;
import org.apache.http.cookie.Cookie;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.protocol.HTTP;
import org.apache.http.protocol.HttpContext;

import com.scapatech.utils.apps.license.ScapaAppLicense;
import com.sun.jna.platform.win32.Crypt32Util;

public abstract class WebTool {

	protected String USAGE = null;
	protected ScapaAppLicense L = null;
	protected String appName = null;

	protected boolean verbose = false;
	protected String hostname = null;
	protected String username = null;
	protected String password = null;
	protected String domain = null;
	protected boolean useSSL = true;
	protected int action = 0;
	protected int retry = 0;
	protected int delay = 0;
	protected String userid  = null;
	protected String loggingDir = null;
	protected int runNumber = -1;
	protected String launchFile = null;
	protected String replace = null;
	protected String replaceSection = null;
	protected String desktopName = null;
	protected String applicationName = null;
	
	protected HttpResponse lastResponse = null;
	protected String lastResponseString = null;
	
	protected static String README = "README.txt";
	protected static String EULA = "license/Scapa Software License Agreement.txt";
	
	static{
		try{
			String path = WebTool.class.getProtectionDomain().getCodeSource().getLocation().getPath();
			String decodedPath = URLDecoder.decode(path, "UTF-8");
			decodedPath = decodedPath.substring(0, decodedPath.lastIndexOf("/lib/")+1);
			README = decodedPath + README;
			EULA = decodedPath + EULA; 
		}catch(Throwable t){
		}
	}
	
	protected WebTool(){
	}
	
	protected WebTool(String appToolName){
		appName = appToolName;
	}
	
	protected synchronized void pl()throws ScapaAppException{
		if(L == null){
			L = new ScapaAppLicense(appName, EULA);
		}
		
		L.pl();
	}
	
	protected synchronized void cl()throws ScapaAppException{
		if(L == null){
			L = new ScapaAppLicense(appName, EULA);
		}
		
		L.cl();
	}

	protected abstract String go()throws Exception;
	
	protected void init(boolean verbose, String username, String password, String hostname, String domain, boolean useSSL,
					int retry, int delay, String userid, String loggingDir, int runNumber, String launchFile, String replace, String replaceSection, int action, String desktopName, String applicationName)throws Exception{
		
		
		cl();
		this.verbose = verbose;
		this.username = username;
		this.password = password;
		this.hostname = hostname;
		this.domain = domain;
		this.useSSL = useSSL;
		this.retry = retry;
		this.delay = delay;
		this.userid = userid;
		this.loggingDir = loggingDir;
		this.runNumber = runNumber;
		this.launchFile = launchFile;
		this.replace = replace;
		this.replaceSection = replaceSection;
		this.action = action;
		this.desktopName = desktopName;
		this.applicationName = applicationName;
		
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
					+"action="+action+"\n"
					+"desktopName="+desktopName+"\n"
					+"applicationName="+applicationName+"\n"
					);
		}
	}
	
	protected synchronized String setUsage()throws Exception {		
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
	
	protected synchronized void printUsage()throws Exception {
		cl();
		pl();
		
		if(USAGE == null){
			setUsage();
		}
		
		echo("\n\n"+USAGE+"\n\n");
	}

	protected void echo(String arg0)throws Exception {
		cl();
		System.out.println(arg0);
	};
	
	protected Cookie getCookie(CookieStore cookieStore, String name)throws Exception{
		cl();
		List allCookies = cookieStore.getCookies();
		for(int a=0; a<allCookies.size(); a++){
			Cookie c = (Cookie)allCookies.get(a);
						
			if(c.getName().equals(name)){
				return c;
			}
		}
		
		return null;
	}
	
	protected synchronized void log(String dir, String userid, int attempt, int runNo, String result, boolean isError)throws Exception{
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

	protected void toFile(String icaFile, String icaData)throws Exception  {
		cl();
		
		try{
		Writer out = new OutputStreamWriter(new FileOutputStream(new File(
				icaFile)), "UTF8");
		out.write(icaData);
		out.close();
		}catch(Exception ex){ex.printStackTrace();}
	}

	protected String getHTTPHeadersAsString(HttpMessage req)throws Exception{
		cl();
		StringBuffer rtn = new StringBuffer();
		HeaderIterator itchy = req.headerIterator();
		
		while(itchy.hasNext()){
				Header h = itchy.nextHeader();
				rtn.append(h.getName()+": "+h.getValue()+"\r\n");
			}
		
		return rtn.toString();
	}
	
	protected String getHTTPReponseAsString(HttpResponse resp)
			throws Exception {
		cl();
		HttpEntity respBody = resp.getEntity();
		InputStream in = respBody.getContent();		
		StringBuffer buffy = new StringBuffer();
		int x = -1;
		
		for(;;){
			try{
				x = in.read();
				
				if(x == -1){ break;}
				
				buffy.append((char)x);
			}catch(Exception e){break;}
		}
		
		try{
			in.close();
		}catch(Exception e){}
		
		return buffy.toString();
	}

	protected boolean validICA()throws Exception{
		cl();
		
		if(lastResponse.getStatusLine().getStatusCode() != 200){
			return false;
		}else if(!lastResponse.getEntity().getContentType().getValue().equals("application/x-ica")){
			return false;
		}else if(lastResponseString != null && lastResponseString.indexOf("redirectToMainFrame") != -1){
			return false;
		}
		
		return true;
	}
	
	protected String replaceInRDP(String input, String replace, String replaceSection)throws Exception{
		return replaceIn(input, replace, replaceSection, "([^:]+:[^:]+):([^$]*)$");
	}
	
	protected String replaceInICA(String input, String replace, String replaceSection)throws Exception{
		return replaceIn(input, replace, replaceSection, "([^=]+?)=([^;$]*)[;$]*");
	}
	
	protected String replaceIn(String input, String replace, String replaceSection, String pattern)throws Exception{
		cl();
		String rtn = input;
		Pattern p1 = Pattern
				.compile(pattern);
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
					rtn = new StringBuilder(rtn).append("\n"+prop+"\n").toString();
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
				rtn += aLine+"\n";
				
				if(aLine.startsWith("[") && aLine.startsWith("["+replaceSection)){
					foundSection = true;
					Iterator itchyFeet = notMatched.keySet().iterator();
					
					while(itchyFeet.hasNext()){
						String keyX = (String)itchyFeet.next();
						String valueX = (String)notMatched.get(keyX);
					
						rtn += keyX+"="+valueX+"\n";
					}
				}
				
				aLine = reader.readLine();
			}
			
			if(!foundSection){
				Iterator itchyFeet = notMatched.keySet().iterator();
				
				while(itchyFeet.hasNext()){
					String keyX = (String)itchyFeet.next();
					String valueX = (String)notMatched.get(keyX);
				
					rtn += keyX+"="+valueX+"\n";
				}
			}
		}
		
		return rtn;
	}
	
	protected String modifyRDP(String rdp)throws Exception{
		cl();
		String rtn = rdp;		
		rtn = rtn.replace("prompt for credentials:i:1", "prompt for credentials:i:0");
		rtn += "password 51:b:"+String.valueOf(Hex.encodeHex(Crypt32Util.cryptProtectData(password.getBytes("UTF-16LE")))).toUpperCase()+"\n";
		return rtn;
	}
	
	protected void setHeaders(HttpRequestBase base)throws Exception {
		cl();
		base.setHeader("Accept", "text/html,application/xhtml+xml,application/xml,*/*");
		base.setHeader("Accept-Language", "en-GB,en-US");
		base.setHeader("Accept-Encoding", "none");
		base.setHeader("Accept-Charset", "ISO-8859-1,utf-8");
		base.setHeader("User-Agent", "Mozilla/5.0 (compatible; MSIE 9.0; Windows NT 6.1; Trident/5.0)");
		base.setHeader("Connection", "close");
		base.setHeader("Proxy-Connection", "close");
		base.setHeader("Pragma", "no-cache");
		base.setHeader("Cache-Control", "no-cache, no-store");
		base.setHeader("DNT", "1");
	}

	protected void setPOSTHeaders(HttpRequestBase base)throws Exception {
		cl();
		setHeaders(base);
		base.setHeader("Content-Type", "application/x-www-form-urlencoded");
	}

	protected String doHTTPGET(HttpContext localContext,
			HttpClient httpClient, String url) throws Exception {
		cl();
		return doHTTPGET(localContext,httpClient,url,null, null);
	}
	
	protected String doHTTPGET(HttpContext localContext,
			HttpClient httpClient, String url, String referer, Hashtable extraHeaders) throws Exception {
		cl();
		
		HttpGet req = new HttpGet(url);
		setHeaders(req);
		
		if(referer != null){
			req.setHeader("Referer", referer);
		}
		
		if(extraHeaders != null){
			Enumeration extra = extraHeaders.keys();
			
			while(extra.hasMoreElements()){
				String hName = (String)extra.nextElement();
				String hValue = (String)extraHeaders.get(hName);
				req.setHeader(hName, hValue);
			}
		}
		
		debugRequest(req);
		
		HttpResponse resp = httpClient.execute(req, localContext);
		
		String body = debugResponse(resp);
				
		return body;
	}

	protected void debugRequest(HttpRequestBase req)throws Exception{
		cl();
		if(verbose){echo("\n\nHTTP REQUEST:\n"+req.getMethod()+" "+req.getRequestLine().getUri()+" "+req.getProtocolVersion().getProtocol()+"/"+req.getProtocolVersion().getMajor()+"."+req.getProtocolVersion().getMinor()+"\r\n"+getHTTPHeadersAsString(req));}
		
		if(verbose && req.getMethod().equalsIgnoreCase("post") && ((HttpPost)req).getEntity() != null){
			BufferedReader postDataInput = new BufferedReader(new InputStreamReader(((HttpPost)req).getEntity().getContent(), "UTF-8"));
			String line = null;
			
			while((line = postDataInput.readLine()) != null){
				echo(line);
			}	
		}
	}
	
	protected String debugResponse(HttpResponse resp)throws Exception{
		cl();
		String body = getHTTPReponseAsString(resp);
		if(verbose){echo("\n\nHTTP RESPONSE:\n"+resp.getStatusLine().getProtocolVersion().getProtocol()+"/"+resp.getProtocolVersion().getMajor()+"."+resp.getProtocolVersion().getMinor()+" "+resp.getStatusLine().getStatusCode()+" "+resp.getStatusLine().getReasonPhrase()+"\r\n"
							+getHTTPHeadersAsString(resp)+"\r\n"+body);}
		return body;
	}
	
	protected String doHTTPPOST(HttpContext localContext,
			HttpClient httpClient, String url, List bodyParams)
			throws Exception {
		cl();
			return doHTTPPOST(localContext, httpClient, url, bodyParams, null);
		}
	
	protected String doHTTPPOST(HttpContext localContext,
			HttpClient httpClient, String url, List bodyParams, String referer)
			throws Exception {
		cl();
		return 	doHTTPPOST( localContext,
				 httpClient,  url,  bodyParams, referer, null);
	}
	
	protected String doHTTPPOST(HttpContext localContext,
			HttpClient httpClient, String url, List bodyParams, String referer, Hashtable extraHeaders)
			throws Exception {
		cl();
		HttpPost post = new HttpPost(url);
		setPOSTHeaders(post);
		
		if(referer != null){
			post.setHeader("Referer", referer);
		}
		
		if(extraHeaders != null){
			Enumeration extra = extraHeaders.keys();
			
			while(extra.hasMoreElements()){
				String hName = (String)extra.nextElement();
				String hValue = (String)extraHeaders.get(hName);
				post.setHeader(hName, hValue);
			}
		}
		
		post.setEntity(new UrlEncodedFormEntity(bodyParams, HTTP.UTF_8));
		
		debugRequest(post);
		
		HttpResponse resp = httpClient.execute(post, localContext);
		
		String body = debugResponse(resp);
		
		return body;
	}
	
	protected DefaultHttpClient wrapClient(DefaultHttpClient base)throws Exception {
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
