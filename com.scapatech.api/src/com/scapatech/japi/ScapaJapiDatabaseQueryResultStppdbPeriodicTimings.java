package com.scapatech.japi;

public class ScapaJapiDatabaseQueryResultStppdbPeriodicTimings extends ScapaJapiDatabaseQueryResultStppdbPeriodic
{
	String metrics;
	String timersFilter;
	
	protected ScapaJapiDatabaseQueryResultStppdbPeriodicTimings(ScapaJapiDatabaseConnection connection, String runId, int periodSize, int periodCount, long maxTime, String metrics, String timersFilter, String sectionsFilter, String componentsFilter, String agentsFilter, String iterationsFilter, boolean showEmpties, boolean showNames) throws ScapaJapiException
	{
		super(connection, runId, periodSize, periodCount, maxTime, sectionsFilter, componentsFilter, agentsFilter, iterationsFilter, showEmpties, showNames);
		
		this.metrics = metrics;
		this.timersFilter = timersFilter;
	}
	
	protected int create() throws ScapaJapiException
	{
		return jniDatabaseQuery();
	}
	private native int jniDatabaseQuery() throws ScapaJapiException;
	
	public String getMetrics()
	{
		return metrics;
	}
	
	public String getTimersFilter()
	{
		return timersFilter;
	}
}
