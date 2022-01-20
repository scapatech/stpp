package com.scapatech.controller.testruntimemodel.iface;

public interface IModalityHarness
{
	public void setName(String name);
	
	public void setPopulationSize();
	
	public void setArtificialUserLimit();
	
	public void lockScale(int metric, boolean max, boolean lock);

	public void setThroughputUnits(int oldUnits, int throughputUnits);
	
	public void prepareForConfiguration();

	public void metricUpdated(int metric, long timeStamp, float value, boolean fake);

	public void updateUsercountIndicator(double value);

	public void updateUsercountText(double value);

	public void updateInitFailsIndicator(double value);

	public void updateResponseTimeIndicator(float value);

	public void prepareForCompilation();

	public void prepareForInitialisation();

	public void initialisationFailure();

	public void initialisationCompleted();

	public void prepareForFinalisation();

	public void initiateFinalisation();

	public void toggleCompleted();

	public void enableControls(boolean enable);

	public void prepareToToggle();

	public void toggleMode();

	public int getDrivingMetricValue();

	public void drivingCntlSet();
	
	public void autoRampSet();
	
	public void rampWaitSet();
	
	public void rampMultiplierSet();
	
	public void thinkTimeSet();
	
	public void waitMultiplierSet();
	
	public void autoresonateSet();
	
	public void bandwidthSet();
 }
