package com.scapatech.japi;

public class ScapaJapiDatabaseQueryResultStppdbSegmentedTimings extends ScapaJapiDatabaseQueryResultStppdbSegmented
{
	String metrics;
	String timersFilter;
	
	protected ScapaJapiDatabaseQueryResultStppdbSegmentedTimings(ScapaJapiDatabaseConnection connection, String runGuid, String segmentsFilter, String metrics, String timersFilter, String sectionsFilter, String componentsFilter, String agentsFilter, String iterationsFilter, boolean showEmpties, boolean showNames) throws ScapaJapiException
	{
		super(connection, runGuid, segmentsFilter, sectionsFilter, componentsFilter, agentsFilter, iterationsFilter, showEmpties, showNames);
		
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
