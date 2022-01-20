package com.scapatech.controller.testruntimemodel;

import com.scapatech.controller.SCException;
import com.scapatech.controller.dataservice.stppdb.STPPDB;

/**
 * The Ramper is responsible for ramping up (and down) the number of active tasks
 * at runtime when active tasks is the driving metric. Even when ramping is switched
 * off, the Ramper is still responsible for changing the number of active tasks.
 *
 * Each Modality has its own Ramper.
 *
 * User-Ramping (where ramping is based on a simple, user-defined, ramping period) is
 * implemented by the engine. In this case, all the ramper has to do is tell the engine
 * about each new ramp target.
 * 
 * Auto-Ramping (where ramping is based on a response-time multiplier) is implemented by 
 * the Ramper itself. 
 *
 * Auto-Ramping is implemented as a series of increments of the runtime engine's control
 * variable for the associated modality. Each increment is a runtime engine variable 
 * update transaction. Each transaction must be completed before the next can be
 * initiated. Between transactions the ramper sleeps. The sleep time is directly
 * proportional to the current response time experienced by virtual users and inversly
 * proportional to the number of ramp increments remaining until the target number of
 * active tasks is reached. The idea here being the ramp should occur as quickly as
 * possible while still spreading the ramp as evenly as possible (and thereby
 * minimizing bursting).
 */

public class Ramper implements Runnable
{
	protected Modality modality;
	
    public boolean autoRamp = false;
    public int userRampPeriod = 1000;
    public int autoRampMultiplier = 125;

    protected int rampTarget;

    transient Thread rampThread;
        
    protected transient boolean ramping, rampUp;
    
    transient long lastRampTimestamp = -1;
    
    transient boolean recalculateRampPeriod = true;
    
    int stppdbControlChangeId = 0;
    
    public Ramper(Modality modality)
    {
        super();
        
        this.modality = modality;
    }
    
    public boolean getAutoRamp()
    {
    	return autoRamp;
    }
    
	public void setAutoRamp(String methodDesc, boolean auto) throws SCException
    {
    	methodDesc += ".setAutoRamp(" + auto + ")";
    	
    	modality.debug(methodDesc, "Current " + Modality.RAMP_MODE_DESC + ":[" + Modality.describeRampMode(autoRamp) + "]" + (auto == autoRamp?" - No change!":""));
    	
        if (auto != autoRamp)
        {
	        if (modality.getStage() == Modality.INITIALISE || modality.getStage() == Modality.FINALISE)
	        	modality.driveControlChangeDuringFinitialisation(Modality.RAMP_MODE_DESC);
	        else
	        {
	        	autoRamp = auto;
	        	
	        	if (modality.getStage() == Modality.EXECUTE)
	        	{
	        		int ts = (int)modality.getTest().estimatedEngineTime();
	        		
	        		newRampModeSet(methodDesc);
	        		
	        		modality.getStppdbHarness().controlChange(methodDesc, modality.getStppdbHarness().getTestHarness().stppdbRampModeControlId, autoRamp ? 2 : 1, ts, null, null, 0);
	        		
	        		rampChanged(methodDesc, ts);
	        	}

	        	modality.log(methodDesc, Modality.RAMP_MODE_DESC + " changed to " + Modality.describeRampMode(auto));
	        	
	        	modality.getHarness().autoRampSet();
	        }
        }
        else if (modality.getStage() == Modality.EXECUTE)
        	modality.warning(methodDesc, Modality.RAMP_MODE_DESC + " is already set to " + Modality.describeRampMode(auto));
    }
	
	protected void newRampModeSet(String methodDesc)
	{
		// Do nothing
	}
	
    public int getUserRampPeriod() 
    {
        return userRampPeriod;   
    }
    
    public void setUserRampPeriod(String methodDesc, int newUserRampPeriod) throws SCException
    {
    	methodDesc += ".setUserRampPeriod(" + newUserRampPeriod + ")";
    	
    	boolean automatic = newUserRampPeriod < 0;
    	
    	if (automatic)
    	{
    		if (!autoRamp)
    			setAutoRamp(methodDesc, true);
    	}
    	else 
		{
			if (autoRamp)
				setAutoRamp(methodDesc, false);
			
			newUserRampPeriod = Math.abs(newUserRampPeriod);
			
			modality.debug(methodDesc, "Current " + Modality.USER_RAMP_PERIOD_DESC + ":[" + userRampPeriod + "]" + (newUserRampPeriod == userRampPeriod?" - No change!":""));			
			
	    	if (newUserRampPeriod != userRampPeriod)
	    	{
				userRampPeriod = newUserRampPeriod;
				
				if (modality.getStage() == Modality.EXECUTE)
				{
	        		int ts = (int)modality.getTest().estimatedEngineTime();
	        		
	        		newUserRampPeriodSet(methodDesc);
	        		
	        		modality.getStppdbHarness().controlChange(methodDesc, modality.getStppdbHarness().getTestHarness().stppdbRampValueControlId, userRampPeriod, ts, null, null, 0);
	        		
	        		rampChanged(methodDesc, ts);
				}
				
				modality.log(methodDesc, Modality.USER_RAMP_PERIOD_DESC + " changed to " + newUserRampPeriod + "ms");
				
				modality.getHarness().rampWaitSet();
	    	}
	    	else if (modality.getStage() == Modality.EXECUTE)
	    		modality.warning(methodDesc, Modality.USER_RAMP_PERIOD_DESC + " is already set to " + newUserRampPeriod);
		}
    }
    
    protected void newUserRampPeriodSet(String methodDesc)
    {
    	// Do nothing
    }
    
    public int getAutoRampMultiplier()
    {
        return autoRampMultiplier;   
    }
    
    public void setAutoRampMultiplier(String methodDesc, int newAutoRampMultiplier) throws SCException
    {
    	methodDesc += ".setAutoRampMultiplier(" + newAutoRampMultiplier + ")";
    	
    	modality.debug(methodDesc, "Current " + Modality.AUTO_RAMP_MULTIPLIER_DESC + ":[" + autoRampMultiplier + "]" + (newAutoRampMultiplier==autoRampMultiplier ? " - No change!":""));
    	
    	if (newAutoRampMultiplier != autoRampMultiplier)
    	{
    		autoRampMultiplier = newAutoRampMultiplier;
        	
			if (modality.getStage() == Modality.EXECUTE)
			{
        		int ts = (int)modality.getTest().estimatedEngineTime();
        		
        		newAutoRampMultiplierSet(methodDesc);
        		
        		modality.getStppdbHarness().controlChange(methodDesc, modality.getStppdbHarness().getTestHarness().stppdbRampValueControlId, autoRampMultiplier, ts, null, null, 0);
        		
        		rampChanged(methodDesc, ts);
			}

    		modality.log(methodDesc, Modality.AUTO_RAMP_MULTIPLIER_DESC + " changed to " + autoRampMultiplier);
        	
    		modality.getHarness().rampMultiplierSet();
    	}
    	else if (modality.getStage() == Modality.EXECUTE)
    		modality.warning(methodDesc, Modality.AUTO_RAMP_MULTIPLIER_DESC + " is already set to " + newAutoRampMultiplier);
    }
    
    protected void newAutoRampMultiplierSet(String methodDesc)
    {
    	// Do nothing
    }
    
    public void initialise(int initialValue)
    {
        rampTarget = initialValue;
        
        lastRampTimestamp = -1;
        
        recalculateRampPeriod = true;
    }
    
    public synchronized void setTarget(String methodDesc, int targetValue) throws SCException
    {
        if (targetValue != rampTarget)
        {
        	int rampStart = modality.getDrivingCntl();
        	
        	if (rampStart < 0)
        		rampStart = 0;
        	
        	rampTarget = targetValue;
        	
        	modality.debug(methodDesc, "Ramper target set to " + targetValue);
        	
            if (rampTarget != rampStart)
            {
            	rampUp = rampTarget > rampStart;
            	
            	String description = Modality.describeMode(Modality.NUMBER_MODE) + " set to " + rampTarget + " active users - " + (autoRamp?"Auto":"User") + "-Ramping " +  (rampUp?"up":"down") + " from " + rampStart + " - Period:" + (autoRamp?(((float)autoRampMultiplier/1000) + " * Response-Time"):(userRampPeriod+"ms"));
            	modality.printMessageNow(methodDesc, description);
            	stppdbControlChangeId = modality.getStppdbHarness().controlChange(methodDesc, modality.getStppdbHarness().getTestHarness().stppdbConcurrencyControlId, rampTarget, (int)modality.getTest().estimatedEngineTime(), description, STPPDB.SEGMENT_TYPE_TESTCOMPONENT_RAMP, STPPDB.SEGMENT_PRIORITY_RAMP);

            	newRampTargetSet(methodDesc);
                
                modality.getHarness().drivingCntlSet();
            }
            else
            	modality.warning(methodDesc, "Ramper target (" + targetValue + ") is already achieved");
        }
        else if (modality.getStage() == Modality.EXECUTE)
        	modality.warning(methodDesc, "Ramper target is already set to " + targetValue);
    }  
    
    protected void newRampTargetSet(String methodDesc)
    {
        if (!ramping)
        {
            ramping = true;
            
            rampThread = new Thread(rampergroup,this);
            rampThread.setName(getClass().getSimpleName() + "(" + modality.getNiceName() + ")");
            rampThread.start();
        }
    }
    
    public int getTarget()
    {
    	return rampTarget;
    }
    
    private void rampChanged(String methodDesc, int timestamp) throws SCException
    {
    	if (ramping)
    	{
    		recalculateRampPeriod = true;
    		
        	String description = Modality.describeMode(Modality.NUMBER_MODE) + " set to " + rampTarget + " active users - " + (autoRamp?"Auto":"User") + "-Ramping " +  (rampUp?"up":"down") + " from " + modality.getDrivingCntl() + " - Period:" + (autoRamp?(((float)autoRampMultiplier/1000) + " * Response-Time"):(userRampPeriod+"ms"));
        	modality.printMessageNow(methodDesc, description);
        	modality.getStppdbHarness().rampChanged(methodDesc, timestamp, description, STPPDB.SEGMENT_TYPE_TESTCOMPONENT_RAMP, STPPDB.SEGMENT_PRIORITY_RAMP, stppdbControlChangeId);
    	}
    }
    
    public void rampComplete(String methodDesc) throws SCException
    {
    	String description = Modality.describeMode(Modality.NUMBER_MODE) + " set to " + rampTarget + " active users - " + (autoRamp?"Auto":"User") + "-Ramp complete";
    	modality.printMessageNow(methodDesc, description);
    	modality.getStppdbHarness().rampChanged(methodDesc, (int)modality.getTest().estimatedEngineTime(), description, STPPDB.SEGMENT_TYPE_TESTCOMPONENT_STEADYSTATE_REQUESTED, STPPDB.SEGMENT_PRIORITY_TESTCOMPONENT, stppdbControlChangeId);
    }
    
	static ThreadGroup rampergroup = new ThreadGroup("Ramping Thread Group");         
        
    public void run()
    {
        long rampPeriod = Integer.MAX_VALUE;
        
        String methodDesc = "run()";
        
        recalculateRampPeriod = true;
		
        while (ramping)
        {
        	if (lastRampTimestamp > 0)
        	{
            	try
            	{
            		long TINY_SLEEP = 123; // ms
                	
            		if (autoRamp && ramping && modality.getLatestResponseTime() < 0)
            		{
                		modality.log(methodDesc, "Waiting for 1st response time...");
                		
	                	while (autoRamp && ramping && modality.getLatestResponseTime() < 0)
	                	{
	                		Thread.sleep(TINY_SLEEP);
	                		
	                		if (autoRamp && ramping && modality.getLatestResponseTime() >= 0)
	                			modality.log(methodDesc, "Received 1st response time - " + modality.getLatestResponseTime() + "ms");
	                	}
            		}
                		
                	if (ramping)
                	{
                		long elapsedTimeSinceLastRamp = 0;
                		
                		if (!(lastRampTimestamp > 0))
                			lastRampTimestamp = System.currentTimeMillis();
                		
	                	while(ramping && (elapsedTimeSinceLastRamp = System.currentTimeMillis() - lastRampTimestamp) <= rampPeriod)
	                	{
	                		if (recalculateRampPeriod)
	                		{
		                		if (autoRamp)
			                	{
			                		float rampMultiplier = (float)autoRampMultiplier/1000;
			                		
			                		int responseTime = modality.getLatestResponseTime();
				                	
				                	rampPeriod = (long)(responseTime * rampMultiplier);
				                	
				                	modality.verbose(methodDesc, Modality.describeRampMode(true) + "-Period:" + rampPeriod + "ms (Latest-Response-Time:" + responseTime + " * Multiplier:" + rampMultiplier + ")");
			                	}
			                	else
			                	{
			                		rampPeriod = userRampPeriod;
			                		
			                		modality.verbose(methodDesc, Modality.describeRampMode(false) + "-Period:" + rampPeriod + "ms");
			                	}
		                		
		                		recalculateRampPeriod = false;
	                		}
	                		
                        	if (rampPeriod > 0)
                        	{
                        		long remains = rampPeriod - elapsedTimeSinceLastRamp;
                        		
                        		if (remains > 0)
                        			Thread.sleep(remains < TINY_SLEEP ? remains : TINY_SLEEP);
                        	}
	                	}
                	}
            	}
                catch (InterruptedException e)
                {
                	modality.warning(methodDesc, "Ramper thread interrupted unexpectedly", e);
                	ramping = false;
                }
            }
        	
            if (ramping)
            	incrementNumberControl();
        }    

    	modality.getHarness().enableControls(true);
    }
    
    public boolean isRamping()
    {
        return ramping;
    }

    public synchronized void incrementNumberControl()
    {
        String methodDesc = "incrementNumberControl(" + (autoRamp?"Auto":"User") + "-Ramping " + (rampUp?"up":"down") + " to " + rampTarget + ")";
        
        int rampStart = modality.getDrivingCntl();
        
        int nextTarget = rampTarget;
        
        if (nextTarget != rampStart)
        {
	        if (rampUp)
	        {
	        	nextTarget = rampStart + 1;
	        	
	            if (nextTarget > rampTarget)
	            	nextTarget = rampTarget;
	        }
	        else
	        {
	        	nextTarget = rampStart - 1;
	            
	            if (nextTarget < rampTarget)
	            	nextTarget = rampTarget;
	        }
	   
	        lastRampTimestamp = System.currentTimeMillis();
	        
	        modality.getEventCoordinator().synchronisedControl(methodDesc, modality.getCntlVariableID(), nextTarget, modality);
        }
            
        if (nextTarget == rampTarget)
            ramping = false;
    }
        
    public void stop(String methodDesc)
    {
    	methodDesc += "::" + getClass().getSimpleName() + "(" + modality.getNiceName() + ").stop()";
    	
		ramping = false;
		
		if (rampThread != null && rampThread.isAlive())
		{
			long ts = System.currentTimeMillis();
			
			modality.debug(methodDesc, "Ramper thread clean-termination requested - Waiting for Ramper thread to terminate...");
			
			try
			{
				long WAIT_SECONDS = 5;
				
				rampThread.join(WAIT_SECONDS * 1000);
				
				if (rampThread.isAlive())
					modality.warning(methodDesc, "Ramper thread is still running " + WAIT_SECONDS + " seconds after requesting its clean-termination. Abandoning the wait.");
				else
				{
					rampThread = null;
					modality.verbose(methodDesc, "Ramper thread terminated cleanly " + (System.currentTimeMillis() - ts) + "ms after being requested to.");
				}
			}
			catch (InterruptedException e)
			{
				e.printStackTrace();
			}
		}
    }
}
