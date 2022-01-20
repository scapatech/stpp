package com.scapatech.collator.http_1_1;

import com.scapatech.controller.mediator.collator.InterceptByteArrayOutputStream;
import com.scapatech.controller.mediator.collator.ServiceRespondedInterceptEvent;

public final class HTTPServiceRespondedInterceptEvent extends ServiceRespondedInterceptEvent
{
	public HTTPServiceRespondedInterceptEvent(Object source, byte[] data)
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
        
        interceptByteArrayOutputStream.writeInt(status);
        interceptByteArrayOutputStream.write(responseArguments,0,responseArguments.length);
    }
}