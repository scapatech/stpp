package com.scapatech.controller.testruntimemodel.messages;


/**
 * The <code>Message</code> an abstract class extended by the AgentFailureMessage, TestProgressMessage
 * and LoadMonitorMessage classes
 * These subclasses exist so that Message filtering can occur - the user can filter out
 * all TestProgressMessages for example.
 */
public abstract class Message 
{
    String errorMessage;
    long time;
    
    public String getErrorMessage() {
        return errorMessage;   
    }

    public long getTime() {
        return time;   
    }
}    