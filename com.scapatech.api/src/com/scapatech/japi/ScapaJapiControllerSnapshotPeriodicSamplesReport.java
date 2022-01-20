package com.scapatech.japi;

public class ScapaJapiControllerSnapshotPeriodicSamplesReport extends ScapaJapiControllerSnapshotNamedSegmentsSamplesReport
{
	int periodSize = 60000;
	int periodCount = 10;
	long maxTime = 0;
	
	protected ScapaJapiControllerSnapshotPeriodicSamplesReport(ScapaJapiController controller, String projectName, String snapshotId, String runId, String sampledMetricsFilter, String sectionsFilter, String componentsFilter, int periodSize, int periodCount, long maxTime, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws ScapaJapiException
	{
		super(controller, projectName, snapshotId, runId, sampledMetricsFilter, sectionsFilter, componentsFilter, "", agentsFilter, iterationsFilter, showEmptyTimers, showNames);
		
		this.periodSize = periodSize;
		this.periodCount = periodCount;
		this.maxTime = maxTime;
	}
	
	protected int create() throws ScapaJapiException
	{
		return jniControllerSnapshotPeriodicSamplesReportCreate();
	}
	private native int jniControllerSnapshotPeriodicSamplesReportCreate() throws ScapaJapiException;
	
	public int getPeriodSize()
	{
		return periodSize;
	}
	
	public int getPeriodCount()
	{
		return periodCount;
	}

	public long getPeriodMaxTime()
	{
		return maxTime;
	}
}
