package com.scapatech.ui.widgets.action.standard;

import com.scapatech.ui.ScapaUIImageManager;
import com.scapatech.ui.views.control.IActionPlatform;
import com.scapatech.ui.widgets.action.StandardAction;

public class StandardAddItemAction extends StandardAction
{
	public StandardAddItemAction(IActionPlatform platform, String id)
	{
		super(platform, id, ScapaUIImageManager.IMG_ADD);
	}
}
