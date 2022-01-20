package com.scapatech.controller.mediator.collator;

/** The exception ServiceRespondedInterceptEventException is thrown by the objects of class
 *  ServiceRespondedInterceptEvent.
 */

public class ServiceRespondedInterceptEventException extends ServiceInterceptEventException
{
	private static final long serialVersionUID = -8206681234613946293L;

	public ServiceRespondedInterceptEventException(String message)
    {
       super(message);
    }    
}
