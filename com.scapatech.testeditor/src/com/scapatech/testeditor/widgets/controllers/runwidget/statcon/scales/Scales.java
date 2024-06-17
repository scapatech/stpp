package com.scapatech.testeditor.widgets.controllers.runwidget.statcon.scales;

import java.util.ArrayList;
import java.util.Hashtable;

import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbSystemMetrics;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.model.runningtests.CtmTestComponent;
import com.scapatech.testeditor.widgets.controllers.model.runningtests.CtmTestController;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.SystemModel;
import com.scapatech.testeditor.widgets.controllers.runwidget.TimersModel;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.timers.MetricsTable;
import com.scapatech.testeditor.widgets.controllers.runwidget.statcon.StatCon;
import com.scapatech.ui.widgets.zoomslider.ZoomSlider;
import com.scapatech.ui.widgets.zoomslider.ZoomSliderConfigurationException;
import com.scapatech.utils.logger.LogStack;

public class Scales extends Composite
{
	RunWidget parentRunWidget;
	
	public static final int CONCURRENCY_SCALE 		= 0;
	public static final int THROUGHPUT_SCALE 		= 1;
	public static final int RESPONSE_TIME_SCALE		= 2;
	public static final int FAILED_APIS_SCALE 		= 3;
	public static final int ITERATIONS_SCALE 		= 4;
	public static final int AGENTS_SCALE 			= 5;
	public static final int TEST_SCALES_COUNT		= 6;
	
	public static final int PERCENT_SCALE 	= 0;
	public static final int BYTES_SCALE		= 1;
	public static final int KBYTES_SCALE	= 2;
	public static final int MBYTES_SCALE	= 3;
	public static final int GBYTES_SCALE	= 4;
	public static final int PERSEC_SCALE	= 5;
	public static final int SECS_SCALE		= 6;
	public static final int QLEN_SCALE		= 7;
	public static final int COUNT_SCALE		= 8;
	public static final int UNTITLED_SCALE	= 9;
	public static final int SYSTEM_SCALES_COUNT = 10;
	
	public static final int SCALES_COUNT = TEST_SCALES_COUNT + SYSTEM_SCALES_COUNT;

	ValueScale[] scales = new ValueScale[SCALES_COUNT];
	
	transient String cachedTimingsPresentation;
	transient String cachedThroughputPresentation;

	public static String [] scaleTitles = new String[]{"Percent", "Bytes", "Kilobytes", "Megabytes", "Gigabytes", "/sec", "Seconds", "Queue Length", "Count", ""};
	public static String [] scaleNames = new String[]{"Percent", "Bytes", "Kilobytes", "Megabytes", "Gigabytes", "/sec", "Seconds", "Queue Length", "Count", "<untitled>"};
	public static String [] scaleIds = new String[]{"percent", "bytes", "kbytes", "mbytes", "gbytes", "persec", "secs", "qlen", "count", "untitled"};
	
	public Scales(Composite parent, RunWidget runWidget)
	{
		super(parent, SWT.NONE);
		
		this.parentRunWidget = runWidget;
		
		setLayout(new GridLayout());
	}
	
	public void setRun(CtmRun run)
	{
		String runSettingsId = run.getUniqueSettingsId();
		
		for (int i=0; i<scales.length; i++)
			if (scales[i] != null)
				scales[i].setUniqueSettingsId(runSettingsId);
	}
	
	public synchronized boolean updateUI(boolean automatic) throws ScapaJapiException, ZoomSliderConfigurationException
	{
		String runSettingsId = parentRunWidget.getRun().getUniqueSettingsId();
		StppdbMetrics metrics = parentRunWidget.getMetrics(MetricsTable.GRAPH_MODE);
		StppdbSystemMetrics sysMetrics = parentRunWidget.getSystemMetricAggregations(MetricsTable.GRAPH_MODE);
		
		boolean modified = false;
		int showingCount = 0;
		
		boolean [] oldShow = new boolean [scales.length];
		boolean [] newShow = new boolean [scales.length];
		
		for (int i=0; i<scales.length; i++)
			oldShow[i] = scales[i] != null;
		
		if (parentRunWidget.getFilters().getFilterShowTimers() && parentRunWidget.getFilters().getFilterTimerIds().length > 0)
		{	
			newShow[CONCURRENCY_SCALE] = metrics.includes(StppdbMetrics.MET_CONCURRENCY_ID) || metrics.includes(StppdbMetrics.MET_STRT_CONC_ID) || metrics.includes(StppdbMetrics.MET_FINI_CONC_ID);
			newShow[THROUGHPUT_SCALE] =  metrics.includes(StppdbMetrics.MET_THROUGHPUT_ID) || metrics.includes(StppdbMetrics.MET_STRT_THRU_ID) || metrics.includes(StppdbMetrics.MET_FINI_THRU_ID);
			newShow[RESPONSE_TIME_SCALE] = metrics.includes(StppdbMetrics.MET_RESP_TIME_ID) || metrics.includes(StppdbMetrics.MET_WAIT_TIME_ID);
			newShow[FAILED_APIS_SCALE] = metrics.includes(StppdbMetrics.MET_APIS_FAIL_ID);
			newShow[ITERATIONS_SCALE] = metrics.includes(StppdbMetrics.MET_ITRNS_ID) || metrics.includes(StppdbMetrics.MET_ITRNS_FAIL_ID);
			newShow[AGENTS_SCALE] = metrics.includes(StppdbMetrics.MET_AGNTS_ID);
		}
		
		if (parentRunWidget.getFilters().getFilterShowSystem() && parentRunWidget.getFilters().getFilterSystemMetricIds().length > 0)
		{
			ArrayList<String> requiredSystemScales = parentRunWidget.getRequiredSystemScalesList();
			
			if (requiredSystemScales.size() > 0)
				for (int i=TEST_SCALES_COUNT; i<SCALES_COUNT; i++)
					newShow[i] = requiredSystemScales.contains(Scales.scaleIds[i - TEST_SCALES_COUNT]);
			
			if (!newShow[ITERATIONS_SCALE])
				newShow[ITERATIONS_SCALE] = sysMetrics.includes(StppdbMetrics.MET_ITRNS_ID);

			if (!newShow[AGENTS_SCALE])
				newShow[AGENTS_SCALE] = sysMetrics.includes(StppdbMetrics.MET_AGNTS_ID);
		}
		
		for (int i=0; i<scales.length; i++)
		{
			if (newShow[i] != oldShow[i])
				modified = true;
			
			if (newShow[i])
				showingCount++;
		}
		
		if (modified)
		{
			for (int i=0; i<scales.length; i++)
			{
				if (scales[i] != null)
				{
					scales[i].dispose();
					scales[i] = null;
				}
				oldShow[i] = false;
			}
			
			setLayout(new GridLayout(showingCount, false));
			((GridLayout)getLayout()).marginHeight = 0;
			((GridLayout)getLayout()).marginWidth = 0;
			((GridLayout)getLayout()).horizontalSpacing = 1;
			
			
			for (int i=0; i<scales.length; i++)
			{
				if (newShow[i])
				{
					switch(i)
					{
					case CONCURRENCY_SCALE:
						scales[i] = new ConcurrencyScale(this, parentRunWidget);
						break;
					case THROUGHPUT_SCALE:
						scales[i] = new ThroughputScale(this, parentRunWidget);
						break;
					case RESPONSE_TIME_SCALE:
						scales[i] = new ResponseTimeScale(this, parentRunWidget);
						break;
					case FAILED_APIS_SCALE:
						scales[i] = new FailedApisScale(this, parentRunWidget);
						break;
					case ITERATIONS_SCALE:
						scales[i] = new IterationsScale(this, parentRunWidget);
						break;
					case AGENTS_SCALE:
						scales[i] = new AgentsScale(this, parentRunWidget);
						break;
					default:
						scales[i] = new SystemScale(this, parentRunWidget, i - TEST_SCALES_COUNT);
					}
					
					if (scales[i] != null)
					{
						scales[i].setLayoutData(new GridData(GridData.FILL_VERTICAL));
						scales[i].setUniqueSettingsId(runSettingsId);
					}
				}
			}
		}

		return modified;
	}

	public StatCon getStatCon()
	{
		return parentRunWidget.getStatCon();
	}
	
	public ZoomSlider getZoomSlider(int scale)
	{
		return scales[scale] != null ? scales[scale].getZoomSlider() : null;
	}
	
	public boolean setDataRanges(LogStack logStack, boolean refreshData) throws ZoomSliderConfigurationException
	{
		boolean modified = false;
		
		ValueScale scale = null;
		double min = 0, max = 100, cntrlMax = 0, sysMin, sysMax;
		
		TimersModel timersData = getStatCon().getTimersModel();
		SystemModel systemData = getStatCon().getSystemModel();
		
		CtmTestController testController = parentRunWidget.getTestController();
		CtmTestComponent [] testComponents = null;
		boolean [] driveByConcurrencys = null;
		int [] waitTimes = null;
		
		if (testController != null && testController.isConnectedNow(true))
		{
			boolean showingControls = false;
			boolean showingDrivingMetricControls = false;
			boolean showingWaitTimeControls = false;
			
			for (int i=0; i<scales.length; i++)
			{
				if ((scale = scales[i]) != null)
					if (i == CONCURRENCY_SCALE || i == THROUGHPUT_SCALE || i == RESPONSE_TIME_SCALE)
					{
						showingControls = true;
						
						if (i == RESPONSE_TIME_SCALE)
							showingWaitTimeControls = true;
						else
							showingDrivingMetricControls = true;
					}
			}
			
			if (showingControls)
			{
				int [] componentIds = parentRunWidget.getFilters().getFilterComponentIds();
				
				testComponents = new CtmTestComponent[componentIds.length];
				
				if (showingDrivingMetricControls)
					driveByConcurrencys = new boolean[componentIds.length];
				
				if (showingWaitTimeControls)
					waitTimes = new int[componentIds.length];
	
				for (int i=0; i<testComponents.length; i++)
				{
					testComponents[i] = testController.getCtmTestComponent(parentRunWidget.getRun().helper.getComponentName(logStack, componentIds[i]));
				
					try
					{
						if (showingDrivingMetricControls)
							driveByConcurrencys[i] = testComponents[i].scapaJapiTestComponent().getDriveByConcurrency();
						
						if (showingWaitTimeControls)
							waitTimes[i] = testComponents[i].scapaJapiTestComponent().getConfiguredSimulatedWaitTime();
					}
					catch (ScapaJapiException e)
					{
						testComponents[i] = null;
					}
				}
			}
		}
		
		for (int i=0; i<scales.length; i++)
		{
			scale = scales[i];
			
			cntrlMax = 0;
			
			if (scale != null)
			{
				switch (i)
				{
				case CONCURRENCY_SCALE:
					
					min = timersData.getMinConcurrency();
					max = timersData.getMaxConcurrency();

					if (testComponents != null && driveByConcurrencys != null)
						for (int j=0; j<testComponents.length; j++)
							if (testComponents[j] != null && driveByConcurrencys[j])
								if (testComponents[j].getPopulation() > cntrlMax)
									cntrlMax = testComponents[j].getPopulation();
					break;
					
				case THROUGHPUT_SCALE:

					min = timersData.getMinThroughput();
					max = timersData.getMaxThroughput();
					
					if (testComponents != null && driveByConcurrencys != null)
						for (int j=0; j<testComponents.length && cntrlMax < 0.2; j++)
							if (testComponents[j] != null && !driveByConcurrencys[j])
								cntrlMax = 0.2;	// Period of 0.2 milliseconds = 5000 users/sec.
					break;

				case RESPONSE_TIME_SCALE:

					min = timersData.getMinResponseTime();
					max = timersData.getMaxResponseTime();
					
					if (testComponents != null && waitTimes != null)
						for (int j=0; j<testComponents.length; j++)
							if (testComponents[j] != null)
								if (waitTimes[j] > cntrlMax)
									cntrlMax = waitTimes[j];
					break;
	
				case FAILED_APIS_SCALE:
					
					min = timersData.getMinFailedApis();
					max = timersData.getMaxFailedApis();
					break;
					
				case ITERATIONS_SCALE:
					
					min = timersData.getMinIterations();
					max = timersData.getMaxIterations();
					
					if ((sysMin = systemData.getMinIterations()) < min)
						min = sysMin;
					if ((sysMax = systemData.getMaxIterations()) > max)
						max = sysMax;
					
					break;
					
				case AGENTS_SCALE:
					
					min = timersData.getMinAgents();
					max = timersData.getMaxAgents();

					if ((sysMin = systemData.getMinAgents()) < min)
						min = sysMin;
					if ((sysMax = systemData.getMaxAgents()) > max)
						max = sysMax;

					break;
					
				default:
					
					min = systemData.getMinValue(i-TEST_SCALES_COUNT);
					max = systemData.getMaxValue(i-TEST_SCALES_COUNT);
					break;
				}
				
				if (scale != null)
				{
					boolean noData = min == Double.MAX_VALUE && max == 0;
					if (noData)
						min = 0;
						
					if (scale.setDataRange(logStack, min, max, cntrlMax, refreshData && !noData))
						modified = true;
				}
			}
		}
		
		return modified;
	}
	
	public boolean updateUnits()
	{
		boolean modified = false;
		
		if (scales[THROUGHPUT_SCALE] != null)
			if (((ThroughputScale)scales[THROUGHPUT_SCALE]).configureUnits())
				modified = true;
		
		if (scales[RESPONSE_TIME_SCALE] != null)
			if (((ResponseTimeScale)scales[RESPONSE_TIME_SCALE]).configureUnits())
				modified = true;

		return modified;
	}

	public void configureIndicators(double indicatedTimestamp, int aggregationPeriod)
	{
		Hashtable<Long, Hashtable<String, Double>> indicatedTimerValues = getStatCon().getTimersModel().indicate(indicatedTimestamp, aggregationPeriod);
		Hashtable<Long, Hashtable<String, Double>> indicatedSystemValues2 = getStatCon().getSystemModel().indicate(indicatedTimestamp);
		Hashtable<Integer,Integer> metrics2Scales = parentRunWidget.getMetricScaleIds();
		
		//for (int i=0; i<TEST_SCALES_COUNT; i++)
		for (int i=0; i<SCALES_COUNT; i++)
			if (scales[i] != null)
				scales[i].configureIndicators(indicatedTimerValues, indicatedSystemValues2, metrics2Scales);
		
		/*
		Hashtable<Long, Double> indicatedSystemValues = getStatCon().getSystemModel().indicate(indicatedTimestamp);
		for (int i=TEST_SCALES_COUNT; i<SCALES_COUNT; i++)
			if (scales[i] != null)
				((SystemScale)scales[i]).configureSystemIndicators(indicatedSystemValues, metrics2Scales);
		*/
	}
	
	public void configureControls(LogStack logStack) throws ScapaJapiException
	{
		logStack.startMethod(this, "configureControls");
		
		CtmTestController ctmTestController = parentRunWidget.getTestController();
		
		for (int i=0; i<scales.length; i++)
			if (scales[i] != null)
				scales[i].setBackground(ctmTestController == null ? TestEditorPlugin.SCAPA_DISABLED_BACKGROUND : TestEditorPlugin.SCAPA_ENABLED_BACKGROUND);
		
		if (scales[CONCURRENCY_SCALE] != null || scales[THROUGHPUT_SCALE] != null || scales[RESPONSE_TIME_SCALE] != null)
		{
			try
			{
				boolean testIsControllable = ctmTestController != null && ctmTestController.isConnectedNow(true);
				
				Hashtable<String, Integer> componentNames2Ids = new Hashtable<String, Integer>();
				
				int [] filteredComponentIds = getStatCon().getFilterComponentIds();
				
				for (int i=0; i<filteredComponentIds.length; i++)
					componentNames2Ids.put(parentRunWidget.getRun().helper.getComponentName(logStack, filteredComponentIds[i]), new Integer(filteredComponentIds[i]));
				
				if (scales[CONCURRENCY_SCALE] != null)
					testIsControllable = ((ConcurrencyScale)scales[CONCURRENCY_SCALE]).configureControls(ctmTestController, testIsControllable, componentNames2Ids);

				if (scales[THROUGHPUT_SCALE] != null)
					testIsControllable = ((ThroughputScale)scales[THROUGHPUT_SCALE]).configureControls(ctmTestController, testIsControllable, componentNames2Ids);

				if (scales[RESPONSE_TIME_SCALE] != null)
					testIsControllable = ((ResponseTimeScale)scales[RESPONSE_TIME_SCALE]).configureControls(ctmTestController, testIsControllable, componentNames2Ids);
			}
			catch (Throwable t)
			{
				t.printStackTrace();
			}
		}
		
		logStack.finishMethod();
	}

	
	public void dispose()
	{
		for (int i=0; i<scales.length; i++)
			if (scales[i] != null && !scales[i].isDisposed())
			{
				scales[i].dispose();
				scales[i] = null;
			}
		
		super.dispose();
	}
}
