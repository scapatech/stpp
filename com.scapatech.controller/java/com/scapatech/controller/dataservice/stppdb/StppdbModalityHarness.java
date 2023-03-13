package com.scapatech.controller.dataservice.stppdb;

import com.scapatech.controller.SCException;
import com.scapatech.controller.testruntimemodel.Modality;
import com.scapatech.controller.testruntimemodel.timers.SSTimer;
import com.scapatech.utils.Utilities;

public class StppdbModalityHarness
{
	StppdbTestHarness testHarness;
	Modality modality;
	
    protected int stppdbComponentId;
    protected int stppdbInitialisationSectionId;
    protected int stppdbExecuteSectionId;
    protected int stppdbFinalisationSectionId;
    protected int stppdbInitialisationTimerId;
    protected int stppdbExecuteTimerId;
    protected int stppdbFinalisationTimerId;
    
	public int initialisationSegmentId;
	public int steadyStateRequestedSegmentId;
	public int finalisationSegmentId;
	
	int steadyStateRequestedRunCountRunningTotal;
	int steadyStateRequestedFailsCountRunningTotal;
	
	public StppdbModalityHarness(StppdbTestHarness testHarness, Modality m)
	{
		this.testHarness = testHarness;
		this.modality = m;
	}
	
	public StppdbTestHarness getTestHarness()
	{
		return testHarness;
	}
	
	public void testStarted(String methodDesc) throws SCException
	{
		if (on())
	        try
			{
	        	testHarness.addConnector(methodDesc, modality.getEnvironment());
	        	
	        	stppdbComponentId = testHarness.stppdb.getComponentId(methodDesc, testHarness.stppdbRunId, modality, testHarness.stppdb.getConnectorId(methodDesc, modality.getEnvironment()));
	            stppdbInitialisationSectionId = testHarness.stppdb.getSectionId(methodDesc, stppdbComponentId, 0, testHarness.getInitialisationSectionTypeId(), null);
	            stppdbExecuteSectionId = testHarness.stppdb.getSectionId(methodDesc, stppdbComponentId, 0, testHarness.getExecuteSectionTypeId(), null);
	            stppdbFinalisationSectionId = testHarness.stppdb.getSectionId(methodDesc, stppdbComponentId, 0, testHarness.getFinalisationSectionTypeId(), null);
	            stppdbInitialisationTimerId = testHarness.stppdb.getTimerId(methodDesc, stppdbInitialisationSectionId, "", false, true);
	            stppdbExecuteTimerId = testHarness.stppdb.getTimerId(methodDesc, stppdbExecuteSectionId, "", false, true);
	            stppdbFinalisationTimerId = testHarness.stppdb.getTimerId(methodDesc, stppdbFinalisationSectionId, "", false, true);
	        	
	        	//storeInitialControlValues
	    		testHarness.stppdb.controlChange(stppdbComponentId, testHarness.stppdbDrivingModeControlId, 0, modality.getMode());
	    		testHarness.stppdb.controlChange(stppdbComponentId, testHarness.stppdbConcurrencyControlId, 0, 0);
	    		testHarness.stppdb.controlChange(stppdbComponentId, testHarness.stppdbThroughputControlId, 0, 0);
	    		testHarness.stppdb.controlChange(stppdbComponentId, testHarness.stppdbWaitTimeControlId, 0, modality.getThinkTime());
	    		testHarness.stppdb.controlChange(stppdbComponentId, testHarness.stppdbRampModeControlId, 0, modality.getRamper().getAutoRamp() ? 2 : 1);
	    		testHarness.stppdb.controlChange(stppdbComponentId, testHarness.stppdbRampValueControlId, 0, modality.getRamper().getAutoRamp() ? modality.getRamper().getAutoRampMultiplier() : modality.getRamper().getUserRampPeriod());
	        	if (modality.getEnvironment().equals("com.scapatech.generic.ThinClient"))
	        	{
	        		testHarness.stppdb.controlChange(stppdbComponentId, testHarness.stppdbAutoResonateControlId, 0, modality.getAutoresonate() < 0 ? 1 : 2);
	        		testHarness.stppdb.controlChange(stppdbComponentId, testHarness.stppdbSimulatedLatencyControlId, 0, modality.getAutoresonate() == -2147483648 ? 0 : Math.abs(modality.getAutoresonate()));
	        		testHarness.stppdb.controlChange(stppdbComponentId, testHarness.stppdbSimulatedBandwidthControlId, 0, modality.getBandwidth());
	        		testHarness.stppdb.controlChange(stppdbComponentId, testHarness.stppdbScriptWaitMultiplierControlId, 0, (int)(1000 * modality.getScriptWaitMultiplier()));
	        	}
	
				if (modality.getTest().storeTimersInStppdb())
				{
					SSTimer timer = null;
					
					for (int i=0; i<modality.getTimerManager().getTimerCount(); i++)
					{
						timer = modality.getTimerManager().getTimer(new Integer(i));
						
						timer.setSqliteTimerId(testHarness.stppdb.getTimerId(methodDesc, stppdbExecuteSectionId, timer.getName(), false, true));
					}
				}
			}
	        catch (Throwable t)
			{
	        	throw getTestHarness().fail(methodDesc, "Failed to create Component '" + modality.getNiceName() + "' in STPPDB", t);
			}
	}
	
	public void initialisationStarted(String methodDesc, int timeStamp) throws SCException
	{
        if (on())
        	try
			{
        		modality.getEventCoordinator().modalityInitialisationStarted(methodDesc, timeStamp);
        		testHarness.stppdb.componentInitialisationStarted(stppdbComponentId, timeStamp);
        		
        		initialisationSegmentId = testHarness.stppdb.startSegment(methodDesc, "Component Initialisation", STPPDB.SEGMENT_TYPE_TESTCOMPONENT_INITIALISATION, testHarness.stppdbRunId, testHarness.getInitialisationSectionTypeId(), stppdbComponentId, 0, timeStamp, 0, 0, STPPDB.SEGMENT_PRIORITY_TESTCOMPONENT);
			}
        	catch (Throwable t)
			{
        		throw getTestHarness().fail(methodDesc, "Failed to record initialisation-start for Component '" + modality.getNiceName() + "' to STPPDB", t);
			}
	}
	
	public void initialisationCompleted(String methodDesc, int timeStamp) throws SCException
	{
        if (on())
        	try
			{
        		testHarness.stppdb.componentInitialisationFinished(stppdbComponentId, timeStamp, modality.getFinitialiseSuccessCount());
        		
        		testHarness.stppdb.finishSegment(methodDesc, initialisationSegmentId, timeStamp, modality.getFinitialiseSuccessCount() + modality.getFinitialiseFailsCount(), modality.getFinitialiseFailsCount());
			}
        	catch (Throwable t)
			{
        		throw getTestHarness().fail(methodDesc, "Failed to record initialisation-finish for Component '" + modality.getNiceName() + "' to STPPDB", t);
			}
	}
	
	public void testInitialisationCompleted(String methodDesc, int timeStamp) throws SCException
	{
		if (on())
			try
			{
				steadyStateRequestedSegmentId = testHarness.stppdb.startSegment(methodDesc, "Component - Initial Quiet Period", STPPDB.SEGMENT_TYPE_TESTCOMPONENT_STEADYSTATE_REQUESTED, testHarness.stppdbRunId, testHarness.getExecuteSectionTypeId(), stppdbComponentId, 0, timeStamp, 0, 1, STPPDB.SEGMENT_PRIORITY_INITIAL_QUIET);
			}
        	catch (Throwable t)
			{
        		throw getTestHarness().fail(methodDesc, "Failed to create 'Initial Quiet Period' segment for Component '" + modality.getNiceName() + "' in STPPDB", t);
			}
	}
	
	public void initiateFinalisation(String methodDesc, int timeStamp) throws SCException
	{
		if (on())
			try
			{
				finishSteadyStateRequestedSegment(methodDesc, timeStamp);
			}
        	catch (Throwable t)
			{
        		throw getTestHarness().fail(methodDesc, "Failed to close current steady-state segment for Component '" + modality.getNiceName() + "' in STPPDB", t);
			}
	}
	
	public void finalisationStarted(String methodDesc, int timeStamp) throws SCException
	{
        if (on())
        	try
			{
        		modality.getEventCoordinator().modalityFinalisationStarted(methodDesc, timeStamp);
        		testHarness.stppdb.componentFinalisationStarted(stppdbComponentId, timeStamp);
        		
        		finalisationSegmentId = testHarness.stppdb.startSegment(methodDesc, "Component Finalisation", STPPDB.SEGMENT_TYPE_TESTCOMPONENT_FINALISATION, testHarness.stppdbRunId, testHarness.getFinalisationSectionTypeId(), stppdbComponentId, 0, timeStamp, 0, 0, STPPDB.SEGMENT_PRIORITY_TESTCOMPONENT);
			}
        	catch (Throwable t)
			{
        		throw getTestHarness().fail(methodDesc, "Failed to record finalisation-start for Component '" + modality.getNiceName() + "' to STPPDB", t);
			}
	}
	
	public void finalisationCompleted(String methodDesc, int timeStamp) throws SCException
	{
		if (on())
        	try
			{
        		testHarness.stppdb.componentFinalisationFinished(stppdbComponentId, timeStamp);
        		modality.getEventCoordinator().modalityFinalisationFinished(methodDesc, timeStamp);
        		
        		testHarness.stppdb.finishSegment(methodDesc, finalisationSegmentId, timeStamp, modality.getFinitialiseSuccessCount() + modality.getFinitialiseFailsCount(), modality.getFinitialiseFailsCount());
			}
        	catch (Throwable t)
			{
        		throw getTestHarness().fail(methodDesc, "Failed to record finalisation-finish for Component '" + modality.getNiceName() + "' to STPPDB", t);
			}
	}

	public int controlChange(String methodDesc, int controlId, int value, int timestamp, String segmentDescription, String segmentTypeDescription, int segmentTypePriority) throws SCException
	{
		int controlChangeId = 0;
		
		if (on())
			try
			{
				
				if (timestamp == 0)
					testHarness.stppdb.controlChange(stppdbComponentId, controlId, timestamp, value);
				else
					controlChangeId = testHarness.stppdb.getControlChangeId(methodDesc, stppdbComponentId, controlId, timestamp, value);

				if (segmentDescription != null)
				{
					finishSteadyStateRequestedSegment(methodDesc, timestamp);

					steadyStateRequestedSegmentId = testHarness.stppdb.startSegment(methodDesc, segmentDescription, segmentTypeDescription, testHarness.stppdbRunId, testHarness.getExecuteSectionTypeId(), stppdbComponentId, controlChangeId, timestamp, 0, segmentTypePriority < STPPDB.SEGMENT_PRIORITY_TESTCOMPONENT ? 0 : 1, segmentTypePriority);
				}
			}
    		catch (Throwable t)
			{
    			throw getTestHarness().fail(methodDesc, "Failed to record control-value-update for Component '" + modality.getNiceName() + "' to STPPDB", t);
			}
		
		return controlChangeId;
	}
	
	public void abort(String methodDesc, int timestamp)
	{
		if (on())
			try
			{
				finishSteadyStateRequestedSegment(methodDesc, timestamp);
			}
    		catch (Throwable t)
			{
    			modality.error(getClass().getSimpleName() + "::controlChange", "Unexpected Exception recording steady-state requested segment to STPPDB", t);
			}
	}
	
	private void finishSteadyStateRequestedSegment(String methodDesc, int timestamp) throws SCException
	{
		int currentSegmentRunCount = (int)modality.getRunCount() - steadyStateRequestedRunCountRunningTotal;
		int currentSegmentFailsCount = modality.getMainLoopFailsCount() - steadyStateRequestedFailsCountRunningTotal;
		
		testHarness.stppdb.finishSegment(methodDesc, steadyStateRequestedSegmentId, timestamp, currentSegmentRunCount, currentSegmentFailsCount);
		
		steadyStateRequestedRunCountRunningTotal += currentSegmentRunCount;
		steadyStateRequestedFailsCountRunningTotal += currentSegmentFailsCount;
	}
	
	public void rampChanged(String methodDesc, int timestamp, String description, String segmentTypeDescription, int segmentTypePriority, int controlChangeId) throws SCException
	{
		if (on())
			try
			{
				finishSteadyStateRequestedSegment(methodDesc, timestamp);
				
				steadyStateRequestedSegmentId = testHarness.stppdb.startSegment(methodDesc, description, segmentTypeDescription, testHarness.stppdbRunId, testHarness.getExecuteSectionTypeId(), stppdbComponentId, controlChangeId, timestamp, 0, 1, segmentTypePriority);
			}
    		catch (Throwable t)
			{
    			throw getTestHarness().fail(methodDesc, "Failed to record ramp-completion for Component '" + modality.getNiceName() + "' to STPPDB", t);
			}
	}

	public void setEmitterStdTimerProperty(String methodDesc, int agentId, int iteration, int ident, String propertyName, String propertyValue) throws SCException
    {
    	if (on())
        	try
			{
        		int timerId = testHarness.stppdb.getTimerId(methodDesc, getStppdbCurrentSectionId(methodDesc, null), "", false, true);
        		testHarness.stppdb.stdTimerProperty(timerId, agentId, modality.getStage() == Modality.EXECUTE ? iteration : 1, testHarness.getStdTimerPropertyId(methodDesc, modality.getEnvironment(), propertyName), propertyValue);
			}
        	catch (Throwable t)
			{
        		throw getTestHarness().fail(methodDesc, "Failed to record standard-timer-property for Component '" + modality.getNiceName() + "' to STPPDB", t);
			}
    }
    
    public void setEmitterTimerProperty(String methodDesc, int agentId, int iteration, int ident, String propertyName, String propertyValue) throws SCException
    {
    	if (on())
        	try
			{
        		int timerId = testHarness.stppdb.getTimerId(methodDesc, getStppdbCurrentSectionId(methodDesc, null), "", false, true);
        		testHarness.stppdb.timerProperty(timerId, agentId, modality.getStage() == Modality.EXECUTE ? iteration : 1, propertyName, propertyValue);
			}
        	catch (Throwable t)
			{
        		throw getTestHarness().fail(methodDesc, "Failed to record timer-property for Component '" + modality.getNiceName() + "' to STPPDB", t);
			}
    }
	
	public void emitterStartedTimer(String methodDesc, SSTimer timer) throws SCException
	{
		if (on() && modality.getTest().storeTimersInStppdb())
			try
			{
				timer.setSqliteTimerId(testHarness.stppdb.getTimerId(methodDesc, getStppdbExecuteSectionId(), timer.getName(), false, true));
			}
			catch (Throwable t)
			{
				throw getTestHarness().fail(methodDesc, "Failed to record timer-start for Component '" + modality.getNiceName() + "' to STPPDB", t);
			}
	}
	
	public void emitterFinishedTimer(String methodDesc, int sqliteTimerId, int agentId, int runCount, int started, int timeStamp, int thinks, int fails, int startConcurrency, int finishConcurrency) throws SCException
	{
        if (on() && modality.getTest().storeTimersInStppdb())
        	try
			{
        		testHarness.stppdb.timing(sqliteTimerId, agentId, runCount, started, timeStamp, thinks, fails, startConcurrency, finishConcurrency);
			}
        	catch (Throwable t)
			{
        		throw getTestHarness().fail(methodDesc, "Failed to record timer-finish for Component '" + modality.getNiceName() + "' to STPPDB", t);
			}
	}

	public void scriptStartedTimer(String methodDesc, SSTimer timer, String dataServiceId) throws SCException
	{
		if (modality.getTest().createStppdb() && modality.getTest().storeTimersInControllerSTPPDB && (dataServiceId.length() == 0 || dataServiceId.toLowerCase().indexOf("stppdb") >= 0))
			try
			{
				timer.setSqliteTimerId(testHarness.stppdb.getTimerId(methodDesc, getStppdbCurrentSectionId(methodDesc, timer.getScriptName()), timer.getName(), timer.isScriptBased(), timer.isEventBased()));
			}
			catch (Throwable t)
			{
				throw getTestHarness().fail(methodDesc, "Failed to record script-timer-start for Component '" + modality.getNiceName() + "' to STPPDB", t);
			}
	}
	
	public void scriptFinishedTimer(String methodDesc, int sqliteTimerId, int agentId, int runCount, int started, int timeStamp, int timeTaken, int thinks, int fails, int startConcurrency, int finishConcurrency, String ds) throws SCException 
	{
		if (on() && modality.getTest().storeTimersInControllerSTPPDB && (ds.length() == 0 || ds.toLowerCase().indexOf("stppdb") >= 0))
        	try
			{
        		testHarness.stppdb.timing(sqliteTimerId, agentId, runCount, timeStamp - timeTaken, timeStamp, thinks, fails, startConcurrency, finishConcurrency);
			}
        	catch (Throwable t)
			{
        		throw getTestHarness().fail(methodDesc, "Failed to record script-timer-finish for Component '" + modality.getNiceName() + "' to STPPDB", t);
			}
	}
	
	public void addMessage(String methodDesc, int agentId, int iteration, int timeStamp, String s, int logLevelId, String scriptName) throws SCException
	{
    	if (on() && modality.getTest().storeCbeInStppdb())
    		try
			{
    			testHarness.stppdb.log(getStppdbCurrentSectionId(methodDesc, scriptName), agentId, modality.getStage() == Modality.EXECUTE ? iteration : 1, timeStamp, logLevelId, s);
			}
    		catch (Throwable t)
			{
    			throw getTestHarness().fail(methodDesc, "Failed to record log message for Component '" + modality.getNiceName() + "' to STPPDB", t);
			}
	}
	
	public void emitterFinitialised(String methodDesc, int agentId, int startTimeStamp, int timeStamp, int failures, int startConcurrency, int finishConcurrency) throws SCException 
	{
        if (on())
        {
        	try
			{
       			testHarness.stppdb.timing(modality.getStage() == Modality.INITIALISE ? getStppdbInitialisationTimerId() : getStppdbFinalisationTimerId(), agentId, 1, startTimeStamp, timeStamp, 0, failures, startConcurrency, finishConcurrency);
			}
        	catch (Throwable t)
			{
        		throw getTestHarness().fail(methodDesc, "Failed to record agent-finitialised for Component '" + modality.getNiceName() + "' to STPPDB", t);
			}
        }
	}
	
	public void emitterMetricsReport(String methodDesc, int agentId, int iteration, int timeStamp, String report, int duration, String dcType, int sampleIndex, String scriptName) throws SCException
	{
		if (on())
			try
			{
				testHarness.stppdb.samples(dcType, report, getStppdbCurrentSectionId(methodDesc, sampleIndex >= 0 && duration >= 0 ? scriptName : null), getStppdbComponentId(), agentId, iteration, sampleIndex, duration, timeStamp);
			}
        	catch (Throwable t)
			{
        		throw getTestHarness().fail(methodDesc, "Failed to record system-metrics-report for Component '" + modality.getNiceName() + "' to STPPDB", t);
			}
	}
	
	public void emitterHostReport(String methodDesc, int agentId, String host) throws SCException
	{
		if (on())
			try
			{
				testHarness.stppdb.agentHost(host, getStppdbComponentId(), agentId);
			}
        	catch (Throwable t)
			{
        		throw getTestHarness().fail(methodDesc, "Failed to record host for Agent#" + agentId + " in TestComponent '" + modality.getNiceName() + "' to STPPDB", t);
			}
	}
	
	private boolean on()
	{
		return testHarness.stppdb != null;
	}
	
	public int getStppdbComponentId()
    {
    	return stppdbComponentId;
    }
    
    public void setStppdbComponentId(int id)
    {
    	stppdbComponentId = id;
    }
    
    public int getStppdbInitialisationSectionId()
    {
    	return stppdbInitialisationSectionId;
    }
    
    public void setStppdbInitialisationSectionId(int id)
    {
    	stppdbInitialisationSectionId = id;
    }

    public int getStppdbExecuteSectionId()
    {
    	return stppdbExecuteSectionId;
    }
    
    public void setStppdbExecuteSectionId(int id)
    {
    	stppdbExecuteSectionId = id;
    }

    public int getStppdbFinalisationSectionId()
    {
    	return stppdbFinalisationSectionId;
    }
    
    public void setStppdbFinalisationSectionId(int id)
    {
    	stppdbFinalisationSectionId = id;
    }

    public int getStppdbInitialisationTimerId()
    {
    	return stppdbInitialisationTimerId;
    }
    
    public void setStppdbInitialisationTimerId(int id)
    {
    	stppdbInitialisationTimerId = id;
    }

    public int getStppdbExecuteTimerId()
    {
    	return stppdbExecuteTimerId;
    }
    
    public void setStppdbExecuteTimerId(int id)
    {
    	stppdbExecuteTimerId = id;
    }

    public int getStppdbFinalisationTimerId()
    {
    	return stppdbFinalisationTimerId;
    }
    
    public void setStppdbFinalisationTimerId(int id)
    {
    	stppdbFinalisationTimerId = id;
    }
    
    public int getStppdbCurrentSectionId(String methodDesc, String scriptName) throws SCException
    {
    	int mainSectionId = getStppdbInitialisationSectionId();
    	
    	switch (modality.getStage())
		{
    		case Modality.INITIALISE:
    			mainSectionId = getStppdbInitialisationSectionId();
    			break;
    		case Modality.EXECUTE:
    			mainSectionId = getStppdbExecuteSectionId();
    			break;
    		case Modality.FINALISE:
    			mainSectionId = getStppdbFinalisationSectionId();
    			break;
    		default:
    			mainSectionId = getStppdbInitialisationSectionId();
		}
    	
    	if (Utilities.isBlank(scriptName))
    		return mainSectionId;
    	else
    		return testHarness.stppdb.getSectionId(methodDesc, stppdbComponentId, mainSectionId, testHarness.getScriptSectionTypeId(), scriptName); 
    }
}