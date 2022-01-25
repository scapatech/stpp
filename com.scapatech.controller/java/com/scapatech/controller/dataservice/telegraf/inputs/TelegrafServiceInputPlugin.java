package com.scapatech.controller.dataservice.telegraf.inputs;

import java.util.Enumeration;
import java.util.Hashtable;

import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.logger.Logger;

public abstract class TelegrafServiceInputPlugin extends Object
{
	Logger logger;
	
	public static final String SERVICE_ADDRESS = "service_address";
	public static final String DATA_FORMAT = "data_format";
	
	protected Hashtable<String, String> properties = new Hashtable<String, String>();
	
	public String getServiceAddress()
	{
		return properties.get(SERVICE_ADDRESS);
	}
	
	public String getDataFormat()
	{
		String df = properties.get(DATA_FORMAT);
		return Utilities.isBlank(df) ? "influx" : df;
	}
	
	public void addProperty(String key, String val)
	{
		properties.put(key, val);
	}
	
	protected String[] parseStringArray(String val)
	{
		String [] result = new String[]{val == null ? "" : val};
		
		if (!Utilities.isBlank(val))
		{
			int len = (val = val.trim()).length();
			if (len >= 2 && val.charAt(0) == '[' && val.charAt(len-1) == ']')
			{
				val = val.substring(1, len - 2);
				
				result = val.split(",");
				
				for (int i=0; i<result.length; i++)
					result[i] = cleanString(result[i]);
			}
		}
		
		return result;
	}
	
    // Trim any blank space and double-quotes
	public static String cleanString(String val)
	{
		int len = (val = val.trim()).length();
		if (len >= 2 && val.charAt(0) == '\"' && val.charAt(len-1) == '\"')
			return val.substring(1, len - 1);
		else
			return val;
	}
	
	public abstract String getName();
	
	// Extensions must override this function
	public void sendData(String data, boolean zipped) throws SCException
	{
		throw new SCException(SCProtocol.USEAGE_ERR, "Telegraf Service Input Plugin '" + getName() + "' not yet supported");
	}

	public abstract void close();	
	
	public boolean equals(Object obj)
	{
		boolean equal = false;

		if (obj.getClass().equals(getClass()))
		{
			TelegrafServiceInputPlugin tis = (TelegrafServiceInputPlugin)obj;
			
			if (properties.size() == tis.properties.size())
			{
				Enumeration<String> keys = properties.keys();
				String key;
				
				equal = true;
				while (equal && keys.hasMoreElements())
				{
					key = keys.nextElement();
					equal = Utilities.compareStrings(properties.get(key), tis.properties.get(key), false);
				}
			}
		}
		
		return equal;
	}
	
	public void initialise(Logger logger) throws SCException
	{
		this.logger = logger;
		
		if (Utilities.isBlank(getServiceAddress()))
			throw new SCException(SCProtocol.USEAGE_ERR, "No " + SERVICE_ADDRESS + " property found in configuration.");
		
		String df = getDataFormat();
		if (!df.equalsIgnoreCase("influx"))
			throw new SCException(SCProtocol.USEAGE_ERR, "Unsupported " + DATA_FORMAT + " property value '" + df + "'. Only 'influx' is currently supported.");
	}
}

