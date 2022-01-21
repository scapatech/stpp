package com.scapatech.ui.widgets.action.standard;

import com.scapatech.ui.ScapaUIImageManager;
import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.views.control.IActionPlatform;
import com.scapatech.ui.widgets.action.StandardAction;

public class StandardRefreshAction extends StandardAction
{
	public StandardRefreshAction(IActionPlatform platform, String id)
	{
		super(platform, id, ScapaUIImageManager.IMG_REFRESH);
	}
	
	public void run()
	{
		try
		{
			getActionPlatform().refresh();
		}
		catch (Exception e)
		{
			ScapaUIPlugin.DBG.logVisibleError(e, getText() + " " + ScapaUIPlugin.getString("ERROR"), true);
		}
	}
}
