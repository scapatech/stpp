package com.scapatech.testeditor.widgets.controllers.runwidget.actions;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.action.IAction;

import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;

public class ThroughputPresentationAction extends Action
{
	RunWidget runWidget;
	String throughputPresentation;
	
	public ThroughputPresentationAction(RunWidget runWidget, String throughputPresentation, String name)
	{
		super(name, IAction.AS_CHECK_BOX);
		
		this.runWidget = runWidget;
		this.throughputPresentation = throughputPresentation;
		
		setChecked(runWidget.getThroughputPresentation().equalsIgnoreCase(throughputPresentation));
	}
	
	public void run()
	{
		runWidget.setThroughputPresentation(throughputPresentation);
	}
}
