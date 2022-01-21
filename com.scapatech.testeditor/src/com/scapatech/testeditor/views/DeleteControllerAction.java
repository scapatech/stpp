package com.scapatech.testeditor.views;

import org.eclipse.jface.action.Action;

public class DeleteControllerAction extends Action
{
	public void run()
	{
		System.out.println(getClass().getSimpleName() + "::run()");
	}
}
