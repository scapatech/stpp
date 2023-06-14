package com.scapatech.testeditor.widgets.controllers.runwidget.actions;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.action.IAction;

import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IShowTitles;
import com.scapatech.utils.logger.LogStack;

public class ShowTitlesAction extends Action
{
	IShowTitles widget;
	
	public ShowTitlesAction(String title, IShowTitles widget)
	{
		super(title, IAction.AS_CHECK_BOX);
		
		this.widget = widget;
		
		setChecked(widget.getShowTitles());
	}
	
	public void run()
	{
		widget.setShowTitles(new LogStack(this, "run()"), isChecked());
	}
}
