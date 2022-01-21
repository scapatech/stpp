package com.scapatech.utils.vi;


public interface VariableChangeListener 
{
	public void variableChanged(Variable var);
	public void variableGroupChanged(VariableGroup varGroup);
	public void variableValueChanged(Variable var);
}
