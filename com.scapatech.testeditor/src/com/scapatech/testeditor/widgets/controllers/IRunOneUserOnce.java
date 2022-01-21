package com.scapatech.testeditor.widgets.controllers;

import com.scapatech.japi.ScapaJapi;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;

/*
 * An interface implemented by both <code>CtmTest</code> and <code>CtmSnapshot</code> so that <code>ROUOConfigWidget</code> can work for both. 
 */

public interface IRunOneUserOnce
{
	public int getWaitTime();
	
	public int getComponentWaitTime();
	
	public void setWaitTime(int waitTime);
	
	public void setComponentWaitTime(int waitTime);
	
	public String getEngineHost();
	
	public void setEngineHost(String host);
	
	public int getEnginePort();
	
	public void setEnginePort(int port);
	
	public int getLogLevel();
	
	public void setLogLevel(int logLevel);
	
	public String getResultsDb();
	
	public void setResultsDb(String resultsDbId);
	
	public ScapaJapiController getScapaJapiController() throws ScapaJapiException;
	
	public ScapaJapi scapaapi();
	
	public CtmController getCtmController();
}
