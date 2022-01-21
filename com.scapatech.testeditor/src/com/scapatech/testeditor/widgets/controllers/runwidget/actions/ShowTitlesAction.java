package com.scapatech.testeditor.widgets.controllers.runwidget.actions;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.action.IAction;

import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IShowTitles;

public class ShowTitlesAction extends Action
{
	IShowTitles widget;
	
	public ShowTitlesAction(IShowTitles widget)
	{
		super("Show Column Titles", IAction.AS_CHECK_BOX);
		
		this.widget = widget;
		
		setChecked(widget.getShowTitles());
	}
	
	public void run()
	{
		widget.setShowTitles(isChecked());
	}
}
