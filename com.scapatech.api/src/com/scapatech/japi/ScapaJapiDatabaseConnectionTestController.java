package com.scapatech.japi;

public class ScapaJapiDatabaseConnectionTestController extends ScapaJapiDatabaseConnection
{
	ScapaJapiTestController testController;

	protected ScapaJapiDatabaseConnectionTestController(ScapaJapiTestController testController) throws ScapaJapiException
	{
		this.testController = testController;
	}
	
	protected int create() throws ScapaJapiException
	{
		return jniDatabaseConnect();
	}
	private native int jniDatabaseConnect() throws ScapaJapiException;
	
	public int getTestControllerID()
	{
		return testController.getID();
	}
}
