package com.scapatech.collator.http_1_1;

import java.io.*;
import java.net.*;
import java.util.*;

import com.scapatech.controller.mediator.collator.SniffShare;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.properties.HTTPPropertyManager;

/**
 *	This object will wait for connections on the named port and handle them
 *	in another thread.
 */
public class HttpProxyServer extends Thread
{
	protected boolean					debugToFile = false;
	protected boolean					debugImages = false;
	protected boolean					captureLegacyApi = false;
	protected String					m_http_debug_root_dir = null;
	protected String					m_http_debug_directory = null;
	protected boolean					m_oracle_forms_server_details_ready = false;
	protected boolean					m_oracle_forms_intercept_ready = false;
	protected ArrayList				m_oracle_forms_details = null;
	protected boolean					m_run_in_eclipse = false;
	protected String					m_oracle_forms_proxy_host = null;
	protected int						m_oracle_forms_proxy_port = -1;
	protected boolean					m_oracle_forms_socket_capture = false;
	protected boolean 				m_log_http_requests_mode = true;

	protected ServerSocket 			m_server_socket = null;

	protected SSLServerThread 		m_ssl_server_thread = null;
	protected int 					m_ssl_server_port = -1;

	//these are used to manage keys/certificates.
	protected KeyBoss					m_key_boss = null;

	protected PropertyManager 		m_property_manager = null;

	protected LogManager 				m_log_manager = null;

	protected int 					m_port = 18181;
	protected long 					m_connection_count = 0;

	protected ArrayList 				m_connection_thread_list = null;
	protected ArrayList 				m_ssl_reader_thread_list = null;
	protected ArrayList 				m_ssl_body_thread_list = null;

	protected boolean 				m_forward_to_proxy_server = false;
	protected String 					m_forward_to_host = "";//$NON-NLS-1$
	protected int 					m_forward_to_port = -1;

	protected boolean 				m_end_thread = false;

	protected boolean 				m_debug = false;
	protected boolean 				m_debug_errors = false;

	protected HttpHelper 				m_helper = null;

	protected ArrayList				m_http_requests = null;
	
	private ArrayList				m_set_cookies = null;
	
	private	String					testComponentName = "trace";
	private String []				removees = new String[]{};

	protected HttpProxyServer()
	{
		super();
	}

	public HttpProxyServer(int 				port,
						   boolean 			log_http_requests_mode,
						   boolean			oracle_forms_socket_capture,
						   String			oracle_forms_proxy_host,
						   int				oracle_forms_proxy_port,
						   boolean			run_in_eclipse,
						   SniffShare		sniffy,
						   String			testComponentName,
						   String []		removees)throws HttpCollatorException
	{
		super();

		this.testComponentName = testComponentName;
		this.removees = removees;
		try
		{
			if(oracle_forms_socket_capture)
			{
				try
				{
					//try to start a socket listener on the 'oracle_forms_proxy_port'.
					ServerSocket test_port = new ServerSocket();
					test_port.setReuseAddress(true);
					test_port.bind(new InetSocketAddress(oracle_forms_proxy_port));
					test_port.close();
				}
				catch(Throwable thr)
				{
					StringBuffer err_msg = new StringBuffer();
					err_msg.append(TestEditorPlugin.getString("HTTP_PROXY_SERVER_ERR_MSG_PORT"));
					err_msg.append(" [");
					err_msg.append(oracle_forms_proxy_port);
					err_msg.append("] ");
					err_msg.append(TestEditorPlugin.getString("HTTP_PROXY_SERVER_ERR_MSG_NOT_VALID_FREE"));

					throw (new HttpCollatorException(err_msg.toString(),
													 HttpCollatorException.m_ORACLE_FORMS_PROXY_PORT_INVALID));
				}
			}

			m_run_in_eclipse = run_in_eclipse;
			m_oracle_forms_proxy_host = oracle_forms_proxy_host;
			m_oracle_forms_proxy_port = oracle_forms_proxy_port;
			m_oracle_forms_socket_capture = oracle_forms_socket_capture;
			m_log_http_requests_mode = log_http_requests_mode;

			this.m_port = port;

			this.m_helper = new HttpHelper(run_in_eclipse);

			//try read the properties file.
			openPropertiesFile();
			
			if(debugToFile)
				setHTTPDebugDirectory();
			
			if(!m_oracle_forms_socket_capture)
			{
				//create and startup the log manager.
				this.m_log_manager = new LogManager(this.m_forward_to_proxy_server,
													this.m_forward_to_host,
													String.valueOf(this.m_forward_to_port),
													m_log_http_requests_mode,
													getDebugToFile() ? getHTTPDebugDirectory() : null,
													removees,
													debugImages,
													captureLegacyApi);
			}
			else
			{
				m_log_manager = new LogManager(m_forward_to_proxy_server,
											   m_forward_to_host,
											   String.valueOf(m_forward_to_port),
											   m_log_http_requests_mode,
											   getDebugToFile() ? getHTTPDebugDirectory() : null,
											   removees,
											   debugImages,
											   captureLegacyApi,
											   sniffy);
			}

			m_log_manager.startup();

			//try to start "ServerSocket" on named port.
			try
			{
				this.m_server_socket = new ServerSocket(this.m_port);

			}catch(IOException ioe)
			{
				//cannot start on the named port.
				//try any free port.
				this.m_server_socket = new ServerSocket(0);
			}//try/catch.

			this.m_port = this.m_server_socket.getLocalPort();
			this.m_server_socket.setSoTimeout(0);
			this.m_connection_thread_list = new ArrayList();
			this.m_ssl_reader_thread_list = new ArrayList();
			this.m_ssl_body_thread_list = new ArrayList();

			this.m_key_boss = new KeyBoss(run_in_eclipse);
			this.m_key_boss.checkForKeyStore();
			this.m_key_boss.checkKeyStore();
			boolean generated_root = this.m_key_boss.checkForRoot();

			//start the "SSLServerThread".
			this.m_ssl_server_thread = new SSLServerThread(run_in_eclipse);

			//store the port the ssl server socket is listening on.
			this.m_ssl_server_port = this.m_ssl_server_thread.getSSLPort();

			//start the thread.
			this.m_ssl_server_thread.start();

			m_http_requests = new ArrayList();
			m_set_cookies = new ArrayList();
		}
		catch(SecurityException se)
		{
			throw (new HttpCollatorException(se));
		}
		catch(SocketException se)
		{
			throw (new HttpCollatorException(se));
		}
		catch(IOException ioex)
		{
			throw (new HttpCollatorException(ioex));
		}//try/catch.

	}

	public final boolean getDebugToFile()
	{
		return (debugToFile);
	}

	public final String getHTTPDebugDirectory()
	{
		return (m_http_debug_directory);
	}

	protected final void setHTTPDebugDirectory()throws HttpCollatorException
	{
		try
		{
			if(m_http_debug_root_dir == null)
			{
				String err_msg = TestEditorPlugin.getString("HTTP_PROXY_SERVER_ERR_MSG_ROOT_DBG_NOT_SENT");
				throw (new HttpCollatorException(err_msg));
			}

			String file_uri = null;
			boolean file_ok = false;
			File new_file = null;
			int x = 1;

			while(!file_ok)
			{
				if(!((new File(m_http_debug_root_dir)).isDirectory()))
				{
					StringBuffer err_msg = new StringBuffer();
					err_msg.append(TestEditorPlugin.getString("HTTP_PROXY_SERVER_ERR_MSG_ROOT_DBG_DIR"));
					err_msg.append(" [");
					err_msg.append(m_http_debug_root_dir);
					err_msg.append("] ");
					err_msg.append(TestEditorPlugin.getString("HTTP_PROXY_SERVER_ERR_MSG_ROOT_DBG_DIR1"));
					throw (new HttpCollatorException(err_msg.toString()));
				}

				if(!((new File(m_http_debug_root_dir)).exists()))
				{
					StringBuffer err_msg = new StringBuffer();
					err_msg.append(TestEditorPlugin.getString("HTTP_PROXY_SERVER_ERR_MSG_ROOT_DBG_DIR"));
					err_msg.append(" [");
					err_msg.append(m_http_debug_root_dir);
					err_msg.append("] ");
					err_msg.append(TestEditorPlugin.getString("HTTP_PROXY_SERVER_ERR_MSG_ROOT_DBG_DIR1"));
					throw (new HttpCollatorException(err_msg.toString()));
				}

				StringBuffer path_str_buffer= new StringBuffer();
				path_str_buffer.append(m_http_debug_root_dir);
				//path_str_buffer.append("\\trace_");//$NON-NLS-1$
				path_str_buffer.append("\\" + testComponentName + "_");//$NON-NLS-1$
				path_str_buffer.append(String.valueOf(x));
				file_uri = path_str_buffer.toString();

				if(file_uri == null)
				{
					if(m_debug_errors)
					{
						StringBuffer err_msg = new StringBuffer();
						err_msg.append(TestEditorPlugin.getString("HTTP_PROXY_SERVER_ERR_MSG_FILE_PATH_NULL"));
						err_msg.append(" [");
						err_msg.append(path_str_buffer.toString());
						err_msg.append("].");
						throw (new HttpCollatorException(err_msg.toString()));
					}
				}

				new_file = new File(file_uri);

				if(!new_file.exists())
				{
					file_ok = true;
				}
				else
				{
					++x;
				}
			}

			if(!new_file.mkdir())
			{
				StringBuffer err_msg = new StringBuffer();
				err_msg.append(TestEditorPlugin.getString("HTTP_PROXY_SERVER_ERR_MSG_ERR_CREATE_DIR"));
				err_msg.append(" [");
				err_msg.append(file_uri);
				err_msg.append("].");
				throw (new HttpCollatorException(err_msg.toString()));
			}

			m_http_debug_directory = file_uri;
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

	public final synchronized boolean oracleFormsInterceptReady()
	{
		return (m_oracle_forms_intercept_ready);
	}

	public final synchronized void setOracleFormsInterceptReady(boolean oracle_forms_intercept_ready)
	{
		m_oracle_forms_intercept_ready = oracle_forms_intercept_ready;
	}

	public final synchronized boolean oracleFormsServerDetailsReady()
	{
		return (m_oracle_forms_server_details_ready);
	}

	public final synchronized void setOracleFormsServerDetailsReady(boolean oracle_forms_server_details_ready)
	{
		m_oracle_forms_server_details_ready = oracle_forms_server_details_ready;
	}

	public final synchronized void setOracleFormsServerDetails(ArrayList oracle_forms_details)
	{
		m_oracle_forms_details = oracle_forms_details;
	}

	public final synchronized ArrayList getOracleFormsServerDetails()
	{
		return (m_oracle_forms_details);
	}

	public static final void main(String[] args)
	{
		try
		{
			HttpProxyServer http_proxy_thread = new HttpProxyServer(0,
																	false,
																	false,
																	null,
																	-1,
																	false,
																	(new SniffShare()),
																	"testcomponent",
																	new String[]{""});
			int http_proxy_port = http_proxy_thread.getPort();
			http_proxy_thread.start();
			StringBuffer started_msg_buffer = new StringBuffer();
			started_msg_buffer.append("\n\n");
			started_msg_buffer.append(TestEditorPlugin.getString("HTTP_PROXY_SERVER_MSG_BUF_LISTEN_LOCAL"));
			started_msg_buffer.append(http_proxy_port);
			started_msg_buffer.append("\n\n");

			synchronized(System.out)
			{
				System.out.println(started_msg_buffer.toString());
			}

			http_proxy_thread.join();
		}
		catch(Throwable thr)
		{
			thr.printStackTrace();
		}
	}

	/**
	 *	Open and process the properties file.
	 *
	 *	@throws HttpCollatorException		Error!
	 */
	protected final void openPropertiesFile()throws HttpCollatorException
	{
		try
		{
			this.m_property_manager = new PropertyManager();

			//	DEBUG_PROPERTIES

			//	DEBUG
			//	DEBUG_ERRORS

			//	HTTP_CAPTURE_PORT

			//	TARGET_PROXY_HOST
			//	TARGET_PROXY_PORT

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

			String porty = HttpHelper.m_DEFAULT_HTTP_CAPTURE_PORT;
			String temp_a = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.HTTP_CAPTURE_PORT);//$NON-NLS-1$ //$NON-NLS-2$
			if(temp_a != null)
			{
				porty = temp_a;
			}//if.

			String proxy_host = "";//$NON-NLS-1$
			String temp_b = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.TARGET_PROXY_HOST);//$NON-NLS-1$ //$NON-NLS-2$
			if(temp_b != null)
			{
				proxy_host = temp_b;
			}//if.

			String proxy_port = "";//$NON-NLS-1$
			String temp_c = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.TARGET_PROXY_PORT);//$NON-NLS-1$ //$NON-NLS-2$
			if(temp_c != null)
			{
				proxy_port = temp_c;
			}//if.

			//is "HTTP_CAPTURE_PORT" present in the .properties file.
			if(!porty.equalsIgnoreCase(""))//$NON-NLS-1$
			{
				//yes.
				this.m_port = Integer.parseInt(porty);
			}//if.

			//Are TARGET_PROXY_HOST and TARGET_PROXY_PORT present in the .properties file.
			if(!proxy_host.equalsIgnoreCase("")//$NON-NLS-1$
				&&
			   !proxy_port.equalsIgnoreCase(""))//$NON-NLS-1$
			{
				//yes.
				this.m_forward_to_proxy_server = true;
				this.m_forward_to_host = proxy_host;
				this.m_forward_to_port = Integer.parseInt(proxy_port);
			}//if.

			String temp_e = m_property_manager.getProperty(HTTPPropertyManager.CAPTURE,//$NON-NLS-1$
														   HTTPPropertyManager.DEBUG_CAPTURE_TO_FILE);//$NON-NLS-1$

			if(temp_e != null)
			{
				if(temp_e.equalsIgnoreCase("ON"))//$NON-NLS-1$
				{
					debugToFile = true;
				}
			}

			String temp_f = m_property_manager.getProperty(	HTTPPropertyManager.CAPTURE,//$NON-NLS-1$
					   										HTTPPropertyManager.DEBUG_IMAGES);//$NON-NLS-1$

			if(temp_f != null)
			{
				if(temp_f.equalsIgnoreCase("ON"))//$NON-NLS-1$
				{
					debugImages = true;
				}
			}
			

			temp_f = m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.LEGACY_API);

			captureLegacyApi = temp_f != null && temp_f.equalsIgnoreCase("ON");

			String temp_d = m_property_manager.getProperty(HTTPPropertyManager.CAPTURE,//$NON-NLS-1$
														   HTTPPropertyManager.DEBUG_FILE_URI_CAPTURE);//$NON-NLS-1$

			if(temp_d != null)
			{
				m_http_debug_root_dir = temp_d;
			}

			if(debug_properties)
			{
				this.m_helper.toScreen("HTTP_CAPTURE_PORT=\""+this.m_port+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
				this.m_helper.toScreen("TARGET_PROXY_HOST=\""+this.m_forward_to_host+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$//$NON-NLS-3$
				this.m_helper.toScreen("TARGET_PROXY_PORT=\""+this.m_forward_to_port+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
				m_helper.toScreen("DEBUG_CAPTURE_TO_FILE=\""+temp_e+"\" ("+getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
				m_helper.toScreen("DEBUG_FILE_URI_CAPTURE=\""+m_http_debug_root_dir+"\" ("+getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
			}//if.
		}
		catch(IllegalThreadStateException itse)
		{
			throw (new HttpCollatorException(itse));
		}
		catch(NumberFormatException nfe)
		{
			throw (new HttpCollatorException(nfe));
		}//try/catch.

	}//function.


	/**
	 *	This will cause the thread to end after the next connection is made.
	 */
	public final void endThread()
	{
		this.m_end_thread = true;
	}//function.


	/**
	 *	The run method of this thread object.
	 */
	public void run()
	{
		try
		{
			//run the server.
			runServer();

			//do cleanup.
			cleanup();
		}
		catch(Throwable thr)
		{
			//just cleanup.
			cleanup();

			if(this.m_debug_errors)
			{
				//print the error message.
				thr.printStackTrace();
			}//if.

		}//try/catch.

	}//function.


	/**
	 *	This will start the process of waiting for connections.
	 *
	 *	@throws HttpCollatorException		Error!
	 */
	private void runServer()throws HttpCollatorException
	{
		try
		{
			for(;;)
			{
				if(this.m_debug)
				{
					String msg = "\n"+TestEditorPlugin.getString("HTTP_PROXY_SERVER_MSG_SERVER_WAITING")+" \""
							+ InetAddress.getLocalHost().getHostName()
							+ ":" + this.m_port + "\".\n\n";

					this.m_helper.toScreen(msg);
				}//if.

/*****************************/
//m_log_manager.logHttpRequest(null);
/*****************************/

				//wait for connection.
				Socket client_socket = this.m_server_socket.accept();

				//got connection.

				if(this.m_end_thread)
				{
					//the thread has been set to end so break out of the loop.
					break;
				}//if.

				client_socket.setSoTimeout(0);

				if(this.m_debug)
				{
					String msg2 = TestEditorPlugin.getString("HTTP_PROXY_SERVER_MSG_GOT_CONEC_FROM")+" \""
								+ client_socket.getInetAddress().getLocalHost().getHostName()
								+ "\"\n"
								+ "\t"+TestEditorPlugin.getString("HTTP_PROXY_SERVER_MSG_GOT_CONEC_FROM1")+" \""+client_socket.getLocalAddress().getHostName()
								+ ":" + client_socket.getLocalPort() + "\"\n"
								+ "\t"+TestEditorPlugin.getString("HTTP_PROXY_SERVER_MSG_GOT_CONEC_FROM2")+" \""+client_socket.getInetAddress().getHostName()
								+ ":" + client_socket.getPort() + "\"\n\n";

					this.m_helper.toScreen(msg2);
				}//if.

				//start a new "ConnectionThread".
				++m_connection_count;
				ConnectionThread connection_thread =
							new ConnectionThread(this,
												this.m_log_manager,
												this.m_connection_count,
												client_socket,
												this.m_ssl_server_port,
												this.m_ssl_server_thread,
												m_log_http_requests_mode,
												m_oracle_forms_socket_capture,
												m_oracle_forms_proxy_host,
												m_oracle_forms_proxy_port,
												m_run_in_eclipse);
				m_connection_thread_list.add(connection_thread);
				connection_thread.start();
			}//for.
		}
		catch(SocketException se)
		{
			throw (new HttpCollatorException(se));
		}
		catch(IOException ioe)
		{
			throw (new HttpCollatorException(ioe));
		}
		catch(IllegalThreadStateException itse)
		{
			throw (new HttpCollatorException(itse));
		}//try/catch.

	}//function.


	/**
	 *	Returns the port that the server socket is listening on.
	 *
	 *	@return m_port		The port the server socket is listening on.
	 */
	public final int getPort()
	{
		return (this.m_port);
	}//function.


	/**
	 *	Adds a "SSLReaderThread" thread to a list. This could be in the
	 *	"ConnectionThread" object since it creates them but the ssl threads
	 *	can live longer than the connection threads. They shouldn't therefore
	 *	be cleaned up by the connection thread. By adding a reference to each
	 *	of them here it allows all the threads created to be destroyed.
	 *
	 *	@param ssl_thread		A "SSLReaderThread" thread.
	 */
	public final void addSSLReaderThread(SSLReaderThread ssl_thread)
	{
		if(ssl_thread != null)
		{
			this.m_ssl_reader_thread_list.add(ssl_thread);
		}//if.
	}//function.


	/**
	 *	Adds a "SSLBodyThread" object to the list.
	 *
	 *	@param ssl_body		The ssl body thread.
	 */
	public final void addSSLBodyThread(SSLBodyThread ssl_body)
	{
		if(ssl_body != null)
		{
			this.m_ssl_body_thread_list.add(ssl_body);
		}//if.
	}//function.


	/**
	 *	This will do some cleaning up.
	 */
	public final synchronized void cleanup()
	{
		try
		{
			//need to cleanup all the "ConnectionThread"s.
			//
			//this cannot be done as cleanly as in the other threads
			//(the server socket threads). needs to be done by force.
			ConnectionThread temp_thread = null;
			for(int a=0; (((int)a)<((int)this.m_connection_thread_list.size())); ++a)
			{
				//get the thread object.
				temp_thread = (ConnectionThread)this.m_connection_thread_list.get(a);

				if(temp_thread != null)
				{
					if(temp_thread.isAlive())
					{
						//try to interrupt the thread and then call "cleanup()".
						//this may cause an exception to be thrown in the "run()"
						//method of the thread, but this is OK as this will also be handled
						//by the thread and a call to "cleanup()" will be made.
						try
						{
							temp_thread.interrupt();
							temp_thread.cleanup();
						}
						catch(Throwable thr)
						{
							//ignore.
						}//try/catch.
					}//if.
				}//if.
			}//for.

			this.m_connection_thread_list = null;
		}
		catch(Throwable thr)
		{
			//don't care is something happens here.
		}//try/catch.

		try
		{
			SSLBodyThread ssl_body = null;
			for(int a=0; (((int)a)<((int)this.m_ssl_body_thread_list.size())); ++a)
			{
				ssl_body = (SSLBodyThread)this.m_ssl_body_thread_list.get(a);

				if(ssl_body != null)
				{
					if(ssl_body.isAlive())
					{
						try
						{
							ssl_body.interrupt();
						}
						catch(Throwable thr)
						{
							//ignore.
						}//try/catch.
					}//if.
				}//if.
			}//for.
		}
		catch(Throwable thr)
		{
			//do nothing.
		}//try/catch.

		try
		{
			//make sure all the "SSLReaderThread" threads are destroyed.
			SSLReaderThread temp_ssl_thread = null;
			for(int a=0; (((int)a)<((int)this.m_ssl_reader_thread_list.size())); ++a)
			{
				//get the thread object.
				temp_ssl_thread = (SSLReaderThread)this.m_ssl_reader_thread_list.get(a);

				if(temp_ssl_thread != null)
				{
					if(temp_ssl_thread.isAlive())
					{
						try
						{
							temp_ssl_thread.interrupt();
							temp_ssl_thread.cleanup();
						}
						catch(Throwable thr)
						{
						}//try/catch.
					}//if.
				}//if.
			}//for.

			this.m_ssl_reader_thread_list = null;
		}
		catch(Throwable thr)
		{
			//don't care is something happens here.
		}//try/catch.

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
			//don't care if something happens here.
		}//try/catch.

		if(this.m_ssl_server_thread != null)
		{
			try
			{
				//try a clean shutdown of ssl thread.

				//set the ssl thread to end.
				this.m_ssl_server_thread.endThread();

				//open a socket to stop the blocking on "accept()".
				Socket temp_socket = new Socket("127.0.0.1", this.m_ssl_server_port);//$NON-NLS-1$

				//wait for the thread to end.
				int temp_count = 0;
				while(this.m_ssl_server_thread.isAlive())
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

					//limit this loop.
					if( ((int)temp_count) >= ((int)2000) )
					{
						break;
					}//if.

					++temp_count;
				}//while.
			}
			catch(Throwable thr)
			{
				//don't care if something happens here.
			}//try/catch.

			//did clean shutdown of ssl thread work.
			if(this.m_ssl_server_thread.isAlive())
			{
				//no it's ALIVE!!!

				try
				{
					this.m_ssl_server_thread.interrupt();
					this.m_ssl_server_thread.cleanup();

				}catch(Throwable thr)
				{
					//do nothing.
				}//try/catch.
			}//if.

			this.m_ssl_server_thread = null;
		}//if.

		try
		{
			if(m_log_manager != null)
			{
				m_log_manager.cleanup();
				m_log_manager = null;
			}
		}
		catch(Throwable thr)
		{
			if(this.m_debug_errors)
			{
				thr.printStackTrace();
			}//if.
		}//try/catch.

	}//function.

	public final synchronized void addSetCookie(String n)
	{
	    try
	    {	   
	    	//System.out.println("Cookie in Response:[" + n + "]");
	    	
		    if(!m_set_cookies.contains(n))
		    {				        
		    	//System.out.println("Adding Response Cookie:[" + n + "]");
				m_set_cookies.add(n);
		    }
	    }
	    catch(Throwable thr)
	    {
	        thr.printStackTrace();
	    }
	}		

	public final synchronized HashMap checkForManualCookies(HashMap	map)
	{
	    HashMap rtn = null;
	    
	    try
	    {
			rtn = new HashMap();
	        String s = null;
	        String key = null;
	        String value = null;
	        Iterator itchy = map.keySet().iterator();
	        
	        while(itchy.hasNext())
	        {
	            key = (String)itchy.next();
	            value = (String)map.get(key);
	            
				if(!m_set_cookies.contains(key))
				{
				    rtn.put(key, ((String)map.get(key)));
				}
	        }	        
	    }
	    catch(Throwable thr)
	    {
	        thr.printStackTrace();
	    }
	    
		return (rtn);
	}
	
}//class.