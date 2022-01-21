package com.scapatech.testeditor.widgets.taskbench.testcomponent.mediator.collator;

import java.lang.reflect.Method;

import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;

import com.scapatech.controller.mediator.MediatorDomException;
import com.scapatech.controller.mediator.collator.InterceptorMediator;
import com.scapatech.controller.mediator.collator.InterceptorFactoryException;
import com.scapatech.controller.mediator.collator.StoppableSocketInterceptor;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.CaptureTimers;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.mediator.EclipseDisplayer;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.mediator.ShellDisplayer;

public class EclipseInterceptorMediator extends InterceptorMediator
{    
    String stopButtonId;

    protected void interceptStarted() throws MediatorDomException
    {
    	try
    	{
	    	if(interceptor.getConnector().equals("com.scapatech.web.collator.WebInterceptorSocketConnector"))
	        {
        		Method m = Class.forName("com.scapatech.web.collator.WebInterceptorInvoker").getDeclaredMethod("getLogManager",new Class[]{});
        		getEclipseDisplayer().setWebLogManager(m.invoke(interceptor, (Object[])null));
        	}
	    	
	    	if(interceptor.getConnector().equals("com.scapatech.web.collator.WebInterceptorSocketConnector_Remote"))
	    	{
            	Method m = Class.forName("com.scapatech.web.collator.WebInterceptorInvoker").getDeclaredMethod("getCaptureTimers",new Class[]{});
            	getEclipseDisplayer().setCaptureTimers((CaptureTimers)m.invoke(interceptor, (Object[])null) );
	    	}
	    	
	        if (interceptor instanceof StoppableSocketInterceptor)
	        	if (((StoppableSocketInterceptor)interceptor).isStoppable())
	        		stopButtonId = getEclipseDisplayer().addButtonControl("stop.gif", "STOP", new StopInterceptorListener(), TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_BUTTON_STOP_CAPT"));

        }
    	catch(Exception e)
    	{
    		throw new MediatorDomException(e.getMessage());
    	}
    }
    
    protected void interceptFinished() throws MediatorDomException
    {
        if(displayer != null && displayer instanceof ShellDisplayer)
			((ShellDisplayer)displayer).getPanel().removeAll();                        
    }
    
    private class StopInterceptorListener extends SelectionAdapter
	{
		public final void widgetSelected(SelectionEvent se) 
		{
			displayStatus("Capture Stopped");
			getEclipseDisplayer().removeButtonControl(stopButtonId);
			abandon();
		}
	}
    
    private EclipseDisplayer getEclipseDisplayer()
    {
    	return (EclipseDisplayer)getDisplayer();
    }
    
    //
    // The following factory methods override exactly equivalent methods in the super class.
    //
    // This is done because of the Eclipse plugin architecture. 
    //
    // We cannot use classes in the controller.jar to use reflection to create objects that are not on the classpath of the controller plugin.
    //
    
    public Object createObject(String classname) throws InterceptorFactoryException
    {
        try
        {
            return Class.forName(classname).newInstance();
        }
        catch (Throwable t)
        {
            throw new InterceptorFactoryException("Unable to instantiate '" + classname + "' - " + t.getClass().getSimpleName() + "(" + t.getMessage() + ")");
        }
    }   
    
	public Object createObject(String classname, byte[] bytes) throws InterceptorFactoryException
	{
		try
		{
			Object byteArray = java.lang.reflect.Array.newInstance(Byte.TYPE, bytes.length);

			for(int i=0; i<bytes.length; i++)
				java.lang.reflect.Array.setByte(byteArray, i, bytes[i]);
			
			return Class.forName(classname).getDeclaredConstructor(new Class[]{Class.forName("[B")}).newInstance(new Object[]{byteArray});
		}
		catch (Throwable t)
		{
			throw new InterceptorFactoryException("Unable to instantiate '" + classname + "' - " + t.getClass().getSimpleName() + "(" + t.getMessage() + ")");
		}
	}
}
