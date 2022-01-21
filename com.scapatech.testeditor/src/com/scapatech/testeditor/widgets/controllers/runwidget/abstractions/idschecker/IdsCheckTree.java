package com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker;

import java.util.ArrayList;

import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.action.IMenuListener;
import org.eclipse.jface.action.IMenuManager;
import org.eclipse.jface.action.MenuManager;
import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.events.TreeEvent;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Menu;
import org.eclipse.swt.widgets.TreeItem;

import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IRunQueryTreeble;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IShowJSON;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IShowSQL;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.ShowSQLAction;
import com.scapatech.ui.widgets.iui.UIElementTreeble;
import com.scapatech.ui.widgets.treeble.TreebleColumn;

public abstract class IdsCheckTree extends UIElementTreeble implements IRunQueryTreeble, SelectionListener, IShowSQL, IShowJSON
{
	public static String CHECKED_NODES = "CheckedNodes";
	
	protected RunWidget parentRunWidget;
	
	protected StppdbResultSet resultSet;
	
	String [] checkedNodesFromSettings;
	
	boolean refreshed = false;
	
	public IdsCheckTree(Composite parent, RunWidget runWidget, boolean expandedIsDefault, boolean modelPathsAreUnique)
	{
		super(parent, SWT.CHECK | SWT.FULL_SELECTION, false, expandedIsDefault);
		
		this.parentRunWidget = runWidget;
		
		getTreeViewer().getTree().setHeaderVisible(false);
		getTreeViewer().getTree().setLinesVisible(false);
		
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
		
		getTreeViewer().getTree().addSelectionListener(this);
	}
	
	public abstract String getQueryName();
	
	public abstract IdsCheckTreeElement createModel() throws SCException;
	
	public boolean isRefreshed()
	{
		return refreshed;
	}
	
	public void markRefreshed(boolean refreshed)
	{
		this.refreshed = refreshed;
	}
	
	protected String getResultSetStructureString() throws SCException
	{
		return null;
	}
	
	public void scapaJapiRefresh(boolean force) throws ScapaJapiException
	{
		CtmRun run = parentRunWidget.getRun();
		
		//getTreeViewer().getTree().setBackground(parentRunWidget.getRunningTest() == null ? TestEditorPlugin.SCAPA_DISABLED_BACKGROUND : TestEditorPlugin.SCAPA_ENABLED_BACKGROUND);
		
		if (run == null)
			setUIElement(null);
		else
		{
			String structureString = null;
			
			StppdbResultSet tmp = run.stppdbQuery(null, getSQL());
			
			try
			{
				if (resultSet != null && !force)
					structureString = getResultSetStructureString();
	
				resultSet = tmp;
	
				boolean structureChanged = force || structureString == null || !structureString.equals(getResultSetStructureString());
				
				// Its only really structure changes we're interested in. There shouldn't be any values that change over time.
				
				if (structureChanged)
					setUIElement(createModel(), run.getUniqueSettingsId());
				//else
				//	refreshVisibleItems();
			}
			catch (SCException e)
			{
				throw new ScapaJapiException(SCProtocol.INTERNAL_ERR, "Unexpected error accessing " + resultSet.getClass().getSimpleName(), e);
			}
		}
		
		refreshed = true;
	}
	
	public void fillContributionManager(IContributionManager manager)
	{
		manager.add(new ShowSQLAction(getShell(), this));
	}

	public void setRun(CtmRun run)
	{
		setUniqueSettingsId(run.getUniqueSettingsId());
		settings = null;
		getSettings().open();
	}
	
	protected CtmRun getCtmRun()
	{
		return parentRunWidget.getRun();
	}
	
	protected String getRunGuid()
	{
		CtmRun run = getCtmRun();
		return run==null ? "<RUN_GUID>" : run.getRunId();
	}
	
	public String getSQLName()
	{
		return getClass().getSimpleName() + " SQL Query";
	}

	public abstract String getSQL(); 

	public String getJSONName()
	{
		return getClass().getSimpleName() + " JSON Resultset";
	}

	public String getJSON()
	{
		return "";
	}
	
	public TreebleColumn[] getColumns()
	{
		return new TreebleColumn[]{new TreebleColumn(getQueryName(), TreebleColumn.EXPAND_AUTO, true)};
	}
	
	public Image getColumnImage(Object element, int column)
	{
		if (column == 0 && element instanceof IdsCheckTreeElement)
			return ((IdsCheckTreeElement)element).getImage();
		else
			return super.getColumnImage(element, column);
	}

	public String getStringValue(Object element, int column)
	{
		if (resultSet != null)
			try
			{
				return ((IdsCheckTreeElement)element).present(column);
			}
			catch (Throwable t)
			{
				t.printStackTrace();
			}

		return super.getStringValue(element, column);
	}
	
	protected final void displayTreeCheckedState(TreeItem [] items)
	{
		for (int i=0; i<items.length; i++)
		{
			Object data = items[i].getData();
			
			if (data != null && data instanceof IdsCheckTreeElement)
			{
				items[i].setChecked(((IdsCheckTreeElement)data).isChecked());
				items[i].setGrayed(!((IdsCheckTreeElement)data).isTargetIdType());
			}
			
			displayTreeCheckedState(items[i].getItems());
		}
	}
	
	public void applySettings(boolean setSelection)
	{
		if (element != null && element instanceof IdsCheckTreeElement)
			
			if (checkedNodesFromSettings != null)
			{
				((IdsCheckTreeElement)element).checkAll(false);
				
				for (int i=0; i<checkedNodesFromSettings.length; i++)
				{
					IdsCheckTreeElement tmpElement = ((IdsCheckTreeElement)element).getModelElement(checkedNodesFromSettings[i]);
					
					if (tmpElement != null)
						tmpElement.setChecked(true);
				}
				
				checkedNodesFromSettings = null;
			}

		super.applySettings(setSelection);
		
		displayTreeCheckedState(getTreeViewer().getTree().getItems());
	}
	
	public void setCheckedPaths(String [] checkedPaths)
	{
		checkedNodesFromSettings = checkedPaths;
	}

	public void widgetSelected(SelectionEvent e)
	{
		if (e.detail == SWT.CHECK)
		{
			try
			{
				TreeItem item = (TreeItem)e.item;
				
				IdsCheckTreeElement element = (IdsCheckTreeElement)item.getData();
				
				element.setChecked(item.getChecked());
			}
			catch(Throwable t)
			{
				t.printStackTrace();
			}
			
			getSettings().save();
		}
	}
	
	public void widgetDefaultSelected(SelectionEvent e)
	{
		widgetSelected(e);
	}
	
	public void treeExpanded(TreeEvent event)
	{
		displayTreeCheckedState(((TreeItem)event.item).getItems());
		
		super.treeExpanded(event);
	}

	public void putDialogSettings(IDialogSettings dialogSettings)
	{
		super.putDialogSettings(dialogSettings);
		
		IDialogSettings [] sections = dialogSettings.getSections();
		
		for (int i=0; i<sections.length && checkedNodesFromSettings == null; i++)
			checkedNodesFromSettings = sections[i].getArray(CHECKED_NODES);
	}
	
	public void getDialogSettings(IDialogSettings dialogSettings)
	{
		super.getDialogSettings(dialogSettings);
		
		IDialogSettings [] sections = dialogSettings.getSections();
		for (int i=0; i<sections.length; i++)
		{
			ArrayList<String> checkedNodeIds = new ArrayList<String>();
			((IdsCheckTreeElement)element).getCheckedModelElementIds(checkedNodeIds);
			sections[i].put(CHECKED_NODES, checkedNodeIds.toArray(new String[checkedNodeIds.size()]));
		}
	}	
	
	/*
	public int [] getCheckedIds()
	{
		ArrayList<TreeItem> checked = new ArrayList<TreeItem>();
		
		getCheckedIds(getTreeViewer().getTree().getItems(), checked);
		
		int [] result = new int[checked.size()];
		
		for (int i=0; i<result.length; i++)
			result[i] = ((IdsCheckTreeElement)checked.get(i).getData()).getId();
		
		return result;
	}
	
	
	protected void getCheckedIds(TreeItem [] items, ArrayList<TreeItem> checkedItems)
	{
		for (int i=0; i<items.length; i++)
		{
			if (items[i].getData() instanceof IdsCheckTreeElement && ((IdsCheckTreeElement)items[i].getData()).isTargetIdType() && items[i].getChecked())
				checkedItems.add(items[i]);
			
			getCheckedIds(items[i].getItems(), checkedItems);
		}
	}
	*/
	
	public Image getSelectionImage()
	{
		return ((IdsCheckTreeElement)getSelectedObject()).getImage();
	}
	
	public String getSelectionLabel()
	{
		IdsCheckTreeElement selected = (IdsCheckTreeElement)getSelectedObject(); 
		return selected.getClass().getSimpleName() + " - " + selected.present(0);
	}
	
	public String getSelectionDetail()
	{
		return "";
	}
}
