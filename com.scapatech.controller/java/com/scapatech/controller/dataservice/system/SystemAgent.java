package com.scapatech.controller.dataservice.system;

import com.scapatech.controller.SCException;

public abstract class SystemAgent
{
	protected String code, name;
	
	public SystemAgent(String code, String name)
	{
		this.code = code;
		this.name = name;
	}
	
	public abstract void structureReport(String methodDesc, String report, int duration) throws SCException;
	
	public abstract void valuesReport(String methodDesc, String report, int sectionId, int agentId, int iteration, int timeStamp, int duration, int sampleIndex, String scriptName) throws SCException;
}
