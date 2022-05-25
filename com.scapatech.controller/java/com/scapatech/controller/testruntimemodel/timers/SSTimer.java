package com.scapatech.controller.testruntimemodel.timers;

import java.util.Enumeration;
import java.util.Hashtable;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.scapatech.controller.SCException;
import com.scapatech.controller.dataservice.telegraf.TelegrafTestHarness;
import com.scapatech.controller.testruntimemodel.Modality;

public class SSTimer
{
	public static final long NEVER = (long)-1;
	
	protected Modality modality;
	
	public int index;	// An incrementing index unique across all Timers in the Task and all Timers in all Scripts - initially assigned by XMLHolder these indices seem to identify Task Timers in the context of the engine-connector, but the index is also incremented by the creation of Script Timers and this seems to be required by something somewhere. 
    
    public String name;
    public boolean scriptBased;
    public boolean eventBased;
    public int scriptIndex;
    public String scriptName;
    
    public int activeTasks;
    public int latestResponseTime = -1;
    public int latestWaitTime;
    public int latestFailsCount;
    public long latestTimeStamp;
    
    public long runCount;    
    public boolean finished;
    
    public boolean active;
    
	protected int sqliteTimerId;

	protected String dss;
	
    protected Hashtable<Integer, SSTimerEmitter> emitters;
	
    public SSTimer(String name, boolean scriptBased, boolean eventBased, int index, Modality modality, int scriptIndex, String scriptName)
    {
        this.name = name;
        this.scriptBased = scriptBased;
        this.eventBased = eventBased;
        this.index = index;
        this.modality = modality;
        this.scriptIndex = scriptIndex;
        this.scriptName = scriptName;
        
		emitters = new Hashtable<Integer, SSTimerEmitter>();
    }

    public Modality getModality()
    {
    	return modality;
    }
	
	public int getIndex()
	{
		return index;
	}
	
	public boolean isFinished()
	{
		return finished;
	}
	
	public void setFinished(boolean finished)
	{
		this.finished = finished;
	}
	
	public boolean isActive()
	{
		return active;
	}
	
	public void setActive(boolean active)
	{
		this.active = active;
	}
	
	public String getDataServices()
	{
		return dss;
	}

    public void registerEmitter(int ident)
    {   
        emitters.put(new Integer(ident), new SSTimerEmitter());
    }    
    
    public void deregisterAllEmitter()
    {   
        emitters.clear();
    }
    
    public void runtimeEmitterStarted(int ident, long timeStamp, String ds, int iteration)
    {
    	// Add the ds to the dss, only if the dss doesn't already contain it.
    	if (ds != null && ds.length() > 0)
    	{
    		if (dss == null)
    			dss = ds;
    		
	    	if (dss.indexOf(ds) < 0)
	    		dss += ds;
    	}
    	
    	try
		{
    		emitters.get(new Integer(ident)).started(timeStamp, activeTasks, ds, iteration);
		}
    	catch (NullPointerException e)
		{
    		registerEmitter(ident);
    		emitters.get(new Integer(ident)).started(timeStamp, activeTasks, ds, iteration);
		}
    	
    	activeTasks++;
    }    

    public void runtimeEmitterFinished(String methodDesc, int ident, int agentId, String host, int thinks, int fails, long timeStamp) throws SCException
    {
    	SSTimerEmitter emitter = (SSTimerEmitter)emitters.get(new Integer(ident));

    	if (emitter.started != NEVER)
    	{
	    	long absoluteStarted = modality.getTest().engine2ControllerTime(emitter.started);
	        long absoluteTime = modality.getTest().engine2ControllerTime(timeStamp);
	        int startConcurrency = emitter.startConcurrency;
	        int finishConcurrency = activeTasks--;
	        int iteration = emitter.iteration;
	        
	        latestResponseTime = (int)(timeStamp - emitter.started);
	        latestWaitTime = thinks;
	        latestFailsCount = fails;
	        latestTimeStamp = timeStamp;
	        
	        runCount++;
	        
	        modality.getExecutionHistoryHarness().emitterFinishedTimer(ident, getName(), absoluteStarted, absoluteTime);
	        
	        modality.getStppdbHarness().emitterFinishedTimer(methodDesc, getSqliteTimerId(), agentId, iteration, (int)emitter.started, (int)timeStamp, thinks, fails, startConcurrency, finishConcurrency);
	        
	        modality.getTelegrafHarness().timing(methodDesc, getName(), scriptName, getInfluxType(), host, agentId, iteration, emitter.started, timeStamp, thinks, fails, startConcurrency, finishConcurrency);
	        
	        applicationEmitterFinishedTimer(absoluteTime, timeStamp, (int)(timeStamp - emitter.started), thinks, fails);
	        
	        emitter.started = NEVER;
    	}
    }

    public void runtimeWrapperTime(String methodDesc, int ident, int agentId, String host, int timeTaken, int thinks, int fails, long timeStamp) throws SCException
    {
    	long absoluteTime = modality.getTest().engine2ControllerTime(timeStamp);
        long absoluteStarted = absoluteTime-timeTaken;

    	SSTimerEmitter emitter = (SSTimerEmitter)emitters.get(new Integer(ident));

    	// If the emitter is null, then the timer start event was not received and therefore any concurrency
        // values cannot be valid. -1 values are used here to ensure the timer is stored in the stppdb, but with null
        // values for StartConcurrency and FinishConcurrency.
        int startConcurrency = emitter == null ? -1 : emitter.startConcurrency;
        int finishConcurrency = emitter == null ? -1 : activeTasks--;
        String ds = (emitter == null || emitter.ds == null ? "" : emitter.ds).trim();
        int iteration = emitter == null ? 1 : emitter.iteration;
        
        latestResponseTime = timeTaken;
        latestWaitTime = thinks;
        latestFailsCount = fails;
        latestTimeStamp = timeStamp;
        
        runCount++;
        
        modality.getExecutionHistoryHarness().emitterFinishedWrapperTimer(ident, ds, absoluteStarted, absoluteTime);

        modality.getStppdbHarness().scriptFinishedTimer(methodDesc, getSqliteTimerId(), agentId, iteration, emitter == null ? (int)timeStamp - timeTaken : (int)emitter.started, (int)timeStamp, timeTaken, thinks, fails, startConcurrency, finishConcurrency, ds);

        modality.getTelegrafHarness().timing(methodDesc, getName(), scriptName, getInfluxType(), host, agentId, iteration, emitter == null ? timeStamp - timeTaken : emitter.started, timeStamp, thinks, fails, startConcurrency, finishConcurrency);
        
        applicationEmitterFinishedWrapperTimer(ds, absoluteTime, timeStamp, timeTaken, thinks, fails);
    }
    
	public float getLatestTimeValue()
    {
        return 0;
    }

    public float getLatestWaitValue()
    {
    	return 0;
    }
    
    public float getLatestFailValue()
    {
    	return 0;
    }
    
    public void pad(long timestamp)
    {
    }

    public String getName()
    {
        return name;   
    }
    
    public boolean isScriptBased()
    {
    	return scriptBased;
    }
    
    public boolean isEventBased()
    {
    	return eventBased;
    }
    
    /* 	
     *	The SSTimerManager has a single, definitive list of unique scripts. Each SSTimer
     *	is associated with its script via its scriptIndex property which is an index into
     *	that list
     */ 
    public int getScriptIndex()
    {
    	return scriptIndex;
    }
    
    public String getScriptName()
    {
    	return scriptName;
    }

    public String getInfluxType()
    {
    	if (scriptBased)
    		return eventBased ? TelegrafTestHarness.SCRIPT_TIMER_TYPE : TelegrafTestHarness.SCRIPT_SET_TIMER_TYPE;
    	else
    		return eventBased ? TelegrafTestHarness.SUBSEQ_TIMER_TYPE : TelegrafTestHarness.SET_TIMER_TYPE;
    }

    public int getSqliteTimerId()
    {
    	return sqliteTimerId;
    }
    
    public void setSqliteTimerId(int id)
    {
    	sqliteTimerId = id;
    }
    
    public void save(Element parentElement, Document document)
    {
    	SSTimerManager timerManager = modality.getTimerManager();
    	
       	Element element = document.createElement("timer");
       	
       	element.setAttribute("name", getName());
       	element.setAttribute("script_based", String.valueOf(isScriptBased()));
       	element.setAttribute("event_based", String.valueOf(isEventBased()));
       	element.setAttribute("index", "" + index);
       	element.setAttribute("activeTasks", "" + activeTasks);
       	element.setAttribute("runCount", "" + runCount);
       	element.setAttribute("dss", dss);
       	element.setAttribute("scriptIndex", "" + scriptIndex);
       	element.setAttribute("scriptName", scriptName == null ? "" : scriptName);

       	Preference preference = timerManager.getPreference(getName());

       	if (preference != null)
        {
       		element.setAttribute("graph", String.valueOf(preference.graph));
       		element.setAttribute("indicate", String.valueOf(preference.indicate));
       		element.setAttribute("wait", String.valueOf(preference.showWait));
       		element.setAttribute("average", String.valueOf(preference.averagePeriod));
       		
       		Element color = document.createElement("color");
       		color.setAttribute("red", String.valueOf(preference.color.getRed()));
            color.setAttribute("green", String.valueOf(preference.color.getGreen()));
            color.setAttribute("blue", String.valueOf(preference.color.getBlue()));
            element.appendChild(color);
        }
       	
       	Element emittersElement = document.createElement("emitters");
       	       		
       	Enumeration<Integer> idents = emitters.keys();
       	
       	while(idents.hasMoreElements())
       	{
       		Integer i = idents.nextElement();
       		SSTimerEmitter emitter = (SSTimerEmitter)emitters.get(i);
       		
       		Element emitterElement = document.createElement("emitter");
       		
       		emitterElement.setAttribute("ident", "" + i.intValue());
       		emitterElement.setAttribute("started", "" + emitter.started);
       		emitterElement.setAttribute("startConcurrency", "" + emitter.startConcurrency);
       		emitterElement.setAttribute("ds", emitter.ds);
       		
       		emittersElement.appendChild(emitterElement);
       	}
    
       	element.appendChild(emittersElement);
    	
       	parentElement.appendChild(element);
    }
    
    public void applicationEmitterFinishedTimer(long absoluteTime, long timeStamp, int time, int thinks, int fails)
    {
    	// This is just a placeholder method, necessary because of the slightly dodgy way the statcon stuff has been separated from the core stuff
    }
    
    public void applicationEmitterFinishedWrapperTimer(String ds, long absoluteTime, long timeStamp, int timeTaken, int thinks, int fails)
    {
    	// This is just a placeholder method, necessary because of the slightly dodgy way the statcon stuff has been separated from the core stuff
	}
}    
