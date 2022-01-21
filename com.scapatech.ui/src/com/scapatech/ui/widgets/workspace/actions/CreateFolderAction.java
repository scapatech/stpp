/*******************************************************************************
 * Copyright (c) 2005 Scapa Technologies Limited
 *
 * Contributors:
 *     Neil Sanderson - initial API and implementation
 *******************************************************************************/
package com.scapatech.ui.widgets.workspace.actions;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.core.resources.IContainer;
import org.eclipse.core.resources.IFolder;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.jface.viewers.TreeViewer;

import com.scapatech.ui.ScapaUIImageManager;
import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.iui.model.adapter.OrchestrationFileProvider;
import com.scapatech.ui.views.control.IActionPlatform;
import com.scapatech.ui.widgets.action.StandardSelectionAction;
import com.scapatech.ui.widgets.workspace.actions.util.ResourceNameValidator;

public class CreateFolderAction extends StandardSelectionAction
{
	public CreateFolderAction(IActionPlatform platform) 
	{
		super(platform, "create_workspace_folder", ScapaUIImageManager.IMG_ADD_FOLDER);
	}
	
	public List getActionableSelection()
	{
		try
		{
			if ((IContainer)getSelectedObjects().get(0) != null)
				return super.getActionableSelection();
		}
		catch (Exception e)
		{
			try
			{
				IContainer container = ((OrchestrationFileProvider)getSelectedObjects().get(0)).getFile().getParent();
				
				List result = new ArrayList();
				result.add(container);
				
				return result;
			}
			catch (Exception ee){}
		}
		
		return new ArrayList();
	}
	
	public void run() 
	{
		try
		{
			IContainer parent = (IContainer)getActionableSelection().get(0);
			
			InputDialog dialog = new InputDialog(	getWorkbenchPart().getSite().getShell(),
													getText(),
													ScapaUIPlugin.getString("NAME"),
													"",
													new ResourceNameValidator(parent, false));
			
			dialog.open();
			if (dialog.getReturnCode() == InputDialog.OK)
			{
				IFolder newFolder = ResourcesPlugin.getWorkspace().getRoot().getFolder(parent.getFullPath().append(dialog.getValue())); 
				newFolder.create(false, true, null);
	
				getActionPlatform().refresh(parent, true);
					
				try
				{
					if (!((TreeViewer)getActionPlatform().getSelectionProvider()).getExpandedState(parent))
						((TreeViewer)getActionPlatform().getSelectionProvider()).setExpandedState(parent, true);
					
					getActionPlatform().getSelectionProvider().setSelection(new StructuredSelection(newFolder));
				}
				catch (Exception ee)
				{
					ScapaUIPlugin.DBG.warning(getText() + ": Unexpected (non-critical) exception setting new tree expansion/selection state", ee);
				}
			}
		}
		catch (Exception e)
		{
			ScapaUIPlugin.DBG.logVisibleError(e, getText() + " " + ScapaUIPlugin.getString("ERROR"), true);
		}
	}
}
