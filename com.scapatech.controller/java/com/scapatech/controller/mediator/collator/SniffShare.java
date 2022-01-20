package com.scapatech.controller.mediator.collator;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

import com.scapatech.controller.mediator.MediatorStrings;
import com.scapatech.utils.Utilities;

/** The class EventBuilder is intended to be used by java implementations of interceptors; these are spies which are
 *  not too far out in the wilds! The class contains methods which manufacture different kinds of intercept events.
 *  The manufactured intercept events may be sent to the collator through a concrete subclass of (the notional class)
 *  CollatorConnection. 
 *  <P>
 */

public class SniffShare
{
    protected CollatorData collatorData;
    private Socket socket;
    protected OutputStream outputStream;
    private InputStream inputStream;
    protected int nextIdent;
    
    public native int nativeSetCollatorData( CollatorData cd );

    public SniffShare ()
    {
        nextIdent = 0;
    }
    
    public void startup() throws SniffShareException
    {
        collatorData = new CollatorData();
                
        System.load( Utilities.stdPath("runtime\\sniffconfig.dll") );  
        
        if(nativeSetCollatorData( collatorData ) != 0)
        {
            throw new SniffShareException(MediatorStrings.getString("SNIFF_SHARE_EXCP_CANT_DETER_TASKBEN"));
        }
    
        try
        {
            socket = new Socket(collatorData.getHost(), collatorData.getPort());
            outputStream = socket.getOutputStream();
            inputStream = socket.getInputStream();
        }
        catch (IOException e)
        {
            throw new SniffShareException(e.getClass().getName() + " " + e.getMessage());
        }
    }
    
    public synchronized int serviceRequested(String method, String description, InterceptByteArrayOutputStream ins) throws SniffShareException
	{
    	return serviceRequested(method, description, ins, 0);
	}
    
    public synchronized int serviceRequested(String method, String description, InterceptByteArrayOutputStream ins, int fakeStartTime) throws SniffShareException
    {        
        InterceptByteArrayOutputStream header = new InterceptByteArrayOutputStream();       
        InterceptByteArrayOutputStream data = new InterceptByteArrayOutputStream();               

        int ident = nextIdent;        
        nextIdent ++;
        
        data.writeString(collatorData.getEthernetAddress());
        data.writeInt(collatorData.getProcessID());
       	data.writeLong(System.currentTimeMillis());
        data.writeInt(ident);
        data.writeString(method);
        data.writeString(description);
        data.write(ins.toByteArray(), 0, ins.size());

        header.writeShort(SocketInterceptorConnection.SERVICE_REQUESTED_INTERCEPT_EVENT);
        header.writeInt(data.size());
                        
        try
        {
            outputStream.write(header.toByteArray());
            outputStream.write(data.toByteArray());            
        }
        catch (IOException e)
        {
            throw new SniffShareException(e.getClass().getName() + " " + e.getMessage());
        }
        
        return ident;
    }
    
    public synchronized void serviceResponded(int ident, int status, InterceptByteArrayOutputStream outs) throws SniffShareException
	{
    	serviceResponded(ident, status, outs, 0);
	}
	
    public synchronized void serviceResponded(int ident, int status, InterceptByteArrayOutputStream outs, int fakeStartTime) throws SniffShareException
    {
        InterceptByteArrayOutputStream header = new InterceptByteArrayOutputStream();       
        InterceptByteArrayOutputStream data = new InterceptByteArrayOutputStream();               

        data.writeString(collatorData.getEthernetAddress());
        data.writeInt(collatorData.getProcessID());
       	data.writeLong(System.currentTimeMillis());
        data.writeInt(ident);
        data.writeInt(status);
        data.write(outs.toByteArray(), 0, outs.size());
              
        header.writeShort(SocketInterceptorConnection.SERVICE_RESPONDED_INTERCEPT_EVENT);
        header.writeInt(data.size());

        try
        {
            outputStream.write(header.toByteArray());
            outputStream.write(data.toByteArray());            
        }
        catch (IOException e)
        {
            throw new SniffShareException(e.getClass().getName() + " " + e.getMessage());
        }
    }
        
    public void cleanup() throws SniffShareException
    {
        try
        {
            socket.close();
            outputStream.close();
            inputStream.close();
        }
        catch (IOException e)
        {
            throw new SniffShareException(e.getClass().getName() + " " + e.getMessage());
        }
    }        
}    
