package com.scapatech.web.collator.proxy;

import java.io.File;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

import com.scapatech.testeditor.properties.WebPropertyManager;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.logger.FileLogger;
import com.scapatech.utils.logger.Logger;
import com.scapatech.web.collator.WebCollatorException;

/**
 *	This object will wait for client (browser) connections on the specified port and handle each in a dedicated thread.
 */
public class WebProxyServer extends Thread
{
	public static final String 		m_DEFAULT_HTTP_CAPTURE_PORT = "18181";
	public static final String		DEFAULT_CAPTURE_DIR = "C:\\ProgramData\\Scapa\\Web\\Capture";
	
	public static final String 		m_DEFAULT_TARGET_SERVER_HTTP_VERSION = "1.1";
	public static final String 		m_DEFAULT_CLIENT_HTTP_VERSION = "1.1";		
	
	int	capturePort = defaultCapturePort();
	
	FileLogger	logger;		// Debug logger (logs detailed progress of capture - for debugging)  
	boolean		myLogger; 	// If this creates its own debug logger, then it must also close it.
	
	LogManager	captureLogger;	// Capture logger (logs all requests/responses to file - for later analysis by Scapa mediators).
	boolean		captureToFile;
	boolean		captureLogFilePerConnection;
	boolean		captureImages;
	String		captureRootDir;
	String		captureName = "trace";
	String		captureDirectory;
	
	boolean	captureBackChannelApi;
	boolean	autoUrlEncodeGETs;
	boolean	autoUrlEncodePOSTs;
	boolean	autoUrlEncodeCookies;
	boolean	autoUrlEncodeMinimal = true;
	boolean	gunzipResponses = true;
	
	boolean	useRealProxy = false;
	String 	realProxyHost = "";
	int		realProxyPort = -1;

	WebProperties	webProperties;
	
	ServerSocket	serverSocket;

	SSLServerThread	secureServerThread;
	int 			secureServerPort = -1;

	HashMap<String,String> 	fakeCertificates = new HashMap<String, String>();
	
	private ArrayList<String>	cookies = new ArrayList<String>();

	ArrayList<ConnectionThread> connectionThreads = new ArrayList<ConnectionThread>();	// We keep references to the ConnectionThreads so we can clean them up at the end.
	long connectionCount = 0;
	
	boolean stopped;

	public WebProxyServer(FileLogger logger)
	{
		super(WebProxyServer.class.getSimpleName());
		
		if ((myLogger = logger == null))
		{
			this.logger = new FileLogger(getClass().getSimpleName());
			this.logger.setLogLevel(Integer.parseInt(Utilities.getEnvironmentVariable("SCAPA_WEBPROXYSERVER_LOGLEVEL", "" + Logger.ERROR)));
		}
		else
			this.logger = logger;
	}
	
	public WebProxyServer()
	{
		super(WebProxyServer.class.getSimpleName());
		
		logger = new FileLogger(getClass().getSimpleName());
		logger.setLogLevel(Integer.parseInt(Utilities.getEnvironmentVariable("SCAPA_WEBPROXYSERVER_LOGLEVEL", "" + Logger.ERROR)));
		myLogger = true;
	}

	public WebProxyServer(FileLogger fileLogger, String captureName, String [] removees, WebProperties webProperties) throws WebCollatorException
	{
		this(fileLogger);
		
		String methodDesc = getClass().getSimpleName() + ".constructor";
		
		logger.log(methodDesc, "Capture-Name:[" + captureName + "], Removees-Size:[" + removees.length + "]");
		
		this.captureName = captureName;
		this.webProperties = webProperties;
		
		try
		{
			openPropertiesFile();
			
			validateKeyStore();

			if(captureToFile)
				setHTTPDebugDirectory();
			
			// Create and start the capture logger
			captureLogger = new LogManager(logger,
										   useRealProxy,
										   realProxyHost,
										   String.valueOf(realProxyPort),
										   captureToFile,
										   captureToFile ? getHTTPDebugDirectory() : null,
										   removees,
										   captureImages,
										   captureBackChannelApi,
										   autoUrlEncodeGETs,
										   autoUrlEncodePOSTs,
										   autoUrlEncodeCookies,
										   autoUrlEncodeMinimal,
										   gunzipResponses);

			// Create and start the main capture-proxy server socket
			try
			{
				serverSocket = new ServerSocket(capturePort);	// Try to start a ServerSocket on specified port.
			}
			catch(IOException ioe)
			{
				serverSocket = new ServerSocket(0);	// Cannot start on the specified port, so use any free port.
				
				logger.warning(methodDesc, "Unable to start main Scapa Capture Proxy server socket on specified port: " + capturePort + " " + ioe.getClass().getSimpleName() + "(" + ioe.getMessage() + ") - Port: " + (capturePort = serverSocket.getLocalPort()) + " used instead." );
			}
			serverSocket.setSoTimeout(0);

			// Create and start the secure capture-proxy 
			secureServerThread = new SSLServerThread(logger, webProperties);
			secureServerPort = secureServerThread.getSSLPort();
			secureServerThread.start();
		}
		catch(Exception e)
		{
			throw e instanceof WebCollatorException ? (WebCollatorException)e : new WebCollatorException(e);
		}
	}
	
	void openPropertiesFile() throws WebCollatorException
	{
		PropertyManager props = new PropertyManager(webProperties);
		
		String tmp = null;
		
		if(myLogger && (tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.DEBUG_LOG_LEVEL)) != null)
			try
			{
				logger.setLogLevel(Integer.parseInt(tmp));
			}
			catch (NumberFormatException e)
			{
				throw new WebCollatorException("Invalid Property '" + WebPropertyManager.DEBUG_LOG_LEVEL + "' - " + e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
			}

		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.DEBUG_LOG_FILE_PER_CONNECTION)) != null)
			captureLogFilePerConnection = tmp.equalsIgnoreCase("ON");

		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.HTTP_CAPTURE_PORT)) != null && !tmp.equals(""))
			try
			{
				capturePort = Integer.parseInt(tmp);
			}
			catch (NumberFormatException e)
			{
				throw new WebCollatorException("Invalid Property '" + WebPropertyManager.HTTP_CAPTURE_PORT + "' - " + e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
			}
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.TARGET_PROXY_HOST)) != null && !tmp.equals(""))
		{
			realProxyHost = tmp;
			
			if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.TARGET_PROXY_PORT)) != null && !tmp.equals(""))
			{
				try
				{
					realProxyPort = Integer.parseInt(tmp);
					
					useRealProxy = true;
				}
				catch (NumberFormatException e)
				{
					throw new WebCollatorException("Invalid Property '" + WebPropertyManager.TARGET_PROXY_PORT + "' - " + e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
				}
			}
		}
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.DEBUG_CAPTURE_TO_FILE)) != null)
			captureToFile = tmp.equalsIgnoreCase("ON");

		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.DEBUG_IMAGES)) != null)
			captureImages = tmp.equalsIgnoreCase("ON");
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.GUNZIP_RESPONSES)) != null)
			gunzipResponses = tmp.equalsIgnoreCase("ON");
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.BACKCHANNEL_API)) != null)
			captureBackChannelApi = tmp.equalsIgnoreCase("ON");

		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.AUTO_URLENCODE_GETS)) != null)
			autoUrlEncodeGETs = tmp.equalsIgnoreCase("ON");
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.AUTO_URLENCODE_POSTS)) != null)
			autoUrlEncodePOSTs = tmp.equalsIgnoreCase("ON");
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.AUTO_URLENCODE_COOKIES)) != null)
			autoUrlEncodeCookies = tmp.equalsIgnoreCase("ON");
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.AUTO_URLENCODE_MINIMAL)) != null)
			autoUrlEncodeMinimal = tmp.equalsIgnoreCase("ON");
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.DEBUG_FILE_URI_CAPTURE)) != null)
			captureRootDir = tmp;
	}
	
	public void run()
	{
		String methodDesc = getClass().getSimpleName() + ".run";
		
		try
		{
			captureLogger.startup();
			
			logger.log(methodDesc, WebProxyPresentationStrings.SCP_DESC + " (" + WebProxyPresentationStrings.SCP_ACRON + ") started - Waiting for connection requests on port " + capturePort + " (" + WebHelperIO.describeServerSocket(serverSocket, WebProxyPresentationStrings.SCP_ACRON) + ")");
			
			while(!stopped)
			{
				Socket clientSocket = serverSocket.accept();	// Wait for connection.

				if(!stopped)
				{
					clientSocket.setSoTimeout(0);

					String connectionName = "Connection#" + ++connectionCount;
					
					WebSocket clientConnection = new WebSocket(clientSocket, ConnectionThread.BUFFER_SIZE, WebProxyPresentationStrings.CLIENT_DESC, WebHelperIO.describeSocketConnection(clientSocket, WebHelperIO.LOCAL_PORT_SCP, capturePort));
					
					logger.log(methodDesc, "Received connection request - New connection '" + connectionName + "' (" + clientConnection.desc + ")");
					
					new ConnectionThread(this, captureLogger, connectionName, connectionCount, clientConnection, secureServerPort, secureServerThread, captureToFile).start();
				}
				else
					logger.log(methodDesc, "Terminating on request");
			}
		}
		catch(Throwable e)
		{
			logger.error(methodDesc, "Unexpected " + e.getClass().getSimpleName(), e);
			e.printStackTrace();
		}
		
		cleanup(methodDesc, false);
		
		if (myLogger)
		{
			logger.log(methodDesc, "Completed - Closing logger");
			logger.close();
		}
		else
			logger.log(methodDesc, "Completed");
	}
	
	void validateKeyStore() throws WebCollatorException
	{
		KeyBoss keyBoss = new KeyBoss(logger, webProperties);
		keyBoss.checkForKeyStore();
		//keyBoss.checkKeyStore();	//AA we check that a real certificate is NOT in the keystore before adding it and creating a fake one so this should be redundant now
		keyBoss.checkForRoot();
	}

	public static int defaultCapturePort()
	{
		return Integer.parseInt(m_DEFAULT_HTTP_CAPTURE_PORT);
	}
	
	public Logger getLogger()
	{
		return logger;
	}

	public final int getPort()
	{
		return capturePort;
	}

	public LogManager getLogManager()
	{
		return captureLogger;
	}
	
	public final boolean getDebugToFile()
	{
		return captureToFile;
	}

	public final String getHTTPDebugDirectory()
	{
		return captureDirectory;
	}

	protected final void setHTTPDebugDirectory() throws WebCollatorException
	{
		try
		{
			if(captureRootDir == null)
				throw new WebCollatorException("Root debug directory not set");

			String file_uri = null;
			boolean file_ok = false;
			File new_file = null;
			int x = 1;

			while(!file_ok)
			{
				StringBuffer path_str_buffer= new StringBuffer();
				path_str_buffer.append(captureRootDir);
				
				if (!(captureRootDir.endsWith("\\") || captureRootDir.endsWith("/")))
					path_str_buffer.append("\\");
				
				path_str_buffer.append(captureName + "_");//$NON-NLS-1$
				path_str_buffer.append(String.valueOf(x));
				file_uri = path_str_buffer.toString();

				new_file = new File(file_uri);

				if(!new_file.exists())
					file_ok = true;
				else
					++x;
			}

			captureDirectory = file_uri;
		}
		catch(Throwable thr)
		{
			throw thr instanceof WebCollatorException ? (WebCollatorException)thr : new WebCollatorException(thr);
		}
	}

	public final void addSetCookie(String methodDesc, Logger logger, String n)
	{
	    try
	    {	   
		    synchronized(cookies)
		    {
		    	if(!cookies.contains(n))
			    {				        
					cookies.add(n);
					
					logger.verbose(methodDesc, "Cookie:[" + n + "] - Added to cookie-jar");
			    }
			    else
			    	logger.verbose(methodDesc, "Cookie:[" + n + "] - Already in cookie-jar");
		    }
	    }
	    catch(Throwable thr)
	    {
	        thr.printStackTrace();
	    }
	}		

	public final HashMap<String, String> resetToManualCookies(String methodDesc, Logger logger, HashMap<String, String> cookiesIn)
	{
		methodDesc += ".resetToManualCookies";
		
	    HashMap<String, String> cookiesOut = new HashMap<String, String>();
	    
       	logger.verbose(methodDesc, "Cookie-jar emptied");

       	try
	    {
	        String key = null;

	        Iterator<String> itchy = cookiesIn.keySet().iterator();
	        
	        while(itchy.hasNext())
				if(!cookies.contains(key = itchy.next()))
				{
					String value = cookiesIn.get(key);
					cookiesOut.put(key, value);
				    
				    logger.verbose(methodDesc, "Cookie:[" + key + "=" + value + "] - Added to cookie-jar");
				}
	    }
	    catch(Throwable thr)
	    {
	    	logger.warning(methodDesc, "Unexpected " + thr.getClass().getSimpleName() + " (" + thr.getMessage() + ")");
	    }
	    
		return cookiesOut;
	}
	
	// The 2 secure reader threads and 2 secure body threads all register and de-register themselves with their parent ConnectionThread
	// so that the ConnectionThread can make sure they are all terminated as part of its own cleanup routine.
	
	public final void registerConnectionThread(String methodDesc, ConnectionThread connectionThread)
	{
		if(connectionThread != null)
		{
			synchronized(connectionThreads)
			{
				connectionThreads.add(connectionThread);
			}
			
			logger.debug(methodDesc + ".registerConnectionThread", "Registered thread '" + connectionThread.getName() + "'");
		}
	}

	public final void deregisterConnectionThread(String methodDesc, ConnectionThread connectionThread)
	{
		if(connectionThread != null)
		{
			synchronized(connectionThreads)
			{
				connectionThreads.remove(connectionThread);
			}
			
			logger.debug(methodDesc + ".deregisterConnectionThread", "De-registered thread '" + connectionThread.getName() + "'");
		}
	}
	
	/**
	 *	Thread safe method of printing information to the screen.
	 *
	 *	@param msg		Message to print on screen.
	 */
	public static final void toScreen(String msg)
	{
		synchronized(System.out)
		{
			synchronized(System.err)
			{
				System.out.print(msg);
				System.out.flush();
			}
		}		
	}
	
	/**
	 *	This will cause the thread to end after the next connection is made.
	 */
	public final void endThread()
	{
		logger.log(getClass().getSimpleName() + ".endThread", WebProxyPresentationStrings.get("WEB_CAPTURE_TERMINATION_REQUESTED"));
		stopped = true;
	}
	
	/**
	 *	This will do some cleaning up.
	 */
	public final synchronized void cleanup(String methodDesc, boolean closeLogger)
	{
		methodDesc += ".cleanup";
		
		try
		{
			// We need to cleanup all the ConnectionThreads.
			//
			// This cannot be done as cleanly as in the other threads (the server socket threads).
			// Needs to be done by force.
			
			ConnectionThread connectionThread = null;
			
			// First kill all the connections, which should trigger all the ConnectionThreads to stop
			synchronized(connectionThreads)
			{
				for (int i=0; i<connectionThreads.size(); i++)
				{
					if ((connectionThread = connectionThreads.get(i)).isAlive())
					{
						connectionThread.closeConnections(methodDesc + "::" + connectionThread.getName());	// We're mostly depending on closing sockets to trigger thread termnination, mostly
						connectionThread.interrupt();	// Interrupt the ConnectionThread as well, just in case it is doing a Thread.sleep or similar
						
						logger.debug(methodDesc, connectionThread.getName() + " is still running - closed its connections to trigger termination.");
					}
				}
			}
			
			// Give it a wee second...
			try{Thread.sleep(1234);}catch(InterruptedException ignore){}
			
			int WAIT_SECS = 5;
			
			// Then do what we can with any threads that are still running (ideally there shouldn't be any).
			while (connectionThreads.size() > 0)
			{
				if((connectionThread = connectionThreads.get(0)) != null)
				{
					if (connectionThread.isAlive())
					{
						try
						{
							logger.debug(methodDesc, connectionThread.getName() + " is still running - Waiting (up to " + WAIT_SECS + " seconds) for thread to finish cleanly");
							
							try
							{
								connectionThread.join(WAIT_SECS * 1000);
								
								logger.debug(methodDesc, connectionThread.getName() + " finished cleanly");
							}
							catch(InterruptedException e)
							{
								connectionThread.stop();
								
								try{connectionThread.join(123);}catch (InterruptedException ignore){}
								
								if (connectionThread.isAlive())
									logger.warning(methodDesc, connectionThread.getName() + " is still running - Forced termination failed.");
								else
									logger.warning(methodDesc, connectionThread.getName() + " did not finish cleanly and was forcibly-terminated.");
							}
						}
						catch(Throwable thr)
						{
							logger.log(methodDesc, "Unexpected " + thr.getClass().getSimpleName() + " terminating " + connectionThread.getName() + " (" + thr.getMessage() + ")");
						}
					}
					
					connectionThreads.remove(connectionThread);
				}
			}
		}
		catch(Throwable ignore){}

		try
		{
			if(this.serverSocket != null)
			{
				String sockDesc = WebHelperIO.describeServerSocket(serverSocket, WebProxyPresentationStrings.SCP_ACRON);
				
				this.serverSocket.close();
				
				logger.debug(methodDesc, "Closed server socket (" + sockDesc + ")");
				
				this.serverSocket = null;
			}
		}
		catch(Throwable ignore){}

		if(this.secureServerThread != null)
		{
			try
			{
				//try a clean shutdown of ssl thread.

				//set the ssl thread to end.
				this.secureServerThread.endThread();

				//open a socket to stop the blocking on "accept()".
				new Socket("127.0.0.1", this.secureServerPort);//$NON-NLS-1$

				//wait for the thread to end.
				int temp_count = 0;
				while(this.secureServerThread.isAlive())
				{
					try{Thread.sleep(1);}catch(InterruptedException ignore){}	// Tiny sleep

					//limit this loop.
					if( ((int)temp_count) >= ((int)2000) )
					{
						break;
					}//if.

					++temp_count;
				}//while.
			}
			catch(Throwable thr)
			{
				//don't care if something happens here.
			}//try/catch.

			//did clean shutdown of ssl thread work.
			if(this.secureServerThread.isAlive())
			{
				//no it's ALIVE!!!

				try
				{
					this.secureServerThread.interrupt();
					this.secureServerThread.cleanup();
					
					logger.debug(methodDesc, "Waiting (up to 3 seconds) for " + secureServerThread.getName() + " to complete");
					
					secureServerThread.join(3000);
				}
				catch(Throwable thr)
				{
					logger.log(methodDesc, "Unexpected " + thr.getClass().getSimpleName() + " terminating " + secureServerThread.getName() + " (" + thr.getMessage() + ")");
				}//try/catch.
			}//if.

			this.secureServerThread = null;
		}//if.

		try
		{
			if(captureLogger != null)
			{
				captureLogger.cleanup();
				captureLogger = null;
			}
		}
		catch(Throwable ignore){}
		
		logger.log(methodDesc, "Completed");
		
		if (myLogger && closeLogger)
		{
			//logger.warning(methodDesc, "Completed - *** Should really be closing logger here ***");
			logger.debug(methodDesc, "Logger closed");
			logger.close();
		}
			
	}
	
	public static final void main(String[] args)
	{
		Utilities.setStdPath(Utilities.getEnvironmentVariable(Utilities.SCAPA_ROOT_ENVAR, null));
		
		try
		{
			WebProxyServer captureProxy = new WebProxyServer(null, "testcomponent", new String[]{""}, new WebProperties());
			
			captureProxy.start();

			toScreen(WebProxyServer.class.getSimpleName() + " started and listening on: localhost:" + captureProxy.getPort() + "\n");

			captureProxy.join();
		}
		catch(Throwable thr)
		{
			thr.printStackTrace();
		}
	}
}