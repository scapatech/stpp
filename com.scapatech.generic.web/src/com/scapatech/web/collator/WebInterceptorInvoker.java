package com.scapatech.web.collator;

import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;

import com.scapatech.controller.mediator.CaptureService;
import com.scapatech.controller.mediator.ConnectionException;
import com.scapatech.controller.mediator.Displayer;
import com.scapatech.controller.mediator.collator.CollatorException;
import com.scapatech.controller.mediator.collator.SocketInterceptor;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.properties.WebPropertyManager;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.CaptureTimers;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.mediator.EclipseDisplayer;
import com.scapatech.utils.HexData;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.iui.properties.UICheckProperty;
import com.scapatech.utils.iui.properties.UITextProperty;
import com.scapatech.web.collator.proxy.WebCaptureService;
import com.scapatech.web.collator.proxy.WebProperties;

public final class WebInterceptorInvoker extends SocketInterceptor implements SelectionListener, CaptureTimers
{
	WebCaptureService service;
    
    String captureHost = CaptureService.DEFAULT_HOST;
    String capturePort = CaptureService.DEFAULT_PORT;

    String connector = "com.scapatech.generic.web";
    
    EclipseDisplayer displayer;
    String stopButtonId, startTimerButtonId, stopTimerButtonId;
    
    boolean stopped;
        
    public WebInterceptorInvoker()
    {
        super();
        
        new WebCollatorPresentationStrings();
        
        service = new WebCaptureService();

        /*
        try
        {
            captureHost = Utilities.getRegistryKeyValue("Software\\Scapa Express\\" + connector, "CaptureHost");
            capturePort = Utilities.getRegistryKeyValue("Software\\Scapa Express\\" + connector, "CapturePort");
        }
        catch (RegistryAccessException ignore){} // Do nothing, if we can't use the values from the registry we'll just use the defaults
       */
                
        service.setHost(captureHost, capturePort);
    }
    
	public final String getConnector()
    {
		return WebInterceptorSocketConnector_Remote.class.getName();
    }
	
	public final void setDisplayer(Displayer disp)
	{
		displayer = (EclipseDisplayer)disp;
	}	
    
    public void startIntercept() throws WebInterceptorInvokerException
    {   
    	stopped = false;
    	
        try
        {
			stopButtonId = displayer.addButtonControl("stop.gif", "STOP", this, TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_BUTTON_STOP_CAPT"));
			
			startTimerButtonId = displayer.addButtonControl("start_timer.gif", TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_BUTTON_START_TIMER"), new StartTimerListener(), TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_BUTTON_START_TIMER"));
			
			stopTimerButtonId = displayer.addButtonControl("stop_timer.gif", TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_BUTTON_STOP_TIMER"), new StopTimerListener(), TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_BUTTON_STOP_TIMER"), false);
			
			displayer.setStopTimerButtonID(stopTimerButtonId);

        	if (service.toggle(true, configuration.getHost(), configuration.getPort(), ""))
        	{
                displayer.setStatus("\n*************************\n" + WebCollatorPresentationStrings.get("HTTP1_INTERCEPTOR_INVK_DELAY_MSG") + "\n*************************\n");
                
            	WebProperties webProperties = new WebProperties(new EclipsePrefsPropertyManager());

            	String propertiesXML = HexData.stringToHexString(new DocumentHelper().convertDocumentToStringNoDTD(webProperties.getDomElement().getOwnerDocument()));

        		service.startWebProxyServer(connector, displayer.getTestComponentName(), displayer.getRemovees(), propertiesXML);
        		
            	displayer.setStatus("\nScapa Web Capture Proxy Server Configuration...");
            	displayer.setStatus("  Capture Proxy - localhost:" + service.getWebProxyPort(connector) + " (Point your browser at this proxy server)");
            	
               	String targetProxy = "None (Capture proxy will communicate directly with target web site)";
               	String targetProxyHost = ((UITextProperty)webProperties.getUIProperty(WebPropertyManager.TARGET_PROXY_HOST)).getValue();
    			if (targetProxyHost != null && !targetProxyHost.trim().equals(""))
    			{
    				String targetProxyPort = ((UITextProperty)webProperties.getUIProperty(WebPropertyManager.TARGET_PROXY_PORT)).getValue();
    				
    				if (targetProxyPort != null && !targetProxyPort.trim().equals(""))
    					targetProxy = targetProxyHost + ":" + targetProxyPort + " (Capture proxy will communicate through this, the real proxy)"; 
    			}
    			displayer.setStatus("  Target Proxy - " + targetProxy);
    			
    			boolean debugToFile = ((UICheckProperty)webProperties.getUIProperty(WebPropertyManager.DEBUG_CAPTURE_TO_FILE)).getValue();
    			
    			displayer.setStatus("  Log Folder - " + (debugToFile ? ("\"" + service.getCaptureLogDirectory(connector) + "\"") : "None (Web preference '" + TestEditorPlugin.getString("WEB_DEBUG_CAPTURE_TO_FILE") + "' = false)") + "\n");
    			
    			if (debugToFile)
    		        displayer.setLogTaskDir(service.getCaptureLogDirectory(connector));
        	}
            else
                throw new WebInterceptorInvokerException("Scapa Capture Service failed to toggle interceptor into capture mode");
        }
        catch (Exception e)
        {
            throw new WebInterceptorInvokerException(e.getMessage());
        }
    }        

    public void stopIntercept()throws WebInterceptorInvokerException
    {        
        if (!stopped)
        {
	    	stopped = true;
	    	
        	try
	        {
        		displayer.disableButtonControl(stopButtonId);
        		displayer.disableButtonControl(startTimerButtonId);
        		displayer.disableButtonControl(stopTimerButtonId);
        		
        		displayer.setStatus("\n*************************\n" + WebCollatorPresentationStrings.get("HTTP1_INTERCEPTOR_STOP_DELAY_MSG") + "\n*************************\n");
        		
        		displayer.stopAllTimers();
	        	
	        	service.stopWebProxyServer();	// Note this function returns once the WebCaptureProxy has finalised itself, including closing all its connections, which can take a few seconds.
	        	
	        	service.terminate();
	        	
	        	if (!service.toggle(false, "", "", ""))
	                displayer.setWarning("Non-Critical capture de-activation Problem\nCould not fully terminate capture session\nScapa Capture Service failed to toggle interceptor into quiet mode");                
	        }    
	        catch (ConnectionException e)
	        {
	            displayer.setWarning("Non-Critical capture de-activation Problem\nCould not fully terminate capture session\n" + e.getMessage());
	        }
        }
    }
    
    class StartTimerListener extends SelectionAdapter
    {
		public final void widgetSelected(SelectionEvent se) 
		{
			try 
			{
				displayer.startTimer();
			}
			catch(Throwable thr)
			{
				displayer.setError("Start timer failed - Unexpected " + thr.getClass().getSimpleName() + "(" + thr.getMessage()+ ")");
			}
		}
	}

    class StopTimerListener extends SelectionAdapter
    {
		public final void widgetSelected(SelectionEvent se) 
		{
			try 
			{
				displayer.stopTimer();
			}
			catch(Throwable thr)
			{
				displayer.setError("Stop timer failed - Unexpected " + thr.getClass().getSimpleName() + "(" + thr.getMessage()+ ")");
			}
		}
	}

	public void widgetDefaultSelected(SelectionEvent e)
	{
		widgetSelected(e);
	}
	public void widgetSelected(SelectionEvent e)
	{
    	new Thread(new StopRunner()).start();	// We don't really want to call stopIntercept with the main UI thread.
	}
    class StopRunner implements Runnable
    {
    	public void run()
    	{
    		try
    		{
    			stopIntercept();
    		}
    		catch (WebInterceptorInvokerException x)
    		{
    			x.printStackTrace();
    		}
    	}
    }

	public void logTimer(String methodName, String timerName) throws CollatorException
	{
		try
		{
			service.logTimer(connector, methodName, timerName);
		}
		catch(ConnectionException e)
		{
			e.printStackTrace();
		}
	}
	
	public CaptureTimers getCaptureTimers()
	{
		return this;
	}
}
