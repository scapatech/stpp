package com.scapatech.controller.testcontroller;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.UnknownHostException;

import com.scapatech.controller.SCController;
import com.scapatech.controller.SCProtocol;
import com.scapatech.japi.ScapaJapi;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.logger.BaseFormattedLogger;
import com.scapatech.utils.logger.FileLogger;
import com.scapatech.utils.logger.Logger;

public class STCTestController implements Logger
{
	protected ThreadGroup threadGroup = new ThreadGroup(STCTestController.class.getSimpleName());
	
	public static final short CONNECT_BACK = 1;
	public static final short TERMINATE = 0;
	public static final short GET_CONTROLLER_CLIENTS = 2;
	public static final short ALLOW_MULTIPLE_CLIENTS = 3;
	
	ScapaJapi scapi;
	
	int port;
    
    String controllerWorkspace = null;
    int controllerPort = SCProtocol.SC_DEFAULT_PORT;
    
    ServerSocket serverSocket;
    
    long startTime = System.currentTimeMillis();
    
    STCEventCoordinator eventCoordinator;
    
    private Logger logger;
    
	public static void main(String[] args)
    {
   		try
		{
   			new STCTestController(args[0], args[1], Integer.parseInt(args[2]), args[3], Integer.parseInt(args[4]), Integer.parseInt(args[5]), args[6]);
		}
   		catch (Exception e)
		{
   			e.printStackTrace();
		}
    }

	public STCTestController(String rootDir, String controllerWorkspace, int controllerPort, String uiHost, int uiPort, int logLevel, String id) throws UnknownHostException, IOException, ScapaJapiException
    {
    	String methodDesc = getClass().getSimpleName();
    	
    	logger = new FileLogger(methodDesc, startTime);
    	
    	setLogLevel(logLevel);
    	
    	log(methodDesc, "Starting...");

    	log(methodDesc, "RootDir:[" + rootDir + "]");
    	log(methodDesc, "Workspace:[" + controllerWorkspace + "]");
    	log(methodDesc, "ControllerPort:[" + controllerPort + "]");
    	log(methodDesc, "ClientHost:[" + uiHost + "]");
    	log(methodDesc, "ClientPort:[" + uiPort + "]");
    	log(methodDesc, "LogLevel:[" + logLevel + "]");
    	
    	Utilities.setStdPath(rootDir);
    	
    	Runtime.getRuntime().addShutdownHook(onShutdown);
    	
    	this.controllerWorkspace = controllerWorkspace;
    	this.controllerPort = controllerPort;
    	
    	scapi = new ScapaJapi();
    	
    	try
		{
    		eventCoordinator = new STCEventCoordinator(this, new Socket(uiHost, uiPort), scapi.shOutIntrnl(SCProtocol.SHINT_CPWD, id));
		}
    	catch (Exception e)
		{
    		error(methodDesc, "Unexpected fatal exception during startup", e);
		}
    }
    
	public STCTestController(SCController controller, String uiHost, int uiPort) throws UnknownHostException, IOException, ScapaJapiException
    {
    	String methodDesc = getClass().getSimpleName();
    	
    	//logger = controller.getLogger();
    	logger = new FileLogger(methodDesc, startTime);
    	logger.setLogLevel(controller.getLogger().getLogLevel());
    	
    	scapi = controller.getScapi();
    	
    	log(methodDesc, "Starting...");
    	
    	log(methodDesc, "ClientHost:[" + uiHost + "]");
    	log(methodDesc, "ClientPort:[" + uiPort + "]");
    	
    	controllerWorkspace = controller.getWorkspace();
    	controllerPort = controller.getPort();
    	
    	try
		{
    		eventCoordinator = new STCEventCoordinator(this, new Socket(uiHost, uiPort), scapi.shOutIntrnl(SCProtocol.SHINT_CPWD, controller.createTestControllerToken()));
		}
    	catch (Exception e)
		{
    		error(methodDesc, "Unexpected fatal exception during startup", e);
		}
    }
    
    public Logger getLogger()
    {
    	return logger;
    }
    
    public ScapaJapi getScapi()
    {
    	return scapi;
    }
    
    public STCEventCoordinator getEventCoordinator()
    {
    	return eventCoordinator;
    }
    
    public String getControllerWorkspace()
    {
    	return controllerWorkspace;
    }
    
    public int getControllerPort()
    {
    	return controllerPort;
    }
    
    public int getPort()
    {
    	return port;
    }
    
    public boolean createTestControllerConnectionServerSocket(String methodDesc) throws IOException
    {
    	boolean success = false;
    	
    	methodDesc += "::" + getClass().getSimpleName() + ".createTestControllerConnectionServerSocket()";
    	
		if (port == 0)
		{
	    	serverSocket = new ServerSocket(0);
			
			port = serverSocket.getLocalPort();	// The dynamically chosen port is written to a .runtime file, so external applications can find and connect to this running test.
			
	    	logger.log(methodDesc, "Created connection-server socket - TestControllerPort:[" + port + "]");
	    	
	    	success = true;
		}
		else
			logger.error(methodDesc, "Cannot create TestControllerConnectionServerSocket - It already exists, listening on port: " + port);
		
		return success;
    }

    
    /**
     * The TestControllerConnectionServer listens for new connection requests to the TestController.
     * @throws IOException
     */
    public boolean startTestControllerConnectionServer(String methodDesc) throws IOException
    {
    	boolean success = false;
    	
    	methodDesc += "::" + getClass().getSimpleName() + ".startTestControllerConnectionServer()";
    	
		if (port == 0)
		{
	    	serverSocket = new ServerSocket(0);
			
			port = serverSocket.getLocalPort();	// The dynamically chosen port is written to a .runtime file, so external applications can find and connect to this running test.
		}
			
		TestControllerConnectionServer tccs = new TestControllerConnectionServer();

		Thread t = new Thread(threadGroup, tccs);
		t.setName(tccs.getClass().getSimpleName());
    	t.start();
    	
    	logger.log(methodDesc, "Launched connection server thread - TestControllerPort:[" + port + "]");
    	
    	success = true;
		
    	//}
		//else
		//	logger.error(methodDesc, "Cannot start new TestControllerConnectionServer - It is already running, and listening on port: " + port);
		
		return success;
    }
    
    public void stopTestControllerConnectionServer(String methodDesc)
    {
    	methodDesc += "::" + getClass().getSimpleName() + ".stopTestControllerConnectionServer()";
    	
    	if (port > 0)
    	{
	    	port = 0;
	    	
	    	if (serverSocket != null)
	    	{
		    	try
				{
			    	serverSocket.close();
			    	
			    	serverSocket = null;
			    	
			    	if (logger != null)
			    		logger.log(methodDesc, "Closed connection server socket");
				}
		    	catch (Exception e)
				{
		    		if (logger != null)
		    			logger.error(methodDesc, "Unexpected Exception closing socket for " + TestControllerConnectionServer.class.getName(), e);
				}
	    	}
    	}
    	else if (logger != null)
    		logger.verbose(methodDesc, TestControllerConnectionServer.class.getSimpleName() + " is already stopped");
    }

    class TestControllerConnectionServer implements Runnable
	{  	/**
    	 * Waits for new connection requests from the Scapa Controller.
    	 * 
    	 * All client connection requests come from the Scapa Controller (as its the only process accessible to other machines).
    	 * 
    	 * Once a client connection request is received, a new connection to the Scapa Controller is established, over which we 
    	 * then receive the connection details (host, port) for the client, to which we then attempt to connect. Once the 
    	 * connection to the client has been established, we can terminate the connection to the Scapa Controller.
    	 *    
    	 * Each TestController can have multiple simultaneous connections from multiple clients.
    	 * 
    	 */
    	public void run()
    	{
    		log(null, "Thread Started");
    		
    		log(null, "Awaiting TestController connection requests on port: " + port + "...");
    		
        	try
    		{
    			while (port > 0)
    			{
    				Socket s = serverSocket.accept();
    				
    				if (s != null)
    				{
	    				if (s.isConnected())
	    				{
	    					debug(null, "Received new TestController connection request");
	    					
		    				TestControllerConnector tcc = new TestControllerConnector(s);
		    				
		    				Thread t = new Thread(threadGroup, tcc);
		    				t.setName(tcc.getClass().getSimpleName() + "#" + tcc.hashCode());
		    				t.start();
		    				
		    				debug(null, "Launched" + t.getName());
	    				}
	    				else
	    				{
	    					warning(null, "serverSocket.accept - socket is unexpectedly not connected - Closing socket");
	    					try{s.close();} catch (Exception e){}
	    				}
    				}
    			}
    		}
        	catch (Throwable t)
    		{
        		if (port > 0)
        			error(null, "Unexpected Fatal Exception", t);
    		}
        	
        	port = 0;
        	
        	log(null, "Thread Completed");
    	}
	}
    
    class TestControllerConnector implements Runnable
	{
    	/** 
    	 * Makes a socket connection with the Scapa Controller, through which we can receive the ui host name and port number and 
    	 * then create a new TestControllerConnection object whose socket connection is established by connecting back to that ui host.
    	 */
        Socket controllerSocket;
        
    	public TestControllerConnector(Socket socket)
    	{
    		controllerSocket = socket;
    	}
    	
	    public void run()
	    {
	    	String methodDesc = null;
	    	DataInputStream in = null;
	    	DataOutputStream out = null;
	    	
	    	debug(null, "Thread Started");
	    	debug(null, "Awaiting TestController connect-back requests/queries from the Controller...");
	    	
	    	try
			{
	    		boolean myRunning = true;
	    		
    			in = new DataInputStream(controllerSocket.getInputStream());
    			out = new DataOutputStream(controllerSocket.getOutputStream());
	    		
		    	while (myRunning)
		    	{
		    		short nextAction = in.readShort();
		    		
		    		methodDesc = "processRequest(" + getMethodDesc(nextAction) + ")";
		    		
		    		verbose(methodDesc, "Started");
		    		
		    		switch (nextAction)
					{
		    			case ALLOW_MULTIPLE_CLIENTS:
		    			{
		    				out.writeBoolean(eventCoordinator.allowMultipleClients());
		    				out.flush();
		    				
		    				verbose(methodDesc, "Succeeded");
		    			}
		    			break;
						case GET_CONTROLLER_CLIENTS:
		    			{
		    				String controllerClients = eventCoordinator.getEngineConnector().getControllerClients();
		    				
		    				int len = controllerClients.length();
		    	    		
		    		      	out.writeInt(len);						
		    		      	out.write(controllerClients.getBytes(), 0, len);
		    	   	      	out.flush();
		    	   	      	
		    	   	      	verbose(methodDesc, "Succeeded");
		    			}
		    			break;
		    			case CONNECT_BACK:
		    			{
		    				int size = in.readInt();
		    				
		    				byte [] uiHostNameBytes = new byte[size];
		    				
		    				in.readFully(uiHostNameBytes, 0, size);
		    				
		    				String uiHostName = new String(uiHostNameBytes);
		    				
		    				int uiPort = in.readInt();
		    				
		    				eventCoordinator.addClientConnection(new Socket(uiHostName, uiPort));
		    				
		    				verbose(methodDesc, "Succeeded");
		    			}
		    			break;
		    			case TERMINATE:
		    			{
		    				myRunning = false;
		    				verbose(methodDesc, "Succeeded");
		    			}
		    			break;
		    			default:
		    			{
		    				error(null, "Terminating due to unrecognised request id: " + nextAction);
		    				myRunning = false;
		    			}
					}
		    	}
			}	
	    	catch (Throwable t)
			{
	    		error(methodDesc, "Unexpected Fatal Exception", t);
			}
	    	
	    	try{if (in != null) in.close();} catch (Throwable t){}
	    	try{if (out != null) out.close();} catch (Throwable t){}
	    	try{controllerSocket.close();}catch(Throwable t){}
	    	
	    	debug(null, "Thread Completed");
	    }
	    
	    public String getMethodDesc(int methodId)
	    {
	    	switch (methodId)
			{
	    		case TERMINATE:
	    			return "TERMINATE";
	    			
	    		case CONNECT_BACK:
	    			return "CONNECT_BACK";
	    			
	    		case GET_CONTROLLER_CLIENTS:
	    			return "GET_CONTROLLER_CLIENTS";
	    		
	    		case ALLOW_MULTIPLE_CLIENTS:
	    			return "ALLOW_MULTIPLE_CLIENTS";
	    		
	    		default:
	    			return "UNRECOGNISED COMMAND ID:[" + methodId + "]";
			}
	    }
	}
    
    private Thread onShutdown = new Thread()
    {
    	public void run()
    	{
    		closeLogger();
    	}
    };
    
    public void closeLogger()
    {
    	if (logger != null)
    	{
    		try{((FileLogger)logger).close();} catch (Throwable t){}
    		logger = null;
    	}
    }
    
	public void log(String methodDescription, String msg) 
	{
		try
		{
			logger.log(methodDescription, msg);
		}
		catch (Throwable t)
		{
			new BaseFormattedLogger().log(methodDescription, msg);
		}
	}

	public void error(String methodDescription, String msg)
	{
		try
		{
			logger.error(methodDescription, msg);
		}
		catch (Throwable t)
		{
			new BaseFormattedLogger().error(methodDescription, msg);
		}
	}

	public void error(String methodDescription, String msg, Throwable t)
	{
		try
		{
			logger.error(methodDescription, msg, t);
		}
		catch (Throwable tt)
		{
			new BaseFormattedLogger().error(methodDescription, msg, t);
		}
			
	}

	public void warning(String methodDescription, String msg) 
	{
		try
		{
			logger.warning(methodDescription, msg);
		}
		catch (Throwable t)
		{
			new BaseFormattedLogger().warning(methodDescription, msg);
		}
	}
	
	public void warning(String methodDescription, String msg, Throwable t) 
	{
		try
		{
			logger.warning(methodDescription, msg, t);
		}
		catch (Throwable tt)
		{
			new BaseFormattedLogger().warning(methodDescription, msg, t);
		}
		
	}

	public void verbose(String methodDescription, String msg)
	{
		try
		{
			logger.verbose(methodDescription, msg);
		}
		catch (Throwable t)
		{
			new BaseFormattedLogger().verbose(methodDescription, msg);
		}
	}

	public void verbose(String methodDescription, String msg, Throwable t)
	{
		try
		{
			logger.verbose(methodDescription, msg, t);
		}
		catch (Throwable tt)
		{
			new BaseFormattedLogger().verbose(methodDescription, msg, t);
		}
	}

	public void debug(String methodDescription, String msg)
	{
		try
		{
			logger.debug(methodDescription, msg);
		}
		catch (Throwable t)
		{
			new BaseFormattedLogger().debug(methodDescription, msg);
		}
	}

	public void debug(String methodDescription, String msg, Throwable t)
	{
		try
		{
			logger.debug(methodDescription, msg, t);
		}
		catch (Throwable tt)
		{
			new BaseFormattedLogger().debug(methodDescription, msg, t);
		}
	}

	public void setLogLevel(int logLevel) 
	{
		try
		{
			logger.setLogLevel(logLevel);
		}
		catch (Throwable tt){}
	}

	public int getLogLevel() 
	{
		try
		{
			return logger.getLogLevel();
		}
		catch (Throwable tt)
		{
			return new BaseFormattedLogger().getLogLevel();
		}
	}
	
	public void tlog(String methodDescription, String msg, int type)
	{
		try
		{
			logger.tlog(methodDescription, msg, type);
		}
		catch (Throwable tt)
		{
			new BaseFormattedLogger().tlog(methodDescription, msg, type);
		}
	}
	
	public void flog(String methodDescription, String msg)
	{
		try
		{
			logger.flog(methodDescription, msg);
		}
		catch (Throwable tt)
		{
			new BaseFormattedLogger().flog(methodDescription, msg);
		}
	}

	public void finished()
	{
    	stopTestControllerConnectionServer(getClass().getSimpleName() + ".finished()");
    	
    	closeLogger();
	}
	
	public void writeFailure(String methodDesc, DataOutputStream out, int type, String failureMessage) throws IOException
	{
		failureMessage = failureMessage == null || failureMessage.trim().length() == 0 ? "No error message available" : failureMessage.trim();
		
		SCController.writeFailure(out, type, failureMessage);
		
		error(methodDesc, failureMessage);
	}
 }