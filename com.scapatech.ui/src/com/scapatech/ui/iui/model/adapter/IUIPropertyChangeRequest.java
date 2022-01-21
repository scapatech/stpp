/*******************************************************************************
 * Copyright (c) 2005 Scapa Technologies Limited.
 *
 * Contributors:
 *     Neil Sanderson - initial API and implementation
 *******************************************************************************/
package com.scapatech.ui.iui.model.adapter;

import org.eclipse.gef.Request;

import com.scapatech.ui.iui.element.UIElementIPropertySource;

public class IUIPropertyChangeRequest extends Request
{
	private UIElementIPropertySource source;
	private String name;
	private Object value;
	
	public IUIPropertyChangeRequest()
	{
		setType(IUIElementDirectEditPolicy.REQ_CHANGE_UIPROPERTY);
	}
	
	public IUIPropertyChangeRequest(String name, UIElementIPropertySource source, Object value)
	{
		this();
		setName(name);
		setSource(source);
		setValue(value);
	}

	public String getName() 
	{
		return name;
	}

	public void setName(String name)
	{
		this.name = name;
	}

	public UIElementIPropertySource getSource() 
	{
		return source;
	}

	public void setSource(UIElementIPropertySource source)
	{
		this.source = source;
	}

	public Object getValue() 
	{
		return value;
	}

	public void setValue(Object value)
	{
		this.value = value;
	}
}
