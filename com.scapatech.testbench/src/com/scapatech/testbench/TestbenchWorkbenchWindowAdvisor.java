package com.scapatech.testbench;

import org.eclipse.swt.graphics.Point;
import org.eclipse.ui.application.ActionBarAdvisor;
import org.eclipse.ui.application.IActionBarConfigurer;
import org.eclipse.ui.application.IWorkbenchWindowConfigurer;
import org.eclipse.ui.application.WorkbenchWindowAdvisor;

public class TestbenchWorkbenchWindowAdvisor extends WorkbenchWindowAdvisor
{
    public TestbenchWorkbenchWindowAdvisor(IWorkbenchWindowConfigurer configurer)
    {
        super(configurer);
    }

    public ActionBarAdvisor createActionBarAdvisor(IActionBarConfigurer configurer)
    {
        return new TestbenchActionBarAdvisor(configurer);
    }
    
    public void preWindowOpen()
    {
    	IWorkbenchWindowConfigurer configurer = getWindowConfigurer();
    	
        configurer.setInitialSize(new Point(800, 600));
        configurer.setShowCoolBar(true);
        configurer.setShowMenuBar(true);
        configurer.setShowStatusLine(false);
        configurer.setTitle(TestbenchMessages.Product_Name);
    }
    
    public void postWindowCreate()
    {
    	IWorkbenchWindowConfigurer configurer = getWindowConfigurer();
    	
    	configurer.getWindow().getActivePage().hideActionSet("org.eclipse.ui.actionSet.openFiles");
    	configurer.getWindow().getActivePage().hideActionSet("org.eclipse.ui.actionSet.keyBindings");
    }
}
