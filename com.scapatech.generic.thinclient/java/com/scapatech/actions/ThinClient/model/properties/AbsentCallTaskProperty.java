package com.scapatech.actions.ThinClient.model.properties;

import com.scapatech.actions.ThinClient.model.ThinClientTask;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.testeditor.models.testcomponent.taskproperties.TaskProperty;

public class AbsentCallTaskProperty extends TaskProperty
{
	ThinClientTask tct;
	
	String procedureName;
	int argIndex;
	
	TEMData emptiness;
	
	public AbsentCallTaskProperty(ThinClientTask tct, String procedureName, int argIndex, String gName, String pName, String pType, String[] aliases, boolean customUI, RCCheckProperty autoQuoteControlProperty) 
	{
		super(null, gName, pName, pType, aliases, customUI, autoQuoteControlProperty);
		
		this.tct = tct;
		this.procedureName = procedureName;
		this.argIndex = argIndex;
	}
	
	public TEMData getData()
	{
		if (data == null)
			data = tct.getData(procedureName, argIndex);

		if (data == null)
		{
			if (emptiness == null)
			{
				emptiness = new TEMData(tct.getCall(tct.getStartupCallName()));
				emptiness.getIn().setValue(uiProperty.getTypedDefaultValue());
			}
			
			data = emptiness;
		}
		
		return super.getData();
	}
	
	public void setData(TEMData data)
	{
		super.setData(data);
	}
	
	public void setValue(String value) throws TEMInvalidTestException
	{
		if (getData() == emptiness)
		{
			tct.createCall(procedureName);
			data = tct.getData(procedureName, argIndex);
		}

		if (data != null)
			super.setValue(value);
	}
	
	public int getArgIndex()
	{
		return argIndex;
	}
	
	public String getProcedureName()
	{
		return procedureName;
	}
}
