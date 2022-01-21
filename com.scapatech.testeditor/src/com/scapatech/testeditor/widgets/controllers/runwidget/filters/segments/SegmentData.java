package com.scapatech.testeditor.widgets.controllers.runwidget.filters.segments;

public class SegmentData
{
	public long segmentId;
	public String name;
	public long startTime;
	public long finishTime;
	public long componentId;
	public boolean custom;
	
	public SegmentData(long segmentId, String name, long startTime, long finishTime, long componentId, boolean custom)
	{
		this.segmentId = segmentId;
		this.name = name;
		this.startTime = startTime;
		this.finishTime = finishTime;
		this.componentId = componentId;
		this.custom = custom;
	}
}
