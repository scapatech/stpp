package com.scapatech.japi;


public class ScapaJapiTestControllerComponent 
{
	ScapaJapiTestController parent;
	
	String name;
	String task; // Could be a file path string, or could be naked xml string
	
	int id;
	
	public ScapaJapiTestControllerComponent(ScapaJapiTestController parent, String name)
	{
		this.parent = parent;
		this.name = name;
	}
	
	public ScapaJapiTestControllerComponent(ScapaJapiTestController parent, String name, String task)
	{
		this.parent = parent;
		this.name = name;
		this.task = task;
	}

	public int getTestControllerID()
	{
		try
		{
			return parent.getID();
		}
		catch (Exception e){}
		
		return 0;
	}
	
	private void setID(int id)
	{
		this.id = id;
	}
	
	public int getID()
	{
		return id;
	}
	
	public String getName()
	{
		return name;
	}
	
	public String getTask()
	{
		return task;
	}
	
	public int connect() throws ScapaJapiException
	{
		return jniTestComponentGet(getName());
	}
	private native int jniTestComponentGet(String name) throws ScapaJapiException;

	public String getConnector() throws ScapaJapiException
	{
		return jniTestComponentGetConnector();
	}
	private native String jniTestComponentGetConnector() throws ScapaJapiException;
	
	public int getConfiguredPopulationSize() throws ScapaJapiException
	{
		return jniTestComponentConfigurationGetPopulationSize();
	}
	private native int jniTestComponentConfigurationGetPopulationSize() throws ScapaJapiException;

	public int getConfiguredPopulationExtra() throws ScapaJapiException
	{
		return jniTestComponentConfigurationGetPopulationExtra();
	}
	private native int jniTestComponentConfigurationGetPopulationExtra() throws ScapaJapiException;

	public int getConfiguredSimulatedWaitTime() throws ScapaJapiException
	{
		return jniTestComponentConfigurationGetSimulatedWaitTime();
	}
	private native int jniTestComponentConfigurationGetSimulatedWaitTime() throws ScapaJapiException;

	public boolean getConfiguredIsAutoRamp() throws ScapaJapiException
	{
		return jniTestComponentConfigurationGetIsAutoRamp() != 0;
	}
	private native int jniTestComponentConfigurationGetIsAutoRamp() throws ScapaJapiException;

	public int getConfiguredUserRampWait() throws ScapaJapiException
	{
		return jniTestComponentConfigurationGetUserRampWait();
	}
	private native int jniTestComponentConfigurationGetUserRampWait() throws ScapaJapiException;

	public int getConfiguredAutoRampMultiplier() throws ScapaJapiException
	{
		return jniTestComponentConfigurationGetAutoRampMultiplier();
	}
	private native int jniTestComponentConfigurationGetAutoRampMultiplier() throws ScapaJapiException;

	public int getConfiguredTaskSequentialPickerStartIndex() throws ScapaJapiException
	{
		return jniTestComponentConfigurationGetTaskSequentialPickerStartIndex();
	}
	private native int jniTestComponentConfigurationGetTaskSequentialPickerStartIndex() throws ScapaJapiException;
	

	public void configurePopulationSize(int populationSize) throws ScapaJapiException
	{
		jniTestComponentConfigurePopulationSize(populationSize);
	}
	private native int jniTestComponentConfigurePopulationSize(int populationSize) throws ScapaJapiException;

	public void configurePopulationExtra(int populationExtra) throws ScapaJapiException
	{
		jniTestComponentConfigurePopulationExtra(populationExtra);
	}
	private native int jniTestComponentConfigurePopulationExtra(int populationExtra) throws ScapaJapiException;

	public void configureDriveByConcurrency() throws ScapaJapiException
	{
		jniTestComponentConfigureDriveByConcurrency();
	}
	private native int jniTestComponentConfigureDriveByConcurrency() throws ScapaJapiException;

	public void configureDriveByThroughput() throws ScapaJapiException
	{
		jniTestComponentConfigureDriveByThroughput();
	}
	private native int jniTestComponentConfigureDriveByThroughput() throws ScapaJapiException;

	public void configureSimulatedWaitTime(int simulatedWaitTime) throws ScapaJapiException
	{
		jniTestComponentConfigureSimulatedWaitTime(simulatedWaitTime);
	}
	private native int jniTestComponentConfigureSimulatedWaitTime(int wait) throws ScapaJapiException;

	public void configureUserRamp(int userRampWait) throws ScapaJapiException
	{
		jniTestComponentConfigureUserRamp(userRampWait);
	}
	private native int jniTestComponentConfigureUserRamp(int userRampWait) throws ScapaJapiException;

	public void configureAutoRamp(float autoRampMultiplier) throws ScapaJapiException
	{
		jniTestComponentConfigureAutoRamp(autoRampMultiplier);
	}
	private native int jniTestComponentConfigureAutoRamp(float autoRampMultiplier) throws ScapaJapiException;

	public void configureTaskSequentialPickerStartIndex(int startIndex) throws ScapaJapiException
	{
		jniTestComponentConfigureTaskSequentialPickerStartIndex(startIndex);
	}
	private native int jniTestComponentConfigureTaskSequentialPickerStartIndex(int startIndex) throws ScapaJapiException;
	
	
	public void configureTaskEditSetVariants(String parameterName, String [] variants)
	{
		String SEP = "__SCAPAJAPI_LIST_SEP__";
		jniTestComponentConfigureTaskEditSetVariants(parameterName, ScapaJapi.stringArray2String(variants, SEP), SEP);
	}
	private native int jniTestComponentConfigureTaskEditSetVariants(String parameterName, String variantsList, String listSeparator);

	
	public void setDrivingConcurrency(int concurrency) throws ScapaJapiException
	{
		jniTestComponentSetDrivingConcurrency(concurrency);
	}
	private native int jniTestComponentSetDrivingConcurrency(int concurrency) throws ScapaJapiException;
	
	public void setDrivingPeriod(int period) throws ScapaJapiException
	{
		jniTestComponentSetDrivingPeriod(period);
	}
	private native int jniTestComponentSetDrivingPeriod(int period) throws ScapaJapiException;
	
	public void setSimulatedWaitTime(int wait) throws ScapaJapiException
	{
		jniTestComponentSetSimulatedWaitTime(wait);
	}
	private native int jniTestComponentSetSimulatedWaitTime(int wait) throws ScapaJapiException;
	
	public void setAutoRamp(boolean autoRamp) throws ScapaJapiException
	{
		jniTestComponentSetAutoRamp(autoRamp);
	}
	private native int jniTestComponentSetAutoRamp(boolean autoRamp) throws ScapaJapiException;
	
	public void setConcurrencyUserRampPeriod(int period) throws ScapaJapiException
	{
		jniTestComponentSetConcurrencyUserRampPeriod(period);
	}
	private native int jniTestComponentSetConcurrencyUserRampPeriod(int period) throws ScapaJapiException;

	public void setConcurrencyAutoRampMultiplier(float multiplier) throws ScapaJapiException
	{
		jniTestComponentSetConcurrencyAutoRampMultiplier(multiplier);
	}
	private native int jniTestComponentSetConcurrencyAutoRampMultiplier(float multiplier) throws ScapaJapiException;

	public void setScriptWaitMultiplier(float multiplier) throws ScapaJapiException
	{
		jniTestComponentSetScriptWaitMultiplier(multiplier);
	}
	private native int jniTestComponentSetScriptWaitMultiplier(float multiplier) throws ScapaJapiException;
	
	public void setDriveByConcurrency(boolean driveByConcurrency) throws ScapaJapiException
	{
		jniTestComponentSetDriveByConcurrency(driveByConcurrency);
	}
	private native int jniTestComponentSetDriveByConcurrency(boolean driveByConcurrency) throws ScapaJapiException;

	public int getDrivingConcurrency() throws ScapaJapiException
	{
		return jniTestComponentGetDrivingConcurrency();
	}
	private native int jniTestComponentGetDrivingConcurrency() throws ScapaJapiException;
	
	public int getDrivingPeriod() throws ScapaJapiException
	{
		return jniTestComponentGetDrivingPeriod();
	}
	private native int jniTestComponentGetDrivingPeriod() throws ScapaJapiException;
	
	public int getSimulatedWaitTime() throws ScapaJapiException
	{
		return jniTestComponentGetSimulatedWaitTime();
	}
	private native int jniTestComponentGetSimulatedWaitTime() throws ScapaJapiException;
	
	public boolean getAutoRamp() throws ScapaJapiException
	{
		return jniTestComponentGetAutoRamp() == 0 ? false : true;
	}
	private native int jniTestComponentGetAutoRamp() throws ScapaJapiException;

	public int getConcurrencyUserRampPeriod() throws ScapaJapiException
	{
		return jniTestComponentGetConcurrencyUserRampPeriod();
	}
	private native int jniTestComponentGetConcurrencyUserRampPeriod() throws ScapaJapiException;

	public float getConcurrencyAutoRampMultiplier() throws ScapaJapiException
	{
		return jniTestComponentGetConcurrencyAutoRampMultiplier();
	}
	private native float jniTestComponentGetConcurrencyAutoRampMultiplier() throws ScapaJapiException;

	public float getScriptWaitMultiplier() throws ScapaJapiException
	{
		return jniTestComponentGetScriptWaitMultiplier();
	}
	private native float jniTestComponentGetScriptWaitMultiplier() throws ScapaJapiException;
	
	public boolean getDriveByConcurrency() throws ScapaJapiException
	{
		return jniTestComponentGetDriveByConcurrency() == 0 ? false : true;
	}
	private native int jniTestComponentGetDriveByConcurrency() throws ScapaJapiException;
	
	public int getInitialiseSuccessCount() throws ScapaJapiException
	{
		return jniTestComponentGetInitialiseSuccessCount();
	}
	private native int jniTestComponentGetInitialiseSuccessCount() throws ScapaJapiException;

	public int getFinaliseSuccessCount() throws ScapaJapiException
	{
		return jniTestComponentGetFinaliseSuccessCount();
	}
	private native int jniTestComponentGetFinaliseSuccessCount() throws ScapaJapiException;
	

	public int startSegment(String segmentName) throws ScapaJapiException
	{
		return jniSegmentStart(segmentName);
	}
	private native int jniSegmentStart(String segmentName) throws ScapaJapiException;
	
	public int finishSegment(String segmentName) throws ScapaJapiException
	{
		return jniSegmentFinish(segmentName);
	}
	private native int jniSegmentFinish(String segmentName) throws ScapaJapiException;
	
	
	public int getLatestConcurrency(String timerName) throws ScapaJapiException
	{
		return jniTestComponentGetLatestConcurrency(timerName);
	}
	private native int jniTestComponentGetLatestConcurrency(String timerName) throws ScapaJapiException;
	
	public int getLatestIterations(String timerName) throws ScapaJapiException
	{
		return jniTestComponentGetLatestIterations(timerName);
	}
	private native int jniTestComponentGetLatestIterations(String timerName) throws ScapaJapiException;

	public long getLatestResponseTimeStamp(String timerName) throws ScapaJapiException
	{
		return jniTestComponentGetLatestResponseTimeStamp(timerName);
	}
	private native long jniTestComponentGetLatestResponseTimeStamp(String timerName) throws ScapaJapiException;

	public int getLatestResponseTime(String timerName) throws ScapaJapiException
	{
		return jniTestComponentGetLatestResponseTime(timerName);
	}
	private native int jniTestComponentGetLatestResponseTime(String timerName) throws ScapaJapiException;

	public int getLatestResponseWait(String timerName) throws ScapaJapiException
	{
		return jniTestComponentGetLatestResponseWait(timerName);
	}
	private native int jniTestComponentGetLatestResponseWait(String timerName) throws ScapaJapiException;

	public int getLatestResponseFails(String timerName) throws ScapaJapiException
	{
		return jniTestComponentGetLatestResponseFails(timerName);
	}
	private native int jniTestComponentGetLatestResponseFails(String timerName) throws ScapaJapiException;
	
	
	public float takeMeasurement(String timerName, String metric, String aggregation, String windowType, int windowSize, boolean enforceFullWindow) throws ScapaJapiException
	{
		return jniTestComponentTakeMeasurement(timerName, metric, aggregation, windowType, windowSize, enforceFullWindow?1:0);
	}
	private native float jniTestComponentTakeMeasurement(String timerName, String metric, String aggregation, String windowType, int windowSize, int enforceFullWindow) throws ScapaJapiException;

	public int awaitMeasurement(String timerName, String metric, String aggregation, String windowType, int windowSize, boolean enforceFullWindow, float threshold, boolean isUpperLimit, int timeout) throws ScapaJapiException
	{
		return jniTestComponentAwaitMeasurement(timerName, metric, aggregation, windowType, windowSize, enforceFullWindow?1:0, threshold, isUpperLimit?1:0, timeout);
	}
	private native int jniTestComponentAwaitMeasurement(String timerName, String metric, String aggregation, String windowType, int windowSize, int enforceFullWindow, float threshold, int isUpperLimit, int timeout) throws ScapaJapiException;

}
