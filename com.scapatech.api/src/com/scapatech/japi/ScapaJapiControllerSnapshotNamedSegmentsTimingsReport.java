package com.scapatech.japi;

public class ScapaJapiControllerSnapshotNamedSegmentsTimingsReport extends ScapaJapiControllerSnapshotQuery
{
	String runId;
	String metrics;
	String sectionsFilter;
	String componentsFilter;
	String timersFilter;
	String segmentsFilter;
	String agentsFilter;
	String iterationsFilter;
	boolean showEmptyTimers;
	boolean showNames;
	
	protected ScapaJapiControllerSnapshotNamedSegmentsTimingsReport(ScapaJapiController controller, String projectName, String snapshotId, String runId, String metrics, String sectionsFilter, String componentsFilter, String timersFilter, String segmentsFilter, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws ScapaJapiException
	{
		super(controller, projectName, snapshotId);
		this.runId = runId;
		this.metrics = metrics;
		this.sectionsFilter = sectionsFilter;
		this.componentsFilter = componentsFilter;
		this.timersFilter = timersFilter;
		this.segmentsFilter = segmentsFilter;
		this.agentsFilter = agentsFilter;
		this.iterationsFilter = iterationsFilter;
		this.showEmptyTimers = showEmptyTimers;
		this.showNames = showNames;
	}
	
	protected int create() throws ScapaJapiException
	{
		return jniControllerSnapshotNamedSegmentsTimingsReportCreate();
	}
	private native int jniControllerSnapshotNamedSegmentsTimingsReportCreate() throws ScapaJapiException;
	
	public String getRunId()
	{
		return runId != null ? runId : "";
	}
	
	public String getMetrics()
	{
		return metrics != null ? metrics : "";
	}
	
	public String getSectionsFilter()
	{
		return sectionsFilter != null ? sectionsFilter : "";
	}

	public String getComponentsFilter()
	{
		return componentsFilter != null ? componentsFilter : "";
	}

	public String getTimersFilter()
	{
		return timersFilter != null ? timersFilter : "";
	}

	public String getSegmentsFilter()
	{
		return segmentsFilter != null ? segmentsFilter : "";
	}

	public String getAgentsFilter()
	{
		return agentsFilter != null ? agentsFilter : "";
	}
	
	public String getIterationsFilter()
	{
		return iterationsFilter != null ? iterationsFilter : "";
	}
	
	public int getShowEmptyTimers()
	{
		return showEmptyTimers ? 1 : 0;
	}
	
	public int getShowNames()
	{
		return showNames ? 1 : 0;
	}
}
