package com.scapatech.utils.vi;

public interface SessionedVariableInterface 
{
	public VariableGroup getRootVarGroup(int sessionId) throws Exception;
	
	public VariableGroup getVariableGroup(int sessionId, String variableGroupId) throws Exception;
	public Variable getVariable(int sessionId, String variableId) throws Exception;
	
	public Variables getChildVariables(int sessionId, VariableGroup group) throws Exception;
	
	public VariableGroups getChildVariableGroups(int sessionId, VariableGroup group) throws Exception;
		
	public VariableGroups getAncestorVariableGroups(int sessionId, Variable var) throws Exception;
	
	public VariableGroups getAncestorVariableGroups(int sessionId, VariableGroup varGroup) throws Exception;

	public Variable getFirstVariableByPath(int sessionId, NamePath path) throws Exception;
	
	public Variables getVariablesByPath(int sessionId, NamePath path) throws Exception;

	public void setVariable(int sessionId, Variable var) throws Exception;
		
	public void setVariables(int sessionId, Variables vars) throws Exception;	
	
	public void addVariableChangeListener(int sessionId, VariableChangeListener listener) throws Exception;
	
	public void removeVariableChangeListener(int sessionId, VariableChangeListener listener) throws Exception;
}
