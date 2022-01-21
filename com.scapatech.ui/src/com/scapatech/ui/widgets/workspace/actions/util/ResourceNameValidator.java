package com.scapatech.ui.widgets.workspace.actions.util;

import java.io.File;

import org.eclipse.core.resources.IContainer;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.runtime.Platform;
import org.eclipse.jface.dialogs.IInputValidator;

import com.scapatech.ui.ScapaUIPlugin;

public	class ResourceNameValidator implements IInputValidator
{
	IResource member;
	IResource [] siblings;
	
	boolean validateDiagramFileName;
	
	public ResourceNameValidator(IContainer container, boolean validateDiagramFileName) throws Exception
	{
		this(container, null, validateDiagramFileName);
	}
	
	public ResourceNameValidator(IContainer container, IResource member, boolean validateDiagramFileName) throws Exception
	{
		this.member = member;
		siblings = container.members();
		this.validateDiagramFileName = validateDiagramFileName;
	}
	
	public String isValid(String newText)
	{
		if (newText.trim().length() == 0)
			return ScapaUIPlugin.getString("BLANK_NAME");
		
		if (validateDiagramFileName)
		{
			if (newText.indexOf('.') >= 0 && newText.lastIndexOf('.') != newText.length() - 1)
			{
				if (!(newText.substring(newText.lastIndexOf('.') + 1)).equalsIgnoreCase(ScapaUIPlugin.BENCHMARK_FILE_EXTENSIONS[0]))
					return ScapaUIPlugin.getString("INVALID_DIAGRAM_EXTENSION", ScapaUIPlugin.BENCHMARK_FILE_EXTENSIONS[0]);
			}
			else
				newText = WorkspaceUtils.addDiagramFileExtension(newText);
			
			if (newText.equalsIgnoreCase("." + ScapaUIPlugin.BENCHMARK_FILE_EXTENSIONS[0]))
				return ScapaUIPlugin.getString("BLANK_NAME");
		}
		
		// Check the validity of the filename by creating a temp file
		boolean fileNameValid = true;
		File parentFile = null;
		File f = null;
		try
		{
			String parent = Platform.getStateLocation(ScapaUIPlugin.getDefault().getBundle()).append("" + System.currentTimeMillis()).toOSString();
			parentFile = new File(parent);
			
			if (parentFile.mkdir())
			{
				f = new File(parent + File.separatorChar + newText);
			
				if (f.createNewFile())
					fileNameValid = f.getParentFile().equals(parentFile) && f.getName().equals(newText);
				else
					fileNameValid = false;
			}
		}
		catch (Exception e)
		{
			fileNameValid = false;
		}
		
		if (f.exists())
			f.delete();
		
		if (parentFile.exists())
			parentFile.delete();
		
		
		
		if (!fileNameValid)
			return "Invalid characters in name";
		
		for (int i=0; i<siblings.length; i++)
		{
			if (member == null)
			{
				if (newText.equals(siblings[i].getName()))
					return ScapaUIPlugin.getString("NAME_USED", newText);
			}
			else
			{
				if (!member.equals(siblings[i]))
					if (siblings[i].getClass().equals(member.getClass()))
						if (newText.equals(siblings[i].getName()))
							return ScapaUIPlugin.getString("NAME_USED", newText);
			}
		}
		return null;
	}
}
