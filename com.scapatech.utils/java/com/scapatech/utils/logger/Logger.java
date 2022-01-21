/*
 * Created on 18-Oct-2011
 */
package com.scapatech.utils.logger;

/**
 * @author Neil Sanderson
 */
public interface Logger 
{
	public static final int ERROR = 0;
	public static final int WARNING = 1;
	public static final int INFO = 2;
	public static final int VERBOSE = 3;
	public static final int DEBUG = 4;
	
	public void log(String methodDescription, String msg);
	
	public void error(String methodDescription, String msg);
	
	public void error(String methodDescription, String msg, Throwable t);
	
	public void warning(String methodDescription, String msg);
	
	public void warning(String methodDescription, String msg, Throwable t);
	
	public void verbose(String methodDescription, String msg);
	
	public void verbose(String methodDescription, String msg, Throwable t);

	public void debug(String methodDescription, String msg);
	
	public void debug(String methodDescription, String msg, Throwable t);
	
	public void setLogLevel(int logLevel);
	
	public int getLogLevel();
	
	public void tlog(String methodDescription, String msg, int type);
	
	public void flog(String methodDescription, String msg);
}
