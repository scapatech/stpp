package com.scapatech.controller.dataservice.stppdb.reports;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.Hashtable;

import com.scapatech.controller.SCException;
import com.scapatech.controller.dataservice.stppdb.StppdbQuery;
import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetric;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.japi.ScapaJapi;
import com.scapatech.utils.SQLUtils;
import com.scapatech.utils.Utilities;

public abstract class StppdbTimingsReport extends StppdbQuery
{
	protected boolean namedScriptsSupported = false; // If the Sections table has been upgraded (to support Named Scripts) then it will have 2 extra columns (ParentSectionId and Name).
	
	// The essential parameters of the timings report
	//protected StppdbMetrics metrics = new StppdbMetrics();
	protected String runGuid;
	protected String metrics;
	protected String sectionsFilter;
	protected String componentsFilter;
	protected String timersFilter;
	protected String agentsFilter;
	protected String iterationsFilter;
	protected boolean showEmptyTimers = true;
	protected boolean showNames = false;

	// Maps Timers to Components
	protected Hashtable<Integer, ArrayList<Integer>> componentTimersFilter = new Hashtable<Integer, ArrayList<Integer>>();
	
	// Some commonly useful shared state, cached as the SQL is generated. 
	protected boolean includeInitialisation = true;
	protected boolean includeMainLoop = true;
	protected boolean includeFinalisation = true;
	protected boolean includeAgents = false;
	protected boolean includeIterations = false;
	protected boolean includeResponseTime = false;
	protected boolean includeWaitTime = false;
	protected boolean includeFails = false;
	protected boolean includeStartConcurrency = false;
	protected boolean includeFinishConcurrency = false;
	
	public StppdbTimingsReport(Connection connection, String runGuid, String metricsBuffer, String sectionsFilter, String componentsFilter, String timersFilter, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws SCException
	{
		super();
		
		this.runGuid = runGuid;
		//metrics = new StppdbMetrics();
		//metrics.deserialise(metricsBuffer);
		this.metrics = metricsBuffer;
		this.sectionsFilter = sectionsFilter;
		this.componentsFilter = componentsFilter;
		this.timersFilter = timersFilter;
		this.agentsFilter = agentsFilter;
		this.iterationsFilter = iterationsFilter;
		this.showEmptyTimers = showEmptyTimers;
		this.showNames = showNames;
		
		try
		{
			new StppdbResultSet(connection, "SELECT ParentSectionId, Name FROM Sections LIMIT 1").close();
			namedScriptsSupported = true;
		}
		catch (SCException e){}
		
		sortTimers(connection);
	}
	
	public abstract String generateSql() throws SCException;

	/*
	 * Sort timer filters according to their components
	 */
	private void sortTimers(Connection connection) throws SCException
	{
		if (!timersFilter.equals(""))
		{
			StppdbResultSet tmp = new StppdbResultSet(connection,	"SELECT TimerId, Sections.ComponentId\n" +
																		"\tFROM Timers\n" +
																			"\t\tJOIN Sections USING (SectionId)\n" +
																			"\t\tJOIN Components USING (ComponentId)\n" +
																			"\t\tJOIN Runs USING (RunId)\n" +
																		"\tWHERE Runs.RunGuid=" + runGuid + "\n" +
																		"\tAND TimerId IN (" + timersFilter + ")");
			
			int timersCount = tmp.getRowCount();
			
			for (int i=0; i<timersCount; i++)
			{
				Integer timerId = new Integer(tmp.getCellAsInt(i, 0));
				Integer componentId = new Integer(tmp.getCellAsIntWithDefault(i, 1, 0));
				
				ArrayList<Integer> componentTimers = componentTimersFilter.get(componentId);
				if (componentTimers == null)
					componentTimersFilter.put(componentId, componentTimers = new ArrayList<Integer>());

				componentTimers.add(timerId);
			}
			
			tmp.close();
		}
	}
	
	public int[] getFilterComponentIds() 
	{
		return Utilities.getIntArray(ScapaJapi.string2StringArray(componentsFilter));
	}

	public int[] getFilterSectionIds() 
	{
		return Utilities.getIntArray(ScapaJapi.string2StringArray(sectionsFilter));
	}

	public int[] getFilterTimerIds() 
	{
		return Utilities.getIntArray(ScapaJapi.string2StringArray(timersFilter));
	}

	public int[] getFilterTimerIds(int componentId)
	{
		return Utilities.getIntArray(componentTimersFilter.get(new Integer(componentId)));
	}

	public int[] getFilterAgentIds()
	{
		return Utilities.getIntArray(ScapaJapi.string2StringArray(agentsFilter));
	}

	public int[] getFilterIterations()
	{
		return Utilities.getIntArray(ScapaJapi.string2StringArray(iterationsFilter));
	}
	
	protected String getMetricsSelectionClause(int aggregationPeriodMillis) throws SCException
	{
		StringBuffer metricsBuffer = new StringBuffer();
		boolean started = false;

		String [] aggregationMetric;
		String aggregation, metric;
		
		// Individual Aggregations/Metrics are specified in a comma-separated list 
		String [] metricStrings = ScapaJapi.string2StringArray(metrics);

		for (int i=0; i<metricStrings.length; i++)
		{
			// Parse each individual Aggregation/Metric string, e.g. 'Avg(response_time)'
			
			aggregationMetric = StppdbMetrics.deserialiseAggregationMetric(metricStrings[i]);
			metric = aggregationMetric[1];
			aggregation = aggregationMetric[0];
			
			String metricSelectorExpression = StppdbMetrics.getMetricSelectionClause(metric, aggregation, aggregationPeriodMillis);
			
			if (started)
				metricsBuffer.append(",\n");
			else
				started = true;
		
			metricsBuffer.append(metricSelectorExpression);
			
			if (metric.equalsIgnoreCase(StppdbMetrics.MET_AGNTS_ID))
				includeAgents = true;
			else if (metric.equalsIgnoreCase(StppdbMetrics.MET_ITRNS_FAIL_ID))
				includeFails = true;
			else if (metric.equalsIgnoreCase(StppdbMetrics.MET_RESP_TIME_ID))
				includeResponseTime = true;
			else if (metric.equalsIgnoreCase(StppdbMetrics.MET_WAIT_TIME_ID))
				includeWaitTime = true;
			else if (metric.equalsIgnoreCase(StppdbMetrics.MET_APIS_FAIL_ID))
				includeFails = true;
			else if (metric.equalsIgnoreCase(StppdbMetrics.MET_STRT_CONC_ID))
				includeStartConcurrency = true;
			else if (metric.equalsIgnoreCase(StppdbMetrics.MET_FINI_CONC_ID))
				includeFinishConcurrency = true;
			else if (metric.equalsIgnoreCase(StppdbMetrics.MET_STRT_THRU_ID))
			{
				includeResponseTime = true;
				includeStartConcurrency = true;
			}
			else if (metric.equalsIgnoreCase(StppdbMetrics.MET_FINI_THRU_ID))
			{
				includeResponseTime = true;
				includeFinishConcurrency = true;
			}
			else if (metric.equalsIgnoreCase(StppdbMetrics.MET_CONCURRENCY_ID))
				includeResponseTime = true;
			else if (metric.equalsIgnoreCase(StppdbMetrics.MET_THROUGHPUT_ID))
				includeResponseTime = true;
		}

		return metricsBuffer.toString();
	}
	
	protected String getTimersFilteringClause()
	{
		StringBuffer componentsAndTimersClause = new StringBuffer();
		
		// Filtering by Components and/or Timers
		int [] components = getFilterComponentIds();
		if (components != null && components.length > 0)
		{
			ArrayList<String> timerIds = new ArrayList<String>();
			ArrayList<String> componentIds = new ArrayList<String>();
			
			for (int i=0; i<components.length; i++)
			{
				int [] componentTimers = getFilterTimerIds(components[i]);
				
				if (componentTimers.length > 0)	// If component timers are specified, we don't need to specify the component itself (timer ids are specific to component ids in the database)
				{
					for (int j=0; j<componentTimers.length; j++)
						timerIds.add(String.valueOf(componentTimers[j]));
				}
				else	// If no component timers are specified, then we specify only the component itself, and the result-set will include all its timers
					componentIds.add(String.valueOf(components[i]));
			}
			
			int timersCount = timerIds.size();
			int componentsCount = componentIds.size();
			
			if (!(timersCount == 0 && componentsCount == 0))
			{
				boolean both = timersCount > 0 && componentsCount > 0;
				
				if (both)
					componentsAndTimersClause.append("(\n");
				
				if (timersCount > 0)
				{
					componentsAndTimersClause.append((both?"\t":"") + SQLUtils.getSQLClause("Timers.TimerId", timerIds.toArray(new String[timerIds.size()])));
					
					if (both)
						componentsAndTimersClause.append("\tOR\n");
				}
				
				if (componentsCount > 0)
					componentsAndTimersClause.append((both?"\t":"") + SQLUtils.getSQLClause("Components.ComponentId", componentIds.toArray(new String[componentIds.size()])));

				if (both)
					componentsAndTimersClause.append(")\n");
			}
		}
		else
		{
			int [] timers = getFilterTimerIds();
			if (timers != null && timers.length > 0)
				componentsAndTimersClause.append(SQLUtils.getSQLClause("Timers.TimerId", Utilities.getStringArray(timers)));	
		}

		return componentsAndTimersClause.toString();
	}
	
	protected String getSectionsFilteringClause()
	{
		// Filtering by Sections (Initialisation, Main-Loop, or Finalisation)
		// We only need to create a sections filter clause if only a subset of the 4 are selected.
		// All-4-selected and none-selected are treated as equivalent.
		StringBuffer sectionsClause = new StringBuffer();
		int [] sections = getFilterSectionIds();
		if (sections != null && sections.length > 0 && sections.length < 4)
		{
			includeInitialisation = false;
			includeMainLoop = false;
			includeFinalisation = false;
			
			for (int i=0; i<sections.length; i++)
				switch(sections[i])
				{
					case 1:
						includeInitialisation = true;
						break;
					case 2:
						includeMainLoop = true;
						break;
					case 3:
						includeFinalisation = true;
						break;
				}

			sectionsClause.append(SQLUtils.getSQLClause("Sections.SectionTypeId", Utilities.getStringArray(sections)));
		}
		return sectionsClause.toString();
	}
	
	protected String getAgentsFilteringClause()
	{
		// Filtering by Agent
		StringBuffer agentsClause = new StringBuffer();
		int [] agents = getFilterAgentIds();
		if (agents != null && agents.length > 0)
		{
			agentsClause.append(SQLUtils.getSQLClause("Timings.AgentId", Utilities.getStringArray(agents)));
			includeAgents = true;
		}
		return agentsClause.toString();
	}
	
	protected String getIterationsFilteringClause()
	{
		// Filtering by Iteration
		StringBuffer iterationsClause = new StringBuffer();
		int [] iterations = getFilterIterations();
		if (iterations != null && iterations.length > 0)
		{
			iterationsClause.append(SQLUtils.getSQLClause("Timings.Iteration", Utilities.getStringArray(iterations)));
			includeIterations = true;
		}
		return iterationsClause.toString();
	}
	
	protected String getSectionDurationsSql(String sectionsClause)
	{
		StringBuffer sql = new StringBuffer();
		sql.append("SELECT\n");
		sql.append("\tSectionId,\n");
		sql.append("\tCASE SectionTypeId\n");
		sql.append("\t\tWHEN 1\n");
		sql.append("\t\t\tTHEN\n");
		sql.append("\t\t\t\tCASE\n");
		sql.append("\t\t\t\t\tWHEN Runs.InitialisationStartTime IS NULL\n");
		sql.append("\t\t\t\t\t\tTHEN 0\n");
		sql.append("\t\t\t\t\tWHEN Runs.InitialisationFinishTime IS NULL\n");
		sql.append("\t\t\t\t\t\tTHEN (Runs.LastUpdateTime - Runs.StartTime) - Runs.InitialisationStartTime\n");
		sql.append("\t\t\t\t\tELSE Runs.InitialisationFinishTime - Runs.InitialisationStartTime\n");
		sql.append("\t\t\t\tEND\n");
		sql.append("\t\tWHEN 2\n");
		sql.append("\t\t\tTHEN\n");
		sql.append("\t\t\t\tCASE\n");
		sql.append("\t\t\t\t\tWHEN Runs.StartTime IS NULL\n");
		sql.append("\t\t\t\t\t\tTHEN 0\n");
		sql.append("\t\t\t\t\tWHEN Runs.FinalisationStartTime IS NULL\n");
		sql.append("\t\t\t\t\t\tTHEN Runs.LastUpdateTime - Runs.StartTime\n");
		sql.append("\t\t\t\t\tELSE Runs.FinalisationStartTime\n");
		sql.append("\t\t\t\tEND\n");
		sql.append("\t\tWHEN 3\n");
		sql.append("\t\t\tTHEN\n");
		sql.append("\t\t\t\tCASE\n");
		sql.append("\t\t\t\t\tWHEN Runs.FinalisationStartTime iS NULL\n");
		sql.append("\t\t\t\t\t\tTHEN 0\n");
		sql.append("\t\t\t\t\tWHEN Runs.FinalisationFinishTime IS NULL\n");
		sql.append("\t\t\t\t\t\tTHEN (Runs.LastUpdateTime - Runs.StartTime) - Runs.FinalisationStartTime\n");
		sql.append("\t\t\t\t\tELSE Runs.FinalisationFinishTime - Runs.FinalisationStartTime\n");
		sql.append("\t\t\t\tEND\n");
		sql.append("\t\tELSE\n");
		sql.append("\t\t\t\t0\n");
		sql.append("\tEND Duration\n");
		sql.append("FROM\n");
		sql.append("\tSections\n"); 		
		sql.append("\tJOIN Components USING (ComponentId)\n");
		sql.append("\tJOIN Runs USING (RunId)\n");
		sql.append("WHERE RunGuid=" + runGuid + "\n");
		sql.append(sectionsClause.equals("") ? "" : ("AND " + sectionsClause));
		return sql.toString();
	}
}
