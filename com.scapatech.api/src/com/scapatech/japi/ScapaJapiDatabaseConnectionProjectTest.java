package com.scapatech.japi;

public class ScapaJapiDatabaseConnectionProjectTest extends ScapaJapiDatabaseConnectionProject
{
	String testId;

	protected ScapaJapiDatabaseConnectionProjectTest(ScapaJapiController controller, String projectName, String testId) throws ScapaJapiException
	{
		super(controller, projectName);
		this.testId = testId;
	}
	
	protected int create() throws ScapaJapiException
	{
		return jniDatabaseConnect();
	}
	private native int jniDatabaseConnect() throws ScapaJapiException;
	
	public String getTestId()
	{
		return testId;
	}
}
