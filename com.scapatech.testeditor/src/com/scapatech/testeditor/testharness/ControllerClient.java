package com.scapatech.testeditor.testharness;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

import com.scapatech.controller.SCController;
import com.scapatech.controller.SCProtocol;
import com.scapatech.engine.connector.AgentExitsNotificationEvent;
import com.scapatech.engine.connector.AgentStartNotificationEvent;
import com.scapatech.engine.connector.EngineException;
import com.scapatech.engine.connector.EngineInterface;
import com.scapatech.engine.connector.FailureEvent;
import com.scapatech.engine.connector.ListenerException;
import com.scapatech.engine.connector.Message;
import com.scapatech.engine.connector.MessageNotificationEvent;
import com.scapatech.engine.connector.NotificationEvent;
import com.scapatech.engine.connector.NotificationListener;
import com.scapatech.engine.connector.ProgramAbortEvent;
import com.scapatech.engine.connector.ProgramExitsEvent;
import com.scapatech.engine.connector.ProgramFinishEvent;
import com.scapatech.engine.connector.RootSpawnCreateNotificationEvent;
import com.scapatech.engine.connector.SemaphoreCreateNotificationEvent;
import com.scapatech.engine.connector.SemaphoreDeleteNotificationEvent;
import com.scapatech.engine.connector.SemaphoreUpdateNotificationEvent;
import com.scapatech.engine.connector.SpawnCreateNotificationEvent;
import com.scapatech.engine.connector.SpawnDeleteNotificationEvent;
import com.scapatech.engine.connector.UserdefinedNotificationEvent;
import com.scapatech.engine.connector.VariableCreateNotificationEvent;
import com.scapatech.engine.connector.VariableDeleteNotificationEvent;
import com.scapatech.engine.connector.VariableUpdateByteNotificationEvent;
import com.scapatech.engine.connector.VariableUpdateDoubleNotificationEvent;
import com.scapatech.engine.connector.VariableUpdateFloatNotificationEvent;
import com.scapatech.engine.connector.VariableUpdateIntNotificationEvent;
import com.scapatech.engine.connector.VariableUpdateLongNotificationEvent;
import com.scapatech.engine.connector.VariableUpdateShortNotificationEvent;
import com.scapatech.engine.connector.VariableUpdateStringNotificationEvent;
import com.scapatech.engine.program.Program;
import com.scapatech.engine.program.ProgramException;
import com.scapatech.engine.sea.SeaParser;
import com.scapatech.engine.utils.BytePacker;
import com.scapatech.engine.utils.Channel;
import com.scapatech.testeditor.scapa3.model.Controller;
import com.scapatech.testeditor.scapa3.model.ControllerException;
import com.scapatech.utils.ScapaProgressListener;

/**
 * @author Neil Sanderson
 */
public class ControllerClient implements EngineInterface
{
	Controller controller;

	ArrayList<NotificationListener> listeners = new ArrayList<NotificationListener>();
    
    Program program;
    
    boolean running;

    public ControllerClient(String controllerHost, int controllerPort) throws ControllerException
    {
   		controller = new Controller(controllerHost, controllerPort);
   		controller.connect();
    }
    
    public void setProject(String project) throws EngineException
	{
    	try
		{
    		controller.out().writeShort(SCProtocol.STC_SE__SET_PROJECT);
    		SCController.sendString(controller.out(), project);
    		confirm("SetProject");
		}
		catch (Exception e)
		{
			throw new EngineException(e.getMessage());
		}
	}
    
    public String getProject() throws EngineException
	{
    	try
		{
    		controller.out().writeShort(SCProtocol.STC_SE__GET_PROJECT);
    		return SCController.receiveSuccessString(controller.in(), "GetProject");
		}
    	catch (Exception e)
		{
    		throw new EngineException(e.getMessage());
		}
	}
    
    public boolean ping() throws EngineException
    {
    	try
    	{
    		controller.out().writeShort(SCProtocol.STC__PING);
    		if (controller.in().readShort() == SCProtocol.STC__PING)
    			return true;
    	}
    	catch (Exception e)
    	{
    		throw new EngineException(e.getMessage());
    	}

    	return false;
    }
    
    public void setLassie(String lassie) throws EngineException
    {
    	try
		{
    		File lassieFile = new File(lassie);
    		byte [] lassieBytes  = new byte [(int)lassieFile.length()];
   	      	BufferedInputStream lassieStream = new BufferedInputStream(new FileInputStream(lassieFile));
   	      	lassieStream.read(lassieBytes,0,lassieBytes.length);
   	      	lassieStream.close();
   	      	
   	      	controller.out().writeShort(SCProtocol.STC_SE__SET_LASSIE);		// Tell the Controller we're about to send the lassie
   	      	SCController.sendBytes(controller.out(), lassieBytes, lassieBytes.length);
   			confirm("SetLassie");
   	      	
			Reader reader = new BufferedReader(new FileReader(lassie));
            program = new SeaParser().parse(reader);
            reader.close();
            
            lassieFile.delete();

		}
    	catch (Exception e)
		{
    		throw new EngineException(e.getMessage());
		}
    }

    public void setLassieString(String lassie) throws EngineException
    {
    	try
		{
   	      	controller.out().writeShort(SCProtocol.STC_SE__SET_LASSIE);		// Tell the Controller we're about to send the lassie
   	      	SCController.sendString(controller.out(), lassie);
   			confirm("SetLassie");
   	      	
			Reader reader = new BufferedReader(new StringReader(lassie));
            program = new SeaParser().parse(reader);
            reader.close();
		}
    	catch (Exception e)
		{
    		throw new EngineException(e.getMessage());
		}
    }
    
    public void setTheProgram(Program program)
    {
    	this.program = program;
    }

    public void setHostName(String hostName) throws EngineException
    {
      	try
		{
	    	controller.out().writeShort(SCProtocol.STC_SE__SET_HOSTNAME);			// Tell the Controller we're about to send the hostname
	    	SCController.sendString(controller.out(), hostName);
		}
    	catch (Exception e)
		{
    		throw new EngineException(e.getMessage());
		}
    }

    public void setListenerPortNumber(int portNumber) throws EngineException
    {
      	try
		{
	    	controller.out().writeShort(SCProtocol.STC_SE__SET_PORT);	// Tell the Controller we're about to send the port number
	      	controller.out().writeInt(portNumber);						// Send the portnumber to the Controller
	      	controller.out().flush();
		}
    	catch (Exception e)
		{
    		throw new EngineException(e.getMessage());
		}
    }

    public void addNotificationListener(NotificationListener listener) throws EngineException
    {
    	(new Thread(new ControllerListener())).start();
    	
    	listeners.add(listener);
    	
    	sendAction(SCProtocol.STC_SE__ADD_NOTIFICATION_LISTENER);
    	sendAction(SCProtocol.STC_SE__CREATE_APPLICATION_CHANNEL);
    }
    

    public void createEngineInstance() throws ListenerException, EngineException
	{
    	confirmAction("CreateEngineInstance", SCProtocol.STC_SE__CREATE_ENGINE_INSTANCE);
	}
    
    public void requestConfigure() throws EngineException
	{
    	confirmAction("RequestEngineConfigure", SCProtocol.STC_SE__CONFIGURE_ENGINE);
	}
    
    public void programStart() throws EngineException
	{
    	sendAction(SCProtocol.STC_SE__PROGRAM_START);
	}
    
    public void spawnAttach(int id) throws EngineException
	{
    	attachDetachAction("SpawnAttach", SCProtocol.STC_SE__SPAWN_ATTACH, id);
	}

    public void spawnDetach(int id) throws EngineException
    {
    	attachDetachAction("SpawnDetach", SCProtocol.STC_SE__SPAWN_DETACH, id);
    }
    
    public void agentAttach(int id) throws EngineException
	{
    	attachDetachAction("AgentAttach", SCProtocol.STC_SE__AGENT_ATTACH, id);
	}
    
    public void agentDetach(int id) throws EngineException
	{
    	attachDetachAction("AgentDetach", SCProtocol.STC_SE__AGENT_DETACH, id);
	}
    
    public void variableAttach(int id) throws EngineException
	{
    	attachDetachAction("VariableAttach", SCProtocol.STC_SE__VARIABLE_ATTACH, id);    	
	}
    
    public void variableDetach(int id) throws EngineException
    {
    	attachDetachAction("VariableDetach", SCProtocol.STC_SE__VARIABLE_DETACH, id);	
    }

    public void semaphoreAttach(int id) throws EngineException
	{
    	attachDetachAction("SemaphoreAttach", SCProtocol.STC_SE__SEMAPHORE_ATTACH, id);
	}

    public void semaphoreDetach(int id) throws EngineException
	{
    	attachDetachAction("SemaphoreDetach", SCProtocol.STC_SE__SEMAPHORE_DETACH, id);
	}
    
    public void variableStore(int id, byte value) throws EngineException
	{
      	try
		{
	    	controller.out().writeShort(SCProtocol.STC_SE__VARIABLE_STORE_BYTE);
	      	controller.out().writeInt(id);
	      	controller.out().writeByte(value);
	      	controller.out().flush();
		}
    	catch (Exception e)
		{
    		throw new EngineException(e.getMessage());
		}
	}
    
    public void variableStore(int id, short value) throws EngineException
	{
      	try
		{
	    	controller.out().writeShort(SCProtocol.STC_SE__VARIABLE_STORE_SHORT);
	      	controller.out().writeInt(id);
	      	controller.out().writeShort(value);
	      	controller.out().flush();
		}
    	catch (Exception e)
		{
    		throw new EngineException(e.getMessage());
		}
	}
    
    public void variableStore(int id, int value) throws EngineException
	{
      	try
		{
	    	controller.out().writeShort(SCProtocol.STC_SE__VARIABLE_STORE_INT);
	      	controller.out().writeInt(id);
	      	controller.out().writeInt(value);
	      	controller.out().flush();
		}
    	catch (Exception e)
		{
    		throw new EngineException(e.getMessage());
		}
	}
    
    public void variableStore(int id, long value) throws EngineException
	{
      	try
		{
	    	controller.out().writeShort(SCProtocol.STC_SE__VARIABLE_STORE_LONG);
	      	controller.out().writeInt(id);
	      	controller.out().writeLong(value);
	      	controller.out().flush();
		}
    	catch (Exception e)
		{
    		throw new EngineException(e.getMessage());
		}
	}
    
    public void variableStore(int id, float value) throws EngineException
	{
      	try
		{
	    	controller.out().writeShort(SCProtocol.STC_SE__VARIABLE_STORE_FLOAT);
	      	controller.out().writeInt(id);
	      	controller.out().writeFloat(value);
	      	controller.out().flush();
		}
    	catch (Exception e)
		{
    		throw new EngineException(e.getMessage());
		}
	}
    
    public void variableStore(int id, double value) throws EngineException
	{
      	try
		{
	    	controller.out().writeShort(SCProtocol.STC_SE__VARIABLE_STORE_DOUBLE);
	      	controller.out().writeInt(id);
	      	controller.out().writeDouble(value);
	      	controller.out().flush();
		}
    	catch (Exception e)
		{
    		throw new EngineException(e.getMessage());
		}
	}
    
    public void variableStore(int id, String value) throws EngineException
	{
      	try
		{
	    	controller.out().writeShort(SCProtocol.STC_SE__VARIABLE_STORE_STRING);
	    	controller.out().writeInt(id);
	    	SCController.sendString(controller.out(), value);
		}
    	catch (Exception e)
		{
    		throw new EngineException(e.getMessage());
		}
	}
    
    public void setRampTarget(int id, int target) throws EngineException
    {
      	try
		{
	    	controller.out().writeShort(SCProtocol.STC_SE__SET_RAMP_TARGET);
	    	controller.out().writeInt(id);
	      	controller.out().writeInt(target);
	      	controller.out().flush();
		}
    	catch (Exception e)
		{
    		throw new EngineException(e.getMessage());
		}
    }
   
    public void programAbort() throws EngineException
	{
    	sendAction(SCProtocol.STC_SE__PROGRAM_ABORT);
	}

    public void programExits() throws EngineException
	{
    	sendAction(SCProtocol.STC_SE__PROGRAM_EXITS);
	}

    public void programFinish(ScapaProgressListener listener) throws EngineException
	{
    	sendAction(SCProtocol.STC_SE__PROGRAM_FINISH);
	}
    
    public void destroyEngineInstance() throws EngineException
	{
    	//sendAction(SCProtocol.STC_SE__DESTROY_ENGINE_INSTANCE);

    	// The ControllerClient does not send an engine-destroy-request, since the TestController should do that itself,
    	// however we do need to terminate our connection to the TestController, otherwise, even though the engine will be
    	// destroyed fine, the TestController will be kept alive by our connection.
    	confirmAction("TestControllerDisconnect", SCProtocol.STC__DISCONNECT);
	}
    
    public void abort() throws EngineException
    {
    	sendAction(SCProtocol.STC__ABORT);
    }
    
    public void connect(String testId, int controllerReconnectionPort, int timeout) throws ControllerException
	{
		UIReconnectionServer reconnectionServer = null;
		
		ControllerException exception = null;
		
    	try
		{
	    	if (testId == null || testId.trim().length() == 0)
	    	{
	    		// If no test id is specified, then we're trying to run a new test
	    		sendAction(SCProtocol.SC__CREATE_TESTCONTROLLER);
	    	}
	    	else
	    	{
	    		// If a test id is specified, then we're trying to connect to that running test
		    	sendAction(SCProtocol.SC__CONNECT_TESTCONTROLLER_USING_ID);
		    	SCController.sendString(controller.out(), testId);
	    	}
			
	    	// Need to start the reconnection server (start listening) here, before we send the reconnection port over to the Scapa Controller 
			reconnectionServer = new UIReconnectionServer(controllerReconnectionPort, timeout);
			Thread reconnectionWaiter = new Thread(reconnectionServer);
			reconnectionWaiter.start();

			// The Scapa Controller will launch (or connect to) the running Test Controller as soon as it receives the reconnection port 
	    	controller.out().writeInt(controllerReconnectionPort);
			controller.out().flush();
			
			// Wait for the result, which will be the length of any error message for the user. Zero means no error msg, i.e. success.
			SCController.receiveSuccess(controller.in(), "ConnectTestController");
			
			controller.cleanup();	// Terminate the current connection with the Scapa Controller
			
			reconnectionWaiter.join();	// Wait until the reconnection server gets a new connection back from the running test controller (should be pretty immediate) 

			Socket reconnectionSocket = reconnectionServer.getReconnectionSocket();

			if (reconnectionSocket != null)
				controller.setSocket(reconnectionSocket);	// Bob's your uncle
			else
				exception = new ControllerException("Timed-out waiting for connection from running test");
		}
		catch (Exception e)
		{
			controller.cleanup();
			
			if (reconnectionServer != null)
				reconnectionServer.abandon();
			
			exception = new ControllerException("Unexpected exception during test connection:[" + e.getClass().getName() + " (" + e.getMessage() + ")]");
		}
		
		if (exception != null)
			throw exception;
	}
    
    class UIReconnectionServer implements Runnable
	{
    	ServerSocket server;
    	Socket socket;
    	
    	public UIReconnectionServer(int port, int timeout) throws IOException
    	{
			server = new ServerSocket(port);
			server.setSoTimeout(timeout);
			server.setReuseAddress(true);
    	}
    	
    	public void run()
    	{
    		try
			{
    			socket = server.accept();
			}
    		catch (Exception e)
			{
    			e.printStackTrace();
			}
    	}
    	
    	public Socket getReconnectionSocket()
    	{
    		return socket;
    	}
    	
    	public void abandon()
    	{
    		try
			{
    			server.close();
			}
    		catch(Exception e)
			{
    			e.printStackTrace();
			}
    	}
	}
    
    public void disconnect() throws EngineException
	{
    	sendAction(SCProtocol.STC__DISCONNECT);
    	running = false;
	}
    
    public void autoTerminate(boolean abort, long delay) throws EngineException
	{
    	try
		{
	    	sendAction(SCProtocol.STC_SE__SELF_TERMINATE);
	    	controller.out().writeBoolean(abort);
	    	controller.out().writeLong(delay);
		}
    	catch (Exception e)
		{
    		throw new EngineException(e.getMessage());
		}
	}

    public void reconnect(NotificationListener listener) throws EngineException
	{
    	(new Thread(new ControllerListener())).start();
    	listeners.add(listener);
    	sendAction(SCProtocol.STC_SE__RECONNECT);
	}
    
    public void cleanup()
    {
    	controller.cleanup();
    }
    
    public void sendAction(short code) throws EngineException
	{
      	try
		{
	    	controller.out().writeShort(code);
	    	controller.out().flush();
		}
    	catch (Exception e)
		{
    		throw new EngineException(e.getMessage());
		}
	}
    
    public void confirmAction(String opDesc, short code) throws EngineException
	{
    	sendAction(code);
    	confirm(opDesc);
	}
    
    private void confirm(String opDesc) throws EngineException
    {
    	try
    	{
    		SCController.receiveSuccess(controller.in(), opDesc);
    	}
    	catch (Exception e)
		{
    		controller.cleanup();	// Terminate the current connection with the Scapa Controller
    		
    		throw new EngineException(e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
		}
    }

    private void attachDetachAction(String opDesc, short code, int id) throws EngineException
	{
      	try
		{
	    	controller.out().writeShort(code);
	      	controller.out().writeInt(id);
	      	controller.out().flush();
		}
    	catch (Exception e)
		{
    		throw new EngineException(e.getMessage());
		}
	}
    
    class ControllerListener implements Runnable
	{
    	public void run()
    	{
    		try
			{
    			running = true;
    			Channel controllerChannel = new Channel(controller.getSocket());
    			
    			while(running)
	    		{
    				Message notification = new Message();
    				
    				notification.recv(controllerChannel);
    				
    				handleNotification(notification);
    				
    				if (notification.getType() == Message.CONTROL_FINISH)
    					running = false;
	    		}
			}
    		catch (Exception e)
			{
    			e.printStackTrace();
    			
    			sprayEvent(new FailureEvent(this, 0, 0, -1, "Unexpected, fatal problem with connection to Test Controller - " + e.getClass().getName() + " (" + e.getMessage() + ")."));
    			
    			running = false;
			}
    	}
	}
    
    private void handleNotification(Message message)
    {
    	//System.out.println("ControllerClient.handleNotification [" + message.headBody + "][" + message.tail + "]");
    	
        long timeStamp = Long.MAX_VALUE;
        int ident = message.getBodyInt(0);

        switch (message.getType())
        {
            case Message.NOTIFY_USERDEFINED:
                
                //System.out.println("*** Message.NOTIFY_USERDEFINED");
                Object [] values = null;

                timeStamp = message.getBodyLong(4);
                
                // unpack tail into values
                int size = message.getBodyInt(12);
                byte [] data = message.tail;
                
                if (size > 0)
                {
                    // tail size is more than zero bytes of data
                    int nvalue = BytePacker.unpackInt(data, 0);
                    int posn = 4;
                    
                    values = new Object[nvalue];

                    for (int i = 0; i < nvalue; i++)
                    {
                        Object value = null;
                        
                        int vt = BytePacker.unpackInt(data, posn);
                        posn = posn + 4;
                        
                        switch (vt)
                        {
                            case Program.SE_BYTE_T:
                                value = new Byte(BytePacker.unpackByte(data, posn));
                                posn = posn + 1;
                                break;
                            case Program.SE_SHORT_T:
                                value = new Short(BytePacker.unpackShort(data, posn));
                                posn = posn + 2;
                                break;
                            case Program.SE_INT_T:
                                value = new Integer(BytePacker.unpackInt(data, posn));
                                posn = posn + 4;
                                break;
                            case Program.SE_LONG_T:
                                value = new Long(BytePacker.unpackLong(data, posn));
                                posn = posn + 8;
                                break;
                            case Program.SE_FLOAT_T:
                                value = new Float(BytePacker.unpackFloat(data, posn));
                                posn = posn + 4;
                                break;
                            case Program.SE_DOUBLE_T:
                                value = new Double(BytePacker.unpackDouble(data, posn));
                                posn = posn + 8;
                                break;
                            case Program.SE_STRING_T:
                                int nob = BytePacker.unpackInt(data, posn);
                                posn = posn + 4;
                                value = BytePacker.unpackString(data, posn);
                                posn = posn + nob;
                                break;
                            default:
                                System.out.println("Unexpected value type " + vt + " unpacking userdefined notification value " + i + " of " + nvalue);
                        }
                        
                        values[i] = value;
                        //System.out.println("*** VALUE " + i + " OF " + nvalue + " IS " + value);
                    }
                    
                }//end if

                sprayEvent(new UserdefinedNotificationEvent(this, timeStamp, ident, values));
                    
                break;

            case Message.NOTIFY_SPAWN_CREATE:
                //printMessage(message, "Received Message.NOTIFY_SPAWN_CREATE");
                //System.out.println("Spawn create received - " + getSymbol(message.getBodyInt(8)) + " (" + message.getBodyInt(8) + ")");
                if (message.getBodyInt(12) == Message.USERFACE_IDENTIFIER)
                {
                    sprayEvent(new RootSpawnCreateNotificationEvent(this, timeStamp, ident, getSymbol(message.getBodyInt(8)), message.getBodyInt(12)));
                }
                else
                {
                    sprayEvent(new SpawnCreateNotificationEvent(this, timeStamp, ident, getSymbol(message.getBodyInt(8)), message.getBodyInt(12)));
                }
                break;

            case Message.NOTIFY_SPAWN_DELETE:
                //printMessage(message, "Received Message.NOTIFY_SPAWN_DELETE");
                sprayEvent(new SpawnDeleteNotificationEvent(this, timeStamp, ident));
                break;

            case Message.NOTIFY_AGENT_START:
                //printMessage(message, "Received Message.NOTIFY_AGENT_START");
                sprayEvent(new AgentStartNotificationEvent(this, timeStamp, ident, getSymbol(message.getBodyInt(8)), message.getBodyInt(12)));
                break;

            case Message.NOTIFY_AGENT_EXITS:
                //printMessage(message, "Received Message.NOTIFY_AGENT_EXITS");
                sprayEvent(new AgentExitsNotificationEvent(this, timeStamp, ident));
                break;

            case Message.NOTIFY_VARIABLE_CREATE:
                //printMessage(message, "Received Message.NOTIFY_VARIABLE_CREATE");
                sprayEvent(new VariableCreateNotificationEvent(this, timeStamp, ident, getSymbol(message.getBodyInt(8)), message.getBodyInt(12)));
                break;

            case Message.NOTIFY_VARIABLE_DELETE:
                //printMessage(message, "Received Message.NOTIFY_VARIABLE_DELETE");
                sprayEvent(new VariableDeleteNotificationEvent(this, timeStamp, ident));
                break;

            case Message.NOTIFY_VARIABLE_UPDATE:
                //int type = message.getBodyInt(8);
            	int type = message.getBodyInt(4);
                
                //timeStamp = message.getBodyInt(4);
                
                switch (type)
                {
                    case Program.SE_BYTE_T:
                        sprayEvent(new VariableUpdateByteNotificationEvent(this, timeStamp, ident, message.getTailByte(0)));
                        break;
                    case Program.SE_SHORT_T:
                        sprayEvent(new VariableUpdateShortNotificationEvent(this, timeStamp, ident, message.getTailShort(0)));
                        break;
                    case Program.SE_INT_T:
                        sprayEvent(new VariableUpdateIntNotificationEvent(this, message.getTailInt(4), ident, message.getTailInt(0)));
                        break;
                    case Program.SE_LONG_T:
                        sprayEvent(new VariableUpdateLongNotificationEvent(this, timeStamp, ident, message.getTailLong(0)));
                        break;
                    case Program.SE_FLOAT_T:
                        sprayEvent(new VariableUpdateFloatNotificationEvent(this, timeStamp, ident, message.getTailFloat(0)));
                        break;
                    case Program.SE_DOUBLE_T:
                        sprayEvent(new VariableUpdateDoubleNotificationEvent(this, timeStamp, ident, message.getTailDouble(0)));
                        break;
                    case Program.SE_STRING_T:
                        sprayEvent(new VariableUpdateStringNotificationEvent(this, timeStamp, ident, message.getTailString(0)));
                        break;
                }
                //printMessage(message, "Received Message.NOTIFY_VARIABLE_UPDATE", tail);
                break;

            case Message.NOTIFY_SEMAPHORE_CREATE:
                //printMessage(message, "Received Message.NOTIFY_SEMAPHORE_CREATE");
                sprayEvent(new SemaphoreCreateNotificationEvent(this, timeStamp, ident, getSymbol(message.getBodyInt(8)), message.getBodyInt(12)));
                break;

            case Message.NOTIFY_SEMAPHORE_DELETE:
                //printMessage(message, "Received Message.NOTIFY_SEMAPHORE_DELETE");
                sprayEvent(new SemaphoreDeleteNotificationEvent(this, timeStamp, ident));
                break;

            case Message.NOTIFY_SEMAPHORE_UPDATE:
                //printMessage(message, "Received Message.NOTIFY_SEMAPHORE_UPDATE");
                sprayEvent(new SemaphoreUpdateNotificationEvent(this, timeStamp, ident, message.getBodyInt(8), message.getBodyInt(12)));
                break;

            case Message.NOTIFY_USERMESSAGE:

                //if (DEBUG_USERMESSAGE) System.out.println("engineconnector: usermessage recieved");

                /* ident - bytes 0-3 already set at top of switch statement
                 * if the identifier is negative then the message is internal
                 */
                if (ident >= 0) {

                    //if (DEBUG_USERMESSAGE) System.out.println("engineconnector: usermessage not processed");

                    //get timestamp - 64 bit long - bytes 4-11
                    timeStamp = message.getBodyLong(4);
                
                    /* get size of string - if 0 then
                     * message is an internal message 
                     * no TestBench message is generated
                     */
                    if (message.getBodyInt(12) > 0) {
                        sprayEvent(new MessageNotificationEvent(this, timeStamp, ident, message.getTailString(0)));
                    }//end if
   
                }//end if

                break;

            case Message.CONTROL_FAILED:
                
            	//System.out.println("Received Message.CONTROL_FAILED [" + message.getTailString(0) + "]");
            
                ident = -1;
                sprayEvent(new FailureEvent(this, timeStamp, ident, message.getBodyInt(0), message.getTailString(0)));
                break;

            case Message.RESPOND_PROGRAM_EXITS:
            
            	//System.out.println("Received Message.RESPOND_PROGRAM_EXITS [" + message.getTailString(0) + "]");
            
                ident = -1;
                sprayEvent(new ProgramExitsEvent(this, timeStamp, ident, message.getBodyInt(0)));
                break;

            case Message.RESPOND_PROGRAM_ABORT:
            	
            	//System.out.println("Received Message.RESPOND_PROGRAM_ABORT [" + message.getTailString(0) + "]");
            
                ident = -1;
                sprayEvent(new ProgramAbortEvent(this, timeStamp, ident, message.getBodyInt(0)));
                break;

            case Message.CONTROL_FINISH:
            	
            	//System.out.println("Received Message.CONTROL_FINISH [" + message.getTailString(0) + "]");
            
                ident = -1;
                sprayEvent(new ProgramFinishEvent(this, timeStamp, ident));
                break;

            default:

            	//System.out.println("ControllerClietn received unknown notification");
                
            	break;
        }
    }
    
    public String getSymbol(int symbolIndex)
    {
        try
        {
        	return program.lookupSymbol(symbolIndex);
        }
        catch (ProgramException ignore){}

        return "";
    }
    
    private void sprayEvent(NotificationEvent e)
    {
        for (int i=0; i<listeners.size(); i++)
            listeners.get(i).notificationReceived(e);
    }
}
