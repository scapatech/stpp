/*
 * @(#)ProgramExitsEvent.java	9/4/99
 *
 * Copyright (c) 1999 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.engine.connector;

public class ProgramExitsEvent extends NotificationEvent
{
    boolean success;

    public ProgramExitsEvent(Object source, long timeStamp, int ident, int success)
    {
        super(source, timeStamp, ident);
        if (success == 0)
        {
            this.success = true;
        }
        else
        {
            this.success= false;
        }

        //{{INIT_CONTROLS
		//}}
	}

    public boolean getSuccess()
    {
        return success;
    }

	//{{DECLARE_CONTROLS
	//}}
}
