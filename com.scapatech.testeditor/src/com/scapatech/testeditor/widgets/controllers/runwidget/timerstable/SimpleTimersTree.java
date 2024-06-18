package com.scapatech.testeditor.widgets.controllers.runwidget.timerstable;

import org.eclipse.jface.action.IContributionManager;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.IUpdateable;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IFilters;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.ShowJSONAction;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.ShowSQLAction;
import com.scapatech.utils.logger.LogStack;

public class SimpleTimersTree extends TimersTree implements IFilters, IUpdateable
{
	static String METRICS 	= StppdbMetrics.serialiseAggregationMetric(StppdbMetrics.MET_AGNTS_ID, StppdbMetrics.AGG_CNT_ID) + "," 
							+ StppdbMetrics.serialiseAggregationMetric(StppdbMetrics.MET_ITRNS_ID, StppdbMetrics.AGG_CNT_ID) + ","
							+ StppdbMetrics.serialiseAggregationMetric(StppdbMetrics.MET_ITRNS_FAIL_ID, StppdbMetrics.AGG_CNT_ID) + ","
							+ StppdbMetrics.serialiseAggregationMetric(StppdbMetrics.MET_FINI_CONC_ID, StppdbMetrics.AGG_AVG_ID) + ","
							+ StppdbMetrics.serialiseAggregationMetric(StppdbMetrics.MET_FINI_CONC_ID, StppdbMetrics.AGG_MAX_ID) + ","
							+ StppdbMetrics.serialiseAggregationMetric(StppdbMetrics.MET_FINI_THRU_ID, StppdbMetrics.AGG_AVG_ID) + ","
							+ StppdbMetrics.serialiseAggregationMetric(StppdbMetrics.MET_RESP_TIME_ID, StppdbMetrics.AGG_AVG_ID) + ","
							+ StppdbMetrics.serialiseAggregationMetric(StppdbMetrics.MET_RESP_TIME_ID, StppdbMetrics.AGG_MAX_ID) + ","
							+ StppdbMetrics.serialiseAggregationMetric(StppdbMetrics.MET_RESP_TIME_ID, StppdbMetrics.AGG_MIN_ID) + ","
							+ StppdbMetrics.serialiseAggregationMetric(StppdbMetrics.MET_WAIT_TIME_ID, StppdbMetrics.AGG_AVG_ID);

	StppdbMetrics metrics = new StppdbMetrics();
	
	transient boolean everWasAbortable = false;
	transient int postAbortabilityRefreshCount = 0;
	
	public SimpleTimersTree(Composite parent)
	{
		super(parent, null);
		
		metrics.deserialise(METRICS);
	}
	
	public StppdbMetrics getMetrics()
	{
		return metrics;
	}
	
	public IFilters getFilters()
	{
		return this;
	}
	
	public void fillContributionManager(IContributionManager manager)
	{
		manager.add(new ShowSQLAction(getShell(), this));
		
		manager.add(new ShowJSONAction(getShell(), this));
	}

	public int[] getFilterComponentIds()
	{
		return null;
	}

	public int[] getFilterSectionIds(boolean rootOnly)
	{
		return null;
	}

	public int[] getFilterSectionTypeIds(boolean rootOnly)
	{
		return null;
	}
	
	public int[] getFilterScriptIds()
	{
		return null;
	}

	public boolean getFilterBySegments()
	{
		return false;
	}

	public String getFilterSegmentsMode()
	{
		return IFilters.SELECTED_MODE;
	}

	public int[] getFilterSegmentIds()
	{
		return null;
	}

	public int getFilterPeriodSize() 
	{
		return 0;
	}

	public int getFilterPeriodCount()
	{
		return 0;
	}

	public long getFilterPeriodMaxTime() 
	{
		return 0;
	}

	public int[] getFilterTestSegmentIds()
	{
		return null;
	}

	public int[] getFilterComponentSegmentIds(int componentId)
	{
		return null;
	}
	
	public int[] getFilterCustomSegmentIds() 
	{
		return null;
	}

	public int[] getFilterTimerIds()
	{
		return null;
	}

	public int[] getFilterComponentTimerIds(int componentId)
	{
		return null;
	}

	public int[] getFilterLogLevelIds()
	{
		return null;
	}

	public String getFilterLogString()
	{
		return null;
	}

	public int[] getFilterAgentIds()
	{
		return null;
	}

	public int[] getFilterIterations()
	{
		return null;
	}

	public int getFilterMaxLogs()
	{
		return 0;
	}
	
	public int[] getFilterSystemMetricIds()
	{
		return null;
	}
	

	public boolean getFilterShowTimers(boolean timersSelected)
	{
		return true;
	}

	public boolean getFilterShowSystem(boolean metricsSelected)
	{
		return false;
	}

	/*
	 *  This is auto-refresh pulse, from 'above'. It should already have the conch.
	 *  
	 *  Updates UI only if selected run is running, or if it was running up to 2 pulses ago (which is a wee hack to avoid missing test termination) - needs improved.
	 */
	public void iUIUpdate()
	{
		LogStack logStack = new LogStack(this, "AutoRefresh");

		try
		{
			if (run != null && ((everWasAbortable = run.isAbortable()) || run.isModified()))
				updateUI(logStack, false, true);
			else if (everWasAbortable && postAbortabilityRefreshCount++ < 2)
				updateUI(logStack, false, true);
		}
		catch (Exception e)
		{
			TestEditorPlugin.debugger.error(logStack.methodDesc(), "Unexpected Exception updating tree", e);
		}
	}
}
