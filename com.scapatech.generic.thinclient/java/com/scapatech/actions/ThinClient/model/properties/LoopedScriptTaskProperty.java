package com.scapatech.actions.ThinClient.model.properties;

import com.scapatech.actions.ThinClient.model.ThinClientTask;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.testeditor.models.testcomponent.taskproperties.TaskProperty;

public class LoopedScriptTaskProperty extends TaskProperty
{
	ThinClientTask tct;
	
	public LoopedScriptTaskProperty(ThinClientTask task)
	{
		super(null, null, null, null, true, null);
		tct = task;
	}
	
	public void setValue(String value) throws TEMInvalidTestException
	{
		tct.setLoopedScript(Boolean.parseBoolean(value));
	}
	
	public String getValue() throws TEMInvalidTestException
	{
		return Boolean.toString(tct.getLoopedScript());
	}
}
