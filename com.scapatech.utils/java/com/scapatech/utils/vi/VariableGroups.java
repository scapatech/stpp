package com.scapatech.utils.vi;

public class VariableGroups 
{
	private VariableGroup [] variableGroup = new VariableGroup[0];
	
	public VariableGroup [] getVariableGroup()
	{
		return variableGroup;
	}
	
	public void setVariableGroup(VariableGroup [] groups)
	{
		this.variableGroup = groups;
	}
	
	public String toString()
	{
		StringBuffer buffer = new StringBuffer();
		for (int i=0; i<variableGroup.length; i++)
		{
			buffer.append(variableGroup[i].toString());
		}
		return buffer.toString();
	}
}
