package com.scapatech.testbench.model;

import java.util.List;

import org.eclipse.gef.commands.CommandStack;
import org.eclipse.swt.graphics.Image;

import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.utils.vi.VariableInterface;

public interface ITestbenchProvider
{
	public static final String[] extensions = new String[]{".task"};
	
	public TEMTestComponent getModel();
	
	public CommandStack getCommandStack();
	
	public Image getImage();
	
	public String getDescription();
	
	public String getShortDescription();
	
	public VariableInterface getVariableInterface(List selection);
}