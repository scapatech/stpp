package com.scapatech.controller.testruntimemodel.exceptions;

/**
 * General purpose Exception used when opening a .test file to indicate that
 * some aspect of the stored Project configuration is invalid
 */

public class ProjectFileParseException extends java.lang.Exception
{
    public ProjectFileParseException()
    {
        super();
    }
    
    public ProjectFileParseException(String s)
    {
        super(s);
    }    
}