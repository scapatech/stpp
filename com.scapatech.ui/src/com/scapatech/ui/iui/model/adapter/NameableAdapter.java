package com.scapatech.ui.iui.model.adapter;

import com.scapatech.utils.iui.properties.UITextProperty;

public class NameableAdapter extends ChoreographableModelElementExtensibilityAdapter
{
	public static final String NAME_PROP = "name";
	
	public NameableAdapter(ChoreographableModelElement choreographable)
	{
		super(choreographable);
		
		properties.add(new UITextProperty("Name", "name", "not named", "The name of this element", NAME_PROP));
	}
	
	public String getName()
	{
		return ((UITextProperty)getUIProperty(NAME_PROP)).getValue();
	}
	
	public void setName(String s)
	{
		((UITextProperty)getUIProperty(NAME_PROP)).setValue(s);
		
		if (choreographable != null)
			choreographable.getPropertyChangeSupport().firePropertyChange(NAME_PROP, null, s);
	}
	
	public String getDomNodeName()
	{
		return DomNodeNames.NAMEABLE_DOM_NODE_NAME;
	}
}