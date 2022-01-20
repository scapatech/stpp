package com.scapatech.controller.dataservice.perfmon;

import java.util.ArrayList;

import com.scapatech.controller.testruntimemodel.Modality;
import com.scapatech.controller.testruntimemodel.timers.SSTimer;

public class PerfmonModalityHarness
{
	protected ArrayList timerPerfmonObjects = new ArrayList();
	
	protected PerfmonTestHarness testHarness;
	
	protected Modality modality;
	
	public PerfmonModalityHarness(PerfmonTestHarness perfmonTestHarness, Modality m) 
	{
		this.testHarness = perfmonTestHarness;
		this.modality = m;
	}
	
	public void initialise(){}
	
	public void reset(){}
	
	public void update(){}
	
	public void shutdown(){}
	
	public void addRuntimeTimerMPO(SSTimer timer){}
}
