package com.scapatech.testeditor.widgets.controllers.model;

import java.util.ArrayList;
import java.util.List;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.model.runningtests.CtmTestControllers;
import com.scapatech.utils.logger.LogStack;
import com.scapatech.utils.logger.Logger;

/**
 * The <code>CtmPoller</code> does 2 main things...
 * 
 *     1. It runs. It polls. It is essentially a thread that runs continuously for the lifespan of the pollee (the ControllersTree), scanning its UI model; the CtmControllers (by synching it with its corresponding
 *        back-end data) and then refreshing the ControllersTree widget as necessary. It is the mechanism by which the ControllersTree automatically refreshes itself from the databases.
 *     
 *     2. It delegates. Its polling activity can be interrupted on request (essentially whenever the Console user invokes an action of some kind). The interrupting thread (user action) can then safely
 *        access the Scapa API as well as the Console UI, guaranteed safe/exclusive access. The interrupting thread must relinquish its control when finished, to allow the ControllerTree to resume auto-refreshing. 
 *
 *        
 * @author NeilS_000
 *
 */

public class CtmPoller implements Runnable
{
	public static final long MIN_PERIOD = 5000;
	
	long period = MIN_PERIOD;
	long lastScanTimestamp; 
	
	CtmControllers controllers;	// Controllers model
	CtmIPollee pollee;			// Controllers widget
	
	boolean immediateEffect;
	
	ArrayList<CtmElement> refreshNodes = new ArrayList<CtmElement>(); // The nodes to refresh after each scan (those in which structural model changes have been detected).
	ArrayList<CtmElement> autoSelect = new ArrayList<CtmElement>();
	
	Conch conch = new Conch();	// The conch is used to enforce single-threaded access to the Scapa API (the controller connection is not thread-safe) - No user actions can proceed until they 'get the conch'.
	
	// We keep these counts just for logging
	long scanCount;
	long requestCount;
	
	public CtmPoller(CtmControllers controllers, CtmIPollee pollee)
	{
		this.controllers = controllers;
		this.pollee = pollee;
	}
	
	private boolean running()
	{
		return pollee.isPollable();
	}
	
	public void setPeriod(long period, boolean reset)
	{
		this.period = period;
		
		if (reset)
			lastScanTimestamp = System.currentTimeMillis();
	}
	
	public void run()
	{
		LogStack logStack = new LogStack(this, null);
		long scanTime;
		long oldPeriod;
		
		TestEditorPlugin.debugger.log(logStack.methodDesc(), "Started");
		
		lastScanTimestamp = System.currentTimeMillis();

		while (running())
		{
			try
			{
				if (processConchRequest(logStack.methodDesc()))
				{
					lastScanTimestamp = immediateEffect ? 0 : System.currentTimeMillis();	// Setting lastScanTime to 0 means next scan will be immediate, setting it to current time means delaying next scan by 1 polling period
					immediateEffect = false;	//reset
				}
				else if (controllers.getAutoRefresh() && System.currentTimeMillis() - lastScanTimestamp >= period)
				{
					scanTime = scan(logStack);
					
					lastScanTimestamp = System.currentTimeMillis();
					
					oldPeriod = period;
					
					period = (scanTime * 3) > MIN_PERIOD ? (scanTime * 3) : MIN_PERIOD;
					
					if (period > MIN_PERIOD && period > oldPeriod)
						TestEditorPlugin.debugger.warning(logStack.methodDesc(), "Auto-refresh scan time is high and increasing. Scan period increased. Scan#" + scanCount + " took " + scanTime + " ms -> Next scan in " + period + " ms");
					else
						TestEditorPlugin.debugger.log(logStack.methodDesc(), "Scan#" + scanCount + " took " + scanTime + " ms -> Next scan in " + period + " ms");
				}
				else
					Thread.sleep(500);
			}
			catch (InterruptedException ie)
			{
				break;
			}
			catch (Throwable t)
			{
				TestEditorPlugin.debugger.warning(logStack.methodDesc(), "Unexpected " + t.getClass().getSimpleName(), t);
			}
		}
		
		TestEditorPlugin.debugger.log(logStack.methodDesc(), "Finished");
	}
	
	private long scan(LogStack logStack)
	{
		CtmController controller;
		CtmTestControllers testControllers;

		long startTS = System.currentTimeMillis();
		long controllersTS = startTS;
		long totalScanTime;

		scanCount++;
		
		logStack.startMethod("scan#" + scanCount);
		
		String methodDesc = logStack.methodDesc();

		refreshNodes.clear();
		autoSelect.clear();
		
		CtmElement visibleRoot = pollee.getVisibleRoot();

		if (visibleRoot == null)
		{
			ArrayList<CtmController> children = controllers.getControllers();
			
			for (int i=0; i<children.size() && running(); i++)
			{
				controller = children.get(i);
				testControllers = controller.getCtmTestControllers();
				
				try
				{
					TestEditorPlugin.DBG.debug(methodDesc, "Scanning " + controller.getPresentationName() + "...");
					controller.scan(refreshNodes, true, pollee, testControllers.createTreeModel(null), autoSelect);
					TestEditorPlugin.DBG.debug(methodDesc, "Scan " + controller.getPresentationName() + " complete");
				}
				catch (ScapaJapiException e)
				{
					TestEditorPlugin.DBG.error(methodDesc, "Scan " + controller.getPresentationName() + " failed", e);
				}
			}
		}
		else
		{
			controller = visibleRoot.getCtmController();
			testControllers = controller.getCtmTestControllers();
			
			try
			{
				TestEditorPlugin.DBG.debug(methodDesc, "Scanning " + visibleRoot.getPresentationName() + "...");
				visibleRoot.scan(visibleRoot.getScapaJapiController(), refreshNodes, true, pollee, testControllers.createTreeModel(visibleRoot), autoSelect);
				TestEditorPlugin.DBG.debug(methodDesc, "Scan " + visibleRoot.getPresentationName() + " complete");
			}
			catch (ScapaJapiException e)
			{
				TestEditorPlugin.DBG.error(methodDesc, "Scan " + visibleRoot.getPresentationName() + " failed", e);
			}
		}
		
		if (pollee instanceof ControllersTree)
		{
			List sel = ((ControllersTree)pollee).getSelectedObjects();
			
			if (sel.size() == 1)
			{
				Object obj = sel.get(0);
				
				if (obj instanceof CtmRun && !refreshNodes.contains(obj))
				{
					// If there is only one object selected and it is a CtmRun (i.e. if the RunWiget is currently visible), then we always refresh it,
					// even if no changes have been detected, and even if it's not running. The wall-time indicator on the RunWiget's time-scale may still need updated.
					refreshNodes.add((CtmRun)obj);
				}
			}
		}
		
		if (TestEditorPlugin.DBG.getLogLevel() >= Logger.DEBUG)
		{
			if (refreshNodes.size() > 0)
			{
				for (int i=0; i<refreshNodes.size(); i++)
				{
					CtmElement node = refreshNodes.get(i);
					if (node instanceof CtmController)
						TestEditorPlugin.DBG.log(methodDesc, "Change detected in - " + node.getCtmController().getPresentationName());
					else
						TestEditorPlugin.DBG.log(methodDesc, "Change detected in - " + node.getCtmController().getPresentationName() + "\\\\" + node.getControllerWorkspaceRelativePath());
				}
			}
			else
				TestEditorPlugin.DBG.log(methodDesc, "No changes detected");
		}
		
		controllersTS = System.currentTimeMillis();
		TestEditorPlugin.debugger.verbose(methodDesc, "ScanControllers - Time: " + (controllersTS - startTS) + " ms");
		
		if (refreshNodes.size() > 0)
			if (pollee != null && pollee.isPollable())
			{
				TestEditorPlugin.debugger.debug(methodDesc, "GUI refresh required on " + refreshNodes.size() + " element" + (refreshNodes.size() == 1 ?"":"s") + " - Launching " + ScannerRefresher.class.getSimpleName());

				pollee.getDisplay().syncExec(new ScannerRefresher(logStack));
				
				TestEditorPlugin.debugger.verbose(methodDesc, "RefreshGUI - Time: " + (System.currentTimeMillis() - controllersTS) + " ms");
			}
		
		totalScanTime = System.currentTimeMillis() - startTS;
				
		TestEditorPlugin.debugger.log(methodDesc, "Total - Time: " + totalScanTime + " ms");
		
		logStack.finishMethod();
		
		return totalScanTime;
	}

	private class ScannerRefresher implements Runnable
	{
		LogStack logStack;
		
		public ScannerRefresher(LogStack logStack)
		{
			this.logStack = logStack;
		}
		
		public void run()
		{
			if (running())
				pollee.refreshElements(logStack, refreshNodes, autoSelect);
		}
	}
	
	public void requestConch(String methodDesc) throws CtmException, InterruptedException
	{
		// We don't request the conch with the main UI thread...
		
		ConchRequestor requestor = new ConchRequestor(methodDesc, true, false);
			
		Thread t = new Thread(null, requestor, requestor.getClass().getSimpleName());
		
		long start = System.currentTimeMillis();
		
		t.start();
		
		while (t.isAlive() && System.currentTimeMillis() - start < 10000)
			Thread.sleep(123);
		
		if (t.isAlive())
		{
			t.interrupt();
			throw new CtmException("Failed to interrupt main UI polling thread - Request timed-out after " + (System.currentTimeMillis() - start) + " ms");
		}
		else
		{
			Exception e = requestor.exception;
			
			if (e != null)
			{
				if (e instanceof CtmException)
					throw (CtmException)e;
				else if (e instanceof InterruptedException)
					throw (InterruptedException)e;
				else
					throw new CtmException(e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
			}
		}
	}
	
	public void relinquishConch(String methodDesc, boolean immediateEffect)
	{
		// We don't relinquish the conch with the main UI thread...
		
		ConchRequestor relinquishor = new ConchRequestor(methodDesc, false, immediateEffect);
		
		Thread t = new Thread(null, relinquishor, relinquishor.getClass().getSimpleName());
		
		long start = System.currentTimeMillis();
		
		t.start();
		
		try
		{
			while (t.isAlive() && System.currentTimeMillis() - start < 1234)
				Thread.sleep(23);
		}
		catch (InterruptedException e){}
		
		if (t.isAlive())
			t.interrupt();
	}	
	
	private boolean processConchRequest(String methodDesc) throws InterruptedException
	{
		methodDesc += ".processConchRequest";
		boolean requestDetected = false;
		
		if (TestEditorPlugin.debugger.getLogLevel() > Logger.DEBUG)
			TestEditorPlugin.debugger.debug(methodDesc, "Entering synch-lock...");
		
		synchronized(conch)
		{
			if (conch.status == Conch.REQUESTED)
			{
				TestEditorPlugin.debugger.debug(methodDesc, "Request detected - Relinquishing conch to Request#" + requestCount + " and awaiting its return...");
				
				conch.status = Conch.ACKNOWLEDGED;
				conch.notify();
				
				long startTime = System.currentTimeMillis();

				while (conch.status == Conch.ACKNOWLEDGED)
					conch.wait(1000);
				
				requestDetected = true;
				
				if (conch.status == Conch.RELINQUISHED)
					TestEditorPlugin.debugger.debug(methodDesc, "Received conch back from Request#" + requestCount + " after " + (System.currentTimeMillis() - startTime) + " ms");
				else
					TestEditorPlugin.debugger.warning(methodDesc, "Invalid conch request state after " + (System.currentTimeMillis() - startTime) + " ms - waiting for Request#" + requestCount + " to set state to RELINQUISHED but state is actually REQUESTED");
			}
			
			if (TestEditorPlugin.debugger.getLogLevel() > Logger.DEBUG)
				TestEditorPlugin.debugger.debug(methodDesc, "Leaving synch-lock");
		}
		
		return requestDetected;
	}

	private class Conch
	{
		//
		// This is the object we synchronize on, and whose status tracks the progress of the current (there can be only one) interrupt request
		//
		static final short RELINQUISHED = 0;
		static final short REQUESTED = 1;
		static final short ACKNOWLEDGED = 2;
		
		short status = RELINQUISHED;
	}
	
	private class ConchRequestor implements Runnable
	{
		//
		// We don't want to request or relinquish the conch with the UI thread - there'd be a risk of deadlock because if the UI thread enters one of our synchronized sections
		// while its also scanning/refreshing the tree, then the UI thread might well deadlock and our main polling thread will wait forever for the ScannerRefresher to complete.
		//
		// Solution - the public methods (requestConch and relinquishConch) create, launch, and join a normal thread which invokes the private synchronized methods, the calling
		// thread is still effectively blocked until the private method returns, but if that thread is the special UI thread, it will not deadlock with our ScannerRefresher.
		//
		// Although...still think we're maybe missing something in our understanding here???
		//
		
		String methodDesc;
		boolean request;
		boolean immediate;
		Exception exception;

		public ConchRequestor(String methodDesc, boolean request, boolean immediate)
		{
			this.methodDesc = methodDesc;
			this.request = request;
			this.immediate = immediate;
		}
		
		public void run()
		{
			try
			{
				if (request)
					request(methodDesc);
				else
					relinquish(methodDesc, immediate);
			}
			catch (Exception e)
			{
				exception = e;
			}
		}
	}

	private void request(String methodDesc) throws CtmException, InterruptedException
	{
		methodDesc += "." + getClass().getSimpleName() + ".request#" + ++requestCount;
		
		String requestorName = "Request#" + requestCount;
		
		if (TestEditorPlugin.debugger.getLogLevel() > Logger.DEBUG)
			TestEditorPlugin.debugger.debug(methodDesc, requestorName + " entering synch-lock...");
		
		synchronized(conch)
		{
			if (conch.status == Conch.RELINQUISHED)
			{// Valid
				int i=0;
				long startTime = System.currentTimeMillis();
				
				TestEditorPlugin.debugger.debug(methodDesc, requestorName + " requesting conch from Poller...");

				conch.status = Conch.REQUESTED;
				
				while (conch.status == Conch.REQUESTED && i++ < 6)
					conch.wait(1000);

				if (conch.status == Conch.ACKNOWLEDGED)
				{// All good
					TestEditorPlugin.debugger.debug(methodDesc, requestorName + " received conch from Poller after " + (System.currentTimeMillis() - startTime) + " ms");
				}
				else
				{// Timed-out
					conch.status = Conch.RELINQUISHED;
					
					long t = System.currentTimeMillis() - startTime;
					TestEditorPlugin.debugger.warning(methodDesc, requestorName + " failed to receive conch from Poller after " + t + " ms");
					throw new CtmException("Unable to interrupt main UI polling thread - Request timed-out after " + t + " ms");
				}
			}
			else
			{// Invalid
				TestEditorPlugin.debugger.warning(methodDesc, requestorName + " cannot get conch - it is already " + (conch.status == Conch.REQUESTED ? "requested" : "in use"));
				throw new CtmException("Unable to interrupt main UI polling thread - Another interrupt request is already " + (conch.status == Conch.REQUESTED ? "queued" : "running"));
			}
			
			if (TestEditorPlugin.debugger.getLogLevel() > Logger.DEBUG)
				TestEditorPlugin.debugger.debug(methodDesc, requestorName + " leaving synch-lock");
		}
	}

	private void relinquish(String methodDesc, boolean immediate)
	{
		methodDesc += "." + getClass().getSimpleName() + ".relinquish#" + requestCount;
		String requestorName = "Request#" + requestCount;
		
		if (TestEditorPlugin.debugger.getLogLevel() > Logger.DEBUG)
			TestEditorPlugin.debugger.debug(methodDesc, requestorName + " entering synch-lock...");
		
		synchronized(conch)
		{
			if (conch.status == Conch.ACKNOWLEDGED)
			{// Valid
				TestEditorPlugin.debugger.debug(methodDesc, requestorName + " relinquishing conch");
				this.immediateEffect = immediate;
				conch.status = Conch.RELINQUISHED;
				conch.notify();
			}
			else
			{// Invalid
				TestEditorPlugin.debugger.warning(methodDesc, requestorName + " cannot relinquish conch - it is " + (conch.status == Conch.REQUESTED ? "not yet acknowledged" : " already relinquished"));
			}
		
			if (TestEditorPlugin.debugger.getLogLevel() > Logger.DEBUG)
				TestEditorPlugin.debugger.debug(methodDesc, requestorName + " leaving synch-lock");
		}
	}
}
