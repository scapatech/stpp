package com.scapatech.testeditor.widgets.controllers.runwidget.actions;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.action.IAction;

import com.scapatech.testeditor.widgets.controllers.runwidget.timerstable.TimersTree;
import com.scapatech.utils.logger.LogStack;

public class ShowEmptyTimersAction extends Action
{
	TimersTree timersTree;
	
	public ShowEmptyTimersAction(TimersTree timersTree)
	{
		super("Show Empty Timers", IAction.AS_CHECK_BOX);
		
		this.timersTree = timersTree;
		
		setChecked(timersTree.getShowEmptyTimers());
	}
	
	public void run()
	{
		try
		{
			timersTree.setShowEmptyTimers(new LogStack(this, getText()), isChecked());
		}
		catch (Exception e)
		{
			timersTree.getRunWidget().reportUIFailure(e);
		}
	}
}
