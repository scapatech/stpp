package com.scapatech.testeditor.widgets.testcomponent.scapapapitask;

import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Item;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.testeditor.models.dirtiable.IEditorFrame;
import com.scapatech.testeditor.widgets.testcomponent.scapapapitask.model.SptTestComponent;
import com.scapatech.testeditor.widgets.testcomponent.scapapapitask.model.SptTest;
import com.scapatech.ui.widgets.treeble.InvalidTreeTableValueException;
import com.scapatech.ui.widgets.treeble.TableAdapter;
import com.scapatech.ui.widgets.treeble.TreebleColumn;

public class SptTestComponentsTable extends TableAdapter
{
	protected static final int NAME_COLUMN = 0;
	protected static final int POPULATION_SIZE_COLUMN = 1;
	protected static final int WAIT_TIME_COLUMN = 2;
	
    private static final TreebleColumn[] columns = new TreebleColumn []{
    	new TreebleColumn("Components", TreebleColumn.EXPAND_AUTO, false),
    	new TreebleColumn("Population", TreebleColumn.EXPAND_USER, true),
    	new TreebleColumn("Wait Time (ms)", TreebleColumn.EXPAND_USER, true),
    };
    
    SptTest test;
    
    IEditorFrame parentEditorFrame;

	public SptTestComponentsTable(Composite parent, IEditorFrame editorFrame)
	{
		super(parent);
		
		parentEditorFrame = editorFrame;
	}
	
	public void setScapaPAPITask(SptTest test, String uniqueSettingsId)
	{
		this.test = test;
		
		setUniqueSettingsId(uniqueSettingsId);
		
		getSettings().open();
		
		refresh();
	}
	
	public TreebleColumn [] getColumns()
	{
		return columns;
	}
	
	public Object [] getElements(Object object)
	{
		try
		{
			return test.getChildren();
		}
		catch (Exception e)
		{
			return new Object[0];
		}
	}
	
	public int getColumnType(Object object, int column)
	{
		try
		{
			switch (column)
			{
				case NAME_COLUMN:
					return LABEL; 
				case POPULATION_SIZE_COLUMN:
					return INTEGER;
				case WAIT_TIME_COLUMN:
					return INTEGER;
			}
		}
		catch (Exception e){}
		
		return super.getColumnType(object, column);
	}
	
	public boolean canModify(Object object, String property)
	{
		return test.getScapaPapiTestComponent().isReadOnly() ? false : super.canModify(object, property);
	}
	
	public Image getColumnImage(Object element, int column)
	{
		if (column == NAME_COLUMN)
			return ((SptTestComponent)element).getImage();
		
		return super.getColumnImage(element, column);
	}
	
	public String getColumnText(Object element, int column)
	{
		if (column == NAME_COLUMN)
			return (((SptTestComponent)element).isDirty()?"*":"") + getStringValue(element, column);
		
		return super.getColumnText(element, column);
	}
	
	public String getStringValue(Object element, int column)
	{
		if (column == NAME_COLUMN)
			return (String)((SptTestComponent)element).getName();

		return super.getStringValue(element, column);
	}
	
	public Integer getIntegerValue(Object element, int column)
	{
		if (column == POPULATION_SIZE_COLUMN)
			return (Integer)((SptTestComponent)element).getUIProperty(SptTestComponent.POPULATION_SIZE_STDPROP).getValueObject();
		else if (column == WAIT_TIME_COLUMN)
			return (Integer)((SptTestComponent)element).getUIProperty(SptTestComponent.SIMULATED_WAIT_TIME_STDPROP).getValueObject();
		
		return super.getIntegerValue(element, column);
	}

	public void setStringValue(Object element, int column, String newValue) throws InvalidTreeTableValueException
	{
		boolean dirtied = false;
		
		if (column == NAME_COLUMN)
		{
			try
			{
				test.renameComponent((SptTestComponent)element, newValue);
				dirtied = true;
			}
			catch(TEMInvalidTestException e)
			{
				throw new InvalidTreeTableValueException(e.getMessage());
			}
		}

		if (dirtied)
		{
			test.taskMarkedDirty();
			
			if (parentEditorFrame != null)
				parentEditorFrame.markDirty();
		}
	}
	
	public void setIntegerValue(Object element, int column, Integer newValue) throws InvalidTreeTableValueException
	{
		boolean dirtied = true;
		
		if (column == POPULATION_SIZE_COLUMN)
			((SptTestComponent)element).getUIProperty(SptTestComponent.POPULATION_SIZE_STDPROP).setValueObject(newValue);
		else if (column == WAIT_TIME_COLUMN)
			((SptTestComponent)element).getUIProperty(SptTestComponent.SIMULATED_WAIT_TIME_STDPROP).setValueObject(newValue);
		else
			dirtied = false;
		
		if (dirtied)
		{
			test.taskMarkedDirty();
			
			if (parentEditorFrame != null)
				parentEditorFrame.markDirty();
		}
	}
	
	// We override the getSelectedElementId() and getModelElementFromID() functions so that we use the modality names
	// to track the selected element rather than the tree item text. This means that, in terms of remembering the 
	// the selected item, we can basically ignore the fact that we're prepending '*' to the tree item text when we
	// mark the modality as dirty
	protected String getSelectedElementId()
	{
		try
		{
			return ((SptTestComponent)getSelectedObject()).getName();
		}
		catch (Throwable ignore){}
		return "";
	}
	
	protected Object getModelElementFromID(String id, Item [] items)
	{
		for (int i=0; i<items.length; i++)
			if (((SptTestComponent)items[i].getData()).getName().equals(id))
				return items[i].getData();
		
		return null;
	}
}
