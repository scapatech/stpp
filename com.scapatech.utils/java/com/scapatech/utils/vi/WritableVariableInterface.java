package com.scapatech.utils.vi;


public interface WritableVariableInterface extends VariableInterface {
	
	public void createVariableGroup(VariableGroup newGroup) throws Exception;
	public void createVariable(Variable newVariable) throws Exception;
	
	public void deleteVariableGroup(VariableGroup g) throws Exception;
	public void deleteVariableGroups(VariableGroups g) throws Exception;
	
	public void deleteVariable(Variable v) throws Exception;
	public void deleteVariables(Variables v) throws Exception;
}
