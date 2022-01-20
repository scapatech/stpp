package com.scapatech.web.collator.proxy;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.security.Provider;
import java.security.Security;
import java.util.StringTokenizer;

import com.scapatech.testeditor.properties.WebPropertyManager;
import com.scapatech.web.collator.WebCollatorException;

public class WebHelperSecurityProviders
{
	private WebProperties webProperties;
	
	boolean m_debug;
	boolean m_debug_errors;
	String m_secure_classpath = "";
	String m_security_provider = "";
	
	public WebHelperSecurityProviders(WebProperties properties) throws WebCollatorException
	{
		this.webProperties = properties;
		
		openPropertiesFile();
	}
	
	private final void openPropertiesFile()throws WebCollatorException
	{				
		PropertyManager props = new PropertyManager(webProperties);
		
		String tmp = null;
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.DEBUG)) != null)
			m_debug = tmp.equalsIgnoreCase("ON");
		
		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.DEBUG_ERRORS)) != null)
			m_debug_errors = tmp.equalsIgnoreCase("ON");

		if((tmp = props.getProperty(WebPropertyManager.CAPTURE, WebPropertyManager.SECURE_CLASSPATH)) != null)
			m_secure_classpath = tmp;
	}
	
	/**
	 *	This function will check for the security providers installed at
	 *	runtime. If a provider is named in the properties file then try
	 *	to set it to be the highest position security provider. If this
	 *	does not work then display a message then try to use the default
	 *	security providers.
	 *
	 *	The "<JRE_HOME>\lib\security\java.security" file contains entries
	 *	like "security.provider.1=XXXXXXXX". These should already have been
	 *	installed.
	 *	 
	 *	@return rtn							The current list of installed providers.
	 *	@throws WebCollatorException		Error.
	 */
	public final Provider[] checkSecurityProviders()throws WebCollatorException
	{				
		//get the list of installed providers. this will allow the original providers
		//to be restored.
		Provider[] rtn = Security.getProviders();
		
		if(m_debug) {
			WebProxyServer.toScreen("Original providers\n");
			for (int i = 0; i < rtn.length; i++) {
				WebProxyServer.toScreen("["+ (i+1) +"]" +  rtn[i]+"\n");
			}
		}

		//TODO AA there is an issue loading one (SunJCE) of the providers manually (we do no find jre\lib\ext\sunjce_provider.jar) but jvm does know how to find it
		// we will use defaults and order from jvm
		// set defaults in jvm to following (java 5)
		/*
		 * security.provider.1=sun.security.provider.Sun
		security.provider.2=com.sun.net.ssl.internal.ssl.Provider
		security.provider.3=sun.security.rsa.SunRsaSign
		security.provider.4=com.sun.crypto.provider.SunJCE
		security.provider.5=sun.security.jgss.SunProvider
		security.provider.6=com.sun.security.sasl.Provider
		security.provider.7=org.bouncycastle.jce.provider.BouncyCastleProvider
		 */
		
		//all the currentlt installed security providers could be removed here
		//but don't because the required providers will be inserted at the
		//start of the list. when the list is restored all of the providers
		//are removed then the ones in the list "rtn" are restored.
		
		//if there are any entries in the "SECURE_CLASSPATH" property in the
		//properties file then create a url classloader to load them.
		// If we want to load /reorder com.sun.crypto.provider.SunJCE
		// class path must be set to location of sunjce_provider.jar e.g. C:\Program Files (x86)\Scapa Platform\eclipse\jre\lib\ext\sunjce_provider.jar
		URLClassLoader url_loader = null;		
		if(!this.m_secure_classpath.equalsIgnoreCase(""))//$NON-NLS-1$
		{
			StringTokenizer tokenizer = new StringTokenizer(this.m_secure_classpath, ";");//$NON-NLS-1$
			int size = tokenizer.countTokens();
			URL[] urls = new URL[size];
			boolean bad_urls = false;
			
			for(int a=0; ((int)a) < ((int)size); ++a)
			{
				try
				{
					File temp_file = new File(tokenizer.nextToken());
					urls[a] = (temp_file.toURI()).toURL(); //to handle spaces in the file url
				}
				catch(Throwable thr)
				{
					if(this.m_debug_errors)
					{
						thr.printStackTrace();
					}//if.
					
					url_loader = null;
					
					bad_urls = true;
					
					break;
				}//try/catch.
			}//for.
			
			if(!bad_urls)
			{
				try
				{
					url_loader = new URLClassLoader(urls, this.getClass().getClassLoader());
				}
				catch(SecurityException se)
				{
					if(this.m_debug_errors)
					{
						se.printStackTrace();
					}//if.
					
					url_loader = null;
				}//try/catch.
			}//if.			
		}//if.
										
		
		//try to load the default SUN JSSE security providers.		
		
		//AA skip this - configuration is stored with "our" jvm in java.security file under \eclipse\jre\lib\security
		// they should be already loaded and we can set defaults there
		// there is a problem loading class com.sun.crypto.provider.SunJCE manually if we do not set classpath. 
		// It is loaded OK by jvm but we may not be picking up the path correctly
		// should not be an issue java 7 as this class is part of jvm. Older jvm (5) uses extension class sunjce_provider.jar from jre\lib\ext
		/*								  
		for(int a=0; ((int)a)< ((int)m_DEFAULT_SECURITY_PROVIDERS.length); ++a)
		{						
			try
			{
				Class provider_cls = null;
				
				if(url_loader == null)
				{
					//load using the current classloader.
					provider_cls = Class.forName(m_DEFAULT_SECURITY_PROVIDERS[a]);
				}
				else
				{
					//load using the url classloader.
					provider_cls = Class.forName(m_DEFAULT_SECURITY_PROVIDERS[a],
												 true,
												 url_loader);
				}//if.
				
				Provider provider = (Provider)provider_cls.newInstance();
				//check if the provider has already been installed.
				String p_name = provider.getName();				
				Provider temp_provider = Security.getProvider(p_name);				
				if(temp_provider != null)
				{
					//remove it so that it can be added at the expected position.
					Security.removeProvider(p_name);
				}//if.
												
				int prov_position = Security.insertProviderAt(provider, (a+1));
				
				//now check if the provider was added at the expected position.
				//if not display a warning message.
				
				if( ((int)prov_position) != ((int)(a+1)) )
				{
					if(m_debug_errors)
					{
						StringBuffer temp_buffer = new StringBuffer();
						temp_buffer.append(WebStrings.getString("HTTP_HELPER_BUFFER_ERR_ADD_SEC_PROV"));
						temp_buffer.append(" \"");
						temp_buffer.append(m_DEFAULT_SECURITY_PROVIDERS[a]);
						temp_buffer.append("\". ");
						temp_buffer.append(WebStrings.getString("HTTP_HELPER_BUFFER_CANT_ADD_POS"));
						temp_buffer.append(" [");
						temp_buffer.append(String.valueOf((a+1)));
						temp_buffer.append("]. ");
						temp_buffer.append(WebStrings.getString("HTTP_HELPER_BUFFER_INSERT_INDEX"));
						temp_buffer.append("[");
						temp_buffer.append(String.valueOf(prov_position));
						temp_buffer.append("]\n");
						temp_buffer.append(WebStrings.getString("HTTP_HELPER_BUFFER_UNEXPC_SEC_PROV"));
						temp_buffer.append("\n");
						
						WebHelper.toScreen(temp_buffer.toString());
					}
					
				}//if.
				
				if(m_debug)
				{
					StringBuffer temp_buffer = new StringBuffer();
					temp_buffer.append(WebStrings.getString("HTTP_HELPER_BUFFER_SEC_PROVIDER"));
					temp_buffer.append(" \"");
					temp_buffer.append(m_DEFAULT_SECURITY_PROVIDERS[a]);
					temp_buffer.append("\" ");
					temp_buffer.append(WebStrings.getString("HTTP_HELPER_BUFFER_ADD_POS"));
					temp_buffer.append(" (");
					temp_buffer.append(String.valueOf(prov_position));
					temp_buffer.append("):");
					temp_buffer.append("\n");
					temp_buffer.append("[");
					temp_buffer.append(WebStrings.getString("HTTP_HELPER_BUFFER_NAME"));
					temp_buffer.append(" ");
					temp_buffer.append(provider.getName());
					temp_buffer.append("\n");
					temp_buffer.append(WebStrings.getString("HTTP_HELPER_BUFFER_CLASS"));
					temp_buffer.append(" ");
					temp_buffer.append(provider.getClass().getName());
					temp_buffer.append("\n");
					temp_buffer.append(WebStrings.getString("HTTP_HELPER_BUFFER_INFO"));
					temp_buffer.append(" ");
					temp_buffer.append(provider.getInfo());
					temp_buffer.append("\n");
					temp_buffer.append("]\n");
					
					WebHelper.toScreen(temp_buffer.toString());
				}									
			}
			catch(Throwable thr)
			{
				//error adding default sun security providers.
				if(m_debug_errors)
				{
					StringBuffer temp_buffer = new StringBuffer();
					temp_buffer.append(WebStrings.getString("HTTP_HELPER_BUFFER_ERR_ADD_SEC_PROV"));
					temp_buffer.append(" \"");
					temp_buffer.append(m_DEFAULT_SECURITY_PROVIDERS[a]);
					temp_buffer.append("\":");
					temp_buffer.append("\n[");
					temp_buffer.append(thr.getMessage());
					temp_buffer.append("]\n");					
					
					WebHelper.toScreen(temp_buffer.toString());
							
					thr.printStackTrace();
				}
				
			}//try/catch.
			
		}//for.
		*/
		
		//now check if there is a security provider named in the properties file.
		if(!this.m_security_provider.equalsIgnoreCase(""))
		{
			//yes. add it.(promote)
			try
			{								
				Class provider_cls = null;
				
				if(url_loader == null)
				{
					//load using the current classloader.
					provider_cls = Class.forName(this.m_security_provider);
				}
				else
				{
					//load using the url classloader.
					provider_cls = Class.forName(this.m_security_provider,
												 true,
												 url_loader);
				}//if.
				
				Provider provider = (Provider)provider_cls.newInstance();
				
				//check if the provider has already been installed.
				String p_name = provider.getName();				
				Provider temp_provider = Security.getProvider(p_name);
				if(temp_provider != null)
				{
					//remove it so that it can be added at the expected position.
					Security.removeProvider(p_name);
				}//if.								
				
				//no. the provider has not been installed.
				//add at position 1.
				int prov_position = Security.insertProviderAt(provider, 1);
				
				//now check if the provider was added at the expected position.
				//if not display a warning message.
				
				if( ((int)prov_position) != ((int)1) )
				{
					if(m_debug_errors)
					{
						StringBuffer temp_buffer = new StringBuffer();
						temp_buffer.append(WebProxyPresentationStrings.get("HTTP_HELPER_BUFFER_ERR_ADD_SEC_PROV"));
						temp_buffer.append(" \"");
						temp_buffer.append(m_security_provider);
						temp_buffer.append("\". ");
						temp_buffer.append(WebProxyPresentationStrings.get("HTTP_HELPER_BUFFER_CANT_ADD_POS"));
						temp_buffer.append(" [");
						temp_buffer.append("1");
						temp_buffer.append("]. ");
						temp_buffer.append(WebProxyPresentationStrings.get("HTTP_HELPER_BUFFER_INSERT_INDEX"));
						temp_buffer.append("[");
						temp_buffer.append(String.valueOf(prov_position));
						temp_buffer.append("]\n");
						temp_buffer.append(WebProxyPresentationStrings.get("HTTP_HELPER_BUFFER_UNEXPC_SEC_PROV"));
						temp_buffer.append("\n");
						
						WebProxyServer.toScreen(temp_buffer.toString());
					}
					
				}//if.
				
				if(m_debug)
				{
					StringBuffer temp_buffer = new StringBuffer();
					temp_buffer.append(WebProxyPresentationStrings.get("HTTP_HELPER_BUFFER_SEC_PROVIDER"));
					temp_buffer.append(" \"");
					temp_buffer.append(m_security_provider);
					temp_buffer.append("\" ");
					temp_buffer.append(WebProxyPresentationStrings.get("HTTP_HELPER_BUFFER_ADD_POS"));
					temp_buffer.append("(");
					temp_buffer.append(String.valueOf(prov_position));
					temp_buffer.append("):");
					temp_buffer.append("\n");
					temp_buffer.append("[");
					temp_buffer.append(WebProxyPresentationStrings.get("HTTP_HELPER_BUFFER_NAME"));
					temp_buffer.append(" ");
					temp_buffer.append(provider.getName());
					temp_buffer.append("\n");
					temp_buffer.append(WebProxyPresentationStrings.get("HTTP_HELPER_BUFFER_CLASS"));
					temp_buffer.append(" ");
					temp_buffer.append(provider.getClass().getName());
					temp_buffer.append("\n");
					temp_buffer.append(WebProxyPresentationStrings.get("HTTP_HELPER_BUFFER_INFO"));
					temp_buffer.append(" ");
					temp_buffer.append(provider.getInfo());
					temp_buffer.append("\n");
					temp_buffer.append("]\n");					
					
					WebProxyServer.toScreen(temp_buffer.toString());
				}									
			}
			catch(Throwable thr)
			{
				//display an error message.
				StringBuffer temp_buffer = new StringBuffer();
				temp_buffer.append(WebProxyPresentationStrings.get("HTTP_HELPER_BUFFER_ERR_ADD_SEC_PROV"));
				temp_buffer.append(" \"");
				temp_buffer.append(m_security_provider);
				temp_buffer.append("\":");
				temp_buffer.append("\n[");
				temp_buffer.append(thr.getMessage());
				temp_buffer.append("]\n");
				temp_buffer.append(WebProxyPresentationStrings.get("HTTP_HELPER_BUFFER_SEC_PROV_USED"));
				temp_buffer.append("\n");
				
				//display an error message.
				String err_msg = temp_buffer.toString();
							    												
				if(m_debug_errors)
				{
					WebProxyServer.toScreen(err_msg);
					
					thr.printStackTrace();
				}
			}//try/catch.
		}//if.
		
		//now check that there is 1 or more security providers installed.
		Provider[] installed_providers = Security.getProviders();	
		if(installed_providers == null)
		{
			String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_ZERO_SEC_PROV_INST");
			throw (new WebCollatorException(err_msg));
		}//if.
		
		if( ((int)installed_providers.length) == ((int)0) )
		{
			String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_ZERO_SEC_PROV_INST");
			throw (new WebCollatorException(err_msg));
		}//if.
		
		if(this.m_debug)		
		{
			//print information on all the installed security providers.
			for(int a=0; ((int)a)< ((int)installed_providers.length); ++a)
			{
				StringBuffer temp_buffer = new StringBuffer();
				temp_buffer.append(WebProxyPresentationStrings.get("HTTP_HELPER_BUFFER_INST_SEC_PROV"));
				temp_buffer.append(" (");
				temp_buffer.append(String.valueOf((a+1)));
				temp_buffer.append("):");
				temp_buffer.append("\n[");
				temp_buffer.append(WebProxyPresentationStrings.get("HTTP_HELPER_BUFFER_NAME"));
				temp_buffer.append(" ");
				temp_buffer.append(installed_providers[a].getName());
				temp_buffer.append("\n");
				temp_buffer.append(WebProxyPresentationStrings.get("HTTP_HELPER_BUFFER_CLASS"));
				temp_buffer.append(" ");
				temp_buffer.append(installed_providers[a].getClass().getName());
				temp_buffer.append("\n");
				temp_buffer.append(WebProxyPresentationStrings.get("HTTP_HELPER_BUFFER_INFO"));
				temp_buffer.append(" ");
				temp_buffer.append(installed_providers[a].getInfo());
				temp_buffer.append("\n");
				temp_buffer.append("]\n");				
				
				WebProxyServer.toScreen(temp_buffer.toString());
			}//for.
			
		}//if/else.
		
		return (rtn);
		
	}//function.	
	
	/**
	 *	Restores the named security providers.
	 *
	 *	@param providers					The security providers to restore.
	 *	@throws WebCollatorException		Error.
	 */
	public final void restoreSecurityProviders(Provider[] providers)
													throws WebCollatorException
	{				
		try
		{
			if(providers == null)
			{
				return;
			}//if.
			
			if( ((int)providers.length) == ((int)0) )
			{
				return;
			}//if.						
			
			//remove all the installed providers.
			Provider[] current = Security.getProviders();			
			if(current != null)
			{
				if( ((int)current.length) != ((int)0) )
				{
					for(int a=0; ((int)a) < ((int)current.length); ++a)
					{																		
						//remove provider.
						Security.removeProvider(current[a].getName());																			
					}//for.
				}//if.
			}//if.			
			
			//now restore the named providers.
			for(int a=0; ((int)a) < ((int)providers.length); ++a)
			{
				int added_at = Security.insertProviderAt(providers[a],(a+1));
				
				//if the provider was not added at the expected position then
				//display a warning message.
				if( ((int)added_at) != ((int)(a+1)) )
				{
					if(m_debug_errors)
					{
						StringBuffer temp_buffer = new StringBuffer();
						temp_buffer.append(WebProxyPresentationStrings.get("HTTP_HELPER_BUFFER_ERR_RESTOR_SEC"));
						temp_buffer.append(" \"");
						temp_buffer.append(providers[a]);
						temp_buffer.append("\". ");
						temp_buffer.append(WebProxyPresentationStrings.get("HTTP_HELPER_BUFFER_CANT_ADD_POS"));
						temp_buffer.append(" [");
						temp_buffer.append(String.valueOf((a+1)));
						temp_buffer.append("]. ");
						temp_buffer.append(WebProxyPresentationStrings.get("HTTP_HELPER_BUFFER_INSERT_INDEX"));
						temp_buffer.append("[");
						temp_buffer.append(String.valueOf(added_at));
						temp_buffer.append("]\n");
						temp_buffer.append(WebProxyPresentationStrings.get("HTTP_HELPER_BUFFER_UNEXPC_SEC_PROV"));
						temp_buffer.append("\n");
						
						WebProxyServer.toScreen(temp_buffer.toString());
					}
				}//if.
			}//for.
		}
		catch(Throwable thr)
		{
			throw (new WebCollatorException(thr));
		}//try/catch.
		
	}//function.
}
