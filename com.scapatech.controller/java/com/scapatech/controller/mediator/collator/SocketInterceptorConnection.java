package com.scapatech.controller.mediator.collator;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.net.SocketException;

import com.scapatech.controller.mediator.MediatorStrings;
import com.scapatech.utils.Utilities;

/** The InterceptorSocketConnection class is instantiated by the InterceptorSocketConnector class in order to handle
 *  communications with the interceptor over the concrete TCP/IP connection. In the current code this division of the
 *  InterceptorSocketConnector seems to be superfluous.
 */

public class SocketInterceptorConnection implements Runnable
{
    public final static short SERVICE_REQUESTED_INTERCEPT_EVENT		    =   0x00000000;
    public final static short SERVICE_RESPONDED_INTERCEPT_EVENT		    =   0x00000001;
    public final static short INTERCEPTOR_TERMINATED_INTERCEPT_EVENT	=   0x00000002;

    protected SocketInterceptorConnector connector;
    private Socket socket;
    private InputStream inStream;
    private OutputStream outStream;
    private Thread thread;
            
    public SocketInterceptorConnection(SocketInterceptorConnector connector, Socket socket) throws SocketInterceptorConnectionException
    {
        this.connector = connector;
        this.socket = socket;
        try
        {
            inStream = socket.getInputStream();
            outStream = socket.getOutputStream();        
        }
        catch(IOException e)
        {
            throw new SocketInterceptorConnectionException(e.getClass().getName() + " " + e.getMessage());
        }
        thread = new Thread(this);            
        thread.start();
    }
            
    public void run()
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
                        ServiceRequestedInterceptEvent event = new ServiceRequestedInterceptEvent(this, data);                
                        event.fromByteArray();
                        connector.sendEvent(event);                
                        break;
                    }

                    case SERVICE_RESPONDED_INTERCEPT_EVENT:
                    {
                        ServiceRespondedInterceptEvent event = new ServiceRespondedInterceptEvent(this, data);                
                        event.fromByteArray();
                        connector.sendEvent(event);                
                        break;
                    }                            

                    case INTERCEPTOR_TERMINATED_INTERCEPT_EVENT:
                    {
                        InterceptorTerminatedInterceptEvent event = new InterceptorTerminatedInterceptEvent(this, data);                
                        event.fromByteArray();
                        connector.sendEvent(event);                
                        break;
                    }

                    default:
                    {
                        connected = false;
                        connector.connectionTerminatedWithError(this, MediatorStrings.getString("INTERC_EVT_SOCKT_CONNEC_ERROR_UNKNOWM_EVT"));                        
                    }
                }                        
            }
        }

        catch(SocketException e)
        {            
            // Disconnected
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

    public void abandon()
    {
        try
        {
            disconnect();        
        }
        catch(IOException e)
        {
            //
        }
    }

    public void disconnect() throws IOException
    {
        if(socket != null)
        {
            inStream.close();
            outStream.close();            
            socket.close();
        }        
    }
    
    public void send(byte [] data, int length) throws IOException
    {
        outStream.write(data, 0, length);
    }
    
    public void send(byte [] data) throws IOException
    {
        send(data, data.length);
    }

    public void recv(byte [] data, int length) throws IOException
    {
        int total = 0;
        int bytes = 0;

        while (total < length)
        {
            bytes = inStream.read(data, total, (length - total));
            if (bytes < 0) throw (new SocketException(MediatorStrings.getString("INTERC_EVT_SOCKT_CONNEC_SOCKT_EXCP_CON_BROK")));
            total += bytes;
        }
    }

    public void recv(byte [] data) throws IOException
    {
        recv(data, data.length);
    }	    
}
