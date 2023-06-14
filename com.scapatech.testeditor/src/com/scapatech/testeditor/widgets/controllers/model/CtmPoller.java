package com.scapatech.testeditor.widgets.controllers.model;

import java.util.ArrayList;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.utils.logger.LogStack;
import com.scapatech.utils.logger.Logger;

/**
 * The Poller does 2 main things...
 * 
 *     1. It runs. It polls. It is essentially a thread that runs continuously for the lifespan of the pollee (the ControllersTree), scanning its UI model; the CtmControllers (by synching it with its corresponding
 *        back-end data) and then refreshing the ControllersTree widget as necessary. It is the mechanism by which the ControllersTree automatically updates itself.
 *     
 *     2. It delegates. Its polling activity can be interrupted on request (essentially whenever the Console user invokes an action of some kind). The interrupting thread (user action) can then safely
 *        access the Scapa API as well as the Console UI, guaranteed safe/exclusive access. The interrupting thread must relinquish its control when finished, to allow the ControllerTree to resume auto-updating. 
 *
 *        
 * @author NeilS_000
 *
 */

public class CtmPoller implements Runnable
{
	static final long POLLING_PERIOD = 5000;
	
	CtmControllers controllers;	// Controllers model
	CtmIPollee pollee;			// Controllers widget
	
	boolean immediateEffect;
	
	ArrayList<CtmElement> refreshNodes = new ArrayList<CtmElement>(); // The nodes to refresh after each scan (those in which structural model changes have been detected).
	ArrayList<CtmElement> autoSelect = new ArrayList<CtmElement>();
	
	ScannerRefresher scannerRefresher = new ScannerRefresher();	// This is the Runnable we run with the main UI thread that scans/updates the model and refreshes the tree
	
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
	
	public void run()
	{
		String methodDesc = getClass().getSimpleName() + ".run";
		
		TestEditorPlugin.DBG.debug(methodDesc, "Started");		
		
		try{Thread.sleep(321);}catch(Exception e){}
		doScan(methodDesc);
		long lastScanTime = System.currentTimeMillis();
		
		while (running())
		{
			try
			{
				if (processConchRequest(methodDesc))
				{
					lastScanTime = immediateEffect ? 0 : System.currentTimeMillis();	// Setting lastScanTime to 0 means next scan will be immediate, setting it to current time means delaying next scan by 1 polling period
					immediateEffect = false;	//reset
				}
				else if (System.currentTimeMillis() - lastScanTime >= POLLING_PERIOD && controllers.getAutoRefresh())
				{
					doScan(methodDesc);
					lastScanTime = System.currentTimeMillis();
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
				TestEditorPlugin.debugger.error(methodDesc, "Unexpected " + t.getClass().getSimpleName(), t);
			}
		}
		
		TestEditorPlugin.debugger.debug(methodDesc, "Completed");
	}
	
	private void doScan(String methodDesc)
	{
		scanCount++;
		
		TestEditorPlugin.debugger.debug(methodDesc, "Starting Scan #" + scanCount + "...");
		
		scan(methodDesc);
		
		if (refreshNodes.size() > 0)
		{
			TestEditorPlugin.debugger.debug(methodDesc, "Scan #" + scanCount + " - Refreshing " + refreshNodes.size() + " nodes...");
			
			if (pollee != null && pollee.isPollable())
				pollee.getDisplay().asyncExec(scannerRefresher);
		}
		
		TestEditorPlugin.debugger.debug(methodDesc, "Completed Scan #" + scanCount + " - Refreshed " + refreshNodes.size() + " nodes.");
	}
	
	private class ScannerRefresher implements Runnable
	{
		public void run()
		{
			if (running())
			{
				LogStack logStack = new LogStack(this, "run()");
				long start = System.currentTimeMillis();
				
				pollee.refreshElements(logStack, refreshNodes, autoSelect);
				
				TestEditorPlugin.debugger.debug(logStack.methodDesc(), "Refreshed UI in " + (System.currentTimeMillis() - start) + " ms");
			}
		}
	}
	
	private void scan(String methodDesc)
	{
		methodDesc += ".scan#" + scanCount;
		
		refreshNodes.clear();
		autoSelect.clear();
		
		long start = System.currentTimeMillis();
		
		CtmElement visibleRoot = pollee.getVisibleRoot();

		if (visibleRoot == null)
		{
			ArrayList<CtmController> children = controllers.getControllers();
			
			for (int i=0; i<children.size() && running(); i++)
			{
				CtmController child = children.get(i);
				
				try
				{
					TestEditorPlugin.DBG.debug(methodDesc, "Scanning " + child.getPresentationName() + "...");
					child.scan(refreshNodes, true, pollee, controllers.getCtmTestControllers().createTreeModel(null), autoSelect);
					TestEditorPlugin.DBG.debug(methodDesc, "Scan " + child.getPresentationName() + " complete");
				}
				catch (ScapaJapiException e)
				{
					TestEditorPlugin.DBG.error(methodDesc, "Scan " + child.getPresentationName() + " failed", e);
				}
			}
		}
		else
		{
			try
			{
				TestEditorPlugin.DBG.debug(methodDesc, "Scanning " + visibleRoot.getPresentationName() + "...");
				visibleRoot.scan(visibleRoot.getScapaJapiController(), refreshNodes, true, pollee, controllers.getCtmTestControllers().createTreeModel(visibleRoot), autoSelect);
				TestEditorPlugin.DBG.debug(methodDesc, "Scan " + visibleRoot.getPresentationName() + " complete");
			}
			catch (ScapaJapiException e)
			{
				TestEditorPlugin.DBG.error(methodDesc, "Scan " + visibleRoot.getPresentationName() + " failed", e);
			}
		}
		
		TestEditorPlugin.DBG.debug(methodDesc, "Scanned model in " + (System.currentTimeMillis() - start) + " ms");
		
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
