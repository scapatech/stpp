package com.scapatech.web.collator;

import java.io.IOException;

import com.scapatech.controller.mediator.collator.InterceptByteArrayOutputStream;
import com.scapatech.controller.mediator.collator.SocketInterceptorConnection;
import com.scapatech.controller.mediator.collator.SniffShare;
import com.scapatech.controller.mediator.collator.SniffShareException;

public final class WebSniffShare extends SniffShare
{
	public WebSniffShare()
	{
		super();
	}
	
	public final synchronized int serviceRequested(String method, String description, InterceptByteArrayOutputStream ins, int index) throws SniffShareException{
		return serviceRequested(method, description, ins, index, System.currentTimeMillis());
	}
	
	public final synchronized int serviceRequested(String method, String description, InterceptByteArrayOutputStream ins, int index, long start) throws SniffShareException
    {        
        WebInterceptByteArrayOutputStream header = new WebInterceptByteArrayOutputStream();       
        WebInterceptByteArrayOutputStream data = new WebInterceptByteArrayOutputStream();               

        int ident = nextIdent;        
        nextIdent ++;
        
        data.writeString(collatorData.getEthernetAddress());
        data.writeInt(collatorData.getProcessID());
       	data.writeLong(start);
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
    
	public final synchronized void serviceResponded(int ident, int status, InterceptByteArrayOutputStream outs, int index) throws SniffShareException{
		serviceResponded(ident, status, outs, index, System.currentTimeMillis());
	}
	
    public final synchronized void serviceResponded(int ident, int status, InterceptByteArrayOutputStream outs, int index, long stop) throws SniffShareException
    {
        WebInterceptByteArrayOutputStream header = new WebInterceptByteArrayOutputStream();       
        WebInterceptByteArrayOutputStream data = new WebInterceptByteArrayOutputStream();               

        data.writeString(collatorData.getEthernetAddress());
        data.writeInt(collatorData.getProcessID());
       	data.writeLong(stop);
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