package com.scapatech.controller.testruntimemodel.iface;

import java.awt.Cursor;

import com.scapatech.controller.testruntimemodel.Modality;
import com.scapatech.controller.testruntimemodel.ScapaTest;
import com.scapatech.utils.logger.Logger;

public interface ITestHarness extends Logger
{
	public ScapaTest getTest();
	
	public void setTest(ScapaTest test);
	
	public Logger getLogger();
	
	public String getTestCaseName();
	
	public void addModalityHarness(Modality modality, IModalityHarness modalityHarness);
	
	public IModalityHarness getModalityHarness(Modality modality);
	
	public void harness();
	
	public void harness(Modality m);
	
	public void displayMessage(String title, String msg);
	
	public int confirmMessage(String title, String msg);
	
	public void setCursor(Cursor cursor);
	
	public String getRecentDirectory();
	
	public void setRecentDirectory(String dir);
	
	public void prepareForCompilation();
	
	public void prepareForConfiguration();
	
	public void initialisationCompleted(long timeStamp);
	
	public void lockStatusMessage(String msg);
	
	public void setStatusMessage(String msg);
	
	public void unlockStatusMessage();
	
	public void logAutoFailure(String msg);
	
	public void logAgents(boolean logAgents);
	
	public void removeModality(Modality modality);
	
	public void run();
	
	public void stop();
	
	public void pause();
	
	public void restart();
	
	public void trace();
	
	public void trace(boolean on, int count);
	
	public void tracingUpdated(boolean tracing, int count, long timestamp);
	
	public void unconfirmedExit();
	
	public void enableMenus(boolean enable);
	
	public void enableRun(boolean enable);
	
	public void enableStop(boolean enable);
	
	public void enableTrace(boolean enable);
	
	public void enablePause(boolean enable);
	
	public void enableAbort(boolean enable);
	
	public void enableRemove(boolean enable);
	
	public void enableControls(boolean enable);
	
	public void showControls(boolean show);
	
	public void setProfilingStatus();
	
	public void clearProfileMarkers();
	
	public void setWallTime(boolean wallTime);
	
	public void stopGraphing();
	
	public boolean isStopEnabled();
	
	public void clearMessages();
	
	public void updateMessagePanel();
	
	public void updateColors();
	
	public void recreateGrids();
	
	public long reallyGetTestStartOffset();
	
	public void showAbortDialog();
	
	public void hideAbortDialog();
}
