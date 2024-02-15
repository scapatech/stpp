package com.scapatech.testeditor.widgets.controllers.runwidget.timerstable;

import java.util.ArrayList;

import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.action.MenuManager;
import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.SCException;
import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetric;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.japi.ScapaJapiDatabaseQueryResult;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.Merger;
import com.scapatech.testeditor.widgets.controllers.runwidget.Reports;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.TimersModel;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.FiltersAdapter;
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
import com.scapatech.ui.widgets.dialogsettings.IDialogSettingsProvider;
import com.scapatech.ui.widgets.iui.UIElementTreeble;
import com.scapatech.ui.widgets.treeble.TreebleColumn;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.logger.LogStack;

public class TimersTree extends UIElementTreeble implements IRunQueryTreeble, IShowSQL, IShowJSON, IShowTitles, IDialogSettingsProvider
{
	static ArrayList<String> unsupportedMetrics = new ArrayList<String>();
	static
	{
		unsupportedMetrics.add(StppdbMetrics.MET_STRT_CONC_ID);
		unsupportedMetrics.add(StppdbMetrics.MET_STRT_THRU_ID);
	}

	static final String SHOW_TITLES = "show_titles";
	static final String SHOW_EMPTY_TIMERS = "show_empty_timers";

	RunWidget parentRunWidget;
	
	protected CtmRun run;
	
	boolean showTitles = false;
	boolean showEmptyTimers = true;
	
	int filterCachePeriod = -1;
	String filterCacheMetrics = "";
	String filterCacheTimerIds = "";
	String filterCacheSegmentIds = "";
	String filterCacheAgents = "";
	String filterCacheIterations = "";
	boolean filterCacheShowSegments = false;
	
	TimersModel timersModel;
	
	public TimersTree(Composite parent, RunWidget runWidget)
	{
		super(parent, DEFAULT_SWT_STYLE, false, true);
		
		this.parentRunWidget = runWidget;
		
		enablePopupMenu();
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
	
	public void getDialogSettings(IDialogSettings dialogSettings)
	{
		LogStack logStack = new LogStack(this, "getDialogSettings()");
		
		super.getDialogSettings(dialogSettings);
		
		IDialogSettings [] sections = dialogSettings.getSections();
		
		for (int i=0; i<sections.length; i++)
		{
			sections[i].put(SHOW_TITLES, showTitles);
			sections[i].put(SHOW_EMPTY_TIMERS, showEmptyTimers);
			
			if (run != null && run.isDataComplete())
			{
				if (filterCacheAgents != null)
					sections[i].put(RunWidget.AGENTS, filterCacheAgents);
				
				if (filterCacheIterations != null)
					sections[i].put(RunWidget.ITERATIONS, filterCacheIterations);
				
				try
				{
					if (timersModel != null)
					{
						sections[i].put(RunWidget.TIMERS_DATA, timersModel.getResultSet().getSerialisedResultSet());
						
						sections[i].put(RunWidget.PERIOD_SIZE, filterCachePeriod);
					
						if (filterCacheMetrics != null)
							sections[i].put(RunWidget.TIMERS_METRICS, filterCacheMetrics);
						
						if (filterCacheTimerIds != null)
							sections[i].put(RunWidget.TIMERS_TIMER_IDS, filterCacheTimerIds);
						
						if (filterCacheSegmentIds != null)
							sections[i].put(RunWidget.TIMERS_SEGMENT_IDS, filterCacheSegmentIds);
						
						sections[i].put(RunWidget.TIMERS_SHOW_SEGMENTS, filterCacheShowSegments);
					}
				}
				catch (SCException e)
				{
					TestEditorPlugin.debugger.warning(logStack.methodDesc(), "Unexpected " + e.getClass().getSimpleName() + " persisting Timers data-cache.", e);
				}
			}
		}
	}
	
	public void putDialogSettings(IDialogSettings dialogSettings)
	{
		LogStack logStack = new LogStack(this, "putDialogSettings()");
		
		super.putDialogSettings(dialogSettings);
		
		IDialogSettings [] sections = dialogSettings.getSections();
			
		for (int i=0; i<sections.length; i++)
		{	
			showTitles = sections[i].getBoolean(SHOW_TITLES);
			showEmptyTimers = sections[i].getBoolean(SHOW_EMPTY_TIMERS);
			
			filterCacheIterations = sections[i].get(RunWidget.ITERATIONS);
			filterCacheAgents = sections[i].get(RunWidget.AGENTS);
			
			String data = sections[i].get(RunWidget.TIMERS_DATA);
			if (!Utilities.isBlank(data))
			{
				try
				{
					StppdbResultSet rs = new StppdbResultSet(data);
					
					filterCachePeriod = sections[i].getInt(RunWidget.PERIOD_SIZE);
					filterCacheMetrics = sections[i].get(RunWidget.TIMERS_METRICS);
					filterCacheTimerIds = sections[i].get(RunWidget.TIMERS_TIMER_IDS);
					filterCacheSegmentIds = sections[i].get(RunWidget.TIMERS_SEGMENT_IDS);
					filterCacheShowSegments = sections[i].getBoolean(RunWidget.TIMERS_SHOW_SEGMENTS);
					
					if (!Utilities.isBlank(filterCacheMetrics))
					{
						StppdbMetrics metrics = new StppdbMetrics();
						metrics.deserialise(filterCacheMetrics);
						
						timersModel = new TimersModel(logStack, run, parentRunWidget, metrics, filterCachePeriod, rs, filterCacheShowSegments);
					}
				}
				catch (Exception e)
				{
					TestEditorPlugin.debugger.warning(logStack.methodDesc(), "Unexpected " + e.getClass().getSimpleName() + " creating Timers model from persisted data-cache", e);
				}
			}
		}
	}

	public void updateUI(LogStack logStack, boolean refreshData, boolean automatic) throws ScapaJapiException, SCException
	{
		logStack.startMethod(this, "updateUI(" + (automatic?"auto":"user") + (refreshData?", refresh-data":"") + ")", true);
		
		Color c = parentRunWidget != null && parentRunWidget.getTestController() == null ? TestEditorPlugin.SCAPA_DISABLED_BACKGROUND : TestEditorPlugin.SCAPA_ENABLED_BACKGROUND;
		if (!c.equals(getTreeViewer().getTree().getBackground()))
			getTreeViewer().getTree().setBackground(c);

		if (run == null)
			setUIElement(null);
		else
		{
			boolean showSegments = getFilters().getFilterBySegments();
			int period = getFilters().getFilterSegmentsMode().equalsIgnoreCase(IFilters.PERIODIC_MODE) ? getFilters().getFilterPeriodSize() : 0;
			String iterations = Reports.serialiseFilters(getFilters().getFilterIterations());
			String agents = Reports.serialiseFilters(getFilters().getFilterAgentIds());
			String metrics = getMetrics().serialise();
			String timers = Reports.serialiseFilters(getFilters().getFilterTimerIds());
			String segments = Reports.serialiseFilters(getFilters().getFilterSegmentIds());
			String components = Reports.serialiseFilters(getFilters().getFilterComponentIds());
			String sections = Reports.serialiseFilters(getFilters().getFilterSectionIds(true));
			
			if (sections.length() == 0)
			{
				timersModel = null;
				setUIElement(new IdsCheckTreeMessageModel("No Sections Selected"));
			}
			else if (components.length() == 0)
			{
				timersModel = null;
				setUIElement(new IdsCheckTreeMessageModel("No Components Selected"));
			}
			else if (showSegments && segments.length() == 0)
			{
				timersModel = null;
				setUIElement(new IdsCheckTreeMessageModel("No Segments Selected"));
			}
			else if (timers.length() == 0)
			{
				timersModel = null;
				setUIElement(new IdsCheckTreeMessageModel("No Timers Selected"));
			}
			else
			{
				boolean fullRefresh = false;
				
				if (!refreshData && !automatic && timersModel != null)
					fullRefresh = true;
				else
				{
					StppdbResultSet data = null;
					
					//if (!refreshData && timersModel != null)
					if (timersModel != null)
					{
						if (showSegments == filterCacheShowSegments)
						{
							if (filterCachePeriod >= 0 && filterCachePeriod == period)
							{
								if (filterCacheIterations != null && filterCacheIterations.equals(iterations))
								{
									if (filterCacheAgents != null && filterCacheAgents.equals(agents))
									{
										if (filterCacheMetrics != null && filterCacheMetrics.equals(metrics))
										{
											boolean timersChanged = filterCacheTimerIds == null || !filterCacheTimerIds.equals(timers);
											boolean segmentsChanged = filterCacheSegmentIds == null || !filterCacheSegmentIds.equals(segments);
											
											if (!timersChanged && !segmentsChanged)
											{
												if (!automatic)
													data = new StppdbResultSet(timersModel.getResultSet().getSerialisedResultSet());
											}
											else if (timersChanged && !segmentsChanged)
											{
												data = mergeElements(logStack, true, showSegments, Reports.deserialiseFilters(filterCacheTimerIds), getFilters().getFilterTimerIds());
											}
											else if (segmentsChanged && !timersChanged)
											{
												data = mergeElements(logStack, false, showSegments, Reports.deserialiseFilters(filterCacheSegmentIds), getFilters().getFilterSegmentIds());
											}
										}
									}
								}
							}
						}
					}

					if (data == null)
						data = timingsReport(logStack, null);
					
					if (data.getRowCount() == 0 && showEmptyTimers)
					{
						timersModel = null;
						setUIElement(new IdsCheckTreeMessageModel("No data found for the selected combination of Sections, Components, Segments and Timers"));
					}
					else
					{
						String oldStructure = timersModel != null && automatic ? getTimingsResultSetStructureString(timersModel.getResultSet()) : null;
						
						if (automatic)
							run.helper.refreshScripts(logStack);
						
						if (!automatic || oldStructure == null || !oldStructure.equals(getTimingsResultSetStructureString(data)))
						{
							timersModel = new TimersModel(logStack, run, parentRunWidget, getMetrics(), period, data, showSegments);
							
							fullRefresh = true;
						}
						else
							((TimersModel)element).setStppdbResultSet(data);
					}
				}
				
				if (fullRefresh)
					setUIElement(getTimersModel());
				else
					refreshVisibleItems();
			}
			
			filterCachePeriod = period;
			filterCacheMetrics = metrics;
			filterCacheTimerIds = timers;
			filterCacheAgents = agents;
			filterCacheIterations = iterations;
			filterCacheSegmentIds = segments;
			filterCacheShowSegments = showSegments;
			
			if (!automatic)
				getSettings().save();
		}
		
		logStack.finishMethod();
	}
	
	public void flushDataCache()
	{
		filterCachePeriod = -1;
		filterCacheMetrics = "";
		filterCacheTimerIds = "";
		filterCacheSegmentIds = "";
		filterCacheAgents = "";
		filterCacheIterations = "";
		filterCacheShowSegments = false;
		
		timersModel = null;
		
		getSettings().save();
	}
	
	private StppdbResultSet mergeElements(LogStack logStack, boolean isTimers, boolean showingPeriodsOrSegments, int [] cachedElementIds, int [] elementIds) throws ScapaJapiException, SCException
	{
		StppdbResultSet data = null;
		
		ArrayList<Integer> removedElementIds = Utilities.getExclusiveIntegers(cachedElementIds, elementIds); // Those that are in cachedElementIds but not in elementIds.
		ArrayList<Integer> addedElementIds = Utilities.getExclusiveIntegers(elementIds, cachedElementIds);  // Those that are in elementIds but not in cachedElementIds.
		
		if (removedElementIds.size() > 0 || addedElementIds.size() > 0)
		{
			String elementDesc = isTimers ? "Timers":"Segments";
			
			data = new StppdbResultSet(timersModel.getResultSet().getSerialisedResultSet());
			
			if (removedElementIds.size() > 0)
			{
				int elementIdColumn = showingPeriodsOrSegments ? (isTimers ? 3 : 1) : 2;
				
				data = Merger.removeElements(logStack, data, removedElementIds, elementIdColumn , elementDesc);
			}

			if (addedElementIds.size() > 0)
			{
				StppdbResultSet addedElementsData = timingsReport(logStack, isTimers ? new TimerFilters(addedElementIds) : new SegmentFilters(addedElementIds));
				
				data = Merger.addElements(logStack, data, addedElementsData, elementDesc, showingPeriodsOrSegments);
			}
		}

		return data;
	}

	public StppdbResultSet timingsReport(LogStack logStack, IFilters filters) throws ScapaJapiException
	{
		StppdbResultSet rs = new StppdbResultSet("");
		
		if (filters == null)
			filters = getFilters();
		
		if (filters.getFilterShowTimers() && (filters.getFilterTimerIds() == null || filters.getFilterTimerIds().length > 0))
		{
			ScapaJapiException exc = null;
			ScapaJapiDatabaseQueryResult query = null;

			try
			{
				query = doTimingsReportQuery(logStack, filters);
				rs = new StppdbResultSet(query.getFormattedResultSet("scapa"));
			}
			catch (ScapaJapiException e)
			{
				exc = e;
			}
			
			CtmRun.destroyQueryResult(logStack.methodDesc(), query);
			
			if (exc != null)
				throw exc;
		}
		
		return rs;
	}
	
	public StppdbResultSet samplesReport(LogStack logStack) throws ScapaJapiException
	{
		StppdbResultSet rs = new StppdbResultSet("");
		
		if (getFilters().getFilterShowSystem() && getFilters().getFilterMetricIds().length > 0)
		{
			ScapaJapiException exc = null;
			ScapaJapiDatabaseQueryResult query = null;

			try
			{
				query = doSamplesReportQuery(logStack);
				rs = new StppdbResultSet(query.getFormattedResultSet("scapa"));
			}
			catch (ScapaJapiException e)
			{
				exc = e;
			}
			
			CtmRun.destroyQueryResult(logStack.methodDesc(), query);
			
			if (exc != null)
				throw exc;
		}
		
		return rs;
	}

	private String getTimingsResultSetStructureString(StppdbResultSet resultSet) throws SCException
	{
		StringBuffer structure = new StringBuffer();
		
		int row = 0;
		int rowCount = resultSet.getRowCount();
		
		boolean showSegments = getFilters().getFilterBySegments();
		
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
	
	public ScapaJapiDatabaseQueryResult doTimingsReportQuery(LogStack logStack, IFilters filters) throws ScapaJapiException
	{
		return Reports.doReportQuery(logStack, run, getMetrics(), filters == null ? getFilters() : filters, showEmptyTimers, false, true);
	}
	
	public String getTimingsApiDesc() throws ScapaJapiException
	{
		return Reports.describeReportQuery(run, getMetrics(), getFilters(), showEmptyTimers, false, true);
	}

	public ScapaJapiDatabaseQueryResult doSamplesReportQuery(LogStack logStack) throws ScapaJapiException
	{
		return Reports.doReportQuery(logStack, run, null, getFilters(), showEmptyTimers, false, false);
	}

	public String getSamplesApiDesc() throws ScapaJapiException
	{
		return Reports.describeReportQuery(run, null, getFilters(), showEmptyTimers, false, false);
	}

	public void fillContributionManager(IContributionManager manager)
	{
		manager.add(new ShowTitlesAction("Show Column Titles", this));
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

	public StppdbMetrics getMetrics()
	{
		StppdbMetrics metrics = new StppdbMetrics();
		metrics.deserialise(parentRunWidget.getMetrics(MetricsTable.TABLE_MODE).serialise());
		
		for (int i=0;i<unsupportedMetrics.size(); i++)
			if (metrics.includes(unsupportedMetrics.get(i)))
				metrics.metrics[metrics.getMetricIndex(unsupportedMetrics.get(i))].clear();

		return metrics;
	}

	
	public IFilters getFilters()
	{
		return parentRunWidget.getFilters();
	}
	
	public boolean getShowTitles()
	{
		return showTitles;
	}
	
	public void setShowTitles(LogStack logStack, boolean showTitles)
	{
		this.showTitles = showTitles;
		configure();
		getSettings().save();
	}
	
	public boolean getShowEmptyTimers()
	{
		return showEmptyTimers;
	}
	
	public void setShowEmptyTimers(LogStack logStack, boolean showEmptyTimers) throws ScapaJapiException, SCException
	{
		this.showEmptyTimers = showEmptyTimers;
		updateUI(logStack, true, false);
		getSettings().save();
	}
	
	public TimersModel getTimersModel()
	{
		return timersModel;
	}
	
	public void setTimersModel(TimersModel timersModel)
	{
		this.timersModel = timersModel;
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
			return ((IdsCheckTreeElement)element).present(getStringValueLogStack, column);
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
	
	public String getSelectionLabel(LogStack logStack)
	{
		IdsCheckTreeElement selected = (IdsCheckTreeElement)getSelectedObject(); 
		return selected.getClass().getSimpleName() + " - " + selected.present(logStack, 0);
	}
	
	public String getSelectionDetail(LogStack logStack)
	{
		IdsCheckTreeElement selected = (IdsCheckTreeElement)getSelectedObject();
		StringBuffer buffy = new StringBuffer();
		
		if (getTimersModel().isTimer(selected))
			for (int i=1; i<getTimersModel().COLUMN_COUNT; i++)
				buffy.append((i==1?"":"\n") + getColumn(i).getText() + ": " + selected.present(logStack, i));
		
		return buffy.toString();
	}
	
	public Image getColumnHeaderImage(int columnIndex)
	{
		if (columnIndex > 0)
		{
			TimersModel tm = getTimersModel();
			
			if (tm != null)
			{
				StppdbMetric metric = tm.column2Metric.get(new Integer(columnIndex));
				
				if (metric != null)
					return MetricsTable.getMetricImage(metric.id);
				else
					System.out.println(getClass().getSimpleName() + ".getColumnHeaderImage(" + columnIndex + ") - column2Metric(col:" + columnIndex + ") is NULL");
			}
		}

		return super.getColumnHeaderImage(columnIndex);
	}
	
	public String getColumnToolTipText(int columnIndex)
	{
		if (columnIndex == 0)
			return "Timers - Every Component has 3 fundamental Timers; its Initialisation, Main Loop, and Finalisation API sequences. Within those, Components may define their own, custom 'Sub-Sequence-Timers'";
		
		if (columnIndex > 0 && getTimersModel() != null)
		{
			TimersModel tm = getTimersModel();

			if (tm != null)
			{
				StppdbMetric metric = tm.column2Metric.get(new Integer(columnIndex));
				
				if (metric != null)
					return metric.name + " - " + metric.description;
				else
					System.out.println(getClass().getSimpleName() + ".getColumnToolTipText(" + columnIndex + ") - column2Metric(col:" + columnIndex + ") is NULL");
			}
		}

		return super.getColumnToolTipText(columnIndex);
	}
	
	public String getJSONName()
	{
		return getClass().getSimpleName() + " JSON Resultset";
	}
	
	public String getJSON(LogStack logStack)
	{
		logStack.startMethod(this, "getJSON()");
		
		String json = "";
		ScapaJapiDatabaseQueryResult query = null;
		
		try
		{
			query = doTimingsReportQuery(logStack, null);
			json = query.getFormattedResultSet("json");
		}
		catch (ScapaJapiException e){}
		
		CtmRun.destroyQueryResult(logStack.methodDesc(), query);
		
		logStack.finishMethod();
		
		return json;
	}
	
	public String getSQLName()
	{
		return getClass().getSimpleName() + " SQL Query";
	}

	public String getSQL(LogStack logStack) 
	{
		logStack.startMethod(this, "getSQL()");

		String sql = "";
		ScapaJapiDatabaseQueryResult query = null;
		
		try
		{
			query = doTimingsReportQuery(logStack, null);
			sql = query.getFormattedResultSet("sql");
		}
		catch (ScapaJapiException e){}
		
		CtmRun.destroyQueryResult(logStack.methodDesc(), query);
		
		logStack.finishMethod();
		
		return sql;
	}
	
	class TimerFilters extends FiltersAdapter
	{
		int [] timerIds;
		
		public TimerFilters(ArrayList<Integer> timers)
		{
			super(getFilters());

			this.timerIds = new int[timers.size()];
			
			for (int i=0; i<timerIds.length; i++)
				timerIds[i] = timers.get(i).intValue();
		}
		
		public int [] getFilterTimerIds()
		{
			return timerIds;
		}
	}

	class SegmentFilters extends FiltersAdapter
	{
		int [] segmentIds;
		
		public SegmentFilters(ArrayList<Integer> segments)
		{
			super(getFilters());

			this.segmentIds = new int[segments.size()];
			
			for (int i=0; i<segmentIds.length; i++)
				segmentIds[i] = segments.get(i).intValue();
		}
		
		public int [] getFilterSegmentIds()
		{
			return segmentIds;
		}
	}
}
