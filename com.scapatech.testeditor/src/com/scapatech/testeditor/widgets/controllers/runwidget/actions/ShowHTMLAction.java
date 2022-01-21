package com.scapatech.testeditor.widgets.controllers.runwidget.actions;

import org.eclipse.jface.action.Action;

import com.scapatech.testeditor.widgets.controllers.runwidget.statcon.StatCon;
import com.scapatech.testeditor.widgets.testcomponent.taskproperties.BigTextDialog;

public class ShowHTMLAction extends Action
{
	StatCon browser;
	
	public ShowHTMLAction(StatCon browser)
	{
		super("View Graphs HTML");
		
		this.browser = browser;
	}
	
	public void run()
	{
		new BigTextDialog(browser.getShell(), "Graphs HTML", browser.getCachedHtml()).open();
	}
}
