/*
 * Created on 27-Oct-2003
 *
 */
package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.invokerconfiguration;

/**
 * @author stefan
 */
public class InvokerConfigParam
{
	private boolean enabled = true;
	private String value = null;
	
	public InvokerConfigParam(boolean enabled, String value)
	{
		setEnabled(enabled);
		setValue(value);
	}
	
	public boolean getEnabled()
	{
		return enabled;
	}

	public void setEnabled(boolean enabled)
	{
		this.enabled = enabled;
	}
	
	public String getValue()
	{
		return value;
	}

	public void setValue(String value)
	{
		this.value = value;
	}
}
