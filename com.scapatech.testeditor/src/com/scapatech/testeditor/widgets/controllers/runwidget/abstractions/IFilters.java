package com.scapatech.testeditor.widgets.controllers.runwidget.abstractions;

public interface IFilters
{
	public static final String SELECTED_MODE 	= "selected_segments";
	public static final String TYPED_MODE		= "typed_segments";
	public static final String PERIODIC_MODE	= "periodic_segments";

	public int [] getFilterComponentIds();
	
	public int [] getFilterSectionIds(boolean rootOnly);
	
	public int [] getFilterSectionTypeIds(boolean rootOnly);
	
	public int [] getFilterScriptIds();
	
	public boolean getFilterBySegments();
	
	public String getFilterSegmentsMode();
	
	public int [] getFilterSegmentIds();
	
	public int getFilterPeriodSize();
	
	public int getFilterPeriodCount();
	
	public long getFilterPeriodMaxTime();
	
	public int [] getFilterTestSegmentIds();
	
	public int [] getFilterComponentSegmentIds(int componentId);
	
	public int [] getFilterTimerIds();
	
	public int [] getFilterComponentTimerIds(int componentId);
	
	public int [] getFilterLogLevelIds();
	
	public String getFilterLogString();
	
	public int [] getFilterAgentIds();
	
	public int [] getFilterIterations();
	
	public int getFilterMaxLogs();
	
	public int [] getFilterSystemMetricIds();
	
	public boolean getFilterShowTimers(boolean timersSelected);
	
	public boolean getFilterShowSystem(boolean metricsSelected);
}
