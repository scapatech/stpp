/*
 * @(#)MessageNotification.java	07/08/01
 *
 * Copyright (c) 2000 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.engine.connector;

public class MessageNotificationEvent extends NotificationEvent
{
//    int code;
    String msg;
    
    public MessageNotificationEvent(Object source, long timeStamp, int ident, String msg)
    {
        super(source, timeStamp, ident);
//        this.code = code;
        this.msg = msg;
    }
    
/*    public int getCode()
    {
        return code;
    }
*/    
    public String getMessage()
    {
        return msg;
    }  
    
    public String describe()
    {
    	return super.describe() + " - Msg:[" + getMessage() + "]";
    }
}