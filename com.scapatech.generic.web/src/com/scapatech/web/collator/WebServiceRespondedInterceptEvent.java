package com.scapatech.web.collator;

import com.scapatech.controller.mediator.collator.ServiceRespondedInterceptEvent;

public final class WebServiceRespondedInterceptEvent extends ServiceRespondedInterceptEvent
{
	private static final long serialVersionUID = 5933245780441575827L;

	public WebServiceRespondedInterceptEvent(Object source, byte[] data)
    {
        super(source, data);
        interceptByteArrayInputStream = new WebInterceptByteArrayInputStream(data);
    }
	
	public final void toByteArray()
    {
        interceptByteArrayOutputStream = new WebInterceptByteArrayOutputStream();
        interceptByteArrayOutputStream.writeString(ethernetAddress);
        interceptByteArrayOutputStream.writeInt(processID);
        interceptByteArrayOutputStream.writeLong(timeStamp);
        
        interceptByteArrayOutputStream.writeInt(ident);
        
        interceptByteArrayOutputStream.writeInt(status);
        interceptByteArrayOutputStream.write(responseArguments,0,responseArguments.length);
    }
}