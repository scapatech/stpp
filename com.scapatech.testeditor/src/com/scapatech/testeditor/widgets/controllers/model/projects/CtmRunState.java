package com.scapatech.testeditor.widgets.controllers.model.projects;

public class CtmRunState
{
	public static final int START_TIME 			= 0;
	public static final int LAST_UPDATE_TIME	= 1;
	public static final int INI_START_TIME 		= 2;
	public static final int INI_FINISH_TIME		= 3;
	public static final int STOP_TIME 			= 4;
	public static final int ABORT_TIME 			= 5;
	public static final int FIN_START_TIME 		= 6;
	public static final int FIN_FINISH_TIME 	= 7;

	public String runGuid;
	public String parentRunGuid;
	public String name;
	public long [] times = new long[8];
	public int testControllerPort;
	public boolean dataComplete;
	public int maxAgentId;
	public int maxIteration;
	
	public static CtmRunState copy(CtmRunState runState)
	{
		CtmRunState newRunState = null;
		
		if (runState != null)
		{
			newRunState = new CtmRunState();
			newRunState.runGuid = runState.runGuid;
			newRunState.parentRunGuid = runState.parentRunGuid;
			newRunState.name = runState.name;
			newRunState.testControllerPort = runState.testControllerPort;
			newRunState.dataComplete = runState.dataComplete;
	
			for (int i=0; i<newRunState.times.length; i++)
				newRunState.times[i] = runState.times[i];
			
			newRunState.maxAgentId = runState.maxAgentId;
			newRunState.maxIteration = runState.maxIteration;
		}
		
		return newRunState;
	}
	
	public boolean equalsRunState(CtmRunState runState, boolean ignoreLastUpdateTime)
	{
		int i = 0;
		while (i < times.length && ((ignoreLastUpdateTime && i == LAST_UPDATE_TIME) || runState.times[i] == times[i]))
			i++;
		
		if (i == times.length)
			if (runState.testControllerPort == testControllerPort)
				if (runState.dataComplete == dataComplete)
					if (runState.name.equals(name))
						return true;
		
		return false;
	}
	
	public void debug(String title)
	{
		System.out.println("\n" + title);
		System.out.println("Start:\t\t" + times[0]);
		System.out.println("LastUpdate:\t" + times[1]);
		System.out.println("IniStart:\t" + times[2]);
		System.out.println("IniFinish:\t" + times[3]);
		System.out.println("Stop:\t\t" + times[4]);
		System.out.println("Abort:\t\t" + times[5]);
		System.out.println("FinStart:\t" + times[6]);
		System.out.println("FinFinish:\t" + times[7]);
		System.out.println("Port:\t\t" + testControllerPort);
		System.out.println("DataComplete:\t" + dataComplete);
	}
}

