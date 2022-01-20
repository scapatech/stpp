package com.scapatech.web.collator;

import com.scapatech.controller.mediator.collator.ServiceRequestedInterceptEvent;

public final class WebServiceRequestedInterceptEvent extends ServiceRequestedInterceptEvent
{
	private static final long serialVersionUID = -3281966301431091875L;

	public WebServiceRequestedInterceptEvent(Object source, byte[] data)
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
        
        interceptByteArrayOutputStream.writeString(method);
        interceptByteArrayOutputStream.writeString(description);
        interceptByteArrayOutputStream.write(requestArguments,0,requestArguments.length);
    }
}