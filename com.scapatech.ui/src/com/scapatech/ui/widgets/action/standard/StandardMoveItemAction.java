package com.scapatech.ui.widgets.action.standard;

import com.scapatech.ui.ScapaUIImageManager;
import com.scapatech.ui.views.control.IActionPlatform;
import com.scapatech.ui.widgets.action.StandardSelectionAction;

public class StandardMoveItemAction extends StandardSelectionAction
{
	public StandardMoveItemAction(IActionPlatform platform, String id)
	{
		super(platform, id, ScapaUIImageManager.IMG_MOVE);
	}
}
