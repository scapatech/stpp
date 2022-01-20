package com.scapatech.web.collator;

import java.io.IOException;
import java.net.Socket;
import java.net.SocketException;

import com.scapatech.controller.mediator.collator.SocketInterceptorConnectionException;
import com.scapatech.controller.mediator.collator.SocketInterceptorConnector;
import com.scapatech.controller.mediator.collator.SocketInterceptorConnectorException;

public final class WebInterceptorSocketConnector extends SocketInterceptorConnector
{
	public WebInterceptorSocketConnector()throws SocketInterceptorConnectorException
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
                framework.displayStatus(WebCollatorPresentationStrings.get("INTERC_SOCKT_CONNECTOR_DISP_STATUS_APP_DETECT"));                
                connections.add(new WebInterceptorSocketConnection(this, socket));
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