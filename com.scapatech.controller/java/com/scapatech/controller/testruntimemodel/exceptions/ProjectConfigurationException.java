package com.scapatech.controller.testruntimemodel.exceptions;

/**
 * General purpose Exception used to indicate that some proposed aspect of a
 * <code>Project</code> configuration is invalid, e.g. conflicting modality
 * names, conflicting host names, unlicensed application connectors etc, etc.
 */

public class ProjectConfigurationException extends java.lang.Exception
{
    public ProjectConfigurationException()
    {
        super();
    }

    public ProjectConfigurationException(String s)
    {
        super(s);
    }
}