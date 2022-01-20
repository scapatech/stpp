package com.scapatech.controller.mediator;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.UnknownHostException;

import com.scapatech.utils.Utilities;

public class CaptureService
{
    public static final String DEFAULT_PORT = "13531";
    public static final String DEFAULT_HOST = "localhost";
    
    public static final short TRUE = 1;
    public static final short FALSE = 0;
    
    public static final short SHORT_ERROR = -99;
    public static final int INT_ERROR = -99;
    
    public static final int DEFAULT_CONNECTOR_TIMEOUT = 3000;

	Socket socket;
	DataOutputStream sockOut;
	DataInputStream sockIn;

    String host, port;
    
    public void setHost(String host, String port)
    {
        this.host = host;
        this.port = port;
    }    
        
	private void connect() throws ConnectionException
	{
    	try
    	{
            socket = new Socket(host, (new Integer(port)).intValue());
            socket.setSoTimeout(3000);
            sockOut = new DataOutputStream(socket.getOutputStream());
            sockIn = new DataInputStream(socket.getInputStream());
        }
        catch (UnknownHostException e)
        {
            throw new ConnectionException(MediatorStrings.getString("CAPTURE_SERV_CONECT_EXCP_FAILED")+" " + host + "\n"+MediatorStrings.getString("CAPTURE_SERV_CONECT_EXCP_UNKNOWN_EXCP")+" " + e.getMessage());
        }    
        catch (IOException e)
        {
            throw new ConnectionException(MediatorStrings.getString("CAPTURE_SERV_CONECT_EXCP_FAILED_TO_CONECT")+" " + host +" "+ MediatorStrings.getString("CAPTURE_SERV_CONECT_EXCP_PORT")+" " + port + MediatorStrings.getString("CAPTURE_SERV_CONECT_EXCP_IOEXCEPTION")+" " + e.getMessage() + "\n"+MediatorStrings.getString("CAPTURE_SERV_CONECT_EXCP_RUN_HOST")+" " + host + " "+MediatorStrings.getString("CAPTURE_SERV_CONECT_EXCP_PORT")+" " + port + ")");
        }    
	}
	
	protected void throwConnectionException(Exception e) throws ConnectionException
	{
		throw new ConnectionException(MediatorStrings.getString("CAPTURE_SERVICE_CONNECT_FAILED") + " - " +  e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
	}
	
	public boolean toggle(boolean enable, String host, String port, String test) throws ConnectionException
	{
		boolean success = false;
		
	    connect();
	    
	    sendShort(sockOut, (short)0);
	    
	    sendShort(sockOut, (short)(enable ? 1 : 0));

	    sendShort(sockOut, (short)host.length());
        sendBytes(sockOut, host);
            
        sendShort(sockOut, (short)port.length());
        sendBytes(sockOut, port);

        sendShort(sockOut, (short)test.length());
        sendBytes(sockOut, test);
        
        success = receiveShort(sockIn) != SHORT_ERROR;
        
        return success;
	}    
	
	
	public Socket configure(String connectorName) throws ConnectionException
	{
		System.out.println("CaptureService.configure(" + connectorName + ")");
		
	    ServerSocket server = null;
	    Socket connectorSocket = null;
	    String connectorServiceRequest = null;
    	    
	    try
	    {
	        server = new ServerSocket(0);
	        server.setSoTimeout(3000);
	    }
	    catch (IOException e)
	    {
	        throwConnectionException(e);
	    }
	    
        try
        {
            connectorServiceRequest = connectorName + " " + server.getLocalPort() + " " + InetAddress.getLocalHost().getHostAddress();
        }
        catch (UnknownHostException e)
        {
        	throwConnectionException(e);
        }    
            
	    connect();
	    
        // Send the size of the connectorServiceRequest to the service
        sendShort(sockOut, (short)connectorServiceRequest.length());
                
        // Receive a wee acknowledgement
        receiveInt(sockIn);
                
        // Send the connectorServiceRequest string
        sendBytes(sockOut, connectorServiceRequest);
                
        // Wait for a connection from the connector's sniffservice
        //System.out.println("Waiting...");
        try
        {
            connectorSocket = server.accept();
            connectorSocket.setSoTimeout(getConnectorTimeout());
            
            //System.out.println("Connected");
        }
        catch (IOException e)
        {
            throwConnectionException(e);
        }            
                
        try
        {
            socket.close();
            server.close();
        }
        catch (IOException e)
        {
            // Do nothing - it doesn't really matter if the server socket fails to close
        }    
            
        //System.out.println("CaptureService.configure...returns " + connectorSocket);
        
        return connectorSocket;
    }
	
	protected int getConnectorTimeout()
	{
		return DEFAULT_CONNECTOR_TIMEOUT; // A read operation on the connection to the web connector's sniffservice.exe will timeout and end capture if it receives nothing for this period (ms)
	}
	
    protected void sendShort(DataOutputStream stream, short value) throws ConnectionException
    {
        try
        {
        	Utilities.sendShort(stream, value);
        }
        catch (InterruptedIOException e)
        {
            throw new ConnectionException(MediatorStrings.getString("CAPTURE_SERV_CONECT_EXCP_FAILED_TO_SEND")+" " + e.getMessage());
        }    
        catch (IOException e)
        {
            throw new ConnectionException(MediatorStrings.getString("CAPTURE_SERV_CONECT_EXCP_FAILDE_SEND_SCAPA")+" " + e.getMessage());
        }
    }
    
    protected void sendBytes(DataOutputStream stream, String value) throws ConnectionException
    {
        try
        {
        	Utilities.sendBytes(stream, value);
        }    
        catch (InterruptedIOException e)
        {
            throw new ConnectionException(MediatorStrings.getString("CAPTURE_SERV_CONECT_EXCP_FAILED_TO_SEND")+" " + e.getMessage());
        }    
        catch (IOException e)
        {
            throw new ConnectionException(MediatorStrings.getString("CAPTURE_SERV_CONECT_EXCP_FAILDE_SEND_SCAPA")+" " + e.getMessage());
        }
    }
    
    protected void sendString(DataOutputStream stream, String value) throws ConnectionException
    {
    	try
    	{
    		Utilities.sendString(stream, value);
    	}
        catch (InterruptedIOException e)
        {
            throw new ConnectionException(MediatorStrings.getString("CAPTURE_SERV_CONECT_EXCP_FAILED_TO_SEND")+" " + e.getMessage());
        }    
        catch (IOException e)
        {
            throw new ConnectionException(MediatorStrings.getString("CAPTURE_SERV_CONECT_EXCP_FAILDE_SEND_SCAPA")+" " + e.getMessage());
        }
    }    
    
    protected short receiveShort(DataInputStream stream) throws ConnectionException
    {
        short value;
            
        try
        {
        	value = Utilities.receiveShort(stream);
        }    
        catch (InterruptedIOException e)
        {
            throw new ConnectionException(MediatorStrings.getString("CAPTURE_SERV_CONECT_EXCP_FAILED_TO_REC")+" " + e.getMessage());
        }    
        catch (IOException e)
        {
            throw new ConnectionException(MediatorStrings.getString("CAPTURE_SERV_CONECT_EXCP_FAILED_TO_REC_DATA")+" " + e.getMessage());
        }

        return value;
    }    

    protected int receiveInt(DataInputStream stream) throws ConnectionException
    {
        int value;
        
        try
        {
        	value = Utilities.receiveInt(stream);
        }    
        catch (InterruptedIOException e)
        {
            throw new ConnectionException(MediatorStrings.getString("CAPTURE_SERV_CONECT_EXCP_FAILED_TO_REC")+" " + e.getMessage());
        }    
        catch (IOException e)
        {
            throw new ConnectionException(MediatorStrings.getString("CAPTURE_SERV_CONECT_EXCP_FAILED_TO_REC_DATA")+" " + e.getMessage());
        }
            
        return value;
    }    
    
    protected String receiveBytes(DataInputStream stream, int length) throws ConnectionException
    {
        String value = null;
        
        try
        {
        	value = Utilities.receiveBytes(stream, length);
        }    
        catch (InterruptedIOException e)
        {
            throw new ConnectionException(MediatorStrings.getString("CAPTURE_SERV_CONECT_EXCP_FAILED_TO_REC")+" " + e.getMessage());
        }    
        catch (IOException e)
        {
            throw new ConnectionException(MediatorStrings.getString("CAPTURE_SERV_CONECT_EXCP_FAILED_TO_REC_DATA")+" " + e.getMessage());
        }

        return value;
    }
    
    protected String receiveString(DataInputStream stream) throws ConnectionException
    {
        String value = null;
        
        try
        {
        	value = Utilities.receiveString(stream);
        }    
        catch (InterruptedIOException e)
        {
            throw new ConnectionException(MediatorStrings.getString("CAPTURE_SERV_CONECT_EXCP_FAILED_TO_REC")+" " + e.getMessage());
        }    
        catch (IOException e)
        {
            throw new ConnectionException(MediatorStrings.getString("CAPTURE_SERV_CONECT_EXCP_FAILED_TO_REC_DATA")+" " + e.getMessage());
        }

        return value;
    }
}    
