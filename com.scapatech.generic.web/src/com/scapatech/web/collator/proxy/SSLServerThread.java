package com.scapatech.web.collator.proxy;

import java.net.Socket;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HashMap;

import javax.net.ssl.KeyManager;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.TrustManager;

import com.scapatech.testeditor.properties.WebPropertyManager;
import com.scapatech.utils.logger.Logger;
import com.scapatech.web.collator.WebCollatorException;

/**
 *	This object is used to handle SSL connections via the "HttpProxyServer". 
 */
public final class SSLServerThread extends Thread
{
	public static final String NAME = SSLServerThread.class.getSimpleName();
	
	Logger logger;
	
	WebProperties webProperties;
	
	private PropertyManager m_property_manager = null;
	
	private SSLServerSocket m_ssl_server_socket = null;
	
	private int m_ssl_server_port = -1;
	
	private HashMap<String, Socket> m_ssl_socket_map = null;		
	
	private boolean m_end_thread = false;		
	
	//these are used to manage keys/certificates.
	private KeyBoss m_key_boss = null;
	private TrustedCertificateBoss m_trust_boss = null;	
	
	private boolean m_client_authentication = false;

	private String m_client_cipher = "";//$NON-NLS-1$
	private String m_secure_algorithm = "";//$NON-NLS-1$
	
	public SSLServerThread(Logger logger, WebProperties webProperties)throws WebCollatorException
	{	
		super(SSLServerThread.class.getSimpleName());
		
		this.logger = logger;
		
		this.webProperties = webProperties;
		
		// Note that this instance of "TrustedCertificateBoss" will not only have a table containing certificates stored using "alias" and "DN" (not for 'fake'),
		// but also ones stored using a "port number" as a key. this is to allow the correct alias (and therefore the correct "PrivateKey") to be used during capture of a secure site.
		
		this.m_key_boss = new KeyBoss(logger, webProperties);
		this.m_trust_boss = new TrustedCertificateBoss(logger, webProperties);
		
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
		return m_key_boss;
	}
	
	
	/**
	 *	Initialize the the thread.
	 *
	 *	@throws WebCollatorException		Error.
	 */
	private final void init() throws WebCollatorException
	{				
		// Start the "SSLServerSocket" and add the accepted "Socket"'s to a list using the remote port number as a key. 
		// This will allow each "ConnectionThread" to get a handle to both sides of a socket without the need for multiple instances of a "SSLServerSocket".				 		
		
		String methodDesc = getClass().getSimpleName() + ".init";
		
		try
		{
			m_ssl_socket_map = new HashMap<String, Socket>(16, 0.75f);	// This HashMap will store the accepted sockets using the remote port number as the key.			
			
			SSLContext ssl_context = null;
			
			try
			{ 					
				ssl_context = SSLContext.getInstance(this.m_secure_algorithm);
				
				logger.verbose(methodDesc, WebProxyPresentationStrings.get("SSL_SERVER_THREAD_USE_SEC_ALGORITHM") + " '" + m_secure_algorithm + "'");
			}
			catch(NoSuchAlgorithmException nsae)
			{
				logger.warning(methodDesc, nsae.getClass().getSimpleName() + " (" + nsae.getMessage() + ") getting " + SSLContext.class.getSimpleName() + " instance with secure algorithm '" + m_secure_algorithm + " - Trying with default algorithm(s)...");
				
				//TODO may need to review list - try to use one of the default algorithms.
				String[] algs = new String[]{"TLS", "TLSv1", "SSL", "SSLv3"};
				
				for(int a=0; a<algs.length; a++)
				{
					try
					{	
						ssl_context = SSLContext.getInstance(algs[a]);
						
						logger.verbose(methodDesc, WebProxyPresentationStrings.get("SSL_SERVER_THREAD_USE_SEC_ALGORITHM") + " '" + algs[a] + "'");
						
						break;	// It worked. Just break.
					}
					catch(NoSuchAlgorithmException nsae2)
					{
						if(a >= (algs.length - 1))
							throw new WebCollatorException(WebProxyPresentationStrings.get("SSL_SERVER_THREAD_ERR_MSG_NO_SEC_ALGO"));	// If this point is reached then the named secure algorithm and all the default ones have not worked.
					}										
				}
			}
			

			ssl_context.init(new KeyManager[]{m_key_boss}, new TrustManager[]{m_trust_boss}, new SecureRandom());
			
			SSLServerSocketFactory factory = ssl_context.getServerSocketFactory();
							
			m_ssl_server_socket = (SSLServerSocket)factory.createServerSocket(0); //bind to any free port.									
			m_ssl_server_port = m_ssl_server_socket.getLocalPort();
			m_ssl_server_socket.setSoTimeout(0);			
			
			if(!m_client_cipher.equalsIgnoreCase(""))
				try
				{
					m_ssl_server_socket.setEnabledCipherSuites(new String[]{m_client_cipher});	// Set the cipher suite used communicating with the client.
				}
				catch(IllegalArgumentException iae)
				{
					logger.warning(methodDesc, WebProxyPresentationStrings.get("SSL_SERVER_THREAD_CLIENT_CIPHER_SUITE") + "'" + m_client_cipher + "'");
				}
			
			// if the server socket should ask for a client certificate during the secure handshake.
			if(m_client_authentication)
				m_ssl_server_socket.setNeedClientAuth(true);
		}
		catch(Exception e)
		{
			throw e instanceof WebCollatorException ? (WebCollatorException)e : new WebCollatorException(e);
		}		
	}
	
	
	/**
	 *	Open the properties and set the required data.
	 *
	 *	@throws WebCollatorException		Error.
	 */
	private final void openPropertiesFile()throws WebCollatorException
	{
		this.m_property_manager = new PropertyManager(webProperties);
		
		//	CLIENT_AUTHENTICATION
		String client_auth = this.m_property_manager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.CLIENT_AUTHENTICATION);
		if(client_auth != null && client_auth.equalsIgnoreCase("ON"))
			m_client_authentication = true;																												
		
		//	SECURE_CIPHER_SUITE_CLIENT
		String client_cipher = this.m_property_manager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.SECURE_CIPHER_SUITE_CLIENT);
		if(client_cipher != null)
			this.m_client_cipher = client_cipher;
		
		//	SECURE_ALGORITHM		
		m_secure_algorithm = WebHelperCertificates.m_DEFAULT_SECURE_ALGORITHM;
		String temp_sec_alg = this.m_property_manager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.SECURE_ALGORITHM);				
		if(temp_sec_alg != null)
			this.m_secure_algorithm = temp_sec_alg;
	}
	
	
	/**
	 *	This will cause thread to die after the next connection is made.	 
	 */
	public void endThread()
	{
		m_end_thread = true;
	}
	
	
	/**
	 *	The run method for this thread object.
	 */
	public final void run()
	{		
		String methodDesc = getClass().getSimpleName() + ".run";
		
		try
		{
			logger.log(methodDesc, WebProxyPresentationStrings.SSCP_DESC + " (" + WebProxyPresentationStrings.SSCP_ACRON + ") started - Waiting for secure connection requests on port " + m_ssl_server_port + " (" + WebHelperIO.describeServerSocket(m_ssl_server_socket, WebProxyPresentationStrings.SSCP_ACRON) + ")");
								
			for(;;)
			{
				Socket clientSSLSocket = m_ssl_server_socket.accept();	// Wait for connections...				
												
				int remotePort = clientSSLSocket.getPort();
				
				logger.log(methodDesc, "Received secure connection request - New secure connection (" + WebHelperIO.describeSocketConnection(clientSSLSocket, WebHelperIO.LOCAL_PORT_SSCP, m_ssl_server_port) + ")");
				
				((SSLSocket)clientSSLSocket).addHandshakeCompletedListener(new SSLHandshakeEventHandler(logger, m_key_boss, WebHelperIO.describeSocketConnection(clientSSLSocket, WebHelperIO.LOCAL_PORT_SSCP, m_ssl_server_port)));
				
				clientSSLSocket.setSoTimeout(0);
				
				if(m_end_thread)
					break;	// The thread has been set to end so break out of the loop.

				synchronized(m_ssl_socket_map)
				{
					// If the same remote port is used more than once, that would mean that port has become free. (NS - Really, what about on different hosts?)
					m_ssl_socket_map.put(String.valueOf(remotePort), clientSSLSocket);				
				}
			}
		}
		catch(Throwable thr)
		{
			logger.log(methodDesc, "Terminating due to " + thr.getClass().getSimpleName() + "(" + thr.getMessage() + ")");
		}
		
		cleanup();
	}
	
	void awaitSecureConnectionLock(String methodDesc, ConnectionThread connectionThread, String fakeCertificateAlias) throws InterruptedException
	{
		int i=0;
		long sleep = 25;
		
		long start = System.currentTimeMillis();
		
		// One connection at the time
		while(!(m_key_boss.requestLock((fakeCertificateAlias), connectionThread)))	// Loop until the lock request is granted.
		{
			// We only log anything on the first iteration
			//
			// We also slightly increase the little sleep in the loop (up from 10ms to 100ms) as time elapses as there's 
			// no real need to check quite so frequently once it becomes clear we're gonna have a few seconds wait.
			
			if (i == 0)
				logger.debug(methodDesc, "Waiting for " + m_key_boss.getClass().getSimpleName() + " lock...");
			else if (i == 10)
				sleep = 50;
			else if (i == 20)
				sleep = 100;
			
			Thread.sleep(sleep);
			
			i++;
		}
		
		logger.debug(methodDesc, "Got " + m_key_boss.getClass().getSimpleName() + " lock" + (i>0 ? (" after " + (System.currentTimeMillis() - start) + " ms)") : ""));
	}
	
	boolean releaseSecureConnectionLock(String methodDesc, ConnectionThread connectionThread)
	{
		boolean released = false;
		
		if((released = (m_key_boss.getLocked() && m_key_boss.getLocker().equals(connectionThread))))
		{
			m_key_boss.removeLock(logger, methodDesc);
			
			logger.debug(methodDesc, "Released " + m_key_boss.getClass().getSimpleName() + " lock");
		}
		
		return released;
	}
	
	/**
	 *	Do cleanup.
	 */
	public final synchronized void cleanup()
	{	
		String methodDesc = getClass().getSimpleName() + ".cleanup";
		
		if(m_ssl_server_socket != null)
		{
			try
			{
				String sockDesc = WebHelperIO.describeServerSocket(m_ssl_server_socket, WebProxyPresentationStrings.SSCP_ACRON);
				
				m_ssl_server_socket.close();
				
				logger.debug(methodDesc, "Closed secure server socket (" + sockDesc + ")");
			}
			catch(Throwable ignore){}
			
			m_ssl_server_socket = null;
		}
		
		m_ssl_socket_map = null;
		
		logger.debug(methodDesc, "Completed");
	}
	
	
	/**
	 *	This method will return the server side socket thus allowing the proxy
	 *	to read the encrypted data sent by the client.
	 *
	 *	@param key							The key used to get the ssl socket.
	 *	@return server_side_ssl_socket		The server side ssl socket.
	 *	@throws WebCollatorException		Error!
	 */
	public final Socket getSSLServerSideSocket(int key)throws WebCollatorException
	{
		try
		{
			synchronized(m_ssl_socket_map)
			{
				return m_ssl_socket_map.get(String.valueOf(key));
			}
		}
		catch(Throwable thr)
		{
			throw new WebCollatorException(thr);
		}
	}
	
	
	/**
	 *	Returns the SSL port the ssl server socket is listening on.
	 *
	 *	@return m_ssl_server_port		The SSL port.
	 */
	public final int getSSLPort()
	{
		return m_ssl_server_port;
	}			
}