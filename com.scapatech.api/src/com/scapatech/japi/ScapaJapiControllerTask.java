package com.scapatech.japi;

public class ScapaJapiControllerTask
{
	int id;
	
	ScapaJapiController controller;
	
	String seed = "";	// For an empty task the seed should be a connector id, otherwise it should be task xml
	
	protected ScapaJapiControllerTask(ScapaJapiController controller, String seed) throws ScapaJapiException
	{
		this.controller = controller;
		
		this.seed = seed;
	}
	
	protected int create() throws ScapaJapiException
	{
		return jniControllerTaskCreate();
	}
	private native int jniControllerTaskCreate() throws ScapaJapiException;
	
	protected int createEmpty() throws ScapaJapiException
	{
		return jniControllerTaskCreateEmpty();
	}
	private native int jniControllerTaskCreateEmpty() throws ScapaJapiException;

	public int destroy() throws ScapaJapiException
	{
		return jniControllerTaskDestroy();
	}
	private native int jniControllerTaskDestroy() throws ScapaJapiException;
	
	private int getControllerID()
	{
		return controller.getID();
	}
	
	private void setID(int id)
	{
		this.id = id;
	}
	
	public int getID()
	{
		return id;
	}

	private String getSeed()
	{
		return seed != null ? seed : "";
	}
	
	public synchronized String getConnector() throws ScapaJapiException
	{
		return jniControllerTaskGetConnector();
	}
	private native String jniControllerTaskGetConnector() throws ScapaJapiException;
	
	public synchronized String getBehaviour() throws ScapaJapiException
	{
		return jniControllerTaskGetBehaviour();
	}
	private native String jniControllerTaskGetBehaviour() throws ScapaJapiException;

	public synchronized int mediate(String mediator) throws ScapaJapiException
	{
		return jniControllerTaskMediate(mediator);
	}
	private native int jniControllerTaskMediate(String mediator) throws ScapaJapiException;

	public synchronized int addMediatorParameter(String mediator, String parameter) throws ScapaJapiException
	{
		return jniControllerTaskAddMediatorParameter(mediator, parameter);
	}
	private native int jniControllerTaskAddMediatorParameter(String mediator, String parameter) throws ScapaJapiException;
	
	public synchronized int replaceMediatorParameter(String mediator, String parameter, String replacement) throws ScapaJapiException
	{
		return jniControllerTaskReplaceMediatorParameter(mediator, parameter, replacement);
	}
	private native int jniControllerTaskReplaceMediatorParameter(String mediator, String parameter, String replacement) throws ScapaJapiException;

	public synchronized int removeMediatorParameter(String mediator, String parameter) throws ScapaJapiException
	{
		return jniControllerTaskRemoveMediatorParameter(mediator, parameter);
	}
	private native int jniControllerTaskRemoveMediatorParameter(String mediator, String parameter) throws ScapaJapiException;
	
	public synchronized int removeAllMediatorParameters(String mediator) throws ScapaJapiException
	{
		return jniControllerTaskRemoveAllMediatorParameters(mediator);
	}
	private native int jniControllerTaskRemoveAllMediatorParameters(String mediator) throws ScapaJapiException;

	public synchronized int resetMediatorParameters(String mediator) throws ScapaJapiException
	{
		return jniControllerTaskResetMediatorParameters(mediator);
	}
	private native int jniControllerTaskResetMediatorParameters(String mediator) throws ScapaJapiException;

	public boolean isMediatorUsingDefaultParameters(String mediator) throws ScapaJapiException
	{
		return jniControllerTaskUsingDefaultMediatorParameters(mediator) != 0;
	}
	private native int jniControllerTaskUsingDefaultMediatorParameters(String mediator) throws ScapaJapiException;

	public synchronized int getMediatorParametersCount(String mediator) throws ScapaJapiException
	{
		return jniControllerTaskGetMediatorParametersCount(mediator);
	}
	private native int jniControllerTaskGetMediatorParametersCount(String mediator) throws ScapaJapiException;

	public synchronized String getMediatorParameter(String mediator, int parameterIndex) throws ScapaJapiException
	{
		return jniControllerTaskGetMediatorParameter(mediator, parameterIndex);
	}
	private native String jniControllerTaskGetMediatorParameter(String mediator, int index) throws ScapaJapiException;
	
	public synchronized ScapaJapiControllerTaskMediation startMediation(String mediator) throws ScapaJapiException
	{
		return new ScapaJapiControllerTaskMediation(this, mediator);
	}
}
