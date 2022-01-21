package com.scapatech.testeditor.widgets.controllers.model.runningtests;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllers;
import com.scapatech.testeditor.widgets.controllers.model.CtmIPollee;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;

public class CtmTestControllers implements Runnable
{
	static long PERIOD = 3000;
	CtmControllers controllers;
	Hashtable<String, CtmTestController> testControllers = new Hashtable<String, CtmTestController>();
	
	public CtmTestControllers(CtmControllers controllers)
	{
		this.controllers = controllers;
		
		new Thread(this, getClass().getSimpleName()).start();
	}
	
	public void run()
	{
		ArrayList<CtmController> controllersList;
		CtmController controller;
		CtmTestController testController;
		String key;
		long ts = System.currentTimeMillis();
		
		while (running())
		{
			try
			{
				// Discover newly started TestControllers
				
				controllersList = controllers.getControllers();
				
				synchronized(this)
				{
					for (int i=0; i<controllersList.size(); i++)
					{
						controller = controllersList.get(i);
						String [] ports = controller.getScapaJapiController().getTestControllerPorts();
						
						for (int j=0; j<ports.length; j++)
						{
							key = controller.getHost() + ":" + ports[j];
							
							testController = testControllers.get(key);
							
							if (testController == null)
								testControllers.put(key, testController = new CtmTestController(this, controller, Integer.parseInt(ports[j])));
						}
					}
				}
				
				Enumeration<String> keys = testControllers.keys();

				if (running())
				{
					// Remove any finished TestControllers
				
					synchronized(this)
					{
						while (keys.hasMoreElements())
						{
							key = keys.nextElement();
							
							testController = testControllers.get(key);
							
							if (!testController.running())
								testControllers.remove(key);
						}
					}
					
					while (System.currentTimeMillis() - ts < PERIOD)
						Thread.sleep(300);
					
					ts = System.currentTimeMillis();
				}
				else
				{
					// We're finished - tidy-up
					synchronized(this)
					{
						while (keys.hasMoreElements())
						{
							key = keys.nextElement();
							
							testController = testControllers.get(key);
							
							testController.stop();
							
							testControllers.remove(key);
						}
					}
				}
			}
			catch (Exception e)
			{
				e.printStackTrace();
			}
		}
	}
	
	protected boolean running()
	{
		try
		{
			CtmIPollee pollee = controllers.getPollee();
			if (pollee != null)	
				return pollee.isPollable();
		}
		catch (Throwable t){}

		return false;
	}
	
	public CtmRunningTestsTreeNode createTreeModel(CtmElement element) throws ScapaJapiException
	{
		CtmRunningTestsTreeNode runningTests = new CtmRunningTestsTreeNode(null, CtmRunningTestsTreeNode.TYPE_ROOT, "RunningTests");

		synchronized(this)
		{
			Enumeration<CtmTestController> testControllersEnum = testControllers.elements();
			
			while (testControllersEnum.hasMoreElements())
				runningTests.addTestController(testControllersEnum.nextElement());
		}

		// A this point we have the complete tree
		
		//runningTestsTree.print();
		
		if (element != null)
		{
			// We are being asked for only a branch (corresponding to the suppled CtmElement)...
			
			runningTests = runningTests.match(element.getTreePath(), 1);
			if (runningTests != null)
				runningTests = (CtmRunningTestsTreeNode)runningTests.getParent();
		}
		
		return runningTests;
	}
}