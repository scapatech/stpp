package com.scapatech.ui.widgets.workspace;

import java.util.ArrayList;

import org.eclipse.core.resources.IContainer;
import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IFolder;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.IExtension;
import org.eclipse.core.runtime.Platform;
import org.eclipse.jface.viewers.ISelectionProvider;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.ui.ISharedImages;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.ide.IDE;

import com.scapatech.ui.ScapaUIImageManager;
import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.help.IHelp;
import com.scapatech.ui.iui.model.adapter.OrchestrationFileProvider;
import com.scapatech.ui.views.control.IActionPlatform;
import com.scapatech.ui.views.control.IActionProvider;
import com.scapatech.ui.widgets.treeble.ControlHelpProvider;
import com.scapatech.ui.widgets.treeble.TreeAdapter;
import com.scapatech.ui.widgets.treeble.TreebleColumn;
import com.scapatech.ui.widgets.workspace.actions.CreateFolderAction;
import com.scapatech.ui.widgets.workspace.actions.CreateOrchestrationFileAction;
import com.scapatech.ui.widgets.workspace.actions.CreateProjectAction;
import com.scapatech.ui.widgets.workspace.actions.EditResourceAction;
import com.scapatech.ui.widgets.workspace.actions.MoveResourceAction;
import com.scapatech.ui.widgets.workspace.actions.RefreshWorkspaceAction;
import com.scapatech.ui.widgets.workspace.actions.RemoveResourceAction;
import com.scapatech.ui.widgets.workspace.actions.util.WorkspaceUtils;
import com.scapatech.utils.vi.VariableInterface;

public class WorkspaceWidget extends TreeAdapter implements IActionProvider
{
	public static final int NAME_COLUMN = 0;
	
	boolean initialised;
	
	public WorkspaceWidget(Composite parent)
	{
		super(parent);
		
		getTreeViewer().getTree().setHeaderVisible(false); 
		getTreeViewer().getTree().setLinesVisible(false);
	}
	
	public void configure()
	{
		if (!initialised)
		{
			initialised = true;
			try
			{
				ResourcesPlugin.getWorkspace().getRoot().refreshLocal(IResource.DEPTH_INFINITE, null);
			}
			catch (Exception e){}
		}
		super.configure();
	}
	
	public TreebleColumn [] getColumns()
	{
		return new TreebleColumn []{
	    	new TreebleColumn(ScapaUIPlugin.getString("NAME"), TreebleColumn.EXPAND_AUTO, true)};
	}
	
	public Object[] getElements(Object inputElement)
	{
		IExtension [] projectNatures = new IExtension[0]; 
		try
		{
			projectNatures = Platform.getExtensionRegistry().getExtensionPoint("org.eclipse.core.resources.natures").getExtensions();
		}
		catch (Exception e){}
		
		ArrayList<IProject> elements = new ArrayList<IProject>();
		
		IProject [] allProjects = ResourcesPlugin.getWorkspace().getRoot().getProjects();
		
		for (int i=0; i<allProjects.length; i++)
		{
			boolean hasNature = false;
			
			for (int j=0; j<projectNatures.length && !hasNature; j++)
			{
				try
				{
					if (allProjects[i].hasNature(projectNatures[j].getUniqueIdentifier()))
						hasNature = true;
				}
				catch (Exception e){}
			}
				
			if (!hasNature || WorkspaceUtils.containsDiagramFile(allProjects[i]))
				elements.add(allProjects[i]);
		}
		
		return elements.toArray(new IProject[elements.size()]);
	}
	

	public Object getParent(Object element)
	{
		try
		{
			((IResource)element).getParent();
		}
		catch (Exception e){}
		return null;
	}
		
	public boolean hasChildren(Object element)
	{
		return getChildren(element).length > 0;
	}
		
	public Object[] getChildren(Object element)
	{
		ArrayList children = new ArrayList();
		
		try
		{
			IResource [] members = ((IContainer)element).members();

			for (int i=0; i<members.length; i++)
				if (members[i] instanceof IContainer)
					if (!WorkspaceUtils.isDiagramBPELFolder((IContainer)members[i]) || WorkspaceUtils.containsDiagramFile((IContainer)members[i]))
						children.add(members[i]);
			
			for (int i=0; i<members.length; i++)
				if (members[i] instanceof IFile)
		        	if (WorkspaceUtils.isDiagramFile(members[i]))
		        		children.add(ScapaUIPlugin.getDefault().getChoreographyCache().getChoreographyProvider((IFile)members[i]));
		}
		catch (Exception e){}
		
		return children.toArray();
	}
		
	public Image getColumnImage(Object element, int column)
	{
		try
		{
			switch (column)
			{
				case NAME_COLUMN:
					if (element instanceof IProject)
						return PlatformUI.getWorkbench().getSharedImages().getImage(((IProject)element).isOpen() ? IDE.SharedImages.IMG_OBJ_PROJECT : IDE.SharedImages.IMG_OBJ_PROJECT_CLOSED);
					else if (element instanceof IFolder)
						return PlatformUI.getWorkbench().getSharedImages().getImage(ISharedImages.IMG_OBJ_FOLDER);
					else
						return ScapaUIImageManager.INSTANCE.getImage(ScapaUIImageManager.IMG_DEFAULT);
			}
		}
		catch (Exception e){}
		
		return super.getColumnImage(element, column);
	}
	
	public String getStringValue(Object element, int column)
	{
		try
		{
			switch (column)
			{
				case NAME_COLUMN:
					if (element instanceof OrchestrationFileProvider)
						return WorkspaceUtils.stripDiagramFileExtension(((OrchestrationFileProvider)element).getFile().getName());
					else
						return ((IResource)element).getName();
			}
		}
		catch (Exception e){}
		
		return super.getStringValue(element, column);
	}
	
	public String getToolTipTitle(Object element, int column)
	{
		try
		{
			switch (column)
			{
				case NAME_COLUMN:
					break;
			}
		}
		catch (Exception e){}
		
		return super.getToolTipTitle(element, column);
	}
	
	public ISelectionProvider getSelectionProvider()
	{
		return getTreeViewer();
	}

	public void createActions(IActionPlatform platform) 
	{
		createPlatformActions(platform);
	}
	
	private static void createPlatformActions(IActionPlatform platform)
	{
		/*
		platform.createAction(new CreateProjectAction(platform), true, true, IActionPlatform.GROUP_NEW);
		platform.createAction(new CreateFolderAction(platform), true, true, IActionPlatform.GROUP_NEW);
		platform.createAction(new CreateOrchestrationFileAction(platform), true, true, IActionPlatform.GROUP_NEW);
		
		platform.createAction(new EditResourceAction(platform), true, true, IActionPlatform.GROUP_EDIT);
		platform.createAction(new MoveResourceAction(platform), true, true, IActionPlatform.GROUP_EDIT);
		platform.createAction(new RemoveResourceAction(platform), true, true, IActionPlatform.GROUP_EDIT);
		
		platform.createAction(new RefreshWorkspaceAction(platform, "refresh_workspace"), true, true, IActionPlatform.GROUP_MISC);
		*/
	}
	
	public static IHelp getHelpProvider()
	{
		ControlHelpProvider provider = new ControlHelpProvider("workspace", ScapaUIImageManager.IMG_WORKSPACE);
		
		createPlatformActions(provider);
		
		return provider;
	}
}