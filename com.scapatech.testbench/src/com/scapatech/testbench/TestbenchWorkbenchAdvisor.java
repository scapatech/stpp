package com.scapatech.testbench;

import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.application.IWorkbenchConfigurer;
import org.eclipse.ui.application.IWorkbenchWindowConfigurer;
import org.eclipse.ui.application.WorkbenchAdvisor;
import org.eclipse.ui.application.WorkbenchWindowAdvisor;

import com.scapatech.testbench.views.testbench.TestbenchView;

public class TestbenchWorkbenchAdvisor extends WorkbenchAdvisor
{
	private static final String PERSPECTIVE_ID = "com.scapatech.testbench.perspective"; //$NON-NLS-1$

    public WorkbenchWindowAdvisor createWorkbenchWindowAdvisor(IWorkbenchWindowConfigurer configurer)
    {
        return new TestbenchWorkbenchWindowAdvisor(configurer);
    }

	public String getInitialWindowPerspectiveId()
	{
		return PERSPECTIVE_ID;
	}
	
	public void initialize(IWorkbenchConfigurer configurer) 
	{ 
		super.initialize(configurer); 
		configurer.setSaveAndRestore(true); 
	} 	
	
	public boolean preShutdown()
	{
		try
		{
			return ((TestbenchView)PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage().findView(TestbenchView.VIEW_ID)).handleDirty();
		}
		catch (Throwable t){}
		
		return super.preShutdown();
	}
}
