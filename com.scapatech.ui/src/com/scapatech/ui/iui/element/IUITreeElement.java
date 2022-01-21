package com.scapatech.ui.iui.element;

import org.eclipse.swt.graphics.Image;

import com.scapatech.utils.iui.element.IUIElement;

public interface IUITreeElement extends IUIElement
{
	public IUITreeElement getParent();
	
	public IUITreeElement [] getChildren();
	
	public boolean hasChildren();
	
	public String getName();
	
	public String getDescription();
	
	public Image getImage();
}