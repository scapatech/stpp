package com.scapatech.testeditor.models.testcomponent.taskproperties;

import org.eclipse.jface.viewers.CellEditor;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.TestSuiteImages;
import com.scapatech.ui.widgets.treeble.Treeble;
import com.scapatech.utils.iui.properties.UICheckProperty;

public class DataCheckProperty extends UICheckProperty implements ITaskProperty
{
	TaskProperty taskProperty;
	
	public DataCheckProperty(String name, boolean value, boolean defaultValue, String description, String attributeName, TaskProperty taskProperty) throws TEMInvalidTestException 
	{
		super(name, value, defaultValue, description, attributeName);
		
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
			else
				s = "";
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
		return Treeble.BOOLEAN;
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
				return new Boolean(getTaskProperty().getValue());
		}
		catch (Exception e)
		{
			Boolean newDefault = new Boolean(getTypedDefaultValue());
			
			setValueObject(newDefault);
			
			return newDefault;
		}
	}
	
	public void setValueObject(Object object)
	{
		try
		{
			if (getTaskProperty() == null)
				super.setValueObject(object);
			else
				getTaskProperty().setValue(object.toString());
		}
		catch (Exception e)
		{
			getTaskProperty().displayException(e);  
		}
	}
	
	public boolean supportsEngineType(String type)
	{
		return type.equals("boolean");
	}
	
	public String getTypedDefaultValue()
	{
		return "false";
	}
}

