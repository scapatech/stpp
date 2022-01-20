package com.scapatech.web.collator.proxy;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

import org.eclipse.core.runtime.Platform;
import org.osgi.framework.Bundle;

import com.scapatech.testeditor.properties.WebPropertyManager;
import com.scapatech.utils.Utilities;
import com.scapatech.web.collator.WebCollatorException;

public class WebHelperProcess
{
	public static final String MEDIATOR_JAR_NAME = "web.jar";
	
	private static String m_CLASS_PATH;
	private static List m_CLASS_PATH_LIST;
	
	private static final String[] 	m_ECLIPSE_BUNDLES = new String[]{	"org.eclipse.core.runtime",
		 																"org.eclipse.swt.win32",
		 																"org.eclipse.jface", 
		 																"org.eclipse.ui.workbench",      
																		"org.eclipse.hyades.statistical.ui"};

	private static final String	m_ECLIPSE_CORE_RUNTIME_BUNDLE = "org.eclipse.core.runtime";
	private static final String m_ECLIPSE_OSGI = "org.eclipse.osgi_";
	
	private WebProperties webProperties;
	
	boolean debug;
	boolean debug_errors;
	
	String m_secure_classpath = "";
	
	public WebHelperProcess(WebProperties properties) throws WebCollatorException
	{
		this.webProperties = properties;
		
		openPropertiesFile();
		
		setEclipseClassPath();
	}
	
	/**
	 *	Open the properties and set the required data.
	 *
	 *	@throws WebCollatorException		Error.
	 */
	private final void openPropertiesFile()throws WebCollatorException
	{				
		PropertyManager props = new PropertyManager(webProperties);
		
		String tmp = null;
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.DEBUG)) != null)
			debug = tmp.equalsIgnoreCase("ON");
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.DEBUG_ERRORS)) != null)
			debug_errors = tmp.equalsIgnoreCase("ON");

		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.SECURE_CLASSPATH)) != null)
			m_secure_classpath = tmp;
	}	

	
	private final synchronized void setEclipseClassPath() throws WebCollatorException
	{				
	    try
	    {
	        if((m_CLASS_PATH_LIST != null) && (m_CLASS_PATH != null))
	        {
	            return;
	        }
	        
	        if(m_ECLIPSE_BUNDLES != null)
	        {
	            m_CLASS_PATH_LIST = (List)new ArrayList();
	     
				String ec_home = null;
				//toScreen("loading bundle - " + m_ECLIPSE_CORE_RUNTIME_BUNDLE + "\n");
				try
				{
					ec_home = getBundleURI(m_ECLIPSE_CORE_RUNTIME_BUNDLE);
					
					if(ec_home == null)
					{
					    String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_NO_BUNDLE_URI");
					    throw (new WebCollatorException(err_msg));
					}
				}
				catch(Throwable thr)
				{
				    //try the other eclpise bundles.
				    //this should only happen in development mode where the
				    //eclipse plugin may be part of a workspace.
				    for(int a=0; a<m_ECLIPSE_BUNDLES.length; ++a)
				    {
					    try
					    {				      
					        ec_home = getBundleURI(m_ECLIPSE_BUNDLES[a]);
					        
					        if(ec_home != null)
					        {
					            break;
							}
					    }
					    catch(Throwable thr2)
					    {
					    }
				    }
				}
					
				if(ec_home == null)
				{
				    String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_NO_BUNDLE_URI");
				    throw (new WebCollatorException(err_msg));
				}
																				
				//this seach is done on the relative to the eclipse plugins.
				//any entries that cannot be found here may be in the scapa
				//plugins.
				
				boolean osgi_plugin_found = findPluginSpecial(m_ECLIPSE_OSGI, ec_home);
																		
		        for(int a=0; a<m_ECLIPSE_BUNDLES.length; ++a)
		        {
		            boolean plugin_found = findPlugin(m_ECLIPSE_BUNDLES[a]);
		            
		            if(!plugin_found)
		            {
		                //maybe the plugin is in the scapa plugins?
		                StringBuffer temp_buffy = new StringBuffer();
		                temp_buffy.append(m_ECLIPSE_BUNDLES[a]);
		                temp_buffy.append('_');//$NON-NLS-1$		                
		                
		                plugin_found = findPluginSpecial(temp_buffy.toString(), Utilities.getStdPath());
		            }
		        }
		        
				//convert all the entries in the class path list to the class path string.
		        StringBuffer temp_buffer = new StringBuffer();
		        for(int a=0; a<m_CLASS_PATH_LIST.size(); ++a)
		        {
		            String cp_entry = (String)m_CLASS_PATH_LIST.get(a);
		            temp_buffer.append(cp_entry);		            		            
					temp_buffer.append(';');//$NON-NLS-1$	
		        }
		        
		        m_CLASS_PATH = temp_buffer.toString();	
	        }
	        else
	        {
	            String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_CANT_SET_ECL_CLASS");
		    	throw (new WebCollatorException(err_msg));
	        }	        
	    }
	    catch(Throwable thr)
	    {
	        if(thr instanceof WebCollatorException)
	        {
	            throw ((WebCollatorException)thr);
	        }
	        else
	        {
	            throw (new WebCollatorException(thr.getMessage()));
	        }
	    }
	}	
	
	private final boolean findPluginSpecial(String plugin_name, String ec_home)
	{	    	    		
	    boolean rtn = false;
	    
	    try
	    {
		    File ec_file = new File(ec_home);
			if(!ec_file.exists() || !ec_file.isDirectory())
			{
			    String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_ERR_SETTING_ECL_CLASS");
			    throw (new WebCollatorException(err_msg));
			}
			
			File parent_file = ec_file.getParentFile();
			if(parent_file == null)
			{
			    String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_NULL_SET_ECL_CLASS");
			    throw (new WebCollatorException(err_msg));
			}
							
			File[] plugins = parent_file.listFiles();
			if(plugins == null)
			{
			    String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_NO_PLUGINS_ECL_CLASS");
			    throw (new WebCollatorException(err_msg));
			}
		    
		    for(int a=0; a<plugins.length; ++a)
			{
			    File plugin_file = plugins[a];
				String file_path = plugin_file.getAbsolutePath();					
				
				int x = file_path.lastIndexOf(File.separatorChar);
				int y = file_path.length();
				if(x == -1)
			    {
				    String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_NO_SEP_CHAR_ECL_CLASS");
			    	throw (new WebCollatorException(err_msg));
			    }
				++x;
				
				if(y < x)
			    {
				    String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_SUBSTRING_ERR");
			    	throw (new WebCollatorException(err_msg));
			    }					
				
				String entry = file_path.substring(x, y);					
								
				if(entry.startsWith(plugin_name))
				{					    					    					    
				    List jar_list = (List)new ArrayList();
					getJARs(file_path, jar_list);
					
					for(int b=0; b<jar_list.size(); ++b)					    
					{						    						    
					    m_CLASS_PATH_LIST.add(jar_list.get(b));
					}
					
					rtn = true;
					return (rtn);
				}
			}
		    
			rtn = false;	    
			return (rtn);
	    }
	    catch(Throwable thr)
	    {
	        rtn = false;
	        return (rtn);
	    }		    
	}
	
	private final boolean findPlugin(String bundle_name)
	{	    	    		
	    boolean rtn = false;
	    
	    try
	    {
	        String bundle_uri = getBundleURI(bundle_name);
	        if(bundle_uri == null)
	        {
	            String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_ECL_BUNDLE_URI_ERR");
	            throw (new WebCollatorException(err_msg));
	        }
	        
			List jar_list = (List)new ArrayList();
			getJARs(bundle_uri, jar_list);
			
			for(int b=0; b<jar_list.size(); ++b)					    
			{				    			    
			    m_CLASS_PATH_LIST.add(jar_list.get(b));
			}
			
			rtn = true;
			return (rtn);
	    }
	    catch(Throwable thr)
	    {
	        rtn = false;
	    	return (rtn);
	    }	    
	}
	


	private final void getJARs(String bundle_uri, List list) throws WebCollatorException
	{	    		
	    try
	    {
	        File file = new File(bundle_uri);
			if(!file.exists())
			{
				String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_BUNDLE_NOT_EXIST");
	            throw (new WebCollatorException(err_msg));
			}
			if(!file.isDirectory())
			{
				String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_BUNDLE_NOT_DIR");
	            throw (new WebCollatorException(err_msg));
			}
			
			File[] files = file.listFiles();
			if(files == null)
			{
			    String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_BUNDEL_NOT_DIR_NULL");
	            throw (new WebCollatorException(err_msg));
			}
			
			for(int a=0; a<files.length; ++a)
			{
			    File jar_file = files[a];
			    
			    if(jar_file.exists() && jar_file.isFile())
			    {
			        String jar_path = jar_file.getAbsolutePath();
			        if(jar_path.endsWith(".jar"))//$NON-NLS-1$
			        {
			            list.add(jar_path);
			        }			        
			    }			    
			    else if(jar_file.exists() && jar_file.isDirectory())
			    {
			        //add the "bin" to the class path list.
			        String bin_path = jar_file.getAbsolutePath();
			        if(bin_path.endsWith("bin"))//$NON-NLS-1$
			        {
			            list.add(bin_path);
			        }
			        
			        String jar_path = jar_file.getAbsolutePath();
			        getJARs(jar_path, list);			        
			    }
			}			
	    }
	    catch(Throwable thr)
        {
	        if(thr instanceof WebCollatorException)
	        {
	            throw ((WebCollatorException)thr);
	        }
	        else
	        {
	            throw (new WebCollatorException(thr.getMessage()));
	        }
        }
	}

	private final String getBundleURI(String bundle_name) throws WebCollatorException
	{			
	    String rtn = null;
	    
	    try
	    {
	        if(bundle_name == null)
	        {
	            String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_BUNDLE_NULL");
	            throw (new WebCollatorException(err_msg));
	        }
	        
	        if(bundle_name.equals(""))
	        {
	            String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_BUNDLE_EMPTY_STR");
	            throw (new WebCollatorException(err_msg));
	        }	        	        
	        
	        Bundle bundle = Platform.getBundle(bundle_name);
	        
	        if(bundle == null)
	        {
	            String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_CANT_FIND_BUNDLE");
	            throw (new WebCollatorException(err_msg));
	        }
	        
			String location = bundle.getLocation();
			
			if(location == null)
	        {
	            String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_CANT_FIND_BUNDLE_NULL");
	            throw (new WebCollatorException(err_msg));
	        }
			
			if(location.equals(""))
	        {
	            String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_CANT_FIND_BUNDLE_EMPTY");
	            throw (new WebCollatorException(err_msg));
	        }
			
			//"initial@reference:file:D:/eclipse/plugins/org.eclipse.core.runtime_3.0.0/"
			//AA we get a relative path not absolute path ???
			
			int a = location.indexOf("file:");//$NON-NLS-1$
			int b = location.length();
			
			if(a == -1)
			{
			    //the bundle location is not a file.
			    //maybe a:
				//"update@/D:/eclipse/plugins/org.eclipse.core.boot_3.0.0/"
			    //
			    //or something like it?
			    
			    a = location.indexOf('/');//$NON-NLS-1$
			    if(a == -1)
			    {
					return (rtn);
			    }
			    else
			    {
			        ++a;
			    }
			}
			else
			{
				a += "file:".length();//$NON-NLS-1$
			}
			
			if(b < a)
			{
			    String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_SUBSTRING_ERR");
			    throw (new WebCollatorException(err_msg));
			}			
			String file_str = location.substring(a, b);			
			
			//TODO AA file_str is relative to launch path so dependent on where we started eclipse from
			file_str = System.getenv("SCAPA_INST")+"scapatools\\eclipse\\"+file_str;
						
			File file = new File(file_str);
			file_str = file.getAbsolutePath(); //to get consistent format C:\dir\dir\file.jar or similar not C:\dir\dir/file.jar
			
			//AA skip check - will fail even if bundle is present
			/*
			if(!file.exists())
			{
				String err_msg = WebStrings.getString("HTTP_HELPER_ERR_MSG_BUNDLE_NOT_EXIST");
	            throw (new WebCollatorException(err_msg));
			}
			if(!file.isDirectory())
			{
				String err_msg = WebStrings.getString("HTTP_HELPER_ERR_MSG_BUNDLE_NOT_DIR");
	            throw (new WebCollatorException(err_msg));
			}
			*/

			rtn = file_str;
			return (rtn);
	    }
	    catch(Throwable thr)
	    {
	        if(thr instanceof WebCollatorException)
	        {
	            throw ((WebCollatorException)thr);
	    	}
	        else
	        {
	            throw (new WebCollatorException(thr.getMessage()));
	        }
		}
	}

	public final void runJavaInExternalProcess(String java_class_name, String[] args) throws WebCollatorException
	{
		try
		{
			String std_path = Utilities.getStdPath();
			
			String parent_dir = getParentDirName(std_path);
						
			String secure_classpath = getValidSecureClassPath();
			
			String java_class_path = getSystemClassPath();
			
			StringBuffer buffy1 = new StringBuffer();
			buffy1.append(System.getProperty("java.home"));//$NON-NLS-1$
			buffy1.append("\\bin\\javaw.exe");//$NON-NLS-1$						
			
			StringBuffer buffy2 = new StringBuffer();
			buffy2.append("-Dscapa.root=");//$NON-NLS-1$
			buffy2.append(std_path);
			
			StringBuffer buffy3 = new StringBuffer();			
			buffy3.append("\"");//$NON-NLS-1$
			buffy3.append(std_path);
			buffy3.append("\\bin;");//$NON-NLS-1$			
			buffy3.append(parent_dir);
			buffy3.append("\\com.scapatech.sdom\\bin;");//$NON-NLS-1$			
			buffy3.append(parent_dir);
			buffy3.append("\\com.scapatech.utils\\bin;");//$NON-NLS-1$			
			buffy3.append(parent_dir);
			buffy3.append("\\" + WebHelperCertificates.CONNECTOR_NAME + "\\bin;");//$NON-NLS-1$									
			buffy3.append(java_class_path);
			if(m_CLASS_PATH != null)
			{
				buffy3.append(m_CLASS_PATH);
			}
			buffy3.append(std_path);
			buffy3.append("\\runtime\\scapa.jar;");//$NON-NLS-1$			
			buffy3.append(parent_dir);
			buffy3.append("\\com.scapatech.sdom");//$NON-NLS-1$
			buffy3.append(getScapaVersionOf("com.scapatech.sdom"));//$NON-NLS-1$
			buffy3.append("\\runtime\\sdom.jar;");//$NON-NLS-1$
			buffy3.append(parent_dir);
			buffy3.append("\\com.scapatech.utils");//$NON-NLS-1$
			buffy3.append(getScapaVersionOf("com.scapatech.utils"));			
			buffy3.append("\\runtime\\utils.jar;");//$NON-NLS-1$
			buffy3.append(std_path);
			buffy3.append("\\runtime\\jsse.jar;");//$NON-NLS-1$
			buffy3.append(std_path);
			buffy3.append("\\runtime\\jnet.jar;");//$NON-NLS-1$
			buffy3.append(std_path);
			buffy3.append("\\runtime\\jcert.jar;");//$NON-NLS-1$
			buffy3.append(std_path);
			buffy3.append("\\applications\\" + WebHelperCertificates.CONNECTOR_NAME + "\\" + MEDIATOR_JAR_NAME + ";");//$NON-NLS-1$
			buffy3.append(secure_classpath);
			buffy3.append("\"");//$NON-NLS-1$
			
			//StringBuffer buffy4 = new StringBuffer();
			
			String[] run_str_array = null;
			
			if(args != null)
			{
				run_str_array = new String[5+args.length];
				
				for(int a=0; a<args.length; ++a)
				{
					run_str_array[5+a] = args[a];
				}
			}
			else
			{
				run_str_array = new String[5];
			}
			
			run_str_array[0] = buffy1.toString();
			run_str_array[1] = buffy2.toString();
			run_str_array[2] = "-classpath";//$NON-NLS-1$
			run_str_array[3] = buffy3.toString();
			run_str_array[4] = java_class_name;						
			
			runExternalProcess(run_str_array, debug, debug_errors);	        						
	     }
	     catch(Throwable thr)
	     {
			if(thr instanceof WebCollatorException)
			{
				throw ((WebCollatorException)thr);
			}
			else
			{
				throw (new WebCollatorException(thr.getMessage()));
			}
	     }
	}

	/**
	 *	This function will run a process with the supplied parameters.
	 *
	 *	@param params						The string array of parameters.
	 *	@param debug						Debug mode.
	 *	@param debug_errors					Debug errors mode.
	 *	@throws WebCollatorException		Error.
	 */
	public final String runExternalProcess(String[] params, boolean debug, boolean debug_errors) throws WebCollatorException
	{	    	    
		String rtn = "";
		
		try
		{
			if(debug)
			{
				StringBuffer temp_buffer = new StringBuffer();
				temp_buffer.append("\n\n");
				temp_buffer.append(WebProxyPresentationStrings.get("HTTP_HELPER_BUFFER_RUN_EXT_PROCESS"));
				temp_buffer.append("\n");
				temp_buffer.append("*****************************************\n");
								
				for(int a=0; a<params.length; ++a)
				{		
					temp_buffer.append("["+params[a]+"]\n");					
				}
				
				temp_buffer.append("*****************************************\n");
				temp_buffer.append(WebProxyPresentationStrings.get("HTTP_HELPER_BUFFER_RUN_EXT_PROCESS_END"));
				temp_buffer.append("\n\n");
				
				WebProxyServer.toScreen(temp_buffer.toString());
			}
		}
		catch(Throwable thr)
		{
			if(debug_errors)
			{
				thr.printStackTrace();
			}
		}
	
		try
		{						
			Runtime runtime = Runtime.getRuntime();

			Process process = runtime.exec(params);
						
			InputStream in_stream = process.getInputStream();						
			InputStream err_stream = process.getErrorStream();
			
			//need to use two threads to read the in/err streams to
			//prevent deadlock when printing errors to std out/err streams.			
			StreamReaderThread thread_in = new StreamReaderThread(in_stream, debug, debug_errors);
																
			StreamReaderThread thread_err = new StreamReaderThread(err_stream, debug, debug_errors);
			thread_in.start();
			thread_err.start();
			
			int exit_code = process.waitFor();
			
			//at this point the external process has terminated so the 2 threads
			//reading the in/err stream should have terminated also. interrupt
			//them to stop them running anyway.
			try
			{
				if(thread_in.isAlive())
				{
					thread_in.interrupt();
				}//if.
			}
			catch(Throwable thr)
			{				
			}//try/catch.
			
			try
			{
				if(thread_err.isAlive())
				{
					thread_err.interrupt();
				}//if.
			}
			catch(Throwable thr)
			{				
			}//try/catch.
			
			if(((int)exit_code) != ((int)0))
			{	
				String run_msg = "";//$NON-NLS-1$
				if(params != null)
				{
					if(((int)params.length) > ((int)0))
					{
						run_msg = params[0];
					}//if.
				}//if.							
				
				StringBuffer temp_buffer = new StringBuffer();
				temp_buffer.append(WebProxyPresentationStrings.get("HTTP_HELPER_BUFFER_ERR_EXEC_EXT_PROC"));
				temp_buffer.append(" \"");
				temp_buffer.append(run_msg);
				temp_buffer.append("\".");
				
				String err_msg = temp_buffer.toString();
				throw (new WebCollatorException(err_msg));
			}//if.
			
			rtn = thread_in.getOutput();
		}
		catch(IOException ioe)
		{
			throw (new WebCollatorException(ioe));
		}
		catch(InterruptedException ie)
		{
			throw (new WebCollatorException(ie));
		}//try/catch.
		
		return rtn;
	}

	/**
	 *	Inner class used to read input streams. This is needed when reading
	 *	the streams whilst running an external process.
	 */
	private final class StreamReaderThread extends Thread
	{
		private InputStream m_in_stream = null;
		
		private StringBuffer m_in_buffer = null;
				
		private boolean m_to_screen = false;
		private boolean m_debug_errors = false;						
		
		protected String getOutput(){
			return m_in_buffer.toString();
		}
		
		/**
		 *	Constructor.
		 *
		 *	@param in_stream					The input stream.
		 *	@param to_screen					Print to screen mode.
		 *	@param debug_errors					Debug errors mode.
		 *	@throws WebCollatorException		Error.
		 */
		public StreamReaderThread(InputStream in_stream, boolean to_screen, boolean debug_errors) throws WebCollatorException
		{
			this.m_in_stream = in_stream;
			this.m_in_buffer = new StringBuffer();
			this.m_to_screen = to_screen;
			this.m_debug_errors = debug_errors;			
		}
		
		
		/**
		 *	The run function of this thread. This will read the input stream.
		 */
		public final void run()
		{
			try
			{
				int in_byte = -1;
				
				//read until stream closes.				
				while( ((int)(in_byte = this.m_in_stream.read())) != ((int)-1))
				{								
					this.m_in_buffer.append((char)in_byte);
				}//while.
				
				//print to screen.
				if(this.m_to_screen)
				{
					if( ((int)this.m_in_buffer.length()) > ((int)0) )
					{
						StringBuffer temp_buffer = new StringBuffer();
						temp_buffer.append("\n\n");
						temp_buffer.append(WebProxyPresentationStrings.get("HTTP_HELPER_BUFFER_EXT_PROC_STR"));
						temp_buffer.append("\n");
						temp_buffer.append("*****************************************\n");
						temp_buffer.append("[");
						temp_buffer.append(m_in_buffer.toString());
						temp_buffer.append("]");
						temp_buffer.append("\n*****************************************");
						temp_buffer.append("\n\n");						
						
						WebProxyServer.toScreen(temp_buffer.toString());
					}//if.
				}//if.																
			}
			catch(Throwable thr)
			{
				if(this.m_debug_errors)
				{
					thr.printStackTrace();
					
					StringBuffer temp_buffer = new StringBuffer();
					temp_buffer.append(WebProxyPresentationStrings.get("HTTP_HELPER_BUFFER_ERR_STREAM_READ"));
					temp_buffer.append(" [");
					temp_buffer.append(m_in_buffer.toString());
					temp_buffer.append("]\n");
					
					WebProxyServer.toScreen(temp_buffer.toString());
				}//if.								
						
			}//try/catch.
			
		}//function.
	}
	
	private final String getParentDirName(String kid) throws WebCollatorException
	{				
	    try
	    {
	        String rtn  = null;
	        
	        if(kid == null)	        
	        {
	            String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_KID_NULL_STR");
	            throw (new WebCollatorException(err_msg));
	        }
	        
	        if(kid.equals(""))
	        {
	            String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_KID_EMPTY_STR");
	            throw (new WebCollatorException(err_msg));
	        }
	        
	        File file = new File(kid);
	        
	        if(!file.exists())
	        {
	            StringBuffer err_msg = new StringBuffer();
				err_msg.append(WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_KID_DOESNT_EXIST"));
				err_msg.append(": [");
				err_msg.append(kid);
				err_msg.append("]");
	            
	            throw (new WebCollatorException(err_msg.toString()));
	        }
	        
	        if(!file.isDirectory())
	        {	            
	            StringBuffer err_msg = new StringBuffer();
				err_msg.append(WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_KID_NOT_DIR_ERR"));
				err_msg.append(": [");
				err_msg.append(kid);
				err_msg.append("]");
	            
	            throw (new WebCollatorException(err_msg.toString()));
	        }
	        
	        File parent = file.getParentFile();
	        
	        if(parent == null)
	        {
	            StringBuffer err_msg = new StringBuffer();
				err_msg.append(WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_PARENT_NULL_ERR"));
				err_msg.append(": [");
				err_msg.append(kid);
				err_msg.append("]");
	            
	            throw (new WebCollatorException(err_msg.toString()));
	        }
	        
	        if(!parent.exists())
	        {	            
	            StringBuffer err_msg = new StringBuffer();
				err_msg.append(WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_PARENT_DOESNT_EXIST"));
				err_msg.append(": [");
				err_msg.append(kid);
				err_msg.append("]");
	            
	            throw (new WebCollatorException(err_msg.toString()));
	        }
	        
	        if(!parent.isDirectory())
	        {	            
	            StringBuffer err_msg = new StringBuffer();
				err_msg.append(WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_PARENT_NOT_DIR_ERR"));
				err_msg.append(": [");
				err_msg.append(kid);
				err_msg.append("]");
	            
	            throw (new WebCollatorException(err_msg.toString()));
	        }
	        
	        rtn = parent.getAbsolutePath();
	        
	        return (rtn);
	    }
		catch(Throwable thr)
	    {
	        if(thr instanceof WebCollatorException)
	        {
	            throw ((WebCollatorException)thr);
	        }
	        else
	        {
	            throw (new WebCollatorException(thr));
	        }
	    }
	}
	
	private final String getScapaVersionOf(String scapa_plugin)throws WebCollatorException
	{
	    try
	    {
	        String rtn = null;
	        
	        String std_path = Utilities.getStdPath();
	        
	        if(std_path == null)
	        {
	            //String err_msg = "std_path was null error.";
	            String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_WAS_NULL_ERR");
	            throw (new WebCollatorException(err_msg));
	        }
	        
	        if(std_path.equalsIgnoreCase(""))
	        {
	            String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_WAS_EMPTY_ERR");
	            throw (new WebCollatorException(err_msg));
	        }
	        
	        if(scapa_plugin.equalsIgnoreCase("com.scapatech.hyades.core"))//$NON-NLS-1$
	        {
		        if(std_path.endsWith("com.scapatech.hyades.core"))//$NON-NLS-1$
		        {
		            rtn = "";	            
		            return (rtn);
		        }
			}
	        else
	        {	        	
				//
				//change 'std_path' to e.g. "com.scapatech.utils" maybe + "_3.1.1".
				//	        	 
	        	 
				String parent_dir_name = getParentDirName(std_path);
				File parent_file = new File(parent_dir_name);
				String[] child_dir_names = parent_file.list();
				
				if(child_dir_names == null)
				{
					StringBuffer temp_buffer = new StringBuffer();
					temp_buffer.append(WebProxyPresentationStrings.get("HTTP_HELPER_BUFFER_ERR_LOCATING"));
					temp_buffer.append(" \"");
					temp_buffer.append(scapa_plugin);
					temp_buffer.append("\" ");
					temp_buffer.append(WebProxyPresentationStrings.get("HTTP_HELPER_BUFFER_ERR_LOCATING1"));
					temp_buffer.append(" \"");
					temp_buffer.append(parent_dir_name);
					temp_buffer.append("\".");
					
					throw (new WebCollatorException(temp_buffer.toString()));
				}								
				
				for(int a=0; a<child_dir_names.length; ++a)
				{
					if(child_dir_names[a].lastIndexOf(scapa_plugin) != -1)
					{
						std_path = child_dir_names[a];
					}
				}
	        }	        	        	        	        	        	        	        	        
	        	        	        	        	        	        
	        if(std_path.endsWith(scapa_plugin))
	        {
	            rtn = "";//$NON-NLS-1$	            
	            return (rtn);
	        }
	        
	        int start_index = std_path.lastIndexOf("_");//$NON-NLS-1$
	        	        	        
	        if(start_index != -1)
	        {
	        	rtn = std_path.substring(start_index, std_path.length());
	        }
	        else
	        {
	            String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_STD_DOESNT_CONTAIN");
	            throw (new WebCollatorException(err_msg));
	    	}
	        
			return (rtn);
		}
	    catch(Throwable thr)
	    {
	        if(thr instanceof WebCollatorException)
	        {
	            throw ((WebCollatorException)thr);
	        }
	        else
	        {
	            throw (new WebCollatorException(thr));
	        }
	    }
	}

	/**
	 *	This function will check the "SECURE_CLASSPATH" entry in the properties
	 *	file and return a string with all the valid classpath entries.
	 *	 
	 *	@return rtn		The valid classpath string.
	 */
	private final String getValidSecureClassPath()
	{				
		String rtn = "";//$NON-NLS-1$
		
		if(!this.m_secure_classpath.equalsIgnoreCase(""))//$NON-NLS-1$
		{
			StringTokenizer tokenizer = new StringTokenizer(this.m_secure_classpath, ";");//$NON-NLS-1$
			int size = tokenizer.countTokens();			
			
			for(int a=0; ((int)a) < ((int)size); ++a)
			{
				try
				{
					String token = tokenizer.nextToken();
					File temp_file = new File(token);
					URL temp_url = temp_file.toURL();
					
					rtn += token+";";//$NON-NLS-1$
				}
				catch(Throwable thr)
				{
					if(debug_errors)
					{
						thr.printStackTrace();
					}//if.
										
				}//try/catch.
			}//for.
									
		}//if.
		
		return (rtn);
		
	}//function.

	private final String getSystemClassPath() throws WebCollatorException
	{				
	    try
	    {
		    String rtn = null;
				
			try
			{
				rtn = System.getProperty("java.class.path");//$NON-NLS-1$				
				
				if(rtn != null)
				{
				    if(!rtn.endsWith(";"))//$NON-NLS-1$
				    {
				        StringBuffer temp_buffer = new StringBuffer();
				        temp_buffer.append(rtn);
				        temp_buffer.append(";");//$NON-NLS-1$
				        
				        rtn = temp_buffer.toString();
				    }
				}
			}
			catch(Throwable thr)
			{
			}
			
			if(rtn == null)
			{
			    rtn = "";//$NON-NLS-1$
			}
			
			return (rtn);
	    }
	    catch(Throwable thr)
	    {
	        if(thr instanceof WebCollatorException)
	        {
	            throw ((WebCollatorException)thr);
	        }
	        else
	        {
	            throw (new WebCollatorException(thr));
	        }
	    }
	}
}
