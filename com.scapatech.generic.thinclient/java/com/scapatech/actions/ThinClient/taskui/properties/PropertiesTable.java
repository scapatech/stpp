package com.scapatech.actions.ThinClient.taskui.properties;

import java.util.ArrayList;

import org.eclipse.jface.viewers.CellEditor;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.actions.ThinClient.model.ThinClientTask;
import com.scapatech.actions.ThinClient.taskui.ThinClientTaskUI;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.models.testcomponent.taskproperties.DataCheckProperty;
import com.scapatech.testeditor.models.testcomponent.taskproperties.ITaskProperty;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.DeclareDisplayer;
import com.scapatech.ui.widgets.iui.UIElementTable2;
import com.scapatech.ui.widgets.treeble.InvalidTreeTableValueException;
import com.scapatech.ui.widgets.treeble.TreebleColumn;
import com.scapatech.utils.iui.element.IUIElement;
import com.scapatech.utils.iui.properties.IUIProperty;

public class PropertiesTable extends UIElementTable2 implements DeclareDisplayer
{
	int section;
	
	ThinClientTaskUI taskUI;
	
	public PropertiesTable(ThinClientTaskUI taskUI, Composite parent, int section)
	{
		super(parent);
		
		this.taskUI = taskUI;
		this.section = section;
		
		getTableViewer().getTable().setHeaderVisible(false);
	}
	
	public void setUIElement(IUIElement element)
	{
		getTableViewer().getTable().setBackground(element instanceof ThinClientTask && ((ThinClientTask)element).isReadOnly() ? TestEditorPlugin.SCAPA_DISABLED_BACKGROUND : TestEditorPlugin.SCAPA_ENABLED_BACKGROUND);
		
		super.setUIElement(element);
	}
	
	public TreebleColumn[] getColumns() 
	{
		TreebleColumn[] columns = new TreebleColumn[2];
		
		columns[NAME_COLUMN] = new TreebleColumn(ThinClientTask.SECTION_NAMES[section], TreebleColumn.EXPAND_NONE, true);
		columns[VALUE_COLUMN] = new TreebleColumn("", TreebleColumn.EXPAND_AUTO, true);
		
		return columns;
	}
	
	public Object[] getElements(Object object)
	{
		try
		{
			ArrayList<IUIProperty> allProps = ((ThinClientTask)element).getProperties(section);
			ArrayList<ITaskProperty> visibleProps = new ArrayList<ITaskProperty>();
			
			for (int i=0; i<allProps.size(); i++)
				if (!((ITaskProperty)allProps.get(i)).getTaskProperty().isCustomUI())
					if (((IUIProperty)allProps.get(i)).getVisible())
						visibleProps.add((ITaskProperty)allProps.get(i));
			
			return visibleProps.toArray(); 
		}
		catch (Exception e)
		{
			return new Object[0];
		}
	}
	
	
	public Image getColumnImage(Object object, int column)
	{
		if (column == NAME_COLUMN)
		{
			try
			{
				return ((ITaskProperty)object).getTaskProperty().getImage();
			}
			catch (Exception e)
			{
				e.printStackTrace();
			}
		}
		
		if (object instanceof DataCheckProperty)
		{
			try
			{
				if (((ITaskProperty)object).getTaskProperty().getValue() == null)
					return null;
			}
			catch (Exception e){}
		}
		return super.getColumnImage(object, column);
	}
	
	public int getColumnType(Object object, int column)
	{
		if (column == VALUE_COLUMN)
		{
			try
			{
				return ((ITaskProperty)object).getTreebleColumnType();
			}
			catch (Exception e){e.printStackTrace();}
		}
			
		return super.getColumnType(object, column);
	}
	
	public String getColumnText(Object object, int column)
	{
		if (column == VALUE_COLUMN)
			return ((ITaskProperty)object).getPresentationValue();
		
		return super.getColumnText(object, column);
	}
	
	public boolean canModify(Object object, String property)
	{
		return ((ThinClientTask)element).isReadOnly() ? false : super.canModify(object, property);
	}
	
	public void displayParameter()
	{
		refresh();
	}
	
	public void setIntegerValue(Object element, int column, Integer newValue) throws InvalidTreeTableValueException
	{
		super.setIntegerValue(element, column, newValue);
	}
	
    public CellEditor getCustomCellEditor(Object element, int column)
    {
		if (column == VALUE_COLUMN )
		{
			try
			{
				return ((ITaskProperty)element).getTreebleCellEditor(getTableViewer().getTable());
			}
			catch (Exception e){e.printStackTrace();}
		}
		
		return super.getCustomCellEditor(element, column);
    }
    
    public Object getCustomValue(Object element, int column)
    {
		if (column == VALUE_COLUMN )
		{
			try
			{
				return ((ITaskProperty)element).getCustomValue();
			}
			catch (Exception e){e.printStackTrace();}
		}

		return super.getCustomValue(element, column);
    }
    
    public void setCustomValue(Object element, int column, Object newValue) throws InvalidTreeTableValueException
    {
		if (column == VALUE_COLUMN )
		{
			try
			{
				((ITaskProperty)element).setCustomValue(newValue);
				
				taskUI.configureDeclareNavigator();
			}
			catch (Exception e){e.printStackTrace();}
		}
    }
}

