package com.scapatech.testeditor.widgets.controllers.mediation;

import java.util.ArrayList;

import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiControllerTask;
import com.scapatech.japi.ScapaJapiControllerTaskMediation;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmComponent;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;

/**
 * Encapsulates the client/ui end of a task mediation session, including configuration and execution.
 * 
 * Essentially this is a complex unit of data (and behaviour) that can be referenced, manipulated and passed-around by various gui widgets.
 * 
 * @author NeilS_000
 *
 */
public class ComponentMediation implements Runnable
{
	CtmComponent component;
	
	String mediatorId;
	String mediatorName;
	String mediatorDesc;
	boolean isCollator;
	boolean isStoppable;
	boolean isTimeable;
	
	ScapaJapiControllerTask controllerTask;	// Task editing session

	ScapaJapiControllerTaskMediation controllerTaskMediation;	// Task mediation session
	
	IMediationHarness harness;	// Optional UI harness will be notified of significant events in the progress of the mediation, as well as updated with latest progress messages. 
	
	ArrayList<MediationTimer> timers = new ArrayList<MediationTimer>();
	
	public ComponentMediation(CtmComponent component, String mediatorId, String mediatorName, String mediatorDesc) throws ScapaJapiException, DocumentHelperException, TEMInvalidTestException
	{
		this.component = component;
		this.mediatorId = mediatorId;
		this.mediatorName = mediatorName;
		this.mediatorDesc = mediatorDesc;
		
		ScapaJapiController controller = component.getScapaJapiController();
		
		String connector = component.getTestComponent(controller).getApplicationName();
		
		isCollator = controller.getMediatorIsCollator(connector, mediatorId);
		isStoppable = controller.getMediatorIsStoppable(connector, mediatorId);
		isTimeable = controller.getMediatorIsTimeable(connector, mediatorId);

		if (isCollator)
		{
			// Create the Task editing session (seeding it with the connector name from the Component, which will create an empty task)
			controllerTask = controller.createEmptyTask(connector);
		}
		else
		{
			// Create the Task editing session (seeding it with the behaviour from the Component)
			controllerTask = controller.createTask(new DocumentHelper().convertDocumentToStringNoDTD(component.getTestComponent(controller).getDomElement().getOwnerDocument()));
		}
		
		//String connector = controllerTask.getConnector();
		
	}
	
	public void finalise() throws ScapaJapiException
	{
		// Destroy the Task editing session
		if (controllerTask != null)
			controllerTask.destroy();
	}
	
	/*
	 * Optional harness registration
	 */
	public void harness(IMediationHarness harness)
	{
		this.harness = harness;
	}
	
	public void startMediation()
	{
		if (harness != null)
			harness.mediationStarted(isStoppable());
		
		new Thread(null, this, getClass().getSimpleName() + "(" + getId() + ")").start();
	}
	
	public void run()
	{
		boolean ok = false;
		
		try
		{
			int msgCount = 0;
			
			display("Starting '" + getName() + "'...\n\n");
			
			// Create/start the Task mediation session
			controllerTaskMediation = controllerTask.startMediation(getId());
			
			// Monitor the running Task mediation session
			do
			{
				try{Thread.sleep(500);}catch(InterruptedException ignore){}
				msgCount = displayProgress(msgCount); // Display the latest progress messages every 500ms
			}
			while(!controllerTaskMediation.isCompleted());
			msgCount = displayProgress(msgCount);	// Display any last progress messages, after the mediation has stopped.
			
			if ((ok = controllerTaskMediation.isSuccess()))
			{
				if ((ok = controllerTaskMediation.isEffective()))
					display("\n'" + getName() + "' completed - Press OK to update Component");
				else
					display("\n'" + getName() + "' completed - No changes made");
			}
			else
				display("\n'" + getName() + "' failed");
		}
		catch (ScapaJapiException e)
		{
			display("\n'" + getName() + "' failed - " + e.getMessage());
		}
		
		// Destroy the Task mediation session
		try{if (controllerTaskMediation != null)controllerTaskMediation.destroy();controllerTaskMediation = null;}catch(ScapaJapiException ignore){}
		
		if (harness != null)
			harness.mediationCompleted(ok);
	}
	
	int displayProgress(int progressMsgCountHandled) throws ScapaJapiException
	{
		int progressMsgCount = controllerTaskMediation.getStatusMessageCount();
		
		if (progressMsgCount > progressMsgCountHandled)
			display(controllerTaskMediation.getStatusMessages(progressMsgCountHandled, progressMsgCount - progressMsgCountHandled));
		
		return progressMsgCount;
	}
	
	void display(String msg)
	{
		if (harness != null)
			harness.display(msg);
		else
			System.out.print(msg);
	}
		
	public void startTimer(String timerName) throws ScapaJapiException
	{
		if (controllerTaskMediation != null)
		{
			MediationTimer timer = findTimer(timerName);
			
			if (timer == null)
			{
				controllerTaskMediation.startTimer(timerName);
				timers.add(new MediationTimer(timerName));
			}
			else
				throw new ScapaJapiException(SCProtocol.USEAGE_ERR, "Timer '" + timerName + "' already exists.");
		}
	}
	
	public void stopTimer(String timerName) throws ScapaJapiException
	{
		if (controllerTaskMediation != null)
		{
			MediationTimer timer = findTimer(timerName);
			
			if (timer != null)
			{
				controllerTaskMediation.stopTimer(timerName);
				
				timer.stop();
			}
			else
				throw new ScapaJapiException(SCProtocol.USEAGE_ERR, "Timer '" + timerName + "' not found.");
		}
	}
	
	public MediationTimer findTimer(String name)
	{
		for (int i=0; i<timers.size(); i++)
			if (timers.get(i).getName().equals(name))
				return timers.get(i);
		return null;
	}
	
	void stopAllTimers()
	{
		MediationTimer timer;
		for (int i=timers.size()-1; i>=0; i--)	// We stop the timers in reverse creation order because we generally prefer nesting to interleaving.
			if ((timer = timers.get(i)).isRunning())
			{
				try
				{
					controllerTaskMediation.stopTimer(timer.getName());
				}
				catch (ScapaJapiException ignore){}
				
				timer.stop();
			}
	}
	
	public void stopMediation() throws ScapaJapiException
	{
		if (controllerTaskMediation != null)
		{
			stopAllTimers();
			
			if (harness != null)
				harness.mediationStopped();
			
			controllerTaskMediation.stop();
		}
	}
	
	public void abortMediation() throws ScapaJapiException
	{
		if (controllerTaskMediation != null)
		{
			stopAllTimers();
			
			if (harness != null)
				harness.mediationAborted();
			
			controllerTaskMediation.abort();
		}
	}

	public void updateComponent() throws ScapaJapiException, DocumentHelperException, TEMInvalidTestException
	{
		TEMTestComponent editableComponent = component.getTestComponent(component.getScapaJapiController());
		
		editableComponent.setDomElement(new DocumentHelper().fetchScapaDocFromXMLContainer(controllerTask.getBehaviour(), false).getDocumentElement());
		
		component.markModified();
		
		component.markDirty();
	}
	
	public CtmComponent getComponent(){return component;}
	
	public String getId(){return mediatorId;}
	
	public String getName(){return mediatorName;}
	
	public String getDescription(){return mediatorDesc;}
	
	public boolean isCollator(){return isCollator;}
	
	public boolean isStoppable(){return isStoppable;}
	
	public boolean isTimeable(){return isTimeable;}
	
	public ScapaJapiControllerTask getControllerTask(){return controllerTask;}
	
	public MediationTimer [] getTimers()
	{
		return timers.toArray(new MediationTimer[timers.size()]);
	}
}
