package com.scapatech.ui.iui.model.adapter;

import com.scapatech.utils.iui.element.UIElementAdapter;
import com.scapatech.utils.iui.properties.UITextProperty;

public class OrchestrationVariable extends UIElementAdapter
{
	public static final String NAME_PROP = "name";
	public static final String VALUE_PROP = "value";
	
	VariablesAdapter parent;
	
	public OrchestrationVariable(VariablesAdapter parent)
	{
		this.parent = parent;
		
		properties.add(new UITextProperty("Name", "", "", "The name of the Orchestration Variable", NAME_PROP));
		properties.add(new UITextProperty("Value", "", "", "The initial value of the Orchestration Variable", VALUE_PROP));
	}
	
	public OrchestrationVariable(VariablesAdapter parent, String name, String value)
	{
		this(parent);
		
		setName(name);
		setValue(value);
	}
	
	public VariablesAdapter getParent()
	{
		return parent;
	}
	
	public void setParent(VariablesAdapter parent)
	{
		this.parent = parent;
	}
	
	public String getName()
	{
		return getUIProperty(NAME_PROP).getValueAsString();
	}
	
	public void setName(String name)
	{
		getUIProperty(NAME_PROP).setValueFromString(name);
	}
	
	public String getValue()
	{
		return getUIProperty(VALUE_PROP).getValueAsString();
	}
	
	public void setValue(String value)
	{
		getUIProperty(VALUE_PROP).setValueFromString(value);
	}
	
	public String getDomNodeName()
	{
		return DomNodeNames.VARIABLE_DOM_NODE_NAME;
	}
}