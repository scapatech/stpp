package com.scapatech.controller;

import java.util.ArrayList;

import org.w3c.dom.Document;

import com.scapatech.controller.mediator.Displayer;
import com.scapatech.controller.mediator.DomCentral;
import com.scapatech.controller.mediator.IMediator;
import com.scapatech.controller.mediator.MediatorAbandonException;
import com.scapatech.controller.mediator.MediatorDomException;
import com.scapatech.controller.mediator.collator.InterceptException;
import com.scapatech.controller.mediator.collator.InterceptorMediator;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.utils.application.SubInvoker;
import com.scapatech.utils.document.DocumentHelperException;

public class SCTaskMediation extends Displayer implements Runnable
{
	SCTaskEditor editor;	// Parent task editor
	
	String mediatorId;
	String mediatorName;
	
	IMediator mediator;		// We use a special sub-class of InterceptorMediator that will notify us when capture really has started.
	
	Exception mediationFailedException;
	
	DomCentral domCentral;
	
	boolean isCollator;
	
	ArrayList<String> statusMessages = new ArrayList<String>();
	
	boolean running;
	boolean complete;
	boolean succeeded;
	boolean effective;
	
	public SCTaskMediation(SCTaskEditor taskEditor, String mediatorId) throws SCException
	{
		this.editor = taskEditor;
		this.mediatorId = mediatorId;
		 
		try
		{
			SubInvoker subInvoker = editor.getSubInvoker(mediatorId);
			
			mediatorName = subInvoker.getName();
			
			isCollator = !subInvoker.isMediator();
			
			mediator = isCollator ? new MyInterceptorMediator() : (IMediator)Class.forName(subInvoker.getInvokeClass()).newInstance();
			
			domCentral = new DomCentral(null);
			
			TEMTestComponent testComponent = taskEditor.getTask();

			if (isCollator)
			{
				// Empty the TestComponent
				testComponent.getDeclare().clear();
				testComponent.getExecute().clear();
				
				domCentral.setChanged(true);	// TODO fix this...we always mark captures as having modified the task - this is really to workaround a known bug/non-conformance where domCentral's changed variable is not updated (is this a bug in the individual implementations, or is it in the interceptor framework???).
			}
			
			domCentral.setUsecase(testComponent.getDomElement().getOwnerDocument(), testComponent.getApplicationName());
			domCentral.setTestCaseName(testComponent.getTest().getName());
			domCentral.setTestComponentName(testComponent.getName());
			
			mediator.setDomCentral(domCentral);
			if (isCollator)
			{
				mediator.setParameters(new String[]{taskEditor.getSubInvoker(mediatorId).getInvokeClass()});
				((InterceptorMediator)mediator).setCollatorParameters(taskEditor.getParameters(mediatorId));
			}
			else
				mediator.setParameters(taskEditor.getParameters(mediatorId));
				
			mediator.setDisplayer(this);
			
			// Start the thread that runs the Mediator
			new Thread(null, this, getClass().getSimpleName() + "(" + mediatorId + ")").start();
			
			if (isCollator)
				startWaitingForInterceptStarted();	// Wait for capture to really start, i.e. when the InterceptorMediator calls interceptStarted()

			if (mediationFailedException != null)
				throw new SCException(SCProtocol.INTERNAL_ERR, "Failed to start " + InterceptorMediator.class.getSimpleName(), mediationFailedException);
		}
		catch (Throwable t)
		{
			throw t instanceof SCException ? (SCException)t : new SCException(SCProtocol.USEAGE_ERR, "Failed to start Mediator '" + mediatorId + "'", t);
		}
	}
	
	public void run()
	{
		running = true;
		complete = false;
		succeeded = false;
		effective = false;
		
		try
		{
			mediator.execute();
			
			domCentral.addDomManipulator(editor);
			
			domCentral.requestLock(editor);
			
			Document doc = domCentral.getUsecase(editor);
			
			if (doc != null)
			{
				if ((effective = domCentral.hasChanged()))
					editor.task.setDomElement(doc.getDocumentElement());
				
				succeeded = true;
			}
			else if (domCentral.hasChanged())	// domCentral.hasChanged() does not seem to be completely reliable ??
				setError("'" + mediatorName + "' failed - Internal error: Usecase is null");
				
			//String logTaskDir = displayer.getLogTaskDir();
			//Post processing save
			//if (logTaskDir != null && logTaskDir.trim().length() > 0 && new File(logTaskDir).exists())
			//	(new DocumentHelper()).storeDocument(element.getOwnerDocument(), logTaskDir + taskFileName + domCentral.getTestComponentName() + ".task");
			
			domCentral.releaseLockWithoutUpdate(editor);
			
			domCentral.removeDomManipulator(editor);
		}
		catch (MediatorDomException e)
		{
			mediationFailedException = e;
			
			setError("'" + mediatorName + "' failed - " + e.getClass().getSimpleName() + "(" + e.getMessage()  + ")");
			
			if (isCollator)
				stopWaitingForInterceptStarted();
		}
		catch (MediatorAbandonException e)
		{
			String msg = e.getMessage();
			
			setStatus("'" + mediatorName + "' aborted" + (msg != null && !msg.equals("") ? (" (" + msg + ")") : ""));
		}
		catch (DocumentHelperException e)
		{
			setError("'" + mediatorName + "' failed - " + e.getClass().getSimpleName() + "(" + e.getMessage()  + ")");
		}
		catch (TEMInvalidTestException e)
		{
			setError("'" + mediatorName + "' failed - " + e.getClass().getSimpleName() + "(" + e.getMessage()  + ")");
		}
		
		running = false;
		complete = true;
	}
	
	public void setError(String msg)
    {
    	statusMessages.add(msg);
    }
    
    public void setStatus(String msg)
    {
    	statusMessages.add(msg);
	}
    
    public void setWarning(String msg)
    {
    	statusMessages.add(msg);
    }
    
    public void abort()
    {
    	running = false;
    	mediator.abandon();
    }
	
	public void stop() throws SCException
	{
		if (mediator instanceof MyInterceptorMediator)
		{
			running = false;
			
			try
			{
				((MyInterceptorMediator)mediator).stopMediation();
			}
			catch (InterceptException e)
			{
				throw new SCException(SCProtocol.INTERNAL_ERR, "Stop mediation failed", e);
			}
		}
		else
			throw new SCException(SCProtocol.USEAGE_ERR, "Stop-Mediation not supported for '" + mediatorName + "'");
	}
	
	public boolean isComplete()
	{
		return complete;
	}
	
	public boolean isRunning()
	{
		return running;
	}
	
	public boolean succeeded() throws SCException
	{
		if (isComplete())
			return succeeded;
		else
			throw new SCException(SCProtocol.USEAGE_ERR, "Cannot determine success until mediation has completed");
	}
	
	public boolean effective() throws SCException
	{
		if (isComplete())
			return effective;
		else
			throw new SCException(SCProtocol.USEAGE_ERR, "Cannot determine effectiveness until mediation has completed");
	}

	public int getStatusMessageCount()
	{
		return statusMessages.size();
	}
	
	public String getStatusMessages(int startIndex, int count) throws SCException
	{
		StringBuffer buffer = new StringBuffer();
		
		try
		{
			for (int i=startIndex; i<startIndex+count; i++)
				buffer.append(statusMessages.get(i) + "\n");
		}
		catch (Exception e)
		{
			throw new SCException(SCProtocol.USEAGE_ERR, "Failed to get " + count + " status messages starting at " + startIndex, e);
		}
		
		return buffer.toString();
	}
	
	public void startTimer(String name) throws SCException
	{
		if (mediator instanceof InterceptorMediator)
			((InterceptorMediator)mediator).startTimer(name);
		else
			throw new SCException(SCProtocol.USEAGE_ERR, "Timers not supported for '" + mediatorName + "'");
	}
	
	public void stopTimer(String name) throws SCException
	{
		if (mediator instanceof InterceptorMediator)
			((InterceptorMediator)mediator).stopTimer(name);
		else
			throw new SCException(SCProtocol.USEAGE_ERR, "Timers not supported for '" + mediatorName + "'");
	}
	
	class MyInterceptorMediator extends InterceptorMediator
	{
		protected void interceptStarted() throws MediatorDomException
	    {
			stopWaitingForInterceptStarted();
	    }
		
		public void stopMediation() throws InterceptException
		{
			interceptor.stopIntercept();
		}
	}
	
	synchronized void startWaitingForInterceptStarted() throws InterruptedException
	{
		wait();
	}

	synchronized void stopWaitingForInterceptStarted()
	{
		notify();
	}
}
