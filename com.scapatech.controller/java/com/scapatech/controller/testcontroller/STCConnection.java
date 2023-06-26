package com.scapatech.controller.testcontroller;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

import com.scapatech.controller.SCController;
import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.engine.connector.EngineConnector;
import com.scapatech.utils.logger.Logger;

public class STCConnection implements Runnable
{
	private STCTestController testController;
	private Socket socket;
	private DataInputStream in;
    private DataOutputStream out;
    private boolean running;

    private STCConnectionSTPPDB stppdbHandler;
    private STCConnectionComponent componentHandler;
    private STCConnectionLegacy legacyHandler;
    private STCConnectionTest testHandler;

    public STCConnection(STCTestController testController, Socket socket) throws IOException
	{
		this.testController = testController;
		this.socket = socket;

		in = new DataInputStream(socket.getInputStream());
		out = new DataOutputStream(socket.getOutputStream());
		
		stppdbHandler = new STCConnectionSTPPDB(this);
		componentHandler = new STCConnectionComponent(this);
		legacyHandler = new STCConnectionLegacy(this);
		testHandler = new STCConnectionTest(this);
	}
    
	public void run()
    {
		short requestId = 0;
		String methodDesc = "awaitNextRequest";

		logger().log(null, "Thread Started");
		
		logger().verbose(null, "Awaiting TestController control/monitoring requests from the Scapa API...");
		
		running = true;
		
		long requestCount = 0;
		
    	while (running)
    	{
    		requestId = 0;
    		methodDesc = "awaitNextRequest";
    		
    		try
    		{
	    		requestId = in.readShort();
	    		
	    		String requestName = testController.getScapi().getMethodName(requestId);
	    		methodDesc = "processScapiRequest#" + SCController.padIndex(++requestCount) + "(" + requestId + ":" + requestName + ")";
	    		logger().debug(methodDesc, "Received request:[" + requestId + ":" + requestName + "]");
	    		
	    		if (	!stppdbHandler.processClientRequest(methodDesc, requestId) &&
	    				!componentHandler.processClientRequest(methodDesc, requestId) &&
	    				!legacyHandler.processClientRequest(methodDesc, requestId) &&
	    				!testHandler.processClientRequest(methodDesc, requestId))
        		{
    				switch (requestId)
    				{
	        			case SCProtocol.STC__SET_LOG_LEVEL:
	        			{
	        				int logLevel = in.readInt();
	        				logger().setLogLevel(logLevel);
	        				logger().log(methodDesc, "TestController logging level set to LogLevel:[" + logLevel + "]");
	        				SCController.writeSuccess(out);
	        				break;
	        			}
	        				
	        			case SCProtocol.STC__GET_LOG_LEVEL:
	        			{
	        				int logLevel = logger().getLogLevel();
	        				logger().log(methodDesc, "Retrieved LogLevel:[" + logLevel + "]");
	        				SCController.returnInt(out, logLevel);
	        				break;
	        			}
	        				
	        			case SCProtocol.STC__LOG:
	        				logger().tlog(methodDesc, SCController.receiveString(in), in.readInt());
	        				SCController.writeSuccess(out);
	        				break;

	        			default:
							logger().error(methodDesc, "Terminating due to unrecognised request id: " + requestId);
							stop();
    				}
        		}
	    		else
	    			logger().debug(methodDesc, "Completed request:[" + requestId + ":" + requestName + "]");
    		}
    		catch (SCException e)	// Everything should throw an SCException to describe legitimate (but non-fatal to the connection) errors which should be reported back through the Scapa API
    		{
    	    	logger().error(methodDesc, "Failed", e);
    	    	
    	    	if (!(STCConnectionLegacy.isLegacyRequest(requestId)))
    	    	{
	    	    	try
	    	    	{
	    	   			SCController.writeFailure(out, e.getType(), methodDesc + " Failed - " + e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
	    	    	}
    	    		catch (IOException ioe)
    	    		{
    	    			logger().error(methodDesc, "Unexpected connection failure while sending failure response.", ioe);
    	    			stop();
    	    		}
    	    	}
    		}
    		catch (IOException e)	// An IOException indicates a failure in the Scapa API socket connection itself - no point trying to respond - just abandon the connection
    		{
    			if (running)
    			{
	    			logger().error(methodDesc, "Unexpected connection failure.", e);
	    			stop();
    			}
    		}
    		catch (Throwable t)	// This should never really happen, but we'll log it anyway and abandon the connection.
    		{
    			if (running)
    			{
    				logger().error(methodDesc, "Unexpected fatal exception - Connection terminated.", t);
    				stop();
    			}
    		}
		}

    	try{engineConnector().setBufferEngineMessages(false);}catch(Throwable t){}

    	closeSocket();
    	
    	testController.getEventCoordinator().removeClientConnection(this);
    	
    	logger().log(null, "Thread Completed");
    }
	
    public void stop()
    {
    	running = false;
    }
    
    public synchronized void closeSocket()
    {
    	running = false;
    	
    	if (in != null)
    	{
    		try{in.close();}catch(Throwable t){}
    		in = null;
    	}
    	
    	if (out != null)
    	{
    		try{out.close();}catch(Throwable t){}
    		out = null;
    	}
    
    	if (socket != null)
    	{
    		try{socket.close();}catch(Throwable t){}
    		socket = null;
    	}
    }
    
	public Socket socket(){ return socket;}
	
	public DataInputStream in(){return in;}
	
	public DataOutputStream out(){return out;}
	
	public STCTestController testController(){return testController;}
	
	public STCEventCoordinator eventCoordinator(){return testController().getEventCoordinator();}
    
    public STCTest test(){return eventCoordinator().getTest();}
    
    public EngineConnector engineConnector(){return eventCoordinator().getEngineConnector();}
    
    public Logger logger(){return testController();}
}
