package com.scapatech.controller.dataservice.stppdb.metrics;

public class StppdbSystemMetrics extends StppdbMetrics
{
	public static final String MET_SYSTEM_ID	= "sysval";
	public static final String MET_SYSTEM_NAME	= "System-Metric Value";
	public static final String MET_SYSTEM_DESC	= "The sampled value of the system metric.";
	
	public StppdbSystemMetrics()
	{
		metrics = new StppdbMetric[3];
		
		metrics[0]	= new StppdbMetric(this, MET_SYSTEM_ID,	MET_SYSTEM_NAME, MET_SYSTEM_DESC);
		metrics[1]	= new StppdbMetric(this, MET_ITRNS_ID,	MET_ITRNS_NAME, MET_ITRNS_DESC);
		metrics[2]	= new StppdbMetric(this, MET_AGNTS_ID,	MET_AGNTS_NAME, MET_AGNTS_DESC);
	}
	
	public void setToDefaults(boolean tableOnly)
	{
		clear();
		
		metrics[0].setCheckedAggregationIds(new String[]{AGG_AVG_ID});
	}
}
