package com.scapatech.ui.iui.properties;

import org.eclipse.ui.views.properties.ComboBoxPropertyDescriptor;
import org.eclipse.ui.views.properties.IPropertyDescriptor;
import org.eclipse.ui.views.properties.PropertyDescriptor;
import org.eclipse.ui.views.properties.TextPropertyDescriptor;
import org.eclipse.ui.views.properties.ColorPropertyDescriptor;

import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.iui.properties.IUIProperty;
import com.scapatech.utils.iui.properties.UICheckProperty;
import com.scapatech.utils.iui.properties.UIDocumentProperty;
import com.scapatech.utils.iui.properties.UIDoubleProperty;
import com.scapatech.utils.iui.properties.UIEnumerationProperty;
import com.scapatech.utils.iui.properties.UIIntegerProperty;
import com.scapatech.utils.iui.properties.UIRGBProperty;
import com.scapatech.utils.iui.properties.UITextProperty;

public abstract class IPropertySourceUtils
{
	public static final DocumentHelper documentHelper = new DocumentHelper();
	
	public static Object getPropertyValue(IUIProperty property)
	{
		if (property instanceof UITextProperty)
		{
			return property.getValueObject();
		}
		else if (property instanceof UIIntegerProperty)
		{
			return ((Integer)property.getValueObject()).toString();
		}
		else if (property instanceof UIDoubleProperty)
		{
			return ((Double)property.getValueObject()).toString();
		}
		else if (property instanceof UICheckProperty)
		{
			return new Integer(((Boolean)property.getValueObject()).booleanValue() ? 0 : 1);
		}
		else if (property instanceof UIEnumerationProperty)
		{
			return (Integer)property.getValueObject();
		}
		else if (property instanceof UIDocumentProperty)
		{
			try
			{
				String value = documentHelper.convertDocumentToStringNoDTD(((UIDocumentProperty)property).getValue());
			
				return value;
			}
			catch (Exception e)
			{
				e.printStackTrace();
			}
		}
		else if (property instanceof UIRGBProperty)
		{
			return property.getValueObject();
		}

		return property.getValueObject();
	}
	
	public static void setPropertyValue(IUIProperty property, Object value)
	{
		if (property instanceof UITextProperty)
		{
			property.setValueObject(value);
		}
		else if (property instanceof UIIntegerProperty)
		{
			property.setValueObject(new Integer((String)value));
		}
		else if (property instanceof UIDoubleProperty)
		{
			property.setValueObject(new Double((String)value));
		}
		else if (property instanceof UICheckProperty)
		{
			property.setValueObject(new Boolean(((Integer)value).intValue() == 0));
		}
		else if (property instanceof UIEnumerationProperty)
		{
			property.setValueObject((Integer)value);
		}
		else if (property instanceof UIDocumentProperty)
		{
			try
			{
				property.setValueObject(documentHelper.fetchDocumentFromXMLContainer((String)value, false));
			}
			catch (Exception e)
			{
				e.printStackTrace();
			}
		}
		else if (property instanceof UIRGBProperty)
		{
			property.setValueObject(value);
		}
	}

	public static IPropertyDescriptor createPropertyDescriptor(IUIProperty property, Object id)
	{
		if (property.getReadOnly())
		{
			return new PropertyDescriptor(id, property.getName());
		}
		else
		{
			if (property instanceof UITextProperty)
			{
				if (property instanceof IFileProperty)
				{
					return new IFilePropertyDescriptor(id, property.getName());
				}
				return new TextPropertyDescriptor(id, property.getName());
			}
			else if (property instanceof UIIntegerProperty)
			{
				TextPropertyDescriptor descriptor = new TextPropertyDescriptor(id, property.getName());
				descriptor.setValidator(new IntegerCellEditorValidator());
				return descriptor;
			}
			else if (property instanceof UIDoubleProperty)
			{
				TextPropertyDescriptor descriptor = new TextPropertyDescriptor(id, property.getName());
				descriptor.setValidator(new DoubleCellEditorValidator());
				return descriptor;
			}
			else if (property instanceof UICheckProperty)
			{
				return new ComboBoxPropertyDescriptor(id, property.getName(), new String[]{Boolean.toString(true), Boolean.toString(false)}); 
			}
			else if (property instanceof UIEnumerationProperty)
			{
				return new ComboBoxPropertyDescriptor(id, property.getName(), ((UIEnumerationProperty)property).getOptionStrings());
			}
			else if (property instanceof UIDocumentProperty)
			{
				return new TextPropertyDescriptor(id, property.getName());
			}
			else if (property instanceof UIRGBProperty)
			{
				return new ColorPropertyDescriptor(id, property.getName()); 
			}
		}

		// Should not happen - programming error
		return null;
	}
	
	public static Object fromString(IUIProperty property, String s)
	{
		if (property instanceof UITextProperty)
		{
			return s;
		}
		else if (property instanceof UIIntegerProperty)
		{
			return new Integer(s);
		}
		else if (property instanceof UIDoubleProperty)
		{
			return new Double(s);
		}
		else if (property instanceof UICheckProperty)
		{
			return new Boolean(s);
		}
		else if (property instanceof UIEnumerationProperty)
		{
			for (int i=0; i<((UIEnumerationProperty)property).getOptionStrings().length; i++)
			{
				if (((UIEnumerationProperty)property).getOptionStrings()[i].equals(s))
				{
					return new Integer(i);
				}
			}
		}
		else if (property instanceof UIDocumentProperty)
		{
			try
			{
				return documentHelper.fetchDocumentFromXMLContainer(s, false);
			}
			catch (Exception e){}
		}
		else if (property instanceof UIRGBProperty)
		{
			return UIRGBProperty.string2RGB(s);
		}
		return s;
	}
	
	public static boolean isValidValueForPropertyType(IUIProperty property, String value)
	{
		try
		{
			if (property instanceof UIIntegerProperty)
			{
				Integer.parseInt(value);
			}
			else if (property instanceof UIDoubleProperty)
			{
				Double.parseDouble(value);
			}
			else if (property instanceof UICheckProperty)
			{
				return value.equalsIgnoreCase("TRUE") || value.equalsIgnoreCase("FALSE");
			}
			else if (property instanceof UIEnumerationProperty)
			{
				Integer i = (Integer)fromString(property, value);
			}
			else if (property instanceof UIDocumentProperty)
			{
				documentHelper.fetchDocumentFromXMLContainer(value, false);
			}
			else if (property instanceof UIRGBProperty)
			{
				Integer.parseInt(value.substring(0,3));
				Integer.parseInt(value.substring(3,6));
				Integer.parseInt(value.substring(6));
			}
		}
		catch (Exception e)
		{
			return false;
		}
		
		return true;
	}
}