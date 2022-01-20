package com.scapatech.web.collator.proxy;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

import com.scapatech.testeditor.properties.WebPropertyManager;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.iui.properties.UIIntegerProperty;
import com.scapatech.utils.logger.FileLogger;
import com.scapatech.utils.logger.Logger;
import com.scapatech.web.collator.WebCollatorException;

public class WebProxyServerController
{
	static final short STOP = 0;
	static final short TIMER = 1;
	static final short GET_PORT = 2;
	static final short GET_CAPTURE_LOG_DIR = 3;
	
	FileLogger logger;
	
	public static final void main(String[] args)
	{
		Utilities.setStdPath(Utilities.getEnvironmentVariable(Utilities.SCAPA_ROOT_ENVAR, null));
		
		new WebProxyServerController().run(Integer.parseInt(args[0]), args[1], args[2], args[3]);
	}
	
	public void run(int controlPort, String componentName, String removees, String configuration)
	{
		String methodDesc = getClass().getSimpleName() + ".run";
		
		WebProperties webProperties = null;
		WebProxyServer webProxyServer = null;
		Socket sniffServiceSocket = null;
		DataOutputStream sniffServiceOut = null;
		DataInputStream sniffServiceIn = null;
		
		boolean running = true;
		
		logger = new FileLogger(WebProxyServer.class.getSimpleName());
		logger.setLogLevel(Integer.parseInt(Utilities.getEnvironmentVariable("SCAPA_WEBPROXYSERVER_LOGLEVEL", "" + Logger.ERROR)));

		if (configuration != null)
		{
			try
			{
				webProperties = new WebProperties(configuration);
				
				logger.setLogLevel(((UIIntegerProperty)webProperties.getUIProperty(WebPropertyManager.DEBUG_LOG_LEVEL)).getValue());
				
				logger.log(methodDesc, "Started");
				
				webProperties.logProperties(methodDesc, logger);
			}
			catch (Throwable t)
			{
				running = false;
				logger.error(methodDesc, "Failed to open configuration:[" + configuration + "]", t);
			}
		}
		else
			logger.log(methodDesc, "Started");

		if (running)
		{
			try
			{
				logger.debug(methodDesc, "Create new " + WebProxyServer.class.getSimpleName());
				
				webProxyServer = new WebProxyServer(logger, componentName, new Removees(removees).removees, webProperties);
				
				logger.debug(methodDesc, "Start " + webProxyServer.getClass().getSimpleName());
				
				webProxyServer.start();
				
				logger.debug(methodDesc, "Connect back to control-harness on port " + controlPort);
				
				sniffServiceSocket = new Socket("127.0.0.1", controlPort);
				sniffServiceOut = new DataOutputStream(sniffServiceSocket.getOutputStream());
				sniffServiceIn = new DataInputStream(sniffServiceSocket.getInputStream());
							
				while(running)
				{
					logger.debug(methodDesc, "Wait for next request from control-harness");
					
					short request = Utilities.receiveShort(sniffServiceIn);
					
					methodDesc += ".processRequest(" + request + ":" + getRequestDesc(request) + ")";
					
					logger.debug(methodDesc, "Received Request");
					
					switch (request)
					{
						case STOP:
							
							if(webProxyServer != null)
							{
								stopProxyServer(methodDesc, webProxyServer);
								webProxyServer = null;
							}
							
							running = false;
							Utilities.sendShort(sniffServiceOut, (short)0);
							break;
							
						case TIMER:
							
							timer(methodDesc, webProxyServer, sniffServiceIn, sniffServiceOut);
							break;
							
						case GET_PORT:
						{
							int port = webProxyServer.getPort();
							Utilities.sendInt(sniffServiceOut, port);
							logger.debug(methodDesc, "Sent Capture Port: " + port);
							break;
						}
						
						case GET_CAPTURE_LOG_DIR:
						{
							String dir = webProxyServer.getHTTPDebugDirectory();
							Utilities.sendString(sniffServiceOut, dir);
							logger.debug(methodDesc, "Sent Capture Log Dir: '" + dir + "'");
							break;
						}
						
						default:
							running = false;
					}
					
					logger.debug(methodDesc, "Completed Request");
					
					methodDesc = getClass().getSimpleName() + ".run";
				}
			}
			catch(Throwable thr)
			{
				logger.error(methodDesc, "Unexpected Fatal Error", thr);
			}
		}
		
		if(webProxyServer != null)
			stopProxyServer(methodDesc, webProxyServer);
		
		if (sniffServiceOut != null)
			try{sniffServiceOut.close();}catch(Throwable ignore){}
		if (sniffServiceIn != null)
			try{sniffServiceIn.close();}catch(Throwable ignore){}
		if (sniffServiceSocket != null)
			try{sniffServiceSocket.close();}catch(Throwable ignore){}
		
		logger.log(methodDesc, "Completed");
		
		logger.debug(methodDesc, "Logger closed");
		logger.close();
		
		System.exit(0);
	}
	
	String getRequestDesc(short request)
	{
		switch (request)
		{
			case STOP:
				return "STOP";
			case TIMER:
				return "TIMER";
			case GET_PORT:
				return "GET_PORT";
			case GET_CAPTURE_LOG_DIR:
				return "GET_CAPTURE_LOG_DIR";
			default:
				return "UNKNOWN";
		}
	}
	
	void timer(String callingMethod, WebProxyServer webProxyServer, DataInputStream in, DataOutputStream out) throws IOException, WebCollatorException
	{
		String methodDesc = callingMethod + ".timer()";
		
		String methodName = Utilities.receiveString(in);	// startTimer or stopTimer
		String timerName = Utilities.receiveString(in);		// timer name
		
		webProxyServer.getLogManager().logTimer(methodDesc, logger, methodName, timerName);
		
		Utilities.sendShort(out, (short)0);
		
		logger.debug(methodDesc, "Log " + methodName + " '" + timerName + "' completed");
	}
	
	void stopProxyServer(String callingMethod, WebProxyServer webProxyServer)
	{
		String methodDesc = callingMethod + ".stopProxyServer";
		
		try
		{
			if (webProxyServer != null)
			{
				if(webProxyServer.isAlive())
				{
					logger.verbose(methodDesc, "Stopping " + webProxyServer.getClass().getSimpleName() + "...");
					
					webProxyServer.endThread();
	                try
	                {
	                	new Socket("127.0.0.1", webProxyServer.getPort());	// Open a socket to stop the blocking on "accept()".
	                }
	                catch (Throwable ignore){}
					
					// wait a couple of seconds for the thread to end.
					for (int i=0; i<20 && webProxyServer.isAlive(); i++)
						Thread.sleep(100);
					
		    		if(webProxyServer.isAlive())
		    		{
		    			try
		    			{
		    				// Force the cleanup.
		    				webProxyServer.interrupt();
		    				webProxyServer.cleanup(methodDesc + "::" + webProxyServer.getClass().getSimpleName(), true);
		    				
		    				logger.warning(methodDesc,  WebProxyServer.class.getSimpleName() + " stopped by force");
		    			}
		    			catch(Throwable thr)
		    			{
		    				logger.error(methodDesc, "Unexpected exception stopping " +  WebProxyServer.class.getSimpleName() + " by force", thr);
		    			}
		    		}
		    		else
		    			logger.log(methodDesc,  WebProxyServer.class.getSimpleName() + " stopped cleanly");
				}
				else
					logger.log(methodDesc,  WebProxyServer.class.getSimpleName() + " is already stopped");
			}
			else
				logger.warning(methodDesc,  WebProxyServer.class.getSimpleName() + " is null");
		}
		catch(Throwable thr)
		{			
			logger.error(methodDesc, "Unexpected exception stopping " +  WebProxyServer.class.getSimpleName(), thr);
		}
	}
}
