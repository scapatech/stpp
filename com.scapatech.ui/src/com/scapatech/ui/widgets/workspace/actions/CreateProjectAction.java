/*******************************************************************************
 * Copyright (c) 2005 Scapa Technologies Limited
 *
 * Contributors:
 *     Neil Sanderson - initial API and implementation
 *******************************************************************************/
package com.scapatech.ui.widgets.workspace.actions;

import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.viewers.StructuredSelection;

import com.scapatech.ui.ScapaUIImageManager;
import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.views.control.IActionPlatform;
import com.scapatech.ui.widgets.action.StandardAction;
import com.scapatech.ui.widgets.workspace.actions.util.ResourceNameValidator;

public class CreateProjectAction extends StandardAction
{
	public CreateProjectAction(IActionPlatform platform) 
	{
		super(platform, "create_workspace_project", ScapaUIImageManager.IMG_ADD_PROJECT);
	}
	
	public void run() 
	{
		try
		{
			InputDialog dialog = new InputDialog(	getWorkbenchPart().getSite().getShell(),
													getText(),
													ScapaUIPlugin.getString("NAME"),
													"",
													new ResourceNameValidator(ResourcesPlugin.getWorkspace().getRoot(), false));
			
			dialog.open();
			
			if (dialog.getReturnCode() == InputDialog.OK)
			{
				IProject project = ResourcesPlugin.getWorkspace().getRoot().getProject(dialog.getValue()); 
				project.create(null);
				project.open(null);
				
				getActionPlatform().refresh();
				
				getActionPlatform().getSelectionProvider().setSelection(new StructuredSelection(project));
			}
		}
		catch (Exception e)
		{
			ScapaUIPlugin.DBG.logVisibleError(e, getText() + " " + ScapaUIPlugin.getString("ERROR"), true);
		}
	}
}
