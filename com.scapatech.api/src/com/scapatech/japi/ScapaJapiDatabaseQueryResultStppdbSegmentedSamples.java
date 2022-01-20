package com.scapatech.japi;

public class ScapaJapiDatabaseQueryResultStppdbSegmentedSamples extends ScapaJapiDatabaseQueryResultStppdbSegmented
{
	String metricsFilter;
	
	protected ScapaJapiDatabaseQueryResultStppdbSegmentedSamples(ScapaJapiDatabaseConnection connection, String runId, String segmentsFilter, String metricsFilter, String sectionsFilter, String componentsFilter, String agentsFilter, String iterationsFilter, boolean showEmpties, boolean showNames) throws ScapaJapiException
	{
		super(connection, runId, segmentsFilter, sectionsFilter, componentsFilter, agentsFilter, iterationsFilter, showEmpties, showNames);
		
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
