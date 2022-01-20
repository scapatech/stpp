package com.scapatech.web.collator.proxy;

import com.scapatech.testeditor.properties.WebPropertyManager;
import com.scapatech.utils.HexData;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.iui.element.UIElementAdapter;
import com.scapatech.utils.iui.properties.IUIProperty;
import com.scapatech.utils.iui.properties.UICheckProperty;
import com.scapatech.utils.iui.properties.UIIntegerProperty;
import com.scapatech.utils.iui.properties.UITextProperty;
import com.scapatech.utils.logger.Logger;
import com.scapatech.web.collator.WebCollatorException;

/**
 * This class uses the xml-based serialisation functionality of UIElementAdapter to convert the set
 * of existing Web capture properties to a serialisable, and easily parseable form.
 * 
 * It was created to be able to pass these properties to a remote WebProxyServer (running in its own, potentially remote, JVM) 
 * as opposed to the GUI's own JVM.
 * 
 * @author neil.sanderson@scapatech.com
 *
 */

public class WebProperties extends UIElementAdapter
{
	public WebProperties()
	{
		super();
		
		properties.add(new UIIntegerProperty("Capture Proxy Port", WebProxyServer.defaultCapturePort(), WebProxyServer.defaultCapturePort(), "", WebPropertyManager.HTTP_CAPTURE_PORT));
		
		properties.add(new UITextProperty("Real Proxy Host", "", "", "", WebPropertyManager.TARGET_PROXY_HOST));
		properties.add(new UITextProperty("Real Proxy Port", "-1", "-1", "", WebPropertyManager.TARGET_PROXY_PORT));

		properties.add(new UICheckProperty("Auto URL Encode GETs", true, true, "", WebPropertyManager.AUTO_URLENCODE_GETS));
		properties.add(new UICheckProperty("Auto URL Encode POSTs", true, true, "", WebPropertyManager.AUTO_URLENCODE_POSTS));
		properties.add(new UICheckProperty("Auto URL Encode Cookies", true, true, "", WebPropertyManager.AUTO_URLENCODE_COOKIES));
		properties.add(new UICheckProperty("Minimise Auto URL Encoding", true, true, "", WebPropertyManager.AUTO_URLENCODE_MINIMAL));
		
		properties.add(new UICheckProperty("Debug (Deprecated)", false, false, "", WebPropertyManager.DEBUG));
		properties.add(new UICheckProperty("Debug Errors (Deprecated)", false, false, "", WebPropertyManager.DEBUG_ERRORS));
		properties.add(new UICheckProperty("Debug Properties", false, false, "", WebPropertyManager.DEBUG_PROPERTIES));
		properties.add(new UICheckProperty("Log Capture To File", true, true, "", WebPropertyManager.DEBUG_CAPTURE_TO_FILE));
		properties.add(new UICheckProperty("Log Capture Images", false, false, "", WebPropertyManager.DEBUG_IMAGES));
		properties.add(new UITextProperty("Log Capture Directory", WebProxyServer.DEFAULT_CAPTURE_DIR, WebProxyServer.DEFAULT_CAPTURE_DIR, "", WebPropertyManager.DEBUG_FILE_URI_CAPTURE));
		properties.add(new UIIntegerProperty("Debug Log Level", Logger.WARNING, Logger.WARNING, "", WebPropertyManager.DEBUG_LOG_LEVEL));
		properties.add(new UICheckProperty("Debug Log File Per-Connection", false, false, "", WebPropertyManager.DEBUG_LOG_FILE_PER_CONNECTION));
		
		properties.add(new UICheckProperty("Capture Remedy BackChannel API", true, true, "", WebPropertyManager.BACKCHANNEL_API));
		
		properties.add(new UITextProperty("Change Header 1", "Accept-Encoding: gzip", "Accept-Encoding: gzip", "", WebPropertyManager.HTTP_HEADER_CHANGE_1));
		properties.add(new UITextProperty("Change Header 2", "", "", "", WebPropertyManager.HTTP_HEADER_CHANGE_2));
		properties.add(new UITextProperty("Change Header 3", "", "", "", WebPropertyManager.HTTP_HEADER_CHANGE_3));
		properties.add(new UITextProperty("Change Header 4", "", "", "", WebPropertyManager.HTTP_HEADER_CHANGE_4));
		properties.add(new UITextProperty("Change Header 5", "", "", "", WebPropertyManager.HTTP_HEADER_CHANGE_5));
		
		properties.add(new UITextProperty("KeyStore", WebHelperCertificates.m_DEFAULT_KEYSTORE, WebHelperCertificates.m_DEFAULT_KEYSTORE, "", WebPropertyManager.KEYSTORE));
		properties.add(new UITextProperty("KeyStore Password", WebHelperCertificates.m_DEFAULT_KEYSTORE_PASSWORD, WebHelperCertificates.m_DEFAULT_KEYSTORE_PASSWORD, "", WebPropertyManager.KEYSTORE_PASSWORD));
		properties.add(new UITextProperty("KeyStore Type", WebHelperCertificates.m_DEFAULT_KEYSTORE_TYPE, WebHelperCertificates.m_DEFAULT_KEYSTORE_TYPE, "", WebPropertyManager.KEYSTORE_TYPE));
		properties.add(new UITextProperty("KeyStore Root Alias", WebHelperCertificates.m_DEFAULT_KEYSTORE_ROOT_ALIAS, WebHelperCertificates.m_DEFAULT_KEYSTORE_ROOT_ALIAS, "", WebPropertyManager.KEYSTORE_ROOT_ALIAS));
		properties.add(new UITextProperty("KeyStore Alias Password", WebHelperCertificates.m_DEFAULT_KEYSTORE_ALIAS_PASSWORD, WebHelperCertificates.m_DEFAULT_KEYSTORE_ALIAS_PASSWORD, "", WebPropertyManager.KEYSTORE_ALIAS_PASSWORD));
		
		properties.add(new UICheckProperty("Client Authentication", false, false, "", WebPropertyManager.CLIENT_AUTHENTICATION));
		
		properties.add(new UITextProperty("KeyStore Client", "", "", "", WebPropertyManager.KEYSTORE_CLIENT));
		properties.add(new UITextProperty("KeyStore Password Client", WebHelperCertificates.m_DEFAULT_KEYSTORE_PASSWORD, WebHelperCertificates.m_DEFAULT_KEYSTORE_PASSWORD, "", WebPropertyManager.KEYSTORE_PASSWORD_CLIENT));
		properties.add(new UITextProperty("KeyStore Type Client", WebHelperCertificates.m_DEFAULT_KEYSTORE_TYPE, WebHelperCertificates.m_DEFAULT_KEYSTORE_TYPE, "", WebPropertyManager.KEYSTORE_TYPE_CLIENT));
		properties.add(new UITextProperty("KeyStore Capture Alias Client", WebHelperCertificates.m_DEFAULT_KEYSTORE_ROOT_ALIAS, WebHelperCertificates.m_DEFAULT_KEYSTORE_ROOT_ALIAS, "", WebPropertyManager.KEYSTORE_CAPTURE_ALIAS_CLIENT));
		properties.add(new UITextProperty("KeyStore Alias Password Client", WebHelperCertificates.m_DEFAULT_KEYSTORE_ALIAS_PASSWORD, WebHelperCertificates.m_DEFAULT_KEYSTORE_ALIAS_PASSWORD, "", WebPropertyManager.KEYSTORE_ALIAS_PASSWORD_CLIENT));
		
		properties.add(new UITextProperty("KeyStore Cacerts", "", "", "", WebPropertyManager.KEYSTORE_CACERTS));
		properties.add(new UITextProperty("KeyStore Cacerts Password", WebHelperCertificates.m_DEFAULT_KEYSTORE_PASSWORD, WebHelperCertificates.m_DEFAULT_KEYSTORE_PASSWORD, "", WebPropertyManager.KEYSTORE_CACERTS_PASSWORD));
		properties.add(new UITextProperty("KeyStore Cacerts Type", WebHelperCertificates.m_DEFAULT_KEYSTORE_TYPE, WebHelperCertificates.m_DEFAULT_KEYSTORE_TYPE, "", WebPropertyManager.KEYSTORE_CACERTS_TYPE));
		
		properties.add(new UITextProperty("Client Cipher Suite", "", "", "", WebPropertyManager.SECURE_CIPHER_SUITE_CLIENT));
		properties.add(new UITextProperty("Server Cipher Suite", "", "", "", WebPropertyManager.SECURE_CIPHER_SUITE_SERVER));
		
		properties.add(new UITextProperty("Secure Algorithm", WebHelperCertificates.m_DEFAULT_SECURE_ALGORITHM, WebHelperCertificates.m_DEFAULT_SECURE_ALGORITHM, "", WebPropertyManager.SECURE_ALGORITHM));
		properties.add(new UITextProperty("Secure Algorithm 2", WebHelperCertificates.m_DEFAULT_SECURE_ALGORITHM, WebHelperCertificates.m_DEFAULT_SECURE_ALGORITHM, "", WebPropertyManager.SECURE_ALGORITHM_2));
		
		properties.add(new UITextProperty("Secure Provider", WebHelperCertificates.m_DEFAULT_SECURE_PROVIDER, WebHelperCertificates.m_DEFAULT_SECURE_PROVIDER, "", WebPropertyManager.SECURE_PROVIDER));
		properties.add(new UITextProperty("Secure Key Alg", WebHelperCertificates.m_DEFAULT_KEY_ALG, WebHelperCertificates.m_DEFAULT_KEY_ALG, "", WebPropertyManager.SECURE_KEY_ALG));
		properties.add(new UITextProperty("Secure Key Size", WebHelperCertificates.m_DEFAULT_KEY_SIZE, WebHelperCertificates.m_DEFAULT_KEY_SIZE, "", WebPropertyManager.SECURE_KEY_SIZE));
		properties.add(new UITextProperty("Secure Sig Alg", WebHelperCertificates.m_DEFAULT_SIG_ALG, WebHelperCertificates.m_DEFAULT_SIG_ALG, "", WebPropertyManager.SECURE_SIG_ALG));
		properties.add(new UITextProperty("Secure Validity", WebHelperCertificates.m_DEFAULT_VALIDITY, WebHelperCertificates.m_DEFAULT_VALIDITY, "", WebPropertyManager.SECURE_VALIDITY));

		properties.add(new UITextProperty("Target Server HTTP Version", WebProxyServer.m_DEFAULT_TARGET_SERVER_HTTP_VERSION, WebProxyServer.m_DEFAULT_TARGET_SERVER_HTTP_VERSION, "", WebPropertyManager.TARGET_SERVER_HTTP_VERSION));
		properties.add(new UITextProperty("Client HTTP Version", WebProxyServer.m_DEFAULT_CLIENT_HTTP_VERSION, WebProxyServer.m_DEFAULT_CLIENT_HTTP_VERSION, "", WebPropertyManager.CLIENT_HTTP_VERSION));
	
		properties.add(new UITextProperty("Security Provider", "", "", "", WebPropertyManager.SECURITY_PROVIDER));
		
		properties.add(new UITextProperty("Secure Classpath", "", "", "", WebPropertyManager.SECURE_CLASSPATH));
		
		properties.add(new UITextProperty("Ignored Response Codes", "", "", "", WebPropertyManager.IGNORE_REQUEST_WITH_THESE_RESPONSE_CODES));
		
		properties.add(new UICheckProperty("Gunzip Responses", true, true, "", WebPropertyManager.GUNZIP_RESPONSES));
	}
	
	public WebProperties(String configuration) throws Exception
	{
		this();
		
		setDomElement((new DocumentHelper().fetchDocumentFromXMLContainer(HexData.hexStringToString(configuration), false)).getDocumentElement());
	}
	
	public WebProperties(PropertyManager pm) throws WebCollatorException
	{
		this();
		
		for (int i=0; i<properties.size(); i++)
		{
			IUIProperty p = getUIProperty(i);
			
			if (p instanceof UICheckProperty)
				((UICheckProperty)p).setValue(getBooleanProperty(pm, p.getAttributeName(), ((UICheckProperty)p).getDefaultValue()));
			else if (p instanceof UIIntegerProperty)
				((UIIntegerProperty)p).setValue(getIntegerProperty(pm, p.getAttributeName(), ((UIIntegerProperty)p).getDefaultValue()));
			else if (p instanceof UITextProperty)
				((UITextProperty)p).setValue(getStringProperty(pm, p.getAttributeName(), ((UITextProperty)p).getDefaultValue()));
		}
	}
	
	public WebProperties(String [] legacyProperties) throws WebCollatorException
	{
		this();
		
		String SPLITTER = "#";
		String property = null;
		
		try
		{
			for (int i=0; i<legacyProperties.length; i++)
			{
				property = legacyProperties[i];
				
				int splindex = property.indexOf(SPLITTER);
				
				if (splindex >= 0)
				{
					String name = "WEB_" + property.substring(0, splindex);
					
					IUIProperty p = getUIProperty(name);
					
					if (p != null)
					{
						String value = splindex < (property.length() - 1) ? property.substring(splindex + 1).trim() : "";
						
						if (value.length() > 1 && value.startsWith("\"") && value.endsWith("\""))
							value = value.substring(1, value.length() - 1);
						
						if (p instanceof UICheckProperty)
							((UICheckProperty)p).setValue(value.equalsIgnoreCase("on") || value.equalsIgnoreCase("true") || value.equalsIgnoreCase("yes") || value.equalsIgnoreCase("y"));
						else if (p instanceof UIIntegerProperty)
							((UIIntegerProperty)p).setValue(Integer.parseInt(value));
						else if (p instanceof UITextProperty)
							((UITextProperty)p).setValue(value);
					}
					else
						throw new WebCollatorException("Invalid Property '" + property + "' - Unrecognised Property '" + name + "'");
				}
				else
					throw new WebCollatorException("Invalid Property '" + property + "' - Name/Value splitter character '" + SPLITTER + "' not found");
			}
		}
		catch (Throwable t)
		{
			throw new WebCollatorException("Invalid Property '" + property + "' - " + t.getClass().getSimpleName() + "(" + t.getMessage() + ")");
		}
	}
	
	boolean getBooleanProperty(PropertyManager pm, String property, boolean defaultValue) throws WebCollatorException
	{
		String value = pm.getProperty(WebPropertyManager.CAPTURE, property);
		return value == null ? defaultValue : value.equalsIgnoreCase("ON");
	}

	String getStringProperty(PropertyManager pm, String property, String defaultValue) throws WebCollatorException
	{
		String value = pm.getProperty(WebPropertyManager.CAPTURE, property);
		return value == null ? defaultValue : value;
	}

	int getIntegerProperty(PropertyManager pm, String property, int defaultValue) throws WebCollatorException
	{
		String value = pm.getProperty(WebPropertyManager.CAPTURE, property);
		
		if (value == null || value.trim().equals(""))
			return defaultValue;
		else
			try
			{
				return Integer.parseInt(value);
			}
			catch (NumberFormatException e)
			{
				throw new WebCollatorException("Property '" + property + "' has value '" + value + ", which is not an integer value, and is therefore invalid");
			}
	}
	
	public void logProperties(String methodDesc, Logger logger)
	{
		methodDesc += "::" + getClass().getSimpleName() + ".logProperties";
		
		IUIProperty p;
		
		for (int i=0; i<properties.size(); i++)
			if ((p = getUIProperty(i)) instanceof UITextProperty)
				logger.log(methodDesc, p.getAttributeName() + " = '" + p.getValueAsString() + "'");
			else
				logger.log(methodDesc, p.getAttributeName() + " = " + p.getValueAsString());
	}
}
