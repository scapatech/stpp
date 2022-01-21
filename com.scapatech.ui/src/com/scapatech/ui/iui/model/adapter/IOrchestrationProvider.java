package com.scapatech.ui.iui.model.adapter;

import java.util.List;

import org.eclipse.gef.commands.CommandStack;
import org.eclipse.gef.palette.PaletteRoot;
import org.eclipse.swt.graphics.Image;
import org.eclipse.ui.model.IWorkbenchAdapter;

import com.scapatech.utils.vi.VariableInterface;

public interface IOrchestrationProvider
{
	public ChoreographyElement getModel();
	
	public CommandStack getCommandStack();
	
	public String getUniquePath(String baseName);
	
	public Image getImage();
	
	public String getDescription();
	
	public VariableInterface getVariableInterface(List selection);
}