package com.scapatech.controller.testruntimemodel.messages;


/**
 * The LoadMonitorMessage class extends Message class and is used by the Condition class
 * to generate a message to be displayed
 */
public class LoadMonitorMessage extends Message
{
    public LoadMonitorMessage (long timestamp, String errorMessage) {
        this.errorMessage = errorMessage;
        this.time = timestamp;
    }
}    