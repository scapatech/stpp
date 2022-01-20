package com.scapatech.web.collator.proxy;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

import com.scapatech.controller.mediator.CaptureService;
import com.scapatech.controller.mediator.ConnectionException;
import com.scapatech.web.collator.WebCollatorException;

public final class WebCaptureService extends CaptureService
{
	static final short TERMINATE = 0;
	static final short TEST = 1;
	static final short START_WEB_PROXY_SERVER = 2;
	static final short STOP_WEB_PROXY_SERVER = 3;
	static final short LOG_TIMER = 4;
	static final short GET_WEB_PROXY_PORT = 5;
	static final short GET_WEB_PROXY_CAPTURE_LOG_DIR = 6;
	
    Socket socket;
    DataOutputStream sockOut;
    DataInputStream sockIn;

	private void connect(String connector) throws ConnectionException
	{
		try
	    {
	        test();
	    }
	    catch (Exception ex)
	    {
            socket = configure(connector);
            
            try
            {
                sockOut = new DataOutputStream(socket.getOutputStream());
                sockIn = new DataInputStream(socket.getInputStream());
            }
            catch (IOException e)
            {
                throw new ConnectionException("Failed to get IO streams from connection to Scapa Capture Service\n" + e.getMessage());
            }
        }
    }
	
	protected int getConnectorTimeout()
	{
		return 25000;	// A read operation on the connection to the web connector's sniffservice.exe will timeout and end capture if it receives nothing for this period (ms)
	}
	
    private void test() throws ConnectionException
    {
    	sendShort(sockOut, TEST);
        
        receiveShort(sockIn);
    }  
    
    public void startWebProxyServer(String connector, String testComponentName, String [] removees, String configuration) throws ConnectionException, WebCollatorException
    {
    	connect(connector);
    	
   		sendShort(sockOut, START_WEB_PROXY_SERVER);
   		
   		sendString(sockOut, testComponentName);
   		
   		sendString(sockOut, new Removees(removees).encode());
   		
   		sendString(sockOut, configuration);
   		
   		if (receiveShort(sockIn) != SHORT_ERROR)
   		{
   			
   		}	
   		else
   			handleError(sockIn);
    }

	public int getWebProxyPort(String connector) throws ConnectionException
	{
		connect(connector);
		
		sendShort(sockOut, GET_WEB_PROXY_PORT);
		
		return receiveInt(sockIn);
	}
	
	public String getCaptureLogDirectory(String connector) throws  ConnectionException, WebCollatorException
	{
		String dir = "";
	        
		connect(connector);
		
		sendShort(sockOut, GET_WEB_PROXY_CAPTURE_LOG_DIR);
		
		short size = receiveShort(sockIn);
	    
	    if (size == SHORT_ERROR)
	        handleError(sockIn);
	    else if (size > 1)
	        dir = receiveBytes(sockIn, size);
	        
	    return dir;
	}

	public void logTimer(String connector, String methodName, String timerName) throws ConnectionException
	{
		connect(connector);
		
		sendShort(sockOut, LOG_TIMER);
		
		sendString(sockOut, methodName);
		
		sendString(sockOut, timerName);
		
		receiveShort(sockIn); // ack
	}
	
	public void stopWebProxyServer()
    {
        try
        {
            sendShort(sockOut, STOP_WEB_PROXY_SERVER);
            
            receiveShort(sockIn); // ack
        }
        catch (Exception e){}
    } 

	public void terminate()
    {
        try
        {
            sendShort(sockOut, TERMINATE);
        }
        catch (Exception e){}
    } 
	
    private void handleError(DataInputStream streamIn) throws ConnectionException, WebCollatorException
    {
    	throw new WebCollatorException("Scapa Capture Service Problem - " + receiveString(sockIn));
    }
}