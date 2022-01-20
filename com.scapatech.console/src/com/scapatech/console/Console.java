package com.scapatech.console;

import org.eclipse.equinox.app.IApplication;
import org.eclipse.equinox.app.IApplicationContext;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.ui.IWorkbench;
import org.eclipse.ui.PlatformUI;

/**
 * This class controls all aspects of the application's execution
 */
public class Console implements IApplication
{
	public Object start(IApplicationContext context) throws Exception 
	{
		Display display = PlatformUI.createDisplay();
	
		try
		{
			return PlatformUI.createAndRunWorkbench(display, new ConsoleWorkbenchAdvisor()) == PlatformUI.RETURN_RESTART ? IApplication.EXIT_RESTART : IApplication.EXIT_OK;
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
}
