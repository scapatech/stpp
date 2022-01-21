/*
 * Created on 18-Oct-2011
 */
package com.scapatech.utils.logger;

/**
 * @author Neil Sanderson
 */
public class BaseLogger implements Logger
{
	protected int logLevel = WARNING;
	
	protected synchronized void log(String methodDescription, String msg, int level)
	{
		System.out.println(format(methodDescription, msg, level));
	}
	
	protected synchronized void log(Throwable t)
	{
		t.printStackTrace(System.out);
	}

	public String format(String methodDescription, String msg, int level)
	{
		return msg;
	}

	public void log(String methodDescription, String msg)
	{
		if (getLogLevel() >= INFO)
			log(methodDescription, msg, INFO);
	}
	
	public void error(String methodDescription, String msg)
	{
		if (getLogLevel() >= ERROR)
			log(methodDescription, msg, ERROR);
	}
	
	public synchronized void error(String methodDescription, String msg, Throwable t)
	{
		error(methodDescription, msg);
		
		if (getLogLevel() >= ERROR)
			log(t);
	}

	public void warning(String methodDescription, String msg)
	{
		if (getLogLevel() >= WARNING)
			log(methodDescription, msg, WARNING);
	}
	
	public synchronized void warning(String methodDescription, String msg, Throwable t)
	{
		warning(methodDescription, msg);
		
		if (getLogLevel() >= WARNING)
			log(t);
	}

	public void verbose(String methodDescription, String msg)
	{
		if (getLogLevel() >= VERBOSE)
			log(methodDescription, msg, VERBOSE);
	}
	
	public synchronized void verbose(String methodDescription, String msg, Throwable t)
	{
		verbose(methodDescription, msg);
		
		if (getLogLevel() >= VERBOSE)
			log(t);
	}

	public void debug(String methodDescription, String msg)
	{
		if (getLogLevel() >= DEBUG)
			log(methodDescription, msg, DEBUG);
	}
	
	public synchronized void debug(String methodDescription, String msg, Throwable t)
	{
		debug(methodDescription, msg);
		
		if (getLogLevel() >= DEBUG)
			log(t);
	}

	public void setLogLevel(int level)
	{
		logLevel = level;
	}
	
	public int getLogLevel()
	{
		return logLevel;
	}
	
	public void tlog(String methodDescription, String msg, int type)
	{
		if (type >= 0)
		{
			if (getLogLevel() >= type)
				log(methodDescription, msg, type);
		}
		else
			log(methodDescription, msg, INFO);
	}
	
	public synchronized void flog(String methodDescription, String msg)
	{
		System.out.println(msg);
	}

}
