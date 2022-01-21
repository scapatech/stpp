package com.scapatech.testeditor.widgets.testcomponent.taskproperties.fragments;

import org.eclipse.jface.viewers.ISelectionProvider;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMStringFragment;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.models.testcomponent.taskproperties.DataTextProperty;
import com.scapatech.ui.widgets.treeble.InvalidTreeTableValueException;
import com.scapatech.ui.widgets.treeble.TableAdapter;
import com.scapatech.ui.widgets.treeble.TreebleColumn;

public class FragmentsTable extends TableAdapter
{
	static final int INDEX_COLUMN = 0;
	static final int VALUE_COLUMN = 1;
	static final int PARAM_COLUMN = 2;
	
	DataTextProperty property;
	
	FragmentsUI fragmentsUI;
	
	public FragmentsTable(Composite parent, DataTextProperty dataTextProperty)
	{
		super(parent);
		
		this.property = dataTextProperty;
		
		configure();
	}
	
	public void setFragmentsUI(FragmentsUI ui)
	{
		fragmentsUI = ui;
		
		updateLabel();
	}
	
	public void refresh()
	{
		super.refresh();
		updateLabel();
	}
	
	void updateLabel()
	{
		fragmentsUI.refresh();
	}
	
	public Object [] getElements(Object object)
	{
		try
		{
			return property.getTaskProperty().getData().getChildren();
		}
		catch (Exception e)
		{
			return new Object[0];
		}
	}

	public TreebleColumn[] getColumns() 
	{
		TreebleColumn [] columns = new TreebleColumn[3];
		
		columns[INDEX_COLUMN] = new TreebleColumn(TestEditorPlugin.getString("INTENTS_TABLE_INTENT_FRAGMENT"), TreebleColumn.EXPAND_NONE, true);
		columns[VALUE_COLUMN] = new TreebleColumn(TestEditorPlugin.getString("VALUE"), TreebleColumn.EXPAND_AUTO, true);
		columns[PARAM_COLUMN] = new TreebleColumn(TestEditorPlugin.getString("VARIANTS_TABLE_PARAMETER"), TreebleColumn.EXPAND_NONE, true);
		
		return columns;		
	}
	
	public int getColumnType(Object object, int column)
	{
		if (column == INDEX_COLUMN)
			return LABEL;
		else if (column == PARAM_COLUMN)
			return CHOICE;
		
		try
		{
			TEMStringFragment fragment = (TEMStringFragment)object;
			
			return fragment.getVariantValue(fragment.getTest().getDeclareNavigationIndex(fragment.getUsecase())) == null ? LABEL : TEXT;
		}
		catch (Exception e){e.printStackTrace();}
		
		return LABEL;
	}
	
	public String getColumnText(Object element, int columnIndex)
	{
		String value = "";
		
		try
		{
			TEMStringFragment fragment = (TEMStringFragment)element;
			
			if (columnIndex == INDEX_COLUMN)
				value = String.valueOf(fragment.getIndex() + 1);
			else if (columnIndex == VALUE_COLUMN)
			{
				try
				{
					value = fragment.getVariantValue(fragment.getTest().getDeclareNavigationIndex(fragment.getUsecase()));
					
					if (value == null)
						value = TestEditorPlugin.getString("GENERIC_TABLE_NO_MORE_VARIANTS");
					else if (value.length() == 0)
						value = TestEditorPlugin.getString("GENERIC_TABLE_EMPTY_STRING");
				}
				catch (IndexOutOfBoundsException e)
				{
					value = TestEditorPlugin.getString("GENERIC_TABLE_NO_MORE_VARIANTS");
				}
				catch (Exception e)
				{
					throw(e);
				}
			}
			else
				return super.getColumnText(element, columnIndex);
		}
		catch (Exception e)
		{
			value = "<ui_error: " + e.getClass() + " (" + e.getMessage() + ")>";
			e.printStackTrace();
		}
		
		return value;
	}
	
	public String getStringValue(Object element, int columnIndex)
	{
		if (columnIndex == VALUE_COLUMN)
		{
			TEMStringFragment fragment = (TEMStringFragment)element;
			
			try
			{
				return fragment.getVariantValue(fragment.getTest().getDeclareNavigationIndex(fragment.getUsecase()));
			}
			catch (Exception e){e.printStackTrace();}
		}
		
		return super.getStringValue(element, columnIndex);
	}
	
	public void setStringValue(Object element, int columnIndex, String newValue)
	{
		if (columnIndex == VALUE_COLUMN)
		{
			try
			{
				TEMStringFragment fragment = (TEMStringFragment)element;
				
				fragment.setVariantValue(fragment.getTest().getDeclareNavigationIndex(fragment.getUsecase()), newValue);
				
				updateLabel();
			}
			catch (Exception e)
			{
				e.printStackTrace();
			}
		}
	}
	
	public Image getColumnImage(Object object, int column)
	{
		if (column == INDEX_COLUMN)
		{
			try
			{
				return TestEditorImageManager.INSTANCE.getImage(((TEMStringFragment)object).getParameter() == null ? TestEditorImageManager.IMG_INSTRING : (((TEMStringFragment)object).getParameter().getVariants().size() > 1 ? TestEditorImageManager.IMG_INSTRING_PARAMETERISED : TestEditorImageManager.IMG_INSTRING_SAMPLED));
			}
			catch (Exception e)
			{
				e.printStackTrace();
			}
		}
		return super.getColumnImage(object, column);
	}
	
	public String[] getComboChoices(Object element, int columnIndex)
	{
		if (columnIndex == PARAM_COLUMN && element != null)
		{
			try
			{
				TEMStringFragment fragment = (TEMStringFragment)element;
				
				return fragment.getDeclare().getSortedParameterNamesPlusNone(fragment.getType());
			}
			catch (Exception e){e.printStackTrace();}
		}
		return super.getComboChoices(element, columnIndex);
	}
	
	public Integer getIntegerValue(Object element, int columnIndex)
	{
		if (columnIndex == PARAM_COLUMN)
		{
			try
			{
				TEMStringFragment fragment = (TEMStringFragment)element;
				
				if (fragment.getParameter() == null)
					return new Integer(0);
				
				String [] options = getComboChoices(element, columnIndex);
				
				for (int i=0; i<options.length; i++)
					if (fragment.getParameter().getName().equals(options[i]))
						return new Integer(i);
			}
			catch (Exception e){e.printStackTrace();}
		}

		return super.getIntegerValue(element, columnIndex);
	}
	
	public void setIntegerValue(Object element, int column, Integer newValue) throws InvalidTreeTableValueException
	{
		if (column == PARAM_COLUMN)
		{
			try
			{
				TEMStringFragment fragment = (TEMStringFragment)element;
		
				TEMParameter newParameter = fragment.getDeclare().getParameter(getComboChoices(element, column)[newValue.intValue()]);
				TEMParameter oldParameter = fragment.getParameter();
		
				if (!(oldParameter == null && newParameter == null))
				{
					if ((oldParameter != null && newParameter == null) || (newParameter != null && oldParameter == null) || !oldParameter.getName().equals(newParameter.getName()))
					{
						fragment.setParameter(newParameter);
						
						updateLabel();
					}
				}
			}
			catch (Exception e){e.printStackTrace();}
		}
		else
			super.setIntegerValue(element, column, newValue);
	}
	
	public ISelectionProvider getSelectionProvider()
	{
		return getTableViewer();
	}
}

