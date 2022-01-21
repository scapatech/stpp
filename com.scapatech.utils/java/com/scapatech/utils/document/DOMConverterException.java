/*
 * Created on 02-Oct-2003
 *
 * To change the template for this generated file go to
 * Window&gt;Preferences&gt;Java&gt;Code Generation&gt;Code and Comments
 */
package com.scapatech.utils.document;

/**
 * @author stefan
 *
 * Thrown when a DOM to SDOM or SDOM to DOM conversion fails.
 */
public class DOMConverterException extends Exception
{  
	public DOMConverterException()
	{
		super();
	}
    
	public DOMConverterException(String message)
	{
		super(message);
	}
}    