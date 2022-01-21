package com.scapatech.ui.models.controllerfiles;

import org.eclipse.swt.graphics.Image;

public class ControllerFile extends ControllerFilesElement
{
	public ControllerFile(ControllerFolder parent, String name)
	{
		super(parent, name);
	}
	
	public Image getImage()
	{
		return getControllerFiles().getFileImage();
	}
}
