package com.scapatech.collator.http_1_1;

import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.io.OutputStream;
import java.net.Socket;
import java.net.SocketException;
import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorPlugin;

public final class HttpResponse	extends HttpTransaction
{
	private String					m_string_1 = null;
	private String					m_string_2 = null;
	private String					m_oracle_forms_proxy_host = null;
	private int						m_oracle_forms_proxy_port = -1;
	private boolean					m_oracle_forms_socket_capture = false;
	private HttpResponseLine 		m_response_line = null;	
	private HttpRequest 			m_req = null;
	private boolean					m_chunked_response = false;	
	private ArrayList				m_chunks = null;
	private StringBuffer			m_trailer_buffer = null;	
	
	/**
	 *	Empty constructor.
	 */
	private HttpResponse()
	{		
	}//constructor.
	
	
	/**
	 *	Construct the object.
	 *
	 *	@param conn_id				The ID of the connection.
	 *	@param id					The ID of the transaction.
	 *	@param in_stream			The server input stream.
	 *	@param out_stream			The server output stream.
	 *	@param client_in_stream		The client input stream.
	 *	@param client_out_stream	The client output stream.
	 *	@param debug				Is debug mode on.
	 *	@param debug_errors			Is debug errors on.
	 *	@param ssl_mode				Is the connection in ssl mode.
	 *	@param ssl_sock				The ssl socket.
	 *	@param other_ssl_sock		The other ssl socket.
	 *	@param req					The HTTP request.
	 *	@param capture_proxy		The capture proxy.
	 *	@throws HttpCollatorException	Error.
	 */
	public HttpResponse(long conn_id,
						long id,
						InputStream in_stream,						
						OutputStream out_stream,
						InputStream client_in_stream,
						OutputStream client_out_stream,
						boolean debug,
						boolean debug_errors,
						boolean ssl_mode,
						Socket ssl_sock,
						Socket other_ssl_sock,
						HttpRequest req,
						HttpProxyServer capture_proxy,
						boolean	oracle_forms_socket_capture,
						String oracle_forms_proxy_host,
						int oracle_forms_proxy_port,
						boolean run_in_eclipse)throws HttpCollatorException
	{
		super(conn_id, 
			  id, 
			  in_stream, 
			  out_stream, 
			  client_in_stream, 
			  client_out_stream, 
			  debug,
			  debug_errors,
			  ssl_mode,
			  ssl_sock,
			  other_ssl_sock,
			  capture_proxy,
			  run_in_eclipse);
		
		m_chunks = new ArrayList();
		m_trailer_buffer = new StringBuffer();
		m_oracle_forms_proxy_host = oracle_forms_proxy_host;
		m_oracle_forms_proxy_port = oracle_forms_proxy_port;
		m_oracle_forms_socket_capture = oracle_forms_socket_capture;
		this.m_req = req;		
		
	}//constructor.						
	
	public final String getBS()
	{
		return (m_body_buffer.toString());
	}
	
	public final String getTS()
	{
		return (m_trailer_buffer.toString());
	}
	
	public final void setTrailerBuffer(StringBuffer trailer_buffer)
	{
		m_trailer_buffer = trailer_buffer;
	}
	
	public final ArrayList getChunks()
	{
		return (m_chunks);
	}
	
	public final void setChunks(ArrayList chunks)
	{
		m_chunks = chunks;
	}
	
	public final void setChunkedResponse(boolean chunked_response)
	{
		m_chunked_response = chunked_response;
	}
	
	public final void sendHttpResponsePart2()throws HttpCollatorException
	{						
		StringBuffer temp_buffer = new StringBuffer();
		temp_buffer.append(m_body_buffer.toString());
		temp_buffer.append(m_trailer_buffer.toString());
		
		if(temp_buffer.length() > 0)
		{
			sendBytes(temp_buffer.toString());
		}				
	}
	
	public final StringBuffer getResponseBuffer()
	{
		return (m_buffer);
	}
	
	public final void setResponseBuffer(StringBuffer buffer)
	{
		m_buffer = buffer;
	}
	
	public final boolean hasResponse()
	{
		if(m_buffer != null)
		{
			if(m_buffer.length() > 0)
			{
				return (true);
			}
			else
			{
				return (false);
			}
		}
		else
		{
			return (false);
		}
	}
	
	public final void handleResponseAuthentication()throws HttpCollatorException
	{
		try
		{
			ArrayList all_headers = getHeaders();
			
			if(all_headers != null)
			{
				for(int a=0; a<all_headers.size(); ++a)
				{
					HttpHeader http_header = (HttpHeader)all_headers.get(a);
					
					if(http_header.getName().equalsIgnoreCase("WWW-Authenticate"))
					{
						m_modified = true;
				
						http_header.setName("Proxy-Authenticate");
				
						m_response_line.setStatus("407");
						
						if(m_response_line.getMessage().equalsIgnoreCase("Denied"))
						{
							m_response_line.setMessage("Proxy Access Denied");
						}
					}
					else if(http_header.getName().equalsIgnoreCase("Authentication-Info"))
					{
						m_modified = true;
				
						http_header.setName("Proxy-Authentication-Info");
					}
					else if(http_header.getName().equalsIgnoreCase("Unauthorized status code"))
					{
						m_modified = true;
				
						http_header.setValue("407");
				
						m_response_line.setStatus("407");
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
	}
	
	public final String getTrailerString()
	{
		return (m_trailer_buffer.toString());
	}
	
	public final String getHTTPStatusString()
	{
		return m_response_line.getHttpVersion() + " " + m_response_line.getStatus() + " " + m_response_line.getMessage();
	}
	
	public final boolean redirected()
	{
		return m_response_line.getStatus().trim().equals("301") || m_response_line.getStatus().trim().equals("302") || m_response_line.getStatus().trim().equals("303");
	}
	
	public final void printHTTPResponse()
	{
		try
		{
			StringBuffer response_string = null;										
			response_string = new StringBuffer();
			response_string.append(m_string_1);
			response_string.append(m_body_buffer.toString());
			response_string.append(m_trailer_buffer.toString());																		
			
			String display_string = getDisplayString();			
			
			synchronized(System.out)
			{
				synchronized(System.err)
				{
					boolean bad_char = false;
					
					System.out.print(display_string);
					
					for(int a=0; a<response_string.length();++a)
					{
						if( ((short)response_string.charAt(a)) == ((short)7) )
						{
							bad_char = true;							
							System.out.print("***BEL***");//$NON-NLS-1$
						}
						else if( ((short)response_string.charAt(a)) == ((short)13) )
						{
							bad_char = true;							
							System.out.print("***CR***");//$NON-NLS-1$
						}
						else
						{
							System.out.print(response_string.charAt(a));
						}
					}
					
					System.out.print("]\n");//$NON-NLS-1$
					
					if(bad_char)
					{						
						System.out.print(TestEditorPlugin.getString("HTTP_RESPONSE_PRINT_BEL"));
						System.out.print(TestEditorPlugin.getString("HTTP_RESPONSE_PRINT_RPCL_BEL"));
					}				
					
					System.out.print("\n\n");//$NON-NLS-1$
					System.out.flush();
				}
			}			
		}
		catch(Throwable thr)
		{
			if(m_debug_errors)
			{
				thr.printStackTrace();
			}
		}
	}
	
	public final void changeResponseHeaders(boolean forward_to_proxy)throws HttpCollatorException
	{													    	    
		HttpHeader header = getHeader("Connection");//$NON-NLS-1$						
		if(header != null)
		{								
			HttpHeader pconn_header = getHeader("Proxy-Connection");//$NON-NLS-1$
			
			if(pconn_header == null)
			{	
				m_modified = true;
								
				//"Proxy-Connection" header isn't in this response so just
				//re-name "Connection" to "Proxy-Connection".
				header.setName("Proxy-Connection");//$NON-NLS-1$						
			}
			else
			{										
				m_modified = true;

				//"Proxy-Connection" header is present in this response so just 
				//remove the "Connection" header.
				removeHeader(header);
			}
		}
	}
	
	/**
	 *	This will send the bytes that make up the response up to and including
	 *	the headers that may may have been modified.
	 *
	 *	@throws HttpCollatorException		Error!
	 */
	public final void sendHttpResponsePart1()throws HttpCollatorException
	{																	
		//modified.
		String version = m_response_line.getHttpVersion();
		String status = m_response_line.getStatus();
		String message = m_response_line.getMessage();
				
		StringBuffer first_line = new StringBuffer();
		first_line.append(version);
		first_line.append(" ");//$NON-NLS-1$
		first_line.append(status);
		first_line.append(" ");//$NON-NLS-1$
		first_line.append(message);
		first_line.append("\r\n");//$NON-NLS-1$
					
		//the headers.
		StringBuffer headers_lines = new StringBuffer();
		HttpHeader temp_header = null;
		String temp_name = "";//$NON-NLS-1$
		String temp_value = "";//$NON-NLS-1$
		for(int a=0; (((int)a)<((int)m_headers_list.size())); ++a)
		{
			temp_header = (HttpHeader)m_headers_list.get(a);
			temp_name = temp_header.getName();
			temp_value = temp_header.getValue();				
			headers_lines.append(temp_name);
			headers_lines.append(": ");//$NON-NLS-1$
			headers_lines.append(temp_value);
			headers_lines.append("\r\n");//$NON-NLS-1$				
		}//for.								
									
		StringBuffer response_string = new StringBuffer();
		response_string.append(first_line.toString());
		response_string.append(headers_lines.toString());
		response_string.append("\r\n");//$NON-NLS-1$
		response_string.append(m_extra_buffer.toString());
		m_string_1 = response_string.toString();
	
		if(response_string.length() > 0)
		{
			//send the bytes.
			sendBytes(response_string.toString());				
		}											
		
	}//function.
	
	public final String getDisplayString()throws HttpCollatorException
	{
		if(m_string_2 == null)
		{
			if(m_string_1 == null)
			{
				String err_msg = TestEditorPlugin.getString("HTTP_RESPONSE_ERR_MSG_STR_NOT_CREATED");
				throw (new HttpCollatorException(err_msg));
			}
			
			String temp_host_str = "";//$NON-NLS-1$
			if(m_to_proxy)
			{						
				temp_host_str = getProxyHost()+":"+getProxyPort();//$NON-NLS-1$
			}
			else
			{											
				temp_host_str = getHost()+":"+getPort();//$NON-NLS-1$
			}
			
			StringBuffer display_str = new StringBuffer();
			display_str.append("<-- HTTP Response (Connection: ");//$NON-NLS-1$
			display_str.append(String.valueOf(m_conn_id));
			display_str.append(", Transaction: ");//$NON-NLS-1$
			display_str.append(String.valueOf(m_id));
			display_str.append(") ");//$NON-NLS-1$
			display_str.append(String.valueOf(m_string_1.length()+getHttpBody().getBody().length()+getTrailerString().length()));
			display_str.append(" bytes.");//$NON-NLS-1$
			display_str.append(" Server(");//$NON-NLS-1$
			display_str.append(temp_host_str);
			display_str.append(").");//$NON-NLS-1$
			display_str.append(" Secure(");//$NON-NLS-1$
			display_str.append(m_ssl_mode);
			display_str.append(").");//$NON-NLS-1$
			display_str.append("\r\n");//$NON-NLS-1$
			m_string_2 = display_str.toString();
		}
		
		return (m_string_2);
	}
	
	public final String getHTTPResponseString()
	{
		return (m_string_1);
	}	
	
	/**
	 *	Returns the  "HttpResposeLine" object.
	 *
	 *	@return m_response_line		The HTTP response line object.
	 */	 
	public final HttpResponseLine getHttpResponseLine()
	{
		return (this.m_response_line);
		
	}//function.
		
	
	/**
	 *	Process the response line.
	 *
	 *	@throws HttpCollatorException		Error!
	 */
	public final void processHttpResponse()throws HttpCollatorException
	{											
		try
		{						
			//read up to (and including) the first LF, '\n', ASCII="10".			
			StringBuffer response_line = new StringBuffer("");//$NON-NLS-1$
			int read_byte = -1;			
						
			while( ((char)(read_byte = super.m_in_stream.read())) != ((char)'\n') )//$NON-NLS-1$
			{																
				if( ((int)read_byte) == ((int)-1) )//end of stream.
				{
					//Unexpected end of input stream.
					throw (new HttpCollatorException(ConnectionThread.m_END_OF_STREAM_MSG));
				}//if.				
				
				response_line.append((char)read_byte);
				super.m_buffer.append((char)read_byte);
			}//while.					
			
			//add the last LF.
			response_line.append((char)read_byte);
			super.m_buffer.append((char)read_byte);
			
			if(!( ((int)response_line.length()) > ((int)0) ))
			{
				String err_msg = TestEditorPlugin.getString("HTTP_RESPONSE_ERR_MSG_LINE_EMPTY");
				throw (new HttpCollatorException(err_msg));
			}//if.						
			
			this.m_response_line = new HttpResponseLine(response_line.toString());						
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
	 *	Process the HTTP body of the response. Note that the the entity body (or part of)
	 *	may already have been read in "processHttpHeaders()". This is done to solve a
	 *	rare problem involving chunks of available bytes.
	 *
	 *	@param connection_close				Should the connection close.
	 *	@throws HttpCollatorException		Error!
	 */
	public final void processHttpBody(boolean connection_close)throws HttpCollatorException
	{						
		try
		{
			//there are a number of different ways the entity body of an HTTP response
			//can be processed depending on if the connection is in SSL mode, if the connection
			//has a "Connection: close" in the request/response, and if the connection should
			//be "Connection: Keep-Alive".
			if(super.m_ssl_mode)
			{																				
				//create the thread to process the entity body of the response.
				SSLBodyThread body_thread = new SSLBodyThread(
															SSLBodyThread.m_RESPONSE_BODY,															
															super.m_in_stream,
															super.m_ssl_other_socket,
															this.m_req.getSSLBodyThread(),
															super.m_conn_id,
															m_body_buffer,
															m_oracle_forms_socket_capture);												
				
				super.m_capture_proxy.addSSLBodyThread(body_thread);
												
				//start the thread to process the entity body of the response.
				body_thread.start();																																																									
								
				synchronized(super.m_other_in_stream)
				{	
					try
					{
						//client input mark().																			
						super.m_other_in_stream.mark(2);																						
												
						//this will block the current thread until the client sends a byte.
						int client_byte = super.m_other_in_stream.read();																																												
						
						//reset the client input stream if it is still open.
						if(((int)client_byte) != ((int)-1))
						{							
							//client input reset();								
							super.m_other_in_stream.reset();																																																
						}//if.													
					}
					catch(Throwable thr)
					{														
						//do/nothing.
					}//try/catch.
					
				}//synchronized.												
								
				//set the thread to end.
				body_thread.setEndIt();
				
				//append the entity body to the main buffer.
				synchronized(m_body_buffer)
				{
					m_buffer.append(m_body_buffer.toString());													
				}
				
				//create the http body object.
				String body_str = m_extra_buffer.toString() + m_body_buffer.toString();
				m_body = new HttpBody(body_str);
			}
			else if(connection_close)
			{																						
				//if the connection should close then read from the server until "-1" is read.
				
				int available_server_bytes = 0;
				int read_plus_one = 0;
				byte[] body_bytes = null;
				int reading = 0;				
				
				for(;;)
				{
					try
					{
						//wee sleep.
						Thread.sleep(1);
					}
					catch(InterruptedException ie)
					{
						if(super.m_debug_errors)
						{
							ie.printStackTrace();
						}//if.
					}//try/catch.

					//read a byte.
					read_plus_one = super.m_in_stream.read();
					if( ((int)read_plus_one) == ((int)-1) )
					{
						//end of input stream.
						break;
					}//if.					
					
					available_server_bytes = super.m_in_stream.available();
					if( ((int)available_server_bytes) < ((int)0) )
					{
						String err_msg = TestEditorPlugin.getString("HTTP_RESPONSE_ERR_MSG_NEG_NO_AVAILABLE");
						throw (new HttpCollatorException(err_msg));
					}//if.
					
					//create an array to store the bytes.
					body_bytes = new byte[available_server_bytes+1];
					
					m_body_buffer.append((char)read_plus_one);
					m_buffer.append((char)read_plus_one);
					
					//add to index position '0' in the body bytes array.
					body_bytes[0] = (byte)read_plus_one;
					
					//read "available_server_bytes" bytes.
					//
					//start at index position '1' as '0' has been handled.
					for(int a=1; (((int)a)<((int)(available_server_bytes+1))); ++a)
					{
						reading = super.m_in_stream.read();						
						
						if( ((int)reading) == ((int)-1) )
						{
							//Unexpected end of input stream.
						
							//dump the current contents of the "body_bytes[]".
							try
							{
								if(!m_oracle_forms_socket_capture)																																
								{
									//dump it.
									sendBytes(m_body_buffer.toString());
								}
								
								//null the array.
								body_bytes = null;
							}
							catch(Throwable thr)
							{
								//do nothing.
							}//try/catch.
							
							if(!m_oracle_forms_socket_capture)
							{
								throw (new HttpCollatorException(ConnectionThread.m_END_OF_STREAM_MSG_2));
							}
							else
							{
								return;
							}
						}//if.
						
						m_body_buffer.append((char)reading);
						m_buffer.append((char)reading);
						
						body_bytes[a] = (byte)reading;
						
					}//for.										
					
					if(!m_oracle_forms_socket_capture)
					{
						if(body_bytes != null)
						{
							//send the bytes.
							sendBytes(body_bytes);
						}
					}					
					
					//null the array.
					body_bytes = null;
				}//for.
				
				//create the http body object.
				String body_str = m_extra_buffer.toString() + m_body_buffer.toString();
				m_body = new HttpBody(body_str);								
			}
			else
			{														
				//loop until there are bytes available on the client input stream.
				
				int available_client_bytes = 0;
				int available_server_bytes = 0;
				byte[] body_bytes = null;
				int reading = 0;
				
				while( ((int)(available_client_bytes = super.m_other_in_stream.available())) == ((int)0) )
				{										
					//sometimes the client will shutdown the socket connection.
					//since the standard way of checking for this doesn't work
					//as it should (i.e. "Socket.isClosed()", "Socket.isInputShutdown()",
					//"Socket.isOutputShutdown()", all return negative even when
					//the socket has closed!) nasty timeouts need to be used here.
					try
					{
						//mark the stream.
						super.m_other_in_stream.mark(2);
						
						//set a wee timeout.
						super.m_target_socket.setSoTimeout(1);												
						
						//try to read a byte.
						int temp_server_byte = super.m_other_in_stream.read();
						
						//it worked!
						
						//remove timeout.
						super.m_target_socket.setSoTimeout(0);
						
						if( ((int)temp_server_byte) == ((int)-1) )
						{
							String err_msg = TestEditorPlugin.getString("HTTP_RESPONSE_ERR_MSG_CLIENT_SHUTDOWN");
							throw (new HttpCollatorException(err_msg));
						}//if.
						
						//reset the stream.
						super.m_other_in_stream.reset();
						
						//break.
						break;
					}
					catch(InterruptedIOException ste)
					{
						//the attempt to read the client input stream timed-out.
						
						//remove timeout.
						super.m_target_socket.setSoTimeout(0);						
						
						//continue on.						
					}
					catch(Throwable thr)
					{
						//all possible types of exceptions will just be wrapped.
						
						throw (new HttpCollatorException(thr));
					}//try/catch.
					
					try
					{
						//wee wait.				
						Thread.sleep(1);					
					}
					catch(InterruptedException ie)
					{
						if(super.m_debug_errors)
						{
							ie.printStackTrace();
						}//if.
					}//try/catch.
					
					//try to read the server input stream.
					available_server_bytes = super.m_in_stream.available();
					if( ((int)available_server_bytes) < ((int)0) )
					{
						String err_msg = TestEditorPlugin.getString("HTTP_RESPONSE_ERR_MSG_NEG_NO_AVAILABLE");
						throw (new HttpCollatorException(err_msg));
					}//if.
					
					if(available_server_bytes == 0)
					{
						//zero bytes available to read.
						//just skip to the next iteration.
						continue;
					}//if.
					
					//create an array to store the bytes
					body_bytes = new byte[available_server_bytes];									
					
					//read "available_server_bytes" bytes.
					for(int a=0; (((int)a)<((int)available_server_bytes)); ++a)
					{
						reading = super.m_in_stream.read();
						
						if( ((int)reading) == ((int)-1) )
						{
							//Unexpected end of input stream.
						
							//dump the current contents of the "body_bytes[]".
							try
							{
								if(!m_oracle_forms_socket_capture)
								{
									//dump it.
									sendBytes(m_body_buffer.toString());
								}
								
								//null the array.
								body_bytes = null;
							}
							catch(Throwable thr)
							{
								//do nothing.
							}//try/catch.
							
							if(!m_oracle_forms_socket_capture)
							{
								throw (new HttpCollatorException(ConnectionThread.m_END_OF_STREAM_MSG_2));
							}
							else
							{
								return;
							}
						}//if.
						
						m_body_buffer.append((char)reading);
						m_buffer.append((char)reading);
						
						body_bytes[a] = (byte)reading;
						
					}//for.															
									
					if(!m_oracle_forms_socket_capture)
					{
						if(body_bytes != null)
						{
							//send the bytes.
							sendBytes(body_bytes);
						}
					}
					
					//null the array.
					body_bytes = null;
				}//while.				
				
				//byte destroyer.
				
				//client has started to make another request on
				//this stream so just throw away any remaining bytes.
				
				int total_junk = super.m_in_stream.available();
				for(int a=0; (((int)a)<((int)total_junk)); ++a)
				{
					//don't store the byte.
					super.m_in_stream.read();
				}//for.
												
				//create the http body object.
				String body_str = m_extra_buffer.toString() + m_body_buffer.toString();
				m_body = new HttpBody(body_str);
												
			}//if/else.						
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
	
	
}//class.