package com.scapatech.testeditor.widgets.controllers.model.runningtests;

import java.util.Enumeration;
import java.util.Hashtable;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;

public class CtmTestControllers extends Hashtable<Integer, CtmTestController>
{
	private static final long serialVersionUID = 490046119183466543L;

	CtmController controller;
	
	public CtmTestControllers(CtmController controller)
	{
		this.controller = controller;
		
		addNewTestControllers();
	}
	
	private void addNewTestControllers()
	{
		CtmTestController testController;
		Integer key;
		
		try
		{
			String [] ports = controller.getScapaJapiController().getTestControllerPorts();
			
			for (int j=0; j<ports.length; j++)
			{
				key = new Integer(ports[j]);
				
				testController = get(key);
				
				if (testController == null)
				{
					try
					{
						put(key, testController = new CtmTestController(this, controller, key.intValue()));
					}
					catch (Exception e)
					{
						TestEditorPlugin.debugger.warning("run()", "Failed to connect to TestController(" + controller.getHost() + ":" + ports[j] + ")", e);
					}
				}
			}
		}
		catch (ScapaJapiException e)
		{
			TestEditorPlugin.debugger.warning("run()", "Failed to get TestController ports-list from Controller(" + controller.getHost() + ":" + controller.getPort() + ")", e);
		}
	}
	
	public synchronized void refresh()
	{
		Enumeration<Integer> keys = keys();
		CtmTestController testController;
		Integer key;
		
		while (keys.hasMoreElements())
		{
			testController = get(key = keys.nextElement());
			
			if (testController != null)
			{
				testController.refresh();
				
				if (!testController.isConnected())
					remove(key);
			}
			else
				remove(key);
		}
		
		addNewTestControllers();
	}
	
	public synchronized CtmTestController getCtmTestController(int port)
	{
		CtmTestController testController = get(new Integer(port));
	
		if (testController != null)
		{
			if (!testController.isConnected())
				testController = null;
		}
		else
		{
			try
			{
				put(new Integer(port), testController = new CtmTestController(this, controller, port));
			}
			catch (Exception e)
			{
				//TestEditorPlugin.debugger.warning("run()", "Failed to connect to TestController(" + controller.getHost() + ":" + port + ")", e);
			}
		}
		
		return testController;
	}

	public synchronized void cleanup()
	{
		CtmTestController testController;
		Integer key;
		Enumeration<Integer> keys = keys();
		
		while (keys.hasMoreElements())
		{
			testController = get(key = keys.nextElement());
			testController.cleanup();
			
			remove(key);
		}
	}
	
	public synchronized CtmRunningTestsTreeNode createTreeModel(CtmElement element) throws ScapaJapiException
	{
		CtmRunningTestsTreeNode runningTests = new CtmRunningTestsTreeNode(null, CtmRunningTestsTreeNode.TYPE_ROOT, "RunningTests");

		Enumeration<CtmTestController> testControllersEnum = elements();
		CtmTestController ctmTestController;
		
		while (testControllersEnum.hasMoreElements())
		{
			ctmTestController = testControllersEnum.nextElement();
			
			runningTests.addTestController(ctmTestController);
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