package com.scapatech.testeditor.widgets.controllers.runwidget.statcon;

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
import com.scapatech.japi.ScapaJapiDatabaseQueryResult;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.Reports;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.SystemModel;
import com.scapatech.testeditor.widgets.controllers.runwidget.TimersModel;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IFilters;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IShowJSON;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IShowSQL;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.ResolutionHighAction;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.ResolutionLowAction;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.ShowGraphWorkingsAction;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.ThroughputPresentationAction;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.TimingsPresentationAction;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.segments.SegmentData;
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

public class StatCon extends Composite implements ControlListener, IFilters, IShowSQL, IShowJSON, IDialogSettingsProvider
{
	public static final String HIGH_RES = "high_resolution";
	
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
	
	boolean highRes = true;
	
	transient Resizing resizing = null;
	transient ControlListener controlListener;
	
	ScapaDialogSettings settings;
	String uniqueSettingsId;
	
	Hashtable<Long, CustomSegment> customSegments = new Hashtable<Long, CustomSegment>();
	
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
	}
	
	public void getDialogSettings(IDialogSettings settings)
	{
		settings.put(HIGH_RES, highRes);
	}

	public void putDialogSettings(IDialogSettings settings)
	{
		highRes = ScapaDialogSettings.getBoolean(settings, HIGH_RES, highRes);
	}
	
	public void setRun(CtmRun run) throws ZoomSliderConfigurationException
	{
		this.run = run;
		
		setUniqueSettingsId(run.getUniqueSettingsId());
		
		valueScales.setRun(run);
		timeScale.setRun(run);
	}
	
	public void updateUI(boolean refreshReport, boolean automatic) throws ScapaJapiException, SCException, ZoomSliderConfigurationException
	{
		boolean scalesChanged = valueScales.updateUI();	// 
		
		if (browser != null && !browser.getBounds().isEmpty())
		{
			if (refreshReport)
			{
				if (automatic)
					timeScale.configure(true);
				
				timersModel = new TimersModel(run, parentRunWidget, getReportMetrics(), this, timingsReport(), true);
				
				samplesModel = new SystemModel(run, parentRunWidget, this, systemReport(), true);
			}
			
			if (!automatic)
				if (valueScales.updateUnits())
					scalesChanged = true;

			if (valueScales.setDataRanges())
				scalesChanged = true;
			
			if (scalesChanged)
				scalesChanged();

			configureSegments();
			
			updateGraphs();
			
			valueScales.configureIndicators(timeScale.getIndicatedValue(), getFilterPeriodSize());
			
			valueScales.configureControls();
		}
	}
	
	public void updateGraphs() throws SCException
	{
		browser.setText(cachedHtml = getGraphsHtml());
	}
	
	public void updateUnits()
	{
		if (valueScales.updateUnits())
			scalesChanged();
	}
	
	private void scalesChanged()
	{
		browser.removeControlListener(this);
		
		layout(true);
		
		timeScale.positionIndicatorBar();
		
		browser.addControlListener(this);
	}
	
	public void configureSegments()
	{
		ArrayList<CustomSegment> selected = new ArrayList<CustomSegment>();
		
		if (getFilterBySegments())
		{
			SegmentData [] segs = parentRunWidget.getCheckedSegmentsData();
			
			//int [] segmentIds = statCon.getFilterCustomSegmentIds();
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
							
							browser.setText(cachedHtml = getGraphsHtml());
							
							getRunWidget().updateTable(true);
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
	
	public long [] getNewSegmentStartFinish(boolean openSegment) throws ScapaJapiException, SCException
	{
		return timeScale.getNewSegmentStartFinish(openSegment);
	}
	
	public StppdbMetrics getReportMetrics()
	{
		StppdbMetrics metrics = new StppdbMetrics();
		
		//System.out.println(getClass().getSimpleName() + "User-Selected-Metrics - '" + parentRunWidget.getMetrics().serialise() + "'");
		
		metrics.deserialise(parentRunWidget.getMetrics().serialise());
		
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
	
	public void setHighRes(boolean highRes)
	{
		if (this.highRes != highRes)
		{
			this.highRes = highRes;
			
			if (run != null)
			{
				String methodDesc = getClass().getSimpleName() + ".setHighRes(" + highRes + ")";
				boolean useConch = false;
				boolean gotConch = false;
				
				try
				{
					if (useConch)
					{
						run.getCtmControllers().requestConch(methodDesc);
						gotConch = true;
					}

					updateUI(true, false);
				}
				catch (Exception e)
				{
					e.printStackTrace();
				}
				
				if (gotConch)
					run.getCtmControllers().relinquishConch(methodDesc, false);
				
				getSettings().save();
			}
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
	
	public StppdbResultSet timingsReport() throws ScapaJapiException
	{
		StppdbResultSet rs = new StppdbResultSet("");
		
		if (getFilterShowTimers() && getFilterTimerIds().length > 0)
		{	
			ScapaJapiDatabaseQueryResult query = doTimingsReportQuery();
			rs = new StppdbResultSet(query.getFormattedResultSet("scapa"));
			query.destroy();
			
			/*
			try
			{
				System.out.println(getClass().getSimpleName() + ".timingsReport");
				System.out.println("============================");
				System.out.println(rs.getFormattedResultSet("csv"));
				System.out.println("");
			}
			catch (SCException e)
			{
				e.printStackTrace();
			}
			*/
		}
		return rs;
	}
	
	public StppdbResultSet systemReport() throws ScapaJapiException
	{
		StppdbResultSet rs = new StppdbResultSet("");
		
		if (getFilterShowSystem() && getFilterMetricIds().length > 0)
		{	
			ScapaJapiDatabaseQueryResult query = doSystemReportQuery();
			rs = new StppdbResultSet(query.getFormattedResultSet("scapa"));
			query.destroy();
		}
		return rs;
	}

	public String getJSONName()
	{
		return "Statistical Report JSON Resultset";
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
		catch (Exception e)
		{
			return "";
		}
	}
	
	public String getSQLName()
	{
		return "Statistical Report SQL Query";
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
	
	public ScapaJapiDatabaseQueryResult doTimingsReportQuery() throws ScapaJapiException
	{
		return Reports.doReportQuery(run, getReportMetrics(), this, true, false, true);
	}
	
	public String getTimingsApiDesc() throws ScapaJapiException
	{
		return Reports.describeReportQuery(run, getReportMetrics(), this, true, false, true);
	}
	
	public ScapaJapiDatabaseQueryResult doSystemReportQuery() throws ScapaJapiException
	{
		return Reports.doReportQuery(run, null, this, true, false, false);
	}

	public String getSystemApiDesc() throws ScapaJapiException
	{
		return Reports.describeReportQuery(run, null, this, true, false, false);
	}
	
	public SystemModel getSystemModel()
	{
		return samplesModel;
	}
	
	public String getGraphsHtml() throws SCException
	{
		boolean [] scaleShown = new boolean[Scales.SCALES_COUNT];
		double [] scaleMin = new double[Scales.SCALES_COUNT];
		double [] scaleMax = new double[Scales.SCALES_COUNT];
		String [] scaleName = new String[Scales.SCALES_COUNT];
		
		ZoomSlider slider = timeScale.getZoomSlider();
		double minTime = slider.pixel2Value(0);
		double maxTime = slider.pixel2Value(browser.getBounds().width);
		
		int aggregationPeriod = getFilterPeriodSize();
		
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
		html.append("\t<!--<script src=\"https://d3js.org/d3.v5.min.js\"></script>	// Use the online version of d3 (if STPP not installed)-->\n");
		html.append("\t<script src=\"" + Utilities.stdPath("runtime\\d3.min.js") + "\"></script>\n");
		html.append("\n");
		html.append("\t<script>\n");
		html.append("\n");
		
		html.append("\t\t// Area bounds (use the margin convention practice)\n"); 
		html.append("\t\tvar margin = {top: 0, right: 0, bottom: 0, left: 0};\n");
		html.append("\t\tvar width = document.documentElement.clientWidth - (margin.left + margin.right); // Use the window's width\n"); 
		html.append("\t\tvar height = document.documentElement.clientHeight - (margin.top + margin.bottom); // Use the window's height\n");
		html.append("\n");
		
		html.append("\t\t// Create the scales. These convert from data values to (x,y) co-ordinates.\n");
		html.append("\t\t// The domain values (data ranges) are provided by the external scales.\n");
		html.append("\n");
		
		html.append("\t\tvar maxVisibleTime = " + maxTime + ";\n");
		html.append("\t\tvar minVisibleTime = " + minTime + ";\n");

		html.append("\t\tvar timeScale = d3.scaleLinear()\n");
		html.append("\t\t\t\t\t.range([0, width])\n");
		html.append("\t\t\t\t\t.domain([minVisibleTime, maxVisibleTime]);\n");
		html.append("\n");
		
		double indicatedValue = timeScale.getIndicatedValue();
		if (indicatedValue > 0)
		{
			html.append("\t\tvar indicatedPixel = timeScale(" + indicatedValue + ");\n");
			html.append("\n");
		}
		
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
		
		if (getFilterShowTimers())
		{
			html.append("\t\t// Create the lines and area functions\n");
			html.append("\t\t// These functions will be used to plot data for each Timer in the data set\n");
			
			StppdbMetrics metrics = parentRunWidget.getMetrics();
			String [] metricIds = metrics.getMetricIds();
			
			for (int i=metricIds.length - 1; i>=0; i--)
			{
				String metricId = metricIds[i];
				
				String scale = "iterationsScale";
				String color = "iterationsColor";
				int strokeWidth = 2;
	
				if (metricId.equalsIgnoreCase(StppdbMetrics.MET_ITRNS_ID) && metrics.includes(metricId, StppdbMetrics.AGG_CNT_ID))
				{
					visibleMetricIds.add(metricId);
					
					scale = "iterationsScale";
					color = "iterationsColor";
					strokeWidth = 2;
					
					html.append("\t\tvar " + metricId + "_Cnt_Line = d3.line()\n");
					html.append("\t\t\t\t.x(function(d, i) { return timeScale(d.Period); }) // x values represent elapsed-time\n");
					html.append("\t\t\t\t.y(function(d) { return " + scale + "(d[\"" + metricId + " Cnt\"]); }) // y values represent the count of iterations per unit-time (ticks on the x-axis)\n"); 
					html.append("\t\t\t\t.curve(d3.curveMonotoneX) // apply smoothing to the line\n");
					html.append("\n");
					
					svgHtml.append("\t\t\t// Add the " + metricId + " Cnt line\n"); 
					svgHtml.append("\t\t\tsvg.append(\"path\")\n");
					svgHtml.append("\t\t\t\t.attr(\"fill\", \"none\")\n");
					svgHtml.append("\t\t\t\t.attr(\"stroke\", " + color + ")\n"); 
					svgHtml.append("\t\t\t\t.attr(\"stroke-width\", " + strokeWidth + ")\n");
					svgHtml.append("\t\t\t\t.attr(\"d\", " + metricId + "_Cnt_Line(timerData)); // Configure the line with the data-access-function for " + metricId + "\n"); 
					svgHtml.append("\n");
					
				}
				else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_ITRNS_FAIL_ID) && metrics.includes(metricId, StppdbMetrics.AGG_CNT_ID))
				{
					visibleMetricIds.add(metricId);
					
					scale = "iterationsScale";
					color = "iterationsFailedColor";
					strokeWidth = 2;
					
					html.append("\t\tvar " + metricId + "_Cnt_Line = d3.line()\n");
					html.append("\t\t\t\t.x(function(d, i) { return timeScale(d.Period); }) // x values represent elapsed-time\n");
					html.append("\t\t\t\t.y(function(d) { return " + scale + "(d[\"" + metricId + " Cnt\"]); }) // y values represent the count of failed-iterations per unit-time (ticks on the x-axis)\n"); 
					html.append("\t\t\t\t.curve(d3.curveMonotoneX) // apply smoothing to the line\n");
					html.append("\n");
					
					svgHtml.append("\t\t\t// Add the " + metricId + " Cnt line\n"); 
					svgHtml.append("\t\t\tsvg.append(\"path\")\n");
					svgHtml.append("\t\t\t\t.attr(\"fill\", \"none\")\n");
					svgHtml.append("\t\t\t\t.attr(\"stroke\", " + color + ")\n"); 
					svgHtml.append("\t\t\t\t.attr(\"stroke-width\", " + strokeWidth + ")\n");
					svgHtml.append("\t\t\t\t.attr(\"d\", " + metricId + "_Cnt_Line(timerData)); // Configure the line with the data-access-function for " + metricId + "\n"); 
					svgHtml.append("\n");
				}
				else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_AGNTS_ID) && metrics.includes(metricId, StppdbMetrics.AGG_CNT_ID))
				{
					visibleMetricIds.add(metricId);
					
					scale = "agentsScale";
					color = "agentsColor";
					strokeWidth = 2;
					
					html.append("\t\tvar " + metricId + "_Cnt_Line = d3.line()\n");
					html.append("\t\t\t\t.x(function(d, i) { return timeScale(d.Period); }) // x values represent elapsed-time\n");
					html.append("\t\t\t\t.y(function(d) { return " + scale + "(d[\"" + metricId + " Cnt\"]); }) // y values represent the count of unique agents which have performed iterations per unit-time (ticks on the x-axis)\n"); 
					html.append("\t\t\t\t.curve(d3.curveMonotoneX) // apply smoothing to the line\n");
					html.append("\n");
					
					svgHtml.append("\t\t\t// Add the " + metricId + " Cnt line\n"); 
					svgHtml.append("\t\t\tsvg.append(\"path\")\n");
					svgHtml.append("\t\t\t\t.attr(\"fill\", \"none\")\n");
					svgHtml.append("\t\t\t\t.attr(\"stroke\", " + color + ")\n"); 
					svgHtml.append("\t\t\t\t.attr(\"stroke-width\", " + strokeWidth + ")\n");
					svgHtml.append("\t\t\t\t.attr(\"d\", " + metricId + "_Cnt_Line(timerData)); // Configure the line with the data-access-function for " + metricId + "\n"); 
					svgHtml.append("\n");
	
				}
				else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_THROUGHPUT_ID) && metrics.includes(metricId, StppdbMetrics.AGG_CNT_ID))
				{
					if (!unsupportedMetrics.contains(metricId))
					{
						visibleMetricIds.add(metricId);
						
						scale = "throughputScale";
						color = "throughputColor";
						strokeWidth = 2;
		
						html.append("\t\tvar " + metricId + "_Cnt_Line = d3.line()\n");
						html.append("\t\t\t\t.x(function(d, i) { return timeScale(d.Period); }) // x values represent elapsed-time\n");
						//html.append("\t\t\t\t.y(function(d) { return " + scale + "(d[\"" + metricId + " Cnt\"]); }) // set the y values for the line generator\n");
						html.append("\t\t\t\t.y(function(d) { return " + scale + "(d[\"" + StppdbMetrics.MET_ITRNS_ID + " Cnt\"]/" + aggregationPeriod + "); }) // y values represent avg throughput per unit-time (ticks on the x-axis) - throughput is calculated from the iterations count; dividing it by the known aggregation period to give a value expressed in iterations per millisecond\n");
						html.append("\t\t\t\t.curve(d3.curveMonotoneX) // apply smoothing to the line\n");
						html.append("\n");
						
						svgHtml.append("\t\t\t// Add the " + metricId + " Cnt line\n"); 
						svgHtml.append("\t\t\tsvg.append(\"path\")\n");
						svgHtml.append("\t\t\t\t.attr(\"fill\", \"none\")\n");
						svgHtml.append("\t\t\t\t.attr(\"stroke\", " + color + ")\n"); 
						svgHtml.append("\t\t\t\t.attr(\"stroke-width\", " + strokeWidth + ")\n");
						svgHtml.append("\t\t\t\t.attr(\"d\", " + metricId + "_Cnt_Line(timerData)); // Configure the line with the data-access-function for " + metricId + "\n"); 
						svgHtml.append("\n");
					}
				}
				else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_CONCURRENCY_ID) && metrics.includes(metricId, StppdbMetrics.AGG_CNT_ID))
				{
					if (!unsupportedMetrics.contains(metricId))
					{
						visibleMetricIds.add(metricId);
						
						scale = "concurrencyScale";
						color = "concurrencyColor";
						strokeWidth = 7;
		
						html.append("\t\tvar " + metricId + "_Cnt_Line = d3.line()\n");
						html.append("\t\t\t\t.defined(function (d) { return  d[\"iterations Cnt\"] > 0; })\n");
						html.append("\t\t\t\t.x(function(d, i) { return timeScale(d.Period); }) // x values represent elapsed-time\n");
						//html.append("\t\t\t\t.y(function(d) { return " + scale + "(d[\"" + metricId + " Cnt\"]); }) // set the y values for the line generator\n");
						html.append("\t\t\t\t.y(function(d) { return " + scale + "((d[\"" + StppdbMetrics.MET_ITRNS_ID + " Cnt\"]/" + aggregationPeriod + ") * d[\"" + StppdbMetrics.MET_RESP_TIME_ID + " Avg\"]); }) // y values represent avg concurrency per unit-time (ticks on the x-axis) - concurrency is calculated as throughput multiplied by average response-time (throughput is calculated from the iterations count; dividing it by the known aggregation period)\n");
						html.append("\t\t\t\t.curve(d3.curveMonotoneX) // apply smoothing to the line\n");
						html.append("\n");
						
						svgHtml.append("\t\t\t// Add the " + metricId + " Cnt line\n"); 
						svgHtml.append("\t\t\tsvg.append(\"path\")\n");
						svgHtml.append("\t\t\t\t.attr(\"fill\", \"none\")\n");
						svgHtml.append("\t\t\t\t.attr(\"stroke\", " + color + ")\n"); 
						svgHtml.append("\t\t\t\t.attr(\"stroke-width\", " + strokeWidth + ")\n");
						svgHtml.append("\t\t\t\t.attr(\"d\", " + metricId + "_Cnt_Line(timerData)); // Configure the line with the data-access-function for " + metricId + "\n"); 
						svgHtml.append("\n");
					}
				}
				else if (metrics.includes(metricId))
				{
					scale = null;
					
					if (metricId.equalsIgnoreCase(StppdbMetrics.MET_STRT_CONC_ID) || metricId.equalsIgnoreCase(StppdbMetrics.MET_FINI_CONC_ID))
					{
						if (!unsupportedMetrics.contains(metricId))
						{
							visibleMetricIds.add(metricId);
							
							scale = "concurrencyScale";
							color = metricId.equalsIgnoreCase(StppdbMetrics.MET_STRT_CONC_ID) ? "startConcurrencyColor" :  "finishConcurrencyColor";
							strokeWidth = 7;
						}
					}
					else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_STRT_THRU_ID) || metricId.equalsIgnoreCase(StppdbMetrics.MET_FINI_THRU_ID))
					{
						if (!unsupportedMetrics.contains(metricId))
						{
							visibleMetricIds.add(metricId);
							
							scale = "throughputScale";
							color = metricId.equalsIgnoreCase(StppdbMetrics.MET_STRT_THRU_ID) ? "startThroughputColor" :  "finishThroughputColor";
							strokeWidth = 2;
						}
					}
					else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_RESP_TIME_ID))
					{
						visibleMetricIds.add(metricId);
						
						scale = "responseTimeScale";
						color = "responseTimeColor";
						strokeWidth = 3;
					}
					else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_WAIT_TIME_ID))
					{
						visibleMetricIds.add(metricId);
						
						scale = "responseTimeScale";
						color = "waitTimeColor";
						strokeWidth = 4;
					}
					else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_APIS_FAIL_ID))
					{
						visibleMetricIds.add(metricId);
						
						scale = "failedApisScale";
						color = "failedApisColor";
						strokeWidth = 5;
					}
					
					if (scale != null)
					{
						String max = null;
						String min = null;
						
						if (metrics.includes(metricId, StppdbMetrics.AGG_MAX_ID))
						{
							html.append("\t\tvar " + metricId + "_Max_Line = d3.line()\n");
							html.append("\t\t\t\t.defined(function (d) { return  d[\"iterations Cnt\"] > 0; })\n");
							html.append("\t\t\t\t.x(function(d, i) { return timeScale(d.Period); }) // x values represent elapsed-time\n");
							html.append("\t\t\t\t.y(function(d) { return " + scale + "(d[\"" + metricId + " Max\"]); }) // y values represent Max(" + metricId + ") per unit-time (ticks on the x-axis)\n"); 
							html.append("\t\t\t\t.curve(d3.curveMonotoneX) // apply smoothing to the line\n");
							html.append("\n");
							
							svgHtml.append("\t\t\t// Add the " + metricId + " Max line\n"); 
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
							html.append("\t\tvar " + metricId + "_Min_Line = d3.line()\n");
							html.append("\t\t\t\t.defined(function (d) { return  d[\"iterations Cnt\"] > 0; })\n");
							html.append("\t\t\t\t.x(function(d, i) { return timeScale(d.Period); }) // x values represent elapsed-time\n");
							html.append("\t\t\t\t.y(function(d) { return " + scale + "(d[\"" + metricId + " Min\"]); }) // y values represent Min(" + metricId + ") per unit-time (ticks on the x-axis)\n"); 
							html.append("\t\t\t\t.curve(d3.curveMonotoneX) // apply smoothing to the line\n");
							html.append("\n");
							
							svgHtml.append("\t\t\t// Add the " + metricId + " Min line\n"); 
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
							html.append("\t\tvar " + metricId + "_Area = d3.area()\n");
							html.append("\t\t\t\t.x(function(d, i) { return timeScale(d.Period); })\n");
							html.append("\t\t\t\t.y0(function(d) { return " + scale + "(parseFloat(d[\"" + metricId + " " + max + "\"]) || 0); })\n"); 
							html.append("\t\t\t\t.y1(function(d) { return " + scale + "(parseFloat(d[\"" + metricId + " " + min + "\"]) || 0); })\n");
							html.append("\t\t\t\t.curve(d3.curveMonotoneX) // smooth the edges of the area\n");
							html.append("\n");
							
							svgHtml.append("\t\t\t// Add the area between " + metricId + " max and min lines\n"); 
							svgHtml.append("\t\t\tsvg.append(\"path\")\n");
							svgHtml.append("\t\t\t\t.datum(timerData)\n");
							svgHtml.append("\t\t\t\t.attr(\"d\", " + metricId + "_Area)\n");
							svgHtml.append("\t\t\t\t.attr(\"fill\", " + color + ")\n");
							svgHtml.append("\t\t\t\t.attr(\"opacity\",\"0.15\");\n");
							svgHtml.append("\n");
						}
						
						if (showAvg)
						{
							svgHtml.append("\t\t\t// Add the " + metricId + " Avg line\n"); 
							svgHtml.append("\t\t\tsvg.append(\"path\")\n");
							svgHtml.append("\t\t\t\t.attr(\"fill\", \"none\")\n");
							svgHtml.append("\t\t\t\t.attr(\"stroke\", " + color + ")\n");
							svgHtml.append("\t\t\t\t.attr(\"stroke-width\", " + strokeWidth + ")\n");
							svgHtml.append("\t\t\t\t.attr(\"d\", " + metricId + "_Avg_Line(timerData)); // Configure the line with the data-access-function for Avg(" + metricId + ")\n"); 
							svgHtml.append("\n");
							
							if (metricId.equalsIgnoreCase(StppdbMetrics.MET_RESP_TIME_ID))
							{
								svgHtml.append("\t\t\t// Add a dot for each " + metricId + " Avg value\n");
								svgHtml.append("\t\t\tsvg.selectAll(\".dot\")\n");
								svgHtml.append("\t\t\t\t.data(timerData, function(d){return d;})\n");
								svgHtml.append("\t\t\t\t.enter().append(\"circle\") // Uses the enter().append() method\n");
								svgHtml.append("\t\t\t\t.filter(function(d) { return d[\"iterations Cnt\"] > 0 })\n");
								svgHtml.append("\t\t\t\t.attr(\"stroke\", \"#fff\")\n");
								svgHtml.append("\t\t\t\t.attr(\"cx\", function(d, i) { return timeScale(d.Period) })\n");
								svgHtml.append("\t\t\t\t.attr(\"cy\", function(d) { return responseTimeScale(d[\"response_time Avg\"])})\n");
								svgHtml.append("\t\t\t\t.attr(\"r\", 3.5)\n");
								svgHtml.append("\t\t\t\t.on(\"mouseover\", function(a, b, c){ })\n");
								svgHtml.append("\t\t\t\t.on(\"mouseout\", function() {  })\n");
								svgHtml.append("\t\t\t\t.attr(\"fill\", responseTimeDotColor)\n");
								svgHtml.append("\n");
							}
						}
					}
				}
			}
		}
		
		if (getFilterShowSystem())
		{
			for (int i=Scales.TEST_SCALES_COUNT; i<Scales.SCALES_COUNT; i++)
			{
				if (scaleShown[i])
				{
					html.append("\t\tvar " + scaleName[i] + "_Value_Line = d3.line()\n");
					html.append("\t\t\t\t.defined(function (d) { return  d[\"val Avg\"] != null; })\n");
					html.append("\t\t\t\t.x(function(d, i) { return timeScale(d.Period); }) // x values represent elapsed-time\n");
					html.append("\t\t\t\t.y(function(d) { return " + scaleName[i] + "Scale(d[\"val Avg\"]); }) // y values represent the system-metric values\n"); 
					html.append("\t\t\t\t.curve(d3.curveMonotoneX) // apply smoothing to the line\n");
					html.append("\n");
				}
			}
		}
		
		
		html.append("\t\t// Create the svg object on the page body\n");
		html.append("\t\tvar svg = d3.select(\"body\").append(\"svg\")\n");
		html.append("\t\t\t\t.attr(\"width\", width + margin.left)\n");
		html.append("\t\t\t\t.attr(\"height\", height + margin.top)\n");
		html.append("\t\t\t\t.append(\"g\");\n");
		//html.append("\t\t\t\t.attr(\"transform\", \"translate(\" + margin.left + \",\" + margin.top + \")\");\n");
		html.append("\n");
		
		for (int i=0; i<segmentComponentIds.length; i++)
		{
			//int id = segments[i];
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
			svgHtml.append("\n");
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
		}

		/*
		html.append("\t\t\t\t.style(\"stroke-width\", 1)\n");
		html.append("\t\t\t\t.style(\"stroke\", \"red\")\n");
		html.append("\t\t\t\t.style(\"fill\", \"none\");\n");
		*/
		html.append("\n");
		
		if (getFilterShowTimers())
		{
			html.append("\t\t// Get the Timers data\n");
			html.append("\t\tvar data = " + timersModel.getResultSet().getJSONResultSet() + "\n");
			html.append("\n");

			html.append("\t\t// Get the Timers/Metrics colours\n");
			html.append("\t\tvar timersColours = " + getRunWidget().getTimersColoursJSON(visibleMetricIds.toArray(new String[visibleMetricIds.size()])) + "\n");
			html.append("\n");
			
			html.append("\t\t// Group the data by Timer\n");
			html.append("\t\tvar timers = d3.nest()\n");
			html.append("\t\t\t\t.key(function(d) { return d.Timer; })\n");
			html.append("\t\t\t\t.entries(data);\n");
			html.append("\n");
			
			html.append("\t\t// Cycle through the Timers in the dataset, drawing appropriate lines/areas etc for each.\n");
			html.append("\t\tfor (var i=0; i<timers.length; i++)\n");
			html.append("\t\t{\n");
			
			html.append("\t\t\tvar timerData = timers[i].values;\t// This is the entire data-set for one Timer\n");
			html.append("\t\t\tvar timerId = parseInt(timerData[0].Timer);\t// This is the Timer Id as an integer\n");
			html.append("\n");

			//html.append("\t\t\tvar hue = Math.random() * 360;\n");
			
			html.append("\t\t\t// This is the set (array) of all metric colours for the current Timer\n");
			html.append("\t\t\tvar timerColours = timersColours.filter(function(d) { return d.Timer == timerId })[0].Colours;\n");
			html.append("\n");

			if (scaleShown[Scales.CONCURRENCY_SCALE])
			{
				if (visibleMetricIds.contains(StppdbMetrics.MET_CONCURRENCY_ID))
				{
					html.append("\t\t\t// Concurrency Colour\n");
					html.append("\t\t\tvar concCol = timerColours.filter(function(d) { return d.metric == \"" + StppdbMetrics.MET_CONCURRENCY_ID + "\" })[0];\n");
					html.append("\t\t\tvar concurrencyColor = \"hsl(\" + concCol.hue + \", \" + concCol.sat + \"%, \" + concCol.lum + \"%)\";\n");
					html.append("\n");
				}
				
				if (visibleMetricIds.contains(StppdbMetrics.MET_STRT_CONC_ID))
				{
					html.append("\t\t\t// Start-Concurrency Colour\n");
					html.append("\t\t\tvar startConcCol = timerColours.filter(function(d) { return d.metric == \"" + StppdbMetrics.MET_STRT_CONC_ID + "\" })[0];\n");
					html.append("\t\t\tvar startConcurrencyColor = \"hsl(\" + startConcCol.hue + \", \" + startConcCol.sat + \"%, \" + startConcCol.lum + \"%)\";\n");
					html.append("\n");
				}
				
				if (visibleMetricIds.contains(StppdbMetrics.MET_FINI_CONC_ID))
				{
					html.append("\t\t\t// Finish-Concurrency Colour\n");
					html.append("\t\t\tvar finishConcCol = timerColours.filter(function(d) { return d.metric == \"" + StppdbMetrics.MET_FINI_CONC_ID + "\" })[0];\n");
					html.append("\t\t\tvar finishConcurrencyColor = \"hsl(\" + finishConcCol.hue + \", \" + finishConcCol.sat + \"%, \" + finishConcCol.lum + \"%)\";\n");
					html.append("\n");
				}
			}
			
			if (scaleShown[Scales.THROUGHPUT_SCALE])
			{
				if (visibleMetricIds.contains(StppdbMetrics.MET_THROUGHPUT_ID))
				{
					html.append("\t\t\t// Throughput Colour\n");
					html.append("\t\t\tvar tpCol = timerColours.filter(function(d) { return d.metric == \"" + StppdbMetrics.MET_THROUGHPUT_ID + "\" })[0];\n");
					html.append("\t\t\tvar throughputColor = \"hsl(\" + tpCol.hue + \", \" + tpCol.sat + \"%, \" + tpCol.lum + \"%)\";\n");
					html.append("\n");
				}
				
				if (visibleMetricIds.contains(StppdbMetrics.MET_STRT_THRU_ID))
				{
					html.append("\t\t\t// Start-Throughput Colour\n");
					html.append("\t\t\tvar stpCol = timerColours.filter(function(d) { return d.metric == \"" + StppdbMetrics.MET_STRT_THRU_ID + "\" })[0];\n");
					html.append("\t\t\tvar startThroughputColor = \"hsl(\" + stpCol.hue + \", \" + stpCol.sat + \"%, \" + stpCol.lum + \"%)\";\n");
					html.append("\n");
				}
				
				if (visibleMetricIds.contains(StppdbMetrics.MET_FINI_THRU_ID))
				{
					html.append("\t\t\t// Finish-Throughput Colour\n");
					html.append("\t\t\tvar ftpCol = timerColours.filter(function(d) { return d.metric == \"" + StppdbMetrics.MET_FINI_THRU_ID + "\" })[0];\n");
					html.append("\t\t\tvar finishThroughputColor = \"hsl(\" + ftpCol.hue + \", \" + ftpCol.sat + \"%, \" + ftpCol.lum + \"%)\";\n");
					html.append("\n");
				}
			}
			
			if (scaleShown[Scales.ITERATIONS_SCALE])
			{
				if (visibleMetricIds.contains(StppdbMetrics.MET_ITRNS_ID))
				{
					html.append("\t\t\t// Iterations Colour\n");
					html.append("\t\t\tvar iterCol = timerColours.filter(function(d) { return d.metric == \"" + StppdbMetrics.MET_ITRNS_ID + "\" })[0];\n");
					html.append("\t\t\tvar iterationsColor = \"hsl(\" + iterCol.hue + \", \" + iterCol.sat + \"%, \" + iterCol.lum + \"%)\";\n");
					html.append("\n");
				}

				if (visibleMetricIds.contains(StppdbMetrics.MET_ITRNS_FAIL_ID))
				{
					html.append("\t\t\t// Iterations-Failed Colour\n");
					html.append("\t\t\tvar fiterCol = timerColours.filter(function(d) { return d.metric == \"" + StppdbMetrics.MET_ITRNS_FAIL_ID + "\" })[0];\n");
					html.append("\t\t\tvar iterationsFailedColor = \"hsl(\" + fiterCol.hue + \", \" + fiterCol.sat + \"%, \" + fiterCol.lum + \"%)\";\n");
					html.append("\n");
				}

			}
			
			if (scaleShown[Scales.AGENTS_SCALE] && (visibleMetricIds.contains(StppdbMetrics.MET_AGNTS_ID)))
			{
				html.append("\t\t\t// Agents Colour\n");
				html.append("\t\t\tvar agntsCol = timerColours.filter(function(d) { return d.metric == \"" + StppdbMetrics.MET_AGNTS_ID + "\" })[0];\n");
				html.append("\t\t\tvar agentsColor = \"hsl(\" + agntsCol.hue + \", \" + agntsCol.sat + \"%, \" + agntsCol.lum + \"%)\";\n");
				html.append("\n");
			}

			if (scaleShown[Scales.FAILED_APIS_SCALE] && (visibleMetricIds.contains(StppdbMetrics.MET_APIS_FAIL_ID)))
			{
				html.append("\t\t\t// Failed Apis Colour\n");
				html.append("\t\t\tvar fapisCol = timerColours.filter(function(d) { return d.metric == \"" + StppdbMetrics.MET_APIS_FAIL_ID + "\" })[0];\n");
				html.append("\t\t\tvar failedApisColor = \"hsl(\" + fapisCol.hue + \", \" + fapisCol.sat + \"%, \" + fapisCol.lum + \"%)\";\n");
				html.append("\n");
			}

			if (scaleShown[Scales.RESPONSE_TIME_SCALE])
			{
				if (visibleMetricIds.contains(StppdbMetrics.MET_RESP_TIME_ID))
				{
					html.append("\t\t\t// Response-Time Colour\n");
					html.append("\t\t\tvar rtCol = timerColours.filter(function(d) { return d.metric == \"" + StppdbMetrics.MET_RESP_TIME_ID + "\" })[0];\n");
					html.append("\t\t\tvar responseTimeColor = \"hsl(\" + rtCol.hue + \", \" + rtCol.sat + \"%, \" + rtCol.lum + \"%)\";\n");
					html.append("\t\t\tvar responseTimeDotColor = \"hsl(\" + rtCol.hue + \", \" + rtCol.sat + \"%, \" + (rtCol.lum * 0.85) + \"%)\";\n");
					html.append("\n");
				}
				
				if (visibleMetricIds.contains(StppdbMetrics.MET_WAIT_TIME_ID))
				{
					html.append("\t\t\t// Wait-Time Colour\n");
					html.append("\t\t\tvar wtCol = timerColours.filter(function(d) { return d.metric == \"" + StppdbMetrics.MET_WAIT_TIME_ID + "\" })[0];\n");
					html.append("\t\t\tvar waitTimeColor = \"hsl(\" + wtCol.hue + \", \" + wtCol.sat + \"%, \" + wtCol.lum + \"%)\";\n");
					html.append("\n");
				}
			}
			
		
			html.append("\n");

			html.append(svgHtml);
			html.append("\t\t}\n");
		}
		
		if (getFilterShowSystem() && getFilterMetricIds().length > 0)
		{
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
			
			html.append("\t\t// Cycle through the Metrics in the dataset, drawing appropriate lines/areas etc for each.\n");
			html.append("\t\tfor (var i=0; i<metrics.length; i++)\n");
			html.append("\t\t{\n");
			
			html.append("\t\t\tvar metricData = metrics[i].values;\t// This is the entire data-set for one Metric\n");
			html.append("\t\t\tvar metricId = parseInt(metricData[0].SampledMetric);\t// This is the SampledMetricId as an integer\n");
			
			html.append("\t\t\tvar metricPresent = systemPresentation.filter(function(d) { return d.SampledMetric == metricId })[0]\n");
			html.append("\t\t\tvar metricColor = \"hsl(\" + metricPresent.hue + \", \" + metricPresent.sat + \"%, \" + metricPresent.lum + \"%)\"\n");
			
			html.append("\t\t\tvar metricScale = metricPresent.scale;\t// This is the Metric's allocated scale identifier\n");

			//html.append("\t\t\tvar metricColor = \"rgb(255,0,0)\"\n");
			html.append("\n");
			
			boolean started = false;
			for (int i=Scales.TEST_SCALES_COUNT; i<Scales.SCALES_COUNT; i++)
			{
				if (scaleShown[i])
				{
					html.append("\t\t\t" + (started ? "else ":"") + "if (metricScale==\"" + scaleName[i] + "\")\n");
					html.append("\t\t\t{\n");

					html.append("\t\t\t\tsvg.append(\"path\")\n");
					html.append("\t\t\t\t\t.attr(\"fill\", \"none\")\n");
					html.append("\t\t\t\t\t.attr(\"stroke\", metricColor)\n");
					html.append("\t\t\t\t\t.attr(\"stroke-width\", 2.8)\n");
					html.append("\t\t\t\t\t.attr(\"d\", " + scaleName[i] + "_Value_Line(metricData)); // Configure the line with the data-access-function for metric value\n");
					html.append("\n");
					
					
					html.append("\t\t\t\t// Add a dot for each system-metric Avg value\n");
					html.append("\t\t\t\tsvg.selectAll(\".dot\")\n");
					html.append("\t\t\t\t\t.data(metricData, function(d){return d;})\n");
					html.append("\t\t\t\t\t.enter().append(\"circle\") // Uses the enter().append() method\n");
					html.append("\t\t\t\t\t.filter(function(d) { return d[\"val Avg\"] != null })\n");
					html.append("\t\t\t\t\t.attr(\"stroke\", \"#fff\")\n");
					html.append("\t\t\t\t\t.attr(\"cx\", function(d, i) { return timeScale(d.Period) })\n");
					html.append("\t\t\t\t\t.attr(\"cy\", function(d) { return " + scaleName[i] + "Scale(d[\"val Avg\"])})\n");
					html.append("\t\t\t\t\t.attr(\"r\", 2.8)\n");
					html.append("\t\t\t\t\t.on(\"mouseover\", function(a, b, c){ })\n");
					html.append("\t\t\t\t\t.on(\"mouseout\", function() {  })\n");
					html.append("\t\t\t\t\t.attr(\"fill\", metricColor)\n");
					html.append("\n");
					
					html.append("\t\t\t}\n");

					started = true;
				}
			}
						
			html.append("\t\t}\n");
		}

		html.append("\t</script>\n");
		html.append("\n");
		html.append("</html>");
		
		return html.toString();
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
		long delay = 500; // milliseconds
		long timestamp = System.currentTimeMillis();
		
		public void run()
		{
			try
			{
				if (useConch)
				{
					run.getCtmControllers().requestConch(getClass().getSimpleName() + ".controlResized(RESIZE_STARTED)");
					gotConch = true;
				}
				
				while (System.currentTimeMillis() - timestamp < delay)
					Thread.sleep(delay);
				
				getDisplay().asyncExec(new Resizer());
			}
			catch(Exception ignore){}
			
			resizing = null;
		}
		
		class Resizer implements Runnable
		{
			public void run()
			{
				try
				{
					timeScale.positionIndicatorBar();
					updateUI(true, false);
				}
				catch (Throwable ignore){}
				
				if (gotConch)
					run.getCtmControllers().relinquishConch(getClass().getSimpleName() + ".controlResized(RESIZE_FINISHED)", false);
			}
		}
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
		// We want enough periods that they cover a time-range from the first tick left
		// of the browser's left-edge to the the first tick right of the browser's right edge. 
		long maxTime = getFilterPeriodMaxTime();
		
		if (maxTime > 0)
		{
			int tickSize = getFilterPeriodSize();

			double dataRange = getFilterPeriodMaxTime() - timeScale.getZoomSlider().pixel2Value(0);
		
			int periodCount = ((int)dataRange/tickSize) + 2;
		
			while (dataRange >= (periodCount * tickSize))
				periodCount++;
		
			return periodCount;
		}
		else return timeScale.getZoomSlider().getTickVector().size() + 2;
	}

	public long getFilterPeriodMaxTime()
	{
		// override
		if (run.isAbortable() && timeScale.isAutoScaling())
			return 0;
		else
		{
			// We want the value associated with the first tick (data-point) just beyond the right-edge of the browser
			int tickSize = getFilterPeriodSize();
			double edgeValue = timeScale.getZoomSlider().pixel2Value(browser.getBounds().width);
			
			long max = ((long)edgeValue/tickSize) * tickSize; 	// round down to nearest tick value
			max += tickSize;									// add one tick to take it beyond the browser's edge.
			
			return (long)max;
		}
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
	
	public int[] getFilterMetricIds()
	{
		// inherit
		return parentRunWidget.getFilters().getFilterMetricIds();
	}
	
	public void dispose()
	{
		if (browser != null && !browser.isDisposed())
			browser.dispose();
		
		if (valueScales != null && !valueScales.isDisposed())
			valueScales.dispose();
		
		if (timeScale != null && !timeScale.isDisposed())
			timeScale.dispose();
		
		super.dispose();
	}
}
