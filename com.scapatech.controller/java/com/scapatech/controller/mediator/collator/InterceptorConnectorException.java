package com.scapatech.controller.mediator.collator;

/** The exception InterceptorConnectorException is thrown by the InterceptorConnector class. Each
 *  interceptor connector is a subclass of InterceptorConnector and has alongside it a corresponding
 *  exception subclass.
 */

public class InterceptorConnectorException extends Exception
{
	private static final long serialVersionUID = 6892293827617915759L;

	public InterceptorConnectorException(String message)
    {
       super(message);
    }    
}
