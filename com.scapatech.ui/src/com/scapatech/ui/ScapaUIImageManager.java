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

package com.scapatech.ui;

import com.scapatech.ui.widgets.plugin.BaseImageManager;

public class ScapaUIImageManager extends BaseImageManager
{
	public static final ScapaUIImageManager INSTANCE = new ScapaUIImageManager();
	
	public static final String FOLDER_OBJ16			= "obj16";
	public static final String FOLDER_OBJ24			= "obj24";
	public static final String FOLDER_OBJ32			= "obj32";
	public static final String FOLDER_OBJ48			= "obj48";
	
	public static final String FOLDER_SCREENSHOTS	= "obj48";
	
	public static final String IMG_DEFAULT = "scapa_16.png";
	
	public static final String IMG_SCAPA 	= "scapa_16.png";
	public static final String IMG_SCAPA24 	= "scapa_24.png";
	public static final String IMG_SCAPA32 	= "scapa_32.png";
	public static final String IMG_SCAPA48 	= "scapa_48.png";
	
	public static final String IMG_SCAPA_GREY 	= "logo_grey.gif";
	public static final String IMG_SCAPA_BLUE 	= "logo_blue.gif";
	public static final String IMG_SCAPA_PURPLE	= "logo_purple.gif";
	
	public static final String IMG_INFO32		= "info_32.png";
	public static final String IMG_WARNING32	= "warning_32.png";
	public static final String IMG_ERROR32		= "error_32.png";
	
	public static final String IMG_ADD			= "add.gif";
	public static final String IMG_INSPECT		= "inspect.gif";
	public static final String IMG_REPLACE		= "replace.png";
	public static final String IMG_PERCENT		= "percent.png";
	public static final String IMG_REMOVE		= "remove.png";
	public static final String IMG_REFRESH		= "refresh.gif";
	public static final String IMG_MOVE			= "move.png";
	public static final String IMG_MOVE_UP		= "up_arrow.png";
	public static final String IMG_MOVE_DOWN	= "down_arrow.png";
	public static final String IMG_MOVE_LEFT	= "left_arrow.png";
	public static final String IMG_MOVE_RIGHT	= "right_arrow.png";
	public static final String IMG_MINI_UP		= "up.gif";
	public static final String IMG_MINI_DOWN	= "down.gif";
	public static final String IMG_MINI_LEFT	= "left.gif";
	public static final String IMG_MINI_RIGHT	= "right.gif";
	public static final String IMG_EDIT			= "edit.png";
	public static final String IMG_IMPORT		= "import.png";
	public static final String IMG_EXPORT		= "export.png";
	public static final String IMG_COLOUR		= "colour.png";
	public static final String IMG_COG			= "actions.png";
	public static final String IMG_DUPLICATE	= "duplicate.png";	
	public static final String IMG_WORKSPACE	= "workspace.png";
	
	public static final String IMG_CHECK_ON		= "check_on.gif";
	public static final String IMG_CHECK_OFF	= "check_off.gif";
	
	public static final String IMG_VAR_DOCUMENT		= "var_document.gif";
	public static final String IMG_VAR_FILE			= "var_file.gif";
	public static final String IMG_VAR_ENUM			= "var_enum.gif";
	public static final String IMG_VAR_RGB 			= "var_rgb.gif";
	public static final String IMG_VAR_STRING 		= "var_string.gif";  
	public static final String IMG_VAR_BOOLEAN		= "var_boolean.gif";
	public static final String IMG_VAR_INTEGER		= "var_integer.gif";
	public static final String IMG_VAR_DOUBLE		= "var_double.gif";
	public static final String IMG_VAR_LONG			= "var_long.gif";
	public static final String IMG_VAR_XSD			= "var_xsd.gif";
	public static final String IMG_VAR_LIST			= "var_list.gif";
	public static final String IMG_VAR_LIST_ITEM	= "var_list_item.gif";
	
	public static final String IMG_ADD_FOLDER        		= "add_folder.png";
	public static final String IMG_ADD_PROJECT        		= "add_project.png";
	public static final String IMG_ADD_ORCHESTRATION_FILE	= "add_orchestration_file.png";
	
	protected void addImages()
	{
		add(FOLDER_OBJ16, IMG_DEFAULT);
		
		add(FOLDER_OBJ16, IMG_SCAPA);
		add(FOLDER_OBJ24, IMG_SCAPA24);
		add(FOLDER_OBJ32, IMG_SCAPA32);
		add(FOLDER_OBJ48, IMG_SCAPA48);
		
		add(FOLDER_OBJ32, IMG_INFO32);
		add(FOLDER_OBJ32, IMG_WARNING32);
		add(FOLDER_OBJ32, IMG_ERROR32);

		add(FOLDER_OBJ16, IMG_SCAPA_GREY);
		add(FOLDER_OBJ16, IMG_SCAPA_BLUE);
		add(FOLDER_OBJ16, IMG_SCAPA_PURPLE);
		
		add(FOLDER_OBJ16, IMG_ADD);
		add(FOLDER_OBJ16, IMG_INSPECT);
		add(FOLDER_OBJ16, IMG_REPLACE);
		add(FOLDER_OBJ16, IMG_PERCENT);
		add(FOLDER_OBJ16, IMG_REMOVE);
		add(FOLDER_OBJ16, IMG_REFRESH);
		add(FOLDER_OBJ16, IMG_MOVE);
		add(FOLDER_OBJ16, IMG_MOVE_UP);
		add(FOLDER_OBJ16, IMG_MOVE_DOWN);
		add(FOLDER_OBJ16, IMG_MOVE_LEFT);
		add(FOLDER_OBJ16, IMG_MOVE_RIGHT);
		add(FOLDER_OBJ16, IMG_MINI_UP);
		add(FOLDER_OBJ16, IMG_MINI_DOWN);
		add(FOLDER_OBJ16, IMG_MINI_LEFT);
		add(FOLDER_OBJ16, IMG_MINI_RIGHT);
		add(FOLDER_OBJ16, IMG_EDIT);
		add(FOLDER_OBJ16, IMG_IMPORT);
		add(FOLDER_OBJ16, IMG_EXPORT);
		add(FOLDER_OBJ16, IMG_COLOUR);
		add(FOLDER_OBJ16, IMG_COG);
		add(FOLDER_OBJ16, IMG_DUPLICATE);
		add(FOLDER_OBJ16, IMG_WORKSPACE);

		add(FOLDER_OBJ16, IMG_CHECK_ON);
		add(FOLDER_OBJ16, IMG_CHECK_OFF);
		
		add(FOLDER_OBJ16, IMG_VAR_DOCUMENT);
		add(FOLDER_OBJ16, IMG_VAR_FILE);
		add(FOLDER_OBJ16, IMG_VAR_ENUM);
		add(FOLDER_OBJ16, IMG_VAR_RGB);
		add(FOLDER_OBJ16, IMG_VAR_STRING);
		add(FOLDER_OBJ16, IMG_VAR_BOOLEAN);
		add(FOLDER_OBJ16, IMG_VAR_INTEGER);
		add(FOLDER_OBJ16, IMG_VAR_DOUBLE);
		add(FOLDER_OBJ16, IMG_VAR_LONG);
		add(FOLDER_OBJ16, IMG_VAR_XSD);
		add(FOLDER_OBJ16, IMG_VAR_LIST);
		add(FOLDER_OBJ16, IMG_VAR_LIST_ITEM);
		
		add(FOLDER_OBJ16, IMG_ADD_FOLDER);
		add(FOLDER_OBJ16, IMG_ADD_PROJECT);
		add(FOLDER_OBJ16, IMG_ADD_ORCHESTRATION_FILE);
	}
	
	public String getHelpProviderIconPath(String imageId)
	{
		return getHelpProviderIconPath(FOLDER_OBJ16, imageId);
	}
	
	public String getHelpProviderIconPath(String folderId, String imageId)
	{
		return "icons/full/" + folderId + "/" + imageId;
	}
}
