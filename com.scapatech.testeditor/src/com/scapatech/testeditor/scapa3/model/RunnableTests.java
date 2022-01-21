/*
 * Created on 07-Oct-2011
 */
package com.scapatech.testeditor.scapa3.model;

import org.eclipse.swt.graphics.Image;
import org.eclipse.ui.ISharedImages;
import org.eclipse.ui.PlatformUI;

/**
 * @author Neil Sanderson
 */
public class RunnableTests extends ControllerElement
{
	public RunnableTests(Controller parent)
	{
		super(parent);
	}
	
	public Image getImage()
	{
		return PlatformUI.getWorkbench().getSharedImages().getImage(ISharedImages.IMG_OBJ_FOLDER);
	}
	
	public String getText()
	{
		return "Runnable Tests";
	}
	
	public static String getClassName()
	{
		return "Runnable Tests";
	}
}
