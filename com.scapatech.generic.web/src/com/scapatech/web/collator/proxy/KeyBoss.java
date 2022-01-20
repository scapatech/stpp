package com.scapatech.web.collator.proxy;

import java.io.File;
import java.net.Socket;
import java.security.Key;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.Principal;
import java.security.PrivateKey;
import java.security.UnrecoverableKeyException;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Enumeration;

import javax.net.ssl.SSLEngine;
import javax.net.ssl.X509ExtendedKeyManager;

import com.scapatech.testeditor.properties.WebPropertyManager;
import com.scapatech.utils.logger.Logger;
import com.scapatech.web.collator.WebCollatorException;

/**
 *	This object will handle key management. It will serve the client with
 *	the certificate used for the SSL handshake. 
 */
public final class KeyBoss extends X509ExtendedKeyManager
{
	TrustedCertificateBoss m_tcb;		
	
	WebProperties webProperties;
	
	String m_root_alias = WebHelperCertificates.m_DEFAULT_KEYSTORE_ROOT_ALIAS;
		
	String m_key_store_file = WebHelperCertificates.m_DEFAULT_KEYSTORE;
	String m_key_store_pwd = WebHelperCertificates.m_DEFAULT_KEYSTORE_PASSWORD;
	String m_key_store_alias_pwd = WebHelperCertificates.m_DEFAULT_KEYSTORE_ALIAS_PASSWORD;
	String m_key_store_type = WebHelperCertificates.m_DEFAULT_KEYSTORE_TYPE;
			
	String m_client_capture_alias = "";
	String m_client_key_store_file = "";
	String m_client_key_store_pwd = "";
	String m_client_key_store_alias_pwd = "";
	String m_client_key_store_type = "";	
	
	boolean m_debug;
	boolean m_debug_errors;
	
	WebHelperCertificates m_helper;			

	long m_count = 0;

	boolean m_locked;
	Object m_locker;
	String m_fake_alias = "";
	
	public KeyBoss(Logger logger, WebProperties webProperties) throws WebCollatorException
	{	
		this.webProperties = webProperties;
		
		m_helper = new WebHelperCertificates(webProperties);								
		m_tcb = new TrustedCertificateBoss(logger, webProperties);						
		
		openPropertiesFile();
	}
	
	void openPropertiesFile() throws WebCollatorException
	{		
		PropertyManager props = new PropertyManager(webProperties);
		
		String tmp = null;
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.DEBUG)) != null)
			m_debug = tmp.equalsIgnoreCase("ON");

		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.DEBUG_ERRORS)) != null)
			m_debug_errors = tmp.equalsIgnoreCase("ON");
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.KEYSTORE)) != null)
			m_key_store_file = tmp;
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.KEYSTORE_PASSWORD)) != null)
			m_key_store_pwd = tmp;

		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.KEYSTORE_TYPE)) != null)
			m_key_store_type = tmp;
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.KEYSTORE_CAPTURE_ALIAS_CLIENT)) != null)
			m_client_capture_alias = tmp;
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.KEYSTORE_CLIENT)) != null)
			m_client_key_store_file = tmp;
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.KEYSTORE_PASSWORD_CLIENT)) != null)
			m_client_key_store_pwd = tmp;
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.KEYSTORE_ALIAS_PASSWORD_CLIENT)) != null)
			m_client_key_store_alias_pwd = tmp;

		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.KEYSTORE_TYPE_CLIENT)) != null)
			m_client_key_store_type = tmp;
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.KEYSTORE_ROOT_ALIAS)) != null)
			m_root_alias = tmp;
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.KEYSTORE_ALIAS_PASSWORD)) != null)
			m_key_store_alias_pwd = tmp;
	}			

	/**
	 *	This function requests a lock on this object, used to ensure serialisation of authentication.
	 *
	 *	It also sets the 'fake' alias that the "SSLServerThread" will
	 *	use when doing server authentication. It should be the alias for a 'keyEntry'
	 *	in a key store that has been generated from the 'real' server certificate.
	 *
	 *	@param fake_alias		The 'fake' alias the ssl server thread will use.
	 *	@param locker			The object requesting the lock.
	 *	@return rtn				True if the set was completed.
	 */
	public final synchronized boolean requestLock(String fake_alias, Object locker)
	{
		if(m_locked)
			return false;	// Request denied - this key manager is already locked.
		else
		{
			// Request granted - This key manager is not locked - Lock it.
			m_locked = true;
			
			this.m_locker = locker;			
			this.m_fake_alias = fake_alias;

			return true;
		}
	}

	/**
	 *	This function will remove any lock on this object.
	 */
	public final synchronized void removeLock(Logger logger, String methodDesc)
	{
		if (m_locked)
		{
			StringBuffer msg = new StringBuffer("Released " + getClass().getSimpleName() + " lock");
			
			if (m_locker != null)
			{
				msg.append(" held by ");
				
				if (m_locker instanceof Thread)
					msg.append(((Thread)m_locker).getName());
				else
					msg.append(m_locker.getClass().getSimpleName() + "#" + m_locker.hashCode());
			}
			
			m_locked = false;
			m_locker = null;
			m_fake_alias = "";
			
			logger.debug(methodDesc, msg.toString());
		}
		else
			logger.debug(methodDesc, getClass().getSimpleName() + " is not locked");
	}
	
	/**
	 *	Returns the locked status of this key manager.
	 *
	 *	@return m_locked		The locked status.
	 */
	public final synchronized boolean getLocked()
	{
		return m_locked;
	}
	
	/**
	 *	Returns the locker of this key manager.
	 *
	 *	@return m_locker			The locker of this key manager.
	 */
	public final synchronized Object getLocker()
	{
		return m_locker;
	}
	
	/**
	 *	This function will check the key store does not contain duplicate
	 *	trusted certificate entries. This could cause the wrong private key
	 *	to be used.
	 *
	 *	@throws WebCollatorException		Error.
	 */
	//TODO this check should happen before adding trusted certificate to the store not later
	public final void checkKeyStore() throws WebCollatorException
	{
		try
		{
			String alias;
			Certificate cert;
			
			KeyStore keyStore = m_helper.getKeyStore(m_key_store_file, m_key_store_type, m_key_store_pwd);
														   
			// Build up a list of all the certificates in the store.
			ArrayList<Certificate> allCertificates = new ArrayList<Certificate>();
														   
			Enumeration<String> enumeration = keyStore.aliases();
			
			while(enumeration.hasMoreElements())
			{
				alias = enumeration.nextElement();								
				
				if((cert = keyStore.getCertificate(alias)) != null && keyStore.isCertificateEntry(alias))	//only add if it is a trusted certificate entry.
					allCertificates.add(cert);
			}
			
			ArrayList<String> badAliases = new ArrayList<String>();
			
			// Now iterate across all the aliases and check that there are zero duplicates.
			enumeration = keyStore.aliases();
			
			while(enumeration.hasMoreElements())
			{
				alias = enumeration.nextElement();
				
				if((cert = keyStore.getCertificate(alias)) != null && keyStore.isCertificateEntry(alias) )
				{	
					// Now check that this certificate appears only once in the list.
					int count = 0;
					for(int i=0; i<allCertificates.size(); i++)
						if(allCertificates.get(i).equals(cert) && ++count > 1 && !badAliases.contains(alias))
							badAliases.add(alias);	// More than one copy of the certificate in the key store.
				}
			}
			
			int badAliasesCount = badAliases.size();
			if(badAliasesCount > 0)
			{
				StringBuffer buf = new StringBuffer();
				
				for(int i=0; i<badAliasesCount; i++)
					buf.append((i>0?",":"") + "'" + badAliases.get(i) + "'");
				
				throw new WebCollatorException("Duplicate certificates found in key store for alias" + (badAliasesCount > 1 ? "es":"") + ":[" + buf.toString() + "] - There should only be 1 copy of each certificate in the key store.");
			}
		}
		catch(KeyStoreException kse)
		{
			throw new WebCollatorException(kse);
		}
	}
	
	
	/**
	 *	Checks that the key store is present and isn't read only.
	 *
	 *	@throws WebCollatorException		Error.	
	 */
	public final void checkForKeyStore()throws WebCollatorException
	{
		try
		{
			File temp_file = new File(this.m_key_store_file);
			if(!temp_file.canWrite())
			{
				String err_msg = WebProxyPresentationStrings.get("KEY_BOSS_ERR_MSG_KEY_NOT_PRESENT")+"\n"
								+WebProxyPresentationStrings.get("KEY_BOSS_ERR_MSG_KEY_NOT_PRESENT1")+" \""+this.m_key_store_file+"\".";
				throw (new WebCollatorException(err_msg));
			}//if.
		}
		catch(SecurityException se)
		{
			String err_msg = WebProxyPresentationStrings.get("KEY_BOSS_ERR_MSG_SECURITY_EXCP")+"\n"
							+WebProxyPresentationStrings.get("KEY_BOSS_ERR_MSG_KEY_NOT_PRESENT1")+" \""+this.m_key_store_file+"\".";
			throw (new WebCollatorException(err_msg));
		}
		catch(NullPointerException npe)
		{
			String err_msg = WebProxyPresentationStrings.get("KEY_BOSS_ERR_MSG_NULL_POINTER_EXCP")+"\n"
							+WebProxyPresentationStrings.get("KEY_BOSS_ERR_MSG_KEY_NOT_PRESENT1")+" \""+this.m_key_store_file+"\".";
			throw (new WebCollatorException(err_msg));
		}//try/catch.
		
	}//function.
	
	
	//TODO we could "clean" key store in the same way or as a part of checkForRoot
	// delete all fake .crs and .cer files and also .jks store and update from default (containing only 1 certificate)
	//may be an issue if we have multiple captures on the same machine
	/**
	 *	Check for the root "keyEntry" in the key store. This only needs
	 *	to be called once per capture session so should be done by
	 *	the "HttpProxyServer" at startup.
	 *
	 *	@return rtn							True if the root keyEntry was generated.
	 *	@throws WebCollatorException		Error.	
	 */
	public final boolean checkForRoot() throws WebCollatorException
	{
		boolean rtn = true;
		
		try
		{																	    
			//if the root alias is not named in the properties file or it
			//is not in the key store, generate a root private key entry that
			//will dictate the cipher suites used when talking to a client (browser).
			//AA as we need to enable trust for our root CA it may be better to restore certificate from our backup instead of creating a new one
			//String root_DN = "CN=Scapa Capture,OU=Scapa TPP,O=Scapa Technologies Limited,L=Edinburgh,ST=Scotland,C=UK,E=support@scapatech.com";
			
			KeyStore key_store = this.m_helper.getKeyStore(m_key_store_file, m_key_store_type, m_key_store_pwd);
			
			if(!key_store.containsAlias(this.m_root_alias))
			{																											
				rtn = false;
				if(this.m_debug)
				{										
					WebProxyServer.toScreen("\n****************************************************\n"
										+WebProxyPresentationStrings.get("KEY_BOSS_ROOT_ALIAS_NOT_FOUND")+"\n"
										+WebProxyPresentationStrings.get("KEY_BOSS_ROOT_ALIAS_NOT_FOUND1")+" \""
										+this.m_root_alias
										+"\"."
										+"\n****************************************************\n"
										+"\n");
				}//if.
				
				//the alias "m_root_alias" is not in the key store.	
				//AA we should use CertificateHelper self signed KeyPair generateKeyPair()
				/*
				this.m_helper.generateKeyEntry(this.m_root_alias,
											root_DN,
											this.m_key_store_file,
											this.m_key_store_type,
											this.m_key_store_pwd);
				
				//need to refresh the key store.
				key_store = this.m_helper.getKeyStore(this.m_key_store_file,
												   this.m_key_store_type,
												   this.m_key_store_pwd);
				
				X509Certificate new_root_cert = 
							(X509Certificate)
									key_store.getCertificate(this.m_root_alias);
												   
				//check the root key entry was generated.
				if(new_root_cert == null)
				{					
					String err_msg = WebStrings.getString("KEY_BOSS_ERR_MSG_GENER_ROOT_CERT")+" \""+this.m_root_alias+"\".";
					throw (new WebCollatorException(err_msg));
				}//if.
				
				rtn = true;
				return (rtn);	
				*/
			}									
			else if(!key_store.isKeyEntry(this.m_root_alias))
			{																										
				//the named alias is in the key store but it is not a key entry.
				rtn = false;
				if(this.m_debug)
				{										
					WebProxyServer.toScreen("\n****************************************************\n"
										+WebProxyPresentationStrings.get("KEY_BOSS_ROOT_ALIAS_NOT_KEY")+"\n"
										+WebProxyPresentationStrings.get("KEY_BOSS_ROOT_ALIAS_NOT_FOUND1")+" \""
										+this.m_root_alias
										+"\"."
										+"\n****************************************************\n"
										+"\n");
				}//if.
				
				/*
				//get a unique alias.
				this.m_root_alias = this.m_helper.getUniqueAlias(key_store,"scapa");
				//AA should use CertificateHelper to get self signed KeyPair generateKeyPair()
				this.m_helper.generateKeyEntry(this.m_root_alias,
											root_DN,
											this.m_key_store_file,
											this.m_key_store_type,
											this.m_key_store_pwd);
				
				//need to refresh the key store.
				key_store = this.m_helper.getKeyStore(this.m_key_store_file,
												      this.m_key_store_type,
												      this.m_key_store_pwd);
				
				X509Certificate new_root_cert = 
						(X509Certificate)
									key_store.getCertificate(this.m_root_alias);
												   
				//check the root key entry was generated.
				if(new_root_cert == null)
				{
					//String err_msg = "Error generating root certificate for alias \""+this.m_root_alias+"\".";
					String err_msg = WebStrings.getString("KEY_BOSS_ERR_MSG_GENER_ROOT_CERT",this.m_root_alias);
					throw (new WebCollatorException(err_msg));
				}//if.
				
				rtn = true;
				return (rtn);	
				*/							
			}//if.
		}
		catch(KeyStoreException kse)
		{
			kse.printStackTrace();
			throw (new WebCollatorException(kse));
		}//try/catch.
		
		return (rtn);
	}
	
	/**
	 *	Get the matching aliases for authenticating the client.
	 *
	 *	@param key_type			Key algorithm type.
	 *	@param principals		List of acceptable CA issuer subject names.
	 *	@return rtn				Alias names.
	 */
	public final String[] getClientAliases(String key_type, Principal[] principals)
	{											
		return new String[]{m_client_capture_alias};
	}
	
	public final String chooseClientAlias(String[] keyType, Principal[] issuers, Socket socket)
	{
		return(chooseClientAlias(keyType[0], issuers));
	}
	
	/**
	 *	Choose an alias to authenticate the client.
	 *
	 *	@param key_type			Key algorithm type.
	 *	@param principals		List of acceptable CA issuer subject names.	 
	 *	@return rtn				Alias name.
	 */
	public final String chooseClientAlias(String key_type, Principal[] principals)
	{												
		return m_client_capture_alias;
	}
	
	/**
	 *	Get the matching aliases for authenticating the server.
	 *
	 *	@param key_type			Key algorithm type.
	 *	@param principals		List of acceptable CA issuer subject names.
	 *	@return rtn				Alias names.
	 */
	public final String[] getServerAliases(String key_type, Principal[] principals)
	{														
		return new String[]{this.m_root_alias};
	}
		
	public final String chooseServerAlias(String key_type, Principal[] principals, Socket socket)
	{
		return chooseServerAlias(key_type, principals);
	}
	
	/**
	 *	Choose an alias to authenticate the server.
	 *
	 *	@param key_type						Key algorithm type.
	 *	@param principals					List of acceptable CA issuer subject names.	 
	 *	@return rtn							Alias name.
	 */
	public final String chooseServerAlias(String key_type, Principal[] principals)
	{	
		String rtn = "";
	
		if(m_count > 0)
			rtn = m_fake_alias;	//use the current value of "m_fake_alias".
		else
		{
			//this is the first time this function has been called.
			//this is done when the ssl server thread starts.
			
			m_count++;
			rtn = m_root_alias;
		}
		
		return rtn;
	}
	
	
	/**
	 *	Returns the certificate chain for the given alias name.
	 *
	 *	@param alias_name		The alias name.
	 *	@return rtn				Certificate chain.
	 */
	public final X509Certificate[] getCertificateChain(String alias_name)
	{
		X509Certificate[] rtn = new X509Certificate[0];
		
		try
		{
			KeyStore key_store = this.m_helper.getKeyStore(this.m_key_store_file,
															this.m_key_store_type,
															this.m_key_store_pwd);
			
			//if(alias_name.startsWith("_fake_")){
				
			//	Certificate temp = key_store.getCertificate("SCAPA_" + alias_name);
			//	rtn = new X509Certificate[1];
			//	rtn[0] = (X509Certificate)temp;	
			
			//}else{  
				Certificate[] temp = key_store.getCertificateChain(alias_name);
				
				if(temp == null)
				{								
					rtn = new X509Certificate[0];
					return (rtn);
				}//if.
				
				if(((int)temp.length) == ((int)0))
				{								
					rtn = new X509Certificate[0];
					return (rtn);
				}//if.
				
				rtn = new X509Certificate[temp.length];
				
				for(int a=0; (((int)a)<((int)temp.length)); ++a)
				{
					rtn[a] = (X509Certificate)temp[a];
				}//for.
			//}
		}
		catch(WebCollatorException hce)
		{
			if(this.m_debug_errors)
			{
				hce.printStackTrace();
			}//if.			
		}
		catch(ClassCastException cce)
		{
			if(this.m_debug_errors)
			{
				cce.printStackTrace();
			}//if.
		}
		catch(KeyStoreException kse)
		{
			if(this.m_debug_errors)
			{
				kse.printStackTrace();
			}//if.
		}//try/catch.		
		
		return (rtn);
		
	}//function.
	
	
	/**
	 *	Returns the private key for the given alias name.
	 *
	 *	@param alias_name		The alias name.
	 *	@return rtn				The private key.
	 */
	public final PrivateKey getPrivateKey(String alias_name)
	{																								
		PrivateKey rtn = null;
		
		try
		{
			//if it is the alias of the private "keyEntry" used for client authentication.
			if(alias_name.equalsIgnoreCase(this.m_client_capture_alias))
			{
				KeyStore key_store = this.m_helper.getKeyStore(this.m_client_key_store_file,
												 			this.m_client_key_store_type,
												 			this.m_client_key_store_pwd);
				if(key_store.isKeyEntry(alias_name))
				{
					Key key = key_store.getKey(alias_name, (this.m_client_key_store_alias_pwd.toCharArray()));
					if(key instanceof PrivateKey)
					{
						rtn = (PrivateKey)key;
						return (rtn);
					}//if.
				}//if.
			}
			else
			{
				//all other private 'fake' "keyEntry" aliases.
				KeyStore key_store = this.m_helper.getKeyStore(this.m_key_store_file,
									  	 					this.m_key_store_type,
									   						this.m_key_store_pwd);
				
				if(key_store.isKeyEntry(alias_name))
				{
					Key key = key_store.getKey(alias_name, (this.m_key_store_alias_pwd.toCharArray()));
					if(key instanceof PrivateKey)
					{
						rtn = (PrivateKey)key;
						return (rtn);
					}//if.
				}//if.
			}//if/else.
		}
		catch(WebCollatorException hce)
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
		}
		catch(NoSuchAlgorithmException nsae)
		{						
			if(this.m_debug_errors)
			{
				nsae.printStackTrace();
			}//if.
		}
		catch(UnrecoverableKeyException uke)
		{						
			if(this.m_debug_errors)
			{
				uke.printStackTrace();
			}//if.
		}//try/catch.		
		
		rtn = null;
		return rtn;
	}					
	
	
	/**
	 *	Returns the instance of "TrustedCertificateBoss" used by this "KeyBoss" object.
	 *
	 *	@return m_tcb		The "TrustedCertificateBoss" used by this instance of
	 *						"KeyBoss".
	 */
	public final TrustedCertificateBoss getTCB()
	{
		return (this.m_tcb);
	}
	
	/**
	* Choose an alias to authenticate the client side of an SSLEngine connection
	* given the public key type and the list of certificate issuer authorities
	* recognized by the peer (if any).
	* @return Alias name for the desired key
	**/
	public String chooseEngineClientAlias(String[] keyType, Principal[] issuers, SSLEngine engine)
	{
		return chooseClientAlias(keyType, issuers, null);
	}
	
	/**
	* Choose an alias to authenticate the server side of an SSLEngine connection
	* given the public key type and the list of certificate issuer authorities
	* recognized by the peer (if any).
	* @return Alias name for the desired key
	**/
	public String chooseEngineServerAlias(String keyType, Principal[] issuers, SSLEngine engine)
	{
		return chooseServerAlias(keyType,issuers,null);
	}
}

