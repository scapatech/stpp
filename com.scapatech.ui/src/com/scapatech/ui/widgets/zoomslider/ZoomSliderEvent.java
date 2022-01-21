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

public class ZoomSliderEvent extends org.eclipse.swt.events.TypedEvent
{
    public static int ZOOMED = 0;
    public static int TRANSPOSED = 1;
    
    public int action;
    
    public boolean finished;
    
    public ZoomSliderEvent(Object source, int action, boolean finished)
    {
        super(source);
        
        this.action = action;
        this.finished = finished;
    }
}
