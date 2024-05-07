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
import com.scapatech.testeditor.TestEditorImageManager;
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
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.system.AggregationsTable;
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
	String filterCacheSystemMetricIds = "";
	String filterCacheSegmentIds = "";
	String filterCacheSegmentStartTimes = "";
	String filterCacheSegmentFinishTimes = "";
	String filterCacheAgents = "";
	String filterCacheIterations = "";
	boolean filterCacheShowSegments = false;
	boolean filterCacheShowTimers = false;
	boolean filterCacheShowSystem = false;
	
	TimersModel timersModel = null;

	int systemMetricCol = -1;
	int timestampCol = -1;
	int durationCol = -1;
	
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
		
		if (timersModel != null && timersModel.getPeriod() == 0)
		{
			cols.add(new TreebleColumn("Start", TreebleColumn.EXPAND_NONE, true));
			timestampCol = 1;
			
			cols.add(new TreebleColumn("Duration", TreebleColumn.EXPAND_NONE, true));
			durationCol = 2;
		}

		if (getFilters().getFilterShowTimers() && getFilters().getFilterTimerIds().length > 0)
		{
			StppdbMetric[] metrics = getMetrics().metrics;
			
			for (int i=0; i<metrics.length; i++)
			{
				StppdbMetric metric = metrics[i];
				
				String [] aggs = metric.getCheckedAggregationIds();
				
				for (int j=0; j<aggs.length; j++)
					cols.add(new TreebleColumn((getShowTitles() ? metric.name + " " : "") + (aggs[j].equalsIgnoreCase("cnt") ? "" : aggs[j]), TreebleColumn.EXPAND_NONE, true));
			}
		}
		
		if (getFilters().getFilterShowSystem() && getFilters().getFilterMetricIds().length > 0)
		{
			cols.add(new TreebleColumn(getShowTitles() ? "SystemMetricValue" : "", TreebleColumn.EXPAND_NONE, true));
			systemMetricCol = cols.size() - 1;
		}
		else
			systemMetricCol = -1;
		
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
						{
							sections[i].put(RunWidget.TIMERS_SEGMENT_IDS, filterCacheSegmentIds);
							
							if (filterCacheSegmentStartTimes != null)
								sections[i].put(RunWidget.TIMERS_SEGMENT_STARTTIMES, filterCacheSegmentStartTimes);
								
							if (filterCacheSegmentFinishTimes != null)
								sections[i].put(RunWidget.TIMERS_SEGMENT_FINISHTIMES, filterCacheSegmentFinishTimes);
						}

						sections[i].put(RunWidget.TIMERS_SHOW_SEGMENTS, filterCacheShowSegments);
						
						sections[i].put(RunWidget.TIMERS_SHOW_TIMERS, filterCacheShowTimers);
						
						sections[i].put(RunWidget.TIMERS_SHOW_SYSTEM, filterCacheShowSystem);
						
						if (timersModel.getSystemResultSet() != null)
						{
							sections[i].put(RunWidget.SYSTEM_DATA, timersModel.getSystemResultSet().getSerialisedResultSet());

							if (filterCacheSystemMetricIds != null)
								sections[i].put(RunWidget.SYSTEM_METRIC_IDS, filterCacheSystemMetricIds);
						}
					}
				}
				catch (SCException e)
				{
					TestEditorPlugin.debugger.warning(logStack.methodDesc(), "Unexpected " + e.getClass().getSimpleName() + " persisting " + getClass().getSimpleName() + " data-cache.", e);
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
			
			String timersData = sections[i].get(RunWidget.TIMERS_DATA);
			String systemData = sections[i].get(RunWidget.SYSTEM_DATA);
			
			if (!Utilities.isBlank(timersData))
			{
				try
				{
					StppdbResultSet rs = new StppdbResultSet(timersData);
					
					filterCachePeriod = sections[i].getInt(RunWidget.PERIOD_SIZE);
					filterCacheMetrics = sections[i].get(RunWidget.TIMERS_METRICS);
					filterCacheTimerIds = sections[i].get(RunWidget.TIMERS_TIMER_IDS);
					
					filterCacheSegmentIds = sections[i].get(RunWidget.TIMERS_SEGMENT_IDS);
					filterCacheShowSegments = sections[i].getBoolean(RunWidget.TIMERS_SHOW_SEGMENTS);
					filterCacheShowTimers = sections[i].getBoolean(RunWidget.TIMERS_SHOW_TIMERS);
					filterCacheShowSystem = sections[i].getBoolean(RunWidget.TIMERS_SHOW_SYSTEM);
					
					filterCacheSegmentStartTimes = sections[i].get(RunWidget.TIMERS_SEGMENT_STARTTIMES);
					filterCacheSegmentFinishTimes = sections[i].get(RunWidget.TIMERS_SEGMENT_FINISHTIMES);
					
					if (!Utilities.isBlank(filterCacheMetrics))
					{
						StppdbMetrics metrics = new StppdbMetrics();
						metrics.deserialise(filterCacheMetrics);
						
						timersModel = new TimersModel(logStack, run, parentRunWidget, metrics, filterCachePeriod, rs);
						
						if (!Utilities.isBlank(systemData))
						{
							rs = new StppdbResultSet(systemData);
							
							timersModel.setSystemResultSet(logStack, rs);
							timersModel.openSystemData(logStack);
							
							filterCacheSystemMetricIds = sections[i].get(RunWidget.SYSTEM_METRIC_IDS);
						}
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
		else if (!refreshData && !automatic && timersModel != null)
			setUIElement(timersModel);	// If refreshData is false then this is an explicit request to fully refresh just the presentation, i.e. to recreate the tree from the current model. 
		else
		{
			boolean showSegments = getFilters().getFilterBySegments();
			boolean showTimers = getFilters().getFilterShowTimers();
			boolean showSystem = getFilters().getFilterShowSystem();
			int period = getFilters().getFilterSegmentsMode().equalsIgnoreCase(IFilters.PERIODIC_MODE) ? getFilters().getFilterPeriodSize() : 0;
			String iterations = Reports.serialiseFilters(getFilters().getFilterIterations());
			String agents = Reports.serialiseFilters(getFilters().getFilterAgentIds());
			String metrics = getMetrics().serialise();
			String timers = Reports.serialiseFilters(getFilters().getFilterTimerIds());
			String systemMetrics = Reports.serialiseFilters(getFilters().getFilterMetricIds());
			
			int [] iSegmentIds = getFilters().getFilterSegmentIds();
			int [] iSegmentStartTimes = new int[iSegmentIds.length];
			int [] iSegmentFinishTimes = new int[iSegmentIds.length];
			for (int i=0; i<iSegmentIds.length; i++)
			{
				iSegmentStartTimes[i] = run.helper.getSegmentStartTime(logStack, iSegmentIds[i]);
				iSegmentFinishTimes[i] = run.helper.getSegmentFinishTime(logStack, iSegmentIds[i]);
			}
			String segments = Reports.serialiseFilters(iSegmentIds);
			String segmentStartTimes = Reports.serialiseFilters(iSegmentStartTimes);
			String segmentFinishTimes = Reports.serialiseFilters(iSegmentFinishTimes);
			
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
			else if ((!showTimers || timers.length() == 0) && (!showSystem || systemMetrics.length() == 0))
			{
				timersModel = null;
				setUIElement(new IdsCheckTreeMessageModel("No Timers or System-Metrics Selected"));
			}
			else
			{
				boolean recreateModel = timersModel == null;
				
				StppdbResultSet timersData = null;
				StppdbResultSet systemData = null;
				
				if (!automatic && timersModel != null)
				{
					boolean timersStructureChanged = true;
					boolean systemStructureChanged = true;

					if (showSegments == filterCacheShowSegments)
					{
						if (showTimers == filterCacheShowTimers)
						{
							if (showSystem == filterCacheShowSystem)
							{
								if (filterCachePeriod >= 0 && filterCachePeriod == period)
								{
									//if (!showSegments || (filterCacheSegmentStartTimes != null && filterCacheSegmentStartTimes.equals(segmentStartTimes) && filterCacheSegmentFinishTimes != null && filterCacheSegmentFinishTimes.equals(segmentFinishTimes)))
									{
										boolean segmentsChanged = showSegments && (filterCacheSegmentIds == null || !filterCacheSegmentIds.equals(segments));
										boolean segmentTimesChanged = false;
										boolean segmentsOrderChanged = false;
										int [] timeChangedSegmentIds = new int[0];
										
										if (showSegments)
										{
											int [] iCachedSegmentStartTimes = Reports.deserialiseFilters(filterCacheSegmentStartTimes);
											
											if (!(segmentsOrderChanged = segmentsOrderChanged(iCachedSegmentStartTimes, iSegmentStartTimes)))
											{
												int [] iCachedSegmentFinishTimes = Reports.deserialiseFilters(filterCacheSegmentFinishTimes);
												
												StringBuffer changedSegments = new StringBuffer();
												
												if (iCachedSegmentStartTimes.length == iCachedSegmentFinishTimes.length && iCachedSegmentStartTimes.length == iSegmentIds.length)
												{
													for (int i=0; i<iSegmentIds.length; i++)
														if (iSegmentStartTimes[i] != iCachedSegmentStartTimes[i] || iSegmentFinishTimes[i] != iCachedSegmentFinishTimes[i])
															changedSegments.append((changedSegments.length()==0?"":",") + iSegmentIds[i]);
												
													timeChangedSegmentIds = Reports.deserialiseFilters(changedSegments.toString());
												}
												
												segmentTimesChanged = timeChangedSegmentIds.length > 0;
											}
										}
										
										if (!segmentsOrderChanged)
										{
											if (filterCacheIterations != null && filterCacheIterations.equals(iterations))
											{
												if (filterCacheAgents != null && filterCacheAgents.equals(agents))
												{
													if (filterCacheMetrics != null && filterCacheMetrics.equals(metrics))
													{
														boolean timersChanged = showTimers && (filterCacheTimerIds == null || !filterCacheTimerIds.equals(timers));
														
														if (!timersChanged && !segmentsChanged)
														{
															if (segmentTimesChanged)
																timersData = refreshTimerElements(logStack, false, showSegments, timeChangedSegmentIds);
															else
																timersData = new StppdbResultSet(timersModel.getResultSet().getSerialisedResultSet());
															
															timersStructureChanged = false;
														}
														else if (!segmentTimesChanged)
														{
															if (timersChanged && !segmentsChanged)
															{
																timersData = mergeTimerElements(logStack, true, showSegments, Reports.deserialiseFilters(filterCacheTimerIds), getFilters().getFilterTimerIds());
															}
															else if (segmentsChanged && !timersChanged)
															{
																timersData = mergeTimerElements(logStack, false, showSegments, Reports.deserialiseFilters(filterCacheSegmentIds), getFilters().getFilterSegmentIds());
															}
														}
													}
												}
											}
		
											if (timersModel.getSystemResultSet() == null)
											{
												if (!showSystem || Utilities.isBlank(filterCacheSystemMetricIds))
													systemStructureChanged = false;
											}
											else
											{
												boolean systemMetricsChanged = showSystem && (filterCacheSystemMetricIds == null || !filterCacheSystemMetricIds.equals(systemMetrics));
												
												if (!systemMetricsChanged && !segmentsChanged)
												{
													if (segmentTimesChanged)
														systemData = refreshSystemElements(logStack, false, showSegments, timeChangedSegmentIds);
													else
														systemData = new StppdbResultSet(timersModel.getSystemResultSet().getSerialisedResultSet());
	
													systemStructureChanged = false;
												}
												else if (!segmentTimesChanged)
												{
													if (systemMetricsChanged && !segmentsChanged)
													{
														systemData = mergeSystemElements(logStack, true, showSegments, Reports.deserialiseFilters(filterCacheSystemMetricIds), getFilters().getFilterMetricIds());
													}
													else if (segmentsChanged && !systemMetricsChanged)
													{
														systemData = mergeSystemElements(logStack, false, showSegments, Reports.deserialiseFilters(filterCacheSegmentIds), getFilters().getFilterSegmentIds());
													}
												}
											}
										}
									}
								}
							}
						}
					}
					
					recreateModel = timersStructureChanged || systemStructureChanged;
				}

				if (timersData == null)
					timersData = timingsReport(logStack, null);
				
				if (systemData == null)
					systemData = samplesReport(logStack, null);
				
				if (showEmptyTimers && timersData.getRowCount() == 0 && systemData.getRowCount() == 0)
				{
					timersModel = null;
					setUIElement(new IdsCheckTreeMessageModel("No data found for the selected combination of Sections, Components, Segments, Timers and System-Metrics"));
				}
				else
				{
					if (automatic)
					{
						run.helper.refreshScripts(logStack);

						if (!recreateModel)
						{
							int maxCol = showSegments?4:3;
							
							if (!(recreateModel = timersModel == null || !getResultSetStructureString(timersModel.getResultSet(), maxCol).equals(getResultSetStructureString(timersData, maxCol))))
								recreateModel = timersModel.getSystemResultSet() == null || !getResultSetStructureString(timersModel.getSystemResultSet(), maxCol).equals(getResultSetStructureString(systemData, maxCol));
						}
					}

					if (recreateModel || timersModel == null)
					{
						// Structural changes have been detected, so the TimersModel has to be recreated.
						
						timersModel = new TimersModel(logStack, run, parentRunWidget, getMetrics(), period, timersData);
						timersModel.setSystemResultSet(logStack, systemData);
						timersModel.openSystemData(logStack);

						setUIElement(timersModel);
					}
					else if (element == null || element != timersModel)
					{
						// Typical first update - the TimersModel has been fetched from cache and confirmed as valid.
						
						setUIElement(timersModel);
					}
					else
					{
						// Typical automatic update - no structural changes detected so we don't need to recreate the TimersModel, just update it's data-sets and minimally refresh the presentation tree.
						
						((TimersModel)element).setTimingsResultSet(timersData);
						((TimersModel)element).setSystemResultSet(logStack, systemData);
						
						refreshVisibleItems();
					}
				}
			}
			
			filterCachePeriod = period;
			filterCacheMetrics = metrics;
			filterCacheTimerIds = timers;
			filterCacheSystemMetricIds = systemMetrics;
			filterCacheAgents = agents;
			filterCacheIterations = iterations;
			filterCacheSegmentIds = segments;
			filterCacheSegmentStartTimes = segmentStartTimes;
			filterCacheSegmentFinishTimes = segmentFinishTimes;
			filterCacheShowSegments = showSegments;
			filterCacheShowTimers = showTimers;
			filterCacheShowSystem = showSystem;
			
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
		filterCacheSystemMetricIds = "";
		filterCacheSegmentIds = "";
		filterCacheSegmentStartTimes = "";
		filterCacheSegmentFinishTimes = "";
		filterCacheAgents = "";
		filterCacheIterations = "";
		filterCacheShowSegments = false;
		filterCacheShowTimers = false;
		filterCacheShowSystem = false;
		
		timersModel = null;
		
		getSettings().save();
	}
	
	private String order(int [] vals)
	{
		StringBuffer order = new StringBuffer();

		int count = 0;
		
		for (int i=0; i<vals.length; i++)
		{
			count = 0;
			
			for (int j=0; j<vals.length; j++)
				if (j != i && vals[j] < vals[i])
					count++;
			
			order.append((i>0?",":"") + count);
		}

		return order.toString();
	}
	
	private boolean segmentsOrderChanged(int [] cachedStartTimes, int [] startTimes)
	{
		return cachedStartTimes.length != startTimes.length || !order(cachedStartTimes).equals(order(startTimes));
	}
	
	private StppdbResultSet mergeTimerElements(LogStack logStack, boolean isTimers, boolean showingPeriodsOrSegments, int [] cachedElementIds, int [] elementIds) throws ScapaJapiException, SCException
	{
		StppdbResultSet data = null;
		
		ArrayList<Integer> removedElementIds = Utilities.getExclusiveIntegers(cachedElementIds, elementIds); // Those that are in cachedElementIds but not in elementIds.
		ArrayList<Integer> addedElementIds = Utilities.getExclusiveIntegers(elementIds, cachedElementIds);  // Those that are in elementIds but not in cachedElementIds.
		
		if (removedElementIds.size() > 0 || addedElementIds.size() > 0)
		{
			String elementDesc = isTimers ? "Timers":"Segments";
			
			data = new StppdbResultSet(timersModel.getResultSet().getSerialisedResultSet());
			
			if (removedElementIds.size() > 0)
				data = Merger.removeElements(logStack, data, removedElementIds, isTimers ? timersModel.timingsDataTimerColumn : timersModel.timingsDataSegmentColumn, elementDesc);

			if (addedElementIds.size() > 0)
			{
				StppdbResultSet addedElementsData = timingsReport(logStack, isTimers ? new TimerFilters(addedElementIds) : new SegmentFilters(addedElementIds));
				data = Merger.addElements(logStack, data, addedElementsData, elementDesc, showingPeriodsOrSegments);
			}
		}

		return data;
	}

	private StppdbResultSet refreshTimerElements(LogStack logStack, boolean isTimers, boolean showingPeriodsOrSegments, int [] elementIds) throws ScapaJapiException, SCException
	{
		StppdbResultSet data = null;
		
		ArrayList<Integer> refreshElementIds = Utilities.getExclusiveIntegers(elementIds, new int[0]);
		
		if (refreshElementIds.size() > 0)
		{
			String elementDesc = isTimers ? "Timers":"Segments";
			
			data = new StppdbResultSet(timersModel.getResultSet().getSerialisedResultSet());
			
			data = Merger.removeElements(logStack, data, refreshElementIds, isTimers ? timersModel.timingsDataTimerColumn : timersModel.timingsDataSegmentColumn, elementDesc);

			StppdbResultSet refreshedElementsData = timingsReport(logStack, isTimers ? new TimerFilters(refreshElementIds) : new SegmentFilters(refreshElementIds));
			
			data = Merger.addElements(logStack, data, refreshedElementsData, elementDesc, showingPeriodsOrSegments);
		}

		return data;
	}

	private StppdbResultSet mergeSystemElements(LogStack logStack, boolean isMetrics, boolean showingPeriodsOrSegments, int [] cachedElementIds, int [] elementIds) throws ScapaJapiException, SCException
	{
		StppdbResultSet data = null;
		
		ArrayList<Integer> removedElementIds = Utilities.getExclusiveIntegers(cachedElementIds, elementIds); // Those that are in cachedElementIds but not in elementIds.
		ArrayList<Integer> addedElementIds = Utilities.getExclusiveIntegers(elementIds, cachedElementIds);  // Those that are in elementIds but not in cachedElementIds.
		
		if (removedElementIds.size() > 0 || addedElementIds.size() > 0)
		{
			String elementDesc = isMetrics ? "SystemMetrics":"Segments";
			
			data = new StppdbResultSet(timersModel.getSystemResultSet().getSerialisedResultSet());
			
			if (removedElementIds.size() > 0)
				data = Merger.removeElements(logStack, data, removedElementIds, isMetrics ? timersModel.systemDataMetricColumn : timersModel.systemDataSegmentColumn, elementDesc);

			if (addedElementIds.size() > 0)
			{
				StppdbResultSet addedElementsData = samplesReport(logStack, isMetrics ? new MetricFilters(addedElementIds) : new SegmentFilters(addedElementIds));
				data = Merger.addElements(logStack, data, addedElementsData, elementDesc, showingPeriodsOrSegments);
			}
		}

		return data;
	}
	
	private StppdbResultSet refreshSystemElements(LogStack logStack, boolean isMetrics, boolean showingPeriodsOrSegments, int [] elementIds) throws ScapaJapiException, SCException
	{
		StppdbResultSet data = null;
		
		ArrayList<Integer> refreshElementIds = Utilities.getExclusiveIntegers(elementIds, new int[0]);
		
		if (refreshElementIds.size() > 0)
		{
			String elementDesc = isMetrics ? "SystemMetrics":"Segments";
			
			data = new StppdbResultSet(timersModel.getSystemResultSet().getSerialisedResultSet());
			
			data = Merger.removeElements(logStack, data, refreshElementIds, isMetrics ? timersModel.systemDataMetricColumn : timersModel.systemDataSegmentColumn, elementDesc);

			StppdbResultSet refreshedElementsData = samplesReport(logStack, isMetrics ? new MetricFilters(refreshElementIds) : new SegmentFilters(refreshElementIds));
			
			data = Merger.addElements(logStack, data, refreshedElementsData, elementDesc, showingPeriodsOrSegments);
		}

		return data;
	}

	public StppdbResultSet timingsReport(LogStack logStack, IFilters filters) throws ScapaJapiException, SCException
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
	
	public StppdbResultSet samplesReport(LogStack logStack, IFilters filters) throws ScapaJapiException
	{
		StppdbResultSet rs = new StppdbResultSet("");

		if (filters == null)
			filters = getFilters();
		
		if (filters.getFilterShowSystem() && filters.getFilterMetricIds().length > 0)
		{
			ScapaJapiException exc = null;
			ScapaJapiDatabaseQueryResult query = null;
			
			try
			{
				String sql = getSystemMetricsSQL(filters);
				//System.out.println(sql);
				rs = run.stppdbQuery(logStack, null, sql, "GetTabularSystemMetrics");

				/*
				if (filters.getFilterBySegments() && filters.getFilterSegmentIds().length > 0)
				{
					String sql = getSystemMetricsSQL(filters);
					rs = run.stppdbQuery(logStack, null, sql, "GetTabularSystemMetrics");
				}
				else
				{
					query = doSamplesReportQuery(logStack, filters);
					System.out.println(query.getFormattedResultSet("sql"));
					rs = new StppdbResultSet(query.getFormattedResultSet("scapa"));
				}
				*/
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
	
	private String getSystemMetricsSQL(IFilters filters)
	{
		StringBuffer sql = new StringBuffer();
		boolean segmented = filters.getFilterBySegments() && filters.getFilterSegmentIds().length > 0;
			
		sql.append("SELECT\n");
		sql.append("\tComponents.ComponentId AS 'Component',\n");
		if (segmented)
			sql.append("\tSegments.SegmentId AS 'Segment',\n");
		sql.append("\tSections.SectionId AS 'Section',\n");
		sql.append("\tSampledMetrics.SampledMetricId AS 'SampledMetric',\n");
		
		sql.append("\tROUND(AVG(SampledValues.Value), 2) AS 'val Avg'\n");
		
		/*
		StppdbMetric metric = parentRunWidget.getSystemMetricAggregations(AggregationsTable.BOTH_MODE).metrics[0];
		String [] aggs = metric.getCheckedAggregationIds();
		
		for (int i=0; i<aggs.length; i++)
		{
			try
			{
				sql.append("\t" + StppdbMetrics.getMetricSelectionClause(metric.id, aggs[i], 0) + (i < aggs.length - 1 ? ",":"") + "\n");
			}
			catch (Exception e)
			{
				e.printStackTrace();
			}
		}
		*/

		sql.append("FROM\n");
		sql.append("\tSampledMetrics\n");
		sql.append("\tJOIN SampledValues USING (SampledMetricId)\n");
		sql.append("\tJOIN Samples USING (SampleId)\n");
		sql.append("\tJOIN Sections USING (SectionId)\n");
		if (segmented)
			sql.append("\tLEFT JOIN Sections AS ParentSections ON (Sections.ParentSectionId = ParentSections.SectionId)\n");
		sql.append("\tJOIN Components USING (ComponentId)\n");
		if (segmented)
		{
			sql.append("\tJOIN Segments ON\n");
			sql.append("\t(\n");
			sql.append("\t\t(\n");
			sql.append("\t\t\t(\n");
			sql.append("\t\t\t\tSections.ParentSectionId IS NULL\n");
			sql.append("\t\t\t\tAND\n");
			sql.append("\t\t\t\tSegments.SectionTypeId=Sections.SectionTypeId\n");
			sql.append("\t\t\t)\n");
			sql.append("\t\t\tOR\n");
			sql.append("\t\t\t\tSegments.SectionTypeId=ParentSections.SectionTypeId\n");
			sql.append("\t\t)\n");
			sql.append("\t\tAND\n");
			sql.append("\t\t(\n");
			sql.append("\t\t\tSamples.FinishTime > Segments.StartTime\n");
			sql.append("\t\t\tAND\n");
			sql.append("\t\t\t(\n");
			sql.append("\t\t\t\tSegments.FinishTime IS NULL\n");
			sql.append("\t\t\tOR\n");
			sql.append("\t\t\t\tSamples.FinishTime <= Segments.FinishTime\n");
			sql.append("\t\t\t)\n");
			sql.append("\t\t)\n");
			sql.append("\t)\n");
		}
		else
			sql.append("\tJOIN Runs USING (RunId)\n");
		sql.append("WHERE\n");
		sql.append("\tSampledMetrics.SampledMetricId IN (" + Reports.serialiseFilters(filters.getFilterMetricIds()) + ")\n");
		if (segmented)
		{
			sql.append("\tAND\n");
			sql.append("\tSegments.SegmentId IN (" + Reports.serialiseFilters(filters.getFilterSegmentIds()) + ")\n");
		}
		sql.append("GROUP BY\n");
		if (segmented)
			sql.append("\tSegments.SegmentId,\n");
		sql.append("\tSampledMetrics.SampledMetricId\n");
		sql.append("ORDER BY\n");
		sql.append("\tComponents.ComponentId,\n");
		if (segmented)
			sql.append("\tSegments.SegmentId,\n");
		sql.append("\tSections.SectionId,\n");
		sql.append("\tSampledMetrics.SampledMetricId\n");
		
		return sql.toString();
	}

	private String getResultSetStructureString(StppdbResultSet resultSet, int maxCol) throws SCException
	{
		StringBuffer structure = new StringBuffer();
		
		int row = 0;
		int rowCount = resultSet.getRowCount();
		
		while(row < rowCount)
		{
			for (int col=0; col<maxCol; col++)
				structure.append(resultSet.getCellAsLongWithDefault(row, col, 0));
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

	public ScapaJapiDatabaseQueryResult doSamplesReportQuery(LogStack logStack, IFilters filters) throws ScapaJapiException
	{
		return Reports.doReportQuery(logStack, run, null, filters == null ? getFilters() : filters, showEmptyTimers, false, false);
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
		TimersModel tm = getTimersModel();
		
		if (tm.isTimer(selected))
			for (int i=0; i<tm.METRIC_COLUMN_COUNT; i++)
			{
				if (i==0)
					buffy.append("\n");
				
				buffy.append(getColumn(i + tm.CONTEXT_COLUMN_COUNT).getText() + ": " + selected.present(logStack, i + tm.CONTEXT_COLUMN_COUNT));
			}
				
		return buffy.toString();
	}
	
	public Image getColumnHeaderImage(int columnIndex)
	{
		if (columnIndex > 0)
		{
			if (columnIndex == systemMetricCol)
				return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_SYSTEM);
			else if (columnIndex == timestampCol)
				return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_MARK_START);
			else
			{
				TimersModel tm = getTimersModel();
				
				if (tm != null)
				{
					StppdbMetric metric = tm.column2Metric.get(new Integer(columnIndex));
					
					if (metric != null)
						return MetricsTable.getMetricImage(metric.id);
				}
			}
		}

		return super.getColumnHeaderImage(columnIndex);
	}
	
	public String getColumnToolTipText(int columnIndex)
	{
		if (columnIndex == 0)
			return "Timers - Every Component has 3 fundamental Timers; its Initialisation, Main Loop, and Finalisation API sequences. Within those, Components may define their own, custom 'Sub-Sequence-Timers'";
		
		if (columnIndex > 0)
		{
			if (columnIndex == systemMetricCol)
				return "System Metric Value";
			else if (columnIndex == timestampCol)
				return "Segment/Section Start-Time";
			else if (columnIndex == durationCol)
				return "Segment/Section Duration";
			else
			{
				TimersModel tm = getTimersModel();
	
				if (tm != null)
				{
					StppdbMetric metric = tm.column2Metric.get(new Integer(columnIndex));
					
					if (metric != null)
						return metric.name + " - " + metric.description;
				}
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

	class MetricFilters extends FiltersAdapter
	{
		int [] metricIds;
		
		public MetricFilters(ArrayList<Integer> metrics)
		{
			super(getFilters());

			this.metricIds = new int[metrics.size()];
			
			for (int i=0; i<metricIds.length; i++)
				metricIds[i] = metrics.get(i).intValue();
		}
		
		public int [] getFilterMetricIds()
		{
			return metricIds;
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
