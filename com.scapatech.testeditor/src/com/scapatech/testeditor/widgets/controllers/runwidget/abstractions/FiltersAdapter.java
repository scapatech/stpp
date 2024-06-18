package com.scapatech.testeditor.widgets.controllers.runwidget.abstractions;

public class FiltersAdapter implements IFilters
{
	IFilters filters;
	
	public FiltersAdapter()
	{}
	
	public FiltersAdapter(IFilters filters)
	{
		this();
		this.filters = filters;
	}
	
	public int[] getFilterComponentIds()
	{
		return filters == null ? null : filters.getFilterComponentIds();
	}

	public int[] getFilterSectionIds(boolean rootOnly)
	{
		return filters == null ? null : filters.getFilterSectionIds(rootOnly);
	}

	public int[] getFilterSectionTypeIds(boolean rootOnly)
	{
		return filters == null ? null : filters.getFilterSectionTypeIds(rootOnly);
	}

	public int[] getFilterScriptIds()
	{
		return filters == null ? null : filters.getFilterScriptIds();
	}

	public boolean getFilterBySegments()
	{
		return filters == null ? false : filters.getFilterBySegments();
	}

	public String getFilterSegmentsMode()
	{
		return filters == null ? null : filters.getFilterSegmentsMode();
	}

	public int[] getFilterSegmentIds() 
	{
		return filters == null ? null : filters.getFilterSegmentIds();
	}

	public int getFilterPeriodSize()
	{
		return filters == null ? 0 : filters.getFilterPeriodSize();
	}

	public int getFilterPeriodCount()
	{
		return filters == null ? 0 : filters.getFilterPeriodCount();
	}

	public long getFilterPeriodMaxTime()
	{
		return filters == null ? 0 : filters.getFilterPeriodMaxTime();
	}

	public int[] getFilterTestSegmentIds()
	{
		return filters == null ? null : filters.getFilterTestSegmentIds();
	}

	public int[] getFilterComponentSegmentIds(int componentId)
	{
		return filters == null ? null : filters.getFilterComponentSegmentIds(componentId);
	}

	public int[] getFilterTimerIds()
	{
		return filters == null ? null : filters.getFilterTimerIds();
	}

	public int[] getFilterComponentTimerIds(int componentId)
	{
		return filters == null ? null : filters.getFilterComponentTimerIds(componentId);
	}

	public int[] getFilterLogLevelIds()
	{
		return filters == null ? null : filters.getFilterLogLevelIds();
	}

	public String getFilterLogString()
	{
		return filters == null ? null : filters.getFilterLogString();
	}

	public int[] getFilterAgentIds()
	{
		return filters == null ? null : filters.getFilterAgentIds();
	}

	public int[] getFilterIterations()
	{
		return filters == null ? null : filters.getFilterIterations();
	}

	public int getFilterMaxLogs()
	{
		return filters == null ? 0 : filters.getFilterMaxLogs();
	}

	public int[] getFilterSystemMetricIds()
	{
		return filters == null ? null : filters.getFilterSystemMetricIds();
	}

	public boolean getFilterShowTimers(boolean timersSelected)
	{
		return filters == null ? false : filters.getFilterShowTimers(timersSelected);
	}

	public boolean getFilterShowSystem(boolean metricsSelected)
	{
		return filters == null ? false : filters.getFilterShowSystem(metricsSelected);
	}
}
