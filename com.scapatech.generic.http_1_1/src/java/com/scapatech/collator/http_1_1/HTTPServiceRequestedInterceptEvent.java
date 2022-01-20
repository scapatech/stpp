package com.scapatech.collator.http_1_1;

import com.scapatech.controller.mediator.collator.ServiceRequestedInterceptEvent;

public final class HTTPServiceRequestedInterceptEvent extends ServiceRequestedInterceptEvent
{
	public HTTPServiceRequestedInterceptEvent(Object source, byte[] data)
    {
        super(source, data);
        interceptByteArrayInputStream = new HTTPInterceptByteArrayInputStream(data);
    }
	
	public final void toByteArray()
    {
        interceptByteArrayOutputStream = new HTTPInterceptByteArrayOutputStream();
        interceptByteArrayOutputStream.writeString(ethernetAddress);
        interceptByteArrayOutputStream.writeInt(processID);
        interceptByteArrayOutputStream.writeLong(timeStamp);
        
        interceptByteArrayOutputStream.writeInt(ident);
        
        interceptByteArrayOutputStream.writeString(method);
        interceptByteArrayOutputStream.writeString(description);
        interceptByteArrayOutputStream.write(requestArguments,0,requestArguments.length);
    }
}