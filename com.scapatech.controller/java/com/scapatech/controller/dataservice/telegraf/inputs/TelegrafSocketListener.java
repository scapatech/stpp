package com.scapatech.controller.dataservice.telegraf.inputs;

import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.utils.HexData;
import com.scapatech.utils.Utilities;

public class TelegrafSocketListener extends TelegrafServiceInputPlugin
{
	public static String NAME = "socket_listener";
	
	public static final String CONTENT_ENCODING = "content_encoding";
	
	String host = "localhost";
	int port = 8094;
	
	DataOutputStream telegrafInputService;
	
	public void initialise() throws SCException
	{
		super.initialise();
		
		String serviceAddress = getServiceAddress();
		
		if (serviceAddress.startsWith("tcp://") || serviceAddress.startsWith("tcp4://"))
		{
			String [] hostPort = serviceAddress.substring(serviceAddress.indexOf("://") + 3).split(":");
			
			if (hostPort.length == 2)
			{
				host = hostPort[0].trim();
				String portStr = hostPort[1].trim();

				if (Utilities.isBlank(host))
					host = "localhost";
				
				try
				{
					port = Integer.parseInt(portStr);
				}
				catch (NumberFormatException e)
				{
					// There are many standard port names like 'http'. Not really sure if/how we should handle them.
					if (portStr.equalsIgnoreCase("http"))
						port = 80;
				}
				
				if (port <= 0)
					throw new SCException(SCProtocol.USEAGE_ERR, "Unrecognised port name '" + portStr + "' - Only numeric port numbers are currently supported");
			}
			else
				throw new SCException(SCProtocol.USEAGE_ERR, "Invalid service address '" + serviceAddress + "' - Unable to parse host and port");
		}
		else
			throw new SCException(SCProtocol.USEAGE_ERR, "Invalid or unsupported service address '" + serviceAddress + "' - Only 'tcp://' is currently supported");
		
		String ce = getContentEncoding();
		if (!(ce.equalsIgnoreCase("identity") || ce.equalsIgnoreCase("gzip")))
			throw new SCException(SCProtocol.USEAGE_ERR, "Unsupported " + CONTENT_ENCODING + " property value '" + ce + "'. Only 'gzip' and 'identity' are currently supported.");
	}
	

	public String getName()
	{
		return NAME;
	}
	
	public String getContentEncoding()
	{
		String ce = properties.get(CONTENT_ENCODING);
		return Utilities.isBlank(ce) ? "identity" : ce;
	}
	
	/**
	 * The data is always a String. 
	 * If zipped is true then the String is hex-encoded binary (specifically gzip).
	 */
	public void sendData(String data, boolean zipped) throws SCException
	{
		if (!Utilities.isBlank(data))
		{
			if (telegrafInputService == null)
			{
				try
				{
					telegrafInputService = new DataOutputStream(new Socket(host, port).getOutputStream());
				}
				catch (IOException e)
				{
					throw new SCException(SCProtocol.CONNECTIVITY_ERR, "Failed to connect to Telegraf " + NAME + " at " + getServiceAddress() + " - " + e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
				}
			}
	
			try
			{
				if (getContentEncoding().equalsIgnoreCase("gzip"))						// The Telegraf Service Input Plugin expects gzipped data
				{
					if (zipped) 
						telegrafInputService.write(HexData.hexStringToByteArray(data));						// Our data is already gzipped (we just need to hex-decode it).
					else
						telegrafInputService.write(Utilities.gzipString(data));								// Our data is not gzipped, so we have to gzip it.
				}
				else																	// Else, the Telegraf Service Input Plugin expects plain-text data
				{
					if (zipped) 
						telegrafInputService.write(Utilities.gunzip(HexData.hexStringToByteArray(data))); 	// Our data is gzipped, so we have to gunzip it.
					else
						telegrafInputService.write(data.getBytes());										// Our data is already plain-text, so we can just send it.
				}
			}
			catch (IOException e)
			{
				close();
				throw new SCException(SCProtocol.CONNECTIVITY_ERR, "Failed to send data to Telegraf " + NAME + " at " + getServiceAddress() + " - " + e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
			}
		}
	}

	public void close()
	{
		try{if (telegrafInputService != null)telegrafInputService.close();}catch(Exception ignore){}
		telegrafInputService = null;
	}
}
