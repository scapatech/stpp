package com.scapatech.ui.widgets.workspace.actions;

import org.eclipse.core.resources.IResource;
import org.eclipse.core.resources.ResourcesPlugin;

import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.views.control.IActionPlatform;
import com.scapatech.ui.widgets.action.standard.StandardRefreshAction;

public class RefreshWorkspaceAction extends StandardRefreshAction
{
	public RefreshWorkspaceAction(IActionPlatform platform, String id)
	{
		super(platform, id);
	}
	
	public void run()
	{
		try
		{
			ResourcesPlugin.getWorkspace().getRoot().refreshLocal(IResource.DEPTH_INFINITE, null);
			super.run();
		}
		catch (Exception e)
		{
			ScapaUIPlugin.DBG.logVisibleError(e, getText() + " " + ScapaUIPlugin.getString("ERROR"), true);
		}
	}
}
