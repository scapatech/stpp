/**********************************************************************
 * Copyright (c) 2005 Scapa Technologies Limited and others
 * 
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 * 
 * Contributors: 
 * Scapa Technologies Limited - Initial API and implementation
 **********************************************************************/

package com.scapatech.ui.widgets.treeble;

public class InvalidTreeTableValueException extends java.lang.Exception
{
    static final long serialVersionUID = -2424512144585778701L;
    
    public InvalidTreeTableValueException()
    {
        super();
    }

    public InvalidTreeTableValueException(String s)
    {
        super(s);
    }
}