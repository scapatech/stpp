package com.scapatech.testbench;

import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.equinox.app.IApplication;
import org.eclipse.equinox.app.IApplicationContext;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.ui.IViewPart;
import org.eclipse.ui.IViewReference;
import org.eclipse.ui.IWorkbench;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.handlers.HandlerUtil;
import org.eclipse.ui.menus.UIElement;

import com.scapatech.testbench.views.testbench.TestbenchView;

/**
 * This class controls all aspects of the application's execution
 */
public class Testbench implements IApplication
{
	public Object start(IApplicationContext context) throws Exception 
	{
		Display display = PlatformUI.createDisplay();
	
		try
		{
			return PlatformUI.createAndRunWorkbench(display, new TestbenchWorkbenchAdvisor()) == PlatformUI.RETURN_RESTART ? IApplication.EXIT_RESTART : IApplication.EXIT_OK;
		}
		finally
		{
			display.dispose();
		}
		
	}

	public void stop() 
	{
		if (!PlatformUI.isWorkbenchRunning())
			return;
	
		final IWorkbench workbench = PlatformUI.getWorkbench();
		final Display display = workbench.getDisplay();
		
		display.syncExec(new Runnable()
		{
			public void run() 
			{
				if (!display.isDisposed())
					workbench.close();
			}
		});
	}
	
	public static void unexpectedException(Shell shell, String title, String msg, Throwable t, Object source, String method)
	{
		MessageDialog.openError(shell, title + " - Failed", (msg!=null&&msg.length()>0?msg+"\n\n":"") + "Unexpected " + t.getClass().getSimpleName() + " exception in " + source.getClass().getSimpleName() + "::" + method + (t.getMessage().length()>0?("\n\n" + t.getMessage()):""));
	}
	
	public static TestbenchView getTestbenchView(ExecutionEvent event)
	{
		IViewPart view = HandlerUtil.getActiveWorkbenchWindow(event).getActivePage().findView(TestbenchView.VIEW_ID);
		HandlerUtil.getActiveWorkbenchWindow(event).getActivePage().activate(view);
		
		return (TestbenchView)view;
	}

	public static TestbenchView getTestbenchView(UIElement uiElement)
	{
		TestbenchView tbv = null;
		try
		{
			IViewReference [] viewRefs = ((IWorkbenchWindow)uiElement.getServiceLocator().getService(IWorkbenchWindow.class)).getActivePage().getViewReferences();
			
			boolean found = false;
			
			for (int i=0; i<viewRefs.length && !found; i++)
			{
				if (viewRefs[i].getId().equals(TestbenchView.VIEW_ID))
				{
					found = true;
					tbv = (TestbenchView)viewRefs[i].getView(false); // Could still be null here
				}
			}
		}
		catch (Throwable t)
		{
			System.out.println("Non-fatal error - Testbench.getTestbenchView(" + uiElement + ") failed with " + t.getClass().getSimpleName());
		}
		return tbv;
	}
}
