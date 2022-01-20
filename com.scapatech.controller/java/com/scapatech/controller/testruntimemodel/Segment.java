package com.scapatech.controller.testruntimemodel;

public class Segment
{
	protected int id;
	protected String type;
	protected String description;
	protected int componentId;
	protected int startTime;
	protected int finishTime;
	protected int runCount;
	protected int failCount;
	
	public Segment(int id, String type, int componentId, String description, int startTime, int runCount, int failCount)
	{
		this.id = id;
		this.type = type;
		this.componentId = componentId;
		this.description = description;
		this.startTime = startTime;
		this.runCount = runCount;
		this.failCount = failCount;
	}
	
	public void finish(int time, int runCount, int failCount)
	{
		this.finishTime = time;
		this.runCount = runCount - this.runCount;
		this.failCount = failCount - this.failCount;
	}
	
	public boolean matches(String description, String type, int componentId)
	{
		return this.description.equals(description) && this.type.equals(type) && this.componentId == componentId;
	}
	
	public boolean isFinished()
	{
		return finishTime > 0;
	}
	
	public int getRunCount()
	{
		return runCount;
	}
	
	public int getFailCount()
	{
		return failCount;
	}
}
