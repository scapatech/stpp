package com.scapatech.controller.dataservice.stppdb.metrics;

import java.util.ArrayList;

import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.japi.ScapaJapi;

public class StppdbMetrics
{
	public static final int AGGREGATIONS_COUNT = 8;
	public static final int METRICS_COUNT = 12;
	
	public static final int AGG_AVG_IDX	= 0;
	public static final int AGG_CNT_IDX	= 1;
	public static final int AGG_MAX_IDX	= 2;
	public static final int AGG_MIN_IDX	= 3;
	public static final int AGG_MED_IDX	= 4;
	public static final int AGG_VAR_IDX	= 5;
	public static final int AGG_SD_IDX 	= 6;
	public static final int AGG_RSD_IDX	= 7;
	
	public static final String AGG_AVG_ID = "Avg";
	public static final String AGG_CNT_ID = "Cnt";
	public static final String AGG_MAX_ID = "Max";
	public static final String AGG_MIN_ID = "Min";
	public static final String AGG_MED_ID = "Med";	
	public static final String AGG_VAR_ID = "Var";
	public static final String AGG_SD_ID = 	"SD";
	public static final String AGG_RSD_ID = "RSD";
	
	public static final String AGG_AVG_NAME = "Average";
	public static final String AGG_CNT_NAME = "Count";
	public static final String AGG_MAX_NAME = "Maximum";
	public static final String AGG_MIN_NAME = "Minimum";
	public static final String AGG_MED_NAME = "Median";	
	public static final String AGG_VAR_NAME = "Variance";
	public static final String AGG_SD_NAME 	= "Standard Deviation";
	public static final String AGG_RSD_NAME = "Relative Standard Deviation";
	
	public static final int MET_CONCURRENCY_IDX	= 0;
	public static final int MET_FINI_CONC_IDX	= 1;
	public static final int MET_STRT_CONC_IDX	= 2;
	public static final int MET_THROUGHPUT_IDX	= 3;	
	public static final int MET_FINI_THRU_IDX	= 4;
	public static final int MET_STRT_THRU_IDX	= 5;
	public static final int MET_RESP_TIME_IDX	= 6;
	public static final int MET_WAIT_TIME_IDX	= 7;
	public static final int MET_APIS_FAIL_IDX	= 8;
	public static final int MET_ITRNS_IDX		= 9;
	public static final int MET_ITRNS_FAIL_IDX	= 10;
	public static final int MET_AGNTS_IDX		= 11;
	
	public static final String MET_CONCURRENCY_ID	= "concurrency";
	public static final String MET_FINI_CONC_ID		= "finish_concurrency";
	public static final String MET_STRT_CONC_ID		= "start_concurrency";
	public static final String MET_THROUGHPUT_ID	= "throughput";
	public static final String MET_FINI_THRU_ID		= "finish_throughput";
	public static final String MET_STRT_THRU_ID		= "start_throughput";
	public static final String MET_RESP_TIME_ID		= "response_time";
	public static final String MET_WAIT_TIME_ID		= "wait_time";
	public static final String MET_APIS_FAIL_ID		= "api_fails";
	public static final String MET_ITRNS_ID			= "iterations";
	public static final String MET_ITRNS_FAIL_ID	= "iterations_failed";
	public static final String MET_AGNTS_ID			= "agents";
	
	public static final String MET_CONCURRENCY_NAME	= "Calculated Concurrency";
	public static final String MET_FINI_CONC_NAME 	= "Monitored Concurrency";
	public static final String MET_STRT_CONC_NAME 	= "Starting Concurrency";
	public static final String MET_THROUGHPUT_NAME	= "Calculated Throughput";
	public static final String MET_FINI_THRU_NAME 	= "Monitored Throughput";
	public static final String MET_STRT_THRU_NAME 	= "Starting Throughput";
	public static final String MET_RESP_TIME_NAME 	= "Response Time";
	public static final String MET_WAIT_TIME_NAME 	= "Sleep Time";
	public static final String MET_APIS_FAIL_NAME 	= "Failed Apis";
	public static final String MET_ITRNS_NAME		= "Iterations";
	public static final String MET_ITRNS_FAIL_NAME 	= "Failed Iterations";
	public static final String MET_AGNTS_NAME 		= "Agents";
	
	public static final String MET_CONCURRENCY_DESC	= "The number of users concurrently within the timer, calculated from aggregation-period, iterations-count and average-response-time";
	public static final String MET_FINI_CONC_DESC 	= "The number of users concurrently within the timer, based on runtime completion monitoring";
	public static final String MET_STRT_CONC_DESC 	= "The number of users concurrently within the timer, based on runtime commencement monitoring";
	public static final String MET_THROUGHPUT_DESC	= "The number of users performing the timer per unit time, calculated from aggregation-period and iterations-count";
	public static final String MET_FINI_THRU_DESC	= "The number of users performing the timer per unit time, calculated from average response-time and runtime completion monitoring";
	public static final String MET_STRT_THRU_DESC 	= "The number of users performing the timer per unit time, calculated from average response-time and runtime commencement monitoring";
	public static final String MET_RESP_TIME_DESC 	= "The time taken for the users to complete the timer, including any wait-time";
	public static final String MET_WAIT_TIME_DESC 	= "The amount of time the users spent, within the timer, doing nothing. Aka wait-time or idle-time";
	public static final String MET_APIS_FAIL_DESC 	= "The number of API calls failures experienced by the users, within the timer";
	public static final String MET_ITRNS_DESC		= "The number of times the users have performed the timer";
	public static final String MET_ITRNS_FAIL_DESC 	= "The number of times the users have performed the timer where they experienced one or more api-call-failures";
	public static final String MET_AGNTS_DESC 		= "The number of distinct users that have performed the timer";
	
	public static final String AGENT_NAME 		= "Agent";
	public static final String ITERATION_NAME 	= "Iteration";
	
	public static StppdbAggregation [] aggregations;
	
	static ArrayList<String> countBasedMetrics = new ArrayList<String>();
	
	static
	{
		aggregations = new StppdbAggregation[AGGREGATIONS_COUNT];
		
		aggregations[AGG_AVG_IDX] 	= new StppdbAggregation(AGG_AVG_ID, 	AGG_AVG_NAME);
		aggregations[AGG_CNT_IDX] 	= new StppdbAggregation(AGG_CNT_ID, 	AGG_CNT_NAME);
		aggregations[AGG_MAX_IDX] 	= new StppdbAggregation(AGG_MAX_ID, 	AGG_MAX_NAME);
		aggregations[AGG_MIN_IDX] 	= new StppdbAggregation(AGG_MIN_ID, 	AGG_MIN_NAME);
		aggregations[AGG_MED_IDX] 	= new StppdbAggregation(AGG_MED_ID, 	AGG_MED_NAME);		
		aggregations[AGG_VAR_IDX] 	= new StppdbAggregation(AGG_VAR_ID, 	AGG_VAR_NAME);
		aggregations[AGG_SD_IDX] 	= new StppdbAggregation(AGG_SD_ID,		AGG_SD_NAME);
		aggregations[AGG_RSD_IDX] 	= new StppdbAggregation(AGG_RSD_ID, 	AGG_RSD_NAME);
		
		countBasedMetrics.add(MET_ITRNS_ID);
		countBasedMetrics.add(MET_ITRNS_FAIL_ID);
		countBasedMetrics.add(MET_AGNTS_ID);
		countBasedMetrics.add(MET_CONCURRENCY_ID);
		countBasedMetrics.add(MET_THROUGHPUT_ID);
	}
	
	public StppdbMetric [] metrics;
	
	public StppdbMetrics()
	{
		metrics = new StppdbMetric[METRICS_COUNT];
		
		metrics[MET_CONCURRENCY_IDX]	= new StppdbMetric(this, MET_CONCURRENCY_ID,	MET_CONCURRENCY_NAME, 	MET_CONCURRENCY_DESC);
		metrics[MET_FINI_CONC_IDX]		= new StppdbMetric(this, MET_FINI_CONC_ID,		MET_FINI_CONC_NAME,		MET_FINI_CONC_DESC);
		metrics[MET_STRT_CONC_IDX]		= new StppdbMetric(this, MET_STRT_CONC_ID,		MET_STRT_CONC_NAME,		MET_STRT_CONC_DESC);
		metrics[MET_THROUGHPUT_IDX]		= new StppdbMetric(this, MET_THROUGHPUT_ID,		MET_THROUGHPUT_NAME,	MET_THROUGHPUT_DESC);
		metrics[MET_FINI_THRU_IDX]		= new StppdbMetric(this, MET_FINI_THRU_ID,		MET_FINI_THRU_NAME,		MET_FINI_THRU_DESC);
		metrics[MET_STRT_THRU_IDX]		= new StppdbMetric(this, MET_STRT_THRU_ID,		MET_STRT_THRU_NAME,		MET_STRT_THRU_DESC);
		metrics[MET_RESP_TIME_IDX]		= new StppdbMetric(this, MET_RESP_TIME_ID,		MET_RESP_TIME_NAME,		MET_RESP_TIME_DESC);
		metrics[MET_WAIT_TIME_IDX]		= new StppdbMetric(this, MET_WAIT_TIME_ID,		MET_WAIT_TIME_NAME,		MET_WAIT_TIME_DESC);
		metrics[MET_APIS_FAIL_IDX]		= new StppdbMetric(this, MET_APIS_FAIL_ID,		MET_APIS_FAIL_NAME,		MET_APIS_FAIL_DESC);
		metrics[MET_ITRNS_IDX]			= new StppdbMetric(this, MET_ITRNS_ID,			MET_ITRNS_NAME,			MET_ITRNS_DESC);
		metrics[MET_ITRNS_FAIL_IDX]		= new StppdbMetric(this, MET_ITRNS_FAIL_ID,		MET_ITRNS_FAIL_NAME,	MET_ITRNS_FAIL_DESC);
		metrics[MET_AGNTS_IDX]			= new StppdbMetric(this, MET_AGNTS_ID,			MET_AGNTS_NAME,			MET_AGNTS_DESC);
	}
	
	public void clear()
	{
		for (int i=0; i<metrics.length; i++)
			metrics[i].clear();
	}
	
	public void setToDefaults(boolean tableOnly)
	{
		clear();
		
		metrics[MET_FINI_CONC_IDX].setCheckedAggregationIds(new String[]{AGG_AVG_ID});
		metrics[MET_FINI_THRU_IDX].setCheckedAggregationIds(new String[]{AGG_AVG_ID});
		metrics[MET_RESP_TIME_IDX].setCheckedAggregationIds(new String[]{AGG_AVG_ID, AGG_MAX_ID, AGG_MIN_ID});
		//metrics[MET_WAIT_TIME_IDX].setCheckedAggregationIds(new String[]{AGG_AVG_ID});
		if (tableOnly)
		{
			metrics[MET_ITRNS_IDX].setCheckedAggregationIds(new String[]{AGG_CNT_ID});
			metrics[MET_ITRNS_FAIL_IDX].setCheckedAggregationIds(new String[]{AGG_CNT_ID});
		}
		//metrics[MET_AGNTS_IDX].setCheckedAggregationIds(new String[]{AGG_CNT_ID});

		/*
		metrics[MET_CONCURRENCY_IDX].setCheckedAggregationIds(new String[]{AGG_CNT_ID});
		metrics[MET_THROUGHPUT_IDX].setCheckedAggregationIds(new String[]{AGG_CNT_ID});
		metrics[MET_RESP_TIME_IDX].setCheckedAggregationIds(new String[]{AGG_AVG_ID, AGG_MIN_ID, AGG_MAX_ID});
		metrics[MET_WAIT_TIME_IDX].setCheckedAggregationIds(new String[]{AGG_AVG_ID});
		*/
	}
	
	public String [] getMetricIds()
	{
		String [] result = new String[0];
		
		if (metrics != null)
		{
			result = new String[metrics.length];
			
			for (int i=0; i<result.length; i++)
				result[i] = metrics[i].id;
		}
		
		return result;
	}
	
	public String [] getMetricAggregationIds(String metricId)
	{
		String [] result = null;
		
		if (metrics != null)
			for (int i=0; i<metrics.length && result == null; i++)
				if (metricId.equalsIgnoreCase(metrics[i].id))
					result = metrics[i].getCheckedAggregationIds();
		
		return result == null ? new String[0] : result;
	}
	
	public boolean includesAny()
	{
		boolean includesAny = false;

		if (metrics != null)
			for (int i=0; i<metrics.length && !includesAny; i++)
			{
				includesAny = metrics[i].getCheckedAggregationIds().length > 0;
				break;
			}
		
		return includesAny;
	}
	
	public boolean includes(String metricId)
	{
		boolean includes = false;

		if (metrics != null)
			for (int i=0; i<metrics.length && !includes; i++)
				if (metricId.equalsIgnoreCase(metrics[i].id))
				{
					includes = metrics[i].getCheckedAggregationIds().length > 0;
					break;
				}
		
		return includes;
	}

	public boolean includes(String metricId, String aggregationId)
	{
		boolean includes = false;

		if (metrics != null)
			for (int i=0; i<metrics.length && !includes; i++)
				if (metricId.equalsIgnoreCase(metrics[i].id))
					if (metrics[i].isChecked(aggregationId))
						includes = true;
		
		return includes;
	}
	
	// True if the selected metrics include at least one which is not count-based.
	public boolean includesDataBasedMetrics()
	{
		boolean includes = false;

		if (metrics != null)
			for (int i=0; i<metrics.length && !includes; i++)
				if (metrics[i].getCheckedAggregationIds().length > 0)
					includes = !countBasedMetrics.contains(metrics[i].id);
		
		return includes;
	}
	
	public void include(String metricId, String aggregationId, boolean include)
	{
		boolean found = false;

		if (metrics != null)
			for (int i=0; i<metrics.length && !found; i++)
				if (found = metricId.equalsIgnoreCase(metrics[i].id))
					metrics[i].setCheckedAggregationId(aggregationId, include);
	}

	public int getMetricIndex(String metricId)
	{
		int index = -1;
		
		for (int i=0; i<metrics.length; i++)
			if (metricId.equalsIgnoreCase(metrics[i].id) || metricId.equalsIgnoreCase(metrics[i].name))
			{
				index = i;
				break;
			}
		
		return index;
	}
	
	public int getAggregationIndex(String aggregationId)
	{
		int index = -1;
		
		for (int i=0; i<aggregations.length; i++)
			if (aggregationId.equalsIgnoreCase(aggregations[i].id) || aggregationId.equalsIgnoreCase(aggregations[i].name))
			{
				index = i;
				break;
			}
		
		return index;
	}
	
	public static String getMetricSelectionClause(String metricId, String aggregationId, int aggregationPeriod) throws SCException
	{
		StringBuffer selector = new StringBuffer();
		
		if (metricId.equalsIgnoreCase(MET_AGNTS_ID) || metricId.equalsIgnoreCase(MET_THROUGHPUT_ID) || metricId.equalsIgnoreCase(MET_CONCURRENCY_ID) || metricId.equalsIgnoreCase(MET_ITRNS_ID) || metricId.equalsIgnoreCase(MET_ITRNS_FAIL_ID))
		{
			if (aggregationId == null || aggregationId.equals("") || aggregationId.equalsIgnoreCase(AGG_CNT_ID))
			{
				if (metricId.equalsIgnoreCase(MET_AGNTS_ID))
					selector.append("COUNT(DISTINCT Timings.AgentId)");
				else if (metricId.equalsIgnoreCase(MET_ITRNS_FAIL_ID))
					selector.append("SUM(CASE WHEN Timings.FailCount > 0 THEN 1 ELSE 0 END)");
				else if (metricId.equalsIgnoreCase(MET_ITRNS_ID))
					selector.append("COUNT(Timings.TimingId)");
				else if (metricId.equalsIgnoreCase(MET_CONCURRENCY_ID))
					selector.append("CASE WHEN Duration > 0 THEN ROUND(((1.0*COUNT(Timings.TimingId))/" + (aggregationPeriod > 0 ? aggregationPeriod : "Duration") + ") * AVG(Timings.FinishTime - Timings.StartTime), 6) ELSE 0 END");
				else if (metricId.equalsIgnoreCase(MET_THROUGHPUT_ID))
					selector.append("CASE WHEN Duration > 0 THEN ROUND((1.0*COUNT(Timings.TimingId))/" + (aggregationPeriod > 0 ? aggregationPeriod : "Duration") + ", 6) ELSE 0 END");
			}
			else
				throw new SCException(SCProtocol.USEAGE_ERR, "Aggregation '" + aggregationId + "' is not applicable to metric '" + metricId + "' - Only the ' " + AGG_CNT_ID + "' (" + AGG_CNT_NAME + ") aggregation is valid for this metric.");
		}
		else if (aggregationId == null || aggregationId.equals(""))
		{
			selector.append(getMetricSelectionExpression(metricId));
		}
		else if (metricId.equalsIgnoreCase(MET_STRT_THRU_ID))
		{
			selector.append("ROUND(" + getMetricSelectionAggregator(StppdbMetrics.MET_STRT_CONC_ID, aggregationId) + "/" + getMetricSelectionAggregator(StppdbMetrics.MET_RESP_TIME_ID, StppdbMetrics.AGG_AVG_ID) + ", 6)");
		}
		else if (metricId.equalsIgnoreCase(MET_FINI_THRU_ID))
		{
			selector.append("ROUND(" + getMetricSelectionAggregator(StppdbMetrics.MET_FINI_CONC_ID, aggregationId) + "/" + getMetricSelectionAggregator(StppdbMetrics.MET_RESP_TIME_ID, StppdbMetrics.AGG_AVG_ID) + ", 6)");
		}
		else
			selector.append("ROUND(" + getMetricSelectionAggregator(metricId, aggregationId) + ", 2)");
			
		
		if (aggregationId == null || aggregationId.equals(""))
			selector.append(" AS '" + metricId + "'");
		else
			selector.append(" AS '" + metricId + " " + aggregationId + "'");
		
		return selector.toString();
	}
	
	private static String getMetricSelectionAggregator(String metricId, String aggregationId) throws SCException
	{
		StringBuffer aggregator = new StringBuffer();
		
		if (aggregationId.equalsIgnoreCase(AGG_RSD_ID))
		{
			aggregator.append("(((" + getMetricSelectionAggregator(metricId, "sd") + ")/(" + getMetricSelectionAggregator(metricId, "avg") + "))) * 100.0");
		}
		else
		{
			boolean applyMillisConversion = false; //metricId.equalsIgnoreCase("response_time") || metricId.equalsIgnoreCase("wait_time");
			boolean applyMillisConversionInAggregation = false;
			
			if (aggregationId.equalsIgnoreCase(AGG_CNT_ID))
				aggregator.append("COUNT");
			else if (aggregationId.equalsIgnoreCase(AGG_AVG_ID))
				aggregator.append("AVG");
			else if (aggregationId.equalsIgnoreCase(AGG_MIN_ID))
				aggregator.append("MIN");
			else if (aggregationId.equalsIgnoreCase(AGG_MAX_ID))
				aggregator.append("MAX");
			else if (aggregationId.equalsIgnoreCase(AGG_SD_ID))
				aggregator.append("STDEV");
			else if (aggregationId.equalsIgnoreCase(AGG_VAR_ID))
			{
				aggregator.append("VARIANCE");
				applyMillisConversionInAggregation = true;
			}
			else if (aggregationId.equalsIgnoreCase(AGG_MED_ID))
				aggregator.append("PERCENTILE(");
			else
				throw new SCException(SCProtocol.USEAGE_ERR, "Un-recognised aggregation '" + aggregationId + "'");	//aggregator.append(aggregationId.toUpperCase());	// This should never happen
			
			aggregator.append("(");
			
			if (applyMillisConversion && applyMillisConversionInAggregation)
				aggregator.append("(");
			
			aggregator.append(getMetricSelectionExpression(metricId));
			
			if (applyMillisConversion && applyMillisConversionInAggregation)
				aggregator.append(")/1000.0");
 
			aggregator.append(")");
			
			if (applyMillisConversion && !applyMillisConversionInAggregation)
				aggregator.append("/1000.0");
			
			if (aggregationId.equalsIgnoreCase(AGG_MED_ID))
				aggregator.append(", 50.0)");
		}
		
		return aggregator.toString();
	}
	
	private static String getMetricSelectionExpression(String metricId) throws SCException
	{
		if (metricId.equalsIgnoreCase(MET_RESP_TIME_ID))
			return "(Timings.FinishTime - Timings.StartTime)";	//return "Timings.WaitTime + (Timings.FinishTime - Timings.StartTime)";
		else if (metricId.equalsIgnoreCase(MET_WAIT_TIME_ID))
			return "Timings.WaitTime";
		else if (metricId.equalsIgnoreCase(MET_APIS_FAIL_ID))
			return "Timings.FailCount";
		else if (metricId.equalsIgnoreCase(MET_STRT_CONC_ID))
			return "Timings.StartConcurrency";
		else if (metricId.equalsIgnoreCase(MET_FINI_CONC_ID))
			return "Timings.FinishConcurrency";
		else if (metricId.equalsIgnoreCase(MET_STRT_THRU_ID))
			return "(AVG(Timings.StartConcurrency)/AVG(Timings.FinishTime-Timings.StartTime))";
		else if (metricId.equalsIgnoreCase(MET_FINI_THRU_ID))
			return "(AVG(Timings.FinishConcurrency)/AVG(Timings.FinishTime-Timings.StartTime))";
		else if (metricId.equalsIgnoreCase(StppdbSystemMetrics.MET_SYSTEM_ID))
			return "SampledValues.Value";
		else
			throw new SCException(SCProtocol.USEAGE_ERR, "Un-recognised metric '" + metricId + "'");
	}
	
	public static String [] getMetricFields(String metricId) throws SCException
	{
		if (metricId.equalsIgnoreCase(MET_AGNTS_ID))
			return new String[]{"Timings.AgentId"};
		else if (metricId.equalsIgnoreCase(MET_ITRNS_ID))
			return new String[]{"Timings.TimingId"};
		else if (metricId.equalsIgnoreCase(MET_ITRNS_FAIL_ID))
			return new String[]{"Timings.FailCount"};
		else if (metricId.equalsIgnoreCase(MET_RESP_TIME_ID))
			return new String[]{"Timings.FinishTime", "Timings.StartTime"};
		else if (metricId.equalsIgnoreCase(MET_WAIT_TIME_ID))
			return new String[]{"Timings.WaitTime"};
		else if (metricId.equalsIgnoreCase(MET_APIS_FAIL_ID))
			return new String[]{"Timings.FailCount"};
		else if (metricId.equalsIgnoreCase(MET_STRT_CONC_ID))
			return new String[]{"Timings.StartConcurrency"};
		else if (metricId.equalsIgnoreCase(MET_FINI_CONC_ID))
			return new String[]{"Timings.FinishConcurrency"};
		else if (metricId.equalsIgnoreCase(MET_STRT_THRU_ID))
			return new String[]{"Timings.StartConcurrency", "Timings.FinishTime", "Timings.StartTime"};
		else if (metricId.equalsIgnoreCase(MET_FINI_THRU_ID))
			return new String[]{"Timings.FinishConcurrency", "Timings.FinishTime", "Timings.StartTime"};
		else if (metricId.equalsIgnoreCase(MET_THROUGHPUT_ID))
			return new String[]{"Timings.TimingId"};
		else if (metricId.equalsIgnoreCase(MET_CONCURRENCY_ID))
			return new String[]{"Timings.TimingId", "Timings.FinishTime", "Timings.StartTime"};
		else
			throw new SCException(SCProtocol.USEAGE_ERR, "Un-recognised metric '" + metricId + "'");
	}
	
	public String serialise()
	{
		StringBuffer buf = new StringBuffer();
		String [] metricIds = getMetricIds();
		String [] aggIds;
		boolean started = false;
		
		for (int i=0; i<metricIds.length; i++)
		{
			aggIds = getMetricAggregationIds(metricIds[i]);
			for (int j=0; j<aggIds.length; j++)
			{
				buf.append((started ? "," : "") + serialiseAggregationMetric(metricIds[i], aggIds[j]));
				started = true;
			}
		}
		return buf.toString();
	}
	
	/*
	 * Configure this Metrics object from the supplied string representation
	 */
	public void deserialise(String metricsConfig)
	{
		String [] aggregationMetric;
		int metricIndex;
		int aggregationIndex;
		
		clear();	// Clear existing configuration
		
		// Individual Aggregations/Metrics are specified in a comma-separated list 
		String [] metricStrings = ScapaJapi.string2StringArray(metricsConfig);

		for (int i=0; i<metricStrings.length; i++)
		{
			// Parse each individual Aggregation/Metric string, e.g. 'Avg(response_time)'
			
			aggregationMetric = deserialiseAggregationMetric(metricStrings[i]);
			
			aggregationIndex = getAggregationIndex(aggregationMetric[0]);
			metricIndex = getMetricIndex(aggregationMetric[1]);

			if (metricIndex >=0 && aggregationIndex >= 0)
				metrics[metricIndex].setCheckedAggregationId(aggregations[aggregationIndex].id, true);
		}
	}	
	
	public static String [] deserialiseAggregationMetric(String metricString)
	{
		String aggregation;
		String metric;
		
		int openBracketIndex = metricString.indexOf("(");
		
		if (openBracketIndex > 0)
		{
			int closeBracketIndex = metricString.indexOf(")");
			
			aggregation = metricString.substring(0, openBracketIndex);
					
			if (closeBracketIndex > openBracketIndex)
				metric = metricString.substring(openBracketIndex + 1, closeBracketIndex);
			else
				metric = metricString.substring(openBracketIndex + 1);
		}
		else
		{
			metric = metricString;
			aggregation = getDefaultAggregation(metric);
		}
		
		return new String[]{aggregation, metric};
	}
	
	public static String serialiseAggregationMetric(String metricId, String aggregationId)
	{
		return aggregationId == null || aggregationId.equals("") ? metricId : (aggregationId + "(" + metricId + ")");
	}
	
	public static String getDefaultAggregation(String metricId)
	{
		return countBasedMetrics.contains(metricId) ? AGG_CNT_ID : AGG_AVG_ID;
	}
	
	public void add(StppdbMetrics metrics)
	{
		String [] metricIds = metrics.getMetricIds();
		String [] aggIds;

		for (int i=0; i<metricIds.length; i++)
		{
			aggIds = metrics.getMetricAggregationIds(metricIds[i]);

			for (int j=0; j<aggIds.length; j++)
				include(metricIds[i], aggIds[j], true);
		}
	}
}
