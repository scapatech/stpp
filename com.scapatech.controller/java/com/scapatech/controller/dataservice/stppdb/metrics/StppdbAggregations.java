package com.scapatech.controller.dataservice.stppdb.metrics;

public class StppdbAggregations extends StppdbMetrics
{
	public static final String MET_SYSTEM_ID	= "val";
	public static final String MET_SYSTEM_NAME	= "System Value";
	public static final String MET_SYSTEM_DESC	= "The value of the System-Metric.";
	
	public StppdbAggregations()
	{
		metrics = new StppdbMetric[1];
		
		metrics[0]	= new StppdbMetric(this, MET_SYSTEM_ID,	MET_SYSTEM_NAME, MET_SYSTEM_DESC);
	}
	
	public void setToDefaults(boolean tableOnly)
	{
		clear();
		
		metrics[0].setCheckedAggregationIds(new String[]{AGG_AVG_ID});
	}
}
