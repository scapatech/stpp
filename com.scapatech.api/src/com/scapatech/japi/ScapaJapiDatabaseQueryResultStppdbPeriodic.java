package com.scapatech.japi;

public abstract class ScapaJapiDatabaseQueryResultStppdbPeriodic extends ScapaJapiDatabaseQueryResultStppdb
{
	int periodSize;
	int periodCount;
	long maxTime;
	
	protected ScapaJapiDatabaseQueryResultStppdbPeriodic(ScapaJapiDatabaseConnection connection, String runId, int periodSize, int periodCount, long maxTime, String sectionsFilter, String componentsFilter, String agentsFilter, String iterationsFilter, boolean showEmpties, boolean showNames) throws ScapaJapiException
	{
		super(connection, runId, sectionsFilter, componentsFilter, agentsFilter, iterationsFilter, showEmpties, showNames);
		
		this.periodSize = periodSize;
		this.periodCount = periodCount;
		this.maxTime = maxTime;
	}
	
	public int getPeriodSize()
	{
		return periodSize;
	}
	
	public int getPeriodCount()
	{
		return periodCount;
	}

	public long getMaxTime()
	{
		return maxTime;
	}
}
