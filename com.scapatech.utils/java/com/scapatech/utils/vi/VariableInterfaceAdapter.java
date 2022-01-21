package com.scapatech.utils.vi;

public class VariableInterfaceAdapter implements VariableInterface
{
	static final String id = "variableInterfaceAdapter";
	
	static final VariableGroup defaultRoot = new VariableGroup(id, "", null, id);
	
	public VariableGroup getRootVarGroup() throws Exception
	{
		return defaultRoot;
	}
	
	public VariableGroup getVariableGroup(String variableGroupId) throws Exception
	{
		return variableGroupId.equals(getRootVarGroup().getGroupId()) ? getRootVarGroup() : null;
	}
	
	public Variable getVariable(String variableId) throws Exception
	{
		return null;
	}
	
	public Variables getChildVariables(VariableGroup group) throws Exception
	{
		return new Variables();
	}
	
	public VariableGroups getChildVariableGroups(VariableGroup group) throws Exception
	{
		return new VariableGroups();
	}
		
	public VariableGroups getAncestorVariableGroups(Variable var) throws Exception
	{
		return new VariableGroups();
	}
	
	public VariableGroups getAncestorVariableGroups(VariableGroup varGroup) throws Exception
	{
		return new VariableGroups();
	}

	public Variable getFirstVariableByPath(NamePath path) throws Exception
	{
		return null;
	}
	
	public Variables getVariablesByPath(NamePath path) throws Exception
	{
		return new Variables();
	}
				
	public void setVariable(Variable var) throws Exception
	{
	}
	
	public void setVariables(Variables vars) throws Exception
	{
	}
	
	public void addVariableChangeListener(VariableChangeListener listener) throws Exception
	{
	}
	
	public void removeVariableChangeListener(VariableChangeListener listener) throws Exception
	{
	}
}
