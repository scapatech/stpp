package com.scapatech.actions.ThinClient.model.properties;

import org.eclipse.jface.viewers.CellEditor;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;
import org.w3c.dom.Element;

import com.scapatech.actions.ThinClient.model.ConnectionFile;
import com.scapatech.actions.ThinClient.taskui.properties.ConnectionFileCellEditor;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.TestSuiteImages;
import com.scapatech.testeditor.models.testcomponent.taskproperties.ITaskProperty;
import com.scapatech.testeditor.models.testcomponent.taskproperties.TaskProperty;
import com.scapatech.ui.widgets.treeble.Treeble;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.iui.properties.UIProperty;

public class ConnectionFileProperty extends UIProperty implements ITaskProperty
{
	public static final String SEPARATOR = "::::";
	
	TaskProperty taskProperty;

	public ConnectionFileProperty(String name, ConnectionFile value, ConnectionFile defaultValue, String description, String attributeName, TaskProperty taskProperty) throws TEMInvalidTestException
	{
		this.taskProperty = taskProperty;
		
		setName(name);
		setValue(value);
		setDefaultValue(defaultValue);
		setDescription(description);
		setAttributeName(attributeName);
		
		taskProperty.setUIProperty(this);
		
		taskProperty.getValue();
	}
	
	public TaskProperty getTaskProperty()
	{
		return taskProperty;
	}
	
	public void setTaskProperty(TaskProperty tp)
	{
		taskProperty = tp;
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
		return Treeble.CUSTOM;
	}
	
	public CellEditor getTreebleCellEditor(Composite parent)
	{
		return new ConnectionFileCellEditor(parent);
	}
	
	public Object getCustomValue()
	{
		return getValue();
	}
	
	public void setCustomValue(Object object)
	{
		try
		{
			setValue((ConnectionFile)object);
		}
		catch (Exception e){e.printStackTrace();}
	}
	
	public ConnectionFile getValue()
	{
		return (ConnectionFile)getValueObject();
	}
	
	public void setValue(ConnectionFile value)
	{
		setValueObject(value);
	}

	public void setValueFromString(String newValue)
	{
		setValue(string2ConnectionFile(newValue));
	}
	
	public String getValueAsString()
	{
		return connectionFile2String(getValue());
	}
	
	public String getDefaultValueAsString()
	{
		return connectionFile2String(getDefaultValue());
	}

	public ConnectionFile getDefaultValue()
	{
		return (ConnectionFile)defaultValue;
	}
	
	public void setDefaultValue(ConnectionFile value)
	{
		setDefaultValueObject(value);
	}
	
	public void persistTo(Element element)
	{
		if (!getTransient())
			element.setAttribute(getAttributeName(), connectionFile2String(getValue()));
	}
	
	public void retrieveFrom(Element element)
	{
		if (!getTransient())
			setValue(string2ConnectionFile(DocumentHelper.getDomAttribute(element, getAttributeName(), connectionFile2String(getDefaultValue()))));
	}
	
	public static ConnectionFile string2ConnectionFile(String string)
	{
		if (string == null || string.length() == 0)
			return new ConnectionFile("");
		else
		{
			String [] components = string.split(SEPARATOR);
		
			if (components == null || components.length == 0)
				return new ConnectionFile("");
			else if (components.length == 1)
				return new ConnectionFile(string);
			else
				return new ConnectionFile(components[1], Boolean.parseBoolean(components[0]));
		}
	}
	
	public static String connectionFile2String(ConnectionFile cf)
	{
		return Boolean.toString(cf.used) + SEPARATOR + cf.value;
	}
	
	public Object getValueObject()
	{
		try
		{
			if (getTaskProperty() == null)
				return super.getValueObject();
			else
			{
				return new ConnectionFile(getTaskProperty().getValue());
			}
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
				getTaskProperty().setValue(((ConnectionFile)object).value);
		}
		catch (Exception e)
		{
			getTaskProperty().displayException(e);  
		}
	}
	
	public ConnectionFileProperty clone()
	{
		try
		{
			ConnectionFileProperty clone = new ConnectionFileProperty(getName(), getValue(), getDefaultValue(), getDescription(), getAttributeName(), taskProperty);
			cloneGenericProperties(clone);
			return clone;
		}
		catch (Exception e){e.printStackTrace();}
		
		return null;
	}
	
	public boolean supportsEngineType(String type)
	{
		return type.equals("string");
	}
	
	public String getTypedDefaultValue()
	{
		return "";
	}
	
	public String getTypeDescription()
	{
		return "Connection-File";
	}

}
