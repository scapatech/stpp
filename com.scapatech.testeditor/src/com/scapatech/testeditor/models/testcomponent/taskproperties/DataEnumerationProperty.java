package com.scapatech.testeditor.models.testcomponent.taskproperties;

import org.eclipse.jface.viewers.CellEditor;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.TestSuiteImages;
import com.scapatech.ui.widgets.treeble.Treeble;
import com.scapatech.utils.iui.properties.UIEnumerationItem;
import com.scapatech.utils.iui.properties.UIEnumerationProperty;

public class DataEnumerationProperty extends UIEnumerationProperty implements ITaskProperty
{
	TaskProperty taskProperty;
	
	public DataEnumerationProperty(String name, int value, int defaultValue, String description, String attributeName, UIEnumerationItem [] options, TaskProperty taskProperty) throws TEMInvalidTestException 
	{
		super(name, value, defaultValue, description, attributeName, options);
		
		setTaskProperty(taskProperty);
	}
	
	public TaskProperty getTaskProperty()
	{
		return taskProperty;
	}
	
	public void setTaskProperty(TaskProperty tp) throws TEMInvalidTestException
	{
		taskProperty = tp;
		
		taskProperty.setUIProperty(this);
		
		taskProperty.getValue();
	}
	
	public String getPresentationValue()
	{
		String s = null;
		
		try
		{
			s = getTaskProperty().getValue();
			
			if (s == null)
				s = TestEditorPlugin.getString("GENERIC_TABLE_NO_MORE_VARIANTS");
			else if (s.length() == 0)
				s = "<invalid>";
			else
			{
				try
				{
					s = getOptions()[Integer.parseInt(s)].getName();					
				}
				catch (Exception e)
				{
					int index = getOptionIndex(s);
					
					s = index >= 0 ? getOptions()[index].getName() : "<error>";
				}
			}
		}
		catch (TEMInvalidTestException e)
		{
			s = "<error>";
		}
		
		return s;
	}
	
	public Image getTreebleColumnImage()
	{
		return TestSuiteImages.getImage(getTaskProperty().getData());
	}
	
	public int getTreebleColumnType()
	{
		return Treeble.CHOICE;
	}
	
	public CellEditor getTreebleCellEditor(Composite parent)
	{
		return null;
	}
	
	public Object getCustomValue()
	{
		return getTaskProperty();
	}
	
	public void setCustomValue(Object object)
	{
		try
		{
			setTaskProperty((TaskProperty)object);
		}
		catch (TEMInvalidTestException e){e.printStackTrace();}
	}
	
	public Object getValueObject()
	{
		try
		{
			if (getTaskProperty() == null)
				return super.getValueObject();
			else
			{
				try
				{
					return new Integer(getTaskProperty().getValue());
				}
				catch (NumberFormatException e)
				{
					int index = getOptionIndex(getTaskProperty().getValue());
					
					if (index >= 0)
						return new Integer(index);	
				}
			}
		}
		catch (Exception e){}

		Integer newDefault = new Integer(getTypedDefaultValue());
		
		setValueObject(newDefault);
		
		return newDefault;

	}
	
	public void setValueObject(Object object)
	{
		try
		{
			if (getTaskProperty() == null)
				super.setValueObject(object);
			else
				getTaskProperty().setValue(getOptions()[((Integer)object).intValue()].getAttributeValue());
		}
		catch (Exception e)
		{
			getTaskProperty().displayException(e);  
		}
	}
	
	public boolean supportsEngineType(String type)
	{
		try
		{
			Integer.parseInt(getTypedDefaultValue());
			
			return type.equals("integer");
		}
		catch (Exception e)
		{
			return type.equals("string");
		}
	}
	
	public String getTypedDefaultValue()
	{
		//return "0";
		return getOptions()[getDefaultValue()].getAttributeValue();
	}
}

