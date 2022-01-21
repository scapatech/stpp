/*
 * Copyright (C) Scapa Technologies Limited 1999, 2000
 */
 
/**
 * The DocumentHelperException is the one true exception thrown by DocumentHelper methods.
 */

package com.scapatech.utils.document;

public class DocumentHelperException extends Exception
{  
    public DocumentHelperException()
    {
        super();
    }
    
    public DocumentHelperException(String message)
    {
        super(message);
    }
}    

