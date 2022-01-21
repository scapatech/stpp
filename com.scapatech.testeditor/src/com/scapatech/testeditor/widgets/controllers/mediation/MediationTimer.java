package com.scapatech.testeditor.widgets.controllers.mediation;

public class MediationTimer
{
	public String name;
	public boolean running;
	
	public MediationTimer(String name)
	{
		this.name = name;
		running = true;
	}
	
	public void stop()
	{
		running = false;
	}
	
	public String getName()
	{
		return name;
	}
	
	public boolean isRunning()
	{
		return running;
	}
}
