package com.scapatech.japi;

public class ScapaJapiDatabaseQueryResultStppdbPeriodicSamples extends ScapaJapiDatabaseQueryResultStppdbPeriodic
{
	String metricsFilter;
	
	protected ScapaJapiDatabaseQueryResultStppdbPeriodicSamples(ScapaJapiDatabaseConnection connection, String runId, int periodSize, int periodCount, long maxTime, String metricsFilter, String sectionsFilter, String componentsFilter, String agentsFilter, String iterationsFilter, boolean showEmpties, boolean showNames) throws ScapaJapiException
	{
		super(connection, runId, periodSize, periodCount, maxTime, sectionsFilter, componentsFilter, agentsFilter, iterationsFilter, showEmpties, showNames);
		
		this.metricsFilter = metricsFilter;
	}
	
	protected int create() throws ScapaJapiException
	{
		return jniDatabaseQuery();
	}
	private native int jniDatabaseQuery() throws ScapaJapiException;
	
	public String getMetricsFilter()
	{
		return metricsFilter;
	}
}
