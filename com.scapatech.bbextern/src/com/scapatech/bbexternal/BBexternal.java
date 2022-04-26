package com.scapatech.bbexternal;

import java.awt.Component;
import java.awt.event.KeyEvent;

import abbot.tester.ComponentTester;
/**
 * Java interface to native bbexternal.dll
 * 
 * @author nathan
 * 
 * Revision History 
 * Aileen Rankin	March 2005	Fix to calls to mirror native code
 * 
 * 
 * Copyright(c) 2004-2005 Scapa Technologies Limited. All rights Reserved
 */
public class BBexternal 
{
	static
	{
		System.loadLibrary("bbexternal");
	}
	
    private static native int Start();
    private static native int AutoBeginLoop();
    private static native int AutoEndLoop(int retVal);
    private static native String GetLocalString(String sample, String group, String param, String string, int sz);
    private static native int ScriptMsg(String msg, int statVal, int time);
    private static native int SetVerdict(String verdict, String desc, String options);
    private static native int SetTimer(String name, String type);
    private static native int SetTimerClient(String name, String type);
    private static native int SetTimerTime(String name, int time, int wait);
    private static native int SetTimerTimeDS(String name, int time, int wait, String ds);
    private static native int Rendezvous(short id, int sleep);
    private static native int Wait(int delay);
    private static native int GetWaitMulti();
    private static native int ScreenDump(String fileLocation, String fileName, String Message);
    private static native int GetState();
    private static native int SetState(int state);
    private static native int Finish(int retVal);
    private static native int StopScript(String msg, int retVal);
    private static native int StopTest(String msg, int retVal);
    private static native int Logging(int logLevel);
    private static native int StillRunning();
    private static native int SetAutoTerminate(boolean autoTerminate);
    private static native int SetTimeout(int timeout);
    private static native String GetClientHostName();
    private static native int GetClientPID();
    private static native int GetClientAgentID();
    private static native int RunClientCommand(String cmd, boolean wait, int timeout);
    private static native int GetNamedStateInt(String stateName);
    private static native int SetNamedStateInt(String stateName, int stateValue);
    private static native String GetNamedStateStr(String stateName);
    private static native int SetNamedStateStr(String stateName, String stateValue);
    
    private static native int WinPerfCreateCounter(String perfobj, String counter, int type);
    private static native int WinPerfCreateInstance(String instance);
    private static native int WinPerfUpdateCounters();
    private static native int WinPerfSetCounterValue(int counterId, double value);
    private static native int WinPerfSetInstanceValue(int counterId, int instanceId, double value);
    private static native int WinPerfSampleValues();
    
    private static native int CreateTransportAgent();
    private static native int TransportAgentSetProperty(int agentId, String propName, String propValue);
    private static native int StartTransportAgent(int agentId, int port);
    private static native int StopTransportAgent(int agentId);
    
    private static native String Decrypt(String key, String encrypted);
    
    public static int ScapaStart()
    {
       	return Start();
    }

    public static int ScapaAutoBeginLoop()
    {    	
    	return AutoBeginLoop();
    }
    
    public static int ScapaAutoEndLoop(int retVal)
    {
       	return AutoEndLoop(retVal);
    }
    
    public static String ScapaGetLocalString(String sample, String group, String param, String string, int sz)
    {
        return GetLocalString(sample, group, param, string, sz);
    }
    
    public static void ScapaGeneralizeAbbotText(Component getLocalStringScapa, String sample, String group, String param, String string, int sz)
    {
    	ComponentTester tester = ComponentTester.getTester(getLocalStringScapa);
    	
    	String scGetLocalString = GetLocalString(sample, group, param, string, sz);    		
		tester.actionKeyString(getLocalStringScapa, scGetLocalString);
    }
    
    public static void ScapaGeneralizeAbbotKeyStrokes(Component getLocalStringScapa, String sample, String group, String param, String string, int sz)
    {
    	ComponentTester tester = ComponentTester.getTester(getLocalStringScapa);
    	String scGetLocalString = GetLocalString(sample, group, param, string, sz);
		int charCount = scGetLocalString.length();
		int currIndex=0, closeIndex=0;
		
		for(currIndex=0; currIndex<charCount;currIndex++)
		{
			if(scGetLocalString.charAt(currIndex)=='{')
			{
    			if((closeIndex= scGetLocalString.indexOf("}",currIndex))==-1)
    			{
    				//tester.actionKeyStroke(getLocalStringScapa,scGetLocalString.charAt(currIndex));
    				tester.actionKeyString("" + scGetLocalString.charAt(currIndex) + "");
    			}
    			else
    			{
    				String token = scGetLocalString.substring(currIndex+1,closeIndex);
    				if(token.equals("DOWN"))
    				{
    					tester.actionKeyStroke(KeyEvent.VK_DOWN);
    				}
    				else if(token.equals("UP"))
    				{
    					tester.actionKeyStroke(KeyEvent.VK_UP);
    				}
    				else if(token.equals("LEFT"))
    				{
    					tester.actionKeyStroke(KeyEvent.VK_LEFT);
    				}
    				else if(token.equals("RIGHT"))
    				{
    					tester.actionKeyStroke(KeyEvent.VK_RIGHT);
    				}
    				else if(token.equals("TAB"))
    				{
    					tester.actionKeyStroke(KeyEvent.VK_TAB);
    				}
    				else if(token.equals("RETURN"))
    				{
    					tester.actionKeyStroke(KeyEvent.VK_ENTER);
    				}
    				else if(token.equals("ENTER"))
    				{
    					tester.actionKeyStroke(KeyEvent.VK_ENTER);
    				}
    				else if(token.equals("SPACE"))
    				{
    					tester.actionKeyStroke(KeyEvent.VK_SPACE);
    				}
    				currIndex = closeIndex;
    			}
			}
			else
			{
				//tester.actionKeyStroke(getLocalStringScapa,scGetLocalString.charAt(currIndex));
				tester.actionKeyString("" + scGetLocalString.charAt(currIndex) + "");
			}
		}
    }
    
    public static int ScapaMsg(String msg)
    {
     	int statVal = 0;
    	int time = 0;
    	
    	return ScriptMsg(msg, statVal, time);
    }
    
    public static int ScapaMsg2(String msg)
    {
    	int statVal = 100;
    	int time = 1;
    	
    	return ScriptMsg(msg, statVal, time);
    }
    
    public static int ScapaMsgStatus(String msg, int statVal)
    {
    	int time = 0;
    	return ScriptMsg(msg, statVal, time);
    }
    
    public static int ScapaMsgStatus2(String msg, int statVal)
    {
    	int time = 1;
    	statVal += 100;
     	return ScriptMsg(msg, statVal, time);
    }
    
    public static int ScapaSetVerdict(String verdict, String desc, String options)
    {
     	return SetVerdict(verdict, desc, options);
    }
    
    public static int ScapaTimer(String name, String type)
    {
    	return SetTimer(name, type);
    }
    
    public static int ScapaSetTimerClient(String name, String type)
    {
        return SetTimerClient(name, type);
    }
    
    public static int ScapaSetTimer(String name, int time, int wait)
    {
    	return SetTimerTime(name, time, wait);
    }
    
    public static int ScapaSetTimerDS(String name, int time, int wait, String ds)
    {
    	return SetTimerTimeDS(name, time, wait, ds);
    }

    public static int ScapaRendevous(int sleep)
    {
       	return Rendezvous((short)1, sleep);
    }
    
    public static int ScapaSleep(int delay)
    {
    	return Wait(delay);
    }
    
    public static int ScapaGetWaitMulti()
    {
    	return GetWaitMulti();
    }
    
    public static int ScapaScreenDump(String fileLocation, String fileName, String Message)
    {
    	return ScreenDump(fileLocation, fileName, Message);
    } 

    public static int ScapaGetState()
    {
     	return GetState();
    }
    
    public static int ScapaSetState(int state)
    {
     	return SetState(state);
    }
    
    public static int ScapaFinish(int retVal)
    {
    	return Finish(retVal);
    }
    
    public static int ScapaStopScript(String msg, int retVal)
    {
        return StopScript(msg, retVal);
    }
    
    public static int ScapaStopTest(String msg, int retVal)
    {
        return StopTest(msg, retVal);
    }
    
    public static int ScapaLogging(int logLevel)
    {
    	return Logging(logLevel);
    }
    
    public static boolean ScapaStillRunning()
    {
    	return StillRunning() != 0;
    }

    public static int ScapaSetAutoTerminate(boolean at)
    {
    	return SetAutoTerminate(at);
    }

    public static int ScapaSetTimeout(int timeout)
    {
    	return SetTimeout(timeout);
    }
    
    public static String ScapaGetClientHostName()
    {    	
    	return GetClientHostName();
    }
    
    public static int ScapaGetClientPID()
    {    	
    	return GetClientPID();
    }

    public static int ScapaGetClientAgentID()
    {    	
    	return GetClientAgentID();
    }

    public static int ScapaRunClientCommand(String command, boolean wait, int timeout)
    {    	
    	return RunClientCommand(command, wait, timeout);
    }

    public static int ScapaGetNamedStateInt(String stateName)
	{
		return GetNamedStateInt(stateName);
	}
	
	public static int ScapaSetNamedStateInt(String stateName, int stateValue)
	{
		return SetNamedStateInt(stateName, stateValue);
	}
	
    public static String ScapaGetNamedStateStr(String stateName)
    {
    	return GetNamedStateStr(stateName);
    }
	
    public static int ScapaSetNamedStateStr(String stateName, String stateValue)
    {
    	return SetNamedStateStr(stateName, stateValue);
    }
    
    public static int ScapaWinPerfCreateCounter(String perfobj, String counter, int type)
    {
    	return WinPerfCreateCounter(perfobj, counter, type);
    }
    
    public static int ScapaWinPerfCreateInstance(String instance)
    {
    	return WinPerfCreateInstance(instance);
    }
    
    public static int ScapaWinPerfUpdateCounters()
    {
    	return WinPerfUpdateCounters();
    }
    
    public static int ScapaWinPerfSetCounterValue(int counterId, double value)
    {
    	return WinPerfSetCounterValue(counterId, value);
    }

    public static int ScapaWinPerfSetInstanceValue(int counterId, int instanceId, double value)
    {
    	return WinPerfSetInstanceValue(counterId, instanceId, value);
    }

    public static int ScapaWinPerfSampleValues()
    {
    	return WinPerfSampleValues();
    }

    public static int ScapaCreateTransportAgent()
    {
    	return CreateTransportAgent();
    }
    
    public static int ScapaTransportAgentSetProperty(int agentId, String propName, String propValue)
    {
    	return TransportAgentSetProperty(agentId, propName, propValue);
    }

    public static int ScapaStartTransportAgent(int agentId, int port)
    {
    	return StartTransportAgent(agentId, port);
    }

    public static int ScapaStopTransportAgent(int agentId)
    {
    	return StopTransportAgent(agentId);
    }
    
    public static String ScapaDecrypt(String key, String encrypted)
    {
    	return Decrypt(key, encrypted);
    }
}
