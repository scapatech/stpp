package com.scapatech.testeditor.widgets.controllers.runwidget;

import java.util.ArrayList;
import java.util.Hashtable;

import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.jface.viewers.ISelectionChangedListener;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;

import com.scapatech.controller.SCException;
import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.controller.testruntimemodel.ScapaTest;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.ITitleCustomisor;
import com.scapatech.testeditor.widgets.controllers.IUpdateable;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.model.runningtests.CtmTestController;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IFilters;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IRunQueryTreeble;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.FiltersWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.segments.SegmentData;
import com.scapatech.testeditor.widgets.controllers.runwidget.logs.LogsTable;
import com.scapatech.testeditor.widgets.controllers.runwidget.statcon.StatCon;
import com.scapatech.testeditor.widgets.controllers.runwidget.timerstable.TimersTree;
import com.scapatech.ui.widgets.Debugger;
import com.scapatech.ui.widgets.PersistedSashForm;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.ui.widgets.zoomslider.ZoomSliderConfigurationException;
import com.scapatech.utils.logger.LogStack;

public class RunWidget extends PersistedSashForm implements ISelectionChangedListener, IUpdateable, ITitleCustomisor
{
	public static final String PERIOD_SIZE 			= "period_size";
	public static final String TIME_MAX 			= "time_max";
	public static final String TIME_MIN 			= "time_min";
	public static final String AGENTS 				= "agents";
	public static final String ITERATIONS 			= "iterations";
	public static final String TIMERS_METRICS 		= "timers_metrics";
	public static final String TIMERS_TIMER_IDS		= "timers_timer_ids";
	public static final String TIMERS_SEGMENT_IDS	= "timers_segment_ids";
	public static final String TIMERS_SHOW_SEGMENTS	= "timers_by_segment";
	public static final String TIMERS_DATA 			= "timers_data";
	public static final String SAMPLES_DATA 		= "samples_data";
	public static final String SAMPLES_METRIC_IDS	= "samples_metric_ids";
	
	public static final RGB testColor = new RGB(75,130,230); // A nice blue for the overall test (components have their own custom colours).
	
	public static final String MILLIS	= "millis";
	public static final String SECS		= "secs";
	public static final String MINS		= "mins";
	public static final String HOURS	= "hours";
	
	public static final String PERSEC 	= "/sec";
	public static final String PERMIN 	= "/min";
	public static final String PERHOUR	= "/hour";
	
	public static final String [] responseTimeUnits = new String[]{MILLIS, SECS, MINS, HOURS};
	public static final String [] throughputUnits = new String[]{PERSEC, PERMIN, PERHOUR};

	static final String TIMINGS_PRESENTATION = "timings_presentation";
	static final String THROUGHPUT_PRESENTATION = "throughput_presentation";
	static final String TEST_MAIN_LOOP_RUN_COUNT = "test_main_loop_run_count";
	
	// RunWidget calculates concurrency and throughput itself, based on iterations-count, average-response-time, and aggregation-period.
	// As such, certain metrics are explicitly marked as 'unsupported' (just in case they somehow crop-up, which they shouldn't). 
	static ArrayList<String> unsupportedMetrics = new ArrayList<String>();
	static
	{
		unsupportedMetrics.add(StppdbMetrics.MET_CONCURRENCY_ID);
		unsupportedMetrics.add(StppdbMetrics.MET_THROUGHPUT_ID);
		unsupportedMetrics.add(StppdbMetrics.MET_STRT_CONC_ID);
		unsupportedMetrics.add(StppdbMetrics.MET_FINI_CONC_ID);
		unsupportedMetrics.add(StppdbMetrics.MET_STRT_THRU_ID);
		unsupportedMetrics.add(StppdbMetrics.MET_FINI_THRU_ID);
	}
	
	CtmRun run; // This is the main object we are viewing with the RunWidget
	
	CtmTestController ctmTestController;	// The associated running Test (TestController), if there is one.
	
	ResultsWidget resultsWidget;	// A SashForm capable of showing either StatCon, and/or TimersTable and/or LogsTable, or all of them.
	StatCon statCon;
	TimersTree statsTable;
	LogsTable logsTable;
	FiltersWidget filtersWidget;
	
	Composite summaryComposite;
	Label[] summaryLabels = new Label[3];
	
	String timingsPresentation = SECS;
	String throughputPresentation = PERMIN;
	
	int testMainLoopRunCount = -1;
	
	transient boolean everWasAbortable = false;
	transient int postAbortabilityRefreshCount = 0;
	
	transient boolean statConZooming;
	
	public RunWidget(Composite parent) 
	{
		super(parent, SWT.VERTICAL, new int[]{65,35});
		
		resultsWidget = new ResultsWidget(getSashForm());

		filtersWidget = new FiltersWidget(getSashForm(), this);
        
        sashesAdded();
	}
	
	public void createCustomTitleWidget(Composite composite)
	{
		composite.setLayout(new GridLayout(3, false));
		((GridLayout)composite.getLayout()).marginWidth = 0;
		((GridLayout)composite.getLayout()).marginHeight = 0;
		((GridLayout)composite.getLayout()).horizontalSpacing = 10;
		
		summaryComposite = composite;

		Label label;
		
		for (int i=0; i<summaryLabels.length; i++)
		{
			String image = i == 0 ? TestEditorImageManager.IMG_COMPONENT : (i == 1 ? TestEditorImageManager.IMG_AGENT : TestEditorImageManager.IMG_LOOP);
			String tooltip = "";
			int widthHint = i == 0 ? 30 : (i == 1 ? 50 : 90);
			int value = i == 0 ? 1 : (i == 1 ?1 : 0);
		
			if (i==0)
				tooltip = "Components Count - Each Component in the test is a distinct pool of users with a common runtime behaviour.";
			else if (i==1)
				tooltip = "Agents Count - Total number of successfully initialised users across all Components in the test (total available population size).";
			else if (i==2)
				tooltip = "Iterations Count - Total number of completed 'Main Loop' executions performed by all users of all Components during the test run.";
			
			Composite comp = new Composite(composite, SWT.NONE);
			comp.setLayout(new GridLayout(3, false));
			((GridLayout)comp.getLayout()).marginWidth = 0;
			((GridLayout)comp.getLayout()).marginHeight = 0;
			((GridLayout)comp.getLayout()).horizontalSpacing = 2;
			
			label = new Label(comp, SWT.NONE);
			label.setImage(TestEditorImageManager.INSTANCE.getImage(image));
			label.setToolTipText(tooltip);
			
			label = new Label(comp, SWT.NONE);
			label.setText(":");
			
			summaryLabels[i] = new Label(comp, SWT.NONE);
			summaryLabels[i].setText("" + value);
			summaryLabels[i].setLayoutData(new GridData(SWT.BEGINNING));
			if (i==2)
				((GridData)summaryLabels[i].getLayoutData()).widthHint = widthHint;
		}
	}

	/*
	 * Function; setRun() is generally just about loading UI preferences, based on the unique Run ID.
	 * It is also sometimes used to initialise certain Run-specific constants, including IDs and values from the database.
	 * Ideally, it should not be used to actually update the UI. Instead, leave that to function; updateUI().
	 * 
	 * Since it may access the ControllerConection, setRun() is only, and should only ever be called by threads
	 * with the CtmController's 'conch' (to avoid thread-safety issue in ControllerConnection).
	 */
	public void setRun(CtmRun ctmRun) throws ScapaJapiException, SCException, ZoomSliderConfigurationException
	{
		this.run = ctmRun;
		
		LogStack logStack = new LogStack(this, "setRun(" + (run==null?"null":run.getRunId()) + ")", true);
		
		ctmTestController = null;
		if (run != null && run.isAbortable())
		{
			int testControllerPort = run.getLatestTestControllerPort(logStack);
			if (testControllerPort > 0)
				ctmTestController = run.getCtmController().getCtmTestControllers().getCtmTestController(testControllerPort);
		}
		
		everWasAbortable = ctmTestController != null;
		postAbortabilityRefreshCount = 0;
		
		setUniqueSettingsId(run.getUniqueSettingsId());
		
		filtersWidget.setRun(logStack, run);

		resultsWidget.setRun(run);
		
		logStack.finishMethod(TestEditorPlugin.debugger);
	}
	
	void updateSummary(LogStack logStack, boolean automatic)// throws ScapaJapiException, SCException
	{
		if (run != null)
		{
			logStack.startMethod(this, "updateSummary()", true);
			
			/*
			String sql;
			StppdbResultSet rs;
			ScapaJapiController cntrlr = run.getScapaJapiController();

			sql = "SELECT COUNT(Timings.TimingId) FROM Timings JOIN Timers USING (TimerId) JOIN Sections USING (SectionId) JOIN Components USING (ComponentId) JOIN Runs USING (RunId) WHERE RunGuid=" + run.getRunId() + " AND SectionTypeId=2 AND Timers.IsSubSequence=0";
			rs = run.stppdbQuery(logStack, cntrlr, sql, "CountIterations");
			
			summaryLabels[2].setText("" + rs.getCellAsIntWithDefault(0, 0, 0));
			*/
			
			int runCount = testMainLoopRunCount;
			
			if (runCount < 0)
				runCount = filtersWidget.getTestMainLoopRunCount(logStack);
			
			summaryLabels[2].setText(runCount < 0 ? "?" : ("" + runCount));
			
			if (!automatic)
			{
				/*
				int componentsCount = 0;
				int agentsCount = 0;
				
				sql = "SELECT Population FROM Components JOIN Runs USING (RunId) WHERE RunGuid=" + run.getRunId();
				rs = run.stppdbQuery(logStack, cntrlr, sql, "GetPopulation");
				
				componentsCount = rs.getRowCount();
				for (int i=0; i<componentsCount; i++)
					agentsCount += rs.getCellAsIntWithDefault(i, 0, 0);
				
				summaryLabels[0].setText("" + componentsCount);
				summaryLabels[1].setText("" + agentsCount);
				*/

				summaryLabels[0].setText("" + filtersWidget.getComponentsCount());
				summaryLabels[1].setText("" + filtersWidget.getAgentsCount());
				
				summaryComposite.layout(true);
			}
			
			logStack.finishMethod(TestEditorPlugin.debugger);
		}
	}
	
	/*
	 * Function; updateUI() is generally about actually refreshing the UI.
	 * The CtmRun object should already have been set, and all widgets should have already loaded their UI preferences.
	 * 
	 * Since it will definitely access the ControllerConection, updateUI() is only, and should only ever be called by threads
	 * with the CtmController's 'conch' (to avoid thread-safety issue in ControllerConnection).
	 */
	public void updateUI(boolean automatic)	// If automatic is true then the calling thread is the main ui polling thread
	{
		LogStack logStack = new LogStack(this, "updateUI(" + (automatic?"auto":"user") + ")", true);

		try
		{
			filtersWidget.updateUI(logStack, automatic);

			updateSummary(logStack, automatic);	// updateSummary() depends on values set by filtersWidget.updateUI(), so call that first.
			
			resultsWidget.updateUI(logStack, filtersWidget.getShowStats(), filtersWidget.getShowTable(), filtersWidget.getShowLogs(), automatic);
			
			if (!automatic)
				getSettings().save();
		}
		catch (Throwable t)
		{
			reportUIFailure(t);
		}
		
		logStack.finishMethod(TestEditorPlugin.debugger);
	}
	
	/*
	 *  This is auto-refresh pulse, from 'above'. It should already have the conch.
	 *  
	 *  Updates UI only if selected run is running, or if it was running up to 2 pulses ago (which is a wee hack to avoid missing test termination) - needs improved.
	 */
	public void iUIUpdate()
	{
		if (!statConZooming)
		{
			boolean updated = false;
			
			if (run != null && ((everWasAbortable = run.isAbortable()) || run.isModified()))
			{
				updateUI(true);
				updated = true;
			}
			else
			{
				if (everWasAbortable && postAbortabilityRefreshCount++ < 2)
				{
					updateUI(true);
					updated = true;
				}
			}
			
			if (!updated && statCon != null && !statCon.isDisposed())
				statCon.updateClock();
		}
	}
	
	public void flushDataCache()
	{
		testMainLoopRunCount = -1;
		
		filtersWidget.flushDataCache();

		resultsWidget.flushDataCache();
	}
	
	public void putDialogSettings(IDialogSettings settings)
	{
		super.putDialogSettings(settings);
		
		timingsPresentation = ScapaDialogSettings.get(settings, TIMINGS_PRESENTATION, timingsPresentation);
		throughputPresentation = ScapaDialogSettings.get(settings, THROUGHPUT_PRESENTATION, throughputPresentation);
		
		testMainLoopRunCount = ScapaDialogSettings.getInt(settings, TEST_MAIN_LOOP_RUN_COUNT, -1);
	}

	public void getDialogSettings(IDialogSettings settings)
	{
		super.getDialogSettings(settings);
		
		settings.put(TIMINGS_PRESENTATION, timingsPresentation);
		settings.put(THROUGHPUT_PRESENTATION, throughputPresentation);
		
		if (run != null && !run.isAbortable() && testMainLoopRunCount >= 0)
			settings.put(TEST_MAIN_LOOP_RUN_COUNT, testMainLoopRunCount);
	}
	
	public void setZooming(boolean zooming)
	{
		statConZooming = zooming;
	}
	
	/*
	 * Update the main composite to show either the staton widget, or the logs widget, or both
	 */
	public void updateShown(LogStack logStack) throws SCException, ScapaJapiException, ZoomSliderConfigurationException
	{
		if (resultsWidget != null)
		{
			boolean removed = false;

			if (filtersWidget.getShowStats() && statCon != null && !statCon.isDisposed())
				removed = statCon.stopResizeListener();

			resultsWidget.updateUI(logStack, filtersWidget.getShowStats(), filtersWidget.getShowTable(), filtersWidget.getShowLogs(), false);
			
			if (removed && statCon != null && !statCon.isDisposed())
				statCon.startResizeListener();
		}
	}
	
	/*
	 * Update just the statcon widget
	 */
	public void updateStats(LogStack logStack, boolean refreshData)
	{
		if (statCon != null && !statCon.isDisposed())
			try
			{
				statCon.updateUI(logStack, refreshData, false);
			}
			catch (Throwable e)
			{
				e.printStackTrace();
				Debugger.showErrorDialog(getShell(), "StatCon Refresh Failed", "Unexpected exception refreshing Timers Graphical presentation", e);
			}
	}
	
	/*
	 * Update just the table widget
	 */
	public void updateTable(LogStack logStack, boolean refreshData)
	{
		if (statsTable != null && !statsTable.isDisposed())
			try
			{
				statsTable.updateUI(logStack, refreshData, false);
			}
			catch (Throwable e)
			{
				e.printStackTrace();
				Debugger.showErrorDialog(getShell(), "Timers Table Refresh Failed", "Unexpected exception refreshing Timers Table presentation", e);
			}
	}


	/*
	 * Update just the logs widget
	 */
	public void updateLogs(LogStack logStack, boolean refreshData)
	{
		if (logsTable != null && !logsTable.isDisposed())
		{
			try
			{
				logsTable.updateUI(logStack, refreshData, false);
			}
			catch (Throwable e)
			{
				e.printStackTrace();
				Debugger.showErrorDialog(getShell(), "Logs Refresh Failed", "Unexpected exception refreshing Logs presentation", e);
			}
		}
	}
	
	/*
	// Work out reasonable, initial, start and finish times for the new Segment.
	long finishTime = run.getDefaultSegmentFinishTime();
	long startTime = 0;
	
	if (finishTime > 0)
	{
		finishTime -= run.getStartTime();
		long segSize = finishTime < 30000 ? finishTime-1 : 30000;
		
		startTime = finishTime - segSize;
	}
	else
		startTime = run.getLastUpdateTime() - run.getStartTime();
	*/
	 
	public long [] getNewSegmentStartFinish(LogStack logStack, boolean openSegment) throws ScapaJapiException, SCException
	{
		if (statCon != null && !statCon.isDisposed())
		{
			return statCon.getNewSegmentStartFinish(logStack, openSegment);
		}
		else
		{
			// Statcon is not visible, just return the full main-loop span
			
			long start = run.getInitialisationFinishTime() - run.getStartTime();
			long finish = run.getDefaultSegmentFinishTime(logStack) - run.getStartTime();
			
			if (finish == 0 && !openSegment)
				finish =  - run.getLastUpdateTime() - run.getStartTime();

			return new long[]{start, finish};
		}
	}
	
	public void customiseSegment(long segmentId, int startTime, int finishTime) throws ScapaJapiException, SCException
	{
		filtersWidget.customiseSegment(segmentId, startTime, finishTime);
	}
	
	public CtmRun getRun()
	{
		return run;
	}
	
	public StatCon getStatCon()
	{
		return statCon;
	}
	
	public CtmTestController getTestController()
	{
		return ctmTestController;
	}
	
	public double [] getTimeWindow()
	{
		return statCon != null && !statCon.isDisposed() ? statCon.getTimeWindow() : null;
	}
	
	public IFilters getFilters()
	{
		return filtersWidget;
	}
	
	public FiltersWidget getFiltersWidget()
	{
		return filtersWidget;
	}
	
	public StppdbMetrics getMetrics()
	{
		return filtersWidget.getMetrics();
	}
	
	public String getTimersColoursJSON()
	{
		return filtersWidget.getTimersColoursJSON();
	}
	
	public String getTimersColoursJSON(String [] metricIds)
	{
		return filtersWidget.getTimersColoursJSON(metricIds);
	}

	public String getCheckedTimersNamesJSON(LogStack logStack)
	{
		return filtersWidget.getCheckedTimersNamesJSON(logStack);
	}
	
	public RGB getTimerColor(long timerId, String metricId, String aggregationId)
	{
		return filtersWidget.getTimerColor(timerId, metricId, aggregationId);
	}
	
	public RGB getControlColour(long componentId, String metricId)
	{
		return filtersWidget.getControlColour(componentId, metricId);
	}
	
	public ArrayList<String> getRequiredSystemScalesList()
	{
		return filtersWidget.getRequiredSystemScalesList();
	}
	
	public String getMetricsPresentationJSON()
	{
		return filtersWidget.getMetricsPresentationJSON();
	}
	
	public Hashtable<Integer,Integer> getMetricScaleIds()
	{
		return filtersWidget.getMetricScaleIds();
	}

	public RGB getSystemMetricColor(long metricId)
	{
		return filtersWidget.getSystemMetricColor(metricId);
	}
	
	public long getSelectedTimerId()
	{
		return filtersWidget.getSelectedTimerId();
	}
	
	public String getSelectedTimerMetric()
	{
		return filtersWidget.getSelectedTimerMetric();
	}

	public long getSelectedSampledMetricId()
	{
		return filtersWidget.getSelectedSampledMetricId();
	}
	
	public long getSelectedMetricId()
	{
		return filtersWidget.getSelectedMetricId();
	}
	
	public SegmentData [] getCheckedSegmentsData(LogStack logStack)
	{
		return filtersWidget.getVisibleCheckedSegmentsData(logStack);
	}
	
	public void reportUIFailure(Throwable t)
	{
		t.printStackTrace();
		Debugger.showErrorDialog(getShell(), "Run Refresh Failed", "Unexpected " + t.getClass().getSimpleName() + " refreshing Run presentation", t);
	}
	
	public void setTimingsPresentation(LogStack logStack, String tp)
	{
		logStack.startMethod(this, "setTimingsPresentation(" + tp + ")");
		this.timingsPresentation = tp;
		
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

				filtersWidget.updateUI(logStack, false);
				
				if (getMetrics().includes(StppdbMetrics.MET_RESP_TIME_ID) || getMetrics().includes(StppdbMetrics.MET_WAIT_TIME_ID))	// We only need to redraw the graphs if the relevant metrics are actually showing
				{
					updateStats(logStack, false);
					updateTable(logStack, false);
				}
			}
			catch (Exception e)
			{
				e.printStackTrace();
			}
			
			if (gotConch)
				run.getCtmControllers().relinquishConch(logStack.methodDesc(), false);
		}
		
		getSettings().save();
		
		logStack.finishMethod();
	}
	
	public String getTimingsPresentation()
	{
		return timingsPresentation;
	}
	
	public int getTimingsPresentationIndex()
	{
		for (int i=0; i<responseTimeUnits.length; i++)
			if (responseTimeUnits[i].equalsIgnoreCase(getTimingsPresentation()))
				return i;
		return -1;
	}
	
	public void setThroughputPresentation(LogStack logStack, String tp)
	{
		logStack.startMethod(this, "setThroughputPresentation(" + tp + ")");
		
		this.throughputPresentation = tp;
		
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
				
				filtersWidget.updateUI(logStack, false);
				
				if (getMetrics().includes(StppdbMetrics.MET_THROUGHPUT_ID) || getMetrics().includes(StppdbMetrics.MET_STRT_THRU_ID) || getMetrics().includes(StppdbMetrics.MET_FINI_THRU_ID))	// We only need to redraw the graphs if the relevant metrics are actually showing
				{
					//if (statCon != null)
					//	statCon.updateUnits();
					updateStats(logStack, false);
					updateTable(logStack, false);
				}
			}
			catch (Exception e)
			{
				e.printStackTrace();
			}
			
			if (gotConch)
				run.getCtmControllers().relinquishConch(logStack.methodDesc(), false);
		}

		getSettings().save();
		
		logStack.finishMethod();
	}
	
	public String getThroughputPresentation()
	{
		return throughputPresentation;
	}
	
	public int getThroughputPresentationIndex()
	{
		for (int i=0; i<throughputUnits.length; i++)
			if (throughputUnits[i].equalsIgnoreCase(getThroughputPresentation()))
				return i;
		return -1;
	}
	
	public String getTimingsPresentationUnits()
	{
		String units = "<invalid units>";
		
		if (timingsPresentation.equalsIgnoreCase(MILLIS))
			units = "ms";
		else if (timingsPresentation.equalsIgnoreCase(SECS))
			units = "s";
		else if (timingsPresentation.equalsIgnoreCase(MINS))
			units = "m";
		else if (timingsPresentation.equalsIgnoreCase(HOURS))
			units = "h";
		
		return units;
	}
	
	public double getTimingsPresentationValue(int millis)
	{
		double value = millis;
		
		if (timingsPresentation.equalsIgnoreCase(SECS))
			value = ((double)millis)/1000;
		else if (timingsPresentation.equalsIgnoreCase(MINS))
			value = ((double)millis)/(60*1000);
		else if (timingsPresentation.equalsIgnoreCase(HOURS))
			value = ((double)millis)/(60*60*1000);
		
		return value;
	}
	
	public double getTimingsUnitsFactor()
	{
		double factor = 1.0;
		
		if (!timingsPresentation.equalsIgnoreCase(MILLIS))
			factor = 1000.0;
		
		if (timingsPresentation.equalsIgnoreCase(MINS))
			factor *= 60.0;
		else if (timingsPresentation.equalsIgnoreCase(HOURS))
			factor *= 3600.0;
		
		return factor;
	}
	
	public String getThroughputPresentationUnits()
	{
		return throughputPresentation;
	}
	
	public double getThroughputUnitsFactor()
	{
		double factor = 1000.0;
		
		if (throughputPresentation.equalsIgnoreCase(PERMIN))
			factor *= 60.0;
		else if (throughputPresentation.equalsIgnoreCase(PERHOUR))
			factor *= 3600.0;
		
		return factor;
	}

	public double getThroughputPresentationValue(int periodMillis)
	{
		double throughput = 0;
		
		if (throughputPresentation.equalsIgnoreCase(PERSEC))
			throughput = ScapaTest.millis2ThroughputPerSecond(periodMillis);
		else if (throughputPresentation.equalsIgnoreCase(PERMIN))
			throughput = ScapaTest.millis2ThroughputPerMinute(periodMillis);
		else if (throughputPresentation.equalsIgnoreCase(PERHOUR))
			throughput = ScapaTest.millis2ThroughputPerHour(periodMillis);
		
		return throughput;
	}
	
	public int getPeriodMillis(double throughput)
	{
		int millis = Integer.MAX_VALUE;
		
		if (throughputPresentation.equalsIgnoreCase(PERSEC))
			millis = ScapaTest.throughputPerSecond2Millis((float)throughput);
		else if (throughputPresentation.equalsIgnoreCase(PERMIN))
			millis = ScapaTest.throughputPerMinute2Millis((float)throughput);
		else if (throughputPresentation.equalsIgnoreCase(PERHOUR))
			millis = ScapaTest.throughputPerHour2Millis((float)throughput);
		
		return millis;
	}

	public void selectionChanged(SelectionChangedEvent event)
	{
		Image selectionImage = null;
		String selectionLabel = null;
		String selectionDetail = null;
		
		if (!((StructuredSelection)event.getSelection()).isEmpty())
		{
			IRunQueryTreeble treeble = event.getSource()  == logsTable.getTableViewer() ? logsTable : null;
			
			if (treeble != null)
			{
				LogStack logStack = new LogStack(this, "selectionChanged()");
				
				selectionImage = treeble.getSelectionImage();
				selectionLabel = treeble.getSelectionLabel(logStack);
				selectionDetail= treeble.getSelectionDetail(logStack);
			}
		}
		
		filtersWidget.setDetails(selectionImage, selectionLabel, selectionDetail);
	}
	
	public void dispose()
	{
		LogStack logStack = new LogStack(this, "dispose()");
		
		if (statCon != null && !statCon.isDisposed())
			statCon.dispose();
		
		if (statsTable != null && !statsTable.isDisposed())
			statsTable.dispose();
		
		if (filtersWidget != null && !filtersWidget.isDisposed())
			filtersWidget.dispose();
		
		if (run != null)
			run.disconnectDatabase(logStack.methodDesc());
		
		super.dispose();
	}
	
	class ResultsWidget extends PersistedSashForm
	{
		public ResultsWidget(Composite parent)
		{
			super(parent, SWT.VERTICAL, new int[]{65,35});
		}
		
		public void setRun(CtmRun run) throws ZoomSliderConfigurationException
		{
			setUniqueSettingsId(run.getUniqueSettingsId());
			
			if (statCon != null && !statCon.isDisposed())
				statCon.setRun(run);
			
			if (statsTable != null && !statsTable.isDisposed())
				statsTable.setRun(run);
			
			if (logsTable != null && !logsTable.isDisposed())
				logsTable.setRun(run);
		}
		
		public void updateUI(LogStack logStack, boolean showGraphsArea, boolean showTimersTable, boolean showLogsTable, boolean automatic) throws ScapaJapiException, SCException, ZoomSliderConfigurationException
		{
			logStack.startMethod(this, "updateUI()", true);
			
			boolean showingGraphsArea = statCon != null && !statCon.isDisposed();
			boolean showingTimersTable = statsTable != null && !statsTable.isDisposed();
			boolean showingLogsTable = logsTable != null && !logsTable.isDisposed();
			
			boolean newGraphsArea = false;
			boolean newTimersTable = false;
			boolean newLogsTable = false;
			
			TimersModel timersTableDataCache = null;	// Cache data models for widgets that will by removed and re-added during layout (to avoid repeating queries unnecessarily).
			StppdbResultSet logsTableDataCache = null;	// This is only necessary for TimersTable and LogsTable. StatCon manages it's own cache internally.
			
			boolean refreshData = true;
			boolean doLayout = false;
			boolean sashesAdded = false;
			
			if (showingGraphsArea && !showGraphsArea)
			{
				statCon.dispose();
				statCon = null;
				showingGraphsArea = false;
				doLayout = true;
			}

			if (showingTimersTable)
			{
				if (showTimersTable)
				{
					if (!automatic)
						timersTableDataCache = statsTable.getTimersModel();
				}
				else
				{
					statsTable.dispose();
					statsTable = null;
					showingTimersTable = false;
					doLayout = true;
				}
			}
			
			if (showingLogsTable)
			{
				if (showLogsTable)
				{
					if (!automatic)
						logsTableDataCache = logsTable.getModel();
				}
				else
				{
					logsTable.dispose();
					logsTable = null;
					showingLogsTable = false;
					doLayout = true;
				}
			}
			
			if (!showingGraphsArea && showGraphsArea)	// We always want to add the graphs area first, so it always appears at the top
			{
				if (showingTimersTable)
				{
					statsTable.dispose();
					statsTable = null;
					showingTimersTable = false;
				}
				if (showingLogsTable)
				{
					logsTable.dispose();
					logsTable = null;
					showingLogsTable = false;
				}

				statCon = new StatCon(getSashForm(), RunWidget.this);
				showingGraphsArea = true;
				doLayout = true;
				sashesAdded = true;
				newGraphsArea = true;
			}
			
			if (!showingTimersTable && showTimersTable)	// We always want to add the timers-table next, so it always appears below graphs-area but above the logs-table
			{
				if (showingLogsTable)
				{
					logsTable.dispose();
					logsTable = null;
					showingLogsTable = false;
				}

				statsTable = new TimersTree(getSashForm(), RunWidget.this);
				showingTimersTable = true;
				doLayout = true;
				sashesAdded = true;
				newTimersTable = true;
			}
			
			if (!showingLogsTable && showLogsTable)	// Create the logs-table last, so it always appears at the bottom
			{
				logsTable = new LogsTable(getSashForm(), RunWidget.this);
				logsTable.setRun(run);
				logsTable.getTableViewer().addPostSelectionChangedListener(RunWidget.this);
				showingLogsTable = true;
				doLayout = true;
				sashesAdded = true;
				newLogsTable = true;
			}
			
			if (sashesAdded)
				sashesAdded();
			
			if (doLayout)
				getSashForm().layout(true);
			
			if (showingGraphsArea)
			{
				if (newGraphsArea)
					statCon.setRun(run);
					
				statCon.updateUI(logStack, newGraphsArea, automatic);
			}
			
			if (showingTimersTable)
			{
				if (newTimersTable || automatic)
				{
					refreshData = true;
					
					if (newTimersTable)
						statsTable.setRun(run);

					if (!automatic && !(refreshData = timersTableDataCache == null))
						statsTable.setTimersModel(timersTableDataCache);
						
					statsTable.updateUI(logStack, refreshData, automatic);
				}
			}
			
			if (showingLogsTable)
			{
				if (newLogsTable || automatic)
				{
					refreshData = true;
					
					if (newLogsTable)
						logsTable.setRun(run);

					if (!automatic && !(refreshData = logsTableDataCache == null))
						logsTable.setModel(logsTableDataCache);
						
					logsTable.updateUI(logStack, refreshData, automatic);
				}
			}
			
			logStack.finishMethod(TestEditorPlugin.debugger);
		}
		
		public void flushDataCache()
		{
			if (statCon != null && !statCon.isDisposed())
				statCon.flushDataCache();
			
			if (statsTable != null && !statsTable.isDisposed())
				statsTable.flushDataCache();
			
			if (logsTable != null && !logsTable.isDisposed())
				logsTable.flushDataCache();
		}
	}
}
