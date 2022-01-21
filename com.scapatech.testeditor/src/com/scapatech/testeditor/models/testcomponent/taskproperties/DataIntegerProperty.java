package com.scapatech.testeditor.models.testcomponent.taskproperties;

import org.eclipse.jface.viewers.CellEditor;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.TestSuiteImages;
import com.scapatech.ui.widgets.treeble.Treeble;
import com.scapatech.utils.iui.properties.UIIntegerProperty;

public class DataIntegerProperty extends UIIntegerProperty implements ITaskProperty
{
	TaskProperty taskProperty;
	
	public DataIntegerProperty(String name, int value, int defaultValue, String description, String attributeName, TaskProperty taskProperty) throws TEMInvalidTestException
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
				try
				{
					s = "" + Integer.parseInt(s);
				}
				catch (Exception e)
				{
					s = "<nan>";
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
		return Treeble.INTEGER;
	}
	
	public boolean validateTreebleColumnType()
	{
		boolean valid = true;
		
		if (getTaskProperty() != null)
		{
			getTaskProperty().setTypeErrorMsg(null);
			
			try
			{
				new Integer(getTaskProperty().getValue());
			}
			catch (Exception e)
			{
				getTaskProperty().setTypeErrorMsg("<nan>");
				valid = false;
			}
		}
		
		return valid;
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
				String s = getTaskProperty().getValue();
				
				if (s == null)
					return null;
				
				return new Integer(getTaskProperty().getValue());
			}
		}
		catch (Exception e)
		{
			return new Integer(getTypedDefaultValue());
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
		return type.equals("int");
	}
	
	public String getTypedDefaultValue()
	{
		return String.valueOf(getDefaultValue());
	}
}

