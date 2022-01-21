/**********************************************************************
 * Copyright (c) 2003,2004 Scapa Technologies Limited and others
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Common Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/cpl-v10.html
 * 
 * Contributors: 
 * Scapa Technologies Limited - Initial API and implementation
 **********************************************************************/

package com.scapatech.ui.widgets.zoomslider;

public class ZoomControlBarEvent extends org.eclipse.swt.events.TypedEvent
{
    public double value;
    public boolean finished;
    public int button;
    public int stateMask;
    
    public ZoomControlBarEvent(Object source, double value, boolean finished, int button, int stateMask)
    {
        super(source);
        
        this.value = value;
        this.finished = finished;
        this.button = button;
        this.stateMask = stateMask;
    }
}
