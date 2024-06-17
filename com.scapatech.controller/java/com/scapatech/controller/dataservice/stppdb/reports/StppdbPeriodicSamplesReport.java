package com.scapatech.controller.dataservice.stppdb.reports;

import java.sql.Connection;

import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.utils.Utilities;

public class StppdbPeriodicSamplesReport extends StppdbSamplesReport
{
	long runStartTime;
	long runLastUpdateTime;
	
	int periodSize;
	int periodCount;
	long periodMaxTime;
	
	boolean wallTime = true;
	
	public StppdbPeriodicSamplesReport(Connection connection, String runGuid, String metricsBuffer, String sectionsFilter, String componentsFilter, String sampledMetricsFilter, int periodSize, int periodCount, long periodMaxTime, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws SCException
	{
		super(connection, runGuid, metricsBuffer, sectionsFilter, componentsFilter, sampledMetricsFilter, agentsFilter, iterationsFilter, showEmptyTimers, showNames);
		
		this.periodSize = periodSize;
		this.periodCount = periodCount;
		this.periodMaxTime = periodMaxTime;
		
		if (connection != null)
		{
			StppdbResultSet runTimes = new StppdbResultSet(connection, "SELECT StartTime, LastUpdateTime FROM Runs WHERE RunGuid=" + runGuid);
			if (runTimes.getRowCount() > 0)
			{
				runStartTime = runTimes.getCellAsLong(0, 0);
				runLastUpdateTime = runTimes.getCellAsLong(0, 1);
				
				stppdbResultSet = new StppdbResultSet(connection, generateSql());
				
				runTimes.close();
			}
			else
			{
				stppdbResultSet = new StppdbResultSet("");
				
				runTimes.close();
				
				//throw new SCException(SCProtocol.USEAGE_ERR, "RunGuid:[" + runGuid + "] not found in Runs table");
			}
		}
	}
	
	public void setRunStartAndLastUpdateTimes(long startTime, long lastUpdateTime)
	{
		this.runStartTime = startTime;
		this.runLastUpdateTime = lastUpdateTime;
	}
	
	public String generateSql() throws SCException
	{
		StringBuffer sql = new StringBuffer();
		
		String metricsSelectionClause = getMetricsSelectionClause(periodSize);
		String componentsAndMetricsClause = getComponentsMetricsFilteringClause();
		String sectionsClause = getSectionsFilteringClause();
		String agentsClause = getAgentsFilteringClause();
		String iterationsClause = getIterationsFilteringClause();
		
		boolean twoPartQuery = showEmpties;		// With a twoPartQuery we're selecting from a (LEFT) JOIN of 2 sub-queries (one providing structure, the other data), otherwise we're just selecting (both structure and data simultaneously) directly from the Timings table.
		
		boolean filterBySection = !sectionsClause.equals("");
		boolean filterByComponentsOrMetrics = !componentsAndMetricsClause.equals("");
		
		sql.append("SELECT\n");
		
		sql.append("\t-- Main Query\n");
		sql.append("\t--\tThe selection here represents the main values (columns) returned in the main resultset\n");
		if (!twoPartQuery)
		{
			if (wallTime)
				sql.append("\t--\tRun StartTime = " + runStartTime + "\n");
			sql.append("\t--\tSpecified period-size = " + periodSize + "\n");

		}
		sql.append("\n");
		
		boolean metricsSelected = metricsSelectionClause.length() > 0;
		
		if (twoPartQuery)
		{
			sql.append("\tComponent,\n");
			sql.append("\tPeriod,\n");
			sql.append("\tSection,\n");
			sql.append("\tSampledMetric" + (metricsSelected?",":"") + "\n");
		}
		else
		{
			sql.append("\t" + (showNames ? "Components.Name" : "Sections.ComponentId") + " AS Component,\n");
			if (wallTime)
				sql.append("\t((Samples.FinishTime + " + runStartTime + ")/" + periodSize + ") * " + periodSize + " AS Period,\n");
			else
				sql.append("\t(Samples.FinishTime/" + periodSize + ") * " + periodSize + " AS Period,\n");
			sql.append("\t" + (showNames ? "SectionTypesLookup.Name" : "Sections.SectionId") + " AS Section,\n");
			sql.append("\tSampledMetrics." + (showNames ? "Name" : "SampledMetricId") + " AS SampledMetric" + (metricsSelected?",":"") + "\n");
		}
			
		if (metricsSelected)
			sql.append(Utilities.indent(metricsSelectionClause, 1) + "\n");
			
		sql.append("FROM\n");
		
		if (twoPartQuery)
		{
			sql.append("(\n");
			sql.append("\t-- Structure Sub-Query\n");
			sql.append("\t--\tIncludes a record for every possible combination of each Period (time-slot) with each of the specified\n");
			sql.append("\t--\tComponents, Sections, and SampledMetrics, regardless of whether they have any associated records in the SampledData table.\n");
			sql.append("\n");
			
			sql.append("\tWITH RECURSIVE\n");
			sql.append("\t\t-- Set Periods\n");
			sql.append("\t\t--\tUse recursion to create a temporary, single-column table containing a row for each Period,\n");
			sql.append("\t\t--\tas specified by the Period-Count configuration parameter of the periodic query.\n");
			sql.append("\t\t--\tThe value in each row is the timestamp (unix time in millis) of the beginning of the Period.\n");
			sql.append("\t\tPeriods(Period) AS\n");
			sql.append("\t\t(\n");
			
			
			long maxTime = periodMaxTime > 0 ? periodMaxTime : runLastUpdateTime;
			sql.append("\t\t\t--\t" + (periodMaxTime > 0 ? "Specified max-time = " : "Runs's LastUpateTime = ") + maxTime + "\n");
			sql.append("\t\t\t--\tSpecified period-size = " + periodSize + "\n");
			sql.append("\t\t\t--\tSpecified period-count = " + periodCount + "\n");
			sql.append("\t\t\tSELECT (" + maxTime + "/" + periodSize + ") * " + periodSize + "\n");
			sql.append("\t\t\tUNION ALL\n");
			sql.append("\t\t\tSELECT Period-" + periodSize + " FROM Periods\n");
			sql.append("\t\t\tLIMIT " + periodCount + "\n");
			sql.append("\t\t)\n");

			sql.append("\tSELECT\n");
			if (showNames)
			{
				sql.append("\t\tComponents.Name AS Component,\n");
			    sql.append("\t\tSectionTypesLookup.Name AS Section,\n");
                sql.append("\t\tMetricsLookup.Name AS Metric,\n");
			}
			sql.append("\t\tSections.ComponentId AS Component" + (showNames?"ID":"") + ",\n");
			sql.append("\t\tPeriod,\n");
			sql.append("\t\tSections.SectionId AS Section" + (showNames?"ID":"") + ",\n");
			if (showNames)
				sql.append("\t\tSections.SectionTypeId AS SectionTypeId,\n");
			sql.append("\t\tSampledMetrics.SampledMetricId AS SampledMetric" + (showNames?"ID":"") + "\n");
			sql.append("\tFROM\n");
			sql.append("\t\tSampledMetrics\n");
			sql.append("\t\tJOIN Sections USING (SectionId)\n");
			if (filterBySection || showNames)
				sql.append("\t\tJOIN SectionTypesLookup USING (SectionTypeId)\n");
			if (showNames || !filterByComponentsOrMetrics)
			{
				sql.append("\t\tJOIN Components USING (ComponentId)\n");
				sql.append("\t\tJOIN Runs USING (RunId)\n");
			}
			sql.append("\t\tLEFT JOIN (SELECT Period FROM Periods)\n");
			
			sql.append("\tWHERE\n");
			
			if (filterByComponentsOrMetrics)
				sql.append(Utilities.indent(componentsAndMetricsClause, 2));	// If components and/or timers are specified as filters, then we don't actually need to specify the RunGuid
			else
				sql.append("\t\tRunGuid=" + runGuid + "\n");
	    		
			if (filterBySection)
				sql.append("\t\tAND\n" + Utilities.indent(sectionsClause, 2));

	   		sql.append(")\n");
			sql.append("LEFT JOIN\n");
			sql.append("(\n");
			sql.append("\t-- Data Sub-Query\n");
			sql.append("\t--\tOnly contains records for the Periods (time-slots) that actually have associated Samples data.\n");
			if (wallTime)
				sql.append("\t--\tRun StartTime = " + runStartTime + "\n");
			sql.append("\t--\tSpecified period-size = " + periodSize + "\n");

			sql.append("\n");
			sql.append("\tSELECT\n");
			sql.append("\t\tSections.ComponentId AS Component" + (showNames?"ID":"") + ",\n");
			if (wallTime)
				sql.append("\t\t((Samples.FinishTime + " + runStartTime + ")/" + periodSize + ") * " + periodSize + " AS Period,\n");
			else
				sql.append("\t\t(Samples.FinishTime/" + periodSize + ") * " + periodSize + " AS Period,\n");
			sql.append("\t\tSections.SectionId AS Section" + (showNames?"ID":"") + ",\n");
			sql.append("\t\tSampledMetrics.SampledMetricId AS SampledMetric" + (showNames?"ID":""));
			
			if (includeAgents)
				sql.append(",\n\t\tSamples.AgentId");
			if (includeIterations)
				sql.append(",\n\t\tSamples.SampleId");
			sql.append(",\n\t\tSampledValues.Value");
			
			sql.append("\n\tFROM\n");
		}
		
		sql.append("\t\tSampledMetrics\n");
		sql.append("\t\tJOIN Sections USING (SectionId)\n");
		if (filterBySection || showNames)
			sql.append("\t\tJOIN SectionTypesLookup USING (SectionTypeId)\n");
		if (showNames || !filterByComponentsOrMetrics)
		{
			sql.append("\t\tJOIN Components USING (ComponentId)\n");
			sql.append("\t\tJOIN Runs USING (RunId)\n");
		}
		sql.append("\t\tJOIN SampledValues USING (SampledMetricId)\n");
		sql.append("\t\tJOIN Samples USING (SampleId)\n");
		
		sql.append("\tWHERE\n");
		
		boolean started = false;
		
		long maxSampledFinishTime = ((periodMaxTime > 0 ? periodMaxTime : runLastUpdateTime) - runStartTime) + periodSize;
		long minSampledFinishTime = maxSampledFinishTime - (periodSize * periodCount);

		if (periodMaxTime > 0 && periodMaxTime < runLastUpdateTime)
		{
			sql.append((started ? "\t\tAND\n":"") + "\t\tSamples.FinishTime <= " + maxSampledFinishTime + "\t-- Max Sample time, calculated from " + (periodMaxTime > 0 ? "specified max-time, Run's Start Time,":"Run's LastUpdateTime and StartTime") + " and period-size\n");
			started = true;
		}
			
		if (minSampledFinishTime > 0)
		{
			sql.append((started ? "\t\tAND\n":"") + "\t\tSamples.FinishTime > " + minSampledFinishTime + "\t-- Min Sample time, calculated from " + (periodMaxTime > 0 ? "specified max-time":"Run's LastUpdateTime") + ", period-count and period-size, and Run's Start Time\n");
			started = true;
		}
			
		if (agentsClause.length() > 0)
		{
			sql.append((started ? "\t\tAND\n":"") + Utilities.indent(agentsClause, 2));
			started = true;
		}

		if (iterationsClause.length() > 0)
		{
			sql.append((started ? "\t\tAND\n":"") + Utilities.indent(iterationsClause, 2));
			started = true;
		}
		
		if (sectionsClause.length() > 0)
		{
			sql.append((started ? "\t\tAND\n":"") + Utilities.indent(sectionsClause, 2));
			started = true;
		}

		if (filterByComponentsOrMetrics)
			sql.append((started ? "\t\tAND\n":"") + Utilities.indent(componentsAndMetricsClause, 2));	// If components and/or timers are specified as filters, then we don't actually need to specify the RunGuid
		else
			sql.append((started ? "\t\tAND\n":"") + "\t\tRunGuid=" + runGuid + "\n");
		
		sql.append("\n");
		
		String cmpStr = twoPartQuery ? ("Component" + (showNames?"ID":"")) : "Component";
		String secStr = twoPartQuery ? ("Section" + (showNames?"ID":"")) : "Section";
		String metStr = twoPartQuery ? ("SampledMetric" + (showNames?"ID":"")) : "SampledMetric";
		
		if (twoPartQuery)
			sql.append(") AS SampledValues USING (" + cmpStr + ", Period, " + secStr + ", " + metStr + ")\n");
		
		sql.append("GROUP BY\n");
		sql.append("\tPeriod,\n");
	    sql.append("\t" + metStr + "\n");
		
	    sql.append("ORDER BY\n");
	    sql.append("\t" + cmpStr + ",\n");
    	sql.append("\tPeriod,\n");
	    sql.append("\t" + secStr + ",\n");
	    sql.append("\t" + metStr + "\n");
	    
	    return sql.toString();
	}
}
