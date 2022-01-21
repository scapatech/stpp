package com.scapatech.testeditor.widgets.testcomponent.template;

import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameterChild;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.models.dirtiable.IEditorFrame;
import com.scapatech.ui.widgets.treeble.TableAdapter;
import com.scapatech.ui.widgets.treeble.TreebleColumn;

public class VariableParametersTable extends TableAdapter
{
	static final int INDEX_COLUMN = 0;
	
	TEMTestComponent testComponent;
	IEditorFrame parentEditor;
	VariableParametersArrayList source = new VariableParametersArrayList();
	
	public VariableParametersTable(Composite parent, TEMTestComponent testComponent, VariableParametersArrayList vp, IEditorFrame parentEditor)
	{
		super(parent, SWT.FULL_SELECTION | SWT.MULTI);
		
		this.testComponent = testComponent;
		this.parentEditor = parentEditor;
		
		getTableViewer().getTable().setBackground(testComponent.isReadOnly() ? TestEditorPlugin.SCAPA_DISABLED_BACKGROUND : TestEditorPlugin.SCAPA_ENABLED_BACKGROUND);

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
	
	public boolean needsSquared()
	{
		boolean needsSquared = false;
		
		if (hasMultipleProperties())
		{
			int variantCount = getSource().get(0).getVariants().size();
			
			for (int i=1; i<getSource().size() && !needsSquared; i++)
				needsSquared = getSource().get(0).getVariants().size() != variantCount;
		}
		
		return needsSquared;
	}
	
	public boolean hasMultipleProperties()
	{
		return getSource().size() > 1;
	}
	
	public Object [] getElements(Object object)
	{
		Object [] elements = new Object[0];
		
		if (getSource() != null)
		{
			elements = new Object[getSource().getMaxVariantCount()];

			for (int i=0; i<elements.length; i++)
				elements[i] = new Integer(i);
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
	
	public void setVariantValue(Object element, int column, String newValue)
	{
		try
		{
			TEMParameter parameter = getParameter4Column(column);
			
			((TEMParameterChild)parameter.getVariants().get(((Integer)element).intValue())).setValue(newValue);
			
			if (parentEditor != null && testComponent != null)
			{
				testComponent.applyParameterTemplate(parameter);
				parentEditor.markDirty();
			}
		}
		catch (Exception e){e.printStackTrace();}
	}

	public int getColumnType(Object object, int column)
	{
		if (column == INDEX_COLUMN || testComponent.isReadOnly())
			return LABEL;
		
		String v = getVariantValue(object, column);
		
		if (v == null)
			return LABEL;
		else
		{
			try
			{
				TEMParameter p = getParameter4Column(column);
				String type = p.getType();
				type = p.getConnector().isNewComplexType(type) ? p.getConnector().getComplexBaseType(type) : type;
				
				if (type.equals("string") || type.equals("byte") || type.equals("char") || type.equals("char16"))
					return TEXT;
				else if (type.equals("int") || type.equals("short") || type.equals("long"))
					return INTEGER;
				else if (type.equals("boolean"))
					return BOOLEAN;
				else if (type.equals("float"))
					return FLOAT;
				else if (type.equals("double"))
					return DOUBLE;
				else if (type.equals("object") || type.equals("opaque") || type.equals("block"))
					return LABEL;
				else
					return LABEL;
			}
			catch (TEMInvalidTestException e)
			{
				e.printStackTrace();
				
				return LABEL;
			}
		}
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
	
	public void setStringValue(Object element, int column, String newValue)
	{
		setVariantValue(element, column, newValue);
	}
	
	public void setIntegerValue(Object element, int column, Integer newValue)
	{
		setVariantValue(element, column, newValue.toString());
	}
	
	public void setBooleanValue(Object element, int column, Boolean newValue)
	{
		setVariantValue(element, column, newValue.toString());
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

