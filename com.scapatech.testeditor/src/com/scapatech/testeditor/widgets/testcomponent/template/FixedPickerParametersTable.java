package com.scapatech.testeditor.widgets.testcomponent.template;

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameterChild;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.ui.widgets.treeble.TableAdapter;
import com.scapatech.ui.widgets.treeble.TreebleColumn;

public class FixedPickerParametersTable extends TableAdapter
{
	static final int INDEX_COLUMN = 0;
	
	VariableParametersArrayList source = new VariableParametersArrayList();
	
	public FixedPickerParametersTable(Composite parent, VariableParametersArrayList vp)
	{
		super(parent, SWT.FULL_SELECTION);
		setSource(vp);
	}
	
	public void setSource(VariableParametersArrayList list)
	{
		source = list;
		configure();
	}
	
	public VariableParametersArrayList getSource()
	{
		return source;
	}
	
	public Object [] getElements(Object object)
	{
		Object [] elements = new Object[0];
		
		if (getSource() != null)
		{
			elements = new Object[getSource().getMaxVariantCount() - 1];

			for (int i=0; i<elements.length; i++)
				elements[i] = new Integer(i+1);
		}

		if (elements.length == 0)
		{
			elements = new Object[1];
			elements[0] = new Integer(0);
		}
		
		return elements;
	}

	public TreebleColumn[] getColumns() 
	{
		TreebleColumn [] columns;
		
		try
		{
			columns = new TreebleColumn[1 + getSource().size()];
			
			for (int i=1; i<columns.length; i++)
				columns[i] = new TreebleColumn(TaskTemplateWidget.replaceSingleUnderscores(getParameter4Column(i).getName()), TreebleColumn.EXPAND_AUTO, true);
		}
		catch (Exception e)
		{
			 columns = new TreebleColumn[1];
		}
		
		columns[0] = new TreebleColumn("", TreebleColumn.EXPAND_NONE, true);
		
		return columns;		
	}
	
	public String getColumnText(Object element, int columnIndex)
	{
		if (columnIndex > INDEX_COLUMN)
		{
			switch (getColumnType(element, columnIndex))
			{
				case INTEGER:
				
					try
					{
						Integer.parseInt(getVariantValue(element, columnIndex));
					}
					catch (NumberFormatException e)
					{
						return "<nan>";
					}
					break;
			}
		}
			
		return super.getColumnText(element, columnIndex);
	}
	
	private TEMParameter getParameter4Column(int column)
	{
		return getSource().get(column - 1);
	}
	
	public String getVariantValue(Object element, int column)
	{
		try
		{
			return ((TEMParameterChild)getParameter4Column(column).getVariants().get(((Integer)element).intValue())).getValue();
		}
		catch (IndexOutOfBoundsException e)
		{
			return null;
		}
	}
	
	public int getColumnType(Object object, int column)
	{
		return LABEL;
	}
	
	public String getStringValue(Object element, int column)
	{
		String value = "";
		
		if (column == INDEX_COLUMN)
		{
			int index = ((Integer)element).intValue();
			
			if (index == 0)
				value = "Default";
			else
				value = "Variant " + (index - 1);
		}
		else
		{
			value = getVariantValue(element, column);
			
			if (value == null)
				value = TestEditorPlugin.getString("GENERIC_TABLE_NO_MORE_VARIANTS");
			else if (value.length() == 0)
				value = TestEditorPlugin.getString("GENERIC_TABLE_EMPTY_STRING");
		}
		
		return value;
	}
	
	public Integer getIntegerValue(Object element, int column)
	{
		try
		{
			return new Integer(getVariantValue(element, column));
		}
		catch (NumberFormatException e)
		{
			return new Integer(0);
		}
	}

	public Boolean getBooleanValue(Object element, int column)
	{
		return new Boolean(getVariantValue(element, column));
	}
	
	public Image getColumnImage(Object object, int column)
	{
		if (column == INDEX_COLUMN)
		{
			return TestEditorImageManager.INSTANCE.getImage(((Integer)object).intValue() == 0 ? TestEditorImageManager.IMG_SAMPLED : TestEditorImageManager.IMG_VARIANT);
		}
		else
		{
			if (getParameter4Column(column).getType().equals("boolean"))
			{
				if (getVariantValue(object, column) == null)
					return null;
				else
					return TestEditorImageManager.INSTANCE.getImage(getBooleanValue(object, column).booleanValue() ? TestEditorImageManager.IMG_CHECK_ON : TestEditorImageManager.IMG_CHECK_OFF);
			}
		}
		return null;
	}
}

