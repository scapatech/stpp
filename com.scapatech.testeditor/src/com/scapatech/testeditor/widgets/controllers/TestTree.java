package com.scapatech.testeditor.widgets.controllers;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.action.IMenuListener;
import org.eclipse.jface.action.IMenuManager;
import org.eclipse.jface.action.MenuManager;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Menu;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.models.dirtiable.IEditorFrame;
import com.scapatech.testeditor.widgets.controllers.actions.ControllersTreeAction;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTask;
import com.scapatech.testeditor.widgets.controllers.model.projects.tests.CtmComponentMapping;
import com.scapatech.testeditor.widgets.controllers.model.projects.tests.CtmTestMapping;
import com.scapatech.ui.widgets.Debugger;
import com.scapatech.ui.widgets.iui.UIElementTreeble;
import com.scapatech.ui.widgets.treeble.TreebleColumn;

public class TestTree extends UIElementTreeble
{
	static final String NONE = TestEditorPlugin.getString("GENERIC_TYPE_NONE");
	static final String SELECT = TestEditorPlugin.getString("SELECT_WITH_ELIPSES");
	
	protected static final int PLACEHOLDER_COLUMN = 0;
	protected static final int COMPONENT_COLUMN = 1;
	protected static final int COMPDESC_COLUMN = 2;
	
	IEditorFrame parentEditor;
	
	public TestTree(Composite parent, IEditorFrame editor)
	{
		super(parent, DEFAULT_SWT_STYLE, true, true);
		
		parentEditor = editor;
		
		getTreeViewer().getTree().setHeaderVisible(false);
		
		popupMenuManager = new MenuManager();
		IMenuListener listener = new IMenuListener()
		{
			public void menuAboutToShow(IMenuManager menuManager)
			{
				fillContextMenu(menuManager);
			}
		};
		popupMenuManager.addMenuListener(listener);
		popupMenuManager.setRemoveAllWhenShown(true);
		Menu menu = popupMenuManager.createContextMenu(getTreeViewer().getTree());
		getTreeViewer().getTree().setMenu(menu);
	}
	
	public TreebleColumn[] getColumns()
	{
		return new TreebleColumn []{
				new TreebleColumn(TestEditorPlugin.getString("PLACEHOLDER"), TreebleColumn.EXPAND_USER, true),
		    	new TreebleColumn(TestEditorPlugin.getString("TASK"), TreebleColumn.EXPAND_USER, true),
		    	new TreebleColumn(TestEditorPlugin.getString("DESCRIPTON"), TreebleColumn.EXPAND_AUTO, true)};
	}
	
	public int getColumnType(Object object, int column)
	{
		return column == COMPONENT_COLUMN ? CHOICE : LABEL;
	}
	
	public Object[] getElements(Object inputObject) 
	{
		return element == null ? new Object[0] : new Object[]{element};
	}
	
	public String getColumnText(Object element, int column)
	{
		switch (column)
		{
			case PLACEHOLDER_COLUMN:
				return ((CtmComponentMapping)element).getTreeLabel();
			case COMPONENT_COLUMN:
				return ((CtmComponentMapping)element).getMappedComponentNamesPath() + ((CtmComponentMapping)element).getMappedComponentName();
			case COMPDESC_COLUMN:
				return ((CtmComponentMapping)element).getMappedComponentDescription();
			default:
				return super.getStringValue(element, column);
		}
	}
	
	public Image getColumnImage(Object element, int column)
	{
		switch (column)
		{
			case PLACEHOLDER_COLUMN:
				return ((CtmComponentMapping)element).getMappedComponentImage();
			default:
				return super.getColumnImage(element, column);
		}
	}
	
	public String [] getComboChoices(Object element, int column)
	{
		if (column == COMPONENT_COLUMN && element != null)
		{
			try
			{
				if (((CtmComponentMapping)element).isMapped())
					return new String[]{NONE, getColumnText(element, column), SELECT};
				else
					return new String[]{NONE, SELECT};
			}
			catch (Exception e){e.printStackTrace();}
		}
		
		return super.getComboChoices(element, column);
	}
	
	public Integer getIntegerValue(Object element, int column)
	{
		if (column == COMPONENT_COLUMN)
			return new Integer(((CtmComponentMapping)element).isMapped() ? 1 : 0);
		else
			return new Integer(0);
	}
	
	public void setIntegerValue(Object element, int column, Integer newValue)
	{
		if (column == COMPONENT_COLUMN)
		{
			try
			{
				int index = newValue.intValue();
				boolean changed = false;
				if (index == 0)
				{
					if (changed = ((CtmComponentMapping)element).isMapped())
						((CtmComponentMapping)element).setMappedComponentId(null);
				}
				else if (index == 2 || getComboChoices(element, column).length == 2)
				{
					selectTask();
				}
				
				if (changed)
				{
					((CtmComponentMapping)element).markDirty();
					
					removeFromExpanded(element, false);	// This has the opposite effect when default-is-expanded
					
					configure();
					
					if (parentEditor != null)
						parentEditor.markDirty();
				}
			}
			catch (Exception e)
			{
				e.printStackTrace();
			}
		}
	}

	public void fillContributionManager(IContributionManager manager)
	{
		Object sel = getSelectedObject();
		
		if (sel != null && sel instanceof CtmComponentMapping)
		{
			manager.add(new SelectTaskAction());
			
			if (((CtmComponentMapping)sel).isMapped()) 
				manager.add(new EditTaskAction());
		}
	}
	
	public class SelectTaskAction extends Action
	{
		public SelectTaskAction()
		{
			super(TestEditorPlugin.getString("MAP_TASK_TO_PLACEHOLDER"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_COMPONENT_PLACEHOLDER));
		}
		
		public void run()
		{
			selectTask();
		}
	}

	public class EditTaskAction extends Action
	{
		public EditTaskAction()
		{
			super(TestEditorPlugin.getString("EDIT_MAPPED_TASK"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_EDIT));
		}
		
		public void run()
		{
			editTask();
		}
	}
	
	void selectTask()
	{
		try
		{
			Object selected = getSelectedObject();
			
			if (selected != null)
			{
				SelectionDialog dialog = new SelectionDialog(getShell(), ((CtmComponentMapping)element).getCtmProject(), SelectionTree.TYPE_TASKS, SelectionTree.MODE_OBJECT_ONLY, true);
				
				dialog.open();
				
				if (dialog.getReturnCode() == InputDialog.OK)
				{
					CtmProjectTask task = (CtmProjectTask)dialog.getSelectedElement();
				
					boolean changed = false;
					
					if (task != null)
					{
						MappedComponent mc = new MappedComponent(task.getName(), task.getPresentationName());
						
						if (changed = !((CtmComponentMapping)selected).isMapped() || ((CtmComponentMapping)selected).getMappedComponentId() != mc.mappedComponentId)
							((CtmComponentMapping)selected).setMappedComponentId(((MappedComponent)mc).mappedComponentId);
					}
					else if (changed = ((CtmComponentMapping)selected).isMapped())
						((CtmComponentMapping)selected).setMappedComponentId(null);
						
					if (changed)
					{
						((CtmComponentMapping)selected).markDirty();
						
						removeFromExpanded(selected, false);	// This has the opposite effect when default-is-expanded
						
						configure();
						
						if (parentEditor != null)
							parentEditor.markDirty();
					}
				}
			}
		}
		catch (Exception e)
		{
			Debugger.showErrorDialog(getShell(), TestEditorPlugin.getString("MAP_TASK_TO_PLACEHOLDER"), TestEditorPlugin.getString("TASK_MAPPING_FAILED"), e);
		}
	}
	
	void editTask()
	{
		try
		{
			Object selected = getSelectedObject();
			
			if (selected != null && selected instanceof CtmComponentMapping)
			{
				CtmComponentMapping mapping = (CtmComponentMapping)selected;
				
				if (mapping.isMapped())
				{
					String path = (mapping.getMappedComponentIdsPath() + mapping.getMappedComponentId()).replaceAll("\\\\", ControllersTree.ITEM_LEVEL_SEPARATOR);

					ControllersTreeAction.getControllersTree().setSelected(((CtmTestMapping)element).getCtmProject().getTasksFolder(), new String[]{path}, false, true);
				}
				else
					MessageDialog.openInformation(getShell(), TestEditorPlugin.getString("EDIT_MAPPED_TASK"), TestEditorPlugin.getString("NO_TASK_MAPPED", mapping.getPresentationName()));
			}
		}
		catch (Exception e)
		{
			Debugger.showErrorDialog(getShell(), TestEditorPlugin.getString("EDIT_MAPPED_TASK"), TestEditorPlugin.getString("TASK_EDITOR_SWITCH_FAILED"), e);
		}
	}
	
	class MappedComponent
	{
		public String mappedComponentId;
		public String mappedComponentName;
		
		public MappedComponent(String id, String name)
		{
			mappedComponentId = id;
			mappedComponentName = name;
		}
		
		public String toString()
		{
			return mappedComponentName;
		}
	}
}
