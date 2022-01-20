package com.scapatech.collator.http_1_1;

import java.security.*;
import java.util.*;

import com.scapatech.testeditor.properties.HTTPPropertyManager;

/**
 *	This object is used to get server certificates.
 *
 *	@author		Steven McGovern.
 *	@version	3.0, 11/18/03
 */
public final class TempTrustManager
								implements com.sun.net.ssl.X509TrustManager
{
	private PropertyManager m_property_manager = null;					

	private String m_ca_certs_file = "";//$NON-NLS-1$
	private String m_ca_certs_pwd = "";//$NON-NLS-1$
	private String m_ca_certs_type = "";//$NON-NLS-1$
	
	private boolean m_debug = false;
	private boolean m_debug_errors = false;
	
	private java.security.cert.X509Certificate m_server_cert = null;
	
	private HttpHelper m_helper = null;


	/**
	 *	Constructor.
	 *
	 *	@throws HttpCollatorException		Error.
	 */	
	public TempTrustManager()throws HttpCollatorException
	{
		this.m_helper = new HttpHelper();
							
		openPropertiesFile();							
	}//constructor.
	
	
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
		
		this.m_ca_certs_file = HttpHelper.m_DEFAULT_KEYSTORE_CACERTS;		
		String temp_a = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.KEYSTORE_CACERTS);//$NON-NLS-1$ //$NON-NLS-2$
		if(temp_a != null)
		{
			this.m_ca_certs_file = temp_a;
		}//if.
		
		this.m_ca_certs_pwd = HttpHelper.m_DEFAULT_KEYSTORE_CACERTS_PASSWORD;
		String temp_b = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.KEYSTORE_CACERTS_PASSWORD);//$NON-NLS-1$ //$NON-NLS-2$
		if(temp_b != null)
		{
			this.m_ca_certs_pwd = temp_b;
		}//if.
		
		this.m_ca_certs_type = HttpHelper.m_DEFAULT_KEYSTORE_CACERTS_TYPE;		
		String temp_c = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.KEYSTORE_CACERTS_TYPE);//$NON-NLS-1$ //$NON-NLS-2$
		if(temp_c != null)
		{
			this.m_ca_certs_type = temp_c;
		}//if.				
									
		if(debug_properties)
		{												
			this.m_helper.toScreen("KEYSTORE_CACERTS=\""+this.m_ca_certs_file+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
			this.m_helper.toScreen("KEYSTORE_CACERTS_PASSWORD=\""+this.m_ca_certs_pwd+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
			this.m_helper.toScreen("KEYSTORE_CACERTS_TYPE=\""+this.m_ca_certs_type+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
		}//if.
		
	}//function.		
	
	
	/**
	 *	Authenticate the client.
	 *
	 *	@param cert_chain		Certificate chain from client.
	 *	@return rtn				True if trusted.
	 */
	public final boolean isClientTrusted(java.security.cert.X509Certificate[] cert_chain)															
	{																			
		boolean rtn = true;
		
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
		boolean rtn = true;
		
		//just store the certificate.
		if(cert_chain != null)
		{
			if(((int)cert_chain.length) > ((int)0))
			{
				this.m_server_cert = cert_chain[0];
			}//if.
		}//if.
		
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
	 *	Returns the server certificate.
	 *	 
	 *	@return rtn		The server certificate.
	 */
	public final java.security.cert.X509Certificate getServerCertificate()
	{								
		java.security.cert.X509Certificate rtn = this.m_server_cert;
												
		return (rtn);
								
	}//function.
	
		
}//class.