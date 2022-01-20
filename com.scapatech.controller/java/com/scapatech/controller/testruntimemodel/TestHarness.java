package com.scapatech.controller.testruntimemodel;


import java.awt.Cursor;
import java.util.Hashtable;

import com.scapatech.controller.testruntimemodel.iface.IModalityHarness;
import com.scapatech.controller.testruntimemodel.iface.ITestHarness;
import com.scapatech.utils.logger.BaseFormattedLogger;
import com.scapatech.utils.logger.Logger;

public class TestHarness implements ITestHarness
{
	ScapaTest test;
	
	Hashtable<Modality, IModalityHarness> modalityHarnesses =  new Hashtable<Modality, IModalityHarness>();
	
	Logger logger = new BaseFormattedLogger();
	
	public TestHarness(Logger logger)
	{
		this.logger = logger;
	}
	
	public TestHarness(ScapaTest test, Logger logger)
	{
		this(logger);
		setTest(test);
	}
	
	public void setTest(ScapaTest test)
	{
		this.test = test;
	}
	
	public ScapaTest getTest()
	{
		return test;
	}

	public Logger getLogger()
	{
		return logger;
	}
	
	public String getTestCaseName()
	{
		return getTest().getTitle();
	}

	public void harness()
	{
		for (int i=0; i<test.getModalities().size(); i++)
			harness(test.getModality(i));
	}
	
	public void harness(Modality m)
	{
		m.setHarness(new ModalityHarness(this, m));
	}

	public void displayMessage(String title, String msg)
	{
		log(title, msg);
	}

	public int confirmMessage(String title, String msg)
	{
		log(title, msg);
		
		return 0;
	}

	public void setCursor(Cursor cursor){} 

	public boolean isAuto()
	{
		return false;
	}

	public String getRecentDirectory() 
	{
		return null;
	}

	public void setRecentDirectory(String dir) 
	{
	}

	public void lockStatusMessage(String msg) 
	{
	}

	public void setStatusMessage(String msg) 
	{
	}

	public void unlockStatusMessage() 
	{
	}

	public void logAutoFailure(String msg) 
	{
	}

	public void unconfirmedExit() 
	{
	}

	public void enableMenus(boolean enable) 
	{
	}
	
	public void enableAbort(boolean enable)
	{
	}

	public void showControls(boolean show) 
	{
	}
	
	public void setMode(String macroName, int mode)
	{
	}
	
	public void run()
	{
	}
	
	public void stop()
	{
	}

	public void pause()
	{
	}

	public void restart() 
	{
	}

	public void logAgents(boolean logAgents) 
	{
	}

	public void removeModality(Modality modality) 
	{
	}

	public void enableRun(boolean enable) 
	{
	}

	public void enableStop(boolean enable) 
	{
	}

	public void enableTrace(boolean enable) 
	{
	}

	public void enablePause(boolean enable) 
	{
	}

	public void enableRemove(boolean enable) 
	{
	}

	public void trace() 
	{
	}
	
	public void trace(boolean on, int count) 
	{
	}

	public void stopGraphing()
	{
	}

	public void tracingUpdated(boolean tracing, int count, long timestamp)
	{
	}

	public void setProfilingStatus() 
	{
	}

	public void prepareForCompilation()
	{
	}

	public void prepareForConfiguration() 
	{
	}
	
	public void initialisationCompleted(long timeStamp)
	{
		
	}
	
	public boolean isStopEnabled()
	{
		return false;
	}

	public void setWallTime(boolean wallTime) 
	{
	}

	public void clearMessages() 
	{
	}

	public void updateMessagePanel() 
	{
	}

	public void addModalityHarness(Modality modality, IModalityHarness modalityHarness) 
	{
		modalityHarnesses.put(modality, modalityHarness);
	}

	public IModalityHarness getModalityHarness(Modality modality) 
	{
		IModalityHarness modalityHarness = modalityHarnesses.get(modality);
		
		if (modalityHarness == null)
		{
			modality.setHarness(new ModalityHarness(this, modality));
			modalityHarnesses.put(modality, modality.getHarness());
		}
		
		return modalityHarness;
	}
	
	public void updateColors()
	{
	}
	
	public void enableControls(boolean enable)
	{
	}

	public void clearProfileMarkers()
	{
	}

	public void recreateGrids() 
	{
	}

	public long reallyGetTestStartOffset()
	{
		return 0;
	}
	
	public void showAbortDialog()
	{
	}
	
	public void hideAbortDialog()
	{
	}

	public void log(String methodDescription, String msg) 
	{
		try
		{
			getLogger().log(methodDescription, msg);
		}
		catch (Throwable t)
		{
			new BaseFormattedLogger().log(methodDescription, msg);
		}
	}

	public void error(String methodDescription, String msg)
	{
		try
		{
			getLogger().error(methodDescription, msg);
		}
		catch (Throwable t)
		{
			new BaseFormattedLogger().error(methodDescription, msg);
		}
	}

	public void error(String methodDescription, String msg, Throwable t)
	{
		try
		{
			getLogger().error(methodDescription, msg, t);
		}
		catch (Throwable tt)
		{
			new BaseFormattedLogger().error(methodDescription, msg, t);
		}
			
	}

	public void warning(String methodDescription, String msg) 
	{
		try
		{
			getLogger().warning(methodDescription, msg);
		}
		catch (Throwable t)
		{
			new BaseFormattedLogger().warning(methodDescription, msg);
		}
	}
	
	public void warning(String methodDescription, String msg, Throwable t) 
	{
		try
		{
			getLogger().warning(methodDescription, msg, t);
		}
		catch (Throwable tt)
		{
			new BaseFormattedLogger().warning(methodDescription, msg, t);
		}
		
	}

	public void verbose(String methodDescription, String msg)
	{
		try
		{
			getLogger().verbose(methodDescription, msg);
		}
		catch (Throwable t)
		{
			new BaseFormattedLogger().verbose(methodDescription, msg);
		}
	}

	public void verbose(String methodDescription, String msg, Throwable t)
	{
		try
		{
			getLogger().verbose(methodDescription, msg, t);
		}
		catch (Throwable tt)
		{
			new BaseFormattedLogger().verbose(methodDescription, msg, t);
		}
	}

	public void debug(String methodDescription, String msg)
	{
		try
		{
			getLogger().debug(methodDescription, msg);
		}
		catch (Throwable t)
		{
			new BaseFormattedLogger().debug(methodDescription, msg);
		}
	}

	public void debug(String methodDescription, String msg, Throwable t)
	{
		try
		{
			getLogger().debug(methodDescription, msg, t);
		}
		catch (Throwable tt)
		{
			new BaseFormattedLogger().debug(methodDescription, msg, t);
		}
	}

	public void setLogLevel(int logLevel) 
	{
		try
		{
			getLogger().setLogLevel(logLevel);
		}
		catch (Throwable tt){}
	}

	public int getLogLevel() 
	{
		try
		{
			return getLogger().getLogLevel();
		}
		catch (Throwable tt)
		{
			return new BaseFormattedLogger().getLogLevel();
		}
	}
	
	public void tlog(String methodDescription, String msg, int type)
	{
		try
		{
			getLogger().tlog(methodDescription, msg, type);
		}
		catch (Throwable tt)
		{
			new BaseFormattedLogger().tlog(methodDescription, msg, type);
		}
	}

	public void flog(String methodDescription, String msg)
	{
		try
		{
			getLogger().flog(methodDescription, msg);
		}
		catch (Throwable tt)
		{
			new BaseFormattedLogger().flog(methodDescription, msg);
		}
	}

}
