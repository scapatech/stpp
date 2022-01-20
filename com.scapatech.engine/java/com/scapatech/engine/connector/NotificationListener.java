/*
 * @(#)NotificationListener.java	1/12/98
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.engine.connector;

public interface NotificationListener extends java.util.EventListener
{
    public void notificationReceived(NotificationEvent ne);
}