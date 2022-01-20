package com.scapatech.web.collator;

import com.scapatech.controller.mediator.CaptureService;
import com.scapatech.controller.mediator.ConnectionException;
import com.scapatech.controller.mediator.MediatorDomException;
import com.scapatech.controller.mediator.collator.ICaptureTimers;
import com.scapatech.controller.mediator.collator.SocketInterceptor;
import com.scapatech.controller.mediator.collator.SocketInterceptorException;
import com.scapatech.testeditor.properties.WebPropertyManager;
import com.scapatech.utils.HexData;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.iui.properties.UICheckProperty;
import com.scapatech.utils.iui.properties.UITextProperty;
import com.scapatech.web.collator.proxy.WebCaptureService;
import com.scapatech.web.collator.proxy.WebProperties;

public class WebInterceptor extends SocketInterceptor implements ICaptureTimers
{
	WebCaptureService service;
    
    String captureHost = CaptureService.DEFAULT_HOST;
    String capturePort = CaptureService.DEFAULT_PORT;

    String connector = "com.scapatech.generic.web";
    
    boolean stopped;
    
    public WebInterceptor()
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

	public void startIntercept() throws SocketInterceptorException
	{
    	stopped = false;
    	
        try
        {
        	WebProperties webProperties = new WebProperties(parameters);
        	
        	if (service.toggle(true, configuration.getHost(), configuration.getPort(), ""))
        	{
        		displayer.setStatus("\n*************************\n" + WebCollatorPresentationStrings.get("HTTP1_INTERCEPTOR_INVK_DELAY_MSG") + "\n*************************\n");
                
            	String propertiesXML = HexData.stringToHexString(new DocumentHelper().convertDocumentToStringNoDTD(webProperties.getDomElement().getOwnerDocument()));

        		service.startWebProxyServer(connector, displayer.getTestComponentName(), new String[]{"wibble"}, propertiesXML);
        		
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
    			
    			displayer.setStatus("  Log Folder - " + (debugToFile ? ("\"" + service.getCaptureLogDirectory(connector) + "\"") : "None (Web preference 'Capture requests/responses to file' = false)") + "\n");
        	}
            else
                throw new WebInterceptorInvokerException("Scapa Capture Service failed to toggle interceptor into capture mode");
        }
        catch (Exception e)
        {
            throw new WebInterceptorInvokerException(e.getMessage());
        }
		
	}

	public void stopIntercept() throws SocketInterceptorException
	{
        if (!stopped)
        {
	    	stopped = true;
	    	
        	try
	        {
        		displayer.setStatus("\n*************************\n" + WebCollatorPresentationStrings.get("HTTP1_INTERCEPTOR_STOP_DELAY_MSG") + "\n*************************\n");
        		
	        	service.stopWebProxyServer();
	        	
	        	service.terminate();
	        	
	        	if (!service.toggle(false, "", "", ""))
	                displayer.setWarning("Non-Critical Capture De-Activation Problem\nCould not fully terminate capture session\nScapa Capture Service failed to toggle interceptor into quiet mode");                
	        }    
	        catch (ConnectionException e)
	        {
	            displayer.setWarning("Non-Critical Capture De-Activation Problem\nCould not fully terminate capture session\n" + e.getMessage());
	        }
        }		
	}
	
	public void startTimer(String name) throws MediatorDomException
	{
		try
		{
			service.logTimer(connector, "webStartTimer", name);
		}
		catch(ConnectionException e)
		{
			throw new MediatorDomException(e.getClass().getName() + "(" + e.getMessage() + ")");
		}
	}

	public void stopTimer(String name) throws MediatorDomException
	{
		try
		{
			service.logTimer(connector, "webStopTimer", name);
		}
		catch(ConnectionException e)
		{
			throw new MediatorDomException(e.getClass().getName() + "(" + e.getMessage() + ")");
		}
	}
}
