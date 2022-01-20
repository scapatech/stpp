package com.scapatech.collator.http_1_1;

import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.io.OutputStream;
import java.net.Socket;
import java.net.SocketException;
import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorPlugin;

public final class HttpRequest extends HttpTransaction
{
	private String				m_string_1 = null;	
	private String				m_string_2 = null;
	private boolean 			m_oracle_forms_socket_capture = false;
	private boolean 			m_oracle_forms_http_capture = false;
	private HttpMethod 			m_method = null;		
	private SSLBodyThread 		m_body_thread = null;	
	private Socket 				m_client = null;		
			
	
	/**
	 *	Empty constructor.
	 */
	private HttpRequest()
	{		
	}//constructor.
	
	
	/**
	 *	Construct the object.
	 *
	 *	@param conn_id				The ID of the connection.
	 *	@param id					The ID of the transaction.
	 *	@param in					The client input stream.
	 *	@param out					The client output stream.
	 *	@param debug				Is debug mode on.
	 *	@param debug_errors			Is debug errors on.
	 *	@param ssl_mode				Is the connection in ssl mode.
	 *	@param ssl_sock				The ssl socket.
	 *	@param other_ssl_sock		The other ssl socket.
	 *	@param client				Local server socket.
	 *	@param capture_proxy		The capture proxy.
	 *	@throws HttpCollatorException	Error.	 
	 */
	public HttpRequest( long conn_id, 
						long id,
						InputStream in,
						OutputStream out,
						boolean debug,
						boolean debug_errors,
						boolean ssl_mode,
						Socket ssl_sock,
						Socket other_ssl_sock,
						Socket client,
						HttpProxyServer capture_proxy,
						boolean oracle_forms_socket_capture,
						boolean oracle_forms_http_capture,
						boolean run_in_eclipse)throws HttpCollatorException
	{
		super(conn_id, id, in, out, debug, debug_errors, ssl_mode, ssl_sock, other_ssl_sock, capture_proxy, run_in_eclipse);						

		m_oracle_forms_socket_capture = oracle_forms_socket_capture;
		m_oracle_forms_http_capture = oracle_forms_http_capture;
		this.m_client = client;
		
	}//constructor.			
	
	public final void setRequestToClose()throws HttpCollatorException
	{				
		try
		{
			m_modified = true;
			
			//
			//remove the 'Keep-Alive' HTTP header.
			//
			removeHeader("Keep-Alive");//$NON-NLS-1$
			
			//
			//change the 'Connection' and 'Proxy-Connection' to 'close'.
			//
			HttpHeader con_header = getHeader("Connection");//$NON-NLS-1$
			
			if(con_header != null)
			{
				con_header.setValue("close");//$NON-NLS-1$
			}
			
			HttpHeader proxy_con_header = getHeader("Proxy-Connection");//$NON-NLS-1$
			
			if(proxy_con_header != null)
			{
				proxy_con_header.setValue("close");//$NON-NLS-1$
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
				throw (new HttpCollatorException(thr));
			}
		}
	}
	
	public final boolean hasRequest()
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
	
	public final void handleRequestAuthentication()throws HttpCollatorException
	{
		try
		{
			ArrayList all_headers = getHeaders();
			
			if(all_headers != null)
			{
				for(int a=0; a<all_headers.size(); ++a)
				{
					HttpHeader http_header = (HttpHeader)all_headers.get(a);
					
					if(http_header.getName().equalsIgnoreCase("Proxy-Authorization"))//$NON-NLS-1$
					{
						m_modified = true;
				
						http_header.setName("Authorization");//$NON-NLS-1$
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
	
	/**
	 *	Returns the ssl body thread.
	 *
	 *	@return m_body_thread		The ssl body thread.
	 */
	public final SSLBodyThread getSSLBodyThread()
	{
		return (this.m_body_thread);
	}//function.
	
	
	/**
	 *	Set the server input stream and the server output stream.
	 *
	 *	@param in		The input stream.
	 *	@param out		The output stream.
	 */
	public final void setTargetInputOutputStream(InputStream in, OutputStream out)
	{
		super.m_other_in_stream = in;
		super.m_out_stream = out;
		
	}//function.
						
	
	/**
	 *	Returns the "HttpMethod" object.
	 *
	 *	@return m_method		The http method object.
	 */
	public final HttpMethod getHttpMethod()
	{
		return (this.m_method);
		
	}//function.				
			
	/**
	 *	This will send the bytes that make up the request up to and including
	 *	the headers that may may have been modified.
	 *
	 *	@throws HttpCollatorException		Error!
	 */
	public final void sendHttpRequestPart1()throws HttpCollatorException
	{		
		//modified.
		
		//first line of HTTP request message.				
		String method = m_method.getMethod();
		String resource = m_method.getResource();
		String version = m_method.getHttpVersion();
					
		StringBuffer first_line = new StringBuffer();
		first_line.append(method);
		first_line.append(" ");//$NON-NLS-1$
		first_line.append(resource);
		first_line.append(" ");//$NON-NLS-1$
		first_line.append(version);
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
		
		StringBuffer req_string = new StringBuffer();
		req_string.append(first_line.toString());
		req_string.append(headers_lines.toString());
		req_string.append("\r\n");//$NON-NLS-1$
		req_string.append(m_extra_buffer.toString());
		m_string_1 = req_string.toString();			
		
		if(req_string.length() > 0)
		{
			//write the bytes to the output stream.
			sendBytes(req_string.toString());
		}									
						
	}//function.			
	
				
	/**
	 *	Process the HTTP method line in the request.
	 *
	 *	@throws HttpCollatorException		Error!
	 */
	public final void processHttpMethod()throws HttpCollatorException
	{				
		try
		{
			//read up to (and including) the first LF, '\n', ASCII="10".
			StringBuffer method_line = new StringBuffer("");//$NON-NLS-1$
			int read_byte = -1;										
								
			while( ((char)(read_byte = super.m_in_stream.read())) != ((char)'\n') )//$NON-NLS-1$
			{																
				if( ((int)read_byte) == ((int)-1) )//end of stream.
				{										
					//Unexpected end of input stream.
					throw (new HttpCollatorException(ConnectionThread.m_END_OF_STREAM_MSG));
				}//if.								
				
				method_line.append((char)read_byte);
				super.m_buffer.append((char)read_byte);
			}//while.			
			
			//add the last LF.
			method_line.append((char)read_byte);
			super.m_buffer.append((char)read_byte);			
			
			if(!( ((int)method_line.length()) > ((int)0) ))
			{
				String err_msg = TestEditorPlugin.getString("HTTP_REQUEST_ERR_MSG_LINE_EMPTY");
				throw (new HttpCollatorException(err_msg));
			}//if.			
			
			this.m_method = new HttpMethod(method_line.toString());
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
	
	public final String getDisplayString()throws HttpCollatorException
	{
		if(m_string_2 == null)
		{
			if(m_string_1 == null)
			{
				String err_msg = TestEditorPlugin.getString("HTTP_REQUEST_ERR_MSG_REQ_NOT_CREATED");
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
			display_str.append("--> HTTP Request (Connection: ");//$NON-NLS-1$
			display_str.append(String.valueOf(m_conn_id));
			display_str.append(", Transaction: ");//$NON-NLS-1$
			display_str.append(String.valueOf(m_id));
			display_str.append(") ");//$NON-NLS-1$
			display_str.append(String.valueOf(m_string_1.length()));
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
	
	public final String getHTTPRequestString()
	{
		return (m_string_1);
	}		
	
	public final void printHTTPRequest()
	{
		try
		{
			StringBuffer req_string = null;
										
			if(m_string_1 == null)
			{
				String err_msg = TestEditorPlugin.getString("HTTP_REQUEST_ERR_MSG_HTTP_NOT_CREATED");
				throw (new HttpCollatorException(err_msg));
			}
			
			req_string = new StringBuffer();
			req_string.append(m_string_1);
			req_string.append(m_body_buffer.toString());												

			String display_str = getDisplayString();
																					
			synchronized(System.out)
			{
				synchronized(System.err)
				{
					boolean bad_char = false;
					
					System.out.print(display_str);
								
					for(int a=0; a<req_string.length(); ++a)
					{
						if( ((short)req_string.charAt(a)) == ((short)7) )
						{
							bad_char = true;							
							System.out.print("***BEL***");//$NON-NLS-1$
						}
						else if( ((short)req_string.charAt(a)) == ((short)13) )
						{
							bad_char = true;							
							System.out.print("***CR***");//$NON-NLS-1$
						}
						else
						{
							System.out.print(req_string.charAt(a));
						}
					}
		
					System.out.print("]\n");//$NON-NLS-1$
		
					if(bad_char)
					{						
						System.out.print(TestEditorPlugin.getString("HTTP_REQUEST_PRIT_BEL"));
						System.out.print(TestEditorPlugin.getString("HTTP_REQUEST_PRIT_RPLC_BEL"));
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
			
			return;
		}
	}		
	
	/**
	 *	Process the HTTP body of the request. Note that the the entity body (or part of)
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
			//is the connection in ssl mode.
			if(super.m_ssl_mode)
			{																	
				//create the thread to process the entity body of the request.		
				this.m_body_thread = new SSLBodyThread(	SSLBodyThread.m_REQUEST_BODY,
														m_body_buffer,
														super.m_in_stream,
														super.m_ssl_other_socket,
														super.m_conn_id,
														this.m_client,
														m_oracle_forms_http_capture);												
				
				super.m_capture_proxy.addSSLBodyThread(this.m_body_thread);
				
				//start the thread to process the entity body of the request.
				this.m_body_thread.start();				
				
				synchronized(super.m_other_in_stream)
				{
					//server input mark().				
					super.m_other_in_stream.mark(2);												
					
					//this will block the current thread until the server sends a byte.
					int server_byte = super.m_other_in_stream.read();
					if(((int)server_byte) == ((int)-1))
					{
						String err_msg = TestEditorPlugin.getString("HTTP_REQUEST_ERR_MSG_IN_STREAM_CLOSED");
						throw (new HttpCollatorException(err_msg));
					}//if.								
					
					//server input reset().
					super.m_other_in_stream.reset();				
					
				}//synchronized.				
				
				//set the thread to end.
				//since the server has started to respond to the request, any more
				//bytes left on the input stream (from the client) will be thrown away.
				this.m_body_thread.setEndIt();								
				
				//append the entity body to the main buffer.
				synchronized(m_body_buffer)
				{
					super.m_buffer.append(m_body_buffer.toString());													
				}//synchronized.
				
				//create the http body object.
				String body_str = super.m_extra_buffer.toString() + m_body_buffer.toString();
				this.m_body = new HttpBody(body_str);								
			}
			else
			{																						
				//loop until there are bytes available on the server input stream.
							
				int available_client_bytes = 0;
				int available_server_bytes = 0;
				byte[] body_bytes = null;
				int reading = -1;
				
				while( ((int)(available_server_bytes = super.m_other_in_stream.available())) == ((int)0) )
				{										
					//sometimes the server will shutdown the socket connection.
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
							String err_msg = TestEditorPlugin.getString("HTTP_REQUEST_ERR_MSG_SERVER_SHUTDOWN");
							throw (new HttpCollatorException(err_msg));
						}//if.
						
						//reset the stream.
						super.m_other_in_stream.reset();
						
						//break.
						break;
					}
					catch(InterruptedIOException ste)
					{
						//the attempt to read the server input stream timed-out.
						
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
					
					//try to read the client input stream.
					available_client_bytes = super.m_in_stream.available();
					if( ((int)available_client_bytes) < ((int)0) )
					{
						String err_msg = TestEditorPlugin.getString("HTTP_REQUEST_ERR_MSG_NEG_NO_BYTES");
						throw (new HttpCollatorException(err_msg));
					}//if.
					
					if(((int)available_client_bytes) == ((int)0))
					{												
						//zero bytes available to read.
						//just skip to the next iteration.
						continue;
					}//if.
					
					//create an array to store the bytes
					body_bytes = new byte[available_client_bytes];
					
					//read "available_client_bytes" bytes.
					for(int a=0; (((int)a)<((int)available_client_bytes)); ++a)
					{
						reading = super.m_in_stream.read();
						
						if( ((int)reading) == ((int)-1) )
						{
							//Unexpected end of input stream.
							
							//dump the current contents of the "body_bytes[]".
							try
							{	
								//if(!m_oracle_forms_socket_capture)
								//{
									//dump it.
									sendBytes(m_body_buffer.toString());
								//}								
								
								//null the array.
								body_bytes = null;
							}
							catch(Throwable thr)
							{
								//do nothing.
							}//try/catch.
							
							//if(!m_oracle_forms_socket_capture)
							//{
								throw (new HttpCollatorException(ConnectionThread.m_END_OF_STREAM_MSG_2));
							//}
							//else
							//{
							//	return;
							//}
						}//if.
						
						body_bytes[a] = (byte)reading;

						m_body_buffer.append((char)reading);
						m_buffer.append((char)reading);
						
					}//for.
					
					//if(!m_oracle_forms_socket_capture)
					//{
						if(body_bytes != null)
						{							
							//send the bytes.
							sendBytes(body_bytes);																								
						}//if.
					//}
					
					//null the array.
					body_bytes = null;
						
				}//while.
												
				//byte destroyer.
				
				//it should be possible to continue reading from
				//the client until the server responds BUT there
				//are strange cases when the response happens before
				//the full request has been made. this results in bytes
				//that are at the end of one request ending up at the
				//start of the next one for a connection. to try and solve this
				//strange problem check the client stream for bytes after the
				//server starts to respond.
				int total_junk = super.m_in_stream.available();
				
				for(int a=0; (((int)a)<((int)total_junk)); ++a)
				{
					//don't store the byte.
					super.m_in_stream.read();
				}//for.								
				
				//create the http body object.
				String body_str = super.m_extra_buffer.toString() + m_body_buffer.toString();
				this.m_body = new HttpBody(body_str);
				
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
	
	
	/**
	 *	Is the request for a tunnel.
	 *
	 *	@param is_tunnel		Boolean to indicate if this is a tunnel request.
	 */
	public final boolean isTunnelRequest()
	{
		boolean is_tunnel = false;
		
		if(this.m_method.getMethod().equalsIgnoreCase("CONNECT"))//$NON-NLS-1$
		{
			//yes.
			is_tunnel = true;
			return (is_tunnel);
		}//if.
		
		//no.
		is_tunnel = false;
		return (is_tunnel);
		
	}//function.									
	
	
	/**
	 *	This will remove the host part of a resource in an HTTP request if present.
	 *
	 *	@throws HttpCollatorException		Error.
	 */
	public final void changeResource()throws HttpCollatorException
	{
		try
		{
			HttpMethod http_method = getHttpMethod();
			
			String res_str = http_method.getResource();
			
			if(res_str.startsWith("http://"))//$NON-NLS-1$
			{
				super.m_modified = true;
				
				String new_res_str = res_str.substring( (res_str.indexOf("http://")+("http://".length())),//$NON-NLS-1$ //$NON-NLS-2$
														res_str.length());
														
				new_res_str = new_res_str.substring( (new_res_str.indexOf("/")),//$NON-NLS-1$ 
													 (new_res_str.length()));
													 
				http_method.setResource(new_res_str);				
			}
			else if(res_str.startsWith("https://"))//$NON-NLS-1$
			{
				super.m_modified = true;
				
				String new_res_str = res_str.substring( (res_str.indexOf("https://")+("https://".length())),//$NON-NLS-1$ //$NON-NLS-2$
														res_str.length());
														
				new_res_str = new_res_str.substring( (new_res_str.indexOf("/")),//$NON-NLS-1$ 
													 (new_res_str.length()));
				
				http_method.setResource(new_res_str);								
			}//if/else.						
		}
		catch(IndexOutOfBoundsException ioobe)
		{
			throw (new HttpCollatorException(ioobe));
		}//try/catch.
		
	}//function.
				
	
}//class.