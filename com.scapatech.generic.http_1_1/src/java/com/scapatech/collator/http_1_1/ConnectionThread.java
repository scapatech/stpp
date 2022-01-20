package com.scapatech.collator.http_1_1;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.StringTokenizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.eclipse.jface.preference.IPreferenceStore;

import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.properties.HTTPPropertyManager;

public class ConnectionThread extends Thread
{
	protected IPreferenceStore		m_preference_store = null;
	protected ArrayList				m_http_header_change_list = null;
	
	protected boolean				m_run_in_eclipse = false;
	protected String				m_oracle_forms_proxy_host = null;
	protected int					m_oracle_forms_proxy_port = -1;
	protected boolean				m_oracle_forms_socket_capture = false;
	protected boolean 				m_log_http_requests_mode = true;
	
	protected PropertyManager 		m_property_manager = null;
	protected HttpHelper 			m_helper = null;
	
	protected long 					m_id = -1;
	
	//normal sockets/inputstreams/outputstreams.
	protected Socket 				m_client_socket = null;
	protected Socket 				m_server_socket = null;		
	protected InputStream 			m_client_input = null;
	protected OutputStream 			m_client_output = null;	
	protected InputStream 			m_server_input = null;
	protected OutputStream 			m_server_output = null;
	
	//if SSL is enabled then the client/server SSL sockets etc.
	//will be stored here.
	protected SSLServerThread 		m_ssl_server_thread = null;
	
	//used to transfer raw ssl bytes between streams as part of the
	//encrypt/decrypt process.
	protected SSLReaderThread 		m_thread_a = null;
	protected SSLReaderThread 		m_thread_b = null;
	
	//these are used to manage keys/certificates.
	protected KeyBoss 				m_key_boss = null;
	protected TrustedCertificateBoss 	m_trust_boss = null;			
	
	//LOCAL sockets/inputstreams/outputstreams used to read decrypt ssl data.
	protected Socket 				m_ssl_LOCAL_client_socket = null;
	protected Socket 				m_ssl_LOCAL_server_socket = null;	
	protected InputStream 			m_ssl_LOCAL_client_input = null;
	protected OutputStream 			m_ssl_LOCAL_client_output = null;
	protected InputStream 			m_ssl_LOCAL_server_input = null;
	protected OutputStream 			m_ssl_LOCAL_server_output = null;
	
	//REMOTE sockets/inputstreams/outputstreams used to send encrypted data.
	protected Socket 				m_ssl_REMOTE_socket = null;
	protected InputStream 			m_ssl_REMOTE_input = null;
	protected OutputStream 			m_ssl_REMOTE_output = null;
	
	protected boolean 				m_forward_to_proxy = false;
	protected String 				m_forward_to_host_name = "";//$NON-NLS-1$
	protected int 					m_forward_to_port_number = -1;
	protected String 				m_forward_to_version = "1.1";//$NON-NLS-1$
	
	protected boolean 				m_ssl_mode = false;
	protected int 					m_ssl_port = -1;
	
	protected HttpProxyServer 		m_http_proxy = null;
	
	protected LogManager 			m_log_manager = null;				
	
	public static final String 		m_END_OF_STREAM_MSG = TestEditorPlugin.getString("CONNECTION_THREAD_ERR_MSG_UNX_END");
	public static final String 		m_END_OF_STREAM_MSG_2 = TestEditorPlugin.getString("CONNECTION_THREAD_ERR_MSG_UNX_END_READ");
	
	protected long 					m_request_count = 0;
	
	protected String 				m_key_store_file = "";//$NON-NLS-1$
	protected String 				m_key_store_pwd = "";//$NON-NLS-1$
	protected String 				m_key_store_type = "";//$NON-NLS-1$
	
	protected boolean 				m_debug = false;
	protected boolean 				m_debug_errors = false;			
	
	protected String 				m_secure_connect_to = "";//$NON-NLS-1$
	
	//default buffer size when buffered input streams are used.
	//the default size is 2048 if this one isn't used when creating the
	//buffered input stream.
	protected final int 			m_buffer_size = 4096;		
	
	protected String 				m_server_cipher = "";//$NON-NLS-1$
	
	protected String 				m_proxy_authentication = "";//$NON-NLS-1$
	protected boolean 				m_proxy_needs_auth = false;	
	protected String 				m_proxy_info = "";//$NON-NLS-1$
	protected boolean 				m_proxy_info_response = false;

	protected boolean				m_debug_to_file = false;
	protected String				m_debug_file_uri = null;
	
	private HashMap					m_map = null;
	
	/**
	 *	Empty constructor.
	 */
	protected ConnectionThread()
	{
		super();		
	}//constructor.		

	/**
	 *	Construct the object.
	 *
	 *	@param http_proxy					The "HttpProxyServer" object.
	 *	@param logger						The log manger object.
	 *	@param id							ID of connection.
	 *	@param socket						The socket connected to the client.	 
	 *	@param ssl_port						The port that the ssl server socket is listening on.	 
	 *	@param ssl_thread					The thread the ssl server is running in.	 	 
	 *	@throws HttpCollatorException		Error!
	 */
	public ConnectionThread(HttpProxyServer http_proxy,
							LogManager logger,
							long id, 
							Socket socket, 														
							int ssl_port,							
							SSLServerThread ssl_thread,
							boolean	log_http_requests_mode,
							boolean oracle_forms_socket_capture,
							String oracle_forms_proxy_host,
							int oracle_forms_proxy_port,
							boolean run_in_eclipse)throws HttpCollatorException
	{
		super();												
		
		m_run_in_eclipse = run_in_eclipse;	
		m_oracle_forms_proxy_host = oracle_forms_proxy_host;
		m_oracle_forms_proxy_port = oracle_forms_proxy_port;
		m_oracle_forms_socket_capture = oracle_forms_socket_capture;
		m_log_http_requests_mode = log_http_requests_mode;
		
		this.m_helper = new HttpHelper(run_in_eclipse);				
		this.m_key_boss = new KeyBoss(run_in_eclipse);
		this.m_trust_boss = new TrustedCertificateBoss(run_in_eclipse);	
		m_map = new HashMap();
		
		openPropertiesFile();
						
		try
		{						
			this.m_http_proxy = http_proxy;
						
			m_log_manager = logger;
						
			this.m_id = id;
			this.m_client_socket = socket;									
			this.m_ssl_port = ssl_port;			
			this.m_ssl_server_thread = ssl_thread;			
						
			//get the client input/output streams.
			this.m_client_input = new BufferedInputStream(this.m_client_socket.getInputStream(), this.m_buffer_size);
			this.m_client_output = this.m_client_socket.getOutputStream();
		}
		catch(SocketException se)
		{
			throw (new HttpCollatorException(se));
		}
		catch(IOException ioe)
		{
			throw (new HttpCollatorException(ioe));
		}//try/catch.
		
		if(m_run_in_eclipse)
		{
			if(TestEditorPlugin.getDefault() != null)
			{
				m_preference_store = (TestEditorPlugin.getDefault().getPreferenceStore());
			}
		}
		
		String temp_string = null;
		m_http_header_change_list = new ArrayList();
		
		if(m_run_in_eclipse)
		{
			//1.
			temp_string = m_preference_store.getString(HTTPPropertyManager.HTTP_HEADER_CHANGE_1);//$NON-NLS-1$
			
			if(temp_string != null)
			{
				if(!temp_string.equalsIgnoreCase("NULL") && !temp_string.equalsIgnoreCase(""))//$NON-NLS-1$ //$NON-NLS-2$
				{
					m_http_header_change_list.add(temp_string);
				}
			}
			
			//2.
			temp_string = m_preference_store.getString(HTTPPropertyManager.HTTP_HEADER_CHANGE_2);//$NON-NLS-1$
			
			if(temp_string != null)
			{
				if(!temp_string.equalsIgnoreCase("NULL") && !temp_string.equalsIgnoreCase(""))//$NON-NLS-1$ //$NON-NLS-2$
				{
					m_http_header_change_list.add(temp_string);
				}
			}
			
			//3.
			temp_string = m_preference_store.getString(HTTPPropertyManager.HTTP_HEADER_CHANGE_3);//$NON-NLS-1$
			
			if(temp_string != null)
			{
				if(!temp_string.equalsIgnoreCase("NULL") && !temp_string.equalsIgnoreCase(""))//$NON-NLS-1$ //$NON-NLS-2$
				{
					m_http_header_change_list.add(temp_string);
				}
			}
			
			//4.
			temp_string = m_preference_store.getString(HTTPPropertyManager.HTTP_HEADER_CHANGE_4);//$NON-NLS-1$
			
			if(temp_string != null)
			{
				if(!temp_string.equalsIgnoreCase("NULL") && !temp_string.equalsIgnoreCase(""))//$NON-NLS-1$ //$NON-NLS-2$
				{
					m_http_header_change_list.add(temp_string);
				}
			}
			
			//5.
			temp_string = m_preference_store.getString(HTTPPropertyManager.HTTP_HEADER_CHANGE_5);//$NON-NLS-1$
			
			if(temp_string != null)
			{
				if(!temp_string.equalsIgnoreCase("NULL") && !temp_string.equalsIgnoreCase(""))//$NON-NLS-1$ //$NON-NLS-2$
				{
					m_http_header_change_list.add(temp_string);
				}
			}
		}
		
		try
		{
			if(m_http_proxy != null)
			{
				m_debug_to_file = m_http_proxy.getDebugToFile();
				m_debug_file_uri = m_http_proxy.getHTTPDebugDirectory();
			}
		}
		catch(Throwable thr)
		{
			if(thr instanceof HttpCollatorException)
			{
				throw ((HttpCollatorException)thr);
			}			
			else
			{
				throw (new HttpCollatorException(thr));
			}			
		}
		
	}//constructor.	
	
	protected final void modifyHTTPRequestHeaders(HttpRequest http_request)throws HttpCollatorException
	{
		try
		{						
			for(int a=0; a<m_http_header_change_list.size(); ++a)
			{								
				String change_header = (String)m_http_header_change_list.get(a);																
				StringTokenizer tokenizer = new StringTokenizer(change_header,
																		":");//$NON-NLS-1$
																		
				if(!(tokenizer.countTokens() >= 2))
				{							
					String err_msg = TestEditorPlugin.getString("CONNECTION_THREAD_ERR_MSG_MODHTTPREQUESTHEAD");
					(new HttpCollatorException(err_msg)).printStackTrace();
					
					continue;
				}
				
				String change_header_name = tokenizer.nextToken();
				String change_header_value = null;
				StringBuffer temp_buffer = new StringBuffer();
				
				while(tokenizer.hasMoreTokens())
				{
					temp_buffer.append(tokenizer.nextToken());
				}
				
				change_header_value = temp_buffer.toString();
				
				while(change_header_value.startsWith(" "))//$NON-NLS-1$
				{
					change_header_value = change_header_value.substring(1,
																		change_header_value.length());
																		
					if(change_header_value.length() == 0)
					{
						change_header_value = "";//$NON-NLS-1$
						break;
					}
				}								
				
				ArrayList all_headers = http_request.getHeaders();				
				boolean header_changed = false;			
				
				for(int b=0; b<all_headers.size(); ++b)
				{										
					HttpHeader header = (HttpHeader)all_headers.get(b);
					String header_name = header.getName();
					
					if(change_header_name.equalsIgnoreCase(header_name))
					{
						http_request.setModified(true);						
						header_changed = true;
						header.setValue(change_header_value);
					}
				}
				
				if(!header_changed)
				{										
					http_request.addHeader(new HttpHeader(change_header_name, change_header_value));
				}
			}						
		}
		catch(Throwable thr)
		{
			if(thr instanceof HttpCollatorException)
			{
				throw ((HttpCollatorException)thr);
			}
			else
			{
				throw (new HttpCollatorException(thr));
			}
		}
	}
	
	/**
	 *	Open the properties and set the required data.
	 *
	 *	@throws HttpCollatorException		Error.
	 */
	protected final void openPropertiesFile()throws HttpCollatorException
	{				
		this.m_property_manager = new PropertyManager();				
		
		//	DEBUG_PROPERTIES
		
		//	DEBUG		
		//	DEBUG_ERRORS
		
		//	KEYSTORE
		//	KEYSTORE_PASSWORD
		//	KEYSTORE_TYPE
								
		//	TARGET_PROXY_HOST
		//	TARGET_PROXY_PORT
		//	TARGET_SERVER_HTTP_VERSION
		
		//	SECURE_CIPHER_SUITE_SERVER				
		
		boolean debug_properties = false;
		String debug_properties_str = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.DEBUG_PROPERTIES);//$NON-NLS-1$ //$NON-NLS-2$
		if(debug_properties_str != null)
		{
			if(debug_properties_str.equalsIgnoreCase("ON"))//$NON-NLS-1$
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
		
		this.m_key_store_file = HttpHelper.m_DEFAULT_KEYSTORE;
		String temp_a = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.KEYSTORE);//$NON-NLS-1$ //$NON-NLS-2$
		if(temp_a != null)
		{			
			this.m_key_store_file = temp_a;
		}//if.
		
		this.m_key_store_pwd = HttpHelper.m_DEFAULT_KEYSTORE_PASSWORD;
		String temp_b = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.KEYSTORE_PASSWORD);//$NON-NLS-1$ //$NON-NLS-2$
		if(temp_b != null)
		{
			this.m_key_store_pwd = temp_b;
		}//if.
		
		this.m_key_store_type = HttpHelper.m_DEFAULT_KEYSTORE_TYPE;
		String temp_c = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.KEYSTORE_TYPE);//$NON-NLS-1$ //$NON-NLS-2$
		if(temp_c != null)
		{
			this.m_key_store_type = temp_c;
		}//if.
		
		String host_name = "";//$NON-NLS-1$
		String temp_d = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.TARGET_PROXY_HOST);//$NON-NLS-1$ //$NON-NLS-2$		
		if(temp_d != null)
		{
			host_name = temp_d;
		}//if.
		
		String port_number = "";//$NON-NLS-1$
		String temp_e = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.TARGET_PROXY_PORT);//$NON-NLS-1$ //$NON-NLS-2$								
		if(temp_e != null)
		{
			port_number = temp_e;
		}//if.
																										
		String forward_to_version = HttpHelper.m_DEFAULT_TARGET_SERVER_HTTP_VERSION;
		String temp_f = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.TARGET_SERVER_HTTP_VERSION);//$NON-NLS-1$ //$NON-NLS-2$
		if(temp_f != null)
		{
			forward_to_version = temp_f;
		}//if.
		
		String server_cipher = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.SECURE_CIPHER_SUITE_SERVER);//$NON-NLS-1$ //$NON-NLS-2$
		if(server_cipher != null)
		{
			this.m_server_cipher = server_cipher;
		}//if.
		
		if(	!host_name.equalsIgnoreCase("")//$NON-NLS-1$
			&&
		  	!port_number.equalsIgnoreCase("")//$NON-NLS-1$
		  )
		{			
			this.m_forward_to_proxy = true;
			this.m_forward_to_host_name = host_name;
			this.m_forward_to_port_number = Integer.parseInt(port_number);
			this.m_forward_to_version = forward_to_version;
		}//if.
		
		if(debug_properties)
		{												
			this.m_helper.toScreen("KEYSTORE=\""+this.m_key_store_file+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$//$NON-NLS-3$
			this.m_helper.toScreen("KEYSTORE_PASSWORD=\""+this.m_key_store_pwd+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
			this.m_helper.toScreen("KEYSTORE_TYPE=\""+this.m_key_store_type+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
			
			this.m_helper.toScreen("TARGET_PROXY_HOST=\""+this.m_forward_to_host_name+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
			this.m_helper.toScreen("TARGET_PROXY_PORT=\""+this.m_forward_to_port_number+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
			this.m_helper.toScreen("TARGET_SERVER_HTTP_VERSION=\""+this.m_forward_to_version+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$//$NON-NLS-3$
			
			this.m_helper.toScreen("SECURE_CIPHER_SUITE_SERVER=\""+this.m_server_cipher+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
		}//if.				
		
	}//function.
	
	
	/**
	 *	The run method of this thread object.
	 */
	public void run()
	{
		try
		{
			//this will be set to "true" when any part of the connection breaks.
			boolean connection_dead = false;
			
			while(!connection_dead)//loop whilst the connection is alive
			{
				//add 1 to the request count.
				this.m_request_count++;
				
				//create the HTTP request object.
				HttpRequest http_request = new HttpRequest(	this.m_id,
															this.m_request_count, 
															this.m_client_input,
															this.m_client_output,
															this.m_debug,
															this.m_debug_errors,
															this.m_ssl_mode,
															this.m_ssl_LOCAL_server_socket,
															this.m_ssl_REMOTE_socket,
															this.m_ssl_LOCAL_server_socket,
															this.m_http_proxy,
															m_oracle_forms_socket_capture,
															false,															
															m_run_in_eclipse);
				
				//is the connection in SSL mode.
				if(this.m_ssl_mode)
				{
					//need to change the input/output streams.
					setSecureTransaction(http_request);
				}//if.
				
				if(this.m_forward_to_proxy)
				{
					http_request.setProxy(true);
					http_request.setProxyHost(this.m_forward_to_host_name);
					http_request.setProxyPort(""+this.m_forward_to_port_number);
				}//if.
				
				try
				{
					//process the HTTP request.
					boolean is_secure_request = processHTTPRequest(http_request);
					
					//must have been a request for a secure connection.
					if(is_secure_request)
					{
						//subtract 1 from the request count. the ssl handshake
						//should not count as a transaction.
						this.m_request_count--;
																		
						//skip the rest of this iteration.
						continue;
					}//if.
				}
				catch(HttpCollatorException hce)
				{					
					if(hce.getMessage().equalsIgnoreCase(ConnectionThread.m_END_OF_STREAM_MSG))
					{
						//if the error is "ConnectionThread.m_END_OF_STREAM_MSG"
						//then the input stream has closed. dump the current contents
						//of the request buffer to the output stream.
						
						//the request buffer can contain only the request line and any headers.
						//the body of the request will not be be in the buffer.
						
						//dump the request bytes.
						http_request.dumpBytes();
						
						//continue to try and process the HTTP response.
					}
					else if(hce.getMessage().equalsIgnoreCase(ConnectionThread.m_END_OF_STREAM_MSG_2))
					{
						//if the error is "ConnectionThread.m_END_OF_STREAM_MSG_2"
						//then the input stream closed while reading the entity body.
						
						//the request line and headers will have already been sent as
						//will any chunks of the body bytes.
						
						//continue to try and process the HTTP response.
					}
					else
					{
						//just throw the exception.
						throw (hce);
					}//if/else.
					
				}//try/catch.
				
				HttpResponse http_response = new HttpResponse(this.m_id,
															  this.m_request_count,
															  this.m_server_input,
															  this.m_server_output,
															  this.m_client_input,
															  this.m_client_output,
															  this.m_debug,
															  this.m_debug_errors,
															  this.m_ssl_mode,
															  this.m_ssl_REMOTE_socket,
															  this.m_ssl_LOCAL_server_socket,
															  http_request,
															  this.m_http_proxy,
															  m_oracle_forms_socket_capture,
															  m_oracle_forms_proxy_host,
															  m_oracle_forms_proxy_port,
															  m_run_in_eclipse);
				
				//set the target socket for the client connection.
				http_response.setTargetSocket(this.m_client_socket);
				
				//is the connection in SSL mode.
				if(this.m_ssl_mode)
				{
					//need to change the input/output streams.
					setSecureTransaction(http_response);
				}//if.
				
				if(this.m_forward_to_proxy)
				{
					http_response.setProxy(true);
					http_response.setProxyHost(this.m_forward_to_host_name);
					http_response.setProxyPort(""+this.m_forward_to_port_number);//$NON-NLS-1$
				}
				else
				{
					http_response.setHost(http_request.getHost());
					http_response.setPort(http_request.getPort());
				}//if/else.
				
				try
				{										
					//process the HTTP response.
					connection_dead = processHTTPResponse(http_response, http_request);
					m_log_manager.logHttpResponse(http_response, http_request, !connection_dead);
				}
				catch(HttpCollatorException hce)
				{	
					m_log_manager.logHttpResponse(http_response, http_request, false);
					
					if(hce.getMessage().equalsIgnoreCase(ConnectionThread.m_END_OF_STREAM_MSG))
					{												
						//if the error is "ConnectionThread.m_END_OF_STREAM_MSG"
						//then the input stream has closed. dump the current contents
						//of the response buffer to the output stream.
						
						//dump the response bytes.
						http_response.dumpBytes();
						
						//the response buffer can contain only the response line and any headers.
						//the body of the response will not be be in the buffer.
						
						//now just break out of the loop to allow a cleanup.
						break;
					}
					else if(hce.getMessage().equalsIgnoreCase(ConnectionThread.m_END_OF_STREAM_MSG_2))
					{												
						//if the error is "ConnectionThread.m_END_OF_STREAM_MSG_2"
						//then the input stream closed while reading the entity body.
						
						//the response line and headers will have already been sent as
						//will any chunks of the body bytes.
						
						//now just break out of the loop to allow a cleanup.
						break;
					}
					else
					{												
						//just throw the exception.
						throw (hce);
					}//if/else.					
					
				}//try/catch.								
				
				http_request = null;
				http_response = null;
				
			}//while.
		}
		catch(Throwable thr)
		{																						
			if(this.m_debug_errors)
			{
				//print the error message.
				thr.printStackTrace();
			}//if.
			
		}//try/catch.		
		
		//do cleanup.
		cleanup();
		
	}//function.
	
	private final boolean checkIgnore(HttpResponse http_response)throws Throwable
	{
	    String s = m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.IGNORE_REQUEST_WITH_THESE_RESPONSE_CODES);//$NON-NLS-1$ $NON-NLS-2$	    
	    
	    if(s == null)
	    {
	        return (false);
	    }
	    
	    if(!(s.length() > 0))
	    {
	        return (false);
	    }
	    
	    Pattern p = Pattern.compile("[^,\\s:#]*");//$NON-NLS-1$
		Matcher m = p.matcher(s);
		
		while(m.find())
		{		    		    		    
		    if((m.group(0)).equals(http_response.getHttpResponseLine().getStatus()))
            {		        		        
		        return (true);
            }		    		    
		}
		
		return (false);
	}
	
	
	/**
	 *	This will handle HTTP proxy authentication when creating a tunnel
	 *	when switching to secure mode.
	 *
	 *	@param http_request					The HTTP request object.
	 *	@return close_conn					Boolean value to indicate if credentials are needed.	 
	 *										If this is "true" the connection thread will close and
	 *										the authentication details will be in the nxt connection.
	 *	@throws HttpCollatorException		Error.
	 */
	protected final boolean doAuthentication(HttpRequest http_request)throws HttpCollatorException
	{				
		boolean close_conn = false;
	
		try
		{																		
			HttpHeader auth_header = http_request.getHeader("Proxy-Authorization");//$NON-NLS-1$
			if(auth_header != null)
			{								
				//the client has sent authentication details in the first HTTP request.
				//store the authentication header for future use.
				this.m_proxy_needs_auth = true;
				this.m_proxy_authentication = auth_header.getOriginalName()
											+ ": "//$NON-NLS-1$
											+ auth_header.getOriginalValue()
											+ "\r\n";//$NON-NLS-1$														

				//need to check with the HTTP proxy if there is any extra
				//"Proxy-Authentication-Info" in a response.

				//use a temp socket.
				Socket temp_proxy_socky = new Socket(this.m_forward_to_host_name,
											   		 this.m_forward_to_port_number);													   																			   
				temp_proxy_socky.setSoTimeout(0);
				
				InputStream proxy_input = temp_proxy_socky.getInputStream();
				OutputStream proxy_output = temp_proxy_socky.getOutputStream();
								
				//	(a) send the request to the HTTP proxy.
			///////
			///////
			///////
				String resource = http_request.getHttpMethod().getResource();
				String version = http_request.getHttpMethod().getHttpVersion();								
				String tunnel_msg = "CONNECT "+resource+" "+version+"\r\n"//$NON-NLS-1$
								  + "Proxy-Connection: Keep-Alive\r\n"//$NON-NLS-1$
								  + "Connection: Keep-Alive\r\n"//$NON-NLS-1$
								  + this.m_proxy_authentication								  
								  + "\r\n";//$NON-NLS-1$
				this.m_helper.sendBytesToSocket(temp_proxy_socky, tunnel_msg);
			///////
			///////
			///////
				
				//	(b) read the reponse and check for the "Proxy-Authentication-Info".
			///////
			///////
			///////
				StringBuffer resp = new StringBuffer("");//$NON-NLS-1$						

				int res_byte = -1;
				for(;;)
				{
					try
					{
						Thread.sleep(1);
					}
					catch(InterruptedException ie)
					{
						if(this.m_debug_errors)
						{
							ie.printStackTrace();
						}//if.
					}//try/catch.
					
					res_byte = proxy_input.read();
					if( ((int)res_byte) == ((int)-1) )
					{
						String err_msg = TestEditorPlugin.getString("CONNECTION_THREAD_ERR_MSG_TUNNEL_HTTP")+"\n"
							+"\""+this.m_forward_to_host_name+":"
							+this.m_forward_to_port_number+"\".";
						throw (new HttpCollatorException(err_msg));
					}//if.
					
					//read a byte from the response input stream.
					resp.append((char)res_byte);					
					
					//once the blank line is read there shouldn't be anymore bytes to read.
					if( (resp.toString().endsWith("\r\n\r\n"))//$NON-NLS-1$
						||
						(resp.toString().endsWith("\n\n"))//$NON-NLS-1$
						||
						(resp.toString().endsWith("\r\n\n"))//$NON-NLS-1$
						||
						(resp.toString().endsWith("\n\r\n")))//$NON-NLS-1$
					{
						//blank line read.						
						
						//if there are bytes on the respone input stream still,
						//read them.
						int ava = proxy_input.available();
						for(int b=0; (((int)b)<((int)ava)); ++b)
						{
							res_byte = proxy_input.read();
							if( ((int)res_byte) == ((int)-1) )
							{
								String err_msg = TestEditorPlugin.getString("CONNECTION_THREAD_ERR_MSG_TUNNEL_HTTP")+"\n"
									+"\""+this.m_forward_to_host_name+":"
									+this.m_forward_to_port_number+"\".";
								throw (new HttpCollatorException(err_msg));
							}//if.
					
							resp.append((char)res_byte);
						}//for.
						
						//just break.
						break;
					}//if.
				}//for.
																
				String resp2 = resp.toString();						
				if(resp2.length() == 0)
				{
					String err_msg = TestEditorPlugin.getString("CONNECTION_THREAD_ERR_MSG_TUNNEL_HTTP")+"\n"
									+"\""+this.m_forward_to_host_name+":"
									+this.m_forward_to_port_number+"\".";
					throw (new HttpCollatorException(err_msg));
				}//if.
				
				String temp_resp2 = resp2.toLowerCase();
				
				//now check for the "Proxy-Authentication-Info" header.
				if(((int)temp_resp2.indexOf("proxy-authentication-info")) != ((int)-1))//$NON-NLS-1$
				{
					//there is a "Proxy-Authentication-Info" header. get it.
					int start = temp_resp2.indexOf("proxy-authentication-info:");//$NON-NLS-1$								
					
					String part_a = temp_resp2.substring(start, temp_resp2.length());
					String auth_info_heady = part_a.substring(0, temp_resp2.indexOf('\n')+1);
					
					this.m_proxy_info_response = true;
					this.m_proxy_info = auth_info_heady;																						
				}//if.
			///////
			///////
			///////			
				
				//close the "temp_proxy_socky".
				try{proxy_output.close();}catch(Throwable thr){};
				try{proxy_input.close();}catch(Throwable thr){};
				try{temp_proxy_socky.close();}catch(Throwable thr){};			
				
											
				close_conn = false;
				return (close_conn);
			}
			else
			{
				//check if the proxy needs authentication.
				
				//use a temp socket.
				Socket temp_proxy_socky = new Socket(this.m_forward_to_host_name,
											   		 this.m_forward_to_port_number);													   																			   
				temp_proxy_socky.setSoTimeout(0);
				
				InputStream proxy_input = temp_proxy_socky.getInputStream();
				OutputStream proxy_output = temp_proxy_socky.getOutputStream();
				
				//send a "CONNECT" HTTP request to the proxy
				//and see if it responds with a "HTTP/x.x 407 Unauthorized".
									
				//	(a)	CAPTURE_PROXY -> HTTP_PROXY		(HTTP_REQUEST)
			///////
			///////
			///////
				String resource = http_request.getHttpMethod().getResource();
				String version = http_request.getHttpMethod().getHttpVersion();								
				String tunnel_msg = "CONNECT "+resource+" "+version+"\r\n"//$NON-NLS-1$ //$NON-NLS-2$
								  + "Proxy-Connection: Keep-Alive\r\n"//$NON-NLS-1$
								  + "Connection: Keep-Alive\r\n"//$NON-NLS-1$								  
								  + "\r\n";//$NON-NLS-1$
				this.m_helper.sendBytesToSocket(temp_proxy_socky, tunnel_msg);
			///////
			///////	end (a)
			///////
				
				//	(b)	HTTP_PROXY -> CAPTURE_PROXY		(HTTP_RESPONSE)
			///////
			///////
			///////
				StringBuffer response = new StringBuffer("");//$NON-NLS-1$						

				int read_byte = -1;
				for(;;)
				{
					try
					{
						Thread.sleep(1);
					}
					catch(InterruptedException ie)
					{
						if(this.m_debug_errors)
						{
							ie.printStackTrace();
						}//if.
					}//try/catch.
					
					read_byte = proxy_input.read();										
					if( ((int)read_byte) == ((int)-1) )
					{
						String err_msg = TestEditorPlugin.getString("CONNECTION_THREAD_ERR_MSG_TUNNEL_HTTP")+"\n"
										+"\""+this.m_forward_to_host_name+":"
										+this.m_forward_to_port_number+"\".";
						throw (new HttpCollatorException(err_msg));
					}//if.
					
					//read a byte from the response input stream.
					response.append((char)read_byte);					
					
					//once the blank line is read there shouldn't be anymore bytes to read.
					if( (response.toString().endsWith("\r\n\r\n"))//$NON-NLS-1$
						||
						(response.toString().endsWith("\n\n"))//$NON-NLS-1$
						||
						(response.toString().endsWith("\r\n\n"))//$NON-NLS-1$
						||
						(response.toString().endsWith("\n\r\n")))//$NON-NLS-1$
					{
						//blank line read.						
						
						//if there are bytes on the respone input stream still,
						//read them.
						int ava = proxy_input.available();
						for(int a=0; (((int)a)<((int)ava)); ++a)
						{
							read_byte = proxy_input.read();
							if( ((int)read_byte) == ((int)-1) )
							{
								String err_msg = TestEditorPlugin.getString("CONNECTION_THREAD_ERR_MSG_TUNNEL_HTTP")+"\n"
												+"\""+this.m_forward_to_host_name+":"
												+this.m_forward_to_port_number+"\".";
								throw (new HttpCollatorException(err_msg));
							}//if.
							
							response.append((char)read_byte);
						}//for.
						
						//just break.
						break;
					}//if.
				}//for.
																
				String resp = response.toString();															
				if(resp.length() == 0)
				{
					String err_msg = TestEditorPlugin.getString("CONNECTION_THREAD_ERR_MSG_TUNNEL_HTTP")+"\n"
									+"\""+this.m_forward_to_host_name+":"
									+this.m_forward_to_port_number+"\".";
					throw (new HttpCollatorException(err_msg));
				}//if.
				
				String temp_resp = resp.toLowerCase();
				
				//check for the "407" status code.
				int a = temp_resp.indexOf(' ')+1;//$NON-NLS-1$
				while( ((char)temp_resp.charAt(a)) == ((char)' ') )//$NON-NLS-1$
				{
					++a;
				}//while.
				String p2str = temp_resp.substring(a, temp_resp.length());
				String status = p2str.substring(0, p2str.indexOf(' '));//$NON-NLS-1$
			///////
			///////	end (b)
			///////
				
				//close the "temp_proxy_socky".
				try{proxy_output.close();}catch(Throwable thr){};
				try{proxy_input.close();}catch(Throwable thr){};
				try{temp_proxy_socky.close();}catch(Throwable thr){};
									
				if(status.equalsIgnoreCase("407"))//$NON-NLS-1$
				{																				
					//authentication IS required.
					
					//	(c)	CAPTURE_PROXY -> CLIENT		(HTTP_RESPONSE)
				///////
				///////
				///////
					//create a response that will cause the connection to close
					//after the client has read the response.
					
					//get the "Proxy-Authenticate" header from the response.
					int start = temp_resp.indexOf("proxy-authenticate:");//$NON-NLS-1$
					int end = temp_resp.length();
					String proxy_auth_header = temp_resp.substring(start, end);
					int end2 = proxy_auth_header.indexOf("\n")+1;
					proxy_auth_header = proxy_auth_header.substring(0, end2);
					
					String close_response = "HTTP/"+this.m_forward_to_version+" 407 Unauthorized\r\n"//$NON-NLS-1$										  
									 	  + "Proxy-Connection: close\r\n"//$NON-NLS-1$
									 	  + "Connection: close\r\n"//$NON-NLS-1$									 	  
									 	  + proxy_auth_header
						 			 	  + "\r\n";//$NON-NLS-1$
											
					//send this response back to the client to get the
					//authentication details.
					this.m_helper.sendBytesToSocket(this.m_client_socket, close_response);
				///////
				///////	end (c)
				///////				
														
					close_conn = true;
					return (close_conn);																												
				}
				else
				{																				
					//authentication IS NOT required.
					
					close_conn = false;
					return (close_conn);
				}//if.
				
			}//if/else.								
		}
		catch(SocketException se)
		{
			throw (new HttpCollatorException(se));
		}
		catch(IOException ioe)
		{
			throw (new HttpCollatorException(ioe));
		}//try/catch.										
					
	}//function.
	
	
	/**
	 *	Process the HTTP request.
	 *
	 *	@param http_request					The HTTP request object to process.
	 *	@return is_secure_request			Is this a request for a ssl tunnel.
	 *	@throws HttpCollatorException		Error!
	 */
	private boolean processHTTPRequest(HttpRequest http_request)throws HttpCollatorException
	{				
		boolean is_secure_request = false;
		
		try
		{
			//process the first line of the HTTP request.
			//this will contain the HTTP method.
			//
			//this does not send the bytes to the server.
			//			
			http_request.processHttpMethod();
			
			//if NOT forwarding to a HTTP proxy.
			if( !this.m_forward_to_proxy 
				||
				this.m_ssl_mode)
			{
				//remove the host part of the resource if present.
				http_request.changeResource();
			}//if.
												
			//process the headers.
			//
			//this does not send the bytes to the server.
			//												
			http_request.processHttpHeaders();
						
			checkCookies(m_map, http_request);
												
			//change selected headers.
			http_request.changeHeaders(this.m_forward_to_proxy);
			
			if(	!m_forward_to_proxy
				&&
				!m_ssl_mode)
			{
				http_request.handleRequestAuthentication();
			}
			
			//if this is a request to establish an secure connection.
			if(http_request.isTunnelRequest())
			{								
				//is a tunnel request.

				if(this.m_forward_to_proxy)
				{
					//need to tunnel through a real HTTP proxy. this may require
					//some credentials from the client.
					
					//if the "forward to" HTTP proxy requires authentication
					//then use the client to get the credentials needed.					
					boolean close_conn = doAuthentication(http_request);
					
					if(close_conn)
					{
						//the HTTP proxy requires authentication. at this point
						//a response will have been sent to the client with
						//a "Connection: close" header. this will cause the
						//connection to close and the authentication details
						//will be sent with the next connection.
						//just throw an exception to end this connetion thread.
						String err_msg = "HTTP proxy \""+this.m_forward_to_host_name+":"//$NON-NLS-1$
										+this.m_forward_to_port_number+"\" "//$NON-NLS-1$
										+"requires authentication.";//$NON-NLS-1$
						throw (new HttpCollatorException(err_msg));															
					}//if.
					
				}//if.
				
				//respond to the tunnel request from the client.
				if(this.m_proxy_info_response)
				{																				
					String tunnel_ok_msg = "HTTP/"+this.m_forward_to_version+" 200 Connection established\r\n"//$NON-NLS-1$
										 + "Proxy-Connection: Keep-Alive\r\n"//$NON-NLS-1$
										 + "Connection: Keep-Alive\r\n"//$NON-NLS-1$										 
										 + this.m_proxy_info
							 			 + "\r\n";//$NON-NLS-1$			
					this.m_helper.sendBytesToSocket(this.m_client_socket, tunnel_ok_msg);
				}								
				else
				{										
								
					String tunnel_ok_msg = "HTTP/"+this.m_forward_to_version+" 200 Connection established\r\n"//$NON-NLS-1$
										 + "Proxy-Connection: Keep-Alive\r\n"//$NON-NLS-1$
										 + "Connection: Keep-Alive\r\n"//$NON-NLS-1$										 
							 			 + "\r\n";//$NON-NLS-1$			
					this.m_helper.sendBytesToSocket(this.m_client_socket, tunnel_ok_msg);								
					
				}//if/else.
								
				//read and process the request but don't send to 
				//the target server.														
				goSecure(http_request.getHttpMethod().getResource(), 
						 http_request.getHttpMethod().getHttpVersion());
				
				//skip the rest of this function.
				is_secure_request = true;
				return (is_secure_request);
			}//if.
			
			//set the target server.
			//
			//this does not send the bytes to the server.
			//
			setTargetServer(http_request);
			
			//set the maximum size of the send buffer.
			if(this.m_ssl_mode)
			{
				//use the ssl socket send buffer size.
				http_request.setSendBufferSize(this.m_ssl_REMOTE_socket.getSendBufferSize());
			}
			else
			{
				//use the normal socket send size.
				http_request.setSendBufferSize(this.m_server_socket.getSendBufferSize());
			}//if/else.
			
			//check if the connection is to persist or close.
			boolean connection_dead = shouldConnectionClose(http_request, null);						
			
			//send the first part of the request.
			//this will be up to and including the headers that
			//may have been modified.
			try
			{
				if(m_oracle_forms_socket_capture)
				{
					http_request.setRequestToClose();
					http_request.setModified(true);
				}
				
				modifyHTTPRequestHeaders(http_request);
				
				http_request.sendHttpRequestPart1();
			}	
			catch(Throwable thr)
			{
				//do nothing because sometimes the ssl output stream
				//throws an exception after sending the last byte of data.
				//this can result in a dangling stream/socket.
				
				if(m_debug_errors)
				{
					thr.printStackTrace();
				}
			}//try/catch.			
		
			//process the body.
			http_request.processHttpBody(connection_dead);	
	
			checkCookies(m_map, http_request);
			
			m_map = m_http_proxy.checkForManualCookies(m_map);
			
			//try
			//{
			//	if(m_oracle_forms_socket_capture)
			//	{
			//		http_request.sendHttpRequestPart2();
			//	}
			//}
			//catch(Throwable thr)
			//{
			//	if(m_debug_errors)
			//	{
			//		thr.printStackTrace();
			//	}
			//}
	
			if( m_debug	&& http_request.hasRequest())
				http_request.printHTTPRequest();
			
			if(m_debug_to_file && http_request.hasRequest())
				debugRequestToFile(http_request);
		}
		catch(SocketException se)
		{
			if( m_debug	&&	http_request.hasRequest())
				http_request.printHTTPRequest();
			
			if(m_debug_to_file && http_request.hasRequest())
				debugRequestToFile(http_request);
			
			throw (new HttpCollatorException(se));
		}
		catch(IOException ioe)
		{
			if( m_debug && http_request.hasRequest())
				http_request.printHTTPRequest();
			
			if(m_debug_to_file && http_request.hasRequest())
				debugRequestToFile(http_request);
			
			throw (new HttpCollatorException(ioe));
		}
		catch(HttpCollatorException hce)
		{
			if( m_debug && http_request.hasRequest())
				http_request.printHTTPRequest();
			
			if(m_debug_to_file && http_request.hasRequest())
				debugRequestToFile(http_request);
			
			throw (hce);
		}
		catch(Throwable thr)
		{						
			if( m_debug && http_request.hasRequest())
				http_request.printHTTPRequest();
			
			if(m_debug_to_file && http_request.hasRequest())
				debugRequestToFile(http_request);
						
			throw (new HttpCollatorException(thr));
		}
		
		//not a ssl connection request.
		is_secure_request = false;
		return (is_secure_request);
				
	}//function.
	
	
	/**
	 *	Process the HTTP response.
	 *
	 *	@param http_response				The HTTP response object.
	 *	@param http_request					The HTTP request object.
	 *	@return connection_dead				Should the connection close.
	 *	@throws HttpCollatorException		Error!
	 */
	private boolean processHTTPResponse(HttpResponse http_response,	HttpRequest http_request) throws HttpCollatorException
	{
		boolean connection_dead = false;
		
		try
		{						
			// Set the maximum size of the send buffer.
			http_response.setSendBufferSize((m_ssl_mode ? m_ssl_LOCAL_server_socket : m_client_socket).getSendBufferSize());
				
			// Process the first line of the response (this does not send the bytes to the client).
			http_response.processHttpResponse();
			
			if(m_log_http_requests_mode && !(checkIgnore(http_response)))			
			{				    			    
				m_log_manager.logHttpRequest(http_request, m_map);
				m_map = new HashMap();
			}
			
			// Process the headers (this does not send the bytes to the client).
			http_response.processHttpHeaders();																							
			
			if(http_response.getHttpResponseLine().getStatus().equals("100"))
			{
			    http_response.processHttpResponse();
			    http_response.processHttpHeaders();
			}
			
			checkCookies(http_response);
			
			// Change selected headers.
			http_response.changeResponseHeaders(this.m_forward_to_proxy);						
			
			if(!m_ssl_mode)
				http_response.handleResponseAuthentication();

			
			if(!m_oracle_forms_socket_capture)
			{
				// Send the response. This will be up to and including the headers that may have been modified.
				try
				{
					http_response.sendHttpResponsePart1();			
				}
				catch(Throwable thr)
				{
					// Do nothing because sometimes the ssl output stream throws an exception after sending the last byte of data. This can result in a dangling stream/socket.

					if(m_debug_errors)
						thr.printStackTrace();
				}
			}
						
			// Check if the connection is to persist or close.
			connection_dead = shouldConnectionClose(http_request, http_response);						
			
			// Process the body.						
			http_response.processHttpBody(connection_dead);
			
			checkCookies(http_response);
			
			if(m_oracle_forms_socket_capture)
			{
				try
				{																			
					ArrayList oracle_forms_details = m_helper.checkOracleFormsResponse(m_oracle_forms_proxy_host, m_oracle_forms_proxy_port, http_request, http_response, m_debug, m_debug_errors);
	
					if(oracle_forms_details != null && oracle_forms_details.size() > 0)
					{
						m_http_proxy.setOracleFormsServerDetails(oracle_forms_details);
						m_http_proxy.setOracleFormsServerDetailsReady(true);
						
						while(!m_http_proxy.oracleFormsInterceptReady())
							Thread.sleep(1);
					}
				}
				catch(Throwable thr)
				{
					// Because of the way the HTTP responses are checked there will be many cases where exceptions are thrown even though there isn't anything wrong.
					
					if(m_debug_errors)
						thr.printStackTrace();
				}
				
				try
				{					
					http_response.sendHttpResponsePart1();					
					http_response.sendHttpResponsePart2();
				}
				catch(Throwable thr)
				{					
					if(m_debug_errors)
						thr.printStackTrace();
				}																
			}									
			
			if(	m_debug	&& http_response.hasResponse())
				http_response.printHTTPResponse();
			
			if(m_debug_to_file)
				debugResponseToFile(http_response, http_request, true);
		}				
		catch(SocketException se)
		{
			if(	m_debug && http_response.hasResponse())
				http_response.printHTTPResponse();
			
			if(m_debug_to_file)
				debugResponseToFile(http_response, http_request, false);
			
			throw (new HttpCollatorException(se));
		}
		catch(IOException ioe)
		{
			if(	m_debug	&& http_response.hasResponse())
				http_response.printHTTPResponse();
			
			if(m_debug_to_file)
				debugResponseToFile(http_response, http_request, false);
			
			throw (new HttpCollatorException(ioe));
		}
		catch(HttpCollatorException hce)
		{
			if(	m_debug && http_response.hasResponse())
				http_response.printHTTPResponse();
			
			if(m_debug_to_file)
				debugResponseToFile(http_response, http_request, false);
			
			throw (hce);
		}
		catch(Throwable thr)
		{						
			if(	m_debug	&& http_response.hasResponse())
				http_response.printHTTPResponse();
			
			if(m_debug_to_file)
				debugResponseToFile(http_response, http_request, false);
			
			throw (new HttpCollatorException(thr));
		}
				
		return (connection_dead);
	}
	
	
	/**
	 *	This function will open a secure connection to the supplied URL.
	 *	 
	 *	@param url							The URL to open a secure connection to.
	 *	@param version						The HTTP version in the request line.
	 *	@param tcb							The instance of "TrustManager" to use.
	 *	@return ssl_socket					The secure socket.
	 *	@throws HttpCollatorException		Error!
	 */
	protected final javax.net.ssl.SSLSocket openSecureConnectionToTargetServer(
											String url, 
											String version,
											com.sun.net.ssl.X509TrustManager tcb)
													throws HttpCollatorException
	{								
		try
		{	
			//the url will need to be split into host/port.
			String host = url.substring(0, url.indexOf(':'));//$NON-NLS-1$
			String port_str = url.substring(url.indexOf(':')+1, url.length());//$NON-NLS-1$
			int port = Integer.parseInt(port_str);						
			javax.net.ssl.SSLSocket ssl_socket = null;
			
			if(this.m_forward_to_proxy)
			{								
				//create a tunnel.
				
				//open a socket to the forward to proxy.
				Socket to_proxy_socket = new Socket(this.m_forward_to_host_name,
													this.m_forward_to_port_number);
				
				to_proxy_socket.setSoTimeout(0);
					
				String ssl_tunnel_request = "";//$NON-NLS-1$
													
				//send a request for a ssl tunnel.
				if(this.m_proxy_needs_auth)
				{										
					//send the request with a "Proxy-Authorization" header.
					ssl_tunnel_request = "CONNECT "+host+":"+port+" "+version+"\r\n"//$NON-NLS-1$ //$NON-NLS-2$
										+ "Proxy-Connection: Keep-Alive\r\n"//$NON-NLS-1$
								  		+ "Connection: Keep-Alive\r\n"//$NON-NLS-1$
										+ this.m_proxy_authentication
										+ "\r\n";//$NON-NLS-1$											  					
				}				 
				else
				{										
					//send the request without any extra headers.
					ssl_tunnel_request = "CONNECT "+host+":"+port+" "+version+"\r\n"//$NON-NLS-1$ //$NON-NLS-2$
									   + "Proxy-Connection: Keep-Alive\r\n"//$NON-NLS-1$
								  	   + "Connection: Keep-Alive\r\n"//$NON-NLS-1$
									   + "\r\n";//$NON-NLS-1$			  					
				}//if/else.								
				
				this.m_helper.sendBytesToSocket(to_proxy_socket, ssl_tunnel_request);
				
				//check the response from the forward to proxy.
				StringBuffer response = new StringBuffer("");//$NON-NLS-1$
				InputStream in_stream = to_proxy_socket.getInputStream();

				int read_byte = -1;
				for(;;)
				{
					try
					{
						Thread.sleep(1);
					}
					catch(InterruptedException ie)
					{
						if(this.m_debug_errors)
						{
							ie.printStackTrace();
						}//if.
					}//try/catch.
					
					read_byte = in_stream.read();
					if( ((int)read_byte) == ((int)-1) )
					{
						String err_msg = TestEditorPlugin.getString("CONNECTION_THREAD_ERR_MSG_TUNNEL_HTTP")+"\n"
										+"\""+this.m_forward_to_host_name+":"
										+this.m_forward_to_port_number+"\".";
						throw (new HttpCollatorException(err_msg));
					}//if.
					
					//read a byte from the response input stream.
					response.append((char)read_byte);					
					
					//once the blank line is read there shouldn't be anymore bytes to read.
					if( (response.toString().endsWith("\r\n\r\n"))//$NON-NLS-1$
						||
						(response.toString().endsWith("\n\n"))//$NON-NLS-1$
						||
						(response.toString().endsWith("\r\n\n"))//$NON-NLS-1$
						||
						(response.toString().endsWith("\n\r\n")))//$NON-NLS-1$
					{
						//blank line read.						
						
						//if there are bytes on the respone input stream still,
						//read them.
						int ava = in_stream.available();
						for(int a=0; (((int)a)<((int)ava)); ++a)
						{
							read_byte = in_stream.read();
							if( ((int)read_byte) == ((int)-1) )
							{
								String err_msg = TestEditorPlugin.getString("CONNECTION_THREAD_ERR_MSG_TUNNEL_HTTP")+"\n"
												+"\""+this.m_forward_to_host_name+":"
												+this.m_forward_to_port_number+"\".";
								throw (new HttpCollatorException(err_msg));
							}//if.
					
							response.append((char)read_byte);
						}//for.
						
						//just break.
						break;
					}//if.
				}//for.
				
				String resp = response.toString();				
				if(resp.length() == 0)
				{
					String err_msg = TestEditorPlugin.getString("CONNECTION_THREAD_ERR_MSG_TUNNEL_HTTP")+"\n"
									+"\""+this.m_forward_to_host_name+":"
									+this.m_forward_to_port_number+"\".";
					throw (new HttpCollatorException(err_msg));
				}//if.
				
				resp = resp.toLowerCase();
				
				//check for the "200" status code.
				int a = resp.indexOf(' ')+1;//$NON-NLS-1$
				while( ((char)resp.charAt(a)) == ((char)' ') )//$NON-NLS-1$
				{
					++a;
				}//while.
				String p2str = resp.substring(a, resp.length());
				String status = p2str.substring(0, p2str.indexOf(' '));//$NON-NLS-1$
				
				if(!status.equalsIgnoreCase("200"))//$NON-NLS-1$
				{
					//ssl tunnel request was refused by the proxy.					
					
					if(this.m_debug_errors)
					{
						this.m_helper.toScreen("\n\n["//$NON-NLS-1$
											+ssl_tunnel_request
											+"]\n["//$NON-NLS-1$
											+response.toString()
											+"]\n\n");//$NON-NLS-1$
					}//if.
					
					String err_msg = TestEditorPlugin.getString("CONNECTION_THREAD_ERR_MSG_TUNNEL_HTTP")+"\n"
									+"\""+this.m_forward_to_host_name+":"
									+this.m_forward_to_port_number+"\".";
					throw (new HttpCollatorException(err_msg));
				}//if/else.
												
				//overlay the tunnel socket with SSL.				
				javax.net.ssl.SSLSocketFactory ssl_socket_factory 
													= getSSLSocketFactory(tcb);

				ssl_socket = (javax.net.ssl.SSLSocket)ssl_socket_factory.createSocket(
												to_proxy_socket, 
												host, 
												port, 
												true);															
			
				//
				//the handshake on this connection could be started here but
				//don't because there are are cases when the socket will
				//stop working for some strange reason. just allow the handshake
				//to happen on the first read/write operation.
				//																																			
			}
			else
			{																
				//open a ssl socket to the target server.				
				javax.net.ssl.SSLSocketFactory sock_factory = getSSLSocketFactory(tcb);
				ssl_socket = (javax.net.ssl.SSLSocket)sock_factory.createSocket(host, port);
												 				 				
				//
				//the handshake on this connection could be started here but
				//don't because there are are cases when the socket will
				//stop working for some strange reason. just allow the handshake
				//to happen on the first read/write operation.
				//									
			}//if/else.			
			
			ssl_socket.setSoTimeout(0);
	
			if(!this.m_server_cipher.equalsIgnoreCase(""))//$NON-NLS-1$
			{
				//try to set the cipher suite used communicating with the server.
				try
				{
					ssl_socket.setEnabledCipherSuites(new String[]{this.m_server_cipher});
				}
				catch(IllegalArgumentException iae)
				{
					if(this.m_debug_errors)
					{
						this.m_helper.toScreen("\n**************************************\n"
											+TestEditorPlugin.getString("CONNECTION_THREAD_HELPER_CANT_ENABLE_SRV")
											+" \""
											+this.m_server_cipher
											+"\"."
											+"\n**************************************\n\n");																							
					}//if.
				}//try/catch.
			}//if.

			return (ssl_socket);
		}
		catch(IndexOutOfBoundsException ioobe)
		{
			throw (new HttpCollatorException(ioobe));
		}		
		catch(SocketException se)
		{
			throw (new HttpCollatorException(se));
		}
		catch(IOException ioe)
		{
			throw (new HttpCollatorException(ioe));
		}
		catch(NumberFormatException nfe)
		{
			throw (new HttpCollatorException(nfe));
		}//try/catch.
		
	}//function.	

	
	/**
	 *	Returns the "SSLSocketFactory" object.
	 *
	 *	@param tcb			The instance of "TrustManager" to use.
	 *	@return factory		The "SSLSocketFactory" object.
	 */	 	 	 
	protected final javax.net.ssl.SSLSocketFactory getSSLSocketFactory(com.sun.net.ssl.X509TrustManager tcb)
															throws HttpCollatorException
	{				
		javax.net.ssl.SSLSocketFactory rtn = null;
		
		try
		{			
			com.sun.net.ssl.SSLContext ssl_context 
						= com.sun.net.ssl.SSLContext.getInstance("TLS");//$NON-NLS-1$										
			
			com.sun.net.ssl.X509KeyManager[] key_managers 
										= new com.sun.net.ssl.X509KeyManager[]
												{this.m_key_boss};
													
			com.sun.net.ssl.X509TrustManager[] trust_managers 
									= new com.sun.net.ssl.X509TrustManager[]
											{tcb};
													
			ssl_context.init(key_managers, trust_managers, (new SecureRandom()));

			javax.net.ssl.SSLSocketFactory ssl_socket_factory = ssl_context.getSocketFactory();
			
			rtn = ssl_context.getSocketFactory();						
		}		
		catch(NoSuchAlgorithmException nsa)
		{
			throw (new HttpCollatorException(nsa));
		}								
		catch(KeyManagementException kme)
		{
			throw (new HttpCollatorException(kme));
		}//try/catch.		
		
		return (rtn);
		
	}//function.
	
	
	/**
	 *	This will set the target server for this connection.
	 *
	 *	@param http_request					The http request object.
	 *	@throws HttpCollatorException		Error!
	 */
	protected final void setTargetServer(HttpRequest http_request)throws HttpCollatorException
	{				
		try	
		{
			//
			//the target server will be either:
			//		(a) a named proxy server.
			//		(b) specified in "Host:" header.
			//		(c) specified in the resource.
			//
			//only do this if the target server connection has not been
			//made or it has changed.
			//
			//it is possible to store a list of all the sockets to
			//each host in a request for reuse BUT this would introduce another
			//layer of possible errors. the best way to handle this is whenever
			//the target server changes, close down the old socket first.
			//
			
			//
			//set the host/port as stored in the HTTP request.
			//
			
			//
			//try to get the host/port form the "Host" http header.
			//
			String host_name = "";//$NON-NLS-1$
			String host_port = "";//$NON-NLS-1$
			HttpHeader http_header = http_request.getHeader("Host");//$NON-NLS-1$
			
			if(http_header != null)
			{
				//"Host" http header is present in request.
				host_name = http_header.getValue();
				
				int temp_int = host_name.indexOf(':');//$NON-NLS-1$				
				if(((int)temp_int) != ((int)-1))
				{
					//drop the port.
					host_port = host_name.substring((temp_int+1), host_name.length());
					host_name = host_name.substring(0, temp_int);					
				}
				else
				{
					if(this.m_ssl_mode)
					{
						//https.
						//default to port 443.
						host_port = "443";//$NON-NLS-1$
					}
					else
					{
						//http.
						//default to port 80.
						host_port = "80";//$NON-NLS-1$
					}//if/else.
				}//if/else.								
			}
			else
			{
				//"Host" http header is not present.
				//get the host/port from the resource in the first request line.
				
				HttpMethod http_method = http_request.getHttpMethod();
				String resource = http_method.getResource();
				host_name = resource;
				if(resource.startsWith("http://") || resource.startsWith("https://"))//$NON-NLS-1$ //$NON-NLS-2$
				{
					int temp_int_1 = resource.indexOf("//")+2;//$NON-NLS-1$
					String temp_str = resource.substring(temp_int_1, resource.length());
					
					int temp_int_2 = resource.lastIndexOf("/");//$NON-NLS-1$
					while(((int)temp_int_2) != ((int)-1))
					{
						temp_str = temp_str.substring(0, temp_int_2);
						temp_int_2 = temp_str.lastIndexOf("/");//$NON-NLS-1$
					}//while.
					
					host_name = temp_str;
				}//if.
				
				int temp_int = host_name.indexOf(':');//$NON-NLS-1$				
				if(((int)temp_int) != ((int)-1))
				{
					//drop the port.
					host_port = host_name.substring((temp_int+1), host_name.length());
					host_name = host_name.substring(0, temp_int);					
				}
				else if(resource.startsWith("https://"))//$NON-NLS-1$
				{
					//default port 443.
					host_port = "443";//$NON-NLS-1$
				}
				else
				{
					//default to port 80.
					host_port = "80";//$NON-NLS-1$
				}//if/else.	
														
				
				//must have the host/port by now.
				if(host_name.equals("") || host_port.equals(""))//$NON-NLS-1$ //$NON-NLS-2$
				{
					String err_msg = TestEditorPlugin.getString("CONNECTION_THREAD_ERR_MSG_CANT_DETER_HOST");
					throw (new HttpCollatorException(err_msg));
				}//if.
				
			}//if/else.
				
			//store the target host/port in the request.
			http_request.setHost(host_name);
			http_request.setPort(host_port);
			
			
			
			//if the connection is in secure mode then don't try to change the target server.
			if(this.m_ssl_mode)
			{
				//ssl mode.
				//skip the rest of this function.
				return;
			}//if.
			
			
			
			//
			//set the target sockets/inputstreams/outputstreams.
			//
			
			//the target server is not a proxy.
			if(!this.m_forward_to_proxy)
			{
				//if host/port is different from current connection, change.
				if(!this.m_forward_to_host_name.equalsIgnoreCase(host_name)
					||
				   this.m_forward_to_port_number != Integer.parseInt(host_port)
				  )
				{
					//close the old connection.
					try{this.m_server_input.close(); 
						this.m_server_input = null;}catch(Throwable thr){}
					try{this.m_server_output.close();						
						this.m_server_output = null;}catch(Throwable thr){}
					try{this.m_server_socket.close(); this.m_server_socket = null;}catch(Throwable thr){}
															
					//change the connection.
					this.m_forward_to_host_name = host_name;
					this.m_forward_to_port_number = Integer.parseInt(host_port);
					
					this.m_server_socket = new Socket(	this.m_forward_to_host_name,
														this.m_forward_to_port_number);
					
					//get the input/output streams.
					this.m_server_input = new BufferedInputStream(this.m_server_socket.getInputStream(), this.m_buffer_size);
					this.m_server_output = this.m_server_socket.getOutputStream();
				}//if.
				
				//set the target socket for the server connection.
				http_request.setTargetSocket(this.m_server_socket);
				
				//set the input/output streams for the http request object.
				http_request.setTargetInputOutputStream(this.m_server_input, this.m_server_output);								
			}
			//the target server is a proxy.
			else
			{								
				//connect to the proxy (if not already connected).
				if(this.m_server_socket == null)
				{
					//not connected yet.
					this.m_server_socket = new Socket(	this.m_forward_to_host_name,
														this.m_forward_to_port_number);
					
					//get the input/output streams.
					this.m_server_input = new BufferedInputStream(this.m_server_socket.getInputStream(), this.m_buffer_size);
					this.m_server_output = this.m_server_socket.getOutputStream();
				}//if.
				
				//set the target socket for the server connection.
				http_request.setTargetSocket(this.m_server_socket);
				
				//set the input/output streams for the http request object.
				http_request.setTargetInputOutputStream(this.m_server_input, this.m_server_output);
				
				http_request.setProxy(true);
				http_request.setProxyHost(this.m_forward_to_host_name);
				http_request.setProxyPort(""+this.m_forward_to_port_number);//$NON-NLS-1$
				
			}//if/else.
		}
		catch(SocketException se)
		{
			throw (new HttpCollatorException(se));
		}
		catch(IOException ioe)
		{
			throw (new HttpCollatorException(ioe));
		}//try/catch.
						
	}//function.
	
	
	/**
	 *	This function is used to parse a resource string to determine the target ssl
	 *	server host/port.
	 *
	 *	@param resource						The resource to parse.
	 *	@throws HttpCollatorException		Error!
	 */
	protected final String parseResource(String resource)throws HttpCollatorException
	{
		String url = "";//$NON-NLS-1$
		String host_name = "";//$NON-NLS-1$
		String host_port = "";//$NON-NLS-1$
		
		if(resource == null)
		{
			String err_msg = TestEditorPlugin.getString("CONNECTION_THREAD_ERR_MSG_CANT_DETER_SSL");
			throw (new HttpCollatorException(err_msg));
		}//if.
		
		if(resource.equalsIgnoreCase(""))//$NON-NLS-1$
		{
			String err_msg = TestEditorPlugin.getString("CONNECTION_THREAD_ERR_MSG_CANT_DETER_SSL");
			throw (new HttpCollatorException(err_msg));
		}//if.
		
		host_name = resource;
		
		if(resource.startsWith("http://") || resource.startsWith("https://"))//$NON-NLS-1$ //$NON-NLS-2$
		{
			int temp_int_1 = resource.indexOf("//")+2;//$NON-NLS-1$
			String temp_str = resource.substring(temp_int_1, resource.length());
			
			int temp_int_2 = resource.lastIndexOf("/");//$NON-NLS-1$
			while(((int)temp_int_2) != ((int)-1))
			{
				temp_str = temp_str.substring(0, temp_int_2);
				temp_int_2 = temp_str.lastIndexOf("/");//$NON-NLS-1$
			}//while.
			
			host_name = temp_str;
		}//if.				
	
		int temp_int = host_name.indexOf(':');//$NON-NLS-1$				
		if(((int)temp_int) != ((int)-1))
		{
			//drop the port.
			host_port = host_name.substring((temp_int+1), host_name.length());
			host_name = host_name.substring(0, temp_int);					
		}
		else
		{
			//default to port 443.
			host_port = "443";//$NON-NLS-1$
		}//if/else.		
		
		url = host_name+":"+host_port;//$NON-NLS-1$
		return (url);
		
	}//function.
	
	
	/**
	 *	Go to secure mode.
	 *
	 *	@param resource						The resource.
	 *	@param version						The HTTP version in the request line.
	 *	@throws HttpCollatorException		Error!
	 */
	protected final void goSecure(String resource, String version)throws HttpCollatorException
	{				
		this.m_ssl_mode = true;		
																			
		//use the host/port in the resource.
		this.m_secure_connect_to = parseResource(resource);										
		
		//check that the required entries are in the key store.		
		java.security.cert.X509Certificate temp_server_cert = checkForCertificates(version);		
		if(temp_server_cert == null)
		{
			String err_msg = TestEditorPlugin.getString("CONNECTION_THREAD_ERR_MSG_CANT_GET_SERV_CERT")+"\n"
							+"\""+this.m_secure_connect_to+"\".";
			throw (new HttpCollatorException(err_msg));
		}//if.
		
		//yes.
		//the required entries are in the key store.				
			
		//need to get the server certificate.
		try
		{	
			//open a socket to the "LOCAL SSLServer".
			//the remote port number is needed.
			this.m_ssl_LOCAL_client_socket = new Socket("127.0.0.1", this.m_ssl_port);//$NON-NLS-1$
			this.m_ssl_LOCAL_client_socket.setSoTimeout(0);										
		}
		catch(UnknownHostException uhe)
		{						
			throw (new HttpCollatorException(uhe));
		}
		catch(SocketException se)
		{						
			throw (new HttpCollatorException(se));
		}
		catch(IOException ioe)
		{						
			throw (new HttpCollatorException(ioe));
		}//try/catch.
		
		try
		{
			KeyStore key_store = this.m_helper.getKeyStore(this.m_key_store_file,
														   this.m_key_store_type,
														   this.m_key_store_pwd);														   			
			
			String real_alias = key_store.getCertificateAlias(temp_server_cert);			
			if(real_alias == null)
			{
				String err_msg = TestEditorPlugin.getString("CONNECTION_THREAD_ERR_MSG_SERV_CERT_NOT_FOUND");
				throw (new HttpCollatorException(err_msg));
			}//if.						
			
			//this is to cover for the fact that the alias returned above
			//could be for the "keyEntry" for that certificate.
			String fake_alias = real_alias;
			if(!fake_alias.startsWith("_fake_"))//$NON-NLS-1$
			{
				fake_alias = "_fake_"+real_alias;//$NON-NLS-1$
			}//if.
			
			KeyBoss key_boss = this.m_ssl_server_thread.getKB();
			
			//loop until the lock request is allowed.
			while( !(key_boss.setFakeAlias((fake_alias), this)) )
			{
				Thread.sleep(1);
								
			}//while.
		}
		catch(InterruptedException ie)
		{
			throw (new HttpCollatorException(ie));
		}		
		catch(KeyStoreException kse)
		{
			throw (new HttpCollatorException(kse));
		}//try/catch.
														
		//read in the raw bytes and forward to the local ssl client socket.
		//wait for the handshake to be completed.
		//this is the (CLIENT -> PROXY) connection.
		doHandshake();												
			
		//set up a secure connection to the target server.		
		//this is the (PROXY -> SERVER) connection.
		try
		{												
			javax.net.ssl.SSLSocket ssl_socket = openSecureConnectionToTargetServer(
													this.m_secure_connect_to,
													version, 
													this.m_trust_boss);						
													
			this.m_ssl_REMOTE_socket = (Socket)ssl_socket;
			this.m_ssl_REMOTE_input = new BufferedInputStream(this.m_ssl_REMOTE_socket.getInputStream(), this.m_buffer_size);															
			this.m_ssl_REMOTE_output = this.m_ssl_REMOTE_socket.getOutputStream();			
						
			if(this.m_debug)
			{
				//use this as the id to link the SSL connections for the
				//(Client -> Proxy) and (Proxy -> Server) when in debug mode.
				int local_ssl_port = this.m_ssl_LOCAL_client_socket.getLocalPort();
				
				ssl_socket.addHandshakeCompletedListener(
									new SSLHandshakeEventHandler(
															local_ssl_port, 
															SSLHandshakeEventHandler.m_CAPTURE_PROXY_TO_SERVER,
															"(Proxy -> Server)",//$NON-NLS-1$
															m_run_in_eclipse));
			}//if.												
		}
		catch(IOException ioe)
		{
			throw (new HttpCollatorException(ioe));
		}//try/catch.											
							
	}//function.			
	
	
	/**
	 *	This function will ensure that the required certificates are in the
	 *	key store. For each secure site there should be:
	 *
	 *				(A) 1 "trustedCertEntry" for the real server certificate.
	 *
	 *				(B) 1 "keyEntry". This is 'fake' and generated from the real
	 *					server certificate.
	 *
	 *	The public certificate exported from the key store entry (B), should be
	 *	installed in the clients (browser) trusted certificate store. This is
	 *	so that when the client does a check on: "Issued to", "Issued by", "Valid date",
	 *	during a capture, it accepts it without prompting the user to accept it. This
	 *	will stop the multiple connections causing multiple dialog boxes appearing and
	 *	the user having to accept them all.
	 *
	 *	This will be called at the start of "goSecure()".
	 *
	 *	If (A) and (B) are present in the key store then just continue as there is
	 *	no way to detect if the client (browser) has the 'fake' certificate installed.	 	 
	 *	 
	 *	@param version						The HTTP version in the request line.
	 *	@return current_server_cert			The server certificate.
	 *	@throws HttpCollatorException		Error.
	 */
	protected final java.security.cert.X509Certificate checkForCertificates(String version)
																	throws HttpCollatorException
	{
		java.security.cert.X509Certificate current_server_cert = null;		
		
		try
		{
			//get the real server certificate from the secure server.
			TempTrustManager temp_trust = new TempTrustManager();
			
			javax.net.ssl.SSLSocket ssl_socket = openSecureConnectionToTargetServer(
													this.m_secure_connect_to,
													version, 
													temp_trust);			
			
			ssl_socket.startHandshake();
			ssl_socket.close();
			
			current_server_cert = temp_trust.getServerCertificate();							
			if(current_server_cert == null)				
			{
				String err_msg = "Couldn't get server certificate for \""+this.m_secure_connect_to+"\".";//$NON-NLS-1$ //$NON-NLS-2$
				throw (new HttpCollatorException(err_msg));
			}//if.

			//create a "KeyStore" object.
			KeyStore key_store = this.m_helper.getKeyStore(this.m_key_store_file,
														   this.m_key_store_type,
														   this.m_key_store_pwd);
			
			//check if the "TrustedCertificateBoss" has the certificate in its list.
			java.security.cert.X509Certificate temp_certy 
									= this.m_trust_boss.getServerCertificate(this.m_secure_connect_to);
			if(temp_certy != null)			
			{
				//yes.
				//it is in the list.				
				//make sure the certificates are the same.								
												
				if(!current_server_cert.equals(temp_certy))
				{														
					//an entry in the key store has an alias the same as
					//"m_secure_connect_to" and the certificates are different.
					String err_msg = TestEditorPlugin.getString("CONNECTION_THREAD_ERR_MSG_ENTRY_ALIAS")+"\n"
									//+"\""+this.m_secure_connect_to+"\" and the certificate"+"\n"
									+"\""+this.m_secure_connect_to+ TestEditorPlugin.getString("CONNECTION_THREAD_ERR_MSG_CERTIFICATE")+"\n"
									+TestEditorPlugin.getString("CONNECTION_THREAD_ERR_MSG_CERTIFICATE1");
					throw (new HttpCollatorException(err_msg));					
				}//if.				
				
			}//if.
			
			//now check if it is in the key store.								
			String alias = key_store.getCertificateAlias(current_server_cert);
			if(alias == null)
			{
				//no.
				//the real server certificate is not in the key store.
				
				//add it to the key store then
				//generate a 'fake' "keyEntry" for it.
				String new_alias_name = 
						this.m_helper.getDefaultCertificateName(current_server_cert,
															 this.m_debug_errors);

				//check if the default alias name is in the key store.
				if(key_store.containsAlias(new_alias_name))
				{
					//yes.
					//need to add a unique key to the alias.
					String unique_str = this.m_helper.getUniqueAlias(key_store);											 								
					new_alias_name += unique_str;								
				}//if.
				
				//add to key store.				
				this.m_helper.addKeyStoreEntry(current_server_cert,
											new_alias_name,
											this.m_key_store_file,
											this.m_key_store_type,
											this.m_key_store_pwd);				
																			
				//generate the 'fake' "keyEntry".
				this.m_helper.generateFakeKeyEntry(current_server_cert,
												this.m_key_store_file,
												this.m_key_store_type,
												this.m_key_store_pwd);
												
				//export the certificate for the 'fake' "keyEntry".
				String fake_name = "_fake_"+new_alias_name;//$NON-NLS-1$
				this.m_helper.exportCertificate(fake_name,
											 this.m_key_store_file,
											 this.m_key_store_type,
											 this.m_key_store_pwd);
											 								
				return (current_server_cert);
			}//if.
			
			//yes.
			//the real server certificate is in the key store.
			
			//check for the 'fake' "keyEntry" in the key store.
			String fake_alias = alias;
			if(!fake_alias.startsWith("_fake_"))//$NON-NLS-1$
			{
				fake_alias = "_fake_"+alias;//$NON-NLS-1$
			}//if.
			
			if(!key_store.containsAlias(fake_alias))
			{								
				//no.
				//the 'fake' "keyEntry" is not in the key store.
				
				//generate a 'fake' "keyEntry".
				
				this.m_helper.generateFakeKeyEntry(current_server_cert,
												this.m_key_store_file,
												this.m_key_store_type,
												this.m_key_store_pwd);
								
				return (current_server_cert);
			}
			else
			{
				//yes.
				//make sure it is a "keyEntry".
				if(!key_store.isKeyEntry(fake_alias))
				{
					//a "trustedCertEntry" has been added to the
					//key store with "_fake_" at the start of the alias.
					//this should not be allowed.
					String err_msg = TestEditorPlugin.getString("CONNECTION_THREAD_ERR_MSG_CERT_ENTRY")+"\n"
									//+"\""+fake_alias+"\" should not have \"_fake_\" at start of alias.";
									+"\""+fake_alias+ TestEditorPlugin.getString("CONNECTION_THREAD_ERR_MSG_CANT_HAVE");
					throw (new HttpCollatorException(err_msg));
				}//if.
			}//if/else.
			
			//yes.
			//the 'fake' "keyEntry" is in the key store.						
		}
		catch(KeyStoreException kse)
		{
			throw (new HttpCollatorException(kse));
		}
		catch(IOException ioe)
		{
			throw (new HttpCollatorException(ioe));
		}//try/catch.
		
		return (current_server_cert);								
		
	}//function.
	
	
	/**
	 *	This function will start two threads to read/write raw ssl bytes as part
	 *	of the decrypting process.
	 *	 
	 *	@throws HttpCollatorException		Error!
	 */
	protected final void doHandshake()throws HttpCollatorException
	{				
		try
		{
			//open a socket to the "SSLServerSocket" which will be running in another thread.						
 			this.m_ssl_LOCAL_client_input = new BufferedInputStream(this.m_ssl_LOCAL_client_socket.getInputStream(), this.m_buffer_size);
 			this.m_ssl_LOCAL_client_output = this.m_ssl_LOCAL_client_socket.getOutputStream();
			
			//local "server" input / output.
			int ssl_local_port = this.m_ssl_LOCAL_client_socket.getLocalPort();						
			while(this.m_ssl_LOCAL_server_socket==null)
			{
				try
				{
					//wee wait.
					Thread.sleep(1);
				}
				catch(InterruptedException ie)
				{
					if(this.m_debug_errors)
					{
						ie.printStackTrace();
					}//if.
				}//try/catch.
				
				this.m_ssl_LOCAL_server_socket = this.m_ssl_server_thread.getSSLServerSideSocket(ssl_local_port);				
			}//while.			
						
			this.m_ssl_LOCAL_server_input = new BufferedInputStream(this.m_ssl_LOCAL_server_socket.getInputStream(), this.m_buffer_size);
			this.m_ssl_LOCAL_server_output = this.m_ssl_LOCAL_server_socket.getOutputStream();
			
			this.m_thread_a = new SSLReaderThread(	this.m_client_socket, 
													this.m_ssl_LOCAL_client_socket,
													SSLReaderThread.m_READ_FROM_REMOTE_CLIENT,
													this.m_secure_connect_to,
													this.m_id);
													
			this.m_thread_b = new SSLReaderThread(	this.m_ssl_LOCAL_client_socket, 
													this.m_client_socket,
													SSLReaderThread.m_READ_FROM_LOCAL_CLIENT,
													this.m_secure_connect_to,
													this.m_id);			
			
			//add to the list of "SSLReaderThread" threads to allow cleanup.
			this.m_http_proxy.addSSLReaderThread(this.m_thread_a);
			this.m_http_proxy.addSSLReaderThread(this.m_thread_b);												
			
			//start the threads.
			this.m_thread_a.start();
			this.m_thread_b.start();						
		}		
		catch(SocketException se)
		{						
			throw (new HttpCollatorException(se));
		}	
		catch(IOException ioe)
		{
			throw (new HttpCollatorException(ioe));
		}//try/catch.
		
	}//function.	
	
	
	/**
	 *	This function will change the input/output streams of a request/response object.
	 *	This is done when the connection is in secure mode.
	 *
	 *	@param transaction		The "HttpRequest" / "HttpResponse" object to change.
	 */
	protected final void setSecureTransaction(HttpTransaction transaction)
	{
		if(transaction instanceof HttpRequest)
		{
			HttpRequest req = (HttpRequest)transaction;
			
			//read will give decrypted data.
			//write will encrypt data.
			req.setStreams( this.m_ssl_LOCAL_server_input,
							this.m_ssl_REMOTE_output);
			
			req.setOtherStreams(this.m_ssl_REMOTE_input,
								this.m_ssl_LOCAL_server_output);
		}
		else if(transaction instanceof HttpResponse)
		{
			HttpResponse res = (HttpResponse)transaction;
			
			//read will give decrypted data.
			//write will encrypt data.
			res.setStreams(	this.m_ssl_REMOTE_input,
							this.m_ssl_LOCAL_server_output);
			
			res.setOtherStreams(this.m_ssl_LOCAL_server_input,
								this.m_ssl_REMOTE_output);
			
		}//if/else.
			
	}//function.
		
	
	/**
	 *	Do some cleaning up.
	 */
	public final synchronized void cleanup()
	{									
		if(this.m_ssl_mode)
		{																																	
			try
			{
				if(this.m_ssl_REMOTE_socket != null)
				{														
					this.m_ssl_REMOTE_output.close();

				}//if.
			}
			catch(Throwable thr)
			{				
			}//try/catch.
			
			try
			{				
				if(this.m_ssl_REMOTE_socket != null)
				{					
					this.m_ssl_REMOTE_input.close();

				}//if.
			}
			catch(Throwable thr)
			{
			}//try/catch.
			
			try
			{
				if(this.m_ssl_REMOTE_socket != null)
				{																
					this.m_ssl_REMOTE_socket.close();
					this.m_ssl_REMOTE_socket = null;
				}//if.
			}
			catch(Throwable thr)
			{				
			}//try/catch.						
			
			//at this point no more decrypted bytes will be sent from
			//the server back to the client so just close the output to
			//the "local ssl socket". this socket does the encryption and then
			//the two "SSLReaderThreads" send the raw encrypted bytes back to
			//the client. 
			
			//since this "cleanup()" method has been called there
			//has either been an error OR the connection is to close.
			//in either case the "local ssl output" stream is not needed
			//anymore and can be closed.
			
			//this is needed because the "SSLReaderThread" threads check if
			//either the client input stream or the "local ssl input" has closed.
			//when this happens the "SSLReaderThread.cleanup()" is called.
			//in most cases the client (the browser) closes the stream but sometimes
			//not. therefore just close this stream down to allow a proper cleanup.

 			try
			{												
				//loop until the last block of bytes has been read off the "local ssl client"
				//input stream.				
				while(((int)this.m_ssl_LOCAL_client_input.available()) != ((int)0))
				{
					try
					{
						Thread.sleep(1);
					}
					catch(Throwable thr)
					{						
					}//try/catch.
				}//while.												
			}
			catch(Throwable thr)
			{				
			}//try/catch.
						
			try
			{
				this.m_ssl_LOCAL_server_output.close();

			}
			catch(Throwable thr)
			{				
			}//try/catch.
						
			try
			{
				this.m_ssl_LOCAL_server_input.close();

			}
			catch(Throwable thr)
			{				
			}//try/catch.
			
			try
			{
				this.m_ssl_LOCAL_server_socket.close();
				this.m_ssl_LOCAL_server_socket = null;
			}
			catch(Throwable thr)
			{				
			}//try/catch.
			
			try
			{
				if( this.m_ssl_server_thread.getKB().getLocked() )
				{
					if( this.m_ssl_server_thread.getKB().getLocker().equals(this) )
					{
						this.m_ssl_server_thread.getKB().removeLock();
					}//if.
				}//if.
			}
			catch(Throwable thr)
			{
			}//try/catch.
		}
		else
		{						
			try
			{
				if(this.m_client_socket != null)
				{
					this.m_client_output.close();

				}//if.
			}
			catch(Throwable thr)
			{
			}//try/catch.
		
			try
			{
				if(this.m_client_socket != null)
				{
					this.m_client_input.close();

				}//if.
			}
			catch(Throwable thr)
			{
			}//try/catch.												
			
			try
			{
				if(this.m_client_socket != null)
				{
					this.m_client_socket.close();
					this.m_client_socket = null;						
				}//if.
			}
			catch(Throwable thr)
			{
			}//try/catch.
							
		}//if/else.		
		
		try
		{
			if(this.m_server_socket != null)
			{
				this.m_server_output.close();

			}//if.
		}
		catch(Throwable thr)
		{
		}//try/catch.
								
		try
		{
			if(this.m_server_socket != null)
			{
				this.m_server_input.close();

			}//if.
		}
		catch(Throwable thr)
		{
		}//try/catch,								
		
		try
		{
			if(this.m_server_socket != null)
			{				
				this.m_server_socket.close();
				this.m_server_socket = null;
			}//if.
		}
		catch(Throwable thr)
		{
		}//try/catch.
		
		try
		{
			this.m_client_input = null;
			this.m_client_output = null;
			this.m_http_proxy = null;
						
			m_log_manager = null;
			
			this.m_server_input = null;
			this.m_server_output = null;
			this.m_ssl_LOCAL_client_input = null;
			this.m_ssl_LOCAL_client_output = null;
			this.m_ssl_LOCAL_client_socket = null;
			this.m_ssl_LOCAL_server_input = null;
			this.m_ssl_LOCAL_server_output = null;
			this.m_ssl_REMOTE_input = null;
			this.m_ssl_REMOTE_output = null;
			this.m_ssl_server_thread = null;
			this.m_thread_a = null;
			this.m_thread_b = null;
		}							
		catch(Throwable thr)
		{
		}//try/catch.
						
	}//function.			


	/**
	 *	Determine if the connection should close.
	 *
	 *	@return connection_dead		Should the connection close.
	 */
	protected final boolean shouldConnectionClose(HttpRequest http_request,
												HttpResponse http_response)
															throws HttpCollatorException
	{
		boolean connection_dead = false;
		
		//check if the connection is to persist or close.
		
		//
		//HTTP/1.1 request.
		//
		if(http_request != null)
		{
			if(http_request.getHttpMethod().getHttpVersion().equalsIgnoreCase("HTTP/1.1"))//$NON-NLS-1$
			{														
				if(http_request.isCloseConnectionTransaction())
				{
					//the connection is dead so break out of loop.
					connection_dead = true;
					return (connection_dead);
				}//if.
			}//if.
		}//if.
		
		//
		//HTTP1.1 response.
		//
		if(http_response != null)
		{
			if(http_response.getHttpResponseLine().getHttpVersion().equalsIgnoreCase("HTTP/1.1"))//$NON-NLS-1$
			{			
				if(http_response.isCloseConnectionTransaction())
				{
					//the connection is dead so break out of loop.
					connection_dead = true;
					return (connection_dead);
				}//if.
			}//if.
		}//if.		
		
		
		//
		//HTTP0.9 / HTTP1.0 request.
		//
		if(http_request != null)
		{
			if(http_request.getHttpMethod().getHttpVersion().equalsIgnoreCase("HTTP/1.0")//$NON-NLS-1$
				||
			   http_request.getHttpMethod().getHttpVersion().equalsIgnoreCase("HTTP/0.9"))//$NON-NLS-1$
			{			
				if(!http_request.isKeepAliveTransaction())
				{
					//the connection is dead so break out of loop.
					connection_dead = true;
					return (connection_dead);
				}//if.
				
				//HTTP0.9 / HTTP1.0 clients shouldn't send this but check anyway.					
				if(http_request.isCloseConnectionTransaction())
				{
					//the connection is dead so break out of loop.
					connection_dead = true;
					return (connection_dead);
				}//if.
			}//if.
		}//if.
				
		//
		//HTTP0.9 / HTTP1.0	response.
		//
		if(http_response != null)
		{
			if(http_response.getHttpResponseLine().getHttpVersion().equalsIgnoreCase("HTTP/1.0")//$NON-NLS-1$
				||
			   http_response.getHttpResponseLine().getHttpVersion().equalsIgnoreCase("HTTP/0.9"))//$NON-NLS-1$
			{			
				if(!http_response.isKeepAliveTransaction())
				{
					//the connection is dead so break out of loop.
					connection_dead = true;
					return (connection_dead);
				}//if.
				
				//HTTP0.9 / HTTP1.0 servers shouldn't send this but check anyway.
				if(http_response.isCloseConnectionTransaction())
				{
					//the connection is dead so break out of loop.
					connection_dead = true;
					return (connection_dead);
				}//if.
			}//if.
		}//if.
		
		connection_dead = false;
		return (connection_dead);
		
	}	
	
	private final void checkCookies(HttpResponse hr)
	{
	    try
	    {
			String s = hr.getMainBufferString();					        
			Pattern p = Pattern.compile("\\r?\\nSet-Cookie:\\s*([^=]*)",//$NON-NLS-1$
										(Pattern.CASE_INSENSITIVE | Pattern.DOTALL));
			Matcher m = p.matcher(s);
						
			while(m.find())
			{			    			    
				m_http_proxy.addSetCookie(m.group(1));
			}						
		}
	    catch(Throwable thr)
	    {
	        thr.printStackTrace();
	    }
	}		
	
	private final void checkCookies(HashMap	map, HttpRequest hr)
	{
	    try
	    {
			String s = hr.getMainBufferString();			
			String s2 = null;
			String s3 = null;
			String c_str = "\ncookie:";//$NON-NLS-1$
			int length1 = s.length();
			int length2 = 0;
			int index1 = 0;
			int index2 = 0;
			int index3 = 0;
			
			if((index1=s.toLowerCase().indexOf(c_str)) == -1)
			{
			    return;
			}
			
			if((index2 = (index1+c_str.length()+1)) >= length1)
			{
			    return;
			}
			
			s2 = s.substring(index2,
							 length1);			
			length2 = s2.length();
			
			while((s2.charAt(index3) != '\r') && (s2.charAt(index3) != '\n'))
			{
			    index3++;
			    
			    if(index3 >= length2)
			    {
			        return;
			    }
			}
			
			s3 = s2.substring(0,
							  index3);					
			Pattern p = Pattern.compile("[;,]?\\s*([^=]*)=([^,;]*)",//$NON-NLS-1$
										(Pattern.CASE_INSENSITIVE | Pattern.DOTALL));
			Matcher m = p.matcher(s3);
						
			while(m.find())
			{		
				//System.out.println("Cookie in Request:[" + m.group(1) + "][" + m.group(2) + "]");
				
				if(!map.containsKey(m.group(1)))
			    {	
					//System.out.println("Adding Request Cookie:[" + m.group(1) + "][" + m.group(2) + "]");
					
					map.put(m.group(1),	m.group(2));
			    }
				/*
				else
				{
					if (map.get(m.group(1)).equals(m.group(2)))
					{
						map.remove(m.group(1));
					}
					else
					{
						map.remove(m.group(1));
						map.put(m.group(1),	m.group(2));
					}
				}
				*/
			}						
		}
	    catch(Throwable thr)
	    {
	        thr.printStackTrace();
	    }
	}
	
	private void debugRequestToFile(HttpRequest request)
	{
		if (true)
			return;
		
		try
		{
			synchronized(m_helper.getWriteLock())
			{		
				if (request.getDisplayString().trim().length() > 0)
				{
					FileOutputStream fileOut = new FileOutputStream(new File(m_log_manager.getTransactionLogFilePath(m_debug_file_uri, request, 0)), false);
				
					fileOut.write(request.getDisplayString().getBytes());
					fileOut.flush();								
					fileOut.write(request.getHTTPRequestString().getBytes());
					fileOut.flush();	
					fileOut.write(request.getHttpBody().getBody().getBytes());
					fileOut.flush();				
					fileOut.write("]".getBytes());
					fileOut.flush();																	
					fileOut.close();
				}
				else
					System.out.println("Http capture debug file \"" + m_log_manager.getTransactionLogFilePath(m_debug_file_uri, request, 0) + "\" not created. Request is empty.");
			}
		}
		catch(Throwable thr)
		{
			if(m_debug_errors)
				thr.printStackTrace();
		}
	}
	
	private void debugResponseToFile(HttpResponse response, HttpRequest request, boolean succeeded)
	{
		if (true)
			return;

		try
		{
			synchronized(m_helper.getWriteLock())
			{						
				FileOutputStream fileOut = new FileOutputStream(new File(m_log_manager.getTransactionLogFilePath(m_debug_file_uri, response, 0)), false);
				
				fileOut.write(response.getDisplayString().getBytes());						
				fileOut.flush();												
				fileOut.write(response.getHTTPResponseString().getBytes());												
				fileOut.flush();
				fileOut.write((succeeded ? response.getBS() : response.getHttpBody().getBody()).getBytes());												
				fileOut.flush();									
				fileOut.write((succeeded ? response.getTS() : response.getTrailerString()).getBytes());												
				fileOut.flush();																			
				fileOut.write("]".getBytes());//$NON-NLS-1$
				fileOut.flush();													
				fileOut.close();
			}
		}
		catch(Throwable thr)
		{
			if(m_debug_errors)
				thr.printStackTrace();
		}
	}
}