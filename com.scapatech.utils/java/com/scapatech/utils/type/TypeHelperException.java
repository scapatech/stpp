package com.scapatech.utils.type;

/**
 * The TypeHelperException is the one true exception thrown by TypeHelper methods 
 * and associated classes dealing with Types.
 */
public class TypeHelperException extends Exception
{  
    public TypeHelperException()
    {
        super();
    }
    
    public TypeHelperException(String message)
    {
        super(message);
    }
}  