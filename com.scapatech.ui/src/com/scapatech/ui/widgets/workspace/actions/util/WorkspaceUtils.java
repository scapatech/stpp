package com.scapatech.ui.widgets.workspace.actions.util;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.core.resources.IContainer;
import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.runtime.IAdaptable;
import org.eclipse.core.runtime.IPath;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.iui.model.adapter.ChoreographyFileAdapter;
import com.scapatech.ui.iui.model.adapter.OrchestrationFileProvider;

public class WorkspaceUtils 
{
	public static List<OrchestrationFileProvider> getProvidersToBeMoved(IContainer container) throws Exception
	{
		ArrayList<OrchestrationFileProvider> providers = new ArrayList<OrchestrationFileProvider>();
		
		getProvidersToBeMoved(container, providers);
		
		return providers;
	}
	
	private static void getProvidersToBeMoved(IContainer container, List<OrchestrationFileProvider> providers) throws Exception
	{
		IResource [] members = container.members();
		for (int i=0; i<members.length; i++)
		{
			if (isDiagramFile(members[i]))
			{
				OrchestrationFileProvider provider = (OrchestrationFileProvider)ScapaUIPlugin.getDefault().getChoreographyCache().getChoreographyProvider((IFile)members[i]);
				providers.add(provider);
			}
			else if (members[i] instanceof IContainer)
			{
				if (members[i].exists())
					getProvidersToBeMoved((IContainer)members[i], providers);
			}
		}
	}
	
	public static void moveProviders(List<OrchestrationFileProvider> providers, IPath newPath, IPath oldPPath) throws Exception
	{
		/*
		for (int i=0; i<providers.size(); i++)
		{
			IPath oldProviderPath = providers.get(i).getFile().getFullPath();
			IPath newProviderPath = newPath;

			for (int j=oldPPath.segmentCount(); j<oldProviderPath.segmentCount(); j++)
				newProviderPath = newProviderPath.append(oldProviderPath.segment(j));
			
			providers.get(i).setFile(ResourcesPlugin.getWorkspace().getRoot().getFile(newProviderPath));
	
			providers.get(i).moveBPELFileComponents();
		}
		*/
	}
	
	public static IPath getNewPath(Shell shell, IContainer container, String newMemberName, boolean isDiagramFile) throws Exception
	{
		if (isDiagramFile)
			newMemberName = stripDiagramFileExtension(newMemberName);
		
		if (isNameUsed(container, newMemberName, isDiagramFile))
		{
			newMemberName = getUniqueName(container, newMemberName, isDiagramFile);
			
			InputDialog dialog = new InputDialog(shell, ScapaUIPlugin.getString("SET") + " " + ScapaUIPlugin.getString("NAME"), ScapaUIPlugin.getString("NAME"), newMemberName, new ResourceNameValidator(container, isDiagramFile));
			dialog.open();
			if (dialog.getReturnCode() == InputDialog.OK)
			{
				newMemberName = dialog.getValue();
			}
			else
			{
				return null;
			}
		}
		
		if (isDiagramFile)
			newMemberName = addDiagramFileExtension(newMemberName);

		return container.getFullPath().append(newMemberName);
	}
	
	public static String getUniqueName(IContainer container, String baseName, boolean isDiagramFile) throws Exception
	{
		while (isNameUsed(container, baseName, isDiagramFile))
			baseName = ScapaUIPlugin.getString("COPYOF") + "_" + baseName;
		
		return baseName;
	}
	
	public static boolean isNameUsed(IContainer container, String name, boolean isDiagramFile) throws Exception
	{
		IResource [] members = container.members();
		
		for (int i=0; i<members.length; i++)
			if (isDiagramFile)
			{
				if (stripDiagramFileExtension(members[i].getName()).equals(stripDiagramFileExtension(name)) && isDiagramFile(members[i]))
					return true;
			}
			else
				if (members[i].getName().equals(name) && members[i] instanceof IContainer)
					return true;
		
		return false;
	}
	
	public static String addDiagramFileExtension(String name)
	{
		if (!name.endsWith("." + ScapaUIPlugin.BENCHMARK_FILE_EXTENSIONS[0]))
			name += "." + ScapaUIPlugin.BENCHMARK_FILE_EXTENSIONS[0];
		
		return name;
	}
	
	public static String stripDiagramFileExtension(String name)
	{
		if (name.endsWith("." + ScapaUIPlugin.BENCHMARK_FILE_EXTENSIONS[0]))
			name = name.substring(0, name.lastIndexOf('.'));
		
		return name;
	}

	public static boolean containsDiagramFile(IContainer container)
	{
		boolean containsDiagramFile = false;
		
		try
		{
			IResource [] members = container.members();
			
			for (int i=0; i<members.length && !containsDiagramFile; i++)
			{
				containsDiagramFile = isDiagramFile(members[i]);
				
				try
				{
					containsDiagramFile = containsDiagramFile((IContainer)members[i]);
				}
				catch (Exception e){}
			}
		}
		catch (Exception e){}
		
		return containsDiagramFile;
	}
	
	public static boolean isDiagramFile(IResource resource)
	{
		try
		{
			return 		resource instanceof IFile
					&&	((IFile)resource).getFileExtension().equalsIgnoreCase(ScapaUIPlugin.BENCHMARK_FILE_EXTENSIONS[0])
					&&	(ChoreographyFileAdapter)((IAdaptable)resource).getAdapter(ChoreographyFileAdapter.class) != null;
		}
		catch (Exception e){}
		return false;
	}
	
	public static boolean isDiagramBPELFolder(IContainer container)
	{
		return container.getName().endsWith(OrchestrationFileProvider.BPEL_FILES_FOLDER_POSTFIX);
	}
}
