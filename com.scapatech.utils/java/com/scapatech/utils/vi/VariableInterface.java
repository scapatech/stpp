package com.scapatech.utils.vi;

/**
 * A generic agent interface. An agent's functionality is split into:
 * 
 * 1) Agent Variables and Variable Groups : an agent exposes a set of variables, contained within hierarchical variable groups
 * that allow for the setting and querying of variables within the agent. The agent always exposes copies of such variables, and variables
 * can only be set through the set variable methods in the API. Methods are included to traverse the hierarchical variable group structure,
 * query variable groups for variables and to retrieve the root variable group.
 * 
 * 2) Data Buffering : An agent returns data through a primary and any number of secondary buffers. A primary buffers acts as the single buffer
 * where observations, tree descriptors and CBE logs are proxied to the workbench. Blocks in the primary buffer are stored as String fragments.
 * The secondary buffers are used to store copies of returned fragments for alternative use allowing the user to query the results
 * returned by a particular variable. The secondary buffers are optional.
 * 
 * @author George 
 *
 */
public interface VariableInterface 
{
	/**
	 * Return a copy of the root variable group
	 * @return the root variable group
	 */
	public VariableGroup getRootVarGroup() throws Exception;
	
	public VariableGroup getVariableGroup(String variableGroupId) throws Exception;
	public Variable getVariable(String variableId) throws Exception;
	
	/**
	 * Get copies of all the child variables of a particular variable group
	 * @param group the variable group whose child variables will be returned
	 * @return all the variable group's variables, or null if the group does not exist. 
	 */
	public Variables getChildVariables(VariableGroup group) throws Exception;
	
	/**
	 * Get copies of all the child variable groups of a particular variable group
	 * @param group the variable group whose child variable groups will be returned
	 * @return all the child variable groups, or null if the specified group does not exist. 
	 */	
	public VariableGroups getChildVariableGroups(VariableGroup group) throws Exception;
		
	/**
	 * Get the ancestor variable groups up to the root variable group of the variable specified
	 * @param var the variable whose ancestor variable group parents will be returned
	 * @return a list of variable groups
	 */
	public VariableGroups getAncestorVariableGroups(Variable var) throws Exception;
	
	/**
	 * Get the ancestor variable groups up to the root variable group of the variable group specified
	 * @param varGroup the variable group whose ancestor variable group parents will be returned
	 * @return a list of variable groups
	 */	
	public VariableGroups getAncestorVariableGroups(VariableGroup varGroup) throws Exception;

	// Regex Methods ///////////////////////////////////////////////////////////////////
	/**
	 * Get the first variable matched by the provided regular expression path. Variables are matched
	 * by their names, where tree path matches are separated by '|' symbols. The typical format of such an expression is
	 * <BR><BR>
	 * VGROUP NAME 1|VGROUP NAME 2|VGROUP NAME 3|VARIABLE NAME
	 * <BR><BR>
	 * 
	 * @param regexPath an expression that will be used to match variables and variable groups.
	 * @return the first variable matching the expression, or null if no match exists 
	 */ 
	public Variable getFirstVariableByPath(NamePath path) throws Exception;
	
	/**
	 * Get all the variables matched by the provided regular expression path. Variables are matched
	 * by their names, where tree path matches are separated by '|' symbols. The typical format of such an expression is
	 * <BR><BR>
	 * VGROUP NAME 1|VGROUP NAME 2|VGROUP NAME 3|VARIABLE NAME
	 * <BR><BR>
	 * 
	 * @param regexPath an expression that will be used to match variables and variable groups.
	 * @return the first variable matching the expression, or null if no match exists 
	 */ 
	public Variables getVariablesByPath(NamePath path) throws Exception;
				
	// Variable Sets ///////////////////////////////////////////////////////////////////
	/**
	 * Set the value of the variable in the agent. The provided variable must contain a new value and a valid variable ID.
	 * @param var the variable representing the internal agent variable that will be set
	 */
	public void setVariable(Variable var) throws Exception;
	
	/**
	 * Set the value of a set of variables in the agent. The provided variables must contain a new value and a valid variable 
	 * ID per variable.
	 * @param vars a list of variables representing the internal agent variables that will be set
	 */
	public void setVariables(Variables vars) throws Exception;	
	
	// Variable Change Listeners ///////////////////////////////////////////////////////
	/**
	 * Add a variable change listener to the agent. This listener will be notified of any changes to variables or variable groups.
	 * @param the listener to add
	 */
	public void addVariableChangeListener(VariableChangeListener listener) throws Exception;
	
	/**
	 * Remove a variable change listener
	 * @param listener the listener to remove
	 */
	public void removeVariableChangeListener(VariableChangeListener listener) throws Exception;
}
