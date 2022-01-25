package com.scapatech.controller.dataservice.telegraf.inputs;

import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.utils.ScapaBoost;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.logger.Logger;

public class TelegrafSocketListener extends TelegrafServiceInputPlugin
{
	public static String NAME = "socket_listener";
	
	public static final String CONTENT_ENCODING = "content_encoding";
	
	String host = "localhost";
	int port = 8094;
	
	DataOutputStream telegrafInputService;
	
	public void initialise(Logger logger) throws SCException
	{
		super.initialise(logger);
		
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
		//String methodDesc = getClass().getSimpleName() + ".sendData(" + data.length() + " bytes " + (zipped?"'zipped'":"plain-text") + ")";
		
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
				if (getContentEncoding().equalsIgnoreCase("gzip"))	// The Telegraf Service Input Plugin expects gzipped data
				{
					if (zipped) 
					{
						// Source is 'zipped' and Sink expects zipped, so we just need to do our internal decode and write...
						//telegrafInputService.write(HexData.hexStringToByteArray(data));
						telegrafInputService.write(ScapaBoost.base64Decode(data));
					}
					else
					{
						// Source is plain but Sink expects zipped, so we need to zip and write...
						telegrafInputService.write(Utilities.gzipString(data));
					}
				}
				else	// Else, the Telegraf Service Input Plugin expects plain-text data
				{
					if (zipped)
					{
						// Source is 'zipped', but Sink expects plain, so we need to do our internal-decode, unzip and write...
						//telegrafInputService.write(Utilities.gunzip(HexData.hexStringToByteArray(data)));	
						telegrafInputService.write(Utilities.gunzip(ScapaBoost.base64Decode(data))); 
					}
					else
					{
						// Source is plain, and Sink expects plain, so we just need to write...
						telegrafInputService.write(data.getBytes());
					}
				}
			}
			catch (Exception e)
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
