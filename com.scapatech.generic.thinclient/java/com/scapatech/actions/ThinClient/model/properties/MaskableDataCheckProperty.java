package com.scapatech.actions.ThinClient.model.properties;

import com.scapatech.actions.ThinClient.model.ThinClientTask;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMDeclareSection;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMSampled;
import com.scapatech.testeditor.models.testcomponent.taskproperties.DataCheckProperty;
import com.scapatech.testeditor.models.testcomponent.taskproperties.TaskProperty;

public class MaskableDataCheckProperty extends DataCheckProperty implements Maskable
{
	String vdiMask;
	
	public MaskableDataCheckProperty(String name, boolean value, boolean defaultValue, String description, String attributeName, TaskProperty taskProperty) throws TEMInvalidTestException 
	{
		super(name, value, defaultValue, description, attributeName, taskProperty);
	}
	
	public void unmask()
	{
		vdiMask = null;
	}
	
	public void mask(String vdiName, String defaultValue, boolean initial)
	{
		vdiMask = vdiName;
		
		try
		{
			boolean v = Boolean.parseBoolean(defaultValue);
			
			setDefaultValue(v);
			
			if (!initial)
			{
				TEMParameter p = getParameter(false);
		
				if (p == null)
					setValue(v);
				else
					setValueFromString(((TEMSampled)p.getVariants().get(0)).getValue());
			}
		}
		catch (Exception e){e.printStackTrace();}
	}
	
	public void setValueObject(Object object)
	{
		if (getTaskProperty() != null)
		{
			try
			{
				if (object.equals(getDefaultValueObject()))
				{
					TEMParameter parameter = getParameter(false);
					
					if (parameter != null)
					{
						TEMGroup group = parameter.getGroup();
						
						if (group != null)
						{
							group.removeChild(parameter);
							
							if (!group.hasChildren())
								group.getDeclare().removeChild(group);
						}
					}
				}
				else
				{
					TEMParameter parameter = getParameter(true);
					
					if (parameter != null)
						((TEMSampled)parameter.getVariants().get(0)).setValue(object.toString());
				}
			}
			catch (TEMInvalidTestException e){e.printStackTrace();}
		}
		super.setValueObject(object);
	}
	
	TEMParameter getParameter(boolean create)
	{
		TEMParameter parameter = null;
		
		String groupName = ThinClientTask.VDI_CUSTOM_GROUP;
		
		if (vdiMask != null)
		{
			String parameterName = vdiMask + "_" + getAttributeName();
			
			try
			{
				TEMDeclareSection declare = getTaskProperty().getData().getDeclare();
				
				parameter = declare.getParameter(parameterName);
				
				if (parameter == null && create)
				{
					TEMGroup group = declare.getGroup(groupName);
					
					if (group == null)
					{
						group = new TEMGroup(declare, groupName);
						declare.addGroup(group);
					}
					
					parameter = new TEMParameter(group, parameterName, "string", "");
					group.addParameter(parameter);
				}
			}
			catch (TEMInvalidTestException e){e.printStackTrace();}
		}
		
		return parameter;
	}
}
