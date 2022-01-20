package com.scapatech.controller.mediator.collator;


/** The exception ServiceInterceptEventException is thrown by the objects of class
 *  ServiceInterceptEvent. The more specific specific service events are subclasses of
 *  ServiceInterceptEvent and each such class is accompanied by a corresponding specific
 *  exception class which is a subclass of ServiceInterceptEventException.
 */

public class ServiceInterceptEventException extends InterceptEventException
{
	private static final long serialVersionUID = 3898845288763280613L;

	public ServiceInterceptEventException(String message)
    {
       super(message);
    }    
}
