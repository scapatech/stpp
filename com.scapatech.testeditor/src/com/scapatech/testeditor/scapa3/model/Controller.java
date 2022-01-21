/*
 * Created on 07-Oct-2011
 */
package com.scapatech.testeditor.scapa3.model;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;

import org.eclipse.swt.graphics.Image;

import com.scapatech.controller.SCProtocol;
import com.scapatech.engine.connector.EngineException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.scapa3.views.controllers.Scapa3ControllersView;
import com.scapatech.testeditor.widgets.taskbench.testcase.editors.ControllerPollee;

/**
 * @author Neil Sanderson
 */
public class Controller extends ControllerElement
{
	int CONNECTION_TIMEOUT = 5000;
	
	String host = "localhost";
	int port = SCProtocol.SC_DEFAULT_PORT;
	
	String workspace = null;
	String logDir = null;
	String logFile = null;
	
	int debugLevel;
	
    Socket socket;
    DataInputStream in = null;
    DataOutputStream out = null;
    
    public String connectionErrorMessage = null;
    
    Poller poller;
    
	public Controller()
	{
		super(null);
		
		children.add(new RunningTests(this));
		children.add(new Results(this));
	}
	
    public Controller(String host, int port)
	{
    	this();
    	
    	this.host = host;
    	this.port = port;
	}
	
	public Controller(String config) throws ControllerException
	{
		this();
		
		String [] configComponents = config.split(Scapa3ControllersView.ID_SEPARATOR);
		
		if (configComponents.length == 2)
		{
			host = configComponents[0];
			port = Integer.parseInt(configComponents[1]);
		}
		else
		{
			configComponents = config.split(":");
		
			if (configComponents.length == 2)
			{
				host = configComponents[0];
				port = Integer.parseInt(configComponents[1]);
			}
			else
				host = config;
		}
	}
	
	public boolean hasChildren()
	{
		return connectionErrorMessage == null;
	}
	
	public ControllerElement[] getChildren()
	{
		return connectionErrorMessage == null ? super.getChildren() : new ControllerElement[0];
	}
	
	public Controller getController()
	{
		return this;
	}
	
	public Image getImage()
	{
		return TestEditorImageManager.INSTANCE.getImage(connectionErrorMessage == null ? TestEditorImageManager.IMG_HOST : TestEditorImageManager.IMG_HOST_INVALID);
	}
	
	public boolean ping() throws Exception
	{
		boolean pong = false;
		
		if (socket != null)
		{
			out.writeShort(SCProtocol.SC__PING);
			out.flush();
			
			int originalTimeout = socket.getSoTimeout();
			socket.setSoTimeout(1234);
			
			pong = in.readInt() == 0;
				
			socket.setSoTimeout(originalTimeout);
		}
		
		return pong;
	}
	
	public boolean connect()
	{
		try
		{
			if (ping())
			{
				connectionErrorMessage = null;
				return true;
			}
		}
		catch (Exception e)
		{
			setConnectionErrorMessage(e);
		}

		cleanup();
			
		try
		{
			Socket s = new Socket();
			s.connect(new InetSocketAddress(getHost(), getPort()), CONNECTION_TIMEOUT);
			s.setSoTimeout(3 * CONNECTION_TIMEOUT);
			
			setSocket(s);
			
			if (ping())
			{
				connectionErrorMessage = null;
				return true;
			}
		}
		catch(Exception e)
		{
			setConnectionErrorMessage(e);
		}
		
		cleanup();
		
		return false;
	}
	
	void setConnectionErrorMessage(Exception e)
	{
		if (e == null)
			connectionErrorMessage = null;
		else
		{
			String exceptionMsg = e.getMessage();
			connectionErrorMessage = e.getClass().getName();
	
			if (exceptionMsg != null && exceptionMsg.trim().length() > 0)
				connectionErrorMessage += " (" + exceptionMsg + ")";
		}
	}
	
	public RunningTests getRunningTests()
	{
		return (RunningTests)children.get(0);
	}
	
	public Results getResults()
	{
		return (Results)children.get(1);
	}
	
    private void confirm() throws EngineException
    {
    	try
    	{
	    	int errType = in().readInt();
	    	
	    	if (errType != 0)
	    	{
	    		byte [] errorMsgBytes = "No further error information provided.".getBytes();
	    		
	    		int errorMessageLen = in().readInt();
	    	
		    	if (errorMessageLen > 0)
		    	{
					errorMsgBytes = new byte[errorMessageLen];
					
					in().readFully(errorMsgBytes, 0, errorMessageLen);
		    	}
				
				throw new EngineException(new String(errorMsgBytes));
	    	}
    	}
    	catch (Exception e)
		{
    		throw new EngineException(e.getMessage());
		}
    }
	
	
	public String getWorkspace() throws Exception
	{
		if (workspace == null)
		{
			out().writeShort(SCProtocol.SC__GET_WORKSPACE);
			confirm();

			int size = in().readInt();
				
			if (size > 0)
			{
				byte [] workspaceBytes = new byte[size];
			
				in().readFully(workspaceBytes, 0, size);
				
				workspace = new String(new String(workspaceBytes));
			}
			else
				workspace = "<error> - GET_WORKSPACE query failed";
		}
		
		return workspace;
	}

	public void deleteResult(Result r) throws Exception
	{
		if (r != null)
		{
			out().writeShort(SCProtocol.SC_WS__DELETE_RESULTS_FILE);
			
			int len = r.getID().length();
			
	      	out().writeInt(len);
			
	      	out().write(r.getID().getBytes(), 0, len);
	      	
	      	out().flush();
	      	
	      	int errorTypeCode = in().readInt();
	      	
	      	if (errorTypeCode != 0)
	      	{
		    	int errorMsgLen = in().readInt();
		    	
		    	if (errorMsgLen > 0)
		    	{
					byte [] errorMsgBytes = new byte[errorMsgLen];
					
					in().readFully(errorMsgBytes, 0, errorMsgLen);
					
					String errorMsg = new String(errorMsgBytes);
					
					System.err.println(errorMsg);
		    	}
	      	}
		}
	}

	public void setSocket(Socket socket)
    {
    	if (this.socket != null)
    	{
    		try
			{
    			if (!this.socket.isClosed())
    				cleanup();
			}
    		catch (Exception e){}
    	}
    	
    	try
		{
    		this.socket = socket;
    		
    		this.host = socket.getInetAddress().getHostName();
    		this.port = socket.getPort();

    		in = new DataInputStream(socket.getInputStream());
    		out = new DataOutputStream(socket.getOutputStream());
    		
		}
    	catch (Exception e)
		{
    		e.printStackTrace();
		}
    }
    
	public DataInputStream in()
	{
		return in;
	}
	
	public DataOutputStream out()
	{
		return out;
	}

	public String getHost()
	{
		return host;
	}
	
	public void setHost(String host)
	{
		this.host = host;
	}
	
	public int getPort()
	{
		return port;
	}
	
	public void setPort(int port)
	{
		this.port = port;
	}
	
	public String getText()
	{
		String text = host + ":" + port + (connectionErrorMessage == null ? "" : (" (" + connectionErrorMessage + ")"));
		
		return text;
	}
	
	public static String getClassName()
	{
		return TestEditorPlugin.getString("SCAPA_CONTROLLER_CLASS_NAME");
	}
	
	public String getInformation()
	{
		StringBuffer info = new StringBuffer();
		
		info.append("A " + getClassName() + " manages a collection of " + RunningTest.getClassName() + "s, and their associated " + Result.getClassName() + "s\n\n");
		info.append("Host:\t" + getHost() + "\n");
		info.append("Port:\t" + getPort() + "\n");
		info.append("\n");

		if (connectionErrorMessage == null)
		{
			info.append("Status:\tAvailable\n");
			
			info.append("\nWorkspace:\n");
			
			try
			{
				String ws = getWorkspace();

				if (ws != null)
				{
					try
					{
						if (InetAddress.getByName(getHost()).isLoopbackAddress() || InetAddress.getByName(getHost()).getHostAddress().equals(InetAddress.getLocalHost().getHostAddress()))
							info.append("");
						else
							info.append(getHost() + "\\\\");
					}
					catch (Exception e)
					{
						info.append(getHost() + "\\\\");
					}
				}
				
				info.append((ws == null ? "Error: GetWorkspace() query returned null" : ws) + "\n");
			}
			catch (Exception e)
			{
				info.append("Error: GetWorkspace() query failed - " + e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
			}

			/*
			info.append("\nLog File:\n");
			
			try
			{
				String lf = getLogFile();
				
				if (lf != null)
				{
					try
					{
						if (InetAddress.getByName(getHost()).isLoopbackAddress() || InetAddress.getByName(getHost()).getHostAddress().equals(InetAddress.getLocalHost().getHostAddress()))
							info.append("");
						else
							info.append(getHost() + "\\\\");
					}
					catch (Exception e)
					{
						info.append(getHost() + "\\\\");
					}
				}
				
				info.append((lf == null ? "Error: GetLogFile() query returned null " : lf) + "\n");
			}
			catch (Exception e)
			{
				info.append("Error: GetLogFile() query failed - " + e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
			}
			*/
		}
		else
		{
			info.append("Status:\tNot Available\n");
			info.append("Error:\t" + connectionErrorMessage + "\n");
		}
	
		//properties.append("Logs:\t" + c.getLogDir() + "\\\n");
		
		return info.toString();
	}
	
	
	public Socket getSocket()
	{
		return socket;
	}
	
	public void cleanup()
	{
		workspace = null;
		logDir = null;
		logFile = null;

		if (socket != null)
		{
			try
			{
	    		out().writeShort(SCProtocol.SC__DISCONNECT);	// Tell the Controller to terminate this connection
			}
	    	catch (Exception e){}
	    	
	    	try
			{
	    		out.close();
			}
	    	catch (Exception e){}
	    	try
			{
	    		in.close();
			}
	    	catch (Exception e){}
	    	try
			{
	    		socket.close();
			}
	    	catch (Exception e){}
		}
    	
		socket = null;
	}
	
	public String getID()
	{
		return getHost() + Scapa3ControllersView.ID_SEPARATOR + getPort();
	}
	
	public void startPolling(ControllerPollee viewer, boolean fullScan)
	{
		poller = new Poller(viewer, fullScan);
		new Thread(poller).start();
	}
	
	public void stopPolling()
	{
		poller.viewer = null;
	}
	
	class Poller implements Runnable
	{
		final long SLEEP = 5000;
		ControllerPollee viewer;
		boolean fullScan;
		
		public Poller(ControllerPollee viewer, boolean fullScan)
		{
			this.viewer = viewer;
			this.fullScan = fullScan;
		}
		
		public void run()
		{
			boolean myConnected = false;
			
			//while (viewer != null && !viewer.getControl().isDisposed())
			while (viewer != null && !viewer.isDisposed(Controller.this))
			{
				long t = System.currentTimeMillis();
				boolean myConnectedLastPoll = myConnected;
				String connectionErrorMessageLastPoll = connectionErrorMessage;
				
				try
				{
					myConnected = ping();
				}
				catch (Exception e)
				{
					myConnected = false;
					cleanup();
				}
				
				if (!myConnected)
					myConnected = connect();
				
				boolean refreshUI = false;
				
				if (myConnected != myConnectedLastPoll)
					refreshUI = true;
				else
				{
					if (!myConnected)
					{
						if (!(connectionErrorMessage == null && connectionErrorMessageLastPoll == null))
						{
							if (connectionErrorMessage == null && connectionErrorMessageLastPoll != null)
								refreshUI = true;
							else if (connectionErrorMessage != null && connectionErrorMessageLastPoll == null)
								refreshUI = true;
							else if (connectionErrorMessage.equals(connectionErrorMessageLastPoll))
								refreshUI = true;
						}
					}
					else
					{
						if (fullScan)
						{
							try
							{
								if (getRunningTests().getRunningTests())
									refreshUI = true;
								
								if (getResults().getResults())
									refreshUI = true;
							}
							catch (Exception e)
							{
								myConnected = false;
								cleanup();
							}
						}
					}
				}
				
				if (refreshUI)
				{
					if (viewer != null && !viewer.isDisposed(Controller.this))
						viewer.refresh(Controller.this);
				}
				
				t = System.currentTimeMillis() - t;
				if (t < SLEEP)
					try{Thread.sleep(SLEEP - t);}catch (Exception e){}
			}
		}
	}
}
