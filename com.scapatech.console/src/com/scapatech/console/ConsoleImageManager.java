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

package com.scapatech.console;

import com.scapatech.ui.widgets.plugin.BaseImageManager;

public class ConsoleImageManager extends BaseImageManager
{
	public static final ConsoleImageManager INSTANCE = new ConsoleImageManager();
	
	public static final String FOLDER_OBJ16			= "obj16";
	public static final String FOLDER_OBJ24			= "obj24";
	public static final String FOLDER_OBJ32			= "obj32";
	public static final String FOLDER_OBJ48			= "obj48";
	
	public static final String FOLDER_SCREENSHOTS	= "screenshots";
	public static final String FOLDER_DIAGRAMS		= "diagrams";
	
	public static final String IMG_DEFAULT = "testbench_16.gif";
	
	protected void addImages()
	{
		add(FOLDER_OBJ16, IMG_DEFAULT);
	}
	
	public String getHelpProviderIconPath(String imageId)
	{
		return getHelpProviderIconPath(FOLDER_OBJ16, imageId);
	}
	
	public String getHelpProviderIconPath(String folderId, String imageId)
	{
		return "icons/" + folderId + "/" + imageId;
	}
}
