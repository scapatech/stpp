package com.scapatech.testeditor.widgets.controllers.model.runningtests;

import com.scapatech.japi.ScapaJapiTestController;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;

public class CtmTestController implements Runnable
{
	static long PERIOD = 4000;
	CtmController controller;
	int port;
	
	CtmTestControllers testControllers;
	ScapaJapiTestController testController;
	boolean running = true;
	boolean connected = false;
	String resultsDbId;
	String resultsDbPath;
	String projectName;
	String runGuid;
	
	public CtmTestController(CtmTestControllers testControllers, CtmController controller, int port)
	{
		this.testControllers = testControllers;
		this.controller = controller;
		this.port = port;
		
		new Thread(this, getClass().getSimpleName() + "-" + myKey()).start();
	}
	
	public void run()
	{
		try
		{
			testController = controller.getScapaJapiController().testControllerConnect(port);
			
			resultsDbId = testController.getProjectResultsDatabaseId();
			projectName = testController.getProjectName();
			resultsDbPath = testController.getResultsDatabasePath();
			runGuid = testController.getRunGuid();
			
			testController.disconnect();
			
			connected = true;	// Not actually physically connected, more 'a successful connect/disconnect has happened recently'.
			
			long ts = System.currentTimeMillis();
			
			while (running)
			{
				while (System.currentTimeMillis() - ts < PERIOD && running)
					Thread.sleep(333);
				
				if (running)
				{
					testController = controller.getScapaJapiController().testControllerConnect(port);
					testController.disconnect();
					
					ts = System.currentTimeMillis();
				}
			}
		}
		catch (Exception e)
		{
			//System.out.println(getClass().getSimpleName() + "(" + myKey() + ") - Ending - " + e.getMessage());
		}
		
		connected = false;
		running = false;
	}
	
	private String myKey()
	{
		return controller.getHost() + ":" + port;
	}
	
	public boolean running()
	{
		return running;
	}
	
	public void stop()
	{
		running = false;
	}
	
	public boolean isConnected()
	{
		return connected;
	}
	
	public String getResultsDatabasePath()
	{
		return resultsDbPath;
	}
	
	public String getRunGuid()
	{
		return runGuid;
	}
}
