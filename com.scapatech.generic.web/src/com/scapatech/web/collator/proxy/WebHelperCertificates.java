package com.scapatech.web.collator.proxy;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.security.KeyPair;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.UnrecoverableKeyException;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;

import com.scapatech.testeditor.properties.WebPropertyManager;
import com.scapatech.utils.logger.Logger;
import com.scapatech.web.collator.WebCollatorException;

public final class WebHelperCertificates
{
	public static final Object	KEYSTORE_LOCK = new Object();
	
	public static final String	CONNECTOR_NAME = "com.scapatech.generic.web";
	public static final String	CONNECTOR_SHORTNAME = "web";
	
	public static final String 	m_DEFAULT_KEYSTORE_ROOT_ALIAS = "scapa";
	
	public static final String 	m_DEFAULT_SECURE_ALGORITHM = "TLS";	
	
	public static final String 	m_DEFAULT_KEYSTORE =  "C:\\ProgramData\\Scapa\\Web\\Certificates\\scapa_key_store.jks";
	public static final String 	m_DEFAULT_KEYSTORE_PASSWORD = "changeit";
	public static final String 	m_DEFAULT_KEYSTORE_TYPE = "jks";	
	public static final String	m_DEFAULT_KEYSTORE_ALIAS_PASSWORD = "changeit";
	
	public static final String 	m_DEFAULT_SECURE_PROVIDER = "sun.security.provider.Sun";
	public static final String 	m_DEFAULT_KEY_ALG = "RSA";
	public static final String 	m_DEFAULT_KEY_SIZE = "2048";
	public static final String 	m_DEFAULT_SIG_ALG = "SHA256WITHRSA";
	public static final String 	m_DEFAULT_VALIDITY = "356";
	
	private String	m_root_alias = m_DEFAULT_KEYSTORE_ROOT_ALIAS;
	private String 	m_key_alg = m_DEFAULT_KEY_ALG;
	private String 	m_key_size = m_DEFAULT_KEY_SIZE;
	private String 	m_sig_alg = m_DEFAULT_SIG_ALG;
	private String 	m_validity = m_DEFAULT_VALIDITY;
	
	private WebProperties webProperties;
	
	public WebHelperCertificates(WebProperties properties) throws WebCollatorException
	{
		this.webProperties = properties;
		openPropertiesFile();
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
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.KEYSTORE_ROOT_ALIAS)) != null)
			m_root_alias = tmp;
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.SECURE_KEY_ALG)) != null)
			m_key_alg = tmp;
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.SECURE_KEY_SIZE)) != null)
			m_key_size = tmp;
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.SECURE_SIG_ALG)) != null)
			m_sig_alg = tmp;
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.SECURE_VALIDITY)) != null)
			m_validity = tmp;
	}	
	
	public String getSubjectCN(X509Certificate cert)
	{
		String certificateName = "";
		
		try
		{
			//try to get the "CN" (common name), "O" (organization), etc. part from the subject DN (distinguished name) in the certificate.
			
			String dn = new String(((X509Certificate)cert).getSubjectDN().getName().toLowerCase());						
			
			String[] dn_parts = new String[]{"cn=", "o=", "ou=", "l=", "s=", "c="};
			
			for(int a=0; (((int)a)<((int)dn_parts.length)); ++a)
			{
				if(((int)dn.indexOf(dn_parts[a])) != ((int)-1))
				{								
					int start = ((int)dn.indexOf(dn_parts[a]))+dn_parts[a].length();
					char temp_char = 'X';//$NON-NLS-1$
					
					for(int b=start; (((int)b)<((int)dn.length())); ++b)
					{		
						temp_char = dn.charAt(b);
						
						if(((char)temp_char) == ((char)','))//$NON-NLS-1$
							if(((char)dn.charAt(b-1)) != ((char)'\\'))//$NON-NLS-1$
								break;
						
						certificateName += ""+temp_char;//$NON-NLS-1$
					}
							
					certificateName = certificateName.toLowerCase();
					break;
				}				
			}
		}
		catch(IndexOutOfBoundsException ioobe)
		{
			certificateName = "";
			ioobe.printStackTrace();
		}
		
		return certificateName;
	}
	
	/**
	 *	Add a certificate to the named keystore.
	 *
	 *	@param cert							The certificate to add.
	 *	@param alias						The alias to use.
	 *	@param file							The key store file.
	 *	@param type							The type of the key store.
	 *	@param pswd							The password of the key store.	 
	 *	@throws WebCollatorException		Error.
	 */
	public final void addKeyStoreEntry(String callingMethod, Logger logger, java.security.cert.Certificate cert, String alias, String file, String type, String pswd) throws WebCollatorException
	{				
		String methodDesc = callingMethod + "::addKeyStoreEntry";
		
		try
		{
			// Store the certificate in the keystore.							
			KeyStore key_store = getKeyStore(file, type, pswd);
			key_store.setCertificateEntry(alias, cert);
			FileOutputStream out_stream = new FileOutputStream(file);
			key_store.store(out_stream, (pswd.toCharArray()));
			out_stream.flush();
			out_stream.close();
			
			if (cert instanceof X509Certificate)
				logger.log(methodDesc, "Added Certificate to KeyStore - Alias:[" + alias + "], Type:[" + cert.getType() + "], Subject:[" + ((X509Certificate)cert).getSubjectDN().getName() + "], Issuer:[" + ((X509Certificate)cert).getIssuerDN().getName() + "]");
			else
				logger.log(methodDesc, "Added Certificate to KeyStore - Alias:[" + alias + "], Type:[" + cert.getType() + "]");
		}	
		catch (Exception e)
		{
			throw e instanceof WebCollatorException ? (WebCollatorException)e : new WebCollatorException(e);
		}
	}
	
	
	/**
	 *	Delete the named entry from the keystore.
	 *
	 *	@param entry						The entry name to delete.
	 *	@param file							The key store file.
	 *	@param type							The type of the key store.
	 *	@param pswd							The password of the key store.	 
	 *	@throws WebCollatorException		Error.
	 */
	public final void deleteKeyStoreEntry(String entry, String file, String type, String pswd) throws WebCollatorException
	{				
		try
		{
			KeyStore key_store = getKeyStore(file, type, pswd);
			key_store.deleteEntry(entry);
			FileOutputStream out_stream = new FileOutputStream(file);
			key_store.store(out_stream, pswd.toCharArray());
			out_stream.close();
		}
		catch (Exception e)
		{
			throw e instanceof WebCollatorException ? (WebCollatorException)e : new WebCollatorException(e);
		}
	}
	
	
	/**
	 *	Load the named key store.
	 *
	 *	@param file							The key store file.
	 *	@param type							The type of the key store.
	 *	@param pswd							The password of the key store.
	 *	@return rtn							An instance of the key store.
	 *	@throws WebCollatorException		Error.
	 */	 	 	 	 
	public final KeyStore getKeyStore(File file, String type, String pswd) throws WebCollatorException
	{				
		try
		{						
			KeyStore rtn = KeyStore.getInstance(type);
			FileInputStream in = new FileInputStream(file);
			rtn.load(in, (pswd.toCharArray()));
			in.close();
			
			return (rtn);
		}
		catch (Exception e)
		{
			throw e instanceof WebCollatorException ? (WebCollatorException)e : new WebCollatorException(e);
		}
	}
	
	
	/**
	 *	Load the named key store.
	 *
	 *	@param file							The URI of the key store file.
	 *	@param type							The type of the key store.
	 *	@param pswd							The password of the key store.
	 *	@return rtn							An instance of the key store.
	 *	@throws WebCollatorException		Error.
	 */
	public final KeyStore getKeyStore(String file, String type, String pswd) throws WebCollatorException
	{				
		return getKeyStore(new File(file), type, pswd);
	}
	
	/**
	 *	Generates a unique alias for a new key store entry.
	 *
	 *	@param key_store					The key store to use.
	 *  @param alias						The existing alias
	 *	@return newAlias					The new unique alias.
	 *	@throws WebCollatorException		Error.
	 */
	public final String getUniqueAlias(KeyStore key_store, String alias) throws WebCollatorException
	{
		String newAlias = alias;
		try
		{
			// Find a timestamp to make the alias unique	
			int max_try = 0;
			do
			{
				if(++max_try > 2000)
					throw new WebCollatorException(WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_UNABLE_GENER_ALIAS"));

				newAlias = alias + String.valueOf(System.currentTimeMillis());								
			}
			while(key_store.containsAlias(newAlias));
			
			return newAlias;
		}
		catch(KeyStoreException kse)
		{
			throw new WebCollatorException(kse);
		}
	}
	
	/**
	 *	Add a certificate chain to the named keystore.
	 *
	 *	@param cert							The certificate chain corresponting to private key.
	 *	@param alias						The alias to use.
	 *  @param key							The private key to add.
	 *	@param file							The key store file.
	 *	@param type							The type of the key store.
	 *	@param pswd							The password of the key store.	 
	 *	@throws WebCollatorException		Error.
	 */
	public final void addKeyStoreCertificateChain(String callingMethod, Logger logger, java.security.cert.Certificate[] chain, String alias, java.security.PrivateKey privateKey, String file, String type, String pswd) throws WebCollatorException
	{				
		String methodDesc = callingMethod + "::addKeyStoreCertificateChain";
		
		try
		{
			KeyStore keyStore = getKeyStore(file, type, pswd);
			keyStore.setKeyEntry(alias, privateKey, pswd.toCharArray(), chain);
			FileOutputStream out = new FileOutputStream(file);
			keyStore.store(out, pswd.toCharArray());
			out.flush();
			out.close();
			
			logger.debug(methodDesc, "Added privateKey and chain to KeyStore - Alias:[" + alias + "]");
		}		
		catch (Exception e)
		{
			throw e instanceof WebCollatorException ? (WebCollatorException)e : new WebCollatorException(e);
		}
	}
	
	/**
	 *  Using BouncyCastle
	 *	This function is used to generate 'fake' "keyEntry" for server
	 *	certificates. This is required so that the capture proxy is able
	 *	to encrypt/decrypt data sent to/from the client (browser) without
	 *	the client being prompted multiple times to accept an unknown
	 *	certificate. A single 'fake' certificate cannot be used because
	 *	the client will check the the domain name of the requested page
	 *	against that in the 'fake' certificate.
	 *
	 *	The alias assigned to the 'fake' "keyEntry" will be the alias
	 *	of the 'real' server certificate with "_fake_" prepended.
	 *		 
	 *  1 fake certificates is created: 
	 *  _fake_ key pair with signed certificate chain containing a single fake scapa signed certificate
	 *  
	 *	@param server_cert					The server certificate.
	 *	@param key_store_file				The key store file.
	 *	@param key_store_type				The key store type.
	 *	@param key_store_pwd				The key store password.	 
	 *	@throws WebCollatorException		Error!
	 *  @throws NoSuchProviderException 
	 */
	public final void generateFakeKeyEntry(String callingMethod, Logger logger, X509Certificate server_cert, String key_store_file, String key_store_type, String key_store_pwd, String connectTo) throws WebCollatorException, UnrecoverableKeyException, NoSuchAlgorithmException, NoSuchProviderException
	{
		
		String methodDesc = callingMethod + "::generateFakeKeyEntry";
		
		if (key_store_file != null && key_store_type != null && key_store_pwd != null)
		{
			try
			{																		
				KeyStore key_store = getKeyStore(key_store_file, key_store_type, key_store_pwd);
				// Check that the specified real server certificate is in the KeyStore. alias is unique 
				String alias = key_store.getCertificateAlias(server_cert);
				if(alias != null)
				{
					logger.verbose(methodDesc, "Real certificate - Alias:[" + alias + "], Subject:[" + server_cert.getSubjectDN().getName() + "], Issuer:[" + server_cert.getIssuerDN().getName() + "]");

					//fake alias alwas matches the real alias
					alias = (alias.startsWith("_fake_") ? "" : "_fake_") + alias;
					if(!key_store.containsAlias(alias))
					{
						logger.verbose(methodDesc, "Generating fake certificate - Alias:[" + alias + "], Subject:[" + server_cert.getSubjectDN().getName() + "]");

						//get our SCAPA CA certificate and private key
						String root_alias = this.m_root_alias;
			            PrivateKey caPrivKey = (PrivateKey)key_store.getKey(root_alias, key_store_pwd.toCharArray());
			            X509Certificate caCert = (X509Certificate) key_store.getCertificateChain(root_alias)[0];
			            if (caPrivKey == null || caCert == null) {
			            	//we could generate root certificate here
			            	logger.error(methodDesc, "Root certificate key " + root_alias + " could not be accessed.");
			            }
			            else {
			            	PublicKey caPubKey = (PublicKey)caCert.getPublicKey();
				            if (caPubKey == null) {
				            	logger.error(methodDesc, "Root certificate " + root_alias + " is not valid.");
				            }
				            else {
					            	// Use real certificate "CN" (common name) included in distinguished name (DN)
				            		// passing this as a string to CertificateHelper as bouncingcastle uses different standard
					            	String subject = server_cert.getSubjectX500Principal().getName();
									// keytool wraps the public key into an X.509 v3 self-signed certificate, which is stored as a single-element certificate chain. 
									// This certificate chain and the key pair (private/public) key were stored in two new keystore entries identified by _fake_ and _SCAPA__fake_
									// We store only a single keystore entry "_fake_" containing certificate chain and a key pair
									CertificateHelper cert_helper = new CertificateHelper(m_key_alg, m_key_size, m_sig_alg, m_validity);
						            //defaults were RSA, 1024, MD5withRSA (could change config to SHA256withRSA), TLS, 356
									KeyPair keyPair = cert_helper.generateKeyPair();
									if (keyPair == null){
										logger.error(methodDesc, "Could not generate key pair for fake certificate " + subject);
									}
									else {
							            X509Certificate cert = null;
										try {
											cert = cert_helper.createFakeServerCertificate(keyPair, server_cert, caCert, caPrivKey, logger);
										} catch (Throwable e) {
											logger.error(methodDesc, "Failed creating certificate " + subject, e);
										}
										if (cert != null){
								            Certificate[] chain = {cert};
								            addKeyStoreCertificateChain(methodDesc, logger, chain, alias, keyPair.getPrivate(), key_store_file, key_store_type, key_store_pwd);							
										} //cert
									} //keyPair
					            } //caPubKey
			            } //caPrivKey, caCert

						// Make sure the certificate was generated...
				        KeyStore temp_key_store = getKeyStore(key_store_file, key_store_type, key_store_pwd);
						X509Certificate new_fake_cert = (X509Certificate)temp_key_store.getCertificate(alias);
						if(new_fake_cert != null){
					        	logger.verbose(methodDesc, "Generated fake certificate - Alias:[" + alias + "], Subject:[" + new_fake_cert.getSubjectDN().getName() + "]");
						}
						else
							logger.error(methodDesc, "Failed to generate fake certificate - Alias:[" + alias + "]");
					}
					else
					{
						logger.verbose(methodDesc, "KeyStore already contains fake certificate, alias '" + alias + "'");
					}
				}
				else
					throw new WebCollatorException(WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_SERVER_CERT_NOT_FOUND"));	// The real server certificate IS NOT in the KeyStore - Badness
			}
			catch(KeyStoreException kse)
			{
				throw new WebCollatorException(kse);
			}
		}
		else
			throw new WebCollatorException(WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_BAD_ARGUMENT"));
	}
}