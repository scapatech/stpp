package com.scapatech.ui.widgets.iui;

import java.util.ArrayList;

import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.ui.ScapaUIImageManager;
import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.iui.properties.IFileProperty;
import com.scapatech.ui.widgets.treeble.InvalidTreeTableValueException;
import com.scapatech.ui.widgets.treeble.TableAdapter;
import com.scapatech.ui.widgets.treeble.TreebleColumn;
import com.scapatech.utils.iui.element.IUIElement;
import com.scapatech.utils.iui.properties.IUIProperty;
import com.scapatech.utils.iui.properties.UICheckProperty;
import com.scapatech.utils.iui.properties.UIDocumentProperty;
import com.scapatech.utils.iui.properties.UIDoubleProperty;
import com.scapatech.utils.iui.properties.UIEnumerationProperty;
import com.scapatech.utils.iui.properties.UIIntegerProperty;
import com.scapatech.utils.iui.properties.UILongProperty;
import com.scapatech.utils.iui.properties.UIRGBProperty;
import com.scapatech.utils.iui.properties.UITextProperty;

public class UIElementTable2 extends TableAdapter
{
	protected IUIElement element = null;
	
	protected static final int NAME_COLUMN = 0;
	protected static final int VALUE_COLUMN = 1;
	
    private static final TreebleColumn[] columns = new TreebleColumn []{
    	new TreebleColumn(ScapaUIPlugin.getString("PROPERTY"), TreebleColumn.EXPAND_USER, true),
    	new TreebleColumn(ScapaUIPlugin.getString("VALUE"), TreebleColumn.EXPAND_AUTO, false)
    };

	public UIElementTable2(Composite parent)
	{
		super(parent);
	}
	
	public TreebleColumn [] getColumns()
	{
		return columns;
	}
	
	public void setUIElement(IUIElement element)
	{
		this.element = element;
		configure();
	}
	
	public Object [] getElements(Object object)
	{
		try
		{
			ArrayList<IUIProperty> visibleProps = new ArrayList<IUIProperty>();
			
			for (int i=0; i<element.getUIProperties().size(); i++)
				if (element.getUIProperty(i).getVisible())
					visibleProps.add(element.getUIProperty(i));
			
			return visibleProps.toArray(); 
		}
		catch (Exception e)
		{
			return new Object[0];
		}
	}
	
	public Image getColumnImage(Object object, int column)
	{
		try
		{
			IUIProperty property = (IUIProperty)object;
			
			if (column == NAME_COLUMN)
			{
				if (property instanceof UITextProperty)
				{
					if (property instanceof IFileProperty)
					{
						return ScapaUIImageManager.INSTANCE.getImage(ScapaUIImageManager.IMG_VAR_FILE);
					}
					return ScapaUIPlugin.imageManager.getImage(ScapaUIImageManager.IMG_VAR_STRING);
				}
				else if (property instanceof UIIntegerProperty)
				{
					return ScapaUIPlugin.imageManager.getImage(ScapaUIImageManager.IMG_VAR_INTEGER);
				}
				else if (property instanceof UIDoubleProperty)
				{
					return ScapaUIPlugin.imageManager.getImage(ScapaUIImageManager.IMG_VAR_DOUBLE);
				}
				else if (property instanceof UICheckProperty)
				{
					return ScapaUIPlugin.imageManager.getImage(ScapaUIImageManager.IMG_VAR_BOOLEAN);
				}
				else if (property instanceof UIEnumerationProperty)
				{
					return ScapaUIImageManager.INSTANCE.getImage(ScapaUIImageManager.IMG_VAR_ENUM);
				}
				else if (property instanceof UIDocumentProperty)
				{
					return ScapaUIImageManager.INSTANCE.getImage(ScapaUIImageManager.IMG_VAR_DOCUMENT);
				}
				else if (property instanceof UIRGBProperty)
				{
					return ScapaUIImageManager.INSTANCE.getImage(ScapaUIImageManager.IMG_VAR_RGB);
				}
				
				return ScapaUIPlugin.imageManager.getImage(ScapaUIImageManager.IMG_VAR_STRING);
			}
		}
		catch (Exception e){}
		
		return super.getColumnImage(object, column);
	}
	
	public int getColumnType(Object object, int column)
	{
		try
		{
			IUIProperty property = (IUIProperty)object;
			
			switch (column)
			{
				case NAME_COLUMN:
					return LABEL; 
				case VALUE_COLUMN:
					return getUIPropertyTreebleType(property);
			}
		}
		catch (Exception e){}
		
		return super.getColumnType(object, column);
	}
	
	public static int getUIPropertyTreebleType(IUIProperty property)
	{
		if (property instanceof UITextProperty)
		{
			if (property instanceof IFileProperty)
			{
				return FILE;
			}
			return ((UITextProperty)property).isSecure() ? SECURE_TEXT : TEXT;
		}
		else if (property instanceof UIIntegerProperty)
		{
			return INTEGER;
		}
		else if (property instanceof UILongProperty)
		{
			return INTEGER;
		}
		else if (property instanceof UIDoubleProperty)
		{
			return DOUBLE;
		}
		else if (property instanceof UIRGBProperty)
		{
			return COLOR_RGB;
		}
		else if (property instanceof UICheckProperty)
		{
			return BOOLEAN;
		}
		else if (property instanceof UIEnumerationProperty)
		{
			return CHOICE;
		}
		else
			return LABEL;
	}
	
	public boolean canModify(Object object, String property)
	{
		try
		{
			if (((IUIProperty)object).getReadOnly())
				return false;
		}
		catch (Exception e){}
		
		return super.canModify(object, property);
	}
	
	public String [] getComboChoices(Object object, int columnIndex)
	{
		if (columnIndex == VALUE_COLUMN)
		{
			try
			{
				return ((UIEnumerationProperty)object).getOptionStrings();
			}
			catch (Exception e){}
		}
		
		return super.getComboChoices(object, columnIndex);
	}
	
	public String getStringValue(Object element, int column)
	{
		if (column == NAME_COLUMN)
			return ((IUIProperty)element).getName();
		else if (column == VALUE_COLUMN)
			return ((IUIProperty)element).getValueAsString();

		return super.getStringValue(element, column);
	}

	public void setStringValue(Object element, int column, String newValue) throws InvalidTreeTableValueException
	{
		((UITextProperty)element).setValue(newValue);
	}
	
	public RGB getRGBValue(Object object, int columnIndex)
	{
		try 
		{
			return ((UIRGBProperty)object).getValue();
		}
		catch (Exception e){}

		return super.getRGBValue(object, columnIndex);
	}
	
	public void setRGBValue(Object element, int column, RGB rgb) throws InvalidTreeTableValueException
	{
		((UIRGBProperty)element).setValue(rgb);
	}
	
	public Double getDoubleValue(Object element, int column)
	{
		try
		{
			return ((UIDoubleProperty)element).getValue();
		}
		catch (Exception e){}
		
		return super.getDoubleValue(element, column);
	}
	
	public void setDoubleValue(Object element, int column, Double newValue) throws InvalidTreeTableValueException
	{
		((UIDoubleProperty)element).setValue(newValue.doubleValue());
	}

	public Boolean getBooleanValue(Object element, int column)
	{
		try
		{
			return ((UICheckProperty)element).getValue();
		}
		catch (Exception e){}
		
		return super.getBooleanValue(element, column);
	}
	
	public void setBooleanValue(Object element, int column, Boolean newValue) throws InvalidTreeTableValueException
	{
		((UICheckProperty)element).setValue(newValue.booleanValue());
	}
		
	public Integer getIntegerValue(Object element, int column)
	{
		if (element instanceof UIIntegerProperty)
		{
			return (Integer)((UIIntegerProperty)element).getValueObject();
		}
		else if (element instanceof UILongProperty)
		{
			return new Integer((int)((UILongProperty)element).getValue());
		}
		else if (element instanceof UIEnumerationProperty)
		{
			return (Integer)((UIEnumerationProperty)element).getValueObject();				
		}
		
		return super.getIntegerValue(element, column);
	}
	
	public void setIntegerValue(Object element, int column, Integer newValue) throws InvalidTreeTableValueException
	{
		if (element instanceof UIIntegerProperty)
		{
			((UIIntegerProperty)element).setValue(newValue.intValue());
		}
		else if (element instanceof UILongProperty)
		{
			((UILongProperty)element).setValue(newValue.intValue());
		}
		else if (element instanceof UIEnumerationProperty)
		{
			((UIEnumerationProperty)element).setValue(newValue.intValue());				
		}
	}
}
