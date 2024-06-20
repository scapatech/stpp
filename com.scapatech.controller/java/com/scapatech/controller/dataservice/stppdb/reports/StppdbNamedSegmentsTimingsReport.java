package com.scapatech.controller.dataservice.stppdb.reports;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;

import com.scapatech.controller.SCException;
import com.scapatech.controller.dataservice.stppdb.STPPDB;
import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.japi.ScapaJapi;
import com.scapatech.utils.SQLUtils;
import com.scapatech.utils.Utilities;

public class StppdbNamedSegmentsTimingsReport extends StppdbTimingsReport
{
	protected boolean namedScriptsSupported = false; // If the Sections table has been upgraded (to support Named Scripts) then it will have 2 extra columns (ParentSectionId and Name).
	
	String segmentsFilter;
	
	// Structures to help arrange the segments filters wrt their components.
	ArrayList<Integer> testSegmentsFilter = new ArrayList<Integer>();
	Hashtable<Integer, ArrayList<Integer>> componentSegmentsFilter = new Hashtable<Integer, ArrayList<Integer>>();
	
	boolean showSegments = false;
	
	public StppdbNamedSegmentsTimingsReport(Connection connection, String runGuid, String metricsBuffer, String sectionsFilter, String componentsFilter, String timersFilter, String segmentsFilter, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws SCException
	{
		super(connection, runGuid, metricsBuffer, sectionsFilter, componentsFilter, timersFilter, agentsFilter, iterationsFilter, showEmptyTimers, showNames);
		
		this.segmentsFilter = segmentsFilter;

		if (connection != null)
		{
			try
			{
				new StppdbResultSet(connection, "SELECT ParentSectionId, Name FROM Sections LIMIT 1").close();
				namedScriptsSupported = true;
			}
			catch (SCException e){}

			sortSegments(connection);
			
			stppdbResultSet = new StppdbResultSet(connection, generateSql());
		}
	}
	
	public void setNamedScriptsSupported(boolean namedScriptsSupported)
	{
		this.namedScriptsSupported = namedScriptsSupported;
	}
	
	public int[] getFilterSegmentIds() 
	{
		return Utilities.getIntArray(ScapaJapi.string2StringArray(segmentsFilter));
	}
	
	public String generateSql() throws SCException
	{
		StringBuffer sql = new StringBuffer();
		
		String metricsBuffer = getMetricsSelectionClause(0);
		
		String componentsAndTimersClause = getTimersFilteringClause();
		String sectionsClause = getSectionsFilteringClause();
		String agentsClause = getAgentsFilteringClause();
		String iterationsClause = getIterationsFilteringClause();
		String segmentsClause = getSegmentFilteringClause();
		
		boolean filterByComponentsOrTimers = !componentsAndTimersClause.equals("");

		boolean twoPartQuery = showEmptyTimers;		// With a twoPartQuery we're selecting from a (LEFT) JOIN of 2 sub-queries (one providing structure, the other data), otherwise we're just selecting (both structure and data simultaneously) directly from the Timings table.
		boolean includeDurations = false;
		
		boolean started = false;	// Just a little temporary boolean we can re-use, typically to keep track of when we've handled the first item in a list of some kind.
		
		StppdbMetrics m = new StppdbMetrics();
		m.deserialise(metrics);
		
		includeDurations = m.includes(StppdbMetrics.MET_CONCURRENCY_ID) || m.includes(StppdbMetrics.MET_THROUGHPUT_ID);
		
		if (showSegments)
		{
			sql.append("WITH\n");
			sql.append("\tMainSegmentTypes AS\n");
			sql.append("\t(\n");
			sql.append("\t\t-- Main Segment Types\n");
			sql.append("\t\t--\tFor efficiency, cache the SegmentTypeIds of the test's main, structural segments (as opposed to custom or control-change\n");
			sql.append("\t\t--\tsegments) in a temporary table. Timings can be matched to such segments purely using ids, i.e. without matching timestamps,\n");
			sql.append("\t\t--\twhich is more efficient. This temp table just provides an efficient way to identify those particular segments.\n\n");
			sql.append("\t\tSELECT\n");
			sql.append("\t\t\tSegmentTypeId\n");
			sql.append("\t\tFROM\n");
			sql.append("\t\t\tSegmentTypesLookup\n");
			sql.append("\t\tWHERE\n");
			sql.append("\t\t\tDescription IN (");
			for (int i=0; i<STPPDB.mainSegmentTypeNames.size(); i++)
				sql.append((i==0?"":",") + "'" + STPPDB.mainSegmentTypeNames.get(i) + "'");
			sql.append(")\n");
			sql.append("\t)");
			
			if (includeDurations)
			{
				sql.append(",\n");
				sql.append("\tDurations(SegmentId, Duration) AS\n");
				sql.append("\t(\n");
				sql.append("\t\t-- Segment Durations\n");
				sql.append("\t\t--\tSince calculated metrics; " + StppdbMetrics.MET_CONCURRENCY_NAME + " and/or " + StppdbMetrics.MET_THROUGHPUT_NAME + " are selected\n");
				sql.append("\t\t--\twe need to create a temporary 'Durations' table to hold the durations of the selected Segments, for use in calculating those metric values.\n\n");
				sql.append(Utilities.indent(getSegmentDurationsSql(segmentsClause), 2));
				sql.append("\t)\n");
			}
			else
				sql.append("\n");
		}
		else if (includeDurations)
		{
			sql.append("WITH\n");
			sql.append("\tDurations(SectionId, Duration) AS\n");
			sql.append("\t(\n");
			sql.append("\t\t-- Section Durations\n");
			sql.append("\t\t--\tSince calculated metrics " + StppdbMetrics.MET_CONCURRENCY_NAME + " and/or " + StppdbMetrics.MET_THROUGHPUT_NAME + " are selected\n");
			sql.append("\t\t--\twe need to create a temporary table to hold the durations of the selected Sections, for use in calculating those metric values.\n\n");
			sql.append(Utilities.indent(getSectionDurationsSql(sectionsClause), 2));
			sql.append("\t)\n");
		}
		
		sql.append("SELECT\n");
		
		sql.append("\t-- Main Query\n");
		sql.append("\t--\tThe selection here represents the main values (columns) returned in the main resultset\n\n");
		
		boolean metricsSelected = metricsBuffer.length() > 0;
		
		if (twoPartQuery)
		{
			sql.append("\tComponent,\n");
			if (showSegments)
				sql.append("\tSegment,\n");
			sql.append("\tSection,\n");
			sql.append("\tTimer" + (metricsSelected?",":"") + "\n");
		}
		else
		{
			sql.append("\tComponents." + (showNames ? "Name" : "ComponentId") + " AS Component,\n");
			if (showSegments)
				sql.append("\tSegments." + (showNames ? "Description" : "SegmentId") + " AS Segment,\n");
			sql.append("\t" + (showNames ? "SectionTypesLookup.Name" : "Sections.SectionId") + " AS Section,\n");
			sql.append("\tTimers." + (showNames ? "Name" : "TimerId") + " AS Timer" + (metricsSelected?",":"") + "\n");
		}
			
		if (metricsSelected)
			sql.append(Utilities.indent(metricsBuffer.toString(), 1) + "\n");
			
		sql.append("FROM\n");
		
		if (twoPartQuery)
		{
			sql.append("(\n");
			sql.append("\t-- Structure Sub-Query\n");
			sql.append("\t--\tIncludes a record for every possible combination of the specified Segments,\n");
			sql.append("\t--\tSections, and Timers, regardless of whether they have any associated Timings data.\n");
			sql.append("\n");
			
			sql.append("\tSELECT\n");
			if (showNames)
			{
				sql.append("\t\tComponents.Name AS Component,\n");
				if (showSegments)
					sql.append("\t\tSegments.Description AS Segment,\n");
			    sql.append("\t\tSectionTypesLookup.Name AS Section,\n");
                sql.append("\t\tTimers.Name AS Timer,\n");
			}
			sql.append("\t\tComponents.ComponentId AS Component" + (showNames?"ID":"") + ",\n");
			if (showSegments)
				sql.append("\t\tSegments.SegmentId AS Segment" + (showNames?"ID":"") + ",\n");
			sql.append("\t\tSections.SectionId AS Section" + (showNames?"ID":"") + ",\n");
			if (namedScriptsSupported)
				sql.append("\t\tSections.ParentSectionId" + (showNames?"ID":"") + ",\n");
			sql.append("\t\tSections.SectionTypeId,\n");
			if (namedScriptsSupported)
				sql.append("\t\tParentSections.SectionTypeId,\n");
			if (includeDurations)
				sql.append("\t\tDurations.Duration AS Duration,\n");

			sql.append("\t\tTimers.TimerId AS Timer" + (showNames?"ID":"") + "\n");
			sql.append("\tFROM\n");
			sql.append("\t\tTimers\n");
			sql.append("\t\tJOIN Sections USING (SectionId)\n");
			
			if (namedScriptsSupported)
				sql.append("\t\tLEFT JOIN Sections AS ParentSections ON (Sections.ParentSectionId = ParentSections.SectionId)\n");
			
			if (includeDurations && !showSegments)
				sql.append("\t\tJOIN Durations USING (SectionId)\n");
			
			if (showNames)
				sql.append("\t\tJOIN SectionTypesLookup USING (SectionTypeId)\n");
			sql.append("\t\tJOIN Components USING (ComponentId)\n");
			if (showSegments || !filterByComponentsOrTimers)
				sql.append("\t\tJOIN Runs USING (RunId)\n");
			
			if (showSegments)
			{
				sql.append("\t\tJOIN Segments ON\n");
				sql.append("\t\t(\n");
				
		        sql.append("\t\t\tSegments.RunId = Runs.RunId\n");
		        
		        sql.append("\t\t\tAND\n");
		        sql.append("\t\t\t(\n");
		        sql.append("\t\t\t\tSegments.ComponentId IS NULL\n");
		        sql.append("\t\t\t\tOR\n");
		       	sql.append("\t\t\t\tSegments.ComponentId = Components.ComponentId\n");
		        sql.append("\t\t\t)\n");
		        
		        sql.append("\t\t\tAND\n");
		        sql.append("\t\t\t(\n");
		        
		        boolean comtemporarySegments = true;	// Contemporary Segments 'know' their SectionType.
		        
		        if(comtemporarySegments)
		        {
		        	// Contemporary Segments know their SectionType, meaning we can directly match Segments to Sections.
		        	// Note: We match by the new 'Script' Sections by their parent Sections. 
		        	
		            if (namedScriptsSupported)
		            {
			            sql.append("\t\t\t\t(\n");   
			            sql.append("\t\t\t\t\tSections.ParentSectionId IS NULL\n");
			            sql.append("\t\t\t\t\tAND\n");
			            sql.append("\t\t\t\t\tSegments.SectionTypeId=Sections.SectionTypeId\n");
			            sql.append("\t\t\t\t)\n");
			            sql.append("\t\t\t\tOR\n");
			            sql.append("\t\t\t\t\tSegments.SectionTypeId=ParentSections.SectionTypeId\n");
		            }
		            else
		            	
		            	sql.append("\t\t\t\tSegments.SectionTypeId=Sections.SectionTypeId\n");
		        }
		        else
		        {
		        	// Originally, Segments didn't know their SectionType and so we had to use timestamps to match Segments to Sections.
		        	
		        	// This code-branch is unused.
		        	
			        if (includeInitialisation)
			        {
			            sql.append("\t\t\t\t(\n");   
			            if (namedScriptsSupported)
			            {
				            sql.append("\t\t\t\t\t(\n");   
				            sql.append("\t\t\t\t\t\tSections.SectionTypeId=1    -- Initialisation\n");
				            sql.append("\t\t\t\t\t\tOR\n");
				            sql.append("\t\t\t\t\t\tParentSections.SectionTypeId=1\n");
				            sql.append("\t\t\t\t\t)\n");
			            }
			            else
			            	sql.append("\t\t\t\t\tSections.SectionTypeId=1    -- Initialisation\n");
			            sql.append("\t\t\t\t\tAND\n");
			            sql.append("\t\t\t\t\tSegments.StartTime >= Runs.InitialisationStartTime\n");
			            sql.append("\t\t\t\t\tAND\n");
			            sql.append("\t\t\t\t\t(\n");
			            sql.append("\t\t\t\t\t\t(\n");
			            sql.append("\t\t\t\t\t\t\tSegments.FinishTime IS NULL\n");
			            sql.append("\t\t\t\t\t\t\tAND\n");
			            sql.append("\t\t\t\t\t\t\tRuns.InitialisationFinishTime IS NULL\n");
			            sql.append("\t\t\t\t\t\t)\n");
			            sql.append("\t\t\t\t\t\tOR\n");
						sql.append("\t\t\t\t\t\tSegments.FinishTime <= Runs.InitialisationFinishTime\n");
			            sql.append("\t\t\t\t\t)\n");
			            sql.append("\t\t\t\t)\n");
			            sql.append("\t\t\t\tOR\n");
			        }
			        if (includeMainLoop)
			        {
			            sql.append("\t\t\t\t(\n");
			            if (namedScriptsSupported)
			            {
				            sql.append("\t\t\t\t\t(\n");
				            sql.append("\t\t\t\t\t\tSections.SectionTypeId=2    -- Main Loop\n");
				            sql.append("\t\t\t\t\t\tOR\n");
				            sql.append("\t\t\t\t\t\tParentSections.SectionTypeId=2\n");
				            sql.append("\t\t\t\t\t)\n");
			            }
			            else
			            	sql.append("\t\t\t\t\tSections.SectionTypeId=2    -- Main Loop\n");
			            sql.append("\t\t\t\t\tAND\n");
			            sql.append("\t\t\t\t\tSegments.StartTime >= Runs.InitialisationFinishTime\n");
			            sql.append("\t\t\t\t\tAND\n");
			            sql.append("\t\t\t\t\t(\n");
			            sql.append("\t\t\t\t\t\t(\n");
			            sql.append("\t\t\t\t\t\t\tRuns.FinalisationStartTime IS NOT NULL\n");
			            sql.append("\t\t\t\t\t\t\tAND\n");
			            sql.append("\t\t\t\t\t\t\tSegments.FinishTime IS NOT NULL\n");
			            sql.append("\t\t\t\t\t\t\tAND\n");
			            sql.append("\t\t\t\t\t\t\tSegments.FinishTime <= Runs.FinalisationStartTime\n");
			            sql.append("\t\t\t\t\t\t)\n");
			            sql.append("\t\t\t\t\t\tOR\n");
			            sql.append("\t\t\t\t\t\t(\n");
			            sql.append("\t\t\t\t\t\t\tRuns.AbortTime IS NOT NULL\n");
			            sql.append("\t\t\t\t\t\t\tAND\n");
			            sql.append("\t\t\t\t\t\t\tSegments.FinishTime IS NOT NULL\n");
			            sql.append("\t\t\t\t\t\t\tAND\n");
			            sql.append("\t\t\t\t\t\t\tSegments.FinishTime <= Runs.AbortTime\n");
			            sql.append("\t\t\t\t\t\t)\n");
			            sql.append("\t\t\t\t\t\tOR\n");
			            sql.append("\t\t\t\t\t\t(\n");
			            sql.append("\t\t\t\t\t\t\tRuns.FinalisationStartTime IS NULL\n");
			            sql.append("\t\t\t\t\t\t\tAND\n");
			            sql.append("\t\t\t\t\t\t\tRuns.AbortTime IS NULL\n");
			            sql.append("\t\t\t\t\t\t)\n");
			            sql.append("\t\t\t\t\t)\n");
			            sql.append("\t\t\t\t)\n");
			            sql.append("\t\t\t\tOR\n");
			        }
			        if (includeFinalisation)
			        {
			            sql.append("\t\t\t\t(\n");
			            if (namedScriptsSupported)
			            {
				            sql.append("\t\t\t\t\t(\n");
				            sql.append("\t\t\t\t\t\tSections.SectionTypeId=3    -- Finalisation\n");
				            sql.append("\t\t\t\t\t\tOR\n");
				            sql.append("\t\t\t\t\t\tParentSections.SectionTypeId=3\n");
				            sql.append("\t\t\t\t\t)\n");
			            }
			            else
			            	sql.append("\t\t\t\t\tSections.SectionTypeId=3    -- Finalisation\n");
			            sql.append("\t\t\t\t\tAND\n");
			            sql.append("\t\t\t\t\tSegments.StartTime >= Runs.FinalisationStartTime\n");
			            sql.append("\t\t\t\t\tAND\n");
			            sql.append("\t\t\t\t\t(\n");
			            sql.append("\t\t\t\t\t\t(\n");
			            sql.append("\t\t\t\t\t\t\tSegments.FinishTime IS NULL\n");
			            sql.append("\t\t\t\t\t\t\tAND\n");
			            sql.append("\t\t\t\t\t\t\tRuns.FinalisationFinishTime IS NULL\n");
			            sql.append("\t\t\t\t\t\t)\n");
			            sql.append("\t\t\t\t\t\tOR\n");
			            sql.append("\t\t\t\t\t\tSegments.FinishTime <= Runs.FinalisationFinishTime\n");
			            sql.append("\t\t\t\t\t)\n");
			            sql.append("\t\t\t\t)\n");
			           	sql.append("\t\t\t\tOR\n");
			        }
			        sql.append("\t\t\t\t(\n");
			        sql.append("\t\t\t\t\tSegments.StartTime <= Runs.InitialisationStartTime\n");
			        sql.append("\t\t\t\t\tAND\n");
			        sql.append("\t\t\t\t\t(\n");
			        sql.append("\t\t\t\t\t\tSegments.FinishTime IS NULL\n");
			        sql.append("\t\t\t\t\t\tOR\n");
			        sql.append("\t\t\t\t\t\tSegments.FinishTime >= Runs.FinalisationFinishTime\n");
			        sql.append("\t\t\t\t\t)\n");
			        sql.append("\t\t\t\t)\n");
		        }
		        
		        sql.append("\t\t\t)\n");
		    	sql.append("\t\t)\n");
		    	
		    	if (includeDurations)
		    		sql.append("\t\tJOIN Durations USING (SegmentId)\n");
			}
	
			sql.append("\tWHERE\n");
			
			if (filterByComponentsOrTimers)
				sql.append(Utilities.indent(componentsAndTimersClause.toString(), 2));	// If components and/or timers are specified as filters, then we don't actually need to specify the RunGuid
			else
				sql.append("\t\tRunGuid=" + runGuid + "\n");
	    		
			if (sectionsClause.length() > 0)
				sql.append("\t\tAND\n" + Utilities.indent(sectionsClause.toString(), 2));

			if (showSegments)
				sql.append("\t\tAND\n" + Utilities.indent(segmentsClause.toString(), 2));
			
	   		sql.append(")\n");
			sql.append("LEFT JOIN\n");
			sql.append("(\n");
			sql.append("\t-- Data Sub-Query\n");
			sql.append("\t--\tOnly contains records for the " + (showSegments ? "Segments" : "Sections") + " that actually have associated Timings data.\n");
			sql.append("\n");
			sql.append("\tSELECT\n");
			sql.append("\t\tSections.ComponentId AS Component" + (showNames?"ID":"") + ",\n");
			if (showSegments)
				sql.append("\t\tSegments.SegmentId AS Segment" + (showNames?"ID":"") + ",\n");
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
		
		if (namedScriptsSupported)
			sql.append("\t\tLEFT JOIN Sections AS ParentSections ON (Sections.ParentSectionId = ParentSections.SectionId)\n");
		
		if (includeDurations && !showSegments)
			sql.append("\t\tJOIN Durations USING (SectionId)\n");

		if (showNames)
			sql.append("\t\tJOIN SectionTypesLookup USING (SectionTypeId)\n");
		
		sql.append("\t\tJOIN Components USING (ComponentId)\n");
		sql.append("\t\tJOIN Runs USING (RunId)\n");
		
		if (showSegments)
		{
			sql.append("\t\tJOIN Segments ON\n");	
			sql.append("\t\t(\n");
			sql.append("\t\t\tSegments.RunId = Runs.RunId\n");
			sql.append("\t\t\tAND\n");
			sql.append("\t\t\t(\n");
			sql.append("\t\t\t\tSegments.ComponentId IS NULL\n");
			sql.append("\t\t\t\tOR\n");
			sql.append("\t\t\t\tSegments.ComponentId = Components.ComponentId\n");
			sql.append("\t\t\t)\n");
			sql.append("\t\t\tAND\n");
			sql.append("\t\t\t(\n");
			sql.append("\t\t\t\t(\n");
			sql.append("\t\t\t\t\tSections.ParentSectionId IS NULL\n");
			sql.append("\t\t\t\t\tAND\n");
			sql.append("\t\t\t\t\tSegments.SectionTypeId=Sections.SectionTypeId\n");
			sql.append("\t\t\t\t)\n");
			sql.append("\t\t\t\tOR\n");
			sql.append("\t\t\t\t\tSegments.SectionTypeId=ParentSections.SectionTypeId\n");
			sql.append("\t\t\t)\n");
			sql.append("\t\t\tAND\n");
			sql.append("\t\t\t(\n");
			sql.append("\t\t\t\t-- For the test's main structural Segments (Test Run, Test Initialisation, Component Initialisation, Test MainLoop, Test\n");
			sql.append("\t\t\t\t-- Finalisation, and Component Finalisation), it is enough to match Timings by RunId, SectionType and ComponentId.\n\n");
			//sql.append("\t\t\t\tSegments.SegmentTypeId IN (" + mainSegmentTypeIds + ")\n");
			sql.append("\t\t\t\tSegments.SegmentTypeId IN MainSegmentTypes\n");
			sql.append("\t\t\t\tOR\n");
			sql.append("\t\t\t\t(\n");
			sql.append("\t\t\t\t\t-- For all other Segments (i.e. Control-Change and Custom Segments contained by the Test Main-Loop Segment), Timings\n");
			sql.append("\t\t\t\t\t-- must also be matched by timestamp, i.e. only match those that occurred (finished) between the Segment's bounding timestamps.\n\n");
			sql.append("\t\t\t\t\tTimings.FinishTime > Segments.StartTime\n");
			sql.append("\t\t\t\t\tAND\n");
			sql.append("\t\t\t\t\t(\n");
			sql.append("\t\t\t\t\t\tSegments.FinishTime IS NULL\n");
			sql.append("\t\t\t\t\t\tOR\n");
			sql.append("\t\t\t\t\t\tTimings.FinishTime <= Segments.FinishTime\n");
			sql.append("\t\t\t\t\t)\n");
			sql.append("\t\t\t\t)\n");
			sql.append("\t\t\t)\n");
			sql.append("\t\t)\n");
			
			if (includeDurations)
				sql.append("\t\tJOIN Durations USING (SegmentId)\n");
		}
		
		sql.append("\tWHERE\n");
		
		started = false;
		
		if (sectionsClause.length() > 0)
		{
			sql.append(Utilities.indent(sectionsClause.toString(), 2));
			started = true;
		}
		if (agentsClause.length() > 0)
		{
			sql.append((started ? "\t\tAND\n":"") + Utilities.indent(agentsClause.toString(), 2));
			started = true;
		}
		if (iterationsClause.length() > 0)
		{
			sql.append((started ? "\t\tAND\n":"") + Utilities.indent(iterationsClause.toString(), 2));
			started = true;
		}
		
		if (filterByComponentsOrTimers)
			sql.append((started ? "\t\tAND\n":"") + Utilities.indent(componentsAndTimersClause.toString(), 2));	// If components and/or timers are specified as filters, then we don't actually need to specify the RunGuid
		else
			sql.append((started ? "\t\tAND\n":"") + "\t\tRunGuid=" + runGuid + "\n");
		
		if (showSegments)
			sql.append("\t\tAND\n" + Utilities.indent(segmentsClause.toString(), 2));
		
		String cmpStr = twoPartQuery ? ("Component" + (showNames?"ID":"")) : "Components.ComponentId";
		String segStr = twoPartQuery ? ("Segment" + (showNames?"ID":"")) : "Segments.SegmentId";
		String secStr = twoPartQuery ? ("Section" + (showNames?"ID":"")) : "Sections.SectionId";
		String timStr = twoPartQuery ? ("Timer" + (showNames?"ID":"")) : "Timers.TimerId";
		
		if (twoPartQuery)
			sql.append(") AS Timings USING (" + cmpStr + "," +  (showSegments ? (segStr + ",") : "") + secStr + "," + timStr + ")\n");
		
		sql.append("GROUP BY\n");
		if (showSegments)
			sql.append("\t" + segStr + ",\n");
		else
			sql.append("\t" + secStr + ",\n");
	    sql.append("\t" + timStr + "\n");
		
	    sql.append("ORDER BY\n");
	    sql.append("\t" + cmpStr + ",\n");
	    if (showSegments)
	    	sql.append("\t" + segStr + ",\n");
	    sql.append("\t" + secStr + ",\n");
	    sql.append("\t" + timStr + "\n");
	    
	    return sql.toString();
	}
	
	protected String getSegmentFilteringClause()
	{
		StringBuffer segmentsClause = new StringBuffer();
		
		// Filtering by Segments
		ArrayList<String> segmentIds = new ArrayList<String>();
		
		if ((testSegmentsFilter != null && testSegmentsFilter.size() > 0) || (componentSegmentsFilter != null && componentSegmentsFilter.size() > 0))
		{
			int [] segments = Utilities.getIntArray(testSegmentsFilter);
			if (segments != null)
				for (int i=0; i<segments.length; i++)
					segmentIds.add(String.valueOf(segments[i]));
	
			Enumeration<Integer> componentIds = componentSegmentsFilter.keys();
			while(componentIds.hasMoreElements())
			{
				segments =  Utilities.getIntArray(componentSegmentsFilter.get(componentIds.nextElement()));  //   getFilterComponentSegmentIds(componentIds.nextElement());
				
				if (segments != null)
					for (int j=0; j<segments.length; j++)
						segmentIds.add(String.valueOf(segments[j]));
			}
		}
		else if (!segmentsFilter.equals(""))
		{
			int [] segments = getFilterSegmentIds();

			if (segments != null)
				for (int i=0; i<segments.length; i++)
					segmentIds.add(String.valueOf(segments[i]));
		}
		
		if (showSegments = segmentIds.size() > 0)
			segmentsClause.append(SQLUtils.getSQLClause("Segments.SegmentId", segmentIds.toArray(new String[segmentIds.size()])));

		return segmentsClause.toString();
	}
	
	/*
	 * Separate segment filters into test-level segments and component-level segments
	 */
	private void sortSegments(Connection connection) throws SCException
	{
		if (!segmentsFilter.equals(""))
		{
			StppdbResultSet tmp = new StppdbResultSet(connection,	"SELECT SegmentId, Segments.ComponentId\n" +
																		"\tFROM Segments\n" +
																			"\t\tJOIN Runs USING (RunId)\n" +
																			"\t\tLEFT JOIN Components USING (ComponentId)\n" +
																		"\tWHERE Runs.RunGuid=" + runGuid + "\n" +
																		"\tAND SegmentId IN (" + segmentsFilter + ")");
			
			int sz = tmp.getRowCount();
			
			for (int i=0; i<sz; i++)
			{
				Integer segmentId = new Integer(tmp.getCellAsInt(i, 0));
				Integer componentId = new Integer(tmp.getCellAsIntWithDefault(i, 1, 0));
				
				if (componentId.intValue() == 0) // Its a Test segment
					testSegmentsFilter.add(segmentId);
				else
				{
					ArrayList<Integer> componentSegs = componentSegmentsFilter.get(componentId);
					if (componentSegs == null)
						componentSegmentsFilter.put(componentId, componentSegs = new ArrayList<Integer>());
	
					componentSegs.add(segmentId);
				}
			}
			
			tmp.close();
		}
	}
	
	protected String getSegmentDurationsSql(String segmentsClause)
	{
		StringBuffer sql = new StringBuffer();
		sql.append("SELECT\n");
		sql.append("\tSegmentId,\n");
		sql.append("\tCASE\n");
		sql.append("\t\tWHEN Segments.StartTime IS NULL\n");
		sql.append("\t\t\tTHEN 0\n");
		sql.append("\t\tWHEN Segments.FinishTime IS NULL\n");
		sql.append("\t\t\tTHEN (Runs.LastUpdateTime - Runs.StartTime) - Segments.StartTime\n");
		sql.append("\t\tELSE Segments.FinishTime - Segments.StartTime\n");
		sql.append("\tEND Duration\n");
		sql.append("FROM\n");
		sql.append("\tRuns\n"); 		
		sql.append("\tJOIN Segments USING (RunId)\n");
		sql.append("WHERE RunGuid=" + runGuid + "\n");
		sql.append(segmentsClause.equals("") ? "" : ("AND " + segmentsClause));
		return sql.toString();
	}
}
