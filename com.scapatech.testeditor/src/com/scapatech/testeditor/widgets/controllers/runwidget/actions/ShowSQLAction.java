package com.scapatech.testeditor.widgets.controllers.runwidget.actions;

import org.eclipse.jface.action.Action;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IShowSQL;
import com.scapatech.testeditor.widgets.testcomponent.taskproperties.BigTextDialog;
import com.scapatech.utils.logger.LogStack;

public class ShowSQLAction extends Action
{
	Shell shell;
	IShowSQL sqlSource;
	
	public ShowSQLAction(Shell shell, IShowSQL sqlSource)
	{
		super("View SQL");
		this.shell = shell;
		this.sqlSource = sqlSource;
	}
	
	public void run()
	{
		new BigTextDialog(shell, sqlSource.getSQLName(), sqlSource.getSQL(new LogStack(this, getText()))).open();
	}
}
