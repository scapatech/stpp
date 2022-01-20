package com.scapatech.collator.http_1_1;

import java.security.*;
import java.util.*;

import com.scapatech.testeditor.properties.HTTPPropertyManager;

/**
 *	This object will handle certificate authentication. All the entries in
 *	the table come from the key store which is updated at runtime via
 *	calls to "refreshTrustedTable()".
 *
 *	@author		Steven McGovern.
 *	@version	3.0, 11/24/03
 */
public final class TrustedCertificateBoss
								implements com.sun.net.ssl.X509TrustManager
{
	private PropertyManager m_property_manager = null;		
		
	private String m_key_store_file = "";//$NON-NLS-1$
	private String m_key_store_pwd = "";//$NON-NLS-1$
	private String m_key_store_type = "";//$NON-NLS-1$
	private String m_ca_certs_file = "";//$NON-NLS-1$
	private String m_ca_certs_pwd = "";//$NON-NLS-1$
	private String m_ca_certs_type = "";//$NON-NLS-1$	
	
	private HashMap m_trusted_map = null;			
	
	private boolean m_debug = false;
	private boolean m_debug_errors = false;

	private HttpHelper m_helper = null;


	/**
	 *	Constructor.
	 *
	 *	@throws HttpCollatorException		Error.
	 */	
	public TrustedCertificateBoss()throws HttpCollatorException
	{				
		this.m_helper = new HttpHelper();
		this.m_trusted_map = new HashMap(16, 0.75f);												
		
		openPropertiesFile();				
		refreshTrustedTable();			
	}//constructor.
	
	public TrustedCertificateBoss(boolean run_in_eclipse)throws HttpCollatorException
	{				
		this.m_helper = new HttpHelper(run_in_eclipse);
		this.m_trusted_map = new HashMap(16, 0.75f);												
		
		openPropertiesFile();				
		refreshTrustedTable();			
	}
	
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
				
		//	KEYSTORE
		//	KEYSTORE_PASSWORD
		//	KEYSTORE_TYPE
		
		//	KEYSTORE_CACERTS
		//	KEYSTORE_CACERTS_PASSWORD
		//	KEYSTORE_CACERTS_TYPE				
		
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
		
		this.m_ca_certs_file = HttpHelper.m_DEFAULT_KEYSTORE_CACERTS;		
		String temp_d = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.KEYSTORE_CACERTS);//$NON-NLS-1$ //$NON-NLS-2$
		if(temp_d != null)
		{
			this.m_ca_certs_file = temp_d;
		}//if.
		
		this.m_ca_certs_pwd = HttpHelper.m_DEFAULT_KEYSTORE_CACERTS_PASSWORD;
		String temp_e = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.KEYSTORE_CACERTS_PASSWORD);//$NON-NLS-1$ //$NON-NLS-2$
		if(temp_e != null)
		{
			this.m_ca_certs_pwd = temp_e;
		}//if.
		
		this.m_ca_certs_type = HttpHelper.m_DEFAULT_KEYSTORE_CACERTS_TYPE;		
		String temp_f = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.KEYSTORE_CACERTS_TYPE);//$NON-NLS-1$ //$NON-NLS-2$
		if(temp_f != null)
		{
			this.m_ca_certs_type = temp_f;
		}//if.				
					
		if(debug_properties)
		{												
			this.m_helper.toScreen("KEYSTORE=\""+this.m_key_store_file+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
			this.m_helper.toScreen("KEYSTORE_PASSWORD=\""+this.m_key_store_pwd+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
			this.m_helper.toScreen("KEYSTORE_TYPE=\""+this.m_key_store_type+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
			
			this.m_helper.toScreen("KEYSTORE_CACERTS=\""+this.m_ca_certs_file+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
			this.m_helper.toScreen("KEYSTORE_CACERTS_PASSWORD=\""+this.m_ca_certs_pwd+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
			this.m_helper.toScreen("KEYSTORE_CACERTS_TYPE=\""+this.m_ca_certs_type+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
		}//if.
			
	}//function.
	
	
	/**
	 *	Create/Refresh the list of trusted certificates.
	 *
	 *	@throws HttpCollatorException		Error.
	 */	 	 
	private final void refreshTrustedTable()throws HttpCollatorException
	{												
		try
		{							
			//load all the trusted certificates entries and store in table.			
			KeyStore key_store = this.m_helper.getKeyStore(this.m_key_store_file,
														this.m_key_store_type,
														this.m_key_store_pwd);
			Enumeration enumeration = key_store.aliases();
			if(enumeration != null)
			{
				while(enumeration.hasMoreElements())
				{										
					String alias = (String)enumeration.nextElement();					
	
					//make sure the "alias" is in lower case.										
					alias = alias.toLowerCase();
															
					//add the certificate to the table using the alias as the key.
					java.security.cert.X509Certificate cert = 
									(java.security.cert.X509Certificate)key_store.getCertificate(alias);										
					
					//if an entry in the table has the same key, just replace it.
					this.m_trusted_map.put(alias, cert);																					
					
				}//while.
			}//if.			
		}
		catch(KeyStoreException kse)
		{
			throw (new HttpCollatorException(kse));
		}//try/catch.
					
	}//function.		
	
	
	/**
	 *	Authenticate the client.
	 *
	 *	@param cert_chain		Certificate chain from client.
	 *	@return rtn				True if trusted.	 
	 */
	public final boolean isClientTrusted(java.security.cert.X509Certificate[] cert_chain)
	{															
		boolean rtn = false;
		
		try
		{
			rtn = isTrusted(cert_chain);
		}
		catch(HttpCollatorException hce)
		{
			if(this.m_debug_errors)
			{
				hce.printStackTrace();
			}//if.
			
		}//try/catch.
		
		//if the client certificate is not in the key store, just add it.
		if(!rtn)
		{
			if(cert_chain == null)
			{
				rtn = false;
				return (rtn);
			}//if.
			
			if( ((int)cert_chain.length) == ((int)0) )
			{
				rtn = false;
				return (rtn);
			}//if.
			
			try
			{										
				KeyStore key_store = this.m_helper.getKeyStore(this.m_key_store_file,
															   this.m_key_store_type,
															   this.m_key_store_pwd);								
	
				//add it to the key store.
				String new_alias_name = 
						this.m_helper.getDefaultCertificateName(cert_chain[0],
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
				this.m_helper.addKeyStoreEntry(cert_chain[0],
											new_alias_name,
											this.m_key_store_file,
											this.m_key_store_type,
											this.m_key_store_pwd);
						
				rtn = true;
				return (rtn);
			}
			catch(Throwable thr)
			{
				if(this.m_debug_errors)
				{
					thr.printStackTrace();
				}//if.
				
			}//try/catch.
			
		}//if.				
				
		return (rtn);
		
	}//function.
	
	
	/**
	 *	Authenticate the server.
	 *
	 *	@param cert_chain		Certificate chain from server.
	 *	@return rtn				True if trusted.
	 */
	public final boolean isServerTrusted(java.security.cert.X509Certificate[] cert_chain)
	{															
		boolean rtn = false;
		
		try
		{
			rtn = isTrusted(cert_chain);
		}
		catch(HttpCollatorException hce)
		{
			if(this.m_debug_errors)
			{
				hce.printStackTrace();
			}//if.
			
		}//try/catch.
										
		return (rtn);
										
	}//function.
	
	
	/**
	 *	Get a list of the accepted CAs.
	 *
	 *	@return rtn			Array of Certificate Authority (CA) certificates which
	 *						are trusted for authenticating peers.
	 */
	public final java.security.cert.X509Certificate[] getAcceptedIssuers()
	{												
		java.security.cert.X509Certificate[] rtn = new java.security.cert.X509Certificate[0];
		
		//try to read the cacerts key store.
		try
		{			
			KeyStore keystore = this.m_helper.getKeyStore(this.m_ca_certs_file,
													   this.m_ca_certs_type,
													   this.m_ca_certs_pwd);
			
			//load all the trusted certificates entries and store in table.
			Enumeration enumeration = keystore.aliases();
			ArrayList list = new ArrayList();
			if(enumeration != null)
			{
				while(enumeration.hasMoreElements())
				{					
					String alias = (String)enumeration.nextElement();					
	
					java.security.cert.Certificate cert = keystore.getCertificate(alias);					
					
					list.add(cert);
				}//while.
			}//if.
			
			if(list.size() > 0)
			{												
				rtn = new java.security.cert.X509Certificate[list.size()];
				for(int a=0; (((int)a)<((int)list.size())); ++a)
				{
					rtn[a] = (java.security.cert.X509Certificate)list.get(a);
				}//for.
				
				return (rtn);
			}//if.						
		}				
		catch(HttpCollatorException hce)
		{
			if(this.m_debug_errors)
			{
				hce.printStackTrace();
			}//if.
									
		}
		catch(KeyStoreException kse)
		{
			if(this.m_debug_errors)
			{
				kse.printStackTrace();
			}//if.
									
		}//try/catch.
		
		rtn = new java.security.cert.X509Certificate[0];
		return (rtn);
		
	}//function.
	
	
	/**
	 *	This function will authenticate the client/server certificate.
	 *	 
	 *	@param cert_chain		Certificate chain from client/server.	 	
	 */
	private final boolean isTrusted(java.security.cert.X509Certificate[] cert_chain)
															throws HttpCollatorException
	{								
		boolean rtn = false;
				
		if(cert_chain == null)
		{
			rtn = false;
			return (rtn);
		}///if.
		
		if(((int)cert_chain.length) == ((int)0))
		{
			rtn = false;
			return (rtn);
		}//if.		
		
		refreshTrustedTable();
		
		//get the root certificate from the chain.
		java.security.cert.X509Certificate root_cert = cert_chain[0];
		
		//check if the certificate is in the table of trusted certificates.						
		Set keys = this.m_trusted_map.keySet();
		Iterator iters = keys.iterator();			
		while(iters.hasNext())
		{
			java.security.cert.X509Certificate check_cert = 
					(java.security.cert.X509Certificate)
						this.m_trusted_map.get((String)iters.next());
						
			if(check_cert.equals(root_cert))
			{																								
				//match.
				rtn = true;
				return (rtn);
			}//if.
		}//for.						
		
		rtn = false;
		return (rtn);
		
	}//function.
								
	
	/**
	 *	Returns the server certificate for the given key or null if there isn't
	 *	one in the table.
	 *
	 *	@param key		The key.
	 *	@return rtn		The server certificate.
	 *	@throws HttpCollatorException		Error.
	 */
	public final java.security.cert.X509Certificate getServerCertificate(String key)
																		throws HttpCollatorException
	{								
		java.security.cert.X509Certificate rtn = null;		
									
		refreshTrustedTable();
													
		//make sure the "key" is in lower case.
		key = key.toLowerCase();
	
		rtn = (java.security.cert.X509Certificate)
								this.m_trusted_map.get(key);			
								
		return (rtn);
								
	}//function.
	
		
}//class.