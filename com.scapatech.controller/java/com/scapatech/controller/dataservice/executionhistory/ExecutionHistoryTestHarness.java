package com.scapatech.controller.dataservice.executionhistory;

import com.scapatech.controller.testruntimemodel.Modality;
import com.scapatech.controller.testruntimemodel.ScapaTest;

public class ExecutionHistoryTestHarness
{
	protected ScapaTest test;
	
	public ExecutionHistoryTestHarness(ScapaTest test)
	{
		this.test = test;
		
		for (int i=0; i<test.getModalities().size(); i++)
			harness(test.getModality(i));
	}
	
	public void initialise(long timestamp){}
	
	public void harness(Modality m)
	{
		m.setExecutionHistoryHarness(new ExecutionHistoryModalityHarness(this, m));
	}
	
	public void runCompleted(long timestamp){}
	
	public void save(){}
}
