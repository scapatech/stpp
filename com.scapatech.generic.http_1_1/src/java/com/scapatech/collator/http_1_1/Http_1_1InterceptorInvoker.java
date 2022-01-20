package com.scapatech.collator.http_1_1;

import java.net.Socket;
import java.security.Provider;

import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.widgets.Button;

import com.scapatech.controller.mediator.CaptureService;
import com.scapatech.controller.mediator.Displayer;
import com.scapatech.controller.mediator.collator.SniffShare;
import com.scapatech.controller.mediator.collator.SocketInterceptor;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.properties.HTTPPropertyManager;
import com.scapatech.testeditor.properties.WebPropertyManager;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.mediator.EclipseDisplayer;

/**
 *	This object is used as part of the logging process. 
 */
public final class Http_1_1InterceptorInvoker
									extends SocketInterceptor
{		
	private Http_1_1CaptureService m_capture_service = null;
	
	private String m_capture_host = "127.0.0.1";//$NON-NLS-1$
	private String m_capture_port = CaptureService.DEFAULT_PORT;
	
	private EclipseDisplayer m_displayer = null;
	
	private Button m_stop_button = null;
	
	private String m_stop_button_id = null;
	
	private HttpProxyServer m_proxy_thread = null;
	private int m_proxy_port = -1;
	
	private PropertyManager m_property_manager = null;
	
	private HttpHelper m_helper = null;				
	
	private boolean m_debug = false;
	private boolean m_debug_errors = false;
	
	private Provider[] m_original_providers = null;
	
	private SniffShare			m_sniff_share = null;
	
	/**
	 *	Empty constructor.
	 *
	 *	@throws Http_1_1InterceptorInvokerException			Error.
	 */
	public Http_1_1InterceptorInvoker()throws Http_1_1InterceptorInvokerException
	{
		super();				
		
		try
		{
			this.m_helper = new HttpHelper();
			
			this.m_original_providers = this.m_helper.checkSecurityProviders();												
		}
		catch(HttpCollatorException hce)
		{
			throw (new Http_1_1InterceptorInvokerException(hce.getMessage()));
		}//try/catch.				
		
		this.m_capture_service = new Http_1_1CaptureService();
		
		this.m_capture_service.setHost(this.m_capture_host, this.m_capture_port);
		
		openPropertiesFile();				
		
	}//constructor.
	
	public final String getConnector()
    {
		return HTTPInterceptorSocketConnector.class.getName();
        //return ("com.scapatech.collator.http_1_1.HTTPInterceptorSocketConnector");
    }
	
	/**
	 *	Open and process the properties file.
	 *
	 *	@throws Http_1_1InterceptorInvokerException		Error!
	 */
	private final void openPropertiesFile()throws Http_1_1InterceptorInvokerException
	{
		try
		{
			this.m_property_manager = new PropertyManager();
			
			//	DEBUG_PROPERTIES
									
			//	DEBUG
			//	DEBUG_ERRORS														
			
			boolean debug_properties = false;
			String debug_properties_str = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.DEBUG_PROPERTIES);//$NON-NLS-1$ //$NON-NLS-2$
			if(debug_properties_str != null)
			{
				if(debug_properties_str.equalsIgnoreCase("ON"))
				{
					debug_properties = true;
					
					this.m_helper.toScreen("DEBUG_PROPERTIES=\""+debug_properties_str+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
				}//if.
			}//if.
			
			String debug = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.DEBUG);//$NON-NLS-1$ //$NON-NLS-2$
			String debug_errors = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.DEBUG_ERRORS);//$NON-NLS-1$ //$NON-NLS-2$				
			
			if(debug != null)
			{
				if(debug.equalsIgnoreCase("ON"))//$NON-NLS-1$
				{
					this.m_debug = true;
					
					this.m_helper.toScreen("DEBUG=\""+debug+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$												
				}//if.
			}//if.
			
			if(debug_errors != null)
			{
				if(debug_errors.equalsIgnoreCase("ON"))//$NON-NLS-1$
				{
					this.m_debug_errors = true;						
					
					this.m_helper.toScreen("DEBUG_ERRORS=\""+debug_errors+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
				}//if.				
			}//if.						
		}
		catch(HttpCollatorException hce)
		{
			throw (new Http_1_1InterceptorInvokerException(hce.getMessage()));
		}//try/catch.
				
	}//function.
	
	
	/**
	 *	Set the displayer.
	 *
	 *	@param disp		The "Displayer".
	 */
	public final void setDisplayer(Displayer disp)
	{
		this.m_displayer = (EclipseDisplayer)disp;
	}//function.			
	
	public final void startIntercept() throws Http_1_1InterceptorInvokerException
	{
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
                
                m_sniff_share = new SniffShare();
                
    			// Create and start the http proxy thread.
    			m_proxy_thread = new HttpProxyServer(0, true, false, null, -1, true, m_sniff_share, m_displayer.getTestComponentName(), m_displayer.getRemovees());												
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
            }
            else
                throw new Http_1_1InterceptorInvokerException(TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_ERR_MSG_TOGGLE_FAIL"));
		}
		catch(Throwable thr)
		{			
			thr.printStackTrace();			
			
			throw new Http_1_1InterceptorInvokerException(thr.getClass().getName() + "\n" + thr.getMessage());
		}
	}
	
	
	/**
	 *	Start the intercept.
	 *	
	 *	@throws Http_1_1InterceptorInvokerException			Error!
	 */
	public final void startInterceptOld()throws Http_1_1InterceptorInvokerException
	{
		try
		{			
            //enable the "CaptureService" (connect to "sniffservice").            
            boolean toggle_ok = this.m_capture_service.toggle( 	true,
            										 		 	super.configuration.getHost(), 
            										 			super.configuration.getPort(),
            										 			"");//$NON-NLS-1$
            if(!toggle_ok)
            {
            	String err_msg = TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_ERR_MSG_FAIL_INTERCP")+"\n"
            				   + TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_ERR_MSG_FAIL_INTERCP1")+"\n"
            				   + TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_ERR_MSG_FAIL_INTERCP2");
            				   
                throw (new Http_1_1InterceptorInvokerException(err_msg));
            }//if.
            
            //display a message to indicate that there may be a short delay while
            //the various threads startup.
            String delay_msg = "\n"
            				  +"*************************\n"
            				  +TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_DELAY_MSG")
            				  +"\n*************************\n";
            this.m_displayer.setStatus(delay_msg);						
            
            m_sniff_share = new SniffShare();
            
			//create and start the http proxy thread.
			this.m_proxy_thread = new HttpProxyServer(0,
													  true,
													  false,
													  null,
													  -1,
													  true,
													  m_sniff_share,
													  this.m_displayer.getTestComponentName(),
													  this.m_displayer.getRemovees());												
			this.m_proxy_port = m_proxy_thread.getPort();
			this.m_proxy_thread.start();
			
			if (m_proxy_thread.getDebugToFile())
				this.m_displayer.setLogTaskDir(m_proxy_thread.getHTTPDebugDirectory());
									
			//display a message to show what port the HTTP capture proxy started on.
			String started_msg = "\n"+TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_STARTED_MSG")+" \""+this.m_proxy_port+"\".\n";
			this.m_displayer.setStatus(started_msg);						
			
			//create the stop button on the EclipseDisplayer
			this.m_stop_button_id = this.m_displayer.addButtonControl(
													"stop.gif",//$NON-NLS-1$ 
													"STOP", 
													(new StopInterceptorListener()), 
													TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_BUTTON_STOP_CAPT"));									            
		}
		catch(HttpCollatorException hce)
		{			
			hce.printStackTrace();			
			
			throw (new Http_1_1InterceptorInvokerException(hce.getMessage()));
		}
		catch(Throwable thr)
		{			
			thr.printStackTrace();			
			
			String err_msg = thr.getClass().getName()+":\n"
							+ thr.getMessage();
			throw (new Http_1_1InterceptorInvokerException(err_msg));
		}//try/catch.

	}//function.
	
	
	/**
	 *	Stop the intercept.
	 *	
	 *	@throws Http_1_1InterceptorInvokerException			Error!
	 */	
	public final void stopIntercept()throws Http_1_1InterceptorInvokerException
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
				Socket temp_socket = new Socket("127.0.0.1", m_proxy_port);//$NON-NLS-1$
				
				//wait for the thread to end.
				int temp_count = 0;
				while(m_proxy_thread.isAlive())
				{
					Thread.sleep(1);
					
					//limit the loop.
					if( ((int)temp_count) >= ((int)2000) )
					{
						break;
					}//if.
					
					++temp_count;
				}//while.
				
				//did clean shutdown of proxy thread work.
	    		if(m_proxy_thread.isAlive())
	    		{
	    			//no it's still ALIVE!!!
	    			
	    			try
	    			{
	    				//force the cleanup.
	    				m_proxy_thread.interrupt();
	    				m_proxy_thread.cleanup();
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
	            							   
				throw (new Http_1_1InterceptorInvokerException(err_msg));
	        }//if.
		}
		catch(Throwable thr)
		{			
			thr.printStackTrace();			
			
			String err_msg = thr.getClass().getName()+":\n"
							+ thr.getMessage();
			throw (new Http_1_1InterceptorInvokerException(err_msg));
		}//try/catch.
		
		try
		{
			//restore the original security providers.			
			this.m_helper.restoreSecurityProviders(this.m_original_providers);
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
	 *	@throws Http_1_1InterceptorInvokerException			Error.
	 */
	private final void stopInterceptEventHandler()throws Http_1_1InterceptorInvokerException
	{
		try
		{
			this.m_displayer.setStatus(TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_DISP_MSG_CLEAN_STOP") );
			
			//try a clean shutdown of proxy thread.
		    			
			//set the thread to end.
			this.m_proxy_thread.endThread();
		    					    															
			//open a socket to stop the blocking on "accept()".
			Socket temp_socket = new Socket("127.0.0.1", this.m_proxy_port);//$NON-NLS-1$
						
			//wait for the thread to end.
			int temp_count = 0;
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
		    				
				this.m_proxy_thread.cleanup();
			}
			catch(Throwable thr)
			{
				this.m_displayer.setError(TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_DISP_MSG_DIRTY_ERROR"));
				
				//do nothing.
			}//try/catch.
			
			this.m_displayer.setStatus(TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_DISP_MSG_DIRTY_OK"));
		}//if.
		
		this.m_displayer.removeButtonControl(this.m_stop_button_id);
				
		this.m_displayer.setStatus(TestEditorPlugin.getString("HTTP1_INTERCEPTOR_INVK_DISP_MSG_CAPT_COMPL_OK"));		
		
	}//function.
	
	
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
			catch(Http_1_1InterceptorInvokerException hiie) 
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