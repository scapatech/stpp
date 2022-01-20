package com.scapatech.controller.dataservice.executionhistory;

import com.scapatech.controller.testruntimemodel.Modality;

public class ExecutionHistoryModalityHarness 
{
	protected ExecutionHistoryTestHarness testHarness;
	protected Modality modality;
	
	public ExecutionHistoryModalityHarness(ExecutionHistoryTestHarness testHarness, Modality modality)
	{
		this.testHarness = testHarness;
		this.modality = modality;
	}
	
	public void initialisationStarted(long timestamp){}
	
	public void initialisationCompleted(long timestamp, int succeeded, int required){}
	
	public void finalisationStarted(long timestamp){}
	
	public void finalisationCompleted(long timestamp){}
	
	public void addMessage(long timestamp, int level, String str, Object parent){}
	
	public Object emitterStarted(long timestamp, int id)
	{
		return null;
	}

	public void apiWait(long timestamp, int millis, String original, double multiplier){} 

	public void apiStart(long timestamp, String procedure){} 

	public void verdict(long timestamp, String verdictId, String text, byte[] blobdata){} 

	public void apiFinish(long absoluteTime, String procedure, int retcode){} 

	public void emitterFinished(long timestamp, int agentId, int think, int sleep, int apiFailures, Object parent){} 

	public void emitterFinitialised(long timestamp, int agentId, int apiFailures){}
	
	public void emitterFinishedTimer(int ident, String name, long start, long timestamp){}

	public void emitterFinishedWrapperTimer(int ident, String name, long start, long timestamp){}
}
