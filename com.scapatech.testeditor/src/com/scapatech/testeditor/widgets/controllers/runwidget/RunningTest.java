package com.scapatech.testeditor.widgets.controllers.runwidget;

import java.util.ArrayList;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.japi.ScapaJapiTestController;
import com.scapatech.japi.ScapaJapiTestControllerComponent;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.utils.logger.LogStack;

/**
 * This class is essentially just a wrapper around a ScapaJapiTestController.
 * 
 * It caches's a few essential static aspects of the running test (to reduce ScapaAPI useage generally),
 * and embodies the running test for various sub-widgets of the RunWidget.
 * 
 * @author NeilS
 *
 */
public class RunningTest
{
	CtmRun run;
	ScapaJapiTestController testController;
	ArrayList<String> componentNames = new ArrayList<String>();
	ScapaJapiTestControllerComponent [] components = new ScapaJapiTestControllerComponent[0];
	int maxPopulationSize = 0;
	int maxWaitTime = 0;
	
	public RunningTest(LogStack logStack, CtmRun run) throws ScapaJapiException
	{
		logStack.startMethod(this, "constructor");
		
		this.run = run;
		
		int testControllerPort = 0;
		if (run != null && run.isAbortable() && (testControllerPort = run.getLatestTestControllerPort(logStack)) > 0)
		{
			testController = run.getScapaJapiController().testControllerConnect(testControllerPort);
			
			String [] compNames = testController.getTestComponentNames();
			components = new ScapaJapiTestControllerComponent[compNames.length];
			int tmp = 0;
			for (int i=0; i<components.length; i++)
			{
				components[i] = testController.getTestComponent(compNames[i]);
				componentNames.add(compNames[i]);
				
				if ((tmp = components[i].getConfiguredPopulationSize()) > maxPopulationSize)
					maxPopulationSize = tmp;
				
				if ((tmp = components[i].getConfiguredSimulatedWaitTime()) > maxWaitTime)
					maxWaitTime = tmp;
			}
		}
		
		logStack.finishMethod();
	}
	
	public ScapaJapiTestController getTestController()
	{
		return testController;
	}
	
	public ArrayList<String> getComponentNames()
	{
		return componentNames;
	}
	
	public ScapaJapiTestControllerComponent [] getComponents()
	{
		return components;
	}
	
	public ScapaJapiTestControllerComponent getComponent(String name)
	{
		try
		{
			return components[componentNames.indexOf(name)];
		}
		catch (IndexOutOfBoundsException e)
		{
			return null;
		}
	}
	
	public int getMaxPopulationSize()
	{
		return maxPopulationSize;
	}
	
	public int getMaxWaitTime()
	{
		return maxWaitTime;
	}
}
