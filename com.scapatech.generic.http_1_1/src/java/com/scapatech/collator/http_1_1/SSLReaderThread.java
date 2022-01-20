package com.scapatech.collator.http_1_1;

import java.io.*;
import java.net.*;

import com.scapatech.testeditor.properties.HTTPPropertyManager;

/**
 *	This thread will read bytes from one socket and write to the other.
 *
 *	@author		Steven McGovern.
 *	@version	3.0, 10/28/03
 */
public final class SSLReaderThread
								extends Thread
{	
	private Socket m_read_from_socket = null;		
	private Socket m_write_to_socket = null;	
	
	private HttpHelper m_helper = null;
	
	private PropertyManager m_property_manager = null;
	
	private boolean m_debug = false;
	private boolean m_debug_errors = false;					
	
	public static final int m_READ_FROM_REMOTE_CLIENT = 1;
	public static final int m_READ_FROM_LOCAL_CLIENT = 2;
		
	private int m_type = -1;
	private String m_secure_connect_to = "";//$NON-NLS-1$	
	private long m_conn_id = -1;
	
	
	/**
	 *	Construct the object.
	 *	
	 *	@param read_from				The socket to read from.
	 *	@param write_to					The socket to write to.	 	 	 
	 *	@param type						The type.
	 *	@param con_to					The secure server URL.	 	 
	 *	@param conn_id					The ID of the connection thread.
	 *	@throws HttpCollatorException	Error.
	 */
	public SSLReaderThread( Socket read_from, 
							Socket write_to,
							int type,
							String con_to,
							long conn_id)
									throws HttpCollatorException
	{
		super();
				
		this.m_read_from_socket = read_from;
		this.m_write_to_socket = write_to;						
		this.m_type = type;
		this.m_secure_connect_to = con_to;		
		this.m_conn_id = conn_id;
		
		this.m_helper = new HttpHelper();
				
		openPropertiesFile();		
		
	}//constructor.	
	
	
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


	/**
	 *	The run method of this thread.
	 */						
	public final void run()
	{							
		//read from one and write to the other.
		int read_byte = -1;
		int available_bytes = 0;
		StringBuffer big_buffy = new StringBuffer("");//$NON-NLS-1$
			
		try
		{			
			//get the in stream.
			InputStream in = this.m_read_from_socket.getInputStream();
									
			//just loop forever.
			for(;;)
			{								
				try
				{										
					Thread.sleep(1);
				}
				catch(InterruptedException ie)
				{
					if(this.m_debug_errors)
					{
						ie.printStackTrace();
					}//if.
				}//try/catch.																																				
	
				//this will block.
				read_byte = in.read();
								
				if(((int)read_byte) == ((int)-1))
				{
					break;
				}//if.
				
				//reset the stringbuffer.				
				big_buffy = new StringBuffer("");//$NON-NLS-1$
				
				//append the byte just read.					
				big_buffy.append((char)read_byte);
				
				boolean end_it = false;								
				
				try
				{
					//check if anymore bytes are available to be read.
					available_bytes = in.available();				
					for(int a=0; (((int)a)<((int)available_bytes)); ++a)
					{
						//this will block.								
						read_byte = in.read();								
						if(((int)read_byte) == ((int)-1))
						{
							//got "-1". break and send all the bytes read into
							//the stringbuffer.
							end_it = true;
							break;
						}//if.
						
						//append the byte just read.
						big_buffy.append((char)read_byte);
					}//for.
				}
				catch(IOException ioe)
				{										
					//error reading bytes.
					//just try to send all the bytes read into the stringbuffer.
					end_it = true;
					
					if(this.m_debug_errors)
					{
						ioe.printStackTrace();
					}//if.
				}//try/catch.
				
				//send the bytes.
				this.m_helper.sendBytesToSocket(this.m_write_to_socket, big_buffy.toString());
				
				//reset the stringbuffer.
				big_buffy = new StringBuffer("");//$NON-NLS-1$
				
				//set the available bytes to "0".
				available_bytes = 0;
												
				//should the loop be broken.
				if(end_it)
				{
					break;
				}//if.																																		
				
			}//for.
		}
		catch(Throwable thr)
		{																																		
			if(this.m_debug_errors)
			{													
				thr.printStackTrace();
			}//if.
			
		}//try/catch.				
		
		cleanup();
							
	}//function.


	/**
	 *	Do a cleanup.
	 */
	public final synchronized void cleanup()
	{			
		try
		{
			this.m_write_to_socket.getOutputStream().close();
		}
		catch(Throwable thr)
		{			
		}//try/catch.
		
		try
		{
			this.m_write_to_socket.getInputStream().close();
		}
		catch(Throwable thr)
		{			
		}//try/catch.
																								
		try
		{
			this.m_write_to_socket.close();
			this.m_write_to_socket = null;
		}
		catch(Throwable thr)
		{
		}//try/catch.
		
		try
		{
			this.m_read_from_socket = null;
		}
		catch(Throwable thr)
		{
		}//try/catch.
														
	}//function.		
		
		
}//class.