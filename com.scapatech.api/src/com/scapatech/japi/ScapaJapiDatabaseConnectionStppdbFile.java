package com.scapatech.japi;

public class ScapaJapiDatabaseConnectionStppdbFile extends ScapaJapiDatabaseConnectionController
{
	String stppdbFilePath;

	protected ScapaJapiDatabaseConnectionStppdbFile(ScapaJapiController controller, String stppdbFilePath) throws ScapaJapiException
	{
		super(controller);
		this.stppdbFilePath = stppdbFilePath;
	}
	
	protected int create() throws ScapaJapiException
	{
		return jniDatabaseConnect();
	}
	private native int jniDatabaseConnect() throws ScapaJapiException;
	
	public String getStppdbFilePath()
	{
		return stppdbFilePath;
	}
}
