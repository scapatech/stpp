package com.scapatech.web.collator;

import com.scapatech.controller.mediator.collator.InterceptorTerminatedInterceptEvent;

public final class WebInterceptorTerminatedInterceptEvent extends InterceptorTerminatedInterceptEvent
{
	private static final long serialVersionUID = -6031813874485851321L;

	public WebInterceptorTerminatedInterceptEvent(Object source, byte[] data)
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
        
        interceptByteArrayOutputStream.writeString(message);
    }
}