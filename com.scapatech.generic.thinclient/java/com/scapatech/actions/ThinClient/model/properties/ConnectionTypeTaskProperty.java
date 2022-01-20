package com.scapatech.actions.ThinClient.model.properties;

import com.scapatech.actions.ThinClient.model.ThinClientTask;
import com.scapatech.actions.ThinClient.taskui.ThinClientTaskUI;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.testeditor.models.testcomponent.taskproperties.TaskProperty;

public class ConnectionTypeTaskProperty extends TaskProperty 
{
	ThinClientTask tct;
	ThinClientTaskUI taskUI;
	
	public ConnectionTypeTaskProperty(ThinClientTask task, TEMData data, String gName, String pName, String pType)
	{
		super(data, gName, pName, pType, false, null);
		tct = task;
	}
	
	public void setTaskUI(ThinClientTaskUI taskUI)
	{
		this.taskUI = taskUI;
	}
	
	public void setValue(String value) throws TEMInvalidTestException
	{
		super.setValue(value);

		if (tct != null)
		{
			tct.setConnectionType(false);
			
			if (taskUI != null && !taskUI.isDisposed())
				taskUI.connectionTypeUpdated();
		}
	}
}
