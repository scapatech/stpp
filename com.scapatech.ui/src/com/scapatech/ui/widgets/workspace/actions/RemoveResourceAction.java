package com.scapatech.ui.widgets.workspace.actions;

import org.eclipse.core.resources.IContainer;
import org.eclipse.core.resources.IFolder;
import org.eclipse.core.resources.IProject;
import org.eclipse.jface.dialogs.MessageDialog;

import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.iui.model.adapter.OrchestrationFileProvider;
import com.scapatech.ui.views.control.IActionPlatform;
import com.scapatech.ui.widgets.action.standard.StandardRemoveItemAction;

public class RemoveResourceAction extends StandardRemoveItemAction
{
	public RemoveResourceAction(IActionPlatform platform)
	{
		super(platform, "remove_workspace_item");
	}
	
	public void run()
	{
		try
		{
			Object o = getActionableSelection().get(0);
			
			if (o instanceof OrchestrationFileProvider)
			{
				OrchestrationFileProvider provider = (OrchestrationFileProvider)o;
				
				IContainer parent = provider.getFile().getParent();
				
				if (ScapaUIPlugin.getDefault().getChoreographyCache().deleteChoreographyProvider(getWorkbenchPart().getSite().getShell(), provider))
				{
					getActionPlatform().refresh(parent, true);
					
					ScapaUIPlugin.getDefault().getChoreographyCache().refresh();
				}
			}
			else if (o instanceof IProject)
			{
				IProject project = (IProject)getActionableSelection().get(0);
				
				String msg = ScapaUIPlugin.getString("CONFIRM_ELEMENT_DELETION_MESSAGE", new String[]{ScapaUIPlugin.getString("PROJECT"), project.getName()});
				
				if (project.members().length > 0)
					msg = ScapaUIPlugin.getString("CONFIRM_ELEMENT_PLUS_DESCENDANTS_DELETION_MESSAGE", new String[]{ScapaUIPlugin.getString("PROJECT"), project.getName()});

				if (MessageDialog.openConfirm(getWorkbenchPart().getSite().getShell(), ScapaUIPlugin.getString("CONFIRM_ELEMENT_DELETION_TITLE", ScapaUIPlugin.getString("PROJECT")), msg))
				{
					project.delete(false, null);
					
					getActionPlatform().refresh();
					ScapaUIPlugin.getDefault().getChoreographyCache().refresh();
				}
			}
			else if (o instanceof IFolder)
			{
				IFolder folder = (IFolder)getActionableSelection().get(0);

				String msg = ScapaUIPlugin.getString("CONFIRM_ELEMENT_DELETION_MESSAGE", new String[]{ScapaUIPlugin.getString("FOLDER"), folder.getName()});
				
				if (folder.members().length > 0)
					msg = ScapaUIPlugin.getString("CONFIRM_ELEMENT_PLUS_DESCENDANTS_DELETION_MESSAGE", new String[]{ScapaUIPlugin.getString("FOLDER"), folder.getName()});

				if (MessageDialog.openConfirm(getWorkbenchPart().getSite().getShell(), ScapaUIPlugin.getString("CONFIRM_ELEMENT_DELETION_TITLE", ScapaUIPlugin.getString("FOLDER")), msg))
				{
					IContainer parent = folder.getParent();
					
					folder.delete(false, null);
					
					getActionPlatform().refresh(parent, true);
					
					ScapaUIPlugin.getDefault().getChoreographyCache().refresh();
				}
			}
		}
		catch (Exception e)
		{
			ScapaUIPlugin.DBG.logVisibleError(e, getText() + " " + ScapaUIPlugin.getString("ERROR"), true);
		}
	}
}
