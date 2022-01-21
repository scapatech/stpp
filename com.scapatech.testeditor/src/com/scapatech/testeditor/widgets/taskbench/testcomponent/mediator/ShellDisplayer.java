package com.scapatech.testeditor.widgets.taskbench.testcomponent.mediator;

import javax.swing.JPanel;

import org.eclipse.swt.widgets.Shell;

import com.scapatech.controller.mediator.Displayer;

/**
 * A utility class which allows invokers to access some of the features
 * of the user interface.  Used for displaying status information, error
 * messages and the like.  
 * 
 * Warning - Displayer as currently stands suffers from the problem
 * that swing is not thread-safe, and the whole point of the class is that
 * classes in different threads ( ie invokers ) will be accessing it.  Use
 * these functions with caution
 * 
 * @author Ian Hunter
 * @author Scapa Technologies
 * @version 1.01
 * @since 17 October 2000
 */
public class ShellDisplayer extends Displayer
{
    private JPanel  	panel;
    private JPanel		abandonPanel;
    private JPanel		toolbar;
    
    public ShellDisplayer(){}
    
    public JPanel getAbandonPanel()
    {
    	return abandonPanel;
    }
    
    public JPanel getPanel()
    {
        return panel;
    }
    
    public Shell getShell()
    {
    	return null;
    }
    
    public Shell getDialogShell()
    {
    	return null;
    }
    
    public JPanel getToolbar()
    {
    	return toolbar;
    }
}
