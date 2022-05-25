package com.scapatech.controller.dataservice.telegraf;

import java.util.ArrayList;
import java.util.Hashtable;

import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.dataservice.system.StdoutAgent;
import com.scapatech.controller.dataservice.system.SystemAgent;
import com.scapatech.controller.testruntimemodel.Modality;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.logger.Logger;

public class TelegrafModalityHarness
{
	protected TelegrafTestHarness testHarness;
	
	protected Modality modality;
	
    Hashtable<String, SystemAgent> perfmonAgentCaches = new Hashtable<String, SystemAgent>();
    
    protected ArrayList<TelegrafWriter> modalityWriters = new ArrayList<TelegrafWriter>();	// The subset of the parent Test's TelegrafWriters that pertain to this modality.

	public TelegrafModalityHarness(TelegrafTestHarness telegrafTestHarness, Modality m) 
	{
		this.testHarness = telegrafTestHarness;
		this.modality = m;
	}
	
	public TelegrafTestHarness getTestTelegrafHarness()
	{
		return testHarness;
	}
	
	public synchronized void refreshWriters()
	{
		modalityWriters = testHarness.test.getModalityTelegrafWriters(modality);
	}
	
	public synchronized void timing(String methodDesc, String timerName, String scriptName, String timerType, String host, int agentId, int runCount, long started, long timeStamp, int thinks, int fails, int startConcurrency, int finishConcurrency)
	{
    	for (int i=0; i<modalityWriters.size(); i++)
			modalityWriters.get(i).timing(	methodDesc,
											modality.getNiceName(), 
											Modality.describeStage(modality.getStage()),
											scriptName,
											timerName,
											timerType,
											Utilities.isBlank(host) ? TelegrafWriter.NONE : host,
											agentId, runCount, started, timeStamp, thinks, fails, startConcurrency, finishConcurrency);
	}
	
	public void emitterMetricsReport(String methodDesc, int agentId, int iteration, int timeStamp, String report, int duration, String dcType, int sampleIndex, String scriptName) throws SCException
	{
		String key = "" + modality.getName() + "_" + agentId; // The combination of componentId and agentId will be unique for each winperf agent that registers. 
    	
    	SystemAgent winperfAgent = perfmonAgentCaches.get(key);
    	
    	if (winperfAgent == null)
    	{
    		if (dcType.equalsIgnoreCase("WINPERF"))
    			winperfAgent = new TelegrafWinPerfAgent(dcType, "Microsoft Perfmon", this);
    		else
    			winperfAgent = new StdoutAgent(dcType, "Custom");
    		
    		perfmonAgentCaches.put(key, winperfAgent);
    	}
    	
    	try
    	{
	    	if (duration <= 0)
	    	{
	    		if (duration == -99)
	    			perfmonAgentCaches.remove(key);
	    		else
	    			winperfAgent.structureReport(methodDesc, report, duration);
	    	}
	    	else
	    		winperfAgent.valuesReport(methodDesc, report, modality.getStage(), agentId, iteration, timeStamp, duration, sampleIndex, scriptName);
    	}
		catch (SCException e)
		{
			throw e;
		}
		catch (Exception e)
		{
			throw new SCException(SCProtocol.INTERNAL_ERR, getClass().getSimpleName() + ".samples() failed.", e);
		}
	}

	public synchronized boolean isOn()
	{
		boolean on = false;
		
		if (modalityWriters.size() > 0)
			for (int i=0; i<modalityWriters.size() && !on; i++)
				on = modalityWriters.get(i).isOn();
		
		return on;
	}
	
	public synchronized void sendData(String methodDesc, Logger logger, String sourceDesc, String data, boolean zipped)
	{
		TelegrafWriter writer;
		for (int i=0; i<modalityWriters.size(); i++)
			if ((writer = modalityWriters.get(i)).isOn())
				writer.bufferPacket(data, zipped);
	}
}
