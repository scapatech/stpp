package com.scapatech.controller.testcontroller;

import com.scapatech.controller.SCException;
import com.scapatech.controller.testruntimemodel.Modality;

public class STCEdgeFinder implements Runnable
{
	static final int PERIOD = 5000;
	static final int BUCKETS = 10;
	
	static final int INIT_CONCURRENCY = 50;
	static final int INIT_THINKTIME = 500;
	static final int MIN_THINKTIME = 500;

	static final int MIN_QLEN_HEALTH = 70;
	static final int MIN_CONC_HEALTH = 90;

	static final int MAX_QUEUELEN_SCORE = 5;
	static final int SMALL_SLEEP = 200;
	
	STCEventCoordinator eventCoordinator;
	STCTest test;
	Modality modality;
	
	int maxConcurrency = 0;
	int drvConcurrency = -1;
	int drvThinkTime = -1; 
	
	public STCEdgeFinder(STCEventCoordinator eventCoordinator)
	{
		this.eventCoordinator = eventCoordinator;
		test = eventCoordinator.getTest();
		modality = test.getModality(0);
	}
	
	public void run()
	{
		String methodDesc = "run()";
		
		int index = 0;
    	int [] qlens = new int[BUCKETS];
    	int [] concurrencyHealths = new int[BUCKETS];
    	int [] changePercents = new int[BUCKETS];
    	
    	float qlenScore = 0;
    	float maxQLenScore = BUCKETS * MAX_QUEUELEN_SCORE;
    	float concScore = 0;
    	int slept = 0;
    	int drivingCntl = 0;
    	int activeTasks = 0;
    	int changePercent = 0;
    	int concDiff = 0;
    	int qlenDiff = 0;
    	int diff = 0;
    	boolean stable = false;
    	float stabilityScore = 0;
    	
		maxConcurrency = modality.getInitialiseSuccessCount();
		for (int i=0; i<BUCKETS; i++)
		{
			qlens[i] = 0;
			concurrencyHealths[i] = 100;
			changePercents[i] = 1;
		}

		try
		{
    		while (!stable && test.isRunning())
    		{
    			if (test.isInExecuteStage())
    			{
	    			qlens[index] = eventCoordinator.getNotificationQueueSize();
	    			
	    			drivingCntl = modality.getDrivingCntl();
	    			activeTasks = modality.getActiveTasks();
	    			concurrencyHealths[index] = drivingCntl == 0 ? 100 : ((int)(((float)modality.getActiveTasks()/modality.getDrivingCntl()) * 100)); 
	    			
	    			qlenScore = 0;
	    			concScore = 0;
	    			stabilityScore = 0;
	    			
	    			int orderIndex = index;
	    			int q = 0;
	    			
	    			for (int i=0; i<BUCKETS; i++)
	    			{
	    				if (orderIndex >= BUCKETS)
	    					orderIndex = 0;
	    				
	    				q = qlens[orderIndex];
	    				
	    				qlenScore += q == 0 ? 0 : (q < 100 ? 1 : (q < 500 ? 2 : (q < 2000 ? 3 : (q < 10000 ? 4 : MAX_QUEUELEN_SCORE))));
	    				concScore += concurrencyHealths[orderIndex];
	    				stabilityScore += Math.abs(changePercents[orderIndex]);
	    				
	    				orderIndex++;
	    			}

	    			stable = stabilityScore <= 1;
	    					
	    			if (!stable)
	    			{
		    			qlenScore = maxQLenScore - qlenScore;
		    			qlenScore = 100 * (qlenScore / maxQLenScore);
		    			concScore = concScore/BUCKETS;
		    			
		    			changePercent = 0;
		    			
		    			concDiff = (int)concScore - MIN_CONC_HEALTH;
		    			qlenDiff = (int)qlenScore - MIN_QLEN_HEALTH;
		    			
		    			boolean driveByConc = true;
		    			
		    			if (qlenDiff <= 0)
		    			{
		    				diff = qlenDiff;
		    				driveByConc = false;
		    			}
		    			else if (concDiff > 0 && qlenDiff > 0)
		    			{
		    				if (qlenDiff < concDiff)
		    				{
		    					diff = qlenDiff;
		    					driveByConc = false;
		    				}
		    				else
		    					diff = concDiff;
		    			}
		    			else
		    				diff = concDiff;
		    			
	    				if (diff > 1)
	    					changePercent = diff >= 3 ? diff/3 : 1;
	    				else if (diff < 1)
	    					changePercent = diff <= 3 ? diff/3 : -1;

	    				changePercents[index] = changePercent;

	    				eventCoordinator.warning(methodDesc, "QLen: " + qlens[index] + ", QHealth: " + (int)qlenScore + "%, Conc: " + activeTasks + "/" + drivingCntl + ", ConcHealth: " + (int)concScore +  "%, Sleep: " + modality.getThinkTime() + "ms - " + (changePercent==0?"No-Change": ((changePercent < 0 ? "Decrease":"Increase") + "-Load: " + Math.abs(changePercent) + "% - DriveBy:" + (driveByConc?"CONC":"QLEN"))) + ", Stability: " + stabilityScore);
	    				
		    			if (changePercent != 0)
		    				changeLoad(methodDesc, changePercent);
		    			
		    			index = index == (BUCKETS - 1) ? 0 : (index+1);
		    			
		    			slept = 0;
		    			while(test.isRunning() && slept <  PERIOD)
		    			{
		    				Thread.sleep(SMALL_SLEEP);
		    				slept += SMALL_SLEEP;
		    			}
	    			}
	    			else
	    			{
	    				eventCoordinator.warning(methodDesc, "Stablity Achieved");
	    				
	    				test.stop(methodDesc, false);
	    			}
    			}
    		}
		}
		catch (Exception e)
		{
			eventCoordinator.error(methodDesc, "", e);
		}
	}
	
    void changeLoad(String methodDesc, int percent)
    {
    	methodDesc = methodDesc + ".changeLoad(" + percent + "%)";
    	
		try
		{
        	if (drvConcurrency == -1)
        	{
        		// Initial Load
        		modality.setDriveMode(methodDesc, Modality.NUMBER_MODE);
        		modality.setThinkTime(methodDesc, drvThinkTime = INIT_THINKTIME);
        		modality.setDriveControl(methodDesc, drvConcurrency = INIT_CONCURRENCY);
        		
        		int total = 0;
        		while ((modality.getActiveTasks()) < drvConcurrency && total < 30000)
        		{
        			try {Thread.sleep(1000);}catch(Exception e) {}
        			total += 1000;
        		}
        	}
        	else
        	{
        		if (drvThinkTime > MIN_THINKTIME)
        		{	
        			int diff = (int)(((float)percent * drvThinkTime)/100);
        			if (diff == 0)
        				diff = percent > 0 ? 1 : -1;

        			int newThinkTime = drvThinkTime - diff;
        			
        			if (newThinkTime != drvThinkTime)
        			{
        				if (newThinkTime < MIN_THINKTIME)
        					newThinkTime = MIN_THINKTIME;
        				
        				modality.setThinkTime(methodDesc, newThinkTime);
		        		
        				drvThinkTime = newThinkTime;
        			}
        		}
        		else if (drvConcurrency < maxConcurrency)
        		{
        			int diff = (int)(((float)percent * drvConcurrency)/100);
        			if (diff == 0)
        				diff = percent > 0 ? 1 : -1;
        			
        			int newConcurrency = drvConcurrency + diff;
        			
        			if (newConcurrency != drvConcurrency)
        			{
	        			if (newConcurrency > maxConcurrency)
	        				newConcurrency = maxConcurrency;
	        			else if (newConcurrency < 0)
	        				newConcurrency = 0;
	        			
	        			modality.setDriveControl(methodDesc, newConcurrency);
	        		
        				drvConcurrency = newConcurrency;
        			}
        		}
        	}
    	}
		catch (SCException e)
		{
			eventCoordinator.error(methodDesc, "", e);
		}
    }
}