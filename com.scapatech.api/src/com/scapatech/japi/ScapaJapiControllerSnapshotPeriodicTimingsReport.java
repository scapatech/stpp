package com.scapatech.japi;

public class ScapaJapiControllerSnapshotPeriodicTimingsReport extends ScapaJapiControllerSnapshotNamedSegmentsTimingsReport
{
	int periodSize = 60000;
	int periodCount = 10;
	long maxTime = 0;
	
	protected ScapaJapiControllerSnapshotPeriodicTimingsReport(ScapaJapiController controller, String projectName, String snapshotId, String runId, String metrics, String sectionsFilter, String componentsFilter, String timersFilter, int periodSize, int periodCount, long maxTime, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws ScapaJapiException
	{
		super(controller, projectName, snapshotId, runId, metrics, sectionsFilter, componentsFilter, timersFilter, "", agentsFilter, iterationsFilter, showEmptyTimers, showNames);
		
		this.periodSize = periodSize;
		this.periodCount = periodCount;
		this.maxTime = maxTime;
	}
	
	protected int create() throws ScapaJapiException
	{
		return jniControllerSnapshotPeriodicTimingsReportCreate();
	}
	private native int jniControllerSnapshotPeriodicTimingsReportCreate() throws ScapaJapiException;
	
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
