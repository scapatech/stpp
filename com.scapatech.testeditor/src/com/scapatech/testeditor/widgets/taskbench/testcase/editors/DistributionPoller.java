package com.scapatech.testeditor.widgets.taskbench.testcase.editors;

import java.io.IOException;

import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Display;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.scapatech.controller.SCController;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.testeditmodel.testcase.distribution.TEMDistribution;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHost;
import com.scapatech.engine.connector.EngineConnector;
import com.scapatech.engine.connector.EngineException;
import com.scapatech.engine.connector.ListenerException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.scapa3.model.Controller;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;

public class DistributionPoller implements Runnable
{
	final long SLEEP = 10000;
	
	Control control;
	TEMDistribution distribution;
	DistributionPollee pollee;
	boolean includeClient;
	TEMHost onlyHost;
	
	Controller controller;
	
	boolean reconfigured;
	
	VisibilityChecker visibilityChecker = new VisibilityChecker();
	
	Thread pollingThread;
	
	public DistributionPoller(Control control)
	{
		this.control = control;

		startPolling();
	}
	
	private void startPolling()
	{
		pollingThread = new Thread(this);
		pollingThread.start();
	}
	
	public void configure(TEMDistribution distribution, DistributionPollee pollee, boolean includeClient, TEMHost onlyHost)
	{
		if (distributionChanged(this.distribution, distribution))
		{
			this.distribution = distribution;
			
			reconfigureController();
		}
		
		this.pollee = pollee;
		this.includeClient = includeClient;
		this.onlyHost = onlyHost;
	}
	
	public void reconfigureController()
	{
		if (controller != null)
			controller.cleanup();
		
		if (distribution != null)
		{
			distribution.getHosts().resetAllHosts(false, false, null);
			
			if (controller == null)
			{
				controller = new Controller(distribution.getScapaController().getController(), distribution.getScapaController().getControllerPort());
			}
			else
			{
				controller.setHost(distribution.getScapaController().getController());
				controller.setPort(distribution.getScapaController().getControllerPort());
			}
		}
		
		setReconfigured();
	}
	
	public void setReconfigured()
	{
		//reconfigured = true;
		usurp();
	}
	
	public void usurp()
	{
		startPolling();
	}
	
	public void run()
	{
		try
		{
			long t;
			boolean connected = false;
			boolean refreshUI = true;	// Forces UI refresh on first iteration
			
			if (distribution != null)
				distribution.getHosts().resetAllHosts(false, false, null);
	
			while (running())	// Should continue running as long as the ScapaMacroSection exists
			{
				t = System.currentTimeMillis();
				
				if (polling())	// Only actually polls the Distribution when an appropriate DistributionPollee (editor) is associated and visible
				{
					String lastMessage = distribution.getScapaController().connectionErrorMsg;
					boolean lastTested = distribution.getScapaController().tested;
					boolean instanceHostLastConnected = distribution.getHosts().getInstanceHost().connected;
					
					try
					{
						connected = controller.ping();
					}
					catch (Exception e)
					{
						controller.cleanup();
					}
					
					if (!connected && polling())
					{
						controller.setHost(distribution.getScapaController().getController());
						controller.setPort(distribution.getScapaController().getControllerPort());
						connected = controller.connect();
						
						if (connected)
							distribution.getHosts().resetAllHosts(false, false, null);
						else
							distribution.getHosts().resetAllHosts(true, false, "Unable to connect to Scapa Controller");
					}
					
					distribution.getScapaController().tested = true;
					
					if (!refreshUI)
						refreshUI = distribution.getScapaController().tested != lastTested;
					
					if (!refreshUI)
						refreshUI = messageChanged(controller.connectionErrorMessage, lastMessage);
					
					if (includeClient && connected && polling())
					{
						try
						{
							boolean distributionUpdated = validateDistribution(controller);
							
							if (onlyHost != null && onlyHost == distribution.getHosts().getInstanceHost() && instanceHostLastConnected != distribution.getHosts().getInstanceHost().connected)
							{
								distribution.getHosts().resetAllMachineHosts(false, false, null);
								refreshUI = true;
							}
							
							if (!refreshUI)
								refreshUI = distributionUpdated;
						}
						catch (Exception e)
						{
							distribution.getHosts().resetAllHosts(true, false, "Unexpected exception performing Scapa Client validation - " + e.getClass().getName() + " (" + e.getMessage() + ")");
							e.printStackTrace();
						}
					}
						
					distribution.getScapaController().connectionErrorMsg = controller.connectionErrorMessage;
					
					if (refreshUI && polling())
						Display.getDefault().syncExec(new UIRefresher());	// Make sure UI refresh is performed by main (UI) thread.
				}
				else
					controller.cleanup();
				
				t = System.currentTimeMillis() - t;
				if (t < SLEEP && running())
					try{Thread.sleep(SLEEP - t);}catch (Exception e){}
					
				connected = false;
				refreshUI = false;
				reconfigured = false;
			}
		}
		catch (Throwable t)
		{
			controller.cleanup();
			if (running())
				startPolling();	// Restart this poller if it fails unexpectedly
		}
		
		controller.cleanup();
	}
	
	private boolean running()
	{
		try
		{
			return	control != null 
					&& !control.isDisposed()
					&& Thread.currentThread() == pollingThread;
		}
		catch (Exception e)
		{
			return false;
		}
	}
	
	private boolean polling()
	{
		try
		{
			if (running() && !reconfigured && distribution != null && pollee != null && !pollee.isDisposed())
			{
				Display.getDefault().syncExec(visibilityChecker);
				
				return visibilityChecker.visible;
			}
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		return false;
	}
	
	class UIRefresher implements Runnable
	{
		public void run()
		{
			try
			{
				if (pollee != null && !pollee.isDisposed())
					pollee.refreshUI();
			}
			catch (Throwable t){}
		}
	}
	class VisibilityChecker implements Runnable
	{
		public boolean visible;
		
		public void run()
		{
			visible = false;
			
			try
			{
				visible = pollee.isVisible();
			}
			catch (Exception e){}
		}
	}

	boolean messageChanged(String m1, String m2)
	{
		if (m1 == null && m2 == null)
			return false;
		else if (m1 == null && m2 != null)
			return true;
		else if (m1 != null && m2 == null)
			return true;
		else
			return !m1.equals(m2);
	}
	
	boolean distributionChanged(TEMDistribution d1, TEMDistribution d2)
	{
		if (d1 == null && d2 == null)
			return false;
		else if (d1 == null && d2 != null)
			return true;
		else if (d1 != null && d2 == null)
			return true;
		else
			return !d1.equals(d2);
	}

	public boolean validateDistribution(Controller controller) throws ListenerException, EngineException, IOException, DocumentHelperException
    {
        DocumentHelper helper = new DocumentHelper();
        Document doc = helper.blankDocument("validate_distribution");
    
        Element d = distribution.getHosts().getValidationDomElement(doc, onlyHost);
        doc.getDocumentElement().appendChild(d);
        
        String distributionString = helper.convertDocumentToStringNoDTD(doc);

    	controller.out().writeShort(SCProtocol.SC__VALIDATE_ENGINE_DISTRIBUTION);
		
		try
		{
			SCController.sendString(controller.out(), distributionString);
			
			String result = SCController.receiveSuccessString(controller.in(), "Validate Distribution");
			
			Document resultDoc = new DocumentHelper().fetchDocumentFromXMLContainer(result, false);
			
			return distribution.getHosts().setValidationDomElement(resultDoc.getDocumentElement(), onlyHost);
		}
		catch (Exception e)
		{
			throw new EngineException(e.getMessage());
		}
    }
    
    public static String getMessage(int code)
    {
    	switch(code)
    	{
	    	case EngineConnector.VALIDATION_FAILED:
	    		return TestEditorPlugin.getString("VALIDATION_FAILED");
	    	case EngineConnector.VALIDATION_SENDPING_FAILED:
	    		return TestEditorPlugin.getString("VALIDATION_SENDPING_FAILED");
	    	case EngineConnector.VALIDATION_RECVPING_FAILED:
	    		return TestEditorPlugin.getString("VALIDATION_RECVPING_FAILED");
	    	case EngineConnector.VALIDATION_PING_FAILED:
	    		return TestEditorPlugin.getString("VALIDATION_PING_FAILED");
	    	case EngineConnector.VALIDATION_CONNECTION_FAILED_MYSTERIOUSLY:
	    		return TestEditorPlugin.getString("VALIDATION_CONNECTION_FAILED_MYSTERIOUSLY");
	    	case EngineConnector.VALIDATION_TIMED_OUT:
	    		return TestEditorPlugin.getString("VALIDATION_TIMED_OUT");
	    	default:
	    		return TestEditorPlugin.getString("VALIDATION_UNKNOWN_FAILURE");
    	}
    }
}
