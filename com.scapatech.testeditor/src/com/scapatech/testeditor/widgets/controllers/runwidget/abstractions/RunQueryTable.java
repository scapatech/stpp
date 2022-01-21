package com.scapatech.testeditor.widgets.controllers.runwidget.abstractions;

import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.action.IMenuListener;
import org.eclipse.jface.action.IMenuManager;
import org.eclipse.jface.action.MenuManager;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Menu;

import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.japi.ScapaJapiControllerSnapshotQuery;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.ShowSQLAction;
import com.scapatech.ui.widgets.treeble.TableAdapter;
import com.scapatech.ui.widgets.treeble.TreebleColumn;

public abstract class RunQueryTable extends TableAdapter implements IRunQueryTreeble, IShowSQL
{
	protected StppdbResultSet resultSet;
	protected boolean refreshed = false;
	protected CtmRun run;
	
	Object [] cachedElements;
	
	protected int rowCount;
	
	public RunQueryTable(Composite parent) 
	{
		super(parent);
		
		//getTableViewer().getTable().setBackground(getShell().getDisplay().getSystemColor(TestEditorPlugin.SCAPA_DISABLED_BACKGROUND));
		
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
		Menu menu = popupMenuManager.createContextMenu(getTableViewer().getTable());
		getTableViewer().getTable().setMenu(menu);
	}
	
	public void setRun(CtmRun run)
	{
		this.run = run;
	}
	
	public void setFilters(IFilters filters)
	{
		// Do nothing
	}
	public abstract String getSQL();
	
	public String getSQLName()
	{
		return getQueryName() + " SQL Query";
	}
	
	public String getJSON()
	{
		return "";
	}
	
	public String getJSONName()
	{
		return getQueryName() + " JSON Resultset";
	}

	public abstract String getQueryName();
	
	public void scapaJapiRefresh() throws ScapaJapiException
	{
		resultSet = run == null ? new StppdbResultSet("") : run.stppdbQuery(null, getSQL());
		
		cachedElements = null;
		
		configure();
		
		refreshed = true;
	}
	
	public boolean isRefreshed()
	{
		return refreshed;
	}
	
	public void markRefreshed(boolean refreshed)
	{
		this.refreshed = refreshed;
	}
	
	protected CtmRun getCtmRun()
	{
		return run;
	}
	
	protected String getRunGuid()
	{
		return run==null ? "<RUN_GUID>" : run.getRunId();
	}
	
	public TreebleColumn[] getColumns()
	{
		TreebleColumn [] columns = new TreebleColumn[0];
		
		if (resultSet != null)
			try
			{
				columns = new TreebleColumn[resultSet.getColumnCount()];
				
				for (int i=0; i<columns.length; i++)
					columns[i] = new TreebleColumn(resultSet.getColumnName(i), TreebleColumn.EXPAND_AUTO, true);
			}
			catch (Throwable t){}
		
		return columns;			
	}
	
	public Object[] getElements(Object inputObject) 
	{
		if (cachedElements == null)
		{
			cachedElements = new Integer[0];
	
			if (resultSet != null)
				try
				{
					cachedElements = new Integer[resultSet.getRowCount()];
					
					for (int i=0; i<cachedElements.length; i++)
						cachedElements[i] = new Integer(i);
				}
				catch (Throwable t)
				{
					t.printStackTrace();
				}
			
			rowCount = cachedElements.length;
		}

		return cachedElements;
	}
	
	public String getStringValue(Object element, int column)
	{
		if (resultSet != null)
			try
			{
				return resultSet.getCellAsStringWithDefault(((Integer)element).intValue(), column, "");
			}
			catch (Throwable t)
			{
				System.err.println(t.getClass().getSimpleName() + " - " + t.getMessage());
			}
		
		return super.getStringValue(element, column);
	}
	
	public void fillContributionManager(IContributionManager manager)
	{
		manager.add(new ShowSQLAction(getShell(), this));
	}
	
	public Image getSelectionImage()
	{
		return getColumnImage(getSelectedObject(), 0);
	}

	public String getSelectionLabel()
	{
		return getStringValue(getSelectedObject(), 0);
	}

	public String getSelectionDetail()
	{
		return getSelectedObject().getClass().getSimpleName();
	}
}
