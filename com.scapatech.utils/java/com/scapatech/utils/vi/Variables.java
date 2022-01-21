package com.scapatech.utils.vi;

public class Variables 
{
	private Variable [] variable = new Variable[0];
	
	public Variable [] getVariable()
	{
		return variable;
	}
	
	public void setVariable(Variable [] variables)
	{
		this.variable = variables;
	}
	
	public String toString()
	{
		StringBuffer buffer = new StringBuffer();
		for (int i=0; i<variable.length; i++)
		{
			buffer.append(variable[i].toString());
		}
		return buffer.toString();
	}
}
