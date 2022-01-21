package com.scapatech.testeditor.widgets.controllers.runwidget.timerstable;

import java.util.ArrayList;

import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.action.IMenuListener;
import org.eclipse.jface.action.IMenuManager;
import org.eclipse.jface.action.MenuManager;
import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Menu;

import com.scapatech.controller.SCException;
import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetric;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.japi.ScapaJapiControllerSnapshotQuery;
import com.scapatech.japi.ScapaJapiDatabaseQueryResult;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.Reports;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.SystemModel;
import com.scapatech.testeditor.widgets.controllers.runwidget.TimersModel;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IFilters;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IRunQueryTreeble;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IShowJSON;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IShowSQL;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IShowTitles;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeElement;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeMessageModel;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.ShowEmptyTimersAction;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.ShowTableWorkingsAction;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.ShowTitlesAction;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.ThroughputPresentationAction;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.TimingsPresentationAction;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.timers.MetricsTable;
import com.scapatech.ui.widgets.Debugger;
import com.scapatech.ui.widgets.dialogsettings.IDialogSettingsProvider;
import com.scapatech.ui.widgets.iui.UIElementTreeble;
import com.scapatech.ui.widgets.treeble.TreebleColumn;

public class TimersTree extends UIElementTreeble implements IRunQueryTreeble, IShowSQL, IShowJSON, IShowTitles, IDialogSettingsProvider
{
	static ArrayList<String> unsupportedMetrics = new ArrayList<String>();
	static
	{
		//unsupportedMetrics.add(StppdbMetrics.MET_CONCURRENCY_ID);
		//unsupportedMetrics.add(StppdbMetrics.MET_THROUGHPUT_ID);
		unsupportedMetrics.add(StppdbMetrics.MET_STRT_CONC_ID);
		unsupportedMetrics.add(StppdbMetrics.MET_STRT_THRU_ID);
	}

	static final String SHOW_TITLES = "show_titles";
	static final String SHOW_EMPTY_TIMERS = "show_empty_timers";

	RunWidget parentRunWidget;
	
	protected CtmRun run;
	
	boolean showTitles = false;
	boolean showEmptyTimers = true;
	
	TimersModel timersModel;
	
	SystemModel systemModel;

	transient boolean refreshed = false;
	
	public TimersTree(Composite parent, RunWidget runWidget)
	{
		super(parent, DEFAULT_SWT_STYLE, false, true);
		
		this.parentRunWidget = runWidget;
		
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
		ArrayList<TreebleColumn> cols = new ArrayList<TreebleColumn>();
		
		cols.add(new TreebleColumn("Timers", TreebleColumn.EXPAND_AUTO, true));
		
		StppdbMetric[] metrics = getMetrics().metrics;
		
		for (int i=0; i<metrics.length; i++)
		{
			StppdbMetric metric = metrics[i];
			
			String [] aggs = metric.getCheckedAggregationIds();
			
			for (int j=0; j<aggs.length; j++)
				cols.add(new TreebleColumn((getShowTitles() ? metric.name + " " : "") + (aggs[j].equalsIgnoreCase("cnt") ? "" : aggs[j]), TreebleColumn.EXPAND_NONE, true));
		}
		
		return cols.toArray(new TreebleColumn[cols.size()]);
	}
	
	public void updateUI(boolean force)
	{
		getTreeViewer().getTree().setBackground(parentRunWidget != null && parentRunWidget.getRunningTest() == null ? TestEditorPlugin.SCAPA_DISABLED_BACKGROUND : TestEditorPlugin.SCAPA_ENABLED_BACKGROUND);
		
		if (run == null)
		{
			setUIElement(null);
		}
		else
		{
			try
			{
				if (getShowSegments() && getFilters().getFilterSegmentIds().length == 0)
				{
					timersModel = null;
					systemModel = null;
					
					//setUIElement(timersModel = null);
					setUIElement(new IdsCheckTreeMessageModel("No Segments Selected"));
				}
				else
				{
					boolean fullRefresh = false;
					
					StppdbResultSet newResultSet = timingsReport();
					
					String oldStructure = timersModel != null && !force ? getTimingsResultSetStructureString(timersModel.getResultSet()) : null;
					
					if (force || oldStructure == null || !oldStructure.equals(getTimingsResultSetStructureString(newResultSet)))
					{
						timersModel = new TimersModel(run, parentRunWidget, getMetrics(), getFilters(), newResultSet, getShowSegments());
						fullRefresh = true;
					}
					else
						((TimersModel)element).setStppdbResultSet(newResultSet);
					
					/*
					newResultSet = samplesReport();
					
					oldStructure = systemModel != null && !force ? getSamplesResultSetStructureString(systemModel.getResultSet()) : null;
					
					if (force || oldStructure == null || !oldStructure.equals(getSamplesResultSetStructureString(newResultSet)))
					{
						systemModel = new SystemModel(run, parentRunWidget, getFilters(), newResultSet, getShowSegments());
						fullRefresh = true;
					}
					else
						((SystemModel)element).setStppdbResultSet(newResultSet);
					*/
					
					if (fullRefresh)
						scapaJapiRefresh(false);
					else
						refreshVisibleItems();
				}
			}
			catch (Exception e)
			{
				e.printStackTrace();
				Debugger.showErrorDialog(getShell(), getClass().getSimpleName() + " Refresh Failed", "Unexpected " + e.getClass().getSimpleName() + " refreshing Timers Table presentation", e);
			}
		}
		
		markRefreshed(true);
	}
	
	public void scapaJapiRefresh(boolean automatic) throws ScapaJapiException
	{
		setUIElement(getTimersModel());
	}

	public StppdbResultSet timingsReport() throws ScapaJapiException
	{
		StppdbResultSet rs = new StppdbResultSet("");
		
		if (getFilters().getFilterShowTimers() && getFilters().getFilterTimerIds().length > 0)
		{
			ScapaJapiDatabaseQueryResult query = doTimingsReportQuery();
			rs = new StppdbResultSet(query.getFormattedResultSet("scapa"));
			query.destroy();
		}
		
		return rs;
	}
	
	public StppdbResultSet samplesReport() throws ScapaJapiException
	{
		StppdbResultSet rs = new StppdbResultSet("");
		
		if (getFilters().getFilterShowSystem() && getFilters().getFilterMetricIds().length > 0)
		{
			ScapaJapiDatabaseQueryResult query = doSamplesReportQuery();
			rs = new StppdbResultSet(query.getFormattedResultSet("scapa"));
			query.destroy();
		}
		
		return rs;
	}

	private String getTimingsResultSetStructureString(StppdbResultSet resultSet) throws SCException
	{
		StringBuffer structure = new StringBuffer();
		
		int row = 0;
		int rowCount = resultSet.getRowCount();
		
		boolean showSegments = getShowSegments();
		
		while(row < rowCount)
		{
			for (int i=0; i<(showSegments?4:3); i++)
				structure.append(resultSet.getCellAsLongWithDefault(row, i, 0));
			
			row++;
		}
		
		return structure.toString();
	}
	
	private String getSamplesResultSetStructureString(StppdbResultSet resultSet) throws SCException
	{
		StringBuffer structure = new StringBuffer();
		
		int row = 0;
		int rowCount = resultSet.getRowCount();
		
		boolean showSegments = getShowSegments();
		
		while(row < rowCount)
		{
			for (int i=0; i<(showSegments?4:3); i++)
				structure.append(resultSet.getCellAsLongWithDefault(row, i, 0));
			
			row++;
		}
		
		return structure.toString();
	}

	public String getQueryName()
	{
		return "Timers";
	}
	
	public RunWidget getRunWidget()
	{
		return parentRunWidget;
	}
	
	public ScapaJapiDatabaseQueryResult doTimingsReportQuery() throws ScapaJapiException
	{
		return Reports.doReportQuery(run, getMetrics(), getFilters(), showEmptyTimers, false, true);
	}
	
	public String getTimingsApiDesc() throws ScapaJapiException
	{
		return Reports.describeReportQuery(run, getMetrics(), getFilters(), showEmptyTimers, false, true);
	}

	public ScapaJapiDatabaseQueryResult doSamplesReportQuery() throws ScapaJapiException
	{
		return Reports.doReportQuery(run, null, getFilters(), showEmptyTimers, false, false);
	}

	public String getSamplesApiDesc() throws ScapaJapiException
	{
		return Reports.describeReportQuery(run, null, getFilters(), showEmptyTimers, false, false);
	}

	public void fillContributionManager(IContributionManager manager)
	{
		manager.add(new ShowTitlesAction(this));
		manager.add(new ShowEmptyTimersAction(this));

		MenuManager componentMenu = new MenuManager("Response-Time Units", "response_time_units");
		componentMenu.add(new TimingsPresentationAction(parentRunWidget, RunWidget.MILLIS,	"Milliseconds"));
		componentMenu.add(new TimingsPresentationAction(parentRunWidget, RunWidget.SECS, 	"Seconds"));
		componentMenu.add(new TimingsPresentationAction(parentRunWidget, RunWidget.MINS,	"Minutes"));
		componentMenu.add(new TimingsPresentationAction(parentRunWidget, RunWidget.HOURS, 	"Hours"));
		manager.add(componentMenu);
		
		componentMenu = new MenuManager("Throughput Units", "throughput_units");
		componentMenu.add(new ThroughputPresentationAction(parentRunWidget, RunWidget.PERSEC,	"Iterations/Second"));
		componentMenu.add(new ThroughputPresentationAction(parentRunWidget, RunWidget.PERMIN, 	"Iterations/Minute"));
		componentMenu.add(new ThroughputPresentationAction(parentRunWidget, RunWidget.PERHOUR,	"Iterations/Hour"));
		manager.add(componentMenu);
		
		manager.add(new ShowTableWorkingsAction(this));
		//manager.add(new ShowJSONAction(getShell(), this));
	}

	public void setRun(CtmRun run)
	{
		this.run = run;
		
		setUniqueSettingsId(run.getUniqueSettingsId());
		
		getSettings().open();
	}

	public boolean isRefreshed()
	{
		return refreshed;
	}
	
	public void markRefreshed(boolean refreshed)
	{
		this.refreshed = refreshed;
	}
	
	public StppdbMetrics getMetrics()
	{
		StppdbMetrics metrics = new StppdbMetrics();
		metrics.deserialise(parentRunWidget.getMetrics().serialise());
		
		for (int i=0;i<unsupportedMetrics.size(); i++)
			if (metrics.includes(unsupportedMetrics.get(i)))
				metrics.metrics[metrics.getMetricIndex(unsupportedMetrics.get(i))].clear();

		return metrics;
	}

	
	public IFilters getFilters()
	{
		return parentRunWidget.getFilters();
	}
	
	public boolean getShowSegments()
	{
		return getFilters().getFilterBySegments();
	}
	
	public boolean getShowTitles()
	{
		return showTitles;
	}
	
	public void setShowTitles(boolean showTitles)
	{
		this.showTitles = showTitles;
		configure();
		getSettings().save();
	}
	
	public boolean getShowEmptyTimers()
	{
		return showEmptyTimers;
	}
	
	public void setShowEmptyTimers(boolean showEmptyTimers)
	{
		this.showEmptyTimers = showEmptyTimers;
		updateUI(true);
		getSettings().save();
	}
	
	public TimersModel getTimersModel()
	{
		return timersModel;
	}
	
	public SystemModel getSystemModel()
	{
		return systemModel;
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
		IdsCheckTreeElement selected = (IdsCheckTreeElement)getSelectedObject();
		StringBuffer buffy = new StringBuffer();
		
		if (getTimersModel().isTimer(selected))
			for (int i=1; i<getTimersModel().COLUMN_COUNT; i++)
				buffy.append((i==1?"":"\n") + getColumn(i).getText() + ": " + selected.present(i));
		
		return buffy.toString();
	}
	
	
	public Image getColumnHeaderImage(int columnIndex)
	{
		if (columnIndex > 0 && getTimersModel() != null)
			return MetricsTable.getMetricImage(getTimersModel().column2Metric.get(new Integer(columnIndex)).id);

		return super.getColumnHeaderImage(columnIndex);
	}
	
	public String getColumnToolTipText(int columnIndex)
	{
		if (columnIndex == 0)
			return "Timers - Every Component has 3 fundamental Timers; its Initialisation, Main Loop, and Finalisation API sequences. Within those, Components may define their own, custom 'Sub-Sequence-Timers'";
		
		if (columnIndex > 0 && getTimersModel() != null)
		{
			StppdbMetric metric = getTimersModel().column2Metric.get(new Integer(columnIndex));
			return metric.name + " - " + metric.description;//getTimersModel().column2Metric.get(new Integer(columnIndex)).description;
		}

		return super.getColumnToolTipText(columnIndex);
	}
	
	public String getJSONName()
	{
		return getClass().getSimpleName() + " JSON Resultset";
	}
	
	public String getJSON()
	{
		try
		{
			ScapaJapiDatabaseQueryResult query = doTimingsReportQuery();
			String json = query.getFormattedResultSet("json");
			query.destroy();
			return json;
			
		}
		catch (ScapaJapiException e)
		{
			return "";
		}
	}
	
	public String getSQLName()
	{
		return getClass().getSimpleName() + " SQL Query";
	}

	public String getSQL() 
	{
		try
		{
			ScapaJapiDatabaseQueryResult query = doTimingsReportQuery();
			String sql = query.getFormattedResultSet("sql");
			query.destroy();
			return sql;
			
		}
		catch (ScapaJapiException e)
		{
			return "";
		}
	}
	
	public void putDialogSettings(IDialogSettings dialogSettings)
	{
		super.putDialogSettings(dialogSettings);
		
		IDialogSettings [] sections = dialogSettings.getSections();
			
		for (int i=0; i<sections.length; i++)
		{	
			showTitles = sections[i].getBoolean(SHOW_TITLES);
			showEmptyTimers = sections[i].getBoolean(SHOW_EMPTY_TIMERS);
		}
	}
	
	public void getDialogSettings(IDialogSettings dialogSettings)
	{
		super.getDialogSettings(dialogSettings);
		
		IDialogSettings [] sections = dialogSettings.getSections();
		
		for (int i=0; i<sections.length; i++)
		{
			sections[i].put(SHOW_TITLES, showTitles);
			sections[i].put(SHOW_EMPTY_TIMERS, showEmptyTimers);
		}
	}
}
