package com.scapatech.japi;

public abstract class ScapaJapiDatabaseConnection
{
	int id;
	
	protected abstract int create() throws ScapaJapiException;
	
	private void setID(int id)
	{
		this.id = id;
	}
	
	public int getID()
	{
		return id;
	}
	
	public ScapaJapiDatabaseQueryResult query(String sql, boolean update) throws ScapaJapiException
	{
		ScapaJapiDatabaseQueryResultSql query = new ScapaJapiDatabaseQueryResultSql(this, sql, update);
		return (query.create() == ScapaJapi.SCAPAAPI_SUCCESS) ? query : null;
	}
	
	/*
	public ScapaJapiDatabaseQueryResult updateQuery(String sql) throws ScapaJapiException
	{
		ScapaJapiDatabaseQueryResultSql query = new ScapaJapiDatabaseQueryResultSql(this, sql);
		return (query.createUpdate() == ScapaJapi.SCAPAAPI_SUCCESS) ? query : null;
	}
	*/
	
	public ScapaJapiDatabaseQueryResult stppdbSegmentedTimingsQuery(String runGuid, String segmentsFilter, String metrics, String timersFilter, String sectionsFilter, String componentsFilter, String agentsFilter, String iterationsFilter, boolean showEmpties, boolean showNames) throws ScapaJapiException
	{
		ScapaJapiDatabaseQueryResult query = new ScapaJapiDatabaseQueryResultStppdbSegmentedTimings(this, runGuid, segmentsFilter, metrics, timersFilter, sectionsFilter, componentsFilter, agentsFilter, iterationsFilter, showEmpties, showNames);
		return (query.create() == ScapaJapi.SCAPAAPI_SUCCESS) ? query : null;
	}
	
	public ScapaJapiDatabaseQueryResult stppdbSegmentedSamplesQuery(String runGuid, String segmentsFilter, String metricsFilter, String sectionsFilter, String componentsFilter, String agentsFilter, String iterationsFilter, boolean showEmpties, boolean showNames) throws ScapaJapiException
	{
		ScapaJapiDatabaseQueryResult query = new ScapaJapiDatabaseQueryResultStppdbSegmentedSamples(this, runGuid, segmentsFilter, metricsFilter, sectionsFilter, componentsFilter, agentsFilter, iterationsFilter, showEmpties, showNames);
		return (query.create() == ScapaJapi.SCAPAAPI_SUCCESS) ? query : null;
	}

	public ScapaJapiDatabaseQueryResult stppdbPeriodicTimingsQuery(String runGuid, int periodSize, int periodCount, long maxTime, String metrics, String timersFilter, String sectionsFilter, String componentsFilter, String agentsFilter, String iterationsFilter, boolean showEmpties, boolean showNames) throws ScapaJapiException
	{
		ScapaJapiDatabaseQueryResult query = new ScapaJapiDatabaseQueryResultStppdbPeriodicTimings(this, runGuid, periodSize, periodCount, maxTime, metrics, timersFilter, sectionsFilter, componentsFilter, agentsFilter, iterationsFilter, showEmpties, showNames);
		return (query.create() == ScapaJapi.SCAPAAPI_SUCCESS) ? query : null;
	}

	public ScapaJapiDatabaseQueryResult stppdbPeriodicSamplesQuery(String runGuid, int periodSize, int periodCount, long maxTime, String metricsFilter, String sectionsFilter, String componentsFilter, String agentsFilter, String iterationsFilter, boolean showEmpties, boolean showNames) throws ScapaJapiException
	{
		ScapaJapiDatabaseQueryResult query = new ScapaJapiDatabaseQueryResultStppdbPeriodicSamples(this, runGuid, periodSize, periodCount, maxTime, metricsFilter, sectionsFilter, componentsFilter, agentsFilter, iterationsFilter, showEmpties, showNames);
		return (query.create() == ScapaJapi.SCAPAAPI_SUCCESS) ? query : null;
	}

	public int update(String sql) throws ScapaJapiException
	{
		return jniDatabaseUpdate(sql);
	}
	private native int jniDatabaseUpdate(String sql) throws ScapaJapiException;
	
	public int destroy() throws ScapaJapiException
	{
		return jniDatabaseDisconnect();
	}
	private native int jniDatabaseDisconnect() throws ScapaJapiException;
}
