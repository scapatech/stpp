package com.scapatech.web.collator.proxy;

import java.util.ArrayList;
import java.util.StringTokenizer;

import com.scapatech.web.collator.WebCollatorException;

public class WebHelperOracleForms
{
	private static final String	m_ORACLE_FORMS_DEFAULT_PORT = "9000";
	
	private static final class Counter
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
	
	public static final synchronized ArrayList checkOracleFormsResponse(String oracle_forms_proxy_host, int oracle_forms_proxy_port, WebRequest http_request, WebResponse http_response, boolean debug_errors) throws WebCollatorException
	{						
		ArrayList rtn = new ArrayList();
				
		try
		{
			String str1 = http_response.getWebBody().getString();
			
			if(str1 == null)
				throw new WebCollatorException(WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_NO_BODY"));
			
			StringBuffer string_buffer = new StringBuffer(str1);			

			synchronized(string_buffer)
			{																																									
				//get and replace the "serverHost".
				
				String server_host = "";
				boolean content_length = false;
				boolean chunked = false;
				WebHeader temp_header = null;
				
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
					http_response.setHttpBody(string_buffer.toString());																									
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
								String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_LOCATE_STRING");
								throw (new WebCollatorException(err_msg));
							}
						}
					}
				}																																					
			}						
		}
		catch(Throwable thr)
		{
			if(thr instanceof WebCollatorException)
			{
				throw ((WebCollatorException)thr);
			}
			else
			{
				throw (new WebCollatorException(thr.getMessage()));
			}
		}		
		
		return (rtn);
	}

	private static final synchronized int replaceNameValue(String name, String new_value, StringBuffer original_str) throws WebCollatorException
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
			if(thr instanceof WebCollatorException)
			{
				throw ((WebCollatorException)thr);
			}
			else
			{
				throw (new WebCollatorException(thr.getMessage()));
			}
		}
	}

	private static final synchronized String getAndReplaceParamString(String param_str, StringBuffer original_str, WebRequest http_request, WebResponse http_response, String new_value, boolean modify, Counter counter) throws WebCollatorException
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
			if(thr instanceof WebCollatorException)
			{
				throw ((WebCollatorException)thr);
			}
			else
			{
				throw (new WebCollatorException(thr.getMessage()));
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
	private static final synchronized String getAndReplaceData(String param_str, StringBuffer original_str, WebRequest http_request, WebResponse http_response, String new_value, boolean modify, Counter counter) throws WebCollatorException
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
				WebHeader host_header = http_request.getHeader("Host");//$NON-NLS-1$
				
				if(host_header == null)
				{
					String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_REQUEST_NO_HOST");
					throw (new WebCollatorException(err_msg));
				}
				
				String host_str = host_header.getValue();
				
				if(host_str == null)
				{
					String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_REQUEST_NULL_HOST");
					throw (new WebCollatorException(err_msg));
				}
				
				if(host_str.equalsIgnoreCase(""))
				{
					String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_REQUEST_EMPTY_HOST");
					throw (new WebCollatorException(err_msg));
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
			if(thr instanceof WebCollatorException)
			{
				throw ((WebCollatorException)thr);
			}
			else
			{
				throw (new WebCollatorException(thr.getMessage()));
			}
		}
	}
	
	private static final synchronized String getAndReplaceScriptVariable(String var_name, StringBuffer original_str, String new_value, boolean modify, Counter counter) throws WebCollatorException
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
			if(thr instanceof WebCollatorException)
			{
				throw ((WebCollatorException)thr);
			}
			else
			{
				throw (new WebCollatorException(thr.getMessage()));
			}
		}
	}		
	
	private static final synchronized void recalculateContentLength(WebResponse http_response, StringBuffer string_buffer) throws WebCollatorException
	{
		try
		{
			WebHeader cont_header = http_response.getHeader("Content-Length");//$NON-NLS-1$
						
			if(cont_header == null)
			{
				String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_RECALC_HTTP_BODY");
				throw (new WebCollatorException(err_msg));
			}						
			
			String cont_header_val = cont_header.getValue();
			
			if(cont_header_val == null)
			{
				String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_NO_CONTENT_FOUND");
				throw (new WebCollatorException(err_msg));
			}
			
			if(cont_header_val.equalsIgnoreCase(""))
			{
				String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_EMPTY_CONTENT");
				throw (new WebCollatorException(err_msg));
			}
			
			int original_size = Integer.parseInt(cont_header_val);		
			
			int http_body_size = string_buffer.length();
			
			if(original_size != http_body_size)
				cont_header.setValue(String.valueOf(http_body_size));
		}
		catch(Throwable thr)
		{
			if(thr instanceof WebCollatorException)
			{
				throw ((WebCollatorException)thr);
			}
			else
			{
				throw (new WebCollatorException(thr.getMessage()));
			}
		}
	}
	
	private static final synchronized void processChunkedResponse(WebResponse 	http_response) throws WebCollatorException
	{
		try
		{						
			ArrayList<WebChunk> chunks = new ArrayList<WebChunk>();
			int x1 = 0;
			int x2 = 0;
			String chunk_size = null;
			int int_chunk_size = 0;
			String chunk_body = null;
			int calc_chunk_size = 0;
			String original_http_body = http_response.getWebBody().getString();
			//WebChunk http_chunk = null;			
			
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
					chunks.add(new WebChunk("0",//$NON-NLS-1$
											  "")//$NON-NLS-1$
							  );
							  
					++x2;
					
					if(x2 < original_http_body.length())
					{												
						String trailer_str = original_http_body.substring(x2,
																		  original_http_body.length());
						//http_response.setTrailerBuffer(new StringBuffer(trailer_str));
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
					err_msg.append(WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_CHUNCK_SIZE"));
					err_msg.append("[");
					err_msg.append(String.valueOf(int_chunk_size));
					err_msg.append("], ");
					err_msg.append(WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_CHUNCK_SIZE1"));
					err_msg.append("[");
					err_msg.append(String.valueOf(calc_chunk_size));
					err_msg.append("].");
					
					throw (new WebCollatorException(err_msg.toString()));
				}
				
				//add chunk to list.				
				chunks.add(new WebChunk(chunk_size, chunk_body));
				
				++x2;
				x1 = x2;								
			}
			
			http_response.setChunks(chunks);
		}
		catch(Throwable thr)
		{
			if(thr instanceof WebCollatorException)
			{
				throw ((WebCollatorException)thr);
			}
			else
			{
				throw (new WebCollatorException(thr.getMessage()));
			}
		}
	}

	private static final synchronized boolean modifyChunkedResponse(WebResponse 		http_response,
															 WebRequest		http_request,
														  	 String				server_host,
														  	 String				server_port,
														     String				oracle_forms_proxy_host,
														  	 int				oracle_forms_proxy_port,
														  	 boolean			debug_errors) throws WebCollatorException
	{				
		boolean rtn = true;
		
		try
		{
			ArrayList<WebChunk> chunks = http_response.getChunks();
			
			if(chunks.size() == 0)
			{
				String err_msg = WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_ZERO_CHUNKS");
				throw (new WebCollatorException(err_msg));
			}
						
			Counter counter = new Counter();
			
			for(int a=0; a<chunks.size(); ++a)
			{
				WebChunk chunk = chunks.get(a);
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
				WebChunk chunk = (WebChunk)chunks.get(a);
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
					err_msg.append(WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_ORACLE_FORMS"));
					err_msg.append("[");
					err_msg.append(counter.getCount());
					err_msg.append("] ");
					err_msg.append(WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_ORACLE_FORMS1"));
					err_msg.append(" [");
					err_msg.append(counter_2.getCount());
					err_msg.append("] ");
					err_msg.append(WebProxyPresentationStrings.get("HTTP_HELPER_ERR_MSG_ORACLE_FORMS2"));
					new WebCollatorException(err_msg.toString()).printStackTrace();
				}
								
				//append all chunks into 1 big chunk.
				
				rtn = false;								
				
				int mega_chunk_size_int = mega_chunk.length();
				String mega_chunk_size_string = Integer.toHexString(mega_chunk_size_int);
				
				
				WebChunk mega_chunk_obj = new WebChunk(mega_chunk_size_string,
														 mega_chunk.toString());														 
				WebChunk zero_chunk = new WebChunk("0",//$NON-NLS-1$
													 "");//$NON-NLS-1$
				ArrayList<WebChunk> new_chunks = new ArrayList<WebChunk>();
				new_chunks.add(mega_chunk_obj);
				new_chunks.add(zero_chunk);
				http_response.setChunks(new_chunks);
			}									
																					 			 			 
			//replace the 'HttpBody' in the HTTP response.
			
			StringBuffer new_http_body = new StringBuffer();
			
			ArrayList<WebChunk> complete_chunks = http_response.getChunks();
			
			for(int a=0; a<complete_chunks.size(); ++a)
			{
				WebChunk chunk = complete_chunks.get(a);
				new_http_body.append(chunk.getCompleteChunk());
			}
																								
			http_response.setHttpBody(new_http_body.toString());									
		}
		catch(Throwable thr)
		{
			if(thr instanceof WebCollatorException)
			{
				throw ((WebCollatorException)thr);
			}
			else
			{				
				throw (new WebCollatorException(thr));
			}
		}
				
		return (rtn);
	}
	
}
