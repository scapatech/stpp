package com.scapatech.ui.iui.model.adapter;


import com.scapatech.ui.iui.properties.IPropertySourceUtils;
import com.scapatech.utils.iui.properties.IUIProperty;
import com.scapatech.utils.vi.VariableInterface;

public abstract class ChoreographableModelElementExtensibilityAdapter extends ChoreographableModelElement
{
	protected ChoreographableModelElement choreographable;;
	
	public ChoreographableModelElementExtensibilityAdapter(ChoreographableModelElement choreographable)
	{
		super();
		this.choreographable = choreographable;
	}
	
	public ChoreographableModelElement getChoreographableModelElement()
	{
		return choreographable;
	}
	
	public ChoreographyElement getChoreography()
	{
		return getChoreographableModelElement().getChoreography();
	}
	
	public void setPropertyValue(Object id, Object value)
	{
		IUIProperty property = getIUIProperty(id);
		
		Object oldValue = property.getValueObject();
		
		IPropertySourceUtils.setPropertyValue(property, value);
		
		choreographable.getPropertyChangeSupport().firePropertyChange(property.getAttributeName(), oldValue, value);
	}
	
	public VariableInterface getVariableInterface(IOrchestrationProvider provider)
	{
		return null;
	}
}