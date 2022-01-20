package com.scapatech.controller.mediator.collator;

/** The exception ServiceRequestedInterceptEventException is thrown by the objects of class
 *  ServiceRequestedInterceptEvent.
 */

public class ServiceRequestedInterceptEventException extends ServiceInterceptEventException
{
	private static final long serialVersionUID = -653538864845924035L;

	public ServiceRequestedInterceptEventException(String message)
    {
       super(message);
    }    
}
