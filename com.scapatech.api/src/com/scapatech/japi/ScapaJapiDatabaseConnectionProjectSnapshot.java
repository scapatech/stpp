package com.scapatech.japi;

public class ScapaJapiDatabaseConnectionProjectSnapshot extends ScapaJapiDatabaseConnectionProject
{
	String snapshotId;

	protected ScapaJapiDatabaseConnectionProjectSnapshot(ScapaJapiController controller, String projectName, String snapshotId) throws ScapaJapiException
	{
		super(controller, projectName);
		this.snapshotId = snapshotId;
	}
	
	protected int create() throws ScapaJapiException
	{
		return jniDatabaseConnect();
	}
	private native int jniDatabaseConnect() throws ScapaJapiException;
	
	public String getSnapshotId()
	{
		return snapshotId;
	}
}
