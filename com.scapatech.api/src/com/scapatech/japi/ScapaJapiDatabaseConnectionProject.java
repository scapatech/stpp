package com.scapatech.japi;

public class ScapaJapiDatabaseConnectionProject extends ScapaJapiDatabaseConnectionController
{
	String projectName;

	protected ScapaJapiDatabaseConnectionProject(ScapaJapiController controller, String projectName) throws ScapaJapiException
	{
		super(controller);
		this.projectName = projectName;
	}
	
	protected int create() throws ScapaJapiException
	{
		return jniDatabaseConnect();
	}
	private native int jniDatabaseConnect() throws ScapaJapiException;
	
	public String getProjectName()
	{
		return projectName;
	}
}
