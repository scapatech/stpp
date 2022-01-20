package com.scapatech.web.collator.proxy;

import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.cert.CertificateParsingException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import javax.net.ssl.X509TrustManager;

import com.scapatech.testeditor.properties.WebPropertyManager;
import com.scapatech.utils.logger.BaseFormattedLogger;
import com.scapatech.utils.logger.Logger;
import com.scapatech.web.collator.WebCollatorException;

/**
 *	This object will handle certificate authentication. All the entries in
 *	the table come from the key store which is updated at runtime via
 *	calls to "refreshTrustedTable()".
 *
 *	@author		Steven McGovern.
 *	@version	3.0, 11/24/03
 */
public final class TrustedCertificateBoss implements X509TrustManager
{
	Logger logger;
	
	private WebHelperCertificates webHelper = null;
	private PropertyManager propertyManager = null;		
	private WebProperties webProperties = null;
	//private HashMap<String, X509Certificate> trustedCertificates = null;
	
	private String keyStoreFile	= WebHelperCertificates.m_DEFAULT_KEYSTORE;
	private String keyStorePwd	= WebHelperCertificates.m_DEFAULT_KEYSTORE_PASSWORD;
	private String keyStoreType	= WebHelperCertificates.m_DEFAULT_KEYSTORE_TYPE;
	//private String cacertsFile	= WebHelper.m_DEFAULT_KEYSTORE_CACERTS;
	//private String cacertsPwd	= WebHelper.m_DEFAULT_KEYSTORE_CACERTS_PASSWORD;
	//private String cacertsType	= WebHelper.m_DEFAULT_KEYSTORE_CACERTS_TYPE;	
	
	private boolean debug = false;
	private boolean debugErrors = false;

	public TrustedCertificateBoss(Logger logger, WebProperties webProperties) throws WebCollatorException
	{				
		this.logger = logger;
		
		this.webProperties = webProperties;
		
		webHelper = new WebHelperCertificates(webProperties);
		//trustedCertificates = new HashMap<String, X509Certificate>(16, 0.75f);												
		
		openPropertiesFile();				
		//refreshTrustedCertificatesFromKeyStore();			
	}

	/**
	 *	Open the properties and set the required data.
	 *
	 *	@throws WebCollatorException		Error.
	 */
	private final void openPropertiesFile() throws WebCollatorException
	{		
		//propertyManager = new PropertyManager();
		propertyManager = new PropertyManager(webProperties);

		String propertyValue = propertyManager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.DEBUG_PROPERTIES);
		boolean debug_properties = propertyValue != null && propertyValue.equalsIgnoreCase("ON");
		if (debug_properties)
			WebProxyServer.toScreen("DEBUG_PROPERTIES=\"" + propertyValue + "\" ("+ getClass().getName()+ ")\n");
		
		propertyValue = propertyManager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.DEBUG);
		debug = propertyValue != null && propertyValue.equalsIgnoreCase("ON");
		if (debug_properties)
			WebProxyServer.toScreen("DEBUG=\"" + propertyValue + "\" (" + getClass().getName() + ")\n");
		
		propertyValue = propertyManager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.DEBUG_ERRORS);
		debugErrors = propertyValue != null && propertyValue.equalsIgnoreCase("ON");
		if (debug_properties)
			WebProxyServer.toScreen("DEBUG_ERRORS=\"" + propertyValue + "\" (" + getClass().getName() + ")\n");
		
		propertyValue = propertyManager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.KEYSTORE);
		keyStoreFile = propertyValue != null ? propertyValue : keyStoreFile;
		
		propertyValue = propertyManager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.KEYSTORE_PASSWORD);
		keyStorePwd = propertyValue != null ? propertyValue : keyStorePwd;

		propertyValue = propertyManager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.KEYSTORE_TYPE);
		keyStoreType = propertyValue != null ? propertyValue : keyStoreType;
		/*
		propertyValue = propertyManager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.KEYSTORE_CACERTS);
		cacertsFile = propertyValue != null ? propertyValue :cacertsFile;
		
		propertyValue = propertyManager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.KEYSTORE_CACERTS_PASSWORD);
		cacertsPwd = propertyValue != null ? propertyValue : cacertsPwd;
		
		propertyValue = propertyManager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.KEYSTORE_CACERTS_TYPE);
		cacertsType = propertyValue != null ? propertyValue : cacertsType;*/
		
		if(debug_properties)
		{												
			WebProxyServer.toScreen("KEYSTORE=\"" + keyStoreFile + "\" (" + getClass().getName() + ")\n");
			WebProxyServer.toScreen("KEYSTORE_PASSWORD=\"" + keyStorePwd + "\" (" + getClass().getName() + ")\n");
			WebProxyServer.toScreen("KEYSTORE_TYPE=\"" + keyStoreType + "\" (" + getClass().getName() + ")\n");
			
			//WebProxyServer.toScreen("KEYSTORE_CACERTS=\"" + cacertsFile + "\" (" + getClass().getName() + ")\n");
			//WebProxyServer.toScreen("KEYSTORE_CACERTS_PASSWORD=\"" + cacertsPwd + "\" (" + getClass().getName() + ")\n");
			//WebProxyServer.toScreen("KEYSTORE_CACERTS_TYPE=\"" + cacertsType + "\" (" + getClass().getName() + ")\n");
		}
	}
	
	/**
	 *	Create/Refresh the list of trusted certificates.
	 *
	 *	@throws WebCollatorException		Error.
	 */	 	 
	/*
	private final void refreshTrustedCertificatesFromKeyStore() throws WebCollatorException
	{												
		try
		{							
			KeyStore keyStore = webHelper.getKeyStore(keyStoreFile, keyStoreType, keyStorePwd);
			
			Enumeration<String> aliases = keyStore.aliases();
			
			if(aliases != null)
			{
				while(aliases.hasMoreElements())
				{										
					String alias = aliases.nextElement().toLowerCase();					
					trustedCertificates.put(alias, (X509Certificate)keyStore.getCertificate(alias));																					
				}
			}			
		}
		catch(KeyStoreException kse)
		{
			throw (new WebCollatorException(kse));
		}
	}	
	*/	
	public final void checkClientTrusted(X509Certificate[] cert_chain, String authType)
	{	
		isClientTrusted(cert_chain);
	}
	/**
	 *	Authenticate the client.
	 *
	 *	@param cert_chain		Certificate chain from client.
	 *	@return rtn				True if trusted.	 
	 */
	public final boolean isClientTrusted(X509Certificate[] cert_chain)
	{			
		String methodDesc = getClass().getSimpleName() + "::isClientTrusted";
		boolean rtn = false;
		
		try
		{
			if (cert_chain != null && cert_chain.length > 0 && !isTrusted(cert_chain))
			{
				try
				{										
					KeyStore keyStore = webHelper.getKeyStore(keyStoreFile, keyStoreType, keyStorePwd);								
		
					String alias = webHelper.getSubjectCN((X509Certificate)cert_chain[0]);
		
					if(keyStore.containsAlias(alias))				// Check if the default alias name is already in the key store.
						alias = webHelper.getUniqueAlias(keyStore,alias);	// If it is we need to add a unique key to the alias.								
					
					webHelper.addKeyStoreEntry(methodDesc, logger, cert_chain[0], alias, keyStoreFile, keyStoreType, keyStorePwd);	// Add to key store.
							
					rtn = true;
				}
				catch(Throwable thr)
				{
					if(debugErrors)
						thr.printStackTrace();
				}
			}
		}
		catch(WebCollatorException hce)
		{
			if(debugErrors)
				hce.printStackTrace();
		}
		
		return rtn;
	}
	
	public final void checkServerTrusted(X509Certificate[] cert_chain, String authType){
		isServerTrusted(cert_chain);
	}
	
	/**
	 *	Authenticate the server.
	 *
	 *	@param cert_chain		Certificate chain from server.
	 *	@return rtn				True if trusted.
	 */
	public final boolean isServerTrusted(X509Certificate[] cert_chain)
	{															
		boolean rtn = false;
		
		try
		{
			rtn = isTrusted(cert_chain);
		}
		catch(WebCollatorException hce)
		{
			if(debugErrors)
				hce.printStackTrace();
		}
										
		return rtn;
	}
	
	
	/**
	 *	Get a list of the accepted CAs.
	 *
	 *	@return rtn			Array of Certificate Authority (CA) certificates which
	 *						are trusted for authenticating peers.
	 */
	public final X509Certificate[] getAcceptedIssuers()
	{												
		X509Certificate[] rtn = new X509Certificate[0];
		//we never validate certificates only check if they are present
		/*try
		{			
			List<X509Certificate>certificatesList = new ArrayList<X509Certificate>();
			
			KeyStore keystore = webHelper.getKeyStore(cacertsFile, cacertsType, cacertsPwd);
			
			Enumeration<String> aliases = keystore.aliases();
			if(aliases != null)
				while(aliases.hasMoreElements())
					certificatesList.add((X509Certificate)keystore.getCertificate(aliases.nextElement()));
			
			rtn = certificatesList.toArray(rtn);
		}				
		catch(WebCollatorException hce)
		{
			if(debugErrors)
				hce.printStackTrace();
		}
		catch(KeyStoreException kse)
		{
			if(debugErrors)
				kse.printStackTrace();
		}*/

		return rtn;
	}
	
	/**
	 *	This function will authenticate the client/server certificate.
	 *	If certificate is in the key store we trust it.
	 *	 
	 *	@param cert_chain		Certificate chain from client/server.	 	
	 */
	private final boolean isTrusted(X509Certificate[] cert_chain) throws WebCollatorException
	{								
		boolean rtn = false;
				
		if (cert_chain != null && cert_chain.length > 0)
		{
			try
			{
				rtn = webHelper.getKeyStore(keyStoreFile, keyStoreType, keyStorePwd).getCertificateAlias(cert_chain[0]) != null;
			}
			catch (KeyStoreException e)
			{
				throw new WebCollatorException(e);
			}

			/*
			Enumeration<String> aliases = keyStore.aliases();
			
			if(aliases != null)
			{
				while(aliases.hasMoreElements() && !rtn)
					rtn = ((X509Certificate)keyStore.getCertificate(aliases.nextElement().toLowerCase()).equals(cert_chain[0]);
				{										
					String alias = aliases.nextElement().toLowerCase();					
					trustedCertificates.put(alias, (X509Certificate)keyStore.getCertificate(alias));																					
				}
			}			
			
			refreshTrustedCertificatesFromKeyStore();
			
			Iterator<String> aliases = trustedCertificates.keySet().iterator();
			while(aliases.hasNext() && !rtn)
				rtn = trustedCertificates.get(aliases.next()).equals(cert_chain[0]);
			*/
		}
		
		return rtn;
	}
								
	
	/**
	 *	Returns the server certificate for the given key or null if there isn't
	 *	one in the table.
	 *
	 *	@param key		The key.
	 *	@return rtn		The server certificate.
	 *	@throws WebCollatorException		Error.
	 */
	public final X509Certificate getServerCertificate(String alias) throws WebCollatorException
	{							
		X509Certificate certificate = null;
		
		try
		{
			KeyStore keyStore = webHelper.getKeyStore(keyStoreFile, keyStoreType, keyStorePwd);
			if (keyStore.containsAlias(alias)){
				certificate = (X509Certificate)keyStore.getCertificate(alias);
				//logger.log("TrustedCertificateBoss", "found alias " + alias);
			}
/*			
			Enumeration<String> aliases = keyStore.aliases();
			
			if(aliases != null)
			{
				while(aliases.hasMoreElements() && certificate == null)
				{
					String alias = aliases.nextElement().toLowerCase();
					
					if (alias.equalsIgnoreCase(key))
					{
						certificate = (X509Certificate)keyStore.getCertificate(alias);
					}
					else
					{
						*//*
						X509Certificate candidate = (X509Certificate)keyStore.getCertificate(alias);
						
						try
						{
							Collection<List<?>> c = candidate.getSubjectAlternativeNames();
							
							if (c != null && c.size() > 0)
							{
								Iterator<List<?>> sans = c.iterator();
							
								while (sans.hasNext())
									if (sans.next().get(1).toString().equalsIgnoreCase(key))
										certificate = candidate;
							}
						}
						catch (CertificateParsingException e){}
						*//* 
					}
				}
			}	*/		
		}
		catch (KeyStoreException e)
		{
			throw new WebCollatorException(e);
		}

		return certificate;			
	}
}