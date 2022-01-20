package com.scapatech.japi;

public abstract class ScapaJapiDatabaseQueryResultStppdbSegmented extends ScapaJapiDatabaseQueryResultStppdb
{
	String segmentsFilter;
	
	protected ScapaJapiDatabaseQueryResultStppdbSegmented(ScapaJapiDatabaseConnection connection, String runGuid, String segmentsFilter, String sectionsFilter, String componentsFilter, String agentsFilter, String iterationsFilter, boolean showEmpties, boolean showNames) throws ScapaJapiException
	{
		super(connection, runGuid, sectionsFilter, componentsFilter, agentsFilter, iterationsFilter, showEmpties, showNames);
		
		this.segmentsFilter = segmentsFilter;
	}
	
	public String getSegmentsFilter()
	{
		return segmentsFilter != null ? segmentsFilter : "";
	}
}
