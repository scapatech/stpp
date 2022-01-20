package com.scapatech.collator.http_1_1;


import java.io.File;
import java.security.Key;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.Principal;
import java.security.PrivateKey;
import java.security.UnrecoverableKeyException;
import java.util.ArrayList;
import java.util.Enumeration;

import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.properties.HTTPPropertyManager;


/**
 *	This object will handle key management. It will serve the client with
 *	the certificate used for the SSL handshake. 
 */
public final class KeyBoss
						implements com.sun.net.ssl.X509KeyManager
{
	private TrustedCertificateBoss m_tcb = null;		
	
	private PropertyManager m_property_manager = null;							
	
	private String m_root_alias = "";//$NON-NLS-1$
		
	private String m_key_store_file = "";//$NON-NLS-1$
	private String m_key_store_pwd = "";//$NON-NLS-1$
	private String m_key_store_alias_pwd = "";//$NON-NLS-1$
	private String m_key_store_type = "";//$NON-NLS-1$
			
	private String m_client_capture_alias = "";//$NON-NLS-1$
	private String m_client_key_store_file = "";//$NON-NLS-1$
	private String m_client_key_store_pwd = "";//$NON-NLS-1$
	private String m_client_key_store_alias_pwd = "";//$NON-NLS-1$
	private String m_client_key_store_type = "";//$NON-NLS-1$	
	
	private boolean m_debug = false;
	private boolean m_debug_errors = false;
	
	private HttpHelper m_helper = null;			

	private long m_count = 0;

	private boolean m_locked = false;
	private Object m_locker = null;
	private String m_fake_alias = "";//$NON-NLS-1$
	
	
	/**
	 *	Constructor.	 	 
	 *
	 *	@throws HttpCollatorException		Error.
	 */
	public KeyBoss()throws HttpCollatorException
	{	
		this.m_helper = new HttpHelper();								
		this.m_tcb = new TrustedCertificateBoss();						
		
		openPropertiesFile();
																				
	}//constructor.
	
	public KeyBoss(boolean run_in_eclipse)throws HttpCollatorException
	{	
		this.m_helper = new HttpHelper(run_in_eclipse);								
		this.m_tcb = new TrustedCertificateBoss(run_in_eclipse);						
		
		openPropertiesFile();
																				
	}
	
	/**
	 *	This function will set the 'fake' alias that the "SSLServerThread" will
	 *	use when doing server authentication. It should be the alias for a 'keyEntry'
	 *	in a key store that has been generated from the 'real' server certificate.	 
	 *
	 *	@param fake_alias		The 'fake' alias the ssl server thread will use.
	 *	@param locker			The object requesting the lock.
	 *	@return rtn				True if the set was completed.
	 */
	public final synchronized boolean setFakeAlias(String fake_alias, Object locker)
	{
		boolean rtn = false;
		
		if(this.m_locked)
		{
			//this key manager is locked.
			rtn = false;
			return (rtn);
		}
		else
		{
			//this key manager is not locked. lock it.
			
			this.m_locked = true;
			this.m_locker = locker;			
			this.m_fake_alias = fake_alias;
			
			rtn = true;
			return (rtn);
			
		}//if/else.
		
	}//function.
	
	
	/**
	 *	Returns the locked status of this key manager.
	 *
	 *	@return m_locked		The locked status.
	 */
	public final synchronized boolean getLocked()
	{
		return (this.m_locked);
		
	}//function.
	
	
	/**
	 *	Returns the locker of this key manager.
	 *
	 *	@return m_locker			The locker of this key manager.
	 */
	public final synchronized Object getLocker()
	{
		return (this.m_locker);
		
	}//function.
	
	
	/**
	 *	This function will remove any lock on this object.
	 */
	public final synchronized void removeLock()
	{
		this.m_locked = false;
		this.m_locker = null;
		this.m_fake_alias = "";//$NON-NLS-1$
		
	}//function.
	
	
	/**
	 *	This function will check the key store does not contain duplicate
	 *	trusted certificate entries. This could cause the wrong private key
	 *	to be used.
	 *
	 *	@throws HttpCollatorException		Error.
	 */
	public final void checkKeyStore()throws HttpCollatorException
	{
		try
		{
			KeyStore key_store = this.m_helper.getKeyStore(this.m_key_store_file,
														   this.m_key_store_type,
														   this.m_key_store_pwd);
			
			//build up a list of all the certificates in the store.
			ArrayList all_certs = new ArrayList();
														   
			Enumeration enumeration = key_store.aliases();
			while(enumeration.hasMoreElements())
			{
				String alias = (String)enumeration.nextElement();								
				
				java.security.cert.Certificate cert = key_store.getCertificate(alias);				
				if(cert != null)
				{
					//only add if it is a trusted certificate entry.
					if(key_store.isCertificateEntry(alias))
					{					
						all_certs.add(cert);
					}//if.
				}//if.
				
			}//while.
			
			ArrayList bad_aliases = new ArrayList();
			
			//now iterate across all the aliases and check that there are zero duplicates.
			Enumeration enum2 = key_store.aliases();
			while(enum2.hasMoreElements())
			{
				String alias2 = (String)enum2.nextElement();
				
				java.security.cert.Certificate cert2 = key_store.getCertificate(alias2);				
				if(cert2 != null)
				{	
					if(!key_store.isCertificateEntry(alias2))
					{
						//not a trusted certificate entry.
						//just skip to the next iteration.
						continue;
					}//if.
								
					//now check that this certificate appears only once in the list.
					int count = 0;
					for(int a=0; ((int)a) < ((int)all_certs.size()); ++a)
					{
						java.security.cert.Certificate a_cert = 
										(java.security.cert.Certificate)all_certs.get(a);
										
						if(a_cert.equals(cert2))
						{
							++count;
							
							if( ((int)count) > ((int)1) )
							{
								//add to bad alias list if not already there.
								if(!bad_aliases.contains(alias2))
								{
									//more than one copy of the certificate in the key store.
									bad_aliases.add(alias2);
								}//if.
							}//if.
						}//if.
					}//for.
					
				}//if.
				
			}//while.
			
			int bad_size = bad_aliases.size();
			
			if( ((int)bad_size) > ((int)0) )
			{
				String bad_alias_str = "";//$NON-NLS-1$
				
				for(int a=0; ((int)a) < ((int)bad_size); ++a)
				{
					bad_alias_str += "\""+(String)bad_aliases.get(a)+"\"";//$NON-NLS-1$ //$NON-NLS-2$
					if( ((int)a+1) != ((int)bad_size) )
					{
						bad_alias_str += ", ";//$NON-NLS-1$
					}//if.
				}//for.				
				
				String err_msg = TestEditorPlugin.getString("KEY_BOSS_ERR_MSG_DUPLICATE_CERT")+"\n"
								+TestEditorPlugin.getString("KEY_BOSS_ERR_MSG_DUPLICATE_CERT1")+": ["+bad_alias_str+"].\n"
								+TestEditorPlugin.getString("KEY_BOSS_ERR_MSG_DUPLICATE_CERT2");
				throw (new HttpCollatorException(err_msg));
			}//if.
		}
		catch(KeyStoreException kse)
		{
			throw (new HttpCollatorException(kse));
		}//try/catch.
		
	}//function.
	
	
	/**
	 *	Checks that the key store is present and isn't read only.
	 *
	 *	@throws HttpCollatorException		Error.	
	 */
	public final void checkForKeyStore()throws HttpCollatorException
	{
		try
		{
			File temp_file = new File(this.m_key_store_file);
			if(!temp_file.canWrite())
			{
				String err_msg = TestEditorPlugin.getString("KEY_BOSS_ERR_MSG_KEY_NOT_PRESENT")+"\n"
								+TestEditorPlugin.getString("KEY_BOSS_ERR_MSG_KEY_NOT_PRESENT1")+" \""+this.m_key_store_file+"\".";
				throw (new HttpCollatorException(err_msg));
			}//if.
		}
		catch(SecurityException se)
		{
			String err_msg = TestEditorPlugin.getString("KEY_BOSS_ERR_MSG_SECURITY_EXCP")+"\n"
							+TestEditorPlugin.getString("KEY_BOSS_ERR_MSG_KEY_NOT_PRESENT1")+" \""+this.m_key_store_file+"\".";
			throw (new HttpCollatorException(err_msg));
		}
		catch(NullPointerException npe)
		{
			String err_msg = TestEditorPlugin.getString("KEY_BOSS_ERR_MSG_NULL_POINTER_EXCP")+"\n"
							+TestEditorPlugin.getString("KEY_BOSS_ERR_MSG_KEY_NOT_PRESENT1")+" \""+this.m_key_store_file+"\".";
			throw (new HttpCollatorException(err_msg));
		}//try/catch.
		
	}//function.
	
	
	/**
	 *	Check for the root "keyEntry" in the key store. This only needs
	 *	to be called once per capture session so should be done by
	 *	the "HttpProxyServer" at startup.
	 *
	 *	@return rtn							True if the root keyEntry was generated.
	 *	@throws HttpCollatorException		Error.	
	 */
	public final boolean checkForRoot()throws HttpCollatorException
	{
		boolean rtn = false;
		
		try
		{																	    
			//if the root alias is not named in the properties file or it
			//is not in the key store, generate a root private key entry that
			//will dictate the cipher suites used when talking to a client (browser).
			String root_DN = "cn=SCAPA, o=XX, ou=XX, l=XX, s=XX, c=XX";//$NON-NLS-1$
			
			KeyStore key_store = this.m_helper.getKeyStore(
													this.m_key_store_file,
													this.m_key_store_type,
													this.m_key_store_pwd);
			
			if(!key_store.containsAlias(this.m_root_alias))
			{																											
				if(this.m_debug)
				{										
					this.m_helper.toScreen("\n****************************************************\n"
										+TestEditorPlugin.getString("KEY_BOSS_ROOT_ALIAS_NOT_FOUND")+"\n"
										+TestEditorPlugin.getString("KEY_BOSS_ROOT_ALIAS_NOT_FOUND1")+" \""
										+this.m_root_alias
										+"\"."
										+"\n****************************************************\n"
										+"\n");
				}//if.
				
				//the alias "m_root_alias" is not in the key store.										
				this.m_helper.generateKeyEntry(this.m_root_alias,
											root_DN,
											this.m_key_store_file,
											this.m_key_store_type,
											this.m_key_store_pwd);
				
				//need to refresh the key store.
				key_store = this.m_helper.getKeyStore(this.m_key_store_file,
												   this.m_key_store_type,
												   this.m_key_store_pwd);
				
				java.security.cert.X509Certificate new_root_cert = 
							(java.security.cert.X509Certificate)
									key_store.getCertificate(this.m_root_alias);
												   
				//check the root key entry was generated.
				if(new_root_cert == null)
				{					
					String err_msg = TestEditorPlugin.getString("KEY_BOSS_ERR_MSG_GENER_ROOT_CERT")+" \""+this.m_root_alias+"\".";
					throw (new HttpCollatorException(err_msg));
				}//if.
				
				rtn = true;
				return (rtn);								
			}									
			else if(!key_store.isKeyEntry(this.m_root_alias))
			{																										
				//the named alias is in the key store but it is not a key entry.
				
				//get a unique alias.
				this.m_root_alias = this.m_root_alias+this.m_helper.getUniqueAlias(key_store);
				
				if(this.m_debug)
				{										
					this.m_helper.toScreen("\n****************************************************\n"
										+TestEditorPlugin.getString("KEY_BOSS_ROOT_ALIAS_NOT_KEY")+"\n"
										+TestEditorPlugin.getString("KEY_BOSS_ROOT_ALIAS_NOT_FOUND1")+" \""
										+this.m_root_alias
										+"\"."
										+"\n****************************************************\n"
										+"\n");
				}//if.
								
				this.m_helper.generateKeyEntry(this.m_root_alias,
											root_DN,
											this.m_key_store_file,
											this.m_key_store_type,
											this.m_key_store_pwd);
				
				//need to refresh the key store.
				key_store = this.m_helper.getKeyStore(this.m_key_store_file,
												      this.m_key_store_type,
												      this.m_key_store_pwd);
				
				java.security.cert.X509Certificate new_root_cert = 
						(java.security.cert.X509Certificate)
									key_store.getCertificate(this.m_root_alias);
												   
				//check the root key entry was generated.
				if(new_root_cert == null)
				{
					//String err_msg = "Error generating root certificate for alias \""+this.m_root_alias+"\".";
					String err_msg = TestEditorPlugin.getString("KEY_BOSS_ERR_MSG_GENER_ROOT_CERT",this.m_root_alias);
					throw (new HttpCollatorException(err_msg));
				}//if.
				
				rtn = true;
				return (rtn);								
			}//if.
		}
		catch(KeyStoreException kse)
		{
			throw (new HttpCollatorException(kse));
		}//try/catch.
		
		rtn = false;
		return (rtn);
		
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
		
		//	KEYSTORE
		//	KEYSTORE_PASSWORD		
		//	KEYSTORE_TYPE						
		
		//	KEYSTORE_CAPTURE_ALIAS_CLIENT
		//	KEYSTORE_CLIENT
		//	KEYSTORE_PASSWORD_CLIENT
		//	KEYSTORE_ALIAS_PASSWORD_CLIENT
		//	KEYSTORE_TYPE_CLIENT		
		
		//	KEYSTORE_ROOT_ALIAS		
		
		//	KEYSTORE_ALIAS_PASSWORD						
		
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
		
		this.m_client_capture_alias = "";//$NON-NLS-1$
		String temp_d = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.KEYSTORE_CAPTURE_ALIAS_CLIENT);//$NON-NLS-1$ //$NON-NLS-2$
		if(temp_d != null)
		{
			this.m_client_capture_alias = temp_d;
		}//if.
		
		this.m_client_key_store_file = "";//$NON-NLS-1$
		String temp_e = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.KEYSTORE_CLIENT);//$NON-NLS-1$ //$NON-NLS-2$
		if(temp_e != null)
		{
			this.m_client_key_store_file = temp_e;
		}//if.
		
		this.m_client_key_store_pwd = "";//$NON-NLS-1$
		String temp_f = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.KEYSTORE_PASSWORD_CLIENT);//$NON-NLS-1$ //$NON-NLS-2$
		if(temp_f != null)
		{
			this.m_client_key_store_pwd = temp_f;
		}//if.		
		
		this.m_client_key_store_alias_pwd = "";//$NON-NLS-1$
		String temp_g = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.KEYSTORE_ALIAS_PASSWORD_CLIENT);//$NON-NLS-1$ //$NON-NLS-2$
		if(temp_g != null)
		{
			this.m_client_key_store_alias_pwd = temp_g;
		}//if.
		
		this.m_client_key_store_type = "";//$NON-NLS-1$
		String temp_h = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.KEYSTORE_TYPE_CLIENT);//$NON-NLS-1$ //$NON-NLS-2$
		if(temp_h != null)
		{
			this.m_client_key_store_type = temp_h;
		}//if.										
						
		this.m_root_alias = HttpHelper.m_DEFAULT_KEYSTORE_ROOT_ALIAS;
		String temp_i = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.KEYSTORE_ROOT_ALIAS);//$NON-NLS-1$ //$NON-NLS-2$
		if(temp_i != null)
		{
			this.m_root_alias = temp_i;
		}//if.					
				
		this.m_key_store_alias_pwd = HttpHelper.m_DEFAULT_KEYSTORE_ALIAS_PASSWORD;
		String temp_j = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.KEYSTORE_ALIAS_PASSWORD);//$NON-NLS-1$ //$NON-NLS-2$
		if(temp_j != null)
		{
			this.m_key_store_alias_pwd = temp_j;
		}//if.
										
		if(debug_properties)
		{												
			this.m_helper.toScreen("KEYSTORE=\""+this.m_key_store_file+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$//$NON-NLS-3$
			this.m_helper.toScreen("KEYSTORE_PASSWORD=\""+this.m_key_store_pwd+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$//$NON-NLS-3$			
			this.m_helper.toScreen("KEYSTORE_TYPE=\""+this.m_key_store_type+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$//$NON-NLS-3$
						
			this.m_helper.toScreen("KEYSTORE_CAPTURE_ALIAS_CLIENT=\""+this.m_client_capture_alias+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$//$NON-NLS-3$						
			this.m_helper.toScreen("KEYSTORE_CLIENT=\""+this.m_client_key_store_file+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$//$NON-NLS-3$
			this.m_helper.toScreen("KEYSTORE_PASSWORD_CLIENT=\""+this.m_client_key_store_pwd+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$//$NON-NLS-3$			
			this.m_helper.toScreen("KEYSTORE_ALIAS_PASSWORD_CLIENT=\""+this.m_client_key_store_alias_pwd+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$//$NON-NLS-3$
			this.m_helper.toScreen("KEYSTORE_TYPE_CLIENT=\""+this.m_client_key_store_type+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$//$NON-NLS-3$						
			
			this.m_helper.toScreen("KEYSTORE_ROOT_ALIAS=\""+this.m_root_alias+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$//$NON-NLS-3$						
			
			this.m_helper.toScreen("KEYSTORE_ALIAS_PASSWORD=\""+this.m_key_store_alias_pwd+"\" ("+this.getClass().getName()+")\n");//$NON-NLS-1$ //$NON-NLS-2$//$NON-NLS-3$
		}//if.	
		
	}//function.			
			
	
	/**
	 *	Get the matching aliases for authenticating the client.
	 *
	 *	@param key_type			Key algorithm type.
	 *	@param principals		List of acceptable CA issuer subject names.
	 *	@return rtn				Alias names.
	 */
	public final String[] getClientAliases(String key_type,
                                 		   Principal[] principals)
	{											
		String[] rtn = {this.m_client_capture_alias};
				
		return (rtn);
		
	}//function.
	
	
	/**
	 *	Choose an alias to authenticate the client.
	 *
	 *	@param key_type			Key algorithm type.
	 *	@param principals		List of acceptable CA issuer subject names.	 
	 *	@return rtn				Alias name.
	 */
	public final String chooseClientAlias(String key_type,
                                		  Principal[] principals)
	{												
		String rtn = this.m_client_capture_alias;
		
		return (rtn);
		
	}//function.
	
	
	/**
	 *	Get the matching aliases for authenticating the server.
	 *
	 *	@param key_type			Key algorithm type.
	 *	@param principals		List of acceptable CA issuer subject names.
	 *	@return rtn				Alias names.
	 */
	public final String[] getServerAliases(String key_type,
                                 	 	   Principal[] principals)
	{														
		String[] rtn = new String[]{this.m_root_alias};				
		
		return (rtn);
		
	}//function.
		
	
	/**
	 *	Choose an alias to authenticate the server.
	 *
	 *	@param key_type						Key algorithm type.
	 *	@param principals					List of acceptable CA issuer subject names.	 
	 *	@return rtn							Alias name.
	 */
	public final String chooseServerAlias(String key_type,
                                		  Principal[] principals)
	{	
		String rtn = "";//$NON-NLS-1$
	
		if( ((int)this.m_count) > ((int)0) )
		{
			//use the current value of "m_fake_alias".
			rtn = this.m_fake_alias;
			return (rtn);
		}
		else
		{
			//this is the first time this function has been called.
			//this is done when the ssl server thread starts.
			
			++this.m_count;
			
			rtn = this.m_root_alias;
			return (rtn);
			
		}//if/else.
							
	}//function.
	
	
	/**
	 *	Returns the certificate chain for the given alias name.
	 *
	 *	@param alias_name		The alias name.
	 *	@return rtn				Certificate chain.
	 */
	public final java.security.cert.X509Certificate[] getCertificateChain(String alias_name)
	{																		
		java.security.cert.X509Certificate[] rtn = new java.security.cert.X509Certificate[0];
		
		try
		{
			KeyStore key_store = this.m_helper.getKeyStore(this.m_key_store_file,
														this.m_key_store_type,
														this.m_key_store_pwd);
																			    
			java.security.cert.Certificate[] temp = key_store.getCertificateChain(alias_name);
			
			if(temp == null)
			{								
				rtn = new java.security.cert.X509Certificate[0];
				return (rtn);
			}//if.
			
			if(((int)temp.length) == ((int)0))
			{								
				rtn = new java.security.cert.X509Certificate[0];
				return (rtn);
			}//if.
			
			rtn = new java.security.cert.X509Certificate[temp.length];
			
			for(int a=0; (((int)a)<((int)temp.length)); ++a)
			{
				rtn[a] = (java.security.cert.X509Certificate)temp[a];
			}//for.
		}
		catch(HttpCollatorException hce)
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
		return (rtn);
		
	}//function.						
	
	
	/**
	 *	Returns the instance of "TrustedCertificateBoss" used by this "KeyBoss" object.
	 *
	 *	@return m_tcb		The "TrustedCertificateBoss" used by this instance of
	 *						"KeyBoss".
	 */
	public final TrustedCertificateBoss getTCB()
	{
		return (this.m_tcb);
	}//function.
	
	
}//class.