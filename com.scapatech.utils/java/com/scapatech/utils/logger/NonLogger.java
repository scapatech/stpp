package com.scapatech.utils.logger;

public class NonLogger implements Logger
{

	public void log(String methodDescription, String msg)
	{
	}

	public void error(String methodDescription, String msg)
	{
	}

	public void error(String methodDescription, String msg, Throwable t)
	{
	}

	public void warning(String methodDescription, String msg)
	{
	}

	public void warning(String methodDescription, String msg, Throwable t)
	{
	}

	public void verbose(String methodDescription, String msg)
	{
	}

	public void verbose(String methodDescription, String msg, Throwable t)
	{
	}

	public void debug(String methodDescription, String msg)
	{
	}

	public void debug(String methodDescription, String msg, Throwable t)
	{
	}

	public void setLogLevel(int logLevel)
	{
	}

	public int getLogLevel()
	{
		return 0;
	}

	public void tlog(String methodDescription, String msg, int type)
	{
	}

	public void flog(String methodDescription, String msg)
	{
	}
}
