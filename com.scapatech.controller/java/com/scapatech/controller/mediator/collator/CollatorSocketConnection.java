package com.scapatech.controller.mediator.collator;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

import com.scapatech.controller.mediator.MediatorStrings;
import com.scapatech.utils.Utilities;

/** The class CollatorSocketConnection is the interceptor end of a TCP/IP connection between an interceptor and the collator. The
 *  interceptor speaks to the CollatorSocketConnection, which speaks to the InterceptorSocketConnection, which speaks to the 
 *  Collator. Yes, the naming convention is a little hard to follow, but it is all there. The CollatorSocketConnection is a
 *  notional concrete subclass of the notional class CollatorConnection.
 *  <P>
 *  This class is intended for use in interceptors which are written in java and need to communicate back to the collator
 *  using TCP/IP. The socket interface is used for TCP/IP communications hence the name. For native applications there is
 *  a dynamic library sniffshare which does the similar job as this class but of course has a complete different interface.
 *  The protocol over the TCP/IP connection should be the same whether this class or sniffshare is used.
 *  <P>
 *  <STRONG>This class is work in progress</STRONG>
 */

public class CollatorSocketConnection
{
    public final static short SERVICE_REQUESTED_INTERCEPT_EVENT		=   0x00000000;
    public final static short SERVICE_RESPONDED_INTERCEPT_EVENT		=   0x00000001;

    private Socket socket;
    private InputStream inStream;
    private OutputStream outStream;

    /** Construct a collator socket connection which connects to a server socket on the
     *  given host and goven port.   
     *  @param collatorHost the host name where the server socket should be
     *  @param collatorPort the port number where the server socket should be
     */
         
    public CollatorSocketConnection(String collatorHost, String collatorPort) throws CollatorSocketConnectionException
    {

        try
        {
            this.socket = new Socket(collatorHost, Integer.parseInt(collatorPort));
            inStream = socket.getInputStream();
            outStream = socket.getOutputStream();        
        }
        
        catch(IOException e)
        {
            throw new CollatorSocketConnectionException(e.getClass().getName() + " " + e.getMessage());
        }        
    }

    /** Sends an intercept event on the socket connection.
     *  @param event the intercept event
     */
            
    public void sendEvent(InterceptEvent event) throws CollatorSocketConnectionException
    {        
        byte[] eventType = new byte[2];
        byte[] eventSize = new byte[4];
        
        if(event instanceof ServiceRequestedInterceptEvent)
        {
            Utilities.packShort(eventType, (short)0, SERVICE_REQUESTED_INTERCEPT_EVENT);                        
        }
        
        else if(event instanceof ServiceRespondedInterceptEvent)
        {
            Utilities.packShort(eventType, (short)0, SERVICE_RESPONDED_INTERCEPT_EVENT);                        
        } 
        
        else
        {
            throw new CollatorSocketConnectionException(MediatorStrings.getString("COLL_SOCKT_CONEC_EXCP_ATTEMPT_SENT_UNRECG"));
        }

        event.toByteArray();        
        byte[] data = event.getOutputByteArray();        
        Utilities.packInt(eventSize, (short)0, data.length);

        try
        {
            send(eventType);   
            send(eventSize);   
            send(data);   
        }

        catch(IOException e)
        {
            throw new CollatorSocketConnectionException(e.getClass().getName() + " " + e.getMessage());
        }
    }

    /** Disconnects the tcp/ip connection.
     */
            
    public void abandon() throws CollatorSocketConnectionException
    {
        disconnect();        
    }

    /** Disconnects the tcp/ip connection.
     */
            
    public void disconnect() throws CollatorSocketConnectionException
    {
        try
        {
            if(socket != null)
            {
                inStream.close();
                outStream.close();            
                socket.close();
            }        
        }

        catch(IOException e)
        {
            throw new CollatorSocketConnectionException(e.getClass().getName() + " " + e.getMessage());
        }
    }
    
    /** Send some bytes down the connection.
     *  @param data byte array containing data to send
     *  @param length number of bytes to send, the first length are sent
     */
            
    public void send(byte [] data, int length) throws IOException
    {
        outStream.write(data, 0, length);
    }
    
    /** Send some bytes down the connection.
     *  @param data byte array containing data to send, all bytes are sent
     */
            
    public void send(byte [] data) throws IOException
    {
        send(data, data.length);
    }

    /*public void recv(byte [] data, int length) throws IOException
    {
        int total = 0;
        int bytes = 0;

        while (total < length)
        {
            bytes = inStream.read(data, total, (length - total));
            if (bytes < 0) throw (new IOException("Connection broken by client"));
            total += bytes;
        }
    }*/

    /*public void recv(byte [] data) throws IOException
    {
        recv(data, data.length);
    }*/ 	    
}
