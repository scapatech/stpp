package com.scapatech.testbench.model;

import java.util.List;

import org.eclipse.gef.commands.CommandStack;
import org.eclipse.gef.commands.CommandStackListener;

import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.testeditor.models.dirtiable.IDirtiable;
import com.scapatech.utils.vi.VariableInterface;

public abstract class TestbenchProviderAdapter implements ITestbenchProvider, CommandStackListener, IDirtiable
{
	protected CommandStack commandStack = new CommandStack();
	protected TEMTestComponent model;
	
	public CommandStack getCommandStack()
	{
		return commandStack;
	}
	
	public TEMTestComponent getModel()
	{
		return model;
	}
	
	public VariableInterface getVariableInterface(List selection)
	{
		return null;
	}
	
	public void markDirty(){};
	
	public void clearDirty(){};
	
	public boolean isDirty()
	{
		return true;
	}
}