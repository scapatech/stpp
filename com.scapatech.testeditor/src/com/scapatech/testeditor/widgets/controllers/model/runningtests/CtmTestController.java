package com.scapatech.testeditor.widgets.controllers.model.runningtests;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.japi.ScapaJapiTestController;
import com.scapatech.japi.ScapaJapiTestControllerComponent;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.ui.views.control.ControlView;
import com.scapatech.ui.views.control.IActionPlatform;

public class CtmTestController implements Runnable
{
	static final long TESTCONTROLLER_POLLING_PERIOD = 3000;
	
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
	
	Thread pollingThread;
	boolean running = false;
	
	public CtmTestController(CtmTestControllers testControllers, CtmController controller, int port)
	{
		this.testControllers = testControllers;
		this.controller = controller;
		this.port = port;
	}
	
	public void start()
	{
		pollingThread = new Thread(null, this, getClass().getSimpleName() + "(" + controller.getHost() + ":" + port + ")");
		pollingThread.start();
	}
	
	public void run()
	{
		running = true;
		
		try
		{
			long ts;
			
			if (!connected)
				connect();
			
			while (running && connected)
			{
				ts = System.currentTimeMillis();
				while (running && connected && System.currentTimeMillis() - ts < TESTCONTROLLER_POLLING_PERIOD)
					try {Thread.sleep(333);}catch(InterruptedException e) {running = false;}

				if (running)
					isConnectedNow(false);
			}
		}
		catch (Exception t){}

		if (scapaJapiTestController != null)
			try{scapaJapiTestController.disconnect();}catch(Throwable ignore) {}

		testControllers.remove(new Integer(port));
	}
	
	public synchronized void connect() throws ScapaJapiException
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
		
		connected = true;
	}
	
	public void stop()
	{
		running = false;
		
		if (pollingThread != null)
			try {pollingThread.join(TESTCONTROLLER_POLLING_PERIOD);}catch(Throwable ignore) {}
	}

	public synchronized boolean isConnectedNow(boolean interactive)
	{
		try
		{
			connected = scapaJapiTestController != null && scapaJapiTestController.getRunning(interactive);
		}
		catch (ScapaJapiException e)
		{
			connected = false;
		}
		
		return connected;
	}
	
	public boolean isConnected()
	{
		return connected;
	}
	
	public ScapaJapiTestController getScapaJapiTestController()
	{
		return scapaJapiTestController;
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
		if (isConnectedNow(true))
		{
			Enumeration<String> keys = testComponents.keys();
			while(keys.hasMoreElements())
				testComponents.get(keys.nextElement()).createMenu(platform, controlView, controllersTree);
		}
	}
}
