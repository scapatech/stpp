package com.scapatech.web.collator;

import java.net.Socket;
import java.security.Provider;

import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;

import com.scapatech.controller.mediator.CaptureService;
import com.scapatech.controller.mediator.Displayer;
import com.scapatech.controller.mediator.collator.SniffShare;
import com.scapatech.controller.mediator.collator.SocketInterceptor;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.properties.WebPropertyManager;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.mediator.EclipseDisplayer;
import com.scapatech.web.collator.proxy.LogManager;
import com.scapatech.web.collator.proxy.PropertyManager;
import com.scapatech.web.collator.proxy.WebCaptureService;
import com.scapatech.web.collator.proxy.WebHelperSecurityProviders;
import com.scapatech.web.collator.proxy.WebProperties;
import com.scapatech.web.collator.proxy.WebProxyServer;

public final class WebInterceptorInvoker_ProxyInProcess extends SocketInterceptor
{		
	private WebCaptureService m_capture_service = null;
	
	private String m_capture_host = "127.0.0.1";//$NON-NLS-1$
	private String m_capture_port = CaptureService.DEFAULT_PORT;
	
	private EclipseDisplayer m_displayer = null;
	
	private String m_stop_button_id = null;
	private String m_start_timer_button_id = null;
	private String m_stop_timer_button_id = null;
	
	private WebProxyServer m_proxy_thread = null;
	private int m_proxy_port = -1;
	
	private PropertyManager m_property_manager = null;
	
	private WebHelperSecurityProviders m_helper = null;				
	
	private boolean m_debug_errors = false;
	
	private Provider[] m_original_providers = null;
	
	private SniffShare m_sniff_share = null;
	
	public WebInterceptorInvoker_ProxyInProcess()throws WebInterceptorInvokerException
	{
		super();		
		
		new WebCollatorPresentationStrings();
		
		/*
		try
		{

			m_helper = new WebHelperSecurityProviders(null);
			//only once
			m_original_providers = m_helper.checkSecurityProviders();											
		}
		catch(WebCollatorException hce)
		{
			throw (new WebInterceptorInvokerException(hce.getMessage()));
		}
		*/				
		
		m_capture_service = new WebCaptureService();
		
		m_capture_service.setHost(m_capture_host, m_capture_port);
		
		openPropertiesFile();				
		
	}
	
	public LogManager getLogManager()
	{
		return m_proxy_thread.getLogManager();
	}
	
	public final String getConnector()
    {
		return WebInterceptorSocketConnector.class.getName();
    }
	
	private final void openPropertiesFile()throws WebInterceptorInvokerException
	{
		try
		{
			this.m_property_manager = new EclipsePrefsPropertyManager();
			
			boolean debugProperties = false;
			
			String debug_properties_str = m_property_manager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.DEBUG_PROPERTIES);
			if(debug_properties_str != null)
				if((debugProperties = debug_properties_str.equalsIgnoreCase("ON")))
					WebProxyServer.toScreen("DEBUG_PROPERTIES=\""+debug_properties_str+"\" (" + getClass().getName() + ")\n");
			
			String debug = m_property_manager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.DEBUG);
			String debug_errors = m_property_manager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.DEBUG_ERRORS);				
			
			if(debug != null)
				if(debug.equalsIgnoreCase("ON") && debugProperties)//$NON-NLS-1$
					WebProxyServer.toScreen("DEBUG=\""+debug+"\" (" + getClass().getName() + ")\n");												
			
			if(debug_errors != null)
				if(debug_errors.equalsIgnoreCase("ON"))
				{
					m_debug_errors = true;				
					
					if(debugProperties)
						WebProxyServer.toScreen("DEBUG_ERRORS=\""+debug_errors+"\" (" + getClass().getName() + ")\n");
				}				
		}
		catch(WebCollatorException hce)
		{
			throw (new WebInterceptorInvokerException(hce.getMessage()));
		}
	}
	
	public final void setDisplayer(Displayer disp)
	{
		m_displayer = (EclipseDisplayer)disp;
	}	
	
	public final void startIntercept()throws WebInterceptorInvokerException
	{
		//TODO we could reset key store here
		try
		{			
            if (m_capture_service.toggle(true, configuration.getHost(), configuration.getPort(), ""))
            {
                // Display a message to indicate that there may be a short delay while the various threads startup.
                String delay_msg = "\n"
                				  +"*************************\n"
                				  +TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_DELAY_MSG")
                				  +"\n*************************\n";
                m_displayer.setStatus(delay_msg);						
                
                WebProperties webProperties = new WebProperties(new EclipsePrefsPropertyManager()); // Get configuration properties from Eclipse Preferences.
                
    			// Create and start the WebProxyServer thread.
                m_proxy_thread = new WebProxyServer(null, m_displayer.getTestComponentName(), m_displayer.getRemovees(), webProperties);
    			m_proxy_port = m_proxy_thread.getPort();
    			
    			if (m_proxy_thread.getDebugToFile())
    				m_displayer.setLogTaskDir(m_proxy_thread.getHTTPDebugDirectory());
    			
    			m_proxy_thread.start();
    			
            	m_displayer.setStatus("\nScapa HTTP Capture Proxy Server Configuration...");
            	m_displayer.setStatus("  Capture Proxy - localhost:" + m_proxy_port + " (Point your browser at this proxy server)");
            	
            	String targetProxy = "None (Capture proxy will communicate directly with target web site)";
    			String targetProxyHost = m_property_manager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.TARGET_PROXY_HOST);
    			if (targetProxyHost != null && targetProxyHost.length() > 0)
    			{
    				String targetProxyPort = m_property_manager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.TARGET_PROXY_PORT);
    				
    				if (targetProxyPort != null && targetProxyPort.length() > 0)
    					targetProxy = targetProxyHost + ":" + targetProxyPort + " (Capture proxy will communicate through this, the real proxy)"; 
    			}
    			m_displayer.setStatus("  Target Proxy - " + targetProxy);
    			
    			m_displayer.setStatus("  Log Folder - " + (m_proxy_thread.getDebugToFile() ? ("\"" + m_proxy_thread.getHTTPDebugDirectory() + "\"") : "None (Web preference 'Debug Capture To File' = false)") + "\n");
    			

    			// Create the stop button on the EclipseDisplayer
    			this.m_stop_button_id = this.m_displayer.addButtonControl(
    													"stop.gif",//$NON-NLS-1$ 
    													"STOP", 
    													(new StopInterceptorListener()), 
    													TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_BUTTON_STOP_CAPT"));	
    			
    			this.m_start_timer_button_id = m_displayer.addButtonControl(
    					"start_timer.gif",//$NON-NLS-1$ 
    					TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_BUTTON_START_TIMER"), 
    					(new StartTimerListener()), 
    					TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_BUTTON_START_TIMER"));
    			
    			this.m_stop_timer_button_id = m_displayer.addButtonControl(
    					"stop_timer.gif",//$NON-NLS-1$ 
    					TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_BUTTON_STOP_TIMER"), 
    					(new StopTimerListener()), 
    					TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_BUTTON_STOP_TIMER"),
    					false);
    			
    			m_displayer.setStopTimerButtonID(m_stop_timer_button_id);
            }
            else
                throw new WebInterceptorInvokerException(TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_ERR_MSG_TOGGLE_FAIL"));
		}
		catch(Throwable thr)
		{			
			thr.printStackTrace();			
			
			throw new WebInterceptorInvokerException(thr.getClass().getName() + "\n" + thr.getMessage());
		}
	}
	
	
	/**
	 *	Stop the intercept.
	 *	
	 *	@throws WebInterceptorInvokerException			Error!
	 */	
	public final void stopIntercept()throws WebInterceptorInvokerException
	{
		//if the capture process was aborted the proxy server will not have been
		//cleaned up yet.
		try
		{
			//check the proxy thread.
			if(m_proxy_thread.isAlive())
			{
				//IT'S ALIVE!!!
				//the proxy thread is still running.
				
				//try a clean shutdown of proxy thread.

				//set the thread to end.
				m_proxy_thread.endThread();
						    															
				//open a socket to stop the blocking on "accept()".
                try {
                	Socket temp_socket = new Socket("127.0.0.1", m_proxy_port);//$NON-NLS-1$
                } catch (Throwable thr) {
                		if(m_debug_errors) System.out.println("Proxy server closed already.");
                }
				
				// wait a couple of seconds for the thread to end.
                //AA cleanup
                //this.m_proxy_thread.join(2000);	
                
				int temp_count = 0;
				while(m_proxy_thread.isAlive() && temp_count++ < 20)
					Thread.sleep(100);
				
				//did clean shutdown of proxy thread work.
	    		if(m_proxy_thread.isAlive())
	    		{
	    			//no it's still ALIVE!!!
	    			try
	    			{
	    				//force the cleanup.
	    				m_proxy_thread.interrupt();
	    				m_proxy_thread.cleanup(getClass().getSimpleName() + ".stopIntercept::" + m_proxy_thread.getClass().getSimpleName(), true);
	    			}
	    			catch(Throwable thr)
	    			{
	    				if(m_debug_errors)
	    				{
	    					thr.printStackTrace();
	    				}
	    				
	    			}//try/catch.
	    		}//if.
			}//if.
		}
		catch(Throwable thr)
		{			
			thr.printStackTrace();
			
		}//try/catch.


		try
		{			        	                
	        //terminate the capture service.
			boolean toggle_ok = m_capture_service.toggle(	false, 
															"",//$NON-NLS-1$ 
													  		"",//$NON-NLS-1$ 
													  		"");//$NON-NLS-1$
	        if(!toggle_ok)
	        {
	        	String err_msg = TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_ERR_MSG_CANT_TERM_CAPT")+"\n"
	        			   	   + TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_ERR_MSG_CANT_TERM_CAPT1")+"\n"
	        			   	   + TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_ERR_MSG_CANT_TERM_CAPT2");            			   				
	            							   
				throw (new WebInterceptorInvokerException(err_msg));
	        }//if.
		}
		catch(Throwable thr)
		{			
			thr.printStackTrace();			
			
			String err_msg = thr.getClass().getName()+":\n"
							+ thr.getMessage();
			throw (new WebInterceptorInvokerException(err_msg));
		}//try/catch.
		
		try
		{
			//restore the original security providers.
			if (m_helper != null && m_original_providers != null)
				m_helper.restoreSecurityProviders(m_original_providers);
		}
		catch(Throwable thr)
		{			
			thr.printStackTrace();
			
		}//try/catch.
		
		m_sniff_share = null;

	}//function.
	
	
	/**
	 *	Stop event handler.
	 *
	 *	@throws WebInterceptorInvokerException			Error.
	 */
	private final void stopInterceptEventHandler()throws WebInterceptorInvokerException
	{
		try
		{
			m_displayer.stopAllTimers();
			
			this.m_displayer.setStatus(TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_DISP_MSG_CLEAN_STOP") );
			
			//try a clean shutdown of proxy thread.
		    			
			//set the thread to end.
			this.m_proxy_thread.endThread();
		    					    															
			//open a socket to stop the blocking on "accept()".
			Socket temp_socket = new Socket("127.0.0.1", this.m_proxy_port);//$NON-NLS-1$
						
			//wait for the thread to end.
			int temp_count = 0;
			//AA stop the thread
			//this.m_proxy_thread.join(2000);	
			
			while(this.m_proxy_thread.isAlive())
			{							
				Thread.sleep(1);							
				
				//limit the loop.
				if( ((int)temp_count) >= ((int)2000) )
				{
					break;
				}//if.
							
				++temp_count;
			}//while.
			
			this.m_displayer.setStatus(TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_DISP_MSG_CLEAN_OK"));
		}
		catch(Throwable thr)
		{
			this.m_displayer.setError(TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_DISP_MSG_CLEAN_ERROR"));
			
			//don't care if something is thrown here.
		}//try/catch.
		    		
		//did clean shutdown of proxy thread work.
		if(this.m_proxy_thread.isAlive())
		{
			//no it's ALIVE!!!
			this.m_displayer.setStatus(TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_DISP_MSG_DIRTY_STOP"));			
			try
			{
				//force the cleanup.
				this.m_proxy_thread.interrupt();
		    				
				this.m_proxy_thread.cleanup(getClass().getSimpleName() + ".stopInterceptEventHandler::" + m_proxy_thread.getClass().getSimpleName(), true);
			}
			catch(Throwable thr)
			{
				this.m_displayer.setError(TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_DISP_MSG_DIRTY_ERROR"));
				
				//do nothing.
			}//try/catch.
			
			this.m_displayer.setStatus(TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_DISP_MSG_DIRTY_OK"));
		}//if.
		
		this.m_displayer.removeButtonControl(this.m_stop_button_id);
		this.m_displayer.removeButtonControl(this.m_start_timer_button_id);
		this.m_displayer.removeButtonControl(this.m_stop_timer_button_id);
		
		this.m_displayer.setStatus(TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_DISP_MSG_CAPT_COMPL_OK"));		
		
	}//function.
	
	
	private class StartTimerListener
	extends SelectionAdapter
	{
		/**
		*	Constructor.
		*/
		public StartTimerListener()
		{
		}//constructor.
	
	
		/**
		*	Called in response to the start timer button being pressed.
		*
		*	@param se		The selection event object.
		*/
		public final void widgetSelected(SelectionEvent se) 
		{
			try 
			{
				m_displayer.startTimer();
			}
			catch(Throwable thr)
			{
				if(m_debug_errors)
				{
					thr.printStackTrace();
				}//if.
			}//try/catch.
		
		}//function.

	}

	private class StopTimerListener
	extends SelectionAdapter
		{
		/**
		*	Constructor.
		*/
		public StopTimerListener()
		{
		}//constructor.


		/**
		*	Called in response to the stop button being pressed.
		*
		*	@param se		The selection event object.
		*/
		public final void widgetSelected(SelectionEvent se) 
		{
			try 
			{
				m_displayer.stopTimer();
			}
			catch(Throwable thr)
			{
				if(m_debug_errors)
				{
					thr.printStackTrace();
				}//if.
			}//try/catch.
		
		}//function.
	
	}
	
	/**
	 *	Private inner class to handle stop intercept event.
	 */
	private class StopInterceptorListener
									extends SelectionAdapter
	{
		/**
		 *	Constructor.
		 */
		public StopInterceptorListener()
		{
		}//constructor.
		
		
		/**
		 *	Called in response to the stop button being pressed.
		 *
		 *	@param se		The selection event object.
		 */
		public final void widgetSelected(SelectionEvent se) 
		{
			try 
			{
				stopInterceptEventHandler();
			}
			catch(WebInterceptorInvokerException hiie) 
			{
				if(m_debug_errors)
				{				
					hiie.printStackTrace();
				}//if.
			}
			catch(Throwable thr)
			{
				if(m_debug_errors)
				{
					thr.printStackTrace();
				}//if.
			}//try/catch.
			
		}//function.
		
		
	}//inner class.
	
}//class.