/*
 * Created on 18-Oct-2011
 */
package com.scapatech.utils.logger;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

import com.scapatech.utils.Utilities;

/**
 * @author Neil Sanderson
 */
public class FileLogger extends BaseFormattedLogger
{
	public static final String [] workspaceLocationEnv = new String[]{"SCAPA_LOGGING", "ALLUSERSPROFILE", "USERPROFILE", "TEMP", "TMP", "HOMEDRIVE"};
	public static final SimpleDateFormat LOGFILE_NAME_DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss-SSS");
	public static final String SCAPA_FILE_LOGGER_NAME 	= FileLogger.class.getSimpleName();

	File file;
	String logDir;
	String componentName;
	long creationTime;
	FileWriter fileWriter;
	BufferedWriter bufferedWriter;
	PrintWriter printWriter;
	boolean logToStdOut = false;
	
	String loggerDesc = SCAPA_FILE_LOGGER_NAME;

	public FileLogger(String componentName)
	{
		this(componentName, System.currentTimeMillis());
	}
	
	public FileLogger(String componentName, String dir)
	{
		this(componentName, System.currentTimeMillis(), dir);
	}

	public FileLogger(String component, long timeStamp)
	{
		this(component, timeStamp, null);
	}
	
	public FileLogger(String component, long timeStamp, String dir)
	{
		super();
		
		componentName = component;
		
		creationTime = timeStamp;
		
		loggerDesc = componentName + " - " + SCAPA_FILE_LOGGER_NAME;
		
		int envIndex = 0;
		
		logDir = dir;
		
		while (logDir == null && envIndex < workspaceLocationEnv.length)
		{
			String msgBase = "Determining default log file location. Checking environment variable " + workspaceLocationEnv[envIndex];
			
			logDir = Utilities.getEnvironmentVariable(workspaceLocationEnv[envIndex], null);
			
			if (logDir != null)
			{
				if (envIndex > 0)
					logDir = logDir + (logDir.endsWith("\\") || logDir.endsWith("/") ? "" : "\\") + "Scapa\\Logs";

				msgBase += ". Value = \"" + logDir + "\"";
				
				if (!createLogDir(logDir))
				{
					logDir = null;
					warning(loggerDesc, msgBase + ". Not suitable. Cannot create log file directory structure.");
				}
				else
					log(loggerDesc, msgBase + ". Succeeded. Log file location is valid.");
			}
			else
				log(loggerDesc, msgBase + ". Not Found.");
			
			envIndex++;
		}
		
		if (logDir == null)
		{
			StringBuffer envDesc = new StringBuffer();
			
			for (envIndex=0; envIndex<workspaceLocationEnv.length; envIndex++)
				envDesc.append((envIndex > 0 ? ", " : "") + workspaceLocationEnv[envIndex]);
			
			error(loggerDesc, "Cannot determine default log file location from selection of Windows environment variables:[" + envDesc + "]");
		}
		else
		{
			File folder = new File(logDir);
			if (!folder.exists())
				folder.mkdirs();
			
			try
			{
				file = new File(logDir + "\\" + componentName + "_" + LOGFILE_NAME_DATE_FORMAT.format(new Date(creationTime)) + "_J" + Utilities.getPID() + ".log");
			
				log(loggerDesc, "Logfile (this):[" + file + "]");
			}
			catch (Exception e)
			{
				error(loggerDesc, "Unable to construct " + FileWriter.class.getName() + " for file: \"" + file + "\"", e);
			}
		}
	}
	
	public FileLogger(File f) throws IOException
	{
		file = f;
	}
	
	public File getFile()
	{
		return file;
	}
	
	public String getFileWithExtension(String extension)
	{
		String path = getFile().getPath();
		
		if (path.indexOf(".") > 0)
			path = path.substring(0, path.lastIndexOf("."));

		return path + "." + extension;
	}
	
	public void setLogToStdOut(boolean log)
	{
		logToStdOut = log;
	}
	
	public boolean checkWriters()
	{
		if (printWriter == null)
		{
			try
			{
				fileWriter = new FileWriter(file, true);
				bufferedWriter = new BufferedWriter(fileWriter);
				printWriter = new PrintWriter(fileWriter);
			}
			catch (Exception e){}
		}
		
		return printWriter != null;
	}
	public void close()
	{
		try{printWriter.close();}
		catch (Exception e){}
		
		try{bufferedWriter.close();}
		catch (Exception e){}
		
		try{fileWriter.close();}
		catch (Exception e){}
	}
	
	protected synchronized void log(String methodDescription, String msg, int level) 
	{
		if (logToStdOut)
			super.log(methodDescription, msg, level);
		
		if (checkWriters())
			try
			{
				bufferedWriter.write(format(methodDescription, msg, level));
				bufferedWriter.newLine();
				bufferedWriter.flush();
			}
			catch (Exception e)
			{
				System.out.println((methodDescription == null || methodDescription.equals("") ? "" : (methodDescription + " - ")) + "Failed to log message '" + msg + "' - " + e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
			}
	}
	
	protected synchronized void log(Throwable t)
	{
		if (logToStdOut)
			super.log(t);
		
		if (checkWriters())
		try
		{
			t.printStackTrace(printWriter);
			printWriter.println();
			printWriter.flush();
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}
	
	public synchronized void flog(String methodDescription, String msg)
	{
		if (logToStdOut)
			super.flog(methodDescription, msg);
		
		if (checkWriters())
			try
			{
				bufferedWriter.write(msg);
				//bufferedWriter.newLine();
				bufferedWriter.flush();
			}
			catch (Exception e)
			{
				System.out.println((methodDescription == null || methodDescription.equals("") ? "" : (methodDescription + " - ")) + "Failed to flog message '" + msg + "' - " + e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
			}
	}
	
	private boolean createLogDir(String dir)
	{
		boolean success = false;
		
		File f = null;
		
		try
		{
			f = new File(dir);
			
			if ((f.exists() || f.mkdirs()) && f.exists())
			{
				try
				{
					File t = File.createTempFile(SCAPA_FILE_LOGGER_NAME + "InitTest", null, f);
					
					if (t != null)
					{
						if (t.exists())
						{
							FileWriter writer = new FileWriter(t);
							writer.write("This is a temporary test file, created by Scapa's java " + SCAPA_FILE_LOGGER_NAME + ". It can be ignored or deleted safely");
							writer.flush();
							writer.close();

							if (t.delete())
							{
								log(loggerDesc, "Successfully created and deleted log file directory test file: \"" + t + "\"");
								success = true;
							}
							else
								warning(loggerDesc, "Failed to delete log file directory test file : \"" + t + "\"");
						}
						else
							warning(loggerDesc, "Failed to create log file directory test file : \"" + t + "\"");
					}
					else
						warning(loggerDesc, "Failed to create log file directory test file in: \"" + f + "\"");
				}
				catch (Exception e)
				{
					warning(loggerDesc, "Failed to create log file directory test file in: \"" + f + "\"", e);
				}
			}
	
			if (!success)
				warning(loggerDesc, "Failed to find or create log file directory: \"" + f + "\"");
		}
		catch (Exception e)
		{
			warning(loggerDesc, "Unexpected exception creating log file directory structure in \"" + dir + "\"", e);				
		}
		
		return success;
	}
}
