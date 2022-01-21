package com.scapatech.testeditor.widgets.controllers.mediation;

public interface IMediationHarness
{
	public void display(String msg);
	
	public void mediationStarted(boolean stoppable);
	
	public void mediationStopped();
	
	public void mediationAborted();
	
	public void mediationCompleted(boolean ok);
}
