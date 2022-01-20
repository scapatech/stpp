package com.scapatech.collator.http_1_1;

import java.net.Socket;
import java.net.SocketException;
import java.io.IOException;

import com.scapatech.controller.mediator.collator.SocketInterceptorConnectionException;
import com.scapatech.controller.mediator.collator.SocketInterceptorConnector;
import com.scapatech.controller.mediator.collator.SocketInterceptorConnectorException;
import com.scapatech.testeditor.TestEditorPlugin;

public final class HTTPInterceptorSocketConnector extends SocketInterceptorConnector
{
	public HTTPInterceptorSocketConnector()throws SocketInterceptorConnectorException
	{
		super();
	}
	
	public final void run()
    {
        boolean running = true;
        
        while(running)
        {
            try
            {    
                Socket socket = serverSocket.accept();                    
                framework.displayStatus(TestEditorPlugin.getString("INTERC_SOCKT_CONNECTOR_DISP_STATUS_APP_DETECT"));                
                connections.add(new HTTPInterceptorSocketConnection(this, socket));
            }
            catch(SocketException e)
            {
                running = false;
            }
            catch(SocketInterceptorConnectionException e)
            {
                framework.terminateWithError(e.getClass().getName() + " " + e.getMessage());
                running = false;
            }
            catch(IOException e)
            {
                framework.terminateWithError(e.getClass().getName() + " " + e.getMessage());
                running = false;
            }                           
        }
    }
}