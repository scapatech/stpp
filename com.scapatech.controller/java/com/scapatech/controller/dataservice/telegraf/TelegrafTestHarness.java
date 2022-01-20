package com.scapatech.controller.dataservice.telegraf;

import java.util.Enumeration;

import com.scapatech.controller.testruntimemodel.Modality;
import com.scapatech.controller.testruntimemodel.ScapaTest;

public class TelegrafTestHarness 
{ 
	public static final String SECTION_TIMER_TYPE 		= "section";
	public static final String SUBSEQ_TIMER_TYPE 		= "subsequence";
	public static final String SET_TIMER_TYPE 			= "settimer";
	public static final String SCRIPT_TIMER_TYPE 		= "script";
	public static final String SCRIPT_SET_TIMER_TYPE 	= "scriptsettimer";

	ScapaTest test;
	
	public TelegrafTestHarness(ScapaTest test)
	{
		this.test = test;
		
		for (int i=0; i<test.getModalities().size(); i++)
			harness(test.getModality(i));
	}
	
	public void harness(Modality m)
	{
		m.createTelegrafHarness(this);
	}
	
	public void refreshExcludedModalities()
	{
		TelegrafModalityHarness tmh;
        for (int i=0; i<test.getModalities().size(); i++)
        	if ((tmh = test.getModality(i).getTelegrafHarness()) != null)
        		tmh.refreshWriters();
	}
	
	public void testStarted()
	{
		TelegrafModalityHarness tmh;
        for (int i=0; i<test.getModalities().size(); i++)
        	if ((tmh = test.getModality(i).getTelegrafHarness()) != null)
        		tmh.refreshWriters();

		Enumeration<TelegrafWriter> ws = test.telegrafWriters.elements();
		TelegrafWriter w;
		while (ws.hasMoreElements())
			if ((w=ws.nextElement()).period > 0)
				(new Thread(null, w, w.name)).start();
	}
	
	public synchronized void close()
	{
		Enumeration<TelegrafWriter> ws = test.telegrafWriters.elements();
		TelegrafWriter w;
		while (ws.hasMoreElements())
			if ((w=ws.nextElement()).running)
				w.stop();
	}
}
