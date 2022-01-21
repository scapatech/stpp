package com.scapatech.ui.models.controllerfiles;

import com.scapatech.ui.iui.element.IUITreeElement;
import com.scapatech.ui.iui.element.UITreeElementIPropertySource;
import com.scapatech.utils.iui.properties.IUIProperty;

public class ControllerFilesElement extends UITreeElementIPropertySource
{
	String name;
	
	public ControllerFilesElement(IUITreeElement parent, String name)
	{
		super(parent);
		
		this.name = name;
	}
	
	protected IUIProperty getIUIProperty(Object id) 
	{
		return null;
	}
	
	public ControllerFiles getControllerFiles()
	{
		return ((ControllerFilesElement)getParent()).getControllerFiles();
	}
	
	public String getPath()
	{
		return getPath("");
	}
	
	protected String getPath(String path)
	{
		return (getParent() == null ? "" : ((ControllerFilesElement)getParent()).getPath(getName()) + ((path == null||path.length() == 0)?"":("\\" + path)));
	}
	
	public String getName()
	{
		return name;
	}
	
	public String getTreeLabel()
	{
		return getName();
	}
	
	public boolean hasChildren()
	{
		return getChildren().length > 0;
	}
}
