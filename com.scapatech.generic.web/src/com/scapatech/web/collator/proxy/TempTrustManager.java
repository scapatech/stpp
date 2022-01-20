package com.scapatech.web.collator.proxy;

import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.List;

import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;

import com.scapatech.testeditor.properties.WebPropertyManager;
import com.scapatech.web.collator.WebCollatorException;

/**
 *	This object is used to get server certificates.
 *
 *	@author		Steven McGovern.
 *	@version	3.0, 11/18/03
 */
public final class TempTrustManager	implements X509TrustManager
{
	WebProperties webProperties;
	
	private PropertyManager propertyManager = null;					
	//We trust all so no need for this
	//private String cacertsFile	= WebHelper.m_DEFAULT_KEYSTORE_CACERTS;
	//private String cacertsPwd	= WebHelper.m_DEFAULT_KEYSTORE_CACERTS_PASSWORD;
	//private String cacertsType	= WebHelper.m_DEFAULT_KEYSTORE_CACERTS_TYPE;	
	
	private boolean debug = false;
	private boolean debugErrors = false;
	
	private X509Certificate m_server_cert = null;
	
	public TempTrustManager(WebProperties webProperties)throws WebCollatorException
	{
		this.webProperties = webProperties;
		openPropertiesFile();							
	}
	/**
	 *	Open the properties and set the required data.
	 *
	 *	@throws WebCollatorException		Error.
	 */
	private final void openPropertiesFile() throws WebCollatorException
	{		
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
		/*
		propertyValue = propertyManager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.KEYSTORE_CACERTS);
		cacertsFile = propertyValue != null ? propertyValue :cacertsFile;
		
		propertyValue = propertyManager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.KEYSTORE_CACERTS_PASSWORD);
		cacertsPwd = propertyValue != null ? propertyValue : cacertsPwd;
		
		propertyValue = propertyManager.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.KEYSTORE_CACERTS_TYPE);
		cacertsType = propertyValue != null ? propertyValue : cacertsType;
		
		if(debug_properties)
		{												
			WebProxyServer.toScreen("KEYSTORE_CACERTS=\"" + cacertsFile + "\" (" + getClass().getName() + ")\n");
			WebProxyServer.toScreen("KEYSTORE_CACERTS_PASSWORD=\"" + cacertsPwd + "\" (" + getClass().getName() + ")\n");
			WebProxyServer.toScreen("KEYSTORE_CACERTS_TYPE=\"" + cacertsType + "\" (" + getClass().getName() + ")\n");
		}*/
	}
	
	/**
	 *	Authenticate the client.
	 *
	 *	@param cert_chain		Certificate chain from client.
	 *	@return rtn				True if trusted.
	 */
	public final boolean isClientTrusted(X509Certificate[] cert_chain)															
	{																			
		return true;
	}
	
	public final void checkClientTrusted(X509Certificate[] cert_chain, String authType)															
		throws CertificateException
	{																			
	}
	
	/**
	 *	Authenticate the server.
	 *
	 *	@param cert_chain		Certificate chain from server.
	 *	@return rtn				True if trusted.
	 */
	public final boolean isServerTrusted(X509Certificate[] cert_chain)
	{	
		// Just cache the certificate.
		if(cert_chain != null && cert_chain.length > 0)
			m_server_cert = cert_chain[0];
		
		return true;
	}
	
	public final void checkServerTrusted(X509Certificate[] cert_chain, String authType)
	        throws CertificateException 
		{
	        if(cert_chain != null && cert_chain.length > 0)
				m_server_cert = cert_chain[0]; 
	    }
	
	public final X509Certificate[] getAcceptedIssuers()
	{												
		X509Certificate[] rtn = new X509Certificate[0];
		/*
		try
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
		}
		*/
		return rtn;
/*
  private X509TrustManager defaultTrustManager(KeyStore trustStore)
            throws NoSuchAlgorithmException, KeyStoreException {
        String tma = TrustManagerFactory.getDefaultAlgorithm();
        TrustManagerFactory tmf = TrustManagerFactory.getInstance(tma);
        tmf.init(trustStore);
        TrustManager[] trustManagers = tmf.getTrustManagers();
        for (TrustManager each : trustManagers) {
            if (each instanceof X509TrustManager) {
                return (X509TrustManager) each;
            }
        }
        throw new IllegalStateException("Missed X509TrustManager in "
                + Arrays.toString(trustManagers));
    }
*/
	}
	
	/**
	 *	Returns the server certificate.
	 *	 
	 *	@return rtn		The server certificate.
	 */
	public final X509Certificate getServerCertificate()
	{								
		return m_server_cert;
	}
}