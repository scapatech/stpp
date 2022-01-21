package com.scapatech.ui.iui.model.adapter;

public class ChoreographyVariableInterface extends ChoreographableModelElementVariableInterface
{
	public ChoreographyVariableInterface(IOrchestrationProvider provider, ChoreographyElement element) throws Exception
	{
		super(provider, element);
		
		getRootVarGroup().setName(provider.getDescription());
		getRootVarGroup().setDescription(provider.getDescription());
		getRootVarGroup().setGroupId(getRootVarGroupID(getRootVarGroup().getName()));
	}
}
