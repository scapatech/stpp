package com.scapatech.testeditor.widgets.controllers.runwidget.actions;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.action.IAction;

import com.scapatech.testeditor.widgets.controllers.runwidget.statcon.StatCon;
import com.scapatech.utils.logger.LogStack;

public class ResolutionHighAction extends Action
{
	StatCon statCon;
	
	public ResolutionHighAction(StatCon statcon, String name)
	{
		super(name, IAction.AS_CHECK_BOX);
		
		this.statCon = statcon;
		
		setChecked(statCon.getHighRes());
	}
	
	public void run()
	{
		statCon.setHighRes(new LogStack(this, "run()"), true);
	}
}
