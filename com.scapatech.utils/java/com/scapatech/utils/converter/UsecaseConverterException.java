package com.scapatech.utils.converter;

/**
 * <code>UsecaseConverterException</code> is thrown by all converter class
 * methods.
 * 
 * @see com.scapatech.utils.converter.UsecaseConverter
 * 
 * @author Stefan Daume, Scapa Technologies Limited 
 * @since  10-Oct-02
 */
public class UsecaseConverterException extends Exception
{  
    public UsecaseConverterException()
    {
        super();
    }
    
    public UsecaseConverterException(String message)
    {
        super(message);
    }
}  