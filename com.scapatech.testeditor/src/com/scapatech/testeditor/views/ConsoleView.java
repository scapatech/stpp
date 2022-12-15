package com.scapatech.testeditor.views;

import org.eclipse.swt.widgets.Composite;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.part.ViewPart;

import com.scapatech.testeditor.models.dirtiable.IEdit;
import com.scapatech.testeditor.models.dirtiable.IEditProvider;
import com.scapatech.testeditor.widgets.controllers.ConsoleWidget;

public class ConsoleView extends ViewPart implements IEditProvider
{
	public static final String VIEW_ID = "com.scapatech.testeditor.views.console";
	
	ConsoleWidget widget;
	
	public void createPartControl(Composite parent)
	{
		widget = new ConsoleWidget(parent);
	}
	
	public void setFocus()
	{
		try
		{
			widget.setFocus();
		}
		catch (Throwable ignore){}
	}

	public IEdit getIEditor()
	{
		return widget.getIEditor();
	}
	
	public ConsoleWidget getConsoleWidget()
	{
		return widget;
	}
	
	/**
	 * @param state  one of the IWorkbenchPage STATE_* values: STATE_MAXIMIZED, STATE_MINIMIZED, STATE_RESTORED
	 */
	public void toggleViewState()
	{
		IWorkbenchPage page = PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage();
		int state = page.getPartState(page.getReference(this));
		page.activate(this);
		page.setPartState(page.getReference(this), state != IWorkbenchPage.STATE_MINIMIZED ? IWorkbenchPage.STATE_MINIMIZED : IWorkbenchPage.STATE_MAXIMIZED);
	}
}
