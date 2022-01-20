package com.scapatech.controller.mediator;

/**
 * Trivial extension of Exception, this gets thrown when something goes wrong
 * during the process of displaying information in the task onto the user
 * interface
 *
 * @author Ian Hunter
 * @version 1.0
 * @since 18 October 2000
 */
public class MediatorDisplayException extends Exception
{
	private static final long serialVersionUID = 4182030800825623851L;

    public MediatorDisplayException( String message )
    {
        super( message );
    }
}
