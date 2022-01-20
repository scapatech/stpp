package com.scapatech.japi;

public abstract class ScapaJapiDatabaseConnectionController extends ScapaJapiDatabaseConnection
{
	ScapaJapiController controller;

	protected ScapaJapiDatabaseConnectionController(ScapaJapiController controller) throws ScapaJapiException
	{
		this.controller = controller;
	}
	
	public int getControllerID()
	{
		return controller.getID();
	}
}
