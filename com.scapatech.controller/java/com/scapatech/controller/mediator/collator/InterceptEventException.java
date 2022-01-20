package com.scapatech.controller.mediator.collator;

/** InterceptEventException is the exception thrown by the InterceptEvent class. Each specific kind of
 *  intercept event is a subclass of InterceptEvent and is accompanied by a corresponding exception
 *  class which is a subclass of InterceptEventException.
 */

public class InterceptEventException extends Exception
{
	private static final long serialVersionUID = 2348941194522370333L;

	public InterceptEventException(String message)
    {
		super(message);
    }    
}
