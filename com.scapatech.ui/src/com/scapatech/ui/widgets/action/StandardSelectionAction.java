package com.scapatech.ui.widgets.action;

import java.util.List;

import org.eclipse.jface.action.IAction;

import com.scapatech.ui.views.control.IActionPlatform;

public abstract class StandardSelectionAction extends StandardAction
{
	public StandardSelectionAction(IActionPlatform platform, String id, String imageId, int style)
	{
		super(platform, id, imageId, style);
	}
	
	public StandardSelectionAction(IActionPlatform platform, String id, String imageId)
	{
		this(platform, id, imageId, IAction.AS_PUSH_BUTTON);
	}

	public boolean calculateEnabled()
	{
		return getActionableSelection().size() > 0;
	}
	
	protected List getActionableSelection()
	{
		return getSelectedObjects();
	}
}
