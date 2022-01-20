package com.scapatech.japi;

public class ScapaJapiControllerSnapshotNamedSegmentsSamplesReport extends ScapaJapiControllerSnapshotQuery
{
	String runId;
	String sampledMetricsFilter;
	String sectionsFilter;
	String componentsFilter;
	String segmentsFilter;
	String agentsFilter;
	String iterationsFilter;
	boolean showEmptyTimers;
	boolean showNames;
	
	protected ScapaJapiControllerSnapshotNamedSegmentsSamplesReport(ScapaJapiController controller, String projectName, String snapshotId, String runId, String sampledMetricsFilter, String sectionsFilter, String componentsFilter, String segmentsFilter, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws ScapaJapiException
	{
		super(controller, projectName, snapshotId);
		this.runId = runId;
		this.sampledMetricsFilter = sampledMetricsFilter;
		this.sectionsFilter = sectionsFilter;
		this.componentsFilter = componentsFilter;
		this.segmentsFilter = segmentsFilter;
		this.agentsFilter = agentsFilter;
		this.iterationsFilter = iterationsFilter;
		this.showEmptyTimers = showEmptyTimers;
		this.showNames = showNames;
	}
	
	protected int create() throws ScapaJapiException
	{
		return jniControllerSnapshotNamedSegmentsSamplesReportCreate();
	}
	private native int jniControllerSnapshotNamedSegmentsSamplesReportCreate() throws ScapaJapiException;
	
	public String getRunId()
	{
		return runId != null ? runId : "";
	}
	
	public String getSampledMetricsFilter()
	{
		return sampledMetricsFilter != null ? sampledMetricsFilter : "";
	}

	public String getSectionsFilter()
	{
		return sectionsFilter != null ? sectionsFilter : "";
	}

	public String getComponentsFilter()
	{
		return componentsFilter != null ? componentsFilter : "";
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
