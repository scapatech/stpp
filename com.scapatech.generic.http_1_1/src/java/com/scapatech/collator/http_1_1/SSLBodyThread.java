package com.scapatech.collator.http_1_1;

import java.io.*;
import java.net.*;

import com.scapatech.testeditor.properties.HTTPPropertyManager;

/**
 *	This thread will process the body of an HTTP request/response in ssl mode.
 */
public class SSLBodyThread
					extends Thread
{	
	private boolean					m_oracle_forms_socket_capture = false;
	
	private PropertyManager m_property_manager = null;
	private boolean m_debug = false;
	private boolean m_debug_errors = false;
	
	public static final int m_REQUEST_BODY = 1;
	public static final int m_RESPONSE_BODY = 2;
	
	private int m_type = -1;	
	private StringBuffer m_buffer = null;
	private InputStream m_in = null;
	private Socket m_out_socket = null;
	
	private HttpHelper m_helper = null;
	
	private boolean m_end_it = false;		
	
	private SSLBodyThread m_req_thread = null;
	private Socket m_client = null;
	
	private long m_conn_id = -1;
	
	private boolean m_oracle_forms_http_capture = false;
	
	
	/**
	 *	Constructor.
	 */
	private SSLBodyThread()
	{
	}//constructor.
	
	
	/**
	 *	Constructor used when processing the entity body of an HTTP request.
	 *	
	 *	@param type							The type.
	 *	@param buffer						The buffer to append bytes to.
	 *	@param read_from					The read from stream.
	 *	@param write_to						The write to socket.
	 *	@param conn_id						The connection id.
	 *	@param client						The client socket (decrypted bytes read from).
	 *	@throws HttpCollatorException		Error.
	 */
	public SSLBodyThread(
						int type, 
						StringBuffer buffer, 
						InputStream read_from, 
						Socket write_to, 						 
						long conn_id,
						Socket client,
						boolean oracle_forms_http_capture)throws HttpCollatorException
	{						
		this.m_type = type;		
		this.m_buffer = buffer;
		this.m_in = read_from;
		this.m_out_socket = write_to;		
		this.m_conn_id = conn_id;
		this.m_client = client;
		m_oracle_forms_http_capture = oracle_forms_http_capture;
		
		this.m_helper = new HttpHelper();		
		
	}//constructor.
	
	
	/**
	 *	Constructor used when processing the entity body of an HTTP response.
	 *
	 *	@param type							The type.
	 *	@param read_from					The read from stream.
	 *	@param write_to						The write to socket.
	 *	@throws HttpCollatorException		Error.
	 */
	public SSLBodyThread(
						int type, 
						InputStream read_from, 
						Socket write_to,
						SSLBodyThread req_thread, 						
						long conn_id,
						StringBuffer buffer,
						boolean oracle_forms_socket_capture)throws HttpCollatorException
	{		
		m_oracle_forms_socket_capture = oracle_forms_socket_capture;
						
		this.m_type = type;				
		this.m_in = read_from;
		this.m_out_socket = write_to;				
		this.m_req_thread = req_thread;		
		this.m_conn_id = conn_id;		
		
		this.m_helper = new HttpHelper();	
		
		this.m_buffer = buffer;		
		
	}//constructor.
	
	
	/**
	 *	The run function of this thread object.
	 */
	public void run()
	{
		try
		{			
			int read_byte = -1;
			int available_bytes = -1;
			StringBuffer big_buffy = new StringBuffer("");//$NON-NLS-1$
			
			for(;;)
			{							
				try
				{	
					//wee wait.									
					Thread.sleep(1);
				}
				catch(InterruptedException ie)
				{
					if(this.m_debug_errors)
					{
						ie.printStackTrace();
					}//if.
				}//try/catch.				
				
				synchronized(this.m_in)
				{					
					//mark the input stream.
					this.m_in.mark(2);					
					
					//read a byte.																			
					read_byte = this.m_in.read();										
					if(((int)read_byte) == ((int)-1))
					{																								
						tidy();
										
						//stream closed.																			
						this.m_end_it = true;							
						break;
					}//if.
					
					if(this.m_end_it)
					{												
						//this thread has been set to end.
						//reset the stream to the point the last byte was read.
						this.m_in.reset();						
						break;
					}//if.
				}//synchronized.
				
				synchronized(this.m_buffer)				
				{				
					//add to temp buffer.
					big_buffy.append((char)read_byte);
					
					m_buffer.append((char)read_byte);
					
					try
					{	
						//get the number of any more available bytes.
						available_bytes = this.m_in.available();
						
						for(int a=0; (((int)a)<((int)available_bytes)); ++a)
						{
							//read a byte.
							read_byte = this.m_in.read();														
							if(((int)read_byte) == ((int)-1))
							{																								
								tidy();
																								
								//stream closed.
								this.m_end_it = true;
								break;
							}//if.						
							
							//add to temp buffer.
							big_buffy.append((char)read_byte);
							
							m_buffer.append((char)read_byte);
							
						}//for.
					}
					catch(IOException ioe)
					{																							
						//set the thread to end.
						this.m_end_it = true;
						
						if(this.m_debug_errors)
						{
							ioe.printStackTrace();
						}//if.
					}//try/catch.
										
					if( ((int)this.m_out_socket.getInputStream().available()) != ((int)0))
					{												
						//the other input stream has responded.
						//just break and don't send any of the bytes in the temp buffer.
						break;
					}//if.																									
					
					if( (!m_oracle_forms_socket_capture) 
						||
						m_type == m_REQUEST_BODY)
					{
						if(big_buffy.length() > 0)
						{
							//send all the bytes in the temp buffer.				
							this.m_helper.sendBytesToSocket(this.m_out_socket, big_buffy.toString());
						}
					}
					
				}//synchronized.
				
				//reset the temp buffer.				
				big_buffy = new StringBuffer("");//$NON-NLS-1$
				
				//reset the available bytes.				
				available_bytes = 0;
																																
				if(this.m_end_it)
				{																														
					//thread has been set to end so break.
					break;
				}//if.
																																				
			}//for.																		
		}
		catch(Throwable thr)
		{
			//do nothing because sometimes the ssl output stream
			//throws an exception after sending the last byte of data.
			//this can result in a dangling stream/socket.
															
			if(this.m_debug_errors)
			{
				thr.printStackTrace();
			}//if.
		}//try/catch.						
		
	}//function.
	
	
	/**
	 *	Tidy up.
	 */
	private final void tidy()
	{								
		try
		{
			//if this is the "SSLBodyThread" object processing the entity
			//body of an HTTP response and (-1) is read, need to stop the
			//"SSLBodyThread" that is processing the HTTP request. This
			//will allow streams/sockets to be closed properly.
			if(((int)this.m_type) == ((int)this.m_RESPONSE_BODY))
			{
				if(this.m_req_thread != null)
				{
					//the input stream has closed while processing the
					//entity body of the HTTP response.
					//stop the thread that is processing the entity body
					//of the HTTP request.
					if(this.m_req_thread.isAlive())
					{
						try
						{
							this.m_req_thread.interrupt();																		
						}
						catch(Throwable thr)
						{
							//do nothing.
						}//try/catch.
																						
					}//if.
					
					try
					{
						this.m_req_thread.cleanup();
					}
					catch(Throwable thr)
					{
						//do nothing.
					}//try/catch.
				}//if.				
			}//if.
		}
		catch(Throwable thr)
		{
			if(this.m_debug_errors)
			{
				thr.printStackTrace();
			}//if.
			
		}//try/catch.
		
	}//function.
	
	
	/**
	 *	This will close the connection to the client (decrypted bytes read from).
	 *	This is only needed by the "SSLBodyThread" object processing the entiry body of
	 *	an HTTP response. It is called on the HTTP request "SSLBodyThread" object to
	 *	indicate that the response streams/socket has closed.
	 */
	public final void cleanup()
	{	
		if(this.m_client != null)
		{		
			try
			{
				this.m_client.getOutputStream().close();								
			}
			catch(Throwable thr)
			{					
			}//try/catch.
			
			try
			{
				this.m_client.getInputStream().close();								
			}
			catch(Throwable thr)
			{				
			}//try/catch.
			
			try
			{
				this.m_client.close();								
				this.m_client = null;
			}
			catch(Throwable thr)
			{						
			}//try/catch.
			
		}//if.		
		
	}//function.
	
	
	/**
	 *	Set this thread to end.
	 */
	public final void setEndIt()
	{
		this.m_end_it = true;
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
		
	}//function.
	
	
}//class.