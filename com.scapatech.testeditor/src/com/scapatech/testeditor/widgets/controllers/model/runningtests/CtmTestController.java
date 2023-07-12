package com.scapatech.testeditor.widgets.controllers.model.runningtests;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.japi.ScapaJapiTestController;
import com.scapatech.japi.ScapaJapiTestControllerComponent;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.ui.views.control.ControlView;
import com.scapatech.ui.views.control.IActionPlatform;

public class CtmTestController
{
	CtmController controller;
	int port;
	
	CtmTestControllers testControllers;
	ScapaJapiTestController scapaJapiTestController;
	boolean connected = false;
	String resultsDbId;
	String resultsDbPath;
	String projectName;
	String runGuid;
	
	Hashtable<String, CtmTestComponent> testComponents = new Hashtable<String, CtmTestComponent>();
	
	public CtmTestController(CtmTestControllers testControllers, CtmController controller, int port) throws ScapaJapiException
	{
		this.testControllers = testControllers;
		this.controller = controller;
		this.port = port;
		
		connect();
		connected = true;
	}
	
	private void connect() throws ScapaJapiException
	{
		scapaJapiTestController = controller.getScapaJapiController().testControllerConnect(port);
		
		resultsDbId = scapaJapiTestController.getProjectResultsDatabaseId();
		projectName = scapaJapiTestController.getProjectName();
		resultsDbPath = scapaJapiTestController.getResultsDatabasePath();
		runGuid = scapaJapiTestController.getRunGuid();
		
		String [] testComponentNames = scapaJapiTestController.getTestComponentNames();

		testComponents.clear();
		for (int i=0; i<testComponentNames.length; i++)
			testComponents.put(testComponentNames[i], new CtmTestComponent(testComponentNames[i], scapaJapiTestController.getTestComponent(testComponentNames[i])));
	}
	
	public void refresh()
	{
		if (!(connected = isConnectedRightNow(false)))
		{
			String methodDesc = getClass().getSimpleName() + ".refresh()";
			
			try
			{
				scapaJapiTestController.disconnect();
				
				TestEditorPlugin.debugger.log(methodDesc, "Connection to TestController closed on detection of Test termination.");
			}
			catch(Throwable ignore)
			{
				TestEditorPlugin.debugger.warning(methodDesc, "Connection to TestController terminated by TestController.");
			}
		}
	}
	
	public ScapaJapiTestController getScapaJapiTestController()
	{
		return scapaJapiTestController;
	}

	public boolean isConnected()
	{
		return connected;
	}
	
	public boolean isConnectedRightNow(boolean interactive)
	{
		try
		{
			return scapaJapiTestController != null && scapaJapiTestController.getRunning(interactive);
		}
		catch (ScapaJapiException e) {}
		
		return false;
	}
	
	public ArrayList<String> getComponentNames()
	{
		ArrayList<String> names = new ArrayList<String>();
		Enumeration<String> keys = testComponents.keys();
		while(keys.hasMoreElements())
			names.add(keys.nextElement());
		
		return names;
	}
	
	public int getMaxPopulation()
	{
		int max = 0;
		int tmp = 0;
		Enumeration<String> keys = testComponents.keys();
		while(keys.hasMoreElements())
			if ((tmp = testComponents.get(keys.nextElement()).getPopulation()) > max)
				max = tmp;
		
		return max;
	}
	
	public int getMaxWaitTime() throws ScapaJapiException
	{
		int max = 0;
		int tmp = 0;
		Enumeration<String> keys = testComponents.keys();
		while(keys.hasMoreElements())
			if ((tmp = testComponents.get(keys.nextElement()).scapaJapiTestComponent().getConfiguredSimulatedWaitTime()) > max)
				max = tmp;
		
		return max;
	}
	
	public ScapaJapiTestControllerComponent [] getComponents()
	{
		ScapaJapiTestControllerComponent [] components = new ScapaJapiTestControllerComponent[testComponents.size()];
		Enumeration<String> keys = testComponents.keys();
		int i=0;
		while(keys.hasMoreElements())
			components[i++] = testComponents.get(keys.nextElement()).scapaJapiTestComponent();

		return components;
	}
	
	public ScapaJapiTestControllerComponent getComponent(String name)
	{
		CtmTestComponent component = testComponents.get(name);
		return component != null ? component.scapaJapiTestComponent() : null;
	}
	
	public CtmTestComponent getCtmTestComponent(String name)
	{
		return testComponents.get(name);
	}
	
	public String getResultsDatabasePath()
	{
		return resultsDbPath;
	}
	
	public String getRunGuid()
	{
		return runGuid;
	}
	
	public void createMenus(IActionPlatform platform, ControlView controlView, ControllersTree controllersTree) throws ScapaJapiException
	{
		if (isConnectedRightNow(true))
		{
			Enumeration<String> keys = testComponents.keys();
			while(keys.hasMoreElements())
				testComponents.get(keys.nextElement()).createMenu(platform, controlView, controllersTree);
		}
	}
	
	public void cleanup()
	{
		if (connected && scapaJapiTestController != null)
			try{scapaJapiTestController.disconnect();}catch(Throwable ignore) {}
	}
}
