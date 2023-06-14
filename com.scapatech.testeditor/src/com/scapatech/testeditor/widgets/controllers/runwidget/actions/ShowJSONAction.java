package com.scapatech.testeditor.widgets.controllers.runwidget.actions;

import org.eclipse.jface.action.Action;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IShowJSON;
import com.scapatech.testeditor.widgets.testcomponent.taskproperties.BigTextDialog;
import com.scapatech.utils.logger.LogStack;

public class ShowJSONAction extends Action
{
	Shell shell;
	IShowJSON jsonSource;
	
	public ShowJSONAction(Shell shell, IShowJSON jsonSource)
	{
		super("View JSON Resultset");
		
		this.shell = shell;
		this.jsonSource = jsonSource;
	}
	
	public void run()
	{
		new BigTextDialog(shell, jsonSource.getJSONName(), jsonSource.getJSON(new LogStack(this, getText()))).open();
	}
}
