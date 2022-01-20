package com.scapatech.collator.http_1_1;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.net.SocketException;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HashMap;

import javax.net.ssl.SSLServerSocket;

import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.properties.HTTPPropertyManager;

/**
 *	This object is used to handle SSL connections via the "HttpProxyServer". 
 */
public final class SSLServerThread
								extends Thread
{
	private PropertyManager m_property_manager = null;
	
	private SSLServerSocket m_ssl_server_socket = null;
	
	private int m_ssl_server_port = -1;
	
	private HashMap m_ssl_socket_map = null;		
	
	private boolean m_end_thread = false;		
	
	//these are used to manage keys/certificates.
	private KeyBoss m_key_boss = null;
	private TrustedCertificateBoss m_trust_boss = null;	
	
	private boolean m_debug = false;
	private boolean m_debug_errors = false;			

	private boolean m_client_authentication = false;

	private String m_client_cipher = "";//$NON-NLS-1$
	private String m_secure_algorithm = "";//$NON-NLS-1$
	
	private HttpHelper m_helper = null;	

	private boolean m_run_in_eclipse = true;	
	
	/**
	 *	Construct the object.
	 *	 	 	 
	 *	@throws HttpCollatorException		Error!
	 */
	public SSLServerThread()throws HttpCollatorException
	{	
		super();
		
		//note that this instance of "TrustedCertificateBoss" will not only have
		//a table containing certificates stored using "alias" and "DN" (not for 'fake')
		//but also ones stored using a "port number" as a key. this is to allow the correct
		//alias (and therefore the correct "PrivateKey") to be used during capture of a
		//secure site.
		this.m_helper = new HttpHelper();
		this.m_key_boss = new KeyBoss();
		this.m_trust_boss = new TrustedCertificateBoss();
		
		openPropertiesFile();
				
		init();
					 
	}//constructor.
	
	public SSLServerThread(boolean run_in_eclipse)throws HttpCollatorException
	{	
		super();
		
		m_run_in_eclipse = run_in_eclipse;
		
		//note that this instance of "TrustedCertificateBoss" will not only have
		//a table containing certificates stored using "alias" and "DN" (not for 'fake')
		//but also ones stored using a "port number" as a key. this is to allow the correct
		//alias (and therefore the correct "PrivateKey") to be used during capture of a
		//secure site.
		this.m_helper = new HttpHelper(run_in_eclipse);
		this.m_key_boss = new KeyBoss(run_in_eclipse);
		this.m_trust_boss = new TrustedCertificateBoss(run_in_eclipse);
		
		openPropertiesFile();
				
		init();
					 
	}
	
	/**
	 *	Returns the instance of KeyBoss" used by this object.	 
	 *
	 *	@return m_key_boss		The "KeyBoss" object.
	 */
	public final KeyBoss getKB()
	{
		return (this.m_key_boss);
	}//function.			
	
	
	/**
	 *	Initialize the the thread.
	 *
	 *	@throws HttpCollatorException		Error.
	 */
	private final void init()throws HttpCollatorException
	{				
		//start the "SSLServerSocket" and
		//add the accepted "Socket"'s to
		//a list using the remote port number
		//as a key. this will allow each "ConnectionThread"
		//to get a handle to both sides of a socket without
		//the need for multiple instances of a "SSLServerSocket".				 		
		
		try
		{
			//this table will store the accepted sockets using the
			//remote port number as the key.
			this.m_ssl_socket_map = new HashMap(16, 0.75f);			
			
			com.sun.net.ssl.SSLContext ssl_context = null;
			
			try
			{ 						   			
				ssl_context = com.sun.net.ssl.SSLContext.getInstance(this.m_secure_algorithm);						
				
				if(this.m_debug)
				{
					this.m_helper.toScreen(TestEditorPlugin.getString("SSL_SERVER_THREAD_USE_SEC_ALGORITHM")+" \""
										  +this.m_secure_algorithm
										  +"\""
										  +"\n");
				}//if.
			}
			catch(NoSuchAlgorithmException nsae)
			{
				//try to use one of the default algorithms.
				String[] algs = new String[]{"TLS", "TLSv1", "SSL", "SSLv3"};//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
				
				for(int a=0; ((int)a) < ((int)algs.length); ++a)
				{
					try
					{
						ssl_context = com.sun.net.ssl.SSLContext.getInstance(algs[a]);						
						
						if(this.m_debug)
						{
							this.m_helper.toScreen(TestEditorPlugin.getString("SSL_SERVER_THREAD_USE_SEC_ALGORITHM")+" \""
												  +algs[a]
												  +"\""
												  +"\n");
						}//if.
						
						//it worked. just break.
						break;
					}
					catch(NoSuchAlgorithmException nsae2)
					{
						if( ((int)a+1) == ((int)algs.length) )
						{
							//if this point is reached then the named secure algorithm and
							//the deafult ones have not worked.
							String err_msg = TestEditorPlugin.getString("SSL_SERVER_THREAD_ERR_MSG_NO_SEC_ALGO");
							throw (new HttpCollatorException(err_msg));
						}//if.
						
					}//try/catch.										
														
				}//for.
				
			}//try/catch.
			
			ssl_context.init((new com.sun.net.ssl.KeyManager[]{this.m_key_boss}),
							 (new com.sun.net.ssl.TrustManager[]{this.m_trust_boss}),
							 (new SecureRandom()));
			
			javax.net.ssl.SSLServerSocketFactory factory = ssl_context.getServerSocketFactory();
							
			this.m_ssl_server_socket = (javax.net.ssl.SSLServerSocket)factory.createServerSocket(0); //bind to any free port.									
			this.m_ssl_server_port = this.m_ssl_server_socket.getLocalPort();
			this.m_ssl_server_socket.setSoTimeout(0);			
			
			if(!this.m_client_cipher.equalsIgnoreCase(""))//$NON-NLS-1$
			{
				//try to set the cipher suite used communicating with the client.
				try
				{
					this.m_ssl_server_socket.setEnabledCipherSuites(new String[]{this.m_client_cipher});
				}
				catch(IllegalArgumentException iae)
				{
					if(this.m_debug_errors)
					{
						this.m_helper.toScreen("\n**************************************\n"											
											+TestEditorPlugin.getString("SSL_SERVER_THREAD_CLIENT_CIPHER_SUITE")+" \""+this.m_client_cipher+"\"."
											+"\n**************************************\n\n");																							
					}//if.
				}//try/catch.
			}//if.
			
			//if the server socket should ask for a client certificate
			//during the secure handshake.
			if(this.m_client_authentication)
			{
				this.m_ssl_server_socket.setNeedClientAuth(true);
			}//if.						
		}
		catch(SecurityException se)
		{
			throw (new HttpCollatorException(se));
		}		
		catch(SocketException se)
		{
			throw (new HttpCollatorException(se));
		}
		catch(IOException ioe)
		{
			throw (new HttpCollatorException(ioe));
		}		
		catch(KeyManagementException kme)
		{
			throw (new HttpCollatorException(kme));
		}//try/catch.						
		
	}//function.
	
	
	/**
	 *	Open the properties and set the required data.
	 *
	 *	@throws HttpCollatorException		Error.
	 */
	private final void openPropertiesFile()throws HttpCollatorException
	{
		this.m_property_manager = new PropertyManager();
		
		//	DEBUG_PROPERTIES
								
		//	DEBUG
		//	DEBUG_ERRORS	
		
		//	CLIENT_AUTHENTICATION
		
		//	SECURE_CIPHER_SUITE_CLIENT
		
		//	SECURE_ALGORITHM		
		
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
		
		String client_auth = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.CLIENT_AUTHENTICATION);//$NON-NLS-1$ //$NON-NLS-2$
		if(client_auth != null)
		{
			if(client_auth.equalsIgnoreCase("ON"))//$NON-NLS-1$
			{
				this.m_client_authentication = true;																												
			}//if.
		}
		else
		{
			client_auth = "";//$NON-NLS-1$
		}//if/else.
		
		String client_cipher = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.SECURE_CIPHER_SUITE_CLIENT);//$NON-NLS-1$ //$NON-NLS-2$
		if(client_cipher != null)
		{
			this.m_client_cipher = client_cipher;
		}//if.
		
		this.m_secure_algorithm = HttpHelper.m_DEFAULT_SECURE_ALGORITHM;
		String temp_sec_alg = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.SECURE_ALGORITHM);//$NON-NLS-1$ //$NON-NLS-2$				
		if(temp_sec_alg != null)
		{
			this.m_secure_algorithm = temp_sec_alg;
		}//if.
		
		if(debug_properties)
		{	
			this.m_helper.toScreen("CLIENT_AUTHENTICATION=\""+client_auth+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
			this.m_helper.toScreen("SECURE_CIPHER_SUITE_CLIENT=\""+this.m_client_cipher+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
			this.m_helper.toScreen("SECURE_ALGORITHM=\""+this.m_secure_algorithm+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$						
		}//if.
		
	}//function.
	
	
	/**
	 *	This will cause thread to die after the next connection is made.	 
	 */
	public void endThread()
	{
		this.m_end_thread = true;
		
	}//function.
	
	
	/**
	 *	The run method for this thread object.
	 */
	public final void run()
	{				
		try
		{
			for(;;)
			{
				if(this.m_debug)
				{
					String msg = "\n"+TestEditorPlugin.getString("SSL_SERVER_THREAD_WAITING_ON")+" \""
							+ InetAddress.getLocalHost().getHostName()
							+ ":" + this.m_ssl_server_port + "\".\n\n";

					this.m_helper.toScreen(msg);
				}//if.				
									
				//wait for connections.
				Socket client_ssl_socket = this.m_ssl_server_socket.accept();				
												
				//get the remote port.
				int remote_port = client_ssl_socket.getPort();																					
				
				((javax.net.ssl.SSLSocket)client_ssl_socket).addHandshakeCompletedListener(
								new SSLHandshakeEventHandler(
														remote_port, 
														SSLHandshakeEventHandler.m_CLIENT_TO_CAPTURE_PROXY,
														"(Client -> Proxy)",//$NON-NLS-1$
														this.m_key_boss,
														m_run_in_eclipse));
				
				client_ssl_socket.setSoTimeout(0);
				
				if(this.m_debug)
				{
					String msg2 = TestEditorPlugin.getString("SSL_SERVER_THREAD_MSG_GOT_CONNEC_FROM")+" \""
								+ client_ssl_socket.getInetAddress().getLocalHost().getHostName()
								+ "\"\n"
								+ "\t"+TestEditorPlugin.getString("SSL_SERVER_THREAD_MSG_GOT_CONNEC_FROM1")+" \""+client_ssl_socket.getLocalAddress().getHostName()
								+ ":" + client_ssl_socket.getLocalPort() + "\"\n"
								+ "\t"+TestEditorPlugin.getString("SSL_SERVER_THREAD_MSG_GOT_CONNEC_FROM2")+" \""+client_ssl_socket.getInetAddress().getHostName()
								+ ":" + client_ssl_socket.getPort() + "\"\n\n";
	
					this.m_helper.toScreen(msg2);
				}//if.
				
				if(this.m_end_thread)
				{
					//the thread has been set to end so break out of the loop.
					break;
				}//if.
				
				//get the remote port and store this ssl socket in the table.				
				
				synchronized(this.m_ssl_socket_map)
				{
					//if the same remote port is used more than once, that would mean
					//that port has become free.												
					this.m_ssl_socket_map.put( String.valueOf(remote_port), client_ssl_socket);				
					
				}//synchronized.
																						
			}//for.
			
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
	 *	Do cleanup.
	 */
	public final synchronized void cleanup()
	{				
		try
		{
			if(this.m_ssl_server_socket != null)
			{
				this.m_ssl_server_socket.close();
				this.m_ssl_server_socket = null;
			}//if.
		}
		catch(Throwable thr)
		{
			//so what.
		}//try/catch.
		
		try
		{
			this.m_ssl_socket_map = null;
		}
		catch(Throwable thr)
		{			
		}//try/catch.
		
	}//function.
	
	
	/**
	 *	This method will return the server side socket thus allowing the proxy
	 *	to read the encrypted data sent by the client.
	 *
	 *	@param key							The key used to get the ssl socket.
	 *	@return server_side_ssl_socket		The server side ssl socket.
	 *	@throws HttpCollatorException		Error!
	 */
	public final Socket getSSLServerSideSocket(int key)throws HttpCollatorException
	{
		try
		{
			synchronized(this.m_ssl_socket_map)
			{
				Socket server_side_ssl_socket = (Socket)this.m_ssl_socket_map.get(String.valueOf(key));
				return (server_side_ssl_socket);
			}//synchronized.
		}
		catch(Throwable thr)
		{
			throw (new HttpCollatorException(thr));
		}//try/catch.
		
	}//function.
	
	
	/**
	 *	Returns the SSL port the ssl server socket is listening on.
	 *
	 *	@return m_ssl_server_port		The SSL port.
	 */
	public final int getSSLPort()
	{
		return (this.m_ssl_server_port);
	}//function.			


}//class.