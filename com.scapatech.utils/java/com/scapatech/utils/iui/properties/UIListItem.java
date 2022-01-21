package com.scapatech.utils.iui.properties;


public class UIListItem extends UITextProperty
{
	UIListProperty parent;
	int index;
	
	public UIListItem(UIListProperty parent, String value, int index)
	{
		super(parent.getName() + " " + (index + 1), value, value, "", parent.getAttributeName() + (index + 1));
		
		this.parent = parent;
		this.index = index;
	}
	
	public UIListProperty getParent()
	{
		return parent;
	}
	
	public int getIndex()
	{
		return index;
	}
	
	public UIListItem clone()
	{
		UIListItem clone = new UIListItem(getParent(), getValue(), getIndex());
		cloneGenericProperties(clone);
		clone.setSecure(isSecure());
		return clone;
	}
	
	public String getTypeDescription()
	{
		return "List-Item (" + super.getTypeDescription() + ")";
	}

}
