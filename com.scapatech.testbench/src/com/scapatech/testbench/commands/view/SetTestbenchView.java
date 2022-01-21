package com.scapatech.testbench.commands.view;

import org.eclipse.core.commands.AbstractHandler;
import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.ui.IViewPart;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.handlers.HandlerUtil;

import com.scapatech.testbench.views.testbench.TestbenchView;
import com.scapatech.testeditor.widgets.testcomponent.toggle.TestComponentMultiWidget;

public class SetTestbenchView extends AbstractHandler
{
	public Object execute(ExecutionEvent event) throws ExecutionException 
	{
		IWorkbenchPage page = HandlerUtil.getActiveWorkbenchWindow(event).getActivePage();
		IViewPart view = page.findView(TestbenchView.VIEW_ID);
		page.activate(view);
		
		((TestbenchView)view).setEditor(TestComponentMultiWidget.TESTBENCH_EDITOR);

		return null;
	}
}
