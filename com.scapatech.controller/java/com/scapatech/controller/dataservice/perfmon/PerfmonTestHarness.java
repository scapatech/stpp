package com.scapatech.controller.dataservice.perfmon;

import com.scapatech.controller.testruntimemodel.Modality;
import com.scapatech.controller.testruntimemodel.ScapaTest;

public class PerfmonTestHarness 
{
	ScapaTest test;
	
	public PerfmonTestHarness(ScapaTest test)
	{
		this.test = test;
		
		for (int i=0; i<test.getModalities().size(); i++)
			harness(test.getModality(i));
	}
	
	public void harness(Modality m)
	{
		m.createPerfmonHarness(this);
	}
	
	public void initialise()
	{
        for (int i=0; i<test.getModalities().size(); i++)
        {
        	PerfmonModalityHarness pmh = test.getModality(i).getPerfmonHarness();
        	
        	if (pmh != null)
        		pmh.initialise();
        }
	}
}
