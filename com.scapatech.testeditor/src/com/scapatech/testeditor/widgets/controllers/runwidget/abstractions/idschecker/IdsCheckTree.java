package com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker;

import java.util.ArrayList;

import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.events.TreeEvent;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;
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
import com.scapatech.utils.Utilities;
import com.scapatech.utils.logger.LogStack;

public abstract class IdsCheckTree extends UIElementTreeble implements IRunQueryTreeble, SelectionListener, IShowSQL, IShowJSON
{
	public static final String CHECKED_NODES 	= "CheckedNodes";
	public static final String DATA				= "Data";
	
	protected RunWidget parentRunWidget;
	
	protected StppdbResultSet resultSet;
	
	String [] checkedNodesFromSettings;
	
	public IdsCheckTree(Composite parent, RunWidget runWidget, boolean expandedIsDefault, boolean modelPathsAreUnique)
	{
		super(parent, SWT.CHECK | SWT.FULL_SELECTION, false, expandedIsDefault);
		
		this.parentRunWidget = runWidget;
		
		getTreeViewer().getTree().setHeaderVisible(false);
		getTreeViewer().getTree().setLinesVisible(false);
		
		enablePopupMenu();
		
		getTreeViewer().getTree().addSelectionListener(this);
	}
	
	public abstract String getQueryName();
	
	public abstract IdsCheckTreeElement createModel(LogStack logStack) throws SCException;
	
	protected String getResultSetStructureString() throws SCException
	{
		return null;
	}
	
	public void updateUI(LogStack logStack, boolean refreshData, boolean automatic) throws ScapaJapiException, SCException
	{
		logStack.startMethod(this, "updateUI(" + (automatic?"auto":"user") + (refreshData?", refresh-data":"") + ")");
		
		CtmRun run = parentRunWidget.getRun();
		
		if (run == null)
			setUIElement(null);
		else
		{
			String structureString = null;
			
			StppdbResultSet tmp = automatic || resultSet == null ? run.stppdbQuery(logStack, null, getSQL(logStack), getSQLName()) : resultSet;
			
			try
			{
				if (resultSet != null && automatic)
					structureString = getResultSetStructureString();
	
				resultSet = tmp;
	
				boolean structureChanged = structureString == null || !structureString.equals(getResultSetStructureString());
				
				// Its only really structure changes we're interested in. There shouldn't be any values that change over time.
				if (structureChanged)
					setUIElement(createModel(logStack), run.getUniqueSettingsId());
			}
			catch (SCException e)
			{
				throw new ScapaJapiException(SCProtocol.INTERNAL_ERR, "Unexpected error accessing " + resultSet.getClass().getSimpleName(), e);
			}
			
			if (!automatic)
				getSettings().save();
		}

		logStack.finishMethod();
	}
	
	public void flushDataCache()
	{
		resultSet = null;
		
		getSettings().save();
	}
	
	public void refreshResultSet(LogStack logStack) throws ScapaJapiException
	{
		CtmRun run = parentRunWidget.getRun();

		resultSet = run == null ? null : run.stppdbQuery(logStack, null, getSQL(logStack), getSQLName());
		
		getSettings().save();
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

	public abstract String getSQL(LogStack logStack); 

	public String getJSONName()
	{
		return getClass().getSimpleName() + " JSON Resultset";
	}

	public String getJSON(LogStack logStack)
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
				return ((IdsCheckTreeElement)element).present(getStringValueLogStack, column);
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
			
			if (items[i].getItemCount() > 0)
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
					IdsCheckTreeElement tmpElement = ((IdsCheckTreeElement)element).getModelElement(new LogStack(this, "applySettings()"), checkedNodesFromSettings[i]);
					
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
		LogStack logStack = new LogStack(this, "getDialogSettings()");
		
		super.putDialogSettings(dialogSettings);
		
		IDialogSettings [] sections = dialogSettings.getSections();

		try
		{
			for (int i=0; i<sections.length && checkedNodesFromSettings == null; i++)
			{
				checkedNodesFromSettings = sections[i].getArray(CHECKED_NODES);

				String data = sections[i].get(DATA);
				if (!Utilities.isBlank(data))
					resultSet = new StppdbResultSet(data);
			}
		}
		catch (Exception e)
		{
			TestEditorPlugin.debugger.warning(logStack.methodDesc(), "Unexepected " + e.getClass().getSimpleName() + " creating " + getQueryName() + " model from persisted data-cache", e);
		}
	}

	public void getDialogSettings(IDialogSettings dialogSettings)
	{
		LogStack logStack = new LogStack(this, "getDialogSettings()");
		
		super.getDialogSettings(dialogSettings);
		
		CtmRun run = getCtmRun();
		
		IDialogSettings [] sections = dialogSettings.getSections();
		
		try
		{
			for (int i=0; i<sections.length; i++)
			{
				ArrayList<String> checkedNodeIds = new ArrayList<String>();
				((IdsCheckTreeElement)element).getCheckedModelElementIds(getDialogSettingsLogStack, checkedNodeIds);
				sections[i].put(CHECKED_NODES, checkedNodeIds.toArray(new String[checkedNodeIds.size()]));
				
				if (resultSet != null && run != null && run.isDataComplete())
					sections[i].put(DATA, resultSet.getSerialisedResultSet());
			}
		}
		catch (SCException e)
		{
			TestEditorPlugin.debugger.warning(logStack.methodDesc(), "Unexpected " + e.getClass().getSimpleName() + " persisting " + getQueryName() + " data-cache.", e);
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
	
	public String getSelectionLabel(LogStack logStack)
	{
		IdsCheckTreeElement selected = (IdsCheckTreeElement)getSelectedObject(); 
		return selected.getClass().getSimpleName() + " - " + selected.present(logStack, 0);
	}
	
	public String getSelectionDetail(LogStack logStack)
	{
		return "";
	}
}
