package com.scapatech.testeditor.testharness;

import java.util.Hashtable;
import java.util.Vector;

import org.eclipse.core.runtime.IProgressMonitor;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.controller.SCException;
import com.scapatech.controller.testruntimemodel.Emitter;
import com.scapatech.controller.testruntimemodel.EventCoordinator;
import com.scapatech.controller.testruntimemodel.Modality;
import com.scapatech.controller.testruntimemodel.ScapaTest;
import com.scapatech.controller.testruntimemodel.XMLHolder;
import com.scapatech.controller.testruntimemodel.exceptions.CompileException;
import com.scapatech.controller.testruntimemodel.exceptions.ProjectConfigurationException;
import com.scapatech.controller.testruntimemodel.exceptions.ProjectFileParseException;
import com.scapatech.controller.testruntimemodel.timers.SSTimerManager;
import com.scapatech.utils.document.DocumentHelper;

public class ApplicationModality extends Modality
{
	IProgressMonitor init_progressbar;
	IProgressMonitor fini_progressbar;
	IProgressMonitor init_failsbar;
	IProgressMonitor fini_failsbar;

    public ApplicationModality(ApplicationTest test)
    {
    	setTest((ScapaTest)test);
    	
    	for (int h=0; h<4; h++)
            conditions[h] = new Vector();

        ramper = new ApplicationRamper(this);
        
        timerManager = new SSTimerManager(this);
        
        emitters = new Hashtable<Integer, Emitter>();
	}

    public ApplicationModality(String methodDesc, String file, ApplicationTest project) throws ProjectConfigurationException
    {
        this(project);
        initialiseFromFile(methodDesc, file);
    }
	
    public ApplicationModality(Element element, ApplicationTest project) throws ProjectConfigurationException, ProjectFileParseException
    {
        this(project);
        
        String methodDesc = getClass().getSimpleName() + "::Constructor";
        
        setModalityElement(methodDesc, element);

        try
        {
            String stageStr = element.getAttribute("stage");
            if (!stageStr.equals(""))
                stage = Integer.valueOf(stageStr).intValue();

            String initialiseSuccessCountStr = element.getAttribute("initialiseSuccessCount");
            if (!initialiseSuccessCountStr.equals(""))
            	finitialiseSuccessCount = Integer.valueOf(initialiseSuccessCountStr).intValue();

            String initialiseFailsCountStr = element.getAttribute("initialiseFailsCount");
            if (!initialiseFailsCountStr.equals(""))
            	finitialiseFailsCount = Integer.valueOf(initialiseFailsCountStr).intValue();
            
            String initialisationFailedStr = element.getAttribute("initialisationFailed");
            if (!initialisationFailedStr.equals(""))
            	initialisationFailed = Boolean.valueOf(initialisationFailedStr).booleanValue();
            
           	initRun = DocumentHelper.getDomLongAttribute(element, "initRun", initRun);
            finRun = DocumentHelper.getDomLongAttribute(element, "finRun", finRun);
            runCount = DocumentHelper.getDomLongAttribute(element, "runCount", runCount);

            String cntlStr = element.getAttribute("cntl");
            if (!cntlStr.equals(""))
            	cntl = Integer.valueOf(cntlStr).intValue();

            String activeTasksStr = element.getAttribute("activeTasks");
            if (!activeTasksStr.equals(""))
            	activeTasks = Integer.valueOf(activeTasksStr).intValue();
            
            String togglingStr = element.getAttribute("toggling");
            if (!togglingStr.equals(""))
            	toggling = Boolean.valueOf(togglingStr).booleanValue();

            //Runtime
            
            NodeList runtimeNodes = element.getElementsByTagName("runtime");
            for (int i=0; i<runtimeNodes.getLength(); i++)
            {
                Element runtimeElement = (Element)(runtimeNodes.item(i));
                
                setIdent(Integer.valueOf(runtimeElement.getAttribute("ident")).intValue());
                setGroupAgentID(Integer.valueOf(runtimeElement.getAttribute("groupAgentID")).intValue());
                setModeVariableID(Integer.valueOf(runtimeElement.getAttribute("modeVariableID")).intValue());
                setAutoresonateVariableID(Integer.valueOf(runtimeElement.getAttribute("autoresonateVariableID")).intValue());
                setBandwidthVariableID(Integer.valueOf(runtimeElement.getAttribute("bandwidthVariableID")).intValue());
                setWaitMultiplierID(Integer.valueOf(runtimeElement.getAttribute("waitMultiplierID")).intValue());
                setCntlVariableID(Integer.valueOf(runtimeElement.getAttribute("cntlVariableID")).intValue());
                setThinkVariableID(Integer.valueOf(runtimeElement.getAttribute("thinkVariableID")).intValue());
                setRampWaitVariableID(Integer.valueOf(runtimeElement.getAttribute("rampWaitVariableID")).intValue());
                setRampMultVariableID(Integer.valueOf(runtimeElement.getAttribute("rampMultVariableID")).intValue());
                
                NodeList emittersNodes = runtimeElement.getElementsByTagName("emitters");
                
                for (int j=0; j<emittersNodes.getLength(); j++)
                {
                	Element emittersElement = (Element)(emittersNodes.item(j));
                	
                	NodeList emitterNodes = emittersElement.getElementsByTagName("emitter");
                	
                	for (int k=0; k<emitterNodes.getLength(); k++)
                	{
                		Element emitterElement = (Element)(emitterNodes.item(k));
                		
                		Emitter emitter = new Emitter(this, emitterElement);
                		
                		emitters.put(new Integer(emitter.getIdent()), emitter);
                	}
                }
            }
            
            NodeList sleepTimeAdditionNodes = element.getElementsByTagName("sleepTimeAdditions");
            for (int i=0; i<sleepTimeAdditionNodes.getLength(); i++)
            {
                Element sleepTimeAdditionElement = (Element)(sleepTimeAdditionNodes.item(i));
                
                NodeList emitterNodes = sleepTimeAdditionElement.getElementsByTagName("emitter");
                
                for (int j=0; j<emitterNodes.getLength(); j++)
                {
                	try
					{
	                	Element emitterElement = (Element)(emitterNodes.item(j));
	            		
	            		sleepTimeAdditions.put(Integer.valueOf(emitterElement.getAttribute("ident")), Integer.valueOf(emitterElement.getAttribute("additionalSleep")));
					}
                	catch (Exception e)
					{
                		warning(methodDesc, "Failed to add 'sleepTimeAddition'", e);
					}
                }
            }
        }
        catch (NumberFormatException e)
        {
            throw new ProjectFileParseException(e.getMessage());
        }
    }
    
    /**
     * Save this modality by creating an element in the document passed in
     * @param document the document in which this modality should be saved
     */
    public void save(Document document) throws java.io.IOException
    {
    	getModalityElement(document);
    }

    /**
     * @return the Project containing this Modality
     */
    public ApplicationTest getApplicationTest()
    {
        return (ApplicationTest)getTest();
    }

    public void initialisationCompletedOnReconnect()
    {
        if (finitialiseSuccessCount == 0)
    		getHarness().initialisationFailure();
        else
    		getHarness().initialisationCompleted();
    }
        
    public void reconnect(EventCoordinator eCoor)
    {
    	this.eCoor = eCoor;
    	
    	switch (stage)
		{
    		case INITIALISE:

    			getHarness().prepareForCompilation();
        		getHarness().prepareForInitialisation();
    			break;
    			
    		case EXECUTE:
    			
    			initialisationCompletedOnReconnect();
    			break;
    			
    		case FINALISE:
    			
				getHarness().prepareForFinalisation();
				getHarness().initiateFinalisation();
    			break;
		}
    	
    	startPadder(getApplicationTest().millisSinceModelCreation());
    }
    
    /**
     * Places the Modality in initiateFinalisation mode.
     * InitiateFinalisation mode covers the period of time between the user pressing the Stop
     * button and all currently active users completing their task.
     */
    public void requestStop(String methodDesc, int timestamp) throws SCException
    {
        finitialiseSuccessCount = 0;
        finitialiseFailsCount = 0;

   		getHarness().initiateFinalisation();
   		
   		getStppdbHarness().initiateFinalisation(methodDesc, timestamp);
   		
    	getHarness().enableControls(false);
    	
    	if (initialisationFailed && eCoor != null)
            eCoor.modalityQuiet(methodDesc, this, timestamp);
    }    
    

    protected boolean checkPopulation(XMLHolder holder) throws CompileException
    {
        holder.checkPopulation(count);
	    return true;
    }
    
	public void applicationEmitterFinitialised(long absoluteTime, long time, int failures)
	{
	}
	
    public void applicationEmitterExecuted(long absoluteTime, long time, int wait, int failures)
    {
    }
    
    public void setInitMonitor(IProgressMonitor bar) 
	{
		init_progressbar = bar;	
		
		/*
		if (getScaPAFrame() != null)
		{
			ProgressBarProxy rp = new ProgressBarProxy(init_progressbar, "initialising...", getCount());
			getScaPAFrame().getShell().getDisplay().syncExec(rp);
		}
		*/
	}
	
	public void setInitFailMonitor(IProgressMonitor bar) 
	{
		init_failsbar = bar;	

		/*
		if (getScaPAFrame() != null)
		{
			ProgressBarProxy rp = new ProgressBarProxy(init_failsbar, "failed", getCount());
			getScaPAFrame().getShell().getDisplay().syncExec(rp);
		}
		*/
	}

	public void setFiniMonitor(IProgressMonitor bar) 
	{
		fini_progressbar = bar;
		
		/*
		if (getScaPAFrame() != null)
		{
			ProgressBarProxy rp = new ProgressBarProxy(fini_progressbar, "finalising...", getCount());
			getScaPAFrame().getShell().getDisplay().syncExec(rp);
		}
		*/
	}
	
	public void setFiniFailMonitor(IProgressMonitor bar) 
	{
		fini_failsbar = bar;	
		
		/*
		if (getScaPAFrame() != null)
		{
			ProgressBarProxy rp = new ProgressBarProxy(fini_failsbar, "failed", getCount());
			getScaPAFrame().getShell().getDisplay().syncExec(rp);
		}
		*/
	}

    public class ProgressBarProxy implements Runnable 
    {
    	IProgressMonitor bar;
    	String task;
    	int n;

    	public ProgressBarProxy(IProgressMonitor bar, String task, int max) 
    	{
    		this.bar = bar;
    		this.task = task;
    		this.n = max;
    	}	

    	public ProgressBarProxy(IProgressMonitor bar) 
    	{
    		this.bar = bar;
    	}	
    	
    	public void run()
    	{
    		if (task == null) 
    			bar.worked(1);
    		else
    			bar.beginTask(task,n);
    	}
    }
}