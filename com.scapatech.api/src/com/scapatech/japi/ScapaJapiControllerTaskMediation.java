package com.scapatech.japi;

public class ScapaJapiControllerTaskMediation
{
	int id;
	
	ScapaJapiControllerTask task;
	
	protected ScapaJapiControllerTaskMediation(ScapaJapiControllerTask task, String mediatorId) throws ScapaJapiException
	{
		this.task = task;
		
		start(mediatorId);
	}
	
	protected int start(String mediatorId) throws ScapaJapiException
	{
		return jniControllerTaskMediationCreateAndStart(mediatorId);
	}
	private native int jniControllerTaskMediationCreateAndStart(String mediatorId) throws ScapaJapiException;
	
	public int destroy() throws ScapaJapiException
	{
		return jniControllerTaskMediationDestroy();
	}
	private native int jniControllerTaskMediationDestroy() throws ScapaJapiException;

	public int stop() throws ScapaJapiException
	{
		return jniControllerTaskMediationStop();
	}
	private native int jniControllerTaskMediationStop() throws ScapaJapiException;
	
	public int abort() throws ScapaJapiException
	{
		return jniControllerTaskMediationAbort();
	}
	private native int jniControllerTaskMediationAbort() throws ScapaJapiException;

	public boolean isRunning() throws ScapaJapiException
	{
		return jniControllerTaskMediationIsRunning() != 0;
	}
	private native int jniControllerTaskMediationIsRunning() throws ScapaJapiException;

	public boolean isCompleted() throws ScapaJapiException
	{
		return jniControllerTaskMediationIsCompleted() != 0;
	}
	private native int jniControllerTaskMediationIsCompleted() throws ScapaJapiException;
	
	public boolean isSuccess() throws ScapaJapiException
	{
		return jniControllerTaskMediationIsSuccess() != 0;
	}
	private native int jniControllerTaskMediationIsSuccess() throws ScapaJapiException;

	public boolean isEffective() throws ScapaJapiException
	{
		return jniControllerTaskMediationIsEffective() != 0;
	}
	private native int jniControllerTaskMediationIsEffective() throws ScapaJapiException;

	public int getStatusMessageCount() throws ScapaJapiException
	{
		return jniControllerTaskMediationGetStatusMessageCount();
	}
	private native int jniControllerTaskMediationGetStatusMessageCount() throws ScapaJapiException;
	
	public String getStatusMessages(int startIndex, int count) throws ScapaJapiException
	{
		return jniControllerTaskMediationGetStatusMessages(startIndex, count);
	}
	private native String jniControllerTaskMediationGetStatusMessages(int startIndex, int count) throws ScapaJapiException;
	
	public int startTimer(String timerName) throws ScapaJapiException
	{
		return jniControllerTaskMediationTimerStart(timerName);
	}
	private native int jniControllerTaskMediationTimerStart(String timerName) throws ScapaJapiException;

	public int stopTimer(String timerName) throws ScapaJapiException
	{
		return jniControllerTaskMediationTimerStop(timerName);
	}
	private native int jniControllerTaskMediationTimerStop(String timerName) throws ScapaJapiException;

	private int getTaskID()
	{
		return task.getID();
	}
	
	private void setID(int id)
	{
		this.id = id;
	}
	
	public int getID()
	{
		return id;
	}
}
