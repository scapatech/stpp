package com.scapatech.actions.ThinClient.taskui.properties;

import java.util.ArrayList;

import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.viewers.CellEditor;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.actions.ThinClient.model.ThinClientTask;
import com.scapatech.actions.ThinClient.taskui.ThinClientTaskUI;
import com.scapatech.controller.testeditmodel.TEMUseageException;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testruntimemodel.XMLHolder;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.models.testcomponent.taskproperties.DataCheckProperty;
import com.scapatech.testeditor.models.testcomponent.taskproperties.DataTextProperty;
import com.scapatech.testeditor.models.testcomponent.taskproperties.ITaskProperty;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.DeclareDisplayer;
import com.scapatech.ui.iui.properties.IFileProperty;
import com.scapatech.ui.widgets.iui.UIElementTable2;
import com.scapatech.ui.widgets.treeble.InvalidTreeTableValueException;
import com.scapatech.ui.widgets.treeble.ShowPTAction;
import com.scapatech.ui.widgets.treeble.Treeble;
import com.scapatech.ui.widgets.treeble.TreebleColumn;
import com.scapatech.utils.iui.element.IUIElement;
import com.scapatech.utils.iui.properties.IUIProperty;

public class PropertiesTable extends UIElementTable2 implements DeclareDisplayer
{
	int section;
	
	ThinClientTaskUI taskUI;
	
	boolean showPTAction = false;
	
	public PropertiesTable(ThinClientTaskUI taskUI, Composite parent, int section)
	{
		super(parent);
		
		this.taskUI = taskUI;
		this.section = section;
		
		getTableViewer().getTable().setHeaderVisible(false);
		
		enablePopupMenu();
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
		showPTAction = false;
		
		try
		{
			ArrayList<IUIProperty> allProps = ((ThinClientTask)element).getProperties(section);
			ArrayList<ITaskProperty> visibleProps = new ArrayList<ITaskProperty>();
			TEMParameter param;
			IUIProperty uiProperty;
			ITaskProperty taskProperty;
			
			for (int i=0; i<allProps.size(); i++)
			{
				uiProperty = allProps.get(i);
				
				if (!(taskProperty = (ITaskProperty)uiProperty).getTaskProperty().isCustomUI())
					if (uiProperty.getVisible())
					{
						visibleProps.add(taskProperty);
						
						if (!showPTAction)
						{
							if (uiProperty instanceof DataTextProperty)
								if (!(uiProperty instanceof IFileProperty))
									if (((DataTextProperty)uiProperty).isSecure())
										showPTAction = true;
						
							if (!showPTAction)
							{
								param = taskProperty.getTaskProperty().getParameter();
								showPTAction = param != null && (param.getType().equals(XMLHolder.SCAPA_ENC_TYPE) || param.getType().equals(ThinClientTask.THINCLIENT_PASSWORD));
							}
						}
					}
			}
			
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
				if (object instanceof DataTextProperty)
				{
					TEMParameter param = ((DataTextProperty)object).getTaskProperty().getParameter();
					
					if (param != null)
					{
						if (param.getType().equals(XMLHolder.SCAPA_ENC_TYPE))
							return Treeble.ENC;
						else if (param.getType().equals(ThinClientTask.THINCLIENT_PASSWORD))
							return Treeble.SECURE_TEXT;
					}
				}
				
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

	public void fillContributionManager(IContributionManager manager)
	{
		if (showPTAction)
			manager.add(new ShowPTAction(this));
	}
    
	public String getEncryptionBlockingMsg()
	{
		return TestEditorPlugin.cryptBlock(taskUI.thinClientTask().getController(), taskUI.thinClientTask().getTC());
	}

	public String scapaEncrypt(String plainText) throws TEMUseageException
	{
		return TestEditorPlugin.crypt(plainText, taskUI.thinClientTask().getController(), taskUI.thinClientTask().getTC(), true);
	}
	
	public String scapaDecrypt(String encrypted) throws TEMUseageException
	{
		return TestEditorPlugin.crypt(encrypted, taskUI.thinClientTask().getController(), taskUI.thinClientTask().getTC(), false);
	}
}

