package com.scapatech.collator.http_1_1;

import com.scapatech.controller.mediator.collator.InterceptByteArrayOutputStream;
import com.scapatech.controller.mediator.collator.SocketInterceptorConnection;
import com.scapatech.controller.mediator.collator.SniffShare;
import com.scapatech.controller.mediator.collator.SniffShareException;

import java.io.IOException;

public final class HTTPSniffShare extends SniffShare
{
	public HTTPSniffShare()
	{
		super();
	}
	
	public final synchronized int serviceRequested(String method, String description, InterceptByteArrayOutputStream ins, int index) throws SniffShareException
    {        
        HTTPInterceptByteArrayOutputStream header = new HTTPInterceptByteArrayOutputStream();       
        HTTPInterceptByteArrayOutputStream data = new HTTPInterceptByteArrayOutputStream();               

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
    
    public final synchronized void serviceResponded(int ident, int status, InterceptByteArrayOutputStream outs, int index) throws SniffShareException
    {
        HTTPInterceptByteArrayOutputStream header = new HTTPInterceptByteArrayOutputStream();       
        HTTPInterceptByteArrayOutputStream data = new HTTPInterceptByteArrayOutputStream();               

        data.writeString(collatorData.getEthernetAddress());
        data.writeInt(collatorData.getProcessID());
       	data.writeLong(System.currentTimeMillis());
        data.writeInt(ident);
        //data.writeInt(status);
        data.writeInt(index);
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
}