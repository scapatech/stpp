package com.scapatech.testeditor.models.testcomponent.taskproperties;

import org.eclipse.jface.viewers.CellEditor;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testruntimemodel.XMLHolder;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.TestSuiteImages;
import com.scapatech.testeditor.widgets.testcomponent.taskproperties.fragments.FragmentedCellEditor;
import com.scapatech.ui.widgets.treeble.Treeble;
import com.scapatech.utils.iui.properties.UITextProperty;

public class DataTextProperty extends UITextProperty implements ITaskProperty
{
	TaskProperty taskProperty;
	
	boolean freeText = false;
	
	public DataTextProperty(String name, String value, String defaultValue,	String description, String attributeName, TaskProperty taskProperty) throws TEMInvalidTestException 
	{
		super(name, value, defaultValue, description, attributeName);
		
		setTaskProperty(taskProperty);
	}
	
	public void setFreeText(boolean freeText)
	{
		this.freeText = freeText;
	}
	
	public boolean getFreeText()
	{
		return freeText;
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
				s = TestEditorPlugin.getString("GENERIC_TABLE_EMPTY_STRING");
			else if (isSecure())
			{
				TEMParameter p = getTaskProperty().getData().getParameter();
				
				if (p == null || !p.getType().equals(XMLHolder.SCAPA_ENC_TYPE))
				{
					char [] secured = new char[s.length()];
					for (int i=0; i<secured.length; i++)
						secured[i] = '*';
					
					s = String.valueOf(secured);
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
		if (getTaskProperty().getData().hasChildren())
			return Treeble.CUSTOM;
		else
		{
			TEMParameter p = getTaskProperty().getData().getParameter();
			
			if (p != null && p.getType().equals(XMLHolder.SCAPA_ENC_TYPE))
				return Treeble.ENC;

			return isSecure() ? Treeble.SECURE_TEXT : Treeble.TEXT;
		}
	}
	
	public CellEditor getTreebleCellEditor(Composite parent)
	{
		return new FragmentedCellEditor(parent);
	}
	
	public Object getCustomValue()
	{
		return this;
	}
	
	public void setCustomValue(Object object)
	{
	}
	
	public String toString()
	{
		try
		{
			return getTaskProperty().getValue();
		}
		catch (Exception e)
		{
			getTaskProperty().displayException(e);
		}
		
		return super.toString();
	}
	
	public Object getValueObject()
	{
		try
		{
			if (getTaskProperty() == null)
				return super.getValueObject();
			else
				return getTaskProperty().getValue();
		}
		catch (Exception e)
		{
			getTaskProperty().displayException(e);
		}
		
		return null;		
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
		return type.equals("string");
	}
	
	public String getTypedDefaultValue()
	{
		return "";
	}
	
	public DataTextProperty clone()
	{
		try
		{
			DataTextProperty clone = new DataTextProperty(getName(), getValue(), getDefaultValue(), getDescription(), getAttributeName(), taskProperty.clone());
			cloneGenericProperties(clone);
			clone.setSecure(isSecure());
			return clone;
		}
		catch (Exception e){}
		
		return null;
	}
}

