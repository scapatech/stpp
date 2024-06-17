package com.scapatech.testeditor.widgets.controllers.runwidget.statcon;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;

import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.action.IMenuListener;
import org.eclipse.jface.action.IMenuManager;
import org.eclipse.jface.action.MenuManager;
import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.SWT;
import org.eclipse.swt.browser.Browser;
import org.eclipse.swt.events.ControlEvent;
import org.eclipse.swt.events.ControlListener;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Menu;

import com.scapatech.controller.SCException;
import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbSystemMetrics;
import com.scapatech.controller.dataservice.stppdb.reports.StppdbPeriodicSamplesReport;
import com.scapatech.japi.ScapaJapiDatabaseQueryResult;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.Merger;
import com.scapatech.testeditor.widgets.controllers.runwidget.Reports;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.SystemModel;
import com.scapatech.testeditor.widgets.controllers.runwidget.TimersModel;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.FiltersAdapter;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IFilters;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IShowJSON;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IShowSQL;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IShowTitles;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.ResolutionHighAction;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.ResolutionLowAction;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.ShowGraphWorkingsAction;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.ShowTitlesAction;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.ThroughputPresentationAction;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.TimingsPresentationAction;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.segments.SegmentData;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.system.AggregationsTable;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.timers.MetricsTable;
import com.scapatech.testeditor.widgets.controllers.runwidget.statcon.scales.Scales;
import com.scapatech.testeditor.widgets.controllers.runwidget.statcon.scales.TimeScale;
import com.scapatech.ui.widgets.Debugger;
import com.scapatech.ui.widgets.dialogsettings.IDialogSettingsProvider;
import com.scapatech.ui.widgets.dialogsettings.NullDialogSettings;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.ui.widgets.zoomslider.ZoomControlBarEvent;
import com.scapatech.ui.widgets.zoomslider.ZoomControlBarListener;
import com.scapatech.ui.widgets.zoomslider.ZoomImageBar;
import com.scapatech.ui.widgets.zoomslider.ZoomSlider;
import com.scapatech.ui.widgets.zoomslider.ZoomSliderConfigurationException;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.logger.LogStack;
import com.scapatech.utils.logger.Logger;

public class StatCon extends Composite implements ControlListener, IFilters, IShowSQL, IShowJSON, IShowTitles, IDialogSettingsProvider
{
	public static final String HIGH_RES 	= "high_resolution";
	public static final String SHOW_TITLES 	= "show_titles";
	
	public static final Image startImage = TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_MARK_START);
	public static final Image finishImage = TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_MARK_FINISH);
	
	// StatCon calculates concurrency and throughput itself, based on iterations-count, average-response-time, and aggregation-period.
	// As such, certain metrics are explicitly marked as 'unsupported' (just in case they somehow crop-up, which they shouldn't). 
	static ArrayList<String> unsupportedMetrics = new ArrayList<String>();
	static
	{
		//unsupportedMetrics.add(StppdbMetrics.MET_CONCURRENCY_ID);
		//unsupportedMetrics.add(StppdbMetrics.MET_THROUGHPUT_ID);
		unsupportedMetrics.add(StppdbMetrics.MET_STRT_CONC_ID);
		//unsupportedMetrics.add(StppdbMetrics.MET_FINI_CONC_ID);
		unsupportedMetrics.add(StppdbMetrics.MET_STRT_THRU_ID);
		//unsupportedMetrics.add(StppdbMetrics.MET_FINI_THRU_ID);
	}
	
	static ArrayList<String> unsupportedAggregations = new ArrayList<String>();
	static
	{
		unsupportedAggregations.add(StppdbMetrics.AGG_MED_ID);
		unsupportedAggregations.add(StppdbMetrics.AGG_VAR_ID);
		unsupportedAggregations.add(StppdbMetrics.AGG_SD_ID);
		unsupportedAggregations.add(StppdbMetrics.AGG_RSD_ID);
	}
	
	public static final String TIME_MAX_VIS = "time_max_visible";
	public static final String TIME_RANGE_VIS = "time_range_visible";
	public static final String TIME_AUTO_SCALE = "time_auto_scale";
	
	static final int concurrencyStrokeWidth			= 7;
	static final int throughputStrokeWidth			= 6;
	static final int responseTimeStrokeWidth		= 5;
	static final int waitTimeStrokeWidth			= 4;
	static final int failedApisStrokeWidth			= 3;
	static final int iterationsStrokeWidth			= 2;
	static final int iterationsFailedStrokeWidth	= 2;
	static final int agentsStrokeWidth				= 1;
	
	static final int systemMetricsStrokeWidth		= 3;
	
	RunWidget parentRunWidget;
	
	Browser browser;				// Graphs area
	Scales valueScales;				// Vertical (values) scales
	TimeScale timeScale; 			// Horizontal (elapsed-time) scale

	CtmRun run;
	TimersModel timersModel;
	SystemModel samplesModel;
	
	String cachedHtml = new String();

	protected MenuManager popupMenuManager;
	
	MenuManager timeScaleMenu;
	
	boolean highRes = false;
	boolean showTitles = false;
	
	transient Resizing resizing = null;
	transient long initialResizeDelay = -1;
	
	ScapaDialogSettings settings;
	String uniqueSettingsId;
	
	Hashtable<Long, CustomSegment> customSegments = new Hashtable<Long, CustomSegment>();
	
	boolean resizeListening = false;
	
	int filterCachePeriodSize;
	long filterCachePeriodMax;
	long filterCachePeriodMin;
	String filterCacheMetrics = "";
	String filterCacheTimerIds = "";
	String filterCacheAgents = "";
	String filterCacheIterations = "";
	String filterCacheSystemMetricIds = "";
	String filterCacheSystemMetricAggregations = "";
	
	SimpleDateFormat wallTimeFmt = new SimpleDateFormat("HH:mm:ss");
	
	public StatCon(Composite parent, RunWidget runWidget)
	{
		super(parent, SWT.BORDER);

		this.parentRunWidget = runWidget;
		
		setLayout(new GridLayout(2, false));
		((GridLayout)getLayout()).marginWidth = 0;
		((GridLayout)getLayout()).marginHeight = 0;
		((GridLayout)getLayout()).horizontalSpacing = 0;
		((GridLayout)getLayout()).verticalSpacing = 0;
	
		valueScales = new Scales(this, parentRunWidget);
		valueScales.setLayoutData(new GridData(GridData.FILL_VERTICAL));
		
		browser = new Browser(this, SWT.NONE);
		browser.setJavascriptEnabled(true);
		browser.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		Composite spacer = new Composite(this, SWT.NONE);
		spacer.setLayoutData(new GridData(0, 5));

		timeScale = new TimeScale(this);
		timeScale.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		timeScaleMenu = timeScale.menuManager;
		
		popupMenuManager = new MenuManager();
		IMenuListener listener = new IMenuListener()
		{
			public void menuAboutToShow(IMenuManager menuManager)
			{
				fillContributionManager(menuManager);
			}
		};
		popupMenuManager.addMenuListener(listener);
		popupMenuManager.setRemoveAllWhenShown(true);
		Menu menu = popupMenuManager.createContextMenu(browser);
		
		browser.setMenu(menu);
		
		startResizeListener();
	}
	
	public void getDialogSettings(IDialogSettings settings)
	{
		settings.put(HIGH_RES, highRes);
		settings.put(SHOW_TITLES, showTitles);
		
		if (run != null && run.isDataComplete())
		{
			if (filterCachePeriodSize > 0 && filterCachePeriodMax > 0 && filterCachePeriodMin > 0)
			{
				settings.put(RunWidget.PERIOD_SIZE, filterCachePeriodSize);
				settings.put(RunWidget.TIME_MAX, filterCachePeriodMax);
				settings.put(RunWidget.TIME_MIN, filterCachePeriodMin);
			}
			
			if (filterCacheAgents != null)
				settings.put(RunWidget.AGENTS, filterCacheAgents);
			
			if (filterCacheIterations != null)
				settings.put(RunWidget.ITERATIONS, filterCacheIterations);
			
			try
			{
				if (timersModel != null)
				{
					settings.put(RunWidget.TIMERS_DATA, timersModel.getResultSet().getSerialisedResultSet());
				
					if (filterCacheMetrics != null)
						settings.put(RunWidget.TIMERS_METRICS, filterCacheMetrics);
					if (filterCacheTimerIds != null)
						settings.put(RunWidget.TIMERS_TIMER_IDS, filterCacheTimerIds);
				}
	
				if (samplesModel != null)
				{
					settings.put(RunWidget.SYSTEM_DATA, samplesModel.getResultSet().getSerialisedResultSet());
					
					if (filterCacheSystemMetricIds != null)
						settings.put(RunWidget.SYSTEM_METRIC_IDS, filterCacheSystemMetricIds);
					if (filterCacheSystemMetricAggregations != null)
						settings.put(RunWidget.SYSTEM_METRIC_AGGS, filterCacheSystemMetricAggregations);

				}
			}
			catch (SCException e){e.printStackTrace();}
		}
	}

	public void putDialogSettings(IDialogSettings settings)
	{
		LogStack logStack = new LogStack(this, "putDialogSettings()");
		
		highRes = ScapaDialogSettings.getBoolean(settings, HIGH_RES, highRes);
		showTitles = ScapaDialogSettings.getBoolean(settings, SHOW_TITLES, showTitles);

		filterCachePeriodSize = ScapaDialogSettings.getInt(settings, RunWidget.PERIOD_SIZE, filterCachePeriodSize);

		if (filterCachePeriodSize > 0)
		{
			filterCachePeriodMax = ScapaDialogSettings.getLong(settings, RunWidget.TIME_MAX, filterCachePeriodMax);
			filterCachePeriodMin = ScapaDialogSettings.getLong(settings, RunWidget.TIME_MIN, filterCachePeriodMin);

			filterCacheIterations = settings.get(RunWidget.ITERATIONS);
			filterCacheAgents = settings.get(RunWidget.AGENTS);
			
			String data = settings.get(RunWidget.TIMERS_DATA);
			if (!Utilities.isBlank(data))
			{
				try
				{
					StppdbResultSet rs = new StppdbResultSet(data);
					
					filterCacheMetrics = settings.get(RunWidget.TIMERS_METRICS);
					filterCacheTimerIds = settings.get(RunWidget.TIMERS_TIMER_IDS);
					
					if (!Utilities.isBlank(filterCacheMetrics))
					{
						StppdbMetrics reportMetrics = new StppdbMetrics();
						reportMetrics.deserialise(filterCacheMetrics);
						
						timersModel = new TimersModel(logStack, run, parentRunWidget, reportMetrics, filterCachePeriodSize, rs);
					}
				}
				catch (Exception e)
				{
					e.printStackTrace();
				}
			}
			
			data = settings.get(RunWidget.SYSTEM_DATA);
			if (!Utilities.isBlank(data))
			{
				try
				{
					StppdbResultSet rs = new StppdbResultSet(data);
					
					filterCacheSystemMetricIds = settings.get(RunWidget.SYSTEM_METRIC_IDS);
					filterCacheSystemMetricAggregations = settings.get(RunWidget.SYSTEM_METRIC_AGGS);
					
					samplesModel = new SystemModel(logStack, run, parentRunWidget, this, rs, true);
				}
				catch (Exception e){e.printStackTrace();}
			}
		}
	}
	
	public void setRun(CtmRun run) throws ZoomSliderConfigurationException
	{
		this.run = run;
		
		setUniqueSettingsId(run.getUniqueSettingsId());
		
		valueScales.setRun(run);
		timeScale.setRun(run);
	}
	
	public void updateUI(LogStack logStack, boolean refreshData, boolean automatic) throws ScapaJapiException, SCException, ZoomSliderConfigurationException
	{
		logStack.startMethod(this, "updateUI(" + (automatic?"auto":"user") + ")", true);
		
		boolean valuesScalesChanged = valueScales.updateUI(automatic);
		
		if (automatic)
		{
			timeScale.configure(true);
			refreshData = true;
		}
		else
			if (valueScales.updateUnits())
				valuesScalesChanged = true;
		
		if (!browser.getBounds().isEmpty())
			updateGraphs(logStack, refreshData, automatic, valuesScalesChanged);
		else
		{
			if (resizeListening)
			{
				initialResizeDelay = 0;
			
				TestEditorPlugin.debugger.log(logStack.methodDesc(), "Graphs browser has zero bounds - Graphs rendering deferred to GraphsAreaResized.");
			}
			else
				TestEditorPlugin.debugger.error(logStack.methodDesc(), "Graphs browser has zero bounds and resize-listener is not active - Graphs rendering will likely not happen.");
		}
		
		logStack.finishMethod(TestEditorPlugin.debugger);
	}
	
	public void flushDataCache()
	{
		filterCachePeriodSize = 0;
		filterCachePeriodMax = 0;
		filterCachePeriodMin = 0;
		filterCacheMetrics = "";
		filterCacheTimerIds = "";
		filterCacheAgents = "";
		filterCacheIterations = "";
		filterCacheSystemMetricIds = "";
		filterCacheSystemMetricAggregations = "";
		
		timersModel = null;
		samplesModel = null;
		
		getSettings().save();
	}

	public void updateGraphs(LogStack logStack, boolean refreshData, boolean automatic, boolean valuesScalesChanged) throws ScapaJapiException, SCException, ZoomSliderConfigurationException
	{
		logStack.startMethod(this, "updateGraphs(" + (refreshData?"RefreshData":"") + ")", true);
		
		boolean saveSettings = false;
		
		int viewPeriod = getFilterPeriodSize();
		long viewMax = getFilterPeriodMaxTime();
		long viewMin = getFilterPeriodMinTime();
		String iterations = Reports.serialiseFilters(getFilterIterations());
		String agents = Reports.serialiseFilters(getFilterAgentIds());
		StppdbMetrics stppdbMetrics = getReportMetrics();
		String metrics = stppdbMetrics.serialise();
		String timers = Reports.serialiseFilters(getFilterTimerIds());
		String systemMetrics = Reports.serialiseFilters(getFilterSystemMetricIds());
		String systemMetricAggregations = parentRunWidget.getSystemMetricAggregations(AggregationsTable.GRAPH_MODE).serialise();
		
		if (refreshData || timersModel == null)
		{
			StppdbResultSet data = null;
			
			boolean useExistingModel = false;

			if (timersModel != null)
			{
				if (viewMax > viewMin) 
				{
					// Always do a full TimersModel refresh if the period-size, iterations, agents, or metrics filters have changed.
					if (filterCachePeriodSize > 0 && filterCachePeriodSize == viewPeriod)
					{
						if (filterCacheIterations != null && filterCacheIterations.equals(iterations))
						{
							if (filterCacheAgents != null && filterCacheAgents.equals(agents))
							{
								if (filterCacheMetrics != null && filterCacheMetrics.equals(metrics))
								{
									double dataMax = timersModel.getMaxDataTime();
									double dataMin = timersModel.getMinDataTime();
									
									if (dataMax > 0 && dataMin < Long.MAX_VALUE && dataMax > dataMin)	// Make sure there is some data (important to avoid setting dataMin to Long.MAX_VALUE or dataMax to 0)  
									{
										boolean forceFetchLatestData = automatic && (timeScale.isAutoScaling() || dataMax < timeScale.getZoomSlider().pixel2Value(browser.getBounds().width));
										
										boolean timersChanged = filterCacheTimerIds == null || !filterCacheTimerIds.equals(timers);
										boolean timeScaleChanged = forceFetchLatestData || (filterCachePeriodMax > 0 && filterCachePeriodMax != viewMax) || (filterCachePeriodMin > 0 && filterCachePeriodMin != viewMin);
										
										if (!timersChanged && !timeScaleChanged)
										{
											useExistingModel = true;
										}
										else if (timeScaleChanged && !timersChanged)
										{
											data = mergePeriods(logStack, true,  forceFetchLatestData, dataMin, dataMax, viewMin, viewMax, viewPeriod);
										}
										else if (timersChanged && !timeScaleChanged)
										{
											data = mergeElements(logStack, true, Reports.deserialiseFilters(filterCacheTimerIds), getFilterTimerIds());
										}
									}
								}
							}
						}
					}
				}
				else
				{
					// viewMax should equal viewMin if the Run's data is outside the visible time-scale window, in which case we can just use or create an empty result-set.
					
					if (timersModel.getResultSet().getRowCount() == 0)
						useExistingModel = true;
					else
					{
						data = new StppdbResultSet(Merger.initBuffer(timersModel.getResultSet()).toString());	// Create empty result-set
						TestEditorPlugin.debugger.verbose(logStack.methodDesc(), "Created new, empty Timers data-cache");
					}
				}
			}
			
			if (useExistingModel)
			{
				if (TestEditorPlugin.debugger.getLogLevel() >= Logger.VERBOSE)
					TestEditorPlugin.debugger.verbose(logStack.methodDesc(), "Using existing" + (timers==null?", null":(timersModel.getResultSet().getRowCount()==0?", empty":"")) + " Timers data-cache");
			}
			else
			{
				if (data == null)
					data = timingsReport(logStack, this);
				
				timersModel = new TimersModel(logStack, run, parentRunWidget, stppdbMetrics, viewPeriod, data);
				
				if (!automatic)
					saveSettings = true;
			}
		}
			
		if (refreshData || samplesModel == null)
		{
			StppdbResultSet data = null;
			
			boolean useExistingModel = false;
			
			if (samplesModel != null)
			{
				if (viewMax > viewMin) 
				{
					// Always do a full SystemModel refresh if the period-size or system-metric-aggregations filter has changed.
					if (filterCachePeriodSize > 0 && filterCachePeriodSize == viewPeriod)
					{
						if (filterCacheSystemMetricAggregations != null && filterCacheMetrics.equals(systemMetricAggregations))
						{
							double dataMax = samplesModel.getMaxDataTime();
							double dataMin = samplesModel.getMinDataTime();
							
							if (dataMax > 0 && dataMin < Long.MAX_VALUE && dataMax > dataMin)	// Make sure there is some data (important to avoid setting dataMin to Long.MAX_VALUE or dataMax to 0)  
							{
								boolean forceFetchLatestData = automatic && (timeScale.isAutoScaling() || dataMax < timeScale.getZoomSlider().pixel2Value(browser.getBounds().width));
								
								boolean samplesChanged = filterCacheSystemMetricIds == null || !filterCacheSystemMetricIds.equals(systemMetrics);
								boolean timeScaleChanged = forceFetchLatestData || (filterCachePeriodMax > 0 && filterCachePeriodMax != viewMax) || (filterCachePeriodMin > 0 && filterCachePeriodMin != viewMin);
								
								if (!samplesChanged && !timeScaleChanged)
								{
									useExistingModel = true;
								}
								else if (timeScaleChanged && !samplesChanged)
								{
									data = mergePeriods(logStack, false, forceFetchLatestData, dataMin, dataMax, viewMin, viewMax, viewPeriod);
								}
								else if (samplesChanged && !timeScaleChanged)
								{
									data = mergeElements(logStack, false, Reports.deserialiseFilters(filterCacheSystemMetricIds), getFilterSystemMetricIds());
								}
							}
						}
					}
				}
				else
				{
					// viewMax should equal viewMin if the Run's data is outside the visible time-scale window, in which case we can just use or create an empty result-set.
					
					if (samplesModel.getResultSet().getRowCount() == 0)
						useExistingModel = true;
					else
					{
						data = new StppdbResultSet(Merger.initBuffer(samplesModel.getResultSet()).toString());	// Create empty result-set
						TestEditorPlugin.debugger.verbose(logStack.methodDesc(), "Created new, empty System data-cache");
					}
				}
			}
			
			if (useExistingModel)
			{
				if (TestEditorPlugin.debugger.getLogLevel() >= Logger.VERBOSE)
					TestEditorPlugin.debugger.verbose(logStack.methodDesc(), "Using existing" + (samplesModel==null?", null":(samplesModel.getResultSet().getRowCount()==0?", empty":"")) + " System data-cache");
			}
			else
			{
				if (data == null)
					data = systemReport(logStack, this);
	
				samplesModel = new SystemModel(logStack, run, parentRunWidget, this, data, true);
				
				if (!automatic)
					saveSettings = true;
			}
		}
		
		if (valueScales.setDataRanges(logStack, refreshData && !automatic))
			valuesScalesChanged = true;
		
		if (valuesScalesChanged)
		{
			boolean removed = stopResizeListener();
			valueScales.layout(true);
			layout(true);
			if (removed)
				startResizeListener();
		}

		timeScale.positionIndicatorBar();
		
		configureSegments(logStack);

		logStack.startMethod(this, "DrawGraphs");
		cachedHtml = getGraphsHtml(logStack);
		
		//try {Utilities.stringToFile("c:\\scapa\\Temp\\statcon.html", cachedHtml);}catch (Throwable t) {t.printStackTrace();}
		
		browser.setText(cachedHtml);
		
		logStack.finishMethod(TestEditorPlugin.debugger);
		
		//try{Utilities.stringToFile("c:\\scapa\\temp\\statcon.html", cachedHtml);}catch (Throwable ignore){}	// Send the newly generated html to a file (for debugging)
		
		valueScales.configureIndicators(timeScale.getIndicatedValue(), getFilterPeriodSize());
		
		valueScales.configureControls(logStack);
		
		filterCachePeriodSize = viewPeriod;
		filterCachePeriodMax = (long)viewMax;
		filterCachePeriodMin = (long)viewMin;
		filterCacheMetrics = metrics;
		filterCacheTimerIds = timers;
		filterCacheAgents = agents;
		filterCacheIterations = iterations;
		filterCacheSystemMetricIds = systemMetrics;
		filterCacheSystemMetricAggregations = systemMetricAggregations;

		if (saveSettings)
			getSettings().save();
		
		logStack.finishMethod();
	}
	
	private StppdbResultSet mergePeriods(LogStack logStack, boolean isTimers, boolean forceFetchLatestData, double dataMin, double dataMax, double viewMin, double viewMax, int viewPeriod) throws ScapaJapiException, SCException
	{
		StppdbResultSet data = null;
		
		String typeDesc = isTimers ? "Timer" : "System";
		
		logStack.startMethod("merge" + typeDesc + "Periods()");
		
		if (TestEditorPlugin.debugger.getLogLevel() >= Logger.DEBUG)
		{
			TestEditorPlugin.debugger.debug(logStack.methodDesc(), "Window:[" + wallTimeFmt.format((long)viewMin) + "->" + wallTimeFmt.format((long)viewMax) + "] = [" + (long)viewMin + "->" + (long)viewMax + "]");
			TestEditorPlugin.debugger.debug(logStack.methodDesc(), "Run:[" + wallTimeFmt.format((long)dataMin) + "->" + wallTimeFmt.format((long)dataMax) + "] = [" + (long)dataMin + "->" + (long)dataMax + "]");
		}
		
		if (viewMax > viewMin)
		{
			if (forceFetchLatestData || !(dataMin >= viewMax || dataMax <= viewMin))
			{
				// Our existing data intersects with our new view window in some way...
				
				boolean fetchedLatestData = false;
				double dataMinOrig = dataMin;
				
				data = new StppdbResultSet(isTimers ? timersModel.getResultSet().getSerialisedResultSet() : samplesModel.getResultSet().getSerialisedResultSet());
				
				if (forceFetchLatestData || viewMax > dataMax)
				{
					// Fetch and append fresh, later data
					IFilters flt = new TimeWindowFilters((long)viewMax, (int)((viewMax - dataMax)/viewPeriod) + 1);
					StppdbResultSet laterData = isTimers ? timingsReport(logStack, flt) : systemReport(logStack, flt);
					data = Merger.mergePeriods(logStack, data, laterData, false, viewMin, typeDesc);
					dataMin = viewMin;	// Data from before viewMin will have been trimmed from the result-set
					fetchedLatestData = true;
				}
				
				if (viewMin < (dataMinOrig - (fetchedLatestData?viewPeriod:0)))	// If we've just fetched fresh, later data we'll slightly relax the criteria by which we also fetch fresh earlier data (i.e. avoid doing 2 queries, if we can help it).
				{
					// Fetch and prepend fresh, earlier data
					IFilters flt = new TimeWindowFilters((long)dataMinOrig, (int)((dataMinOrig - viewMin)/viewPeriod) + 1);
					StppdbResultSet earlierData = isTimers ? timingsReport(logStack, flt) : systemReport(logStack, flt);
					data = Merger.mergePeriods(logStack, data, earlierData, true, viewMax, typeDesc);
					dataMax = viewMax;	// Data from after viewMax will have been trimmed from the result-set
				}
				
				// If mergePeriods has been called by this stage, then all necessary trimming should also already have been done.
				// However it can be that mergePeriods has not yet been called (e.g. with time-scale zooms that don't need any new data),
				// so we may yet need to trim... 
	
				if (viewMin > dataMin)	// May still need to trim earlier data, i.e. merge with empty result-set to remove no-longer-visible Periods from the start of the data
					data = Merger.mergePeriods(logStack, data, null, false, viewMin, typeDesc);
				
				if (viewMax < dataMax)	// May still need to trim later data, i.e. merge with empty result-set to remove no-longer-visible Periods from the end of the data
					data = Merger.mergePeriods(logStack, data, null, true, viewMax, typeDesc);
			}
		}
		else
			data = new StppdbResultSet(Merger.initBuffer(isTimers ? timersModel.getResultSet() : samplesModel.getResultSet()).toString());	// Create empty result-set
		
		logStack.finishMethod();
		
		return data;
	}
	
	private StppdbResultSet mergeElements(LogStack logStack, boolean isTimers, int [] cachedElementIds, int [] elementIds) throws ScapaJapiException, SCException
	{
		StppdbResultSet data = null;
		
		String typeDesc = isTimers ? "Timers" : "SystemMetrics";
		
		logStack.startMethod("merge" + typeDesc);
		
		ArrayList<Integer> removedElementIds = Utilities.getExclusiveIntegers(cachedElementIds, elementIds); // Those that are in cachedElementIds but not in elementIds.
		ArrayList<Integer> addedElementIds = Utilities.getExclusiveIntegers(elementIds, cachedElementIds);  // Those that are in elementIds but not in cachedElementIds.
		
		if (removedElementIds.size() > 0 || addedElementIds.size() > 0)
		{
			data = new StppdbResultSet(isTimers ? timersModel.getResultSet().getSerialisedResultSet() : samplesModel.getResultSet().getSerialisedResultSet());
			
			if (removedElementIds.size() > 0)
				data = Merger.removeElements(logStack, data, removedElementIds, 3, typeDesc);

			if (addedElementIds.size() > 0)
			{
				StppdbResultSet addedMetricsData = isTimers ? timingsReport(logStack, new TimerFilters(addedElementIds)) : systemReport(logStack, new SystemMetricFilters(addedElementIds));
				
				data = Merger.addElements(logStack, data, addedMetricsData, typeDesc, true);
			}
		}
		
		logStack.finishMethod();

		return data;
	}
	
	public void updateClock()
	{
		timeScale.updateClock();
	}
	
	public boolean startResizeListener()
	{
		boolean added = false;
		
		synchronized(browser)
		{
			if (!resizeListening)
			{
				browser.addControlListener(this);
				resizeListening = true;
				added = true;
			}
		}
		
		return added;
	}
	
	public boolean stopResizeListener()
	{
		boolean removed = false;
		
		synchronized(browser)
		{
			if (resizeListening)
			{
				browser.removeControlListener(this);
				resizeListening = false;
				removed = true;
			}
		}
		
		return removed;
	}
	
	// When handling changes to the size of the browser,
	// to avoid re-doing the query on every single ControlEvent,
	// we stack up the stream of ControlEvents, and only 
	// actually redraw the browser when we haven't received
	// an event for a short delay.
	// The <code>Resizing</code> class handles this. 
	public void controlMoved(ControlEvent e){}
	public void controlResized(ControlEvent e)
	{
		if (e.getSource() == browser)
		{
			if (resizing == null)
			{
				if (run != null)
					new Thread(resizing = new Resizing()).start();
			}
			else
				resizing.timestamp = System.currentTimeMillis();
		}
	}
	
	class Resizing implements Runnable
	{
		boolean useConch = false;
		boolean gotConch = false;
		long delay = 500; // All resize events are ignored until the delay between 2 consecutive events exceeds this value (milliseconds)
		long timestamp = System.currentTimeMillis();
		boolean refreshData = false;
		
		long startMaxTime = getFilterPeriodMaxTime();
		long startPeriodCount = getFilterPeriodCount();
		long startPeriodSize = getFilterPeriodSize();
		
		public void run()
		{
			try
			{
				LogStack logStack = new LogStack(StatCon.this, "GraphsAreaResizeStarted");
				
				if (useConch)
				{
					run.getCtmControllers().requestConch(logStack.methodDesc());
					gotConch = true;
				}
				
				if (initialResizeDelay >= 0)
				{
					delay = initialResizeDelay;
					initialResizeDelay = -1;
					refreshData = true;
				}
				
				while (System.currentTimeMillis() - timestamp < delay)
					Thread.sleep(delay);
				
				getDisplay().syncExec(new Resize());
			}
			catch(Exception ignore){}
			
			resizing = null;
		}
		
		class Resize implements Runnable
		{
			public void run()
			{
				LogStack logStack = new LogStack(StatCon.this, "GraphsAreaResized");
				
				try
				{
					if (refreshData)
						TestEditorPlugin.debugger.verbose(logStack.methodDesc(), "Startup (refresh data)");
					else
					{
						// Refresh the data if the time-scale has changed. 
						refreshData = startMaxTime != getFilterPeriodMaxTime() || startPeriodCount != getFilterPeriodCount() || startPeriodSize != getFilterPeriodSize();
						
						TestEditorPlugin.debugger.verbose(logStack.methodDesc(), "Time-Range " + (refreshData?"c":"unc") + "hanged (" + (refreshData?"":"don't ") + "refresh data)");
					}

					updateGraphs(logStack, refreshData, false, false);
				}
				catch (Throwable ignore){}
				
				if (gotConch)
					run.getCtmControllers().relinquishConch(logStack.methodDesc(), false);
			}
		}
	}
	
	public void configureSegments(LogStack logStack)
	{
		ArrayList<CustomSegment> selected = new ArrayList<CustomSegment>();
		
		if (getFilterBySegments())
		{
			SegmentData [] segs = parentRunWidget.getCheckedSegmentsData(logStack);

			long id = 0;
			
			for (int i=0; i<segs.length; i++)
			{
				id = segs[i].segmentId;
				Long key = new Long(id);
				CustomSegment custSeg = customSegments.get(key);
					
				if (custSeg == null)
				{
					custSeg = new CustomSegment(segs[i]);
					customSegments.put(key, custSeg);
				}
				else
					custSeg.configure(segs[i]);
				
				selected.add(custSeg);
			}
		}
		
		// Now remove any that are no no longer selected
		Enumeration<Long> keys = customSegments.keys();
		while (keys.hasMoreElements())
		{
			Long key = keys.nextElement();
			CustomSegment seg = customSegments.get(key);
			
			if (!selected.contains(seg))
			{
				seg.removeControlBars();
				customSegments.remove(key);
			}
		}
	}
	
	class CustomSegment implements ZoomControlBarListener
	{
		SegmentData data;
		ZoomImageBar bar1, bar2;
		double transposure;
		
		public CustomSegment(SegmentData data)
		{
			this.data = data;
			
			if (data.custom)
				createBars();
 		}
		
		public void configure(SegmentData data)
		{
			this.data = data;
			
			if (data.custom)
			{
				if (bar1 == null)
					createBars();
				else
				{
					long testStartTime = getRunWidget().getRun().getStartTime();
					
					bar1.setValue(testStartTime + data.startTime);
					
					if (data.finishTime > data.startTime)
					{
						if (bar2 == null)
						{
							bar2 = new ZoomImageBar(timeScale.getZoomSlider(), testStartTime + data.finishTime, finishImage, null, 12);
							bar2.setColor(getBarColor(data.componentId > 0 ? parentRunWidget.getControlColour(data.componentId, StppdbMetrics.MET_CONCURRENCY_ID) : RunWidget.testColor));
							bar2.setToolTipText(data.name);
							bar2.addZoomControlBarListener(this);
						}
						else
							bar2.setValue(testStartTime + data.finishTime);
					}
					else if (bar2 != null)
					{
						bar2.removeZoomControlBarListener(this);
						bar2.getZoomSlider().removeZoomControlBar(bar2);
						bar2 = null;
					}
						 
				}				
			}
			else
				removeControlBars();
		}
		
		private RGB getBarColor(RGB baseColor)
		{
			java.awt.Color c = new java.awt.Color(baseColor.red, baseColor.green, baseColor.blue);
			
			c = c.brighter();
			
			return new RGB(c.getRed(), c.getGreen(), c.getBlue());
		}
		
		private void createBars()
		{
			long testStartTime = getRunWidget().getRun().getStartTime();
			
			bar1 = new ZoomImageBar(timeScale.getZoomSlider(), testStartTime + data.startTime, startImage, null, 12);
			bar1.setColor(getBarColor(data.componentId > 0 ? parentRunWidget.getControlColour(data.componentId, StppdbMetrics.MET_CONCURRENCY_ID) : RunWidget.testColor));
			bar1.setToolTipText(data.name);
			bar1.addZoomControlBarListener(this);
			
			if (data.finishTime > data.startTime)
			{
				bar2 = new ZoomImageBar(timeScale.getZoomSlider(), testStartTime + data.finishTime, finishImage, null, 12);
				bar2.setColor(getBarColor(data.componentId > 0 ? parentRunWidget.getControlColour(data.componentId, StppdbMetrics.MET_CONCURRENCY_ID) : RunWidget.testColor));
				bar2.setToolTipText(data.name);
				bar2.addZoomControlBarListener(this);
			}
		}
		
		public void removeControlBars()
		{
			if (bar1 != null)
			{
				bar1.removeZoomControlBarListener(this);
				bar1.getZoomSlider().removeZoomControlBar(bar1);
				bar1 = null;
			}
			
			if (bar2 != null)
			{
				bar2.removeZoomControlBarListener(this);
				bar2.getZoomSlider().removeZoomControlBar(bar2);
				bar2 = null;
			}
		}

		public void zoomControlBarChanged(ZoomControlBarEvent event)
		{
			ZoomImageBar startBar = bar1;
			ZoomImageBar finishBar = bar2;
			
			if (finishBar != null && startBar.getValue() > finishBar.getValue())
			{
				startBar = bar2;
				finishBar = bar1;
			}
			
			double start = startBar.getValue();
			double finish = finishBar == null ? 0 : finishBar.getValue();

			if (event.finished || event.button == 0)
			{
				double minimumStart = run.getInitialisationFinishTime();
				double maximumFinish = run.getMaxMainLoopTime();
				
				if (minimumStart > 0 && maximumFinish > minimumStart)
				{
					if (!event.finished)	// User dragged the mouse
					{
						boolean startAltered = false;
						boolean finishAltered = false;
						
						if (transposure > 0)
						{
							if (event.getSource() == startBar)
							{
								finish = start + transposure;
								finishAltered = true;
							}
							else
							{
								start = finish - transposure;
								startAltered = true;
							}
						}
						
						if (start < minimumStart)
						{
							start = minimumStart;
							startAltered = true;
						}
						else if (start > maximumFinish)
						{
							start = maximumFinish;
							startAltered = true;
						}
						
						if (startAltered && transposure > 0)
						{
							finish = start + transposure;
							finishAltered = true;
						}

						if (finish > maximumFinish)
						{
							finish = maximumFinish;
							finishAltered = true;
							
							if (transposure > 0)
							{
								start = finish - transposure;
								startAltered = true;
							}
						}
						
						if (finish > 0 && finish < (start + 100))
						{
							finish = start + 100;
							finishAltered = true;
						}
						
						if (startAltered || finishAltered)
						{
							if (startAltered)
								startBar.setValue(start);
						
							if (finishAltered)
								finishBar.setValue(finish);
							
							timeScale.getZoomSlider().updateScale();
						}
					}
					else	// User released one of the mouse buttons
					{
						LogStack logStack = new LogStack(this, "zoomControlBarChanged()");
						
						CtmRun run = getRunWidget().getRun();
	
						// Convert utc to engine-time
						start -= run.getStartTime();
						if (finish > start)
							finish -= run.getStartTime();
						
						try
						{
							if (startBar != null && startBar.getImage() != startImage)
								startBar.setImage(startImage, null);
							
							if (finishBar != null && finishBar.getImage() != finishImage)
								finishBar.setImage(finishImage, null);
							
							data.startTime = (long)start;
							data.finishTime = (long)finish;
							
							getRunWidget().customiseSegment(data.segmentId, (int)start, (int)finish);
							
							browser.setText(cachedHtml = getGraphsHtml(logStack));
							
							getRunWidget().updateTable(logStack, true);
						}
						catch (Throwable t)
						{
							Debugger.showErrorDialog(getShell(), "Configure Segment", "Unexpected error setting Segment StartTime and FinishTime", t);
						}
					}
				}
			}
			else
			{
				// User pressed a mouse button down
				// Cache the transposure, if its a right-click and if there are two bars
				transposure = event.button == 1 || bar2 == null ? 0 : finish - start;	
			}
		}
	}

	public RunWidget getRunWidget()
	{
		return parentRunWidget;
	}
	
	public TimersModel getTimersModel()
	{
		return timersModel;
	}
	
	public double [] getTimeWindow()
	{
		double [] timeWindow = new double[2];
		timeWindow[0] = timeScale.getZoomSlider().getMinVisible();
		timeWindow[1] = timeScale.getZoomSlider().getMaxVisible();
		return timeWindow;
	}
	
	public long [] getNewSegmentStartFinish(LogStack logStack, boolean openSegment) throws ScapaJapiException, SCException
	{
		return timeScale.getNewSegmentStartFinish(logStack, openSegment);
	}
	
	public StppdbMetrics getReportMetrics()
	{
		StppdbMetrics metrics = new StppdbMetrics();
		
		//System.out.println(getClass().getSimpleName() + "User-Selected-Metrics - '" + parentRunWidget.getMetrics().serialise() + "'");
		
		metrics.deserialise(parentRunWidget.getMetrics(MetricsTable.GRAPH_MODE).serialise());
		
		// We'll take responsibility for calculating concurrency and throughput from the iterations and response-time metrics
		// just to take a little bit of work off the database.
		
		boolean includeIterations = false;
		boolean includeAvgResponseTime = false;
		
		if (metrics.includes(StppdbMetrics.MET_CONCURRENCY_ID))
		{
			includeIterations = true;
			includeAvgResponseTime = true;
			metrics.include(StppdbMetrics.MET_CONCURRENCY_ID, StppdbMetrics.AGG_CNT_ID, false);
		}
		if (metrics.includes(StppdbMetrics.MET_THROUGHPUT_ID))
		{
			includeIterations = true;
			includeAvgResponseTime = true;
			metrics.include(StppdbMetrics.MET_THROUGHPUT_ID, StppdbMetrics.AGG_CNT_ID, false);
		}
		
		//if (metrics.includes(StppdbMetrics.MET_RESP_TIME_ID) || metrics.includes(StppdbMetrics.MET_WAIT_TIME_ID) || metrics.includes(StppdbMetrics.MET_APIS_FAIL_ID))
		if (metrics.includesDataBasedMetrics())
			includeIterations = true;	// We rely on the iterations Cnt to identify NULL cells in the result-set
		
		if (includeIterations && !metrics.includes(StppdbMetrics.MET_ITRNS_ID, StppdbMetrics.AGG_CNT_ID))
			metrics.include(StppdbMetrics.MET_ITRNS_ID, StppdbMetrics.AGG_CNT_ID, true);

		if (includeAvgResponseTime && !metrics.includes(StppdbMetrics.MET_RESP_TIME_ID, StppdbMetrics.AGG_AVG_ID))
			metrics.include(StppdbMetrics.MET_RESP_TIME_ID, StppdbMetrics.AGG_AVG_ID, true);
		
		for (int i=0;i<unsupportedMetrics.size(); i++)
			if (metrics.includes(unsupportedMetrics.get(i)))
				metrics.metrics[metrics.getMetricIndex(unsupportedMetrics.get(i))].clear();

		for (int i=0;i<metrics.metrics.length;i++)
			for (int j=0;j<unsupportedAggregations.size(); j++)
				if (metrics.metrics[i].isChecked(unsupportedAggregations.get(j)))
					metrics.metrics[i].setCheckedAggregationId(unsupportedAggregations.get(j), false);
		
		//System.out.println(getClass().getSimpleName() + "Graphs-Report-Metrics - '" + metrics.serialise() + "'");
		
		return metrics;
	}
	
	public boolean getHighRes()
	{
		return highRes;
	}
	
	public void setHighRes(LogStack logStack, boolean highRes)
	{
		if (this.highRes != highRes)
		{
			logStack.startMethod(this, "setHighRes(" + highRes + ")");
			
			this.highRes = highRes;
			
			if (run != null)
			{
				boolean useConch = false;
				boolean gotConch = false;
				
				try
				{
					if (useConch)
					{
						run.getCtmControllers().requestConch(logStack.methodDesc());
						gotConch = true;
					}

					updateUI(logStack, true, false);
				}
				catch (Exception e)
				{
					e.printStackTrace();
				}
				
				if (gotConch)
					run.getCtmControllers().relinquishConch(logStack.methodDesc(), false);
				
				getSettings().save();
			}
			
			logStack.finishMethod();
		}
	}
	
	public boolean getShowTitles()
	{
		return showTitles;
	}
	
	public void setShowTitles(LogStack logStack, boolean showLabels)
	{
		if (this.showTitles != showLabels)
		{
			logStack.startMethod(this, "setShowTitles(" + showLabels + ")");
			
			this.showTitles = showLabels;
			
			if (run != null)
			{
				boolean useConch = false;
				boolean gotConch = false;
				
				try
				{
					if (useConch)
					{
						run.getCtmControllers().requestConch(logStack.methodDesc());
						gotConch = true;
					}

					updateUI(logStack, true, false);
				}
				catch (Exception e)
				{
					e.printStackTrace();
				}
				
				if (gotConch)
					run.getCtmControllers().relinquishConch(logStack.methodDesc(), false);
				
				getSettings().save();
			}
			
			logStack.finishMethod();
		}
	}

	public void fillContributionManager(IContributionManager manager)
	{
		if (manager == popupMenuManager)
		{
			MenuManager componentMenu = new MenuManager("Aggregation Periods");
			componentMenu.add(new ResolutionLowAction(this, "Major Ticks (low-resolution)"));
			componentMenu.add(new ResolutionHighAction(this, "All Ticks (high-resolution)"));
			manager.add(componentMenu);
			
			manager.add(new ShowTitlesAction("Show All Metric Labels", this));
			
			componentMenu = new MenuManager("Response-Time Units", "response_time_units");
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
			
			manager.add(new ShowGraphWorkingsAction(this));
		}
	}

	public String getCachedHtml()
	{
		return cachedHtml;
	}
	
	public void clear()
	{
		browser.setText("");
	}
	
	public StppdbResultSet timingsReport(LogStack logStack, IFilters filters) throws ScapaJapiException
	{
		StppdbResultSet rs = new StppdbResultSet("");
		
		if (filters.getFilterShowTimers() && filters.getFilterTimerIds().length > 0)
		{	
			ScapaJapiException exc = null;
			ScapaJapiDatabaseQueryResult query = null;
			
			try
			{
				query = doTimingsReportQuery(logStack, filters);
				rs = new StppdbResultSet(query.getFormattedResultSet("scapa"));
				//rs.debug("Timers Data");
			}
			catch(ScapaJapiException e)
			{
				exc = e;
			}
			
			CtmRun.destroyQueryResult(logStack.methodDesc(), query);
			
			if (exc != null)
				throw exc;
		}
		return rs;
	}
	
	public StppdbResultSet systemReport(LogStack logStack, IFilters filters) throws ScapaJapiException
	{
		StppdbResultSet rs = new StppdbResultSet("");
		
		if (filters.getFilterShowSystem() && filters.getFilterSystemMetricIds().length > 0)
		{	
			ScapaJapiException exc = null;
			ScapaJapiDatabaseQueryResult query = null;
			
			boolean doNew = true;
			
			if (doNew)
				
				try
				{
					StppdbPeriodicSamplesReport rep = new StppdbPeriodicSamplesReport(	null,
																						run.getRunId(),
																						parentRunWidget.getSystemMetricAggregations(AggregationsTable.GRAPH_MODE).serialise(),
																						Reports.serialiseFilters(filters.getFilterSectionTypeIds(false)),
																						"",//Reports.serialiseFilters(filters.getFilterComponentIds()),
																						Reports.serialiseFilters(filters.getFilterSystemMetricIds()),
																						filters.getFilterPeriodSize(),
																						filters.getFilterPeriodCount(),
																						filters.getFilterPeriodMaxTime(),
																						"",//Reports.serialiseFilters(filters.getFilterAgentIds()),
																						"",//Reports.serialiseFilters(filters.getFilterIterations()),
																						true,
																						false);
					
					rep.setRunStartAndLastUpdateTimes(run.getStartTime(), run.getLastUpdateTime());
					
					String sql = rep.generateSql();
					
					rs = run.stppdbQuery(logStack, null, sql, "GetGraphicalSystemMetrics");
					
					//System.out.println(sql);
					//rs.debug("System Data");
				}
				catch (SCException e)
				{
					exc = new ScapaJapiException(ScapaJapiException.ERRTYPE_INTERNAL, e);
				}
			else
				try
				{
					query = doSystemReportQuery(logStack, filters);
					rs = new StppdbResultSet(query.getFormattedResultSet("scapa"));

					//System.out.println(query.getFormattedResultSet("sql"));
					//rs.debug("System Data OLD");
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

	public String getJSONName()
	{
		return "Statistical Report JSON Resultset";
	}

	public String getJSON(LogStack logStack)
	{
		logStack.startMethod(this, "getJSON()");

		String json = "";
		ScapaJapiDatabaseQueryResult query = null;
		
		try
		{
			query = doTimingsReportQuery(logStack, this);
			json = query.getFormattedResultSet("json");
		}
		catch (Exception e){}
		
		CtmRun.destroyQueryResult(logStack.methodDesc(), query);

		logStack.finishMethod();
		
		return json;
	}
	
	public String getSQLName()
	{
		return "Statistical Report SQL Query";
	}
	
	public String getSQL(LogStack logStack) 
	{
		String sql = "";
		ScapaJapiDatabaseQueryResult query = null;

		try
		{
			query = doTimingsReportQuery(logStack, this);
			sql = query.getFormattedResultSet("sql");
		}
		catch (ScapaJapiException e){}
		
		CtmRun.destroyQueryResult(logStack.methodDesc(), query);
		
		return sql;
	}
	
	public ScapaJapiDatabaseQueryResult doTimingsReportQuery(LogStack logStack, IFilters filters) throws ScapaJapiException
	{
		return Reports.doReportQuery(logStack, run, getReportMetrics(), filters == null ? this : filters, true, false, true);
	}
	
	public String getTimingsApiDesc() throws ScapaJapiException
	{
		return Reports.describeReportQuery(run, getReportMetrics(), this, true, false, true);
	}
	
	public ScapaJapiDatabaseQueryResult doSystemReportQuery(LogStack logStack, IFilters filters) throws ScapaJapiException
	{
		return Reports.doReportQuery(logStack, run, null, filters == null ? this : filters, true, false, false);
	}

	public String getSystemApiDesc() throws ScapaJapiException
	{
		return Reports.describeReportQuery(run, null, this, true, false, false);
	}
	
	public SystemModel getSystemModel()
	{
		return samplesModel;
	}
	
	String getDisabledBackgroundColour()
	{
		String [] rgb = new String[3];
		
		rgb[0] = Integer.toHexString(TestEditorPlugin.SCAPA_DISABLED_BACKGROUND.getRed());
		rgb[1] = Integer.toHexString(TestEditorPlugin.SCAPA_DISABLED_BACKGROUND.getGreen());
		rgb[2] = Integer.toHexString(TestEditorPlugin.SCAPA_DISABLED_BACKGROUND.getBlue());
		
		for (int i=0; i<rgb.length; i++)
			if (rgb[i].length() == 1)
				rgb[i] = "0" + rgb[i];
		
		return rgb[0] + rgb[1] + rgb[2];
		
	}
	
	public ScapaDialogSettings getSettings()
	{
		return settings == null ? (settings = uniqueSettingsId == null ? new NullDialogSettings() : new ScapaDialogSettings(this, uniqueSettingsId + "\\" + getClass().getSimpleName())) : settings;
	}
	
	public void setUniqueSettingsId(String settingsId)
	{
		this.uniqueSettingsId = settingsId;
		
		settings = null;		
		getSettings().open();
	}


	public void fillContextMenu(IMenuManager manager)
	{
		fillContributionManager(manager);
	}
	
	public int[] getFilterComponentIds()
	{
		// inherit
		return parentRunWidget.getFilters().getFilterComponentIds();
	}

	public int[] getFilterSectionIds(boolean rootOnly)
	{
		// inherit
		return parentRunWidget.getFilters().getFilterSectionIds(rootOnly);
	}

	public int[] getFilterSectionTypeIds(boolean rootOnly)
	{
		// inherit
		return parentRunWidget.getFilters().getFilterSectionTypeIds(rootOnly);
	}
	
	public int[] getFilterScriptIds()
	{
		// inherit
		return parentRunWidget.getFilters().getFilterScriptIds();
	}

	public boolean getFilterBySegments()
	{
		return parentRunWidget.getFilters().getFilterBySegments();
	}

	public boolean getFilterShowTimers()
	{
		return parentRunWidget.getFilters().getFilterShowTimers();
	}

	public boolean getFilterShowSystem()
	{
		return parentRunWidget.getFilters().getFilterShowSystem();
	}
	
	public long getSelectedTimerId()
	{
		return parentRunWidget.getSelectedTimerId();
	}

	public long getSelectedSampledMetricId()
	{
		return parentRunWidget.getSelectedSampledMetricId();
	}

	public long getSelectedSystemMetricId()
	{
		return parentRunWidget.getSelectedSystemMetricId();
	}

	public String getFilterSegmentsMode()
	{
		// override
		return IFilters.PERIODIC_MODE;
	}

	public int[] getFilterSegmentIds()
	{
		// inherit
		return parentRunWidget.getFilters().getFilterSegmentIds();
	}
	
	public int getFilterPeriodSize()
	{
		// override
		return (int)(timeScale.getZoomSlider().getIncrement() * (highRes ? 1 : timeScale.getZoomSlider().getProgressionCount()));
	}

	public int getFilterPeriodCount()
	{
		// override
		// We want enough periods/ticks to cover the time-range. 

		long maxTime = getFilterPeriodMaxTime();
		long minTime = getFilterPeriodMinTime();
		
		if (maxTime > 0 && minTime > 0)
		{
			long dataRange = maxTime - minTime;
			
			int tickSize = getFilterPeriodSize();
			
			long periodCount = dataRange/tickSize;
		
			if (dataRange >= (periodCount * tickSize))
				periodCount++;
		
			return periodCount < Integer.MAX_VALUE ? (int)periodCount : Integer.MAX_VALUE;
		}
		else
			return timeScale.getZoomSlider().getTickVector().size() + 2;
	}

	public long getFilterPeriodMaxTime()
	{
		// override
		// We want the value associated with the first tick (data-point) just beyond the right-edge of the browser,
		// or, the one matching the end of the Run's data, whichever is least/earlier.
		
		long windowMax = (long)timeScale.getZoomSlider().pixel2Value(browser.getBounds().width);
		long windowMin = (long)timeScale.getZoomSlider().pixel2Value(0);
		int tickSize = getFilterPeriodSize();
		long max = windowMax;
		
		//System.out.println("Window: " + wallTimeFmt.format(windowMin) + " -> " + wallTimeFmt.format(windowMax) + "\t(" + windowMin + " -> " + windowMax + ", Tick: " + tickSize + ")");
		
		boolean addATick = true;
		
		if (run != null)
		{
			long runMax = parentRunWidget.getFiltersWidget().getRunMaxTimestamp();
			long runMin = parentRunWidget.getFiltersWidget().getRunMinTimestamp();
			
			//System.out.println("Run: " + wallTimeFmt.format(runMin) + " -> " + wallTimeFmt.format(runMax) + "\t(" + runMin + " -> " + runMax + ")");
			
			if (runMax > 0 && runMin > 0)
			{
				addATick = false;
				
				if (runMax < windowMin)
					max = windowMin;
				else if (runMax <= windowMax)
					max = runMax;
				else if (runMin < windowMax)
					addATick = true;
			}
		}
		
		max = (max/tickSize) * tickSize; 	// round down to nearest tick value
		
		if (addATick && max < windowMax)
			max += tickSize;	// add one tick to take it beyond the browser's edge.
		
		//System.out.println("PeriodMax: " + wallTimeFmt.format(max) + "\t(" + max + ")");
		
		return max;
	}
	
	public long getFilterPeriodMinTime()
	{
		// We want the value associated with the first tick (data-point) just beyond the left edge of the browser
		// or, the one matching the beginning of the Run's data, whichever is greater/later.
		
		long windowMax = (long)timeScale.getZoomSlider().pixel2Value(browser.getBounds().width);
		long windowMin = (long)timeScale.getZoomSlider().pixel2Value(0);
		int tickSize = getFilterPeriodSize();
		long min = windowMin;
		
		//System.out.println("Window: " + wallTimeFmt.format(windowMin) + " -> " + wallTimeFmt.format(windowMax) + "\t(" + windowMin + " -> " + windowMax + ", Tick: " + tickSize + ")");

		boolean removeATick = true;
		
		if (run != null)
		{
			long runMax = parentRunWidget.getFiltersWidget().getRunMaxTimestamp();
			long runMin = parentRunWidget.getFiltersWidget().getRunMinTimestamp();
			
			//System.out.println("Run: " + wallTimeFmt.format(runMin) + " -> " + wallTimeFmt.format(runMax) + "\t(" + runMin + " -> " + runMax + ")");
			
			if (runMin > 0)
			{
				removeATick = false;
				
				if (runMin > windowMax)
					min = windowMax;
				else if (runMin >= windowMin)
					min = runMin;
				else if (runMax > windowMin)
					removeATick = true;
			}
		}
		
		min = (min/tickSize) * tickSize; 	// round down to nearest tick value
		
		if (removeATick && min > windowMin)
			min -= tickSize;
		
		//System.out.println("PeriodMin: " + wallTimeFmt.format(min) + "\t(" + min + ")");
		
		return min;
	}

	public int[] getFilterTestSegmentIds()
	{ 
		//  override
		return new int[0];
	}

	public int[] getFilterComponentSegmentIds(int componentId)
	{
		// override
		return new int[0];
	}

	public int[] getFilterTimerIds()
	{
		// inherit
		return parentRunWidget.getFilters().getFilterTimerIds();
	}

	public int[] getFilterComponentTimerIds(int componentId) 
	{
		// inherit
		return parentRunWidget.getFilters().getFilterComponentTimerIds(componentId);
	}

	public int[] getFilterAgentIds()
	{
		// inherit
		return parentRunWidget.getFilters().getFilterAgentIds();
	}

	public int[] getFilterIterations()
	{
		// inherit
		return parentRunWidget.getFilters().getFilterIterations();
	}

	public int[] getFilterLogLevelIds() 
	{
		// inherit (irrelevant to StatCon currently)
		return parentRunWidget.getFilters().getFilterLogLevelIds();
	}

	public String getFilterLogString()
	{
		// inherit  (irrelevant to StatCon currently)
		return parentRunWidget.getFilters().getFilterLogString();
	}

	public int getFilterMaxLogs()
	{
		// inherit (irrelevant to StatCon currently)
		return parentRunWidget.getFilters().getFilterMaxLogs();
	}
	
	public int[] getFilterSystemMetricIds()
	{
		// inherit
		return parentRunWidget.getFilters().getFilterSystemMetricIds();
	}
	
	public void dispose()
	{
		if (browser != null && !browser.isDisposed())
		{
			browser.setText("about:blank");
			browser.dispose();
		}
		
		if (valueScales != null && !valueScales.isDisposed())
			valueScales.dispose();
		
		if (timeScale != null && !timeScale.isDisposed())
			timeScale.dispose();
		
		super.dispose();
	}
	
	private void addTimerLabelHtml(String indent, StringBuffer svgHtml, String metricId, String desc, String color, String yCalc)
	{
		svgHtml.append(indent + "// " + desc + " - Add the " + metricId + " label\n"); 
		svgHtml.append(indent + "if (showLabels != 0 || highlighted)\n");
		svgHtml.append(indent + "{\n");
		svgHtml.append(indent + "\tvar y;\n");
		svgHtml.append("\n");
		svgHtml.append(indent + "\tfor (var i=timerData.length - 1; i>=0; i--)\n");
		svgHtml.append(indent + "\t{\n");
		svgHtml.append(indent + "\t\tif (timeScale(timerData[i].Period) < (width - 230) && timerData[i][\"iterations Cnt\"] > 0)\n");
		svgHtml.append(indent + "\t\t{\n");
		svgHtml.append(indent + "\t\t\ty = " + yCalc + ";\n");
		svgHtml.append("\n");
		svgHtml.append(indent + "\t\t\tif (y < height)\n");
		svgHtml.append(indent + "\t\t\t{\n");
		svgHtml.append(indent + "\t\t\t\tvar txt = svg.append(\"text\")\n");
		svgHtml.append(indent + "\t\t\t\t\t\t\t.attr(\"x\", timeScale(timerData[i].Period))\n");
		svgHtml.append(indent + "\t\t\t\t\t\t\t.attr(\"y\", y)\n");
		svgHtml.append(indent + "\t\t\t\t\t\t\t.attr(\"dx\", -60)\n");
		svgHtml.append(indent + "\t\t\t\t\t\t\t.attr(\"dy\", -10)\n");
		svgHtml.append(indent + "\t\t\t\t\t\t\t.attr(\"stroke\", " + color + ")\n");
		svgHtml.append(indent + "\t\t\t\t\t\t\t.attr(\"font-size\", highlighted ? 16 : 14)\n");
		svgHtml.append(indent + "\t\t\t\t\t\t\t.attr(\"font-family\", \"Arial\")\n");
		svgHtml.append(indent + "\t\t\t\t\t\t\t.attr(\"font-weight\", highlighted ? \"bold\" : \"normal\")\n");
		svgHtml.append(indent + "\t\t\t\t\t\t\t.attr(\"text-anchor\", \"start\")\n");
		svgHtml.append(indent + "\t\t\t\t\t\t\t.text(timerName + \"\\\\" + desc + "\");\n");
		svgHtml.append("\n");
		svgHtml.append(indent + "\t\t\t\tvar txtRect = txt.node().getBBox();\n");
		svgHtml.append("\n");
		svgHtml.append(indent + "\t\t\t\tsvg.append(\"rect\")\n");
		svgHtml.append(indent + "\t\t\t\t\t.attr(\"x\", txtRect.x)\n");
		svgHtml.append(indent + "\t\t\t\t\t.attr(\"y\", txtRect.y)\n");
		svgHtml.append(indent + "\t\t\t\t\t.attr(\"width\", txtRect.width)\n");
		svgHtml.append(indent + "\t\t\t\t\t.attr(\"height\", txtRect.height)\n");
		svgHtml.append(indent + "\t\t\t\t\t.attr(\"fill\", \"white\")\n");
		svgHtml.append(indent + "\t\t\t\t\t.attr(\"opacity\", 0.75);\n");
		svgHtml.append("\n");
		svgHtml.append(indent + "\t\t\t\tsvg.append(\"text\")\n");
		svgHtml.append(indent + "\t\t\t\t\t.attr(\"x\", timeScale(timerData[i].Period))\n");
		svgHtml.append(indent + "\t\t\t\t\t.attr(\"y\", y)\n");
		svgHtml.append(indent + "\t\t\t\t\t.attr(\"dx\", -60)\n");
		svgHtml.append(indent + "\t\t\t\t\t.attr(\"dy\", -10)\n");
		svgHtml.append(indent + "\t\t\t\t\t.attr(\"stroke\", " + color + ")\n");
		svgHtml.append(indent + "\t\t\t\t\t.attr(\"font-size\", highlighted ? 16 : 14)\n");
		svgHtml.append(indent + "\t\t\t\t\t.attr(\"font-family\", \"Arial\")\n");
		svgHtml.append(indent + "\t\t\t\t\t.attr(\"font-weight\", highlighted ? \"bold\" : \"normal\")\n");
		svgHtml.append(indent + "\t\t\t\t\t.attr(\"text-anchor\", \"start\")\n");
		svgHtml.append(indent + "\t\t\t\t\t.text(timerName + \"\\\\" + desc + "\");\n");
		svgHtml.append("\n");
		svgHtml.append(indent + "\t\t\t\tbreak;\n");
		svgHtml.append(indent + "\t\t\t}\n");
		svgHtml.append(indent + "\t\t}\n");
		svgHtml.append(indent + "\t}\n");
		svgHtml.append(indent + "}\n");
		svgHtml.append(indent + "\n");
	}
	
	public String getGraphsHtml(LogStack logStack) throws SCException
	{
		logStack.startMethod(this, "getGraphsHtml()");
		
		boolean [] scaleShown = new boolean[Scales.SCALES_COUNT];
		double [] scaleMin = new double[Scales.SCALES_COUNT];
		double [] scaleMax = new double[Scales.SCALES_COUNT];
		String [] scaleName = new String[Scales.SCALES_COUNT];
		
		ZoomSlider slider = timeScale.getZoomSlider();
		double minTime = slider.pixel2Value(0);
		double maxTime = slider.pixel2Value(browser.getBounds().width);
		
		double indicatedValue = timeScale.getIndicatedValue();
		
		int aggregationPeriod = getFilterPeriodSize();
		
		long selectedTimerId = 0;
		long selectedSystemMetricId = 0;
		
		boolean iterationsLineFunctionCreated = false;
		boolean agentsLineFunctionCreated = false;
		
		for (int i=0; i<Scales.SCALES_COUNT; i++)
		{
			slider = valueScales.getZoomSlider(i);
			
			if (scaleShown[i] = slider != null)
			{
				scaleName[i] = (String)slider.getData();
				
				if (i == Scales.THROUGHPUT_SCALE)
				{
					// The throughput values in the result-set are in iterations per millisecond.
					String throughputPresentation = getRunWidget().getThroughputPresentation();
					int multiplier = 1000;
					
					if (throughputPresentation.equalsIgnoreCase(RunWidget.PERMIN))
						multiplier = 60 * 1000;
					else if (throughputPresentation.equalsIgnoreCase(RunWidget.PERHOUR))
						multiplier = 60 * 60 * 1000;
					
					scaleMin[i] = slider.pixel2Value(slider.getBounds().height) / multiplier;
					scaleMax[i] = slider.pixel2Value(-16) / multiplier;
				}
				else if (i == Scales.RESPONSE_TIME_SCALE)
				{
					String timingsPresentation = getRunWidget().getTimingsPresentation();
					int multiplier = 1;
					
					if (timingsPresentation.equalsIgnoreCase(RunWidget.SECS))
						multiplier = 1000;
					else if (timingsPresentation.equalsIgnoreCase(RunWidget.MINS))
						multiplier = 60 * 1000;
					else if (timingsPresentation.equalsIgnoreCase(RunWidget.HOURS))
						multiplier = 60 * 60 *1000;
					
					scaleMin[i] = slider.pixel2Value(slider.getBounds().height) * multiplier;
					scaleMax[i] = slider.pixel2Value(-16) * multiplier;
				}
				else
				{
					scaleMin[i] = slider.pixel2Value(slider.getBounds().height);
					scaleMax[i] = slider.pixel2Value(-16);
				}
			}
		}

		StringBuffer html = new StringBuffer();
		
		html.append("<!DOCTYPE html>\n");
		html.append("<meta http-equiv=\"X-UA-Compatible\" content=\"IE=9\" />\n");	// Without this line setText(getHtml()) will not render the html in the Eclipse embedded browser properly
		html.append("<html style=\"overflow:hidden;\">\n");
		html.append("\n");
		html.append("\t<head />\n");
		html.append("\n");
		html.append("\t<!-- Body tag is where we will append our SVG object -->\n");
		//html.append("\t<body style=\"margin:0;\" " + (parentRunWidget.getRunningTest() == null ? ("bgcolor=\"" + getDisabledBackgroundColour() + "\"") : "") + " />\n");
		html.append("\t<body style=\"margin:0;\" />\n");
		html.append("\n");
		html.append("\t<!-- Load in the d3 library -->\n");
		html.append("\t<!--<script src=\"https://d3js.org/d3.v5.min.js\"></script>	// Use the online version of d3 (if STPP not installed) -->\n");
		//html.append("\t<!--<script src=\"https://d3js.org/d3.v7.min.js\"></script>	// d3 version 7 doesn't work for some reason??? -->\n");
		html.append("\t<script src=\"" + Utilities.stdPath("runtime\\d3.min.js") + "\"></script>\n");
		html.append("\n");
		html.append("\t<script>\n");
		html.append("\n");
		
		html.append("\t\t// Area bounds (use the margin convention practice)\n"); 
		html.append("\t\tvar margin = {top: 0, right: 0, bottom: 0, left: 0};\n");
		html.append("\t\tvar width = document.documentElement.clientWidth - (margin.left + margin.right); // Use the window's width\n"); 
		html.append("\t\tvar height = document.documentElement.clientHeight - (margin.top + margin.bottom); // Use the window's height\n");
		html.append("\n");
		
		html.append("\t\t// Visible time range (unix time)\n");
		html.append("\t\tvar maxVisibleTime = " + maxTime + ";\n");
		html.append("\t\tvar minVisibleTime = " + minTime + ";\n");
		html.append("\n");
		
		html.append("\t\t// Create the scales.\n");
		html.append("\t\t// These convert from domain data values to (x,y) co-ordinates.\n");
		html.append("\t\t// The domain values are provided by the external scales.\n");
		html.append("\n");
		
		html.append("\t\tvar timeScale = d3.scaleLinear()\n");
		html.append("\t\t\t\t\t.range([0, width])\n");
		html.append("\t\t\t\t\t.domain([minVisibleTime, maxVisibleTime]);\n");
		html.append("\n");
		
		for (int i=0; i<Scales.SCALES_COUNT; i++)
		{
			if (scaleShown[i])
			{
				html.append("\t\tvar " + scaleName[i] + "Scale = d3.scaleLinear()\n");
				html.append("\t\t\t\t.range([height, 0])\n");
				html.append("\t\t\t\t.domain([" + scaleMin[i] + ", " + scaleMax[i] + "]);\n");
				html.append("\n");
			}
		}

		long [] segmentComponentIds = new long[0];
		
		if (getFilterBySegments())
		{
			segmentComponentIds = new long[customSegments.size()];
			
			Enumeration<Long> keys = customSegments.keys();
			
			int i=0;

			while (keys.hasMoreElements())
			{
				Long key = keys.nextElement();
				CustomSegment seg = customSegments.get(key);
				segmentComponentIds[i] = seg.data.componentId;
				
				long start = seg.data.startTime;
				long finish = seg.data.finishTime;
				
				i++;
				
				if (start > 0)
				{
					html.append("\t\tvar segmentStart" + i + " = timeScale(" + (double)(run.getStartTime() + start) + ");\n");	
					if (finish > start)
						html.append("\t\tvar segmentFinish" + i + " = timeScale(" + (double)(run.getStartTime() + finish) + ");\n");
					else
						html.append("\t\tvar segmentFinish" + i + " = maxVisibleTime + 10;\n");
					html.append("\n");
				}
			}
		}
		
		StringBuffer svgHtml = new StringBuffer();
		ArrayList<String> visibleMetricIds = new ArrayList<String>();
		
		html.append("\t\tvar indicatedPixel = timeScale(" + indicatedValue + ");\t// The pixel corresponding to the position of the indicator bar on the elapsed-time scale.\n");
		html.append("\n");
		
		html.append("\t\tvar colourData;\t// Transient variable used when creating Colours from HSL values.\n");
		html.append("\n");
		
		html.append("\t\tvar selectedTimerText = \"\";\n");
		html.append("\t\tvar selectedTimerMetric = \"\";\n");
		html.append("\t\tvar selectedSystemMetricText = \"\";\n");
		html.append("\t\tvar selectedSystemMetricMetric = \"\";\n");
		html.append("\t\tvar selectionText = \"\";\t// The text of the top-corner label.\n");
		html.append("\t\tvar selectionColour = \"black\";\t// The colour of the text of the top-corner label.\n");
		html.append("\n");
		
		if (getFilterShowTimers())
		{
			StppdbMetrics metrics = parentRunWidget.getMetrics(MetricsTable.GRAPH_MODE);
			String [] metricIds = metrics.getMetricIds();
			
			selectedTimerId = getSelectedTimerId();
			
			html.append("\t\t// ================\n");
			html.append("\t\t// TIMER METRICS\n");
			html.append("\t\t// ================\n");
			html.append("\n");

			html.append("\t\t// Create the line and area functions for Timer-Metrics (e.g. Concurrency, Response-Time, etc).\n");
			html.append("\t\t// The functions will be used to plot all the selected Timer-Metrics for each Timer in the data set\n");
			html.append("\n");
			
			for (int i=0; i<metricIds.length; i++)
			{
				String metricId = metricIds[i];
				
				String desc = "Iterations";
				String scale = "iterationsScale";
				String color = "iterationsColor";
				String width = "iterationsStrokeWidth";
				int sw = iterationsStrokeWidth;
				
				if (metricId.equalsIgnoreCase(StppdbMetrics.MET_CONCURRENCY_ID) && metrics.includes(metricId, StppdbMetrics.AGG_CNT_ID))
				{
					if (!unsupportedMetrics.contains(metricId))
					{
						visibleMetricIds.add(metricId);
						
						desc = "Calculated-Concurrency";
						scale = "concurrencyScale";
						color = "concurrencyColor";
						width = "concurrencyStrokeWidth";
						sw = concurrencyStrokeWidth;

						html.append("\t\t// " + desc + "\n");
						html.append("\t\tvar " + color + ";\t\t\t// " + desc + " Colour\n");
						html.append("\t\tvar " + width + " = " + sw + ";\t// " + desc + " Line-Width\n");
						html.append("\t\tvar " + metricId + "_Cnt_Line = d3.line()\n");
						html.append("\t\t\t\t.defined(function (d) { return  d[\"iterations Cnt\"] > 0; })\n");
						html.append("\t\t\t\t.x(function(d, i) { return timeScale(d.Period); }) // x values represent elapsed-time\n");
						html.append("\t\t\t\t.y(function(d) { return " + scale + "((d[\"" + StppdbMetrics.MET_ITRNS_ID + " Cnt\"]/" + aggregationPeriod + ") * d[\"" + StppdbMetrics.MET_RESP_TIME_ID + " Avg\"]); }) // y values represent avg concurrency per unit-time (ticks on the x-axis) - concurrency is calculated as throughput multiplied by average response-time (throughput is calculated from the iterations count; dividing it by the known aggregation period)\n");
						html.append("\t\t\t\t.curve(d3.curveMonotoneX) // apply smoothing to the line\n");
						html.append("\n");
						
						svgHtml.append("\t\t\thighlighted = lineWidthMultiplier > 1 && (selectedMetric == \"\" || selectedMetric == \"" + metricId + "\");\n");
						svgHtml.append("\n");

						svgHtml.append("\t\t\t// " + desc + " - Add the " + metricId + " Cnt line\n"); 
						svgHtml.append("\t\t\tsvg.append(\"path\")\n");
						svgHtml.append("\t\t\t\t.attr(\"fill\", \"none\")\n");
						svgHtml.append("\t\t\t\t.attr(\"stroke\", " + color + ")\n"); 
						svgHtml.append("\t\t\t\t.attr(\"stroke-width\", " + width + " * (highlighted ? lineWidthMultiplier : 1))\n");
						svgHtml.append("\t\t\t\t.attr(\"d\", " + metricId + "_Cnt_Line(timerData)); // Configure the line with the data-access-function for " + metricId + "\n"); 
						svgHtml.append("\n");
						
						String scaleCalc = scale + "((timerData[i][\"" + StppdbMetrics.MET_ITRNS_ID + " Cnt\"]/" + aggregationPeriod + ") * timerData[i][\"" + StppdbMetrics.MET_RESP_TIME_ID + " Avg\"])";
						addTimerLabelHtml("\t\t\t", svgHtml, metricId, desc, color, scaleCalc);
					}
				}
				else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_ITRNS_ID) && metrics.includes(metricId, StppdbMetrics.AGG_CNT_ID))
				{
					visibleMetricIds.add(metricId);
					
					desc = "Iterations";
					scale = "iterationsScale";
					color = "iterationsColor";
					width = "iterationsStrokeWidth";
					sw = iterationsStrokeWidth;
					
					html.append("\t\t// " + desc + "\n");
					html.append("\t\tvar " + color + ";\t\t\t// " + desc + " Colour\n");
					html.append("\t\tvar " + width + " = " + sw + ";\t// " + desc + " Line-Width\n");
					html.append("\t\tvar " + metricId + "_Cnt_Line = d3.line()\n");
					html.append("\t\t\t\t.x(function(d, i) { return timeScale(d.Period); }) // x values represent elapsed-time\n");
					html.append("\t\t\t\t.y(function(d) { return " + scale + "(d[\"" + metricId + " Cnt\"]); }) // y values represent the count of iterations per unit-time (ticks on the x-axis)\n"); 
					html.append("\t\t\t\t.curve(d3.curveMonotoneX) // apply smoothing to the line\n");
					html.append("\n");
					
					iterationsLineFunctionCreated = true;
					
					svgHtml.append("\t\t\thighlighted = lineWidthMultiplier > 1 && (selectedMetric == \"\" || selectedMetric == \"" + metricId + "\");\n");
					svgHtml.append("\n");

					svgHtml.append("\t\t\t// " + desc + " - Add the " + metricId + " Cnt line\n"); 
					svgHtml.append("\t\t\tsvg.append(\"path\")\n");
					svgHtml.append("\t\t\t\t.attr(\"fill\", \"none\")\n");
					svgHtml.append("\t\t\t\t.attr(\"stroke\", " + color + ")\n"); 
					svgHtml.append("\t\t\t\t.attr(\"stroke-width\", " + width + " * (highlighted ? lineWidthMultiplier : 1))\n");
					svgHtml.append("\t\t\t\t.attr(\"d\", " + metricId + "_Cnt_Line(timerData)); // Configure the line with the data-access-function for " + metricId + "\n"); 
					svgHtml.append("\n");
					
					String scaleCalc = scale + "(timerData[i][\"" + metricId + " Cnt\"])";
					addTimerLabelHtml("\t\t\t", svgHtml, metricId, desc, color, scaleCalc);
				}
				else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_ITRNS_FAIL_ID) && metrics.includes(metricId, StppdbMetrics.AGG_CNT_ID))
				{
					visibleMetricIds.add(metricId);
					
					desc = "Failed-Iterations";
					scale = "iterationsScale";
					color = "iterationsFailedColor";
					width = "iterationsFailedStrokeWidth";
					sw = iterationsFailedStrokeWidth;
					
					html.append("\t\t// " + desc + "\n");
					html.append("\t\tvar " + color + ";\t\t\t// " + desc + " Colour\n");
					html.append("\t\tvar " + width + " = " + sw + ";\t// " + desc + " Line-Width\n");
					html.append("\t\tvar " + metricId + "_Cnt_Line = d3.line()\n");
					html.append("\t\t\t\t.x(function(d, i) { return timeScale(d.Period); }) // x values represent elapsed-time\n");
					html.append("\t\t\t\t.y(function(d) { return " + scale + "(d[\"" + metricId + " Cnt\"]); }) // y values represent the count of failed-iterations per unit-time (ticks on the x-axis)\n"); 
					html.append("\t\t\t\t.curve(d3.curveMonotoneX) // apply smoothing to the line\n");
					html.append("\n");
					
					svgHtml.append("\t\t\thighlighted = lineWidthMultiplier > 1 && (selectedMetric == \"\" || selectedMetric == \"" + metricId + "\");\n");
					svgHtml.append("\n");
					
					svgHtml.append("\t\t\t// " + desc + " - Add the " + metricId + " Cnt line\n"); 
					svgHtml.append("\t\t\tsvg.append(\"path\")\n");
					svgHtml.append("\t\t\t\t.attr(\"fill\", \"none\")\n");
					svgHtml.append("\t\t\t\t.attr(\"stroke\", " + color + ")\n"); 
					svgHtml.append("\t\t\t\t.attr(\"stroke-width\", " + width + " * (highlighted ? lineWidthMultiplier : 1))\n");
					svgHtml.append("\t\t\t\t.attr(\"d\", " + metricId + "_Cnt_Line(timerData)); // Configure the line with the data-access-function for " + metricId + "\n"); 
					svgHtml.append("\n");
					
					String scaleCalc = scale + "(timerData[i][\"" + metricId + " Cnt\"])";
					addTimerLabelHtml("\t\t\t", svgHtml, metricId, desc, color, scaleCalc);
				}
				else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_AGNTS_ID) && metrics.includes(metricId, StppdbMetrics.AGG_CNT_ID))
				{
					visibleMetricIds.add(metricId);
					
					desc = "Agents";
					scale = "agentsScale";
					color = "agentsColor";
					width = "agentsStrokeWidth";
					sw = agentsStrokeWidth;
					
					html.append("\t\t// " + desc + "\n");
					html.append("\t\tvar " + color + ";\t\t\t// " + desc + " Colour\n");
					html.append("\t\tvar " + width + " = " + sw + ";\t// " + desc + " Line-Width\n");
					html.append("\t\tvar " + metricId + "_Cnt_Line = d3.line()\n");
					html.append("\t\t\t\t.x(function(d, i) { return timeScale(d.Period); }) // x values represent elapsed-time\n");
					html.append("\t\t\t\t.y(function(d) { return " + scale + "(d[\"" + metricId + " Cnt\"]); }) // y values represent the count of unique agents which have performed iterations per unit-time (ticks on the x-axis)\n"); 
					html.append("\t\t\t\t.curve(d3.curveMonotoneX) // apply smoothing to the line\n");
					html.append("\n");
					
					agentsLineFunctionCreated = true;
					
					svgHtml.append("\t\t\thighlighted = lineWidthMultiplier > 1 && (selectedMetric == \"\" || selectedMetric == \"" + metricId + "\");\n");
					svgHtml.append("\n");
					
					svgHtml.append("\t\t\t// " + desc + " - Add the " + metricId + " Cnt line\n"); 
					svgHtml.append("\t\t\tsvg.append(\"path\")\n");
					svgHtml.append("\t\t\t\t.attr(\"fill\", \"none\")\n");
					svgHtml.append("\t\t\t\t.attr(\"stroke\", " + color + ")\n"); 
					svgHtml.append("\t\t\t\t.attr(\"stroke-width\", " + width + " * (highlighted ? lineWidthMultiplier : 1))\n");
					svgHtml.append("\t\t\t\t.attr(\"d\", " + metricId + "_Cnt_Line(timerData)); // Configure the line with the data-access-function for " + metricId + "\n"); 
					svgHtml.append("\n");

					String scaleCalc = scale + "(timerData[i][\"" + metricId + " Cnt\"])";
					addTimerLabelHtml("\t\t\t", svgHtml, metricId, desc, color, scaleCalc);
				}
				else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_THROUGHPUT_ID) && metrics.includes(metricId, StppdbMetrics.AGG_CNT_ID))
				{
					if (!unsupportedMetrics.contains(metricId))
					{
						visibleMetricIds.add(metricId);
						
						desc = "Calculated-Throughput";
						scale = "throughputScale";
						color = "throughputColor";
						width = "throughputStrokeWidth";
						sw = throughputStrokeWidth;
		
						html.append("\t\t// " + desc + "\n");
						html.append("\t\tvar " + color + ";\t\t\t// " + desc + " Colour\n");
						html.append("\t\tvar " + width + " = " + sw + ";\t// " + desc + " Line-Width\n");
						html.append("\t\tvar " + metricId + "_Cnt_Line = d3.line()\n");
						html.append("\t\t\t\t.x(function(d, i) { return timeScale(d.Period); }) // x values represent elapsed-time\n");
						//html.append("\t\t\t\t.y(function(d) { return " + scale + "(d[\"" + metricId + " Cnt\"]); }) // set the y values for the line generator\n");
						html.append("\t\t\t\t.y(function(d) { return " + scale + "(d[\"" + StppdbMetrics.MET_ITRNS_ID + " Cnt\"]/" + aggregationPeriod + "); }) // y values represent avg throughput per unit-time (ticks on the x-axis) - throughput is calculated from the iterations count; dividing it by the known aggregation period to give a value expressed in iterations per millisecond\n");
						html.append("\t\t\t\t.curve(d3.curveMonotoneX) // apply smoothing to the line\n");
						html.append("\n");
						
						svgHtml.append("\t\t\thighlighted = lineWidthMultiplier > 1 && (selectedMetric == \"\" || selectedMetric == \"" + metricId + "\");\n");
						svgHtml.append("\n");
						
						svgHtml.append("\t\t\t// " + desc + " - Add the " + metricId + " Cnt line\n"); 
						svgHtml.append("\t\t\tsvg.append(\"path\")\n");
						svgHtml.append("\t\t\t\t.attr(\"fill\", \"none\")\n");
						svgHtml.append("\t\t\t\t.attr(\"stroke\", " + color + ")\n"); 
						svgHtml.append("\t\t\t\t.attr(\"stroke-width\", " + width + " * (highlighted ? lineWidthMultiplier : 1))\n");
						svgHtml.append("\t\t\t\t.attr(\"d\", " + metricId + "_Cnt_Line(timerData)); // Configure the line with the data-access-function for " + metricId + "\n"); 
						svgHtml.append("\n");

						String scaleCalc = scale + "(timerData[i][\"" + StppdbMetrics.MET_ITRNS_ID + " Cnt\"]/" + aggregationPeriod + ")";
						addTimerLabelHtml("\t\t\t", svgHtml, metricId, desc, color, scaleCalc);
					}
				}
				else if (metrics.includes(metricId))
				{
					scale = null;
					
					if (metricId.equalsIgnoreCase(StppdbMetrics.MET_STRT_CONC_ID))
					{
						if (!unsupportedMetrics.contains(metricId))
						{
							visibleMetricIds.add(metricId);
							
							desc = "Start-Concurrency";
							scale = "concurrencyScale";
							color = "startConcurrencyColor";
							width = "startConcurrencyStrokeWidth";
							sw = concurrencyStrokeWidth;
						}
					}
					if (metricId.equalsIgnoreCase(StppdbMetrics.MET_FINI_CONC_ID))
					{
						if (!unsupportedMetrics.contains(metricId))
						{
							visibleMetricIds.add(metricId);
							
							desc = "Monitored-Concurrency";
							scale = "concurrencyScale";
							color = "finishConcurrencyColor";
							width = "finishConcurrencyStrokeWidth";
							sw = concurrencyStrokeWidth;
						}
					}
					else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_STRT_THRU_ID))
					{
						if (!unsupportedMetrics.contains(metricId))
						{
							visibleMetricIds.add(metricId);
							
							desc = "Start-Throughput";
							scale = "throughputScale";
							color = "startThroughputColor";
							width = "startThroughputStrokeWidth";
							sw = throughputStrokeWidth;
						}
					}
					else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_FINI_THRU_ID))
					{
						if (!unsupportedMetrics.contains(metricId))
						{
							visibleMetricIds.add(metricId);
							
							desc = "Monitored-Throughput";
							scale = "throughputScale";
							color = "finishThroughputColor";
							width = "finishThroughputStrokeWidth";
							sw = throughputStrokeWidth;
						}
					}
					else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_RESP_TIME_ID))
					{
						visibleMetricIds.add(metricId);
						
						desc = "Response-Time";
						scale = "responseTimeScale";
						color = "responseTimeColor";
						width = "responseTimeStrokeWidth";
						sw = responseTimeStrokeWidth;
					}
					else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_WAIT_TIME_ID))
					{
						visibleMetricIds.add(metricId);
						
						desc = "Sleep-Time";
						scale = "responseTimeScale";
						color = "waitTimeColor";
						width = "waitTimeStrokeWidth";
						sw = waitTimeStrokeWidth;
					}
					else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_APIS_FAIL_ID))
					{
						visibleMetricIds.add(metricId);
						
						desc = "Failed-Apis";
						scale = "failedApisScale";
						color = "failedApisColor";
						width = "failedApisStrokeWidth";
						sw = failedApisStrokeWidth;
					}
					
					if (scale != null)
					{
						String max = null;
						String min = null;
						
						html.append("\t\t// " + desc + "\n");
						html.append("\t\tvar " + color + ";\t\t\t// " + desc + " Colour\n");
						html.append("\t\tvar " + width + " = " + sw + ";\t// " + desc + " Line-Width\n");
						html.append("\n");
						
						svgHtml.append("\t\t\thighlighted = lineWidthMultiplier > 1 && (selectedMetric == \"\" || selectedMetric == \"" + metricId + "\");\n");
						svgHtml.append("\n");
						
						if (metrics.includes(metricId, StppdbMetrics.AGG_MAX_ID))
						{
							html.append("\t\t// " + desc + " - Max\n");
							html.append("\t\tvar " + metricId + "_Max_Line = d3.line()\n");
							html.append("\t\t\t\t.defined(function (d) { return  d[\"iterations Cnt\"] > 0; })\n");
							html.append("\t\t\t\t.x(function(d, i) { return timeScale(d.Period); }) // x values represent elapsed-time\n");
							html.append("\t\t\t\t.y(function(d) { return " + scale + "(d[\"" + metricId + " Max\"]); }) // y values represent Max(" + metricId + ") per unit-time (ticks on the x-axis)\n"); 
							html.append("\t\t\t\t.curve(d3.curveMonotoneX) // apply smoothing to the line\n");
							html.append("\n");
							
							svgHtml.append("\t\t\t// " + desc + " - Add the " + metricId + " Max line\n"); 
							svgHtml.append("\t\t\tsvg.append(\"path\")\n");
							svgHtml.append("\t\t\t\t.attr(\"fill\", \"none\")\n");
							svgHtml.append("\t\t\t\t.attr(\"stroke\", " + color + ")\n"); 
							svgHtml.append("\t\t\t\t.attr(\"stroke-width\", 1)\n");
							svgHtml.append("\t\t\t\t.attr(\"d\", " + metricId + "_Max_Line(timerData)); // Configure the line with the data-access-function for Max(" + metricId + ")\n"); 
							svgHtml.append("\n");
							
							max = "Max";
						}
		
						if (metrics.includes(metricId, StppdbMetrics.AGG_MIN_ID))
						{
							html.append("\t\t// " + desc + " - Min\n");
							html.append("\t\tvar " + metricId + "_Min_Line = d3.line()\n");
							html.append("\t\t\t\t.defined(function (d) { return  d[\"iterations Cnt\"] > 0; })\n");
							html.append("\t\t\t\t.x(function(d, i) { return timeScale(d.Period); }) // x values represent elapsed-time\n");
							html.append("\t\t\t\t.y(function(d) { return " + scale + "(d[\"" + metricId + " Min\"]); }) // y values represent Min(" + metricId + ") per unit-time (ticks on the x-axis)\n"); 
							html.append("\t\t\t\t.curve(d3.curveMonotoneX) // apply smoothing to the line\n");
							html.append("\n");
							
							svgHtml.append("\t\t\t// " + desc + " - Add the " + metricId + " Min line\n"); 
							svgHtml.append("\t\t\tsvg.append(\"path\")\n");
							svgHtml.append("\t\t\t\t.attr(\"fill\", \"none\")\n");
							svgHtml.append("\t\t\t\t.attr(\"stroke\", " + color + ")\n");
							svgHtml.append("\t\t\t\t.attr(\"stroke-width\", 1)\n");
							svgHtml.append("\t\t\t\t.attr(\"d\", " + metricId + "_Min_Line(timerData)); // Configure the line with the data-access-function for Min(" + metricId + ")\n"); 
							svgHtml.append("\n");
	
							min = "Min";
						}
						
						boolean showAvg = false;
						
						if (showAvg = metrics.includes(metricId, StppdbMetrics.AGG_AVG_ID))
						{
							html.append("\t\t// " + desc + " - Avg\n");
							html.append("\t\tvar " + metricId + "_Avg_Line = d3.line()\n");
							html.append("\t\t\t\t.defined(function (d) { return  d[\"iterations Cnt\"] > 0; })\n");
							html.append("\t\t\t\t.x(function(d, i) { return timeScale(d.Period); }) // x values represent elapsed-time\n");
							html.append("\t\t\t\t.y(function(d) { return " + scale + "(d[\"" + metricId + " Avg\"]); }) // y values represent Avg(" + metricId + ") per unit-time (ticks on the x-axis)\n"); 
							html.append("\t\t\t\t.curve(d3.curveMonotoneX) // apply smoothing to the line\n");
							html.append("\n");
							
							if (max == null)
								max = "Avg";
							if (min == null)
								min = "Avg";
						}
		
						if (max != null && min != null && !max.equalsIgnoreCase(min))
						{
							html.append("\t\t// " + desc + " - Max/Min Area\n");
							html.append("\t\tvar " + metricId + "_Area = d3.area()\n");
							html.append("\t\t\t\t.x(function(d, i) { return timeScale(d.Period); })\n");
							html.append("\t\t\t\t.y0(function(d) { return " + scale + "(parseFloat(d[\"" + metricId + " " + max + "\"]) || 0); })\n"); 
							html.append("\t\t\t\t.y1(function(d) { return " + scale + "(parseFloat(d[\"" + metricId + " " + min + "\"]) || 0); })\n");
							html.append("\t\t\t\t.curve(d3.curveMonotoneX) // smooth the edges of the area\n");
							html.append("\n");
							
							svgHtml.append("\t\t\t// " + desc + " - Add the area between " + metricId + " max and min lines\n"); 
							svgHtml.append("\t\t\tsvg.append(\"path\")\n");
							svgHtml.append("\t\t\t\t.datum(timerData)\n");
							svgHtml.append("\t\t\t\t.attr(\"d\", " + metricId + "_Area)\n");
							svgHtml.append("\t\t\t\t.attr(\"fill\", " + color + ")\n");
							svgHtml.append("\t\t\t\t.attr(\"opacity\",\"0.15\");\n");
							svgHtml.append("\n");
						}
						
						if (showAvg)
						{
							svgHtml.append("\t\t\t// " + desc + " - Add the " + metricId + " Avg line\n"); 
							svgHtml.append("\t\t\tsvg.append(\"path\")\n");
							svgHtml.append("\t\t\t\t.attr(\"fill\", \"none\")\n");
							svgHtml.append("\t\t\t\t.attr(\"stroke\", " + color + ")\n");
							svgHtml.append("\t\t\t\t.attr(\"stroke-width\", " + width + " * (highlighted ? lineWidthMultiplier : 1))\n");
							svgHtml.append("\t\t\t\t.attr(\"d\", " + metricId + "_Avg_Line(timerData)); // Configure the line with the data-access-function for Avg(" + metricId + ")\n"); 
							svgHtml.append("\n");
							
							if (metricId.equalsIgnoreCase(StppdbMetrics.MET_RESP_TIME_ID))
							{
								svgHtml.append("\t\t\t// " + desc + " - Add a dot for each " + metricId + " Avg value\n");
								svgHtml.append("\t\t\tsvg.selectAll(\".dot\")\n");
								svgHtml.append("\t\t\t\t.data(timerData, function(d){return d;})\n");
								svgHtml.append("\t\t\t\t.enter().append(\"circle\") // Uses the enter().append() method\n");
								svgHtml.append("\t\t\t\t.filter(function(d) { return d[\"iterations Cnt\"] > 0 })\n");
								svgHtml.append("\t\t\t\t.attr(\"stroke\", \"#fff\")\n");
								svgHtml.append("\t\t\t\t.attr(\"cx\", function(d, i) { return timeScale(d.Period) })\n");
								svgHtml.append("\t\t\t\t.attr(\"cy\", function(d) { return responseTimeScale(d[\"response_time Avg\"])})\n");
								svgHtml.append("\t\t\t\t.attr(\"r\", ((" + width + " * (highlighted ? lineWidthMultiplier : 1)) / 2 ) + 2)\n");
								svgHtml.append("\t\t\t\t.on(\"mouseover\", function(a, b, c){ })\n");
								svgHtml.append("\t\t\t\t.on(\"mouseout\", function() {  })\n");
								svgHtml.append("\t\t\t\t.attr(\"fill\", responseTimeDotColor)\n");
								svgHtml.append("\n");
							}
							
							String scaleCalc = scale + "(timerData[i][\"" + metricId + " Avg\"])";
							addTimerLabelHtml("\t\t\t", svgHtml, metricId, desc, color, scaleCalc);
						}
					}
				}
			}
			
			html.append("\t\t// Timers data\n");
			html.append("\t\tvar timersData = " + timersModel.getResultSet().getJSONResultSet() + "\n");
			html.append("\n");

			html.append("\t\t// Group the data by Timer\n");
			html.append("\t\tvar timers = d3.nest()\n");
			html.append("\t\t\t\t.key(function(d) { return d.Timer; })\n");
			html.append("\t\t\t\t.entries(timersData);\n");
			html.append("\n");

			html.append("\t\t// Timers Names\n");
			html.append("\t\tvar timerNames = " + getRunWidget().getCheckedTimersNamesJSON(logStack) + "\n");
			html.append("\n");

			html.append("\t\t// Timers/Metrics Colours\n");
			html.append("\t\tvar timersColours = " + getRunWidget().getTimersColoursJSON(visibleMetricIds.toArray(new String[visibleMetricIds.size()])) + "\n");
			html.append("\n");
			
			html.append("\t\t// Selected-Timer - If a particular Timer is 'selected', then it is highlighted and brought to the fore\n");
			html.append("\t\tvar selectedTimerId = " + selectedTimerId + ";\n");
			html.append("\t\tvar selectedTimerIndex = -1;\n");
			if (selectedTimerId > 0)
			{
				html.append("\t\tselectedTimerText = \"" + parentRunWidget.getRun().helper.getTimerName(logStack, (int)selectedTimerId) + "\";\n");
				html.append("\t\tselectedTimerMetric = \"" + parentRunWidget.getSelectedTimerMetric(MetricsTable.GRAPH_MODE) + "\";\n");
			}
			html.append("\n");
			
			html.append("\t\t// Transient variables for re-use as we loop through the Timers.\n");
			html.append("\t\tvar timerData;\t\t// The entire data-set for one Timer\n");
			html.append("\t\tvar timerId;\t\t// The Timer Id as an integer\n");
			html.append("\t\tvar timerName;\t\t// The presentation name of the Timer\n");
			html.append("\t\tvar timerColours;\t// The set (array) of all metric colours for one Timer\n");
			html.append("\n");
			
			html.append("\t\t// Function draws the line-graphs for all selected Timer-Metrics for a particular Timer (identified by index).\n");
			html.append("\t\tfunction drawTimer(timerIndex, lineWidthMultiplier, showLabels, selectedMetric)\n");
			html.append("\t\t{\n");
				
			html.append("\t\t\tvar highlighted = false;\n");
			html.append("\n");
			
			html.append("\t\t\ttimerData = timers[timerIndex].values;\n");
			html.append("\t\t\ttimerId = parseInt(timerData[0].Timer);\n");
			html.append("\t\t\ttimerName = timerNames.filter(function(d) {return d.Timer == timerId })[0].name;\n");
			html.append("\t\t\ttimerColours = timersColours.filter(function(d) { return d.Timer == timerId })[0].Colours;\n");
			html.append("\n");

			if (scaleShown[Scales.CONCURRENCY_SCALE])
			{
				if (visibleMetricIds.contains(StppdbMetrics.MET_CONCURRENCY_ID))
				{
					html.append("\t\t\tcolourData = timerColours.filter(function(d) { return d.metric == \"" + StppdbMetrics.MET_CONCURRENCY_ID + "\" })[0];\n");
					html.append("\t\t\tconcurrencyColor = \"hsl(\" + colourData.hue + \", \" + colourData.sat + \"%, \" + colourData.lum + \"%)\";\n");
				}
				if (visibleMetricIds.contains(StppdbMetrics.MET_STRT_CONC_ID))
				{
					html.append("\t\t\tcolourData = timerColours.filter(function(d) { return d.metric == \"" + StppdbMetrics.MET_STRT_CONC_ID + "\" })[0];\n");
					html.append("\t\t\tstartConcurrencyColor = \"hsl(\" + colourData.hue + \", \" + colourData.sat + \"%, \" + colourData.lum + \"%)\";\n");
				}
				if (visibleMetricIds.contains(StppdbMetrics.MET_FINI_CONC_ID))
				{
					html.append("\t\t\tcolourData = timerColours.filter(function(d) { return d.metric == \"" + StppdbMetrics.MET_FINI_CONC_ID + "\" })[0];\n");
					html.append("\t\t\tfinishConcurrencyColor = \"hsl(\" + colourData.hue + \", \" + colourData.sat + \"%, \" + colourData.lum + \"%)\";\n");
				}
				html.append("\n");
			}
			
			if (scaleShown[Scales.THROUGHPUT_SCALE])
			{
				if (visibleMetricIds.contains(StppdbMetrics.MET_THROUGHPUT_ID))
				{
					html.append("\t\t\tcolourData = timerColours.filter(function(d) { return d.metric == \"" + StppdbMetrics.MET_THROUGHPUT_ID + "\" })[0];\n");
					html.append("\t\t\tthroughputColor = \"hsl(\" + colourData.hue + \", \" + colourData.sat + \"%, \" + colourData.lum + \"%)\";\n");
				}
				if (visibleMetricIds.contains(StppdbMetrics.MET_STRT_THRU_ID))
				{
					html.append("\t\t\tcolourData = timerColours.filter(function(d) { return d.metric == \"" + StppdbMetrics.MET_STRT_THRU_ID + "\" })[0];\n");
					html.append("\t\t\tstartThroughputColor = \"hsl(\" + colourData.hue + \", \" + colourData.sat + \"%, \" + colourData.lum + \"%)\";\n");
				}
				if (visibleMetricIds.contains(StppdbMetrics.MET_FINI_THRU_ID))
				{
					html.append("\t\t\tcolourData = timerColours.filter(function(d) { return d.metric == \"" + StppdbMetrics.MET_FINI_THRU_ID + "\" })[0];\n");
					html.append("\t\t\tfinishThroughputColor = \"hsl(\" + colourData.hue + \", \" + colourData.sat + \"%, \" + colourData.lum + \"%)\";\n");
				}
				html.append("\n");				
			}
			
			if (scaleShown[Scales.ITERATIONS_SCALE])
			{
				if (visibleMetricIds.contains(StppdbMetrics.MET_ITRNS_ID))
				{
					html.append("\t\t\tcolourData = timerColours.filter(function(d) { return d.metric == \"" + StppdbMetrics.MET_ITRNS_ID + "\" })[0];\n");
					html.append("\t\t\titerationsColor = \"hsl(\" + colourData.hue + \", \" + colourData.sat + \"%, \" + colourData.lum + \"%)\";\n");
				}
				if (visibleMetricIds.contains(StppdbMetrics.MET_ITRNS_FAIL_ID))
				{
					html.append("\t\t\tcolourData = timerColours.filter(function(d) { return d.metric == \"" + StppdbMetrics.MET_ITRNS_FAIL_ID + "\" })[0];\n");
					html.append("\t\t\titerationsFailedColor = \"hsl(\" + colourData.hue + \", \" + colourData.sat + \"%, \" + colourData.lum + \"%)\";\n");
				}
				html.append("\n");
			}
			
			if (scaleShown[Scales.AGENTS_SCALE] && (visibleMetricIds.contains(StppdbMetrics.MET_AGNTS_ID)))
			{
				html.append("\t\t\tcolourData = timerColours.filter(function(d) { return d.metric == \"" + StppdbMetrics.MET_AGNTS_ID + "\" })[0];\n");
				html.append("\t\t\tagentsColor = \"hsl(\" + colourData.hue + \", \" + colourData.sat + \"%, \" + colourData.lum + \"%)\";\n");
				html.append("\n");
			}

			if (scaleShown[Scales.FAILED_APIS_SCALE] && (visibleMetricIds.contains(StppdbMetrics.MET_APIS_FAIL_ID)))
			{
				html.append("\t\t\tcolourData = timerColours.filter(function(d) { return d.metric == \"" + StppdbMetrics.MET_APIS_FAIL_ID + "\" })[0];\n");
				html.append("\t\t\tfailedApisColor = \"hsl(\" + colourData.hue + \", \" + colourData.sat + \"%, \" + colourData.lum + \"%)\";\n");
				html.append("\n");
			}

			if (scaleShown[Scales.RESPONSE_TIME_SCALE])
			{
				if (visibleMetricIds.contains(StppdbMetrics.MET_RESP_TIME_ID))
				{
					html.append("\t\t\tcolourData = timerColours.filter(function(d) { return d.metric == \"" + StppdbMetrics.MET_RESP_TIME_ID + "\" })[0];\n");
					html.append("\t\t\tresponseTimeColor = \"hsl(\" + colourData.hue + \", \" + colourData.sat + \"%, \" + colourData.lum + \"%)\";\n");
					html.append("\t\t\tresponseTimeDotColor = \"hsl(\" + colourData.hue + \", \" + colourData.sat + \"%, \" + (colourData.lum * 0.85) + \"%)\";\n");
				}
				if (visibleMetricIds.contains(StppdbMetrics.MET_WAIT_TIME_ID))
				{
					html.append("\t\t\tcolourData = timerColours.filter(function(d) { return d.metric == \"" + StppdbMetrics.MET_WAIT_TIME_ID + "\" })[0];\n");
					html.append("\t\t\twaitTimeColor = \"hsl(\" + colourData.hue + \", \" + colourData.sat + \"%, \" + colourData.lum + \"%)\";\n");
				}
				html.append("\n");
			}

			html.append(svgHtml);
			
			html.append("\t\t}\n");
			html.append("\n");
			
			html.append("\t\t// Function cycles through all the Timers in the dataset, drawing appropriate lines/areas etc for each.\n");
			html.append("\t\tfunction drawTimers()\n");
			html.append("\t\t{\n");
			html.append("\t\t\tfor (var i=0; i<timers.length; i++)\n");
			html.append("\t\t\t{\n");
			html.append("\t\t\t\ttimerData = timers[i].values;\n");
			html.append("\t\t\t\ttimerId = parseInt(timerData[0].Timer);\n");
			html.append("\n");
			html.append("\t\t\t\tif (timerId == selectedTimerId)\n");
			html.append("\t\t\t\t{\n");
			html.append("\t\t\t\t\tselectedTimerIndex = i;\t// If TimerId matches selectedTimerId then note Timer's index but dont' draw it.\n");
			html.append("\n");
			html.append("\t\t\t\t\ttimerColours = timersColours.filter(function(d) { return d.Timer == timerId })[0].Colours;\n");
			html.append("\t\t\t\t\tcolourData = timerColours.filter(function(d) { return d.metric == \"\" })[0];\n");
			html.append("\t\t\t\t\tselectionText = selectedTimerText;\n");
			html.append("\t\t\t\t\tselectionColour = \"hsl(\" + colourData.hue + \", \" + colourData.sat + \"%, \" + colourData.lum + \"%)\";\n");
			html.append("\t\t\t\t}\n");
			html.append("\t\t\t\telse\n");
			html.append("\t\t\t\t\tdrawTimer(i, 1, " + (showTitles?"1":"0") + ", selectedTimerMetric);\n");
			html.append("\t\t\t}\n");
			html.append("\t\t\tif (selectedTimerIndex >= 0)\n");
			html.append("\t\t\t\tdrawTimer(selectedTimerIndex, 2, " + (showTitles?"1":"0") + ", selectedTimerMetric);\t// Draw the 'selected' Timer last (i.e. on-top)\n");
			html.append("\t\t}\n");
			html.append("\n");
		}
		
		if (getFilterShowSystem())
		{
			StppdbMetrics metrics = parentRunWidget.getSystemMetricAggregations(AggregationsTable.GRAPH_MODE);

			selectedSystemMetricId = getSelectedSampledMetricId();
			
			boolean showAvg = metrics.includes(StppdbSystemMetrics.MET_SYSTEM_ID, StppdbMetrics.AGG_AVG_ID);
			boolean showMax = metrics.includes(StppdbSystemMetrics.MET_SYSTEM_ID, StppdbMetrics.AGG_MAX_ID);
			boolean showMin = metrics.includes(StppdbSystemMetrics.MET_SYSTEM_ID, StppdbMetrics.AGG_MIN_ID);
			
			String max = null;
			String min = null;
			
			if (showMax)
				max = "Max";
			if (showAvg)
			{
				if (!showMax)
					max="Avg";
				if (!showMin)
					min="Avg";
			}
			if (showMin)
				min = "Min";
			
			html.append("\t\t// ================\n");
			html.append("\t\t// SYSTEM METRICS\n");
			html.append("\t\t// ================\n");
			html.append("\n");
			
			html.append("\t\t// Create the line and area functions for System Metrics (e.g. Perfmon etc).\n");
			html.append("\t\t// The functions will be used to plot data for each System Metric in the data set\n");
			html.append("\n");
			
			for (int i=Scales.TEST_SCALES_COUNT; i<Scales.SCALES_COUNT; i++)
			{
				if (scaleShown[i])
				{
					if (showMax)
					{
						html.append("\t\tvar " + scaleName[i] + "_Max_Line = d3.line()\n");
						html.append("\t\t\t\t.defined(function (d) { return  d[\"val Max\"] != null; })\n");
						html.append("\t\t\t\t.x(function(d, i) { return timeScale(d.Period); }) // x values represent elapsed-time\n");
						html.append("\t\t\t\t.y(function(d) { return " + scaleName[i] + "Scale(d[\"val Max\"]); }) // y values represent the system-metric values\n"); 
						html.append("\t\t\t\t.curve(d3.curveMonotoneX) // apply smoothing to the line\n");
						html.append("\n");
					}

					if (showAvg)
					{
						html.append("\t\tvar " + scaleName[i] + "_Avg_Line = d3.line()\n");
						html.append("\t\t\t\t.defined(function (d) { return  d[\"val Avg\"] != null; })\n");
						html.append("\t\t\t\t.x(function(d, i) { return timeScale(d.Period); }) // x values represent elapsed-time\n");
						html.append("\t\t\t\t.y(function(d) { return " + scaleName[i] + "Scale(d[\"val Avg\"]); }) // y values represent the system-metric values\n"); 
						html.append("\t\t\t\t.curve(d3.curveMonotoneX) // apply smoothing to the line\n");
						html.append("\n");
					}

					if (showMin)
					{
						html.append("\t\tvar " + scaleName[i] + "_Min_Line = d3.line()\n");
						html.append("\t\t\t\t.defined(function (d) { return  d[\"val Min\"] != null; })\n");
						html.append("\t\t\t\t.x(function(d, i) { return timeScale(d.Period); }) // x values represent elapsed-time\n");
						html.append("\t\t\t\t.y(function(d) { return " + scaleName[i] + "Scale(d[\"val Min\"]); }) // y values represent the system-metric values\n"); 
						html.append("\t\t\t\t.curve(d3.curveMonotoneX) // apply smoothing to the line\n");
						html.append("\n");
					}
					
					if (min != null && max != null && !min.equalsIgnoreCase(max))
					{
						html.append("\t\t// " + scaleName[i] + " - Max/Min Area\n");
						html.append("\t\tvar " + scaleName[i] + "_Area = d3.area()\n");
						html.append("\t\t\t\t.x(function(d, i) { return timeScale(d.Period); })\n");
						html.append("\t\t\t\t.y0(function(d) { return " + scaleName[i] + "Scale(parseFloat(d[\"val " + max + "\"]) || 0); })\n"); 
						html.append("\t\t\t\t.y1(function(d) { return " + scaleName[i] + "Scale(parseFloat(d[\"val " + min + "\"]) || 0); })\n");
						html.append("\t\t\t\t.curve(d3.curveMonotoneX) // smooth the edges of the area\n");
						html.append("\n");
					}
				}
			}
			
			if (metrics.includes(StppdbMetrics.MET_ITRNS_ID, StppdbMetrics.AGG_CNT_ID))
			{
				if (!iterationsLineFunctionCreated)
				{
					html.append("\t\tvar iterations_Cnt_Line = d3.line()\n");
					html.append("\t\t\t\t.defined(function (d) { return  d[\"iterations Cnt\"] != null; })\n");
					html.append("\t\t\t\t.x(function(d, i) { return timeScale(d.Period); }) // x values represent elapsed-time\n");
					html.append("\t\t\t\t.y(function(d) { return iterationsScale(d[\"iterations Cnt\"]); }) // y values represent the system-metric values\n"); 
					html.append("\t\t\t\t.curve(d3.curveMonotoneX) // apply smoothing to the line\n");
					html.append("\n");
					
					iterationsLineFunctionCreated = true;
				}
			}

			if (metrics.includes(StppdbMetrics.MET_AGNTS_ID, StppdbMetrics.AGG_CNT_ID))
			{
				if (!agentsLineFunctionCreated)
				{
					html.append("\t\tvar agents_Cnt_Line = d3.line()\n");
					html.append("\t\t\t\t.defined(function (d) { return  d[\"agents Cnt\"] != null; })\n");
					html.append("\t\t\t\t.x(function(d, i) { return timeScale(d.Period); }) // x values represent elapsed-time\n");
					html.append("\t\t\t\t.y(function(d) { return agentsScale(d[\"agents Cnt\"]); }) // y values represent the system-metric values\n"); 
					html.append("\t\t\t\t.curve(d3.curveMonotoneX) // apply smoothing to the line\n");
					html.append("\n");
					
					agentsLineFunctionCreated = true;
				}
			}


			
			html.append("\t\t// Get the System-Metrics data\n");
			html.append("\t\tvar systemData = " + samplesModel.getResultSet().getJSONResultSet() + "\n");
			html.append("\n");
			
			html.append("\t\t// Get the System-Metrics presentation settings\n");
			html.append("\t\tvar systemPresentation = " + getRunWidget().getMetricsPresentationJSON() + "\n");
			html.append("\n");
			
			html.append("\t\t// Group the data by Metric\n");
			html.append("\t\tvar metrics = d3.nest()\n");
			html.append("\t\t\t\t.key(function(d) { return d.SampledMetric; })\n");
			html.append("\t\t\t\t.entries(systemData);\n");
			html.append("\n");
			
			html.append("\t\t// Selected-System-Metric - If a particular System-Metric is 'selected', then it is highlighted and brought to the fore\n");
			html.append("\t\tvar selectedSystemMetricId = " + selectedSystemMetricId + ";\n");
			html.append("\t\tvar selectedSystemMetricIndex = -1;\n");
			if (selectedSystemMetricId > 0)
			{
				long metricId = getSelectedSystemMetricId();
				if (metricId > 0)
				{
					html.append("\t\tselectedSystemMetricText = \"" + parentRunWidget.getRun().helper.getSystemMetricName(logStack, (int)metricId) + "\";\n");
					html.append("\t\tselectedSystemMetricMetric = \"" + parentRunWidget.getSelectedSystemMetricMetric(MetricsTable.GRAPH_MODE) + "\";\n");
				}
			}
			html.append("\n");
			
			html.append("\t\t// Transient variables for re-use as we loop through the System-Metrics.\n");
			html.append("\t\tvar metricData;\t// This is the entire data-set for one Metric\n");
			html.append("\t\tvar metricId;\t// This is the SampledMetricId as an integer\n");
			html.append("\t\tvar metricPresent;\n");
			html.append("\t\tvar metricColor;\n");
			html.append("\t\tvar metricScale;\t// This is the Metric's allocated scale identifier\n");
			html.append("\t\tvar metricStrokeWidth = " + systemMetricsStrokeWidth + " ;\n");
			html.append("\t\tvar metricLabel = \"\";\n");
			html.append("\n");
			
			html.append("\t\t// Function draws the line-graph for a particular System-Metric (identified by index).\n");
			html.append("\t\tfunction drawSystemMetric(metricIndex, lineWidthMultiplier, showLabels, selectedMetric)\n");
			html.append("\t\t{\n");
			
			html.append("\t\t\tvar highlighted = false\n");
			html.append("\n");
			
			html.append("\t\t\tmetricData = metrics[metricIndex].values;\t// This is the entire data-set for one Metric\n");
			html.append("\t\t\tmetricId = parseInt(metricData[0].SampledMetric);\t// This is the SampledMetricId as an integer\n");
			html.append("\t\t\tmetricPresent = systemPresentation.filter(function(d) { return d.SampledMetric == metricId })[0];\n");
			html.append("\t\t\tmetricColor = \"hsl(\" + metricPresent.hue + \", \" + metricPresent.sat + \"%, \" + metricPresent.lum + \"%)\";\n");
			html.append("\t\t\tmetricScale = metricPresent.scale;\t// This is the Metric's allocated scale identifier\n");
			html.append("\t\t\tmetricLabel = metricPresent.name;\t// This is the Metric's allocated name\n");
			html.append("\n");
			
			boolean started = false;
			for (int i=Scales.TEST_SCALES_COUNT; i<Scales.SCALES_COUNT; i++)
			{
				if (scaleShown[i])
				{
					if (!started)
					{
						html.append("\t\t\thighlighted = lineWidthMultiplier > 1 && (selectedMetric == \"\" || selectedMetric == \"val\");\n");
						html.append("\n");
					}
					
					html.append("\t\t\t" + (started ? "else ":"") + "if (metricScale==\"" + scaleName[i] + "\")\n");
					html.append("\t\t\t{\n");

					if (showMax)
					{
						html.append("\t\t\t\tsvg.append(\"path\")\n");
						html.append("\t\t\t\t\t.attr(\"fill\", \"none\")\n");
						html.append("\t\t\t\t\t.attr(\"stroke\", metricColor)\n");
						html.append("\t\t\t\t\t.attr(\"stroke-width\", 1)\n");
						html.append("\t\t\t\t\t.attr(\"d\", " + scaleName[i] + "_Max_Line(metricData)); // Configure the line with the data-access-function for metric value\n");
						html.append("\n");
					}

					if (showMin)
					{
						html.append("\t\t\t\tsvg.append(\"path\")\n");
						html.append("\t\t\t\t\t.attr(\"fill\", \"none\")\n");
						html.append("\t\t\t\t\t.attr(\"stroke\", metricColor)\n");
						html.append("\t\t\t\t\t.attr(\"stroke-width\", 1)\n");
						html.append("\t\t\t\t\t.attr(\"d\", " + scaleName[i] + "_Min_Line(metricData)); // Configure the line with the data-access-function for metric value\n");
						html.append("\n");
					}
					
					if (showAvg)
					{
						html.append("\t\t\t\tsvg.append(\"path\")\n");
						html.append("\t\t\t\t\t.attr(\"fill\", \"none\")\n");
						html.append("\t\t\t\t\t.attr(\"stroke\", metricColor)\n");
						html.append("\t\t\t\t\t.attr(\"stroke-width\", metricStrokeWidth * (highlighted ? lineWidthMultiplier : 1))\n");
						html.append("\t\t\t\t\t.attr(\"d\", " + scaleName[i] + "_Avg_Line(metricData)); // Configure the line with the data-access-function for metric value\n");
						html.append("\n");
						
						html.append("\t\t\t\t// Add a dot for each system-metric Avg value\n");
						html.append("\t\t\t\tsvg.selectAll(\".dot\")\n");
						html.append("\t\t\t\t\t.data(metricData, function(d){return d;})\n");
						html.append("\t\t\t\t\t.enter().append(\"circle\") // Uses the enter().append() method\n");
						html.append("\t\t\t\t\t.filter(function(d) { return d[\"val Avg\"] != null })\n");
						html.append("\t\t\t\t\t.attr(\"stroke\", \"#fff\")\n");
						html.append("\t\t\t\t\t.attr(\"cx\", function(d, i) { return timeScale(d.Period) })\n");
						html.append("\t\t\t\t\t.attr(\"cy\", function(d) { return " + scaleName[i] + "Scale(d[\"val Avg\"])})\n");
						html.append("\t\t\t\t\t.attr(\"r\", ((metricStrokeWidth * (highlighted ? lineWidthMultiplier : 1)) / 2) + 2)\n");
						html.append("\t\t\t\t\t.on(\"mouseover\", function(a, b, c){ })\n");
						html.append("\t\t\t\t\t.on(\"mouseout\", function() {  })\n");
						html.append("\t\t\t\t\t.attr(\"fill\", metricColor);\n");
						html.append("\n");
						
						html.append("\t\t\t\tif (showLabels != 0 || highlighted)\n");
						html.append("\t\t\t\t\tfor (var i=metricData.length - 1; i>=0; i--)\n");
						html.append("\t\t\t\t\t\tif (metricData[i][\"val Avg\"] != null && " + scaleName[i] + "Scale(metricData[i][\"val Avg\"]) < height && timeScale(metricData[i].Period) < (width - 230))\n");
						html.append("\t\t\t\t\t\t{\n");
						
						html.append("\t\t\t\t\t\t\tvar txt = svg.append(\"text\")\n");
						html.append("\t\t\t\t\t\t\t\t.attr(\"x\", timeScale(metricData[i].Period))\n");
						html.append("\t\t\t\t\t\t\t\t.attr(\"y\", " + scaleName[i] + "Scale(metricData[i][\"val Avg\"]))\n");
						html.append("\t\t\t\t\t\t\t\t.attr(\"dx\", -60)\n");
						html.append("\t\t\t\t\t\t\t\t.attr(\"dy\", -10)\n");
						html.append("\t\t\t\t\t\t\t\t.attr(\"stroke\", metricColor)\n");
						html.append("\t\t\t\t\t\t\t\t.attr(\"font-size\", highlighted ? 16 : 14)\n");
						html.append("\t\t\t\t\t\t\t\t.attr(\"font-family\", \"Arial\")\n");
						html.append("\t\t\t\t\t\t\t\t.attr(\"font-weight\", highlighted ? \"bold\" : \"normal\")\n");
						html.append("\t\t\t\t\t\t\t\t.attr(\"text-anchor\", \"start\")\n");
						html.append("\t\t\t\t\t\t\t\t.text(metricLabel);\n");
						html.append("\n");
						
						html.append("\t\t\t\t\t\t\tvar txtRect = txt.node().getBBox();\n");
						html.append("\n");
						
						html.append("\t\t\t\t\t\t\tsvg.append(\"rect\")\n");
						html.append("\t\t\t\t\t\t\t\t.attr(\"x\", txtRect.x)\n");
						html.append("\t\t\t\t\t\t\t\t.attr(\"y\", txtRect.y)\n");
						html.append("\t\t\t\t\t\t\t\t.attr(\"width\", txtRect.width)\n");
						html.append("\t\t\t\t\t\t\t\t.attr(\"height\", txtRect.height)\n");
						html.append("\t\t\t\t\t\t\t\t.attr(\"fill\", \"white\")\n");
						html.append("\t\t\t\t\t\t\t\t.attr(\"opacity\", 0.75);\n");
						html.append("\n");
						
						html.append("\t\t\t\t\t\t\tsvg.append(\"text\")\n");
						html.append("\t\t\t\t\t\t\t\t.attr(\"x\", timeScale(metricData[i].Period))\n");
						html.append("\t\t\t\t\t\t\t\t.attr(\"y\", " + scaleName[i] + "Scale(metricData[i][\"val Avg\"]))\n");
						html.append("\t\t\t\t\t\t\t\t.attr(\"dx\", -60)\n");
						html.append("\t\t\t\t\t\t\t\t.attr(\"dy\", -10)\n");
						html.append("\t\t\t\t\t\t\t\t.attr(\"stroke\", metricColor)\n");
						html.append("\t\t\t\t\t\t\t\t.attr(\"font-size\", highlighted ? 16 : 14)\n");
						html.append("\t\t\t\t\t\t\t\t.attr(\"font-family\", \"Arial\")\n");
						html.append("\t\t\t\t\t\t\t\t.attr(\"font-weight\", highlighted ? \"bold\" : \"normal\")\n");
						html.append("\t\t\t\t\t\t\t\t.attr(\"text-anchor\", \"start\")\n");
						html.append("\t\t\t\t\t\t\t\t.text(metricLabel);\n");
						html.append("\n");
						
						html.append("\t\t\t\t\t\t\tbreak;\n");
						html.append("\t\t\t\t\t\t}\n");
					}
					
					if (min != null && max != null && !min.equalsIgnoreCase(max))
					{
						html.append("\t\t\t// " + scaleName[i] + " - Add the area between " + scaleName[i] + " max and min lines\n"); 
						html.append("\t\t\tsvg.append(\"path\")\n");
						html.append("\t\t\t\t.datum(metricData)\n");
						html.append("\t\t\t\t.attr(\"d\", " + scaleName[i] + "_Area)\n");
						html.append("\t\t\t\t.attr(\"fill\", metricColor)\n");
						html.append("\t\t\t\t.attr(\"opacity\",\"0.15\");\n");
						html.append("\n");
					}

					
					html.append("\t\t\t}\n");

					started = true;
				}
			}
			
			if (metrics.includes(StppdbMetrics.MET_ITRNS_ID, StppdbMetrics.AGG_CNT_ID) && iterationsLineFunctionCreated)
			{
				html.append("\t\t\thighlighted = lineWidthMultiplier > 1 && (selectedMetric == \"\" || selectedMetric == \"iterations\");\n");
				html.append("\n");
				
				html.append("\t\t\tsvg.append(\"path\")\n");
				html.append("\t\t\t\t.attr(\"fill\", \"none\")\n");
				html.append("\t\t\t\t.attr(\"stroke\", metricColor)\n");
				html.append("\t\t\t\t.attr(\"stroke-width\", " + iterationsStrokeWidth + ")\n");
				html.append("\t\t\t\t.attr(\"d\", iterations_Cnt_Line(metricData)); // Configure the line with the data-access-function for metric value\n");
				html.append("\n");
				
				html.append("\t\t\t\tif (showLabels != 0 || highlighted)\n");
				html.append("\t\t\t\t\tfor (var i=metricData.length - 1; i>=0; i--)\n");
				html.append("\t\t\t\t\t\tif (metricData[i][\"iterations Cnt\"] != null && iterationsScale(metricData[i][\"iterations Cnt\"]) < height && timeScale(metricData[i].Period) < (width - 230))\n");
				html.append("\t\t\t\t\t\t{\n");
				
				html.append("\t\t\t\t\t\t\tvar txt = svg.append(\"text\")\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"x\", timeScale(metricData[i].Period))\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"y\", iterationsScale(metricData[i][\"iterations Cnt\"]))\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"dx\", -60)\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"dy\", -10)\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"stroke\", metricColor)\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"font-size\", highlighted ? 16 : 14)\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"font-family\", \"Arial\")\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"font-weight\", highlighted ? \"bold\" : \"normal\")\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"text-anchor\", \"start\")\n");
				html.append("\t\t\t\t\t\t\t\t.text(metricLabel + \"\\\\Samples\");\n");
				html.append("\n");
				
				html.append("\t\t\t\t\t\t\tvar txtRect = txt.node().getBBox();\n");
				html.append("\n");
				
				html.append("\t\t\t\t\t\t\tsvg.append(\"rect\")\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"x\", txtRect.x)\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"y\", txtRect.y)\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"width\", txtRect.width)\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"height\", txtRect.height)\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"fill\", \"white\")\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"opacity\", 0.75);\n");
				html.append("\n");
				
				html.append("\t\t\t\t\t\t\tsvg.append(\"text\")\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"x\", timeScale(metricData[i].Period))\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"y\", iterationsScale(metricData[i][\"iterations Cnt\"]))\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"dx\", -60)\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"dy\", -10)\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"stroke\", metricColor)\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"font-size\", highlighted ? 16 : 14)\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"font-family\", \"Arial\")\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"font-weight\", highlighted ? \"bold\" : \"normal\")\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"text-anchor\", \"start\")\n");
				html.append("\t\t\t\t\t\t\t\t.text(metricLabel + \"\\\\Samples\");\n");
				html.append("\n");
				
				html.append("\t\t\t\t\t\t\tbreak;\n");
				html.append("\t\t\t\t\t\t}\n");
			}

			if (metrics.includes(StppdbMetrics.MET_AGNTS_ID, StppdbMetrics.AGG_CNT_ID) && agentsLineFunctionCreated)
			{
				html.append("\t\t\thighlighted = lineWidthMultiplier > 1 && (selectedMetric == \"\" || selectedMetric == \"agents\");\n");
				html.append("\n");
				
				html.append("\t\t\tsvg.append(\"path\")\n");
				html.append("\t\t\t\t.attr(\"fill\", \"none\")\n");
				html.append("\t\t\t\t.attr(\"stroke\", metricColor)\n");
				html.append("\t\t\t\t.attr(\"stroke-width\", " + agentsStrokeWidth + ")\n");
				html.append("\t\t\t\t.attr(\"d\", agents_Cnt_Line(metricData)); // Configure the line with the data-access-function for metric value\n");
				html.append("\n");
				
				html.append("\t\t\t\tif (showLabels != 0 || highlighted)\n");
				html.append("\t\t\t\t\tfor (var i=metricData.length - 1; i>=0; i--)\n");
				html.append("\t\t\t\t\t\tif (metricData[i][\"agents Cnt\"] != null && agentsScale(metricData[i][\"agents Cnt\"]) < height && timeScale(metricData[i].Period) < (width - 230))\n");
				html.append("\t\t\t\t\t\t{\n");
				
				html.append("\t\t\t\t\t\t\tvar txt = svg.append(\"text\")\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"x\", timeScale(metricData[i].Period))\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"y\", agentsScale(metricData[i][\"agents Cnt\"]))\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"dx\", -60)\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"dy\", -10)\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"stroke\", metricColor)\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"font-size\", highlighted ? 16 : 14)\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"font-family\", \"Arial\")\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"font-weight\", highlighted ? \"bold\" : \"normal\")\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"text-anchor\", \"start\")\n");
				html.append("\t\t\t\t\t\t\t\t.text(metricLabel + \"\\\\Agents\");\n");
				html.append("\n");
				
				html.append("\t\t\t\t\t\t\tvar txtRect = txt.node().getBBox();\n");
				html.append("\n");
				
				html.append("\t\t\t\t\t\t\tsvg.append(\"rect\")\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"x\", txtRect.x)\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"y\", txtRect.y)\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"width\", txtRect.width)\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"height\", txtRect.height)\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"fill\", \"white\")\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"opacity\", 0.75);\n");
				html.append("\n");
				
				html.append("\t\t\t\t\t\t\tsvg.append(\"text\")\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"x\", timeScale(metricData[i].Period))\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"y\", agentsScale(metricData[i][\"agents Cnt\"]))\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"dx\", -60)\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"dy\", -10)\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"stroke\", metricColor)\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"font-size\", highlighted ? 16 : 14)\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"font-family\", \"Arial\")\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"font-weight\", highlighted ? \"bold\" : \"normal\")\n");
				html.append("\t\t\t\t\t\t\t\t.attr(\"text-anchor\", \"start\")\n");
				html.append("\t\t\t\t\t\t\t\t.text(metricLabel + \"\\\\Agents\");\n");
				html.append("\n");
				
				html.append("\t\t\t\t\t\t\tbreak;\n");
				html.append("\t\t\t\t\t\t}\n");
			}

			html.append("\t\t}\n");
			html.append("\n");
			
			html.append("\t\t// Function cycles through all the System-Metrics in the dataset, drawing appropriate lines/areas etc for each.\n");
			html.append("\t\tfunction drawSystemMetrics()\n");
			html.append("\t\t{\n");
			html.append("\t\t\tfor (var i=0; i<metrics.length; i++)\n");
			html.append("\t\t\t{\n");
			html.append("\t\t\t\tmetricData = metrics[i].values;\n");
			html.append("\t\t\t\tmetricId = parseInt(metricData[0].SampledMetric);\n");
			html.append("\n");
			html.append("\t\t\t\tif (metricId == selectedSystemMetricId)\n");
			html.append("\t\t\t\t{\n");
			html.append("\t\t\t\t\tselectedSystemMetricIndex = i;\t// Take note of index of selected Timer. Don't draw it.\n");
			html.append("\n");
			html.append("\t\t\t\t\tmetricPresent = systemPresentation.filter(function(d) { return d.SampledMetric == metricId })[0];\n");
			html.append("\t\t\t\t\tselectionText = selectedSystemMetricText;\n");
			html.append("\t\t\t\t\tselectionColour = \"hsl(\" + metricPresent.hue + \", \" + metricPresent.sat + \"%, \" + metricPresent.lum + \"%)\";\n");
			html.append("\t\t\t\t}\n");
			html.append("\t\t\t\telse\n");
			html.append("\t\t\t\t\tdrawSystemMetric(i, 1, " + (showTitles ? "1" : "0") + ", selectedSystemMetricMetric);\n");
			html.append("\t\t\t}\n");
			html.append("\t\t\tif (selectedSystemMetricIndex >= 0)\n");
			html.append("\t\t\t\tdrawSystemMetric(selectedSystemMetricIndex, 3, " + (showTitles ? "1" : "0") + ", selectedSystemMetricMetric);\t// If a selected Timer was found draw it last, i.e. on-top.\n");
			html.append("\t\t}\n");
			html.append("\n");
		}
		
		html.append("\t\t// Create the svg object on the page body\n");
		html.append("\t\tvar svg = d3.select(\"body\").append(\"svg\")\n");
		html.append("\t\t\t\t.attr(\"width\", width + margin.left)\n");
		html.append("\t\t\t\t.attr(\"height\", height + margin.top)\n");
		html.append("\t\t\t\t.append(\"g\");\n");
		//html.append("\t\t\t\t.attr(\"transform\", \"translate(\" + margin.left + \",\" + margin.top + \")\");\n");
		html.append("\n");
		
		html.append("\t\t// ================\n");
		html.append("\t\t// MAIN START\n");
		html.append("\t\t// ================\n");
		html.append("\t\t// This point is really the start of the main procedural logic for this Script\n");
		html.append("\n");
		
		for (int i=0; i<segmentComponentIds.length; i++)
		{
			RGB color = RunWidget.testColor;//.new RGB(0,0,255);
			
			long componentId = segmentComponentIds[i];//run.helper.getSegmentComponent(id);
			
			if (componentId > 0)
				color = parentRunWidget.getControlColour(componentId, StppdbMetrics.MET_RESP_TIME_ID);
			
			String rgb = "\"rgb(" + color.red + "," + color.green + "," + color.blue + ")\"";
			
			html.append("\t\t// Create filled rectangle for Segment " + (i+1) + "\n");
			html.append("\t\tsvg.append(\"rect\")\n");
			html.append("\t\t\t\t.attr(\"x\", segmentStart" + (i+1) + ")\n");
			html.append("\t\t\t\t.attr(\"y\", -10)\n");
			html.append("\t\t\t\t.attr(\"width\", segmentFinish" + (i+1) + " - segmentStart" + (i+1) + ")\n");
			html.append("\t\t\t\t.attr(\"height\", height + 20)\n");
			html.append("\t\t\t\t.attr(\"fill\", " + rgb + ")\n");
			html.append("\t\t\t\t.attr(\"fill-opacity\", 0.08)\n");
			html.append("\t\t\t\t.attr(\"stroke\", \"gray\")\n");
			html.append("\t\t\t\t.attr(\"stroke-width\", 1);\n");
			html.append("\n");
		}
		
		if (indicatedValue > 0)
		{
			html.append("\t\t// Create vertical line showing the indicated position\n");
			html.append("\t\tsvg.append(\"line\")\n");
			html.append("\t\t\t\t.attr(\"x1\", indicatedPixel)\n");
			html.append("\t\t\t\t.attr(\"y1\", 0)\n");
			html.append("\t\t\t\t.attr(\"x2\", indicatedPixel)\n");
			html.append("\t\t\t\t.attr(\"y2\", height - margin.top - margin.bottom)\n");
			html.append("\t\t\t\t.attr(\"fill\", \"none\")\n");
			html.append("\t\t\t\t.attr(\"stroke\", \"gray\")\n");
			html.append("\t\t\t\t.attr(\"stroke-width\", 1);\n");
			html.append("\n");
		}

		if (selectedSystemMetricId > 0 && selectedTimerId <= 0)
		{
			if (getFilterShowTimers())
			{
				html.append("\t\tdrawTimers();\n");
				html.append("\n");
			}
			if (getFilterShowSystem() && getFilterSystemMetricIds().length > 0)
			{
				html.append("\t\tdrawSystemMetrics();\n");
				html.append("\n");
			}
		}
		else
		{
			if (getFilterShowSystem() && getFilterSystemMetricIds().length > 0)
			{
				html.append("\t\tdrawSystemMetrics();\n");
				html.append("\n");
			}
			if (getFilterShowTimers())
			{
				html.append("\t\tdrawTimers();\n");
				html.append("\n");
			}
		}	

		/*
		html.append("\t\tsvg.append(\"text\")\n");
		html.append("\t\t\t.attr(\"x\", width - 30)\n");
		html.append("\t\t\t.attr(\"y\", 30)\n");
		html.append("\t\t\t.attr(\"text-anchor\", \"end\")\n");
		html.append("\t\t\t.attr(\"fill\", selectionColour)\n");
		html.append("\t\t\t.text(selectionText);\n");
		html.append("\n");
		*/

		html.append("\t</script>\n");
		html.append("\n");
		html.append("</html>");
		
		logStack.finishMethod();
		
		return html.toString();
	}
	
	class TimeWindowFilters extends FiltersAdapter
	{
		long periodMaxTime;
		int periodCount;
		
		public TimeWindowFilters(long periodMaxTime, int periodCount)
		{
			super(StatCon.this);

			this.periodMaxTime = periodMaxTime;
			this.periodCount = periodCount;
		}
		
		public long getFilterPeriodMaxTime()
		{
			return periodMaxTime;
		}

		public int getFilterPeriodCount()
		{
			return periodCount;
		}
	}
	
	class TimerFilters extends FiltersAdapter
	{
		int [] timerIds;
		
		public TimerFilters(ArrayList<Integer> timers)
		{
			super(StatCon.this);

			this.timerIds = new int[timers.size()];
			
			for (int i=0; i<timerIds.length; i++)
				timerIds[i] = timers.get(i).intValue();
		}
		
		public int [] getFilterTimerIds()
		{
			return timerIds;
		}
	}
	
	class SystemMetricFilters extends FiltersAdapter
	{
		int [] metricIds;
		
		public SystemMetricFilters(ArrayList<Integer> metrics)
		{
			super(StatCon.this);

			this.metricIds = new int[metrics.size()];
			
			for (int i=0; i<metricIds.length; i++)
				metricIds[i] = metrics.get(i).intValue();
		}
		
		public int [] getFilterSystemMetricIds()
		{
			return metricIds;
		}
	}
}
