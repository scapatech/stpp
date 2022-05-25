package com.scapatech.controller.dataservice.system;

import com.scapatech.controller.SCException;

public class StdoutAgent extends SystemAgent
{
	public StdoutAgent(String code, String name) throws SCException
	{
		super(code, name);
	}

	public void structureReport(String methodDesc, String report, int duration) throws SCException
	{
		System.out.print(report);
	}

	public void valuesReport(String methodDesc, String report, int sectionId, int agentId, int iteration, int timeStamp,int duration, int sampleIndex, String scriptName) throws SCException
	{
		System.out.print(report);
	}
}
