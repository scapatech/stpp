package com.scapatech.controller.mediator;

/**
 * Trivial extension of Exception, this gets thrown when something goes wrong
 * in the process of creating invokers or formatters from the definitions
 * given in the application document
 *
 * @author Ian Hunter
 * @version 1.0
 * @since 18 October 2000
 * @see MediatorFactory
 */
public class MediatorCreationException extends Exception
{
	private static final long serialVersionUID = 4258523269438746336L;

    public MediatorCreationException(String message)
    {
        super(message);
    }
}