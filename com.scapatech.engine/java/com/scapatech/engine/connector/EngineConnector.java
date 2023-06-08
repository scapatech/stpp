/*
 * @(#)EngineConnector.java      30/11/98
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.engine.connector;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Vector;

import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.engine.program.Component;
import com.scapatech.engine.program.Constant;
import com.scapatech.engine.program.Program;
import com.scapatech.engine.program.ProgramException;
import com.scapatech.engine.sea.SeaException;
import com.scapatech.engine.sea.SeaParser;
import com.scapatech.engine.utils.BytePacker;
import com.scapatech.engine.utils.Bytevec;
import com.scapatech.engine.utils.BytevecException;
import com.scapatech.engine.utils.Channel;
import com.scapatech.utils.ScapaProcess;
import com.scapatech.utils.ScapaProgressListener;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.logger.BaseLogger;
import com.scapatech.utils.logger.Logger;

public class EngineConnector extends Object implements EngineInterface, Runnable
{
    /**
    * The <code>EngineConnector</code> class acts as a basic conduit between the
    * ScaPA engine and the GUI world.
    * It provides methods for instantiation, configuration, control, monitoring
    * and destruction of a ScaPA engine.
    * A prerequisite of the useful instantiation of an EngineConnector is the
    * existence of a ScaPA Engine Listener on a known port of a known host machine.
    * This port number and host machine are properties of the EngineConnector.
    * Calling the method <code>createEngineInstance()</code> creates a socket which
    * the EngineConnector uses to communicate with the ScaPA Engine Listener, asking
    * it to instantiate a ScaPA Engine on said host, and to inform the EngineConnector
    * of the port number for communication with that Engine.
    * Calling the method <code>requestConfigure()</code> creates another socket which
    * the EngineConnector first of all uses to send the program file to the ScaPA
    * Engine. If the engine successfully manages to configure itself according to
    * this program file then the socket is maintained and used to exchange a protocol
    * called ScaPA Engine External Protocol (SEEP) which facilitates all runtime
    * monitoring and control of the engine.
    * Once the SEEP socket is established and the engine is successfully configured the
    * EngineConnector kicks off its eager-reader thread whose job is to handle messages
    * from the engine.
    * If the messages are responses to specific requests that have been made of the
    * engine then the eager reader thread notifies the waiting transaction buffer
    * (use of the transaction buffer ensures serialisation of transactions).
    * If the messages are update notifications then the EngineConnector creates and emits
    * the appropriate events to any registered notification listeners.
    * Any object implementing the NotificationListener interface should implement its
    * own event queue and associated event handling thread in order that the
    * EngineConnector's eager reader thread can return to its task as quickly as possible.
    */

	public static final int DEFAULT_LISTENER_PORT						= 10000;
	
	public static final int VALIDATION_FAILED 							= -1;
	public static final int VALIDATION_SENDPING_FAILED 					= -2;
	public static final int VALIDATION_RECVPING_FAILED 					= -3;
	public static final int VALIDATION_PING_FAILED						= -4;
	public static final int VALIDATION_CONNECTION_FAILED_MYSTERIOUSLY 	= -5;
	public static final int VALIDATION_TIMED_OUT						= -6;
	
	public static final int SEGMENT_START_CARRIER_MESSAGE				= -100;
	public static final int SEGMENT_FINISH_CARRIER_MESSAGE				= -101;

    private static final boolean DEBUG_USERMESSAGE = false;
    
    // ScaPA Engine host machine name
    String hostName = "localhost";

    // ScaPA Listener port number
    int listenerPortNumber = DEFAULT_LISTENER_PORT;

    // ScaPA Engine port number
    int portNumber;

    // ScaPA Engine user name
    String userName;

    // ScaPA Engine password
    String password;

    // ScaPA Engine program
    Program theProgram = null;

    // Channels for communication with listener and engine processes
    Channel listenerChannel;
    Channel engineChannel;
    
    ArrayList<Channel> uiChannels = new ArrayList<Channel>();	//Channel uiChannel;
    
    // Vector of registered Engine listeners
    Vector<NotificationListener> listeners = new Vector<NotificationListener>();

    // Thread which eagerly reads messages from the engine
    Thread eagerReaderThread;
    boolean eagerReaderOK = true;

    // MessageBuffer used to serialise transactions
    MessageBuffer eagerBuffer;
    
    // MessagePool used to avoid message allocation thrashing
    MessagePool messagePool = new MessagePool();

    //used to temporarily store the bytevector until something requests it
    Bytevec fileBytevec = null;
    
    long terminationTimeout = 12000;	// Makes sure the eagerReader thread doesn't get stuck waiting forever for a response from the engine that never arrives, which seems to sometimes happen during test termination.
    
    long generalTimeout = 60000;
    
    boolean bufferEngineMessages;
    ArrayList<Message> messageBuffer = new ArrayList<Message>();	// A message buffer to hold engine messages during a reconnection.
    
    ArrayList<Message> injectMessages = new ArrayList<Message>();	// A message buffer to hold data which is injected into the message stream to any connected clients.
    
    public boolean programStartRequested = false;
    public boolean programFinishRequested = false;
    public boolean programExitsRequested = false;
    public boolean programAbortRequested = false;
    public boolean destroyEngineRequested = false;
    
    Logger logger;

    /**
     * Zero argument constructor.
     */
    public EngineConnector()
    {
        super();
        
        logger = new BaseLogger();
    }
    
    public EngineConnector(Logger logger)
    {
    	this();
    	
    	this.logger = logger;
    }

    /**
     * Constructor
     * @param hostName the name of the Engine's host machine.
     * @param userName Engine logon name.
     * @param password Engine password
     */
    public EngineConnector(String hostName, String userName, String password)
    {
        this();
        
        this.hostName = hostName;
        this.userName = userName;
        this.password = password;
    }
    
    /**
     * set Engine host machine name
     * @param hostName the name of the Engine's host machine.
     */
    public void setHostName(String hostName)
    {
        this.hostName = hostName;
    }

    /**
     * get Engine host machine name
     * @return the name of the Engine's host machine.
     */
    public String getHostName()
    {
        if (hostName == null)
        {
            return "";
        }
        return hostName;
    }

    /**
     * Set Engine user name.
     * @param userName Engine user name.
     */
    public void setUserName(String userName)
    {
        this.userName = userName;
    }

    /**
     * Get user name for the Engine.
     * @return the Engine user name.
     */
    public String getUserName()
    {
        if (userName == null)
        {
            return "null";
        }
        return userName;
    }

    /**
     * Set password for the Engine.
     * @param password Engine password.
     */
    public void setPassword(String password)
    {
        this.password = password;
    }

    /**
     * Get password for the Engine.
     * @return the Engine password.
     */
    public String getPassword()
    {
        if (password == null)
        {
            return "null";
        }
        return password;
    }
    
    public String getControllerClients()
    {
    	StringBuffer buf = new StringBuffer();
    	
    	for (int i=0; i<uiChannels.size(); i++)
    		buf.append((i==0?"":",") + ((InetSocketAddress)uiChannels.get(i).getSocket().getRemoteSocketAddress()).getHostName());
    	
    	return buf.toString();
    }

  
    /** Set the engine program.
     * @param theProgram the engine program object.
     */
    public void setTheProgram(Program theProgram)
    {
        this.theProgram = theProgram;
    }
    
    public void setLassieString(String lassie) throws EngineException
	{
        try
        {
            SeaParser parser = new SeaParser();

			Reader reader = new BufferedReader(new StringReader(lassie));
			
            setTheProgram(parser.parse(reader));
            
            reader.close();
        }
        catch (SecurityException e)
        {
            throw new EngineException("SecurityException:\n" + e.getMessage());
        }
        catch (IOException e)
        {
            throw new EngineException("IOException:\n" + e.getMessage());
        }
        catch (SeaException e)
        {
            throw new EngineException("ProgramException:\n" + e.getMessage());
        }
        catch (Exception e) // belts and braces
        {
            throw new EngineException("Exception: " + e.getClass().getName() + "\n: " + e.getMessage());
        }
	}
    
    public void setLassie(String lassie) throws EngineException
    {
        try
        {
            SeaParser parser = new SeaParser();

			Reader reader = new BufferedReader(new FileReader(lassie));
			
            setTheProgram(parser.parse(reader));
            
            reader.close();
        }
        catch (SecurityException e)
        {
            throw new EngineException("SecurityException:\n" + e.getMessage());
        }
        catch (FileNotFoundException e)
        {
            throw new EngineException("FileNotFoundException:\n" + e.getMessage());
        }
        catch (IOException e)
        {
            throw new EngineException("IOException:\n" + e.getMessage());
        }
        catch (SeaException e)
        {
            throw new EngineException("ProgramException:\n" + e.getMessage());
        }
        catch (Exception e) // belts and braces
        {
            throw new EngineException("Exception: " + e.getClass().getName() + "\n: " + e.getMessage());
        }
    }
    
    /** Get the engine program.
     * @return the engine program object.
     */
    public Program getTheProgram()
    {
        return theProgram;
    }
    
    public void setProject(String project)
    {
    	// Do nothing
    }

    /**
     * Set listener port number.
     * @param listenerPortNumber.
     */
    public void setListenerPortNumber(int listenerPortNumber)
    {
        this.listenerPortNumber = listenerPortNumber;
    }

    /**
     * Get listener port number.
     * @return the listener port number.
     */
    public int getListenerPortNumber()
    {
        return listenerPortNumber;
    }
    
    public void createUIChannel(Socket socket) throws IOException
    {
   		uiChannels.add(new Channel(socket));
    }
    
    public void destroyUIChannel(Socket socket)
    {
    	if (socket != null)
    	{
	    	int i=0;
	    	for (i=0; i<uiChannels.size(); i++)
	    	{
	    		Channel channel = uiChannels.get(i);
	    		
	    		if (channel.getSocket() == socket)
	    		{
	    			uiChannels.remove(i);
	    			try
					{
	    				channel.disconnect();
					}
	    			catch (Exception e)
					{
	    				e.printStackTrace();
					}
	
	    			break;
	    		}
	    	}
    	}
    }

    /**
     * Instantiate the Engine
     */
    public void createEngineInstance() throws ListenerException
    {
        // Instantiate the listener channel
        try
        {
            listenerChannel = new Channel(getHostName(), getListenerPortNumber());
        }
        catch (java.io.IOException e)
        {
            throw new ListenerException("Failed to connect to engine listener : " + e.getMessage());
        }
        catch (IllegalArgumentException e)
        {
            throw new ListenerException("Failed to connect to engine listener : " + e.getMessage());
        }    

        byte [] buffer = new byte[511];

        // Instantiate the request string
        String createRequest = "CREATE"+(char)9+"NONE"+(char)9+getUserName()+(char)9+getPassword()+(char)9+"controller major";

        // print out the create request
        //System.out.println("Create-Request : " + createRequest);

        // pack request string into buffer
        BytePacker.packString(buffer, 0, createRequest);

        // Send the Create-Request to the Listener.
        try
        {
            listenerChannel.send(buffer);
        }
        catch (java.io.IOException e)
        {
            try
            {
                listenerChannel.disconnect();
            }
            catch (java.io.IOException e1)
            {
                //
            }
            throw new ListenerException("Failed to send CREATE_REQUEST : " + e.getMessage());
        }

        // Receive the Create-Response from the Listener.
        try
        {
            listenerChannel.recv(buffer);
        }
        catch (java.io.IOException e)
        {
            try
            {
                listenerChannel.disconnect();
            }
            catch (java.io.IOException e1)
            {
                //
            }
            throw new ListenerException("Failed to receive CREATE_RESPOND : " + e.getMessage());
        }

        // unpack response string from buffer
        String createResponse = BytePacker.unpackString(buffer, 0);

        // Print out Create-Respond message
        //System.out.println("Create-Response : " + createResponse);

        // Disconnect listener channel
        try
        {
            listenerChannel.disconnect();
        }
        catch (java.io.IOException e)
        {
            throw new ListenerException("Failed to disconnect listener channel after receiving CREATE_RESPONSE : " + e.getMessage());
        }

        // Interpret the Create-Response
        if (createResponse.startsWith("SUCCESS"))
        {
            String restString = "UNDEFINED NUMBER";

            int tabPosition = createResponse.indexOf('\t');

            if (tabPosition != -1)
            {
                try
                {
                    restString = createResponse.substring(tabPosition + 1);
                }
                catch (StringIndexOutOfBoundsException e)
                {
                    throw new ListenerException("Engine-Port-Number not received from Engine-Listener");
                }
            }

            try
            {
                portNumber = Integer.valueOf(restString).intValue();
            }
            catch(java.lang.NumberFormatException e)
            {
                throw new ListenerException("Improperly Formatted Engine-Port-Number received from Engine-Listener");
            }

            //System.out.println("Port No for Engine-Instance = " + portNumber);

        }
        else if  (createResponse.startsWith("FAILURE"))
        {
            String restString = "UNDEFINED FAILURE";
            int tabPosition = createResponse.indexOf('\t');

            if (tabPosition != -1)
            {
                try
                {
                    restString = createResponse.substring(tabPosition + 1);
                }
                catch (StringIndexOutOfBoundsException e)
                {
                    //
                }
            }
            throw new ListenerException("Engine-Listener Failed to instantiate Engine : " + restString);
        }
        else
        {
            throw new ListenerException("CREATE-RESPONSE in unknown format.");
        }

        //System.out.println("Listener phase completed successfully!");

        // Instantiate the engine channel
        try
        {
            engineChannel = new Channel(hostName, portNumber);
        }
        catch (java.io.IOException e)
        {
            throw new ListenerException("Failed to create engine channel : " + e.getMessage());
        }
        catch (IllegalArgumentException e)
        {
            throw new ListenerException("Failed to create engine channel : " + e.getMessage());
        }    

        //System.out.println("Engine-Channel successfully created.");

    }
    
    public Element validateDistribution(Element distribution, boolean launchVisibleEngine) throws ListenerException
    {
    	int MAX_HOSTS = 100;
    	
    	Element hostsElement = (Element)distribution.getFirstChild();
    	NodeList hostNodes = hostsElement.getElementsByTagName("host");
    	
    	String instanceControllerFailureMessage = null;
    	
    	Element instanceHost = (Element)hostNodes.item(0);
    	
    	String instanceName = instanceHost.getAttribute("name");
		int instancePort = DocumentHelper.getDomNumericAttribute(instanceHost, "port", DEFAULT_LISTENER_PORT);
    	
		String msgHost = "Engine Listener on Client host: " + instanceName + ":" + instancePort;
		String msg = "connect to " + msgHost;
		
        try
        {
            try
            {
            	listenerChannel = new Channel(instanceName, instancePort);
            }
            catch (Exception e)
            {
            	boolean launchLocalEngineListener = false;
            	
            	if (launchLocalEngineListener && (InetAddress.getByName(instanceName).isLoopbackAddress() || InetAddress.getByName(instanceName).getHostAddress().equals(InetAddress.getLocalHost().getHostAddress())))
				{
    				ScapaProcess sp = null;
    				if (launchVisibleEngine)
    					sp = new ScapaProcess(new String[]{"cmd", "/C", "start", "\"Scapa Engine Listener\"", "/SEPARATE", "\""+Utilities.stdPath("runtime/engine.exe")+"\"", "listener", "sock,pipe," + instancePort}, new File(Utilities.stdPath("")));
    				else
    					sp = new ScapaProcess(new String[]{"cmd", "/C", "start", "\"Scapa Engine Listener\"", "/B", "/SEPARATE", "\""+Utilities.stdPath("runtime/engine.exe")+"\"", "listener", "sock,pipe," + instancePort}, new File(Utilities.stdPath("")));
    				
    				msg = "launch local engine listener - Launch Command:[" + sp.getArgsString() + "]";
					
					try
					{
						sp.run(ScapaProcess.SYNC_MODE_EXIT);
						
						if (sp.getReturnCode() == 0)
							Thread.sleep(1234);
						else
							throw new ListenerException(msg + " " + "Failed. Non-zero exit code: " + sp.getReturnCode());
					}
					catch (Exception ee)
					{
						throw new ListenerException(msg + " " + ee.getClass().getName() + "(" + ee.getMessage() + ")");
					}
					
					msg = "connect to " + msgHost;
					listenerChannel = new Channel(instanceName, instancePort);
				}
				else
				{
					throw e; //ScapaPlugin.DBG.info("engine controller not local - bypassing local engine listener launch attempt.");
				}
            }
            
            Element host = (Element)hostNodes.item(0);
			host.setAttribute("tested", String.valueOf(true));
			host.setAttribute("connected", String.valueOf(true));
			host.setAttribute("msg", "");
            
            msg = "formulate distribution validation query";
            StringBuffer query = new StringBuffer();
            boolean first = true;
        	for (int i=1; i<hostNodes.getLength() && i<=MAX_HOSTS; i++)
        	{
        		host = (Element)hostNodes.item(i);
        		
        		String name = host.getAttribute("name");
        		int port = DocumentHelper.getDomNumericAttribute(host, "port", DEFAULT_LISTENER_PORT);
        		
        		if (!((name.equalsIgnoreCase(instanceName) || name.equalsIgnoreCase("localhost") || name.equals("127.0.0.1")) && port == instancePort))
        		{
        			query.append((first?"":"|") + i + " " + name + " " + port + " " + host.getAttribute("protocol"));
        			first = false;
        		}
        		else
        		{
        			host.setAttribute("tested", String.valueOf(true));
        			host.setAttribute("connected", String.valueOf(true));
        			host.setAttribute("msg", "");
        		}
        	}

        	int queryLength = query.length();

            if (queryLength == 0)
            {
            	byte [] buffer = new byte[511];
            	BytePacker.packString(buffer, 0, "SE_PING");
            	
            	msg = "send SE_PING request to " + msgHost;
            	listenerChannel.send(buffer);

            	msg = "receive SE_PING response from " + msgHost;
            	listenerChannel.recv(buffer);
            	
            	msg = "parse SE_PING response from " + msgHost;
            	String response = BytePacker.unpackString(buffer, 0).trim();
            	
            	if (response.equals("SUCCESS"))
            	{
            		instanceHost.setAttribute("tested", String.valueOf(true));
            		instanceHost.setAttribute("connected", String.valueOf(true));
            		instanceHost.setAttribute("msg", "");
            	}
            	else
            		instanceControllerFailureMessage = String.valueOf(VALIDATION_PING_FAILED);
	            
	            try
	            {
	                listenerChannel.disconnect();
	            }
	            catch (Exception e){}
            }
            else
            {
	            byte [] buffer = new byte[511];
	            String createRequest = "CREATE"+(char)9+"NONE"+(char)9+getUserName()+(char)9+getPassword()+(char)9+"validator " + String.valueOf(instancePort);
	            BytePacker.packString(buffer, 0, createRequest);
	            
	            msg = "send VALIDATE request to " + msgHost;
	            listenerChannel.send(buffer);
	                
	            msg = "receive VALIDATE response from " + msgHost;
	            listenerChannel.recv(buffer);
	            
	            msg = "disconnect from " + msgHost;
	            listenerChannel.disconnect();
	
	            msg = "parse VALIDATE response from " + msgHost;
	            String validateResponse = BytePacker.unpackString(buffer, 0);
	            
	            if (validateResponse.startsWith("SUCCESS"))
	            {
	            	msg = "parse validator port number from VALIDATE response from " + msgHost;
	            	int validatorPortNumber = Integer.valueOf(validateResponse.substring(validateResponse.indexOf('\t') + 1)).intValue();
	
	                //System.out.println("Port Number for Validator Instance = " + validatorPortNumber);
	                
	                msgHost = "Validator on Client host: " + instanceName + ":" + validatorPortNumber;
	                msg = "connect to " + msgHost;
	                Channel validatorChannel = new Channel(instanceName, validatorPortNumber);
	                
	                /*
		            Element host = (Element)hostNodes.item(0);
					host.setAttribute("tested", String.valueOf(true));
					host.setAttribute("connected", String.valueOf(true));
					host.setAttribute("msg", "");
	                
	                msg = "formulate distribution validation query";
	                StringBuffer query = new StringBuffer();
	                boolean first = true;
		        	for (int i=1; i<hostNodes.getLength() && i<=MAX_HOSTS; i++)
		        	{
		        		host = (Element)hostNodes.item(i);
		        		
		        		String name = host.getAttribute("name");
		        		int port = DocumentHelper.getDomNumericAttribute(host, "port", DEFAULT_LISTENER_PORT);
		        		
		        		//if (!name.equalsIgnoreCase(instanceName) && port != instancePort)
		        		{
		        			query.append((first?"":"|") + i + " " + name + " " + port + " " + host.getAttribute("protocol"));
		        			first = false;
		        		}
		        	}
		        	int queryLength = query.length();
		        	*/
	
		        	
		        	buffer = new byte[4];
		        	
		        	msg = "pack distribution validation query length";
			        BytePacker.packInt(buffer, 0, queryLength);
		        	
			        msg = "send distribution validation query length to " + msgHost;
			        validatorChannel.send(buffer);
			        
			        msg = "pack distribution validation query";
			        byte [] querybuffer = new byte[queryLength + 1];
			        BytePacker.packString(querybuffer, 0, query.toString());
			        
			        //System.out.println(query.toString());
	
			        msg = "send distribution validation query to " + msgHost;
			        validatorChannel.send(querybuffer);
			        
			        msg = "receive distribution validation query result from " + msgHost;
		        	validatorChannel.recv(querybuffer);
		        	
		        	msg = "unpack distribution validation query result";
			        String response = BytePacker.unpackString(querybuffer, 0).trim();
			        
			        //System.out.println("Response: " + response);
			        
			        if (response.length() > 0)
			        {
			        	String [] hostResponses = response.split(":");
			        	
			        	for (int j=0; j<hostResponses.length; j++)
			        	{
			        		String [] responseComponents = hostResponses[j].split(" ");
			        		
			        		int index = Integer.parseInt(responseComponents[0]);
			        		int error = Integer.parseInt(responseComponents[1]);
			        		
			        		host = (Element)hostNodes.item(index);
			        		
							host.setAttribute("tested", String.valueOf(true));
							host.setAttribute("connected", String.valueOf(error == 0));
							host.setAttribute("msg", error == 0 ? "" : String.valueOf(error));
			        	}
			        }
			        else
			        {
			        	instanceControllerFailureMessage = "Unexpected exception processing distribution validation response - response string was empty";
			        }
	            }
	            else if  (validateResponse.startsWith("FAILURE"))
	            {
	            	msg = "parse failure message from VALIDATE response from " + msgHost;
	            	instanceControllerFailureMessage = "Engine-Listener failed to instantiate Validator : " + validateResponse.substring(validateResponse.indexOf('\t') + 1); 
	            }
	            else
	            	instanceControllerFailureMessage = "Validate response in unrecognised format.";
	        }
        }
        catch (Exception e)
        {
        	instanceControllerFailureMessage = "Failed to " + msg + " - " + e.getClass().getName() + "(" + e.getMessage() + ")";
        }

    	if (instanceControllerFailureMessage != null)
    	{
        	for (int i=0; i<hostNodes.getLength() && i<=MAX_HOSTS; i++)
        	{
        		Element host = (Element)hostNodes.item(i);

                host.setAttribute("tested", String.valueOf(true));
                host.setAttribute("connected", String.valueOf(false));
                host.setAttribute("msg", i == 0 ? instanceControllerFailureMessage : "Scapa Controller was unable to contact Engine Control host");
        	}
    	}
    	
    	for (int i=MAX_HOSTS+1; i<hostNodes.getLength(); i++)
    	{
    		Element host = (Element)hostNodes.item(i);
    		
            host.setAttribute("tested", String.valueOf(false));
            host.setAttribute("connected", String.valueOf(false));
            host.setAttribute("msg", "Exceeded maximum hosts (" + MAX_HOSTS + ") for client distribution validation");
    	}
    	
    	return distribution;
    }

    public Element validateDistributionOld(Element distribution)
    {
    	//String hostsString = new DocumentHelper().convertDocumentToStringNoDTD(distribution.getOwnerDocument());
    	
    	Element hostsElement = (Element)distribution.getFirstChild();
    	NodeList hostNodes = hostsElement.getElementsByTagName("host");
    	
    	String instanceControllerFailureMessage = null;
    	
    	Element instanceHost = (Element)hostNodes.item(0);
    	
    	String instanceName = instanceHost.getAttribute("name");
		int instancePort = DocumentHelper.getDomNumericAttribute(instanceHost, "port", DEFAULT_LISTENER_PORT);

		boolean pung = false;
		
		try
        {
            listenerChannel = new Channel(instanceName, instancePort);
            
            try
            {
            	byte [] buffer = new byte[511];
            	
            	BytePacker.packString(buffer, 0, "SE_PING");
            	
	            listenerChannel.send(buffer);
	            
	            try
	            {
	            	listenerChannel.recv(buffer);
	            	
	            	String response = BytePacker.unpackString(buffer, 0).trim();
	            	
	            	if (response.equals("SUCCESS"))
	            	{
	            		pung = true;

	            		instanceHost.setAttribute("tested", String.valueOf(true));
	            		instanceHost.setAttribute("connected", String.valueOf(true));
	            		instanceHost.setAttribute("msg", "");

	            	}
	            	else
	            		instanceControllerFailureMessage = String.valueOf(VALIDATION_PING_FAILED);
	            }
	            catch (Exception e)
	            {
	            	instanceControllerFailureMessage = String.valueOf(VALIDATION_RECVPING_FAILED);
	            }
            }
            catch (Exception e)
            {
            	instanceControllerFailureMessage = String.valueOf(VALIDATION_SENDPING_FAILED);
            }
            
            try
            {
                listenerChannel.disconnect();
            }
            catch (Exception e){}
        }
        catch (Exception e)
        {
        	instanceControllerFailureMessage = "Failed to connect to engine listener on Engine Control host (" + e.getMessage() + ")";
        }
        
        if (pung && hostNodes.getLength() > 1)
        {
            int groupSize = 10;	// Sent queries to the engine listener in batches of 10 hosts (to avoid 511 characters upper limit on query size)
            int groupCount = ((hostNodes.getLength() - 1)/groupSize) + 1;
            int startIndex = 1;
            
            for (int i=0; i<groupCount && instanceControllerFailureMessage == null; i++)
            {
            	if (i+1 == groupCount)
            		groupSize = (hostNodes.getLength() - 1) - (i * groupSize);
            	
        		try
                {
                    listenerChannel = new Channel(instanceName, instancePort);
    	
    	            Element host = (Element)hostNodes.item(0);
    	            
    				host.setAttribute("tested", String.valueOf(true));
    				host.setAttribute("connected", String.valueOf(true));
    				host.setAttribute("msg", "");
    	            
    	            if (groupSize > 0)
    	            {
    	                try
    	                {
    		            	StringBuffer query = new StringBuffer("VALIDATE_ALL");
    		                
    			        	for (int j=startIndex; j<(startIndex + groupSize); j++)
    			        	{
    			        		host = (Element)hostNodes.item(j);
    			        		query.append("|" + j + " " + host.getAttribute("name") + " " + DocumentHelper.getDomNumericAttribute(host, "port", DEFAULT_LISTENER_PORT) + " " + host.getAttribute("protocol"));
    			        	}
    			        	
    	    	        	
    			        	byte [] buffer = new byte[511];
    	    		        BytePacker.packString(buffer, 0, query.toString());
    	    		
    	    		        try
    	    		        {
    	    		            listenerChannel.send(buffer);
    	    		            listenerChannel.recv(buffer);
    	    		            
    	    		            try
    	    		            {
    	    				        String response = BytePacker.unpackString(buffer, 0).trim();
    	    				        
    	    				        if (response.length() > 0)
    	    				        {
    	    				        	String [] hostResponses = response.split(":");
    	    				        	
    	    				        	for (int j=0; j<hostResponses.length; j++)
    	    				        	{
    	    				        		String [] responseComponents = hostResponses[j].split(" ");
    	    				        		
    	    				        		int index = Integer.parseInt(responseComponents[0]);
    	    				        		int error = Integer.parseInt(responseComponents[1]);
    	    				        		
    	    				        		host = (Element)hostNodes.item(index);
    	    				        		
    		        						host.setAttribute("tested", String.valueOf(true));
    		        						host.setAttribute("connected", String.valueOf(error == 0));
    		        						host.setAttribute("msg", error == 0 ? "" : String.valueOf(error));
    	    				        	}
    	    				        }
    	    				        else
    	    				        {
    	    				        	instanceControllerFailureMessage = "Unexpected exception processing distribution validation response - response string was empty";
    	    				        }
    	    		            }
    	    	                catch (Exception e)
    	    	                {
    	    	                	instanceControllerFailureMessage = "Unexpected exception processing distribution validation response (" + e.getMessage() + ")";
    	    	                }
    				        }
    				        catch (Exception e)
    				        {
    				        	instanceControllerFailureMessage = "Connection to engine listener on Engine Control host failed during distribution validation (" + e.getMessage() + ")";
    				        }
    	                }
    	                catch (Exception e)
    	                {
    	                	instanceControllerFailureMessage = "Unexpected exception processing distribution validation query (" + e.getMessage() + ")";
    	                }
    	            }        	
    		        try
    		        {
    		            listenerChannel.disconnect();
    		        }
    		        catch (Exception e){}
    		    }
    		    catch (Exception e)
    		    {
    		    	instanceControllerFailureMessage = "Failed to connect to engine listener on Engine Control host (" + e.getMessage() + ")";
    		    }
            	
            	startIndex += groupSize;
            }
        }
        
    	if (instanceControllerFailureMessage != null)
    	{
        	for (int i=0; i<hostNodes.getLength(); i++)
        	{
        		Element host = (Element)hostNodes.item(i);

                host.setAttribute("tested", String.valueOf(true));
                host.setAttribute("connected", String.valueOf(false));
                host.setAttribute("msg", i == 0 ? instanceControllerFailureMessage : "Scapa Controller was unable to contact Engine Control host");
        	}
    	}
        
        return distribution;
    }
    
    /*
    public void validateDistribution(String distribution) throws ListenerException, EngineException
    {
        if (distribution != null && distribution.trim().length() > 0)
        {
	    	StringBuffer errorMessage = new StringBuffer();
	        
	        String [] hosts = distribution.trim().split(":::");
	        
	        for (int i=0; i<hosts.length; i++)
	        {
	            try
	            {
	                listenerChannel = new Channel(getHostName(), getListenerPortNumber());
	            }
	            catch (java.io.IOException e)
	            {
	                throw new ListenerException("Failed to connect to engine listener : " + e.getMessage());
	            }
	            catch (IllegalArgumentException e)
	            {
	                throw new ListenerException("Failed to connect to engine listener : " + e.getMessage());
	            }
	            
	        	byte [] buffer = new byte[511];
		
		        // Instantiate the request string
		        String validateRequest = "VALIDATE:" + hosts[i];
		
		        // pack request string into buffer
		        BytePacker.packString(buffer, 0, validateRequest);
		
		        // Send the Create-Request to the Listener.
		        try
		        {
		            listenerChannel.send(buffer);
		        }
		        catch (java.io.IOException e)
		        {
		            try
		            {
		                listenerChannel.disconnect();
		            }
		            catch (java.io.IOException e1){}
	
		            throw new ListenerException("Failed to send VALIDATE_REQUEST : " + e.getMessage());
		        }
		
		        // Receive the Create-Response from the Listener.
		        try
		        {
		            listenerChannel.recv(buffer);
		        }
		        catch (java.io.IOException e)
		        {
		            try
		            {
		                listenerChannel.disconnect();
		            }
		            catch (java.io.IOException e1){}
	
		            throw new ListenerException("Failed to receive VALIDATE_RESPOND : " + e.getMessage());
		        }
		
		        // unpack response string from buffer
		        String validateResponse = BytePacker.unpackString(buffer, 0);
		
		        // Interpret the Validate-Response
		        if  (validateResponse.startsWith("FAILURE"))
		        {
		            String restString = "UNDEFINED FAILURE";
		            int tabPosition = validateResponse.indexOf('\t');
	
		            if (tabPosition != -1)
		            {
		                try
		                {
		                    restString = validateResponse.substring(tabPosition + 1);
		                }
		                catch (StringIndexOutOfBoundsException e){}
		            }
		            
		            errorMessage.append((errorMessage.length() == 0 ? "":"\n") + hosts[i] + " - " + restString);
		        }
		        
			    // Disconnect listener channel
		        try
		        {
		            listenerChannel.disconnect();
		        }
		        catch (java.io.IOException e)
		        {
		            throw new ListenerException("Failed to disconnect listener channel after receiving VALIDATE_RESPONSE : " + e.getMessage());
		        }
	        }
	        
	        if (errorMessage.length() > 0)
	        	throw new ListenerException(errorMessage.toString());
        }
    }
    */
    
    /**
     * Send the program file to the Engine.
     */
    public void requestConfigure() throws EngineException
    {
    	String methodDesc = getClass().getSimpleName() + ".requestConfigure()";
    	
        byte [] buffer = new byte[4];

        int     fileLength = 0;
        Bytevec fileBytevec = null;

        // Encode the program
        try
        {
            fileBytevec = theProgram.encode();
            fileLength  = fileBytevec.getPointer();
        }
        catch (ProgramException e)
        {
            if (fileBytevec != null)
            	fileBytevec.tidyUp();
            
            sprayEvent(methodDesc, new FailureEvent(this, Long.MAX_VALUE, -1, -1, "Failed to encode program (" + e.getMessage() + ")"));
            throw new EngineException("Failed to encode program : " + e.getMessage());
        }       
        catch (BytevecException e)
        {
            if (fileBytevec != null) fileBytevec.tidyUp();
            
            sprayEvent(methodDesc, new FailureEvent(this, Long.MAX_VALUE, -1, -1, "Failed to access encoded program length (" + e.getMessage() + ")"));
            throw new EngineException("Failed to access encoded program : " + e.getMessage());
        }

        //System.out.println("Sending Configure-Request.");

        // Send the Configure-Request TAG.
        BytePacker.packInt(buffer, 0, 1);
        try
        {
            engineChannel.send(buffer, 4);
        }
        catch(java.io.IOException e)
        {
            fileBytevec.tidyUp();
            
            try
            {
                engineChannel.disconnect();
            }
            catch (java.io.IOException e1)
            {
                //
            }
            sprayEvent(methodDesc, new FailureEvent(this, Long.MAX_VALUE, -1, -1, "Failed to send CONFIGURE_REQUEST (" + e.getMessage() + ")"));
            throw new EngineException("Failed to send CONFIGURE_REQUEST (Program Tag) : " + e.getMessage());
        }

        // Send the Configure-Request PROGRAM-LENGTH.
        BytePacker.packInt(buffer, 0, fileLength);
        try
        {
            engineChannel.send(buffer, 4);
        }
        catch(java.io.IOException e)
        {
            fileBytevec.tidyUp();
            
            try
            {
                engineChannel.disconnect();
            }
            catch (java.io.IOException e1)
            {
                //
            }
            sprayEvent(methodDesc, new FailureEvent(this, Long.MAX_VALUE, -1, -1, "Failed to send Program Length (" + e.getMessage() + ")"));
            throw new EngineException("Failed to send CONFIGURE_REQUEST (Program length) : " + e.getMessage());
        }

        // Send the Configure-Request PROGRAM.
        try
        {
            fileBytevec.send(engineChannel);
        }
        catch (BytevecException e)
        {
            fileBytevec.tidyUp();
            
            try
            {
                engineChannel.disconnect();
            }
            catch(java.io.IOException e1)
            {
                //
            }
            sprayEvent(methodDesc, new FailureEvent(this, Long.MAX_VALUE, -1, -1, "Failed to send Program (" + e.getMessage() + ")"));
            throw new EngineException("Failed to send CONFIGURE_REQUEST (Program Data) : " + e.getMessage());
        }    

        // Receive the Configure-Respond.
        try
        {
            engineChannel.recv(buffer, 4);
        }
        catch (java.io.IOException e)
        {
            try
            {
                engineChannel.disconnect();
            }
            catch(java.io.IOException e1)
            {
                //
            }
            sprayEvent(methodDesc, new FailureEvent(this, Long.MAX_VALUE, -1, -1, "Failed to receive CONFIGURE_RESPONSE (" + e.getMessage() + ")"));
            throw new EngineException("Failed to receive CONFIGURE_RESPONSE : " + e.getMessage());
        }
        
        // Get rid of the byte vector's tmp file
        fileBytevec.tidyUp();        

        // Interpret the response
        int status = BytePacker.unpackInt(buffer, 0);

        //System.out.println("Status : " + status);

        if (status != Message.RESPONSE_SUCCESS)
        {
            try
            {
                engineChannel.disconnect();
            }
            catch (java.io.IOException e)
            {
                //
            }
            sprayEvent(methodDesc, new FailureEvent(this, Long.MAX_VALUE, -1, status, "Engine configuration failed."));
            throw new EngineException("Engine configuration failed.");
        }

        // kick off the eager reader
        eagerBuffer = new MessageBuffer();
        eagerReaderStart();
    }
    
    public String getSymbol(int symbolIndex)
    {
        try
        {
          return theProgram.lookupSymbol(symbolIndex);
        }
        catch (ProgramException e)
        {
          // ignore
        }

        return "";
    }

    public String getComponent(int componentIndex)
    {
      try
      {
        Component component = theProgram.lookupComponent(componentIndex);

        if (component != null)
        {
          return component.getName();
        }
      }
      catch (ProgramException e)
      {
        // ignore
      }

      return "";
    }

    public byte getConstantByte(String name) throws EngineException
    {
      try
      {
        return ((Byte) getConstantValue(name)).byteValue();
      }
      catch (ClassCastException e)
      {
        throw new EngineException("Requested byte program constant not of type byte " + e.getMessage());
      }
    }

    public short getConstantShort(String name) throws EngineException
    {
      try
      {
        return ((Short) getConstantValue(name)).shortValue();
      }
      catch (ClassCastException e)
      {
        throw new EngineException("Requested short program constant not of type short " + e.getMessage());
      }
    }

    public int getConstantInt(String name) throws EngineException
    {
      try
      {
        return ((Integer) getConstantValue(name)).intValue();
      }
      catch (ClassCastException e)
      {
        throw new EngineException("Requested int program constant not of type int " + e.getMessage());
      }
    }

    public long getConstantLong(String name) throws EngineException
    {
      try
      {
        return ((Long) getConstantValue(name)).longValue();
      }
      catch (ClassCastException e)
      {
        throw new EngineException("Requested long program constant not of type long " + e.getMessage());
      }
    }

    public float getConstantFloat(String name) throws EngineException
    {
      try
      {
        return ((Float) getConstantValue(name)).floatValue();
      }
      catch (ClassCastException e)
      {
        throw new EngineException("Requested float program constant not of type float " + e.getMessage());
      }
    }

    public double getConstantDouble(String name) throws EngineException
    {
      try
      {
        return ((Double) getConstantValue(name)).doubleValue();
      }
      catch (ClassCastException e)
      {
        throw new EngineException("Requested double program constant not of type double " + e.getMessage());
      }
    }

    public String getConstantString(String name) throws EngineException
    {
      try
      {
        return (String) getConstantValue(name);
      }
      catch (ClassCastException e)
      {
        throw new EngineException("Requested string program constant not of type string " + e.getMessage());
      }
    }

    private Object getConstantValue(String name) throws EngineException
    {
      try
      {
        Constant constant = theProgram.lookupConstant(name);

        if (constant != null)
        {
          return constant.getValue();
        }
        else
        {
          throw new EngineException("Cannot retrieve program constant " + name);
        }
      }
      catch (ProgramException e)
      {
        throw new EngineException("Cannot retrieve program constant " + e.getMessage());
      }
    }

    private void getProfile(ScapaProgressListener spg) throws EngineException
    {
        byte [] buffer = new byte[4];

        int     fileLength = 0;
        
        if (fileBytevec != null)
        try
        {
            fileBytevec.tidyUp();
        }
        catch (Exception ignore) {}
        
        fileBytevec = null;
        
        try
        {
            engineChannel.recv(buffer);
        }
        catch (java.io.IOException e)
        {
            throw new EngineException("Failed to receive the encoded profile length : " + e.getMessage());
        }    

        fileLength = BytePacker.unpackInt(buffer, 0);

        try {
            fileBytevec = new Bytevec(fileLength, engineChannel, spg);
        } catch (BytevecException e) {
            fileBytevec.tidyUp();
            throw new EngineException("Failed to create byte vector for encoded profile (" + e.getMessage() + ")");
        }//end try catch

        // System.out.println("INFORMATION: Encoded profile length " + fileLength + " octets");
    }//end method

    public Bytevec getBytevec() {
        return fileBytevec;
    }//end method

    /**
     * Destroy the Engine
     */
    public void destroyEngineInstance() throws EngineException
    {
    	if (!destroyEngineRequested)
    	{
	    	byte [] buffer = new byte[4];
	
	        BytePacker.packInt(buffer, 0, 0);
	
	        try
	        {
	        	destroyEngineRequested = true;
	        	
	        	engineChannel.send(buffer, 4);
	        }
	        catch(java.io.IOException e)
	        {
	            throw new EngineException("Failed to send DESTROY_ENGINE_REQUEST : " + e.getMessage());
	        }
	
	        try
	        {
	            engineChannel.disconnect();
	        }
	        catch (java.io.IOException e1)
	        {
	            //
	        }
    	}
    }

    /**
     * Perform a synchronous transaction and return the response message
     * @param message the request message
     * @param expectedResponse the code of the expected response message type
     * @param id string description of the transaction
     * @return the response message
     */
    private Message getResponse(Message message, short expectedResponse, String id, long timeout) throws EngineException
    {
    	String methodDesc = getClass().getSimpleName() + ".getResponse(Type:" + expectedResponse + ", Id:" + id + ", Timeout:" + timeout + ")";
        
    	if (logger.getLogLevel() > (Logger.DEBUG + 1))
    		logger.debug(methodDesc, "Sending Request Message - " + message.describe());

        try
        {
            message.send(engineChannel);
        }
        catch(java.io.IOException e)
        {
            throw new EngineException("Failed to send " + id + " Request : " + e.getMessage());
        }

        message = eagerBuffer.get(timeout);

        if (message == null)
        {
            sprayEvent(methodDesc, new FailureEvent(this, Long.MAX_VALUE, -1, -1, "Received no response to " + id + " Request"));
            throw new EngineException("No Transaction Response", true);
        }
        else
        {
	        if (message.getType() != expectedResponse)
	        {
	            sprayEvent(methodDesc, new FailureEvent(this, Long.MAX_VALUE, -1, -1, "Received unexpected response to " + id + " Request"));
	            throw new EngineException("Unexpected Transaction Response", true);
	        }
	
	        if (expectedResponse != Message.CONTROL_FINISH) // FINISH is the only transaction without a status
	        {
	            int responseCode = message.getBodyInt(0);
	
	            if (responseCode != Message.RESPONSE_SUCCESS)
	            {
	                sprayEvent(methodDesc, new FailureEvent(this, Long.MAX_VALUE, -1,  responseCode, id + " Request Failed"));
	                throw new EngineException(id + " Request Failed", true);
	            }
	            
	            if (logger.getLogLevel() > (Logger.DEBUG + 1))
	            	logger.debug(methodDesc, "Received Success-Response Message - " + message.describe());
	        }
        }

        return message;
    }
    
    /**
     * Perform a synchronous transaction without returning the response message
     * @param message the request message
     * @param expectedResponse the code of the expected response message type
     * @param id string description of the transaction
     */
    private void doTransaction(Message message, short expectedResponse, String id) throws EngineException
    {
        doTransaction(message, expectedResponse, id, generalTimeout);
    }

    private void doTransaction(Message message, short expectedResponse, String id, long timeout) throws EngineException
    {
    	messagePool.put(getResponse(message, expectedResponse, id, timeout));
    }

    /**
     * Request the Engine to start execution of the Program.
     */
    public synchronized void programStart() throws EngineException
    {
    	String methodDesc = getClass().getSimpleName() + ".programStart()";
    	
    	if (!programStartRequested)
        {
        	programStartRequested = true;
        	
	    	Message transaction = new Message();
	
	        transaction.setType(Message.REQUEST_PROGRAM_START);
	
	        logger.debug(methodDesc, "Sending Program-Start request to engine!");
	        
	        doTransaction(transaction, Message.RESPOND_PROGRAM_START, "Program-Start");
        }
    	else
    		logger.warning(methodDesc, "Program-Start has already been called!");
    }

    /**
     * Request the Engine to abort execution of the Program.
     */
    public synchronized void programAbort() throws EngineException
    {
    	String methodDesc = getClass().getSimpleName() + ".programAbort()";
    	
    	if (!programAbortRequested)
    	{
    		programAbortRequested = true;
    		
	        Message transaction = new Message();
	
	        transaction.setType(Message.REQUEST_PROGRAM_ABORT);
	
	        logger.debug(methodDesc, "Sending Program-Abort request to engine!");
	        
	        doTransaction(transaction, Message.RESPOND_PROGRAM_ABORT, "Program-Abort", terminationTimeout);
    	}
    	else
    		logger.warning(methodDesc, "Program-Abort has already been called!");
    	
    }

    /**
     * Request the Engine to suspend execution of the Program.
     */
    public synchronized void programSuspend() throws EngineException
    {
    	String methodDesc = getClass().getSimpleName() + ".programSuspend()";
    	
        Message transaction = new Message();

        transaction.setType(Message.REQUEST_PROGRAM_SUSPEND);
        
        logger.debug(methodDesc, "Sending Program-Suspend request to engine!");

        doTransaction(transaction, Message.RESPOND_PROGRAM_SUSPEND, "Program-Suspend");
    }

    /**
     * Request the Engine to continue execution of the Program.
     */
    public synchronized void programContinue() throws EngineException
    {
    	String methodDesc = getClass().getSimpleName() + ".programContinue()";
    	
        Message transaction = new Message();

        transaction.setType(Message.REQUEST_PROGRAM_CONTINUE);
        
        logger.debug(methodDesc, "Sending Program-Continue request to engine!");

        doTransaction(transaction, Message.RESPOND_PROGRAM_CONTINUE, "Program-Continue");
    }

    /**
     * Request the Engine to exit.
     */
    public synchronized void programExits() throws EngineException
    {
    	String methodDesc = getClass().getSimpleName() + ".programExits()";
    	
    	if (!programExitsRequested)
    	{
    		programExitsRequested = true;
    		
	        Message transaction = new Message();
	
	        transaction.setType(Message.REQUEST_PROGRAM_EXITS);
	        
	        logger.debug(methodDesc, "Sending Program-Exits request to engine!");
	
	        doTransaction(transaction, Message.RESPOND_PROGRAM_EXITS, "Program-Exits", terminationTimeout);
    	}
    	else
    		logger.warning(methodDesc, "Program-Exits has already been called!");
    }

    /**
     * Request the Engine to finish the program
     */
    public synchronized void programFinish(ScapaProgressListener spg) throws EngineException
    {
    	String methodDesc = getClass().getSimpleName() + ".programFinish()";
    	
    	if (!programFinishRequested)
    	{
    		programFinishRequested = true;
    		
    		Message transaction = new Message();
	
	        transaction.setType(Message.CONTROL_FINISH);
	        
	        logger.debug(methodDesc, "Sending Program-Exits request to engine!");
	
	        doTransaction(transaction, Message.CONTROL_FINISH, "Program-Finish", terminationTimeout);
	        
	        getProfile(spg);
    	}
    	else
    		logger.warning(methodDesc, "Program-Finish has already been called!");
    }
    
    /**
     * Request the Engine to finish the program
     */
    public synchronized void programFinish() throws EngineException
    {
        programFinish(null);
    }

    /**
     * Request the Engine to attach an agent.
     * @param agentID the identifier of the agent.
     */
    public synchronized void agentAttach(int agentID) throws EngineException
    {
        Message transaction = new Message();

        transaction.setType(Message.REQUEST_AGENT_ATTACH);
        transaction.setBodyInt(4, agentID);

        doTransaction(transaction, Message.RESPOND_AGENT_ATTACH, "Agent-Attach");
    }

    /**
     * Request the Engine to detach an agent.
     * @param agentID the identifier of the agent.
     */
    public synchronized void agentDetach(int agentID) throws EngineException
    {
        Message transaction = new Message();

        transaction.setType(Message.REQUEST_AGENT_DETACH);
        transaction.setBodyInt(4, agentID);

        doTransaction(transaction, Message.RESPOND_AGENT_DETACH, "Agent-Detach");
    }

    /**
     * Request the Engine to attach a variable.
     * @param variableID the identifier of the variable.
     */
    public synchronized void variableAttach(int variableID) throws EngineException
    {
        Message transaction = new Message();

        transaction.setType(Message.REQUEST_VARIABLE_ATTACH);
        transaction.setBodyInt(4, variableID);

        doTransaction(transaction, Message.RESPOND_VARIABLE_ATTACH, "Variable-Attach");
    }

    /**
     * Request the Engine to detach a variable.
     * @param variableID the identifier of the variable.
     */
    public synchronized void variableDetach(int variableID) throws EngineException
    {
        Message transaction = new Message();

        transaction.setType(Message.REQUEST_VARIABLE_DETACH);
        transaction.setBodyInt(4, variableID);

        doTransaction(transaction, Message.RESPOND_VARIABLE_DETACH, "Variable-Detach");
    }

    /**
     * Request the Engine to store a value into a Visible Variable.
     * @param variableID the identifier of the variable.
     */
    private void variableStore(Message transaction, int variableID) throws EngineException
    {
    	transaction.setType(Message.REQUEST_VARIABLE_STORE);
        transaction.setBodyInt(4, variableID);

        doTransaction(transaction, Message.RESPOND_VARIABLE_STORE, "Variable-Store");
    }

    /**
     * Request the Engine to store a byte value into a Visible Variable.
     * @param variableID the identifier of the variable.
     * @param variableValue the value to be stored.
     */
    public synchronized void variableStore(int variableID, byte variableValue) throws EngineException
    {
        Message transaction = new Message();

        transaction.setTailByte(0, variableValue);
        transaction.setBodyInt(8, Program.SE_BYTE_T);
        transaction.setBodyInt(12, 1);

        variableStore(transaction, variableID);
    }

    /**
     * Request the Engine to store a short value into a Visible Variable.
     * @param variableID the identifier of the variable.
     * @param variableValue the value to be stored.
     */
    public synchronized void variableStore(int variableID, short variableValue) throws EngineException
    {
        Message transaction = new Message();

        transaction.setTailShort(0, variableValue);
        transaction.setBodyInt(8, Program.SE_SHORT_T);
        transaction.setBodyInt(12, 2);

        variableStore(transaction, variableID);
    }

    /**
     * Request the Engine to store an integer value into a Visible Variable.
     * @param variableID the identifier of the variable.
     * @param variableValue the value to be stored.
     */
    public synchronized void variableStore(int variableID, int variableValue) throws EngineException
    {
    	Message transaction = new Message();

        transaction.setTailInt(0, variableValue);
        transaction.setBodyInt(8, Program.SE_INT_T);
        transaction.setBodyInt(12, 4);

        variableStore(transaction, variableID);
    }

    /**
     * Request the Engine to store a long value into a Visible Variable.
     * @param variableID the identifier of the variable.
     * @param variableValue the value to be stored.
     */
    public synchronized void variableStore(int variableID, long variableValue) throws EngineException
    {
        // NB The Engine doesn't recognise Longs at the moment
        // Performing this transaction will mess up the engine (11/12/98)
        Message transaction = new Message();

        transaction.setTailLong(0, variableValue);
        transaction.setBodyInt(8, Program.SE_LONG_T);
        transaction.setBodyInt(12, 8);

        variableStore(transaction, variableID);
    }

    /**
     * Request the Engine to store a float value into a Visible Variable.
     * @param variableID the identifier of the variable.
     * @param variableValue the value to be stored.
     */
    public synchronized void variableStore(int variableID, float variableValue) throws EngineException
    {
        Message transaction = new Message();

        transaction.setTailFloat(0, variableValue);
        transaction.setBodyInt(8, Program.SE_FLOAT_T);
        transaction.setBodyInt(12, 4);

        variableStore(transaction, variableID);
    }

    /**
     * Request the Engine to store a double value into a Visible Variable.
     * @param variableID the identifier of the variable.
     * @param variableValue the value to be stored.
     */
    public synchronized void variableStore(int variableID, double variableValue) throws EngineException
    {
        Message transaction = new Message();

        transaction.setTailDouble(0, variableValue);
        transaction.setBodyInt(8, Program.SE_DOUBLE_T);
        transaction.setBodyInt(12, 8);

        variableStore(transaction, variableID);
    }

    /**
     * Request the Engine to store a string value into a Visible Variable.
     * @param variableID the identifier of the variable.
     * @param variableValue the value to be stored.
     */
    public synchronized void variableStore(int variableID, String variableValue) throws EngineException
    {
        Message transaction = new Message();

        transaction.setTailString(0, variableValue);
        transaction.setBodyInt(8, Program.SE_STRING_T);
        transaction.setBodyInt(12, variableValue.length() + 1);

        variableStore(transaction, variableID);
    }

    /**
     * Generic (type-independent) variableFetch called by the type-dependent variableFetch methods
     * @param message the request message already instantiated by the calling method
     * @variableID the identifier of the variable whose value is being fetched
     * @return the response message whose tail contains the fetched value
     */
    private Message variableFetch(Message transaction, int variableID) throws EngineException
    {
        transaction.setType(Message.REQUEST_VARIABLE_FETCH);
        transaction.setBodyInt(4, variableID);

        return getResponse(transaction, Message.RESPOND_VARIABLE_FETCH, "Variable-Fetch", 0);
    }

    /**
     * Request the Engine to return the value of a Visible Variable as a byte.
     * @param variableID the identifier of the variable.
     * @return the value of the variable
     */
    public synchronized byte variableFetchByte(int variableID) throws EngineException
    {
        Message transaction = new Message();

        transaction.setBodyInt(8, Program.SE_BYTE_T);

        Message m = variableFetch(transaction, variableID);
        
        byte v = m.getTailByte(0);
        
        messagePool.put(m);
        
        return v;
    }

    /**
     * Request the Engine to return the value of a Visible Variable as a short.
     * @param variableID the identifier of the variable.
     * @return the value of the variable
     */
    public synchronized short variableFetchShort(int variableID) throws EngineException
    {
        Message transaction = new Message();

        transaction.setBodyInt(8, Program.SE_SHORT_T);

        Message m = variableFetch(transaction, variableID);
        
        short v = m.getTailShort(0);
        
        messagePool.put(m);
        
        return v;
        
    }

    /**
     * Request the Engine to return the value of a Visible Variable as an integer.
     * @param variableID the identifier of the variable.
     * @return the value of the variable
     */
    public synchronized int variableFetchInt(int variableID) throws EngineException
    {
        Message transaction = new Message();

        transaction.setBodyInt(8, Program.SE_INT_T);

        Message m = variableFetch(transaction, variableID);
        
        int v = m.getTailInt(0);
        
        messagePool.put(m);
        
        return v;
    }

    /**
     * Request the Engine to return the value of a Visible Variable as a long.
     * @param variableID the identifier of the variable.
     * @return the value of the variable
     */
    public synchronized long variableFetchLong(int variableID) throws EngineException
    {
        Message transaction = new Message();

        transaction.setBodyInt(8, Program.SE_LONG_T);

        Message m = variableFetch(transaction, variableID);
        
        long v = m.getTailLong(0);
        
        messagePool.put(m);
        
        return v;
    }

    /**
     * Request the Engine to return the value of a Visible Variable as a float.
     * @param variableID the identifier of the variable.
     * @return the value of the variable
     */
    public synchronized float variableFetchFloat(int variableID) throws EngineException
    {
        Message transaction = new Message();

        transaction.setBodyInt(8, Program.SE_FLOAT_T);

        Message m = variableFetch(transaction, variableID);
        
        float v = m.getTailFloat(0);
        
        messagePool.put(m);
        
        return v;
    }

    /**
     * Request the Engine to return the value of a Visible Variable as a double.
     * @param variableID the identifier of the variable.
     * @return the value of the variable
     */
    public synchronized double variableFetchDouble(int variableID) throws EngineException
    {
        Message transaction = new Message();

        transaction.setBodyInt(8, Program.SE_DOUBLE_T);

        Message m = variableFetch(transaction, variableID);
        
        double v = m.getTailDouble(0);
        
        messagePool.put(m);
        
        return v;
    }

    /**
     * Request the Engine to return the value of a Visible Variable as a string.
     * @param variableID the identifier of the variable.
     * @return the value of the variable
     */
    public synchronized String variableFetchString(int variableID) throws EngineException
    {
        Message transaction = new Message();

        transaction.setBodyInt(8, Program.SE_STRING_T);

        Message m = variableFetch(transaction, variableID);
        
        String v = m.getTailString(0);
        
        messagePool.put(m);
        
        return v;
    }

    /**
     * Request the Engine to attach a semaphore.
     * @param semaphoreID the identifier of the semaphore.
     */
    public synchronized void semaphoreAttach(int semaphoreID) throws EngineException
    {
        Message transaction = new Message();

        transaction.setType(Message.REQUEST_SEMAPHORE_ATTACH);
        transaction.setBodyInt(4, semaphoreID);

        doTransaction(transaction, Message.RESPOND_SEMAPHORE_ATTACH, "Semaphore-Attach");
    }

    /**
     * Request the Engine to detach a semaphore.
     * @param semaphoreID the identifier of the semaphore.
     */
    public synchronized void semaphoreDetach(int semaphoreID) throws EngineException
    {
        Message transaction = new Message();

        transaction.setType(Message.REQUEST_SEMAPHORE_DETACH);
        transaction.setBodyInt(4, semaphoreID);

        doTransaction(transaction, Message.RESPOND_SEMAPHORE_DETACH, "Semaphore-Detach");
    }

    /**
     * Request the Engine to signal a Visible Semaphore.
     * @param semaphoreID the identifier of the semaphore.
     * @param semaphoreCount the count of signals to effect on the semaphore.
     */
    public synchronized void semaphoreSignal(int semaphoreID, int semaphoreCount) throws EngineException
    {
        Message transaction = new Message();

        transaction.setType(Message.REQUEST_SEMAPHORE_SIGNAL);
        transaction.setBodyInt(4, semaphoreID);
        transaction.setBodyInt(8, semaphoreCount);

        doTransaction(transaction, Message.RESPOND_SEMAPHORE_SIGNAL, "Semaphore-Signal");
    }

    /**
     * Request the Engine to wait a Visible Semaphore.
     * @param semaphoreID the identifier of the semaphore.
     * @param semaphoreCount the count of waits to effect on the semaphore.
     */
    public synchronized void semaphoreWait(int semaphoreID, int semaphoreCount) throws EngineException
    {
        Message transaction = new Message();

        transaction.setType(Message.REQUEST_SEMAPHORE_WAIT);
        transaction.setBodyInt(4, semaphoreID);
        transaction.setBodyInt(8, semaphoreCount);

        doTransaction(transaction, Message.RESPOND_SEMAPHORE_WAIT, "Semaphore-Wait");
    }

    /**
     * Request the Engine to attach a spawn.
     * @param spawnID the identifier of the spawn.
     */
    public synchronized void spawnAttach(int spawnID) throws EngineException
    {
        Message transaction = new Message();

        transaction.setType(Message.REQUEST_SPAWN_ATTACH);
        transaction.setBodyInt(4, spawnID);

        doTransaction(transaction, Message.RESPOND_SPAWN_ATTACH, "Spawn-Attach");
    }

    /**
     * Request the Engine to detach a spawn.
     * @param spawnID the identifier of the spawn.
     */
    public synchronized void spawnDetach(int spawnID) throws EngineException
    {
        Message transaction = new Message();

        transaction.setType(Message.REQUEST_SPAWN_DETACH);
        transaction.setBodyInt(4, spawnID);

        doTransaction(transaction, Message.RESPOND_SPAWN_DETACH, "Spawn-Detach");
    }


    /**
     * Register Notification Listener.
     * @param listener the NotificationListener.
     */
    public synchronized void addNotificationListener(NotificationListener listener)
    {
        listeners.addElement(listener);
    }

    /**
     * De-Register Notification Listener
     * @param listener the NotificationListener
     */
    public synchronized void removeNotificationListener(NotificationListener listener)
    {
        listeners.removeElement(listener);
    }
    
    public void setBufferEngineMessages(boolean buffer)
    {
    	synchronized(messageBuffer)
    	{
	    	if (buffer)
	    		addBufferFlushedMessage();
	
	    	bufferEngineMessages = buffer;
    	}
    }

    public boolean getBufferEngineMessages()
    {
    	return bufferEngineMessages;
    }
    
    private void addBufferFlushedMessage()
    {
		Message bufferFlushedMessage = new Message();
		bufferFlushedMessage.setType(Message.NOTIFY_VARIABLE_UPDATE);
		bufferFlushedMessage.setBodyInt(0, -1);
		bufferFlushedMessage.setBodyInt(4, Program.SE_INT_T);
		bufferFlushedMessage.setTailInt(0, 0);
		bufferFlushedMessage.setTailLong(4, 0);
	
		messageBuffer.add(bufferFlushedMessage);
    }
    
    public synchronized void injectVariableUpdateMessage(Logger logger, int id, long ts, int value)
    {
    	synchronized(injectMessages)
    	{
	    	logger.debug(getClass().getSimpleName()+ "::injectVariableUpdateMessage()", "Injecting VariableUpdateMessage(id:" + id + ", value:" + value + ", ts:" + ts + ")");
	    	
	    	Message msg = new Message();
			msg.setType(Message.NOTIFY_VARIABLE_UPDATE);
	        msg.setBodyInt(0, id);
	        msg.setBodyInt(4, Program.SE_INT_T);
	        msg.setTailInt(0, value);
	        msg.setTailLong(4, ts);
	        
	        injectMessages.add(msg);
    	}
    }
    
    public synchronized void injectUserMessage(Logger logger, int ident, long ts, String userMsg)
    {
    	synchronized(injectMessages)
    	{
	    	logger.debug(getClass().getSimpleName()+ "::injectUserMessage()", "Injecting UserMessage(Msg:[" + userMsg + "], ts:" + ts + ")");
	    	
	    	Message msg = new Message();
			msg.setType(Message.NOTIFY_USERMESSAGE);
	        
			msg.setBodyInt(0, ident);
	        msg.setBodyInt(4, ts);
	        msg.setBodyInt(12, userMsg.length());
	        msg.setTailString(0, userMsg);
	        
	        injectMessages.add(msg);
    	}
    }
    
    private void eagerReaderStart()
    {
        if (eagerReaderThread == null)
        {
            eagerReaderOK = true;
            
        	eagerReaderThread = new Thread(this);
        	eagerReaderThread.setName(getClass().getSimpleName() + ":" + hashCode() + " - EagerReader");
        	eagerReaderThread.start();
        }
    }
    
    private void eagerReaderStop()
    {
    	eagerReaderOK = false;
    	
    	if (eagerReaderThread != null)
    	{	
    	   	for (int i=0; i<10 && eagerReaderThread.isAlive(); i++)
        		try{Thread.sleep(100);}catch(Throwable t){};
        	
        	if (eagerReaderThread.isAlive())
        		try
        		{
        			eagerReaderThread.stop();
        			eagerReaderThread = null;
        		}
        		catch(Throwable t)
        		{
        			t.printStackTrace();
        		}
        	else
            	eagerReaderThread = null;
    	}
    }
    
    /**
     * Run the Eager Reader Thread
     */
    public void run()
    {
    	String methodDesc = getClass().getSimpleName() + ".run()";
    	
        Message tmp = null;

        while (eagerReaderOK)
        {
        	if (getBufferEngineMessages())
        	{
        		try
        		{
	        		tmp = new Message();
	        		
	        		if (injectMessages.size() > 0)
	        			tmp.copy(injectMessages.remove(0));
	        		else
	            		tmp.recv(engineChannel);
	        		
	            	synchronized(messageBuffer)
	            	{
	                	// We need to make sure the first message in the buffer is the 'buffer flushed' message.
	                	// This will be the last one read out and sent on to the client layer when buffering finishes (reconnection completes).
	                	// This will will allow the client to know that the buffer is flushed and that, therefore future engine timestamps are back in synch with the engine itself. 
	                	if (messageBuffer.size() == 0)
	                		addBufferFlushedMessage();	// This should never really happen since the buffer flushed message should already have been added, but just in case...
	                	
	                	// We want to append engine message to the buffer, but always ensure the buffer flushed message remains at the end of the buffer.
	                	messageBuffer.add(messageBuffer.size()-1, tmp);
	            	}
        		}
        		catch (Throwable t)
        		{
                    sprayEvent(methodDesc, new FailureEvent(this, Long.MAX_VALUE, -1,  -1, "Connection to Engine Closed"));
                    eagerReaderOK = false;
        		}
        	}
        	else
        	{
        		try
        		{
	            	tmp = messagePool.get();
	
	            	if (messageBuffer.size() > 0)
	            		tmp.copy(messageBuffer.remove(0));
	            	else if (injectMessages.size() > 0)
	            		tmp.copy(injectMessages.remove(0));
	            	else
	            		tmp.recv(engineChannel);
	            	
	            	eagerReaderOK = handleMessage(tmp);
        		}
        		catch (Throwable t)
        		{
                    sprayEvent(methodDesc, new FailureEvent(this, Long.MAX_VALUE, -1,  -1, "Connection to Engine Closed"));
                    if (tmp != null)
                    	messagePool.put(tmp);
                    eagerReaderOK = false;
        		}
        	}
        }
        
        logger.log(null, "Thread Completed");
    }
    
    private boolean handleMessage(Message message)
    {
    	String methodDesc = getClass().getSimpleName() + ".handleMessage()";
    	
        boolean ok = true;
        
    	short messageType = message.getType();
    	
        switch (messageType & Message.CLASS)
        {
            case (Message.NOTIFY):

            	handleNotification(message);
                messagePool.put(message);
                
                break;

            case (Message.RESPOND):
                
            	eagerBuffer.set(message);
                
            	if (messageType == Message.RESPOND_PROGRAM_EXITS || messageType == Message.RESPOND_PROGRAM_ABORT)
                    handleNotification(message);

            	break;

            case (Message.CONTROL):
            	
                eagerBuffer.set(message);
                
            	if (messageType == Message.CONTROL_FINISH)
                {
                    handleNotification(message);
                    ok = false;
                }
                if (messageType == Message.CONTROL_FAILED)
                {
                    handleNotification(message);
                    ok = false;
                }
                break;

            default:
                //System.out.println("Eager Reader received an unknown message type.");
                sprayEvent(methodDesc, new FailureEvent(this, Long.MAX_VALUE, -1,  -1, "Received an unknown message type from the ScaPA Engine "));
                messagePool.put(message);
                ok = false;
                break;
        }
        
        return ok;
    }
    
    private void handleNotification(Message message)
    {
    	String methodDesc = getClass().getSimpleName() + ".handleNotification";
    	
        long timeStamp = Long.MAX_VALUE;
        int ident = message.getBodyInt(0);
        
        NotificationEvent ne = null;
        
        switch (message.getType())
        {
            case Message.NOTIFY_USERDEFINED:
            {    
            	methodDesc += "(NOTIFY_USERDEFINED)";
            	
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
                           		logger.warning(methodDesc, "Unexpected value type " + vt + "unpacking userdefined notification value " + i + " of " + nvalue);
                        }
                        
                        values[i] = value;
                    }
                }
                
                ne = new UserdefinedNotificationEvent(this, timeStamp, ident, values);
            }
            break;

            case Message.NOTIFY_SPAWN_CREATE:

            	methodDesc += "(NOTIFY_SPAWN_CREATE)";
            	
                if (message.getBodyInt(12) == Message.USERFACE_IDENTIFIER)
                	ne = new RootSpawnCreateNotificationEvent(this, timeStamp, ident, getSymbol(message.getBodyInt(8)), message.getBodyInt(12));
                else
                	ne = new SpawnCreateNotificationEvent(this, timeStamp, ident, getSymbol(message.getBodyInt(8)), message.getBodyInt(12));

                break;

            case Message.NOTIFY_SPAWN_DELETE:
                
            	methodDesc += "(NOTIFY_SPAWN_DELETE)";
            	
            	ne = new SpawnDeleteNotificationEvent(this, timeStamp, ident);
                
                break;

            case Message.NOTIFY_AGENT_START:
                
            	methodDesc += "(NOTIFY_AGENT_START)";
            	
            	ne = new AgentStartNotificationEvent(this, timeStamp, ident, getSymbol(message.getBodyInt(8)), message.getBodyInt(12));
                
                break;

            case Message.NOTIFY_AGENT_EXITS:
                
            	methodDesc += "(NOTIFY_AGENT_EXITS)";
            	
            	ne = new AgentExitsNotificationEvent(this, timeStamp, ident);
                
                break;

            case Message.NOTIFY_VARIABLE_CREATE:
                
            	methodDesc += "(NOTIFY_VARIABLE_CREATE)";
            	
            	ne = new VariableCreateNotificationEvent(this, timeStamp, ident, getSymbol(message.getBodyInt(8)), message.getBodyInt(12));
                
                break;

            case Message.NOTIFY_VARIABLE_DELETE:

            	methodDesc += "(NOTIFY_VARIABLE_DELETE)";

            	ne = new VariableDeleteNotificationEvent(this, timeStamp, ident);

                break;

            case Message.NOTIFY_VARIABLE_UPDATE:

            	methodDesc += "(NOTIFY_VARIABLE_UPDATE, ID:" + ident + ")";
            	
            	int type = message.getBodyInt(4);
            	
                switch (type)
                {
	                case 0:
	                	if (logger.getLogLevel() > (Logger.DEBUG+1))
	                		logger.debug(methodDesc, "Variable-Type:" + type + " is ignored - no notification event will be sprayed to registered notification listeners (VariableID:" + ident + ", Value:" + message.getTailInt(0) + ")");
	                	break;
                	case Program.SE_BYTE_T:
                        ne = new VariableUpdateByteNotificationEvent(this, timeStamp, ident, message.getTailByte(0));
                        break;
                    case Program.SE_SHORT_T:
                        ne = new VariableUpdateShortNotificationEvent(this, timeStamp, ident, message.getTailShort(0));
                        break;
                    case Program.SE_INT_T:
                    	ne = new VariableUpdateIntNotificationEvent(this, message.getTailLong(4), ident, message.getTailInt(0));
                        break;
                    case Program.SE_LONG_T:
                        ne = new VariableUpdateLongNotificationEvent(this, timeStamp, ident, message.getTailLong(0));
                        break;
                    case Program.SE_FLOAT_T:
                    	ne = new VariableUpdateFloatNotificationEvent(this, timeStamp, ident, message.getTailFloat(0));
                        break;
                    case Program.SE_DOUBLE_T:
                        ne = new VariableUpdateDoubleNotificationEvent(this, timeStamp, ident, message.getTailDouble(0));
                        break;
                    case Program.SE_STRING_T:
                    	ne = new VariableUpdateStringNotificationEvent(this, timeStamp, ident, message.getTailString(0));
                        break;
                    default:
                    	if (logger.getLogLevel() > (Logger.DEBUG+1))
                    		logger.debug(methodDesc, "Unknown Variable-Type:" + type + " - no notification event will be sprayed to registered notification listeners");
                }

                break;

            case Message.NOTIFY_SEMAPHORE_CREATE:

            	methodDesc += "(NOTIFY_SEMAPHORE_CREATE)";

            	ne = new SemaphoreCreateNotificationEvent(this, timeStamp, ident, getSymbol(message.getBodyInt(8)), message.getBodyInt(12));
                
                break;

            case Message.NOTIFY_SEMAPHORE_DELETE:
                
            	methodDesc += "(NOTIFY_SEMAPHORE_DELETE)";
                
            	ne = new SemaphoreDeleteNotificationEvent(this, timeStamp, ident);
            	
                break;

            case Message.NOTIFY_SEMAPHORE_UPDATE:
                
            	methodDesc += "(NOTIFY_SEMAPHORE_UPDATE)";
            	
            	ne = new SemaphoreUpdateNotificationEvent(this, timeStamp, ident, message.getBodyInt(8), message.getBodyInt(12));
                
                break;

            case Message.NOTIFY_USERMESSAGE:

            	methodDesc += "(NOTIFY_USERMESSAGE)";
            	
                /* ident - bytes 0-3 already set at top of switch statement
                 * if the identifier is negative then the message is internal
                 */
                if (ident >= 0 || ident == SEGMENT_START_CARRIER_MESSAGE || ident == SEGMENT_FINISH_CARRIER_MESSAGE)
                {

                    if (DEBUG_USERMESSAGE) System.out.println("engineconnector: usermessage not processed");

                    //get timestamp - 64 bit long - bytes 4-11
                    timeStamp = message.getBodyLong(4);
                
                    /* get size of string - if 0 then
                     * message is an internal message 
                     * no TestBench message is generated
                     */
                    if (message.getBodyInt(12) > 0)
                    	ne = new MessageNotificationEvent(this, timeStamp, ident, message.getTailString(0));
                    else
                    	logger.debug(methodDesc, "Internal-Use-Only - Empty message - no notification event will be sprayed to registered notification listeners");
                }
                else
                	logger.debug(methodDesc, "Internal-Use-Only - Identifier:[" + ident + "] - no notification event will be sprayed to registered notification listeners");

                break;

            case Message.CONTROL_FAILED:

            	methodDesc += "(NOTIFY_CONTROL_FAILED)";
                
                ne = new FailureEvent(this, timeStamp, ident=-1, message.getBodyInt(0), message.getTailString(0));
                
                break;

            case Message.RESPOND_PROGRAM_EXITS:
            	
            	methodDesc += "(NOTIFY_PROGRAM_EXITS)";
                
            	ne = new ProgramExitsEvent(this, timeStamp, ident=-1, message.getBodyInt(0));
                
                break;

            case Message.RESPOND_PROGRAM_ABORT:

            	methodDesc += "(NOTIFY_PROGRAM_ABORT)";

            	ne = new ProgramAbortEvent(this, timeStamp, ident=-1, message.getBodyInt(0));
                
                break;

            case Message.CONTROL_FINISH:
            	
            	methodDesc += "(CONTROL_FINISH)";
                
            	ne = new ProgramFinishEvent(this, timeStamp, ident=-1);
                
                break;

            default:
            	logger.error(methodDesc, "Unrecognised notification message type:" + message.getType() + " (Message - " + message.describe() + ")");
                break;
        }
        
        if (ne != null)
       		sprayEvent(methodDesc, ne);
        
        informClient(message);
    }
    
    private void informClient(Message message)
    {
    	int i = 0;
    	while (i < uiChannels.size())
    	{
    		Channel channel = uiChannels.get(i);
    		
    		try
			{
    			message.send(channel);
    			i++;
			}
    		catch (Exception e)
			{
    			e.printStackTrace();
    			
    			uiChannels.remove(i);
    			
    			try
				{
    				channel.disconnect();
				}
    			catch (Exception ee)
				{
    				e.printStackTrace();
				}
			}
    	}
    }
    
    private void sprayEvent(String methodDesc, NotificationEvent e)
    {
    	int listenerCount = listeners.size();
    	
    	if (listenerCount > 0)
    	{
    		if (logger.getLogLevel() > (Logger.DEBUG + 1))
    			logger.debug(methodDesc, "Spraying new notification event to " + listenerCount + " registered notification listener" + (listenerCount>1?"s":"") + " - " + e.describe());    		
            
    		for (int i=0; i<listenerCount; i++)
                listeners.elementAt(i).notificationReceived(e);
    	}
    	else if (logger.getLogLevel() > (Logger.DEBUG + 1))
    		logger.debug(methodDesc, "There are no registered notification listeners for new notification event - " + e.describe());
    }

    public void abort()
    {
        try
        {
            engineChannel.disconnect();
        }
        catch (java.io.IOException e1){}
        
        eagerReaderStop();
    }
    
    public void disconnect()
    {
    	// do nothing
    }
    
    public void reconnect(NotificationListener listener)
    {
    	// do nothing
    }
    
    public void cleanup()
    {
    	eagerReaderStop();
    }
    
    public void autoTerminate(boolean abort, long delay)
    {
    	// do nothing
    }

    class MessagePool
    {
    	int count = 1;
    	Message [] pool;

    	public MessagePool()
    	{
    		pool = new Message[count];

			for (int i=0; i<pool.length; i++)
			{
				pool[i] = new Message();
			}    
    	}
    
    	Message get()
    	{
    		synchronized (this)
    		{
    			if (count == 0)
    			{
    				//System.out.println("MessagePool.get: Expanding pool from " + pool.length);

    				count = pool.length;
	      
    				pool = new Message[2 * count];

    				for (int i=0; i<count; i++)
    				{
    					pool[i] = new Message();
    				}    
    			}
    			return pool[--count];
    		}
    	}
    
    	void put(Message message)
    	{
    		synchronized (this)
    		{
    			if (count == pool.length)
    			{
    				System.err.println("MessagePool.put: erroneous attempt to put put message back into full pool");
    				return;
    			}

    			pool[count++] = message;
    		}
    	}    
    }
}
