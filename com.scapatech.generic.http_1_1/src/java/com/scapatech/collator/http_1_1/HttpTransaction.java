package com.scapatech.collator.http_1_1;


import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.net.SocketException;
import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorPlugin;


/**
 *	This contains common features of a HTTP transaction and is the super class
 *	of both "HttpRequest" and "HttpResponse".
 */
public abstract class HttpTransaction
{
	protected InputStream m_in_stream = null;
	protected OutputStream m_out_stream = null;
	
	protected InputStream m_other_in_stream = null;
	protected OutputStream m_other_out_stream = null;
	
 	protected int m_max_send_size = 255;
	
	protected StringBuffer m_buffer = null;
	
	protected StringBuffer m_extra_buffer = null;
	protected StringBuffer m_body_buffer = null;
	protected HttpBody m_body = null;
	
	protected ArrayList m_headers_list = null;
	
	protected boolean m_modified = false;
	
	protected long m_conn_id = 0;
	protected long m_id = 0;		
	
	protected boolean m_debug = false;
	
	protected boolean m_debug_errors = false;
	
	protected boolean m_ssl_mode = false;

	protected Socket m_ssl_socket = null;
	protected Socket m_ssl_other_socket = null;
	
	protected String m_host = "";//$NON-NLS-1$
	protected String m_port = "";//$NON-NLS-1$

	protected boolean m_to_proxy = false;
	protected String m_proxy_host = "";//$NON-NLS-1$
	protected String m_proxy_port = "";//$NON-NLS-1$
	
	protected HttpProxyServer m_capture_proxy = null;	
	
	protected HttpHelper m_helper = null;
	
	protected Socket m_target_socket = null;
	
	
	/**
	 *	Empty constructor.
	 */
	protected HttpTransaction()
	{
	}//constructor.
	
	
	/**
	 *	Construct the object.
	 *
	 *	@param conn_id				The ID of the connection.
	 *	@param id					The ID of the transaction.
	 *	@param in					The input stream.
	 *	@param other_out			The other output stream.
	 *	@param debug				Is debug mode on.
	 *	@param debug_errors			Is debug errors on.
	 *	@param ssl_mode				Is the connection in ssl mode.
	 *	@param ssl_sock				The ssl socket.
	 *	@param other_ssl_sock		The other ssl socket.
	 *	@param capture_proxy		The capture proxy.
	 *	@throws HttpCollatorException	Error.
	 */
	protected HttpTransaction(	long conn_id, 
								long id, 
								InputStream in,
								OutputStream other_out,
								boolean debug,
								boolean debug_errors,
								boolean ssl_mode,
								Socket ssl_sock,
								Socket other_ssl_sock,
								HttpProxyServer capture_proxy,
								boolean run_in_eclipse)throws HttpCollatorException
	{
		this.m_conn_id = conn_id;
		this.m_id = id;
		this.m_in_stream = in;
		this.m_other_out_stream = other_out;
		this.m_debug = debug;
		this.m_debug_errors = debug_errors;
		this.m_ssl_mode = ssl_mode;
		this.m_ssl_socket = ssl_sock;
		this.m_ssl_other_socket = other_ssl_sock;
		this.m_capture_proxy = capture_proxy;
		
		this.m_helper = new HttpHelper(run_in_eclipse);		
		this.m_buffer = new StringBuffer("");//$NON-NLS-1$
		this.m_extra_buffer = new StringBuffer("");//$NON-NLS-1$
		m_body_buffer = new StringBuffer();
		this.m_headers_list = new ArrayList();
		m_body = new HttpBody("");//$NON-NLS-1$
	}//constructor.
	
	
	/**
	 *	Construct the object.
	 *
	 *	@param conn_id				The ID of the connection.
	 *	@param id					The ID of the transaction.
	 *	@param in_stream			The input stream.
	 *	@param other_out_stream		The other output stream.
	 *	@param other_in_stream		The other input stream.
	 *	@param out_stream			The output stream.
	 *	@param debug				Is debug mode on.
	 *	@param debug_errors			Is debug_errors on.
	 *	@param ssl_mode				Is the connection in ssl mode.
	 *	@param ssl_sock				The ssl socket.
	 *	@param other_ssl_sock		The other ssl socket.
	 *	@param capture_proxy		The capture proxy.
	 *	@throws HttpCollatorException	Error.
	 */
	protected HttpTransaction(	long conn_id,
								long id,
								InputStream in_stream, 
								OutputStream other_out_stream,
								InputStream other_in_stream,
								OutputStream out_stream,
								boolean debug,
								boolean debug_errors,
								boolean ssl_mode,
								Socket ssl_sock,
								Socket other_ssl_sock,
								HttpProxyServer capture_proxy,
								boolean run_in_eclipse)throws HttpCollatorException
	{
		this.m_conn_id = conn_id;
		this.m_id = id;
		this.m_in_stream = in_stream;
		this.m_other_out_stream = other_out_stream;
		this.m_other_in_stream = other_in_stream;
		this.m_out_stream = out_stream;
		this.m_debug = debug;
		this.m_debug_errors = debug_errors;
		this.m_ssl_mode = ssl_mode;
		this.m_ssl_socket = ssl_sock;
		this.m_ssl_other_socket = other_ssl_sock;
		this.m_capture_proxy = capture_proxy;
		
		this.m_helper = new HttpHelper(run_in_eclipse);		
		this.m_buffer = new StringBuffer("");//$NON-NLS-1$
		this.m_extra_buffer = new StringBuffer("");//$NON-NLS-1$
		m_body_buffer = new StringBuffer();
		this.m_headers_list = new ArrayList();
		m_body = new HttpBody("");//$NON-NLS-1$
	}//constructor.	
	
	public final long getConnectionNumber()
	{
		return (m_conn_id);
	}
	
	public final long getTransactionNumber()
	{
		return (m_id);
	}
	
	public final String getExtraBuffer()
	{
		return m_extra_buffer.toString();
	}
	
	public final void addHeader(HttpHeader new_header)
	{
		m_headers_list.add(new_header);
	}
	
	public final void setHttpBody(HttpBody http_body)
	{				
		m_body = http_body;
		m_extra_buffer = new StringBuffer();
		m_body_buffer = new StringBuffer(m_body.getBody());
	}
	
	public final HttpBody getHttpBody()
	{
		return (m_body);
	}

	public final void setModified(boolean modified)
	{
		m_modified = modified;
	}
	
	/**
	 *	This will change the selected headers in an HTTP request if present.
	 *
	 *	@param forward_to_proxy				Forward to proxy.
	 *	@throws HttpCollatorException		Error.
	 */
	public final void changeHeaders(boolean forward_to_proxy)throws HttpCollatorException
	{												
		HttpHeader proxy_header = getHeader("Proxy-Connection");//$NON-NLS-1$			
		if(proxy_header != null)
		{					
			if(!forward_to_proxy)
			{
				HttpHeader conn_header = getHeader("Connection");//$NON-NLS-1$
				
				if(conn_header == null)
				{	
					this.m_modified = true;
									
					//"Connection" header isn't in this request so just
					//re-name "Proxy-Connection" to "Connection".
					proxy_header.setName("Connection");//$NON-NLS-1$						
				}
				else
				{										
					this.m_modified = true;

					//"Connection" header is present in this request so just 
					//remove the "Proxy-Connection" header.
					removeHeader(proxy_header);
				}//if/else.				
			}//if.
		}//if.
		
	}//function.
	
	
	/**
	 *	Returns "true" if the transaction is in secure mode.
	 *
	 *	@return m_ssl_mode		Is this transaction in secure mode.
	 */
	public final boolean getSSLMode()
	{
		return (this.m_ssl_mode);
		
	}//function.
	
	
	/**
	 *	Change the input/output streams.
	 *
	 *	@param in		The input stream.
	 *	@param out		The output stream.
	 */
	public final void setStreams(InputStream in, OutputStream out)
	{				
		this.m_in_stream = in;
		this.m_out_stream = out;
	}//function.
	
	
	/**
	 *	Change the other input/output streams.
	 *
	 *	@param in		The input stream.
	 *	@param out		The output stream.
	 */
	public final void setOtherStreams(InputStream in, OutputStream out)
	{				
		this.m_other_in_stream = in;
		this.m_other_out_stream = out;
	}//function.
	
	
	/**
	 *	This is obtained by asking the socket connected to the target what
	 *	the size of its send buffer is.
	 *
	 *	@param size						The maximum size of the send buffer.
	 *	@param HttpCollatorException	Error!
	 */
	public final void setSendBufferSize(int size)throws HttpCollatorException
	{
		if( ((int)size) < ((int)1) )		
		{
			String err_msg = TestEditorPlugin.getString("HTTP_TRANS_ERR_MSG_BUFFER_SIZE");
			throw (new HttpCollatorException(err_msg));
		}//if.
		
		this.m_max_send_size = size+1;

	}//function.
		
	
	/**
	 *	Send the bytes in the array to the target. If the size of the array
	 *	is larger than the send buffer size of the socket, it will be sent in chunks.
	 *
	 *	@param bytes					The bytes to send.
	 *	@throws HttpCollatorException	Error!
	 */
	protected final void sendBytes(byte[] bytes)throws HttpCollatorException
	{																								
		try
		{
			if(bytes == null)
			{
				return;
			}//if.
			
			if( ((int)bytes.length) < ((int)1) )
			{
				return;
			}//if.		
			
			int bytes_size = bytes.length;
						
			if( ((int)bytes_size) <= ((int)this.m_max_send_size) )
			{
				//send the bytes.
				this.m_out_stream.write(bytes);																				
			}
			else
			{
				//the "bytes" size is larger than the maximum send size.				
				//break the array up into two pieces.
				
				//the small bit.
				byte[] send_these_bytes = new byte[this.m_max_send_size];
				for(int a=0; (((int)a)<((int)this.m_max_send_size)); ++a)
				{
					send_these_bytes[a] = bytes[a];
				}//for.
				
				//the last bit.
				int end_size = (bytes_size-this.m_max_send_size);
				byte[] end_bytes = new byte[end_size];
				for(int a=this.m_max_send_size; (((int)a)<((int)bytes_size)); ++a)
				{
					end_bytes[a-this.m_max_send_size] = bytes[a];
				}//for.			
				
				//send the first byte array which is the same size as the "m_max_send_size".
				sendBytes(send_these_bytes);		
								
				//send the end bit.
				sendBytes(end_bytes);								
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
	 *	Send the bytes in the string to the target. If the size of the string
	 *	is larger than the send buffer size of the socket, it will be sent in chunks.
	 *
	 *	@param string						The string that will be sent as an array of bytes.
	 *	@return HttpCollatorException		Error!
	 */
	protected final void sendBytes(String string)throws HttpCollatorException
	{																					
		try
		{
			if(string == null)
			{
				return;
			}//if.
			
			if( ((int)string.length()) < ((int)1) )
			{
				return;
			}//if.			
			
			int str_size = string.length();
						
			if( ((int)str_size) <= ((int)this.m_max_send_size) )
			{
				//change the string into an array of bytes.
				byte[] str_bytes = new byte[str_size];
				for(int a=0; (((int)a)<((int)string.length())); ++a)
				{
					str_bytes[a] = (byte)string.charAt(a);
				}//for.
				
				//send the bytes.
				this.m_out_stream.write(str_bytes);								
			}
			else
			{
				//the string is larger than the maximum send size.
				String send_this_str = string.substring(0, this.m_max_send_size);
				String end_str = string.substring(this.m_max_send_size, string.length());				
				
				//send the first part of the string which is the same size as the "m_max_send_size".
				sendBytes(send_this_str);		
				
				//send the end bit.
				sendBytes(end_str);				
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
	 *	Returns the headers list.
	 *
	 *	@return m_headers_list		The headers list.
	 */
	public final ArrayList getHeaders()
	{
		return (this.m_headers_list);
		
	}//function.
	
	
	/**
	 *	Returns the "HttpHeader" object for the named header.
	 *
	 *	@param header_name		The name of the header.
	 *	@return header			The header object.
	 */
	public final HttpHeader getHeader(String header_name)
	{
		HttpHeader header = null;
		
		for(int a=0; (((int)a)<((int)this.m_headers_list.size())); ++a)
		{
			HttpHeader temp_header = (HttpHeader)this.m_headers_list.get(a);
			if(temp_header.getName().equalsIgnoreCase(header_name))
			{
				//found it.
				header = temp_header;
				break;
			}//if.
			
		}//for.
		
		return (header);
		
	}//function.
	
	
	/**
	 *	Removes the header object.
	 *
	 *	@param heady			The header object to remove.
	 */
	public final void removeHeader(HttpHeader heady)
	{
		if(this.m_headers_list.contains(heady))
		{
			this.m_headers_list.remove(this.m_headers_list.indexOf(heady));
		}//if.
	}//function.
	
	
	/**
	 *	Remove the "HttpHeader" object for the named header.
	 *
	 *	@param header_name		The name of the header to remove.
	 */
	public final void removeHeader(String header_name)
	{
		HttpHeader remove_header = getHeader(header_name);
		
		if(remove_header != null)
		{						
			//now remove the header from the list.
			if(this.m_headers_list.contains(remove_header))
			{
				//mark this http transaction as modified.
				this.m_modified = true;
			
				this.m_headers_list.remove(this.m_headers_list.indexOf(remove_header));
			}//if.
		}//if.
		
	}//function.
	
	
	/**
	 *	Process the HTTP headers in the transaction. Note that the the
	 *	entity body (or part of) may be read here also. This is done to
	 *	solve a rare problem involving chunks of available bytes.
	 *
	 *	@throws HttpCollatorException		Error!
	 */
	public final void processHttpHeaders()throws HttpCollatorException
	{								
		try
		{
			//each header will be of the form: "HeaderName"+":"+"HeaderValue"+"CRLF".
			boolean end_of_headers = false;
			int read_byte = -1;
			
			int total_available = this.m_in_stream.available();
			int total_header_bytes_read = 0;			
			
			//used to handle bad client requests.
			//8 bytes is the longest HTTP method size.
			this.m_in_stream.mark(9);
			
			while(!end_of_headers)
			{
				StringBuffer header_line = new StringBuffer("");//$NON-NLS-1$				
				
				while( ((char)(read_byte = this.m_in_stream.read())) != ((char)'\n') )//$NON-NLS-1$
				{										
					if( ((int)read_byte) == ((int)-1) )//end of stream.
					{
						//Unexpected end of input stream.
						throw (new HttpCollatorException(ConnectionThread.m_END_OF_STREAM_MSG));
					}//if.
					
					//add to read count.
					total_header_bytes_read++;
					
					header_line.append((char)read_byte);
					this.m_buffer.append((char)read_byte);
					
					//8 bytes is the longest HTTP method size.
					//after reading the first * bytes check that
					//this is a HTTP header and not another HTTP request.
					if(((int)total_header_bytes_read) == ((int)8))
					{
						if(!isRealHttpHeader(header_line.toString()))
						{
							//yes!!!!!!
							//the client has issued a request without a
							//CRLF at the end, then issued another request!
							//reset the stream and return.
							
							//remove the last 8 chars from the "n_buffer".
							for(int a=0; a<8; ++a)
							{
								this.m_buffer.deleteCharAt(this.m_buffer.length()-1);
							}//for.							

							//reset the stream to before this function started to read
							//from it (8 bytes ago).
							this.m_in_stream.reset();
							
							return;
						}//if.
					}//if.
															
				}//while.
				
				//add to read count.
				total_header_bytes_read++;
				
				//add the last LF.
				header_line.append((char)read_byte);
				this.m_buffer.append((char)read_byte);
				
				if( ((int)header_line.length()) <= ((int)2) )
				{
					//must be a blank line (end of headers).
					end_of_headers = true;
					
					if( (((int)this.m_in_stream.available()) > ((int)0))
						&&
						(total_header_bytes_read != total_available)
					  )
					{												
						//part of the first chunk of available bytes has still to be read.
						//this should be processed as part of the body but some clients
						//place bytes on the stream in blocks that can cause problems.
						//for example if the client places 128 bytes on the stream
						//and only 64 bytes make up the (first line + headers) that get sent
						//first, followed by the entity body in chunks of available bytes,
						//the server may ignore the last 64 bytes and start to respond. this
						//results in the last 64 bytes being left on the stream and being read
						//as the start of the next request.
						
						//place these 'extra' bytes a string buffer to be sent at the same
						//time as the first block of bytes.
						int extra_read = -1;
						int extra_bytes = this.m_in_stream.available();
						for(int a=0; a<extra_bytes; ++a)
						{
							extra_read = this.m_in_stream.read();														
							if( ((int)extra_read) == ((int)-1) )
							{
								//Unexpected end of input stream.
								throw (new HttpCollatorException(ConnectionThread.m_END_OF_STREAM_MSG));
							}//if.
							
							//append to both buffers.
							this.m_buffer.append((char)extra_read);
							this.m_extra_buffer.append((char)extra_read);
						}//for.												
					}//if.					
				}
				else
				{										
					String header_str = header_line.toString();					
																				
					//create and add new "HttpHeader" to list.
					HttpHeader http_header = new HttpHeader(header_str);
					this.m_headers_list.add(http_header);										
				}//if/else.
				
			}//while.												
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
	 *	This is needed because some clients do not always have a blank
	 *	line (CRLF) between multiple requests on the same connection. This should
	 *	be rejected as a malformed request but it appears that some servers
	 *	allow it. Therefore check if this is the case.
	 *	
	 *	@param test_header		The HTTP header to test.
	 *	@return rtn				Is this a real HTTP header.
	 */
	private final boolean isRealHttpHeader(String test_header)throws HttpCollatorException
	{
		boolean rtn = true;
				
		//if this is a header then it will not start with a
		//HTTP method.
		String[] http_methods = {"OPTIONS ", "GET ", "HEAD ",//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
								 "POST ", "PUT ", "DELETE ",//$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
								 "TRACE ", "CONNECT "};//$NON-NLS-1$ //$NON-NLS-2$
		
		for(int a=0; (((int)a)<((int)http_methods.length)); ++a)
		{
			if(test_header.startsWith(http_methods[a]))			
			{
				rtn = false;
				return (rtn);
			}//if.
		}//for.		
		
		rtn = true;
		return (rtn);
		
	}//function.			
	
	
	/**
	 *	This will parse the "Connection" header and return a list of headers
	 *	named in its value.
	 *
	 *	@param con_value				The value of the connection header.
	 *	@return strings_list			The list of named headers from the value.
	 */
	protected final ArrayList parseConnectionHeaderValue(String con_value)
	{				
		//break the "con_value" string into a list of strings.
		ArrayList strings_list = new ArrayList();
		String wee_string = "";//$NON-NLS-1$
		String big_string = con_value;
		int a = big_string.indexOf(',');//$NON-NLS-1$
		boolean breakit = false;
		if( ((int)a) == ((int)-1) )
		{
			breakit = true;
		}//if.
		
		while(!breakit)
		{
			//this will be the string up to the ','.
			wee_string = big_string.substring(0, a);
			
			//drop any ' ' before the ','.
			int b = wee_string.length()-1;
			while( ((char)wee_string.charAt(b)) == ((char)' ') )//$NON-NLS-1$
			{
				wee_string = wee_string.substring(0, b);
				--b;
			}//while.
			
			//add to the strings list.
			strings_list.add(wee_string);
			
			//chop this wee string from the big string.
			big_string = big_string.substring( (a+1), big_string.length());
			
			//drop any ' ' after the ','.			
			while( ((char)big_string.charAt(0)) == ((char)' ') )//$NON-NLS-1$
			{
				big_string = big_string.substring( 1, big_string.length());				
			}//while.
			
			//get the index of ',' if there are any more in the big string.
			a = big_string.indexOf(',');//$NON-NLS-1$
			
			if( ((int)a) == ((int)-1) )
			{
				//no more ',' in the value. must be the last in the list.
				//since the "CRLF" / "LF" has already been removed when the header
				//was parsed and any ' ' has been removed before the value, this
				//means that "big_string" will be the last value to add to the list.
				strings_list.add(big_string);
				
				breakit = true;
			}//if.
			
		}//while.						
		
		return (strings_list);
		
	}//function.
	
	
	/**
	 *	Is this a close connection transaction.
	 *
	 *	@return close_connection		Boolean indicates if the connection is to close.
	 */
	public final boolean isCloseConnectionTransaction()
	{
		boolean close_connection = false;
		
		//check for a close connection header.
		HttpHeader temp_header = getHeader("Connection");//$NON-NLS-1$
		if(temp_header != null)
		{
			String temp_value = temp_header.getValue();
			temp_value = temp_value.toLowerCase();
			
			if( ((int)temp_value.indexOf("close")) != ((int)-1) )//$NON-NLS-1$
			{
				close_connection = true;
				return (close_connection);
			}
			else
			{
				close_connection = false;
				return (close_connection);
			}//if/else.
		}//if.
		
		HttpHeader temp_header2 = getHeader("Proxy-Connection");//$NON-NLS-1$
		if(temp_header2 != null)
		{
			String temp_value2 = temp_header2.getValue();
			temp_value2 = temp_value2.toLowerCase();
			
			if( ((int)temp_value2.indexOf("close")) != ((int)-1) )//$NON-NLS-1$
			{
				close_connection = true;
				return (close_connection);
			}
			else
			{
				close_connection = false;
				return (close_connection);
			}//if/else.
		}//if.

		close_connection = false;
		return (close_connection);		
		
	}//function.
	
	
	/**
	 *	Is this a keep-alive connection transaction.
	 *
	 *	@return keep_alive		Is the connection to stay alive.
	 */
	public final boolean isKeepAliveTransaction()
	{
		boolean keep_alive = false;
		
		//check for a keep alive connection header.
		HttpHeader temp_header = getHeader("Connection");//$NON-NLS-1$
		if(temp_header != null)
		{
			String temp_value = temp_header.getValue();
			temp_value = temp_value.toLowerCase();
			
			if( ((int)temp_value.indexOf("keep-alive")) != ((int)-1) )//$NON-NLS-1$
			{
				keep_alive = true;
				return (keep_alive);
			}
			else
			{
				keep_alive = false;
				return (keep_alive);
			}//if/else.
		}//if.
		
		HttpHeader temp_header2 = getHeader("Proxy-Connection");//$NON-NLS-1$
		if(temp_header2 != null)
		{
			String temp_value2 = temp_header2.getValue();
			temp_value2 = temp_value2.toLowerCase();
			
			if( ((int)temp_value2.indexOf("keep-alive")) != ((int)-1) )//$NON-NLS-1$
			{
				keep_alive = true;
				return (keep_alive);
			}
			else
			{
				keep_alive = false;
				return (keep_alive);
			}//if/else.
		}//if.

		keep_alive = false;
		return (keep_alive);		
		
	}//function.
	
	
	/**
	 *	This is used to dump the current buffer to the output stream
	 *	in the event of an error,
	 */
	public final void dumpBytes()
	{
		try
		{
			//just dump the contents of the buffer to the output stream.
			if(this.m_debug)
			{
				
				String temp_host_str = "";//$NON-NLS-1$
				if(this.m_to_proxy)
				{
					temp_host_str = getProxyHost()+":"+getProxyPort();//$NON-NLS-1$
				}
				else
				{
					temp_host_str = getHost()+":"+getPort();//$NON-NLS-1$
				}//if/else.
				
				//before printing to the screen remove the
				//ASCII character that beeps!
				StringBuffer temp_buffer = new StringBuffer(this.m_buffer.toString());														
				for(int a=0; (((int)a)<((int)temp_buffer.length()));++a)
				{
					if( ((int)temp_buffer.charAt(a)) == ((int)7) )
					{
						//replace the beep char with a '#'.
						temp_buffer.setCharAt(a, '#');//$NON-NLS-1$
					}//if.
				}//for.				
		
				this.m_helper.toScreen("<--(Connection: "//$NON-NLS-1$
										+this.m_conn_id
										+", Transaction: "//$NON-NLS-1$
										+this.m_id
										+") "+this.m_buffer.length()+" bytes."//$NON-NLS-1$ //$NON-NLS-2$
										+" Server("+temp_host_str+")."//$NON-NLS-1$ //$NON-NLS-2$
										+" Secure("+this.m_ssl_mode+")."//$NON-NLS-1$ //$NON-NLS-2$
										+"\n["//$NON-NLS-1$
										+temp_buffer.toString()
										+"]\n");//$NON-NLS-1$
			}//if.
			
			sendBytes(this.m_buffer.toString());
		}
		catch(Throwable thr)
		{
			//do nothing.
		}//try/catch.
		
	}//function.
	
	
	/**
	 *	Returns the host that this request will be sent to.
	 *
	 *	@return m_host		The host.
	 */
	public final String getHost()
	{
		return (this.m_host);
		
	}//function.
	
	
	/**
	 *	Returns the port of the host that this request will be sent to.
	 *
	 *	@param port		The port.
	 */	 
	public final String getPort()
	{
		return (this.m_port);
		
	}//function.
	
	
	/**
	 *	Sets the host that this request will be sent to.
	 *
	 *	@param host			The host.
	 */
	public final void setHost(String host)
	{
		this.m_host = host;
		
	}//function.
	
	
	/**
	 *	Sets the port of the host that this request will be sent to.
	 *
	 *	@param port		The port.
	 */
	public final void setPort(String port)
	{
		this.m_port = port;
		
	}//function.
	
	
	/**
	 *	Sets proxy mode.
	 *
	 *	@param to_proxy		Proxy mode.
	 */
	public final void setProxy(boolean to_proxy)
	{
		this.m_to_proxy = to_proxy;
	}//function.
	
	
	/**
	 *	Sets the proxy port.
	 *
	 *	@param proxy_port		The proxy port.
	 */
	public final void setProxyPort(String proxy_port)
	{
		this.m_proxy_port = proxy_port;
	}//function.
	
	
	/**
	 *	Sets the proxy host.
	 *
	 *	@param proxy_host		The proxy host.
	 */
	public final void setProxyHost(String proxy_host)
	{
		this.m_proxy_host = proxy_host;
	}//function.
	
	
	/**
	 *	Returns the proxy port.
	 *
	 *	@return m_proxy_port		The proxy port.
	 */
	public final String getProxyPort()
	{
		return (this.m_proxy_port);
	}//function.
	
	
	/**
	 *	Returns the proxy host.
	 *
	 *	@return m_proxy_host		The proxy host.
	 */
	public final String getProxyHost()
	{
		return (this.m_proxy_host);
	}//function.
	
	
	/**
	 *	Sets the target socket.
	 *
	 *	@param target		The target socket.
	 */
	public final void setTargetSocket(Socket target)
	{
		this.m_target_socket = target;
	}//function.
	
	public final String getMainBufferString()
	{
		return (m_buffer.toString());
	}
	
	
}//class.