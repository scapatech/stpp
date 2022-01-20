package com.scapatech.japi;

public abstract class ScapaJapiDatabaseQueryResultStppdb extends ScapaJapiDatabaseQueryResult
{
	String runGuid;
	String sectionsFilter;
	String componentsFilter;
	String agentsFilter;
	String iterationsFilter;
	boolean showEmpties;
	boolean showNames;
	
	protected ScapaJapiDatabaseQueryResultStppdb(ScapaJapiDatabaseConnection connection, String runGuid, String sectionsFilter, String componentsFilter, String agentsFilter, String iterationsFilter, boolean showEmpties, boolean showNames) throws ScapaJapiException
	{
		super(connection);
		
		this.runGuid = runGuid;
		this.sectionsFilter = sectionsFilter;
		this.componentsFilter = componentsFilter;
		this.agentsFilter = agentsFilter;
		this.iterationsFilter = iterationsFilter;
		this.showEmpties = showEmpties;
		this.showNames = showNames;
	}
	
	public String getRunGuid()
	{
		return runGuid != null ? runGuid : "";
	}
	
	public String getSectionsFilter()
	{
		return sectionsFilter != null ? sectionsFilter : "";
	}

	public String getComponentsFilter()
	{
		return componentsFilter != null ? componentsFilter : "";
	}

	public String getAgentsFilter()
	{
		return agentsFilter != null ? agentsFilter : "";
	}
	
	public String getIterationsFilter()
	{
		return iterationsFilter != null ? iterationsFilter : "";
	}
	
	public int getShowEmpties()
	{
		return showEmpties ? 1 : 0;
	}
	
	public int getShowNames()
	{
		return showNames ? 1 : 0;
	}
}
