package com.scapatech.web.collator.proxy;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.Provider;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.StringTokenizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.X509KeyManager;
import javax.net.ssl.X509TrustManager;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.jsse.provider.BouncyCastleJsseProvider;

import com.scapatech.testeditor.properties.WebPropertyManager;
import com.scapatech.utils.logger.BaseFormattedLogger;
import com.scapatech.utils.logger.FileLogger;
import com.scapatech.utils.logger.Logger;
import com.scapatech.web.collator.WebCollatorException;

public class ConnectionThread extends Thread
{
	static final int BUFFER_SIZE = 4096;	// The default size is 2048 if this value isn't specified when creating the buffered input streams.
	
	WebProxyServer 			captureProxy;
	SSLServerThread 		sslServerThread;
	LogManager 				captureLogger;				
	WebHelperCertificates 	webHelper;
	KeyBoss 				keyBoss;
	TrustedCertificateBoss 	certBoss;			
	
	long id = -1;
	
	boolean secure;
	int 	securePort = -1;
	
	long requestCount;
	
	boolean forwardToProxy;
	String 	forwardToProxyHost = "";
	int		forwardToProxyPort = -1;
	String 	forwardToProxyVersion = "1.1";
	
	String 	keyStoreFile = WebHelperCertificates.m_DEFAULT_KEYSTORE;
	String 	keyStorePassword = WebHelperCertificates.m_DEFAULT_KEYSTORE_PASSWORD;
	String 	keyStoreType = WebHelperCertificates.m_DEFAULT_KEYSTORE_TYPE;
	
	String	secureProvider = WebHelperCertificates.m_DEFAULT_SECURE_PROVIDER;
	
	String 	serverCipherSuite = "";

	String	proxyAuthentication = "";
	boolean	proxyNeedsAuthentication;	
	String 	proxyInfo = "";
	boolean	proxyInfoResponse;

	String secureServer = "";
	
	boolean connectionsClosed;
	
	// Normal connections.
	WebSocket clientConnection;
	WebSocket serverConnection;
	
	// Secure connections.
	WebSocket secureClientConnection;
	WebSocket secureServerConnection;
	WebSocket secureCaptureProxyConnection;
	
	ArrayList<String> changeHeaders = new ArrayList<String>();
	
	ArrayList<String> ignoreResponseCodes = new ArrayList<String>();
	
	HashMap<String, String>	cookies =  new HashMap<String, String>();
	
	ArrayList<SSLReaderThread>	sslReaderThreads = new ArrayList<SSLReaderThread>();
	ArrayList<SSLBodyThread>	sslBodyThreads = new ArrayList<SSLBodyThread>();
	
	Logger logger = new BaseFormattedLogger();
	
	public ConnectionThread(WebProxyServer webProxyServer, LogManager logManager, String name, long id, WebSocket clientConnection, int ssl_port, SSLServerThread ssl_thread, boolean log_http_requests_mode) throws WebCollatorException
	{
		super(name);
		
		this.captureProxy = webProxyServer;
		
		webHelper = new WebHelperCertificates(captureProxy.webProperties);
		keyBoss = new KeyBoss(captureProxy != null && captureProxy.getLogger() != null ? captureProxy.getLogger() : new BaseFormattedLogger(), captureProxy.webProperties);
		certBoss = new TrustedCertificateBoss(captureProxy != null && captureProxy.getLogger() != null ? captureProxy.getLogger() : new BaseFormattedLogger(), captureProxy.webProperties);	

		openPropertiesFile();
						
		try
		{						
			captureLogger = logManager;
			
			if (captureProxy != null && captureProxy.getLogger() != null)
			{
				if (captureProxy.captureLogFilePerConnection)
				{
					String loggerFilePath = ((FileLogger)captureProxy.logger).getFile().getPath();
					
					String connectionsDir = loggerFilePath;
					
					int lastDotIndex = loggerFilePath.lastIndexOf(".");
					if (lastDotIndex > 0)
						connectionsDir = connectionsDir.substring(0, lastDotIndex);
					
					connectionsDir += "_Connections";
					
					logger = new FileLogger(name, connectionsDir);
					logger.setLogLevel(captureProxy.getLogger().getLogLevel());
				}
				else
					logger = captureProxy.getLogger();
			}

						
			this.id = id;
			this.securePort = ssl_port;			
			this.sslServerThread = ssl_thread;			
			this.clientConnection = clientConnection;
		}
		catch(Exception e)
		{
			WebCollatorException.throwWebCollatorException(e);
		}
	}
	
	/**
	 *	Open the properties and set the required data.
	 *
	 *	@throws WebCollatorException		Error.
	 */
	protected final void openPropertiesFile()throws WebCollatorException
	{				
		PropertyManager props = new PropertyManager(captureProxy.webProperties);
		
		String tmp = null;
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.KEYSTORE)) != null)
			keyStoreFile = tmp;
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.KEYSTORE_PASSWORD)) != null)
			keyStorePassword = tmp;
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.KEYSTORE_TYPE)) != null)
			keyStoreType = tmp;
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.SECURE_PROVIDER)) != null)
			secureProvider = tmp;
		
		String fwdHost = "";
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.TARGET_PROXY_HOST)) != null)
			fwdHost = tmp;
		
		String fwdPort = "";
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.TARGET_PROXY_PORT)) != null)
			fwdPort = tmp;
																										
		String fwdVersion = WebProxyServer.m_DEFAULT_TARGET_SERVER_HTTP_VERSION;
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.TARGET_SERVER_HTTP_VERSION)) != null)
			fwdVersion = tmp;
		
		if(!fwdHost.equalsIgnoreCase("") && !fwdPort.equalsIgnoreCase(""))
		{			
			forwardToProxy = true;
			forwardToProxyHost = fwdHost;
			forwardToProxyPort = Integer.parseInt(fwdPort);
			forwardToProxyVersion = fwdVersion;
		}
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.SECURE_CIPHER_SUITE_SERVER)) != null)
			serverCipherSuite = tmp;
		
		changeHeaders.clear();
		String [] headerChangePropertyNames = new String[]{WebPropertyManager.HTTP_HEADER_CHANGE_1, WebPropertyManager.HTTP_HEADER_CHANGE_2, WebPropertyManager.HTTP_HEADER_CHANGE_3, WebPropertyManager.HTTP_HEADER_CHANGE_4, WebPropertyManager.HTTP_HEADER_CHANGE_5};
		for (int i=0; i<headerChangePropertyNames.length; i++)
			if((tmp = props.getProperty(WebPropertyManager.CAPTURE, headerChangePropertyNames[i])) != null)
				if(!tmp.equalsIgnoreCase("NULL") && !tmp.equalsIgnoreCase(""))
					changeHeaders.add(tmp);
		
		ignoreResponseCodes.clear();
		tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.IGNORE_REQUEST_WITH_THESE_RESPONSE_CODES);	    
	    if (tmp != null && !tmp.equals(""))
	    {
		    Pattern p = Pattern.compile("[^,\\s:#]*");
			Matcher m = p.matcher(tmp);
			
			while(m.find())
				ignoreResponseCodes.add(m.group(0));
	    }
	}

	public void run()
	{
		String stackDesc = getClass().getSimpleName() + ".run";
		String methodDesc = formulateMethodDesc(stackDesc);
		
		logger.log(methodDesc, "Started (" + clientConnection.desc + ")");
		
		captureProxy.registerConnectionThread(methodDesc, this);
		
		boolean closeConnection = false;
		
		try
		{
			
			int iteration = 0;
			
			while(!closeConnection && !connectionsClosed)	// Main thread loop - Loop while the connection is alive
			{
				requestCount++;		// Increment the request count
				
				stackDesc = getClass().getSimpleName() + ".run-i" + ++iteration;
				methodDesc = formulateMethodDesc(stackDesc);
				
				WebRequest request = new WebRequest(captureProxy, this, id, requestCount, clientConnection, secure, secureClientConnection, captureLogger);
				
				if(secure)
					request.setInputOutputConnections(secureClientConnection, secureServerConnection);
				
				if(forwardToProxy)
				{
					request.setProxy(true);
					request.setProxyHost(forwardToProxyHost);
					request.setProxyPort("" + forwardToProxyPort);
				}
				
				if (!connectionsClosed)
				{
					try
					{
						// Process the request.
						if(processHTTPRequest(stackDesc, request))
						{
							// Must have been a request for a secure connection.
							
							requestCount--;	// Subtract 1 from the request count. The ssl handshake should not count as a transaction.
																			
							continue;	// Skip the rest of this iteration.
						}
					}
					catch(WebCollatorException e)
					{
						if(e.getErrorCode() == WebCollatorException.END_OF_STREAM_DURING_HEADERS)
						{
							// The input stream has ended unexpectedly while trying to read the request method or headers from the client.
							// Nothing will have been sent on to the server yet.
							
							request.dumpData(methodDesc);	// Send whatever we have to the server.
							
							// Continue to try and process the HTTP response.
						}
						else
							throw e;	// Just throw the exception.
					}
					
					if (!connectionsClosed)
					{
						// Construct a new response object
						WebResponse response = new WebResponse(captureProxy, this, id, requestCount, serverConnection, clientConnection, secure, request, captureLogger);
						
						if(secure)
							response.setInputOutputConnections(secureServerConnection, secureClientConnection);
		
						if(forwardToProxy)
						{
							response.setProxy(true);
							response.setProxyHost(forwardToProxyHost);
							response.setProxyPort("" + forwardToProxyPort);
						}
						else
						{
							response.setHost(request.getHost());
							response.setPort(request.getPort());
						}
						
						if (!connectionsClosed)
						{
							try
							{	
								closeConnection = processHTTPResponse(stackDesc, response, request);	// Process the HTTP response.
								
								captureLogger.logHttpResponse(response, request, !closeConnection);
								logger.log(methodDesc, response.getHttpResponseLine() != null ? ("Captured Response:[" + response.getHTTPStatusString() + "]") : "No Response received");
								
								logger.verbose(methodDesc, "Transaction completed - Connection will be " + (closeConnection ? "closed" : "kept-alive"));
							}
							catch(WebCollatorException e)
							{	
								captureLogger.logHttpResponse(response, request, !closeConnection);
								logger.log(methodDesc, response.getHttpResponseLine() != null ? ("Captured Response:[" + response.getHTTPStatusString() + "]") : "No Response received");

								if(e.getErrorCode() == WebCollatorException.END_OF_STREAM_DURING_HEADERS)
								{
									// The input stream has ended unexpectedly while trying to read the initial response line or headers from the server.
									// Nothing will have been sent on to the client yet.
									
									response.dumpData(methodDesc);	// Send whatever we have to the client.

									throw response.hasData() ? e : new WebCollatorException("End-of-input, no data received (connection closed)");
								}
								else
									throw e;	// Just throw the exception.
							}
						}
						response = null;
					}
				}
				request = null;

			} // End of main thread loop
		}
		catch(Throwable thr)
		{
			if (logger != null)
			{
				if (thr instanceof WebCollatorException)
					logger.log(methodDesc, "Terminating due to " + thr.getClass().getSimpleName() + "(" + thr.getMessage() + ")");
				else
					logger.error(methodDesc, "Terminating due to unexpected exception", thr);
			}
		}	
		
		//methodDesc = getClass().getSimpleName() + ".run";	// Reset the methodDesc
		
		if (connectionsClosed)
			logger.log(methodDesc, WebProxyPresentationStrings.get("WEB_CAPTURE_TERMINATION_REQUESTED"));
		else
		{
			if (closeConnection)
				try{Thread.sleep(1000);}catch (InterruptedException ignore){}	// Clean-stop- just maybe give it a wee second, to give SSLReaderThreads and SSLBodyThreads a chance to finish what they're doing	// TODO make this better!
			
			closeConnections(methodDesc);
		}
		
		cleanup(methodDesc);
		
		captureProxy.deregisterConnectionThread(methodDesc, this);
		
		logger.log(methodDesc, "Completed");
		
		if (logger != captureProxy.getLogger() && logger instanceof FileLogger)
		{// The ConnectionThread has its own dedicated logger
			try{Thread.sleep(1234);}catch(Exception ignore){} // Just give it another wee second before closing the logger, just to sweep up any logging from sub-ordinate threads that might just still be running (but hopefully closing down).
			
			logger.debug(methodDesc, "Logger closed");
			((FileLogger)logger).close();
		}
	}
	
	String formulateMethodDesc(String method)
	{
		return (requestCount > 0 ? ("Transaction#" + requestCount + "_") : "") + method; 
	}
	
	String formulateMethodStackDesc(String stack, String method)
	{
		return (stack == null ? "" : (stack + ".")) + method;
	}
	
	/**
	 *	Process the HTTP request.
	 *
	 *	@param request					The HTTP request object to process.
	 *	@return is_secure_request			Is this a request for a ssl tunnel.
	 *	@throws WebCollatorException		Error!
	 */
	private boolean processHTTPRequest(String callerDesc, WebRequest request) throws WebCollatorException
	{				
		String stackDesc = formulateMethodStackDesc(callerDesc, "processHttpRequest");
		String methodDesc = formulateMethodDesc(stackDesc); 
		
		logger.log(methodDesc, "Reading next request data from " + request.inputConnection.describe() + "...");
		
		try
		{
			request.readHttpMethod(methodDesc);	// Read the first line of the HTTP request (containing the HTTP method). This does not send the bytes to the server.
			
			logger.log(methodDesc, request.getSummaryDescription());

			if(!forwardToProxy || secure)	// If NOT forwarding to a HTTP proxy.
				request.changeResource(methodDesc);	// Remove the host part of the resource, if present.
												
			request.readHttpHeaders(methodDesc);	// Read the headers.	This does not send the bytes to the server.
						
			checkCookies(methodDesc, cookies, request);	// Check cookies
												
			request.changeProxyConnectionHeader(forwardToProxy);	// Change Proxy-Connection header.
			
			if(!forwardToProxy && !secure)
				request.handleRequestAuthentication(methodDesc);
			
			if(request.isTunnelRequest())
			{// This is a request to establish a secure connection.								
				
				logger.log(methodDesc, "Secure connection required");

				if(forwardToProxy)
				{// We need to tunnel through a real HTTP proxy, which may require some credentials from the client.
					
					if(doAuthentication(methodDesc, request))	// if the "forward to" HTTP proxy requires authentication then use the client to get the credentials needed.
					{
						// The HTTP proxy requires authentication. at this point a response will have been sent to the client with a "Connection: close" header.
						// This will cause the connection to close and the authentication details will be sent with the next connection.
						// Just throw an exception to end this connection thread.
						throw new WebCollatorException("HTTP proxy \"" + forwardToProxyHost + ":" + forwardToProxyPort+ "\" requires authentication.");															
					}
				}
				
				try
				{
					goSecure(stackDesc, request.getHttpMethod().getResource(), request.getHttpMethod().getHttpVersion());
					
					clientConnection.write(methodDesc, logger, "HTTP/" + forwardToProxyVersion + " 200 Connection established\r\nProxy-Connection: Keep-Alive\r\nConnection: Keep-Alive\r\n" + (proxyInfoResponse ? proxyInfo : "") + "\r\n");

					logger.verbose(methodDesc, "Secure connection established - sent 200 response to " + clientConnection.describe());
				}
				catch (WebCollatorException wce)
				{
					clientConnection.write(methodDesc, logger, "HTTP/" + forwardToProxyVersion + " 503 Service Unavailable\r\nProxy-Connection: Close\r\nConnection: Close\r\n\r\n");
					
					logger.log(methodDesc, "Failed to establish secure connection due to " + wce.getClass().getSimpleName() + " (" + wce.getMessage() + ") - sent 503 response to " + clientConnection.describe());
					
					clientConnection.close(methodDesc, logger);

					throw wce;
				}
				
				// Success - skip the rest of this function.
				
				logger.debug(methodDesc, "Completed - Secure tunnel connection established");
				
				return true;	// An ssl connection (tunnel) request.
			}
			
			setTargetServer(methodDesc, request);	// Set the target server. This does not send the bytes to the server.
			
			logger.verbose(methodDesc, "TargetServer:[" + request.getHost() + ":" + request.getPort() + "]");
			
			request.setSendBufferSize((secure ? secureServerConnection.socket : serverConnection.socket).getSendBufferSize());	// Set the maximum size of the send buffer.
			
			try
			{
				modifyHTTPRequestHeaders(methodDesc, request);
				
				request.sendHttpRequestPart1(methodDesc);
			}	
			catch(Throwable thr)
			{
				// Do nothing because sometimes the ssl output stream throws an exception after sending the last byte of data.
				// This can result in a dangling stream/socket.
				logger.log(methodDesc, "Non-critical " + thr.getClass().getSimpleName() + " while sending first part of HTTP request to server (" + thr.getMessage() + ")");
			}			
		
			request.processHttpBody(methodDesc, false);	//process the body.
	
			checkCookies(methodDesc, cookies, request);
			
			synchronized(cookies)
			{
				cookies = captureProxy.resetToManualCookies(methodDesc, logger, cookies);
			}
		}
		catch(Throwable thr)
		{	
			if (request.hasData())
			{
				try
				{
					request.getWebBody().decode(); // If this doesn't throw an exception, then we must've received all the body, and all's probably well.
					
					// If decode works, then the decoded value will be cached in the WebBody, and subsequent calls to decode will return that cached value.
				}
				catch (WebCollatorException e)
				{
					logger.warning(methodDesc, thr.getClass().getSimpleName() + " processing Request (" + thr.getMessage() + ") - Subsequent attempt to decode request body failed (" + e.getMessage() + ")");
					logger.warning(methodDesc, request.getDataString());
				}
			}
			else
				logger.log(methodDesc, thr.getClass().getSimpleName() + " waiting for next Request (" + thr.getMessage() + ")");
			
			throw thr instanceof WebCollatorException ? (WebCollatorException)thr : new WebCollatorException(thr);
		}
		
		logger.log(methodDesc, "Completed");
		
		return false;	// Not an ssl connection request.
	}
	
	/**
	 *	Process the HTTP response.
	 *
	 *	@param response				The HTTP response object.
	 *	@param request					The HTTP request object.
	 *	@return connection_dead				Should the connection close.
	 *	@throws WebCollatorException		Error!
	 */
	private boolean processHTTPResponse(String callerDesc, WebResponse response, WebRequest request) throws WebCollatorException
	{
		String stackDesc = formulateMethodStackDesc(callerDesc, "processHTTPResponse");
		String methodDesc = formulateMethodDesc(stackDesc);
		
		boolean closeConnection = false;
		
		try
		{						
			//response.setSendBufferSize((secure ? localSecureServerSocket : clientSocket).getSendBufferSize());	// Set the maximum size of the send buffer.
			response.setSendBufferSize((secure ? secureClientConnection.socket : clientConnection.socket).getSendBufferSize());	// Set the maximum size of the send buffer.
				
			response.readHttpResponseLine(methodDesc);	// Read the first line of the response.
			
			logger.log(methodDesc, "Received response:[" + response.getHTTPStatusString() + "] from " + response.inputConnection.describe());
			
			response.readHttpHeaders(methodDesc);	// Read the headers
			
			if(captureProxy.captureToFile && !(checkIgnore(response)))			
			{				    			    
				captureLogger.logHttpRequest(methodDesc, logger, request, response, cookies);
				cookies.clear();
				
				logger.log(methodDesc, "Captured request:[" + request.getSummaryDescription() + "]");
			}
			
			if(response.getHttpResponseLine().getStatus().equals("100"))
			{
				logger.log(methodDesc, "Received response code 100 - Continuing");
				
				response.readHttpResponseLine(methodDesc);
			    
			    logger.log(methodDesc, "Received response:[" + response.getHTTPStatusString() + "] from server");
			    
			    response.readHttpHeaders(methodDesc);
			}
			
			checkCookies(methodDesc, response);
			
			response.changeConnectionHeaderToProxyConnection(forwardToProxy);
			
			if(!secure)
				response.handleResponseAuthentication(methodDesc);
			
			try	
			{
				response.sendHttpResponsePart1(methodDesc);	// Send the response-line and headers.	
			}
			catch(Throwable thr)
			{
				// Do nothing because sometimes the ssl output stream throws an exception after sending the last byte of data. This can result in a dangling stream/socket.
				logger.log(methodDesc, "Non-critical " + thr.getClass().getSimpleName() + " while sending first part of HTTP response to client (" + thr.getMessage() + ")");
			}
						
			// Check if the connection is to persist or close.
			closeConnection = shouldConnectionClose(methodDesc, request, response);
			
			// Process the body.						
			response.processHttpBody(methodDesc, closeConnection);
			
			checkCookies(methodDesc, response);
		}				
		catch(Throwable thr)
		{	
			if (response.hasData())
			{
				try
				{
					response.getWebBody().decode(); // If this doesn't throw an exception, then we must've received all the body, and all's probably well.
				}
				catch (WebCollatorException e)
				{
					logger.warning(methodDesc, thr.getClass().getSimpleName() + " processing Response (" + thr.getMessage() + ") - Subsequent attempt to decode response body failed (" + e.getMessage() + ")");
					logger.warning(methodDesc, response.getDataString());
				}
			}
			else
				logger.log(methodDesc, thr.getClass().getSimpleName() + " waiting for next Response (" + thr.getMessage() + ")");
			
			throw thr instanceof WebCollatorException ? (WebCollatorException)thr : new WebCollatorException(thr);
		}
		
		logger.log(methodDesc, "Completed");
		
		return closeConnection;
	}
	
	protected final void modifyHTTPRequestHeaders(String methodDesc, WebRequest http_request) throws WebCollatorException
	{
		methodDesc += ".modifyHTTPRequestHeaders";
		
		try
		{						
			for(int a=0; a<changeHeaders.size(); ++a)
			{								
				String change_header = changeHeaders.get(a);																
				StringTokenizer tokenizer = new StringTokenizer(change_header, ":");
				
				if(tokenizer.countTokens() >= 2)
				{							
					String change_header_name = tokenizer.nextToken();
					String change_header_value = null;
					StringBuffer temp_buffer = new StringBuffer();
					
					while(tokenizer.hasMoreTokens())
						temp_buffer.append(tokenizer.nextToken());
					
					change_header_value = temp_buffer.toString();
					
					while(change_header_value.startsWith(" "))
					{
						change_header_value = change_header_value.substring(1, change_header_value.length());
																			
						if(change_header_value.length() == 0)
						{
							change_header_value = "";
							break;
						}
					}								
					
					ArrayList<WebHeader> all_headers = http_request.getHeaders();				
					boolean header_changed = false;			
					
					for(int b=0; b<all_headers.size(); ++b)
					{										
						WebHeader header = all_headers.get(b);
						String header_name = header.getName();
						
						if(change_header_name.equalsIgnoreCase(header_name))
						{
							header_changed = true;
							header.setValue(change_header_value);
							
							logger.verbose(methodDesc, "Set request header value - [" + change_header_name + ": " + change_header_value + "]");
						}
					}
					
					if(!header_changed)
					{										
						http_request.addHeader(new WebHeader(change_header_name, change_header_value));
						
						logger.verbose(methodDesc, "Added new request header - [" + change_header_name + ": " + change_header_value + "]");
					}
				}
				else
					logger.warning(methodDesc, "Invalid header change:[" + change_header + "]");
			}
			
			http_request.configureFromHeaders(methodDesc);
		}
		catch(Throwable t)
		{
			throw t instanceof WebCollatorException ? (WebCollatorException)t : new WebCollatorException(t);
		}
	}
	
	String getProxyResponse(WebSocket proxyConnection) throws WebCollatorException
	{
		try
		{
			StringBuffer buf = new StringBuffer();						
			int b = -1;
			int len = 0;
			
			boolean blankLineFound = false;
			
			while(!blankLineFound)
			{
				try{Thread.sleep(1);}catch(InterruptedException ignore){}	// Tiny sleep
				
				if((b = proxyConnection.read()) != -1)
				{
					buf.append((char)b);
					len++;
					
					// Basically blankLineFound is considered true if the response so far ends with either '\n\n' or \n\r\n' 
					if (b == '\n')
						if (!(blankLineFound = len > 1 && buf.charAt(len-2) == '\n'))
							blankLineFound = len > 2 && buf.charAt(len-2) == '\r' && buf.charAt(len-3) == '\n';
					
					// Once the blank line is read there shouldn't be any more bytes to read.
					//if(buf.toString().endsWith("\r\n\r\n") || buf.toString().endsWith("\n\n") || buf.toString().endsWith("\r\n\n") || buf.toString().endsWith("\n\r\n"))
					if (blankLineFound)
					{
						// There shouldn't be, but if there are still bytes available on the response input stream, just read them.
						int available = proxyConnection.available();
						for(int i=0; i<available; i++)
						{
							if( (b = proxyConnection.read()) == -1)
								throw new WebCollatorException("Unexpected end-of-stream reading from " + proxyConnection.describe());
					
							buf.append((char)b);
						}
						
						break;
					}
				}
				else
					throw new WebCollatorException("Unexpected end-of-stream reading from " + proxyConnection.describe());
			}
			
			return buf.toString();
		}
		catch (Exception e)
		{
			throw e instanceof WebCollatorException ? (WebCollatorException)e : new WebCollatorException(e);
		}
	}
	
	private WebSocket connectProxy() throws IOException
	{
		Socket proxySocket = new Socket(forwardToProxyHost, forwardToProxyPort);
		return new WebSocket(proxySocket, proxySocket.getInputStream(), proxySocket.getOutputStream(), "Real-Proxy", null);
	}
	
	/**
	 *	This will handle HTTP proxy authentication when creating a tunnel
	 *	when switching to secure mode.
	 *
	 *	@param request					The HTTP request object.
	 *	@return close_conn					Boolean value to indicate if credentials are needed.	 
	 *										If this is "true" the connection thread will close and
	 *										the authentication details will be in the next connection.
	 *	@throws WebCollatorException		Error.
	 */
	protected final boolean doAuthentication(String methodDesc, WebRequest request) throws WebCollatorException
	{	
		methodDesc += ".doAuthentication";
		
		try
		{																		
			WebHeader proxyAuthorizationHeader = request.getHeader("Proxy-Authorization");
			
			if(proxyAuthorizationHeader != null)
			{								
				// The client has sent authentication details in the first HTTP request.
				// Store the authentication header for future use.
				proxyNeedsAuthentication = true;
				proxyAuthentication = proxyAuthorizationHeader.getOriginalName() + ": " + proxyAuthorizationHeader.getOriginalValue() + "\r\n";														

				// Need to check with the HTTP proxy if there is any extra "Proxy-Authentication-Info" in a response.

				WebSocket proxyConnection = connectProxy();

				proxyConnection.write(methodDesc, logger, "CONNECT " + request.getHttpMethod().getResource() + " " + request.getHttpMethod().getHttpVersion() + "\r\nProxy-Connection: Keep-Alive\r\nConnection: Keep-Alive\r\n" + proxyAuthentication + "\r\n");
				
				String response = getProxyResponse(proxyConnection);
				
				proxyConnection.close(methodDesc, logger);
				
				if (!response.equals(""))
				{
					response = response.toLowerCase();
					
					// Now check for the "Proxy-Authentication-Info" header.
					int headerIndex = response.indexOf("proxy-authentication-info:");
					if(headerIndex >= 0)
					{
						String remains = response.substring(headerIndex, response.length());
						String authenticationInfo = remains.substring(0, response.indexOf('\n') + 1);
						
						proxyInfoResponse = true;
						proxyInfo = authenticationInfo;																						
					}
				}
				else
					throw new WebCollatorException("Empty response from real HTTP proxy:[" + forwardToProxyHost + ":" + forwardToProxyPort + "]");
				
				return false;	// Authentication IS NOT required.
			}
			else
			{
				// Check if the proxy needs authentication.
				
				// Send a "CONNECT" HTTP request to the proxy
				// and see if it responds with a "HTTP/x.x 407 Unauthorized".
				
				WebSocket tempProxyConnection = connectProxy();

				tempProxyConnection.write(methodDesc, logger, "CONNECT " + request.getHttpMethod().getResource() + " " + request.getHttpMethod().getHttpVersion() + "\r\nProxy-Connection: Keep-Alive\r\nConnection: Keep-Alive\r\n\r\n");
				
				String response = getProxyResponse(tempProxyConnection);
				
				tempProxyConnection.close(methodDesc, logger);
				
				if (!response.equals(""))
				{
					response = response.toLowerCase();
					
					// Check for the "407" status code.
					int index = response.indexOf(' ') + 1;
					while(((char)response.charAt(index)) == ((char)' '))
						++index;
					String p2str = response.substring(index, response.length());
					String status = p2str.substring(0, p2str.indexOf(' '));
					
					if(status.equalsIgnoreCase("407"))
					{																				
						// Authentication IS required.
						
						//create a response that will cause the connection to close after the client has read the response.
						
						// Get the "Proxy-Authenticate" header from the response.
						int start = response.indexOf("proxy-authenticate:");
						int end = response.length();
						String proxyAuthenticateHeader = response.substring(start, end);
						int end2 = proxyAuthenticateHeader.indexOf("\n")+1;
						proxyAuthenticateHeader = proxyAuthenticateHeader.substring(0, end2);
						
						clientConnection.write(methodDesc, logger, "HTTP/" + forwardToProxyVersion + " 407 Unauthorized\r\nProxy-Connection: close\r\nConnection: close\r\n" + proxyAuthenticateHeader + "\r\n");
															
						return true;	// Authentication IS required.																		
					}
					else
					{																				
						return false;	// Authentication IS NOT required.
					}					
				}
				else
					throw new WebCollatorException("Empty response from real HTTP proxy:[" + forwardToProxyHost + ":" + forwardToProxyPort + "]");
			}								
		}
		catch(Exception e)
		{
			throw e instanceof WebCollatorException ? (WebCollatorException)e : new WebCollatorException(e);
		}
	}

	private final boolean checkIgnore(WebResponse http_response)throws Throwable
	{
		return ignoreResponseCodes.contains(http_response.getHttpResponseLine().getStatus());
	}
	
	
	/**
	 *	This function will open a secure connection to the supplied URL.
	 *	 
	 *	@param url							The URL to open a secure connection to.
	 *	@param version						The HTTP version in the request line.
	 *	@param tcb							The instance of "TrustManager" to use.
	 *	@return ssl_socket					The secure socket.
	 *	@throws WebCollatorException		Error!
	 */
	protected final SSLSocket openSecureConnection(String callerDesc, String url, String version, X509TrustManager tcb) throws WebCollatorException
	{								
		String stackDesc = formulateMethodStackDesc(callerDesc, "openSecureConnection(" + url + ")");
		String methodDesc = formulateMethodDesc(stackDesc);

		try
		{	
			SSLSocket sslSocket = null;
			
			// The url will need to be split into host/port.
			String host = url.substring(0, url.indexOf(':'));//$NON-NLS-1$
			String port_str = url.substring(url.indexOf(':')+1, url.length());//$NON-NLS-1$
			int port = Integer.parseInt(port_str);						
			
			if(forwardToProxy)
			{								
				WebSocket proxyConnection = connectProxy();
				
				proxyConnection.write(methodDesc, logger, "CONNECT " + host + ":" + port + " " + version + "\r\nProxy-Connection: Keep-Alive\r\nConnection: Keep-Alive\r\n" + (proxyNeedsAuthentication ? proxyAuthentication : "") + "\r\n");
				
				String resp = getProxyResponse(proxyConnection);
				
				if (!resp.equals(""))
				{
					resp = resp.toLowerCase();
					
					//check for the "200" status code.
					int a = resp.indexOf(' ') + 1;
					while(resp.charAt(a) == ' ')
						++a;

					String p2str = resp.substring(a, resp.length());
					String status = p2str.substring(0, p2str.indexOf(' '));
					
					if(status.equalsIgnoreCase("200"))
					{
						//overlay the tunnel socket with SSL.		

						if(secureProvider.contains("bouncycastle"))
						{
							logger.debug(methodDesc, "Using " + BouncyCastleJsseProvider.PROVIDER_NAME  + " as security provider");

							BouncyCastleJsseProvider provider = new BouncyCastleJsseProvider(new BouncyCastleProvider());
							sslSocket = (SSLSocket)getSSLSocketFactory(tcb, provider).createSocket(proxyConnection.socket, host, port, true);	
							//lets enable all that we support
							//ssl_socket.setEnabledCipherSuites(ssl_socket.getSupportedCipherSuites());
							sslSocket.setEnabledProtocols(sslSocket.getSupportedProtocols());
						}
						else
						{
							logger.debug(methodDesc, "Using default security provider");
							
							sslSocket = (SSLSocket)getSSLSocketFactory(tcb).createSocket(proxyConnection.socket, host, port, true);	
						}
					}
					else
						throw new WebCollatorException("Secure tunnel request was refused (response code " + status + ") by real HTTP proxy:[" + forwardToProxyHost + ":" + forwardToProxyPort + "]");
				}
				else
					throw new WebCollatorException("Empty response from real HTTP proxy:[" + forwardToProxyHost + ":" + forwardToProxyPort + "]");
			}
			else
			{																
				// No proxy - open a ssl socket to the target server.	
				
				if(secureProvider.contains("bouncycastle"))
				{
					logger.debug(methodDesc, "Using " + BouncyCastleJsseProvider.PROVIDER_NAME  + " as security provider");

					BouncyCastleJsseProvider provider = new BouncyCastleJsseProvider(new BouncyCastleProvider());
					Socket socket = getSSLSocketFactory(tcb, provider).createSocket();
					int CONNECT_TIMEOUT = 30000;
					socket.connect(new InetSocketAddress(host,port), CONNECT_TIMEOUT);
					sslSocket = (SSLSocket)socket;
					//ssl_socket = (SSLSocket)sock_factory.createSocket(host, port);
					//enable all protocols but not all Ciphers
					sslSocket.setEnabledProtocols(sslSocket.getSupportedProtocols());
					
				}
				else
				{
					logger.debug(methodDesc, "Using default security provider");
					
					sslSocket = (SSLSocket)getSSLSocketFactory(tcb).createSocket(host, port);
				}
			}			
			
			// The handshake on this connection could be started here but
			// don't because there are are cases when the socket will
			// stop working for some strange reason. just allow the handshake
			// to happen on the first read/write operation.

			//ssl_socket.setEnabledProtocols(m_helper.filterEnabled(ssl_socket.getEnabledProtocols(), "SSLv2"));
			sslSocket.setSoTimeout(0);
	
			if(!serverCipherSuite.equalsIgnoreCase(""))
			{
				// Try to set the cipher suite used communicating with the server.
				try
				{
					sslSocket.setEnabledCipherSuites(new String[]{this.serverCipherSuite});
				}
				catch(IllegalArgumentException iae)
				{
					logger.warning(methodDesc, "Unable to enable server cipher suite:[" + this.serverCipherSuite + "]");
				}
			}
			
			return sslSocket;
		}
		catch (Exception e)
		{
			throw e instanceof WebCollatorException ? (WebCollatorException)e : new WebCollatorException(e);
		}
	}	
	
	/**
	 *	Returns the "SSLSocketFactory" object.
	 *
	 *	@param tcb			The instance of "TrustManager" to use.
	 *	@return factory		The "SSLSocketFactory" object.
	 */	 	 	 
	protected final SSLSocketFactory getSSLSocketFactory(X509TrustManager tcb) throws WebCollatorException
	{				
		try
		{			 
			SSLContext ssl_context = SSLContext.getInstance("TLS"); 									
			
			X509KeyManager[] key_managers = new X509KeyManager[] {keyBoss};
													
			X509TrustManager[] trust_managers = new X509TrustManager[] {tcb};
													
			ssl_context.init(key_managers, trust_managers, (new SecureRandom()));
			
			return ssl_context.getSocketFactory();						
		}
		catch (Exception e)
		{
			throw e instanceof WebCollatorException ? (WebCollatorException)e : new WebCollatorException(e);
		}
	}
	
	/**
	 *	Returns the "SSLSocketFactory" object.
	 *
	 *	@param tcb			The instance of "TrustManager" to use.
	 *	@param prv			The provider of the security to use.
	 *	@return factory		The "SSLSocketFactory" object.
	 */	 	 	 
	protected final SSLSocketFactory getSSLSocketFactory(X509TrustManager tcb, Provider prv) throws WebCollatorException
	{				
		try
		{			 
			SSLContext ssl_context = SSLContext.getInstance("TLS", prv); 									

			X509KeyManager[] key_managers = new X509KeyManager[] {keyBoss};
													
			X509TrustManager[] trust_managers = new X509TrustManager[] {tcb};
													
			ssl_context.init(key_managers, trust_managers, (new SecureRandom()));
			
			return ssl_context.getSocketFactory();						
		}	
		catch (Exception e)
		{
			throw e instanceof WebCollatorException ? (WebCollatorException)e : new WebCollatorException(e);
		}
	}
	
	
	/**
	 *	This will set the target server for this connection.
	 *
	 *	@param http_request					The http request object.
	 *	@throws WebCollatorException		Error!
	 */
	protected final void setTargetServer(String methodDesc, WebRequest http_request) throws WebCollatorException
	{				
		methodDesc += ".setTargetServer";
		
		try	
		{
			//
			//the target server will be either:
			//		(a) a named proxy server.
			//		(b) specified in "Host:" header.
			//		(c) specified in the resource.
			//
			//only do this if the target server connection has not been
			//made or it has changed.
			//
			//it is possible to store a list of all the sockets to
			//each host in a request for reuse BUT this would introduce another
			//layer of possible errors. the best way to handle this is whenever
			//the target server changes, close down the old socket first.
			//
			
			//
			//set the host/port as stored in the HTTP request.
			//
			
			//
			//try to get the host/port form the "Host" http header.
			//
			String host_name = "";//$NON-NLS-1$
			String host_port = "";//$NON-NLS-1$
			WebHeader http_header = http_request.getHeader("Host");//$NON-NLS-1$
			
			if(http_header != null)
			{
				//"Host" http header is present in request.
				host_name = http_header.getValue();
				
				int temp_int = host_name.indexOf(':');//$NON-NLS-1$				
				if(((int)temp_int) != ((int)-1))
				{
					//drop the port.
					host_port = host_name.substring((temp_int+1), host_name.length());
					host_name = host_name.substring(0, temp_int);					
				}
				else
				{
					if(this.secure)
					{
						//https.
						//default to port 443.
						host_port = "443";//$NON-NLS-1$
					}
					else
					{
						//http.
						//default to port 80.
						host_port = "80";//$NON-NLS-1$
					}//if/else.
				}//if/else.	
				
				logger.verbose(methodDesc, "Found Host header - " + host_name + ":" + host_port);
			}
			else
			{
				//"Host" http header is not present.
				//get the host/port from the resource in the first request line.
				
				WebMethod http_method = http_request.getHttpMethod();
				String resource = http_method.getResource();
				host_name = resource;
				if(resource.startsWith("http://") || resource.startsWith("https://"))//$NON-NLS-1$ //$NON-NLS-2$
				{
					int temp_int_1 = resource.indexOf("//")+2;//$NON-NLS-1$
					String temp_str = resource.substring(temp_int_1, resource.length());
					
					int temp_int_2 = resource.lastIndexOf("/");//$NON-NLS-1$
					while(((int)temp_int_2) != ((int)-1))
					{
						temp_str = temp_str.substring(0, temp_int_2);
						temp_int_2 = temp_str.lastIndexOf("/");//$NON-NLS-1$
					}//while.
					
					host_name = temp_str;
				}//if.
				
				int temp_int = host_name.indexOf(':');//$NON-NLS-1$				
				if(((int)temp_int) != ((int)-1))
				{
					//drop the port.
					host_port = host_name.substring((temp_int+1), host_name.length());
					host_name = host_name.substring(0, temp_int);					
				}
				else if(resource.startsWith("https://"))//$NON-NLS-1$
				{
					//default port 443.
					host_port = "443";//$NON-NLS-1$
				}
				else
				{
					//default to port 80.
					host_port = "80";//$NON-NLS-1$
				}//if/else.	
														
				//must have the host/port by now.
				if(host_name.equals("") || host_port.equals(""))//$NON-NLS-1$ //$NON-NLS-2$
					throw new WebCollatorException("Failed to determine host/port of target server.");
				
				logger.verbose(methodDesc, "Found Host in resource - " + host_name + ":" + host_port);
				
			}//if/else.
				
			//store the target host/port in the request.
			http_request.setHost(host_name);
			http_request.setPort(host_port);
			
			//if the connection is in secure mode then don't try to change the target server.
			if(this.secure)
			{
				//ssl mode.
				//skip the rest of this function.
				return;
			}//if.
			
			//
			//set the target sockets/inputstreams/outputstreams.
			//
			
			if(!forwardToProxy) // The target server is not a proxy.
			{
				//if host/port is different from current connection, change.
				if(!forwardToProxyHost.equalsIgnoreCase(host_name) || forwardToProxyPort != Integer.parseInt(host_port))
				{
					if (!forwardToProxyHost.equals("") || forwardToProxyPort  != -1)
						logger.log(methodDesc, "Host has changed from " + forwardToProxyHost + ":" + forwardToProxyPort + " to " + host_name + ":" + host_port);

					if (serverConnection != null)
						serverConnection.close(methodDesc, logger);
					
					//change the connection.
					forwardToProxyHost = host_name;
					forwardToProxyPort = Integer.parseInt(host_port);
					
					serverConnection = new WebSocket(new Socket(forwardToProxyHost, forwardToProxyPort), BUFFER_SIZE, WebProxyPresentationStrings.SERVER_DESC, null);
					
					logger.log(methodDesc, "Created non-secure server connection to web server " + forwardToProxyHost + ":" + forwardToProxyPort + " (" + serverConnection.desc + ")");
				}
				
				http_request.setOutputConnection(serverConnection);
			}
			else	// The target server is a proxy.
			{								
				//connect to the proxy (if not already connected).
				if(serverConnection == null)
				{
					serverConnection = new WebSocket(new Socket(forwardToProxyHost, forwardToProxyPort), BUFFER_SIZE, WebProxyPresentationStrings.SERVER_DESC, null);
					
					logger.log(methodDesc, "Created non-secure server connection to proxy web server " + forwardToProxyHost + ":" + forwardToProxyPort + " (" + serverConnection.desc + ")");
				}
				
				http_request.setOutputConnection(serverConnection);

				http_request.setProxy(true);
				http_request.setProxyHost(forwardToProxyHost);
				http_request.setProxyPort("" + forwardToProxyPort);
			}
		}
		catch (Exception e)
		{
			throw e instanceof WebCollatorException ? (WebCollatorException)e : new WebCollatorException(e);
		}
	}
	
	/**
	 *	This function is used to parse a resource string to determine the target ssl
	 *	server host/port.
	 *
	 *	@param resource						The resource to parse.
	 *	@throws WebCollatorException		Error!
	 */
	protected final String parseResource(String resource)throws WebCollatorException
	{
		String url = "";//$NON-NLS-1$
		String host_name = "";//$NON-NLS-1$
		String host_port = "";//$NON-NLS-1$
		
		if(resource == null || resource.equals(""))
			throw new WebCollatorException("Unable to determine target ssl server.");

		host_name = resource;
		
		if(resource.startsWith("http://") || resource.startsWith("https://"))//$NON-NLS-1$ //$NON-NLS-2$
		{
			int temp_int_1 = resource.indexOf("//")+2;//$NON-NLS-1$
			String temp_str = resource.substring(temp_int_1, resource.length());
			
			int temp_int_2 = resource.lastIndexOf("/");//$NON-NLS-1$
			while(((int)temp_int_2) != ((int)-1))
			{
				temp_str = temp_str.substring(0, temp_int_2);
				temp_int_2 = temp_str.lastIndexOf("/");//$NON-NLS-1$
			}//while.
			
			host_name = temp_str;
		}//if.				
	
		int temp_int = host_name.indexOf(':');//$NON-NLS-1$				
		if(((int)temp_int) != ((int)-1))
		{
			//drop the port.
			host_port = host_name.substring((temp_int+1), host_name.length());
			host_name = host_name.substring(0, temp_int);					
		}
		else
		{
			//default to port 443.
			host_port = "443";//$NON-NLS-1$
		}//if/else.		
		
		url = host_name+":"+host_port;//$NON-NLS-1$
		return (url);
		
	}//function.
	
	
	/**
	 *	Go to secure mode.
	 *
	 *	@param resource						The resource.
	 *	@param version						The HTTP version in the request line.
	 *	@throws WebCollatorException		Error!
	 */
	protected final void goSecure(String callerDesc, String resource, String version) throws WebCollatorException
	{			
		String stackDesc = formulateMethodStackDesc(callerDesc, "goSecure");
		String methodDesc = formulateMethodDesc(stackDesc); 

		secure = true;		
																			
		secureServer = parseResource(resource);	//use the host/port in the resource.
		
		logger.log(methodDesc, "TargetServer:[" + secureServer + "]");
		
		//check that the required entries are in the key store.	Validate each server once per capture	
		//X509Certificate temp_server_cert = checkForCertificates(methodDesc, version);	

		String fake_alias = null;
		synchronized(WebHelperCertificates.KEYSTORE_LOCK)
		{
			if (captureProxy.fakeCertificates.containsKey(secureServer) )
			{
				fake_alias = captureProxy.fakeCertificates.get(secureServer);
				
				if (fake_alias != null)
					logger.debug(methodDesc, "Found fake certificate alias '" + fake_alias + "' for target server '" + secureServer + "' in capture session cache");
				else
					logger.warning(methodDesc, "Found null fake certificate alias for target server '" + secureServer + "' in capture session cache - secure connection already tried and failed!");
			}
			else
				fake_alias = checkForCertificates(stackDesc, version);	
		}

		if(fake_alias != null)
		{
			// Yes, the required entries are in the key store.				
			// Need to get the server certificate.
			try
			{	
				// Open a socket to the "LOCAL SSLServer".

				Socket s = new Socket("127.0.0.1", securePort);
				secureCaptureProxyConnection = new WebSocket(s, BUFFER_SIZE, "SSCP", WebHelperIO.describeSocketConnection(s, WebHelperIO.REMOTE_PORT_SSCP, securePort));
				
				logger.debug(methodDesc, "Connected to " + WebProxyPresentationStrings.SSCP_DESC + " (" + secureCaptureProxyConnection.desc + ")");
				
				try
				{
					logger.log(methodDesc, "Waiting for secure connection lock...");
					sslServerThread.awaitSecureConnectionLock(methodDesc, this, fake_alias);
					logger.log(methodDesc, "Received secure connection lock.");
					
					// Read in the raw bytes and forward to the local ssl client socket.
					// Wait for the handshake to be completed.
					// This is the (CLIENT -> PROXY) connection.
					doSecureClientHandshake(stackDesc);												
						
					// Set up a secure connection to the target server.		
					// This is the (PROXY -> SERVER) connection.
					try
					{	
						SSLSocket secureSocket = openSecureConnection(stackDesc, secureServer, version, certBoss);
						
						secureServerConnection = new WebSocket(secureSocket, BUFFER_SIZE, "Secure-Server", null);
						
						logger.debug(methodDesc, "Connected securely to target server:[" + secureServer + "] (" + secureServerConnection.desc + ")");
						
						secureSocket.addHandshakeCompletedListener(new SSLHandshakeEventHandler(logger, null, secureServerConnection.desc));
					}
					catch(IOException ioe)
					{
						throw (new WebCollatorException(ioe));
					}											
				}
				catch(InterruptedException ie)
				{
					throw new WebCollatorException(WebProxyPresentationStrings.get("WEB_CAPTURE_TERMINATION_REQUESTED"));
				}		
			}
			catch(UnknownHostException uhe)
			{						
				throw (new WebCollatorException(uhe));
			}
			catch(SocketException se)
			{						
				throw (new WebCollatorException(se));
			}
			catch(IOException ioe)
			{						
				throw (new WebCollatorException(ioe));
			}
		}
		else
		{
			logger.error(methodDesc,"Failed - Fake certificate alias is NULL for '" + secureServer + "'");
			throw new WebCollatorException("Failed to get server certificate for '" + secureServer + "'");
		}
	}			
	
	/**
	 *	This function will ensure that the required certificates are in the
	 *	key store. For each secure site there should be:
	 *
	 *				(A) 1 "trustedCertEntry" for the real server certificate.
	 *
	 *				(B) 1 "keyEntry". This is 'fake' and generated from the real
	 *					server certificate.
	 *
	 *				(C) 1 "scapa" certificate using B and signed using scapa CA
	 *
	 *	The public certificate exported from the root certificate in the key store (scapa)
	 *  should be installed in the clients (browser) trusted root certificates store.
	 *  This is so that when the client does a check on: "Issued to", "Issued by", "Valid date",
	 *	during a capture, it accepts it without prompting the user to accept it. This
	 *	will stop the multiple connections causing multiple dialog boxes appearing and
	 *	the user having to accept them all.
	 *
	 *	This will be called at the start of "goSecure()".
	 *
	 *	If (A) and (B) are present in the key store then just continue as there is
	 *	no way to detect if the client (browser) has the 'fake' certificate installed.	 	 
	 *	 
	 *	@param version						The HTTP version in the request line.
	 *	@return current_server_cert			The server certificate.
	 *	@throws WebCollatorException		Error.
	 */
	
	protected final String checkForCertificates(String callerDesc, String version) throws WebCollatorException
	{
		String stackDesc = formulateMethodStackDesc(callerDesc, "checkForCertificates(" + secureServer + ")");
		String methodDesc = formulateMethodDesc(stackDesc);

		X509Certificate currentServerCertificate = null;
		String currentServerCertificateAlias =  null;
		String fakeCertificateAlias = null;
		boolean valid = false;

		try
		{
			// Get the real server certificate from the secure server.
			boolean gotServerCertificate = false;
			
			TempTrustManager tempTrustManager = new TempTrustManager(captureProxy.webProperties);
			
			SSLSocket secureSocket = openSecureConnection(stackDesc, secureServer, version, tempTrustManager);	

			//Since version 58, Firefox implements a TLS handshake timeout with a default value of 30 seconds.
			secureSocket.setSoTimeout(30000);
			secureSocket.setUseClientMode(true);
			
			secureSocket.startHandshake();
			
			SSLSession secureSession = secureSocket.getSession();
			
			String cipherSuite = secureSession.getCipherSuite();
			
			String connectionDesc = WebHelperIO.describeSocketConnection(secureSocket);
			
			if (!cipherSuite.equalsIgnoreCase("SSL_NULL_WITH_NULL_NULL"))	//(!sslSession.isValid()) was failing even when certificate was returned??
			{
				logger.debug(methodDesc, "Connected to " + secureServer + " - CipherSuite:[" + cipherSuite + "] (" + connectionDesc + ")");
				
				currentServerCertificate = tempTrustManager.getServerCertificate();
				
				if ((gotServerCertificate = currentServerCertificate != null))
					logger.verbose(methodDesc, "Retrieved real server certificate - Subject:[" + currentServerCertificate.getSubjectDN().getName() + "], Issuer:[" + currentServerCertificate.getIssuerDN().getName() + "]");
				else
					logger.error(methodDesc, "Failed to retrieve real server certificate - SSL handshake succeeded but server certificate is null");
			}
			else
				logger.error(methodDesc, "Failed to connect to " + secureServer + " - CipherSuite:[" + cipherSuite + "] - SSL handshake failed");

			try
			{
				if (secureSession != null)
					secureSession.invalidate();
				
				if (secureSocket != null)
				{
					secureSocket.close();
					
					logger.debug(methodDesc, "Disconnected from " + secureServer + " (" + connectionDesc + ")");
				}				
			}
			catch (Exception e)
			{
				logger.warning(methodDesc, "Unexpectedly failed to close connection to " + secureServer + " due to " + e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
			}
				
			if(gotServerCertificate)
			{
				//synchronized(m_helper.getKeystoreLock())	// We need to serialise as multiple threads may be trying to create the same fake certificate
				{
					KeyStore keyStore = webHelper.getKeyStore(keyStoreFile, keyStoreType, keyStorePassword);	// Create a "KeyStore" object.
					// is server cert already there
					currentServerCertificateAlias = keyStore.getCertificateAlias(currentServerCertificate);
					if(currentServerCertificateAlias == null)
					{
						//alias is the subjectCN unless subjectCN is already used.
						currentServerCertificateAlias = webHelper.getSubjectCN((X509Certificate)currentServerCertificate);
						if(keyStore.containsAlias(currentServerCertificateAlias))							
							currentServerCertificateAlias = webHelper.getUniqueAlias(keyStore,currentServerCertificateAlias);		// then we need to add a unique key to the alias.
						// Add certificate to key store.
						webHelper.addKeyStoreEntry(methodDesc, logger, currentServerCertificate, currentServerCertificateAlias, keyStoreFile, keyStoreType, keyStorePassword);
						
						logger.verbose(methodDesc, "Real server certificate added to KeyStore under alias '" + currentServerCertificateAlias + "'");
					}
					else
						logger.verbose(methodDesc, "Real server certificate is already in KeyStore under alias '" + currentServerCertificateAlias + "'");
					
					// Is 'fake' "keyEntry" already in the key store.
					fakeCertificateAlias = (currentServerCertificateAlias.startsWith("_fake_") ? "" : "_fake_") + currentServerCertificateAlias;
					
					if(!keyStore.containsAlias(fakeCertificateAlias))	// No
					{
						try 
						{
							webHelper.generateFakeKeyEntry(methodDesc, logger, currentServerCertificate, keyStoreFile, keyStoreType, keyStorePassword, secureServer);
							
							valid = true;
							
							logger.verbose(methodDesc, "Fake server certificate added to KeyStore under alias '" + fakeCertificateAlias + "'");
						}
						catch (Exception e)
						{
							if (e instanceof WebCollatorException)
								throw (WebCollatorException)e;
							else
								logger.error(methodDesc, "Failed to generate fake server certificate under alias '" + fakeCertificateAlias + "' due to " + e.getClass().getSimpleName() + "( " + e.getMessage() + ")");
						}
					}
					else
					{
						valid = true;
						logger.verbose(methodDesc, "Fake server certificate is already in KeyStore under alias '" + fakeCertificateAlias + "'");
					}
				} 
			}
		}
		catch(KeyStoreException kse)
		{
			logger.error(methodDesc, "Failed to retreive real server certificate from KeyStore due to " + kse.getClass().getSimpleName() + "( " + kse.getMessage() + ")");
		}
		catch(IOException ioe)
		{
			logger.error(methodDesc, "Failed to retreive real server certificate from Server due to " + ioe.getClass().getSimpleName() + "( " + ioe.getMessage() + ")");
		}
		
		fakeCertificateAlias = (valid? fakeCertificateAlias : null);
		captureProxy.fakeCertificates.put(secureServer, fakeCertificateAlias);
		
		if (fakeCertificateAlias == null)
			logger.warning(methodDesc, "Security failure is now associated with connections to " + secureServer + " in the capture session cache");
		else
			logger.log(methodDesc, "Success - Connections to " + secureServer + " are now associated with fake certificate alias '" + fakeCertificateAlias + "' in the capture session cache");
		
		return fakeCertificateAlias;								
	}
	
	/**
	 *	This function will start two threads to read/write raw ssl bytes as part
	 *	of the decrypting process.
	 *	 
	 *	@throws WebCollatorException		Error!
	 */
	protected final void doSecureClientHandshake(String callerDesc) throws WebCollatorException
	{				
		String stackDesc = formulateMethodStackDesc(callerDesc, "doSecureClientHandshake");
		String methodDesc = formulateMethodDesc(stackDesc); 

		try
		{
			//open a socket to the "SSLServerSocket" which will be running in another thread.						
 			
			int port = secureCaptureProxyConnection.socket.getLocalPort();
			
			Socket s = null;
			
			while((s = sslServerThread.getSSLServerSideSocket(port)) == null)
			{
				logger.debug(methodDesc, "Waiting for secure connection back to client...");
				
				try{Thread.sleep(5);}catch(InterruptedException ignore){}	// Wee sleep
			}	
			
			secureClientConnection = new WebSocket(s, BUFFER_SIZE, "Secure-Client", WebHelperIO.describeSocketConnection(s, WebHelperIO.LOCAL_PORT_SSCP, captureProxy.secureServerPort));
						
			new SSLReaderThread(this, clientConnection, secureCaptureProxyConnection, SSLReaderThread.REMOTE_CLIENT_TYPE).start();
			new SSLReaderThread(this, secureCaptureProxyConnection, clientConnection, SSLReaderThread.LOCAL_CLIENT_TYPE).start();			
			
			logger.debug(methodDesc, "Success - " + WebProxyPresentationStrings.CLIENT_DESC + " is now connected via " + WebProxyPresentationStrings.SSCP_DESC);
		}		
		catch(Exception e)
		{						
			WebCollatorException.throwWebCollatorException(e);
		}	
	}	
	
	/**
	 *	Determine if the connection should close.
	 *
	 *	@return connection_dead		Should the connection close.
	 */
	protected final boolean shouldConnectionClose(String methodDesc, WebRequest http_request, WebResponse http_response) throws WebCollatorException
	{
		methodDesc += ".shouldConnectionClose";
		
		boolean connection_dead = false;
		
		//check if the connection is to persist or close.
		
		//
		//HTTP/1.1 request.
		//
		if(http_request != null)
			if(http_request.getHttpMethod().getHttpVersion().equalsIgnoreCase("HTTP/1.1"))//$NON-NLS-1$
				if(http_request.isCloseConnectionTransaction())
				{
					//the connection is dead so break out of loop.
					connection_dead = true;
					
					logger.verbose(methodDesc, "Connection should close, according to the HTTP/1.1 Request");
					
					return (connection_dead);
				}

		
		//
		//HTTP1.1 response.
		//
		if(http_response != null)
			if(http_response.getHttpResponseLine().getHttpVersion().equalsIgnoreCase("HTTP/1.1"))//$NON-NLS-1$
				if(http_response.isCloseConnectionTransaction())
				{
					//the connection is dead so break out of loop.
					connection_dead = true;
					
					logger.verbose(methodDesc, "Connection should close, according to the HTTP/1.1 Response");
					
					return (connection_dead);
				}
		
		
		//
		//HTTP0.9 / HTTP1.0 request.
		//
		if(http_request != null)
			if(http_request.getHttpMethod().getHttpVersion().equalsIgnoreCase("HTTP/1.0") || http_request.getHttpMethod().getHttpVersion().equalsIgnoreCase("HTTP/0.9"))
			{			
				if(!http_request.isKeepAliveTransaction())
				{
					//the connection is dead so break out of loop.
					connection_dead = true;
					
					logger.verbose(methodDesc, "Connection should close, according to the " + http_request.getHttpMethod().getHttpVersion() + " Request");
					
					return (connection_dead);
				}
				
				//HTTP0.9 / HTTP1.0 clients shouldn't send this but check anyway.					
				if(http_request.isCloseConnectionTransaction())
				{
					//the connection is dead so break out of loop.
					connection_dead = true;
					
					logger.verbose(methodDesc, "Connection should close, according to the " + http_request.getHttpMethod().getHttpVersion() + " Request");
					
					return (connection_dead);
				}
			}

				
		//
		//HTTP0.9 / HTTP1.0	response.
		//
		if(http_response != null)
			if(http_response.getHttpResponseLine().getHttpVersion().equalsIgnoreCase("HTTP/1.0") || http_response.getHttpResponseLine().getHttpVersion().equalsIgnoreCase("HTTP/0.9"))
			{			
				if(!http_response.isKeepAliveTransaction())
				{
					//the connection is dead so break out of loop.
					connection_dead = true;
					
					logger.verbose(methodDesc, "Connection should close, according to the " + http_request.getHttpMethod().getHttpVersion() + " Response");
					
					return (connection_dead);
				}
				
				//HTTP0.9 / HTTP1.0 servers shouldn't send this but check anyway.
				if(http_response.isCloseConnectionTransaction())
				{
					//the connection is dead so break out of loop.
					connection_dead = true;
					
					logger.verbose(methodDesc, "Connection should close, according to the " + http_request.getHttpMethod().getHttpVersion() + " Response");
					
					return (connection_dead);
				}
			}
		
		connection_dead = false;
		
		logger.verbose(methodDesc, "Connection should be kept-alive");
		
		return (connection_dead);
		
	}	
	
	private final void checkCookies(String methodDesc, WebResponse hr)
	{
		methodDesc += ".checkCookies";
		
	    try
	    {
			String s = hr.getHeadersString();	//hr.getMainBufferString();					        
			Pattern p = Pattern.compile("\\r?\\n?Set-Cookie:\\s*([^=]*)", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
			Matcher m = p.matcher(s);
						
			while(m.find())
				if (captureProxy != null && m.groupCount() == 1)
					captureProxy.addSetCookie(methodDesc, logger, m.group(1));
		}
	    catch(Throwable thr)
	    {
	        thr.printStackTrace();
	    }
	}		
	
	private final void checkCookies(String methodDesc, HashMap<String, String>	map, WebRequest hr)
	{
		methodDesc += ".checkCookies";
		
	    try
	    {
			String s = hr.getHeadersString();	//hr.getMainBufferString();			
			String s2 = null;
			String s3 = null;
			String c_str = "\ncookie:";//$NON-NLS-1$
			int length1 = s.length();
			int length2 = 0;
			int index1 = 0;
			int index2 = 0;
			int index3 = 0;
			
			if((index1=s.toLowerCase().indexOf(c_str)) == -1)
			{
			    return;
			}
			
			if((index2 = (index1+c_str.length()+1)) >= length1)
			{
			    return;
			}
			
			s2 = s.substring(index2,
							 length1);			
			length2 = s2.length();
			
			while((s2.charAt(index3) != '\r') && (s2.charAt(index3) != '\n'))
			{
			    index3++;
			    
			    if(index3 >= length2)
			    {
			        return;
			    }
			}
			
			s3 = s2.substring(0,
							  index3);					
			Pattern p = Pattern.compile("[;,]?\\s*([^=]*)=([^,;]*)",//$NON-NLS-1$
										(Pattern.CASE_INSENSITIVE | Pattern.DOTALL));
			Matcher m = p.matcher(s3);
						
			while(m.find())
			{		
				//System.out.println("Cookie in Request:[" + m.group(1) + "][" + m.group(2) + "]");
				
				if(!map.containsKey(m.group(1)))
			    {	
					//System.out.println("Adding Request Cookie:[" + m.group(1) + "][" + m.group(2) + "]");
					
					map.put(m.group(1),	m.group(2));
					
					logger.verbose(methodDesc, "Cookie:[" + m.group(1) + "=" + m.group(2) + "] - Added to cookie-jar");
			    }
				else
					logger.verbose(methodDesc, "Cookie:[" + m.group(1) + "=" + m.group(2) + "] - Already in cookie-jar");
				/*
				else
				{
					if (map.get(m.group(1)).equals(m.group(2)))
					{
						map.remove(m.group(1));
					}
					else
					{
						map.remove(m.group(1));
						map.put(m.group(1),	m.group(2));
					}
				}
				*/
			}						
		}
	    catch(Throwable thr)
	    {
	        thr.printStackTrace();
	    }
	}
	
	public final synchronized boolean registerSSLReaderThread(String methodDesc, SSLReaderThread sslReaderThread)
	{
		methodDesc += ".registerSSLReaderThread";
		
		if(sslReaderThread != null)
		{
			if (!connectionsClosed)
			{
				sslReaderThreads.add(sslReaderThread);
			
				logger.debug(methodDesc, "Registered thread '" + sslReaderThread.getName() + "'");
				
				return true;
			}
			else
				logger.debug(methodDesc, "Registration of thread '" + sslReaderThread.getName() + "' denied - Connection has been closed");
		}
			
		return false;
	}

	public final void deregisterSSLReaderThread(String methodDesc, SSLReaderThread sslReaderThread)
	{
		if(sslReaderThread != null)
		{
			sslReaderThreads.remove(sslReaderThread);
			
			logger.debug(methodDesc + ".deregisterSSLReaderThread", "De-registered thread '" + sslReaderThread.getName() + "'");
		}
	}

	public final synchronized boolean registerSSLBodyThread(String methodDesc, SSLBodyThread sslBodyThread)
	{
		methodDesc += ".registerSSLBodyThread";
		
		if(sslBodyThread != null)
		{
			if (!connectionsClosed)
			{
				sslBodyThreads.add(sslBodyThread);
				
				logger.debug(methodDesc, "Registered thread '" + sslBodyThread.getName() + "'");
				
				return true;
			}
			else
				logger.debug(methodDesc, "Registration of thread '" + sslBodyThread.getName() + "' denied - Connection has been closed");
		}
		return false;
	}

	public final void deregisterSSLBodyThread(String methodDesc, SSLBodyThread sslBodyThread)
	{
		if(sslBodyThread != null)
		{
			sslBodyThreads.remove(sslBodyThread);
		
			logger.debug(methodDesc + ".deregisterSSLBodyThread", "De-registered thread '" + sslBodyThread.getName() + "'");
		}
	}
	
	public final synchronized void closeConnections(String methodDesc)
	{
		methodDesc += ".closeConnections";
		
		if (connectionsClosed)
			logger.debug(methodDesc, "Connections already closed");
		else
		{
			connectionsClosed = true;
			
			if(secure)
			{		
				/*
	 			try
				{												
					//loop until the last block of bytes has been read off the "remote ssl server" input stream.				
					while(remoteSecureInputStream.available() != 0)
					{
						logger.debug(methodDesc, "Waiting until all data on secure " + SSLServerThread.class.getSimpleName() + " connection has been read...");
						
						try {Thread.sleep(10);}catch(Throwable ignore){}	// Tiny sleep
					}												
				}
				catch(Throwable ignore){}
				*/
				
				if (secureServerConnection != null)
					secureServerConnection.close(methodDesc, logger);

				// At this point no more decrypted bytes will be sent from the server back to the client so just close the output to the "local ssl socket".
				// This socket does the encryption and then the two "SSLReaderThreads" send the raw encrypted bytes back to the client. 
				
				// Since this "cleanup()" method has been called there has either been an error OR the connection is to close.
				// In either case the "local ssl output" stream is not needed anymore and can be closed.
				
				// This is needed because the "SSLReaderThread" threads check if either the client input stream or the "local ssl input" has closed.
				// When this happens the "SSLReaderThread.cleanup()" is called.
				// In most cases the client (the browser) closes the stream but sometimes not, therefore just close this stream down to allow a proper cleanup.
	
	 			try
				{												
					//loop until the last block of bytes has been read off the "local ssl client" input stream.				
					//while(localSecureClientInputStream.available() != 0)
	 				while(secureCaptureProxyConnection.in.available() != 0)
					{
						logger.debug(methodDesc, "Waiting until all data on secure " + SSLServerThread.class.getSimpleName() + " connection has been read...");
						
						try {Thread.sleep(10);}catch(Throwable ignore){}	// Tiny sleep
					}												
				}
				catch(Throwable ignore){}
	 			
	 			if (secureClientConnection != null)
	 				secureClientConnection.close(methodDesc, logger);
				
				if (sslServerThread.releaseSecureConnectionLock(methodDesc, this))
					logger.log(methodDesc, "Released the KeyBoss lock (owned by this " + getClass().getSimpleName() + ")");
			}
			else
			{	
				if (clientConnection != null)
					clientConnection.close(methodDesc, logger);
			}		
			
			if (serverConnection != null)
				serverConnection.close(methodDesc, logger);
		}
	}
	
	/**
	 *	Do some cleaning up.
	 */
	@SuppressWarnings("deprecation")
	public final synchronized void cleanup(String methodDesc)
	{
		methodDesc += ".cleanup";
		
		try
		{
			// Make sure all the "SSLBodyThread" threads are destroyed.
			
			SSLBodyThread sslBodyThread = null;
			
			while (sslBodyThreads.size() > 0)
			{
				if((sslBodyThread = sslBodyThreads.get(0)) != null)
				{
					if (sslBodyThread.isAlive())
					{
						sslBodyThread.interrupt();	// Note: this doesn't actually do anything (we rely on sockets closing to terminate the threads) 

						logger.debug(methodDesc, "Waiting (up to 3 seconds) for " + sslBodyThread.getName() + " to complete");

						try
						{
							sslBodyThread.join(3000);
							
							logger.debug(methodDesc, sslBodyThread.getName() + " terminated cleanly");
						}
						catch(InterruptedException e)
						{
							sslBodyThread.cleanup(methodDesc);
							
							sslBodyThread.stop();
							
							try{sslBodyThread.join(1234);}catch (InterruptedException ignore){}
							
							logger.warning(methodDesc, "Force-terminated " + sslBodyThread.getName());
						}
					}
					
					sslBodyThreads.remove(sslBodyThread);
				}
			}
		}
		catch(Throwable ignore){}

		try
		{
			// Make sure all the "SSLReaderThread" threads are destroyed.
			
			SSLReaderThread sslReaderThread = null;
			
			while (sslReaderThreads.size() > 0)
			{
				if((sslReaderThread = sslReaderThreads.get(0)) != null)
				{
					if (sslReaderThread.isAlive())
					{
						//sslReaderThread.interrupt();	// Note: this doesn't actually do anything (we rely on sockets closing to terminate the threads)
						
						sslReaderThread.closeConnections(methodDesc + "::" + sslReaderThread.getName());
						
						logger.debug(methodDesc, "Waiting, up to 3 seconds, for " + sslReaderThread.getName() + " to complete");
						
						try
						{
							sslReaderThread.join(3000);
							
							logger.debug(methodDesc, sslReaderThread.getName() + " terminated cleanly");
						}
						catch(InterruptedException e)
						{
							sslReaderThread.stop();
							
							try{sslReaderThread.join(1234);}catch (InterruptedException ignore){}
							
							logger.warning(methodDesc, "Force-terminated " + sslReaderThread.getName());
						}
					}
					
					sslReaderThreads.remove(sslReaderThread);
				}
			}	
		}
		catch(Throwable ignore){}			
		
		try
		{
			captureLogger = null;
			sslServerThread = null;
		}							
		catch(Throwable ignore){}
		
		logger.log(methodDesc, "Completed");
	}
}