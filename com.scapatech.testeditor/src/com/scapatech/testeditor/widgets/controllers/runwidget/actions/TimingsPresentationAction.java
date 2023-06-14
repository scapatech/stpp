package com.scapatech.testeditor.widgets.controllers.runwidget.actions;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.action.IAction;

import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.utils.logger.LogStack;

public class TimingsPresentationAction extends Action
{
	RunWidget runWidget;
	String timingsPresentation;
	
	public TimingsPresentationAction(RunWidget runWidget, String timingPresentation, String name)
	{
		super(name, IAction.AS_CHECK_BOX);
		
		this.runWidget = runWidget;
		this.timingsPresentation = timingPresentation;
		
		setChecked(runWidget.getTimingsPresentation().equalsIgnoreCase(timingPresentation));
	}
	
	public void run()
	{
		runWidget.setTimingsPresentation(new LogStack(this, getText()), timingsPresentation);
	}
}
