package com.scapatech.testeditor.widgets.controllers.runwidget;

import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.japi.ScapaJapiDatabaseQueryResult;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs.CtmResultsDbRun;
import com.scapatech.testeditor.widgets.controllers.model.results.CtmStppdbRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IFilters;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.logger.LogStack;
import com.scapatech.utils.logger.Logger;

public class Reports
{
	public static String serialiseFilters(int [] ids)
	{
		StringBuffer result = new StringBuffer();
		
		if (ids != null && ids.length > 0)
			for (int i=0; i<ids.length; i++)
				result.append((i==0?"":",") + ids[i]);
		
		return result.toString();
	}
	
	public static int [] deserialiseFilters(String ids)
	{
		int [] result = new int [0];
		
		if (!Utilities.isBlank(ids))
		{
			if (ids.indexOf(",") >= 0)
			{
				String [] ids2 = ids.split(",");
				
				result = new int[ids2.length];
						
				for (int i=0; i<result.length; i++)
				{
					try
					{
						result[i] = Integer.parseInt(ids2[i]);
					}
					catch (Exception ignore) {}
				}
			}
			else
			{
				result = new int[1];
				
				try
				{
					result[0] = Integer.parseInt(ids);
				}
				catch (Exception ignore) {}
			}
		}
		
		return result;
	}
	
	public static ScapaJapiDatabaseQueryResult doReportQuery(LogStack logStack, CtmRun run, StppdbMetrics metrics, IFilters filters, boolean showEmpties, boolean showNames, boolean timers) throws ScapaJapiException
	{
		ScapaJapiDatabaseQueryResult query = null;
		String myRunId = run.getRunId();
		
		if (myRunId != null)
		{
			int [] filterSectionTypeIds = filters.getFilterSectionTypeIds(false);
			
			String sectionTypesFilter = filterSectionTypeIds != null && filterSectionTypeIds.length < 4 ? serialiseFilters(filterSectionTypeIds) : "";

			String segmentsMode = filters.getFilterSegmentsMode();
			
			logStack.startMethod(run, "do" + (segmentsMode.equalsIgnoreCase(IFilters.PERIODIC_MODE)?"Periodic":"Segmented") +  (timers?"Timings":"Metrics") + "ReportQuery()");
			
			long startTime = System.currentTimeMillis();
			
			// Note: 	We don't pass the filtered ComponentIds into the Scapa API report calls, which means that 
			//			the back-end queries will never return ALL timer-metrics, or system-metrics, data for a given Component. 
			//			We only ever fetch data for specific timer-metrics or system-metrics.
			
			if (segmentsMode.equalsIgnoreCase(IFilters.PERIODIC_MODE))
			{
				if (TestEditorPlugin.debugger.getLogLevel() >= Logger.DEBUG)
					TestEditorPlugin.debugger.debug(logStack.methodDesc(), "PeriodSize:[" + filters.getFilterPeriodSize() + "], PeriodCount:[" + filters.getFilterPeriodCount() + "], PeriodMax:[" + filters.getFilterPeriodMaxTime() + "]");
				
				if (timers)
				{
					query = run.connectDatabase(run.getScapaJapiController()).stppdbPeriodicTimingsQuery(	myRunId,
																											filters.getFilterPeriodSize(),
																											filters.getFilterPeriodCount(),
																											filters.getFilterPeriodMaxTime(),
																											metrics.serialise(),
																											serialiseFilters(filters.getFilterTimerIds()),
																											sectionTypesFilter,
																											"",//serialiseFilters(filters.getFilterComponentIds()),
																											serialiseFilters(filters.getFilterAgentIds()),
																											serialiseFilters(filters.getFilterIterations()),
																											showEmpties,
																											false);
				}
				else
				{
					query = run.connectDatabase(run.getScapaJapiController()).stppdbPeriodicSamplesQuery(	myRunId,
																											filters.getFilterPeriodSize(),
																											filters.getFilterPeriodCount(),
																											filters.getFilterPeriodMaxTime(),
																											serialiseFilters(filters.getFilterSystemMetricIds()),
																											sectionTypesFilter,
																											"",//serialiseFilters(filters.getFilterComponentIds()),
																											"",//serialiseFilters(filters.getFilterAgentIds()),
																											"",//serialiseFilters(filters.getFilterIterations()),
																											showEmpties,
																											false);

				}
			}
			else
			{
				
				String segmentsFilter = segmentsMode.equalsIgnoreCase(IFilters.SELECTED_MODE) && filters.getFilterBySegments() ? serialiseFilters(filters.getFilterSegmentIds()) : "";
				
				if (timers)
				{
					query = run.connectDatabase(run.getScapaJapiController()).stppdbSegmentedTimingsQuery(	myRunId,
																											segmentsFilter,
																											metrics.serialise(),
																											serialiseFilters(filters.getFilterTimerIds()),
																											sectionTypesFilter,
																											"",//serialiseFilters(filters.getFilterComponentIds()),
																											serialiseFilters(filters.getFilterAgentIds()),
																											serialiseFilters(filters.getFilterIterations()),
																											showEmpties,
																											false);
				}
				else
				{
					query = run.connectDatabase(run.getScapaJapiController()).stppdbSegmentedSamplesQuery(	myRunId,
																											segmentsFilter,
																											serialiseFilters(filters.getFilterSystemMetricIds()),
																											sectionTypesFilter,
																											"",//serialiseFilters(filters.getFilterComponentIds()),
																											"",//serialiseFilters(filters.getFilterAgentIds()),
																											"",//serialiseFilters(filters.getFilterIterations()),
																											showEmpties,
																											false);
				}
			}
			
			TestEditorPlugin.debugger.log(logStack.methodDesc(), "QueryTime: " + (System.currentTimeMillis() - startTime) + " ms");
			
			logStack.finishMethod();
		}
		
		return query;
	}
	
	public static String describeReportQuery(CtmRun run, StppdbMetrics metrics, IFilters filters, boolean showEmptyTimers, boolean showNames, boolean timers) throws ScapaJapiException
	{
		StringBuffer apiDesc = new StringBuffer();
		
		String myRunId = run.getRunId();
		
		if (myRunId != null)
		{
			int [] filterSectionTypeIds = filters.getFilterSectionTypeIds(false);
			
			String sectionsFilter = filterSectionTypeIds.length < 4 ? serialiseFilters(filterSectionTypeIds) : "";

			String segmentsMode = filters.getFilterSegmentsMode();

			apiDesc.append("controller\n.");

			if (run instanceof CtmResultsDbRun)
				apiDesc.append("projectResultsDbConnect('" + ((CtmResultsDbRun)run).getCtmProject().getName() + "','" + ((CtmResultsDbRun)run).getCtmResultsDb().getName() + "')\n.");
			else if (run instanceof CtmStppdbRun)
				apiDesc.append("stppdbFileDatabaseConnect('" + ((CtmStppdbRun)run).getFileNameSafePath() + "')\n.");

			if (segmentsMode.equalsIgnoreCase(IFilters.PERIODIC_MODE))
			{
				// Create a description of the api call for the Show Workings dialog.
				if (timers)
					apiDesc.append("stppdbPeriodicTimingsDatabaseQuery\n");
				else
					apiDesc.append("stppdbPeriodicSamplesDatabaseQuery\n");
				apiDesc.append("(\n");
				apiDesc.append("\t'" + myRunId + "',\t\t\t\\\\ RunGuid\n");
				apiDesc.append("\t" + filters.getFilterPeriodSize() + ",\t\t\t\\\\ Aggregation Period Size\n");
				apiDesc.append("\t" + filters.getFilterPeriodCount() + ",\t\t\t\\\\ Aggregation Period Count\n");
				apiDesc.append("\t" + filters.getFilterPeriodMaxTime() + ",\t\t\t\\\\ Max Time\n");
				if (timers)
				{
					apiDesc.append("\t'" + metrics.serialise() + "',\t\t\t\\\\ Metrics and Aggregations\n");
					apiDesc.append("\t'" + serialiseFilters(filters.getFilterTimerIds()) + "',\t\t\t\\\\ Timers\n");
				}
				else
					apiDesc.append("\t'" + serialiseFilters(filters.getFilterSystemMetricIds()) + "',\t\t\t\\\\ Sampled Metrics\n");
				apiDesc.append("\t'" + sectionsFilter + "',\t\t\t\\\\ Sections\n");
				apiDesc.append("\t'',\t\t\t\\\\ Components\n");
				apiDesc.append("\t'" + (timers ? serialiseFilters(filters.getFilterAgentIds()) : "") + "',\t\t\t\\\\ Agents\n");
				apiDesc.append("\t'" + (timers ? serialiseFilters(filters.getFilterIterations()) : "") + "',\t\t\t\\\\ Iterations\n");
				apiDesc.append("\t" + showEmptyTimers + ",\t\t\t\\\\ Include Empty Aggregation Periods\n");
				apiDesc.append("\t" + false + ",\t\t\t\\\\ Use entity names (instead of Ids) in result-set\n");
				apiDesc.append(");");
			}
			else
			{
				//String segmentsFilter = segmentsMode.equalsIgnoreCase(IFilters.SELECTED_MODE) ? serialiseFilters(filters.getFilterSegmentIds()) : "";
				String segmentsFilter = segmentsMode.equalsIgnoreCase(IFilters.SELECTED_MODE) && filters.getFilterBySegments() ? serialiseFilters(filters.getFilterSegmentIds()) : "";
				
				// Create a description of the api call for the Show Workings dialog.
				if (timers)
					apiDesc.append("stppdbSegmentedTimingsDatabaseQuery\n");
				else
					apiDesc.append("stppdbSegmentedSamplesDatabaseQuery\n");
				apiDesc.append("(\n");
				apiDesc.append("\t'" + myRunId + "',\t\t\t\\\\ RunGuid\n");
				apiDesc.append("\t'" + segmentsFilter + "',\t\t\t\\\\ Segments\n");
				if (timers)
				{
					apiDesc.append("\t'" + metrics.serialise() + "',\t\t\t\\\\ Metrics and Aggregations\n");
					apiDesc.append("\t'" + serialiseFilters(filters.getFilterTimerIds()) + "',\t\t\t\\\\ Timers\n");
				}
				else
					apiDesc.append("\t'" + serialiseFilters(filters.getFilterSystemMetricIds()) + "',\t\t\t\\\\ Sampled Metrics\n");
				apiDesc.append("\t'" + sectionsFilter + "',\t\t\t\\\\ Sections\n");
				apiDesc.append("\t'',\t\t\t\\\\ Components\n");
				apiDesc.append("\t'" + (timers ? serialiseFilters(filters.getFilterAgentIds()) : "") + "',\t\t\t\\\\ Agents\n");
				apiDesc.append("\t'" + (timers ? serialiseFilters(filters.getFilterIterations()) : "") + "',\t\t\t\\\\ Iterations\n");
				apiDesc.append("\t" + showEmptyTimers + ",\t\t\t\\\\ Include Empty Aggregation Periods\n");
				apiDesc.append("\t" + false + ",\t\t\t\\\\ Use entity names (instead of Ids) in result-set\n");
				apiDesc.append(");");
			}
		}
		
		return apiDesc.toString();
	}
}
