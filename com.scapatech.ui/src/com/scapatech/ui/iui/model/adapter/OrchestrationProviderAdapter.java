package com.scapatech.ui.iui.model.adapter;

import java.util.List;

import org.eclipse.gef.commands.CommandStack;
import org.eclipse.gef.commands.CommandStackListener;
import org.eclipse.ui.model.IWorkbenchAdapter;

import com.scapatech.utils.vi.VariableInterface;

public abstract class OrchestrationProviderAdapter implements IOrchestrationProvider, CommandStackListener
{
	protected CommandStack commandStack = new CommandStack();
	protected IWorkbenchAdapter workbenchAdapter;
	protected ChoreographyElement model = new ChoreographyElement();
	
	public CommandStack getCommandStack()
	{
		return commandStack;
	}
	
	public ChoreographyElement getModel()
	{
		return model;
	}
	
	public IWorkbenchAdapter getWorkbenchAdapter()
	{
		return workbenchAdapter;
	}
	
	public VariableInterface getVariableInterface(List selection)
	{
		try
		{
			return ((ChoreographableModelElement)selection.get(0)).getVariableInterface(this);
			//return new ChoreographableModelElementVariableInterface(this, selection);
		}
		catch (Exception e){}

		return null;
	}
}