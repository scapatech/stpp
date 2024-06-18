package com.scapatech.controller.dataservice.stppdb.reports;

import java.sql.Connection;

import com.scapatech.controller.SCException;
import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.utils.Utilities;

public class StppdbPeriodicTimingsReport extends StppdbTimingsReport
{
	int periodSize;
	int periodCount;
	long periodMaxTime;
	
	boolean wallTime = true;
	
	public StppdbPeriodicTimingsReport(Connection connection, String runGuid, String metricsBuffer, String sectionsFilter, String componentsFilter, String timersFilter, int periodSize, int periodCount, long periodMaxTime, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws SCException
	{
		super(connection, runGuid, metricsBuffer, sectionsFilter, componentsFilter, timersFilter, agentsFilter, iterationsFilter, showEmptyTimers, showNames);
		
		this.periodSize = periodSize;
		this.periodCount = periodCount;
		this.periodMaxTime = periodMaxTime;
		
		if (connection != null)
			stppdbResultSet = new StppdbResultSet(connection, generateSql());
	}
	
	public String generateSql() throws SCException
	{
		StringBuffer sql = new StringBuffer();
		
		String metricsSelectionClause = getMetricsSelectionClause(periodSize);
		String componentsAndTimersClause = getTimersFilteringClause();
		String sectionsClause = getSectionsFilteringClause();
		String agentsClause = getAgentsFilteringClause();
		String iterationsClause = getIterationsFilteringClause();
		
		boolean filterByComponentsOrTimers = !componentsAndTimersClause.equals("");
		
		boolean twoPartQuery = showEmptyTimers;		// With a twoPartQuery we're selecting from a (LEFT) JOIN of 2 sub-queries (one providing structure, the other data), otherwise we're just selecting (both structure and data simultaneously) directly from the Timings table.
		
		if (periodMaxTime <= 0) // Use the latest timestamp of the Run
		{
			sql.append("WITH\n");
			sql.append("\t-- Get MaxTime\n");
			sql.append("\t--\tCreate a temporary table called 'MaxTime', containing a single cell (column name is also 'MaxTime'),\n");
			sql.append("\t--\twhose value is the latest timestamp (unix-time if wallTime is true, engine-time otherwise) based on the Run's LastUpdateTime.\n\n");
			sql.append("\tMaxTime AS\n");
			sql.append("\t(\n");

			sql.append("\t\tSELECT LastUpdateTime" + (wallTime?"":"-StartTime") + " AS MaxTime FROM Runs WHERE RunGuid=" + runGuid + "\n");

			/*
			sql.append("\t\tSELECT\n");
			sql.append("\t\t\tifnull(MAX(Timings.FinishTime)" + (wallTime ? " + Runs.StartTime" : "") + ", (SELECT LastUpdateTime" + (wallTime ? "" : "-StartTime") + " FROM Runs WHERE RunGuid=" + runGuid + ")) AS MaxTime\n");
			sql.append("\t\tFROM\n");
			sql.append("\t\t\tTimings\n");
			sql.append("\t\t\tJOIN Timers USING (TimerId)\n");
			sql.append("\t\t\tJOIN Sections USING (SectionId)\n");
			sql.append("\t\t\tJOIN Components USING (ComponentId)\n");
			sql.append("\t\t\tJOIN Runs USING (RunId)\n");
			sql.append("\t\tWHERE RunGuid=" + runGuid + "\n");
			*/
			sql.append("\t)\n");			
		}
		
		sql.append("SELECT\n");
		
		sql.append("\t-- Main Query\n");
		sql.append("\t--\tThe selection here represents the main values (columns) returned in the main resultset\n\n");
		
		boolean metricsSelected = metricsSelectionClause.length() > 0;
		
		if (twoPartQuery)
		{
			sql.append("\tComponent,\n");
			sql.append("\tPeriod,\n");
			sql.append("\tSection,\n");
			sql.append("\tTimer" + (metricsSelected?",":"") + "\n");
		}
		else
		{
			sql.append("\tComponents." + (showNames ? "Name" : "ComponentId") + " AS Component,\n");
			sql.append("\t((Timings.FinishTime + Runs.StartTime)/" + periodSize + ") * " + periodSize + " AS Period,\n");
			sql.append("\t" + (showNames ? "SectionTypesLookup.Name" : "Sections.SectionId") + " AS Section,\n");
			sql.append("\tTimers." + (showNames ? "Name" : "TimerId") + " AS Timer" + (metricsSelected?",":"") + "\n");
		}
			
		if (metricsSelected)
			sql.append(Utilities.indent(metricsSelectionClause, 1) + "\n");
			
		sql.append("FROM\n");
		
		if (twoPartQuery)
		{
			sql.append("(\n");
			sql.append("\t-- Structure Sub-Query\n");
			sql.append("\t--\tIncludes a record for every possible combination of each Period (time-slot) with each of the specified\n");
			sql.append("\t--\tComponents, Sections, and Timers, regardless of whether they have any associated Timings data.\n");
			sql.append("\n");
			
			sql.append("\tWITH RECURSIVE\n");
			sql.append("\t\t-- Set Periods\n");
			sql.append("\t\t--\tUse recursion to create a temporary, single-column table containing a row for each Period,\n");
			sql.append("\t\t--\tas specified by the Period-Count configuration parameter of the periodic query.\n");
			sql.append("\t\t--\tThe value in each row is the timestamp (millis since test started) of the beginning of the Period.\n");
			sql.append("\t\tPeriods(Period) AS\n");
			sql.append("\t\t(\n");
			if (periodMaxTime > 0)
				sql.append("\t\t\tSELECT (" + periodMaxTime + "/" + periodSize + ") * " + periodSize + "\n");
			else
				sql.append("\t\t\tSELECT (SELECT (MaxTime/" + periodSize + ") * " + periodSize + " FROM MaxTime)\n");
			sql.append("\t\t\tUNION ALL\n");
			sql.append("\t\t\tSELECT Period-" + periodSize + " FROM Periods\n");
			sql.append("\t\t\tLIMIT " + periodCount + "\n");
			sql.append("\t\t)\n");

			sql.append("\tSELECT\n");
			if (showNames)
			{
				sql.append("\t\tComponents.Name AS Component,\n");
			    sql.append("\t\tSectionTypesLookup.Name AS Section,\n");
                sql.append("\t\tTimers.Name AS Timer,\n");
			}
			sql.append("\t\tComponents.ComponentId AS Component" + (showNames?"ID":"") + ",\n");
			sql.append("\t\tPeriod,\n");
			sql.append("\t\tSections.SectionId AS Section" + (showNames?"ID":"") + ",\n");
			sql.append("\t\tSections.SectionTypeId AS SectionTypeId,\n");
			sql.append("\t\tTimers.TimerId AS Timer" + (showNames?"ID":"") + "\n");
			sql.append("\tFROM\n");
			sql.append("\t\tTimers\n");
			sql.append("\t\tJOIN Sections USING (SectionId)\n");
			if (showNames)
				sql.append("\t\tJOIN SectionTypesLookup USING (SectionTypeId)\n");
			sql.append("\t\tJOIN Components USING (ComponentId)\n");
			sql.append("\t\tJOIN Runs USING (RunId)\n");
			sql.append("\t\tLEFT JOIN (SELECT Period FROM Periods)\n");
			
			sql.append("\tWHERE\n");
			
			if (filterByComponentsOrTimers)
				sql.append(Utilities.indent(componentsAndTimersClause, 2));	// If components and/or timers are specified as filters, then we don't actually need to specify the RunGuid
			else
				sql.append("\t\tRunGuid=" + runGuid + "\n");
	    		
			if (sectionsClause.length() > 0)
				sql.append("\t\tAND\n" + Utilities.indent(sectionsClause, 2));

	   		sql.append(")\n");
			sql.append("LEFT JOIN\n");
			sql.append("(\n");
			sql.append("\t-- Data Sub-Query\n");
			sql.append("\t--\tOnly contains records for the Periods (time-slots) that actually have associated Timings data.\n");
			sql.append("\n");
			sql.append("\tSELECT\n");
			sql.append("\t\tSections.ComponentId AS Component" + (showNames?"ID":"") + ",\n");
			sql.append("\t\t((Timings.FinishTime"+ (wallTime ? " + Runs.StartTime" : "") +")/" + periodSize + ") * " + periodSize + " AS Period,\n");
			sql.append("\t\tSections.SectionId AS Section" + (showNames?"ID":"") + ",\n");
			sql.append("\t\tTimers.TimerId AS Timer" + (showNames?"ID":"") + ",\n");
			sql.append("\t\tTimings.TimingId");
			
			if (includeAgents)
				sql.append(",\n\t\tTimings.AgentId");
			if (includeIterations)
				sql.append(",\n\t\tTimings.Iteration");
			if (includeResponseTime)
				sql.append(",\n\t\tTimings.StartTime,\n\t\tTimings.FinishTime");
			if (includeWaitTime)
				sql.append(",\n\t\tTimings.WaitTime");
			if (includeFails)
				sql.append(",\n\t\tTimings.FailCount");
			if (includeStartConcurrency)
				sql.append(",\n\t\tTimings.StartConcurrency");
			if (includeFinishConcurrency)
				sql.append(",\n\t\tTimings.FinishConcurrency");
			
			sql.append("\n\tFROM\n");
		}
			
		sql.append("\t\tTimings\n");
		sql.append("\t\tJOIN Timers USING (TimerId)\n");
		sql.append("\t\tJOIN Sections USING (SectionId)\n");
		if (showNames)
			sql.append("\t\tJOIN SectionTypesLookup USING (SectionTypeId)\n");
		sql.append("\t\tJOIN Components USING (ComponentId)\n");
		sql.append("\t\tJOIN Runs USING (RunId)\n");
		
		sql.append("\tWHERE\n");
		
		boolean started = false;
		
		if (sectionsClause.length() > 0)
		{
			sql.append(Utilities.indent(sectionsClause, 2));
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
		
		if (filterByComponentsOrTimers)
			sql.append((started ? "\t\tAND\n":"") + Utilities.indent(componentsAndTimersClause, 2));	// If components and/or timers are specified as filters, then we don't actually need to specify the RunGuid
		else
			sql.append((started ? "\t\tAND\n":"") + "\t\tRunGuid=" + runGuid + "\n");
		
		sql.append("\t\tAND\n\t\t(Timings.FinishTime" + (wallTime ? " + Runs.StartTime" : "") + ")> ");
		
		if (periodMaxTime > 0)
		{
			long earliestTimestamp = periodMaxTime - (periodSize * periodCount);
			
			sql.append("" + earliestTimestamp + " -- Earliest timestamp = maxTime-(periodSize*periodCount) = " + periodMaxTime + "-(" + periodSize + "*" + periodCount + ")");
		}
		else
			sql.append("(SELECT MaxTime - (" + periodCount + " * " + periodSize + ") FROM MaxTime)");

		sql.append("\n");
		
		String cmpStr = twoPartQuery ? ("Component" + (showNames?"ID":"")) : "Components.ComponentId";
		String secStr = twoPartQuery ? ("Section" + (showNames?"ID":"")) : "Sections.SectionId";
		String timStr = twoPartQuery ? ("Timer" + (showNames?"ID":"")) : "Timers.TimerId";
		
		if (twoPartQuery)
			sql.append(") AS Timings USING (" + cmpStr + ",Period," + secStr + "," + timStr + ")\n");
		
		sql.append("GROUP BY\n");
		sql.append("\tPeriod,\n");
	    sql.append("\t" + timStr + "\n");
		
	    sql.append("ORDER BY\n");
	    sql.append("\t" + cmpStr + ",\n");
    	sql.append("\tPeriod,\n");
	    sql.append("\t" + secStr + ",\n");
	    sql.append("\t" + timStr + "\n");
	    
	    return sql.toString();
	}
}
