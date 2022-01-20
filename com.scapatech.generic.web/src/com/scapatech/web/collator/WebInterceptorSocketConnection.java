package com.scapatech.web.collator;

import java.io.IOException;
import java.net.Socket;
import java.net.SocketException;

import com.scapatech.controller.mediator.collator.InterceptEventException;
import com.scapatech.controller.mediator.collator.InterceptorTerminatedInterceptEvent;
import com.scapatech.controller.mediator.collator.ServiceRequestedInterceptEvent;
import com.scapatech.controller.mediator.collator.ServiceRespondedInterceptEvent;
import com.scapatech.controller.mediator.collator.SocketInterceptorConnection;
import com.scapatech.controller.mediator.collator.SocketInterceptorConnectionException;
import com.scapatech.controller.mediator.collator.SocketInterceptorConnector;
import com.scapatech.controller.mediator.collator.SocketInterceptorConnectorException;
import com.scapatech.utils.Utilities;

public final class WebInterceptorSocketConnection extends SocketInterceptorConnection
{
	public WebInterceptorSocketConnection(SocketInterceptorConnector connector, Socket socket) throws SocketInterceptorConnectionException
	{
		super(connector, socket);
	}
	
	public final void run()
    {
        try
        {
            boolean connected = true;
            
            while(connected)
            {
                byte[] messageType = new byte[2];
                recv(messageType);
                short type = Utilities.unpackShort(messageType,(short)0);

                byte[] dataSize = new byte[4];        
                recv(dataSize);
                int size = Utilities.unpackInt(dataSize,(short)0);
                                    
                byte[] data = new byte[size];        
                recv(data);

                switch(type)
                {                                                        
                    case SERVICE_REQUESTED_INTERCEPT_EVENT:
                    {
                        ServiceRequestedInterceptEvent event = (ServiceRequestedInterceptEvent)new WebServiceRequestedInterceptEvent(this, data);                
                        event.fromByteArray();
                        connector.sendEvent(event);                
                        break;
                    }

                    case SERVICE_RESPONDED_INTERCEPT_EVENT:
                    {
                        ServiceRespondedInterceptEvent event = (ServiceRespondedInterceptEvent)new WebServiceRespondedInterceptEvent(this, data);                
                        event.fromByteArray();
                        connector.sendEvent(event);                
                        break;
                    }                            

                    case INTERCEPTOR_TERMINATED_INTERCEPT_EVENT:
                    {
                        InterceptorTerminatedInterceptEvent event = (InterceptorTerminatedInterceptEvent)new WebInterceptorTerminatedInterceptEvent(this, data);                
                        event.fromByteArray();
                        connector.sendEvent(event);                
                        break;
                    }

                    default:
                    {
                        connected = false;
                        connector.connectionTerminatedWithError(this, WebCollatorPresentationStrings.get("INTERC_EVT_SOCKT_CONNEC_ERROR_UNKNOWM_EVT"));                        
                    }
                }                        
            }
        }
        catch(SocketException e)
        {            
            try
            {
                connector.connectionTerminated(this);
            }
            catch(SocketInterceptorConnectorException ee)
            {
                connector.connectionTerminatedWithError(this, ee.getClass().getName() + " " + e.getMessage());            
            }
        }
        catch(InterceptEventException e)
        {
            connector.connectionTerminatedWithError(this, e.getClass().getName() + " " + e.getMessage());            
        }        
        catch(IOException e)
        {
            connector.connectionTerminatedWithError(this, e.getClass().getName() + " " + e.getMessage());            
        }                 
    }
}