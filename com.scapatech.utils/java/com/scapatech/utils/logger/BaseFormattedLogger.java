/*
 * Created on 18-Oct-2011
 */
package com.scapatech.utils.logger;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author Neil Sanderson
 */
public class BaseFormattedLogger extends BaseLogger
{
	public static final String dateFormat = "EEE, dd MMM yyyy HH:mm:ss SSS";
	
	public String format(String methodDescription, String msg, int level)
	{
		StringBuffer formatted = new StringBuffer();
		
		formatted.append("[tid:" + pad(Thread.currentThread().getId()) + "]\t");
		
		synchronized (this)
		{
			formatted.append(new SimpleDateFormat(dateFormat).format(new Date(System.currentTimeMillis())));
		}

		formatted.append("\t");
		
		switch (level)
		{
			case Logger.ERROR:
				formatted.append("[error]");
				break;
			case Logger.WARNING:
				formatted.append("[warn] ");
				break;
			case Logger.VERBOSE:
				formatted.append("[verb] ");
				break;
			case Logger.DEBUG:
				formatted.append("[debug]");
				break;
			default:
				formatted.append("[info] ");
		}
		formatted.append("\t");
		
		formatted.append(Thread.currentThread().getName());
		
		if (methodDescription != null && methodDescription.length() > 0)
			formatted.append("__" + methodDescription);
			
		formatted.append(" - " + msg);
		
		return formatted.toString();
	}
	
	private String pad(long paddy)
	{
		String padStr = "" + paddy;
		while (padStr.length() < 5)
			padStr = "0" + padStr;
		
		return padStr;
	}
}
