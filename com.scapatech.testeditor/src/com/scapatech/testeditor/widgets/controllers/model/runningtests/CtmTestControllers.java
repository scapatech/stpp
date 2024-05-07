package com.scapatech.testeditor.widgets.controllers.model.runningtests;

import java.util.Enumeration;
import java.util.Hashtable;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;

public class CtmTestControllers extends Hashtable<Integer, CtmTestController> implements Runnable
{
	private static final long serialVersionUID = 490046119183466543L;
	
	static final long TESTCONTROLLERS_POLLING_PERIOD = 4000;

	CtmController controller;
	
	Thread thread;
	boolean running = false;
	
	public CtmTestControllers(CtmController controller)
	{
		this.controller = controller;
		
		thread = new Thread(null, this, getClass().getSimpleName() + "(" + controller.getHost() + ":" + controller.getPort() + ")");
		thread.start();
	}
	
	public void run()
	{
		long ts;
		running = true;
		
		while (running)
		{
			addNewTestControllers();
			
			ts = System.currentTimeMillis();
			while (running && System.currentTimeMillis() - ts < TESTCONTROLLERS_POLLING_PERIOD)
				try {Thread.sleep(333);}catch(InterruptedException e) {running = false;}
		}
	}
	
	private synchronized void addNewTestControllers()
	{
		CtmTestController testController;
		Integer key;
		
		try
		{
			String [] ports = controller.getScapaJapiController().getTestControllerPorts();
			
			for (int j=0; j<ports.length; j++)
			{
				if ((testController = get(key = new Integer(ports[j]))) == null)
				{
					try
					{
						put(key, testController = new CtmTestController(this, controller, key.intValue()));
						testController.start();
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
	
	public synchronized CtmTestController getCtmTestController(int port, boolean connectedNow, boolean interactive)
	{
		CtmTestController testController = get(new Integer(port));
	
		try
		{
			if (testController == null)
			{
				// The TestController does not exist in the cache.
				
				if (connectedNow)
				{
					testController = new CtmTestController(this, controller, port);
	
					testController.connect();

					testController.start();
	
					put(new Integer(port), testController);
					
					if (interactive && !testController.isConnectedNow(interactive))
						testController = null;
				}
			}
			else if (testController.isConnected())
			{
				// The TestController exists in the cache and was connected when last checked.
				
				if (connectedNow && !testController.isConnectedNow(interactive))
					testController = null;
			}
			else
			{
				// The TestController exists in the cache but was not connected when last checked.
				
				if (connectedNow)
				{
					testController.connect();
				
					if (interactive && !testController.isConnectedNow(interactive))
						testController = null;
				}
				else
					testController = null;
			}
		}
		catch (Exception e)
		{
			testController = null;
			
			TestEditorPlugin.debugger.debug("run()", "Failed to connect to TestController(" + controller.getHost() + ":" + port + ")", e);
		}
		
		return testController;
	}

	public synchronized void stop()
	{
		running = false;
		
		CtmTestController testController;
		Integer key;
		Enumeration<Integer> keys = keys();
		
		while (keys.hasMoreElements())
		{
			testController = get(key = keys.nextElement());
			testController.stop();
			
			remove(key);
		}
		
		if (thread != null)
			try {thread.join(TESTCONTROLLERS_POLLING_PERIOD);}catch(Throwable ignore) {}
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