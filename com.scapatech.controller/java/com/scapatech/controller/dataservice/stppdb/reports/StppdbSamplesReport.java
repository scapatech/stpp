package com.scapatech.controller.dataservice.stppdb.reports;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.Hashtable;

import com.scapatech.controller.SCException;
import com.scapatech.controller.dataservice.stppdb.StppdbQuery;
import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.japi.ScapaJapi;
import com.scapatech.utils.SQLUtils;
import com.scapatech.utils.Utilities;

public abstract class StppdbSamplesReport extends StppdbQuery
{
	protected boolean namedScriptsSupported = false; // If the Sections table has been upgraded (to support Named Scripts) then it will have 2 extra columns (ParentSectionId and Name).
	
	// The essential parameters of the samples report
	protected String runGuid;
	protected String metrics;
	protected String sectionsFilter;
	protected String componentsFilter;
	protected String sampledMetricsFilter;
	protected String agentsFilter;
	protected String iterationsFilter;
	protected boolean showEmpties = true;
	protected boolean showNames = false;

	// Maps SampledMetrics to Components
	protected Hashtable<Integer, ArrayList<Integer>> componentMetricsFilter = new Hashtable<Integer, ArrayList<Integer>>();
	
	// Some commonly useful shared state, cached as the SQL is generated. 
	protected boolean includeInitialisation = true;
	protected boolean includeMainLoop = true;
	protected boolean includeFinalisation = true;
	protected boolean includeAgents = false;
	protected boolean includeIterations = false;
	
	//protected boolean filterByComponentsOrMetrics = false;
	
	public StppdbSamplesReport(Connection connection, String runGuid, String metricsBuffer, String sectionsFilter, String componentsFilter, String sampledMetricsFilter, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws SCException
	{
		super();
		
		this.runGuid = runGuid;
		//metrics = new StppdbMetrics();
		//metrics.deserialise(metricsBuffer);
		this.metrics = metricsBuffer;
		this.sectionsFilter = sectionsFilter;
		this.componentsFilter = componentsFilter;
		this.sampledMetricsFilter = sampledMetricsFilter;
		this.agentsFilter = agentsFilter;
		this.iterationsFilter = iterationsFilter;
		this.showEmpties = showEmptyTimers;
		this.showNames = showNames;
		
		this.showNames = false; 	// showNames not working yet, so turn it off.
		
		try
		{
			new StppdbResultSet(connection, "SELECT ParentSectionId, Name FROM Sections LIMIT 1").close();
			namedScriptsSupported = true;
		}
		catch (SCException e){}
		
		sortSampledMetrics(connection);
	}
	
	public abstract String generateSql() throws SCException;

	/*
	 * Sort Sampled Metric filters according to their components
	 */
	private void sortSampledMetrics(Connection connection) throws SCException
	{
		if (!componentsFilter.equals("") && !sampledMetricsFilter.equals(""))
		{
			StppdbResultSet tmp = new StppdbResultSet(connection,	"SELECT SampledMetricId, Sections.ComponentId\n" +
																		"\tFROM SampledMetrics\n" +
																			"\t\tJOIN Sections USING (SectionId)\n" +
																			"\t\tJOIN Components USING (ComponentId)\n" +
																			"\t\tJOIN Runs USING (RunId)\n" +
																		"\tWHERE Runs.RunGuid=" + runGuid + "\n" +
																		"\tAND SampledMetricId IN (" + sampledMetricsFilter + ")");
			
			int timersCount = tmp.getRowCount();
			
			for (int i=0; i<timersCount; i++)
			{
				Integer sampledMetricId = new Integer(tmp.getCellAsInt(i, 0));
				Integer componentId = new Integer(tmp.getCellAsIntWithDefault(i, 1, 0));
				
				ArrayList<Integer> componentMetrics = componentMetricsFilter.get(componentId);
				if (componentMetrics == null)
					componentMetricsFilter.put(componentId, componentMetrics = new ArrayList<Integer>());

				componentMetrics.add(sampledMetricId);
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

	public int[] getFilterSampledMetricIds()
	{
		return Utilities.getIntArray(ScapaJapi.string2StringArray(sampledMetricsFilter));
	}

	public int[] getFilterSampledMetricIds(int componentId)
	{
		return Utilities.getIntArray(componentMetricsFilter.get(new Integer(componentId)));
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
		return "ROUND(AVG(SampledValues.Value), 2) AS 'val Avg'";
		
		/*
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
		*/
	}
	
	protected String getComponentsMetricsFilteringClause()
	{
		StringBuffer componentsMetricsClause = new StringBuffer();
		
		// Filtering by Components and/or SampledMetrics
		int [] components = getFilterComponentIds();
		if (components != null && components.length > 0)
		{
			ArrayList<String> sampledMetricIds = new ArrayList<String>();
			ArrayList<String> componentIds = new ArrayList<String>();
			
			for (int i=0; i<components.length; i++)
			{
				int [] componentMetrics = getFilterSampledMetricIds(components[i]);
				
				if (componentMetrics.length > 0)	// If Sampled metrics are specified, we don't need to specify the component itself (Sampled metric ids are specific to component ids in the database)
				{
					for (int j=0; j<componentMetrics.length; j++)
						sampledMetricIds.add(String.valueOf(componentMetrics[j]));
				}
				else	// If no component timers are specified, then we specify only the component itself, and the result-set will include all its timers
					componentIds.add(String.valueOf(components[i]));
			}
			
			int timersCount = sampledMetricIds.size();
			int componentsCount = componentIds.size();
			
			if (!(timersCount == 0 && componentsCount == 0))
			{
				boolean both = timersCount > 0 && componentsCount > 0;
				
				if (both)
					componentsMetricsClause.append("(\n");
				
				if (timersCount > 0)
				{
					componentsMetricsClause.append((both?"\t":"") + SQLUtils.getSQLClause("SampledMetrics.SampledMetricId", sampledMetricIds.toArray(new String[sampledMetricIds.size()])));
					
					if (both)
						componentsMetricsClause.append("\tOR\n");
				}
				
				if (componentsCount > 0)
					componentsMetricsClause.append((both?"\t":"") + SQLUtils.getSQLClause("Sections.ComponentId", componentIds.toArray(new String[componentIds.size()])));

				if (both)
					componentsMetricsClause.append(")\n");
			}
		}
		else
		{
			int [] metrics = getFilterSampledMetricIds();
			if (metrics != null && metrics.length > 0)
				componentsMetricsClause.append(SQLUtils.getSQLClause("SampledMetrics.SampledMetricId", Utilities.getStringArray(metrics)));	
		}
		
		return componentsMetricsClause.toString();
	}
	
	protected String getSectionsFilteringClause()
	{
		// Filtering by Sections (Initialisation, Main-Loop, or Finalisation)
		// We only need to create a sections filter clause if only a subset of the 3 are selected.
		// All-3-selected and none-selected are treated as equivalent.
		StringBuffer sectionsClause = new StringBuffer();
		int [] sections = getFilterSectionIds();
		if (sections != null && sections.length > 0 && sections.length < 3)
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
			agentsClause.append(SQLUtils.getSQLClause("Samples.AgentId", Utilities.getStringArray(agents)));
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
			iterationsClause.append(SQLUtils.getSQLClause("Samples.Iteration", Utilities.getStringArray(iterations)));
			includeIterations = true;
		}
		return iterationsClause.toString();
	}
}
