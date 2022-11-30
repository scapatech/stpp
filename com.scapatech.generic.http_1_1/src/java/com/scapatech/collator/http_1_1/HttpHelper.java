package com.scapatech.collator.http_1_1;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.net.SocketException;
import java.net.URL;
import java.net.URLClassLoader;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.Provider;
import java.security.Security;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;
import java.util.zip.GZIPInputStream;

import org.eclipse.core.runtime.Platform;
import org.osgi.framework.Bundle;

//import sun.security.tools.KeyTool;

import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.properties.HTTPPropertyManager;
import com.scapatech.utils.Utilities;

public final class HttpHelper
{
	public static final Object		m_WRITE_TO_FILE_LOCK = new Object();
	
	public static final String		CONNECTOR_NAME = "com.scapatech.generic.http_1_1";
	public static final String		CONNECTOR_SHORTNAME = "http_1_1";
	
	public static final String		MEDIATOR_JAR_NAME = "http.jar";
	
	public static final String 		m_DEFAULT_HTTP_CAPTURE_PORT = "18181";//$NON-NLS-1$
	
	public static final String 		m_DEFAULT_TARGET_SERVER_HTTP_VERSION = "1.1";//$NON-NLS-1$
	
	public static final String 		m_DEFAULT_CLIENT_HTTP_VERSION = "1.1";//$NON-NLS-1$		
	
	public static final String 		m_DEFAULT_KEYSTORE_ROOT_ALIAS = "scapa";//$NON-NLS-1$
	
	public static final String 		m_DEFAULT_SECURE_ALGORITHM = "TLS";//$NON-NLS-1$	
	
	public static final String 		m_DEFAULT_KEYSTORE = Utilities.stdPath("applications\\" + CONNECTOR_NAME + "\\scapa_key_store.jks");//$NON-NLS-1$
	public static final String 		m_DEFAULT_KEYSTORE_PASSWORD = "changeit";//$NON-NLS-1$
	public static final String 		m_DEFAULT_KEYSTORE_TYPE = "jks";//$NON-NLS-1$	
	public static final String		m_DEFAULT_KEYSTORE_ALIAS_PASSWORD = "changeit";//$NON-NLS-1$
	
	public static final String 		m_DEFAULT_KEYSTORE_CACERTS = System.getProperty("java.home")+"\\lib\\security\\cacerts";//$NON-NLS-1$
	public static final String 		m_DEFAULT_KEYSTORE_CACERTS_PASSWORD = "changeit";//$NON-NLS-1$
	public static final String 		m_DEFAULT_KEYSTORE_CACERTS_TYPE = "jks";//$NON-NLS-1$
	
	public static final String 		m_DEFAULT_SECURE_PROVIDER = "sun.security.provider.Sun";//$NON-NLS-1$
	public static final String 		m_DEFAULT_KEY_ALG = "RSA";//$NON-NLS-1$
	public static final String 		m_DEFAULT_KEY_SIZE = "1024";//$NON-NLS-1$
	public static final String 		m_DEFAULT_SIG_ALG = "MD5withRSA";//$NON-NLS-1$
	public static final String 		m_DEFAULT_VALIDITY = "1";//$NON-NLS-1$
	
	public static final String[] 	m_DEFAULT_SECURITY_PROVIDERS 
												= new String[]{
													"sun.security.provider.Sun",//$NON-NLS-1$
											  		"com.sun.net.ssl.internal.ssl.Provider",//$NON-NLS-1$
											  		"com.sun.rsajca.Provider",//$NON-NLS-1$
											  		"com.sun.crypto.provider.SunJCE",//$NON-NLS-1$
											  		"sun.security.jgss.SunProvider"};//$NON-NLS-1$
	
	private PropertyManager 		m_property_manager = null;
	
	private boolean 				m_debug = false;
	private boolean 				m_debug_errors = false;
	
	private String					m_provider = "";//$NON-NLS-1$
	private String 					m_key_alg = "";//$NON-NLS-1$
	private String 					m_key_size = "";//$NON-NLS-1$
	private String 					m_sig_alg = "";//$NON-NLS-1$
	private String 					m_validity = "";//$NON-NLS-1$
	
	private String 					m_security_provider = "";//$NON-NLS-1$	
	private String 					m_secure_classpath = "";//$NON-NLS-1$
	
	private static final String[] 	m_ECLIPSE_BUNDLES = new String[]{"org.eclipse.core.runtime",//$NON-NLS-1$
	        														 "org.eclipse.swt.win32",//$NON-NLS-1$
	        														 "org.eclipse.jface",//$NON-NLS-1$ 
	        														 "org.eclipse.ui.workbench",//$NON-NLS-1$        					 										 
        					 										 "org.eclipse.hyades.statistical.ui"};//$NON-NLS-1$
		
	private static final String		m_ECLIPSE_OSGI = "org.eclipse.osgi_";//$NON-NLS-1$
	private static final String		m_ECLIPSE_CORE_RUNTIME_BUNDLE = "org.eclipse.core.runtime";//$NON-NLS-1$		
				
	private static List 			m_CLASS_PATH_LIST = null;		
	private static String			m_CLASS_PATH = null;
	
	private static final String		m_ORACLE_FORMS_DEFAULT_PORT = "9000";//$NON-NLS-1$
	
	private static String JVM_PATH = System.getProperty("java.home") + "\\bin\\javaw.exe";
	
	private static final boolean useNewSimplerTechniqueAvoidingEclipseDependencies = true;
	
	public final synchronized Object getWriteLock()
	{
		return (m_WRITE_TO_FILE_LOCK);
	}
	
	public HttpHelper(boolean set_eclipse_classpath)throws HttpCollatorException
	{	
		openPropertiesFile();
		
		try
		{
			if(set_eclipse_classpath)
			{
				setEclipseClassPath();
			}
		}
		catch(Throwable thr)
		{
			if(m_debug_errors)
			{
		    	thr.printStackTrace();
		    }
		}
		
		String instPath = Utilities.getEnvironmentVariable("SCAPA_INST", null);

		if (instPath != null)
			JVM_PATH = instPath + "eclipse\\jre\\bin\\javaw.exe";
	}
	
	/**
	 *	Constructor.	 	 
	 *
	 *	@throws HttpCollatorException		Error.
	 */
	public HttpHelper()throws HttpCollatorException
	{	
		openPropertiesFile();
		
		try
		{
			setEclipseClassPath();
		}
		catch(Throwable thr)
		{
			if(m_debug_errors)
			{
		    	thr.printStackTrace();
		    }
		}
		
	}//constructor.
	
	public final void runJavaInExternalProcess(String 		java_class_name,
											   String[] 	args)throws HttpCollatorException
	{
		try
		{
			String std_path = Utilities.getStdPath();
			
			String parent_dir = getParentDirName(std_path);
						
			String secure_classpath = getValidSecureClassPath();
			
			String java_class_path = getSystemClassPath();
			
			StringBuffer buffy1 = new StringBuffer();
			buffy1.append(System.getProperty("java.home"));//$NON-NLS-1$
			buffy1.append("\\bin\\javaw.exe");//$NON-NLS-1$						
			
			StringBuffer buffy2 = new StringBuffer();
			buffy2.append("-Dscapa.root=");//$NON-NLS-1$
			buffy2.append(std_path);
			
			StringBuffer buffy3 = new StringBuffer();			
			buffy3.append("\"");//$NON-NLS-1$
			buffy3.append(std_path);
			buffy3.append("\\bin;");//$NON-NLS-1$			
			buffy3.append(parent_dir);
			buffy3.append("\\com.scapatech.sdom\\bin;");//$NON-NLS-1$			
			buffy3.append(parent_dir);
			buffy3.append("\\com.scapatech.utils\\bin;");//$NON-NLS-1$			
			buffy3.append(parent_dir);
			buffy3.append("\\" + CONNECTOR_NAME + "\\bin;");//$NON-NLS-1$									
			buffy3.append(java_class_path);
			if(m_CLASS_PATH != null)
			{
				buffy3.append(m_CLASS_PATH);
			}
			buffy3.append(std_path);
			buffy3.append("\\runtime\\scapa.jar;");//$NON-NLS-1$			
			buffy3.append(parent_dir);
			buffy3.append("\\com.scapatech.sdom");//$NON-NLS-1$
			buffy3.append(getScapaVersionOf("com.scapatech.sdom"));//$NON-NLS-1$
			buffy3.append("\\runtime\\sdom.jar;");//$NON-NLS-1$
			buffy3.append(parent_dir);
			buffy3.append("\\com.scapatech.utils");//$NON-NLS-1$
			buffy3.append(getScapaVersionOf("com.scapatech.utils"));			
			buffy3.append("\\runtime\\utils.jar;");//$NON-NLS-1$
			buffy3.append(std_path);
			buffy3.append("\\runtime\\jsse.jar;");//$NON-NLS-1$
			buffy3.append(std_path);
			buffy3.append("\\runtime\\jnet.jar;");//$NON-NLS-1$
			buffy3.append(std_path);
			buffy3.append("\\runtime\\jcert.jar;");//$NON-NLS-1$
			buffy3.append(std_path);
			buffy3.append("\\applications\\" + CONNECTOR_NAME + "\\" + MEDIATOR_JAR_NAME + ";");//$NON-NLS-1$
			buffy3.append(secure_classpath);
			buffy3.append("\"");//$NON-NLS-1$
			
			StringBuffer buffy4 = new StringBuffer();
			
			String[] run_str_array = null;
			
			if(args != null)
			{
				run_str_array = new String[5+args.length];
				
				for(int a=0; a<args.length; ++a)
				{
					run_str_array[5+a] = args[a];
				}
			}
			else
			{
				run_str_array = new String[5];
			}
			
			run_str_array[0] = buffy1.toString();
			run_str_array[1] = buffy2.toString();
			run_str_array[2] = "-classpath";//$NON-NLS-1$
			run_str_array[3] = buffy3.toString();
			run_str_array[4] = java_class_name;						
			
			runExternalProcess(run_str_array,
							   m_debug, 
							   m_debug_errors);	        						
	     }
	     catch(Throwable thr)
	     {
			if(thr instanceof HttpCollatorException)
			{
				throw ((HttpCollatorException)thr);
			}
			else
			{
				throw (new HttpCollatorException(thr.getMessage()));
			}
	     }
	}
			
	public final synchronized ArrayList checkOracleFormsResponse(String 			oracle_forms_proxy_host,
																 int				oracle_forms_proxy_port,
																 HttpRequest		http_request,
																 HttpResponse		http_response,
																 boolean			debug,
																 boolean			debug_errors)throws HttpCollatorException
	{						
		ArrayList rtn = new ArrayList();
				
		try
		{
			HttpBody http_body = http_response.getHttpBody();
			
			if(http_body == null)
			{
				String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_NO_BODY");
				throw (new HttpCollatorException(err_msg));
			}
			
			String str1 = http_body.getBody();
			
			if(str1 == null)
			{
				String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_EMPTY_BUFFER");
				throw (new HttpCollatorException(err_msg));
			}
			
			StringBuffer string_buffer = new StringBuffer(str1);			

			synchronized(string_buffer)
			{																																									
				//get and replace the "serverHost".
				
				String server_host = "";
				boolean content_length = false;
				boolean chunked = false;
				HttpHeader temp_header = null;
				
				if(http_response.getHeader("Content-Length") != null)//$NON-NLS-1$
				{										
					content_length = true;
				}
				
				if((temp_header=http_response.getHeader("Transfer-Encoding")) != null)//$NON-NLS-1$
				{												
					if(temp_header.getValue().equalsIgnoreCase("chunked"))//$NON-NLS-1$
					{												
						chunked = true;
					}
				}
								
				Counter count_1 = new Counter();
				
				try
				{
					if(content_length || !chunked)
					{
						server_host = getAndReplaceData("serverHost",//$NON-NLS-1$
														string_buffer,
														http_request,
														http_response,
														oracle_forms_proxy_host,
														true,
														count_1);														
					}					
					else
					{
						server_host = getAndReplaceData("serverHost",//$NON-NLS-1$
														string_buffer,
														http_request,
														http_response,
														oracle_forms_proxy_host,
														false,
														count_1);																												
					}
					
					if(server_host.indexOf(":") != -1)//$NON-NLS-1$
					{
						StringTokenizer tokenizer = new StringTokenizer(server_host,
																		":");//$NON-NLS-1$
						server_host = tokenizer.nextToken();												
					}									
				}
				catch(Throwable thr)
				{
					if(debug_errors)
					{
						thr.printStackTrace();
					}
					
					return (rtn);
				}
				
				if(server_host.length() > 0)
				{
					rtn.add(server_host);
				}
								
				//get and replace the "serverPort".	
							
				String server_port = "";//$NON-NLS-1$
				
				if(content_length || !chunked)
				{
					server_port = getAndReplaceData("serverPort",//$NON-NLS-1$
													string_buffer,
													http_request,
													http_response,
													String.valueOf(oracle_forms_proxy_port),
													true,
													count_1);																										
				}
				else
				{
					server_port = getAndReplaceData("serverPort",//$NON-NLS-1$
													string_buffer,
													http_request,
													http_response,
													String.valueOf(oracle_forms_proxy_port),
													false,
													count_1);																										
				}
											
				if(server_port.length() > 0)
				{
					rtn.add(server_port);
				}
				
				if(!(count_1.getCount() >= 1))
				{										
					return (new ArrayList());
				}
				
				if(content_length || !chunked)
				{										
 					replaceNameValue("serverHost", oracle_forms_proxy_host, string_buffer);//$NON-NLS-1$

					replaceNameValue("serverPort", String.valueOf(oracle_forms_proxy_port), string_buffer);//$NON-NLS-1$
 					
 					if(content_length)
 					{
						if(	(oracle_forms_proxy_host.length() != server_host.length())
							||
							(oracle_forms_proxy_port != Integer.parseInt(server_port))
						  )
						{																
							recalculateContentLength(http_response,
													 string_buffer);
						}					
					}					
					
					//replace the 'HttpBody' in the HTTP response.				
					HttpBody new_http_body = new HttpBody(string_buffer.toString());
					http_response.setModified(true);
					http_response.setHttpBody(new_http_body);																									
				}
								
				if(chunked)
				{																														
					if(	(oracle_forms_proxy_host.length() != server_host.length())
						||
						(oracle_forms_proxy_port != Integer.parseInt(server_port))
					  )
					{								
						processChunkedResponse(http_response);
						boolean ok = modifyChunkedResponse(http_response,
														   http_request,
											  			   server_host,
											  			   server_port,
											  			   oracle_forms_proxy_host,
											  			   oracle_forms_proxy_port,
											  			   debug_errors);
											  			  
						if(!ok)
						{
							ok = modifyChunkedResponse(http_response,
													   http_request,
											  		   server_host,
											  		   server_port,
											  		   oracle_forms_proxy_host,
											  		   oracle_forms_proxy_port,
											  		   debug_errors);
											  		   
							if(!ok)
							{
								String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_LOCATE_STRING");
								throw (new HttpCollatorException(err_msg));
							}
						}
					}
				}																																					
			}						
		}
		catch(Throwable thr)
		{
			if(thr instanceof HttpCollatorException)
			{
				throw ((HttpCollatorException)thr);
			}
			else
			{
				throw (new HttpCollatorException(thr.getMessage()));
			}
		}		
		
		return (rtn);
	}

	private final synchronized int replaceNameValue(String			name,
												 	String			new_value,
												 	StringBuffer 	original_str)throws HttpCollatorException
	{
		try
		{
			int rtn = 0;
			
			String s1 = original_str.toString().toLowerCase();
			int cursor = 0;
			
			while((cursor=s1.indexOf(name.toLowerCase(), cursor)) != -1)
			{
				int start = cursor;
				++cursor;
				
				try
				{
					//@
					//name = "NAME"								
																					
					while(s1.charAt(start) != '=')//$NON-NLS-1$
					{
						++start;
					}
					
					//     @
					//name = "NAME"
					
					++start;
					
					//      @
					//name = "NAME"
					
					while(s1.charAt(start) == ' ')//$NON-NLS-1$
					{
						++start;
					}
					
					//       @
					//name = "NAME"
					
					boolean quoted_name = false;
					
					if(s1.charAt(start) == '"')//$NON-NLS-1$
					{
						quoted_name = true;
						++start;
						
						//        @
						//name = "NAME"
					}
					
					//        @
					//name = "NAME"
					
					if(s1.charAt(start) == '\'')//$NON-NLS-1$
					{										
						//must be a script variable. skip this one.
						continue;
					}
					
					int name_start = start;
					int name_end = -1;
					
					if(quoted_name)
					{
						while(s1.charAt(start) != '"')//$NON-NLS-1$
						{
							++start;
						}
						
						//            @
						//name = "NAME"
						
						name_end = start;
					}
					else
					{
						while( (s1.charAt(start) != ' ') && (s1.charAt(start) != '\r') //$NON-NLS-1$ //$NON-NLS-2$
								&& (s1.charAt(start) != '\n') && (s1.charAt(start) != ';')//$NON-NLS-1$ //$NON-NLS-2$ 
								&& (s1.charAt(start) != '>') && (s1.charAt(start) != '\t') )//$NON-NLS-1$ //$NON-NLS-2$
						{
							++start;
						}
						
						//           @
						//name = NAME
						
						name_end = start;
					}
					
					++rtn;
									
					original_str.replace(name_start,
										 name_end,
										 new_value);
				}
				catch(Throwable thr)
				{					
				}
			}
			
			return (rtn);
		}
		catch(Throwable thr)
		{
			if(thr instanceof HttpCollatorException)
			{
				throw ((HttpCollatorException)thr);
			}
			else
			{
				throw (new HttpCollatorException(thr.getMessage()));
			}
		}
	}

	private final synchronized String getAndReplaceParamString(String			param_str,
													 		   StringBuffer		original_str,
													 		   HttpRequest		http_request,
													 		   HttpResponse		http_response,													 		   
													 		   String			new_value,
													 		   boolean			modify,
													 		   Counter			counter)throws HttpCollatorException
	{
		try
		{
			String rtn = "";//$NON-NLS-1$
					
			String s1 = original_str.toString().toLowerCase();						
			int cursor = 0;
			
			while((cursor=s1.indexOf("PARAM".toLowerCase(), cursor)) != -1)//$NON-NLS-1$
			{
				int start = cursor;
				++cursor;
				
				try
				{										
					// @
					//<PARAM name= "NAME"    value= "VALUE" >										
					
					while(s1.charAt(start) != ' ')//$NON-NLS-1$
					{
						++start;
					}
					
					//      @
					//<PARAM name= "NAME"    value= "VALUE" >										
					
					while(s1.charAt(start) == ' ')//$NON-NLS-1$
					{
						++start;
					}
					
					//       @
					//<PARAM name= "NAME"    value= "VALUE" >										
					
					if(	(s1.charAt(start) != 'n') || (s1.charAt(start+1) != 'a')//$NON-NLS-1$ //$NON-NLS-2$
						|| (s1.charAt(start+2) != 'm') || (s1.charAt(start+3) != 'e') )//$NON-NLS-1$ //$NON-NLS-2$
					{										
						continue;
					}
					
					while(s1.charAt(start) != '=')//$NON-NLS-1$
					{
						++start;
					}
					
					//           @
					//<PARAM name= "NAME"    value= "VALUE" >
					
					++start;
					
					//            @
					//<PARAM name= "NAME"    value= "VALUE" >
					
					while(s1.charAt(start) == ' ')//$NON-NLS-1$
					{
						++start;
					}
					
					//             @
					//<PARAM name= "NAME"    value= "VALUE" >
					
					boolean quoted_name = false;
					
					if(s1.charAt(start) == '"')//$NON-NLS-1$
					{
						quoted_name = true;
						++start;
						
						//              @
						//<PARAM name= "NAME"    value= "VALUE" >
					}
					
					//              @
					//<PARAM name= "NAME"    value= "VALUE" >
					
					if(s1.charAt(start) == '\'')//$NON-NLS-1$
					{										
						//must be a script variable. skip this one.
						continue;
					}
					
					int name_start = start;
					int name_end = -1;
					
					if(quoted_name)
					{
						while(s1.charAt(start) != '"')//$NON-NLS-1$
						{
							++start;
						}
						
						//                  @
						//<PARAM name= "NAME"    value= "VALUE" >
						
						name_end = start;
					}
					else
					{													
						while(s1.charAt(start) != ' ')//$NON-NLS-1$
						{															
							++start;
						}
						
						//                 @
						//<PARAM name= NAME    value= "VALUE" >
						
						name_end = start;
					}
					
					String param_name = s1.substring(name_start,
													 name_end);
			
					if(!param_name.equalsIgnoreCase(param_str))
					{										
						//not the search parameter.
						continue;
					}
					
					//found the search parameter.								
					
					if(quoted_name)
					{
						++start;
						
						//                   @
						//<PARAM name= "NAME"    value= "VALUE" >
					}
					
					//                 @
					//<PARAM name= NAME    value= "VALUE" >
					
					while(s1.charAt(start) == ' ')//$NON-NLS-1$
					{
						++start;
					}
					
					//                       @
					//<PARAM name= "NAME"    value= "VALUE" >
					
					if( (s1.charAt(start) != 'v') || (s1.charAt(start+1) != 'a')//$NON-NLS-1$ //$NON-NLS-2$
						|| (s1.charAt(start+2) != 'l') || (s1.charAt(start+3) != 'u')//$NON-NLS-1$ //$NON-NLS-2$
						|| (s1.charAt(start+4) != 'e') )//$NON-NLS-1$
					{										
						continue;
					}
					
					while(s1.charAt(start) != '=')//$NON-NLS-1$
					{
						++start;
					}
					
					//                            @
					//<PARAM name= "NAME"    value= "VALUE" >
					
					++start;
					
					//                             @
					//<PARAM name= "NAME"    value= "VALUE" >
					
					while(s1.charAt(start) == ' ')//$NON-NLS-1$
					{
						++start;
					}
					
					//                              @
					//<PARAM name= "NAME"    value= "VALUE" >
					
					boolean quoted_value = false;
					
					if(s1.charAt(start) == '"')//$NON-NLS-1$
					{
						quoted_value = true;
						++start;
						
						//                               @
						//<PARAM name= "NAME"    value= "VALUE" >
					}
					
					//                               @
					//<PARAM name= "NAME"    value= "VALUE" >
					
					if(s1.charAt(start) == '\'')//$NON-NLS-1$
					{										
						//must be a script variable. skip this one.
						continue;
					}
					
					int value_start = start;
					int value_end = -1;
					
					if(quoted_value)
					{
						while(s1.charAt(start) != '"')//$NON-NLS-1$
						{
							++start;
						}
						
						//                                    @
						//<PARAM name= "NAME"    value= "VALUE" >										
					}
					else
					{
						while( (s1.charAt(start) != ' ') && (s1.charAt(start) != '>') )//$NON-NLS-1$ //$NON-NLS-2$
						{
							++start;
						}
						
						//                                   @
						//<PARAM name= "NAME"    value= VALUE >
						//
						//	OR
						//
						//                                   @
						//<PARAM name= "NAME"    value= VALUE>										
					}
					
					counter.add();
					
					value_end = start;								
					
					rtn = s1.substring(value_start,
									   value_end);				
					
					if(modify)
					{															
						original_str.replace(value_start,
											 value_end,
											 new_value);											 										 
					}										
				}
				catch(Throwable thr)
				{					
				}
			}
			
			return (rtn);
		}
		catch(Throwable thr)
		{						
			if(thr instanceof HttpCollatorException)
			{
				throw ((HttpCollatorException)thr);
			}
			else
			{
				throw (new HttpCollatorException(thr.getMessage()));
			}
		}
	}
      		 
	/**
	 *	There isn't a generic way of identifying the Oracle Forms HTML page in the URL of the HTTP request
	 *	so just look for the required parameters in all until they are found.
	 *
	 *	There is 2 ways the parameter data is stored in the HTML. A script and a non-script version.
	 *	Try to get the non-script version first.
	 */
	private final synchronized String getAndReplaceData(String			param_str,
													 	StringBuffer	original_str,
													 	HttpRequest		http_request,
													 	HttpResponse	http_response,													 		   
													 	String			new_value,
													 	boolean			modify,
													 	Counter			counter)throws HttpCollatorException
	{				
		try		
		{
			String rtn = "";//$NON-NLS-1$
			
			//
			//
			//non-script search.
			//
			//
		//////////
		//////////
		//////////
			rtn = getAndReplaceParamString(param_str,
										   original_str,
										   http_request,
										   http_response,
										   new_value,
										   modify,
										   counter);
		//////////
		//////////
		//////////
		
			//
			//
			//script search.
			//
			//
		//////////
		//////////
		//////////						
			if(param_str.equalsIgnoreCase("serverHost"))
			{					
				//var xsname          = "VALUE"
				//var xdname          = "VALUE"
								
				String xsname = getAndReplaceScriptVariable("xsname",//$NON-NLS-1$
												  			original_str,
												  			new_value,
												  			modify,
												  			counter);
												  
				String xdname = getAndReplaceScriptVariable("xdname",//$NON-NLS-1$
												  			original_str,
												  			"",//$NON-NLS-1$
												  			modify,
												  			counter);
									
				if(xdname.length() > 0)
				{										
					if(xsname.indexOf(xdname) == -1)
					{
						xsname = new StringBuffer().append(xsname).append(xdname).toString();
					}
				}
				
				if( !(rtn.length() > 0) && (xsname.length() > 0) )
				{
					rtn = xsname;
				}								
			}
			else if(param_str.equalsIgnoreCase("serverPort"))//$NON-NLS-1$
			{
				//var xsport          = "VALUE"
				
				String xsport = getAndReplaceScriptVariable("xsport",//$NON-NLS-1$
									    		  			original_str,
									    		  			new_value,
									    		  			modify,
									    		  			counter);								
									    		  
				if( !(rtn.length() > 0) && (xsport.length() > 0) )
				{
					rtn = xsport;
				}
			}
		//////////
		//////////
		//////////
		
			//
			//
			//set the default values for parameters "serverHost" and "serverPort"
			//if the value found is an empty string.
			//
			//
		//////////
		//////////
		//////////
			if( (rtn.length() == 0) && (param_str.equalsIgnoreCase("serverHost")) )//$NON-NLS-1$
			{								
				HttpHeader host_header = http_request.getHeader("Host");//$NON-NLS-1$
				
				if(host_header == null)
				{
					String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_REQUEST_NO_HOST");
					throw (new HttpCollatorException(err_msg));
				}
				
				String host_str = host_header.getValue();
				
				if(host_str == null)
				{
					String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_REQUEST_NULL_HOST");
					throw (new HttpCollatorException(err_msg));
				}
				
				if(host_str.equalsIgnoreCase(""))
				{
					String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_REQUEST_EMPTY_HOST");
					throw (new HttpCollatorException(err_msg));
				}
				
				rtn = host_str;								
			}
			else if( (rtn.length() == 0) && (param_str.equalsIgnoreCase("serverPort")) )//$NON-NLS-1$
			{
				rtn = m_ORACLE_FORMS_DEFAULT_PORT;								
			}
		//////////
		//////////
		//////////
			
			return (rtn);
		}
		catch(Throwable thr)
		{
			if(thr instanceof HttpCollatorException)
			{
				throw ((HttpCollatorException)thr);
			}
			else
			{
				throw (new HttpCollatorException(thr.getMessage()));
			}
		}
	}
	
	private final synchronized String getAndReplaceScriptVariable(String			var_name,
																  StringBuffer		original_str,
																  String			new_value,
																  boolean			modify,
																  Counter			counter)throws HttpCollatorException
	{
		try
		{
			String rtn = "";//$NON-NLS-1$
			
			//var var_name          = "VALUE"
			
			String s1 = original_str.toString().toLowerCase();
			int cursor = 0;
			
			while((cursor=s1.indexOf(var_name.toLowerCase(), cursor)) != -1)
			{
				int start = cursor;
				++cursor;
				
				try
				{
					int t1 = start;
					
					//    @
					//var var_name          = "VALUE"
					
					--t1;
					
					//   @
					//var var_name          = "VALUE"
					
					while(s1.charAt(t1) == ' ')//$NON-NLS-1$
					{
						--t1;
					}
					
					//  @
					//var var_name          = "VALUE"
					
					if( (s1.charAt(t1) != 'r') || (s1.charAt(t1-1) != 'a')//$NON-NLS-1$ //$NON-NLS-2$
						|| (s1.charAt(t1-2) != 'v') )//$NON-NLS-1$
					{										
						continue;
					}
					
					if( (s1.charAt(t1-3) != ' ') && (s1.charAt(t1-3) != '\n')//$NON-NLS-1$ //$NON-NLS-2$
						&& (s1.charAt(t1-3) != '\t') && (s1.charAt(t1-3) != ';') )//$NON-NLS-1$ //$NON-NLS-2$
					{										
						continue;
					}
					
					while(s1.charAt(start) != '=')//$NON-NLS-1$
					{
						++start;
					}
					
					//                      @
					//var var_name          = "VALUE"
					
					++start;
					
					//                       @
					//var var_name          = "VALUE"
					
					while(s1.charAt(start) == ' ')//$NON-NLS-1$
					{
						++start;
					}
					
					//                        @
					//var var_name          = "VALUE"
					
					boolean quoted_value  = false;
					
					if(s1.charAt(start) == '"')//$NON-NLS-1$
					{
						quoted_value = true;
						++start;
						
						//                         @
						//var var_name          = "VALUE"
					}
									
					//                         @
					//var var_name          = "VALUE"
					
					int value_start = start;
					int value_end = -1;
					
					if(quoted_value)
					{
						while(s1.charAt(start) != '"')//$NON-NLS-1$
						{
							++start;
						}
						
						//                              @
						//var var_name          = "VALUE"
					}
					else
					{
						while( (s1.charAt(start) != ' ') && (s1.charAt(start) != '\r')//$NON-NLS-1$ //$NON-NLS-2$
								&& (s1.charAt(start) != '\n') && (s1.charAt(start) != '\t')//$NON-NLS-1$ //$NON-NLS-2$
								&& (s1.charAt(start) != ';') )//$NON-NLS-1$
						{
							++start;
						}
						
						//                             @
						//var var_name          = VALUE
					}
					
					//                              @
					//var var_name          = "VALUE"
					
					counter.add();
					
					value_end = start;
					
					rtn = s1.substring(value_start,
									   value_end);
	
					if(modify)
					{										
						original_str.replace(value_start,
											 value_end,
											 new_value);										 										 
					}
				}
				catch(Throwable thr)
				{					
				}
			}
			
			return (rtn);
		}
		catch(Throwable thr)
		{
			if(thr instanceof HttpCollatorException)
			{
				throw ((HttpCollatorException)thr);
			}
			else
			{
				throw (new HttpCollatorException(thr.getMessage()));
			}
		}
	}		
	
	private final synchronized void recalculateContentLength(HttpResponse 		http_response,
															 StringBuffer		string_buffer)throws HttpCollatorException
	{
		try
		{
			HttpHeader cont_header = http_response.getHeader("Content-Length");//$NON-NLS-1$
						
			if(cont_header == null)
			{
				String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_RECALC_HTTP_BODY");
				throw (new HttpCollatorException(err_msg));
			}						
			
			String cont_header_val = cont_header.getValue();
			
			if(cont_header_val == null)
			{
				String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_NO_CONTENT_FOUND");
				throw (new HttpCollatorException(err_msg));
			}
			
			if(cont_header_val.equalsIgnoreCase(""))
			{
				String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_EMPTY_CONTENT");
				throw (new HttpCollatorException(err_msg));
			}
			
			int original_size = Integer.parseInt(cont_header_val);		
			
			HttpBody http_body = http_response.getHttpBody();
			
			if(http_body == null)
			{
				String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_NO_BODY_IN_HTTP");
				throw (new HttpCollatorException(err_msg));
			}						
			
			int http_body_size = string_buffer.length();
			
			if(original_size != http_body_size)
			{
				http_response.setModified(true);
				
				cont_header.setValue(String.valueOf(http_body_size));
			}
		}
		catch(Throwable thr)
		{
			if(thr instanceof HttpCollatorException)
			{
				throw ((HttpCollatorException)thr);
			}
			else
			{
				throw (new HttpCollatorException(thr.getMessage()));
			}
		}
	}
	
	private final synchronized void processChunkedResponse(HttpResponse 	http_response)throws HttpCollatorException
	{
		try
		{						
			http_response.setChunkedResponse(true);
					
			ArrayList chunks = new ArrayList();
			int x1 = 0;
			int x2 = 0;
			String chunk_size = null;
			int int_chunk_size = 0;
			String chunk_body = null;
			int calc_chunk_size = 0;
			String original_http_body = http_response.getHttpBody().getBody();
			HttpChunk http_chunk = null;			
			
			for(int a=0;;++a)
			{								
				//read chunk size.
				while(original_http_body.charAt(x2) != '\n')//$NON-NLS-1$
				{
					++x2;
				}								
				
				chunk_size = original_http_body.substring(x1,
														  x2);
				
				if(chunk_size.endsWith("\r"))//$NON-NLS-1$
				{
					chunk_size = chunk_size.substring(0,
													  (chunk_size.length() -1));
				}
				
				int_chunk_size = Integer.parseInt(chunk_size,
												  16);				

				//check for Zero sized chunk.
				if(int_chunk_size == 0)
				{
					//add chunk to list.
					chunks.add(new HttpChunk("0",//$NON-NLS-1$
											  "")//$NON-NLS-1$
							  );
							  
					++x2;
					
					if(x2 < original_http_body.length())
					{												
						String trailer_str = original_http_body.substring(x2,
																		  original_http_body.length());
						http_response.setTrailerBuffer(new StringBuffer(trailer_str));
					}
					
					break;
				}

				//read the chunk.
				++x2;
				x1 = x2;								
				x2 += int_chunk_size;																				
								
				chunk_body = original_http_body.substring(x1,
														  x2);
														  
				while(original_http_body.charAt(x2) != '\n')//$NON-NLS-1$
				{
					++x2;
				}														  								
				
				calc_chunk_size = chunk_body.length();
				
				//check the two sizes match.
				if(int_chunk_size != calc_chunk_size)
				{
					StringBuffer err_msg = new StringBuffer();
					err_msg.append(TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_CHUNCK_SIZE"));
					err_msg.append("[");
					err_msg.append(String.valueOf(int_chunk_size));
					err_msg.append("], ");
					err_msg.append(TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_CHUNCK_SIZE1"));
					err_msg.append("[");
					err_msg.append(String.valueOf(calc_chunk_size));
					err_msg.append("].");
					
					throw (new HttpCollatorException(err_msg.toString()));
				}
				
				//add chunk to list.				
				chunks.add(new HttpChunk(chunk_size,
										 chunk_body)
						  
						  );
				
				++x2;
				x1 = x2;								
			}
			
			http_response.setChunks(chunks);
		}
		catch(Throwable thr)
		{
			if(thr instanceof HttpCollatorException)
			{
				throw ((HttpCollatorException)thr);
			}
			else
			{
				throw (new HttpCollatorException(thr.getMessage()));
			}
		}
	}

	private final synchronized boolean modifyChunkedResponse(HttpResponse 		http_response,
															 HttpRequest		http_request,
														  	 String				server_host,
														  	 String				server_port,
														     String				oracle_forms_proxy_host,
														  	 int				oracle_forms_proxy_port,
														  	 boolean			debug_errors)throws HttpCollatorException
	{				
		boolean rtn = true;
		
		try
		{
			ArrayList chunks = http_response.getChunks();
			
			if(chunks.size() == 0)
			{
				String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_ZERO_CHUNKS");
				throw (new HttpCollatorException(err_msg));
			}
						
			Counter counter = new Counter();
			
			for(int a=0; a<chunks.size(); ++a)
			{
				HttpChunk chunk = (HttpChunk)chunks.get(a);
				boolean modified_chunk = false;
				
				if(chunk.getIntSize() == 0)
				{
					//got zero sized chunk.
					break;
				}												
																				   	  									
				StringBuffer chunk_body = new StringBuffer(chunk.getChunkBody());
								
				//	1.
				//	< PARAM name = "serverHost" value = "VALUE" >
				//
				//	(change script variables also)
				//
				String returned = getAndReplaceData("serverHost",//$NON-NLS-1$
				   								    chunk_body,
												    http_request,
												    http_response,													 		   
				   								    oracle_forms_proxy_host,
												    true,
												    counter);												    				

				if(returned.length() > 0)
				{					
					modified_chunk = true;
				}

				//	2.
				//	< PARAM name = "serverPort" value = "VALUE" >
				//
				//	(change script variables also)
				//
				String returned_2 = getAndReplaceData("serverPort",//$NON-NLS-1$
													  chunk_body,
												      http_request,
												      http_response,													 		   
				   								      String.valueOf(oracle_forms_proxy_port),
												      true,
												      counter);

				if(returned_2.length() > 0)
				{					
					modified_chunk = true;
				}
				
				//	3.
				//	serverHost = "VALUE"
				int returned_3 = replaceNameValue("serverHost", oracle_forms_proxy_host, chunk_body);//$NON-NLS-1$
				if(returned_3 > 0)
				{					
					counter.add(returned_3);
					modified_chunk = true;
				}
				
				//	4.
				//	serverPort = "VALUE"
				int returned_4 = replaceNameValue("serverPort", String.valueOf(oracle_forms_proxy_port), chunk_body);//$NON-NLS-1$
				if(returned_4 > 0)
				{					
					counter.add(returned_4);
					modified_chunk = true;
				}
				
				if(modified_chunk)
				{										
					http_response.setModified(true);																					
					
					//replace the chunk.
					chunk.setChunkBody(chunk_body.toString());								
					chunk.setIntSize(chunk_body.length());
					chunk.setStringSize(Integer.toHexString(chunk_body.length()));
					
					//set total chunk.
					StringBuffer temp_buff = new StringBuffer();
					temp_buff.append(Integer.toHexString(chunk_body.length()));
					temp_buff.append("\r\n");//$NON-NLS-1$					
					temp_buff.append(chunk_body.toString());
					temp_buff.append("\r\n");//$NON-NLS-1$
					chunk.setCompleteChunk(temp_buff.toString());										
				}
			}						
			
			//check that the number of replacements is the same if
			//all the chunks were 1 big chunk.
			
			Counter counter_2 = new Counter();
			
			StringBuffer mega_chunk = new StringBuffer();
			
			for(int a=0; a<chunks.size(); ++a)
			{
				HttpChunk chunk = (HttpChunk)chunks.get(a);
				mega_chunk.append(chunk.getChunkBody());
			}
			
			//	1.
			//	< PARAM name = "serverHost" value = "VALUE" >
			//
			//	(count script variables also)
			//
			getAndReplaceData("serverHost",//$NON-NLS-1$
							  mega_chunk,
						      http_request,
						      http_response,
						      oracle_forms_proxy_host,
						      false,
						      counter_2);
			//	2.
			//	< PARAM name = "serverPort" value = "VALUE" >
			//
			//	(count script variables also)
			//
			getAndReplaceData("serverPort",//$NON-NLS-1$
							  mega_chunk,
						      http_request,
						      http_response,
						      String.valueOf(oracle_forms_proxy_port),
						      false,
						      counter_2);
			
			//	3.
			//	serverHost = "VALUE"						
			counter_2.add(replaceNameValue("serverHost", oracle_forms_proxy_host, mega_chunk));//$NON-NLS-1$
			
			//	4.
			//	serverPort = "VALUE"						
			counter_2.add(replaceNameValue("serverPort", String.valueOf(oracle_forms_proxy_port), mega_chunk));//$NON-NLS-1$			
			
			//check the counts.
			if(counter.getCount() != counter_2.getCount())
			{								
				if(debug_errors)
				{
					StringBuffer err_msg = new StringBuffer();
					err_msg.append(TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_ORACLE_FORMS"));
					err_msg.append("[");
					err_msg.append(counter.getCount());
					err_msg.append("] ");
					err_msg.append(TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_ORACLE_FORMS1"));
					err_msg.append(" [");
					err_msg.append(counter_2.getCount());
					err_msg.append("] ");
					err_msg.append(TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_ORACLE_FORMS2"));
					new HttpCollatorException(err_msg.toString()).printStackTrace();
				}
								
				//append all chunks into 1 big chunk.
				
				rtn = false;								
				
				int mega_chunk_size_int = mega_chunk.length();
				String mega_chunk_size_string = Integer.toHexString(mega_chunk_size_int);
				
				
				HttpChunk mega_chunk_obj = new HttpChunk(mega_chunk_size_string,
														 mega_chunk.toString());														 
				HttpChunk zero_chunk = new HttpChunk("0",//$NON-NLS-1$
													 "");//$NON-NLS-1$
				ArrayList new_chunks = new ArrayList();
				new_chunks.add(mega_chunk_obj);
				new_chunks.add(zero_chunk);
				http_response.setModified(true);				
				http_response.setChunks(new_chunks);
			}									
																					 			 			 
			//replace the 'HttpBody' in the HTTP response.
			
			StringBuffer new_http_body = new StringBuffer();
			
			ArrayList complete_chunks = http_response.getChunks();
			
			for(int a=0; a<complete_chunks.size(); ++a)
			{
				HttpChunk chunk = (HttpChunk)complete_chunks.get(a);
				new_http_body.append(chunk.getCompleteChunk());
			}
																								
			HttpBody new_http_body_obj = new HttpBody(new_http_body.toString());
			http_response.setModified(true);
			http_response.setHttpBody(new_http_body_obj);									
		}
		catch(Throwable thr)
		{
			if(thr instanceof HttpCollatorException)
			{
				throw ((HttpCollatorException)thr);
			}
			else
			{				
				throw (new HttpCollatorException(thr));
			}
		}
				
		return (rtn);
	}
			
	private static final synchronized void setEclipseClassPath()
															   throws HttpCollatorException
	{				
	    try
	    {
	        if((m_CLASS_PATH_LIST != null) && (m_CLASS_PATH != null))
	        {
	            return;
	        }
	        
	        if(m_ECLIPSE_BUNDLES != null)
	        {
	            m_CLASS_PATH_LIST = (List)new ArrayList();
	     
				String ec_home = null;
				
				try
				{
					ec_home = getBundleURI(m_ECLIPSE_CORE_RUNTIME_BUNDLE);
					
					if(ec_home == null)
					{
					    String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_NO_BUNDLE_URI");
					    throw (new HttpCollatorException(err_msg));
					}
				}
				catch(Throwable thr)
				{
				    //try the other eclpise bundles.
				    //this should only happen in development mode where the
				    //eclipse plugin may be part of a workspace.
				    for(int a=0; a<m_ECLIPSE_BUNDLES.length; ++a)
				    {
					    try
					    {				      
					        ec_home = getBundleURI(m_ECLIPSE_BUNDLES[a]);
					        
					        if(ec_home != null)
					        {
					            break;
							}
					    }
					    catch(Throwable thr2)
					    {
					    }
				    }
				}
					
				if(ec_home == null)
				{
				    String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_NO_BUNDLE_URI");
				    throw (new HttpCollatorException(err_msg));
				}
																				
				//this seach is done on the relative to the eclipse plugins.
				//any entries that cannot be found here may be in the scapa
				//plugins.
				
				boolean osgi_plugin_found = findPluginSpecial(m_ECLIPSE_OSGI, ec_home);
																		
		        for(int a=0; a<m_ECLIPSE_BUNDLES.length; ++a)
		        {
		            boolean plugin_found = findPlugin(m_ECLIPSE_BUNDLES[a]);
		            
		            if(!plugin_found)
		            {
		                //maybe the plugin is in the scapa plugins?
		                StringBuffer temp_buffy = new StringBuffer();
		                temp_buffy.append(m_ECLIPSE_BUNDLES[a]);
		                temp_buffy.append('_');//$NON-NLS-1$		                
		                
		                plugin_found = findPluginSpecial(temp_buffy.toString(), Utilities.getStdPath());
		            }
		        }
		        
				//convert all the entries in the class path list to the class path string.
		        StringBuffer temp_buffer = new StringBuffer();
		        for(int a=0; a<m_CLASS_PATH_LIST.size(); ++a)
		        {
		            String cp_entry = (String)m_CLASS_PATH_LIST.get(a);
		            temp_buffer.append(cp_entry);		            		            
					temp_buffer.append(';');//$NON-NLS-1$		            
		        }
		        
		        m_CLASS_PATH = temp_buffer.toString();		        		        		        		        		        		        
	        }
	        else
	        {
	            String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_CANT_SET_ECL_CLASS");
		    	throw (new HttpCollatorException(err_msg));
	        }	        
	    }
	    catch(Throwable thr)
        {
	        if(thr instanceof HttpCollatorException)
	        {
	            throw ((HttpCollatorException)thr);
	        }
	        else
	        {
	            throw (new HttpCollatorException(thr.getMessage()));
	        }
        }
	}			
	
	private static final boolean findPluginSpecial(String 	plugin_name,
	        							   		   String	ec_home)
	{	    	    		
	    boolean rtn = false;
	    
	    try
	    {
		    File ec_file = new File(ec_home);
			if(!ec_file.exists() || !ec_file.isDirectory())
			{
			    String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_ERR_SETTING_ECL_CLASS");
			    throw (new HttpCollatorException(err_msg));
			}
			
			File parent_file = ec_file.getParentFile();
			if(parent_file == null)
			{
			    String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_NULL_SET_ECL_CLASS");
			    throw (new HttpCollatorException(err_msg));
			}
							
			File[] plugins = parent_file.listFiles();
			if(plugins == null)
			{
			    String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_NO_PLUGINS_ECL_CLASS");
			    throw (new HttpCollatorException(err_msg));
			}
		    
		    for(int a=0; a<plugins.length; ++a)
			{
			    File plugin_file = plugins[a];
				String file_path = plugin_file.getAbsolutePath();					
				
				int x = file_path.lastIndexOf(File.separatorChar);
				int y = file_path.length();
				if(x == -1)
			    {
				    String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_NO_SEP_CHAR_ECL_CLASS");
			    	throw (new HttpCollatorException(err_msg));
			    }
				++x;
				
				if(y < x)
			    {
				    String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_SUBSTRING_ERR");
			    	throw (new HttpCollatorException(err_msg));
			    }					
				
				String entry = file_path.substring(x, y);					
								
				if(entry.startsWith(plugin_name))
				{					    					    					    
				    List jar_list = (List)new ArrayList();
					getJARs(file_path, jar_list);
					
					for(int b=0; b<jar_list.size(); ++b)					    
					{						    						    
					    m_CLASS_PATH_LIST.add(jar_list.get(b));
					}
					
					rtn = true;
					return (rtn);
				}
			}
		    
			rtn = false;	    
			return (rtn);
	    }
	    catch(Throwable thr)
	    {
	        rtn = false;
	        return (rtn);
	    }		    
	}
	
	private static final boolean findPlugin(String 	bundle_name)
	{	    	    		
	    boolean rtn = false;
	    
	    try
	    {
	        String bundle_uri = getBundleURI(bundle_name);
	        if(bundle_uri == null)
	        {
	            String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_ECL_BUNDLE_URI_ERR");
	            throw (new HttpCollatorException(err_msg));
	        }
	        
			List jar_list = (List)new ArrayList();
			getJARs(bundle_uri, jar_list);
			
			for(int b=0; b<jar_list.size(); ++b)					    
			{				    			    
			    m_CLASS_PATH_LIST.add(jar_list.get(b));
			}
			
			rtn = true;
			return (rtn);
	    }
	    catch(Throwable thr)
	    {
	        rtn = false;
	    	return (rtn);
	    }	    
	}
	
	private static final void getJARs(String 	bundle_uri,
									  List 		list)
													throws HttpCollatorException
	{	    		
	    try
	    {
	        File file = new File(bundle_uri);
			if(!file.exists())
			{
				String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_BUNDLE_NOT_EXIST");
	            throw (new HttpCollatorException(err_msg));
			}
			if(!file.isDirectory())
			{
				String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_BUNDLE_NOT_DIR");
	            throw (new HttpCollatorException(err_msg));
			}
			
			File[] files = file.listFiles();
			if(files == null)
			{
			    String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_BUNDEL_NOT_DIR_NULL");
	            throw (new HttpCollatorException(err_msg));
			}
			
			for(int a=0; a<files.length; ++a)
			{
			    File jar_file = files[a];
			    
			    if(jar_file.exists() && jar_file.isFile())
			    {
			        String jar_path = jar_file.getAbsolutePath();
			        if(jar_path.endsWith(".jar"))//$NON-NLS-1$
			        {
			            list.add(jar_path);
			        }			        
			    }			    
			    else if(jar_file.exists() && jar_file.isDirectory())
			    {
			        //add the "bin" to the class path list.
			        String bin_path = jar_file.getAbsolutePath();
			        if(bin_path.endsWith("bin"))//$NON-NLS-1$
			        {
			            list.add(bin_path);
			        }
			        
			        String jar_path = jar_file.getAbsolutePath();
			        getJARs(jar_path, list);			        
			    }
			}			
	    }
	    catch(Throwable thr)
        {
	        if(thr instanceof HttpCollatorException)
	        {
	            throw ((HttpCollatorException)thr);
	        }
	        else
	        {
	            throw (new HttpCollatorException(thr.getMessage()));
	        }
        }
	}
	    
	
	private static final String getBundleURI(String bundle_name)
															  throws HttpCollatorException
	{			
	    String rtn = null;
	    
	    try
	    {
	        if(bundle_name == null)
	        {
	            String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_BUNDLE_NULL");
	            throw (new HttpCollatorException(err_msg));
	        }
	        
	        if(bundle_name.equals(""))
	        {
	            String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_BUNDLE_EMPTY_STR");
	            throw (new HttpCollatorException(err_msg));
	        }	        	        
	        
	        Bundle bundle = Platform.getBundle(bundle_name);
	        
	        if(bundle == null)
	        {
	            String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_CANT_FIND_BUNDLE");
	            throw (new HttpCollatorException(err_msg));
	        }
	        
			String location = bundle.getLocation();			
			
			if(location == null)
	        {
	            String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_CANT_FIND_BUNDLE_NULL");
	            throw (new HttpCollatorException(err_msg));
	        }
			
			if(location.equals(""))
	        {
	            String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_CANT_FIND_BUNDLE_EMPTY");
	            throw (new HttpCollatorException(err_msg));
	        }
			
			//"initial@reference:file:D:/eclipse/plugins/org.eclipse.core.runtime_3.0.0/"
			
			int a = location.indexOf("file:");//$NON-NLS-1$
			int b = location.length();
			if(a == -1)
			{
			    //the bundle location is not a file.
			    //maybe a:
				//"update@/D:/eclipse/plugins/org.eclipse.core.boot_3.0.0/"
			    //
			    //or something like it?
			    
			    a = location.indexOf('/');//$NON-NLS-1$
			    if(a == -1)
			    {
					return (rtn);
			    }
			    else
			    {
			        ++a;
			    }
			}
			else
			{
				a += "file:".length();//$NON-NLS-1$
			}
			
			if(b < a)
			{
			    String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_SUBSTRING_ERR");
			    throw (new HttpCollatorException(err_msg));
			}			
			String file_str = location.substring(a, b);			
			
			File file = new File(file_str);
			if(!file.exists())
			{
				String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_BUNDLE_NOT_EXIST");
	            throw (new HttpCollatorException(err_msg));
			}
			if(!file.isDirectory())
			{
				String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_BUNDLE_NOT_DIR");
	            throw (new HttpCollatorException(err_msg));
			}
			
			rtn = file_str;			
			
			return (rtn);
	    }
	    catch(Throwable thr)
	    {
	        if(thr instanceof HttpCollatorException)
	        {
	            throw ((HttpCollatorException)thr);
	    	}
	        else
	        {
	            throw (new HttpCollatorException(thr.getMessage()));
	        }
		}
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
		
		//	SECURE_PROVIDER		
		//	SECURE_KEY_ALG
		//	SECURE_KEY_SIZE
		//	SECURE_SIG_ALG
		//	SECURE_VALIDITY
		
		//	SECURITY_PROVIDER
			
		//	SECURE_CLASSPATH
		
		boolean debug_properties = false;
		String debug_properties_str = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.DEBUG_PROPERTIES);//$NON-NLS-1$ //$NON-NLS-2$
		if(debug_properties_str != null)
		{
			if(debug_properties_str.equalsIgnoreCase("ON"))//$NON-NLS-1$
			{
				debug_properties = true;
				
				StringBuffer temp_buffer = new StringBuffer();
				temp_buffer.append("DEBUG_PROPERTIES=\"");//$NON-NLS-1$
				temp_buffer.append(debug_properties_str);
				temp_buffer.append("\" (");//$NON-NLS-1$
				temp_buffer.append(getClass().getName());
				temp_buffer.append(")\n");//$NON-NLS-1$
				
				toScreen(temp_buffer.toString());
			}//if.
		}//if.
		
		String debug = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.DEBUG);//$NON-NLS-1$ //$NON-NLS-2$
		String debug_errors = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.DEBUG_ERRORS);//$NON-NLS-1$ //$NON-NLS-2$
		
		if(debug != null)
		{
			if(debug.equalsIgnoreCase("ON"))//$NON-NLS-1$
			{
				this.m_debug = true;
				
				StringBuffer temp_buffer = new StringBuffer();
				temp_buffer.append("DEBUG=\"");//$NON-NLS-1$
				temp_buffer.append(String.valueOf(debug));
				temp_buffer.append("\" (");//$NON-NLS-1$
				temp_buffer.append(getClass().getName());
				temp_buffer.append(")\n");//$NON-NLS-1$
				
				toScreen(temp_buffer.toString());												
			}//if.
		}//if.
		
		if(debug_errors != null)
		{
			if(debug_errors.equalsIgnoreCase("ON"))//$NON-NLS-1$
			{
				this.m_debug_errors = true;						
				
				StringBuffer temp_buffer = new StringBuffer();
				temp_buffer.append("DEBUG_ERRORS=\"");//$NON-NLS-1$
				temp_buffer.append(String.valueOf(debug_errors));
				temp_buffer.append("\" (");//$NON-NLS-1$
				temp_buffer.append(getClass().getName());
				temp_buffer.append(")\n");//$NON-NLS-1$
				
				toScreen(temp_buffer.toString());
			}//if.				
		}//if.				
		
		this.m_provider = HttpHelper.m_DEFAULT_SECURE_PROVIDER;
		String temp_provider = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.SECURE_PROVIDER);//$NON-NLS-1$ //$NON-NLS-2$
		if(temp_provider != null)
		{
			this.m_provider = temp_provider;
		}//if.
		
		this.m_key_alg = HttpHelper.m_DEFAULT_KEY_ALG;
		String key_alg = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.SECURE_KEY_ALG);//$NON-NLS-1$ //$NON-NLS-2$
		if(key_alg != null)
		{
			this.m_key_alg = key_alg;
		}//if.
		
		this.m_key_size = HttpHelper.m_DEFAULT_KEY_SIZE;
		String key_size = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.SECURE_KEY_SIZE);//$NON-NLS-1$ //$NON-NLS-2$
		if(key_size != null)
		{
			this.m_key_size = key_size;
		}//if.
		
		this.m_sig_alg = HttpHelper.m_DEFAULT_SIG_ALG;
		String sig_alg = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.SECURE_SIG_ALG);//$NON-NLS-1$ //$NON-NLS-2$
		if(sig_alg != null)
		{
			this.m_sig_alg = sig_alg;
		}//if.
		
		this.m_validity = HttpHelper.m_DEFAULT_VALIDITY;
		String validity = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.SECURE_VALIDITY);//$NON-NLS-1$ //$NON-NLS-2$
		if(validity != null)
		{
			this.m_validity = validity;
		}//if.
		
		this.m_security_provider = "";
		String temp_a = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.SECURITY_PROVIDER);//$NON-NLS-1$ //$NON-NLS-2$
		if(temp_a != null)
		{
			this.m_security_provider = temp_a;
		}//if.
				
		String temp_b = this.m_property_manager.getProperty(HTTPPropertyManager.CAPTURE, HTTPPropertyManager.SECURE_CLASSPATH);//$NON-NLS-1$ //$NON-NLS-2$
		if(temp_b != null)
		{
			this.m_secure_classpath = temp_b;
		}//if.						
		
		if(debug_properties)
		{
			StringBuffer temp_buffer = new StringBuffer();			
			
			temp_buffer.append("SECURE_PROVIDER=\"");//$NON-NLS-1$
			temp_buffer.append(m_provider);
			temp_buffer.append("\" (");//$NON-NLS-1$
			temp_buffer.append(getClass().getName());
			temp_buffer.append(")\n");//$NON-NLS-1$
			
			temp_buffer.append("SECURE_KEY_ALG=\"");//$NON-NLS-1$
			temp_buffer.append(m_key_alg);
			temp_buffer.append("\" (");//$NON-NLS-1$
			temp_buffer.append(getClass().getName());
			temp_buffer.append(")\n");//$NON-NLS-1$
			
			temp_buffer.append("SECURE_KEY_SIZE=\"");//$NON-NLS-1$
			temp_buffer.append(m_key_size);
			temp_buffer.append("\" (");//$NON-NLS-1$
			temp_buffer.append(getClass().getName());			
			temp_buffer.append(")\n");//$NON-NLS-1$
			
			temp_buffer.append("SECURE_SIG_ALG=\"");//$NON-NLS-1$
			temp_buffer.append(m_sig_alg);
			temp_buffer.append("\" (");//$NON-NLS-1$
			temp_buffer.append(getClass().getName());
			temp_buffer.append(")\n");//$NON-NLS-1$
			
			temp_buffer.append("SECURE_VALIDITY=\"");//$NON-NLS-1$
			temp_buffer.append(m_validity);
			temp_buffer.append("\" (");//$NON-NLS-1$
			temp_buffer.append(getClass().getName());
			temp_buffer.append(")\n");//$NON-NLS-1$
			
			temp_buffer.append("SECURITY_PROVIDER=\"");//$NON-NLS-1$
			temp_buffer.append(m_security_provider);
			temp_buffer.append("\" (");//$NON-NLS-1$
			temp_buffer.append(getClass().getName());
			temp_buffer.append(")\n");//$NON-NLS-1$
			
			temp_buffer.append("SECURE_CLASSPATH=\"");//$NON-NLS-1$
			temp_buffer.append(m_secure_classpath);
			temp_buffer.append("\" (");//$NON-NLS-1$
			temp_buffer.append(getClass().getName());
			temp_buffer.append(")\n");//$NON-NLS-1$
			
			toScreen(temp_buffer.toString());
		}//if.				
		
	}	
	
	/**
	 *	Restores the named security providers.
	 *
	 *	@param providers					The security providers to restore.
	 *	@throws HttpCollatorException		Error.
	 */
	public final void restoreSecurityProviders(Provider[] providers)
													throws HttpCollatorException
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
						temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_ERR_RESTOR_SEC"));
						temp_buffer.append(" \"");
						temp_buffer.append(providers[a]);
						temp_buffer.append("\". ");
						temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_CANT_ADD_POS"));
						temp_buffer.append(" [");
						temp_buffer.append(String.valueOf((a+1)));
						temp_buffer.append("]. ");
						temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_INSERT_INDEX"));
						temp_buffer.append("[");
						temp_buffer.append(String.valueOf(added_at));
						temp_buffer.append("]\n");
						temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_UNEXPC_SEC_PROV"));
						temp_buffer.append("\n");
						
						toScreen(temp_buffer.toString());
					}
				}//if.
			}//for.
		}
		catch(Throwable thr)
		{
			throw (new HttpCollatorException(thr));
		}//try/catch.
		
	}//function.
	
	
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
	 *	@throws HttpCollatorException		Error.
	 */
	public final Provider[] checkSecurityProviders()throws HttpCollatorException
	{				
		//get the list of installed providers. this will allow the original providers
		//to be restored.
		Provider[] rtn = Security.getProviders();
		
		//all the currentlt installed security providers could be removed here
		//but don't because the required providers will be inserted at the
		//start of the list. when the list is restored all of the providers
		//are removed then the ones in the list "rtn" are restored.
		
		//if there are any entries in the "SECURE_CLASSPATH" property in the
		//properties file then create a url classloader to load them.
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
					urls[a] = temp_file.toURL();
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
						temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_ERR_ADD_SEC_PROV"));
						temp_buffer.append(" \"");
						temp_buffer.append(m_DEFAULT_SECURITY_PROVIDERS[a]);
						temp_buffer.append("\". ");
						temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_CANT_ADD_POS"));
						temp_buffer.append(" [");
						temp_buffer.append(String.valueOf((a+1)));
						temp_buffer.append("]. ");
						temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_INSERT_INDEX"));
						temp_buffer.append("[");
						temp_buffer.append(String.valueOf(prov_position));
						temp_buffer.append("]\n");
						temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_UNEXPC_SEC_PROV"));
						temp_buffer.append("\n");
						
						toScreen(temp_buffer.toString());
					}
					
				}//if.
				
				if(m_debug)
				{
					StringBuffer temp_buffer = new StringBuffer();
					temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_SEC_PROVIDER"));
					temp_buffer.append(" \"");
					temp_buffer.append(m_DEFAULT_SECURITY_PROVIDERS[a]);
					temp_buffer.append("\" ");
					temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_ADD_POS"));
					temp_buffer.append(" (");
					temp_buffer.append(String.valueOf(prov_position));
					temp_buffer.append("):");
					temp_buffer.append("\n");
					temp_buffer.append("[");
					temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_NAME"));
					temp_buffer.append(" ");
					temp_buffer.append(provider.getName());
					temp_buffer.append("\n");
					temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_CLASS"));
					temp_buffer.append(" ");
					temp_buffer.append(provider.getClass().getName());
					temp_buffer.append("\n");
					temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_INFO"));
					temp_buffer.append(" ");
					temp_buffer.append(provider.getInfo());
					temp_buffer.append("\n");
					temp_buffer.append("]\n");
					
					toScreen(temp_buffer.toString());
				}									
			}
			catch(Throwable thr)
			{
				//error adding default sun security providers.
				if(m_debug_errors)
				{
					StringBuffer temp_buffer = new StringBuffer();
					temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_ERR_ADD_SEC_PROV"));
					temp_buffer.append(" \"");
					temp_buffer.append(m_DEFAULT_SECURITY_PROVIDERS[a]);
					temp_buffer.append("\":");
					temp_buffer.append("\n[");
					temp_buffer.append(thr.getMessage());
					temp_buffer.append("]\n");					
					
					toScreen(temp_buffer.toString());
							
					thr.printStackTrace();
				}
				
			}//try/catch.
			
		}//for.
		
		//now check if there is a security provider named in the properties file.
		if(!this.m_security_provider.equalsIgnoreCase(""))
		{
			//yes. add it.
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
						temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_ERR_ADD_SEC_PROV"));
						temp_buffer.append(" \"");
						temp_buffer.append(m_security_provider);
						temp_buffer.append("\". ");
						temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_CANT_ADD_POS"));
						temp_buffer.append(" [");
						temp_buffer.append("1");
						temp_buffer.append("]. ");
						temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_INSERT_INDEX"));
						temp_buffer.append("[");
						temp_buffer.append(String.valueOf(prov_position));
						temp_buffer.append("]\n");
						temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_UNEXPC_SEC_PROV"));
						temp_buffer.append("\n");
						
						toScreen(temp_buffer.toString());
					}
					
				}//if.
				
				if(m_debug)
				{
					StringBuffer temp_buffer = new StringBuffer();
					temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_SEC_PROVIDER"));
					temp_buffer.append(" \"");
					temp_buffer.append(m_security_provider);
					temp_buffer.append("\" ");
					temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_ADD_POS"));
					temp_buffer.append("(");
					temp_buffer.append(String.valueOf(prov_position));
					temp_buffer.append("):");
					temp_buffer.append("\n");
					temp_buffer.append("[");
					temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_NAME"));
					temp_buffer.append(" ");
					temp_buffer.append(provider.getName());
					temp_buffer.append("\n");
					temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_CLASS"));
					temp_buffer.append(" ");
					temp_buffer.append(provider.getClass().getName());
					temp_buffer.append("\n");
					temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_INFO"));
					temp_buffer.append(" ");
					temp_buffer.append(provider.getInfo());
					temp_buffer.append("\n");
					temp_buffer.append("]\n");					
					
					toScreen(temp_buffer.toString());
				}									
			}
			catch(Throwable thr)
			{
				//display an error message.
				StringBuffer temp_buffer = new StringBuffer();
				temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_ERR_ADD_SEC_PROV"));
				temp_buffer.append(" \"");
				temp_buffer.append(m_security_provider);
				temp_buffer.append("\":");
				temp_buffer.append("\n[");
				temp_buffer.append(thr.getMessage());
				temp_buffer.append("]\n");
				temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_SEC_PROV_USED"));
				temp_buffer.append("\n");
				
				//display an error message.
				String err_msg = temp_buffer.toString();
							    												
				if(m_debug_errors)
				{
					toScreen(err_msg);
					
					thr.printStackTrace();
				}
			}//try/catch.
		}//if.
		
		//now check that there is 1 or more security providers installed.
		Provider[] installed_providers = Security.getProviders();
		if(installed_providers == null)
		{
			String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_ZERO_SEC_PROV_INST");
			throw (new HttpCollatorException(err_msg));
		}//if.
		
		if( ((int)installed_providers.length) == ((int)0) )
		{
			String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_ZERO_SEC_PROV_INST");
			throw (new HttpCollatorException(err_msg));
		}//if.
		
		if(this.m_debug)		
		{
			//print information on all the installed security providers.
			for(int a=0; ((int)a)< ((int)installed_providers.length); ++a)
			{
				StringBuffer temp_buffer = new StringBuffer();
				temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_INST_SEC_PROV"));
				temp_buffer.append(" (");
				temp_buffer.append(String.valueOf((a+1)));
				temp_buffer.append("):");
				temp_buffer.append("\n[");
				temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_NAME"));
				temp_buffer.append(" ");
				temp_buffer.append(installed_providers[a].getName());
				temp_buffer.append("\n");
				temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_CLASS"));
				temp_buffer.append(" ");
				temp_buffer.append(installed_providers[a].getClass().getName());
				temp_buffer.append("\n");
				temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_INFO"));
				temp_buffer.append(" ");
				temp_buffer.append(installed_providers[a].getInfo());
				temp_buffer.append("\n");
				temp_buffer.append("]\n");				
				
				toScreen(temp_buffer.toString());
			}//for.
			
		}//if/else.
		
		return (rtn);
		
	}//function.			
	
				
	/**
	 *	Send the supplied string to the output stream of the supplied socket.
	 *
	 *	@param socko						The socket.
	 *	@param str							The string to send.
	 *	@throws HttpCollatorException		Error!
	 */
	public final void sendBytesToSocket(Socket socko, String str)throws HttpCollatorException
	{																		
		try
		{
			if(str == null)
			{
				return;
			}//if.
			
			if( ((int)str.length()) < ((int)1) )
			{
				return;
			}//if.
			
			
			int str_size = str.length();
			int max_send_size = socko.getSendBufferSize();
			
			OutputStream out_stream = socko.getOutputStream();				
			
			synchronized(out_stream)
			{
				if( ((int)str_size) <= ((int)max_send_size) )
				{												
					//change the string into an array of bytes.
					byte[] str_bytes = new byte[str_size];
					for(int a=0; (((int)a)<((int)str.length())); ++a)
					{
						str_bytes[a] = (byte)str.charAt(a);
					}//for.
					
					//send the bytes.						
					out_stream.write(str_bytes);
				}
				else
				{												
					//the string is larger than the maximum send size.
					String send_this_str = str.substring(0, max_send_size);
					String end_str = str.substring(max_send_size, str.length());
					
					//send the first part of the string which is the same size as the "max_send_size".
					sendBytesToSocket(socko, send_this_str);
					
					//send the end bit.
					sendBytesToSocket(socko, end_str);
				}//if/else.
			}//synchronized.			
		}
		catch(SocketException se)
		{															
			throw (new HttpCollatorException(se));
		}
		catch(IOException ioex)
		{
			throw (new HttpCollatorException(ioex));
		}//try/catch.				
		
	}//function.
	
	
	/**
	 *	This function will check the "SECURE_CLASSPATH" entry in the properties
	 *	file and return a string with all the valid classpath entries.
	 *	 
	 *	@return rtn		The valid classpath string.
	 */
	private final String getValidSecureClassPath()
	{				
		String rtn = "";//$NON-NLS-1$
		
		if(!this.m_secure_classpath.equalsIgnoreCase(""))//$NON-NLS-1$
		{
			StringTokenizer tokenizer = new StringTokenizer(this.m_secure_classpath, ";");//$NON-NLS-1$
			int size = tokenizer.countTokens();			
			
			for(int a=0; ((int)a) < ((int)size); ++a)
			{
				try
				{
					String token = tokenizer.nextToken();
					File temp_file = new File(token);
					URL temp_url = temp_file.toURL();
					
					rtn += token+";";//$NON-NLS-1$
				}
				catch(Throwable thr)
				{
					if(this.m_debug_errors)
					{
						thr.printStackTrace();
					}//if.
										
				}//try/catch.
			}//for.
									
		}//if.
		
		return (rtn);
		
	}//function.
	
	
	/**
	 *	This function is used to generate 'fake' "keyEntry" for server
	 *	certificates. This is required so that the capture proxy is able
	 *	to encrypt/decrypt data sent to/from the client (browser) without
	 *	the client being prompted multiple times to accept an unknown
	 *	certificate. A single 'fake' certificate cannot be used because
	 *	the client will check the the domain name of the requested page
	 *	against that in the 'fake' certificate.
	 *
	 *	The alias assigned to the 'fake' "keyEntry" will be the alias
	 *	of the 'real' server certificate with "_fake_" appended to the
	 *	start.	 	 
	 *		 
	 *	@param server_cert					The server certificate.
	 *	@param key_store_file				The key store file.
	 *	@param key_store_type				The key store type.
	 *	@param key_store_pwd				The key store password.	 
	 *	@throws HttpCollatorException		Error!
	 */
	public final void generateFakeKeyEntry(java.security.cert.X509Certificate	server_cert,
										   String								key_store_file,
										   String								key_store_type,
										   String								key_store_pwd)
																							 throws HttpCollatorException
	{																		
		try
		{																		
			//check if the server certificate is in the keystore.
			KeyStore key_store = getKeyStore(key_store_file,
											 key_store_type,
											 key_store_pwd);
									
			String temp_alias = key_store.getCertificateAlias(server_cert);									
			if(temp_alias == null)
			{
				//no.
				//the server certificate IS NOT in the keystore.				
				String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_SERVER_CERT_NOT_FOUND");
				throw (new HttpCollatorException(err_msg));
			}//if.
			
			//yes.
			//the server certificate IS in the keystore.												
			
			//use: "_fake_"+alias, 
			//as the alias for the 'fake' certificate.
			//
			//it should be a rule that "_fake_" is not used at the
			//start of an alias name in the keystore.
			//
			if(!temp_alias.startsWith("_fake_"))//$NON-NLS-1$
			{
				temp_alias = "_fake_" + temp_alias;//$NON-NLS-1$							
			}//if.
			
			//if the 'fake' certificate is in the keystore just return.
			if(key_store.containsAlias(temp_alias))
			{
				//yes.
				//already have a 'fake' certificate for this server.
				return;
			}//if.
			
			//no.
			//need to generate a 'fake' certificate for this server.			
			
			//use the same distinguished name (DN) in the 'fake' as is in
			//the real server certificate but only use the "CN" (common name) part
			//from the real server certificate.
			String temp_str = getDefaultCertificateName(server_cert, this.m_debug_errors);
			String server_DN = "cn="+temp_str+", o=XX, ou=XX, l=XX, s=XX, c=XX";//$NON-NLS-1$ //$NON-NLS-2$
						
			if(this.m_debug)
			{
				StringBuffer temp_buffer = new StringBuffer();
				temp_buffer.append("\n****************************************************\n");//$NON-NLS-1$
				temp_buffer.append("Generating 'fake' key entry for this server certificate ");//$NON-NLS-1$
				temp_buffer.append("using the alias \"");//$NON-NLS-1$
				temp_buffer.append(temp_alias);
				temp_buffer.append("\".");//$NON-NLS-1$
				temp_buffer.append(server_cert.toString());
				temp_buffer.append("\n****************************************************\n");//$NON-NLS-1$
				temp_buffer.append("\n");//$NON-NLS-1$
				
				toScreen(temp_buffer.toString());
			}//if.
			
			//make sure that none of the flag values are null.														
			if(	(temp_alias==null)
				||
				(server_DN==null)
				||
				(key_store_file==null)
				||
				(key_store_type==null)
				||
				(key_store_pwd==null)
				)
			{
				String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_BAD_ARGUMENT");
				throw (new HttpCollatorException(err_msg));
			}//if.						
			
			if (useNewSimplerTechniqueAvoidingEclipseDependencies)
			{
				try
				{
					HttpHelper http_helper = new HttpHelper(false);		
					
					Provider[] original_providers = http_helper.checkSecurityProviders(); //check for the required security providers.
					
					String[] run_str_array = new String[]{
							JVM_PATH,
							"KeyTool",//KeyTool.class.getName(),
							"-genkey",//$NON-NLS-1$
							"-alias",//$NON-NLS-1$
							temp_alias,
							"-keyalg",//$NON-NLS-1$
							this.m_key_alg,
							"-keysize",//$NON-NLS-1$
							this.m_key_size,
							"-sigalg",//$NON-NLS-1$
							this.m_sig_alg,
							"-dname",//$NON-NLS-1$
							server_DN,
							"-validity",//$NON-NLS-1$
							this.m_validity,
							"-keypass",//$NON-NLS-1$
							key_store_pwd,
							"-keystore",//$NON-NLS-1$
							key_store_file,
							"-storepass",//$NON-NLS-1$
							key_store_pwd,
							"-storetype",//$NON-NLS-1$
							key_store_type,
							"-provider",//$NON-NLS-1$
							this.m_provider};								

					runExternalProcess(run_str_array, this.m_debug, this.m_debug_errors);
					
					try
					{
						http_helper.restoreSecurityProviders(original_providers); //restore the original providers.						
					}
					catch(Throwable thr)
					{
						thr.printStackTrace();
					}
				}
				catch (Throwable t)
				{
					throw new HttpCollatorException(t); 
				}
			}
			else
			{
				String std_path = Utilities.getStdPath();
				
				String parent_dir = getParentDirName(std_path);
							
				String secure_classpath = getValidSecureClassPath();
	
				String java_class_path = getSystemClassPath();
				
				StringBuffer buffy1 = new StringBuffer();
				buffy1.append(System.getProperty("java.home"));//$NON-NLS-1$
				buffy1.append("\\bin\\javaw.exe");//$NON-NLS-1$
				
				StringBuffer buffy2 = new StringBuffer();
				buffy2.append("-Dscapa.root=");//$NON-NLS-1$
				buffy2.append(std_path);
				
				StringBuffer buffy3 = new StringBuffer();			
				buffy3.append("\"");//$NON-NLS-1$
				buffy3.append(std_path);
				buffy3.append("\\bin;");//$NON-NLS-1$			
				buffy3.append(parent_dir);
				buffy3.append("\\com.scapatech.sdom\\bin;");//$NON-NLS-1$			
				buffy3.append(parent_dir);
				buffy3.append("\\com.scapatech.utils\\bin;");//$NON-NLS-1$
				buffy3.append(parent_dir);
				buffy3.append("\\" + CONNECTOR_NAME + "\\bin;");//$NON-NLS-1$									
				buffy3.append(java_class_path);
				if(m_CLASS_PATH != null)
				{
					buffy3.append(m_CLASS_PATH);
				}
				buffy3.append(std_path);
				buffy3.append("\\runtime\\scapa.jar;");//$NON-NLS-1$			
				buffy3.append(parent_dir);
				buffy3.append("\\com.scapatech.sdom");//$NON-NLS-1$
				buffy3.append(getScapaVersionOf("com.scapatech.sdom"));//$NON-NLS-1$
				buffy3.append("\\runtime\\sdom.jar;");//$NON-NLS-1$
				buffy3.append(parent_dir);
				buffy3.append("\\com.scapatech.utils");//$NON-NLS-1$
				buffy3.append(getScapaVersionOf("com.scapatech.utils"));//$NON-NLS-1$
				buffy3.append("\\runtime\\utils.jar;");//$NON-NLS-1$
				buffy3.append(std_path);
				buffy3.append("\\runtime\\jsse.jar;");//$NON-NLS-1$
				buffy3.append(std_path);
				buffy3.append("\\runtime\\jnet.jar;");//$NON-NLS-1$
				buffy3.append(std_path);
				buffy3.append("\\runtime\\jcert.jar;");//$NON-NLS-1$
				buffy3.append(std_path);
				buffy3.append("\\applications\\" + CONNECTOR_NAME + "\\" + MEDIATOR_JAR_NAME + ";");//$NON-NLS-1$
				buffy3.append(secure_classpath);
				buffy3.append("\"");
				
				String[] run_str_array = new String[]{
										buffy1.toString(),
										buffy2.toString(),
										"-classpath",//$NON-NLS-1$
										buffy3.toString(),
										KeyCreator.class.getName(),
										"-genkey",//$NON-NLS-1$
										"-alias",//$NON-NLS-1$
										temp_alias,
										"-keyalg",//$NON-NLS-1$
										this.m_key_alg,
										"-keysize",//$NON-NLS-1$
										this.m_key_size,
										"-sigalg",//$NON-NLS-1$
										this.m_sig_alg,
										"-dname",//$NON-NLS-1$
										server_DN,
										"-validity",//$NON-NLS-1$
										this.m_validity,
										"-keypass",//$NON-NLS-1$
										key_store_pwd,
										"-keystore",//$NON-NLS-1$
										key_store_file,
										"-storepass",//$NON-NLS-1$
										key_store_pwd,
										"-storetype",//$NON-NLS-1$
										key_store_type,
										"-provider",//$NON-NLS-1$
										this.m_provider};								
				
				runExternalProcess(run_str_array, this.m_debug, this.m_debug_errors);
			}
			
	        //make sure the certificate was generated.
	        KeyStore temp_key_store = getKeyStore(key_store_file,
												  key_store_type,
												  key_store_pwd);
																														
			java.security.cert.X509Certificate new_fake_cert = 
					(java.security.cert.X509Certificate)temp_key_store.getCertificate(temp_alias);					
			if(new_fake_cert == null)
			{
				StringBuffer temp_buffer = new StringBuffer();
				temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_GENER_FAKE_CERT"));
				temp_buffer.append(" \"");
				temp_buffer.append(temp_alias);
				temp_buffer.append("\".");				
								
				String err_msg= temp_buffer.toString();
				throw (new HttpCollatorException(err_msg));
			}//if.			
										        
	        if(this.m_debug)
	        {
	        	StringBuffer temp_buffer = new StringBuffer();
	        	temp_buffer.append("\n****************************************************\n");
	        	temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_GENER_FAKE_KEY"));
	        	temp_buffer.append(" \"");
	        	temp_buffer.append(temp_alias);
	        	temp_buffer.append("\".\n");
	        	temp_buffer.append(new_fake_cert.toString());
	        	temp_buffer.append("\n****************************************************\n");
	        	temp_buffer.append("\n");	        	
	        	
				toScreen(temp_buffer.toString());
	        }//if.	        	        
		}
		catch(KeyStoreException kse)
		{
			throw (new HttpCollatorException(kse));
		}//try/catch.				
				
	}	
		
	/**
	 *	Generates a new "keyEntry".
	 *
	 *	@param alias						The alias of the new "keyEntry".
	 *	@param dn							The DN.
	 *	@param key_file						The file.
	 *	@param key_type						The type.
	 *	@param key_pwd						The password.	 
	 *	@throws HttpCollatorException		Error.
	 */
	public final void generateKeyEntry(String	alias,
									   String	dn,
									   String	key_file,
									   String	key_type,
									   String	key_pwd)
													   throws HttpCollatorException
	{	    	    
		try
		{	
			//make sure that none of the flag values are null.														
			if(	(alias==null)
				||
				(dn==null)
				||
				(key_pwd==null)
				||
				(key_file==null)
				||
				(key_type==null)				
				)
			{
				String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_BAD_ARGUMENT_KEY_ENTRY");
				throw (new HttpCollatorException(err_msg));
			}//if.
			
			if (useNewSimplerTechniqueAvoidingEclipseDependencies)
			{
				try
				{
					HttpHelper http_helper = new HttpHelper(false);		
					Provider[] original_providers = http_helper.checkSecurityProviders(); //check for the required security providers.
					
					String[] run_str_array = new String[]{
							JVM_PATH,
							"KeyTool",//KeyTool.class.getName(),
							"-genkey",//$NON-NLS-1$									
							"-alias",//$NON-NLS-1$
							alias,
							"-keyalg",//$NON-NLS-1$
							m_key_alg,
							"-keysize",//$NON-NLS-1$
							m_key_size,
							"-sigalg",//$NON-NLS-1$
							m_sig_alg,																																							
							"-dname",//$NON-NLS-1$
							dn,
							"-validity",//$NON-NLS-1$
							m_validity,									
							"-keypass",//$NON-NLS-1$
							key_pwd,
							"-keystore",//$NON-NLS-1$
							key_file,
							"-storepass",//$NON-NLS-1$
							key_pwd,
							"-storetype",//$NON-NLS-1$
							key_type,
							"-provider",//$NON-NLS-1$
							m_provider};

					runExternalProcess(run_str_array, this.m_debug, this.m_debug_errors);
					
					try
					{
						http_helper.restoreSecurityProviders(original_providers); //restore the original providers.						
					}
					catch(Throwable thr){thr.printStackTrace();}
				}
				catch (Throwable t)
				{
					throw new HttpCollatorException(t); 
				}
			}
			else
			{
				String std_path = Utilities.getStdPath();
				
				String parent_dir = getParentDirName(std_path);
							
				String secure_classpath = getValidSecureClassPath();
				
				String java_class_path = getSystemClassPath();
	
				StringBuffer buffy1 = new StringBuffer();
				buffy1.append(System.getProperty("java.home"));//$NON-NLS-1$
				buffy1.append("\\bin\\javaw.exe");//$NON-NLS-1$
				
				StringBuffer buffy2 = new StringBuffer();
				buffy2.append("-Dscapa.root=");//$NON-NLS-1$
				buffy2.append(std_path);
				
				StringBuffer buffy3 = new StringBuffer();			
				buffy3.append("\"");//$NON-NLS-1$
				buffy3.append(std_path);
				buffy3.append("\\bin;");//$NON-NLS-1$
				buffy3.append(parent_dir);
				buffy3.append("\\com.scapatech.sdom\\bin;");//$NON-NLS-1$			
				buffy3.append(parent_dir);
				buffy3.append("\\com.scapatech.utils\\bin;");//$NON-NLS-1$			
				buffy3.append(parent_dir);
				buffy3.append("\\" + CONNECTOR_NAME + "\\bin;");//$NON-NLS-1$			
				buffy3.append(java_class_path);
				if(m_CLASS_PATH != null)
				{
					buffy3.append(m_CLASS_PATH);
				}
				buffy3.append(std_path);
				buffy3.append("\\runtime\\scapa.jar;");//$NON-NLS-1$			
				buffy3.append(parent_dir);
				buffy3.append("\\com.scapatech.sdom");//$NON-NLS-1$
				buffy3.append(getScapaVersionOf("com.scapatech.sdom"));//$NON-NLS-1$
				buffy3.append("\\runtime\\sdom.jar;");//$NON-NLS-1$
				buffy3.append(parent_dir);
				buffy3.append("\\com.scapatech.utils");//$NON-NLS-1$
				buffy3.append(getScapaVersionOf("com.scapatech.utils"));//$NON-NLS-1$
				buffy3.append("\\runtime\\utils.jar;");//$NON-NLS-1$
				buffy3.append(std_path);
				buffy3.append("\\runtime\\jsse.jar;");//$NON-NLS-1$
				buffy3.append(std_path);
				buffy3.append("\\runtime\\jnet.jar;");//$NON-NLS-1$
				buffy3.append(std_path);
				buffy3.append("\\runtime\\jcert.jar;");//$NON-NLS-1$
				buffy3.append(std_path);
				buffy3.append("\\applications\\" + CONNECTOR_NAME + "\\" + MEDIATOR_JAR_NAME + ";");//$NON-NLS-1$
				buffy3.append(secure_classpath);
				buffy3.append("\"");//$NON-NLS-1$						
				
				String[] run_str_array = new String[]{
										buffy1.toString(),
										buffy2.toString(),
										"-classpath",//$NON-NLS-1$
										buffy3.toString(),
										KeyCreator.class.getName(),
										"-genkey",//$NON-NLS-1$									
										"-alias",//$NON-NLS-1$
										alias,
										"-keyalg",//$NON-NLS-1$
										this.m_key_alg,
										"-keysize",//$NON-NLS-1$
										this.m_key_size,
										"-sigalg",//$NON-NLS-1$
										this.m_sig_alg,																																							
										"-dname",//$NON-NLS-1$
										dn,
										"-validity",//$NON-NLS-1$
										this.m_validity,									
										"-keypass",//$NON-NLS-1$
										key_pwd,
										"-keystore",//$NON-NLS-1$
										key_file,
										"-storepass",//$NON-NLS-1$
										key_pwd,
										"-storetype",//$NON-NLS-1$
										key_type,
										"-provider",//$NON-NLS-1$
										this.m_provider};
	
				//check the new key entry was generated.
				runExternalProcess(run_str_array, this.m_debug, this.m_debug_errors);
			}
			
			KeyStore key_store = getKeyStore(key_file,
										     key_type,
											 key_pwd);
				
			java.security.cert.X509Certificate new_cert = 
							(java.security.cert.X509Certificate)
									key_store.getCertificate(alias);
			
			if(this.m_debug)
			{
				StringBuffer temp_buffer = new StringBuffer();
				temp_buffer.append("\n****************************************************\n");
				temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_GENER_KEY_ENTRY"));
				temp_buffer.append(" \"");
				temp_buffer.append(alias);
				temp_buffer.append("\".\n");
				temp_buffer.append(new_cert.toString());
				temp_buffer.append("\n****************************************************\n");
				temp_buffer.append("\n");				
				
				toScreen(temp_buffer.toString());
			}//if.
		}
		catch(KeyStoreException kse)
		{
			throw (new HttpCollatorException(kse));
		}//try/catch.
		
	}	

	/**
	 *	Exports all the public certificates for each "keyEntry" in the key store.
	 *	 	 
	 *	@param alias						The alias.
	 *	@param key_file						The file.
	 *	@param key_type						The type.
	 *	@param key_pwd						The password.	 	 
	 *	@throws HttpCollatorException		Error.
	 */
	public final void exportCertificate(String 		alias,
										String 		key_file,
										String		key_type,
										String		key_pwd)
														   throws HttpCollatorException
	{															
		//the directory to export the certificates.
		//need to create a name for the certificate file.
		//just use the alias.
		String temp_str = "applications\\" + CONNECTOR_NAME + "\\certificates\\"+alias+".cer";//$NON-NLS-1$ //$NON-NLS-2$
		String file = Utilities.stdPath(temp_str);					
		
		if(this.m_debug)
		{
			StringBuffer temp_buffer = new StringBuffer();
			temp_buffer.append("\n");
			temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_EXP_CERT_FOR"));
			temp_buffer.append(" \"");
			temp_buffer.append(alias);
			//temp_buffer.append("\" to \"");
			temp_buffer.append("\"");
			temp_buffer.append(" ");
			temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_EXP_CERT_FOR1"));
			temp_buffer.append(" \"");
			temp_buffer.append(file);
			temp_buffer.append("\".\n\n");			
			
			toScreen(temp_buffer.toString());
		}//if.
		
		//make sure that none of the flag values are null.														
		if(	(alias==null)
			||
			(file==null)
			||
			(key_file==null)
			||
			(key_type==null)
			||
			(key_pwd==null)				
			)
		{
			String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_BAD_ARGUMENT_EXP_CERT");
			throw (new HttpCollatorException(err_msg));
		}//if.
		
		if (useNewSimplerTechniqueAvoidingEclipseDependencies)
		{
			try
			{
				HttpHelper http_helper = new HttpHelper(false);		
				Provider[] original_providers = http_helper.checkSecurityProviders(); //check for the required security providers.
				
				String[] run_str_array = new String[]{
						JVM_PATH,
						"KeyTool",//KeyTool.class.getName(),
						"-export",//$NON-NLS-1$
						"-alias",//$NON-NLS-1$
						alias,
						"-file",//$NON-NLS-1$
						file,									
						"-keystore",//$NON-NLS-1$
						key_file,
						"-storepass",//$NON-NLS-1$
						key_pwd,
						"-storetype",//$NON-NLS-1$
						key_type,
						"-provider",//$NON-NLS-1$
						m_provider};
				
				runExternalProcess(run_str_array, this.m_debug, this.m_debug_errors);
				
				try
				{
					http_helper.restoreSecurityProviders(original_providers); //restore the original providers.						
				}
				catch(Throwable thr){thr.printStackTrace();}
			}
			catch (Throwable t)
			{
				throw new HttpCollatorException(t);
			}
		}
		else
		{
			String std_path = Utilities.getStdPath();
			
			String parent_dir = getParentDirName(std_path);
					
			String secure_classpath = getValidSecureClassPath();
									
			String java_class_path = getSystemClassPath();
	
			StringBuffer buffy1 = new StringBuffer();
			buffy1.append(System.getProperty("java.home"));//$NON-NLS-1$
			buffy1.append("\\bin\\javaw.exe");//$NON-NLS-1$		
			
			StringBuffer buffy2 = new StringBuffer();
			buffy2.append("-Dscapa.root=");//$NON-NLS-1$
			buffy2.append(std_path);
			
			StringBuffer buffy3 = new StringBuffer();
			buffy3.append("\"");//$NON-NLS-1$
			buffy3.append(std_path);
			buffy3.append("\\bin;");//$NON-NLS-1$			
			buffy3.append(parent_dir);
			buffy3.append("\\com.scapatech.sdom\\bin;");//$NON-NLS-1$			
			buffy3.append(parent_dir);
			buffy3.append("\\com.scapatech.utils\\bin;");//$NON-NLS-1$			
			buffy3.append(parent_dir);
			buffy3.append("\\" + CONNECTOR_NAME + "\\bin;");//$NON-NLS-1$		
			buffy3.append(java_class_path);
			if(m_CLASS_PATH != null)
			{
				buffy3.append(m_CLASS_PATH);
			}
			buffy3.append(std_path);
			buffy3.append("\\runtime\\scapa.jar;");//$NON-NLS-1$		
			buffy3.append(parent_dir);
			buffy3.append("\\com.scapatech.sdom");//$NON-NLS-1$
			buffy3.append(getScapaVersionOf("com.scapatech.sdom"));//$NON-NLS-1$
			buffy3.append("\\runtime\\sdom.jar;");//$NON-NLS-1$
			buffy3.append(parent_dir);
			buffy3.append("\\com.scapatech.utils");//$NON-NLS-1$
			buffy3.append(getScapaVersionOf("com.scapatech.utils"));//$NON-NLS-1$
			buffy3.append("\\runtime\\utils.jar;");//$NON-NLS-1$
			buffy3.append(std_path);
			buffy3.append("\\runtime\\jsse.jar;");//$NON-NLS-1$
			buffy3.append(std_path);
			buffy3.append("\\runtime\\jnet.jar;");//$NON-NLS-1$
			buffy3.append(std_path);
			buffy3.append("\\runtime\\jcert.jar;");//$NON-NLS-1$
			buffy3.append(std_path);
			buffy3.append("\\applications\\" + CONNECTOR_NAME + "\\" + MEDIATOR_JAR_NAME + ";");//$NON-NLS-1$
			buffy3.append(secure_classpath);
			buffy3.append("\"");//$NON-NLS-1$		
			
			String[] run_str_array = new String[]{
									buffy1.toString(),
									buffy2.toString(),
									"-classpath",//$NON-NLS-1$
									buffy3.toString(),
									KeyCreator.class.getName(),
									"-export",//$NON-NLS-1$
									"-alias",//$NON-NLS-1$
									alias,
									"-file",//$NON-NLS-1$
									file,									
									"-keystore",//$NON-NLS-1$
									key_file,
									"-storepass",//$NON-NLS-1$
									key_pwd,
									"-storetype",//$NON-NLS-1$
									key_type,
									"-provider",//$NON-NLS-1$
									this.m_provider};
			
			runExternalProcess(run_str_array, this.m_debug, this.m_debug_errors);
		}
	}
	
	/**
	 *	Gets a default name for the supplied certificate.
	 *
	 *	@param cert					The certificate.
	 *	@param debug_errors			Debug errors mode.
	 *	@return rtn					A default name for the certificate.
	 */
	public final String getDefaultCertificateName(java.security.cert.Certificate cert,
																	   boolean debug_errors)
	{
		String rtn = "";
		
		try
		{
			//try to get the "CN" (common name), "O" (organization), etc. part from the subject
			//DN (distinguished name) in the certificate.
			String dn = new String(((java.security.cert.X509Certificate)cert).getSubjectDN().getName().toLowerCase());						
			
			String[] dn_parts = new String[]{"cn=", "o=",//$NON-NLS-1$ //$NON-NLS-2$
											 "ou=", "l=",//$NON-NLS-1$ //$NON-NLS-2$
											 "s=", "c="};//$NON-NLS-1$ //$NON-NLS-2$
			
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
						{
							if(((char)dn.charAt(b-1)) != ((char)'\\'))//$NON-NLS-1$
							{
								break;
							}//if.
						}//if.
						
						rtn += ""+temp_char;//$NON-NLS-1$
					}//for.
							
					rtn = rtn.toLowerCase();
										
					return (rtn);
				}//if.				
			}//for.
		}
		catch(IndexOutOfBoundsException ioobe)
		{						
			if(debug_errors)
			{
				ioobe.printStackTrace();
			}//if.
		}//try/catch.				
		
		rtn = "";
		return (rtn);
		
	}	
	
	/**
	 *	Thread safe method of printing information to the screen.
	 *
	 *	@param msg		Message to print on screen.
	 */
	public static final void toScreen(String msg)
	{
		synchronized(System.out)
		{
			synchronized(System.err)
			{
				System.out.print(msg);
				System.out.flush();
			}
		}//synchronized.		
		
	}//function.
	
	
	/**
	 *	Add a certificate to the named keystore.
	 *
	 *	@param cert							The certificate to add.
	 *	@param alias						The alias to use.
	 *	@param file							The key store file.
	 *	@param type							The type of the key store.
	 *	@param pswd							The password of the key store.	 
	 *	@throws HttpCollatorException		Error.
	 */
	public final void addKeyStoreEntry(
								java.security.cert.Certificate cert,
								String alias,
								String file,
								String type,
								String pswd)
										   throws HttpCollatorException
	{				
		try
		{
			//store the certificate in the keystore.							
			KeyStore key_store = getKeyStore(file,
											 type,
											 pswd);
			key_store.setCertificateEntry(alias, cert);
			FileOutputStream out_stream = new FileOutputStream(file);
			key_store.store(out_stream, (pswd.toCharArray()));
			out_stream.close();
		}		
		catch(java.security.cert.CertificateException ce)
		{
			throw (new HttpCollatorException(ce));
		}
		catch(NoSuchAlgorithmException nsae)
		{
			throw (new HttpCollatorException(nsae));
		}
		catch(KeyStoreException kse)
		{
			throw (new HttpCollatorException(kse));
	 	}
	 	catch(FileNotFoundException fnfe)
	 	{
	 		throw (new HttpCollatorException(fnfe));
	 	}
	 	catch(IOException ioe)
	 	{
	 		throw (new HttpCollatorException(ioe));
	 	}//try/catch.
	 	
	}//function.
	
	
	/**
	 *	Delete the named entry from the keystore.
	 *
	 *	@param entry						The entry name to delete.
	 *	@param file							The key store file.
	 *	@param type							The type of the key store.
	 *	@param pswd							The password of the key store.	 
	 *	@throws HttpCollatorException		Error.
	 */
	public final void deleteKeyStoreEntry(String entry,
															  String file,
															  String type,
															  String pswd)
															  	throws HttpCollatorException
	{				
		try
		{
			KeyStore key_store = getKeyStore(file,
											 type,
											 pswd);
			key_store.deleteEntry(entry);
			FileOutputStream out_stream = new FileOutputStream(file);
			key_store.store(out_stream, (pswd.toCharArray()));
			out_stream.close();
		}
		catch(java.security.cert.CertificateException ce)
		{
			throw (new HttpCollatorException(ce));
		}
		catch(NoSuchAlgorithmException nsae)
		{
			throw (new HttpCollatorException(nsae));
		}
		catch(KeyStoreException kse)
		{
			throw (new HttpCollatorException(kse));
	 	}
	 	catch(FileNotFoundException fnfe)
	 	{
	 		throw (new HttpCollatorException(fnfe));
	 	}
	 	catch(IOException ioe)
	 	{
	 		throw (new HttpCollatorException(ioe));
	 	}//try/catch.
		
	}//function.
	
	
	/**
	 *	Load the named key store.
	 *
	 *	@param file							The key store file.
	 *	@param type							The type of the key store.
	 *	@param pswd							The password of the key store.
	 *	@return rtn							An instance of the key store.
	 *	@throws HttpCollatorException		Error.
	 */	 	 	 	 
	public final KeyStore getKeyStore(File file,
														  String type,
														  String pswd)
															throws HttpCollatorException
	{				
		try
		{						
			//load the key store.
			KeyStore rtn = KeyStore.getInstance(type);
			FileInputStream in = new FileInputStream(file);
			rtn.load(in, (pswd.toCharArray()));
			in.close();
			
			return (rtn);
		}
		catch(java.security.cert.CertificateException ce)
		{
			throw (new HttpCollatorException(ce));
		}
		catch(KeyStoreException kse)
		{
			throw (new HttpCollatorException(kse));
		}
		catch(NoSuchAlgorithmException nsae)
		{
			throw (new HttpCollatorException(nsae));
		}
		catch(FileNotFoundException fnfe)
		{
			throw (new HttpCollatorException(fnfe));
		}
		catch(IOException ioe)
		{
			throw (new HttpCollatorException(ioe));
		}//try/catch.
		
	}//function.
	
	
	/**
	 *	Load the named key store.
	 *
	 *	@param file							The URI of the key store file.
	 *	@param type							The type of the key store.
	 *	@param pswd							The password of the key store.
	 *	@return rtn							An instance of the key store.
	 *	@throws HttpCollatorException		Error.
	 */
	public final KeyStore getKeyStore(String file,
														  String type,
														  String pswd)
															throws HttpCollatorException
	{				
		KeyStore rtn = getKeyStore((new File(file)),
								   type,
								   pswd);
		return (rtn);
		
	}//function.
	
	
	/**
	 *	Generates a unique alias for a new key store entry.
	 *
	 *	@param key_store					The key store to use.
	 *	@return rtn							The unique alias.
	 *	@throws HttpCollatorException		Error.
	 */
	public final String getUniqueAlias(KeyStore key_store)
														throws HttpCollatorException
	{
		try
		{
			StringBuffer rtn = new StringBuffer();
			
			//need to generate a unique key.				
			int max_try = 0;
			do
			{
				++max_try;
				if(((int)max_try) > ((int)2000))
				{
					String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_UNABLE_GENER_ALIAS");
					throw (new HttpCollatorException(err_msg));
				}//if.
				
				rtn.append(String.valueOf(System.currentTimeMillis()));
				
				if(((int)rtn.length()) < ((int)20))
				{
					rtn.append("ABCDEFGHIJKLMNOPQRSTUVWXYZ");//$NON-NLS-1$
					rtn = new StringBuffer(rtn.substring(0 , 20));
				}//if.								
			}
			while(key_store.containsAlias(rtn.toString()));//do/while.
			
			rtn = new StringBuffer(rtn.toString().toLowerCase());
			
			return (rtn.toString());
		}
		catch(KeyStoreException kse)
		{
			throw (new HttpCollatorException(kse));
		}//try/catch.
				
	}							
	
	private final String getScapaVersionOf(String scapa_plugin)throws HttpCollatorException
	{
	    try
	    {
	        String rtn = null;
	        
	        String std_path = Utilities.getStdPath();
	        
	        if(std_path == null)
	        {
	            //String err_msg = "std_path was null error.";
	            String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_WAS_NULL_ERR");
	            throw (new HttpCollatorException(err_msg));
	        }
	        
	        if(std_path.equalsIgnoreCase(""))
	        {
	            String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_WAS_EMPTY_ERR");
	            throw (new HttpCollatorException(err_msg));
	        }
	        
	        if(scapa_plugin.equalsIgnoreCase("com.scapatech.hyades.core"))//$NON-NLS-1$
	        {
		        if(std_path.endsWith("com.scapatech.hyades.core"))//$NON-NLS-1$
		        {
		            rtn = "";	            
		            return (rtn);
		        }
			}
	        else
	        {	        	
				//
				//change 'std_path' to e.g. "com.scapatech.utils" maybe + "_3.1.1".
				//	        	 
	        	 
				String parent_dir_name = getParentDirName(std_path);
				File parent_file = new File(parent_dir_name);
				String[] child_dir_names = parent_file.list();
				
				if(child_dir_names == null)
				{
					StringBuffer temp_buffer = new StringBuffer();
					temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_ERR_LOCATING"));
					temp_buffer.append(" \"");
					temp_buffer.append(scapa_plugin);
					temp_buffer.append("\" ");
					temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_ERR_LOCATING1"));
					temp_buffer.append(" \"");
					temp_buffer.append(parent_dir_name);
					temp_buffer.append("\".");
					
					throw (new HttpCollatorException(temp_buffer.toString()));
				}								
				
				for(int a=0; a<child_dir_names.length; ++a)
				{
					if(child_dir_names[a].lastIndexOf(scapa_plugin) != -1)
					{
						std_path = child_dir_names[a];
					}
				}
	        }	        	        	        	        	        	        	        	        
	        	        	        	        	        	        
	        if(std_path.endsWith(scapa_plugin))
	        {
	            rtn = "";//$NON-NLS-1$	            
	            return (rtn);
	        }
	        
	        int start_index = std_path.lastIndexOf("_");//$NON-NLS-1$
	        	        	        
	        if(start_index != -1)
	        {
	        	rtn = std_path.substring(start_index, std_path.length());
	        }
	        else
	        {
	            String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_STD_DOESNT_CONTAIN");
	            throw (new HttpCollatorException(err_msg));
	    	}
	        
			return (rtn);
		}
	    catch(Throwable thr)
	    {
	        if(thr instanceof HttpCollatorException)
	        {
	            throw ((HttpCollatorException)thr);
	        }
	        else
	        {
	            throw (new HttpCollatorException(thr));
	        }
	    }
	}
	
	private final String getParentDirName(String kid)
												   throws HttpCollatorException
	{				
	    try
	    {
	        String rtn  = null;
	        
	        if(kid == null)	        
	        {
	            String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_KID_NULL_STR");
	            throw (new HttpCollatorException(err_msg));
	        }
	        
	        if(kid.equals(""))
	        {
	            String err_msg = TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_KID_EMPTY_STR");
	            throw (new HttpCollatorException(err_msg));
	        }
	        
	        File file = new File(kid);
	        
	        if(!file.exists())
	        {
	            StringBuffer err_msg = new StringBuffer();
				err_msg.append(TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_KID_DOESNT_EXIST"));
				err_msg.append(": [");
				err_msg.append(kid);
				err_msg.append("]");
	            
	            throw (new HttpCollatorException(err_msg.toString()));
	        }
	        
	        if(!file.isDirectory())
	        {	            
	            StringBuffer err_msg = new StringBuffer();
				err_msg.append(TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_KID_NOT_DIR_ERR"));
				err_msg.append(": [");
				err_msg.append(kid);
				err_msg.append("]");
	            
	            throw (new HttpCollatorException(err_msg.toString()));
	        }
	        
	        File parent = file.getParentFile();
	        
	        if(parent == null)
	        {
	            StringBuffer err_msg = new StringBuffer();
				err_msg.append(TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_PARENT_NULL_ERR"));
				err_msg.append(": [");
				err_msg.append(kid);
				err_msg.append("]");
	            
	            throw (new HttpCollatorException(err_msg.toString()));
	        }
	        
	        if(!parent.exists())
	        {	            
	            StringBuffer err_msg = new StringBuffer();
				err_msg.append(TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_PARENT_DOESNT_EXIST"));
				err_msg.append(": [");
				err_msg.append(kid);
				err_msg.append("]");
	            
	            throw (new HttpCollatorException(err_msg.toString()));
	        }
	        
	        if(!parent.isDirectory())
	        {	            
	            StringBuffer err_msg = new StringBuffer();
				err_msg.append(TestEditorPlugin.getString("HTTP_HELPER_ERR_MSG_PARENT_NOT_DIR_ERR"));
				err_msg.append(": [");
				err_msg.append(kid);
				err_msg.append("]");
	            
	            throw (new HttpCollatorException(err_msg.toString()));
	        }
	        
	        rtn = parent.getAbsolutePath();
	        
	        return (rtn);
	    }
		catch(Throwable thr)
	    {
	        if(thr instanceof HttpCollatorException)
	        {
	            throw ((HttpCollatorException)thr);
	        }
	        else
	        {
	            throw (new HttpCollatorException(thr));
	        }
	    }
	}

	private final String getSystemClassPath()
										   throws HttpCollatorException
	{				
	    try
	    {
		    String rtn = null;
				
			try
			{
				rtn = System.getProperty("java.class.path");//$NON-NLS-1$				
				
				if(rtn != null)
				{
				    if(!rtn.endsWith(";"))//$NON-NLS-1$
				    {
				        StringBuffer temp_buffer = new StringBuffer();
				        temp_buffer.append(rtn);
				        temp_buffer.append(";");//$NON-NLS-1$
				        
				        rtn = temp_buffer.toString();
				    }
				}
			}
			catch(Throwable thr)
			{
			}
			
			if(rtn == null)
			{
			    rtn = "";//$NON-NLS-1$
			}
			
			return (rtn);
	    }
	    catch(Throwable thr)
	    {
	        if(thr instanceof HttpCollatorException)
	        {
	            throw ((HttpCollatorException)thr);
	        }
	        else
	        {
	            throw (new HttpCollatorException(thr));
	        }
	    }
	}
	
	/**
	 *	This function will run a process with the supplied parameters.
	 *
	 *	@param params						The string array of parameters.
	 *	@param debug						Debug mode.
	 *	@param debug_errors					Debug errors mode.
	 *	@throws HttpCollatorException		Error.
	 */
	public final void runExternalProcess(
									String[] params, 
									boolean debug, 
									boolean debug_errors)
														throws HttpCollatorException
	{	    	    
	
		try
		{
			if(m_debug)
			{
				StringBuffer temp_buffer = new StringBuffer();
				temp_buffer.append("\n\n");
				temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_RUN_EXT_PROCESS"));
				temp_buffer.append("\n");
				temp_buffer.append("*****************************************\n");
								
				for(int a=0; a<params.length; ++a)
				{		
					temp_buffer.append("["+params[a]+"]\n");					
				}
				
				temp_buffer.append("*****************************************\n");
				temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_RUN_EXT_PROCESS_END"));
				temp_buffer.append("\n\n");
				
				toScreen(temp_buffer.toString());
			}
		}
		catch(Throwable thr)
		{
			if(m_debug_errors)
			{
				thr.printStackTrace();
			}
		}
	
		try
		{						
			Runtime runtime = Runtime.getRuntime();
			
			Process process = runtime.exec(params);
						
			InputStream in_stream = process.getInputStream();						
			InputStream err_stream = process.getErrorStream();
			
			//need to use two threads to read the in/err streams to
			//prevent deadlock when printing errors to std out/err streams.			
			StreamReaderThread thread_in = new StreamReaderThread(in_stream,
																this.m_debug,
																this.m_debug_errors);
																
			StreamReaderThread thread_err = new StreamReaderThread(err_stream,
																this.m_debug_errors,
																this.m_debug_errors);
			thread_in.start();
			thread_err.start();
			
			int exit_code = process.waitFor();
			
			//at this point the external process has terminated so the 2 threads
			//reading the in/err stream should have terminated also. interrupt
			//them to stop them running anyway.
			try
			{
				if(thread_in.isAlive())
				{
					thread_in.interrupt();
				}//if.
			}
			catch(Throwable thr)
			{				
			}//try/catch.
			
			try
			{
				if(thread_err.isAlive())
				{
					thread_err.interrupt();
				}//if.
			}
			catch(Throwable thr)
			{				
			}//try/catch.
			
			if(((int)exit_code) != ((int)0))
			{	
				String run_msg = "";//$NON-NLS-1$
				if(params != null)
				{
					if(((int)params.length) > ((int)0))
					{
						run_msg = params[0];
					}//if.
				}//if.							
				
				StringBuffer temp_buffer = new StringBuffer();
				temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_ERR_EXEC_EXT_PROC"));
				temp_buffer.append(" \"");
				temp_buffer.append(run_msg);
				temp_buffer.append("\".");
				
				String err_msg = temp_buffer.toString();
				throw (new HttpCollatorException(err_msg));
			}//if.						
		}
		catch(IOException ioe)
		{
			throw (new HttpCollatorException(ioe));
		}
		catch(InterruptedException ie)
		{
			throw (new HttpCollatorException(ie));
		}//try/catch.
		
	}
	
	public static String getDecodedString(HttpTransaction transaction, String headerName, String encoded)
	{
		String decoded = null;
		
		if (transaction.getHeader(headerName) != null)
		{
	    	try
			{
	    		String encodings = transaction.getHeader(headerName).getValue();
	    		
				InputStream in = null;
				ByteArrayOutputStream out = new ByteArrayOutputStream();

				if (encodings.indexOf("gzip") != -1)
				{
		    		in = new GZIPInputStream(new ByteArrayInputStream(encoded.getBytes()));
				}
			    /*
			    else if (encodings.indexOf("compress") != -1)
			    {
			    	in = new ZipInputStream(in);
			    	ZipEntry ze = ((ZipInputStream)in).getNextEntry();
			    }
			    */
				else
					in = new ByteArrayInputStream(encoded.getBytes());
				
				byte[] buf = new byte[1024];
				int len;
				while ((len = in.read(buf)) > 0) 
					out.write(buf, 0, len);

				/*
				masterTrace.write("Response Body:[".getBytes());
				masterTrace.write(out.toByteArray());
				masterTrace.write("]\n".getBytes());
				masterTrace.flush();
				*/
				
				in.close();
				out.close();
			}
	    	catch (Throwable t)
			{
	    		t.printStackTrace();
	    		
	    		//masterTrace.write(("Response Body:[] <Scapa Debug Error> " + t.getMessage() + "\n").getBytes());
				//masterTrace.flush();
			}
		}
		
		return decoded;
	}
		
	/**
	 *	Inner class used to read input streams. This is needed when reading
	 *	the streams whilst running an external process.
	 */
	private final class StreamReaderThread
									extends Thread
	{
		private InputStream m_in_stream = null;
		
		private StringBuffer m_in_buffer = null;
				
		private boolean m_to_screen = false;
		private boolean m_debug_errors = false;						
		
		/**
		 *	Constructor.
		 */				
		private StreamReaderThread()
		{
		}//constructor.
		
		
		/**
		 *	Constructor.
		 *
		 *	@param in_stream					The input stream.
		 *	@param to_screen					Print to screen mode.
		 *	@param debug_errors					Debug errors mode.
		 *	@throws HttpCollatorException		Error.
		 */
		public StreamReaderThread(InputStream in_stream, 
								  boolean to_screen, 
								  boolean debug_errors)
											throws HttpCollatorException
		{
			this.m_in_stream = in_stream;
			this.m_in_buffer = new StringBuffer("");//$NON-NLS-1$
			this.m_to_screen = to_screen;
			this.m_debug_errors = debug_errors;			
			
		}//constructor.
		
		
		/**
		 *	The run function of this thread. This will read the input stream.
		 */
		public final void run()
		{
			try
			{
				int in_byte = -1;
				
				//read until stream closes.				
				while( ((int)(in_byte = this.m_in_stream.read())) != ((int)-1))
				{								
					this.m_in_buffer.append((char)in_byte);
				}//while.
				
				//print to screen.
				if(this.m_to_screen)
				{
					if( ((int)this.m_in_buffer.length()) > ((int)0) )
					{
						StringBuffer temp_buffer = new StringBuffer();
						temp_buffer.append("\n\n");
						temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_EXT_PROC_STR"));
						temp_buffer.append("\n");
						temp_buffer.append("*****************************************\n");
						temp_buffer.append("[");
						temp_buffer.append(m_in_buffer.toString());
						temp_buffer.append("]");
						temp_buffer.append("\n*****************************************");
						temp_buffer.append("\n\n");						
						
						toScreen(temp_buffer.toString());
					}//if.
				}//if.																
			}
			catch(Throwable thr)
			{
				if(this.m_debug_errors)
				{
					thr.printStackTrace();
					
					StringBuffer temp_buffer = new StringBuffer();
					temp_buffer.append(TestEditorPlugin.getString("HTTP_HELPER_BUFFER_ERR_STREAM_READ"));
					temp_buffer.append(" [");
					temp_buffer.append(m_in_buffer.toString());
					temp_buffer.append("]\n");
					
					toScreen(temp_buffer.toString());
				}//if.								
						
			}//try/catch.
			
		}//function.
		
		
	}
	
	private final class Counter
	{
		private int		m_count = 0;
		
		private Counter()
		{
		}
		
		public final void add()
		{
			++m_count;
		}
		
		public final void add(int num)
		{
			m_count += num;
		}
		
		public final int getCount()
		{
			return (m_count);
		}
	}
}//class.